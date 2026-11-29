package io.github.mifitness.bandspoof;

import android.content.Context;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Preserves asset sourceURL/sync flag while routing only verified derived scripts to a file loader. */
final class AssetBundleHooks {
    static void install(ClassLoader loader, BundleFilePatcher patcher, ModelPolicy policy, HookEngine engine) {
        try {
            Class<?> owner = Class.forName("com.facebook.react.bridge.JSBundleLoader", false, loader);
            Method asset = owner.getDeclaredMethod("createAssetLoader", Context.class, String.class, boolean.class);
            Method file = owner.getDeclaredMethod("createFileLoader", String.class, String.class, boolean.class);
            if (!Modifier.isStatic(asset.getModifiers()) || !Modifier.isStatic(file.getModifiers())
                    || asset.getReturnType() != owner || file.getReturnType() != owner) {
                throw new NoSuchMethodException("Unexpected bundle factory contract");
            }
            asset.setAccessible(true);
            file.setAccessible(true);
            engine.hook(asset, new HookCallback() {
                @Override protected void afterHookedMethod(HookCall call) {
                    AssetFactoryTrace.Call trace = null;
                    String outcome = "ORIGINAL_RESULT_REJECTED";
                    try {
                        try { trace = AssetFactoryTrace.INSTANCE.enter(); } catch (Throwable ignored) { }
                        if (call.hasThrowable()) {
                            outcome = "ORIGINAL_THROWABLE";
                            return;
                        }
                        if (!owner.isInstance(call.getResult())) return;
                        if (call.args.length != 3 || !(call.args[0] instanceof Context)
                                || !(call.args[1] instanceof String) || !(call.args[2] instanceof Boolean)) {
                            outcome = "ARGUMENTS_REJECTED";
                            return;
                        }
                        try {
                            File derived = patcher.patchAsset(((Context) call.args[0]).getAssets(),
                                    (String) call.args[1], policy);
                            if (derived == null) {
                                outcome = "NO_REDIRECT";
                                return;
                            }
                            Object replacement = file.invoke(null, derived.getAbsolutePath(), call.args[1], call.args[2]);
                            if (owner.isInstance(replacement)) {
                                call.setResult(replacement);
                                outcome = "REDIRECTED";
                                ModuleLog.log("ASSET73 verified bundle factory redirected; sourceURL/sync preserved");
                            } else {
                                outcome = "FILE_FACTORY_REJECTED";
                            }
                        } catch (Throwable failure) {
                            outcome = "PATCH_ERROR";
                            ModuleLog.log("ASSET73 original factory retained: " + failure.getClass().getSimpleName());
                        }
                    } finally {
                        try {
                            if (trace != null) AssetFactoryTrace.INSTANCE.finish(trace, AssetFactoryTrace.Outcome.valueOf(outcome));
                        } catch (Throwable ignored) { }
                    }
                }
            });
            ModuleLog.log("ASSET73 exact asset/file factory bridge registered");
        } catch (Throwable failure) {
            ModuleLog.log("ASSET73 factory bridge unavailable: " + failure.getClass().getSimpleName());
        }
    }
    private AssetBundleHooks() {}
}
