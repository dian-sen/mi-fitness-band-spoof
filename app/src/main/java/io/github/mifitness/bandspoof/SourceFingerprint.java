package io.github.mifitness.bandspoof;

/** FD identity and high-precision modification metadata; rename/unlink ctime is not content. */
final class SourceFingerprint {
    final long device;
    final long inode;
    final long bytes;
    final long modifiedSeconds;
    final long modifiedNanos;

    SourceFingerprint(long device, long inode, long bytes, long seconds, long nanos) {
        if (bytes < 0 || nanos < 0 || nanos >= 1_000_000_000L) {
            throw new IllegalArgumentException("Invalid source fingerprint");
        }
        this.device = device;
        this.inode = inode;
        this.bytes = bytes;
        modifiedSeconds = seconds;
        modifiedNanos = nanos;
    }

    boolean sameAs(SourceFingerprint other) {
        return other != null && device == other.device && inode == other.inode
                && bytes == other.bytes && modifiedSeconds == other.modifiedSeconds
                && modifiedNanos == other.modifiedNanos;
    }
}
