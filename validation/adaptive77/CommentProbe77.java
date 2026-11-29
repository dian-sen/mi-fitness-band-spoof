package io.github.dian_sen.bandspoof;
import java.nio.file.*;import java.util.*;import java.util.regex.*;
public class CommentProbe77 {
 public static void main(String[] args)throws Exception{
  for(String arg:args){String s=Files.readString(Path.of(arg));
   int last=s.length();while(last>0&&(s.charAt(last-1)=='\n'||s.charAt(last-1)=='\r'))last--;
   int at=s.lastIndexOf('\n',last-1)+1;String p="/*PROBE_PREFIX*/",q="/*PROBE_SUFFIX*/";
   var row=new LinkedHashMap<String,Object>();row.put("path",arg);row.put("head",s.substring(0,Math.min(100,s.length())));row.put("tail",s.substring(Math.max(0,s.length()-180)));row.put("suffixAt",at);
   int common=s.indexOf(AdaptivePipeline77.COMMON),start=s.lastIndexOf('\n',common)+1,end=s.indexOf('\n',common);if(end<0)end=s.length();
   if(common>=0){Matcher m=AdaptivePipeline77.TAIL.matcher(s.substring(start,end));if(m.find())row.put("commonAnchorId",m.group(1));}
   var ones=new ArrayList<Map<String,Object>>();for(int a=0;a<s.length();){int b=s.indexOf('\n',a);if(b<0)b=s.length();if(s.startsWith("__d(function(",a)){Matcher m=AdaptivePipeline77.TAIL.matcher(s.substring(a,b));if(m.find()&&m.group(1).equals("1"))ones.add(Map.of("at",a,"chars",b-a,"sha256",AdaptivePipeline77.sha(s.substring(a,b))));}a=b+1;}row.put("canonicalModule1",ones);
   String[] sources={s,p+s,s+q,p+s.substring(0,at)+q+s.substring(at)};String[] names={"known","prefixOnly","appendSuffix","bothWithSuffixAtFinalLineStart"};
   for(int i=0;i<sources.length;i++)row.put(names[i],AdaptivePipeline77.caps(AdaptiveCapabilityProfile.inspect(sources[i],AdaptivePipeline77.sha(sources[i]))).stream().map(Enum::name).toList());
   System.out.println(AdaptivePipeline77.json(row));
  }
 }
}
