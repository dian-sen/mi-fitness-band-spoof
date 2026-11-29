package io.github.mifitness.bandspoof;

import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class DownloadedResourceSourceTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private DownloadedResourceStore store(File root, String name) throws IOException {
        return new DownloadedResourceStore(temporary.newFolder(name), Arrays.asList(root));
    }
    private File source(File root) throws IOException {
        File source = new File(root, "face.bin");
        Files.write(source.toPath(), new byte[] {1, 2, 3, 4});
        assertEquals(root.getCanonicalFile(), source.getCanonicalFile().getParentFile());
        return source;
    }

    @Test public void openingVerificationErrorStillClosesTheOwnedDescriptor() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore store = store(root, "retained");
        java.util.concurrent.atomic.AtomicInteger closes = new java.util.concurrent.atomic.AtomicInteger();
        java.util.concurrent.atomic.AtomicReference<java.nio.channels.FileChannel> channelRef =
                new java.util.concurrent.atomic.AtomicReference<>();
        DownloadedResourceStore.Opener opener = file -> {
            java.nio.channels.FileChannel channel = java.nio.channels.FileChannel.open(file.toPath(),
                    java.nio.file.StandardOpenOption.READ, java.nio.file.LinkOption.NOFOLLOW_LINKS);
            channelRef.set(channel);
            return new DownloadedResourceStore.OpenedFile(channel,
                    () -> { throw new AssertionError("opening-verification-error"); }, closes::incrementAndGet);
        };
        AssertionError failure = assertThrows(AssertionError.class, () -> store.open(original.getPath(), opener));
        assertEquals("opening-verification-error", failure.getMessage());
        assertFalse(channelRef.get().isOpen());
        assertEquals(1, closes.get());
    }

    @Test public void openingErrorKeepsOwnedCloseFailureAsSuppressed() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore store = store(root, "retained");
        java.util.concurrent.atomic.AtomicInteger closes = new java.util.concurrent.atomic.AtomicInteger();
        DownloadedResourceStore.Opener opener = file -> new DownloadedResourceStore.OpenedFile(
                java.nio.channels.FileChannel.open(file.toPath(), java.nio.file.StandardOpenOption.READ,
                        java.nio.file.LinkOption.NOFOLLOW_LINKS),
                () -> { throw new AssertionError("opening-verification-error"); },
                () -> { closes.incrementAndGet(); throw new IOException("owned-close-error"); });
        AssertionError failure = assertThrows(AssertionError.class, () -> store.open(original.getPath(), opener));
        assertEquals("opening-verification-error", failure.getMessage());
        assertEquals(1, failure.getSuppressed().length);
        assertEquals("owned-close-error", failure.getSuppressed()[0].getMessage());
        assertEquals(1, closes.get());
    }

    @Test public void originalCanBeUnlinkedBeforeBackgroundCopy() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore store = store(root, "retained");
        try (DownloadedResourceStore.Source held = store.open(original.getPath())) {
            Files.delete(original.toPath());
            assertFalse(original.exists());
            DownloadedResourceStore.Resource copy = store.preserveOpened(held);
            assertArrayEquals(new byte[] {1, 2, 3, 4}, Files.readAllBytes(copy.file.toPath()));
        }
    }

    @Test public void renamedAndReplacedPathDoesNotSwitchToTheReplacement() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore store = store(root, "retained");
        try (DownloadedResourceStore.Source held = store.open(original.getPath())) {
            File moved = new File(root, "moved.bin");
            Files.move(original.toPath(), moved.toPath());
            Files.write(original.toPath(), new byte[] {8, 8, 8, 8});
            DownloadedResourceStore.Resource copy = store.preserveOpened(held);
            assertArrayEquals(new byte[] {1, 2, 3, 4}, Files.readAllBytes(copy.file.toPath()));
            assertArrayEquals(new byte[] {8, 8, 8, 8}, Files.readAllBytes(original.toPath()));
        }
    }

    @Test public void inPlaceTruncationBeforeCopyIsRejected() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore store = store(root, "retained");
        try (DownloadedResourceStore.Source held = store.open(original.getPath())) {
            Files.write(original.toPath(), new byte[] {7});
            assertThrows(IOException.class, () -> store.preserveOpened(held));
        }
    }

    @Test public void descriptorCannotBeConsumedTwice() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore store = store(root, "retained");
        try (DownloadedResourceStore.Source held = store.open(original.getPath())) {
            store.preserveOpened(held);
            assertThrows(IOException.class, () -> store.preserveOpened(held));
        }
    }

    @Test public void wrongStoreCannotConsumeAProvidedDescriptor() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore first = store(root, "first");
        DownloadedResourceStore second = store(root, "second");
        try (DownloadedResourceStore.Source held = first.open(original.getPath())) {
            assertThrows(IOException.class, () -> second.preserveOpened(held));
            assertArrayEquals(new byte[] {1, 2, 3, 4},
                    Files.readAllBytes(first.preserveOpened(held).file.toPath()));
        }
    }

    @Test public void descriptorVerificationRunsBeforeAndAfterCopyEvenWhenPathWasDeleted() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore store = store(root, "retained");
        java.util.concurrent.atomic.AtomicInteger checks = new java.util.concurrent.atomic.AtomicInteger();
        DownloadedResourceStore.Opener opener = file -> {
            java.nio.channels.FileChannel channel = java.nio.channels.FileChannel.open(file.toPath(),
                    java.nio.file.StandardOpenOption.READ, java.nio.file.LinkOption.NOFOLLOW_LINKS);
            return new DownloadedResourceStore.OpenedFile(channel, () -> {
                checks.incrementAndGet();
                assertTrue(channel.isOpen());
                assertEquals(4, channel.size());
            });
        };
        try (DownloadedResourceStore.Source held = store.open(original.getPath(), opener)) {
            Files.delete(original.toPath());
            DownloadedResourceStore.Resource copy = store.preserveOpened(held);
            assertArrayEquals(new byte[] {1, 2, 3, 4}, Files.readAllBytes(copy.file.toPath()));
            assertEquals(3, checks.get()); // opening, before byte copy, after second hash.
        }
    }

    @Test public void equalLengthChangeThenUnlinkIsRejectedByHeldDescriptorVerifier() throws Exception {
        File root = temporary.newFolder("owned");
        File original = source(root);
        DownloadedResourceStore store = store(root, "retained");
        java.util.concurrent.atomic.AtomicInteger generation = new java.util.concurrent.atomic.AtomicInteger();
        DownloadedResourceStore.Opener opener = file -> {
            java.nio.channels.FileChannel channel = java.nio.channels.FileChannel.open(file.toPath(),
                    java.nio.file.StandardOpenOption.READ, java.nio.file.LinkOption.NOFOLLOW_LINKS);
            int openedGeneration = generation.get();
            return new DownloadedResourceStore.OpenedFile(channel, () -> {
                if (generation.get() != openedGeneration) {
                    throw new IOException("Simulated descriptor mtime changed");
                }
            });
        };
        try (DownloadedResourceStore.Source held = store.open(original.getPath(), opener)) {
            Files.write(original.toPath(), new byte[] {8, 8, 8, 8});
            generation.incrementAndGet();
            Files.delete(original.toPath());
            assertThrows(IOException.class, () -> store.preserveOpened(held));
        }
    }
}
