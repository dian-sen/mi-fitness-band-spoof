package io.github.mifitness.bandspoof;

import android.content.Context;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
/** All verified write/preparation gates must be installed before catalogue spoofing can start. */
final class DownloadOnlyGuard {
    private static final String EDIT_SCOPE = "MiFitnessCatalogModel:face-edit-scope";
    private final AtomicBoolean active = new AtomicBoolean();
    private final FaceEditContext faceEditing = new FaceEditContext();
    private final HookEngine engine;
    private final Contract contract;
    private final DownloadOnlyResources resources;
    private final ReactDownloadObserver downloads;

    private DownloadOnlyGuard(Context context, ClassLoader loader, ConfigContract.WireProfile wire,
                              HookEngine engine) throws Exception {
        if (wire == null) throw new IllegalArgumentException("No verified wire profile");
        if (engine == null) throw new IllegalArgumentException("No hook engine");
        this.engine = engine;
        try { DiagnosticTrace.INSTANCE.guardPhase(DiagnosticTrace.GuardPhase.CONTRACT); }
        catch (Throwable ignored) {}
        contract = new Contract(loader, wire);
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

    static boolean install(Context context, ClassLoader loader, ConfigContract.WireProfile wire,
                           HookEngine engine) {
        DownloadOnlyGuard guard = null;
        try (HookRegistration registration = new HookRegistration()) {
            guard = new DownloadOnlyGuard(context, loader, wire, engine);
            try { DiagnosticTrace.INSTANCE.guardPhase(DiagnosticTrace.GuardPhase.REGISTRATION); }
            catch (Throwable ignored) {}
            guard.register(registration);
            registration.commit();
            guard.active.set(true);
            try {
                DiagnosticTrace.INSTANCE.guardPhase(DiagnosticTrace.GuardPhase.ACTIVE);
                DiagnosticTrace.INSTANCE.guards(true);
            } catch (Throwable ignored) {}
            CatalogHook.log("download-only: 18 verified guards/observers active before spoofing");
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
            reject(null, contract.packetError, param.args[3], did(param),
                    contract.packetType.getInt(packet), -1);
        });
        before(registration, contract.callRaw, true, -1, param -> {
            int channel = (Integer) param.args[1];
            if (channel != 101) return;
            boolean block;
            try {
                Object packet = contract.parsePacket.invoke(null, (byte[]) param.args[2]);
                int type = contract.packetType.getInt(packet);
                int id = contract.packetId.getInt(packet);
                block = type <= 0 || id <= 0 || WatchFaceTransferPolicy.blocksPacket(type, id);
            } catch (Throwable invalidPacket) {
                block = true;
                CatalogHook.log("download-only: unclassified protected packet rejected");
            }
            if (!block) return;
            param.setResult(-1);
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

    /** Resolve the complete contract before installing ANY hook; unknown signatures fail closed. */
    private static final class Contract {
        final Method sendFile, callPacket, callRaw, parsePacket;
        final Field packetType, packetId, deviceManager;
        final Method currentDevice, getDid, fileFinish, packetError;
        final Method huamiLocal, huamiIpc, huamiCaller, huamiRn, huamiStop, sdkStop, reactCallback;
        final Method preBle, preHm, installBle, installHm, prepared, pushFinish;
        final Method pathBase, pathV2, deleteCache, editImages, editFont;
        final Object unit;

        Contract(ClassLoader loader, ConfigContract.WireProfile wire) throws ReflectiveOperationException {
            Class<?> contact = load(loader, "com.xiaomi.fitness.device.contact.DeviceContactImpl");
            Class<?> sync = load(loader, "com.xiaomi.fitness.device.contact.export.SyncStateListener");
            Class<?> onSync = load(loader, "com.xiaomi.fitness.device.contact.export.OnSyncCallback");
            Class<?> packet = load(loader, wire.packetClass);
            packetType = field(packet, "e", int.class);
            packetId = field(packet, "f", int.class);
            parsePacket = expected(packet.getDeclaredMethod(wire.parser, byte[].class), packet);
            if (!Modifier.isStatic(parsePacket.getModifiers())) {
                throw new IllegalStateException("Packet parser is not static");
            }
            sendFile = hook(contact, int.class, "sendFile", String.class, int.class, int.class,
                    String.class, int.class, sync, int.class);
            callPacket = hook(contact, int.class, "call", String.class, packet, boolean.class, onSync, int.class);
            callRaw = hook(contact, int.class, "call", String.class, int.class, byte[].class,
                    boolean.class, onSync, int.class);
            fileFinish = expected(sync.getMethod("onFinish", String.class, int.class), void.class);
            packetError = expected(onSync.getMethod("onError", String.class, int.class, int.class), void.class);
            Class<?> manager = load(loader, "com.xiaomi.fitness.device.manager.DeviceManager");
            Class<?> model = load(loader, "com.xiaomi.fitness.device.manager.DeviceModel");
            Class<?> wearableManager = load(loader,
                    "com.xiaomi.fitness.device.manager.export.WearableDeviceManager");
            if (!manager.isAssignableFrom(wearableManager)) {
                throw new IllegalStateException("Unexpected device-manager inheritance");
            }
            deviceManager = field(contact, "mWearableDeviceManager", wearableManager);
            currentDevice = expected(manager.getMethod("getCurrentDeviceModel"), model);
            getDid = expected(model.getMethod("getDid"), String.class);
            Class<?> huami = load(loader, "com.xiaomi.wearable.hm.b0");
            huamiStop = expected(huami.getMethod("onStop", int.class), void.class);
            huamiLocal = hook(load(loader, "com.xiaomi.wearable.HuamiApiImpl"), void.class,
                    "syncSkin", String.class, huami);
            huamiIpc = hook(load(loader, "com.xiaomi.wearable.hm.m$a$a"), void.class,
                    "syncSkin", String.class, huami);
            Class<?> sdk = load(loader, "com.xiaomi.hm.health.bt.sdk.ISyncSkinCallback");
            sdkStop = expected(sdk.getMethod("onStop", int.class), void.class);
            huamiCaller = hook(load(loader, "com.xiaomi.fit.device.huami.HuaMiApiCallerImpl"),
                    void.class, "syncSkin", String.class, sdk);
            Class<?> callback = load(loader, "com.facebook.react.bridge.Callback");
            reactCallback = expected(callback.getMethod("invoke", Object[].class), void.class);
            huamiRn = hook(load(loader, "com.xiaomi.wearable.yrn.modules.bluetooth.YRNHMBluetoothModule"),
                    void.class, "installWatchFace", String.class, callback);
            Class<?> function3 = load(loader, "kotlin.jvm.functions.Function3");
            prepared = expected(function3.getMethod("invoke", Object.class, Object.class, Object.class),
                    Object.class);
            Class<?> push = load(loader, "com.xiaomi.fitness.watch.face.install.FaceInstallPushCallback");
            pushFinish = expected(push.getMethod("onFinish", boolean.class, int.class), void.class);
            Class<?> ble = load(loader, "com.xiaomi.fitness.watch.face.install.FaceInstallBleImpl");
            Class<?> hm = load(loader, "com.xiaomi.fitness.watch.face.install.FaceInstallHuamiImpl");
            Class<?>[] preparation = {String.class, String.class, long.class, long.class, boolean.class,
                    String.class, String.class, Integer.class, function3};
            preBle = hook(ble, void.class, "preInstall", preparation);
            preHm = hook(hm, void.class, "preInstall", preparation);
            installBle = hook(ble, void.class, "doInstall", String.class, String.class, Integer.class, push);
            installHm = hook(hm, void.class, "doInstall", String.class, String.class, Integer.class, push);
            Class<?> base = load(loader, "com.xiaomi.fitness.watch.face.install.FaceInstallBaseImpl");
            pathBase = hook(base, File.class, "getFilePath", String.class, String.class);
            pathV2 = hook(load(loader, "com.xiaomi.fitness.watch.face.install.FaceInstallBleV2Impl"),
                    File.class, "getFilePath", String.class, String.class);
            deleteCache = hook(base, Object.class, "deleteBinFile", String.class, String.class,
                    load(loader, "kotlin.coroutines.Continuation"));
            Class<?> edit = load(loader, "com.xiaomi.fitness.watch.face.viewmodel.FaceEditViewModel");
            editImages = hook(edit, void.class, "sendImgToDevice", String.class, List.class, List.class,
                    String.class, int.class, Integer[].class);
            editFont = hook(edit, void.class, "transferFontFile", File.class, int.class);
            unit = load(loader, "kotlin.Unit").getField("INSTANCE").get(null);
            if (unit == null) throw new IllegalStateException("No target Kotlin Unit");
        }

        private static Class<?> load(ClassLoader loader, String name) throws ClassNotFoundException {
            return Class.forName(name, false, loader);
        }

        private static Method hook(Class<?> owner, Class<?> result, String name, Class<?>... arguments)
                throws NoSuchMethodException {
            Method method = expected(owner.getDeclaredMethod(name, arguments), result);
            if (Modifier.isAbstract(method.getModifiers()) || Modifier.isNative(method.getModifiers())) {
                throw new IllegalStateException("Required guard has no verified Java body");
            }
            return method;
        }

        private static Method expected(Method method, Class<?> result) {
            if (method.getReturnType() != result) throw new IllegalStateException("Unexpected guard signature");
            method.setAccessible(true);
            return method;
        }

        private static Field field(Class<?> owner, String name, Class<?> type) throws NoSuchFieldException {
            Field field = owner.getDeclaredField(name);
            if (field.getType() != type) throw new IllegalStateException("Unexpected guard field");
            field.setAccessible(true);
            return field;
        }
    }
}
