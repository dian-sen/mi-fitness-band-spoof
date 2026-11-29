package io.github.dian_sen.bandspoof;

import java.lang.reflect.Method;
import java.util.List;

/** Inspected instance-method model slots, never country/firmware/id/callback slots. */
final class NativeCatalogModels {
    private NativeCatalogModels() {}
    static final String[] METHODS = {"getFaceOperationList", "getFaceEntranceV4",
            "getFaceEntranceV2", "getFaceDetail"};

    static Method resolve(NativeSignatures.Classes classes, String name)
            throws ReflectiveOperationException {
        Class<?> owner = classes.load("com.xiaomi.fitness.watch.face.request.FaceApiRequestV2");
        Class<?> fn = classes.load("kotlin.jvm.functions.Function1");
        switch (name) {
            case "getFaceOperationList":
                return NativeSignatures.hook(owner, void.class, name, int.class, String.class,
                        String.class, String.class, String.class, int.class, fn, fn);
            case "getFaceEntranceV4":
                return NativeSignatures.hook(owner, void.class, name, String.class, boolean.class,
                        int.class, String.class, fn, fn);
            case "getFaceEntranceV2":
                return NativeSignatures.hook(owner, void.class, name, String.class, String.class, fn, fn);
            case "getFaceDetail":
                return NativeSignatures.hook(owner, void.class, name, String.class, String.class,
                        String.class, List.class, fn, fn);
            default:
                throw new NoSuchMethodException("Unknown read capability");
        }
    }

    static int modelArgument(String name) {
        if ("getFaceOperationList".equals(name)) return 3;
        if ("getFaceEntranceV4".equals(name) || "getFaceEntranceV2".equals(name)
                || "getFaceDetail".equals(name)) return 0;
        return -1;
    }

    static boolean replace(String name, Object[] args, ModelPolicy policy) {
        int slot = modelArgument(name);
        if (!policy.spoofModel || args == null || slot < 0 || slot >= args.length
                || !(args[slot] instanceof String)) return false;
        String actual = (String) args[slot];
        String replacement = policy.replacementFor(actual);
        if (actual.equals(replacement)) return false;
        args[slot] = replacement;
        return true;
    }
}
