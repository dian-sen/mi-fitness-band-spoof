package io.github.dian_sen.bandspoof;

import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

/** Observes the actual RNFS completion without altering HTTP, access checks or download options. */
final class ReactDownloadObserver {
    final Method download;
    final Method unlink;
    private final Class<?> readableMap;
    private final Class<?> promise;
    private final Method hasKey;
    private final Method getString;
    private final Method getInt;
    private final Method getDouble;
    private final Method resolve;
    private final WatchFaceDownloadPaths paths;
    private final DownloadOnlyResources resources;

    ReactDownloadObserver(Context context, ClassLoader loader, DownloadOnlyResources resources)
            throws ReflectiveOperationException, IOException {
        this.resources = resources;
        readableMap = Class.forName("com.facebook.react.bridge.ReadableMap", false, loader);
        promise = Class.forName("com.facebook.react.bridge.Promise", false, loader);
        if (!promise.isInterface() || !Modifier.isPublic(promise.getModifiers())) {
            throw new IllegalStateException("Unexpected target Promise interface");
        }
        Class<?> manager = Class.forName("com.rnfs.RNFSManager", false, loader);
        download = concrete(manager.getDeclaredMethod("downloadFile", readableMap, promise));
        unlink = concrete(manager.getDeclaredMethod("unlink", String.class, promise));
        hasKey = required(readableMap.getMethod("hasKey", String.class), boolean.class);
        getString = required(readableMap.getMethod("getString", String.class), String.class);
        getInt = required(readableMap.getMethod("getInt", String.class), int.class);
        getDouble = required(readableMap.getMethod("getDouble", String.class), double.class);
        resolve = required(promise.getMethod("resolve", Object.class), void.class);
        List<File> roots = new ArrayList<>();
        File[] external = context.getExternalFilesDirs(null);
        if (external != null) {
            for (File root : external) if (root != null) roots.add(new File(root, "WatchFace"));
        }
        if (roots.isEmpty()) throw new IOException("No owned WatchFace storage available");
        paths = new WatchFaceDownloadPaths(roots);
    }

    void beforeDownload(HookCall param) throws ReflectiveOperationException {
        Object options = param.args[0];
        Object originalPromise = param.args[1];
        if (!readableMap.isInstance(options) || !promise.isInstance(originalPromise)
                || !Boolean.TRUE.equals(hasKey.invoke(options, "toFile"))) return;
        String path = (String) getString.invoke(options, "toFile");
        if (!paths.contains(path)) return;
        try { DiagnosticTrace.INSTANCE.fileRequest(); } catch (Throwable ignored) {}
        Object operation = resources.beginDownload(path, paths.extractionCandidate(path));
        try {
            param.args[1] = Proxy.newProxyInstance(promise.getClassLoader(), new Class<?>[] {promise},
                    (proxy, method, args) -> {
                boolean completion = method.getName().equals("resolve") && args != null && args.length == 1;
                if (completion) completed(path, operation, args[0]);
                else if (method.getName().equals("reject")) resources.failedDownload(operation);
                try {
                    Object returned = method.invoke(originalPromise, args);
                    if (completion) resources.downloadDelivered(operation, true);
                    return returned;
                } catch (InvocationTargetException failure) {
                    if (completion) resources.downloadDelivered(operation, false);
                    throw failure.getCause();
                }
            });
        } catch (Throwable failure) {
            resources.failedDownload(operation);
            // Preserve the real callback if observation cannot be installed.
        }
    }

    void beforeUnlink(HookCall param) throws ReflectiveOperationException {
        String path = (String) param.args[0];
        if (!paths.contains(path) || !resources.blocksCleanup(path)) return;
        // This is only pending/failed WatchFace cache cleanup, not installation success.
        param.setResult(null);
        if (promise.isInstance(param.args[1])) resolve.invoke(param.args[1], new Object[] {null});
    }

    private void completed(String path, Object operation, Object result) {
        try {
            if (!readableMap.isInstance(result)
                    || !Boolean.TRUE.equals(hasKey.invoke(result, "statusCode"))
                    || !Boolean.TRUE.equals(hasKey.invoke(result, "bytesWritten"))) {
                resources.failedDownload(operation);
                return;
            }
            int status = (Integer) getInt.invoke(result, "statusCode");
            double bytes = (Double) getDouble.invoke(result, "bytesWritten");
            File file = new File(path);
            boolean complete = WatchFaceDownloadPaths.completed(status, bytes)
                    && bytes == Math.rint(bytes) && file.length() == (long) bytes && paths.contains(path);
            try { DiagnosticTrace.INSTANCE.fileResult(status, complete); } catch (Throwable ignored) {}
            if (complete) {
                resources.completedDownload(operation, path, status, bytes);
            } else resources.failedDownload(operation);
        } catch (Throwable failure) {
            resources.failedDownload(operation);
            try { DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.FILE_RESULT, failure); } catch (Throwable ignored) {}
            CatalogHook.log("download observation failed; original completion retained: "
                    + failure.getClass().getSimpleName());
        }
    }

    static Method concrete(Method method) throws NoSuchMethodException {
        required(method, void.class);
        if (Modifier.isAbstract(method.getModifiers()) || Modifier.isNative(method.getModifiers())
                || method.isBridge() || method.isSynthetic()) {
            throw new NoSuchMethodException("RNFS method has no verified Java body");
        }
        method.setAccessible(true);
        return method;
    }

    static Method required(Method method, Class<?> result) throws NoSuchMethodException {
        return NativeSignatures.instance(method, result);
    }
}
