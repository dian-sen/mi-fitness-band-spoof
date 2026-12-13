package android.content.res;
import java.io.*;import java.nio.file.*;
public final class AssetManager { private final Path path; public AssetManager(Path p){path=p;}public InputStream open(String ignored)throws IOException{return Files.newInputStream(path);} }
