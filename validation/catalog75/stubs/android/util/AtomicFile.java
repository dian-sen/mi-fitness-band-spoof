package android.util;
import java.io.*;
/** Test-only file I/O adapter: not a test of Android's AtomicFile crash recovery. */
public final class AtomicFile { private final File file; public AtomicFile(File f){file=f;}public FileOutputStream startWrite()throws IOException{return new FileOutputStream(file);}public void finishWrite(FileOutputStream s)throws IOException{s.close();}public void failWrite(FileOutputStream s)throws IOException{s.close();} }
