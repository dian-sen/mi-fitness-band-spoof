package io.github.dian_sen.bandspoof;
import java.nio.file.*;
import java.util.*;

/** Fresh compilation of real model/observer stages; no Android transport or vendor source writes. */
public final class Model80 {
    static int assertions;
    static final List<String> rows=new ArrayList<>();
    static void check(boolean ok,String why){assertions++;if(!ok)throw new AssertionError(why);}
    static String sha(String s){return AdaptiveCapabilityProfile.sha256(s);}
    static String quote(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"")+"\"";}
    static boolean candidate(){try{Class.forName("io.github.dian_sen.bandspoof.CommonDownloadModelPatcher");return true;}catch(ClassNotFoundException e){return false;}}
    static boolean supports(String s,String hash)throws Exception{return (boolean)Class.forName("io.github.dian_sen.bandspoof.CommonDownloadModelPatcher").getDeclaredMethod("supportsSource",String.class,String.class).invoke(null,s,hash);}
    static String produce(String source,ModelPolicy p,boolean observed)throws Exception{
        String selected=JsBundlePatcher.patch(source,sha(source),p);
        if(selected==null)selected=source;
        if(!observed||!p.enabled)return selected;
        selected=DecryptedJsPatcher.patch(source,selected,sha(source));
        return CommonRequestPatcher.patch(source,selected,sha(source),p);
    }
    public static void main(String[] args)throws Throwable{
        Path out=Path.of(args[0]);Files.createDirectories(out);Path input=Path.of(args[1]);
        String source=Files.readString(input),hash=sha(source);boolean next=candidate();
        check(hash.equals("4335c08fb7405725eb2c5f0c00ddeaab1bea0dbe97aa2ded0031a72c856b1b53"),"complete real COMMON fixture pinned");
        check(BusinessDiagnostics.install(Model80.class.getClassLoader(),(method,cb)->()->{}),"real optional diagnostics receiver installs");
        String[][] configurations={{"source.model","target.model"},{"hmp.band.9","hmp.band.11"},{"miwear.watch.a1","vendor.device-b2"},{"model_96-x","model.40_y"}};
        for(int i=0;i<configurations.length;i++)for(boolean same:new boolean[]{false,true}){
            String id=(same?"same":"cross")+i,from=configurations[i][0],to=same?from:configurations[i][1];
            ModelPolicy p=new ModelPolicy(true,from,to);String text=produce(source,p,true);Files.writeString(out.resolve(id+".js"),text);
            if(next&&!same)check(text.contains("__MI_FITNESS_COMMON_DOWNLOAD_MODEL80_V1__"),"reviewed COMMON model selection present "+id);
            if(same)check(!text.contains("__MI_FITNESS_COMMON_DOWNLOAD_MODEL80_V1__"),"same-model no parameter selection "+id);
            rows.add("{\"id\":"+quote(id)+",\"source\":"+quote(from)+",\"target\":"+quote(to)+",\"sha256\":"+quote(sha(text))+"}");
        }
        Files.writeString(out.resolve("disabled.js"),produce(source,ModelPolicy.DISABLED,true));
        Files.writeString(out.resolve("unavailable.js"),produce(source,new ModelPolicy(true,configurations[0][0],configurations[0][1]),false));
        if(next){
            check(supports(source,hash),"all five complete reviewed registrations accepted");
            check(!supports(source,"0".repeat(64)),"forged digest rejected");
            check(!supports(null,hash),"null source rejected");
            for(int module:new int[]{1243,1244,1245,1247,2631}){
                String registration=Arrays.stream(source.split("\n")).filter(s->s.startsWith("__d(function(")&&s.contains("},"+module+",[")).findFirst().orElseThrow();
                for(String changed:new String[]{source.replace(registration,registration+" "),source.replace(registration,""),source+"\n"+registration}){
                    check(!supports(changed,sha(changed)),"changed/missing/duplicate complete module refused "+module);
                    String protectedText=JsBundlePatcher.patch(changed,sha(changed),new ModelPolicy(true,"source.model","target.model"));
                    check(protectedText==null||!protectedText.contains("__MI_FITNESS_COMMON_DOWNLOAD_MODEL80_V1__"),"refusal never expands paid selection "+module);
                }
            }
            check(JsBundlePatcher.patch(source,hash,ModelPolicy.DISABLED)==null,"disabled model stage untouched");
            check(JsBundlePatcher.patch(produce(source,new ModelPolicy(true,"source.model","target.model"),false),hash,new ModelPolicy(true,"source.model","target.model"))==null,"already patched marker cannot reapply");
        }
        check(sha(Files.readString(input)).equals(hash),"vendor fixture unchanged");
        String result="{\"passed\":true,\"assertions\":"+assertions+",\"candidate\":"+next+",\"outputs\":["+String.join(",",rows)+"]}";
        Files.writeString(out.resolve("java-results.json"),result);System.out.println(result);
    }
}
