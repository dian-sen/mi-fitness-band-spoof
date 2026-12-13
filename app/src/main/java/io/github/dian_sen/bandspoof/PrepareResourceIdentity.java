package io.github.dian_sen.bandspoof;

import java.lang.reflect.Field;

/** Read-only optional V362 prepare-info shape. No authorization/verification fields are accessed. */
final class PrepareResourceIdentity {
    final String faceId; final long bytes;
    private PrepareResourceIdentity(String faceId, long bytes) { this.faceId = faceId; this.bytes = bytes; }
    static PrepareResourceIdentity from(Object packet) {
        try {
            if (packet == null || !packet.getClass().getName().equals("vxu")) return null;
            Class<?> p = packet.getClass();
            if (integer(p, packet, "e") != 4 || integer(p, packet, "f") != 4 || integer(p, packet, "c") != 6) return null;
            Object watch = NativeSignatures.field(p, "d", Object.class).get(packet);
            if (watch == null || !watch.getClass().getName().equals("vvu") || integer(watch.getClass(), watch, "c") != 6) return null;
            Object info = NativeSignatures.field(watch.getClass(), "d", Object.class).get(watch);
            if (info == null || !info.getClass().getName().equals("tvu")) return null;
            Class<?> c = info.getClass();
            // Full scalar shape from the inspected serializer; do not read license/sign/verification.
            NativeSignatures.field(c, "d", int.class); NativeSignatures.field(c, "f", int.class);
            Field identity = NativeSignatures.field(c, "c", String.class);
            Field size = NativeSignatures.field(c, "e", long.class);
            String id = (String) identity.get(info); long bytes = size.getLong(info);
            if (id == null || id.isEmpty() || id.length() > 256 || !id.matches("[A-Za-z0-9_.-]+")
                    || id.equals(".") || id.equals("..") || bytes <= 0 || bytes > 64L * 1024 * 1024) return null;
            return new PrepareResourceIdentity(id, bytes);
        } catch (Throwable unavailable) { return null; }
    }
    private static int integer(Class<?> type, Object value, String name) throws Exception {
        return NativeSignatures.field(type, name, int.class).getInt(value);
    }
}
