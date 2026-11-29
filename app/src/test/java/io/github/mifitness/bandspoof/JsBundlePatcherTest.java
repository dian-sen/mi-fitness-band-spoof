package io.github.mifitness.bandspoof;

import org.junit.Test;
import static org.junit.Assert.*;

public final class JsBundlePatcherTest {
    private static final ModelPolicy POLICY = new ModelPolicy(true, "xiaomi.band.source", "xiaomi.band.target");
    private static final String PREFIX = "AxiosRequest _.interceptors.request.use(function(t) encryptParameters t.watch=\"Watch\" ";
    private static final String FIXTURE = PREFIX + JsBundlePatcher.ANCHOR + "originalSuffix";

    @Test public void exactAnchorIsPatchedOnceAndSurroundingsRemain() {
        String patched = JsBundlePatcher.patch(FIXTURE, POLICY);
        assertNotNull(patched);
        assertTrue(patched.startsWith(PREFIX + "C=null!==(n=_.data)&&void 0!==n?n:_.params,C="));
        assertTrue(patched.endsWith(",S=originalSuffix"));
        assertEquals(1, patched.split(JsBundlePatcher.MARKER, -1).length - 1);
        assertTrue(patched.contains("Object.assign({},payload,{model:\"xiaomi.band.target\"})"));
        assertTrue(patched.contains("JS catalog model replaced: '+path"));
        assertTrue(patched.contains("C.model===\"xiaomi.band.source\""));
        assertTrue(patched.contains("_.options.hostType==='Watch'"));
        assertTrue(patched.contains("_.method==='get'"));
    }

    @Test public void missingOrAmbiguousAnchorLeavesOriginalAlone() {
        assertNull(JsBundlePatcher.patch(PREFIX, POLICY));
        assertNull(JsBundlePatcher.patch(FIXTURE + JsBundlePatcher.ANCHOR, POLICY));
        assertNull(JsBundlePatcher.patch(FIXTURE.replace("AxiosRequest", "Unrelated"), POLICY));
        assertNull(JsBundlePatcher.patch(FIXTURE.replace("t.watch=\"Watch\"", "t.watch=\"watch\""), POLICY));
    }

    @Test public void sameModelProtectionDoesNotRewriteCatalogRequests() {
        ModelPolicy same = new ModelPolicy(true, "xiaomi.band.source", "xiaomi.band.source");
        assertTrue(same.enabled);
        assertFalse(same.spoofModel);
        assertNull(JsBundlePatcher.patch(FIXTURE, same));
        assertNull(DialCachePatcher.patch(FIXTURE, same));
    }

    @Test public void disabledOrPreviouslyPatchedBundleIsSkipped() {
        assertNull(JsBundlePatcher.patch(FIXTURE, ModelPolicy.DISABLED));
        assertNull(JsBundlePatcher.patch(JsBundlePatcher.patch(FIXTURE, POLICY), POLICY));
        assertNull(JsBundlePatcher.patch(null, POLICY));
    }

    @Test public void allowlistContainsOnlyExactCatalogAndReadOnlyDetailRoutes() {
        assertEquals(22, JsBundlePatcher.CATALOG_ROUTES.length);
        assertEquals(JsBundlePatcher.CATALOG_ROUTES.length,
                new java.util.HashSet<>(java.util.Arrays.asList(JsBundlePatcher.CATALOG_ROUTES)).size());
        for (String route : JsBundlePatcher.CATALOG_ROUTES) {
            assertTrue(route.startsWith("/ops/v1/"));
            if (route.contains("detail")) assertTrue(route.equals("/ops/v1/mall/watchface/detail")
                    || route.equals("/ops/v1/mall/v4/watchface/detail"));
            assertFalse(route.contains("download"));
            assertFalse(route.contains("/pay"));
            assertFalse(route.contains("/user/"));
            assertFalse(route.contains("http"));
        }
        String expression = JsBundlePatcher.expression(POLICY);
        assertTrue(expression.contains(".indexOf(_.url)!==-1"));
        assertTrue(expression.contains("Object.prototype.hasOwnProperty.call(C,'model')"));
        assertTrue(expression.contains("!Array.isArray(C)"));
    }
}
