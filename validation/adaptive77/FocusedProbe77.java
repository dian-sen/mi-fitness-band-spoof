package io.github.dian_sen.bandspoof;
import java.nio.file.*;import java.nio.charset.StandardCharsets;import java.util.*;
import static io.github.dian_sen.bandspoof.AdaptiveCapabilityProfile.Capability.*;
public class FocusedProbe77 {
 public static void main(String[] args)throws Exception {
  AdaptivePipeline77.out=Path.of(args[0]);Files.createDirectories(AdaptivePipeline77.out);
  for(int n=1;n<args.length;n++) {
   int i=n==1?1:3;Path p=Path.of(args[n]);byte[] b=Files.readAllBytes(p);
   var expected=i==1?EnumSet.of(DOWNLOAD_ONLY,CACHE_ISOLATION,REQUEST_MODEL,REQUEST_OBSERVER,DECRYPTED_OBSERVER,DIAL_CATALOG):EnumSet.of(COMMON_CATALOG,DECRYPTED_OBSERVER);
   var f=new AdaptivePipeline77.Fixture(i,AdaptivePipeline77.NAMES[i],p,b,new String(b,StandardCharsets.UTF_8),expected,i==1);
   AdaptivePipeline77.wrappers(f);AdaptivePipeline77.numericModuleIds(f);
   if(i==1)for(var role:List.of(new AdaptivePipeline77.Role("optional-dial-catalog",AdaptivePipeline77.API,DIAL_CATALOG,"OPTIONAL"),new AdaptivePipeline77.Role("optional-decrypted-file",AdaptivePipeline77.FILE,DECRYPTED_OBSERVER,"OPTIONAL"))) {
    String id="focused-"+role.name()+"-registration-id";
    AdaptivePipeline77.scenario(id,()->{
     var mutant=AdaptivePipeline77.mutate(f.source(),role,"registration_id");
     var profile=AdaptivePipeline77.inspect(mutant.source());
     AdaptivePipeline77.check(!profile.has(role.rejected()),"optional changed id rejects only its scoped capability");
     AdaptivePipeline77.check(profile.has(DOWNLOAD_ONLY)&&profile.has(CACHE_ISOLATION),"actual mandatory capabilities survive legal unused optional id");
     String actual=AdaptivePipeline77.pipeline(mutant.source(),AdaptivePipeline77.CROSS,true,id);
     AdaptivePipeline77.check(actual!=null && actual.contains(DownloadOnlyJsPatcher.MARKER)&&actual.contains(DialCachePatcher.MARKER),"real pipeline retains mandatory protections");
     AdaptivePipeline77.originals(f);
    });
   }
  }
  var report=new LinkedHashMap<String,Object>();report.put("passed",AdaptivePipeline77.failures==0);report.put("scenarios",AdaptivePipeline77.ROWS.size());report.put("assertions",AdaptivePipeline77.checks);report.put("failures",AdaptivePipeline77.failures);report.put("records",AdaptivePipeline77.ROWS);report.put("nodeChecks",AdaptivePipeline77.NODE);
  Path reportPath=AdaptivePipeline77.out.resolve("focused-results.json");Files.writeString(reportPath,AdaptivePipeline77.json(report));
  System.out.println("FOCUSED77 "+AdaptivePipeline77.json(Map.of("scenarios",AdaptivePipeline77.ROWS.size(),"assertions",AdaptivePipeline77.checks,"failures",AdaptivePipeline77.failures,"report",reportPath.toString())));
  if(AdaptivePipeline77.failures!=0)System.exit(1);
 }
}
