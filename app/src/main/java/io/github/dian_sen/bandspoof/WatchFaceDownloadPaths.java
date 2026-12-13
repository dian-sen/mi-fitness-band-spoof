package io.github.dian_sen.bandspoof;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Restricts RNFS download observation to the app-owned WatchFace/did/faceId/hash layout. */
final class WatchFaceDownloadPaths {
    private static final Pattern FILE_NAME = Pattern.compile(
            "(?:[a-fA-F0-9]{32}|[a-fA-F0-9]{40}|[a-fA-F0-9]{64})(?:\\.(?:zip|bin))?",
            Pattern.CASE_INSENSITIVE);
    private final List<String> roots = new ArrayList<>();

    WatchFaceDownloadPaths(List<File> watchFaceDirectories) throws IOException {
        for (File directory : watchFaceDirectories) {
            if (directory == null) continue;
            roots.add(directory.getCanonicalPath() + File.separator);
        }
    }

    boolean contains(String path) {
        if (path == null || path.isEmpty()) return false;
        try {
            String canonical = new File(path).getCanonicalPath();
            for (String root : roots) {
                if (!canonical.startsWith(root)) continue;
                String[] parts = canonical.substring(root.length()).split(
                        Pattern.quote(File.separator), -1);
                if (parts.length == 3 && !parts[0].isEmpty() && !parts[1].isEmpty()
                        && FILE_NAME.matcher(parts[2]).matches()) return true;
            }
        } catch (IOException | SecurityException ignored) {
            // Unverifiable paths are not observed; their original downloads remain untouched.
        }
        return false;
    }

    /** A candidate from the inspected DIAL controller contract, never deletion authority by itself. */
    File extractionCandidate(String archive) {
        if (!contains(archive) || !archive.endsWith(".zip")) return null;
        return new File(archive.substring(0, archive.length() - 4));
    }

    static boolean completed(int statusCode, double bytesWritten) {
        return statusCode >= 200 && statusCode < 300
                && Double.isFinite(bytesWritten) && bytesWritten > 0
                && bytesWritten <= DownloadedResourceStore.MAX_BYTES;
    }
}
