package io.github.dian_sen.bandspoof;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Event-driven ownership ledger. No directory discovery, timers, background polling or deletion by name. */
final class ScopedResourceCleanup {
    static final int MAX_OPERATIONS = 256;
    static final int MAX_ENTRIES = 2048;
    interface KeyReader { Object read(Path path, BasicFileAttributes attributes) throws IOException; }
    private final KeyReader keyReader;
    private final List<Path> roots = new ArrayList<>();
    private final List<Path> exclusions = new ArrayList<>();
    private final Map<Path, Operation> current = new HashMap<>();
    private long generation;
    private boolean closed;

    static final class Operation {
        final long generation;
        final Path archive;
        final Path target;
        final boolean archiveExisted;
        boolean targetExisted;
        final Map<Path, Identity> ancestors;
        Identity completion;
        Identity blockedTarget;
        Identity blockedResource;
        Map<Path, Identity> extractionSnapshot;
        boolean unzipStarted;
        boolean unzipSucceeded;
        boolean archiveRemoved;
        Path blockedPath;
        DownloadedResourceStore.Resource exported;
        boolean copyClaimed;
        long prepareBytes;
        boolean resolved;
        boolean delivered;
        boolean blocked;
        boolean finished;
        boolean failed;
        String reason = "pending";
        Operation(long generation, Path archive, Path target, boolean archiveExisted,
                  boolean targetExisted, Map<Path, Identity> ancestors) {
            this.generation = generation; this.archive = archive; this.target = target;
            this.archiveExisted = archiveExisted; this.targetExisted = targetExisted;
            this.ancestors = ancestors;
        }
        long generation() { return generation; }
        String reason() { return reason; }
    }

    ScopedResourceCleanup(List<File> allowedRoots, List<File> excludedRoots) throws IOException {
        this(allowedRoots, excludedRoots, (path, attributes) -> attributes.fileKey());
    }

    ScopedResourceCleanup(List<File> allowedRoots, List<File> excludedRoots, KeyReader keyReader) throws IOException {
        this.keyReader = keyReader;
        for (File root : allowedRoots) if (root != null) roots.add(root.getCanonicalFile().toPath());
        if (roots.isEmpty()) throw new IOException("No cleanup roots");
        if (excludedRoots != null) for (File root : excludedRoots) {
            if (root != null) exclusions.add(root.getCanonicalFile().toPath());
        }
    }

    /** Must run BEFORE the original RNFS call. Existing archive/target objects never become owned. */
    synchronized Operation begin(File archiveFile, File exactDialTarget) {
        if (closed) return null;
        if (current.size() >= MAX_OPERATIONS) {
            current.values().removeIf(entry -> entry.finished);
            if (current.size() >= MAX_OPERATIONS) return null;
        }
        try {
            Path archive = checked(archiveFile.toPath());
            Path target = exactDialTarget == null ? null : checked(exactDialTarget.toPath());
            if (target != null && (!target.getParent().equals(archive.getParent()) || target.equals(archive))) {
                throw new IOException("Unrelated extraction target");
            }
            Map<Path, Identity> ancestors = ancestors(archive);
            if (target != null) ancestors.putAll(ancestors(target));
            Operation op = new Operation(++generation, archive, target, exists(archive),
                    target != null && exists(target), ancestors);
            Operation previous = current.get(archive);
            if (previous != null && !previous.finished) {
                fail(previous, "path-reused"); fail(op, "path-reused");
            }
            for (Operation other : current.values()) if (!other.finished && overlaps(op, other)) {
                fail(other, "concurrent-path"); fail(op, "concurrent-path");
            }
            current.put(archive, op);
            return op;
        } catch (IOException | RuntimeException failure) { return null; }
    }

    /** A conflicting generation loses deletion rights. Its own first verified download may still be copied. */
    synchronized boolean claimCopy(Operation op, File file) {
        if (closed || current.get(op.archive) != op || op.finished || op.copyClaimed || op.resolved
                || !op.archive.equals(file.toPath().toAbsolutePath().normalize())) return false;
        if (op.failed && !"path-reused".equals(op.reason) && !"concurrent-path".equals(op.reason)) return false;
        op.copyClaimed = true;
        return true;
    }

    synchronized boolean completed(Operation op, int status, double bytes) {
        if (!valid(op)) return false;
        if (op.resolved) { fail(op, "duplicate-completion"); return false; }
        op.resolved = true;
        try {
            if (!WatchFaceDownloadPaths.completed(status, bytes) || bytes != Math.rint(bytes)) {
                throw new IOException("Incomplete download");
            }
            verifyAncestors(op);
            op.completion = identity(checked(op.archive), true, false);
            if (op.completion.size != (long) bytes) throw new IOException("Wrong download length");
            return true;
        } catch (IOException | RuntimeException failure) { fail(op, "download-unverified"); return false; }
    }

    synchronized void delivered(Operation op) {
        if (valid(op) && op.resolved) op.delivered = true;
    }

    synchronized void failed(Operation op, String reason) { if (op != null) fail(op, reason); }

    synchronized void failedForPath(String path, String reason) {
        if (path == null) return;
        try {
            Path candidate = checked(new File(path).toPath());
            for (Operation op : current.values()) {
                if (op.target != null && candidate.startsWith(op.target) && !candidate.equals(op.target)) fail(op, reason);
            }
        } catch (IOException | RuntimeException ignored) { }
    }

    /** No RNFS event on a cache hit. This token has no entry in the deletion ledger. */
    static final class CachedUnzip {
        final Path archive, target;
        final Identity snapshot;
        boolean consumed;
        CachedUnzip(Path archive, Path target, Identity snapshot) {
            this.archive = archive;
            this.target = target;
            this.snapshot = snapshot;
        }
    }

    synchronized File cachedSource(CachedUnzip token, boolean success) {
        if (closed || token.consumed) return null;
        token.consumed = true;
        if (!success || current.containsKey(token.archive)) return null;
        try {
            identity(checked(token.target), false, false);
            return identity(checked(token.archive), true, false).same(token.snapshot, false)
                    ? token.archive.toFile() : null;
        } catch (IOException | RuntimeException ignored) { return null; }
    }

    private static final class UnzipAttempt {
        final Operation operation;
        boolean delivered;
        UnzipAttempt(Operation operation) { this.operation = operation; }
    }

    /** Snapshot the actual native unzip arguments before the target can be born. */
    synchronized Object beforeUnzip(String archivePath, String targetPath) {
        if (closed || archivePath == null || targetPath == null) return null;
        try {
            Path archive = checked(new File(archivePath).toPath());
            Path target = checked(new File(targetPath).toPath());
            Operation op = current.get(archive);
            if (op == null) {
                for (Path root : roots) {
                    if (!archive.startsWith(root) || archive.getNameCount() != root.getNameCount() + 3) continue;
                    String name = archive.getFileName().toString();
                    if (!name.matches("(?:[a-fA-F0-9]{32}|[a-fA-F0-9]{40}|[a-fA-F0-9]{64})[.]zip")
                            || !target.equals(archive.resolveSibling(name.substring(0, name.length() - 4)))) return null;
                    Identity snapshot = identity(archive, true, false);
                    if (snapshot.size < 1 || snapshot.size > DownloadedResourceStore.MAX_BYTES) return null;
                    return new CachedUnzip(archive, target, snapshot);
                }
                return null;
            }
            if (!valid(op)) return null;
            if (!op.resolved || !op.delivered || op.unzipStarted || !target.equals(op.target)) {
                fail(op, "unzip-unassociated-or-reused"); return null;
            }
            verifyAncestors(op);
            if (!identity(archive, true, false).same(op.completion, false)) {
                fail(op, "unzip-wrong-archive"); return null;
            }
            op.targetExisted |= exists(target);
            op.ancestors.putAll(ancestors(target));
            op.unzipStarted = true;
            return new UnzipAttempt(op);
        } catch (IOException | RuntimeException ignored) { return null; }
    }

    synchronized Operation unzipCompleted(Object token, boolean originalDeliveredSuccess) {
        if (!(token instanceof UnzipAttempt attempt)) return null;
        Operation op = attempt.operation;
        if (!valid(op)) return null;
        if (attempt.delivered || !originalDeliveredSuccess) { fail(op, "unzip-failed-or-duplicate"); return null; }
        attempt.delivered = true;
        try {
            verifyAncestors(op);
            identity(checked(op.target), false, false);
            op.unzipSucceeded = true;
            if (!op.targetExisted) {
                op.extractionSnapshot = new LinkedHashMap<>();
                inventoryIdentities(op.target, op.extractionSnapshot);
            }
            return op;
        } catch (IOException | RuntimeException failure) { fail(op, "unzip-target-unverified"); return null; }
    }

    /** An exact blocked bin descendant confirms which target the app actually consumed. */
    synchronized Operation blocked(String path) {
        if (closed || path == null || path.isEmpty()) return null;
        try {
            Path blocked = checked(new File(path).toPath());
            for (Operation op : current.values()) {
                boolean descendant = op.target != null && blocked.startsWith(op.target) && !blocked.equals(op.target);
                if (!descendant) continue;
                if (!valid(op)) return null;
                if (op.blocked) {
                    if (blocked.equals(op.blockedPath)) {
                        Identity repeat = identity(blocked, true, false);
                        if (repeat.same(op.blockedResource, false)) return op;
                    }
                    fail(op, "duplicate-or-out-of-order-block"); return null;
                }
                if (!op.resolved || !op.delivered || !op.unzipSucceeded) {
                    fail(op, "out-of-order-block"); return null;
                }
                verifyAncestors(op);
                if (!op.archiveRemoved) {
                    Identity now = identity(op.archive, true, false);
                    if (!now.same(op.completion, false)) throw new IOException("Archive changed");
                } else if (!exists(op.archive)) {
                    // The already verified archive was removed at the post-unzip safe point.
                } else {
                    throw new IOException("Archive path reused after cleanup");
                }
                if (descendant) {
                    if (!blocked.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".bin")) {
                        fail(op, "wrong-blocked-resource");
                        throw new IOException("Not the installed resource");
                    }
                    op.blockedResource = identity(blocked, true, false);
                    op.blockedTarget = identity(op.target, false, false);
                }
                op.blocked = true; op.blockedPath = blocked;
                return op;
            }
        } catch (IOException | RuntimeException ignored) { /* Unknown paths confer no ownership. */ }
        return null;
    }

    /** A blocked prepare packet carries did/face/size, not a local path. Associate only one live generation. */
    private Operation uniquePreparation(String did, String faceId) {
        if (closed || !segment(did) || !segment(faceId)) return null;
        Operation candidate = null;
        for (Operation op : current.values()) {
            if (op.finished || op.target == null) continue;
            Path face = op.archive.getParent(), device = face == null ? null : face.getParent();
            if (device == null || !did.equals(device.getFileName().toString())
                    || !faceId.equals(face.getFileName().toString())) continue;
            // Count failed/ambiguous generations too: a later packet may not select an older resource.
            if (candidate != null) return null;
            candidate = op;
        }
        return valid(candidate) && candidate.resolved && candidate.delivered ? candidate : null;
    }

    // Bind the event at arrival, before a busy I/O queue can select a newer generation.
    synchronized Operation notePreparation(String did, String faceId, long bytes) {
        Operation op = uniquePreparation(did, faceId);
        if (op == null || !op.unzipStarted || bytes <= 0 || op.targetExisted) return null;
        if (op.prepareBytes != 0 && op.prepareBytes != bytes) {
            fail(op, "conflicting-prepare");
            return null;
        }
        op.prepareBytes = bytes;
        return op;
    }

    synchronized boolean matchPreparation(Operation op) {
        if (!valid(op) || op.blocked || op.prepareBytes == 0 || !op.unzipSucceeded) return false;
        Path face = op.archive.getParent();
        String did = face.getParent().getFileName().toString(), faceId = face.getFileName().toString();
        long bytes = op.prepareBytes;
        op.prepareBytes = 0;
        if (uniquePreparation(did, faceId) != op) return false;
        return blockedPreparation(did, faceId, bytes) == op;
    }

    synchronized Operation blockedPreparation(String did, String faceId, long bytes) {
        Operation candidate = uniquePreparation(did, faceId);
        if (candidate == null || bytes <= 0 || !candidate.unzipSucceeded
                || candidate.extractionSnapshot == null) return null;
        try {
            verifyAncestors(candidate);
            Path bin = null;
            for (Map.Entry<Path, Identity> entry : candidate.extractionSnapshot.entrySet()) {
                if (!entry.getValue().regular || !entry.getKey().getFileName().toString()
                        .toLowerCase(java.util.Locale.ROOT).endsWith(".bin")) continue;
                if (bin != null) return null;
                bin = entry.getKey();
            }
            if (bin == null) return null;
            Identity actual = identity(checked(bin), true, true);
            if (bytes != candidate.completion.size && bytes != actual.size) return null;
            if (!actual.same(candidate.extractionSnapshot.get(bin), false)) return null;
            String relative = candidate.target.relativize(bin).toString().replace(File.separatorChar, '/');
            Entry archived = manifest(candidate.archive).get(relative);
            if (archived == null || archived.directory || archived.bytes != actual.size || !archived.sha.equals(actual.sha)) return null;
            return blocked(bin.toString());
        } catch (IOException | RuntimeException unavailable) { return null; }
    }
    private static boolean segment(String value) {
        return value != null && !value.isEmpty() && value.length() <= 256
                && !value.equals(".") && !value.equals("..") && value.matches("[A-Za-z0-9_.-]+");
    }

    /** Call only after public publish has closed, read back and made the export visible successfully. */
    synchronized boolean exported(Operation op, DownloadedResourceStore.Resource resource) {
        if (!valid(op)) return false;
        if (op.exported != null) { fail(op, "duplicate-export"); return false; }
        if (!op.resolved || resource == null || resource.bytes != op.completion.size) {
            fail(op, "wrong-export"); return false;
        }
        op.exported = resource;
        return true;
    }

    /** Runs on the existing bounded worker, serialized with begin/close and every other generation. */
    synchronized boolean clean(Operation op) {
        if (!valid(op) || !op.resolved || !op.delivered || op.exported == null
                || !op.unzipSucceeded || !op.blocked || op.target == null || op.blockedTarget == null) return false;
        try {
            verifyAncestors(op);
            Path archive = checked(op.archive);
            Identity archiveNow = null;
            if (!op.archiveRemoved) {
                archiveNow = identity(archive, true, true);
                if (!archiveNow.same(op.completion, false) || !archiveNow.sha.equals(op.exported.sha256)
                        || archiveNow.size != op.exported.bytes) throw new IOException("Archive changed or wrong export");
            } else if (exists(archive)) throw new IOException("Removed archive path was reused");
            // The retained copy is an immutable input, never a cleanup candidate.
            if (op.exported.file.toPath().toAbsolutePath().normalize().equals(archive)) {
                throw new IOException("Retained archive cannot be a cleanup candidate");
            }
            Map<Path, Identity> tree = new LinkedHashMap<>();
            boolean targetOwned = !op.targetExisted;
            Map<String, Entry> manifest = manifest(op.exported.file.toPath());
            String relative = op.target.relativize(op.blockedPath).toString().replace(File.separatorChar, '/');
            Entry used = manifest.get(relative);
            if (used == null || used.directory) throw new IOException("Blocked path is not in this archive");
            if (!identity(checked(op.target), false, false).same(op.blockedTarget, false)) {
                throw new IOException("Extraction target changed");
            }
            Identity usedNow = identity(checked(op.blockedPath), true, true);
            if (!usedNow.same(op.blockedResource, false) || usedNow.size != used.bytes
                    || !usedNow.sha.equals(used.sha)) throw new IOException("Blocked resource differs from archive");
            if (targetOwned) {
                if (!op.unzipSucceeded || op.extractionSnapshot == null) throw new IOException("Unzip success unverified");
                for (Map.Entry<Path, Identity> entry : op.extractionSnapshot.entrySet()) {
                    if (!identity(checked(entry.getKey()), entry.getValue().regular, false)
                            .same(entry.getValue(), false)) throw new IOException("Extraction reused after unzip");
                }
                Path target = checked(op.target);
                if (!identity(target, false, false).same(op.blockedTarget, false)) {
                    throw new IOException("Extraction directory replaced");
                }
                inventory(target, target, tree, manifest);
                if (tree.size() != manifest.size() + 1 || !tree.keySet().equals(op.extractionSnapshot.keySet())) {
                    throw new IOException("Extraction contents differ");
                }
                // The exact blocked file is already required to match the archive manifest above.
            }
            // Validate archive and exact target as one operation before the first deletion.
            verifyAncestors(op);
            if (!identity(checked(archive), true, true).same(archiveNow, true)) {
                throw new IOException("Archive reused during cleanup");
            }
            for (Map.Entry<Path, Identity> entry : tree.entrySet()) {
                if (!identity(checked(entry.getKey()), entry.getValue().regular, entry.getValue().regular)
                        .same(entry.getValue(), true)) throw new IOException("Extraction changed during cleanup");
            }
            if (!tree.isEmpty()) {
                Map<Path, Identity> again = new LinkedHashMap<>();
                inventory(op.target, op.target, again, manifest(op.exported.file.toPath()));
                if (!sameTree(tree, again)) throw new IOException("Concurrent extraction write");
            }
            List<Path> deletion = new ArrayList<>(tree.keySet());
            deletion.sort(Comparator.comparingInt(Path::getNameCount).reversed());
            for (Path path : deletion) {
                Identity expected = tree.get(path);
                // Directory mtimes change as our own child deletions proceed; identity must not change.
                Identity now = identity(checked(path), expected.regular, expected.regular);
                if (!now.same(expected, expected.regular)) throw new IOException("Extraction reused before unlink");
                Files.delete(path); // Exact recorded children only; never recursive glob/delete or following links.
            }
            if (!op.archiveExisted) {
                if (!identity(checked(archive), true, true).same(archiveNow, true)) {
                    throw new IOException("Archive reused before unlink");
                }
                Files.delete(archive);
            }
            op.archiveRemoved = true;
            op.finished = true; op.reason = "export-verified-scoped-cleanup";
            return true;
        } catch (IOException | RuntimeException failure) { fail(op, "cleanup-preserved:" + failure.getClass().getSimpleName()); return false; }
    }

    synchronized void close() {
        closed = true;
        for (Operation op : current.values()) if (!op.finished) fail(op, "shutdown");
    }

    private boolean valid(Operation op) {
        return !closed && op != null && !op.failed && !op.finished && current.get(op.archive) == op;
    }
    private static void fail(Operation op, String reason) { op.failed = true; op.reason = reason; }
    private static boolean overlaps(Operation a, Operation b) {
        return a.archive.equals(b.archive) || (a.target != null && (a.target.equals(b.target)
                || b.archive.startsWith(a.target))) || (b.target != null && a.archive.startsWith(b.target));
    }
    private Path checked(Path requested) throws IOException {
        Path absolute = requested.toAbsolutePath().normalize();
        Path canonical = absolute.toFile().getCanonicalFile().toPath();
        if (!absolute.equals(canonical)) throw new IOException("Non-canonical cleanup path");
        boolean owned = false;
        for (Path root : roots) if (!absolute.equals(root) && absolute.startsWith(root)) { owned = true; break; }
        if (!owned) throw new IOException("Path outside cleanup roots");
        for (Path excluded : exclusions) if (absolute.startsWith(excluded)) throw new IOException("Retained/export path excluded");
        for (Path cursor = absolute; cursor != null; cursor = cursor.getParent()) {
            if (Files.isSymbolicLink(cursor)) throw new IOException("Symlink cleanup path");
        }
        return absolute;
    }
    private Map<Path, Identity> ancestors(Path path) throws IOException {
        Map<Path, Identity> result = new LinkedHashMap<>();
        for (Path cursor = path.getParent(); cursor != null; cursor = cursor.getParent()) {
            if (exists(cursor)) result.put(cursor, identity(cursor, false, false));
        }
        return result;
    }
    private void verifyAncestors(Operation op) throws IOException {
        checked(op.archive);
        if (op.target != null) checked(op.target);
        for (Map.Entry<Path, Identity> entry : op.ancestors.entrySet()) {
            if (!identity(entry.getKey(), false, false).same(entry.getValue(), false)) {
                throw new IOException("Parent replaced");
            }
        }
    }
    private static boolean exists(Path path) { return Files.exists(path, LinkOption.NOFOLLOW_LINKS); }
    private static boolean sameTree(Map<Path, Identity> a, Map<Path, Identity> b) {
        if (!a.keySet().equals(b.keySet())) return false;
        for (Path path : a.keySet()) if (!a.get(path).same(b.get(path), true)) return false;
        return true;
    }
    private void inventoryIdentities(Path path, Map<Path, Identity> result) throws IOException {
        if (result.size() >= MAX_ENTRIES) throw new IOException("Extraction snapshot too large");
        checked(path);
        BasicFileAttributes a = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        result.put(path, identity(path, a.isRegularFile(), false));
        if (a.isDirectory()) try (DirectoryStream<Path> children = Files.newDirectoryStream(path)) {
            for (Path child : children) inventoryIdentities(child, result);
        }
    }

    private void inventory(Path root, Path path, Map<Path, Identity> result, Map<String, Entry> manifest)
            throws IOException {
        if (result.size() >= MAX_ENTRIES) throw new IOException("Extraction exceeds cleanup bound");
        checked(path);
        BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        boolean regular = attributes.isRegularFile();
        Identity identity = identity(path, regular, regular);
        if (!path.equals(root)) {
            String relative = root.relativize(path).toString().replace(File.separatorChar, '/');
            Entry expected = manifest.get(relative);
            if (expected == null || expected.directory == regular || (regular &&
                    (identity.size != expected.bytes || !identity.sha.equals(expected.sha)))) {
                throw new IOException("Extraction contains unrelated or changed file");
            }
        }
        result.put(path, identity);
        if (!regular) try (DirectoryStream<Path> children = Files.newDirectoryStream(path)) {
            for (Path child : children) inventory(root, child, result, manifest);
        }
    }
    private static final class Entry {
        final boolean directory; final long bytes; final String sha;
        Entry(boolean directory, long bytes, String sha) { this.directory = directory; this.bytes = bytes; this.sha = sha; }
    }
    private static Map<String, Entry> manifest(Path archive) throws IOException {
        Map<String, Entry> result = new HashMap<>();
        long total = 0;
        try (ZipInputStream zip = new ZipInputStream(Channels.newInputStream(FileChannel.open(archive,
                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                if (name.endsWith("/")) name = name.substring(0, name.length() - 1);
                if (name.isEmpty() || name.startsWith("/") || name.indexOf('\\') >= 0 || name.indexOf(':') >= 0
                        || name.contains("//")) throw new IOException("Unsafe archive entry");
                for (String part : name.split("/")) if (part.equals("..") || part.equals(".") || part.isEmpty()) {
                    throw new IOException("Unsafe archive traversal");
                }
                Entry previous = result.get(name);
                if (previous != null && (!previous.directory || !entry.isDirectory())) throw new IOException("Duplicate archive entry");
                if (entry.isDirectory()) result.put(name, new Entry(true, 0, null));
                else {
                    MessageDigest digest = digest(); long bytes = 0; byte[] buffer = new byte[32768]; int count;
                    while ((count = zip.read(buffer)) != -1) {
                        bytes += count; total += count;
                        if (total > DownloadedResourceStore.MAX_BYTES) throw new IOException("Expanded archive too large");
                        digest.update(buffer, 0, count);
                    }
                    result.put(name, new Entry(false, bytes, hex(digest.digest())));
                }
                int slash = name.lastIndexOf('/');
                while (slash >= 0) {
                    String parent = name.substring(0, slash);
                    Entry existing = result.get(parent);
                    if (existing != null && !existing.directory) throw new IOException("Archive path type conflict");
                    result.put(parent, new Entry(true, 0, null)); slash = parent.lastIndexOf('/');
                }
                if (result.size() >= MAX_ENTRIES) throw new IOException("Too many archive entries");
                zip.closeEntry();
            }
        }
        if (result.isEmpty()) throw new IOException("Empty or invalid ZIP manifest");
        return result;
    }
    private static final class Identity {
        final Object key; final boolean regular; final long size; final FileTime modified; final FileTime created; final String sha;
        Identity(BasicFileAttributes a, Object key, String sha) { this.key = key; regular = a.isRegularFile(); size = a.size();
            modified = a.lastModifiedTime(); created = a.creationTime(); this.sha = sha; }
        boolean same(Identity other, boolean content) {
            return other != null && key != null && key.equals(other.key) && regular == other.regular
                    // Android filesystems may expose mtime as birth time. A child changes both.
                    && (created.equals(other.created) || (!regular && !content
                            && created.equals(modified) && other.created.equals(other.modified)))
                    && (!regular || (size == other.size && modified.equals(other.modified)))
                    && (!content || (!regular ? modified.equals(other.modified) : java.util.Objects.equals(sha, other.sha)));
        }
    }
    private Identity identity(Path path, boolean regular, boolean hash) throws IOException {
            BasicFileAttributes before = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            Object key = keyReader.read(path, before);
            if (key == null || before.isSymbolicLink() || before.isRegularFile() != regular
                    || (!regular && !before.isDirectory())) throw new IOException("Unverifiable file identity");
            String sha = null;
            if (hash) {
                MessageDigest digest = digest(); long bytes = 0; byte[] buffer = new byte[32768];
                try (InputStream input = Channels.newInputStream(FileChannel.open(path, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS))) {
                    int count; while ((count = input.read(buffer)) != -1) {
                        bytes += count; if (bytes > DownloadedResourceStore.MAX_BYTES) throw new IOException("File too large");
                        digest.update(buffer, 0, count);
                    }
                }
                if (bytes != before.size()) throw new IOException("File changed while hashing");
                sha = hex(digest.digest());
            }
            Identity result = new Identity(before, key, sha);
            BasicFileAttributes afterAttributes = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            Identity after = new Identity(afterAttributes, keyReader.read(path, afterAttributes), sha);
            if (!result.same(after, true)) throw new IOException("File changed while reading identity");
            return result;
    }
    private static MessageDigest digest() throws IOException {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException impossible) { throw new IOException(impossible); }
    }
    private static String hex(byte[] bytes) {
        StringBuilder text = new StringBuilder(64);
        for (byte b : bytes) { text.append(Character.forDigit((b >>> 4) & 15, 16)); text.append(Character.forDigit(b & 15, 16)); }
        return text.toString();
    }
}
