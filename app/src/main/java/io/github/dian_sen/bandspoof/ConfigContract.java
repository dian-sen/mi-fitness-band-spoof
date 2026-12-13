package io.github.dian_sen.bandspoof;

final class ConfigContract {
    static final String MODULE_PACKAGE = "io.github.dian_sen.bandspoof";
    static final String TARGET_PACKAGE = "com.mi.health";
    static final String SUPPORTED_VERSION = "3.59.1 / 3.59.2 / 3.61.0（已实测）；其他版本按能力检测";
    static final String PREFERENCES = "catalog_model";
    static final String ENABLED = "enabled";
    static final String SOURCE = "source_model";
    static final String TARGET = "target_model";

    enum WireProfile {
        // Inspected complete DEX shapes; target version metadata does not select these.
        V359("oyt", "L"), V361("cku", "M"), V362("vxu", "M");

        final String packetClass;
        final String parser;

        WireProfile(String packetClass, String parser) {
            this.packetClass = packetClass;
            this.parser = parser;
        }
    }

    static WireProfile knownWireProfile(String name, int code) {
        if (("3.59.1".equals(name) && code == 359001)
                || ("3.59.2".equals(name) && code == 359002)) return WireProfile.V359;
        if ("3.61.0".equals(name) && code == 361000) return WireProfile.V361;
        return null;
    }

    // Historical verification metadata only. Runtime enablement always probes complete contracts.
    static boolean isKnownVersion(String name, int code) {
        return knownWireProfile(name, code) != null;
    }

    // Preserve only the inspected 3.59 baseline's optional catalog choice.
    // Unknown or mismatched pairs remain eligible for script-contract detection.
    static boolean catalogProbeEnabled(String name, int code) {
        return knownWireProfile(name, code) != WireProfile.V359;
    }

    private ConfigContract() {}
}
