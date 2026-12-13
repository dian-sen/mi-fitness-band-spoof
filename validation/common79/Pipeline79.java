package io.github.dian_sen.bandspoof;
import android.content.Context;
import android.content.res.AssetManager;
import com.facebook.react.bridge.Promise;
import com.rnfs.RNFSManager;
import java.lang.reflect.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** Real production pipeline/receiver. Platform I/O and hook dispatch alone are faked. */
public final class Pipeline79 {
 static int assertions; static final List<Map<String,Object>> records=new ArrayList<>();
 static final List<String> logs=new ArrayList<>(); static HookCallback callback; static Method hooked;
 static final ModelPolicy CROSS=new ModelPolicy(true,"source.model","target.model"),SAME=new ModelPolicy(true,"source.model","source.model");
 static void check(boolean value,String why){assertions++;if(!value)throw new AssertionError(why);}
 static String sha(String s)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));}
 static String json(Object v){if(v==null)return "null";if(v instanceof String s)return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r").replace("\t","\\t")+"\"";if(v instanceof Map<?,?> m){var a=new ArrayList<String>();for(var e:m.entrySet())a.add(json(e.getKey().toString())+":"+json(e.getValue()));return "{"+String.join(",",a)+"}";}if(v instanceof Iterable<?> list){var a=new ArrayList<String>();for(var x:list)a.add(json(x));return "["+String.join(",",a)+"]";}return v.toString();}
 static void install(){
  check(!BusinessDiagnostics.ready(),"initial diagnostic receiver unavailable");
  check(!BusinessDiagnostics.install(null,null),"invalid receiver installation remains optional");
  check(BusinessDiagnostics.install(Pipeline79.class.getClassLoader(),(method,cb)->{hooked=method;callback=cb;return ()->{};}),"actual BusinessDiagnostics installs exact RNFS exists method");
  check(hooked.getDeclaringClass()==RNFSManager.class&&hooked.getParameterCount()==2,"real receiver exact RNFS(String,Promise) signature");
  check(BusinessDiagnostics.install(Pipeline79.class.getClassLoader(),(m,c)->{throw new AssertionError("must not hook twice");}),"same loader installs only once");
 }
 static String pipeline(Path input,Path out,String id,ModelPolicy p)throws Exception{
  var patcher=new BundleFilePatcher(new Context(out.resolve("cache/"+id)),true);String original=Files.readString(input);
  var f=patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",p);
  var row=new LinkedHashMap<String,Object>();row.put("id",id);row.put("redirected",f!=null);row.put("inputSha256",sha(original));
  if(p.enabled){check(f!=null,"known reviewed source redirects "+id);check(patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",p)==f,"cached output File identity "+id);
   Path copy=out.resolve("copies/"+id+"/index.android.bundle");Files.createDirectories(copy.getParent());Files.writeString(copy,original);check(patcher.patchFile(copy.toString(),p)==f,"file/asset identical pipeline "+id);check(Files.readString(copy).equals(original),"file input untouched "+id);
  }else check(f==null,"disabled loader remains original");
  String actual=f==null?original:Files.readString(f.toPath());Path target=out.resolve(id+".js");Files.writeString(target,actual);row.put("output",target.toString());row.put("outputSha256",sha(actual));row.put("bytes",actual.getBytes(StandardCharsets.UTF_8).length);records.add(row);
  if(f!=null)check(f.getName().equals("catalog-"+sha(actual)+".bundle"),"final full-byte digest names derived output "+id);
  check(Files.readString(input).equals(original),"vendor input untouched "+id);return actual;
 }
 static String prior(String original,ModelPolicy p)throws Exception{String protectedText=JsBundlePatcher.patch(original,sha(original),p);if(protectedText==null&&!p.spoofModel)protectedText=original;check(protectedText!=null,"existing protected COMMON stage present");return DecryptedJsPatcher.patch(original,protectedText,sha(original));}
 static String optional(String original,String protectedText,ModelPolicy p)throws Exception{
  try{return (String)Class.forName("io.github.dian_sen.bandspoof.CommonRequestPatcher").getDeclaredMethod("patch",String.class,String.class,String.class,ModelPolicy.class).invoke(null,original,protectedText,sha(original),p);}catch(ClassNotFoundException absent){return protectedText;}
 }
 static void receiver(Path markers,Path out)throws Throwable{
  install();logs.clear();RNFSManager nativeOwner=new RNFSManager();int[] resolves={0};Promise promise=value->{check(value==Boolean.FALSE,"RNFS original exists false preserved");resolves[0]++;};
  int commonExpected=0,bizExpected=0;for(String text:Files.readAllLines(markers)){
   int before=logs.size();Object[] args={text,promise};HookCall call=new HookCall(hooked,nativeOwner,args);Object sentinel=new Object();Throwable failure=new IllegalStateException("SECRET_NATIVE_ERROR");call.originalCompleted(sentinel,failure);
   callback.beforeHookedMethod(call);check(call.args==args&&args[0]==text&&args[1]==promise,"receiver preserves exact original arguments");check(call.getResult()==sentinel&&call.getThrowable()==failure&&!call.returnsEarly(),"receiver preserves original result/error references and never short circuits");nativeOwner.exists((String)args[0],(Promise)args[1]);
   if(text.startsWith("/__mi_fitness_common79__/")){commonExpected++;check(logs.size()==before+1,"actual JSON COMMON79 marker accepted by actual receiver");}
   else if(text.startsWith("/__mi_fitness_biz69__/")){bizExpected++;check(logs.size()==before+1,"legacy JSON BIZ69 marker remains accepted");}
  }
  check(commonExpected>0&&bizExpected>0,"both real JS marker prefixes reach native receiver");
  String valid="/__mi_fitness_common79__/"+"{\"route\":\"PAID_DOWNLOAD\",\"method\":\"POST\",\"slot\":\"DATA\",\"localId\":1,\"modelClass\":\"SOURCE\",\"trial\":\"FALSE\",\"stage\":\"RETURN\",\"code\":-8,\"hasResult\":false,\"hasDownloadInfo\":false}";
  int before=logs.size();for(String bad:List.of("SECRET_RAW_MODEL_DID_LICENSE_SIGN",valid.replace("SOURCE","SECRET_MODEL"),valid.replace("false}","false,\"did\":\"SECRET_DID\"}"),valid+"\n",valid.replace(":-8,",":2147483648,"))){HookCall call=new HookCall(hooked,nativeOwner,new Object[]{bad,promise});callback.beforeHookedMethod(call);}check(logs.size()==before,"native receiver rejects secret raw values, injected fields, malformed JSON and int overflow");
  check(logs.stream().noneMatch(x->x.contains("SECRET")||x.contains("source.model")||x.contains("target.model")||x.contains("ORIGINAL_")||x.contains("https://")),"native logs contain only whitelisted metadata");
  check(nativeOwner.calls==commonExpected+bizExpected&&resolves[0]==nativeOwner.calls,"original RNFS invoked once and original promise resolves unchanged");
  var result=new LinkedHashMap<String,Object>();result.put("passed",true);result.put("assertions",assertions);result.put("commonMarkersAccepted",commonExpected);result.put("bizMarkersAccepted",bizExpected);result.put("nativeCalls",nativeOwner.calls);result.put("logs",logs);Files.writeString(out.resolve("receiver-results.json"),json(result));System.out.println("RECEIVER79 PASS assertions="+assertions);
 }
 public static void main(String[] args)throws Throwable{
  Path out=Path.of(args[0]).toAbsolutePath();Files.createDirectories(out);ModuleLog.attach(logs::add);
  if(args[1].equals("receiver")){receiver(Path.of(args[2]),out);return;}
  String mode=args[1];Path input=Path.of(args[2]);String original=Files.readString(input);String originalHash=sha(original);
  if(!mode.equals("unavailable"))install();
  if(mode.equals("unavailable")){String text=pipeline(input,out,"cross",CROSS);check(text.equals(JsBundlePatcher.patch(original,sha(original),CROSS)),"unavailable optional observers retain entire protected catalog output");}
  else {
   for(boolean same:new boolean[]{false,true}){ModelPolicy p=same?SAME:CROSS;String text=pipeline(input,out,same?"same":"cross",p);check(text.equals(optional(original,prior(original,p),p)),"actual full production pipe equals original protected stages plus optional observer");}
   pipeline(input,out,"disabled",ModelPolicy.DISABLED);
   String[] prefixes={"/* strict79 */\n\"use strict\";\n","\ufeff/* strict79 */\n\"tag\";/*between*/\n'use strict';\n"};
   for(int i=0;i<prefixes.length;i++){Path f=out.resolve("strict-input"+i+"/index.android.bundle");Files.createDirectories(f.getParent());Files.writeString(f,prefixes[i]+original);String text=pipeline(f,out,"strict"+i,CROSS);String boundary=original.substring(0,100);int at=text.indexOf(boundary);check(at>=0,"strict bootstrap boundary exists");Files.writeString(out.resolve("strict-probe"+i+".js"),text.substring(0,at)+"\n;(function(){return this===undefined;})()\n");}
   try{Class<?> candidate=Class.forName("io.github.dian_sen.bandspoof.Boundary79");candidate.getDeclaredMethod("run",String.class,String.class,Path.class).invoke(null,original,prior(original,CROSS),out);}catch(ClassNotFoundException baseline){}
  }
  check(sha(Files.readString(input)).equals(originalHash),"entire fixture hash unchanged");var result=new LinkedHashMap<String,Object>();result.put("passed",true);result.put("assertions",assertions);result.put("mode",mode);result.put("records",records);Files.writeString(out.resolve("java-results.json"),json(result));System.out.println("PIPE79 PASS mode="+mode+" assertions="+assertions+" records="+records.size());
 }
}
