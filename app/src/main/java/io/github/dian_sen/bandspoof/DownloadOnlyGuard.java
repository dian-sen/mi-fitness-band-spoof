package io.github.dian_sen.bandspoof;

import android.content.Context;
import java.io.File;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;
/** All verified write/preparation gates must be installed before catalogue spoofing can start. */
final class DownloadOnlyGuard {
    private static final String EDIT_SCOPE = "MiFitnessCatalogModel:face-edit-scope";
    private final AtomicBoolean active = new AtomicBoolean();
    private final FaceEditContext faceEditing = new FaceEditContext();
    private final HookEngine engine;
    private final NativeGuardContract contract;
    private final DownloadOnlyResources resources;
    private final ReactDownloadObserver downloads;

    private DownloadOnlyGuard(Context context, ClassLoader loader, HookEngine engine) throws Exception {
        if (engine == null) throw new IllegalArgumentException("No hook engine");
        this.engine = engine;
        try { DiagnosticTrace.INSTANCE.guardPhase(DiagnosticTrace.GuardPhase.CONTRACT); }
        catch (Throwable ignored) {}
        NativeGuardContract.Detection detected = NativeGuardContract.detect(loader);
        if (detected.contract == null) {
            throw new NoSuchMethodException("No unique complete protection contract; matches="
                    + detected.matches + " probeError=" + detected.error);
        }
        contract = detected.contract;
        CatalogHook.log("Protection contract verified from signatures: " + contract.wire);
        try { DiagnosticTrace.INSTANCE.guardPhase(DiagnosticTrace.GuardPhase.RESOURCES); }
        catch (Throwable ignored) {}
        resources = new DownloadOnlyResources(context);
        try {
            try { DiagnosticTrace.INSTANCE.guardPhase(DiagnosticTrace.GuardPhase.RNFS); }
            catch (Throwable ignored) {}
            downloads = new ReactDownloadObserver(context, loader, resources);
        } catch (Exception | LinkageError failure) {
            resources.close();
            throw failure;
        }
    }

    static boolean install(Context context, ClassLoader loader, HookEngine engine) {
        DownloadOnlyGuard guard = null;
        try (HookRegistration registration = new HookRegistration()) {
            guard = new DownloadOnlyGuard(context, loader, engine);
            try { DiagnosticTrace.INSTANCE.guardPhase(DiagnosticTrace.GuardPhase.REGISTRATION); }
            catch (Throwable ignored) {}
            guard.register(registration);
            registration.commit(NativeGuardContract.REGISTRATIONS);
            guard.active.set(true);
            ResourceCleanupHooks.install(loader, engine, guard.resources);
            try {
                DiagnosticTrace.INSTANCE.guardPhase(DiagnosticTrace.GuardPhase.ACTIVE);
                DiagnosticTrace.INSTANCE.guards(true);
            } catch (Throwable ignored) {}
            CatalogHook.log("download-only: 18 verified guards/observers active before spoofing");
            guard.resources.recoverExports();
            return true;
        } catch (Throwable failure) {
            if (guard != null) {
                guard.active.set(false);
                guard.resources.close();
            }
            CatalogHook.log("download-only unavailable; catalogue spoofing NOT installed: "
                    + failure.getClass().getSimpleName());
            try {
                DiagnosticTrace.INSTANCE.guards(false);
                DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.GUARD_REGISTER, failure);
            } catch (Throwable ignored) {}
            return false;
        }
    }

    private void register(HookRegistration registration) {
        // These methods synchronously call sendFile. Never suppress generic gallery type 3 globally.
        editContext(registration, contract.editImages);
        editContext(registration, contract.editFont);
        before(registration, contract.sendFile, true, -1, param -> {
            if (!WatchFaceTransferPolicy.blocksFile((Integer) param.args[1], (Integer) param.args[2],
                    faceEditing.active())) return;
            param.setResult(-1);
            reject((String) param.args[3], contract.fileFinish, param.args[5], did(param), -1);
        });
        // Both structured prepare and the separate raw RN bridge must be checked.
        before(registration, contract.callPacket, true, -1, param -> {
            Object packet = param.args[1];
            if (!WatchFaceTransferPolicy.blocksPacket(contract.packetType.getInt(packet),
                    contract.packetId.getInt(packet))) return;
            param.setResult(-1);
            observePreparation(packet, did(param));
            reject(null, contract.packetError, param.args[3], did(param),
                    contract.packetType.getInt(packet), -1);
        });
        before(registration, contract.callRaw, true, -1, param -> {
            int channel = (Integer) param.args[1];
            if (channel != 101) return;
            boolean block;
            Object packet = null;
            try {
                packet = contract.parsePacket.invoke(null, (byte[]) param.args[2]);
                int type = contract.packetType.getInt(packet);
                int id = contract.packetId.getInt(packet);
                block = type <= 0 || id <= 0 || WatchFaceTransferPolicy.blocksPacket(type, id);
            } catch (Throwable invalidPacket) {
                block = true;
                CatalogHook.log("download-only: unclassified protected packet rejected");
            }
            if (!block) return;
            param.setResult(-1);
            observePreparation(packet, did(param));
            reject(null, contract.packetError, param.args[4], did(param), channel, -1);
        });
        // Huami has a local SDK implementation AND an IPC proxy (transaction 49).
        stopSkin(registration, contract.huamiLocal, contract.huamiStop);
        stopSkin(registration, contract.huamiIpc, contract.huamiStop);
        stopSkin(registration, contract.huamiCaller, contract.sdkStop);
        before(registration, contract.huamiRn, true, null, param -> {
            param.setResult(null);
            reject((String) param.args[0], contract.reactCallback, param.args[1],
                    (Object) new Object[] {-1});
        });
        stopController(registration, contract.preBle, true);
        stopController(registration, contract.preHm, true);
        stopController(registration, contract.installBle, false);
        stopController(registration, contract.installHm, false);
        after(registration, contract.pathBase, param -> {
            if (!param.hasThrowable() && param.getResult() instanceof File file) resources.capture(file);
        });
        after(registration, contract.pathV2, param -> {
            if (!param.hasThrowable() && param.getResult() instanceof File file) resources.capture(file);
        });
        before(registration, contract.deleteCache, true, contract.unit, param -> {
            // Return the target app's Unit, not null or a fabricated install success.
            param.setResult(contract.unit);
        });
        before(registration, downloads.download, false, null, downloads::beforeDownload);
        before(registration, downloads.unlink, false, null, downloads::beforeUnlink);
    }

    private void editContext(HookRegistration registration, Method method) {
        HookCallback.Unhook handle = engine.hook(method,
                new HookCallback(HookCallback.PRIORITY_HIGHEST) {
                    @Override protected void beforeHookedMethod(HookCall param) {
                        if (!active.get()) return;
                        FaceEditContext.Scope scope = null;
                        try {
                            scope = faceEditing.enter();
                            param.setObjectExtra(EDIT_SCOPE, scope);
                        } catch (Throwable failure) {
                            if (scope != null) {
                                try { scope.close(); } catch (Throwable ignored) {}
                            }
                            param.setResult(null); // A failed scope must not allow an unclassified edit send.
                            CatalogHook.log("download-only: edit scope unavailable; edit call blocked");
                        }
                    }

                    @Override protected void afterHookedMethod(HookCall param) {
                        try {
                            Object value = param.getObjectExtra(EDIT_SCOPE);
                            if (value instanceof FaceEditContext.Scope scope) scope.close();
                        } catch (Throwable failure) {
                            CatalogHook.log("download-only: edit scope cleanup failed: "
                                    + failure.getClass().getSimpleName());
                        }
                    }
                });
        registration.add(handle::unhook);
    }

    private void stopSkin(HookRegistration registration, Method method, Method callback) {
        before(registration, method, true, null, param -> {
            param.setResult(null);
            reject((String) param.args[0], callback, param.args[1], -1);
        });
    }

    private void stopController(HookRegistration registration, Method method, boolean preparation) {
        before(registration, method, true, null, param -> {
            param.setResult(null); // MUST precede resource I/O, callbacks and diagnostics.
            if (preparation) {
                reject((String) param.args[1], contract.prepared, param.args[8], false, -1, null);
            } else {
                reject((String) param.args[0], contract.pushFinish, param.args[3], false, -1);
            }
        });
    }

    private void reject(String path, Method method, Object callback, Object... values) {
        resources.blocked(path, () -> {
            if (callback == null) return;
            try {
                method.invoke(callback, values);
            } catch (Throwable failure) {
                CatalogHook.log("download-only rejection callback failed; transfer remains blocked: "
                        + failure.getClass().getSimpleName());
            }
        });
    }

    private void observePreparation(Object packet, String did) {
        try {
            PrepareResourceIdentity identity = PrepareResourceIdentity.from(packet);
            if (identity != null) resources.blockedPreparation(did, identity.faceId, identity.bytes);
        } catch (Throwable ignored) { /* Cleanup never changes the protection result. */ }
    }

    private String did(HookCall param) {
        if (param.args[0] instanceof String value) return value;
        try {
            Object manager = contract.deviceManager.get(param.thisObject);
            Object model = contract.currentDevice.invoke(manager);
            Object value = contract.getDid.invoke(model);
            return value instanceof String ? (String) value : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private void before(HookRegistration registration, Method method, boolean safety,
                        Object rejectedResult, Action action) {
        HookCallback.Unhook handle = engine.hook(method,
                new HookCallback(HookCallback.PRIORITY_HIGHEST) {
                    @Override protected void beforeHookedMethod(HookCall param) {
                        if (!active.get()) return;
                        try {
                            action.run(param);
                            if (safety && param.returnsEarly() && !method.equals(contract.deleteCache)) {
                                try { DiagnosticTrace.INSTANCE.blocked(method); } catch (Throwable ignored) {}
                            }
                        } catch (Throwable failure) {
                            // Xposed resets results when a callback throws; contain failures inside this hook.
                            if (safety) param.setResult(rejectedResult);
                            try {
                                DiagnosticTrace.INSTANCE.failure(DiagnosticTrace.Event.BLOCKED, failure);
                                if (safety) DiagnosticTrace.INSTANCE.blocked(method);
                            } catch (Throwable ignored) {}
                            CatalogHook.log("download-only hook error"
                                    + (safety ? "; original remains blocked: " : "; original retained: ")
                                    + failure.getClass().getSimpleName());
                        }
                    }
                });
        registration.add(handle::unhook);
    }

    private void after(HookRegistration registration, Method method, Action action) {
        HookCallback.Unhook handle = engine.hook(method,
                new HookCallback(HookCallback.PRIORITY_HIGHEST) {
                    @Override protected void afterHookedMethod(HookCall param) {
                        if (!active.get()) return;
                        try {
                            action.run(param);
                        } catch (Throwable failure) {
                            CatalogHook.log("download-only cache observation failed: "
                                    + failure.getClass().getSimpleName());
                        }
                    }
                });
        registration.add(handle::unhook);
    }

    @FunctionalInterface private interface Action {
        void run(HookCall param) throws Throwable;
    }


}
