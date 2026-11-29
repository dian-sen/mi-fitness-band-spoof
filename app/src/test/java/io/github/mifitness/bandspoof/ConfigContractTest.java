package io.github.mifitness.bandspoof;

import org.junit.Test;
import static org.junit.Assert.*;

public final class ConfigContractTest {
    @Test public void onlyInspectedNameCodePairsAreSupported() {
        assertTrue(ConfigContract.supports("3.59.1", 359001));
        assertTrue(ConfigContract.supports("3.59.2", 359002));
        assertTrue(ConfigContract.supports("3.61.0", 361000));
        assertFalse(ConfigContract.supports("3.59.1", 359002));
        assertFalse(ConfigContract.supports("3.59.2", 359001));
        assertFalse(ConfigContract.supports("3.61.0", 361001));
        assertFalse(ConfigContract.supports("3.61.1", 361000));
        assertFalse(ConfigContract.supports("3.59.3", 359003));
        assertFalse(ConfigContract.supports(null, 359002));
    }

    @Test public void parserMappingChangesOnlyForTheVerifiedNewVersion() {
        ConfigContract.WireProfile old = ConfigContract.wireProfile("3.59.2", 359002);
        ConfigContract.WireProfile newer = ConfigContract.wireProfile("3.61.0", 361000);
        assertEquals("oyt", old.packetClass);
        assertEquals("L", old.parser);
        assertEquals("cku", newer.packetClass);
        assertEquals("M", newer.parser);
        assertSame(old, ConfigContract.wireProfile("3.59.1", 359001));
        assertNull(ConfigContract.wireProfile("3.61.0", 359002));
    }
}
