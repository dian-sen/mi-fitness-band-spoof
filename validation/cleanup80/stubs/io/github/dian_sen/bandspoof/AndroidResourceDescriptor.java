package io.github.dian_sen.bandspoof;
/** Only Android FD edge is replaced; uses public NIO NOFOLLOW equivalent on the host. */
final class AndroidResourceDescriptor implements DownloadedResourceStore.Opener { public DownloadedResourceStore.OpenedFile open(java.io.File file)throws java.io.IOException {return new DownloadedResourceStore.OpenedFile(java.nio.channels.FileChannel.open(file.toPath(),java.nio.file.StandardOpenOption.READ,java.nio.file.LinkOption.NOFOLLOW_LINKS),()->{});} }
