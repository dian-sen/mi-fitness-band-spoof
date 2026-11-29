package android.content.res;
import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
/** OFFLINE TEST STUB: explicit in-memory sources, counted opens/closes. Not Android assets. */
public final class AssetManager {
    public interface Source { InputStream open() throws IOException; }
    private final Map<String, Source> sources = new LinkedHashMap<>();
    public int opens, closes;
    public String lastPath;
    public void add(String path, byte[] bytes) { sources.put(path, () -> new ByteArrayInputStream(bytes)); }
    public void add(String path, Source source) { sources.put(path, source); }
    public InputStream open(String path) throws IOException {
        opens++;
        lastPath = path;
        Source source = sources.get(path);
        if (source == null) throw new IOException("SIMULATED missing asset");
        InputStream input = source.open();
        return new FilterInputStream(input) {
            private boolean closed;
            @Override public void close() throws IOException {
                if (!closed) { closed = true; closes++; super.close(); }
            }
        };
    }
}
