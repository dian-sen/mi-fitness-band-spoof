package android.content;
import android.content.res.AssetManager;
import java.io.File;
/** OFFLINE TEST STUB: only the two Context getters used by production. No Android runtime. */
public abstract class Context {
    public abstract File getCacheDir();
    public abstract AssetManager getAssets();
}
