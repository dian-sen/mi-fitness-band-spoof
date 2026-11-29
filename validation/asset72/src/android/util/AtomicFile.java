package android.util;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
/** OFFLINE TEST STUB: desktop .new/replace implementation. No Android durability claim. */
public final class AtomicFile {
    private final File base, pending;
    public AtomicFile(File base) { this.base = base; this.pending = new File(base.getPath() + ".new"); }
    public FileOutputStream startWrite() throws IOException { return new FileOutputStream(pending); }
    public void finishWrite(FileOutputStream stream) throws IOException {
        stream.getFD().sync();
        stream.close();
        Files.move(pending.toPath(), base.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }
    public void failWrite(FileOutputStream stream) {
        try { stream.close(); } catch (IOException ignored) { }
        pending.delete();
    }
}
