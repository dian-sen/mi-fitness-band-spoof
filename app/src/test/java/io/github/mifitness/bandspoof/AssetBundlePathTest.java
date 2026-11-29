package io.github.mifitness.bandspoof;
import org.junit.Test;
import static org.junit.Assert.*;
public class AssetBundlePathTest {
    @Test public void acceptsOnlySafeExactIndexAssetPaths() {
        assertEquals("index.android.bundle",AssetBundlePath.fromUrl("assets://index.android.bundle"));
        assertEquals("builtin/common-11.302_31/index.android.bundle",AssetBundlePath.fromUrl("assets://builtin/common-11.302_31/index.android.bundle"));
    }
    @Test public void rejectsSchemesTraversalEscapesQueriesAndDifferentBasenames() {
        for(String bad:new String[]{null,"","index.android.bundle","file://index.android.bundle","https://x/index.android.bundle","ASSETS://index.android.bundle","assets://","assets:///index.android.bundle","assets://a//index.android.bundle","assets://./index.android.bundle","assets://a/../index.android.bundle","assets://%2e%2e/index.android.bundle","assets://a%2findex.android.bundle","assets://a\\index.android.bundle","assets://a/index.android.bundle?x","assets://a/index.android.bundle#x","assets://a:index.android.bundle","assets://a/other.bundle","assets://a/","assets://a/\nindex.android.bundle","assets://"+"a".repeat(1024)+"/index.android.bundle"})
            assertNull(String.valueOf(bad),AssetBundlePath.fromUrl(bad));
    }
}
