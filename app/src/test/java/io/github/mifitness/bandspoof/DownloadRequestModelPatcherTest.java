package io.github.mifitness.bandspoof;

import org.junit.Test;
import static org.junit.Assert.*;

public class DownloadRequestModelPatcherTest {
    private static final String B = "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153";
    private static final String H = "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96";
    private static final String N = "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622";
    private static final ModelPolicy CROSS = new ModelPolicy(true, "source", "target");

    @Test public void admitsOnlyThreeExactDialDigests() {
        assertTrue(DownloadRequestModelPatcher.supportsDigest(B));
        assertTrue(DownloadRequestModelPatcher.supportsDigest(H));
        assertTrue(DownloadRequestModelPatcher.supportsDigest(N));
        assertFalse(DownloadRequestModelPatcher.supportsDigest(null));
        assertFalse(DownloadRequestModelPatcher.supportsDigest(B.toUpperCase()));
        assertFalse(DownloadRequestModelPatcher.supportsDigest("5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa"));
    }

    @Test public void malformedDisabledAndSameModelKeepProtectedIdentity() {
        String safe = new String("already protected");
        assertSame(safe, DownloadRequestModelPatcher.patch(null, safe, B, CROSS));
        assertNull(DownloadRequestModelPatcher.patch("original", null, B, CROSS));
        assertSame(safe, DownloadRequestModelPatcher.patch("original", safe, B, null));
        assertSame(safe, DownloadRequestModelPatcher.patch("original", safe, B, ModelPolicy.DISABLED));
        assertSame(safe, DownloadRequestModelPatcher.patch("original", safe, B, new ModelPolicy(true, "source", "source")));
        assertSame(safe, DownloadRequestModelPatcher.patch("original", safe, B, new ModelPolicy(true, "bad\"", "target")));
    }

    @Test public void forgedKnownDigestCannotAdmitSyntheticAnchors() {
        for (String digest : new String[]{B,H,N}) {
            String[][] pairs = DownloadRequestModelPatcher.replacementsForDigest(digest, CROSS);
            String synthetic = pairs[0][0] + "\n" + pairs[1][0];
            assertSame(synthetic, DownloadRequestModelPatcher.patch(synthetic, synthetic, digest, CROSS));
        }
    }

    @Test public void selectionPreservesOriginalConstructionAndContinuation() {
        for (String digest : new String[]{B,H,N}) {
            String[][] pairs = DownloadRequestModelPatcher.replacementsForDigest(digest, CROSS);
            assertEquals(2, pairs.length);
            for (int i=0;i<2;i++) {
                String v = i==0 ? "h" : "f";
                String boundary = i==0 ? ",T.next=6," : ",R.next=12,";
                int p = pairs[i][0].indexOf(boundary);
                assertTrue(p>0);
                assertTrue(pairs[i][1].startsWith(pairs[i][0].substring(0,p+1)));
                assertTrue(pairs[i][1].endsWith(pairs[i][0].substring(p+1)));
                assertTrue(pairs[i][1].contains("(\"boolean\"==typeof "+v+".isTrial)&&"+v+".model===\"source\""));
                assertTrue(pairs[i][1].contains(v+"=Object.assign({},"+v+",{model:\"target\"})"));
                assertFalse(pairs[i][1].contains("signWatchFace"));
            }
        }
    }

    @Test public void plansAreDefensiveAndPolicyScoped() {
        String[][] p = DownloadRequestModelPatcher.replacementsForDigest(B,CROSS);
        p[0][0]="changed"; p[1]=null;
        assertNotEquals("changed", DownloadRequestModelPatcher.replacementsForDigest(B,CROSS)[0][0]);
        assertNotNull(DownloadRequestModelPatcher.replacementsForDigest(B,CROSS)[1]);
        assertNull(DownloadRequestModelPatcher.replacementsForDigest("unknown",CROSS));
        assertNull(DownloadRequestModelPatcher.replacementsForDigest(B,ModelPolicy.DISABLED));
        assertNull(DownloadRequestModelPatcher.replacementsForDigest(B,new ModelPolicy(true,"same","same")));
    }

    @Test public void atomicHelperPreservesProtectionAndRejectsEitherMissingOrDuplicateCallsite() {
        for (String digest : new String[]{B,H,N}) {
            String[][] pairs = DownloadRequestModelPatcher.replacementsForDigest(digest,CROSS);
            String text="/*download-only*/"+pairs[0][0]+"\n"+pairs[1][0]+"/*cache*/";
            String changed=DownloadOnlyJsPatcher.applyExactGroup(text,pairs);
            assertNotNull(changed); assertTrue(changed.startsWith("/*download-only*/"));
            assertTrue(changed.endsWith("/*cache*/"));
            for (int i=0;i<2;i++) {
                assertNull(DownloadOnlyJsPatcher.applyExactGroup(text.replace(pairs[i][0],"missing"),pairs));
                assertNull(DownloadOnlyJsPatcher.applyExactGroup(text+pairs[i][0],pairs));
            }
        }
    }

    @Test public void markerAndOversizeNeverRemoveExistingProtection() {
        String safe = new String("safe"+DownloadRequestModelPatcher.MARKER);
        assertSame(safe,DownloadRequestModelPatcher.patch("original",safe,B,CROSS));
        String huge="x".repeat(8*1024*1024+1);
        assertSame(safe,DownloadRequestModelPatcher.patch(huge,safe,B,CROSS));
        assertSame(huge,DownloadRequestModelPatcher.patch("original",huge,B,CROSS));
    }
}
