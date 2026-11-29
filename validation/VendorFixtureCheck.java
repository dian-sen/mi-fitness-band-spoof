package io.github.mifitness.bandspoof;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;

/** Offline pure-Java full vendor fixture. Does not execute React Native or build Android. */
public final class VendorFixtureCheck {
    private static final String C="6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899";
    private static final String D="c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153";
    private static int checks;
    private static void check(boolean ok,String why) { checks++; if(!ok)throw new AssertionError(why); }
    private static String sha(String source) throws Exception {
        byte[] bytes=MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
        StringBuilder out=new StringBuilder(); for(byte b:bytes)out.append(String.format("%02x",b&255));return out.toString();
    }
    private static String json(String source) {
        return "\""+source.replace("\\","\\\\").replace("\"","\\\"").replace("\r","\\r").replace("\n","\\n").replace("\t","\\t")+"\"";
    }
    public static void main(String[] args) throws Exception {
        Path out=Path.of(args[0]); Files.createDirectories(out);
        StringBuilder evidence=new StringBuilder("{\"sources\":[");
        for(int i=0;i<4;i++) {
            String digest=i==0?C:i==1?D:i==2?"5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa":"e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6", name=i==0?"common":i==1?"dial":i==2?"hot-common":"common361";
            Path input=Path.of(args[i+1]);String original=Files.readString(input,StandardCharsets.UTF_8);
            check(sha(original).equals(digest),"independent original SHA "+name);
            String[][] pairs=DecryptedJsPatcher.replacementsForDigest(digest);
            String[] required=DecryptedJsPatcher.requiredAnchorsForDigest(digest);
            StringBuilder exported=new StringBuilder("[");
            for(int p=0;p<pairs.length;p++) {if(p>0)exported.append(',');exported.append('[').append(json(pairs[p][0])).append(',').append(json(pairs[p][1])).append(']');}
            Files.writeString(out.resolve(name+"-actual-pairs.json"),exported.append(']').toString(),StandardCharsets.UTF_8);
            String sameObserved=null;
            for(boolean spoof:new boolean[]{true,false}) {
                ModelPolicy policy=new ModelPolicy(true,"source.model",spoof?"target.model":"source.model");
                String safe;
                if(i!=1) {String patched=JsBundlePatcher.patch(original,policy);safe=patched==null?original:patched;}
                else {safe=DownloadOnlyJsPatcher.patch(original,policy);check(safe!=null,"existing DL "+name);String cache=DialCachePatcher.patch(safe,policy);if(cache!=null)safe=cache;}
                String observed=DecryptedJsPatcher.patch(original,safe,digest);
                check(observed!=safe,"known SHA actually observed "+name);
                check(observed.contains(DecryptedJsPatcher.MARKER),"diagnostic marker "+name);
                check(DecryptedJsPatcher.patch(original,observed,digest)==observed,"idempotent existing diagnostic");
                check(DecryptedJsPatcher.patch(original,safe,sha(observed))==safe,"final digest is never original gate");
                check(DecryptedJsPatcher.patch(original+"/*changed*/",safe,digest)==safe,"mutated original cannot pass known digest");
                String[] protectedTokens=i!=1?new String[]{JsBundlePatcher.MARKER}:new String[]{DownloadOnlyJsPatcher.MARKER,DialCachePatcher.MARKER,"__bsDownloadOnly:!0","this.upgradeMode=\"DOWNLOAD_ONLY\""};
                for(String token:protectedTokens)check(count(safe,token)==count(observed,token),"protection token preserved "+token);
                for(String anchor:required) {
                    String missing=safe.replace(anchor,"/*missing*/");
                    check(DecryptedJsPatcher.patch(original,missing,digest)==missing,"missing group returns same protected object");
                    String duplicated=safe+"\n"+anchor;
                    check(DecryptedJsPatcher.patch(original,duplicated,digest)==duplicated,"duplicate group returns same protected object");
                }
                String label=name+(spoof?"-cross":"-same");
                Files.writeString(out.resolve(label+"-already.js"),safe,StandardCharsets.UTF_8);
                Files.writeString(out.resolve(label+"-observed.js"),observed,StandardCharsets.UTF_8);
                if(!spoof)sameObserved=observed;
                System.out.println("FULL "+label+" original="+digest+" safe="+sha(safe)+" observed="+sha(observed)+" PASS");
            }
            if(i>0)evidence.append(',');evidence.append("{\"name\":").append(json(name)).append(",\"original\":").append(json(digest)).append(",\"required\":").append(required.length).append(",\"sameObserved\":").append(json(sha(sameObserved))).append('}');
            check(sha(Files.readString(input,StandardCharsets.UTF_8)).equals(digest),"input remains immutable "+name);
        }
        Files.writeString(out.resolve("actual-logger.js"),DecryptedJsPatcher.loggerSourceForTests(),StandardCharsets.UTF_8);
        String strict="/*vendor-comment*/'other';\n'use strict';\n(function(){return this;})();";
        Files.writeString(out.resolve("strict-source.js"),DecryptedJsPatcher.addLoggerKeepingDirectives(strict),StandardCharsets.UTF_8);
        evidence.append("],\"checks\":").append(checks).append(",\"passed\":true}");
        Files.writeString(out.resolve("java-full-results.json"),evidence.toString(),StandardCharsets.UTF_8);
        System.out.println("Full vendor fixture PASS checks="+checks);
    }
    private static int count(String text,String needle){int n=0;for(int at=0;(at=text.indexOf(needle,at))>=0;at+=needle.length())n++;return n;}
}
