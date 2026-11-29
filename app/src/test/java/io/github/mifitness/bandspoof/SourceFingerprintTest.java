package io.github.mifitness.bandspoof;

import static org.junit.Assert.*;
import org.junit.Test;

public class SourceFingerprintTest {
    @Test public void sameHeldInodeAndBytesMatchRegardlessOfPathName() {
        SourceFingerprint original = new SourceFingerprint(1, 2, 4, 100, 234);
        assertTrue(original.sameAs(new SourceFingerprint(1, 2, 4, 100, 234)));
    }

    @Test public void sameSecondSameLengthModificationStillFailsNanosecondCheck() {
        SourceFingerprint original = new SourceFingerprint(1, 2, 4, 100, 234);
        assertFalse(original.sameAs(new SourceFingerprint(1, 2, 4, 100, 235)));
    }

    @Test public void reusedPathWithNewInodeOrDeviceDoesNotMatch() {
        SourceFingerprint original = new SourceFingerprint(1, 2, 4, 100, 234);
        assertFalse(original.sameAs(new SourceFingerprint(1, 3, 4, 100, 234)));
        assertFalse(original.sameAs(new SourceFingerprint(2, 2, 4, 100, 234)));
    }

    @Test public void sizeOrSecondsChangeAndMissingMetadataAreRejected() {
        SourceFingerprint original = new SourceFingerprint(1, 2, 4, 100, 234);
        assertFalse(original.sameAs(new SourceFingerprint(1, 2, 5, 100, 234)));
        assertFalse(original.sameAs(new SourceFingerprint(1, 2, 4, 101, 234)));
        assertFalse(original.sameAs(null));
    }

    @Test public void malformedNanosecondsCannotCountAsVerifiedMetadata() {
        assertThrows(IllegalArgumentException.class,
                () -> new SourceFingerprint(1, 2, 4, 100, 1_000_000_000L));
        assertThrows(IllegalArgumentException.class,
                () -> new SourceFingerprint(1, 2, 4, 100, -1));
    }
}
