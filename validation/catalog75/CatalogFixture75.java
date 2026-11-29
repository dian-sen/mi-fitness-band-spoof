package io.github.mifitness.bandspoof;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import android.content.Context;
import android.content.res.AssetManager;

/** Standalone JVM fixture: compiles real production classes; stubs only Android/diagnostic I/O. */
public final class CatalogFixture75 {
 static int checks; static final int LIMIT=8*1024*1024;
 static final String[] DIGEST={"c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153","3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96","5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622"};
 static final String INJECT="s=r(d[5]),p=t(r(d[6]));function l(t,n)";
 static final String LEGACY="var D=function(t){return\"dial_market_operation_stats_\"+t},F=function(t){return\"dial_market_watchface_response_sets_\"+t},I=";
 static void check(boolean x,String why){checks++;if(!x)throw new AssertionError(why);}
 static String sha(String s)throws Exception{return sha(s.getBytes(StandardCharsets.UTF_8));}
 static String sha(byte[] bytes)throws Exception{var b=new StringBuilder();for(byte x:MessageDigest.getInstance("SHA-256").digest(bytes))b.append(String.format("%02x",x&255));return b.toString();}
 static String json(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r")+"\"";}
 static int count(String s,String x){return(s.length()-s.replace(x,"").length())/x.length();}
 static String module(String s){int p=s.indexOf(INJECT),a=s.lastIndexOf('\n',p)+1,b=s.indexOf('\n',p);check(p>=0,"actual API anchor");return s.substring(a,b<0?s.length():b);}
 static String legacy(String original,String digest,ModelPolicy p){
  String a=DownloadOnlyJsPatcher.patch(original,p);check(a!=null,"download protection applies");
  if(p.spoofModel){a=DialCachePatcher.patch(a,p);check(a!=null,"market cache applies");a=DownloadRequestModelPatcher.patch(original,a,digest,p);check(a.contains(DownloadRequestModelPatcher.MARKER),"request model pipeline present");}
  String preBiz=a;a=DecryptedJsPatcher.patch(original,a,digest);check(a!=null,"actual optional BIZ stage retains protected input");
  if(a==preBiz){String[] anchors=DecryptedJsPatcher.requiredAnchorsForDigest(digest);System.out.println("BIZ75 existing-stage digest="+digest+" supports="+DecryptedJsPatcher.supportsDigest(digest)+" applied=false");if(anchors!=null)for(int k=0;k<anchors.length;k++)if(count(original,anchors[k])!=1||count(preBiz,anchors[k])!=1)System.out.println("BIZ75 anchor="+k+" original="+count(original,anchors[k])+" protected="+count(preBiz,anchors[k]));}
  a=RequestCallsitePatcher.patch(original,a,digest,p);check(a.contains(RequestCallsitePatcher.MARKER),"actual request74 pipeline present");return a;
 }
 static void rejects(String o,String s,String d,ModelPolicy p,String why){check(DialCatalogPatcher.patch(o,s,d,p,true)==s,why+" preserves exact String object");}
 static String readPatched(BundleFilePatcher b,Path source,ModelPolicy p)throws Exception{var f=b.patchAsset(new AssetManager(source),"assets://index.android.bundle",p);check(f!=null,"real BundleFilePatcher emits derived bytes");check(f.getName().equals("catalog-"+sha(Files.readAllBytes(f.toPath()))+".bundle"),"cache filename is final output digest");check(b.patchAsset(new AssetManager(source),"assets://index.android.bundle",p)==f,"derived file cache exact File identity");return Files.readString(f.toPath());}
 public static void main(String[] args)throws Exception{
  Path out=Path.of(args[0]);Files.createDirectories(out);ModelPolicy p=new ModelPolicy(true,"source.model","target.model"),same=new ModelPolicy(true,"source.model","source.model");
  Files.writeString(out.resolve("helper.js"),DialCatalogPatcher.helperForTests(p));Files.writeString(out.resolve("common-expression.js"),JsBundlePatcher.expression(p));
  StringBuilder metrics=new StringBuilder("{\"fixtures\":[");
  for(int i=0;i<3;i++){
   String name=new String[]{"builtin","hot","builtin361"}[i],d=DIGEST[i];Path input=Path.of(args[i+1]);String original=Files.readString(input);check(sha(original).equals(d),"full vendor DIAL SHA "+name);
   check(DialCatalogPatcher.supportsDigest(d),"known digest admitted");String api=module(original);int end=api.lastIndexOf("},\"di-");check(sha(api.substring(0,end+1)).equals("d6caa2ff433829e4a849b42c8c36cb464603f11a19781c1758d456f7d0c56755"),"independent full API body SHA");
   String before=legacy(original,d,p),after=DialCatalogPatcher.patch(original,before,d,p,true);check(after!=before&&after.contains(DialCatalogPatcher.MARKER),"catalog applies after entire production pipeline");
   check(DialCatalogPatcher.patch(original,after,d,p,true)==after,"catalog second application identity");
   check(DialCatalogPatcher.patch(original,before,d,p,false)==before,"for361 false byte and object identity");rejects(original,before,d,same,"same model");rejects(original,before,d,ModelPolicy.DISABLED,"disabled");rejects(original,before,d,null,"null policy");rejects(null,before,d,p,"null original");check(DialCatalogPatcher.patch(original,null,d,p,true)==null,"null protected remains null");
   rejects(original+" ",before,d,p,"changed original hash");rejects(original,before,"unknown",p,"unknown full SHA");rejects(original,before,null,p,"null digest");rejects(original+"/*"+DialCatalogPatcher.MARKER+"*/",before,d,p,"original marker");
   rejects(original,before.replace(DownloadOnlyJsPatcher.MARKER,"MISSING"),d,p,"mandatory protection marker");rejects(original,before.replace(DialCachePatcher.MARKER,"MISSING"),d,p,"mandatory cache marker");rejects(original,before+DialCatalogPatcher.MARKER,d,p,"existing catalog marker");
   rejects(original,before.replace(api,""),d,p,"missing full API module");rejects(original,before+api,d,p,"duplicate full API module");
   String route="p.default.get(\"/ops/v1/mall/watchface/detail\",t,{hostType:s.HostType.watch})";rejects(original,before.replace(route,route+"/*drift*/"),d,p,"single callsite drift");
   rejects(original,before.replace(LEGACY,"var changedLegacy="),d,p,"legacy cache anchor missing");rejects(original,before+LEGACY,d,p,"legacy cache anchor duplicated");rejects(original,before.replaceFirst("__mfc_source\\.model__target\\.model","__mfc_other"),d,p,"one of five prior namespaces missing");rejects(original,before+"__mfc_source.model__target.model",d,p,"extra prior namespace");
   rejects(original," ".repeat(LIMIT+1),d,p,"protected 8MiB limit");rejects(" ".repeat(LIMIT+1),before,d,p,"original 8MiB limit");
   String sameOld=legacy(original,d,same);check(DialCatalogPatcher.patch(original,sameOld,d,same,true)==sameOld,"same-model full existing output object identity");
   Files.writeString(out.resolve(name+"-before.js"),before);Files.writeString(out.resolve(name+"-after.js"),after);Files.writeString(out.resolve(name+"-same.js"),sameOld);
   var defaultFile=new BundleFilePatcher(new Context(out.resolve("cache/"+name+"-default")));var falseFile=new BundleFilePatcher(new Context(out.resolve("cache/"+name+"-false")),false);var enabledFile=new BundleFilePatcher(new Context(out.resolve("cache/"+name+"-361")),true);
   check(readPatched(defaultFile,input,p).equals(before),"default Context constructor is exact old complete pipeline");check(readPatched(falseFile,input,p).equals(before),"explicit false is exact old complete pipeline");check(readPatched(enabledFile,input,p).equals(after),"explicit true is exact expected full pipeline");
   check(readPatched(enabledFile,input,same).equals(sameOld),"BundleFilePatcher same-model bytes unchanged");check(enabledFile.patchAsset(new AssetManager(input),"assets://index.android.bundle",ModelPolicy.DISABLED)==null,"disabled loader not redirected");check(sha(Files.readString(input)).equals(d),"original vendor bytes never written");
   String alt=DialCatalogPatcher.patch(original,legacy(original,d,new ModelPolicy(true,"source.model","other.model")),d,new ModelPolicy(true,"source.model","other.model"),true);check(count(alt,"__mfc_source.model__other.model__cat75")==7,"all seven alternate-pair namespaces distinct");
   if(i>0)metrics.append(',');metrics.append("{\"name\":").append(json(name)).append(",\"inputSha256\":").append(json(d)).append(",\"beforeSha256\":").append(json(sha(before))).append(",\"afterSha256\":").append(json(sha(after))).append(",\"beforeBytes\":").append(before.getBytes(StandardCharsets.UTF_8).length).append(",\"afterBytes\":").append(after.getBytes(StandardCharsets.UTF_8).length).append('}');
  }
  Path inputCommon=Path.of(args[4]);String common=Files.readString(inputCommon),cd=sha(common);check(cd.equals("e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6"),"full builtin361 COMMON SHA");String cp=JsBundlePatcher.patch(common,p);check(cp!=null,"actual COMMON pre-encryption patch applies");check(JsBundlePatcher.patch(cp,p)==null,"COMMON own marker refuses duplicate insertion");cp=DecryptedJsPatcher.patch(common,cp,cd);check(cp.contains(DecryptedJsPatcher.MARKER),"COMMON BIZ retained");rejects(common,cp,cd,p,"COMMON never accepted as DIAL");
  var cb=new BundleFilePatcher(new Context(out.resolve("cache/common")),true);check(readPatched(cb,inputCommon,p).equals(cp),"361 COMMON full legacy output retained");Files.deleteIfExists(out.resolve("common-before.js"));Files.writeString(out.resolve("common-after.js"),cp);
  trace();metrics.append("],\"javaChecks\":").append(checks).append(",\"passed\":true}");Files.writeString(out.resolve("java-results.json"),metrics.toString());System.out.println("catalog75 Java PASS checks="+checks);
 }
 static void trace(){
  var logs=new ArrayList<String>();var trace=new CatalogReadTrace(logs::add);String prefix=CatalogReadTrace.PREFIX;
  for(int r=0;r<20;r++)trace.observe(prefix+"{\"route\":"+r+",\"before\":\"SOURCE\",\"after\":\"TARGET\",\"changed\":true}");check(logs.size()==20,"trace accepts all exact routes");
  for(String cls:new String[]{"SOURCE","TARGET","OTHER","ABSENT","OPAQUE"})trace.observe(prefix+"{\"route\":0,\"before\":\""+cls+"\",\"after\":\""+cls+"\",\"changed\":false}");check(logs.size()==25,"trace unchanged classes admitted");
  for(Object invalid:new Object[]{null,7,prefix+"{\"route\":20,\"before\":\"SOURCE\",\"after\":\"TARGET\",\"changed\":true}",prefix+"{\"route\":0,\"before\":\"OTHER\",\"after\":\"TARGET\",\"changed\":true}",prefix+"{\"route\":0,\"before\":\"SOURCE\",\"after\":\"TARGET\",\"changed\":false}",prefix+"{\"route\":0,\"before\":\"SOURCE\",\"after\":\"TARGET\",\"changed\":true,\"did\":\"SECRET\"}",prefix+" ","x".repeat(257)})trace.observe(invalid);check(logs.size()==25,"trace rejects malformed and nonmetadata values");
  String valid=prefix+"{\"route\":0,\"before\":\"SOURCE\",\"after\":\"TARGET\",\"changed\":true}";for(int i=0;i<200;i++)trace.observe(valid);check(logs.size()==128,"trace receiver 128-record bound");check(logs.stream().noneMatch(s->s.contains("SECRET")||s.contains("source.model")),"trace sink metadata only");new CatalogReadTrace(s->{throw new AssertionError("sink failure");}).observe(valid);check(true,"throwing trace sink isolated");
 }
}
final class BusinessDiagnostics { static boolean ready(){return true;} }
final class CatalogHook { static void log(String ignored){} }
final class ModuleLog { static void log(String ignored){} }
final class AssetFactoryTrace { static final AssetFactoryTrace INSTANCE=new AssetFactoryTrace();void skipped(String ignored){} }
final class DiagnosticTrace { static final DiagnosticTrace INSTANCE=new DiagnosticTrace();void bundleSkipped(String ignored){} }
