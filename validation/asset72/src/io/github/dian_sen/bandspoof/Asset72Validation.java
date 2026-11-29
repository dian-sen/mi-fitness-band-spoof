package io.github.dian_sen.bandspoof;

import android.content.Context;
import android.content.res.AssetManager;
import com.facebook.react.bridge.JSBundleLoader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Independent desktop JVM validation. Real production classes, explicitly simulated platform edges.
 * No device, APK, Xposed framework, RN runtime, or JavaScript engine is used by this harness. */
public final class Asset72Validation {
    private static final String COMMON_SHA = "e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6";
    private static final String DIAL_SHA = "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622";
    private static final String CATALOG = "__MI_FITNESS_CATALOG_DETAIL_V2__";
    private static final String GUARD = "__MI_FITNESS_DOWNLOAD_ONLY_V1__";
    private static final String CACHE = "__MI_FITNESS_CATALOG_CACHE_V1__";
    private static final String MODEL = "__MI_FITNESS_DOWNLOAD_MODEL72_V1__";
    private static final String OBSERVER = "__MI_FITNESS_DECRYPTED_BIZ69_V1__";
    private static final ModelPolicy CROSS = new ModelPolicy(true, "hualai.watch.v3", "xiaomi.watch.v5");
    private static final ModelPolicy SAME = new ModelPolicy(true, "hualai.watch.v3", "hualai.watch.v3");
    private static final String ASSET_PATH = "builtin/361/index.android.bundle";
    private static final String ASSET_URL = "assets://" + ASSET_PATH;
    private static final Method ASSET_METHOD;
    private static final ClassLoader LOADER = Asset72Validation.class.getClassLoader();
    private static final Map<String, String> expectedOutputHashes = new LinkedHashMap<>();
    private static Path root, variants;
    private static String current;
    private static int checks, failed, scenarios, failedScenarios;
    private static Fixture common, dial;

    static {
        try { ASSET_METHOD = JSBundleLoader.class.getDeclaredMethod("createAssetLoader", Context.class, String.class, boolean.class); }
        catch (NoSuchMethodException impossible) { throw new ExceptionInInitializerError(impossible); }
    }

    private interface Checked { void run() throws Throwable; }
    private static final class Fixture {
        final String kind, expectedSha;
        final Path source;
        final byte[] original;
        Fixture(String kind, String expectedSha, Path source) throws IOException {
            this.kind = kind; this.expectedSha = expectedSha; this.source = source;
            this.original = Files.readAllBytes(source);
        }
    }
    /** Uses the actual abstract Context getter interface; the simulated AssetManager stays final. */
    private static final class TestContext extends Context {
        final File cache;
        final AssetManager assets = new AssetManager();
        RuntimeException assetGetterFailure;
        boolean nullAssets;
        TestContext(Path cache) throws IOException { this.cache = Files.createDirectories(cache).toFile(); }
        @Override public File getCacheDir() { return cache; }
        @Override public AssetManager getAssets() {
            if (assetGetterFailure != null) throw assetGetterFailure;
            return nullAssets ? null : assets;
        }
    }
    private static final class Outcome {
        final HookCall call;
        final Object originalResult;
        final Throwable originalThrowable;
        Outcome(HookCall call, Object originalResult, Throwable originalThrowable) {
            this.call = call; this.originalResult = originalResult; this.originalThrowable = originalThrowable;
        }
        Object valueOrThrow() throws Throwable {
            if (call.hasThrowable()) throw call.getThrowable();
            return call.getResult();
        }
    }
    /** Captures the REAL callbacks installed by production; no callback logic is reimplemented. */
    private static final class FakeEngine implements HookEngine {
        final Map<Method, HookCallback> callbacks = new LinkedHashMap<>();
        final List<Method> attempts = new ArrayList<>();
        Predicate<Method> reject = method -> false;
        final RuntimeException registrationFailure = new RuntimeException("SIMULATED hook registration failure");
        @Override public HookCallback.Unhook hook(Method method, HookCallback callback) {
            attempts.add(method);
            if (reject.test(method)) throw registrationFailure;
            callbacks.put(method, callback);
            return () -> callbacks.remove(method);
        }
        Outcome invoke(Method method, Object receiver, Object[] arguments) throws Throwable {
            HookCall call = new HookCall(method, receiver, arguments);
            HookCallback callback = callbacks.get(method);
            if (callback != null) callback.beforeHookedMethod(call);
            Object originalResult = null;
            Throwable originalThrowable = null;
            if (!call.returnsEarly()) {
                try { originalResult = method.invoke(receiver, arguments); }
                catch (InvocationTargetException wrapped) { originalThrowable = wrapped.getCause(); }
                call.originalCompleted(originalResult, originalThrowable);
            }
            if (callback != null) callback.afterHookedMethod(call);
            return new Outcome(call, originalResult, originalThrowable);
        }
    }
    private static TestContext context(String name) throws IOException { return new TestContext(root.resolve(current).resolve(name)); }
    private static FakeEngine install(TestContext context, ModelPolicy policy) throws IOException {
        FakeEngine engine = new FakeEngine();
        AssetBundleHooks.install(LOADER, new BundleFilePatcher(context), policy, engine);
        check("real_after_callback_captured", engine.callbacks.size() == 1 && engine.callbacks.containsKey(ASSET_METHOD),
                map("methods", engine.callbacks.size(), "declaringClass", ASSET_METHOD.getDeclaringClass().getName()));
        return engine;
    }
    private static String outputKey(Fixture fixture, ModelPolicy policy, boolean ready) {
        return fixture.kind + "/" + (policy.spoofModel ? "cross" : "same") + "/observer=" + ready;
    }
    private static Path copiedInput(Fixture fixture, String name) throws IOException {
        Path file = root.resolve(current).resolve(name).resolve("index.android.bundle");
        Files.createDirectories(file.getParent()); Files.write(file, fixture.original); return file;
    }
    private static void fixturePair(Fixture fixture, ModelPolicy policy, boolean ready) throws Throwable {
        BusinessDiagnostics.simulatedReady = ready;
        TestContext assetContext = context("asset-cache"), fileContext = context("file-cache");
        assetContext.assets.add(ASSET_PATH, fixture.original);
        Path input = copiedInput(fixture, "input");
        BundleFilePatcher assetPatcher = new BundleFilePatcher(assetContext), filePatcher = new BundleFilePatcher(fileContext);
        File fromAsset = assetPatcher.patchAsset(assetContext.getAssets(), ASSET_URL, policy);
        File fromFile = filePatcher.patchFile(input.toString(), policy);
        boolean expectedDerived = !fixture.kind.equals("common") || policy.spoofModel || ready;
        check("expected_derivation", (fromAsset != null) == expectedDerived && (fromFile != null) == expectedDerived,
                map("expectedDerived", expectedDerived, "assetDerived", fromAsset != null, "fileDerived", fromFile != null));
        check("file_input_bytes_unchanged", Arrays.equals(Files.readAllBytes(input), fixture.original), map("inputSha256", sha(Files.readAllBytes(input))));
        check("original_fixture_bytes_unchanged", Arrays.equals(Files.readAllBytes(fixture.source), fixture.original), map("sourceSha256", sha(Files.readAllBytes(fixture.source))));
        check("asset_stream_closed", assetContext.assets.opens == 1 && assetContext.assets.closes == 1,
                map("opens", assetContext.assets.opens, "closes", assetContext.assets.closes));
        if (!expectedDerived) {
            check("same_common_without_receiver_keeps_original", fromAsset == null && fromFile == null, "Documented production readiness gate");
            return;
        }
        byte[] a = Files.readAllBytes(fromAsset.toPath()), f = Files.readAllBytes(fromFile.toPath());
        String hash = sha(a), text = new String(a, StandardCharsets.UTF_8);
        check("independently_derived_asset_file_bytes_equal", Arrays.equals(a, f),
                map("assetSha256", hash, "fileSha256", sha(f), "bytes", a.length, "assetPath", fromAsset.toString(), "filePath", fromFile.toString()));
        check("separate_derived_cache_files", !fromAsset.getCanonicalPath().equals(fromFile.getCanonicalPath())
                && fromAsset.toPath().toRealPath().startsWith(assetContext.cache.toPath().toRealPath())
                && fromFile.toPath().toRealPath().startsWith(fileContext.cache.toPath().toRealPath()), "Independent BundleFilePatcher instances and cache directories");
        check("derived_bytes_differ_from_original", !Arrays.equals(a, fixture.original), map("originalBytes", fixture.original.length, "derivedBytes", a.length));
        boolean isDial = fixture.kind.equals("dial");
        check("catalog_marker_support", text.contains(CATALOG) == (!isDial && policy.spoofModel), map("present", text.contains(CATALOG)));
        check("download_only_marker_support", text.contains(GUARD) == isDial, map("present", text.contains(GUARD)));
        check("cache_marker_support", text.contains(CACHE) == (isDial && policy.spoofModel), map("present", text.contains(CACHE)));
        check("model72_marker_support", text.contains(MODEL) == (isDial && policy.spoofModel), map("present", text.contains(MODEL)));
        check("observer_marker_support", text.contains(OBSERVER) == (!isDial && ready), map("present", text.contains(OBSERVER)));
        if (isDial && policy.spoofModel) {
            check("cross_policy_cache_pair_present", text.contains("__mfc_" + policy.sourceModel + "__" + policy.targetModel), "Source/target cache namespace in actual final bytes");
        }
        File againAsset = assetPatcher.patchAsset(assetContext.getAssets(), ASSET_URL, policy);
        File againFile = filePatcher.patchFile(input.toString(), policy);
        check("repeated_asset_and_file_results_stable", fromAsset.equals(againAsset) && fromFile.equals(againFile)
                && Arrays.equals(a, Files.readAllBytes(againAsset.toPath())) && Arrays.equals(f, Files.readAllBytes(againFile.toPath())), map("outputSha256", hash));
        expectedOutputHashes.put(outputKey(fixture, policy, ready), hash);
    }
    private static void factorySuccess(Fixture fixture, ModelPolicy policy, boolean sync) throws Throwable {
        BusinessDiagnostics.simulatedReady = true;
        JSBundleLoader.reset();
        TestContext context = context("cache"); context.assets.add(ASSET_PATH, fixture.original);
        FakeEngine engine = install(context, policy);
        Object[] args = {context, ASSET_URL, sync};
        Outcome outcome = engine.invoke(ASSET_METHOD, null, args);
        Object result = outcome.valueOrThrow();
        List<String> trace = ModuleLog.lines.stream().filter(line -> line.contains("ASSETTRACE73 #")).toList();
        check("factory_trace_enter_redirect_pair", trace.size() == 2 && trace.get(0).contains(" ENTER source=ASSET")
                && trace.get(1).contains(" OUTCOME source=ASSET state=REDIRECTED")
                && trace.get(0).split(" ")[1].equals(trace.get(1).split(" ")[1]), trace);
        check("actual_asset_factory_executed_once", JSBundleLoader.assetCalls == 1, map("assetCalls", JSBundleLoader.assetCalls));
        check("file_factory_executed_once", JSBundleLoader.fileCalls == 1, map("fileCalls", JSBundleLoader.fileCalls));
        check("original_factory_returned_loader", outcome.originalResult instanceof JSBundleLoader && ((JSBundleLoader) outcome.originalResult).kind.equals("asset"), "Actual stub factory invocation, not HookCall-injected result");
        check("returned_loader_replaced", result instanceof JSBundleLoader && result != outcome.originalResult, "Replacement is an instance of the exact factory owner");
        JSBundleLoader replacement = (JSBundleLoader) result;
        check("only_file_path_redirected", replacement.kind.equals("file") && replacement.file != null && new File(replacement.file).isFile()
                && replacement.sourceUrl.equals(ASSET_URL) && replacement.sync == sync,
                map("derivedPath", replacement.file, "sourceUrl", replacement.sourceUrl, "sync", replacement.sync));
        check("file_factory_argument_identity_preserved", JSBundleLoader.fileUrl == ASSET_URL && JSBundleLoader.fileSync == sync
                && JSBundleLoader.assetContext == context && JSBundleLoader.assetUrl == ASSET_URL && JSBundleLoader.assetSync == sync,
                "Original URL reference and boolean forwarded to file factory");
        check("original_callback_args_unchanged", args[0] == context && args[1] == ASSET_URL && args[2].equals(sync), "No input args were rewritten");
        check("factory_output_matches_patch_file_baseline", sha(Files.readAllBytes(Path.of(replacement.file))).equals(expectedOutputHashes.get(outputKey(fixture, policy, true))),
                map("actualSha256", sha(Files.readAllBytes(Path.of(replacement.file))), "baselineSha256", expectedOutputHashes.get(outputKey(fixture, policy, true))));
        check("original_asset_loader_unchanged", ((JSBundleLoader) outcome.originalResult).file == null && ((JSBundleLoader) outcome.originalResult).sourceUrl == ASSET_URL,
                "Original object fields are intact");
        check("factory_stream_closed", context.assets.opens == 1 && context.assets.closes == 1, map("opens", context.assets.opens, "closes", context.assets.closes));
    }
    private static void factoryUnknownSha() throws Throwable {
        BusinessDiagnostics.simulatedReady = true; JSBundleLoader.reset();
        byte[] unknown = common.original.clone(); unknown[0] ^= 1; // Change the reviewed runtime envelope, not an unrelated module.
        TestContext context = context("unknown-trace"); context.assets.add(ASSET_PATH, unknown);
        FakeEngine engine = install(context, CROSS);
        Outcome outcome = engine.invoke(ASSET_METHOD, null, new Object[] {context, ASSET_URL, false});
        check("unknown_sha_keeps_real_loader", outcome.valueOrThrow() == outcome.originalResult, "Original loader identity");
        List<String> trace = ModuleLog.lines.stream().filter(line -> line.contains("ASSETTRACE73 #")).toList();
        check("unknown_sha_has_correlated_enter_skip_outcome", trace.size() == 3
                && trace.get(0).contains(" ENTER source=ASSET")
                && trace.get(1).contains(" SKIP source=ASSET reason=other")
                && trace.get(2).contains(" OUTCOME source=ASSET state=NO_REDIRECT")
                && trace.get(0).split(" ")[1].equals(trace.get(1).split(" ")[1])
                && trace.get(1).split(" ")[1].equals(trace.get(2).split(" ")[1]), trace);
        check("asset_trace_does_not_log_bundle_sha", !String.join("\n", trace).contains(sha(unknown)), trace);
    }

    private static void retained(Outcome outcome, int expectedFileCalls, AssetManager assets, int expectedOpens, int expectedCloses) throws Throwable {
        check("original_factory_object_identity_retained", outcome.call.getResult() == outcome.originalResult, "Object identity, not equals()");
        check("original_factory_throwable_identity_retained", outcome.call.getThrowable() == outcome.originalThrowable, "Same throwable reference, including null");
        check("replacement_factory_calls", JSBundleLoader.fileCalls == expectedFileCalls, map("expected", expectedFileCalls, "actual", JSBundleLoader.fileCalls));
        check("asset_stream_counts", assets.opens == expectedOpens && assets.closes == expectedCloses,
                map("expectedOpens", expectedOpens, "opens", assets.opens, "expectedCloses", expectedCloses, "closes", assets.closes));
        if (outcome.originalThrowable == null) check("externally_returned_identity_retained", outcome.valueOrThrow() == outcome.originalResult, "Caller receives the original object/null");
        else {
            Throwable caught = null;
            try { outcome.valueOrThrow(); } catch (Throwable failure) { caught = failure; }
            check("externally_thrown_identity_retained", caught == outcome.originalThrowable, "Caller sees the exact original Throwable object");
        }
    }
    private static void unavailableAsset(String label, AssetManager.Source source, int closes) throws Throwable {
        BusinessDiagnostics.simulatedReady = true; JSBundleLoader.reset();
        TestContext context = context("cache"); context.assets.add(ASSET_PATH, source);
        FakeEngine engine = install(context, CROSS);
        Outcome outcome = engine.invoke(ASSET_METHOD, null, new Object[] {context, ASSET_URL, false});
        check("real_original_factory_succeeded", outcome.originalResult instanceof JSBundleLoader && outcome.originalThrowable == null, label);
        retained(outcome, 0, context.assets, 1, closes);
    }
    private static void unsafePaths() throws Throwable {
        TestContext context = context("cache");
        BundleFilePatcher patcher = new BundleFilePatcher(context);
        FakeEngine engine = new FakeEngine(); AssetBundleHooks.install(LOADER, patcher, CROSS, engine);
        String[] invalid = {null, "", "assets://", "Assets://index.android.bundle", "ASSETS://index.android.bundle", "asset://index.android.bundle",
                "assets:/index.android.bundle", "assets:///index.android.bundle", "file://index.android.bundle", "https://x/index.android.bundle",
                "assets://../index.android.bundle", "assets://./index.android.bundle", "assets://a/../index.android.bundle", "assets://a/./index.android.bundle",
                "assets://a//index.android.bundle", "assets://a/index.android.bundle/", "assets://a\\index.android.bundle",
                "assets://a/index.android.bundle?x=1", "assets://a/index.android.bundle#fragment", "assets://%2e%2e/index.android.bundle",
                "assets://a%2fb/index.android.bundle", "assets://a b/index.android.bundle", "assets://中文/index.android.bundle", "assets://a\u0000/index.android.bundle",
                "assets://a:1/index.android.bundle", "assets://a/Index.android.bundle", "assets://a/index.android.bundle.js", "assets://a/not-a-bundle.js",
                "assets://aa/" + "a/".repeat(501) + "index.android.bundle"};
        for (int i = 0; i < invalid.length; i++) {
            String url = invalid[i];
            check("unsafe_parser_" + i, AssetBundlePath.fromUrl(url) == null, map("url", url));
            check("unsafe_patch_does_not_open_" + i, patcher.patchAsset(context.assets, url, CROSS) == null && context.assets.opens == 0, map("url", url, "opens", context.assets.opens));
            JSBundleLoader.reset();
            Outcome outcome = engine.invoke(ASSET_METHOD, null, new Object[] {context, url, true});
            check("unsafe_factory_keeps_object_" + i, outcome.call.getResult() == outcome.originalResult && outcome.call.getThrowable() == null
                    && context.assets.opens == 0 && JSBundleLoader.fileCalls == 0, map("url", url));
        }
    }
    private static void safePaths() throws Throwable {
        TestContext context = context("cache"); BundleFilePatcher patcher = new BundleFilePatcher(context);
        String maxPath = "a/".repeat(502) + "index.android.bundle";
        // 502*2 + 20 = 1024 characters, without any oversized path segment.
        check("maximum_safe_path_length", maxPath.length() == 1024, map("length", maxPath.length()));
        String[] paths = {"index.android.bundle", "a-b_C.1/x_y-z.2/index.android.bundle", maxPath};
        for (int i = 0; i < paths.length; i++) {
            String path = paths[i], url = "assets://" + path;
            context.assets.add(path, new byte[] {1});
            int opens = context.assets.opens, closes = context.assets.closes;
            check("safe_parser_exact_" + i, path.equals(AssetBundlePath.fromUrl(url)), map("path", path));
            check("safe_path_opened_exactly_" + i, patcher.patchAsset(context.assets, url, CROSS) == null && context.assets.opens == opens + 1
                    && context.assets.closes == closes + 1 && path.equals(context.assets.lastPath), map("openedPath", context.assets.lastPath));
        }
    }
    private static void factoryOriginalOutcome(Throwable failure, boolean nullResult) throws Throwable {
        JSBundleLoader.reset(); BusinessDiagnostics.simulatedReady = true;
        TestContext context = context("cache"); context.assets.add(ASSET_PATH, common.original);
        FakeEngine engine = install(context, CROSS);
        JSBundleLoader.assetFailure = failure; JSBundleLoader.nullAsset = nullResult;
        Outcome outcome = engine.invoke(ASSET_METHOD, null, new Object[] {context, ASSET_URL, true});
        if (failure != null) check("original_throwable_is_the_sentinel", outcome.originalThrowable == failure, map("class", failure.getClass().getName()));
        if (nullResult) check("original_result_is_null", outcome.originalResult == null, "Actual factory returned null");
        retained(outcome, 0, context.assets, 0, 0);
        List<String> trace = ModuleLog.lines.stream().filter(line -> line.contains("ASSETTRACE73 #")).toList();
        String expected = failure != null ? "ORIGINAL_THROWABLE" : "ORIGINAL_RESULT_REJECTED";
        check("original_outcome_trace", trace.size() == 2 && trace.get(0).contains(" ENTER source=ASSET")
                && trace.get(1).contains(" OUTCOME source=ASSET state=" + expected), trace);
    }
    private static void fileFactoryFailure(Throwable failure, boolean nullResult) throws Throwable {
        JSBundleLoader.reset(); BusinessDiagnostics.simulatedReady = true;
        TestContext context = context("cache"); context.assets.add(ASSET_PATH, common.original);
        FakeEngine engine = install(context, CROSS);
        JSBundleLoader.fileFailure = failure; JSBundleLoader.nullFile = nullResult;
        Outcome outcome = engine.invoke(ASSET_METHOD, null, new Object[] {context, ASSET_URL, true});
        retained(outcome, 1, context.assets, 1, 1);
        check("failed_replacement_kept_url_and_sync", JSBundleLoader.fileUrl == ASSET_URL && JSBundleLoader.fileSync, "Factory invocation preserved original source URL and boolean before failing");
    }
    private static void disabledInputs(ModelPolicy policy, boolean nullAssets, boolean throwingGetter) throws Throwable {
        JSBundleLoader.reset();
        TestContext context = context("cache"); context.assets.add(ASSET_PATH, common.original);
        context.nullAssets = nullAssets;
        if (throwingGetter) context.assetGetterFailure = new IllegalStateException("SIMULATED Context.getAssets failure");
        FakeEngine engine = install(context, policy);
        Outcome outcome = engine.invoke(ASSET_METHOD, null, new Object[] {context, ASSET_URL, false});
        retained(outcome, 0, context.assets, 0, 0);
    }
    private static void registrationFailure(boolean all) throws Throwable {
        JSBundleLoader.reset(); BusinessDiagnostics.simulatedReady = true;
        TestContext context = context("cache"); context.assets.add(ASSET_PATH, common.original);
        FakeEngine engine = new FakeEngine(); engine.reject = method -> all || method.equals(ASSET_METHOD);
        if (all) CatalogRequestHooks.install(context, LOADER, CROSS, engine);
        else AssetBundleHooks.install(LOADER, new BundleFilePatcher(context), CROSS, engine);
        check("registration_failure_caught", engine.callbacks.isEmpty() && engine.attempts.size() == (all ? 3 : 1), map("attempts", engine.attempts.size(), "callbacks", engine.callbacks.size()));
        Outcome outcome = engine.invoke(ASSET_METHOD, null, new Object[] {context, ASSET_URL, false});
        retained(outcome, 0, context.assets, 0, 0);
    }
    private static void integratedLoaders(boolean rejectReact) throws Throwable {
        integratedLoaders(rejectReact, false);
    }
    private static void integratedLoaders(boolean rejectReact, boolean catalogFor361) throws Throwable {
        JSBundleLoader.reset(); BusinessDiagnostics.simulatedReady = true;
        TestContext context = context("cache"); context.assets.add(ASSET_PATH, dial.original);
        Path input = copiedInput(dial, "input");
        FakeEngine engine = new FakeEngine();
        if (rejectReact) engine.reject = method -> method.getDeclaringClass().getName().equals("com.facebook.react.bridge.CatalystInstanceImpl");
        String expectedHash = expectedOutputHashes.get(outputKey(dial, CROSS, true));
        if (catalogFor361) {
            File baseline = new BundleFilePatcher(context("catalog-file-baseline"), true).patchFile(input.toString(), CROSS);
            check("enabled_catalog_file_baseline", baseline != null, "Explicit enabled policy has a complete derived baseline");
            byte[] expectedBytes = Files.readAllBytes(baseline.toPath());
            check("enabled_catalog_marker", new String(expectedBytes, StandardCharsets.UTF_8).contains(DialCatalogPatcher.MARKER), "Enabled baseline includes the separately behavior-tested catalogue layer");
            expectedHash = sha(expectedBytes);
        }
        CatalogRequestHooks.install(context, LOADER, CROSS, engine, catalogFor361);
        check("independent_hook_registration", engine.callbacks.size() == (rejectReact ? 2 : 3), map("callbacks", engine.callbacks.size(), "attempts", engine.attempts.size()));
        Outcome asset = engine.invoke(ASSET_METHOD, null, new Object[] {context, ASSET_URL, false});
        check("asset_after_survives_other_registration_failure", asset.call.getResult() != asset.originalResult && asset.call.getResult() instanceof JSBundleLoader, "Real CatalogRequestHooks.install installed the asset callback");
        JSBundleLoader assetReplacement = (JSBundleLoader) asset.valueOrThrow();
        check("asset_after_complete_final_bytes", assetReplacement.file != null && sha(Files.readAllBytes(Path.of(assetReplacement.file))).equals(expectedHash), "Asset callback preserves complete bytes for the explicit catalog policy");
        Class<?>[] owners = {com.facebook.react.bridge.CatalystInstanceImpl.class, com.facebook.yrn.cxx.bridge.YRNCatalystInstanceImpl.class};
        for (Class<?> owner : owners) {
            Object receiver = owner.getDeclaredConstructor().newInstance();
            Method method = owner.getDeclaredMethod("loadScriptFromFile", String.class, String.class, boolean.class);
            String url = "original-source-url-for-" + owner.getSimpleName();
            Object[] args = {input.toString(), url, true};
            Outcome load = engine.invoke(method, receiver, args);
            load.valueOrThrow();
            boolean expectedRedirect = !(rejectReact && owner == com.facebook.react.bridge.CatalystInstanceImpl.class);
            String actual = (String) owner.getField("file").get(receiver);
            check("file_loader_path_" + owner.getSimpleName(), !actual.equals(input.toString()) == expectedRedirect, map("redirected", !actual.equals(input.toString()), "expected", expectedRedirect));
            check("file_loader_url_sync_" + owner.getSimpleName(), owner.getField("sourceUrl").get(receiver) == url
                    && owner.getField("sync").getBoolean(receiver) && args[1] == url && args[2].equals(true), "Real before callback preserved sourceURL and boolean");
            if (expectedRedirect) check("file_loader_final_bytes_" + owner.getSimpleName(), sha(Files.readAllBytes(Path.of(actual))).equals(expectedHash), "Same final bytes as independent file/asset baseline");
        }
        check("integrated_file_input_unchanged", Arrays.equals(Files.readAllBytes(input), dial.original), map("sha256", sha(Files.readAllBytes(input))));
    }
    /** Child-first ONLY for the RN owner, so return/signature mismatches are JVM-real contracts. */
    private static final class FactoryLoader extends URLClassLoader {
        private final boolean absent;
        FactoryLoader(Path directory, boolean absent) throws IOException { super(new URL[] {directory.toUri().toURL()}, LOADER); this.absent = absent; }
        @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (!name.equals("com.facebook.react.bridge.JSBundleLoader") && !name.startsWith("com.facebook.react.bridge.JSBundleLoader$")) return super.loadClass(name, resolve);
            if (absent) throw new ClassNotFoundException("SIMULATED absent factory class");
            synchronized (getClassLoadingLock(name)) {
                Class<?> found = findLoadedClass(name);
                if (found == null) found = findClass(name);
                if (resolve) resolveClass(found);
                return found;
            }
        }
    }
    private static void rejectedContract(String variant) throws Throwable {
        BusinessDiagnostics.simulatedReady = true;
        TestContext context = context("cache"); context.assets.add(ASSET_PATH, common.original);
        FakeEngine engine = new FakeEngine();
        try (FactoryLoader loader = new FactoryLoader(variants.resolve(variant).resolve("classes"), variant.equals("absent"))) {
            AssetBundleHooks.install(loader, new BundleFilePatcher(context), CROSS, engine);
            check("bad_contract_not_registered", engine.attempts.isEmpty() && engine.callbacks.isEmpty(), map("variant", variant));
            check("bad_contract_did_not_open_asset", context.assets.opens == 0, map("opens", context.assets.opens));
            if (variant.equals("bad-file-return") || variant.equals("nonstatic-file") || variant.equals("missing-file") || variant.equals("bad-asset-return")) {
                Class<?> owner = Class.forName("com.facebook.react.bridge.JSBundleLoader", false, loader);
                Method method = owner.getDeclaredMethod("createAssetLoader", Context.class, String.class, boolean.class);
                Outcome original = engine.invoke(method, null, new Object[] {context, ASSET_URL, true});
                check("rejected_contract_original_factory_unaffected", original.valueOrThrow() == original.originalResult && original.originalResult != null, "Original factory runs normally with no hook attached");
            }
        }
    }
    private static void patchFileEdges() throws Throwable {
        BusinessDiagnostics.simulatedReady = true; TestContext context = context("cache"); BundleFilePatcher patcher = new BundleFilePatcher(context);
        Path wrong = root.resolve(current).resolve("wrong-name.bundle"); Files.write(wrong, common.original);
        check("file_wrong_basename_rejected", patcher.patchFile(wrong.toString(), CROSS) == null, "No path guessing");
        check("file_null_rejected", patcher.patchFile(null, CROSS) == null, "Null path retains input");
        check("file_missing_rejected", patcher.patchFile(root.resolve(current).resolve("missing/index.android.bundle").toString(), CROSS) == null, "Missing file retains input");
        Path empty = root.resolve(current).resolve("empty/index.android.bundle"); Files.createDirectories(empty.getParent()); Files.write(empty, new byte[0]);
        check("file_empty_rejected", patcher.patchFile(empty.toString(), CROSS) == null, "Zero bytes");
        Path over = root.resolve(current).resolve("over/index.android.bundle"); Files.createDirectories(over.getParent()); Files.write(over, new byte[8 * 1024 * 1024 + 1]);
        check("file_oversize_rejected", patcher.patchFile(over.toString(), CROSS) == null, "8 MiB + 1 byte");
        Path unknown = root.resolve(current).resolve("unknown/index.android.bundle"); Files.createDirectories(unknown.getParent()); Files.writeString(unknown, "/* unknown sha */");
        byte[] before = Files.readAllBytes(unknown);
        check("file_unknown_sha_rejected", patcher.patchFile(unknown.toString(), CROSS) == null && Arrays.equals(before, Files.readAllBytes(unknown)), "Unknown content remains unchanged");
    }
    private static void check(String id, boolean condition, Object evidence) {
        checks++; if (!condition) failed++;
        emit(map("kind", "check", "scenario", current, "id", id, "status", condition ? "passed" : "failed", "evidence", evidence));
        if (!condition) throw new AssertionError(current + ": " + id);
    }
    private static void scenario(String name, String description, Checked action) {
        current = name; scenarios++; int start = checks, failures = failed; long begin = System.nanoTime();
        ModuleLog.reset(); DiagnosticTrace.INSTANCE.events.clear();
        try { action.run(); }
        catch (Throwable failure) {
            if (!(failure instanceof AssertionError)) { failed++; checks++; emit(map("kind", "check", "scenario", current, "id", "unexpected_exception", "status", "failed", "evidence", failure.toString())); }
            failure.printStackTrace(System.err);
        }
        boolean passed = failed == failures;
        if (!passed) failedScenarios++;
        emit(map("kind", "scenario", "id", name, "description", description, "status", passed ? "passed" : "failed", "checks", checks - start,
                "elapsedMillis", (System.nanoTime() - begin) / 1_000_000, "productionLogs", new ArrayList<>(ModuleLog.lines), "diagnosticStubEvents", new ArrayList<>(DiagnosticTrace.INSTANCE.events)));
    }
    private static Map<String, Object> map(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) result.put((String) pairs[i], pairs[i + 1]);
        return result;
    }
    private static String sha(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes); StringBuilder out = new StringBuilder();
        for (byte b : digest) out.append(String.format("%02x", b & 255)); return out.toString();
    }
    private static void emit(Object value) { System.out.println(json(value)); }
    private static String json(Object value) {
        if (value == null) return "null";
        if (value instanceof Boolean || value instanceof Number) return value.toString();
        if (value instanceof Map<?, ?>) {
            StringBuilder out = new StringBuilder("{"); boolean first = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) { if (!first) out.append(','); first = false; out.append(json(e.getKey().toString())).append(':').append(json(e.getValue())); }
            return out.append('}').toString();
        }
        if (value instanceof Iterable<?>) {
            StringBuilder out = new StringBuilder("["); boolean first = true;
            for (Object item : (Iterable<?>) value) { if (!first) out.append(','); first = false; out.append(json(item)); } return out.append(']').toString();
        }
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toString().toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c == '\n') out.append("\\n");
            else if (c == '\r') out.append("\\r");
            else if (c == '\t') out.append("\\t");
            else if (c < 32) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 4) throw new IllegalArgumentException("commonFixture dialFixture writableRunDirectory variantClassesDirectory");
        common = new Fixture("common", COMMON_SHA, Path.of(args[0])); dial = new Fixture("dial", DIAL_SHA, Path.of(args[1]));
        root = Files.createDirectories(Path.of(args[2])); variants = Path.of(args[3]);
        scenario("fixture-identities", "Only the complete original allowlisted 3.61 fixtures are accepted", () -> {
            check("common_sha256", sha(common.original).equals(COMMON_SHA), map("bytes", common.original.length, "sha256", sha(common.original)));
            check("dial_sha256", sha(dial.original).equals(DIAL_SHA), map("bytes", dial.original.length, "sha256", sha(dial.original)));
        });
        for (Fixture fixture : new Fixture[] {common, dial}) for (ModelPolicy policy : new ModelPolicy[] {CROSS, SAME}) for (boolean ready : new boolean[] {true, false}) {
            scenario("bytes-" + fixture.kind + "-" + (policy.spoofModel ? "cross" : "same") + "-observer-" + ready,
                    "Independently execute real patchAsset and patchFile on complete original bytes", () -> fixturePair(fixture, policy, ready));
        }
        scenario("asset-trace-unknown-sha", "Correlate a path-free unknown-SHA skip with its asset factory outcome", Asset72Validation::factoryUnknownSha);
        scenario("original-factory-runtime-exception", "Original RuntimeException identity survives unchanged", () -> factoryOriginalOutcome(new IllegalStateException("SIMULATED original runtime failure"), false));
        scenario("original-factory-error", "Original Error identity survives unchanged", () -> factoryOriginalOutcome(new LinkageError("SIMULATED original linkage error"), false));
        scenario("original-factory-null", "Original null result stays null and opens no stream", () -> factoryOriginalOutcome(null, true));
        for (Fixture fixture : new Fixture[] {common, dial}) for (ModelPolicy policy : new ModelPolicy[] {CROSS, SAME}) for (boolean sync : new boolean[] {false, true}) {
            scenario("factory-" + fixture.kind + "-" + (policy.spoofModel ? "cross" : "same") + "-sync-" + sync,
                    "Invoke actual stub factory plus captured real after callback", () -> factorySuccess(fixture, policy, sync));
        }
        scenario("unsafe-asset-paths", "Exact assets:// scheme and path safety: invalid inputs must open zero streams", Asset72Validation::unsafePaths);
        scenario("safe-asset-paths", "Valid exact paths including the 1024-character boundary are opened verbatim", Asset72Validation::safePaths);
        byte[] unknown = common.original.clone(); unknown[0] ^= 1; // Change the reviewed runtime envelope, not an unrelated module.
        scenario("unknown-sha", "A one-byte mutation of the reviewed common runtime envelope retains the original factory object", () -> unavailableAsset("Unknown SHA", () -> new ByteArrayInputStream(unknown), 1));
        scenario("empty-asset", "An empty asset retains the original factory object", () -> unavailableAsset("Zero-byte asset", () -> new ByteArrayInputStream(new byte[0]), 1));
        scenario("exact-8mib-unknown", "Exactly 8 MiB reaches SHA rejection without exceeding the size reader", () -> unavailableAsset("Exactly 8 MiB", () -> new ByteArrayInputStream(new byte[8 * 1024 * 1024]), 1));
        scenario("over-8mib", "8 MiB + 1 is rejected and its stream is closed", () -> unavailableAsset("Over 8 MiB", () -> new ByteArrayInputStream(new byte[8 * 1024 * 1024 + 1]), 1));
        scenario("asset-open-exception", "AssetManager.open throws, original successful factory result is retained", () -> unavailableAsset("open IOException", () -> { throw new IOException("SIMULATED open failure"); }, 0));
        scenario("asset-read-exception", "Partial read throws, stream closes, original successful factory result is retained", () -> unavailableAsset("read IOException", () -> new InputStream() {
            int reads;
            @Override public int read() throws IOException { if (reads++ > 17) throw new IOException("SIMULATED read failure"); return 42; }
            @Override public int read(byte[] b, int off, int len) throws IOException { if (reads++ > 0) throw new IOException("SIMULATED read failure"); Arrays.fill(b, off, off + Math.min(17, len), (byte) 42); return Math.min(17, len); }
        }, 1));
        scenario("asset-close-exception", "A close failure after patching still retains original factory result", () -> unavailableAsset("close IOException", () -> new ByteArrayInputStream(common.original) {
            @Override public void close() throws IOException { throw new IOException("SIMULATED close failure"); }
        }, 1));
        scenario("file-factory-exception", "createFileLoader throws: original object and throwable remain unchanged", () -> fileFactoryFailure(new IllegalArgumentException("SIMULATED replacement failure"), false));
        scenario("file-factory-error", "createFileLoader Error is caught without replacing original object", () -> fileFactoryFailure(new LinkageError("SIMULATED replacement linkage error"), false));
        scenario("file-factory-null", "createFileLoader returns null: original object remains", () -> fileFactoryFailure(null, true));
        scenario("disabled-policy", "Disabled policy keeps the original object and opens no stream", () -> disabledInputs(ModelPolicy.DISABLED, false, false));
        scenario("invalid-policy", "Invalid model tokens disable policy and open no stream", () -> disabledInputs(new ModelPolicy(true, "bad/model", "target"), false, false));
        scenario("null-policy-asset", "Actual patchAsset null-policy gate opens no stream", () -> disabledInputs(null, false, false));
        scenario("null-assets-getter", "Context getter returning null keeps the original factory object", () -> disabledInputs(CROSS, true, false));
        scenario("throwing-assets-getter", "Context.getAssets RuntimeException is contained", () -> disabledInputs(CROSS, false, true));
        scenario("asset-hook-registration-failure", "A failing HookEngine.hook cannot escape AssetBundleHooks.install", () -> registrationFailure(false));
        scenario("all-loader-hook-registration-failures", "RN/YRN/asset registration failures do not escape CatalogRequestHooks.install", () -> registrationFailure(true));
        scenario("integrated-loader-callbacks", "CatalogRequestHooks installs actual RN/YRN before and asset after callbacks", () -> integratedLoaders(false));
        scenario("partial-loader-registration-failure", "A failed RN file-hook registration does not prevent YRN or asset protection", () -> integratedLoaders(true));
        scenario("integrated-catalog-loader-callbacks", "Explicit catalog policy preserves complete RN/YRN/asset output", () -> integratedLoaders(false, true));
        scenario("partial-catalog-loader-registration-failure", "Explicit catalog policy retains YRN and asset protection after RN registration failure", () -> integratedLoaders(true, true));
        for (String variant : new String[] {"bad-file-return", "bad-asset-return", "nonstatic-file", "nonstatic-asset", "missing-file", "missing-asset", "absent"}) {
            scenario("factory-contract-" + variant, "A real JVM-incompatible factory contract is rejected before registration", () -> rejectedContract(variant));
        }
        scenario("file-path-and-size-boundaries", "Real patchFile rejects unavailable, wrong-name, empty, oversize and unknown inputs", Asset72Validation::patchFileEdges);
        scenario("external-fixtures-unchanged", "Re-read originals after every scenario", () -> {
            check("common_original_bytes_unchanged", Arrays.equals(common.original, Files.readAllBytes(common.source)), map("sha256", sha(Files.readAllBytes(common.source))));
            check("dial_original_bytes_unchanged", Arrays.equals(dial.original, Files.readAllBytes(dial.source)), map("sha256", sha(Files.readAllBytes(dial.source))));
        });
        emit(map("kind", "summary", "checks", checks, "failedChecks", failed, "scenarios", scenarios, "failedScenarios", failedScenarios,
                "platform", "OFFLINE_DESKTOP_JVM_WITH_SIMULATED_ANDROID_RN_EDGES", "outputHashes", expectedOutputHashes));
        if (failed != 0) System.exit(1);
    }
}
