package io.github.dian_sen.bandspoof;

import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Restart recovery is limited to exact, verified retained objects and never receives a cleanup token. */
public class PendingExportsTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    static final String HASH = "0123456789abcdef0123456789abcdef";
    static final String OTHER = "fedcba9876543210fedcba9876543210";

    private File archive;
    private PendingExports pending;
    private final AtomicBoolean stopped = new AtomicBoolean();

    private void setup() throws Exception {
        archive = temporary.newFolder("archive").getCanonicalFile();
        pending = new PendingExports(archive);
    }

    private DownloadedResourceStore.Resource resource(byte[] bytes) throws Exception {
        java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
        StringBuilder hash = new StringBuilder();
        for (byte b : digest.digest(bytes)) hash.append(String.format("%02x", b));
        File file = new File(archive, "watchface-" + hash + ".zip");
        Files.write(file.toPath(), bytes);
        return new DownloadedResourceStore.Resource(file, hash.toString(), bytes.length, ".zip");
    }

    private List<DownloadedResourceStore.Resource> recover() throws Exception {
        List<DownloadedResourceStore.Resource> published = new ArrayList<>();
        pending.recover(published::add, stopped);
        return published;
    }

    @Test public void verifiedMarkerRecoversOneCopyAndClearsAfterPublish() throws Exception {
        setup();
        byte[] bytes = {1, 2, 3};
        DownloadedResourceStore.Resource copy = resource(bytes);
        assertTrue(pending.record(copy));
        assertEquals(1, recover().size());
        assertEquals(copy.sha256, recover().get(0).sha256);
        pending.published(copy);
        assertTrue(recover().isEmpty());
    }

    @Test public void missingOrChangedRetainedObjectIsNeverReExported() throws Exception {
        setup();
        DownloadedResourceStore.Resource copy = resource(new byte[] {1, 2});
        assertTrue(pending.record(copy));
        Files.delete(copy.file.toPath());
        assertTrue(recover().isEmpty());
        DownloadedResourceStore.Resource changed = resource(new byte[] {7});
        assertTrue(pending.record(changed));
        Files.write(changed.file.toPath(), new byte[] {8});
        assertTrue(recover().isEmpty());
    }

    @Test public void markerCannotNameASiblingOrNonContentAddressedFile() throws Exception {
        setup();
        DownloadedResourceStore.Resource copy = resource(new byte[] {1});
        assertTrue(pending.record(copy));
        String name = copy.file.getName();
        File marker = new File(archive, ".pending81-" + name);
        File sibling = new File(archive.getParentFile(), name);
        Files.write(sibling.toPath(), new byte[] {1});
        Files.delete(copy.file.toPath());
        Files.write(marker.toPath(), new byte[0]);
        assertTrue(recover().isEmpty());
    }

    @Test public void stoppedOrSymlinkedDirectoryPublishesNothing() throws Exception {
        setup();
        DownloadedResourceStore.Resource copy = resource(new byte[] {1});
        assertTrue(pending.record(copy));
        stopped.set(true);
        assertTrue(recover().isEmpty());
        stopped.set(false);
        File link = temporary.newFolder("link").getCanonicalFile();
        File target = new File(archive, "watchface-" + OTHER + ".zip");
        Files.write(target.toPath(), new byte[] {2});
        File marker = new File(archive, ".pending81-watchface-" + OTHER + ".zip");
        Files.createFile(marker.toPath());
        assertTrue(recover().stream().allMatch(x -> !x.sha256.equals(OTHER)));
    }
}
