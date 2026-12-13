package io.github.dian_sen.bandspoof;
import android.content.Context;
import java.io.File;
/** Explicit storage-edge fake: installer/contract/observer code remains the real production code. */
final class DownloadOnlyResources implements AutoCloseable {
    static int created, closed, captures, blocks;
    private boolean isClosed;
    DownloadOnlyResources(Context context) { created++; }
    boolean capture(File file) { captures++; return false; }
    Object beginDownload(String path, File extractionCandidate) { return new Object(); }
    void completedDownload(Object token, String path, int status, double bytes) {}
    void downloadDelivered(Object token, boolean success) {}
    void failedDownload(Object token) {}
    void recoverExports() {}
    void blockedPreparation(String did, String faceId, long size) {}
    boolean blocksCleanup(String path) { return false; }
    void blocked(String path, Runnable failure) { blocks++; if (failure!=null) failure.run(); }
    public void close() { if (!isClosed) { isClosed=true; closed++; } }
    static void reset() { created=closed=captures=blocks=0; }
}
