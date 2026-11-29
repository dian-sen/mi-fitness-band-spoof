package io.github.dian_sen.bandspoof;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/** Optional reads are independent: a missing detail method never disables a verified entrance. */
final class NativeCatalogHooks {
    static int install(NativeSignatures.Classes classes, ModelPolicy policy, HookEngine engine) {
        if (!policy.enabled || !policy.spoofModel) return 0;
        int installed = 0;
        for (String name : NativeCatalogModels.METHODS) {
            AtomicBoolean ready = new AtomicBoolean();
            try (HookRegistration registration = new HookRegistration()) {
                Method method = NativeCatalogModels.resolve(classes, name);
                HookCallback.Unhook handle = engine.hook(method, new HookCallback() {
                    @Override protected void beforeHookedMethod(HookCall call) {
                        if (!ready.get()) return;
                        int slot = NativeCatalogModels.modelArgument(name);
                        Object before = call.args != null && slot >= 0 && slot < call.args.length
                                ? call.args[slot] : null;
                        boolean changed = NativeCatalogModels.replace(name, call.args, policy);
                        try { DiagnosticTrace.INSTANCE.nativeRead(name,
                                DiagnosticTrace.classify(before, policy), changed); }
                        catch (Throwable ignored) { }
                        if (changed) ModuleLog.log("Native read model replaced: " + name);
                    }
                });
                registration.add(handle::unhook);
                registration.commit(1);
                ready.set(true);
                installed++;
                ModuleLog.log("Native read capability registered: " + name);
            } catch (Throwable failure) {
                ModuleLog.log("Native read capability unavailable: " + name + ": "
                        + failure.getClass().getSimpleName());
                try { DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.NATIVE_REGISTER, failure); }
                catch (Throwable ignored) { }
            }
        }
        try { DiagnosticTrace.INSTANCE.nativeGroup(installed == NativeCatalogModels.METHODS.length); }
        catch (Throwable ignored) { }
        return installed;
    }
    private NativeCatalogHooks() { }
}
