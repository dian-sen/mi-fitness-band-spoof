package io.github.mifitness.bandspoof;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Collections;

import static org.junit.Assert.*;

public final class DownloadedResourceStoreTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private DownloadedResourceStore store(File root, File retained) throws IOException {
        return new DownloadedResourceStore(retained, Collections.singletonList(root));
    }

    private File resource(File root, String name, byte[] bytes) throws IOException {
        File file = new File(root, name);
        Files.write(file.toPath(), bytes);
        return file;
    }

    @Test public void preservesBytesHashAndOriginal() throws Exception {
        File root = temporary.newFolder("cache");
        File retained = temporary.newFolder("retained");
        byte[] bytes = "signed-watch-face".getBytes(StandardCharsets.UTF_8);
        File source = resource(root, "face.bin", bytes);
        DownloadedResourceStore.Resource saved = store(root, retained).preserve(source.getPath());
        assertArrayEquals(bytes, Files.readAllBytes(saved.file.toPath()));
        assertArrayEquals(bytes, Files.readAllBytes(source.toPath()));
        assertEquals(bytes.length, saved.bytes);
        assertEquals(hex(MessageDigest.getInstance("SHA-256").digest(bytes)), saved.sha256);
        assertEquals(retained.getCanonicalFile(), saved.file.getCanonicalFile().getParentFile());
        assertEquals(".bin", saved.extension);
    }

    @Test public void originalCacheDeletionCannotDeleteRetainedResource() throws Exception {
        File root = temporary.newFolder("cache");
        File retained = temporary.newFolder("retained");
        byte[] bytes = {1, 2, 3};
        File source = resource(root, "face.bin", bytes);
        DownloadedResourceStore.Resource saved = store(root, retained).preserve(source.getPath());
        Files.delete(source.toPath());
        assertArrayEquals(bytes, Files.readAllBytes(saved.file.toPath()));
    }

    @Test public void identicalDownloadsAreDeduplicatedByContent() throws Exception {
        File root = temporary.newFolder("cache");
        File retained = temporary.newFolder("retained");
        DownloadedResourceStore store = store(root, retained);
        File first = resource(root, "first.bin", new byte[] {7, 8});
        File second = resource(root, "second.bin", new byte[] {7, 8});
        assertEquals(store.preserve(first.getPath()).file, store.preserve(second.getPath()).file);
        assertEquals(1, retained.listFiles().length);
    }

    @Test public void changedResourceNeverOverwritesEarlierDownload() throws Exception {
        File root = temporary.newFolder("cache");
        File retained = temporary.newFolder("retained");
        DownloadedResourceStore store = store(root, retained);
        File source = resource(root, "face.bin", new byte[] {1});
        File first = store.preserve(source.getPath()).file;
        Files.write(source.toPath(), new byte[] {2});
        File second = store.preserve(source.getPath()).file;
        assertNotEquals(first, second);
        assertArrayEquals(new byte[] {1}, Files.readAllBytes(first.toPath()));
        assertArrayEquals(new byte[] {2}, Files.readAllBytes(second.toPath()));
    }

    @Test public void siblingWithMatchingPrefixIsNotAnOwnedRoot() throws Exception {
        File root = temporary.newFolder("cache");
        File sibling = temporary.newFolder("cache-private");
        File source = resource(sibling, "other.bin", new byte[] {1});
        DownloadedResourceStore store = store(root, temporary.newFolder("retained"));
        assertThrows(IOException.class, () -> store.preserve(source.getPath()));
    }

    @Test public void traversalOutsideOwnedRootIsRejected() throws Exception {
        File root = temporary.newFolder("cache");
        File outside = resource(temporary.getRoot(), "outside.bin", new byte[] {1});
        DownloadedResourceStore store = store(root, temporary.newFolder("retained"));
        assertThrows(IOException.class, () -> store.preserve(new File(root, "../outside.bin").getPath()));
        assertTrue(outside.isFile());
    }

    @Test public void emptyMissingAndDirectoryResourcesAreRejected() throws Exception {
        File root = temporary.newFolder("cache");
        DownloadedResourceStore store = store(root, temporary.newFolder("retained"));
        File empty = resource(root, "empty.bin", new byte[0]);
        assertThrows(IOException.class, () -> store.preserve(empty.getPath()));
        assertThrows(IOException.class, () -> store.preserve(new File(root, "missing.bin").getPath()));
        assertThrows(IOException.class, () -> store.preserve(root.getPath()));
        assertThrows(IOException.class, () -> store.preserve(null));
    }

    @Test public void oversizedResourceIsNotCopiedOrDeleted() throws Exception {
        File root = temporary.newFolder("cache");
        File retained = temporary.newFolder("retained");
        File source = resource(root, "large.bin", new byte[] {1, 2, 3});
        DownloadedResourceStore store = new DownloadedResourceStore(retained, Collections.singletonList(root), 2);
        assertThrows(IOException.class, () -> store.preserve(source.getPath()));
        assertEquals(3, source.length());
        assertEquals(0, retained.listFiles().length);
    }

    @Test public void zipMagicIsRecognizedWithoutTrustingAnInputFilename() throws Exception {
        File root = temporary.newFolder("cache");
        File source = resource(root, "download-cache", new byte[] {'P', 'K', 3, 4, 0});
        DownloadedResourceStore.Resource saved = store(root, temporary.newFolder("retained")).preserve(source.getPath());
        assertEquals(".zip", saved.extension);
        assertTrue(saved.file.getName().matches("watchface-[0-9a-f]{64}\\.zip"));
    }

    @Test public void corruptedExistingCopyIsNotSilentlyOverwritten() throws Exception {
        File root = temporary.newFolder("cache");
        File retained = temporary.newFolder("retained");
        File source = resource(root, "face.bin", new byte[] {1, 2, 3});
        DownloadedResourceStore store = store(root, retained);
        File saved = store.preserve(source.getPath()).file;
        Files.write(saved.toPath(), new byte[] {9, 9, 9});
        assertThrows(IOException.class, () -> store.preserve(source.getPath()));
        assertArrayEquals(new byte[] {9, 9, 9}, Files.readAllBytes(saved.toPath()));
        assertEquals(1, retained.listFiles().length);
        assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(source.toPath()));
    }

    @Test public void invalidRetentionConfigurationIsRejected() throws Exception {
        File root = temporary.newFolder("cache");
        assertThrows(IOException.class, () -> new DownloadedResourceStore(null, Collections.singletonList(root)));
        assertThrows(IOException.class, () -> new DownloadedResourceStore(root, Collections.emptyList()));
        assertThrows(IOException.class, () -> new DownloadedResourceStore(root, Collections.singletonList(root), 0));
        assertThrows(IOException.class, () -> new DownloadedResourceStore(root, Collections.singletonList(root), DownloadedResourceStore.MAX_BYTES + 1));
    }

    private static String hex(byte[] digest) {
        StringBuilder result = new StringBuilder();
        for (byte value : digest) result.append(String.format("%02x", value & 255));
        return result.toString();
    }
}
