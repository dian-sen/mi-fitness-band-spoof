package io.github.dian_sen.bandspoof;

import org.junit.Test;

import static org.junit.Assert.*;

/** Regression coverage for conservative unknown-SHA profile admission. */
public final class AdaptiveCapabilityProfileTest {
    private static final AdaptiveCapabilityProfile.Capability[] CAPABILITIES =
            AdaptiveCapabilityProfile.Capability.values();

    @Test public void suppliedDigestMustMatchSourceBytesBeforeAnyCapabilityCanApply() {
        String source = "__d(function(a){return 1;},1,[]);";
        String digest = AdaptiveCapabilityProfile.sha256(source);
        assertTrue(AdaptiveCapabilityProfile.digestMatches(source, digest));
        assertFalse(AdaptiveCapabilityProfile.digestMatches(source + "\n", digest));
        assertFalse(AdaptiveCapabilityProfile.digestMatches(source, digest.toUpperCase()));
        AdaptiveCapabilityProfile profile = AdaptiveCapabilityProfile.inspect(source, digest);
        for (AdaptiveCapabilityProfile.Capability capability : CAPABILITIES) {
            assertFalse("synthetic module must not select " + capability, profile.has(capability));
        }
    }

    @Test public void malformedOrAmbiguousMetroFramingIsRejectedConservatively() {
        String[] sources = {
                // A registration hidden in a comment is not executable source.
                "/* __d(function(a){return 1;},1,[]); */",
                // Multiline registrations are outside the reviewed bounded grammar.
                "__d(function(a){\nreturn 1;},1,[]);",
                // Canonical duplicate module ids are ambiguous.
                "__d(function(a){return 1;},1,[]);\n__d(function(a){return 2;},1,[]);",
                // JavaScript Number cannot distinguish this from a rounded alias.
                "__d(function(a){return 1;},9007199254740992,[]);",
                // Leading zero aliases are not canonical decimal IDs.
                "__d(function(a){return 1;},01,[]);"
        };
        for (String source : sources) {
            String digest = AdaptiveCapabilityProfile.sha256(source);
            AdaptiveCapabilityProfile profile = AdaptiveCapabilityProfile.inspect(source, digest);
            for (AdaptiveCapabilityProfile.Capability capability : CAPABILITIES) {
                assertFalse("malformed source admitted " + capability + ": " + source,
                        profile.has(capability));
            }
        }
    }

    @Test public void missingOrWrongDigestNeverUsesShapeOnlyFallback() {
        String source = "__d(function(a){return 1;},1,[]);";
        String actual = AdaptiveCapabilityProfile.sha256(source);
        for (String supplied : new String[]{null, "", "0".repeat(64), actual.substring(0, 63) + "0"}) {
            AdaptiveCapabilityProfile profile = AdaptiveCapabilityProfile.inspect(source, supplied);
            for (AdaptiveCapabilityProfile.Capability capability : CAPABILITIES) {
                assertFalse("wrong digest admitted " + capability, profile.has(capability));
            }
        }
    }
}
