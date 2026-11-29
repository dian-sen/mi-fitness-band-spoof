package io.github.dian_sen.bandspoof;

import org.junit.Test;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;

public final class NativeCatalogHooksTest {
    interface Function1 { Object invoke(Object value); }
    static class Full {
        public void getFaceOperationList(int a, String b, String c, String model,
                String firmware, int d, Function1 ok, Function1 fail) { }
        public void getFaceEntranceV4(String model, boolean a, int b, String c, Function1 ok, Function1 fail) { }
        public void getFaceEntranceV2(String model, String c, Function1 ok, Function1 fail) { }
        public void getFaceDetail(String model, String id, String did, List<?> a, Function1 ok, Function1 fail) { }
    }
    static class WithoutDetail {
        public void getFaceOperationList(int a, String b, String c, String model,
                String firmware, int d, Function1 ok, Function1 fail) { }
        public void getFaceEntranceV4(String model, boolean a, int b, String c, Function1 ok, Function1 fail) { }
        public void getFaceEntranceV2(String model, String c, Function1 ok, Function1 fail) { }
    }
    static class StaticDetail {
        public void getFaceOperationList(int a, String b, String c, String model,
                String firmware, int d, Function1 ok, Function1 fail) { }
        public void getFaceEntranceV4(String model, boolean a, int b, String c, Function1 ok, Function1 fail) { }
        public void getFaceEntranceV2(String model, String c, Function1 ok, Function1 fail) { }
        public static void getFaceDetail(String model, String id, String did, List<?> a,
                Function1 ok, Function1 fail) { }
    }
    static class WrongDetail {
        public void getFaceOperationList(int a, String b, String c, String model,
                String firmware, int d, Function1 ok, Function1 fail) { }
        public void getFaceEntranceV4(String model, boolean a, int b, String c, Function1 ok, Function1 fail) { }
        public void getFaceEntranceV2(String model, String c, Function1 ok, Function1 fail) { }
        public Object getFaceDetail(String model, String id, String did, List<?> a,
                Function1 ok, Function1 fail) { return null; }
    }
    private static NativeSignatures.Classes classes(Class<?> owner) {
        return name -> {
            if (name.equals("kotlin.jvm.functions.Function1")) return Function1.class;
            if (name.equals("com.xiaomi.fitness.watch.face.request.FaceApiRequestV2")) return owner;
            throw new ClassNotFoundException(name);
        };
    }
    private static final ModelPolicy POLICY = new ModelPolicy(true, "source.model", "target.model");
    private static Object[] args(Method method) {
        Object[] args = new Object[method.getParameterCount()];
        for (int i = 0; i < args.length; i++) args[i] = new Object();
        args[NativeCatalogModels.modelArgument(method.getName())] = "source.model";
        return args;
    }
    static final class Engine implements HookEngine {
        final Map<Method, HookCallback> registered = new LinkedHashMap<>();
        String failing;
        int removed;
        @Override public HookCallback.Unhook hook(Method method, HookCallback callback) {
            // Registration callbacks are inert until this exact capability commits.
            Object[] before = args(method);
            try { callback.beforeHookedMethod(new HookCall(method, null, before)); }
            catch (Throwable t) { throw new AssertionError(t); }
            assertEquals("source.model", before[NativeCatalogModels.modelArgument(method.getName())]);
            if (method.getName().equals(failing)) throw new IllegalStateException("unavailable hook");
            registered.put(method, callback);
            return () -> { registered.remove(method); removed++; };
        }
    }
    @Test public void oneMissingOrNearMissReadDoesNotDisableOtherThree() {
        for (Class<?> owner : new Class<?>[]{WithoutDetail.class, StaticDetail.class, WrongDetail.class}) {
            Engine engine = new Engine();
            assertEquals(3, NativeCatalogHooks.install(classes(owner), POLICY, engine));
            assertEquals(3, engine.registered.size());
            assertEquals(0, engine.removed);
            assertTrue(engine.registered.keySet().stream().noneMatch(m -> m.getName().equals("getFaceDetail")));
        }
    }
    @Test public void oneHookFailureDoesNotRollbackOrPreventOthers() throws Throwable {
        Engine engine = new Engine(); engine.failing = "getFaceEntranceV4";
        assertEquals(3, NativeCatalogHooks.install(classes(Full.class), POLICY, engine));
        assertEquals(3, engine.registered.size()); assertEquals(0, engine.removed);
        for (Map.Entry<Method, HookCallback> entry : engine.registered.entrySet()) {
            Object[] values = args(entry.getKey());
            Object[] original = values.clone();
            HookCall call = new HookCall(entry.getKey(), null, values);
            entry.getValue().beforeHookedMethod(call);
            int slot = NativeCatalogModels.modelArgument(entry.getKey().getName());
            assertEquals("target.model", values[slot]);
            for (int i = 0; i < values.length; i++) if (i != slot) assertSame(original[i], values[i]);
            assertFalse(call.returnsEarly()); assertFalse(call.hasThrowable());
        }
    }
    @Test public void allFourRegisterWhenExactAndDisabledPoliciesInstallNone() {
        Engine engine = new Engine();
        assertEquals(4, NativeCatalogHooks.install(classes(Full.class), POLICY, engine));
        assertEquals(0, NativeCatalogHooks.install(classes(Full.class), ModelPolicy.DISABLED, new Engine()));
        assertEquals(0, NativeCatalogHooks.install(classes(Full.class),
                new ModelPolicy(true, "source.model", "source.model"), new Engine()));
    }
    @Test public void missingCommonTypePreservesOriginalWithoutHooking() {
        Engine engine = new Engine();
        assertEquals(0, NativeCatalogHooks.install(name -> { throw new ClassNotFoundException(name); }, POLICY, engine));
        assertTrue(engine.registered.isEmpty());
    }
}
