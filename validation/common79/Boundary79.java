package io.github.dian_sen.bandspoof;
import android.content.Context;
import android.content.res.AssetManager;
import java.nio.file.*;
import java.util.*;

/** Candidate-only optional rejection and strict receiver bounds. */
final class Boundary79 {
 static int checks; static final List<String> covered=new ArrayList<>();
 static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);covered.add(why);}
 static String scope(String text,String anchor){int at=text.indexOf(anchor),a=text.lastIndexOf('\n',at)+1,b=text.indexOf('\n',at);if(at<0)throw new AssertionError("missing real fixture scope");return text.substring(a,b<0?text.length():b);}
 static void reject(String original,String prior,String digest,ModelPolicy p,String why){check(CommonRequestPatcher.patch(original,prior,digest,p)==prior,why+" retains exact protected String reference");}
 static void run(String original,String prior,Path out)throws Exception{
  String digest=Pipeline79.sha(original);ModelPolicy cross=Pipeline79.CROSS;
  check(CommonRequestPatcher.patch(original,prior,digest,cross)!=prior,"reviewed complete real COMMON receives optional logger");
  String patched=CommonRequestPatcher.patch(original,prior,digest,cross);reject(original,patched,digest,cross,"already instrumented");reject(original,prior,digest,ModelPolicy.DISABLED,"disabled");reject(original,prior,digest,null,"null policy");reject(null,prior,digest,cross,"null source");reject(original,null,digest,cross,"null protected output");reject(original,prior,"0".repeat(64),cross,"forged source digest");reject("unknown source",prior,Pipeline79.sha("unknown source"),cross,"unknown source");
  reject(original,prior+CommonRequestPatcher.MARKER,digest,cross,"existing optional marker");reject(original," ".repeat(8*1024*1024+1),digest,cross,"oversized protected buffer");
  for(String anchor:new String[]{JsBundlePatcher.ANCHOR_362,"e.encryptParameters=function(t,n,s,c,o){","e.getBindDeviceInfo=function(){"}){
   String registration=scope(original,anchor);String drift=original.replace(registration,registration.replaceFirst("function","function "));
   reject(drift,prior,Pipeline79.sha(drift),cross,"scope drift "+anchor);String duplicate=original+"\n"+registration+"\n";reject(duplicate,prior,Pipeline79.sha(duplicate),cross,"duplicate real registration "+anchor);
  }
  for(String[] pair:CommonRequestPatcher.replacementsForTests(cross)){reject(original,prior.replace(pair[0],"/* optional anchor removed */"),digest,cross,"protected optional anchor removed");reject(original,prior+pair[0],digest,cross,"protected optional anchor duplicate");}
  String strictSource="/* wrapper79 */\n\"use strict\";\n"+original;String strictPrior=Pipeline79.prior(strictSource,cross);String admitted=CommonRequestPatcher.patch(strictSource,strictPrior,Pipeline79.sha(strictSource),cross);check(admitted!=strictPrior,"unknown full hash with reviewed scopes remains admitted");
  check(CommonRequestPatcher.patch(original,Pipeline79.prior(original,Pipeline79.SAME),digest,Pipeline79.SAME).contains(CommonRequestPatcher.MARKER),"same model observes without model rewrite");
  String encryptScope=scope(original,"e.encryptParameters=function(t,n,s,c,o){");String drift=original.replace(encryptScope,encryptScope.replace("e.encryptParameters=function(t,n,s,c,o){","e.encryptParameters=function(t,n,s,c,o){/*79 drift*/"));Path driftInput=out.resolve("optional-drift/index.android.bundle");Files.createDirectories(driftInput.getParent());Files.writeString(driftInput,drift);String protectedOnly=JsBundlePatcher.patch(drift,Pipeline79.sha(drift),cross);check(protectedOnly!=null,"optional encrypt scope drift retains known catalog capability");var pipe=new BundleFilePatcher(new Context(out.resolve("cache/optional-drift")),true);var derived=pipe.patchAsset(new AssetManager(driftInput),"assets://index.android.bundle",cross);check(derived!=null&&Files.readString(derived.toPath()).equals(protectedOnly),"real file pipe optional drift retains every protected output byte");
  String marker=CommonRequestTrace.PREFIX+"{\"route\":\"PAID_DOWNLOAD\",\"method\":\"POST\",\"slot\":\"DATA\",\"localId\":1,\"modelClass\":\"SOURCE\",\"trial\":\"FALSE\",\"stage\":\"RETURN\",\"code\":-8,\"hasResult\":true,\"hasDownloadInfo\":false}";
  var lines=new ArrayList<String>();var trace=new CommonRequestTrace(lines::add);trace.observe(marker);check(lines.size()==1&&lines.get(0).contains("code=-8 hasResult=true"),"-8 and result false presence are exact metadata classifications");
  for(String bad:List.of(marker.replace("SOURCE","SECRET_MODEL"),marker.replace("true,","true,\"did\":\"SECRET_DID\","),marker.replace(":-8,",":2147483648,"),marker.replace(":1,",":33,"),marker+"\n"))trace.observe(bad);check(lines.size()==1,"strict whitelist rejects raw secrets, extra keys, bounds and injection");
  int[] thrown={0};var throwing=new CommonRequestTrace(line->{thrown[0]++;throw new AssertionError("SECRET_SINK");});for(int i=0;i<200;i++)throwing.observe(marker);check(thrown[0]==64,"throwing native sink consumes exact 64-record budget");for(int i=0;i<200;i++)trace.observe(marker);check(lines.size()==64,"native receiver finite 64-record budget");
  Files.writeString(out.resolve("logger.js"),CommonRequestPatcher.loggerForTests());Files.writeString(out.resolve("boundary-results.json"),Pipeline79.json(Map.of("passed",true,"assertions",checks,"covered",covered)));System.out.println("BOUNDARY79 PASS assertions="+checks);
 }
}
