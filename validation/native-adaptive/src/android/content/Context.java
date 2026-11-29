package android.content;
import java.io.File;
public class Context {
    private final File root;
    public Context(File root) { this.root=root; }
    public File[] getExternalFilesDirs(String ignored) { return new File[]{new File(root,"external")}; }
    public android.content.res.AssetManager getAssets() { return new android.content.res.AssetManager(); }
}
