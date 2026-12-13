package io.github.dian_sen.bandspoof;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.AtomicFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Writes only derived bundles to a dedicated target-app cache folder. Never edits input. */
final class BundleFilePatcher {
    private static final long MAX_BYTES = 8L * 1024 * 1024;
    private static final String HASH_359001 =
            "33dc558e77900a564081611c57b0801b93a4c1cb63b4ca84ab8fca90af1773bb";
    private static final String HASH_359002 =
            "6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899";
    private static final String HASH_COMMON_11_273_2 =
            "5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa";
    // Builtin common 11.302.31: verified Axios C/_/options flow before encryption.
    private static final String HASH_COMMON_11_302_31 =
            "e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6";
    private final File cacheDirectory;
    private final boolean catalogFor361;
    private final Set<String> reportedCatalogs = new HashSet<>();
    private final Map<String, File> patchedByDigest = new HashMap<>();
    private final Set<String> reportedSkips = new HashSet<>();
    private final Set<String> reportedObservers = new HashSet<>();
    private final Set<String> reportedModelExperiments = new HashSet<>();
    private final Set<String> reportedRequestProbes = new HashSet<>();

    BundleFilePatcher(Context context) throws IOException { this(context, false); }

    BundleFilePatcher(Context context, boolean catalogFor361) throws IOException {
        this.catalogFor361 = catalogFor361;
        cacheDirectory = new File(context.getCacheDir(), "mi-fitness-band-spoof");
        if (!cacheDirectory.isDirectory() && !cacheDirectory.mkdirs()) {
            throw new IOException("Cannot create derived bundle cache");
        }
        // Setup happens once before any patched loader runs in this process.
        File[] previous = cacheDirectory.listFiles();
        if (previous != null) {
            for (File file : previous) {
                String name = file.getName();
                if (file.isFile() && name.matches("catalog-[0-9a-f]{64}\\.bundle(?:\\.bak|\\.new)?")) {
                    // Failure is harmless: Android may evict this cache independently.
                    file.delete();
                }
            }
        }
    }

    synchronized File patchFile(String sourcePath, ModelPolicy policy) throws Exception {
        if (policy == null || !policy.enabled || sourcePath == null) return null;
        File source = new File(sourcePath);
        if (!"index.android.bundle".equals(source.getName())) return skip("unexpected_basename");
        if (!source.isFile()) return skip("source_unavailable");
        if (source.length() <= 0 || source.length() > MAX_BYTES) return skip("size_out_of_bounds");
        return patchBytes(readBounded(source), policy);
    }

    synchronized File patchAsset(AssetManager assets, String assetUrl, ModelPolicy policy) throws Exception {
        if (policy == null || !policy.enabled || assets == null) return null;
        String path = AssetBundlePath.fromUrl(assetUrl);
        if (path == null) return null;
        try (InputStream stream = assets.open(path)) {
            return patchBytes(readBounded(stream), policy);
        }
    }

    private File patchBytes(byte[] bytes, ModelPolicy policy) throws Exception {
        if (bytes.length == 0 || bytes.length > MAX_BYTES) return skip("size_out_of_bounds");
        String sourceDigest = sha256(bytes);
        String original = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes)).toString();
        AdaptiveCapabilityProfile profile = AdaptiveCapabilityProfile.inspect(original, sourceDigest);
        boolean dial = profile.has(AdaptiveCapabilityProfile.Capability.DOWNLOAD_ONLY);
        if (!dial && !profile.has(AdaptiveCapabilityProfile.Capability.COMMON_CATALOG)
                && !profile.has(AdaptiveCapabilityProfile.Capability.DECRYPTED_OBSERVER))
            return skip("capabilities_rejected_sha256=" + sourceDigest);
        boolean dialSpoofReady = false;
        String patched;
        if (dial) {
            String downloadOnly = DownloadOnlyJsPatcher.patch(original, policy);
            if (downloadOnly == null) return skip("download_only_group_rejected");
            // Cross-model mode is atomic: cache isolation is required before redirecting,
            // otherwise the original bundle remains entirely untouched. Same-model mode
            // retains only the independently verified download-only protection.
            patched = downloadOnly;
            if (policy.spoofModel) {
                if (!profile.has(AdaptiveCapabilityProfile.Capability.CACHE_ISOLATION)) {
                    return skip("cache_isolation_scope_rejected");
                }
                String isolated = DialCachePatcher.patch(original, downloadOnly, sourceDigest, policy);
                if (isolated == null) return skip("cache_isolation_group_rejected");
                patched = isolated;
                dialSpoofReady = true;
            }
        } else {
            patched = JsBundlePatcher.patch(original, sourceDigest, policy);
            // Same-model mode keeps catalog arguments intact while allowing an independent observer.
            if (patched == null && !policy.spoofModel && BusinessDiagnostics.ready()
                    && profile.has(AdaptiveCapabilityProfile.Capability.DECRYPTED_OBSERVER)) patched = original;
        }
        if (patched == null) return skip("anchor_or_markers_rejected");
        if (dial && policy.spoofModel && dialSpoofReady) {
            String modelState = "UNSUPPORTED_SHA";
            if (profile.has(AdaptiveCapabilityProfile.Capability.REQUEST_MODEL)) {
                modelState = "ANCHORS_REJECTED";
                try {
                    String selected = DownloadRequestModelPatcher.patch(original, patched, sourceDigest, policy);
                    if (selected != null && selected != patched) {
                        patched = selected;
                        modelState = "APPLIED";
                    }
                } catch (Throwable ignored) { modelState = "ERROR"; }
            }
            String report = sourceDigest + ":" + modelState;
            if (reportedModelExperiments.size() < 8 && reportedModelExperiments.add(report)) {
                try {
                    ModuleLog.log("MODELTEST72 bundle=DIAL sourceSha256=" + sourceDigest + " state=" + modelState);
                } catch (Throwable ignored) { /* Reporting never changes the protected output. */ }
            }
        }
        // Report the actual observer outcome independently from loader redirection.
        // A known protected bundle can be redirected even if optional observations did not apply.
        String observerState = "RECEIVER_UNAVAILABLE";
        if (BusinessDiagnostics.ready()) {
            observerState = "UNSUPPORTED_SHA";
            if (profile.has(AdaptiveCapabilityProfile.Capability.DECRYPTED_OBSERVER)) {
                observerState = "ANCHORS_REJECTED";
                try {
                    String observed = DecryptedJsPatcher.patch(original, patched, sourceDigest);
                    if (observed != null && observed != patched) {
                        patched = observed;
                        observerState = "APPLIED";
                    }
                } catch (Throwable ignored) {
                    observerState = "ERROR";
                }
            }
        }
        String observerReport = "observer:" + sourceDigest + ":" + observerState;
        if (reportedObservers.size() < 8 && reportedObservers.add(observerReport)) {
            try {
                ModuleLog.log("BIZPATCH69 bundle=" + (dial ? "DIAL" : "COMMON")
                        + " sourceSha256=" + sourceDigest + " state=" + observerState);
            } catch (Throwable ignored) {
                // Reporting failure cannot change an already protected bundle.
            }
        }
        try {
            // Independent COMMON3.62-only diagnostics; refusal retains the protected reference.
            patched = CommonRequestPatcher.patch(original, patched, sourceDigest, policy);
        } catch (Throwable ignored) { /* Optional metadata never removes an existing protection. */ }
        if (dial && BusinessDiagnostics.ready()) {
            String state = "UNSUPPORTED_SHA";
            if (profile.has(AdaptiveCapabilityProfile.Capability.REQUEST_OBSERVER)) {
                state = "ANCHORS_REJECTED";
                try {
                    String traced = RequestCallsitePatcher.patch(original, patched, sourceDigest, policy);
                    if (traced != null && traced != patched) { patched = traced; state = "APPLIED"; }
                } catch (Throwable ignored) { state = "ERROR"; }
            }
            if (reportedRequestProbes.size() < 8 && reportedRequestProbes.add(sourceDigest + ":" + state)) {
                try { ModuleLog.log("REQPATCH74 bundle=DIAL sourceSha256=" + sourceDigest + " state=" + state); }
                catch (Throwable ignored) { /* Retain every existing protection and original outcome. */ }
            }
        }
        if (dial && policy.spoofModel && dialSpoofReady && catalogFor361) {
            String state = "UNSUPPORTED_SHA";
            if (profile.has(AdaptiveCapabilityProfile.Capability.DIAL_CATALOG)) {
                state = "ANCHORS_REJECTED";
                try {
                    String selected = DialCatalogPatcher.patch(original, patched, sourceDigest, policy, true);
                    if (selected != null && selected != patched) { patched = selected; state = "APPLIED"; }
                } catch (Throwable ignored) { state = "ERROR"; }
            }
            if (reportedCatalogs.size() < 8 && reportedCatalogs.add(sourceDigest + ":" + state)) {
                try { ModuleLog.log("CATPATCH75 bundle=DIAL sourceSha256="+sourceDigest+" state="+state); }
                catch (Throwable ignored) { /* Optional reporting never removes mandatory protection. */ }
            }
        }
        // An independent optional observer may refuse its group after original fallback.
        // In that case leave the loader on its original bytes instead of creating a no-op copy.
        if (patched.equals(original)) return skip("no_capability_applied");
        byte[] output = patched.getBytes(StandardCharsets.UTF_8);
        String outputDigest = sha256(output);
        // Key by final bytes, including policy and download-only patch revision; not input SHA.
        File cached = patchedByDigest.get(outputDigest);
        if (cached != null && cached.isFile() && cached.length() == output.length) return cached;
        File destination = new File(cacheDirectory, "catalog-" + outputDigest + ".bundle");
        AtomicFile atomic = new AtomicFile(destination);
        FileOutputStream stream = null;
        try {
            stream = atomic.startWrite();
            stream.write(output);
            atomic.finishWrite(stream);
            stream = null;
        } finally {
            if (stream != null) atomic.failWrite(stream);
        }
        if (!destination.isFile() || destination.length() != output.length) {
            throw new IOException("Derived bundle write incomplete");
        }
        patchedByDigest.put(outputDigest, destination);
        CatalogHook.log(dial ? "Verified dial download-only terminals and model-pair cache keys"
                : "Verified RN common bundle redirected to derived catalog bundle");
        return destination;
    }

    private File skip(String reason) {
        try { AssetFactoryTrace.INSTANCE.skipped(reason); } catch (Throwable ignored) {}
        try { DiagnosticTrace.INSTANCE.bundleSkipped(reason); } catch (Throwable ignored) {}
        // This method runs under patchFile's monitor. Bound diagnostics and never print paths/data.
        if (reportedSkips.size() < 8 && reportedSkips.add(reason)) {
            CatalogHook.log("RN bundle skipped: " + reason);
        }
        return null;
    }

    private static byte[] readBounded(File file) throws IOException {
        try (FileInputStream stream = new FileInputStream(file)) {
            return readBounded(stream);
        }
    }

    private static byte[] readBounded(InputStream stream) throws IOException {
        try (ByteArrayOutputStream buffer = new ByteArrayOutputStream(32768)) {
            byte[] chunk = new byte[32768];
            int count;
            while ((count = stream.read(chunk)) != -1) {
                if ((long) buffer.size() + count > MAX_BYTES) {
                    throw new IOException("Bundle exceeded size limit");
                }
                buffer.write(chunk, 0, count);
            }
            return buffer.toByteArray();
        }
    }

    private static String sha256(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder hex = new StringBuilder(64);
        for (byte value : digest) {
            hex.append(Character.forDigit((value >>> 4) & 15, 16));
            hex.append(Character.forDigit(value & 15, 16));
        }
        return hex.toString();
    }
}
