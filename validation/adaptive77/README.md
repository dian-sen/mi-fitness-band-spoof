# Adaptive 0.7.7 actual-pipeline matrix

This standalone suite compiles the current production AdaptiveCapabilityProfile, all seven JavaScript patchers and BundleFilePatcher. It invokes the real capability inspection and the real file/asset pipeline. It reuses the existing catalog75 Android Context/AssetManager/AtomicFile and diagnostic stubs without editing them. It does not mock the capability decision, redirect decision or output bytes.

Run only after the production owner declares the profile/patchers/pipeline stable. From the project root, using Python 3, JDK 17+ and Node:

~~~powershell
$Jdk = 'PATH/TO/JDK-17-OR-NEWER'
$Node = 'PATH/TO/node.exe'
$Fixtures = 'PATH/TO/EXTERNAL/CALLER-OWNED/FIXTURES'
python validation/adaptive77/run_adaptive77.py --java-home $Jdk --node $Node `
  "$Fixtures/builtin-dial-359001.js" `
  "$Fixtures/builtin-dial-359002.js" `
  "$Fixtures/builtin-dial-361000.js" `
  "$Fixtures/builtin-common-361000.js" `
  "$Fixtures/dial-current.js" `
  "$Fixtures/common-original.js" `
  "$Fixtures/builtin-common-359002.js"
~~~

All seven positional fixtures are external caller-owned files, in exactly the order above. Their actual full SHA-256 and byte length are recorded and checked against independently pinned known digests. No vendor bundle is stored in the test source. Every run creates a fresh build/run-* directory holding generated mutations, derived outputs, compilation/execution logs and the final report. Nothing outside this directory is written by the runner, except the pre-existing production pipeline's test-owned cache within the same run directory.

## Comparisons and expectations

- Each fixture exercises same/cross model and catalog false/true: 28 known actual-pipeline controls and 28 unknown-SHA counterparts.
- Unknown SHA is created by two independent, globally unique complete block-comment tokens. The first precedes the original bootstrap; the second is inserted at the existing final nonempty line's start, before a non-registration runtime or source-map line. No newline or original character is added, removed or normalized, and complete reviewed Metro scopes remain untouched. Appending a token directly to a DIAL runtime line changes the audited executable envelope, while appending it after a COMMON source-map line places it inside that line comment; neither constructs the intended independent harmless comment. Each complete token must occur exactly once in actual output, with the first before the original bootstrap and the second after it in original order. Delete ONLY those two exact tokens: every remaining byte must equal the known actual output for the same configuration. literalWrapperEquality is diagnostic only because loggers and terminal markers surround or alter tail code.
- Complete necessary scopes are mutated by changing one factory parameter character, removing a scope, changing a near anchor, changing registration id, changing dependencies, commenting a real scope, duplicating it, or registering another factory with the same module id before/after/on the same line. Replacement ids retain the canonical original family (di-N strings or decimal numbers), are legal and are prechecked absent from the entire original source, so an optional-scope case introduces no unrelated id grammar error or duplicate. The case records the actual capability plans and output SHA. Short-anchor-only text with no Metro registrations must be rejected by both the DownloadOnly patcher and BundleFilePatcher.
- DOWNLOAD_ONLY requires all three reviewed global/UI/local scopes. Breaking any one must keep the whole cross-model DIAL bundle original, including when other observer capabilities remain available. CACHE_ISOLATION failure also keeps the whole cross-model DIAL bundle original. Same-model mode can retain verified download protection without cache/model/catalog substitution.
- REQUEST_MODEL and REQUEST_OBSERVER share their complete global/local scopes with DOWNLOAD_ONLY. A genuine mutation inside these scopes is therefore a mandatory-base failure, not an independent REQUEST-only degradation. The suite does not invent such a case.
- DIAL_CATALOG has an independent network API scope in three DIAL families; the built-in 3.59.2 DIAL DECRYPTED_OBSERVER has an independent file-controller scope. Drift/removal/id/dependency changes there must retain actual download protection and cache isolation while dropping the changed optional capability. Duplicate scope/id ambiguity may conservatively reject the whole bundle.
- COMMON DECRYPTED_OBSERVER's encryption scope is independent of COMMON_CATALOG. Cross-model COMMON catalog must survive that observer's loss; same-model COMMON has no remaining modification and must not redirect. Changing the shared Axios/catalog scope rejects both groups.
- Each of the three real COMMON inputs also receives numeric module registrations immediately before and after its unchanged actual canonical numeric module 1, selected by exact registration id from the full original source rather than the Axios anchor (whose actual id is 1243). The raw ids are leading-zero literals 01, 001 and 0173, unsafe integers 9007199254740992 and 9007199254740993 individually, and that unsafe pair together: 36 additional counterexamples. Every original character and reviewed scope must remain intact, the resulting full SHA must be unknown, every profile capability must be absent, the actual pipeline must return null, and caller-owned bytes must remain unchanged.
- Cross-family concatenation uses actual reviewed 3.61.0 DIAL and COMMON scopes, remains below 8 MiB, and must not select a family by match order.
- Appending an unclosed block comment, unclosed factory registration or unclosed string to each complete real input must reject every capability and avoid redirecting. Every real input is also padded beyond 8 MiB to verify that intact reviewed scopes cannot bypass the size bound.
- Forged, null, missing or mismatched supplied digests admit no profile capability. The production digest-taking patchers must preserve their existing null/object-identity refusal semantics. Null/disabled policies, unexpected/missing paths, malformed UTF-8, empty/oversized inputs and unavailable cache construction are exercised through their real APIs and checked for original-byte preservation.

## JavaScript checks

Every distinct derived byte stream is checked with Node --check; repeated identical outputs share the exact syntax verdict, and every output path/digest is recorded. The test does not execute a fake reimplementation of vendor logic.

Strictness tests prepend a harmless block comment followed by use strict, multiple directives, BOM/comments, and ASI-separated directives to each real DIAL input. No comment deletion or normalization is applied to these cases. The test extracts the actual output prefix before the original bootstrap, including every inserted logger statement, and executes that prefix plus a function-this probe with Node VM. Original strict input and actual selected output must both return true for this===undefined; known sloppy output is the false control. Thus a logger moved in front of the directive fails the semantic assertion. The real app's network/bootstrap code is not executed.

The final report records actual scenario/assertion counts, all Java failures, syntax and semantic results, caller fixture SHA-256, and hashes of every compiled production/test source before and after execution. A production edit during the run makes the run fail instead of declaring an unstable snapshot validated. A conflicting expected/actual result is evidence to report to the production owner; this suite never modifies production to make a test pass.

No Gradle, Android device, business-network request or publishing operation is performed. JVM/Node results are offline validation, not claims of compatibility with untested app/device versions.
