package io.github.dian_sen.bandspoof;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.util.Log;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;

/** Modern libxposed API 102 ONLY. Never invokes a Legacy Xposed API or reflection bridge. */
public final class CatalogHook extends XposedModule {
    private final AtomicBoolean attachRegistered = new AtomicBoolean();
    private final AtomicBoolean startupRead = new AtomicBoolean();
    private boolean targetProcess;

    @Override public void onModuleLoaded(XposedModuleInterface.ModuleLoadedParam param) {
        targetProcess = !param.isSystemServer()
                && ConfigContract.TARGET_PACKAGE.equals(param.getProcessName());
        ModuleLog.attach(message -> log(Log.INFO, "MiFitnessCatalogModel", message));
        if (targetProcess) {
            ModuleLog.log("Modern API 102 module loaded in target main process");
            try { DiagnosticTrace.INSTANCE.entry(true, 102); } catch (Throwable ignored) {}
        }
    }

    @Override public void onPackageReady(XposedModuleInterface.PackageReadyParam param) {
        if (!targetProcess || !param.isFirstPackage()
                || !ConfigContract.TARGET_PACKAGE.equals(param.getPackageName())) return;
        if (!attachRegistered.compareAndSet(false, true)) return;
        try {
            HookEngine engine = new ModernHookEngine(this);
            ClassLoader loader = param.getClassLoader();
            Method attach = Application.class.getDeclaredMethod("attach", Context.class);
            attach.setAccessible(true);
            engine.hook(attach, new HookCallback() {
                @Override protected void afterHookedMethod(HookCall call) {
                    if (call.hasThrowable() || !(call.args[0] instanceof Context)
                            || !startupRead.compareAndSet(false, true)) return;
                    initialize((Context) call.args[0], loader, engine);
                }
            });
            ModuleLog.log("Application.attach registered before Application creation");
        } catch (Throwable failure) {
            ModuleLog.log("Modern startup hook unavailable; keep original app: " + failure.getClass().getSimpleName());
            try { DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.ENTRY, failure); }
            catch (Throwable ignored) {}
        }
    }

    private void initialize(Context context, ClassLoader loader, HookEngine engine) {
        try {
            // Version may retain the old optional catalog choice, but never selects protection.
            boolean catalogProbe = true;
            try {
                PackageInfo info = context.getPackageManager().getPackageInfo(ConfigContract.TARGET_PACKAGE, 0);
                catalogProbe = ConfigContract.catalogProbeEnabled(info.versionName, info.versionCode);
                DiagnosticTrace.INSTANCE.version(info.versionCode,
                        ConfigContract.isKnownVersion(info.versionName, info.versionCode));
            } catch (Throwable ignored) { /* Capabilities can still be checked without version metadata. */ }
            // Framework-managed remote preferences are read-only in the target process.
            // A missing/broken service is not permission to fall back to world-readable/private files.
            SharedPreferences prefs = getRemotePreferences(ConfigContract.PREFERENCES);
            RemoteConfigSnapshot snapshot = RemoteConfigSnapshot.read(prefs.getAll());
            ModelPolicy policy = snapshot.policy;
            try { DiagnosticTrace.INSTANCE.configuration(snapshot); } catch (Throwable ignored) {}
            if (!policy.enabled) {
                ModuleLog.log("Remote configuration disabled/invalid; keep original");
                return;
            }
            if (!DownloadOnlyGuard.install(context, loader, engine)) return;
            try { PaidDownloadDiagnostics.install(loader, engine); }
            catch (Throwable failure) { ModuleLog.log("Paid observer unavailable: " + failure.getClass().getSimpleName()); }
            try {
                boolean businessReady = BusinessDiagnostics.install(loader, engine);
                ModuleLog.log("BIZDIAG69 receiverReady=" + businessReady);
            } catch (Throwable failure) {
                ModuleLog.log("Business observer unavailable: " + failure.getClass().getSimpleName());
            }
            CatalogRequestHooks.install(context, loader, policy, engine, catalogProbe);
            ModuleLog.log(policy.spoofModel
                    ? "Configuration registered: read model substitution + download-only (restart-scoped)"
                    : "Configuration registered: same-model download-only; catalog/detail model untouched");
        } catch (Throwable failure) {
            ModuleLog.log("Startup configuration failed; no model substitution: " + failure.getClass().getSimpleName());
            try { DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.CONFIG, failure); }
            catch (Throwable ignored) {}
        }
    }

    static void log(String message) { ModuleLog.log(message); }
}
