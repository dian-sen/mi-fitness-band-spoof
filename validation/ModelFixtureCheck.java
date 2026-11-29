package io.github.mifitness.bandspoof;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;

/** Full original-SHA experiment admission and pipeline regression, offline only. */
public final class ModelFixtureCheck {
    private static final String[] DIGESTS={
        "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
        "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96",
        "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622"};
    private static int checks;
    private static void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
    private static int count(String text,String needle){int n=0;for(int at=0;(at=text.indexOf(needle,at))>=0;at+=needle.length())n++;return n;}
    private static String sha(String text)throws Exception{
        byte[] bytes=MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        StringBuilder out=new StringBuilder();for(byte b:bytes)out.append(String.format("%02x",b&255));return out.toString();
    }
    private static String json(String text){return "\""+text.replace("\\","\\\\").replace("\"","\\\"").replace("\r","\\r").replace("\n","\\n")+"\"";}
    public static void main(String[] args)throws Exception{
        Path out=Path.of(args[0]);Files.createDirectories(out);
        StringBuilder records=new StringBuilder("{\"variants\":[");
        for(int i=0;i<3;i++){
            String name=i==0?"builtin":i==1?"hot":"builtin361",digest=DIGESTS[i];
            Path input=Path.of(args[i+1]);String original=Files.readString(input,StandardCharsets.UTF_8);
            check(sha(original).equals(digest),"independent original digest");
            ModelPolicy cross=new ModelPolicy(true,"source.model","target.model");
            String[][] pairs=DownloadRequestModelPatcher.replacementsForDigest(digest,cross);
            StringBuilder exported=new StringBuilder("[");
            for(int p=0;p<pairs.length;p++){
                if(p>0)exported.append(',');
                exported.append('[').append(json(pairs[p][0])).append(',').append(json(pairs[p][1])).append(']');
                check(count(original,pairs[p][0])==1,"each complete callsite unique in original");
            }
            Files.writeString(out.resolve(name+"-pairs.json"),exported.append(']').toString());
            for(boolean spoof:new boolean[]{true,false}){
                ModelPolicy policy=new ModelPolicy(true,"source.model",spoof?"target.model":"source.model");
                String safe=DownloadOnlyJsPatcher.patch(original,policy);
                check(safe!=null,"download-only mandatory");
                if(spoof){safe=DialCachePatcher.patch(safe,policy);check(safe!=null,"cross cache mandatory");}
                String experiment=DownloadRequestModelPatcher.patch(original,safe,digest,policy);
                check(experiment!=null,"experiment preserves protected output");
                if(spoof){
                    check(experiment!=safe,"cross experiment admitted");
                    check(count(experiment,"(\"boolean\"==typeof ")==2,"exactly two strict boolean trial selectors");
                    check(count(experiment,DownloadRequestModelPatcher.MARKER)==1,"one experiment marker");
                    check(DownloadRequestModelPatcher.patch(original,experiment,digest,policy)==experiment,"idempotent");
                    check(DownloadRequestModelPatcher.patch(original+"/*mutated*/",safe,digest,policy)==safe,"full original digest enforced");
                    check(DownloadRequestModelPatcher.patch(original,safe,sha(safe),policy)==safe,"output digest not accepted as input");
                    check(DownloadRequestModelPatcher.patch(original,safe,"unknown",policy)==safe,"unknown digest rejected");
                    check(DownloadRequestModelPatcher.patch(original,safe,digest,ModelPolicy.DISABLED)==safe,"disabled keeps protected identity");
                    for(String[] pair:pairs){
                        String missing=safe.replace(pair[0],"/*missing*/");
                        check(DownloadRequestModelPatcher.patch(original,missing,digest,policy)==missing,"missing either callsite rejects both");
                        String duplicate=safe+pair[0];
                        check(DownloadRequestModelPatcher.patch(original,duplicate,digest,policy)==duplicate,"duplicate either callsite rejects both");
                        check(count(experiment,pair[1])==1,"replacement occurs once");
                    }
                    String rebuilt=DownloadOnlyJsPatcher.applyExactGroup(safe,pairs)+"\n/*"+DownloadRequestModelPatcher.MARKER+"*/\n";
                    check(experiment.equals(rebuilt),"production output only exact two insertions plus marker");
                }else check(experiment==safe,"same model skips experiment entirely");
                for(String token:new String[]{DownloadOnlyJsPatcher.MARKER,DialCachePatcher.MARKER,"__bsDownloadOnly:!0","DOWNLOAD_ONLY","license",".sign","requestDownload"})
                    check(count(safe,token)==count(experiment,token),"protection and auth tokens unchanged: "+token);
                String observed=DecryptedJsPatcher.patch(original,experiment,digest);
                if(i==0){check(observed!=experiment,"builtin observer still applies after experiment");check(observed.contains(DecryptedJsPatcher.MARKER),"observer marker");}
                else check(observed==experiment,"hot diagnostic coverage explicitly unchanged");
                String label=name+(spoof?"-cross":"-same");
                Files.writeString(out.resolve(label+"-safe.js"),safe);
                Files.writeString(out.resolve(label+"-experiment.js"),experiment);
                Files.writeString(out.resolve(label+"-observed.js"),observed);
                if(i>0||!spoof)records.append(',');
                records.append("{\"name\":").append(json(label)).append(",\"originalSha256\":").append(json(digest))
                    .append(",\"experimentSha256\":").append(json(sha(experiment))).append(",\"observerApplied\":").append(observed!=experiment).append('}');
            }
            check(sha(Files.readString(input)).equals(digest),"original input immutable");
        }
        records.append("],\"checks\":").append(checks).append(",\"passed\":true}");
        Files.writeString(out.resolve("model-java-results.json"),records.toString());
        System.out.println("Model full vendor pipeline PASS checks="+checks);
    }
}
