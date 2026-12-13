package io.github.dian_sen.bandspoof;

import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.Collections;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Independent fixture for the prepare-packet ledger entry; all file identity reads are fresh os.stat. */
public class ScopedPreparationCleanupTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    static final String HASH = "0123456789abcdef0123456789abcdef";
    static final String OTHER = "fedcba9876543210fedcba9876543210";
    static final byte[] BIN = {1,2,3,4,5};
    static final byte[] XML = "<face/>".getBytes(java.nio.charset.StandardCharsets.UTF_8);
    final class Fixture {
        final File root = temporary.newFolder("prepare-" + System.nanoTime()).getCanonicalFile();
        final File module = temporary.newFolder("module-" + System.nanoTime()).getCanonicalFile();
        final ScopedResourceCleanup ledger = new ScopedResourceCleanup(Collections.singletonList(root),
                Collections.singletonList(module), HostFileIdentity.READER);
        final DownloadedResourceStore store = new DownloadedResourceStore(module, Collections.singletonList(root));
        Fixture() throws Exception { }
        Generation ready(String did, String face, String hash, boolean exported) throws Exception {
            Generation g = new Generation(did, face, hash);
            g.operation = ledger.begin(g.zip, g.target); assertNotNull(g.operation);
            try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(g.zip))) {
                out.putNextEntry(new ZipEntry("dial.bin")); out.write(BIN); out.closeEntry();
                out.putNextEntry(new ZipEntry("resources/config.xml")); out.write(XML); out.closeEntry();
            }
            assertTrue(ledger.completed(g.operation, 200, g.zip.length())); ledger.delivered(g.operation);
            Object token = ledger.beforeUnzip(g.zip.getPath(), g.target.getPath()); assertNotNull(token);
            Files.createDirectories(new File(g.target,"resources").toPath());
            Files.write(new File(g.target,"dial.bin").toPath(), BIN);
            Files.write(new File(g.target,"resources/config.xml").toPath(), XML);
            assertSame(g.operation, ledger.unzipCompleted(token, true));
            g.copy = store.preserve(g.zip.getPath());
            if (exported) assertTrue(ledger.exported(g.operation, g.copy));
            return g;
        }
        final class Generation {
            final File zip, target;
            ScopedResourceCleanup.Operation operation;
            DownloadedResourceStore.Resource copy;
            Generation(String did,String face,String hash) throws Exception {
                File parent = new File(root,did + "/" + face); Files.createDirectories(parent.toPath());
                zip = new File(parent,hash + ".zip"); target = new File(parent,hash);
            }
            void kept() {
                assertFalse(ledger.clean(operation)); assertTrue(zip.isFile()); assertTrue(target.isDirectory());
                assertTrue(copy.file.isFile());
            }
        }
    }
    @Test public void uniqueDidFaceAcceptsArchiveOrBinBytesAndPreservesModuleAndSiblings() throws Exception {
        for (boolean archiveBytes : new boolean[]{true,false}) {
            Fixture f = new Fixture(); Fixture.Generation g = f.ready("did","face",HASH,true);
            File sibling = new File(g.zip.getParentFile(),"historical.zip"); Files.write(sibling.toPath(),BIN);
            assertSame(g.operation,f.ledger.blockedPreparation("did","face",archiveBytes ? g.zip.length() : BIN.length));
            assertTrue(f.ledger.clean(g.operation)); assertFalse(g.zip.exists()); assertFalse(g.target.exists());
            assertTrue(g.copy.file.isFile()); assertTrue(sibling.isFile()); assertTrue(f.module.isDirectory());
        }
    }
    @Test public void wrongSizeDidFaceAndUnknownOrInvalidIdentityConferNoPermission() throws Exception {
        Fixture f = new Fixture(); Fixture.Generation g = f.ready("did","face",HASH,true);
        assertNull(f.ledger.blockedPreparation("did","face",g.zip.length()+1));
        assertNull(f.ledger.blockedPreparation("other-did","face",BIN.length));
        assertNull(f.ledger.blockedPreparation("did","other-face",BIN.length));
        assertNull(f.ledger.blockedPreparation("unknown","unknown",BIN.length));
        assertNull(f.ledger.blockedPreparation("../did","face",BIN.length));
        assertNull(f.ledger.blockedPreparation("did","face",0));
        assertFalse(g.operation.blocked); g.kept();
    }
    @Test public void twoLiveHashesOfSameDidFaceAreAmbiguous() throws Exception {
        Fixture f = new Fixture(); Fixture.Generation first = f.ready("did","face",HASH,true);
        Fixture.Generation second = f.ready("did","face",OTHER,true);
        assertNull(f.ledger.blockedPreparation("did","face",BIN.length));
        assertFalse(first.operation.blocked); assertFalse(second.operation.blocked); first.kept(); second.kept();
    }
    @Test public void failedGenerationOfSameFaceStillPreventsSelectingTheOtherHash() throws Exception {
        Fixture f = new Fixture(); Fixture.Generation first = f.ready("did","face",HASH,true);
        Fixture.Generation second = f.ready("did","face",OTHER,true);
        f.ledger.failed(second.operation,"download-failed");
        assertNull(f.ledger.blockedPreparation("did","face",BIN.length)); first.kept(); second.kept();
    }
    @Test public void unrelatedDeviceGenerationDoesNotMaskTheUniqueMatch() throws Exception {
        Fixture f = new Fixture(); Fixture.Generation current = f.ready("did","face",HASH,true);
        Fixture.Generation unrelated = f.ready("other-did","face",OTHER,true);
        assertSame(current.operation,f.ledger.blockedPreparation("did","face",BIN.length));
        assertTrue(f.ledger.clean(current.operation)); assertTrue(current.copy.file.isFile()); unrelated.kept();
    }
    @Test public void failedOperationNeverAcceptsPreparationOrDeletes() throws Exception {
        Fixture f = new Fixture(); Fixture.Generation g = f.ready("did","face",HASH,true);
        f.ledger.failed(g.operation,"unzip-failed");
        assertNull(f.ledger.blockedPreparation("did","face",BIN.length)); g.kept();
    }
    @Test public void privateCopyWithoutConfirmedExportAndFailedExportKeepBothPaths() throws Exception {
        Fixture f = new Fixture(); Fixture.Generation pending = f.ready("did","face",HASH,false);
        assertSame(pending.operation,f.ledger.blockedPreparation("did","face",BIN.length)); pending.kept();
        Fixture failed = new Fixture(); Fixture.Generation g = failed.ready("did","face",HASH,false);
        failed.ledger.failed(g.operation,"public-export-failed");
        assertNull(failed.ledger.blockedPreparation("did","face",BIN.length)); g.kept();
    }
}
