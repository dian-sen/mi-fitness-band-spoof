package io.github.mifitness.bandspoof;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Keeps a verified copy outside the watch-face cache before an install failure can delete it. */
final class DownloadedResourceStore {
    static final long MAX_BYTES = 128L * 1024 * 1024;

    static final class Resource {
        final File file;
        final String sha256;
        final long bytes;
        final String extension;

        Resource(File file, String sha256, long bytes, String extension) {
            this.file = file;
            this.sha256 = sha256;
            this.bytes = bytes;
            this.extension = extension;
        }
    }

    private final File directory;
    private final List<File> allowedRoots = new ArrayList<>();
    private final long limit;

    DownloadedResourceStore(File directory, List<File> allowedRoots) throws IOException {
        this(directory, allowedRoots, MAX_BYTES);
    }

    DownloadedResourceStore(File directory, List<File> allowedRoots, long limit) throws IOException {
        if (directory == null || limit < 1 || limit > MAX_BYTES) {
            throw new IOException("Invalid resource store configuration");
        }
        if (Files.isSymbolicLink(directory.toPath())) {
            throw new IOException("Resource store cannot be a symbolic link");
        }
        this.directory = directory.getCanonicalFile();
        if (!this.directory.isDirectory() && !this.directory.mkdirs()) {
            throw new IOException("Cannot create retained-resource directory");
        }
        if (allowedRoots != null) {
            for (File root : allowedRoots) {
                if (root != null) this.allowedRoots.add(root.getCanonicalFile());
            }
        }
        if (this.allowedRoots.isEmpty()) throw new IOException("No owned resource roots");
        this.limit = limit;
    }

    @FunctionalInterface interface Verification { void verify() throws IOException; }
    @FunctionalInterface interface Opener { OpenedFile open(File file) throws IOException; }
    @FunctionalInterface interface OwnedClose extends java.io.Closeable {
        @Override void close() throws IOException;
    }

    static final class OpenedFile implements AutoCloseable {
        final FileChannel channel;
        final Verification verification;
        private final OwnedClose ownerClose;
        private boolean closed;

        OpenedFile(FileChannel channel, Verification verification) {
            this(channel, verification, () -> { });
        }

        OpenedFile(FileChannel channel, Verification verification, OwnedClose ownerClose) {
            if (channel == null || verification == null || ownerClose == null) {
                throw new IllegalArgumentException("Incomplete opened-resource contract");
            }
            this.channel = channel;
            this.verification = verification;
            this.ownerClose = ownerClose;
        }

        @Override public synchronized void close() throws IOException {
            if (closed) return;
            closed = true;
            // Android FileInputStream(FileDescriptor) is NOT an owner of an Os.open FD.
            // The explicit owner close must also run if stream/channel closing throws.
            try (OwnedClose ignored = ownerClose) {
                channel.close();
            }
        }
    }

    /** Pinning is not immutability: metadata and copied bytes are verified again on the worker. */
    static final class Source implements AutoCloseable {
        final File file;
        final long bytes;
        private final DownloadedResourceStore owner;
        private final BasicFileAttributes attributes;
        private final OpenedFile opened;
        private final FileChannel channel;
        private boolean consumed;

        private Source(DownloadedResourceStore owner, File file, BasicFileAttributes attributes,
                       OpenedFile opened) {
            this.owner = owner;
            this.file = file;
            this.bytes = attributes.size();
            this.attributes = attributes;
            this.opened = opened;
            this.channel = opened.channel;
        }

        @Override public void close() throws IOException { opened.close(); }
    }

    Source open(String sourcePath) throws IOException {
        return open(sourcePath, file -> new OpenedFile(FileChannel.open(file.toPath(),
                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS), () -> { }));
    }

    Source open(String sourcePath, Opener opener) throws IOException {
        if (sourcePath == null || sourcePath.isEmpty()) throw new IOException("Resource path missing");
        File requested = new File(sourcePath);
        if (Files.isSymbolicLink(requested.toPath())) {
            throw new IOException("Resource cannot be a symbolic link");
        }
        File source = requested.getCanonicalFile();
        boolean owned = false;
        for (File root : allowedRoots) {
            if (source.toPath().startsWith(root.toPath()) && !source.equals(root)) {
                owned = true;
                break;
            }
        }
        if (!owned || !Files.isRegularFile(source.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Resource is not a regular file in target-app storage");
        }
        BasicFileAttributes before = Files.readAttributes(source.toPath(), BasicFileAttributes.class,
                LinkOption.NOFOLLOW_LINKS);
        if (before.size() < 1 || before.size() > limit) {
            throw new IOException("Resource size outside retention limit");
        }
        if (opener == null) throw new IOException("Resource descriptor opener missing");
        OpenedFile opened = opener.open(source);
        try {
            BasicFileAttributes after = Files.readAttributes(source.toPath(), BasicFileAttributes.class,
                    LinkOption.NOFOLLOW_LINKS);
            if (opened.channel.size() != before.size() || after.size() != before.size()
                    || !after.lastModifiedTime().equals(before.lastModifiedTime())
                    || (before.fileKey() != null && !before.fileKey().equals(after.fileKey()))) {
                throw new IOException("Resource changed while opening");
            }
            opened.verification.verify();
            return new Source(this, source, before, opened);
        } catch (IOException | RuntimeException | Error failure) {
            try {
                opened.close();
            } catch (Throwable closing) {
                failure.addSuppressed(closing);
            }
            throw failure;
        }
    }

    synchronized Resource preserve(String sourcePath) throws IOException {
        try (Source source = open(sourcePath)) {
            return preserveOpened(source);
        }
    }

    /** Consumes and closes the held descriptor, never reopens a possibly deleted path. */
    synchronized Resource preserveOpened(Source source) throws IOException {
        if (source == null || source.owner != this || source.consumed) {
            throw new IOException("Invalid or consumed resource source");
        }
        source.consumed = true;
        File temporary = null;
        try (Source held = source) {
            source.opened.verification.verify();
            temporary = File.createTempFile("resource-", ".part", directory);
            if (!directory.equals(temporary.getCanonicalFile().getParentFile())) {
                throw new IOException("Unexpected temporary-resource location");
            }
            MessageDigest digest = newDigest();
            long copied = 0;
            byte[] firstBytes = new byte[4];
            int firstCount = 0;
            InputStream input = Channels.newInputStream(source.channel);
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                byte[] chunk = new byte[32768];
                int count;
                while ((count = input.read(chunk)) != -1) {
                    copied += count;
                    if (copied > limit) throw new IOException("Resource grew past retention limit");
                    int prefix = Math.min(4 - firstCount, count);
                    if (prefix > 0) {
                        System.arraycopy(chunk, 0, firstBytes, firstCount, prefix);
                        firstCount += prefix;
                    }
                    digest.update(chunk, 0, count);
                    output.write(chunk, 0, count);
                }
                output.getFD().sync();
            }
            if (copied != source.bytes || source.channel.size() != source.bytes) {
                throw new IOException("Resource changed during retention");
            }
            // A removed/renamed/replaced path does not invalidate the held ORIGINAL inode.
            if (Files.exists(source.file.toPath(), LinkOption.NOFOLLOW_LINKS)) {
                BasicFileAttributes now = Files.readAttributes(source.file.toPath(), BasicFileAttributes.class,
                        LinkOption.NOFOLLOW_LINKS);
                // Missing file keys do not establish identity (e.g. Windows NIO).
                // Android uses the separate fstat verifier on the actual held descriptor.
                boolean sameFile = source.attributes.fileKey() != null && now.fileKey() != null
                        && source.attributes.fileKey().equals(now.fileKey());
                if (sameFile && (now.size() != source.bytes
                        || !now.lastModifiedTime().equals(source.attributes.lastModifiedTime()))) {
                    throw new IOException("Resource changed during retention");
                }
            }
            String sha = hex(digest.digest());
            if (!sha.equals(hash(source.channel, source.bytes))) {
                throw new IOException("Resource changed during retention");
            }
            source.opened.verification.verify();
            String extension = extension(source.file.getName(), firstBytes, firstCount);
            File destination = new File(directory, "watchface-" + sha + extension);
            if (!directory.equals(destination.getCanonicalFile().getParentFile())) {
                throw new IOException("Unexpected retained-resource location");
            }
            if (destination.exists()) {
                if (!Files.isRegularFile(destination.toPath(), LinkOption.NOFOLLOW_LINKS)
                        || destination.length() != copied || !sha.equals(hash(destination))) {
                    throw new IOException("Existing retained resource failed integrity check");
                }
            } else {
                try {
                    Files.move(temporary.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException unsupported) {
                    Files.move(temporary.toPath(), destination.toPath());
                }
            }
            return new Resource(destination, sha, copied, extension);
        } finally {
            if (temporary != null) Files.deleteIfExists(temporary.toPath());
        }
    }

    private String hash(FileChannel channel, long expectedBytes) throws IOException {
        channel.position(0);
        MessageDigest digest = newDigest();
        long bytes = 0;
        InputStream input = Channels.newInputStream(channel);
        byte[] chunk = new byte[32768];
        int count;
        while ((count = input.read(chunk)) != -1) {
            bytes += count;
            if (bytes > limit) throw new IOException("Source grew during verification");
            digest.update(chunk, 0, count);
        }
        if (bytes != expectedBytes || channel.size() != expectedBytes) {
            throw new IOException("Resource changed during verification");
        }
        return hex(digest.digest());
    }

    private String hash(File file) throws IOException {
        MessageDigest digest = newDigest();
        long bytes = 0;
        try (FileInputStream input = new FileInputStream(file)) {
            byte[] chunk = new byte[32768];
            int count;
            while ((count = input.read(chunk)) != -1) {
                bytes += count;
                if (bytes > limit) throw new IOException("Stored resource exceeded limit");
                digest.update(chunk, 0, count);
            }
        }
        return hex(digest.digest());
    }

    private static MessageDigest newDigest() throws IOException {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException impossible) {
            throw new IOException("SHA-256 unavailable", impossible);
        }
    }

    private static String extension(String name, byte[] prefix, int count) {
        if (count == 4 && prefix[0] == 'P' && prefix[1] == 'K'
                && ((prefix[2] == 3 && prefix[3] == 4) || (prefix[2] == 5 && prefix[3] == 6))) {
            return ".zip";
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".zip") ? ".zip" : ".bin";
    }

    private static String hex(byte[] digest) {
        StringBuilder result = new StringBuilder(64);
        for (byte value : digest) {
            result.append(Character.forDigit((value >>> 4) & 15, 16));
            result.append(Character.forDigit(value & 15, 16));
        }
        return result.toString();
    }
}
