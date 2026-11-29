package io.github.mifitness.bandspoof;

import org.junit.Test;
import static org.junit.Assert.*;

public final class NativeCatalogModelsTest {
    private static final ModelPolicy POLICY = new ModelPolicy(true, "source.model", "target.model");

    @Test public void operationUsesModelThreeAndLeavesSurroundings() {
        Object[] args = {1, "region", "category", "source.model", "extra", 9, "ok", "bad"};
        Object[] before = args.clone();
        assertTrue(NativeCatalogModels.replace("getFaceOperationList", args, POLICY));
        for (int i = 0; i < args.length; i++)
            assertEquals(i == 3 ? "target.model" : before[i], args[i]);
    }

    @Test public void v4UsesModelZeroNeverCountryThree() {
        Object[] args = {"source.model", true, 0, "CN", "ok", "bad"};
        assertTrue(NativeCatalogModels.replace("getFaceEntranceV4", args, POLICY));
        assertArrayEquals(new Object[]{"target.model", true, 0, "CN", "ok", "bad"}, args);
    }

    @Test public void fallbackNeverRewritesFirmware() {
        Object[] args = {"source.model", "source.model", "ok", "bad"};
        assertTrue(NativeCatalogModels.replace("getFaceEntranceV2", args, POLICY));
        assertArrayEquals(new Object[]{"target.model", "source.model", "ok", "bad"}, args);
    }

    @Test public void detailKeepsIdVersionIdsAndCallbacks() {
        Object ids = new Object(), ok = new Object(), bad = new Object();
        Object[] args = {"source.model", "id", "version", ids, ok, bad};
        assertTrue(NativeCatalogModels.replace("getFaceDetail", args, POLICY));
        assertArrayEquals(new Object[]{"target.model", "id", "version", ids, ok, bad}, args);
    }

    @Test public void sameModelOnlyProtectsDownloads() {
        ModelPolicy same = new ModelPolicy(true, "source.model", "source.model");
        Object[] args = {"source.model", true, 0, "CN", null, null};
        assertTrue(same.enabled);
        assertFalse(NativeCatalogModels.replace("getFaceEntranceV4", args, same));
        assertEquals("source.model", args[0]);
    }

    @Test public void unrelatedModelsAreNeverOverwritten() {
        Object[] args = {"different.model"};
        assertFalse(NativeCatalogModels.replace("getFaceDetail", args, POLICY));
        assertEquals("different.model", args[0]);
    }

    @Test public void defaultWrapperAndUnknownMethodsAreNotGuessed() {
        Object owner = new Object();
        Object[] args = {owner, "source.model"};
        assertFalse(NativeCatalogModels.replace("getFaceDetail$default", args, POLICY));
        assertSame(owner, args[0]);
        assertEquals("source.model", args[1]);
        assertEquals(-1, NativeCatalogModels.modelArgument("installWatchFace"));
    }

    @Test public void invalidOrDisabledInputsStayOriginal() {
        assertFalse(NativeCatalogModels.replace("getFaceDetail", null, POLICY));
        assertFalse(NativeCatalogModels.replace("getFaceDetail", new Object[]{null}, POLICY));
        assertFalse(NativeCatalogModels.replace("getFaceOperationList", new Object[]{1}, POLICY));
        assertFalse(NativeCatalogModels.replace("getFaceDetail", new Object[]{"source.model"}, ModelPolicy.DISABLED));
    }
}
