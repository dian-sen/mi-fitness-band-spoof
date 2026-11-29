package io.github.dian_sen.bandspoof;
import android.content.Context;
import android.content.res.AssetManager;
import java.io.File;
import java.io.IOException;
/** Explicit availability fake; real bundle patch behavior is tested by asset72 and JS suites. */
final class BundleFilePatcher {
    static boolean unavailable;
    BundleFilePatcher(Context context, boolean catalog) throws IOException { if (unavailable) throw new IOException("fixture storage unavailable"); }
    File patchFile(String path, ModelPolicy policy) { return null; }
    File patchAsset(AssetManager assets, String path, ModelPolicy policy) { return null; }
}
