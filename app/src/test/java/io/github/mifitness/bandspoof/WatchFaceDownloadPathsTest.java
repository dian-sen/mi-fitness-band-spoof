package io.github.mifitness.bandspoof;

import static org.junit.Assert.*;

import java.io.File;
import java.util.Collections;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class WatchFaceDownloadPathsTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    private static final String HASH = "0123456789abcdef0123456789abcdef";

    @Test public void recognizesOnlyExpectedWatchFaceResources() throws Exception {
        File root = temporary.newFolder("WatchFace");
        WatchFaceDownloadPaths policy = new WatchFaceDownloadPaths(Collections.singletonList(root));
        assertTrue(policy.contains(new File(root, "device/face/" + HASH).getPath()));
        assertTrue(policy.contains(new File(root, "device/face/" + HASH + ".zip").getPath()));
        assertTrue(policy.contains(new File(root, "device/face/" + HASH + ".BIN").getPath()));
        assertFalse(policy.contains(new File(root, "device/face/" + HASH + ".png").getPath()));
        assertFalse(policy.contains(new File(root, "device/face/image.jpg").getPath()));
        assertFalse(policy.contains(new File(root, "device/" + HASH).getPath()));
    }

    @Test public void rejectsSiblingTraversalAndUnrelatedDownloads() throws Exception {
        File root = temporary.newFolder("WatchFace");
        WatchFaceDownloadPaths policy = new WatchFaceDownloadPaths(Collections.singletonList(root));
        assertFalse(policy.contains(new File(root.getParentFile(),
                "WatchFace-other/device/face/" + HASH).getPath()));
        assertFalse(policy.contains(new File(root, "../../device/face/" + HASH).getPath()));
        assertFalse(policy.contains(root.getPath()));
        assertFalse(policy.contains(null));
        assertFalse(policy.contains(""));
    }

    @Test public void downloadMustHaveSuccessfulHttpStatusAndBoundedBytes() {
        assertTrue(WatchFaceDownloadPaths.completed(200, 1024));
        assertTrue(WatchFaceDownloadPaths.completed(206, 1024));
        assertFalse(WatchFaceDownloadPaths.completed(403, 1024));
        assertFalse(WatchFaceDownloadPaths.completed(500, 1024));
        assertFalse(WatchFaceDownloadPaths.completed(200, 0));
        assertFalse(WatchFaceDownloadPaths.completed(200, Double.NaN));
        assertFalse(WatchFaceDownloadPaths.completed(200, Double.POSITIVE_INFINITY));
        assertFalse(WatchFaceDownloadPaths.completed(200, DownloadedResourceStore.MAX_BYTES + 1));
    }

    @Test public void onlyExactWatchFaceFileCodeIsBlocked() {
        assertTrue(WatchFaceTransferPolicy.blocksFile(1, 0));
        assertFalse(WatchFaceTransferPolicy.blocksFile(2, 0));
        assertFalse(WatchFaceTransferPolicy.blocksFile(11, 0));
        assertFalse(WatchFaceTransferPolicy.blocksFile(1, 1));
        assertFalse(WatchFaceTransferPolicy.blocksFile(0, 0));
    }

    @Test public void preparationBlockedButQueriesAndFirmwarePacketsRemainUntouched() {
        assertTrue(WatchFaceTransferPolicy.blocksPacket(4, 4));
        assertFalse(WatchFaceTransferPolicy.blocksPacket(4, 1));
        assertFalse(WatchFaceTransferPolicy.blocksPacket(4, 2));
        assertFalse(WatchFaceTransferPolicy.blocksPacket(4, 3));
        assertFalse(WatchFaceTransferPolicy.blocksPacket(2, 4));
        assertFalse(WatchFaceTransferPolicy.blocksPacket(4, 5));
    }
}
