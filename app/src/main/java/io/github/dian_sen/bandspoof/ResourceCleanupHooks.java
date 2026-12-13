package io.github.dian_sen.bandspoof;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;

/** Optional observation only. Installed after the mandatory protection transaction commits. */
final class ResourceCleanupHooks {
    private static final String STATE = "MiFitnessCatalogModel:unzip80";
    interface Events {
        Object before(String archive, String target);
        void completed(Object token, boolean deliveredSuccess);
    }
    static void install(ClassLoader loader, HookEngine engine, DownloadOnlyResources resources) {
        try {
            Class<?> promise = Class.forName("com.facebook.react.bridge.Promise", false, loader);
            Class<?> bridge = Class.forName("com.xiaomi.wearable.yrn.modules.CommonBridgeModule", false, loader);
            install(engine, bridge, promise, new Events() {
                public Object before(String archive, String target) { return resources.beforeUnzip(archive, target); }
                public void completed(Object token, boolean success) { resources.unzipCompleted(token, success); }
            });
            CatalogHook.log("CLEANUP80 unzip observer ready");
        } catch (Throwable unavailable) {
            try { CatalogHook.log("CLEANUP80 unzip observer unavailable; originals preserved"); } catch (Throwable ignored) {}
        }
    }
    static void install(HookEngine engine, Class<?> bridge, Class<?> promise, Events events) throws Exception {
        if (!promise.isInterface() || !Modifier.isPublic(promise.getModifiers())) throw new NoSuchMethodException("Promise interface");
        NativeSignatures.instance(promise.getMethod("resolve", Object.class), void.class);
        Method unzip = NativeSignatures.hook(bridge, void.class, "unzip", String.class, String.class, promise);
        HookCallback.Unhook handle = engine.hook(unzip, new HookCallback() {
            @Override protected void beforeHookedMethod(HookCall call) {
                if (call.returnsEarly() || !(call.args[0] instanceof String archive)
                        || !(call.args[1] instanceof String target) || !promise.isInstance(call.args[2])) return;
                Object token = null;
                try {
                    token = events.before(archive, target);
                    if (token == null) return;
                    Completion completion = new Completion(events, token);
                    Object wrapped = wrap(promise, call.args[2], completion);
                    call.setObjectExtra(STATE, completion);
                    call.args[2] = wrapped;
                } catch (Throwable ignored) { if (token != null) ResourceCleanupHooks.notify(events, token, false); }
            }
            @Override protected void afterHookedMethod(HookCall call) {
                try {
                    if (call.getObjectExtra(STATE) instanceof Completion completion) {
                        // This reviewed bridge synchronously resolves before returning. Body failure or no
                        // resolve leaves no successful operation; never infer success from a void return.
                        completion.bodyCompleted(!call.hasThrowable());
                    }
                } catch (Throwable ignored) {}
            }
        });
        if (handle == null) throw new IllegalStateException("Missing unzip hook handle");
    }
    static final class Completion {
        final Events events; final Object token; final AtomicBoolean seen = new AtomicBoolean();
        private boolean deliveredSuccess;
        private boolean bodyFinished;
        Completion(Events events, Object token) { this.events = events; this.token = token; }
        synchronized void finish(boolean success) {
            boolean first = seen.compareAndSet(false, true);
            deliveredSuccess = first && success && !bodyFinished;
            if (!deliveredSuccess) ResourceCleanupHooks.notify(events, token, false);
        }
        synchronized void bodyCompleted(boolean success) {
            if (bodyFinished) { ResourceCleanupHooks.notify(events, token, false); return; }
            bodyFinished = true;
            ResourceCleanupHooks.notify(events, token, success && seen.get() && deliveredSuccess);
        }
    }
    static Object wrap(Class<?> promise, Object original, Completion completion) {
        return Proxy.newProxyInstance(promise.getClassLoader(), new Class<?>[]{promise}, (proxy, method, args) -> {
            boolean resolve = method.getName().equals("resolve") && args != null && args.length == 1;
            boolean reject = method.getName().equals("reject");
            Object result;
            try { result = method.invoke(original, args); }
            catch (InvocationTargetException failure) {
                if (resolve || reject) completion.finish(false);
                throw failure.getCause();
            } catch (Throwable failure) {
                if (resolve || reject) completion.finish(false);
                throw failure;
            }
            if (resolve || reject) completion.finish(resolve && Boolean.TRUE.equals(args[0]));
            return result;
        });
    }
    private static void notify(Events events, Object token, boolean success) {
        try { events.completed(token, success); } catch (Throwable ignored) {}
    }
    private ResourceCleanupHooks() {}
}
