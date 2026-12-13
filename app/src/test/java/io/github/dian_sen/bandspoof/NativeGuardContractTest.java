package io.github.dian_sen.bandspoof;

import org.junit.Test;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;

public final class NativeGuardContractTest {
    public interface Sync { void onFinish(String did, int result); }
    public interface OnSync { void onError(String did, int type, int code); }
    public interface Model { String getDid(); }
    public interface Manager { Model getCurrentDeviceModel(); }
    public abstract static class WearableManager implements Manager { }
    public static class OldPacket {
        public int e, f;
        public static OldPacket L(byte[] bytes) { return new OldPacket(); }
    }
    public static class NewPacket {
        public int e, f;
        public static NewPacket M(byte[] bytes) { return new NewPacket(); }
        // The 3.61 name L exists with an unrelated signature; it must never be selected.
        public static Object L(String unrelated) { return null; }
    }
    public static class LatestPacket {
        public int e, f;
        public static LatestPacket M(byte[] bytes) { return new LatestPacket(); }
        public static Object L(String unrelated) { return null; }
    }
    public static class LatestContact {
        public WearableManager mWearableDeviceManager;
        public int sendFile(String d, int t, int s, String p, int n, Sync c, int i) { return 0; }
        public int call(String d, LatestPacket p, boolean b, OnSync c, int i) { return 0; }
        public int call(String d, int t, byte[] p, boolean b, OnSync c, int i) { return 0; }
    }
    public static class OldContact {
        public WearableManager mWearableDeviceManager;
        public int sendFile(String d, int t, int s, String p, int n, Sync c, int i) { return 0; }
        public int call(String d, OldPacket p, boolean b, OnSync c, int i) { return 0; }
        public int call(String d, int t, byte[] p, boolean b, OnSync c, int i) { return 0; }
        public void sendFile(int t, int s, String p, int n, Sync c, int i) { }
    }
    public static class NewContact {
        public WearableManager mWearableDeviceManager;
        public int sendFile(String d, int t, int s, String p, int n, Sync c, int i) { return 0; }
        public int call(String d, NewPacket p, boolean b, OnSync c, int i) { return 0; }
        public int call(String d, int t, byte[] p, boolean b, OnSync c, int i) { return 0; }
    }
    public static class BothContact {
        public WearableManager mWearableDeviceManager;
        public int sendFile(String d, int t, int s, String p, int n, Sync c, int i) { return 0; }
        public int call(String d, NewPacket p, boolean b, OnSync c, int i) { return 0; }
        public int call(String d, OldPacket p, boolean b, OnSync c, int i) { return 0; }
        public int call(String d, LatestPacket p, boolean b, OnSync c, int i) { return 0; }
        public int call(String d, int t, byte[] p, boolean b, OnSync c, int i) { return 0; }
    }
    public interface Huami { void onStop(int code); }
    public interface Sdk { void onStop(int code); }
    public interface Callback { void invoke(Object[] values); }
    public interface Function3 { Object invoke(Object a, Object b, Object c); }
    public interface Push { void onFinish(boolean done, int code); }
    public interface Continuation { }
    public static class Unit { public static final Unit INSTANCE = new Unit(); }
    public static class HuamiLocal { public void syncSkin(String p, Huami c) { } }
    public static class HuamiCaller { public void syncSkin(String p, Sdk c) { } }
    public static class HuamiRn { public void installWatchFace(String p, Callback c) { } }
    public static class Installer {
        public void preInstall(String d, String f, long a, long b, boolean c, String e,
                String g, Integer h, Function3 callback) { }
        public void doInstall(String d, String f, Integer g, Push c) { }
    }
    public static class Base {
        public File getFilePath(String a, String b) { return null; }
        public Object deleteBinFile(String a, String b, Continuation c) { return Unit.INSTANCE; }
    }
    public static class Edit {
        public void sendImgToDevice(String d, List<?> a, List<?> b, String p, int x, Integer[] n) { }
        public void transferFontFile(File f, int t) { }
    }
    private static Map<String, Class<?>> classes(Class<?> contact) {
        Map<String, Class<?>> c = new HashMap<>();
        c.put("com.xiaomi.fitness.device.contact.DeviceContactImpl", contact);
        c.put("com.xiaomi.fitness.device.contact.export.SyncStateListener", Sync.class);
        c.put("com.xiaomi.fitness.device.contact.export.OnSyncCallback", OnSync.class);
        c.put("oyt", OldPacket.class); c.put("cku", NewPacket.class); c.put("vxu", LatestPacket.class);
        c.put("com.xiaomi.fitness.device.manager.DeviceManager", Manager.class);
        c.put("com.xiaomi.fitness.device.manager.DeviceModel", Model.class);
        c.put("com.xiaomi.fitness.device.manager.export.WearableDeviceManager", WearableManager.class);
        c.put("com.xiaomi.wearable.hm.b0", Huami.class);
        c.put("com.xiaomi.wearable.HuamiApiImpl", HuamiLocal.class);
        c.put("com.xiaomi.wearable.hm.m$a$a", HuamiLocal.class);
        c.put("com.xiaomi.hm.health.bt.sdk.ISyncSkinCallback", Sdk.class);
        c.put("com.xiaomi.fit.device.huami.HuaMiApiCallerImpl", HuamiCaller.class);
        c.put("com.facebook.react.bridge.Callback", Callback.class);
        c.put("com.xiaomi.wearable.yrn.modules.bluetooth.YRNHMBluetoothModule", HuamiRn.class);
        c.put("kotlin.jvm.functions.Function3", Function3.class);
        c.put("com.xiaomi.fitness.watch.face.install.FaceInstallPushCallback", Push.class);
        c.put("com.xiaomi.fitness.watch.face.install.FaceInstallBleImpl", Installer.class);
        c.put("com.xiaomi.fitness.watch.face.install.FaceInstallHuamiImpl", Installer.class);
        c.put("com.xiaomi.fitness.watch.face.install.FaceInstallBaseImpl", Base.class);
        c.put("com.xiaomi.fitness.watch.face.install.FaceInstallBleV2Impl", Base.class);
        c.put("kotlin.coroutines.Continuation", Continuation.class);
        c.put("com.xiaomi.fitness.watch.face.viewmodel.FaceEditViewModel", Edit.class);
        c.put("kotlin.Unit", Unit.class);
        return c;
    }
    private static NativeGuardContract.Detection detect(Map<String, Class<?>> classes) {
        return NativeGuardContract.detect(name -> {
            Class<?> value = classes.get(name);
            if (value == null) throw new ClassNotFoundException(name);
            return value;
        });
    }
    @Test public void unknownVersionCanUseEitherUniqueCompleteContract() {
        assertNull(ConfigContract.knownWireProfile("future", 999999));
        NativeGuardContract old = detect(classes(OldContact.class)).contract;
        NativeGuardContract current = detect(classes(NewContact.class)).contract;
        NativeGuardContract latest = detect(classes(LatestContact.class)).contract;
        assertNotNull(old); assertNotNull(current); assertNotNull(latest);
        assertSame(ConfigContract.WireProfile.V362, latest.wire);
        assertEquals("M", latest.parsePacket.getName());
        assertSame(LatestPacket.class, latest.packetType.getDeclaringClass());
        assertSame(ConfigContract.WireProfile.V359, old.wire);
        assertSame(ConfigContract.WireProfile.V361, current.wire);
        assertEquals("L", old.parsePacket.getName());
        assertEquals("M", current.parsePacket.getName());
        assertSame(Unit.INSTANCE, current.unit);
        assertEquals(18, NativeGuardContract.REGISTRATIONS);
    }
    @Test public void multipleCompleteContractsAreAmbiguousAndCannotSelectNewest() {
        Map<String, Class<?>> all = classes(BothContact.class);
        NativeGuardContract.Detection d = detect(all);
        assertEquals(3, d.matches); assertNull(d.contract);
        for (String absent : new String[]{"oyt", "cku", "vxu"}) {
            Map<String, Class<?>> pair = new HashMap<>(all);
            pair.remove(absent);
            d = detect(pair);
            assertEquals(2, d.matches); assertNull(d.contract);
        }
    }
    @Test public void missingAnyRequiredTypeRejectsTheCompleteBoundary() {
        for (Class<?> contact : new Class<?>[]{OldContact.class, NewContact.class, LatestContact.class}) {
            Map<String, Class<?>> valid = classes(contact);
            for (String name : valid.keySet()) {
                if ((name.equals("oyt") && contact != OldContact.class)
                        || (name.equals("cku") && contact != NewContact.class)
                        || (name.equals("vxu") && contact != LatestContact.class)) continue;
                Map<String, Class<?>> missing = new HashMap<>(valid);
                missing.remove(name);
                assertNull("must reject missing " + name, detect(missing).contract);
            }
        }
    }
    @Test public void unrelatedReflectionShapesCannotSatisfyAProtectionType() {
        Map<String, Class<?>> valid = classes(NewContact.class);
        valid.put("com.xiaomi.fitness.watch.face.install.FaceInstallBaseImpl", Object.class);
        assertNull(detect(valid).contract);
    }
    @Test public void exceptionInAnyAlternateProbeCannotProveUniqueMatch() {
        Class<?>[] contacts = {OldContact.class, NewContact.class, LatestContact.class};
        String[] packets = {"oyt", "cku", "vxu"};
        for (int selected = 0; selected < contacts.length; selected++) {
            Map<String, Class<?>> valid = classes(contacts[selected]);
            for (int alternate = 0; alternate < packets.length; alternate++) {
                if (alternate == selected) continue;
                String unavailable = packets[alternate];
                NativeGuardContract.Detection d = NativeGuardContract.detect(name -> {
                    if (name.equals(unavailable)) throw new LinkageError("probe unavailable");
                    Class<?> value = valid.get(name);
                    if (value == null) throw new ClassNotFoundException(name);
                    return value;
                });
                assertEquals(1, d.matches); assertTrue(d.error); assertNull(d.contract);
            }
        }
    }
}
