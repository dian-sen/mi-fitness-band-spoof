package io.github.dian_sen.bandspoof;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public final class NativeSignaturesTest {
    interface Callback { void finish(String did, int code); }
    static class Exact {
        int e;
        static int f;
        public void body(String value, boolean flag) { }
        public static Exact parser(byte[] value) { return new Exact(); }
        public static void staticBody(String value, boolean flag) { }
        public native void nativeBody(String value, boolean flag);
        public int wrongReturn(String value, boolean flag) { return 0; }
    }
    abstract static class AbstractOwner { public abstract void body(String v, boolean flag); }
    static class InstanceParser { public InstanceParser parser(byte[] value) { return this; } }
    static class NativeParser { public static native NativeParser parser(byte[] value); }
    static class InvalidUnit { public static InvalidUnit INSTANCE = new InvalidUnit(); }
    static class Unit { public static final Unit INSTANCE = new Unit(); }

    @Test public void exactConcreteInstanceAndStaticFactoryAreAccepted() throws Exception {
        assertEquals(void.class, NativeSignatures.hook(Exact.class, void.class,
                "body", String.class, boolean.class).getReturnType());
        assertEquals(Exact.class, NativeSignatures.staticHook(Exact.class, Exact.class,
                "parser", byte[].class).getReturnType());
        assertEquals(int.class, NativeSignatures.field(Exact.class, "e", int.class).getType());
        assertSame(Unit.INSTANCE, NativeSignatures.singleton(Unit.class, "INSTANCE"));
    }
    @Test public void nearMissHooksNeverPassByNameAlone() {
        assertThrows(NoSuchMethodException.class, () -> NativeSignatures.hook(Exact.class,
                void.class, "body", String.class, Boolean.class));
        assertThrows(NoSuchMethodException.class, () -> NativeSignatures.hook(Exact.class,
                void.class, "staticBody", String.class, boolean.class));
        assertThrows(NoSuchMethodException.class, () -> NativeSignatures.hook(Exact.class,
                void.class, "nativeBody", String.class, boolean.class));
        assertThrows(NoSuchMethodException.class, () -> NativeSignatures.hook(Exact.class,
                void.class, "wrongReturn", String.class, boolean.class));
        assertThrows(NoSuchMethodException.class, () -> NativeSignatures.hook(AbstractOwner.class,
                void.class, "body", String.class, boolean.class));
    }
    @Test public void staticAndInstanceReflectionAreNotInterchangeable() throws Exception {
        assertThrows(NoSuchMethodException.class, () -> NativeSignatures.instance(
                Exact.class.getDeclaredMethod("staticBody", String.class, boolean.class), void.class));
        assertThrows(NoSuchMethodException.class, () -> NativeSignatures.staticHook(
                InstanceParser.class, InstanceParser.class, "parser", byte[].class));
        assertThrows(NoSuchMethodException.class, () -> NativeSignatures.staticHook(
                NativeParser.class, NativeParser.class, "parser", byte[].class));
        assertThrows(NoSuchFieldException.class, () -> NativeSignatures.field(Exact.class, "f", int.class));
        assertThrows(NoSuchFieldException.class, () -> NativeSignatures.field(Exact.class, "e", long.class));
        assertThrows(NoSuchFieldException.class, () -> NativeSignatures.singleton(InvalidUnit.class, "INSTANCE"));
        Method callback = Callback.class.getMethod("finish", String.class, int.class);
        assertSame(callback, NativeSignatures.instance(callback, void.class));
    }
}
