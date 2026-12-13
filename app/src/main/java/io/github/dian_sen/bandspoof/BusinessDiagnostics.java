package io.github.dian_sen.bandspoof;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicBoolean;

/** Optional read-only receiver on an existing RNFS existence check, never a file writer. */
public final class BusinessDiagnostics {
    private static final AtomicBoolean READY = new AtomicBoolean();
    private static final BusinessTrace TRACE = new BusinessTrace(ModuleLog::log);
    private static final RequestCallTrace REQUEST_TRACE = new RequestCallTrace(ModuleLog::log);
    private static final CatalogReadTrace CATALOG_TRACE = new CatalogReadTrace(ModuleLog::log);
    private static final CommonRequestTrace COMMON_TRACE = new CommonRequestTrace(ModuleLog::log);
    private static ClassLoader installedLoader;

    public static synchronized boolean install(ClassLoader loader, HookEngine engine) {
        if (loader == null || engine == null) return failed(new IllegalArgumentException());
        if (READY.get()) return installedLoader == loader;
        try {
            Class<?> owner = Class.forName("com.rnfs.RNFSManager", false, loader);
            Class<?> promise = Class.forName("com.facebook.react.bridge.Promise", false, loader);
            Method exists = owner.getDeclaredMethod("exists", String.class, promise);
            int flags = exists.getModifiers();
            if (exists.getReturnType() != void.class || !Modifier.isPublic(flags)
                    || Modifier.isStatic(flags) || Modifier.isAbstract(flags) || Modifier.isNative(flags))
                throw new NoSuchMethodException();
            try (HookRegistration registration = new HookRegistration()) {
                HookCallback.Unhook undo = engine.hook(exists, new HookCallback() {
                    @Override protected void beforeHookedMethod(HookCall call) {
                        if (!READY.get()) return;
                        try {
                            // Only parse the already supplied path. Never touch the original Promise,
                            // args, result, exception, filesystem or returned existence value.
                            if (call.args.length == 2) {
                                TRACE.observe(call.args[0]);
                                REQUEST_TRACE.observe(call.args[0]);
                                CATALOG_TRACE.observe(call.args[0]);
                                COMMON_TRACE.observe(call.args[0]);
                            }
                        } catch (Throwable ignored) {
                            // Metadata failure is never permission to disturb a normal RNFS call.
                        }
                    }
                });
                if (undo == null) throw new IllegalStateException();
                registration.add(undo::unhook);
                registration.commit();
                installedLoader = loader;
                READY.set(true);
                return true;
            }
        } catch (Throwable unavailable) {
            // Optional failure cannot reset or bypass any of the 18 installation guards.
            return failed(unavailable);
        }
    }

    private static boolean failed(Throwable failure) {
        try {
            String type = failure.getClass().getName();
            if (type.length() > 180 || !type.matches("[A-Za-z0-9_.$]+")) type = "Throwable";
            ModuleLog.log("BusinessDiagnostics ready=false class=" + type);
        } catch (Throwable ignored) {
            // Never echo an exception message, path, marker, token or response.
        }
        return false;
    }

    public static boolean ready() { return READY.get(); }

    private BusinessDiagnostics() {}
}
