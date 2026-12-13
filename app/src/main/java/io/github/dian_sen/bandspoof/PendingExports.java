package io.github.dian_sen.bandspoof;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Worker-only journal. A marker names one retained object, never a source or extraction path. */
final class PendingExports {
    private static final String PREFIX = ".pending81-";
    private static final Pattern NAME = Pattern.compile("watchface-([0-9a-f]{64})([.](?:zip|bin))");
    private static final int MAX_RECOVERIES = 16;
    private final Path directory;

    PendingExports(File archive) throws IOException {
        directory = archive.getCanonicalFile().toPath();
    }

    private boolean localDirectory() throws IOException {
        return Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                && directory.equals(directory.toFile().getCanonicalFile().toPath());
    }

    private Path marker(DownloadedResourceStore.Resource resource) throws IOException {
        String name = resource.file.getName();
        if (!localDirectory() || !NAME.matcher(name).matches()
                || !name.equals("watchface-" + resource.sha256 + resource.extension)
                || !directory.resolve(name).equals(resource.file.toPath())) {
            throw new IOException("Unexpected retained object");
        }
        return directory.resolve(PREFIX + name);
    }

    private static boolean isMarker(Path file) throws IOException {
        return Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) && Files.size(file) == 0;
    }

    boolean record(DownloadedResourceStore.Resource resource) {
        try {
            Path path = marker(resource);
            try {
                Files.createFile(path);
            } catch (FileAlreadyExistsException duplicate) {
                return isMarker(path);
            }
            return true;
        } catch (IOException | RuntimeException unavailable) { return false; }
    }

    void published(DownloadedResourceStore.Resource resource) {
        try {
            Path path = marker(resource);
            if (isMarker(path)) Files.deleteIfExists(path);
        } catch (IOException | RuntimeException ignored) {
            // A later retry checks the published bytes before inserting anything.
        }
    }

    void recover(Consumer<DownloadedResourceStore.Resource> publish, AtomicBoolean stopped) {
        try {
            if (!localDirectory()) return;
            int remaining = MAX_RECOVERIES;
            try (DirectoryStream<Path> markers = Files.newDirectoryStream(directory, PREFIX + "*")) {
                for (Path entry : markers) {
                    if (stopped.get() || remaining == 0) return;
                    try {
                        String name = entry.getFileName().toString().substring(PREFIX.length());
                        Matcher match = NAME.matcher(name);
                        if (!match.matches() || !isMarker(entry)) continue;
                        Path path = directory.resolve(name);
                        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) continue;
                        long bytes = Files.size(path);
                        if (bytes < 1 || bytes > DownloadedResourceStore.MAX_BYTES) continue;
                        DownloadedResourceStore.Resource resource = new DownloadedResourceStore.Resource(
                                path.toFile(), match.group(1), bytes, match.group(2));
                        if (!entry.equals(marker(resource))) continue;
                        try (InputStream input = Channels.newInputStream(FileChannel.open(path,
                                StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS))) {
                            if (!DownloadedResourceExport.matches(input, resource)) continue;
                        }
                        if (stopped.get()) return;
                        remaining--;
                        publish.accept(resource);
                    } catch (IOException | RuntimeException ignored) {
                        // Missing, changed or unreadable data never grants access to the original.
                    }
                }
            }
        } catch (IOException | RuntimeException unavailable) {
            CatalogHook.log("EXPORT81 private queue unavailable");
        }
    }
}
