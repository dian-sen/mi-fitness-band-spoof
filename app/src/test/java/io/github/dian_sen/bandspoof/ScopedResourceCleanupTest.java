package io.github.dian_sen.bandspoof;

import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ScopedResourceCleanupTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    static final String HASH = "0123456789abcdef0123456789abcdef";
    final byte[] bin = new byte[] {1, 2, 3, 4, 5};
    final byte[] xml = "<face/>".getBytes(java.nio.charset.StandardCharsets.UTF_8);
    final class Fixture {
        final File root = temporary.newFolder("owned-" + System.nanoTime()).getCanonicalFile();
        final File parent = new File(root, "did/face");
        final File zip = new File(parent, HASH + ".zip");
        final File target = new File(parent, HASH);
        final File privateDir = temporary.newFolder("private-" + System.nanoTime()).getCanonicalFile();
        final ScopedResourceCleanup cleanup = new ScopedResourceCleanup(Collections.singletonList(root), Collections.singletonList(privateDir),
                HostFileIdentity.READER);
        final DownloadedResourceStore store = new DownloadedResourceStore(privateDir, Collections.singletonList(root));
        ScopedResourceCleanup.Operation op;
        Object unzip;
        DownloadedResourceStore.Resource copy;
        Fixture() throws IOException { Files.createDirectories(parent.toPath()); }
        void begin() { op = cleanup.begin(zip, target); assertNotNull(op); }
        void download() throws Exception {
            writeZip(zip, false); assertTrue(cleanup.completed(op, 200, zip.length())); cleanup.delivered(op);
        }
        void extract() throws Exception {
            unzip = cleanup.beforeUnzip(zip.getPath(), target.getPath()); assertNotNull(unzip);
            Files.createDirectories(new File(target, "resources").toPath());
            Files.write(new File(target, "dial.bin").toPath(), bin);
            Files.write(new File(target, "resources/config.xml").toPath(), xml);
            assertSame(op, cleanup.unzipCompleted(unzip, true));
        }
        void publish() throws Exception { copy = store.preserve(zip.getPath()); cleanup.exported(op, copy); }
        void block() { assertSame(op, cleanup.blocked(new File(target, "dial.bin").getPath())); }
        void ready() throws Exception { begin(); download(); extract(); publish(); block(); }
        void keep() { assertFalse(cleanup.clean(op)); assertTrue(zip.isFile()); assertTrue(target.isDirectory()); if (copy != null) assertTrue(copy.file.isFile()); }
    }
    void writeZip(File file, boolean traversal) throws IOException {
        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(file))) {
            out.putNextEntry(new ZipEntry(traversal ? "../dial.bin" : "dial.bin")); out.write(bin); out.closeEntry();
            out.putNextEntry(new ZipEntry("resources/config.xml")); out.write(xml); out.closeEntry();
        }
    }
    @Test public void onlyThisBornArchiveAndManifestExactTargetAreDeleted() throws Exception {
        Fixture f = new Fixture();
        File historical = new File(f.parent, "historical"); Files.createDirectories(historical.toPath());
        Files.write(new File(historical, "keep").toPath(), bin);
        File sibling = new File(f.parent, "another.zip"); Files.write(sibling.toPath(), bin);
        f.ready(); assertTrue(f.cleanup.clean(f.op));
        assertFalse(f.zip.exists()); assertFalse(f.target.exists());
        assertTrue(sibling.isFile()); assertTrue(historical.isDirectory()); assertTrue(f.copy.file.isFile());
        assertFalse(f.cleanup.clean(f.op));
    }
    @Test public void privateCopyWithoutConfirmedPublicExportKeepsEverything() throws Exception {
        Fixture f = new Fixture(); f.begin(); f.download(); f.extract(); f.block();
        f.copy = f.store.preserve(f.zip.getPath()); f.keep();
    }
    @Test public void preexistingDirectoryAndItsFilesAlwaysSurvive() throws Exception {
        Fixture f = new Fixture(); Files.createDirectories(f.target.toPath());
        File old = new File(f.target, "old.bin"); Files.write(old.toPath(), bin);
        f.ready(); assertTrue(f.cleanup.clean(f.op)); assertTrue(old.isFile()); assertTrue(f.target.isDirectory()); assertFalse(f.zip.exists());
    }
    @Test public void preexistingArchiveIsNeverDeletedEvenAfterSuccessfulExport() throws Exception {
        Fixture f = new Fixture(); writeZip(f.zip, false); f.ready();
        assertTrue(f.cleanup.clean(f.op)); assertTrue(f.zip.isFile()); assertFalse(f.target.exists());
    }
    @Test public void addedConcurrentFilePreventsTheEntireDeletionSet() throws Exception {
        Fixture f = new Fixture(); f.ready(); File foreign = new File(f.target, "concurrent.bin"); Files.write(foreign.toPath(), bin);
        f.keep(); assertTrue(foreign.isFile());
    }
    @Test public void sameSizeMtimeResetCannotHideChangedContents() throws Exception {
        Fixture f = new Fixture(); f.ready(); Path p = new File(f.target, "dial.bin").toPath();
        FileTime before = Files.getLastModifiedTime(p); Files.write(p, new byte[] {8, 8, 8, 8, 8}); Files.setLastModifiedTime(p, before);
        f.keep();
    }
    @Test public void byteIdenticalReplacementAfterUnzipHasDifferentIdentityAndSurvives() throws Exception {
        Fixture f = new Fixture(); f.ready(); Path p = new File(f.target, "dial.bin").toPath();
        FileTime modified = Files.getLastModifiedTime(p);
        Object before = HostFileIdentity.READER.read(p, Files.readAttributes(p, java.nio.file.attribute.BasicFileAttributes.class));
        Path moved = p.resolveSibling("held.bin"); Files.move(p, moved); Files.write(p, bin); Files.setLastModifiedTime(p, modified);
        Object after = HostFileIdentity.READER.read(p, Files.readAttributes(p, java.nio.file.attribute.BasicFileAttributes.class));
        assertNotEquals("Fresh inode identity must detect byte-identical same-path replacement", before, after);
        Files.delete(moved);
        f.keep();
    }
    @Test public void archiveReplacementNeverDeletesTheNewGeneration() throws Exception {
        Fixture f = new Fixture(); f.ready(); Path hold = f.zip.toPath().resolveSibling("old.zip");
        Files.move(f.zip.toPath(), hold); writeZip(f.zip, false); f.keep(); assertTrue(Files.exists(hold));
    }
    @Test public void samePathOverlapInvalidatesBothGenerationsAndLateCompletion() throws Exception {
        Fixture f = new Fixture(); f.ready(); ScopedResourceCleanup.Operation newer = f.cleanup.begin(f.zip, f.target);
        assertNotNull(newer); assertFalse(f.cleanup.completed(newer, 200, f.zip.length())); f.keep();
    }
    @Test public void duplicateCompletionInvalidatesCleanup() throws Exception {
        Fixture f = new Fixture(); f.ready(); assertFalse(f.cleanup.completed(f.op, 200, f.zip.length())); f.keep();
    }
    @Test public void failedOriginalResolveDeliveryKeepsEverything() throws Exception {
        Fixture f = new Fixture(); f.ready(); f.cleanup.failed(f.op, "original-promise-failed"); f.keep();
    }
    @Test public void failedUnzipOrMissingCompletionKeepsEverything() throws Exception {
        Fixture f = new Fixture(); f.ready(); f.cleanup.unzipCompleted(f.unzip, false); f.keep();
        Fixture g = new Fixture(); g.begin(); g.download(); g.publish(); assertFalse(g.cleanup.clean(g.op)); assertTrue(g.zip.isFile());
    }
    @Test public void duplicateUnzipCompletionKeepsEverything() throws Exception {
        Fixture f = new Fixture(); f.ready(); f.cleanup.unzipCompleted(f.unzip, true); f.keep();
    }
    @Test public void shutdownQueueAndExportFailuresKeepOriginals() throws Exception {
        for (String reason : Arrays.asList("queue-full", "retention-failed", "public-export-failed")) {
            Fixture f = new Fixture(); f.ready(); f.cleanup.failed(f.op, reason); f.keep();
        }
        Fixture f = new Fixture(); f.ready(); f.cleanup.close(); f.keep();
    }
    @Test public void wrongResourceAndUnknownBlockedPathConferNoPermission() throws Exception {
        Fixture f = new Fixture(); f.begin(); f.download(); f.extract(); f.publish();
        assertNull(f.cleanup.blocked(new File(f.parent, "wrong/dial.bin").getPath())); f.keep();
        Fixture g = new Fixture(); g.ready(); g.cleanup.exported(g.op, f.copy); g.keep();
    }
    @Test public void exportHashMismatchPreservesBothPaths() throws Exception {
        Fixture f = new Fixture(); f.begin(); f.download(); f.extract(); f.block(); f.copy = f.store.preserve(f.zip.getPath());
        f.cleanup.exported(f.op, new DownloadedResourceStore.Resource(f.copy.file, "wrong", f.copy.bytes, ".zip")); f.keep();
    }
    @Test public void outsideAndPrivateRootsCannotBecomeCleanupCandidates() throws Exception {
        Fixture f = new Fixture(); assertNull(f.cleanup.begin(new File(f.privateDir, "a.zip"), null));
        assertNull(f.cleanup.begin(temporary.newFile(), null));
    }
    @Test public void zipSlipAndIncompleteExtractionPreserveEverything() throws Exception {
        Fixture f = new Fixture(); f.begin(); writeZip(f.zip, true);
        assertTrue(f.cleanup.completed(f.op, 200, f.zip.length())); f.cleanup.delivered(f.op); f.extract(); f.publish(); f.block(); f.keep();
        Fixture g = new Fixture(); g.ready(); Files.delete(new File(g.target, "resources/config.xml").toPath()); g.keep();
    }
    @Test public void httpFailureAndWrongBytesNeverAcquireOwnership() throws Exception {
        Fixture f = new Fixture(); f.begin(); writeZip(f.zip, false); assertFalse(f.cleanup.completed(f.op, 403, f.zip.length()));
        assertFalse(f.cleanup.clean(f.op)); assertTrue(f.zip.isFile());
        Fixture g = new Fixture(); g.begin(); writeZip(g.zip, false); assertFalse(g.cleanup.completed(g.op, 200, g.zip.length() + 1));
        assertFalse(g.cleanup.clean(g.op)); assertTrue(g.zip.isFile());
    }
    @Test public void noFollowSymlinkIsPreservedWhenPlatformSupportsIt() throws Exception {
        Fixture f = new Fixture(); f.ready(); Path p = new File(f.target, "dial.bin").toPath();
        Path held = p.resolveSibling("held.bin"); Files.move(p, held);
        try { Files.createSymbolicLink(p, held.getFileName()); }
        catch (UnsupportedOperationException | IOException | SecurityException unavailable) { Files.move(held, p); return; }
        f.keep(); assertTrue(Files.isSymbolicLink(p)); assertTrue(Files.exists(held));
    }
}
