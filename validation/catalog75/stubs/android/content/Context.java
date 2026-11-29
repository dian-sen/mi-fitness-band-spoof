package android.content;
import java.io.*;import java.nio.file.*;
public final class Context { private final File cache; public Context(Path p){cache=p.toFile();} public File getCacheDir(){return cache;} }
