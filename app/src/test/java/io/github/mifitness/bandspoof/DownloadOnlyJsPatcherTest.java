package io.github.mifitness.bandspoof;

import org.junit.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

/** Small string fixtures only; no full third-party bundles are checked into the test tree. */
public final class DownloadOnlyJsPatcherTest {
    private static final ModelPolicy POLICY = new ModelPolicy(true, "source.model", "target.model");
    private static final String[] HASHES = {
            "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96",
            "cfdcc38a3bf4d5d3d228aae065d4e2fae0fd54c017cfa3f22cef00376f6ae181",
            "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
            "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622"
    };
    private static final String UNTOUCHED =
            "original-prefix /ops/v1/paidwatchface/download "
            + "{did:d,model:m,id:i,isTrial:t,albumChildId:a,promotionId:p} "
            + "if(response.code!==0){return originalError;} "
            + "configFileV2 configFile license sign trial_duration ";

    @Test public void disabledAndNullInputsNeverProducePatchedOutput() {
        String source = fixture(plan(0));
        assertNull(DownloadOnlyJsPatcher.patch(source, ModelPolicy.DISABLED));
        assertNull(DownloadOnlyJsPatcher.patch(source, new ModelPolicy(false, "source", "target")));
        assertNull(DownloadOnlyJsPatcher.patch(source, null));
        assertNull(DownloadOnlyJsPatcher.patch(null, POLICY));
    }

    @Test public void unknownFullHashIsRejectedEvenWithEveryExactAnchor() {
        for (int i = 0; i < HASHES.length; i++) {
            assertNull(DownloadOnlyJsPatcher.patch(fixture(plan(i)), POLICY));
        }
        assertNull(DownloadOnlyJsPatcher.patch("unrelated bundle", POLICY));
        assertNull(DownloadOnlyJsPatcher.patch("日志原样", POLICY));
    }

    @Test public void onlyTheFourExactDigestValuesAreRecognized() {
        for (String digest : HASHES) assertTrue(DownloadOnlyJsPatcher.supportsDigest(digest));
        assertFalse(DownloadOnlyJsPatcher.supportsDigest(null));
        assertFalse(DownloadOnlyJsPatcher.supportsDigest(""));
        assertFalse(DownloadOnlyJsPatcher.supportsDigest(HASHES[0].toUpperCase(java.util.Locale.ROOT)));
        assertFalse(DownloadOnlyJsPatcher.supportsDigest("0".repeat(64)));
        assertNull(DownloadOnlyJsPatcher.replacementsForDigest("unknown"));
    }

    @Test public void builtin361000UsesOnlyVerifiedPairsAndRejectsOtherBundleFamilies() {
        String[][] online = DownloadOnlyJsPatcher.replacementsForDigest(HASHES[0]);
        String[][] builtin = DownloadOnlyJsPatcher.replacementsForDigest(HASHES[3]);
        assertNotNull(builtin);
        assertEquals(5, builtin.length);
        for (int i = 0; i < online.length; i++) assertArrayEquals(online[i], builtin[i]);
        assertFalse(DownloadOnlyJsPatcher.supportsDigest(
                "e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6"));
        assertFalse(DownloadOnlyJsPatcher.supportsDigest(
                "d4796836cdb9f7ce38f1031a8280b2f00e80f296e70330a5d0b392be722f29bd"));
        assertFalse(DownloadOnlyJsPatcher.supportsDigest(
                "71c61fe0b17afe08da1f4c5f545fb3b29969aa9d70e17794cddcb20eec5ee41f"));
    }

    @Test public void everyInspectedVersionHasFiveDistinctExactPairs() {
        for (int i = 0; i < HASHES.length; i++) {
            String[][] group = plan(i);
            assertEquals(5, group.length);
            Set<String> oldAnchors = new HashSet<>();
            for (String[] pair : group) {
                assertEquals(2, pair.length);
                assertNotEquals(pair[0], pair[1]);
                assertTrue(oldAnchors.add(pair[0]));
            }
        }
    }

    @Test public void allVersionFixturesProduceTwoDownloadTerminalsAndTruthfulFinish() {
        for (int i = 0; i < HASHES.length; i++) {
            String[][] group = plan(i);
            String source = fixture(group);
            String patched = DownloadOnlyJsPatcher.applyExactGroup(source, group);
            assertNotNull(patched);
            assertTrue(patched.startsWith(UNTOUCHED));
            assertTrue(patched.endsWith(" original-suffix"));
            for (String[] pair : group) assertEquals(1, occurrences(patched, pair[1]));
            assertEquals(4, occurrences(patched, "DOWNLOAD_ONLY"));
            assertEquals(1, occurrences(patched, "autoInstall=!1"));
            assertEquals(1, occurrences(patched, "__bsDownloadOnly:!0"));
            assertEquals(1, occurrences(patched, "n.__bsDownloadOnly"));
            assertTrue(patched.contains("&&(t||o)"));
            assertTrue(patched.contains("&&(t||n)"));
            assertTrue(patched.contains("path:t||o"));
            assertFalse(patched.contains("clearBinCustomization"));
            assertFalse(patched.contains("installFinish"));
            assertFalse(patched.contains("deleteBinFile"));
        }
    }

    @Test public void eachMissingAnchorRejectsTheEntireGroup() {
        for (int i = 0; i < HASHES.length; i++) {
            String[][] group = plan(i);
            String source = fixture(group);
            for (String[] pair : group) {
                assertNull(DownloadOnlyJsPatcher.applyExactGroup(
                        source.replace(pair[0], "missing-anchor"), group));
            }
        }
    }

    @Test public void eachDuplicatedAnchorRejectsTheEntireGroup() {
        for (int i = 0; i < HASHES.length; i++) {
            String[][] group = plan(i);
            String source = fixture(group);
            for (String[] pair : group) {
                assertNull(DownloadOnlyJsPatcher.applyExactGroup(source + pair[0], group));
            }
        }
    }

    @Test public void validationDoesNotPartiallyApplyAnEarlierSuccessfulAnchor() {
        String source = "first exists; second absent";
        String[][] group = {{"first", "changed"}, {"never-present", "also-changed"}};
        assertNull(DownloadOnlyJsPatcher.applyExactGroup(source, group));
        assertEquals("first exists; second absent", source);
    }

    @Test public void replacementsUseOriginalOffsetsAndNeverCascade() {
        assertEquals("BC", DownloadOnlyJsPatcher.applyExactGroup("AB",
                new String[][] {{"A", "B"}, {"B", "C"}}));
        assertEquals("X-left-Y", DownloadOnlyJsPatcher.applyExactGroup("A-left-B",
                new String[][] {{"B", "Y"}, {"A", "X"}}));
    }

    @Test public void overlappingOrOverlappingDuplicateAnchorsAreRejected() {
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("abc",
                new String[][] {{"ab", "X"}, {"bc", "Y"}}));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("aaa",
                new String[][] {{"aa", "X"}}));
    }

    @Test public void invalidGroupShapesAndNoopPairsAreRejected() {
        assertNull(DownloadOnlyJsPatcher.applyExactGroup(null, new String[][] {{"a", "b"}}));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("a", null));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("a", new String[0][]));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("a", new String[][] {null}));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("a", new String[][] {{"a"}}));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("a", new String[][] {{null, "b"}}));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("a", new String[][] {{"", "b"}}));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("a", new String[][] {{"a", null}}));
        assertNull(DownloadOnlyJsPatcher.applyExactGroup("a", new String[][] {{"a", "a"}}));
    }

    @Test public void evidenceCopiesCannotMutateProductionPlans() {
        String[][] copied = plan(0);
        String before = copied[0][0];
        copied[0][0] = "corrupt-copy";
        copied[1] = new String[] {"other", "copy"};
        assertEquals(before, plan(0)[0][0]);
        assertEquals(5, plan(0).length);
        assertNotNull(DownloadOnlyJsPatcher.applyExactGroup(fixture(plan(0)), plan(0)));
    }

    @Test public void markedInputsAreNotPatchedAgain() {
        assertNull(DownloadOnlyJsPatcher.patch(fixture(plan(0))
                + DownloadOnlyJsPatcher.MARKER, POLICY));
    }

    private static String[][] plan(int index) {
        return DownloadOnlyJsPatcher.replacementsForDigest(HASHES[index]);
    }

    private static String fixture(String[][] group) {
        StringBuilder source = new StringBuilder(UNTOUCHED);
        for (int i = 0; i < group.length; i++) {
            source.append("\n/* slot ").append(i).append(" */ ")
                    .append(group[i][0]).append(" /* untouched body */\n");
        }
        return source.append(" original-suffix").toString();
    }

    private static int occurrences(String value, String needle) {
        int count = 0;
        for (int at = 0; (at = value.indexOf(needle, at)) >= 0; at += needle.length()) count++;
        return count;
    }
}
