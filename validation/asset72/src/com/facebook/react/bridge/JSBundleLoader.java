package com.facebook.react.bridge;
import android.content.Context;
/** OFFLINE TEST STUB: only exact static factory signatures and recorded arguments.
 * Abstract loader is represented by an anonymous subtype; no RN loadScript/JS execution. */
public abstract class JSBundleLoader {
    public final String kind, file, sourceUrl;
    public final boolean sync;
    public static int assetCalls, fileCalls;
    public static Context assetContext;
    public static String assetUrl, filePath, fileUrl;
    public static boolean assetSync, fileSync, nullAsset, nullFile;
    public static Throwable assetFailure, fileFailure;
    protected JSBundleLoader(String kind, String file, String sourceUrl, boolean sync) {
        this.kind = kind; this.file = file; this.sourceUrl = sourceUrl; this.sync = sync;
    }
    public static JSBundleLoader createAssetLoader(Context context, String url, boolean sync) {
        assetCalls++; assetContext = context; assetUrl = url; assetSync = sync;
        if (assetFailure != null) JSBundleLoader.<RuntimeException>raise(assetFailure);
        return nullAsset ? null : new JSBundleLoader("asset", null, url, sync) { };
    }
    public static JSBundleLoader createFileLoader(String file, String url, boolean sync) {
        fileCalls++; filePath = file; fileUrl = url; fileSync = sync;
        if (fileFailure != null) JSBundleLoader.<RuntimeException>raise(fileFailure);
        return nullFile ? null : new JSBundleLoader("file", file, url, sync) { };
    }
    @SuppressWarnings("unchecked") private static <T extends Throwable> void raise(Throwable failure) throws T {
        throw (T) failure;
    }
    public static void reset() {
        assetCalls = fileCalls = 0;
        assetContext = null; assetUrl = filePath = fileUrl = null;
        assetSync = fileSync = nullAsset = nullFile = false;
        assetFailure = fileFailure = null;
    }
}
