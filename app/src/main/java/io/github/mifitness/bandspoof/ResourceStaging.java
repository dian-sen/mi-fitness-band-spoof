package io.github.mifitness.bandspoof;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Hold the original cache while a bounded background snapshot is pending or has failed. */
final class ResourceStaging {
    private final int limit;
    private final Map<String, Integer> paths = new HashMap<>();
    private boolean overflow;

    ResourceStaging() { this(256); }
    ResourceStaging(int limit) {
        if (limit < 1) throw new IllegalArgumentException("Invalid staging capacity");
        this.limit = limit;
    }

    synchronized void protect(String path) {
        String key = key(path);
        if (key == null) return;
        Integer count = paths.get(key);
        if (count != null) {
            paths.put(key, count == Integer.MAX_VALUE ? count : count + 1);
        } else if (paths.size() >= limit) {
            // The caller scopes cleanup to WatchFace resources, never general app files.
            overflow = true;
        } else {
            paths.put(key, 1);
        }
    }

    synchronized void retained(String path) {
        String key = key(path);
        Integer count = paths.get(key);
        if (count == null) return;
        if (count > 1) paths.put(key, count - 1);
        else paths.remove(key);
    }

    synchronized boolean blocksCleanup(String path) {
        String key = key(path);
        return key != null && (overflow || paths.containsKey(key));
    }

    private static String key(String path) {
        if (path == null || path.isEmpty()) return null;
        File file = new File(path);
        try {
            return file.getCanonicalPath();
        } catch (IOException | SecurityException ignored) {
            return file.getAbsolutePath();
        }
    }
}
