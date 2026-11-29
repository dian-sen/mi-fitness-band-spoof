package io.github.dian_sen.bandspoof;

import org.junit.Test;
import static org.junit.Assert.*;

/** Small independent fixtures only; full vendor inputs live in js-validation, not the APK. */
public class DecryptedJsPatcherTest {
    private static final String C = "6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899";
    private static final String H = "5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa";
    private static final String N = "e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6";
    private static final String D = "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153";

    private static String fixture(String digest) {
        return String.join("\n/*fixture-gap*/\n", DecryptedJsPatcher.requiredAnchorsForDigest(digest));
    }

    @Test public void supportsOnlyFourExactOriginalDigests() {
        assertTrue(DecryptedJsPatcher.supportsDigest(C));
        assertTrue(DecryptedJsPatcher.supportsDigest(D));
        assertTrue(DecryptedJsPatcher.supportsDigest(H));
        assertTrue(DecryptedJsPatcher.supportsDigest(N));
        assertFalse(DecryptedJsPatcher.supportsDigest(null));
        assertFalse(DecryptedJsPatcher.supportsDigest(C.toUpperCase()));
        assertFalse(DecryptedJsPatcher.supportsDigest("418736dc61c8eeed94a9853d542f865b62ea09fc008648178c6daaf31bb0630b"));
    }

    @Test public void unknownNullAndForgedKnownDigestKeepSameProtectedObject() {
        String safe = new String("/*existing-download-only-and-cache*/");
        assertSame(safe, DecryptedJsPatcher.patch("original", safe, "unknown"));
        assertSame(safe, DecryptedJsPatcher.patch(null, safe, C));
        assertSame(safe, DecryptedJsPatcher.patch(fixture(C), safe, C));
        assertSame(safe, DecryptedJsPatcher.patch(fixture(D), safe, D));
        assertNull(DecryptedJsPatcher.patch("original", null, C));
    }

    @Test public void exactEvidenceGroupsIncludeGlobalAndDetailPaths() {
        assertEquals(6, DecryptedJsPatcher.requiredAnchorsForDigest(C).length);
        assertEquals(6, DecryptedJsPatcher.requiredAnchorsForDigest(H).length);
        assertEquals(18, DecryptedJsPatcher.requiredAnchorsForDigest(D).length);
        String[] a = DecryptedJsPatcher.requiredAnchorsForDigest(C); a[0] = "mutated";
        assertNotEquals("mutated", DecryptedJsPatcher.requiredAnchorsForDigest(C)[0]);
        String[][] p = DecryptedJsPatcher.replacementsForDigest(D); p[0][0] = "mutated";
        assertNotEquals("mutated", DecryptedJsPatcher.replacementsForDigest(D)[0][0]);
        assertNull(DecryptedJsPatcher.requiredAnchorsForDigest("unknown"));
        assertNull(DecryptedJsPatcher.replacementsForDigest("unknown"));
    }

    @Test public void additiveRebuildRetainsExistingProtectionCanaries() {
        for (String hash : new String[]{C,D,H,N}) {
            String safe = "/*__MI_FITNESS_DOWNLOAD_ONLY_V1__*/\n" + fixture(hash)
                    + "\n/*__MI_FITNESS_CATALOG_CACHE_V1__*/";
            String result = DecryptedJsPatcher.applyExactGroup(safe,
                    DecryptedJsPatcher.requiredAnchorsForDigest(hash),
                    DecryptedJsPatcher.replacementsForDigest(hash));
            assertNotNull(result);
            assertTrue(result.startsWith("/*__MI_FITNESS_DOWNLOAD_ONLY_V1__*/"));
            assertTrue(result.endsWith("/*__MI_FITNESS_CATALOG_CACHE_V1__*/"));
        }
    }

    @Test public void everyMissingOrDuplicateRequiredAnchorRejectsWholeGroup() {
        for (String hash : new String[]{C,D,H,N}) {
            String base = fixture(hash);
            String[] required = DecryptedJsPatcher.requiredAnchorsForDigest(hash);
            String[][] pairs = DecryptedJsPatcher.replacementsForDigest(hash);
            for (String anchor : required) {
                assertNull(DecryptedJsPatcher.applyExactGroup(base.replace(anchor, "/*missing*/"), required, pairs));
                assertNull(DecryptedJsPatcher.applyExactGroup(base+"\n"+anchor, required, pairs));
            }
        }
    }

    @Test public void overlappingRequiredOrReplacementRangesRejectAtomically() {
        assertNull(DecryptedJsPatcher.applyExactGroup("abcdef", new String[]{"abc","cde"},
                new String[][]{{"abc","ABC"},{"cde","CDE"}}));
        assertNull(DecryptedJsPatcher.applyExactGroup("abc", new String[]{"abc"},
                new String[][]{{"abc","ONE"},{"abc","TWO"}}));
        assertNull(DecryptedJsPatcher.applyExactGroup("aaaa", new String[]{"aaa"},
                new String[][]{{"aaa","ONE"}}));
    }

    @Test public void originalOffsetRebuildCannotCascadeNewTextIntoOtherOldAnchor() {
        assertEquals("b|C", DecryptedJsPatcher.applyExactGroup("a|b", new String[]{"a","b"},
                new String[][]{{"a","b"},{"b","C"}}));
    }

    @Test public void unknownReplacementAndMalformedOrNoopPairsReject() {
        assertNull(DecryptedJsPatcher.applyExactGroup("a|b", new String[]{"a"},new String[][]{{"b","C"}}));
        assertNull(DecryptedJsPatcher.applyExactGroup("a",new String[]{"a"},new String[][]{{"a","a"}}));
        assertNull(DecryptedJsPatcher.applyExactGroup("a",new String[]{"a"},new String[][]{null}));
        assertNull(DecryptedJsPatcher.applyExactGroup("a",new String[]{"a"},new String[][]{{"a"}}));
        assertNull(DecryptedJsPatcher.applyExactGroup("a",new String[]{"a"},new String[0][]));
        assertNull(DecryptedJsPatcher.applyExactGroup("a",null,new String[][]{{"a","A"}}));
        assertNull(DecryptedJsPatcher.applyExactGroup(null,new String[]{"a"},new String[][]{{"a","A"}}));
    }

    @Test public void strictOriginalRpcBranchIsKeptVerbatim() {
        String old = "if(0===(f=T.sent).code){T.next=11;break}";
        String[][] pairs = DecryptedJsPatcher.replacementsForDigest(D);
        assertEquals(old,pairs[0][0]);
        assertTrue(pairs[0][1].endsWith(old));
        assertTrue(pairs[0][1].contains("\"RPC_CODE\",T,"));
        assertFalse(pairs[0][1].contains("f.code="));
    }

    @Test public void licenseConditionalAndExactAssignmentsAreKeptVerbatim() {
        String[][] pairs = DecryptedJsPatcher.replacementsForDigest(D);
        assertTrue(pairs[4][1].contains(pairs[4][0]));
        assertTrue(pairs[4][1].contains("\"LICENSE_BEGIN\""));
        assertTrue(pairs[4][1].contains("\"LICENSE_OK\""));
        assertFalse(pairs[4][1].contains("__mi_fitness_biz69__(r,\"LICENSE_BEGIN\",v.license"));
    }

    @Test public void commonStagesAllRetainExactPaidRequestScopes() {
        String[][] p = DecryptedJsPatcher.replacementsForDigest(C);
        assertTrue(p[0][1].contains("false,false,_,false"));
        assertTrue(p[1][1].contains("Object.getOwnPropertyDescriptor(t,\"config\")"));
        assertTrue(p[1][1].contains("false,false,v,false"));
        assertTrue(p[2][1].contains("false,false,v,false"));
        assertTrue(p[3][1].contains("false,false,v,false"));
    }

    @Test public void urlIsOnlyObservedAfterExactOriginalSelection() {
        String[][] p = DecryptedJsPatcher.replacementsForDigest(D);
        assertTrue(p[3][1].startsWith(p[3][0]+","));
        assertTrue(p[3][1].contains("\"URL_SELECTED\",v,F,"));
        assertTrue(p[5][1].endsWith(p[5][0]));
        assertTrue(p[5][1].contains("\"FILE_START\",void 0,t,"));
    }

    @Test public void loggerUsesVerifiedReadOnlySoftNativeGetterAndHandlesRejection() {
        String logger = DecryptedJsPatcher.loggerSourceForTests();
        assertTrue(logger.contains("requireModule(25)"));
        assertTrue(logger.contains("registry.get('RNFSManager')"));
        assertTrue(logger.contains("nativeModule.exists('/__mi_fitness_biz69__/"));
        assertTrue(logger.contains("promise.then(function () {}, function () {})"));
        assertFalse(logger.contains("getEnforcing"));
        assertFalse(logger.contains("console"));
        assertFalse(logger.contains("fetch("));
        assertFalse(logger.contains("writeFile"));
        assertFalse(logger.contains("unlink"));
        assertTrue(logger.contains("total >= 128"));
        assertTrue(logger.contains("(counts[stage] || 0) >= 8"));
    }

    @Test public void loggerContainsOnlyInt32CodeAndDescriptorMetadataPaths() {
        String logger = DecryptedJsPatcher.loggerSourceForTests();
        assertTrue(logger.contains("Object.getOwnPropertyDescriptor(object, key)"));
        assertTrue(logger.contains("Number.isFinite(value) && Number.isInteger(value)"));
        assertTrue(logger.contains("value >= -2147483648 && value <= 2147483647"));
        assertTrue(logger.contains("kind = 'NON_INTEGER'"));
        assertTrue(logger.contains("url.value !== '/ops/v1/paidwatchface/download'"));
        assertTrue(logger.contains("host.value === 'Watch'"));
        assertTrue(logger.contains("typeof selectedUrl === 'string' && selectedUrl.length > 0"));
        assertFalse(logger.contains("payload.code"));
        assertFalse(logger.contains("JSON.stringify(payload)"));
    }

    @Test public void detailPageHasIndependentNetworkRpcAndFileStages() {
        String[][] pairs = DecryptedJsPatcher.replacementsForDigest(D);
        String detail = java.util.Arrays.deepToString(java.util.Arrays.copyOfRange(pairs, 6, pairs.length));
        for (String stage : new String[]{"DETAIL_ENTER","DETAIL_OFFLINE","DETAIL_RPC_RETURN",
                "DETAIL_RESULT","DETAIL_URL","DETAIL_LICENSE_BEGIN","DETAIL_LICENSE_OK",
                "DETAIL_RPC_EXCEPTION","DETAIL_FILE_START","DETAIL_FILE_OK","DETAIL_FILE_ERROR"})
            assertTrue(stage, detail.contains("\"" + stage + "\""));
        assertTrue(pairs[6][1].contains("it){R.next=8;break}"));
        assertTrue(pairs[7][1].contains("w=v.result"));
        assertTrue(pairs[9][1].contains(pairs[9][0]));
        assertTrue(pairs[11][1].endsWith(pairs[11][0]));
        assertTrue(pairs[12][1].contains("o?dr(t):nr(n)"));
    }

    @Test public void missingBridgeDoesNotConsumeDiagnosticBudget() {
        String logger = DecryptedJsPatcher.loggerSourceForTests();
        assertTrue(logger.indexOf("if (!nativeModule ||") < logger.indexOf("total += 1;"));
        assertTrue(logger.contains("/__mi_fitness_biz69__/"));
        assertFalse(logger.contains("/__mi_fitness_biz67__/"));
    }

    @Test public void requestLoggerHasNoExtraSeparatorWithoutDirectives() {
        String logger = RequestCallsitePatcher.loggerForTests();
        for (String source : new String[]{"var value=1;", "/*header*/var value=1;",
                "//header\nvar value=1;", "\ufeffvar value=1;", "'not a directive'(arg);"}) {
            assertEquals(logger + source, DecryptedJsPatcher.addLoggerKeepingDirectives(source, logger, false));
            assertEquals("\n" + logger + source, DecryptedJsPatcher.addLoggerKeepingDirectives(source, logger));
        }
    }

    @Test public void requestLoggerKeepsDirectiveAndAsiSeparators() {
        String logger = RequestCallsitePatcher.loggerForTests();
        for (String source : new String[]{"'use strict';var value=1;",
                "/*header*/'custom';\n\"use strict\";var value=1;",
                "'use strict'\nvar value=1;", "\"tag\" //comment\n\"use strict\"\nvar value=1;",
                "'use strict'"}) {
            assertEquals(DecryptedJsPatcher.addLoggerKeepingDirectives(source, logger),
                    DecryptedJsPatcher.addLoggerKeepingDirectives(source, logger, false));
        }
    }

    @Test public void loggerIsInsertedAfterOriginalDirectivePrologue() {
        String prefix = "/*original*/ 'custom';\n\"use strict\";";
        String source = prefix + "\nvar value=1;";
        String result = DecryptedJsPatcher.addLoggerKeepingDirectives(source);
        assertTrue(result.startsWith(prefix + "\nvar __mi_fitness_biz69__"));
        assertTrue(result.endsWith("\nvar value=1;"));
        String asi = "'use strict'\nvar value=1;";
        assertTrue(DecryptedJsPatcher.addLoggerKeepingDirectives(asi).startsWith("'use strict'\nvar __mi_fitness_biz69__"));
        String call = "'not a directive'(arg);";
        assertTrue(DecryptedJsPatcher.addLoggerKeepingDirectives(call).endsWith(call));
    }
}
