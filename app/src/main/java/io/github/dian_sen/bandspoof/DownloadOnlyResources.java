package io.github.dian_sen.bandspoof;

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
    private final ScopedResourceCleanup cleanup;
    private final AtomicBoolean stopped = new AtomicBoolean();
    private final Context context;
    private final DownloadedResourceStore store;
    private final PendingExports pending;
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
        this(suppliedContext, (path, attributes) -> attributes.fileKey());
    }

    DownloadOnlyResources(Context suppliedContext, ScopedResourceCleanup.KeyReader keyReader) throws IOException {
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
        File privateArchive = new File(context.getFilesDir(), "mi-fitness-band-spoof/download-only");
        store = new DownloadedResourceStore(privateArchive, roots);
        pending = new PendingExports(privateArchive);
        List<File> cleanupRoots = new ArrayList<>();
        if (externalFiles != null) for (File root : externalFiles) {
            if (root != null) cleanupRoots.add(new File(root, "WatchFace"));
        }
        cleanup = new ScopedResourceCleanup(cleanupRoots, java.util.Collections.singletonList(privateArchive), keyReader);
    }

    /** Each event owns its FD; an OPENING path is never shared as a completed pin. */
    boolean capture(File file) { return capture(file, null); }

    private boolean capture(File file, ScopedResourceCleanup.Operation operation) {
        return capture(file, operation, 0);
    }

    private boolean capture(File file, ScopedResourceCleanup.Operation operation, long expectedBytes) {
        if (file == null || !file.isFile() || file.length() <= 0) return false;
        String path = file.getAbsolutePath();
        staging.protect(path);
        if (!slots.tryAcquire()) {
            cleanup.failed(operation, "queue-full");
            CatalogHook.log("resource queue full; verified WatchFace cleanup remains protected");
            return false;
        }
        DownloadedResourceStore.Source source = null;
        SnapshotTask task = null;
        try {
            source = store.open(path, opener); // Read-only FD and metadata only; no byte copy here.
            if (expectedBytes > 0 && source.bytes != expectedBytes) throw new IOException("Download length changed");
            task = new SnapshotTask(path, source, operation);
            worker.execute(task);
            return true;
        } catch (Throwable failure) {
            cleanup.failed(operation, "snapshot-unavailable");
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
        ScopedResourceCleanup.Operation operation = cleanup.blocked(path);
        boolean queued = operation != null || (path != null && !path.isEmpty() && capture(new File(path)));
        if (operation != null) scheduleCleanup(operation);
        else cleanup.failedForPath(path, "blocked-resource-capture-failed");
        dispatch(queued
                ? "已阻止传输和安装到手环；资源正在后台保留"
                : "已阻止传输和安装到手环；资源保留未能确认，请检查原下载缓存",
                rejectedCallback);
    }

    Object beginDownload(String path, File extractionCandidate) {
        if (extractionCandidate == null) return null;
        ScopedResourceCleanup.Operation operation = cleanup.begin(new File(path), extractionCandidate);
        if (operation != null) {
            staging.protect(path);
            staging.protect(extractionCandidate.getPath());
        }
        return operation;
    }

    void completedDownload(Object token, String path, int status, double bytes) {
        ScopedResourceCleanup.Operation operation = operation(token);
        File file = new File(path);
        if (!WatchFaceDownloadPaths.completed(status, bytes) || bytes != Math.rint(bytes)
                || file.length() != (long) bytes) {
            cleanup.failed(operation, "completion-unverified");
            return;
        }
        if (operation != null) {
            if (!cleanup.claimCopy(operation, file)) {
                cleanup.failed(operation, "duplicate-or-superseded");
                return;
            }
            // Permission to remove originals is independent of pinning this successful download.
            if (!cleanup.completed(operation, status, bytes)) {
                CatalogHook.log("EXPORT81 copy-only generation=" + operation.generation());
            }
        }
        if (!capture(file, operation, (long) bytes)) cleanup.failed(operation, "capture-rejected");
    }

    void downloadDelivered(Object token, boolean success) {
        ScopedResourceCleanup.Operation operation = operation(token);
        if (success) cleanup.delivered(operation);
        else cleanup.failed(operation, "original-promise-failed");
        scheduleCleanup(operation);
    }

    void failedDownload(Object token) { cleanup.failed(operation(token), "download-failed"); }

    /** Optional read-only bridge observer; never changes unzip arguments or success. */
    Object beforeUnzip(String archive, String target) { return cleanup.beforeUnzip(archive, target); }

    /** True means the original success resolve was delivered without throwing. */
    void unzipCompleted(Object token, boolean success) {
        if (token instanceof ScopedResourceCleanup.CachedUnzip cached) {
            File archive = cleanup.cachedSource(cached, success);
            if (archive != null && capture(archive, null)) CatalogHook.log("EXPORT81 cached ZIP queued");
            return;
        }
        ScopedResourceCleanup.Operation operation = cleanup.unzipCompleted(token, success);
        scheduleCleanup(operation);
    }

    /** Records exact native path evidence. The existing guard blocked(path) schedules cleanup only after pinning it. */
    void observeBlockedPath(String path) { cleanup.blocked(path); }

    /** Invoked only after the exact prepare packet has already been blocked by a mandatory guard. */
    void blockedPreparation(String did, String faceId, long bytes) {
        ScopedResourceCleanup.Operation operation = cleanup.notePreparation(did, faceId, bytes);
        if (operation == null) CatalogHook.log("CLEANUP80 prepare unmatched; originals preserved");
        else scheduleCleanup(operation);
    }

    private static ScopedResourceCleanup.Operation operation(Object token) {
        return token instanceof ScopedResourceCleanup.Operation op ? op : null;
    }

    private void scheduleCleanup(ScopedResourceCleanup.Operation operation) {
        if (operation == null) return;
        try { worker.execute(() -> clean(operation)); }
        catch (Throwable failure) { cleanup.failed(operation, "cleanup-queue-unavailable"); }
    }

    private void clean(ScopedResourceCleanup.Operation operation) {
        if (stopped.get()) { cleanup.failed(operation, "shutdown"); return; }
        if (operation == null) return;
        if (cleanup.matchPreparation(operation)) {
            CatalogHook.log("CLEANUP80 prepare matched generation=" + operation.generation());
        }
        if (cleanup.clean(operation)) {
            // Release only this operation's leases; failed captures of the same path still hold theirs.
            if (!operation.archiveExisted) staging.retained(operation.archive.toString());
            if (operation.target != null && !operation.targetExisted) staging.retained(operation.target.toString());
            CatalogHook.log("resource cleanup generation=" + operation.generation() + " verified=true");
        }
    }

    private void retain(String path, DownloadedResourceStore.Source source,
                        ScopedResourceCleanup.Operation operation) {
        DownloadedResourceStore.Resource retained;
        try {
            retained = store.preserveOpened(source);
        } catch (Exception failure) {
            cleanup.failed(operation, "retention-failed");
            CatalogHook.log("resource retention unavailable: " + failure.getClass().getSimpleName());
            dispatch("写入手环已阻止；资源归档失败，请检查存储空间和原下载缓存", null);
            return;
        }
        boolean queued = pending.record(retained);
        boolean published = publish(retained);
        if (published) {
            // A successful copy must not release the source of a failed or superseded operation.
            if (operation == null || cleanup.exported(operation, retained)) {
                staging.retained(path);
                clean(operation);
            }
        } else {
            cleanup.failed(operation, "public-export-failed");
            CatalogHook.log("EXPORT81 private copy retained pending=" + queued);
        }
        String notice = retained.sha256 + ":" + published;
        if (reported.add(notice)) {
            if (reported.size() > 256) {
                reported.clear();
                reported.add(notice);
            }
            dispatch(published
                    ? "表盘资源已保留到 Download/" + DownloadedResourceExport.FOLDER + "；未安装到手环"
                    : "表盘资源已保留在小米运动健康专用目录；公共导出不可用，未安装到手环", null);
        }
    }

    private boolean publish(DownloadedResourceStore.Resource resource) {
        if (stopped.get()) return false;
        try {
            DownloadedResourceExport.publish(context, resource);
        } catch (IOException | RuntimeException failure) {
            CatalogHook.log("EXPORT81 publication failed type=" + failure.getClass().getSimpleName());
            return false;
        }
        pending.published(resource);
        CatalogHook.log("resource export closed-readback-published sha256=" + resource.sha256);
        return true;
    }

    /** Invoked only after guard activation. Recovery never receives a cleanup token or original path. */
    void recoverExports() {
        try {
            worker.execute(() -> pending.recover(resource -> {
                if (publish(resource)) CatalogHook.log("EXPORT81 pending copy recovered");
            }, stopped));
        } catch (RuntimeException failure) {
            CatalogHook.log("EXPORT81 recovery deferred");
        }
    }

    private final class SnapshotTask implements Runnable, AutoCloseable {
        private final String path;
        private final DownloadedResourceStore.Source source;
        private final ScopedResourceCleanup.Operation operation;
        private final AtomicBoolean closed = new AtomicBoolean();
        SnapshotTask(String path, DownloadedResourceStore.Source source, ScopedResourceCleanup.Operation operation) {
            this.path = path;
            this.source = source;
            this.operation = operation;
        }
        @Override public void run() {
            try {
                if (!closed.get() && !stopped.get()) retain(path, source, operation);
                else cleanup.failed(operation, "shutdown");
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
        stopped.set(true);
        cleanup.close();
        for (Runnable queued : worker.shutdownNow()) {
            if (queued instanceof SnapshotTask task) task.close();
        }
    }

    private static void add(List<File> roots, File file) {
        if (file != null) roots.add(file);
    }
}
