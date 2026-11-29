package io.github.mifitness.bandspoof;

final class ConfigContract {
    static final String MODULE_PACKAGE = "io.github.mifitness.bandspoof";
    static final String TARGET_PACKAGE = "com.mi.health";
    static final String SUPPORTED_VERSION = "3.59.1 / 3.59.2 / 3.61.0";
    static final String PREFERENCES = "catalog_model";
    static final String ENABLED = "enabled";
    static final String SOURCE = "source_model";
    static final String TARGET = "target_model";

    enum WireProfile {
        V359("oyt", "L"), V361("cku", "M");

        final String packetClass;
        final String parser;

        WireProfile(String packetClass, String parser) {
            this.packetClass = packetClass;
            this.parser = parser;
        }
    }

    static WireProfile wireProfile(String name, int code) {
        if (("3.59.1".equals(name) && code == 359001)
                || ("3.59.2".equals(name) && code == 359002)) return WireProfile.V359;
        if ("3.61.0".equals(name) && code == 361000) return WireProfile.V361;
        return null;
    }

    static boolean supports(String name, int code) {
        return wireProfile(name, code) != null;
    }

    private ConfigContract() {}
}
