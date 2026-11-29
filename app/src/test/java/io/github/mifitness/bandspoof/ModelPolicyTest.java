package io.github.mifitness.bandspoof;

import org.junit.Test;
import static org.junit.Assert.*;

public final class ModelPolicyTest {
    @Test public void disabledPolicyPreservesOriginal() {
        ModelPolicy policy = new ModelPolicy(false, "xiaomi.band.source", "xiaomi.band.target");
        assertEquals("xiaomi.band.source", policy.replacementFor("xiaomi.band.source"));
        assertNull(policy.replacementFor(null));
    }

    @Test public void onlyExactSourceTokenIsReplaced() {
        ModelPolicy policy = new ModelPolicy(true, "xiaomi.band.source", "xiaomi.band.target");
        assertTrue(policy.enabled);
        assertEquals("xiaomi.band.target", policy.replacementFor("xiaomi.band.source"));
        assertEquals("Xiaomi.band.source", policy.replacementFor("Xiaomi.band.source"));
        assertEquals("xiaomi.band.source.extra", policy.replacementFor("xiaomi.band.source.extra"));
        assertEquals("other", policy.replacementFor("other"));
        assertNull(policy.replacementFor(null));
    }

    @Test public void sameModelEnablesProtectionWithoutChangingMetadata() {
        ModelPolicy policy = new ModelPolicy(true, "same", "same");
        assertTrue(policy.enabled);
        assertFalse(policy.spoofModel);
        assertEquals("same", policy.replacementFor("same"));
        assertEquals("other", policy.replacementFor("other"));
        assertNull(policy.replacementFor(null));
    }

    @Test public void invalidConfigurationDisablesAllFeatures() {
        assertFalse(new ModelPolicy(true, "", "target").enabled);
        assertFalse(new ModelPolicy(true, "source", null).enabled);
        assertFalse(new ModelPolicy(true, "source", "target&token=secret").enabled);
        assertFalse(new ModelPolicy(true, "source", "band with spaces").enabled);
        assertFalse(new ModelPolicy(false, "same", "same").enabled);
        assertFalse(new ModelPolicy(false, "source", "target").spoofModel);
    }

    @Test public void tokenGrammarHasBoundedLength() {
        assertTrue(ModelPolicy.isValidToken("xiaomi.band_9-pro"));
        assertTrue(ModelPolicy.isValidToken("a".repeat(96)));
        assertFalse(ModelPolicy.isValidToken("a".repeat(97)));
        assertFalse(ModelPolicy.isValidToken(".model"));
        assertFalse(ModelPolicy.isValidToken("model\n"));
    }
}
