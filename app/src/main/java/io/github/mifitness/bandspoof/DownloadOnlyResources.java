package io.github.mifitness.bandspoof;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** Light descriptor pinning before return; all copying, hashing and publishing run off the UI thread. */
final class DownloadOnlyResources implements AutoCloseable {
    private final ResourceStaging staging = new ResourceStaging();
    private final Context context;
    private final DownloadedResourceStore store;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final DownloadedResourceStore.Opener opener;
    private final Set<String> reported = new HashSet<>();
    // One processing file plus 32 waiting files; even concurrent hooks cannot leak unbounded descriptors.
    private final Semaphore slots = new Semaphore(33);
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(1, 1, 0,
            TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(32), runnable -> {
        Thread thread = new Thread(runnable, "mifitness-download-only");
        thread.setDaemon(true);
        return thread;
    }, new ThreadPoolExecutor.AbortPolicy());

    DownloadOnlyResources(Context suppliedContext) throws IOException {
        Context application = suppliedContext.getApplicationContext();
        context = application != null ? application : suppliedContext;
        List<File> roots = new ArrayList<>();
        add(roots, context.getFilesDir());
        add(roots, context.getCacheDir());
        File[] externalFiles = context.getExternalFilesDirs(null);
        if (externalFiles != null) for (File root : externalFiles) add(roots, root);
        File[] externalCache = context.getExternalCacheDirs();
        if (externalCache != null) for (File root : externalCache) add(roots, root);
        opener = new AndroidResourceDescriptor();
        store = new DownloadedResourceStore(new File(context.getFilesDir(),
                "mi-fitness-band-spoof/download-only"), roots);
    }

    /** Each event owns its FD; an OPENING path is never shared as a completed pin. */
    boolean capture(File file) {
        if (file == null || !file.isFile() || file.length() <= 0) return false;
        String path = file.getAbsolutePath();
        staging.protect(path);
        if (!slots.tryAcquire()) {
            CatalogHook.log("resource queue full; verified WatchFace cleanup remains protected");
            return false;
        }
        DownloadedResourceStore.Source source = null;
        SnapshotTask task = null;
        try {
            source = store.open(path, opener); // Read-only FD and metadata only; no byte copy here.
            task = new SnapshotTask(path, source);
            worker.execute(task);
            return true;
        } catch (Throwable failure) {
            if (task != null) {
                task.close();
            } else {
                closeSource(source);
                slots.release();
            }
            CatalogHook.log("resource snapshot unavailable; transfer remains blocked: "
                    + failure.getClass().getSimpleName());
            return false;
        }
    }

    /** The native method has ALREADY been short-circuited; callbacks need not await heavy I/O. */
    void blocked(String path, Runnable rejectedCallback) {
        boolean queued = path != null && !path.isEmpty() && capture(new File(path));
        dispatch(queued
                ? "已阻止传输和安装到手环；资源正在后台保留"
                : "已阻止传输和安装到手环；资源保留未能确认，请检查原下载缓存",
                rejectedCallback);
    }

    private void retain(String path, DownloadedResourceStore.Source source) {
        DownloadedResourceStore.Resource retained;
        try {
            retained = store.preserveOpened(source);
        } catch (Exception failure) {
            CatalogHook.log("resource retention unavailable: " + failure.getClass().getSimpleName());
            dispatch("写入手环已阻止；资源归档失败，请检查存储空间和原下载缓存", null);
            return;
        }
        staging.retained(path); // Only a complete verified private copy permits original cache cleanup.
        boolean published;
        try {
            DownloadedResourceExport.publish(context, retained);
            published = true;
        } catch (Exception failure) {
            published = false;
            CatalogHook.log("public export unavailable; verified private resource retained");
        }
        if (reported.add(retained.sha256)) {
            if (reported.size() > 256) {
                reported.clear();
                reported.add(retained.sha256);
            }
            dispatch(published
                    ? "表盘资源已保留到 Download/" + DownloadedResourceExport.FOLDER + "；未安装到手环"
                    : "表盘资源已保留在小米运动健康专用目录；公共导出不可用，未安装到手环", null);
        }
    }

    private final class SnapshotTask implements Runnable, AutoCloseable {
        private final String path;
        private final DownloadedResourceStore.Source source;
        private final AtomicBoolean closed = new AtomicBoolean();
        SnapshotTask(String path, DownloadedResourceStore.Source source) {
            this.path = path;
            this.source = source;
        }
        @Override public void run() {
            try {
                if (!closed.get()) retain(path, source);
            } finally {
                close();
            }
        }
        @Override public void close() {
            if (closed.compareAndSet(false, true)) {
                try {
                    closeSource(source);
                } finally {
                    slots.release();
                }
            }
        }
    }

    private static void closeSource(DownloadedResourceStore.Source source) {
        if (source == null) return;
        try { source.close(); }
        catch (Throwable failure) {
            CatalogHook.log("resource close failed: " + failure.getClass().getSimpleName());
            // Never reopen a transfer, stop queue draining or lose a permit because closing failed.
        }
    }

    private void dispatch(String message, Runnable callback) {
        main.post(() -> {
            try {
                if (callback != null) callback.run();
            } catch (Throwable failure) {
                CatalogHook.log("blocked-install callback unavailable: " + failure.getClass().getSimpleName());
            }
            try { Toast.makeText(context, message, Toast.LENGTH_LONG).show(); }
            catch (RuntimeException ignored) { /* Diagnostics never reopen the original method. */ }
        });
    }

    boolean blocksCleanup(String path) { return staging.blocksCleanup(path); }

    @Override public void close() {
        for (Runnable queued : worker.shutdownNow()) {
            if (queued instanceof SnapshotTask task) task.close();
        }
    }

    private static void add(List<File> roots, File file) {
        if (file != null) roots.add(file);
    }
}
