package io.github.mifitness.bandspoof;

import static org.junit.Assert.*;
import org.junit.Test;

public class ResourceStagingTest {
    @Test public void keepsPendingSourceUntilVerifiedCopyExists() {
        ResourceStaging staging = new ResourceStaging();
        staging.protect("original.bin");
        assertTrue(staging.blocksCleanup("original.bin"));
        staging.retained("original.bin");
        assertFalse(staging.blocksCleanup("original.bin"));
    }

    @Test public void copyFailureKeepsTheOriginalAndDoesNotAffectOtherPaths() {
        ResourceStaging staging = new ResourceStaging();
        staging.protect("failed.bin");
        assertTrue(staging.blocksCleanup("failed.bin"));
        assertFalse(staging.blocksCleanup("other.bin"));
        assertFalse(staging.blocksCleanup(null));
    }

    @Test public void normalizedAliasesHaveTheSameProtection() {
        ResourceStaging staging = new ResourceStaging();
        staging.protect("./test.bin");
        assertTrue(staging.blocksCleanup("test.bin"));
        staging.retained("test.bin");
        assertFalse(staging.blocksCleanup("./test.bin"));
    }

    @Test public void overflowDoesNotSilentlyPermitDeletionOfAnUntrackedSource() {
        ResourceStaging staging = new ResourceStaging(1);
        staging.protect("first.bin");
        staging.protect("second.bin");
        assertTrue(staging.blocksCleanup("first.bin"));
        assertTrue(staging.blocksCleanup("second.bin"));
        staging.retained("first.bin");
        assertTrue(staging.blocksCleanup("second.bin"));
    }

    @Test public void oneCompletedSnapshotDoesNotReleaseANewerSamePathSource() {
        ResourceStaging staging = new ResourceStaging();
        staging.protect("same.bin");
        staging.protect("same.bin");
        staging.retained("same.bin");
        assertTrue(staging.blocksCleanup("same.bin"));
        staging.retained("same.bin");
        assertFalse(staging.blocksCleanup("same.bin"));
    }

    @Test public void aFailedSamePathAttemptRemainsProtectedAfterAnotherCompletes() {
        ResourceStaging staging = new ResourceStaging();
        staging.protect("same.bin");
        staging.protect("same.bin");
        staging.retained("same.bin");
        assertTrue(staging.blocksCleanup("same.bin"));
    }

    @Test public void rejectsInvalidCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new ResourceStaging(0));
    }
}
