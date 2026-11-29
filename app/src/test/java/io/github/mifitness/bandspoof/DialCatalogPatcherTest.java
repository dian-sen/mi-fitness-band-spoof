package io.github.mifitness.bandspoof;
import org.junit.Test;
import static org.junit.Assert.*;
public final class DialCatalogPatcherTest {
 private final ModelPolicy policy=new ModelPolicy(true,"miwear.watch.n67cn","miwear.watch.o66cn");
 private final String digest="5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622";
 @Test public void exactThreeDialDigestsOnly(){
  assertTrue(DialCatalogPatcher.supportsDigest(digest));
  assertTrue(DialCatalogPatcher.supportsDigest("3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96"));
  assertTrue(DialCatalogPatcher.supportsDigest("c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153"));
  assertFalse(DialCatalogPatcher.supportsDigest(null));assertFalse(DialCatalogPatcher.supportsDigest("5df3"));
  assertFalse(DialCatalogPatcher.supportsDigest("69c9ce8648ea38fea653474a1483be5877be9efd14b83b304bcbe4e2a6f9c1f3"));
 }
 @Test public void oldVersionGateReturnsIdenticalProtectedObject(){
  String protectedText=new String("protected");
  assertSame(protectedText,DialCatalogPatcher.patch("original",protectedText,digest,policy,false));
 }
 @Test public void sameDisabledAndInvalidConfigurationsAreUntouched(){
  String p=new String("protected");
  assertSame(p,DialCatalogPatcher.patch("original",p,digest,ModelPolicy.DISABLED,true));
  assertSame(p,DialCatalogPatcher.patch("original",p,digest,new ModelPolicy(true,"a","a"),true));
  assertSame(p,DialCatalogPatcher.patch("original",p,digest,null,true));
 }
 @Test public void forgedHashAndMissingProtectionNeverReturnAnUnprotectedResult(){
  String p=new String(DownloadOnlyJsPatcher.MARKER+DialCachePatcher.MARKER+" protected");
  assertSame(p,DialCatalogPatcher.patch("forged original",p,digest,policy,true));
  assertSame("protected",DialCatalogPatcher.patch("original","protected",digest,policy,true));
  assertSame(p,DialCatalogPatcher.patch(null,p,digest,policy,true));
  assertNull(DialCatalogPatcher.patch("original",null,digest,policy,true));
 }
 @Test public void boundsAndMarkerAreFailClosed(){
  String p=new String(DownloadOnlyJsPatcher.MARKER+DialCachePatcher.MARKER);
  assertSame(p,DialCatalogPatcher.patch("x".repeat(8*1024*1024+1),p,digest,policy,true));
  String marked=p+DialCatalogPatcher.MARKER;
  assertSame(marked,DialCatalogPatcher.patch("original",marked,digest,policy,true));
 }
 @Test public void onlyExistingReadRoutesAndMetadataAreExposed(){
  assertNull(DialCatalogPatcher.route(-1));assertNull(DialCatalogPatcher.route(20));
  for(int i=0;i<20;i++){
   String route=DialCatalogPatcher.route(i);assertTrue(route.startsWith("/ops/v1/"));
   assertFalse(route.contains("download"));assertFalse(route.contains("favorites"));assertFalse(route.contains("/check"));
  }
  String js=DialCatalogPatcher.helperForTests(policy);
  assertTrue(js.contains("Object.getOwnPropertyDescriptor(payload,\"model\")"));
  assertTrue(js.contains("Object.getOwnPropertyDescriptors(payload)"));assertTrue(js.contains("descriptors.model.value=\"miwear.watch.o66cn\""));
  assertFalse(js.contains("payload.model"));assertFalse(js.contains("isTrial"));assertFalse(js.contains("license"));
  assertTrue(js.contains("count<64"));assertTrue(js.contains("return out;"));
 }
}
