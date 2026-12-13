package io.github.dian_sen.bandspoof;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.*;

/** Genuine production code; only existing catalog75 platform and diagnostic edges are fake. */
public final class Compat362 {
    static int checks, rejected, adaptive, fullByteChecks;
    static final List<Map<String,Object>> rows=new ArrayList<>(), probes=new ArrayList<>();
    static final Map<String,byte[]> matrix=new LinkedHashMap<>();
    static Path out;
    static boolean candidate;
    static final String PLAN="common362-axios1243-v1";
    static final String AXIOS="S=null!==(n=T.data)&&void 0!==n?n:T.params,D=";
    static final String BIND="e.getBindDeviceInfo=function(){";
    static final String ENCRYPT="e.encryptParameters=function(t,n,s,c,o){";
    static final String LEGACY_COMMON="e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6";
    static final ModelPolicy CROSS=new ModelPolicy(true,"source.model","target.model"), SAME=new ModelPolicy(true,"source.model","source.model");
    static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
    static byte[] bytes(String text){return text.getBytes(StandardCharsets.UTF_8);}
    static String sha(byte[] data)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));}
    static String sha(String text)throws Exception{return sha(bytes(text));}
    static Map<String,Object> profile(String source)throws Exception {
        var p=AdaptiveCapabilityProfile.inspect(source,sha(source));var caps=new LinkedHashMap<String,Object>();
        for(var c:AdaptiveCapabilityProfile.Capability.values())if(p.has(c))caps.put(c.name(),p.plan(c));return caps;
    }
    static String source(Path path)throws Exception{return Files.readString(path,StandardCharsets.UTF_8);}
    static void identical(byte[] a,byte[] b,String why){fullByteChecks++;check(Arrays.equals(a,b),why);}
    static byte[] pipeline(Path input,boolean same,boolean catalog,String id,String category,boolean thorough)throws Exception {
        byte[] original=Files.readAllBytes(input);String text=new String(original,StandardCharsets.UTF_8);
        var policy=same?SAME:CROSS;var patcher=new BundleFilePatcher(new Context(out.resolve("cache/"+id)),catalog);
        File actual=patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",policy);
        if(thorough){
            Path copy=out.resolve("copies/"+id+"/index.android.bundle");Files.createDirectories(copy.getParent());Files.write(copy,original);
            check(patcher.patchFile(copy.toString(),policy)==actual,"file/asset exact cached File/null identity "+id);
            identical(original,Files.readAllBytes(copy),"file-loader input bytes intact "+id);
        }
        check(patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",ModelPolicy.DISABLED)==null,"disabled never redirects "+id);
        check(patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",null)==null,"null policy never redirects "+id);
        identical(original,Files.readAllBytes(input),"caller-owned fixture bytes intact "+id);
        var row=new LinkedHashMap<String,Object>();row.put("id",id);row.put("category",category);row.put("same",same);row.put("catalog",catalog);
        row.put("input",input.toString());row.put("inputBytes",original.length);row.put("inputSha256",sha(original));row.put("redirected",actual!=null);
        row.put("profile",profile(text));
        byte[] selected=actual==null?original:Files.readAllBytes(actual.toPath());
        if(actual!=null)check(actual.getName().equals("catalog-"+sha(selected)+".bundle"),"cache name hashes every output byte "+id);
        Path saved=out.resolve("outputs/"+id+".js");Files.createDirectories(saved.getParent());Files.write(saved,selected);
        row.put("output",saved.toString());row.put("outputBytes",selected.length);row.put("outputSha256",sha(selected));rows.add(row);
        return actual==null?null:selected;
    }
    static byte[] pipeline(String text,boolean same,boolean catalog,String id,String category)throws Exception{
        Path input=out.resolve("inputs/"+id+"/index.android.bundle");Files.createDirectories(input.getParent());Files.write(input,bytes(text));
        return pipeline(input,same,catalog,id,category,false);
    }
    // Independent reference: translate the frozen legacy expression and observer edits using the
    // audited old/new local-variable mapping; compare the entire resulting UTF-8 buffer.
    static String remap(String text){
        Map<String,String> map=Map.of("_","T","F","I","$","te","v","h","h","v","w","y","y","w","k","j");
        Matcher m=Pattern.compile("(?<![A-Za-z0-9_$])(?:_|F|\\$|v|h|w|y|k)(?![A-Za-z0-9_$])").matcher(text);StringBuffer b=new StringBuffer();
        while(m.find())m.appendReplacement(b,Matcher.quoteReplacement(map.get(m.group())));m.appendTail(b);return b.toString();
    }
    static String catalogReference(String original){
        String expr=JsBundlePatcher.expression(CROSS).replaceAll("\\bC\\b","S").replace("_.","T.");
        check(count(original,AXIOS)==1,"reference exact Axios anchor is unique");
        return original.replace(AXIOS,AXIOS.substring(0,AXIOS.length()-2)+"S="+expr+",D=");
    }
    static int count(String text,String token){int n=0;for(int p=0;(p=text.indexOf(token,p))>=0;p+=token.length())n++;return n;}
    static String commonReference(String original,boolean same){
        String result=same?original:catalogReference(original);
        String[][] frozen=DecryptedJsPatcher.replacementsForDigest(LEGACY_COMMON);
        check(frozen.length==5,"frozen common observer has five independent edits");
        for(String[] pair:frozen){String old=remap(pair[0]),replacement=remap(pair[1]);check(count(result,old)==1,"remapped exact observer anchor unique");result=result.replace(old,replacement);}
        return DecryptedJsPatcher.addLoggerKeepingDirectives(result)+"\n/*"+DecryptedJsPatcher.MARKER+"*/\n";
    }
    static String scope(String text,String anchor){int p=text.indexOf(anchor);check(p>=0&&text.indexOf(anchor,p+1)<0,"scope anchor unique");int a=text.lastIndexOf('\n',p)+1,b=text.indexOf('\n',p);return text.substring(a,b<0?text.length():b);}
    static void semanticProbe(String id,String output,String original)throws Exception{
        String boundary=original.substring(0,100);int at=output.indexOf(boundary);check(at>=0&&output.indexOf(boundary,at+1)<0,"unique actual bootstrap boundary");
        Path p=out.resolve("probes/"+id+".js");Files.createDirectories(p.getParent());Files.writeString(p,output.substring(0,at)+"\n;(function(){return this===undefined;})()\n");
        probes.add(Map.of("id",id,"path",p.toString(),"expected",true));
    }
    static void newScenarios(String common,String dial)throws Exception {
        var p=profile(common);check(p.equals(Map.of("COMMON_CATALOG",PLAN,"DECRYPTED_OBSERVER",PLAN)),"new COMMON capabilities select structural plan only");
        check(!DecryptedJsPatcher.supportsDigest(sha(common)),"new COMMON full SHA alone does not select observer plan");
        for(boolean same:new boolean[]{false,true})for(boolean cat:new boolean[]{false,true}){
            String key="fixture0-same"+same+"-catalog"+cat;byte[] known=matrix.get(key);
            identical(known,bytes(commonReference(common,same)),"all new COMMON output bytes equal independently translated frozen pipeline");
            String prefix="/*COMPAT362_HEAD_"+same+cat+"*/",suffix="/*COMPAT362_TAIL_"+same+cat+"*/";
            for(int f=0;f<2;f++){
                String original=f==0?common:dial,id="wrapped"+f+"-same"+same+"-catalog"+cat;
                int end=original.length();while(end>0&&(original.charAt(end-1)=='\n'||original.charAt(end-1)=='\r'))end--;
                int at=original.lastIndexOf('\n',end-1)+1;String changed=prefix+original.substring(0,at)+suffix+original.substring(at);
                check(!sha(changed).equals(sha(original)),"wrapper whole SHA unknown");check(profile(changed).equals(profile(original)),"unchanged complete registrations retain exact capabilities");
                byte[] actual=pipeline(changed,same,cat,id,"unknown_sha_same_scopes");check(actual!=null,"exact scopes admit unknown wrapper");
                String cleaned=new String(actual,StandardCharsets.UTF_8).replace(prefix,"").replace(suffix,"");
                identical(bytes(cleaned),matrix.get("fixture"+f+"-same"+same+"-catalog"+cat),"remove only two unique comments: all other output bytes match known");adaptive++;
            }
        }
        String[] prefixes={"/*header*/\n\"use strict\";\n","\ufeff/*header*/\n\"tag\";/*between*/\n'use strict';\n"};
        for(int f=0;f<2;f++)for(int n=0;n<prefixes.length;n++)for(boolean same:new boolean[]{false,true}){
            String original=f==0?common:dial,id="strict"+f+"-"+n+"-same"+same,input=prefixes[n]+original;
            byte[] actual=pipeline(input,same,true,id,"strict");check(actual!=null,"strict complete reviewed input admitted");
            if(f==0)identical(actual,bytes(commonReference(input,same)),"strict COMMON full-byte translated legacy reference");
            semanticProbe(id,new String(actual,StandardCharsets.UTF_8),original);adaptive++;
        }
        String[] kinds={"body_one_char","missing_scope","near_anchor","registration_id","dependency","block_comment","duplicate_scope","id_before","id_same_line"};
        for(String anchor:new String[]{AXIOS,BIND})for(String kind:kinds){
            var role=new AdaptivePipeline77.Role("mandatory",anchor,AdaptiveCapabilityProfile.Capability.COMMON_CATALOG,"COMMON");
            AdaptivePipeline77.row=new LinkedHashMap<>();String changed=AdaptivePipeline77.mutate(common,role,kind).source();
            check(profile(changed).isEmpty(),"mandatory complete registration drift rejects all COMMON capabilities "+kind);
            String id=(anchor.equals(AXIOS)?"axios-":"bind-")+kind;
            check(pipeline(changed,false,true,id,"unknown_sha_rejected")==null,"mandatory scope drift keeps original loader");rejected++;
        }
        for(String kind:new String[]{"body_one_char","missing_scope","registration_id","dependency"}){
            AdaptivePipeline77.row=new LinkedHashMap<>();String changed=AdaptivePipeline77.mutate(common,new AdaptivePipeline77.Role("optional",ENCRYPT,AdaptiveCapabilityProfile.Capability.DECRYPTED_OBSERVER,"OPTIONAL"),kind).source();
            check(profile(changed).equals(Map.of("COMMON_CATALOG",PLAN)),"optional encryption scope drift removes observer only");
            byte[] cross=pipeline(changed,false,true,"encrypt-"+kind+"-cross","optional_observer_rejected");
            check(cross!=null,"independent verified catalog survives optional observer loss");identical(cross,bytes(catalogReference(changed)),"optional observer loss preserves entire exact catalog-only output");
            check(pipeline(changed,true,true,"encrypt-"+kind+"-same","optional_observer_rejected")==null,"same-model without observer emits no no-op copy");rejected++;
        }
        for(String changed:new String[]{common+"\n/*COMPAT362_UNCLOSED",common+"\n__d(function(){",common+"\nunknownExecutable();", "var unknown=1;"}){
            check(profile(changed).isEmpty(),"unknown or malformed envelope never admits a capability");
            check(pipeline(changed,false,true,"envelope-"+rejected,"unknown_envelope_rejected")==null,"unknown envelope retains complete original bytes");rejected++;
        }
        for(String raw:new String[]{"01","9007199254740993"}){
            String changed=common+"\n__d(function(g,r,i,a,m,e,d){m.exports=0;},"+raw+",[]);\n";
            check(profile(changed).isEmpty(),"unsafe numeric alias rejects complete source");check(pipeline(changed,false,true,"numeric-"+raw,"unknown_envelope_rejected")==null,"unsafe alias never redirects");rejected++;
        }
        for(String original:new String[]{common,dial})for(String fake:new String[]{"", "0".repeat(64), "common362-axios1243-v1"}){
            check(AdaptiveCapabilityProfile.inspect(original,fake).plan(AdaptiveCapabilityProfile.Capability.COMMON_CATALOG)==null,"forged digest cannot select COMMON plan");
            var profile=AdaptiveCapabilityProfile.inspect(original,fake);for(var cap:AdaptiveCapabilityProfile.Capability.values())check(!profile.has(cap),"forged digest rejects every capability");
            check(JsBundlePatcher.patch(original,fake,CROSS)==null,"forged digest rejects COMMON patch");
            check(DecryptedJsPatcher.patch(original,original,fake)==original,"forged observer plan preserves exact protected String identity");rejected++;
        }
        // Preserve original modules outside Axios exactly, including encryption and bind-info semantics.
        for(String anchor:new String[]{ENCRYPT,BIND}){
            String original=scope(common,anchor);String actual=scope(new String(matrix.get("fixture0-samefalse-catalogtrue"),StandardCharsets.UTF_8),anchor);
            identical(bytes(original),bytes(actual),"entire non-target dependency registration stays byte-identical");
        }
    }
    public static void main(String[] args)throws Exception{
        out=Path.of(args[0]).toAbsolutePath();Files.createDirectories(out);candidate=args[1].equals("candidate");
        for(int n=2;n<args.length;n++)for(boolean same:new boolean[]{false,true})for(boolean cat:new boolean[]{false,true}){
            String id="fixture"+(n-2)+"-same"+same+"-catalog"+cat;byte[] actual=pipeline(Path.of(args[n]).toAbsolutePath(),same,cat,id,"matrix",n<4);
            if(n==2)check((actual!=null)==candidate,"COMMON362 baseline refusal / candidate precise capability applies");else check(actual!=null,"all previously supported fixtures still redirect");
            if(actual!=null)matrix.put(id,actual);
        }
        if(candidate)newScenarios(source(Path.of(args[2])),source(Path.of(args[3])));
        else {
            String dial=source(Path.of(args[3]));String[] prefixes={"/*header*/\n\"use strict\";\n","\ufeff/*header*/\n\"tag\";/*between*/\n'use strict';\n"};
            for(int n=0;n<2;n++)for(boolean same:new boolean[]{false,true})check(pipeline(prefixes[n]+dial,same,true,"strict1-"+n+"-same"+same,"strict")!=null,"baseline strict DIAL output exists");
        }
        var result=new LinkedHashMap<String,Object>();result.put("passed",true);result.put("assertions",checks);result.put("fullByteAssertions",fullByteChecks);result.put("adaptiveCases",adaptive);result.put("rejectionCases",rejected);result.put("records",rows);result.put("strictProbes",probes);
        Files.writeString(out.resolve("java-results.json"),AdaptivePipeline77.json(result),StandardCharsets.UTF_8);
        System.out.println("COMPAT362 assertions="+checks+" fullByte="+fullByteChecks+" rejectionCases="+rejected+" adaptiveCases="+adaptive+" cases="+rows.size());
    }
}
