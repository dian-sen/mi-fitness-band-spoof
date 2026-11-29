package io.github.mifitness.bandspoof;

import android.content.Context;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Catalog/detail read consistency; install/purchase/license/sign responses are untouched. */
final class CatalogRequestHooks {
    private CatalogRequestHooks() {}

    static void install(Context context, ClassLoader loader, ModelPolicy policy, HookEngine engine)
            throws java.io.IOException {
        install(context, loader, policy, engine, false);
    }

    static void install(Context context, ClassLoader loader, ModelPolicy policy, HookEngine engine,
                        boolean catalogFor361) throws java.io.IOException {
        BundleFilePatcher patcher = new BundleFilePatcher(context, catalogFor361);
        hookBundleLoader(loader, "com.facebook.react.bridge.CatalystInstanceImpl", patcher, policy, engine);
        hookBundleLoader(loader, "com.facebook.yrn.cxx.bridge.YRNCatalystInstanceImpl",
                patcher, policy, engine);
        AssetBundleHooks.install(loader, patcher, policy, engine);
        if (policy.spoofModel) hookNativeReads(loader, policy, engine);
    }

    private static void hookBundleLoader(ClassLoader loader, String name, BundleFilePatcher patcher,
                                         ModelPolicy policy, HookEngine engine) {
        try {
            Class<?> owner = Class.forName(name, false, loader);
            Method method = owner.getDeclaredMethod("loadScriptFromFile", String.class, String.class,
                    boolean.class);
            method.setAccessible(true);
            engine.hook(method, new HookCallback() {
                @Override protected void beforeHookedMethod(HookCall call) {
                    if (!(call.args[0] instanceof String)) return;
                    try {
                        File patched = patcher.patchFile((String) call.args[0], policy);
                        try { DiagnosticTrace.INSTANCE.loaderHit(name.contains("YRNCatalyst"), patched != null); }
                        catch (Throwable ignored) {}
                        if (patched != null) {
                            call.args[0] = patched.getAbsolutePath();
                            ModuleLog.log("Known RN bundle redirected: " + name);
                        }
                    } catch (Throwable failure) {
                        // Only a verified derived path is replaced; the source URL and flags stay intact.
                        ModuleLog.log("Bundle kept original: " + failure.getClass().getSimpleName());
                        try { DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.RN_LOAD, failure); }
                        catch (Throwable ignored) {}
                    }
                }
            });
            ModuleLog.log("RN loader registered: " + name);
            try { DiagnosticTrace.INSTANCE.loader(name.contains("YRNCatalyst"), true); }
            catch (Throwable ignored) {}
        } catch (Throwable failure) {
            ModuleLog.log("RN loader unavailable: " + name + ": " + failure.getClass().getSimpleName());
            try {
                DiagnosticTrace.INSTANCE.loader(name.contains("YRNCatalyst"), false);
                DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.RN_REGISTER, failure);
            } catch (Throwable ignored) {}
        }
    }

    private static void hookNativeReads(ClassLoader loader, ModelPolicy policy, HookEngine engine) {
        AtomicBoolean ready = new AtomicBoolean();
        try (HookRegistration registration = new HookRegistration()) {
            Class<?> owner = Class.forName("com.xiaomi.fitness.watch.face.request.FaceApiRequestV2", false, loader);
            Class<?> fn = Class.forName("kotlin.jvm.functions.Function1", false, loader);
            // All four signatures and model slots are independently identical in the three allowlisted APKs.
            Method[] methods = {
                    exact(owner, "getFaceOperationList", int.class, String.class, String.class,
                            String.class, String.class, int.class, fn, fn),
                    exact(owner, "getFaceEntranceV4", String.class, boolean.class, int.class,
                            String.class, fn, fn),
                    exact(owner, "getFaceEntranceV2", String.class, String.class, fn, fn),
                    exact(owner, "getFaceDetail", String.class, String.class, String.class, List.class, fn, fn)
            };
            for (Method method : methods) {
                HookCallback.Unhook handle = engine.hook(method, new HookCallback() {
                    @Override protected void beforeHookedMethod(HookCall call) {
                        if (!ready.get()) return;
                        int slot = NativeCatalogModels.modelArgument(method.getName());
                        Object before = slot >= 0 && slot < call.args.length ? call.args[slot] : null;
                        boolean changed = NativeCatalogModels.replace(method.getName(), call.args, policy);
                        try { DiagnosticTrace.INSTANCE.nativeRead(method.getName(),
                                DiagnosticTrace.classify(before, policy), changed); }
                        catch (Throwable ignored) {}
                        if (changed) ModuleLog.log("Native read model replaced: " + method.getName());
                    }
                });
                registration.add(handle::unhook);
            }
            registration.commit();
            ready.set(true);
            ModuleLog.log("Native catalog + V4/V2 + detail read group registered (4)");
            try { DiagnosticTrace.INSTANCE.nativeGroup(true); } catch (Throwable ignored) {}
        } catch (Throwable failure) {
            ModuleLog.log("Native read group kept original; download protection remains: " + failure.getClass().getSimpleName());
            try {
                DiagnosticTrace.INSTANCE.nativeGroup(false);
                DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.NATIVE_REGISTER, failure);
            } catch (Throwable ignored) {}
        }
    }

    private static Method exact(Class<?> owner, String name, Class<?>... parameters) throws Exception {
        Method method = owner.getDeclaredMethod(name, parameters);
        int flags = method.getModifiers();
        if (method.getReturnType() != void.class || Modifier.isAbstract(flags)
                || Modifier.isNative(flags) || Modifier.isStatic(flags))
            throw new NoSuchMethodException("Unexpected native read contract: " + method);
        method.setAccessible(true);
        return method;
    }
}
