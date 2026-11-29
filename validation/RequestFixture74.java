package io.github.mifitness.bandspoof;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class RequestFixture74 {
 static int checks;
 static void check(boolean x,String why){checks++;if(!x)throw new AssertionError(why);}
 static String json(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r")+"\"";}
 static String sha(String s)throws Exception{byte[] a=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));StringBuilder b=new StringBuilder();for(byte x:a)b.append(String.format("%02x",x&255));return b.toString();}
 public static void main(String[] args)throws Exception{
  Path out=Path.of(args[0]);Files.createDirectories(out);
  Files.writeString(out.resolve("request-logger.js"),RequestCallsitePatcher.loggerForTests());
  String[] names={"builtin","hot","builtin361"};
  String[] digests={"c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153","3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96","5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622"};
  for(int i=0;i<3;i++){
   String original=Files.readString(Path.of(args[i+1]));check(sha(original).equals(digests[i]),"full input SHA");
   check(original.startsWith("!(function"),"admitted originals have no top-level directive prologue");
   for(boolean cross:new boolean[]{true,false}){
    ModelPolicy policy=new ModelPolicy(true,"source.model",cross?"target.model":"source.model");
    String safe=DownloadOnlyJsPatcher.patch(original,policy);check(safe!=null,"mandatory download-only");
    if(cross){safe=DialCachePatcher.patch(safe,policy);check(safe!=null,"mandatory cache");}
    safe=DownloadRequestModelPatcher.patch(original,safe,digests[i],policy);
    safe=DecryptedJsPatcher.patch(original,safe,digests[i]);
    String traced=RequestCallsitePatcher.patch(original,safe,digests[i],policy);
    check(traced!=safe,"probe applies after the actual complete existing pipeline");
    check(RequestCallsitePatcher.patch(original,traced,digests[i],policy)==traced,"idempotent marker");
    check(RequestCallsitePatcher.patch(original+" ",safe,digests[i],policy)==safe,"full original digest gate");
    check(RequestCallsitePatcher.patch(original,safe,"unknown",policy)==safe,"unknown gate");
    check(RequestCallsitePatcher.patch(original,safe,digests[i],ModelPolicy.DISABLED)==safe,"disabled identity");
    String[][] pairs=RequestCallsitePatcher.replacementsForDigest(digests[i],policy);
    StringBuilder j=new StringBuilder("[");for(int p=0;p<pairs.length;p++){
     if(p>0)j.append(',');j.append('[').append(json(pairs[p][0])).append(',').append(json(pairs[p][1])).append(']');
     String missing=safe.replace(pairs[p][0],"missing");check(RequestCallsitePatcher.patch(original,missing,digests[i],policy)==missing,"missing one rejects whole group");
     String duplicate=safe+pairs[p][0];check(RequestCallsitePatcher.patch(original,duplicate,digests[i],policy)==duplicate,"duplicate one rejects whole group");
    }
    j.append(']');String tag=names[i]+(cross?"-cross":"-same");
    Files.writeString(out.resolve(tag+"-before.js"),safe);Files.writeString(out.resolve(tag+"-traced.js"),traced);Files.writeString(out.resolve(tag+"-pairs.json"),j.toString());
   }
  }
  Files.writeString(out.resolve("java74-results.json"),"{\"checks\":"+checks+",\"passed\":true}");
  System.out.println("full-source request fixture PASS checks="+checks);
 }
}
