package io.github.dian_sen.bandspoof;

import android.content.Context;
import java.io.File;
import java.lang.reflect.Method;

/** Catalog/detail read consistency; install/purchase/license/sign responses are untouched. */
final class CatalogRequestHooks {
    private CatalogRequestHooks() {}

    static void install(Context context, ClassLoader loader, ModelPolicy policy, HookEngine engine)
            throws java.io.IOException {
        install(context, loader, policy, engine, true);
    }

    static void install(Context context, ClassLoader loader, ModelPolicy policy, HookEngine engine,
                        boolean catalogFor361) throws java.io.IOException {
        try {
            BundleFilePatcher patcher = new BundleFilePatcher(context, catalogFor361);
            hookBundleLoader(loader, "com.facebook.react.bridge.CatalystInstanceImpl", patcher, policy, engine);
            hookBundleLoader(loader, "com.facebook.yrn.cxx.bridge.YRNCatalystInstanceImpl",
                    patcher, policy, engine);
            AssetBundleHooks.install(loader, patcher, policy, engine);
        } catch (Throwable failure) {
            ModuleLog.log("Bundle patch storage unavailable: " + failure.getClass().getSimpleName());
        }
        // Read APIs do not depend on RN classes, bundle storage, or an asset factory.
        NativeCatalogHooks.install(name -> Class.forName(name, false, loader), policy, engine);
    }

    private static void hookBundleLoader(ClassLoader loader, String name, BundleFilePatcher patcher,
                                         ModelPolicy policy, HookEngine engine) {
        try {
            Class<?> owner = Class.forName(name, false, loader);
            Method method = NativeSignatures.hook(owner, void.class, "loadScriptFromFile",
                    String.class, String.class, boolean.class);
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

}
