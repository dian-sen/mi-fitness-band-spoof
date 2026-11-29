package io.github.dian_sen.bandspoof;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.io.File;
import android.content.Context;
import android.content.res.AssetManager;
/** Identical caller for old and new pipelines; no vendor source is distributed. */
public final class LegacyOutput77 {
 public static void main(String[] args) throws Exception {
  Path out=Path.of(args[0]); Files.createDirectories(out);
  for(int n=1;n<args.length;n++) {
   Path input=Path.of(args[n]); byte[] original=Files.readAllBytes(input);
   for(boolean same:new boolean[]{false,true}) for(boolean catalog:new boolean[]{false,true}) {
    String id=(n-1)+"-"+same+"-"+catalog;
    ModelPolicy policy=new ModelPolicy(true,"source.model",same?"source.model":"target.model");
    BundleFilePatcher patcher=new BundleFilePatcher(new Context(out.resolve("cache/"+id)),catalog);
    File result=patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",policy);
    if(result==null) throw new AssertionError("Known baseline refused "+id);
    byte[] bytes=Files.readAllBytes(result.toPath());
    String hash=java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    System.out.println("RESULT "+id+" "+hash+" "+bytes.length);
    if(!java.util.Arrays.equals(original,Files.readAllBytes(input))) throw new AssertionError("Original modified");
    if(patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",ModelPolicy.DISABLED)!=null) throw new AssertionError("Disabled redirect");
    if(!java.util.Arrays.equals(original,Files.readAllBytes(input))) throw new AssertionError("Disabled modified original");
   }
  }
 }
}
