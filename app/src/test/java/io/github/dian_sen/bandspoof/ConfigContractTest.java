package io.github.dian_sen.bandspoof;

import org.junit.Test;
import static org.junit.Assert.*;

public final class ConfigContractTest {
    @Test public void packageIdentityMatchesConfiguration() {
        assertEquals("io.github.dian_sen.bandspoof", BuildConfig.APPLICATION_ID);
        assertEquals(BuildConfig.APPLICATION_ID, ConfigContract.MODULE_PACKAGE);
    }

    @Test public void historicalNameCodePairsAreMetadataOnly() {
        assertTrue(ConfigContract.isKnownVersion("3.59.1", 359001));
        assertTrue(ConfigContract.isKnownVersion("3.59.2", 359002));
        assertTrue(ConfigContract.isKnownVersion("3.61.0", 361000));
        assertFalse(ConfigContract.isKnownVersion("3.59.1", 359002));
        assertFalse(ConfigContract.isKnownVersion("3.59.2", 359001));
        assertFalse(ConfigContract.isKnownVersion("3.61.0", 361001));
        assertFalse(ConfigContract.isKnownVersion("3.61.1", 361000));
        assertFalse(ConfigContract.isKnownVersion("3.59.3", 359003));
        assertFalse(ConfigContract.isKnownVersion(null, 359002));
    }

    @Test public void knownPacketShapesRetainInspectedMappings() {
        ConfigContract.WireProfile old = ConfigContract.knownWireProfile("3.59.2", 359002);
        ConfigContract.WireProfile newer = ConfigContract.knownWireProfile("3.61.0", 361000);
        assertEquals("oyt", old.packetClass);
        assertEquals("L", old.parser);
        assertEquals("cku", newer.packetClass);
        assertEquals("M", newer.parser);
        assertSame(old, ConfigContract.knownWireProfile("3.59.1", 359001));
        assertNull(ConfigContract.knownWireProfile("3.61.0", 359002));
    }
    @Test public void unknownOrMismatchedVersionsRetainCatalogProbeEligibility() {
        assertFalse(ConfigContract.catalogProbeEnabled("3.59.1", 359001));
        assertFalse(ConfigContract.catalogProbeEnabled("3.59.2", 359002));
        assertTrue(ConfigContract.catalogProbeEnabled("3.59.1", 359002));
        assertTrue(ConfigContract.catalogProbeEnabled("3.61.0", 361000));
        assertTrue(ConfigContract.catalogProbeEnabled("3.62.0", 362000));
        assertNull(ConfigContract.knownWireProfile("3.62.0", 362000));
        assertEquals("vxu", ConfigContract.WireProfile.V362.packetClass);
        assertEquals("M", ConfigContract.WireProfile.V362.parser);
        assertTrue(ConfigContract.catalogProbeEnabled("future", 999999));
        assertTrue(ConfigContract.catalogProbeEnabled(null, 0));
    }
}
