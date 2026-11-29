package io.github.mifitness.bandspoof;

import org.junit.Test;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

/** Simulates Android's non-owner channel; does not claim to run Android Os.close. */
public final class OpenedFileOwnershipTest {
    @Test public void explicitOwnerIsClosedOnceEvenWithRepeatedSourceCleanup() throws Exception {
        UnownedChannel channel = new UnownedChannel(false);
        AtomicBoolean ownerOpen = new AtomicBoolean(true);
        AtomicInteger closes = new AtomicInteger();
        DownloadedResourceStore.OpenedFile opened = new DownloadedResourceStore.OpenedFile(channel,
                () -> { }, () -> { ownerOpen.set(false); closes.incrementAndGet(); });
        opened.close();
        opened.close();
        opened.close();
        assertFalse(channel.isOpen());
        assertFalse(ownerOpen.get());
        assertEquals(1, closes.get());
        assertEquals(1, channel.closes.get());
    }

    @Test public void ownerStillClosesWhenNonOwnerChannelCloseFails() throws Exception {
        UnownedChannel channel = new UnownedChannel(true);
        AtomicInteger closes = new AtomicInteger();
        DownloadedResourceStore.OpenedFile opened = new DownloadedResourceStore.OpenedFile(channel,
                () -> { }, closes::incrementAndGet);
        IOException failure = assertThrows(IOException.class, opened::close);
        assertEquals("channel-close", failure.getMessage());
        assertEquals(1, closes.get());
        opened.close();
        assertEquals(1, closes.get());
    }

    @Test public void bothFailuresKeepOriginalErrorAndSuppressOwnedCloseError() {
        UnownedChannel channel = new UnownedChannel(true);
        DownloadedResourceStore.OpenedFile opened = new DownloadedResourceStore.OpenedFile(channel,
                () -> { }, () -> { throw new IOException("owned-close"); });
        IOException failure = assertThrows(IOException.class, opened::close);
        assertEquals("channel-close", failure.getMessage());
        assertEquals(1, failure.getSuppressed().length);
        assertEquals("owned-close", failure.getSuppressed()[0].getMessage());
    }

    @Test public void concurrentCleanupCannotCloseTheOwnerMultipleTimes() throws Exception {
        UnownedChannel channel = new UnownedChannel(false);
        AtomicInteger closes = new AtomicInteger();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        DownloadedResourceStore.OpenedFile opened = new DownloadedResourceStore.OpenedFile(channel,
                () -> { }, closes::incrementAndGet);
        Thread[] threads = new Thread[8];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                try { opened.close(); } catch (Throwable error) { failure.set(error); }
            });
            threads[i].start();
        }
        for (Thread thread : threads) thread.join();
        assertNull(failure.get());
        assertEquals(1, closes.get());
    }

    private static final class UnownedChannel extends FileChannel {
        final AtomicInteger closes = new AtomicInteger();
        private final boolean fail;
        UnownedChannel(boolean fail) { this.fail = fail; }
        @Override protected void implCloseChannel() throws IOException {
            closes.incrementAndGet();
            if (fail) throw new IOException("channel-close");
            // Intentionally does not close any external raw descriptor.
        }
        @Override public int read(ByteBuffer dst) { throw unsupported(); }
        @Override public long read(ByteBuffer[] dsts, int offset, int length) { throw unsupported(); }
        @Override public int write(ByteBuffer src) { throw unsupported(); }
        @Override public long write(ByteBuffer[] srcs, int offset, int length) { throw unsupported(); }
        @Override public long position() { throw unsupported(); }
        @Override public FileChannel position(long position) { throw unsupported(); }
        @Override public long size() { throw unsupported(); }
        @Override public FileChannel truncate(long size) { throw unsupported(); }
        @Override public void force(boolean metadata) { throw unsupported(); }
        @Override public long transferTo(long position, long count, WritableByteChannel target) { throw unsupported(); }
        @Override public long transferFrom(ReadableByteChannel src, long position, long count) { throw unsupported(); }
        @Override public int read(ByteBuffer dst, long position) { throw unsupported(); }
        @Override public int write(ByteBuffer src, long position) { throw unsupported(); }
        @Override public MappedByteBuffer map(MapMode mode, long position, long size) { throw unsupported(); }
        @Override public FileLock lock(long position, long size, boolean shared) { throw unsupported(); }
        @Override public FileLock tryLock(long position, long size, boolean shared) { throw unsupported(); }
        private static UnsupportedOperationException unsupported() { return new UnsupportedOperationException(); }
    }
}
