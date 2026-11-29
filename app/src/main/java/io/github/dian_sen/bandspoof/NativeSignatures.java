package io.github.dian_sen.bandspoof;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Small exact-signature checks shared by independent native capability probes. */
final class NativeSignatures {
    @FunctionalInterface interface Classes {
        Class<?> load(String name) throws ClassNotFoundException;
    }

    static Method hook(Class<?> owner, Class<?> result, String name, Class<?>... parameters)
            throws NoSuchMethodException {
        Method method = instance(owner.getDeclaredMethod(name, parameters), result);
        concrete(method);
        return method;
    }

    static Method instance(Method method, Class<?> result) throws NoSuchMethodException {
        if (method.getReturnType() != result || Modifier.isStatic(method.getModifiers()))
            throw new NoSuchMethodException("Unexpected instance signature: " + method.getName());
        method.setAccessible(true);
        return method;
    }

    static Method staticHook(Class<?> owner, Class<?> result, String name, Class<?>... parameters)
            throws NoSuchMethodException {
        Method method = owner.getDeclaredMethod(name, parameters);
        if (method.getReturnType() != result || !Modifier.isStatic(method.getModifiers()))
            throw new NoSuchMethodException("Unexpected static signature: " + name);
        concrete(method);
        method.setAccessible(true);
        return method;
    }

    private static void concrete(Method method) throws NoSuchMethodException {
        int flags = method.getModifiers();
        if (Modifier.isAbstract(flags) || Modifier.isNative(flags) || method.isBridge()
                || method.isSynthetic())
            throw new NoSuchMethodException("Required method has no verified Java body: " + method.getName());
    }

    static Field field(Class<?> owner, String name, Class<?> type) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        if (field.getType() != type || Modifier.isStatic(field.getModifiers()))
            throw new NoSuchFieldException("Unexpected instance field: " + name);
        field.setAccessible(true);
        return field;
    }

    static Object singleton(Class<?> owner, String name) throws ReflectiveOperationException {
        Field field = owner.getField(name);
        int flags = field.getModifiers();
        if (field.getType() != owner || !Modifier.isStatic(flags) || !Modifier.isFinal(flags))
            throw new NoSuchFieldException("Unexpected singleton: " + name);
        Object value = field.get(null);
        if (!owner.isInstance(value)) throw new NoSuchFieldException("Missing singleton: " + name);
        return value;
    }

    private NativeSignatures() {}
}
