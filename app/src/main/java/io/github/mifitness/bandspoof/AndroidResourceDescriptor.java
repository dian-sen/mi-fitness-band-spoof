package io.github.mifitness.bandspoof;

import android.annotation.TargetApi;
import android.os.Build;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructStat;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.IOException;

/** Public Android FD APIs only; no private FileChannel fields or hidden-API exemptions. */
@TargetApi(27)
final class AndroidResourceDescriptor implements DownloadedResourceStore.Opener {
    AndroidResourceDescriptor() throws IOException {
        if (Build.VERSION.SDK_INT < 27) {
            throw new IOException("Verified FD retention requires Android 8.1 or later");
        }
    }

    @Override public DownloadedResourceStore.OpenedFile open(File file) throws IOException {
        FileDescriptor descriptor = null;
        FileInputStream input = null;
        try {
            descriptor = Os.open(file.getPath(), OsConstants.O_RDONLY | OsConstants.O_NOFOLLOW
                    | OsConstants.O_CLOEXEC, 0);
            input = new FileInputStream(descriptor); // Public constructor is intentionally non-owner.
            SourceFingerprint opened = fingerprint(Os.fstat(descriptor));
            if (!opened.sameAs(fingerprint(Os.stat(file.getPath())))) {
                throw new IOException("Source path changed while opening its descriptor");
            }
            FileInputStream heldInput = input;
            FileDescriptor ownedDescriptor = descriptor;
            return new DownloadedResourceStore.OpenedFile(input.getChannel(), () -> {
                try {
                    SourceFingerprint current = fingerprint(Os.fstat(heldInput.getFD()));
                    if (!opened.sameAs(current)) {
                        throw new IOException("Resource descriptor changed during retention");
                    }
                } catch (ErrnoException failure) {
                    throw new IOException("Cannot verify held resource descriptor", failure);
                }
            }, () -> closeOwned(heldInput, ownedDescriptor));
        } catch (Throwable failure) {
            try {
                closeOwned(input, descriptor);
            } catch (IOException closing) {
                failure.addSuppressed(closing);
            }
            if (failure instanceof IOException io) throw io;
            throw new IOException("Cannot open verified resource descriptor", failure);
        }
    }

    private static void closeOwned(FileInputStream input, FileDescriptor descriptor) throws IOException {
        try {
            if (input != null) input.close();
        } finally {
            // Stream/channel close does not own this descriptor on Android. Never use hidden constructors.
            if (descriptor != null && descriptor.valid()) {
                try {
                    Os.close(descriptor);
                } catch (ErrnoException failure) {
                    throw new IOException("Cannot close owned resource descriptor", failure);
                }
            }
        }
    }

    private static SourceFingerprint fingerprint(StructStat stat) throws IOException {
        if ((stat.st_mode & OsConstants.S_IFMT) != OsConstants.S_IFREG || stat.st_mtim == null) {
            throw new IOException("Source descriptor is not a verifiable regular file");
        }
        // ctime/nlink change on rename/unlink without changing bytes. Never reject on ctime alone.
        return new SourceFingerprint(stat.st_dev, stat.st_ino, stat.st_size,
                stat.st_mtim.tv_sec, stat.st_mtim.tv_nsec);
    }
}
