package io.github.dian_sen.bandspoof;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/** Exact, complete safety contracts. Version strings never choose a transport parser. */
final class NativeGuardContract {
    static final int REGISTRATIONS = 18;
    final ConfigContract.WireProfile wire;

    static final class Detection {
        final NativeGuardContract contract;
        final int matches;
        final boolean error;
        Detection(NativeGuardContract contract, int matches, boolean error) {
            this.contract = matches == 1 && !error ? contract : null;
            this.matches = matches;
            this.error = error;
        }
    }

    static Detection detect(ClassLoader loader) {
        return detect(name -> Class.forName(name, false, loader));
    }

    static Detection detect(NativeSignatures.Classes classes) {
        NativeGuardContract selected = null;
        int matches = 0;
        boolean error = false;
        for (ConfigContract.WireProfile wire : ConfigContract.WireProfile.values()) {
            try {
                NativeGuardContract candidate = new NativeGuardContract(classes, wire);
                selected = candidate;
                matches++;
            } catch (ReflectiveOperationException mismatch) {
                // Missing or changed exact member rejects only this candidate.
            } catch (Throwable unavailable) {
                // An exceptional probe cannot prove that a different profile is absent.
                error = true;
            }
        }
        return new Detection(selected, matches, error);
    }

    final Method sendFile, callPacket, callRaw, parsePacket;
    final Field packetType, packetId, deviceManager;
    final Method currentDevice, getDid, fileFinish, packetError;
    final Method huamiLocal, huamiIpc, huamiCaller, huamiRn, huamiStop, sdkStop, reactCallback;
    final Method preBle, preHm, installBle, installHm, prepared, pushFinish;
    final Method pathBase, pathV2, deleteCache, editImages, editFont;
    final Object unit;

    private NativeGuardContract(NativeSignatures.Classes classes, ConfigContract.WireProfile wire)
            throws ReflectiveOperationException {
        this.wire = wire;
        Class<?> contact = classes.load("com.xiaomi.fitness.device.contact.DeviceContactImpl");
        Class<?> sync = classes.load("com.xiaomi.fitness.device.contact.export.SyncStateListener");
        Class<?> onSync = classes.load("com.xiaomi.fitness.device.contact.export.OnSyncCallback");
        Class<?> packet = classes.load(wire.packetClass);
        packetType = NativeSignatures.field(packet, "e", int.class);
        packetId = NativeSignatures.field(packet, "f", int.class);
        parsePacket = NativeSignatures.staticHook(packet, packet, wire.parser, byte[].class);
        sendFile = NativeSignatures.hook(contact, int.class, "sendFile", String.class, int.class, int.class,
                String.class, int.class, sync, int.class);
        callPacket = NativeSignatures.hook(contact, int.class, "call", String.class, packet, boolean.class, onSync, int.class);
        callRaw = NativeSignatures.hook(contact, int.class, "call", String.class, int.class, byte[].class,
                boolean.class, onSync, int.class);
        fileFinish = NativeSignatures.instance(sync.getMethod("onFinish", String.class, int.class), void.class);
        packetError = NativeSignatures.instance(onSync.getMethod("onError", String.class, int.class, int.class), void.class);
        Class<?> manager = classes.load("com.xiaomi.fitness.device.manager.DeviceManager");
        Class<?> model = classes.load("com.xiaomi.fitness.device.manager.DeviceModel");
        Class<?> wearableManager = classes.load(
                "com.xiaomi.fitness.device.manager.export.WearableDeviceManager");
        if (!manager.isAssignableFrom(wearableManager)) {
            throw new IllegalStateException("Unexpected device-manager inheritance");
        }
        deviceManager = NativeSignatures.field(contact, "mWearableDeviceManager", wearableManager);
        currentDevice = NativeSignatures.instance(manager.getMethod("getCurrentDeviceModel"), model);
        getDid = NativeSignatures.instance(model.getMethod("getDid"), String.class);
        Class<?> huami = classes.load("com.xiaomi.wearable.hm.b0");
        huamiStop = NativeSignatures.instance(huami.getMethod("onStop", int.class), void.class);
        huamiLocal = NativeSignatures.hook(classes.load("com.xiaomi.wearable.HuamiApiImpl"), void.class,
                "syncSkin", String.class, huami);
        huamiIpc = NativeSignatures.hook(classes.load("com.xiaomi.wearable.hm.m$a$a"), void.class,
                "syncSkin", String.class, huami);
        Class<?> sdk = classes.load("com.xiaomi.hm.health.bt.sdk.ISyncSkinCallback");
        sdkStop = NativeSignatures.instance(sdk.getMethod("onStop", int.class), void.class);
        huamiCaller = NativeSignatures.hook(classes.load("com.xiaomi.fit.device.huami.HuaMiApiCallerImpl"),
                void.class, "syncSkin", String.class, sdk);
        Class<?> callback = classes.load("com.facebook.react.bridge.Callback");
        reactCallback = NativeSignatures.instance(callback.getMethod("invoke", Object[].class), void.class);
        huamiRn = NativeSignatures.hook(classes.load("com.xiaomi.wearable.yrn.modules.bluetooth.YRNHMBluetoothModule"),
                void.class, "installWatchFace", String.class, callback);
        Class<?> function3 = classes.load("kotlin.jvm.functions.Function3");
        prepared = NativeSignatures.instance(function3.getMethod("invoke", Object.class, Object.class, Object.class),
                Object.class);
        Class<?> push = classes.load("com.xiaomi.fitness.watch.face.install.FaceInstallPushCallback");
        pushFinish = NativeSignatures.instance(push.getMethod("onFinish", boolean.class, int.class), void.class);
        Class<?> ble = classes.load("com.xiaomi.fitness.watch.face.install.FaceInstallBleImpl");
        Class<?> hm = classes.load("com.xiaomi.fitness.watch.face.install.FaceInstallHuamiImpl");
        Class<?>[] preparation = {String.class, String.class, long.class, long.class, boolean.class,
                String.class, String.class, Integer.class, function3};
        preBle = NativeSignatures.hook(ble, void.class, "preInstall", preparation);
        preHm = NativeSignatures.hook(hm, void.class, "preInstall", preparation);
        installBle = NativeSignatures.hook(ble, void.class, "doInstall", String.class, String.class, Integer.class, push);
        installHm = NativeSignatures.hook(hm, void.class, "doInstall", String.class, String.class, Integer.class, push);
        Class<?> base = classes.load("com.xiaomi.fitness.watch.face.install.FaceInstallBaseImpl");
        pathBase = NativeSignatures.hook(base, File.class, "getFilePath", String.class, String.class);
        pathV2 = NativeSignatures.hook(classes.load("com.xiaomi.fitness.watch.face.install.FaceInstallBleV2Impl"),
                File.class, "getFilePath", String.class, String.class);
        deleteCache = NativeSignatures.hook(base, Object.class, "deleteBinFile", String.class, String.class,
                classes.load("kotlin.coroutines.Continuation"));
        Class<?> edit = classes.load("com.xiaomi.fitness.watch.face.viewmodel.FaceEditViewModel");
        editImages = NativeSignatures.hook(edit, void.class, "sendImgToDevice", String.class, List.class, List.class,
                String.class, int.class, Integer[].class);
        editFont = NativeSignatures.hook(edit, void.class, "transferFontFile", File.class, int.class);
        unit = NativeSignatures.singleton(classes.load("kotlin.Unit"), "INSTANCE");
    }

}
