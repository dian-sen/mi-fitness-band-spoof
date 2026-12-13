package io.github.dian_sen.bandspoof;

import static org.junit.Assert.*;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;

import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReadableMap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Standalone export/recovery regression fixture. Uses the real DownloadOnlyResources,
 * DownloadedResourceStore, DownloadedResourceExport and ScopedResourceCleanup with the real
 * fresh no-follow host identity adapter; only Android/React platform edges are stubs.
 * No existing 80 test, provider stub or production source is modified here.
 */
public class ExportRecovery81Test {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    static final String HASH = "0123456789abcdef0123456789abcdef";
    static final String OTHER = "fedcba9876543210fedcba9876543210";
    static final byte[] BIN = {1, 2, 3, 4, 5, 6};
    static final byte[] XML = "<face/>".getBytes(StandardCharsets.UTF_8);

    /** Minimal ReadableMap shape; never shared with the 80 fixture. */
    public static final class MapValue81 implements ReadableMap {
        final Map<String, Object> values = new HashMap<>();
        MapValue81 put(String key, Object value) { values.put(key, value); return this; }
        public boolean hasKey(String key) { return values.containsKey(key); }
        public String getString(String key) { return (String) values.get(key); }
        public int getInt(String key) { return ((Number) values.get(key)).intValue(); }
        public double getDouble(String key) { return ((Number) values.get(key)).doubleValue(); }
    }

    /** Original callback records whether the real success promise was delivered untouched. */
    public static final class Original81 implements Promise {
        int resolved, rejected;
        Object result;
        public void resolve(Object value) { resolved++; result = value; }
        public void reject(String code, String message) { rejected++; }
    }

    final class Fixture implements AutoCloseable {
        final File root = temporary.newFolder("export81-" + System.nanoTime()).getCanonicalFile();
        final ContentResolver resolver = new ContentResolver();
        final Context context = new Context(root, resolver);
        final DownloadOnlyResources resources;
        final ReactDownloadObserver observer;
        final File zip = new File(context.getExternalFilesDirs(null)[0],
                "WatchFace/did/face/" + HASH + ".zip");
        final File target = new File(zip.getParentFile(), HASH);
        final Original81 original = new Original81();
        final ThreadPoolExecutor worker;
        Promise wrapped;

        Fixture() throws Exception { this(null); }

        /** A reader that is unavailable/null must never turn a genuine successful download into a delete. */
        Fixture(ScopedResourceCleanup.KeyReader reader) throws Exception {
            if (!zip.getParentFile().mkdirs() && !zip.getParentFile().isDirectory()) {
                throw new IOException("Cannot create owned WatchFace directory");
            }
            resources = reader == null
                    ? new DownloadOnlyResources(context, HostFileIdentity.READER)
                    : new DownloadOnlyResources(context, reader);
            observer = new ReactDownloadObserver(context, getClass().getClassLoader(), resources);
            Field workers = DownloadOnlyResources.class.getDeclaredField("worker");
            workers.setAccessible(true);
            worker = (ThreadPoolExecutor) workers.get(resources);
        }

        void request() throws Exception {
            HookCall call = new HookCall(observer.download, new com.rnfs.RNFSManager(),
                    new Object[] { new MapValue81().put("toFile", zip.getPath()), original });
            observer.beforeDownload(call);
            assertFalse(call.returnsEarly());
            wrapped = (Promise) call.args[1];
            assertNotSame(original, wrapped);
        }

        void complete() throws Exception {
            wrapped.resolve(new MapValue81().put("statusCode", 200)
                    .put("bytesWritten", (double) zip.length()));
        }

        void drain() throws Exception { worker.submit(() -> { }).get(10, TimeUnit.SECONDS); }

        Object pendingUnzip;

        void beginExtract() throws Exception {
            pendingUnzip = resources.beforeUnzip(zip.getPath(), target.getPath());
            Files.createDirectories(new File(target, "resources").toPath());
            Files.write(new File(target, "dial.bin").toPath(), BIN);
            Files.write(new File(target, "resources/config.xml").toPath(), XML);
        }

        void finishExtract() throws Exception {
            if (pendingUnzip != null) { resources.unzipCompleted(pendingUnzip, true); drain(); }
            pendingUnzip = null;
        }

        void extract() throws Exception {
            beginExtract();
            finishExtract();
        }

        void blockPrepare() throws Exception {
            resources.blockedPreparation("did", "face", BIN.length);
            drain();
        }

        ScopedResourceCleanup.Operation currentOperation() throws Exception {
            Field ledgerField = DownloadOnlyResources.class.getDeclaredField("cleanup");
            ledgerField.setAccessible(true);
            Object ledger = ledgerField.get(resources);
            Field currentField = ScopedResourceCleanup.class.getDeclaredField("current");
            currentField.setAccessible(true);
            Map<?, ScopedResourceCleanup.Operation> current =
                    (Map<?, ScopedResourceCleanup.Operation>) currentField.get(ledger);
            return current.values().stream().findFirst().orElse(null);
        }

        int leases(String path) throws Exception {
            Field stagingField = DownloadOnlyResources.class.getDeclaredField("staging");
            stagingField.setAccessible(true);
            ResourceStaging staging = (ResourceStaging) stagingField.get(resources);
            Field countsField = ResourceStaging.class.getDeclaredField("paths");
            countsField.setAccessible(true);
            Map<String, Integer> counts = (Map<String, Integer>) countsField.get(staging);
            return counts.getOrDefault(new File(path).getCanonicalPath(), 0);
        }

        File[] retained() {
            File dir = new File(context.getFilesDir(), "mi-fitness-band-spoof/download-only");
            return dir.listFiles((d, n) -> n.startsWith("watchface-"));
        }

        void assertArchiveKept() {
            assertTrue("Archive original must be preserved", zip.isFile());
        }

        void assertOriginalsKept() {
            assertArchiveKept();
            assertTrue("Extraction original must be preserved", target.isDirectory());
        }

        public void close() { resources.close(); }
    }

    static void writeZip(File target, byte[] bin) throws IOException {
        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(target))) {
            out.putNextEntry(new ZipEntry("dial.bin")); out.write(bin); out.closeEntry();
            out.putNextEntry(new ZipEntry("resources/config.xml")); out.write(XML); out.closeEntry();
        }
    }

    static void writeZip(File target) throws IOException { writeZip(target, BIN); }

    // --- Reflection over the real private Identity contract -------------------------------

    private static Class<?> identityClass() throws Exception {
        return Class.forName("io.github.dian_sen.bandspoof.ScopedResourceCleanup$Identity");
    }

    private static Object newIdentity(BasicFileAttributes attributes, Object key, String sha) throws Exception {
        Class<?> type = identityClass();
        Constructor<?> constructor = type.getDeclaredConstructor(
                BasicFileAttributes.class, Object.class, String.class);
        constructor.setAccessible(true);
        return constructor.newInstance(attributes, key, sha);
    }

    private static boolean same(Object self, Object other, boolean content) throws Exception {
        Class<?> type = identityClass();
        Method method = type.getDeclaredMethod("same", type, boolean.class);
        method.setAccessible(true);
        return (Boolean) method.invoke(self, other, content);
    }

    /** Delegate NIO attributes with a controlled creation/mtime pair for a directory. */
    static final class Attrs implements BasicFileAttributes {
        final BasicFileAttributes delegate;
        final FileTime created;
        final FileTime modified;
        Attrs(BasicFileAttributes delegate, FileTime created, FileTime modified) {
            this.delegate = delegate; this.created = created; this.modified = modified;
        }
        public FileTime lastModifiedTime() { return modified; }
        public FileTime lastAccessTime() { return delegate.lastAccessTime(); }
        public FileTime creationTime() { return created; }
        public boolean isRegularFile() { return delegate.isRegularFile(); }
        public boolean isDirectory() { return delegate.isDirectory(); }
        public boolean isSymbolicLink() { return delegate.isSymbolicLink(); }
        public boolean isOther() { return delegate.isOther(); }
        public long size() { return delegate.size(); }
        public Object fileKey() { return delegate.fileKey(); }
    }

    @Test
    public void directoryIdentityNeedsContentComparisonWhenCreationFallsBackToMtime() throws Exception {
        File dir = temporary.newFolder("identity-" + System.nanoTime());
        Path path = dir.toPath();
        BasicFileAttributes actual = Files.readAttributes(path, BasicFileAttributes.class,
                LinkOption.NOFOLLOW_LINKS);
        Object key = HostFileIdentity.READER.read(path, actual);
        FileTime creation = actual.creationTime();
        FileTime reused = FileTime.fromMillis(creation.toMillis() + 60_000L);
        Object first = newIdentity(actual, key, null);
        Object modifiedDirectory = newIdentity(new Attrs(actual, creation, reused), key, null);
        assertTrue("Creation/mtime fallback directories share key, kind and creation",
                same(first, modifiedDirectory, false));
        assertFalse("Content(mtime) comparison is necessary to reject a reused directory",
                same(first, modifiedDirectory, true));

        Path bin = new File(dir, "dial.bin").toPath();
        Files.write(bin, BIN);
        BasicFileAttributes beforeAttrs = Files.readAttributes(bin, BasicFileAttributes.class,
                LinkOption.NOFOLLOW_LINKS);
        Object before = HostFileIdentity.READER.read(bin, beforeAttrs);
        Path held = bin.resolveSibling("held.bin");
        Files.move(bin, held);
        Files.write(bin, BIN);
        BasicFileAttributes afterAttrs = Files.readAttributes(bin, BasicFileAttributes.class,
                LinkOption.NOFOLLOW_LINKS);
        Object after = HostFileIdentity.READER.read(bin, afterAttrs);
        assertNotEquals("Fresh no-follow inode must detect byte-identical same-path replacement",
                before, after);
        Files.delete(held);
    }

    // --- Permanent post-publish failure ----------------------------------------------------

    @Test
    public void postPublishCorruptionFailsPermanentlyAndKeepsOriginals() throws Exception {
        try (Fixture f = new Fixture()) {
            f.resolver.mode = "post-publish-corrupt";
            f.request(); writeZip(f.zip); f.complete(); f.drain();
            ScopedResourceCleanup.Operation operation = f.currentOperation();
            assertNotNull(operation);
            assertTrue(operation.failed);
            assertNull(operation.exported);
            assertTrue(f.resolver.rows.isEmpty());
            f.assertArchiveKept();
            assertEquals(1, f.retained().length);
            assertTrue("Permanent failure must leave the archive protected from later cleanup",
                    f.leases(f.zip.getPath()) >= 1);
            assertTrue(f.resources.blocksCleanup(f.zip.getPath()));
            f.blockPrepare();
            assertTrue(operation.failed);
            assertNull(operation.exported);
            f.assertArchiveKept();
            assertTrue(f.resolver.rows.isEmpty());
        }
    }

    // --- Identity unavailable/null: failed cleanup, but real success still copied ----------

    @Test
    public void unavailableIdentityStillCopiesSuccessfulDownloadWithoutDeletingOriginals() throws Exception {
        ScopedResourceCleanup.KeyReader unavailable = (path, attributes) -> {
            throw new IOException("fresh identity unavailable");
        };
        try (Fixture f = new Fixture(unavailable)) {
            f.request(); writeZip(f.zip); byte[] expected = Files.readAllBytes(f.zip.toPath());
            f.complete(); f.drain();
            assertNull("No ownership ledger entry without a fresh identity", f.currentOperation());
            assertEquals(1, f.original.resolved);
            assertEquals(1, f.resolver.rows.size());
            assertArrayEquals(expected, f.resolver.rows.values().iterator().next());
            assertEquals(1, f.retained().length);
            f.assertArchiveKept();
        }
    }

    @Test
    public void nullIdentityStillCopiesSuccessfulDownloadWithoutDeletingOriginals() throws Exception {
        try (Fixture f = new Fixture((path, attributes) -> null)) {
            f.request(); writeZip(f.zip); byte[] expected = Files.readAllBytes(f.zip.toPath());
            f.complete(); f.drain();
            assertNull(f.currentOperation());
            assertEquals(1, f.original.resolved);
            assertEquals(1, f.resolver.rows.size());
            assertArrayEquals(expected, f.resolver.rows.values().iterator().next());
            assertEquals(1, f.retained().length);
            f.assertArchiveKept();
        }
    }

    // --- Exact early pending prepare -------------------------------------------------------

    @Test
    public void earlyPendingPrepareDeletesNothingThenCleansOnlyThisVerifiedGeneration() throws Exception {
        try (Fixture f = new Fixture()) {
            f.request(); writeZip(f.zip); f.complete(); f.drain();
            int exportedByDownload = f.resolver.rows.size();
            f.beginExtract();
            // The packet arrives before the native unzip confirmed success; nothing may be deleted.
            f.blockPrepare();
            assertTrue("A pending unzip must not authorize deletion", f.zip.isFile());
            assertTrue(f.target.isDirectory());
            assertEquals("A pending unzip must not publish a second export",
                    exportedByDownload, f.resolver.rows.size());

            f.finishExtract();
            f.drain();
            assertEquals("Only a verified unzip may export", 1, f.resolver.rows.size());
            // The earlier exact packet must be deferred and then clean this one generation.
            assertFalse("Deferred exact prepare cleans only after verified unzip", f.zip.exists());
            assertFalse(f.target.exists());
            assertEquals(1, f.original.resolved);
        }
    }

    // --- Same path repeated: originals kept, new bytes exported ----------------------------

    @Test
    public void repeatedSamePathKeepsOriginalAndExportsNewBytes() throws Exception {
        try (Fixture f = new Fixture()) {
            f.request(); writeZip(f.zip); f.complete(); f.drain();
            assertEquals(1, f.resolver.rows.size());
            assertNotNull(f.currentOperation());
            f.assertArchiveKept();

            f.request();
            try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(f.zip))) {
                out.putNextEntry(new ZipEntry("new.bin")); out.write(new byte[] {9, 8, 7});
                out.closeEntry();
            }
            byte[] replacement = Files.readAllBytes(f.zip.toPath());
            f.complete(); f.drain();
            assertEquals(2, f.original.resolved);
            assertTrue("New bytes must reach the public export", f.resolver.rows.values().stream()
                    .anyMatch(bytes -> java.util.Arrays.equals(replacement, bytes)));
            assertEquals(2, f.retained().length);
            f.assertArchiveKept();
            assertTrue(f.resources.blocksCleanup(f.zip.getPath()));
        }
    }

    // --- Illegal existing public rows are refused ------------------------------------------

    static String sha256(byte[] bytes) throws Exception {
        byte[] digest = java.security.MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder text = new StringBuilder(64);
        for (byte value : digest) {
            text.append(Character.forDigit((value >>> 4) & 15, 16));
            text.append(Character.forDigit(value & 15, 16));
        }
        return text.toString();
    }

    private void publishMustRefuseExistingRow(byte[] stored) throws Exception {
        try (Fixture f = new Fixture()) {
            f.request(); writeZip(f.zip);
            String retainedName = "watchface-" + sha256(Files.readAllBytes(f.zip.toPath())) + ".zip";
            Uri existing = new Uri("downloads/1");
            ContentValues values = new ContentValues();
            values.put("name", retainedName);
            values.put("path", "Download/MiFitness-DownloadOnly/");
            values.put("pending", 0);
            f.resolver.metadata.put(existing.value, values);
            f.resolver.rows.put(existing.value, stored);
            f.complete(); f.drain();
            assertEquals("A conflicting row must not be overwritten or duplicated",
                    1, f.resolver.rows.size());
            assertArrayEquals("Refusing to overwrite must leave the existing row bytes untouched",
                    stored, f.resolver.rows.get(existing.value));
            f.assertArchiveKept();
            assertEquals(1, f.retained().length);
            assertEquals(1, f.original.resolved);
        }
    }

    @Test public void exportRefusesWrongHashExistingRow() throws Exception {
        publishMustRefuseExistingRow(new byte[] {7, 7, 7});
    }

    @Test public void exportRefusesCorruptExistingRow() throws Exception {
        byte[] corrupt = BIN.clone(); corrupt[0] ^= 1;
        publishMustRefuseExistingRow(corrupt);
    }

    @Test public void exportRefusesExtraBytesExistingRow() throws Exception {
        byte[] extra = java.util.Arrays.copyOf(BIN, BIN.length + 1);
        extra[BIN.length] = 42;
        publishMustRefuseExistingRow(extra);
    }

    @Test
    public void onlyLegalContentAddressedNamesAreObserved() throws Exception {
        File watchFace = new File(temporary.newFolder("names-" + System.nanoTime()), "WatchFace");
        WatchFaceDownloadPaths paths = new WatchFaceDownloadPaths(
                java.util.Collections.singletonList(watchFace));
        String base = new File(watchFace, "did/face").getPath() + File.separator;
        assertTrue(paths.contains(base + HASH));
        assertTrue(paths.contains(base + HASH + ".zip"));
        assertTrue(paths.contains(base + OTHER + ".bin"));
        assertTrue(paths.contains(base + HASH.toUpperCase()));
        assertFalse("Short hashes are not content addressed",
                paths.contains(base + HASH.substring(2)));
        assertFalse("Only zip/bin suffixes are accepted",
                paths.contains(base + HASH + ".apk"));
        assertFalse("Extra path segments are refused",
                paths.contains(base + "nested" + File.separator + HASH + ".zip"));
        assertFalse("Missing face segment is refused", paths.contains(watchFace.getPath() + File.separator + HASH));
        assertFalse("Suffixed hashes are refused", paths.contains(base + HASH + "0.zip"));
        assertNull("Only a legal zip has an extraction candidate",
                paths.extractionCandidate(base + HASH + ".bin"));
        assertFalse(WatchFaceDownloadPaths.completed(200, 0));
        assertFalse(WatchFaceDownloadPaths.completed(404, 1));
        assertTrue(WatchFaceDownloadPaths.completed(200, 1));
    }

    @Test public void sourceChangedBeforeCompletionPreventsExport() throws Exception {
        try (Fixture f = new Fixture()) {
            f.request(); writeZip(f.zip);
            f.wrapped.resolve(new MapValue81().put("statusCode", 200)
                    .put("bytesWritten", (double) BIN.length + 100));
            byte[] changed = {1, 2, 3};
            Files.write(f.zip.toPath(), changed);
            f.drain();
            assertTrue(f.resolver.rows.isEmpty());
            assertArrayEquals(changed, Files.readAllBytes(f.zip.toPath()));
            f.assertArchiveKept();
            assertEquals(1, f.original.resolved);
        }
    }
}