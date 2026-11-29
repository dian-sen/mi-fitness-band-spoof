package io.github.dian_sen.bandspoof;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.File;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static io.github.dian_sen.bandspoof.AdaptiveCapabilityProfile.Capability.*;

/** Actual production pipeline plus caller-owned fixture mutations. No target implementation is mocked. */
public final class AdaptivePipeline77 {
    static final int LIMIT = 8 * 1024 * 1024;
    static final ModelPolicy CROSS = new ModelPolicy(true, "source.model", "target.model");
    static final ModelPolicy SAME = new ModelPolicy(true, "source.model", "source.model");
    static final String GLOBAL = "this.upgradeMode=D.default.canUpgrade(n)";
    static final String CACHE = "OPERATION_STATS:function(t){return\"dial_market_operation_stats_\"+t}";
    static final String TABS = "p.Storage.getValue(\"DIAL_TABS\")";
    static final String API = "s=r(d[5]),p=t(r(d[6]));function l(t,n)";
    static final String FILE = "c().awrap(o.default.stat(u));case 5:l=f.sent,s.onComplete(u,l.size)";
    static final String ENCRYPT = "e.encryptParameters=function(t,n,s,c,o){";
    static final String COMMON = "C=null!==(n=_.data)&&void 0!==n?n:_.params,S=";
    static final Pattern TAIL = Pattern.compile("\\},(\"[^\"]+\"|[0-9]+),(\\[[^\\r\\n]*\\])\\);$");
    static final String[] SHAS = {
        "cfdcc38a3bf4d5d3d228aae065d4e2fae0fd54c017cfa3f22cef00376f6ae181",
        "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
        "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622",
        "e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6",
        "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96",
        "5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa",
        "6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899"
    };
    static final String[] NAMES = {"dial359001", "dial359002", "dial361000", "common361000", "dialHot", "commonHot", "common359002"};
    static final List<Map<String,Object>> ROWS = new ArrayList<>();
    static final List<Map<String,Object>> NODE = new ArrayList<>();
    static final List<Map<String,Object>> PROBES = new ArrayList<>();
    static Map<String,Object> row;
    static Path out;
    static int checks, failures;
    interface Action { void run() throws Exception; }
    record Fixture(int index, String id, Path path, byte[] bytes, String source,
                   Set<AdaptiveCapabilityProfile.Capability> expected, boolean dial) {}
    record Scope(int start, int end, String line, String id, int idAt, int depsAt, String deps) {}
    record Role(String name, String anchor, AdaptiveCapabilityProfile.Capability rejected, String kind) {}
    record Mutant(String name, String source, boolean ambiguity) {}

    static void check(boolean pass, String why) {
        checks++;
        if (!pass) throw new AssertionError(why);
    }
    static void scenario(String id, Action action) {
        row = new LinkedHashMap<>(); row.put("id", id);
        int before = checks;
        try { action.run(); row.put("passed", true); }
        catch (Throwable error) {
            failures++; row.put("passed", false);
            row.put("error", error.getClass().getName() + ": " + error.getMessage());
            System.out.println("FAIL " + id + " " + row.get("error"));
        }
        row.put("assertions", checks-before); ROWS.add(row);
    }
    static String sha(byte[] bytes) throws Exception {
        return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    static String sha(String text) throws Exception { return sha(text.getBytes(StandardCharsets.UTF_8)); }
    static int count(String s, String token) {
        int n=0; for (int p=0; (p=s.indexOf(token,p))>=0; p+=token.length()) n++; return n;
    }
    static Set<AdaptiveCapabilityProfile.Capability> caps(AdaptiveCapabilityProfile p) {
        Set<AdaptiveCapabilityProfile.Capability> result = EnumSet.noneOf(AdaptiveCapabilityProfile.Capability.class);
        for (var capability : AdaptiveCapabilityProfile.Capability.values()) if (p.has(capability)) result.add(capability);
        return result;
    }
    static AdaptiveCapabilityProfile inspect(String source) throws Exception {
        AdaptiveCapabilityProfile p = AdaptiveCapabilityProfile.inspect(source,sha(source));
        row.put("inputSha256",sha(source)); row.put("capabilities",caps(p).stream().map(Enum::name).toList());
        Map<String,Object> plans = new LinkedHashMap<>();
        for (var c : caps(p)) plans.put(c.name(),p.plan(c));
        row.put("plans",plans); return p;
    }
    static Scope scope(String source,String anchor) {
        int p=source.indexOf(anchor);
        check(p>=0 && source.indexOf(anchor,p+1)<0,"fixture anchor must be globally unique: "+anchor);
        int start=source.lastIndexOf('\n',p)+1,end=source.indexOf('\n',p);
        if (end<0) end=source.length();
        String line=source.substring(start,end);
        check(line.startsWith("__d(function("),"actual complete registration begins at column zero");
        Matcher m=TAIL.matcher(line);
        check(m.find(),"actual registration has a module id and dependency vector");
        return new Scope(start,end,line,m.group(1),m.start(1),m.start(2),m.group(2));
    }
    static String replace(String source,int start,int end,String replacement) {
        return source.substring(0,start)+replacement+source.substring(end);
    }
    static Scope scopeById(String source,String id) {
        Scope found=null;
        for(int start=0;start<source.length();) {
            int end=source.indexOf('\n',start);if(end<0)end=source.length();
            if(source.startsWith("__d(function(",start)) {
                String line=source.substring(start,end);Matcher m=TAIL.matcher(line);
                if(m.find() && m.group(1).equals(id)) {
                    check(found==null,"canonical raw module id is globally unique: "+id);
                    found=new Scope(start,end,line,m.group(1),m.start(1),m.start(2),m.group(2));
                }
            }
            start=end+1;
        }
        check(found!=null,"actual complete registration exists for canonical raw module id: "+id);
        return found;
    }
    static String differentId(String source,String id) {
        for(long n=987654321;n<2000000000L;n++) {
            String candidate=id.startsWith("\"")?"\"di-"+n+"\"":Long.toString(n);
            if(!source.contains(candidate)) {
                check(!candidate.equals(id),"replacement module id differs from original");
                check(candidate.matches("\\\"di-[0-9]+\\\"|(?:0|[1-9][0-9]*)"),"replacement module id uses canonical audited grammar");
                row.put("originalModuleId",id);row.put("replacementModuleId",candidate);
                row.put("replacementIdAbsentFromOriginalSource",true);
                return candidate;
            }
        }
        throw new AssertionError("no globally absent canonical module id available");
    }
    static Mutant mutate(String source,Role role,String kind) {
        Scope s=scope(source,role.anchor);
        String line=s.line, changed;
        switch(kind) {
            case "body_one_char" -> {
                int p="__d(function(".length();
                char c=line.charAt(p); check(Character.isLetter(c),"factory first parameter is an identifier");
                changed=replace(line,p,p+1,Character.toUpperCase(c)==c?"z":String.valueOf(Character.toUpperCase(c)));
            }
            case "missing_scope" -> changed="";
            case "near_anchor" -> {
                int p=line.indexOf(role.anchor); int a=0;
                while(a<role.anchor.length() && !Character.isLetter(role.anchor.charAt(a))) a++;
                check(a<role.anchor.length(),"anchor contains an identifier character");
                p+=a; char c=line.charAt(p);
                changed=replace(line,p,p+1,c=='z'?"y":"z");
            }
            case "registration_id" -> changed=replace(line,s.idAt,s.idAt+s.id.length(),differentId(source,s.id));
            case "dependency" -> {
                int p=1; while(p<s.deps.length()-1 && !Character.isLetterOrDigit(s.deps.charAt(p)))p++;
                if (p==s.deps.length()-1) changed=replace(line,s.depsAt,s.depsAt+s.deps.length(),"[987654321]");
                else {
                    int at=s.depsAt+p; char c=line.charAt(at);
                    changed=replace(line,at,at+1,Character.isDigit(c)?(c=='9'?"8":"9"):(c=='z'?"y":"z"));
                }
            }
            case "block_comment" -> {
                check(!line.contains("*/"),"selected complete scope can be enclosed in one block comment");
                changed="/*\n"+line+"\n*/";
            }
            case "duplicate_scope" -> { return new Mutant(kind,source+"\n"+line+"\n",true); }
            case "id_before", "id_after", "id_same_line", "id_same_line_before" -> {
                String impostor="__d(function(g,r,i,a,m,e,d){e.__adaptive77=1;},"+s.id+",[]);";
                if(kind.equals("id_before")) changed=impostor+"\n"+line;
                else if(kind.equals("id_after")) changed=line+"\n"+impostor;
                else if(kind.equals("id_same_line_before")) changed=impostor+line;
                else changed=line+impostor;
            }
            default -> throw new IllegalArgumentException(kind);
        }
        check(!changed.equals(line),"fixture mutation changes bytes");
        return new Mutant(kind,replace(source,s.start,s.end,changed),kind.startsWith("id_") || kind.equals("duplicate_scope"));
    }
    static String pipeline(String source,ModelPolicy policy,boolean catalog,String name) throws Exception {
        Path input=out.resolve("inputs/"+name+"/index.android.bundle");
        Files.createDirectories(input.getParent()); Files.writeString(input,source,StandardCharsets.UTF_8);
        byte[] before=Files.readAllBytes(input);
        BundleFilePatcher patcher=new BundleFilePatcher(new Context(out.resolve("cache/"+name)),catalog);
        File result=patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",policy);
        check(Arrays.equals(before,Files.readAllBytes(input)),"derived pipeline never rewrites its input bytes");
        row.put("redirected",result!=null);
        if(result==null) return null;
        byte[] bytes=Files.readAllBytes(result.toPath());
        check(result.getName().equals("catalog-"+sha(bytes)+".bundle"),"derived filename identifies exact output bytes");
        check(patcher.patchFile(input.toString(),policy)==result,"file and asset paths share exact derived File cache identity");
        check(patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",ModelPolicy.DISABLED)==null,"disabled never redirects after a cached success");
        check(patcher.patchAsset(new AssetManager(input),"assets://index.android.bundle",null)==null,"null policy never redirects after a cached success");
        check(Arrays.equals(before,Files.readAllBytes(input)),"cache and disabled paths preserve original input bytes");
        Path saved=out.resolve("outputs/"+name+".js"); Files.createDirectories(saved.getParent()); Files.write(saved,bytes);
        row.put("output",saved.toString()); row.put("outputSha256",sha(bytes)); row.put("outputBytes",bytes.length);
        NODE.add(Map.of("id",name,"path",saved.toString()));
        return new String(bytes,StandardCharsets.UTF_8);
    }
    static void profileExpected(Fixture f,String source) throws Exception {
        Set<AdaptiveCapabilityProfile.Capability> actual=caps(inspect(source));
        check(actual.equals(f.expected),"capabilities expected="+f.expected+" actual="+actual);
    }
    static void originals(Fixture f) throws Exception {
        check(Arrays.equals(f.bytes,Files.readAllBytes(f.path)),"caller-owned original remains byte-for-byte unchanged");
    }
    static void wrappers(Fixture f) throws Exception {
        for(boolean same:new boolean[]{false,true}) for(boolean catalog:new boolean[]{false,true}) {
            String id=f.id+"-same"+same+"-catalog"+catalog;
            ModelPolicy p=same?SAME:CROSS;
            final String[] known=new String[1];
            scenario("known-"+id,()->{
                check(sha(f.bytes).equals(SHAS[f.index]),"caller fixture exact independently pinned full SHA");
                profileExpected(f,f.source);
                known[0]=pipeline(f.source,p,catalog,"known-"+id);
                check(known[0]!=null,"known same/cross policy retains its existing redirect behavior");
                originals(f);
            });
            scenario("unknown-comments-"+id,()->{
                check(known[0]!=null,"known output must exist for the same actual configuration");
                String prefix="/*ADAPTIVE77_PREFIX_"+id+"*/",suffix="/*ADAPTIVE77_SUFFIX_"+id+"*/";
                check(!f.source.contains(prefix) && !f.source.contains(suffix),"comment tokens do not occur in vendor input");
                check(!known[0].contains(prefix) && !known[0].contains(suffix),"comment tokens do not occur in known output");
                int last=f.source.length();
                while(last>0 && (f.source.charAt(last-1)=='\n' || f.source.charAt(last-1)=='\r'))last--;
                int suffixAt=f.source.lastIndexOf('\n',last-1)+1;
                check(suffixAt>0 && !f.source.startsWith("__d(",suffixAt),"second comment occupies existing trivia before a non-registration tail line");
                String input=prefix+f.source.substring(0,suffixAt)+suffix+f.source.substring(suffixAt);
                check(input.replace(prefix,"").replace(suffix,"").equals(f.source),"input differs by ONLY the two complete comment tokens, with every original byte retained");
                row.put("suffixSourceOffset",suffixAt);
                check(!Arrays.asList(SHAS).contains(sha(input)),"wrapped full SHA is unknown");
                profileExpected(f,input);
                String actual=pipeline(input,p,catalog,"unknown-"+id);
                check(actual!=null,"unknown SHA with complete reviewed registrations must be admitted");
                check(count(actual,prefix)==1 && count(actual,suffix)==1,"both exact complete comment tokens occur once");
                check(actual.indexOf(prefix)<actual.indexOf(suffix),"the two original comments retain their order");
                String first=f.source.substring(0,Math.min(80,f.source.length()));
                int payload=actual.indexOf(first);
                check(payload>=0 && actual.indexOf(prefix)<payload,"prefix comment precedes unchanged original bootstrap");
                check(actual.indexOf(suffix)>payload,"second comment remains after original bootstrap in original token order");
                String cleaned=actual.replace(prefix,"").replace(suffix,"");
                check(Arrays.equals(cleaned.getBytes(StandardCharsets.UTF_8),known[0].getBytes(StandardCharsets.UTF_8)),"delete ONLY the two unique full comment tokens: every other output byte equals known pipeline");
                row.put("literalWrapperEquality",actual.equals(prefix+known[0]+suffix));
                row.put("exactCommentTokenRemovalEquality",true);
                originals(f);
            });
        }
    }
    static void mutations(Fixture f) {
        List<Role> roles=new ArrayList<>();
        if(f.dial) {
            roles.add(new Role("base-global",GLOBAL,DOWNLOAD_ONLY,"BASE"));
            String ui=f.index==0?"$t=(0,u.useMemoizedFn)(function(n){":f.index==1?"ot=(0,u.useMemoizedFn)(function(n){":"dt=(0,u.useMemoizedFn)(function(n){";
            String local=f.index==0?"xt.current=N.default.canUpgrade(je)":f.index==1?"Rt.current=W.default.canUpgrade(Ve)":"Mt.current=j.default.canUpgrade(Ge)";
            roles.add(new Role("base-ui",ui,DOWNLOAD_ONLY,"BASE"));
            roles.add(new Role("base-local-shared-request",local,DOWNLOAD_ONLY,"BASE"));
            roles.add(new Role("cache-stats",CACHE,CACHE_ISOLATION,"CACHE"));
            roles.add(new Role("cache-tabs",TABS,CACHE_ISOLATION,"CACHE"));
            if(f.expected.contains(DIAL_CATALOG))roles.add(new Role("optional-dial-catalog",API,DIAL_CATALOG,"OPTIONAL"));
            if(f.expected.contains(DECRYPTED_OBSERVER))roles.add(new Role("optional-decrypted-file",FILE,DECRYPTED_OBSERVER,"OPTIONAL"));
        } else {
            roles.add(new Role("common-catalog-and-decrypted",COMMON,COMMON_CATALOG,"COMMON"));
            roles.add(new Role("optional-common-decrypted",ENCRYPT,DECRYPTED_OBSERVER,"COMMON_OPTIONAL"));
        }
        for(Role role:roles) {
            String[] kinds=role.name.equals("base-global") ? new String[]{"body_one_char","missing_scope","near_anchor","registration_id","dependency","block_comment","duplicate_scope","id_before","id_after","id_same_line","id_same_line_before"}
                : role.name.startsWith("base-") ? new String[]{"body_one_char","block_comment"}
                : new String[]{"body_one_char","missing_scope","near_anchor","registration_id","dependency","duplicate_scope"};
            for(String kind:kinds) {
                String id=f.id+"-"+role.name+"-"+kind;
                scenario(id,()->{
                    Mutant mutant=mutate(f.source,role,kind);
                    check(!Arrays.asList(SHAS).contains(sha(mutant.source)),"mutant full SHA is unknown");
                    AdaptiveCapabilityProfile profile=inspect(mutant.source);
                    check(!profile.has(role.rejected),"changed complete scope rejects "+role.rejected);
                    String actual=pipeline(mutant.source,CROSS,true,id);
                    if(role.kind.equals("BASE") || role.kind.equals("CACHE") || role.kind.equals("COMMON")) {
                        check(actual==null,"mandatory base/cache/common scope incomplete: whole cross-model bundle stays original");
                        row.put("expectation","whole_cross_bundle_original");
                    } else if(mutant.ambiguity && actual==null) {
                        row.put("expectation","duplicate_id_or_scope_may_reject_whole_bundle");
                    } else {
                        check(actual!=null,"independent optional scope failure retains remaining verified pipeline");
                        if(f.dial) {
                            check(profile.has(DOWNLOAD_ONLY) && profile.has(CACHE_ISOLATION),"independent optional mutation retains both mandatory capabilities");
                            check(actual.contains(DownloadOnlyJsPatcher.MARKER) && actual.contains(DialCachePatcher.MARKER),"actual derived output retains base protection and cache isolation");
                            if(role.rejected==DIAL_CATALOG)check(!actual.contains(DialCatalogPatcher.MARKER),"rejected DIAL_CATALOG emits no marker");
                            if(role.rejected==DECRYPTED_OBSERVER)check(!actual.contains(DecryptedJsPatcher.MARKER),"rejected DECRYPTED_OBSERVER emits no marker");
                        } else {
                            check(profile.has(COMMON_CATALOG),"independent encryption observer scope failure retains COMMON_CATALOG");
                            check(actual.contains(JsBundlePatcher.MARKER) && !actual.contains(DecryptedJsPatcher.MARKER),"actual COMMON catalog survives without rejected observer");
                        }
                        row.put("expectation","independent_optional_rejected_mandatory_pipeline_retained");
                    }
                    originals(f);
                });
            }
        }
        if(f.dial)scenario(f.id+"-same-cache-drift",()->{
            Mutant m=mutate(f.source,new Role("cache",TABS,CACHE_ISOLATION,"CACHE"),"body_one_char");
            var profile=inspect(m.source);
            check(profile.has(DOWNLOAD_ONLY) && !profile.has(CACHE_ISOLATION),"same-model example retains only the needed base readiness");
            String actual=pipeline(m.source,SAME,true,f.id+"-same-cache-drift");
            check(actual!=null && actual.contains(DownloadOnlyJsPatcher.MARKER),"same-model keeps verified download protection without model spoof");
            check(!actual.contains(DialCachePatcher.MARKER) && !actual.contains(DownloadRequestModelPatcher.MARKER) && !actual.contains(DialCatalogPatcher.MARKER),"same-model adds no dependent spoof/cache/catalog stage");
        });
        if(!f.dial)scenario(f.id+"-same-observer-drift",()->{
            Mutant m=mutate(f.source,new Role("observer",ENCRYPT,DECRYPTED_OBSERVER,"COMMON_OPTIONAL"),"body_one_char");
            check(!inspect(m.source).has(DECRYPTED_OBSERVER),"same-model COMMON observer capability rejected");
            check(pipeline(m.source,SAME,true,f.id+"-same-observer-drift")==null,"same-model no-op COMMON is not redirected after observer loss");
        });
    }
    static void invalidDigest(Fixture f) {
        scenario(f.id+"-forged-digests",()->{
            String changed="/*ADAPTIVE77_FORGED*/"+f.source;
            for(String fake:new String[]{null,"", "0".repeat(64),sha(f.source)}) {
                var profile=AdaptiveCapabilityProfile.inspect(changed,fake);
                check(caps(profile).isEmpty(),"forged/null/missing supplied digest admits no capability");
                check(!DownloadOnlyJsPatcher.supportsSource(changed,fake),"download source digest API rejects forged digest");
                check(JsBundlePatcher.patch(changed,fake,CROSS)==null,"COMMON production digest API rejects forged digest");
                String protectedCopy=f.dial?DownloadOnlyJsPatcher.patch(f.source,CROSS):f.source;
                if(f.dial)protectedCopy=DialCachePatcher.patch(f.source,protectedCopy,sha(f.source),CROSS);
                check(protectedCopy!=null,"known protected control available before forging digest");
                check(DialCachePatcher.patch(changed,protectedCopy,fake,CROSS)==null,"CACHE production digest API rejects forged digest");
                check(DownloadRequestModelPatcher.patch(changed,protectedCopy,fake,CROSS)==protectedCopy,"REQUEST_MODEL rejection preserves exact protected String object");
                check(RequestCallsitePatcher.patch(changed,protectedCopy,fake,CROSS)==protectedCopy,"REQUEST_OBSERVER rejection preserves exact protected String object");
                check(DecryptedJsPatcher.patch(changed,protectedCopy,fake)==protectedCopy,"DECRYPTED rejection preserves exact protected String object");
                check(DialCatalogPatcher.patch(changed,protectedCopy,fake,CROSS,true)==protectedCopy,"DIAL_CATALOG rejection preserves exact protected String object");
            }
            originals(f);
        });
    }
    static void numericModuleIds(Fixture f) {
        if(f.dial)return;
        String[][] rawIds={{"01"},{"001"},{"0173"},{"9007199254740992"},{"9007199254740993"},
                {"9007199254740992","9007199254740993"}};
        for(String[] ids:rawIds)for(boolean before:new boolean[]{true,false}) {
            String id=f.id+"-numeric-"+String.join("-",ids)+(before?"-before":"-after");
            scenario(id,()->{
                Scope original=scopeById(f.source,"1"),reviewed=scope(f.source,COMMON);
                check(original.id.equals("1"),"real COMMON registration is selected by its canonical numeric module id 1");
                row.put("canonicalModule1Offset",original.start);row.put("canonicalModule1Sha256",sha(original.line));
                row.put("reviewedCommonModuleId",reviewed.id);
                StringBuilder registrations=new StringBuilder("\n");
                for(String raw:ids)registrations.append("__d(function(g,r,i,a,m,e,d){m.exports=\"shadow\";},")
                        .append(raw).append(",[]);\n");
                String injected=registrations.toString();
                check(!f.source.contains(injected),"numeric alias registration block is absent from original input");
                int at=before?original.start:original.end;
                String input=replace(f.source,at,at,injected);
                check(input.substring(0,at).equals(f.source.substring(0,at))
                        && input.substring(at+injected.length()).equals(f.source.substring(at)),
                        "only extra registrations are inserted: every original source character and scope remains unchanged");
                check(scopeById(input,"1").line.equals(original.line),"actual canonical module 1 registration bytes stay intact");
                check(scope(input,COMMON).line.equals(reviewed.line),"actual reviewed COMMON registration bytes stay intact");
                check(!Arrays.asList(SHAS).contains(sha(input)),"numeric ambiguity source full SHA is unknown");
                row.put("numericRawIds",List.of(ids));row.put("insertion",before?"before_actual_module_1":"after_actual_module_1");
                row.put("expectation","numeric_alias_or_unsafe_id_rejects_whole_source");
                check(caps(inspect(input)).isEmpty(),"leading-zero alias or unsafe integer admits no profile capability");
                check(pipeline(input,CROSS,true,id)==null,"numeric id ambiguity keeps the real loader on original bytes");
                originals(f);
            });
        }
    }
    static void malformed(Fixture f) {
        String[] broken={"\n/*ADAPTIVE77_UNCLOSED", "\n__d(function(){", "\n\"ADAPTIVE77_UNCLOSED\n"};
        for(int n=0;n<broken.length;n++) {
            final int k=n;
            scenario(f.id+"-malformed-tail"+n,()->{
                String input=f.source+broken[k];
                check(caps(inspect(input)).isEmpty(),"malformed global source cannot admit intact reviewed inner scopes");
                check(pipeline(input,CROSS,true,f.id+"-malformed-tail"+k)==null,"malformed source never redirects original loader");
                originals(f);
            });
        }
        scenario(f.id+"-real-scopes-over-limit",()->{
            check(f.source.length()<=LIMIT,"caller source fits test bound");
            String input=f.source+" ".repeat(LIMIT-f.source.length()+1);
            check(caps(inspect(input)).isEmpty(),"oversized actual reviewed source admits no capabilities");
            check(DownloadOnlyJsPatcher.patch(input,CROSS)==null,"oversized reviewed DIAL cannot bypass patcher bound");
            check(JsBundlePatcher.patch(input,sha(input),CROSS)==null,"oversized reviewed COMMON cannot bypass production entry bound");
            originals(f);
        });
    }
    static void probe(String id,String text,String original,boolean expected) throws Exception {
        String first=original.substring(0,Math.min(100,original.length()));
        int at=text.indexOf(first);
        check(at>=0 && text.indexOf(first,at+1)<0,"actual original bootstrap boundary is unique for semantic prologue probe");
        Path path=out.resolve("probes/"+id+".js"); Files.createDirectories(path.getParent());
        // The *actual output prefix*, including every logger statement, executes before this probe.
        Files.writeString(path,text.substring(0,at)+"\n;(function(){return this===undefined;})()\n");
        PROBES.add(Map.of("id",id,"path",path.toString(),"expected",expected,"prefixCharacters",at));
    }
    static void strict(Fixture f) {
        if(!f.dial)return;
        String[] prefixes={"/* harmless header */\n\"use strict\";\n","\"tag\";\"use strict\";\n","\ufeff/*header*/\n\"tag\";/*between*/\n'use strict';\n","/*ASI*/\n\"tag\"\n\"use strict\"\n"};
        for(int i=0;i<prefixes.length;i++)for(boolean same:new boolean[]{false,true}) {
            String id=f.id+"-strict"+i+"-same"+same;
            final int n=i;
            scenario(id,()->{
                String input=prefixes[n]+f.source;
                check(!Arrays.asList(SHAS).contains(sha(input)),"strict wrapper full SHA is unknown");
                String actual=pipeline(input,same?SAME:CROSS,true,id);
                String selected=actual==null?input:actual;
                probe(id+"-input",input,f.source,true);
                probe(id+"-actual-output",selected,f.source,true);
                row.put("expectation","Node VM actual directive prologue remains strict even when optional observer refuses");
                originals(f);
            });
        }
        scenario(f.id+"-sloppy-semantic-control",()->{
            String actual=pipeline(f.source,CROSS,true,f.id+"-sloppy-control");
            check(actual!=null,"known sloppy control redirects");
            probe(f.id+"-sloppy-control",actual,f.source,false);
        });
    }
    static void synthetic(Fixture dial,Fixture common) {
        scenario("five-old-anchors-without-registrations",()->{
            String[][] pairs=DownloadOnlyJsPatcher.replacementsForDigest(SHAS[dial.index]);
            check(pairs!=null && pairs.length==5,"five real legacy replacement anchors available");
            StringBuilder source=new StringBuilder(); for(String[] pair:pairs)source.append(pair[0]).append('\n');
            String fake=source.toString(); check(!fake.contains("__d("),"minimal counterexample has no Metro registration");
            check(caps(inspect(fake)).isEmpty(),"five short anchors cannot establish any full-scope capability");
            check(DownloadOnlyJsPatcher.patch(fake,CROSS)==null,"actual DownloadOnly patcher rejects short-anchor-only counterfeit");
            check(pipeline(fake,CROSS,true,"five-old-anchors")==null,"actual loader pipeline never redirects short-anchor-only counterfeit");
        });
        scenario("cross-family-reviewed-scopes",()->{
            var lines=new java.util.LinkedHashSet<String>();
            for(String anchor:new String[]{GLOBAL,"dt=(0,u.useMemoizedFn)(function(n){","Mt.current=j.default.canUpgrade(Ge)",CACHE,TABS,API})lines.add(scope(dial.source,anchor).line);
            lines.add(scope(common.source,COMMON).line); lines.add(scope(common.source,ENCRYPT).line);
            String mixed=String.join("\n",lines)+"\n";
            check(mixed.length()<LIMIT,"ambiguity case stays below size limit");
            check(caps(inspect(mixed)).isEmpty(),"DIAL and COMMON complete reviewed scopes cannot select a family by table order");
            check(pipeline(mixed,CROSS,true,"cross-family-reviewed-scopes")==null,"ambiguous family remains on original loader bytes");
        });
        scenario("null-empty-and-size-profile",()->{
            for(String source:new String[]{null,""," "," ".repeat(LIMIT+1)}) {
                String digest=source==null?null:sha(source);
                check(caps(AdaptiveCapabilityProfile.inspect(source,digest)).isEmpty(),"null/empty/oversized/unrecognized source admits nothing");
                check(DownloadOnlyJsPatcher.patch(source,CROSS)==null,"download group rejects null/empty/oversized/unrecognized source");
                check(JsBundlePatcher.patch(source,digest,CROSS)==null,"COMMON production entry rejects invalid source");
            }
        });
        scenario("null-disabled-and-exception-boundaries",()->{
            Path root=out.resolve("boundaries"); Files.createDirectories(root);
            BundleFilePatcher patcher=new BundleFilePatcher(new Context(root.resolve("cache")),true);
            String valid=dial.source; String d=sha(valid); String sentinel=new String("protected sentinel");
            check(patcher.patchAsset(null,"assets://index.android.bundle",CROSS)==null,"null asset manager keeps original");
            check(patcher.patchAsset(new AssetManager(dial.path),null,CROSS)==null,"null asset URL keeps original");
            check(patcher.patchAsset(new AssetManager(dial.path),"assets://wrong.bundle",CROSS)==null,"unexpected asset URL keeps original");
            check(patcher.patchFile(null,CROSS)==null,"null file path keeps original");
            check(patcher.patchFile(root.resolve("missing/index.android.bundle").toString(),CROSS)==null,"missing file keeps original");
            check(patcher.patchFile(root.resolve("wrong.bundle").toString(),CROSS)==null,"unexpected file basename keeps original");
            check(patcher.patchAsset(new AssetManager(root.resolve("missing")),"assets://index.android.bundle",ModelPolicy.DISABLED)==null,"disabled checks occur before source I/O");
            check(patcher.patchAsset(new AssetManager(root.resolve("missing")),"assets://index.android.bundle",null)==null,"null policy checks occur before source I/O");
            check(DownloadOnlyJsPatcher.patch(valid,null)==null && DownloadOnlyJsPatcher.patch(valid,ModelPolicy.DISABLED)==null,"download disabled/null policy API");
            check(DialCachePatcher.patch(valid,sentinel,d,ModelPolicy.DISABLED)==null,"cache disabled API");
            check(JsBundlePatcher.patch(common.source,sha(common.source),SAME)==null,"same-model COMMON catalog stays untouched");
            check(DownloadRequestModelPatcher.patch(valid,sentinel,d,null)==sentinel,"null MODEL policy preserves same object");
            check(RequestCallsitePatcher.patch(valid,sentinel,d,ModelPolicy.DISABLED)==sentinel,"disabled REQUEST observer preserves same object");
            check(DecryptedJsPatcher.patch(null,sentinel,d)==sentinel,"null observer original preserves same object");
            check(DecryptedJsPatcher.patch(valid,null,d)==null,"null observer protected input remains null");
            check(DialCatalogPatcher.patch(valid,sentinel,d,CROSS,false)==sentinel,"catalog false preserves same object");
            check(DialCatalogPatcher.patch(valid,sentinel,d,SAME,true)==sentinel,"same-model catalog preserves same object");
            check(DialCatalogPatcher.patch(valid,null,d,CROSS,true)==null,"null catalog protected input remains null");
            Path empty=root.resolve("empty/index.android.bundle"); Files.createDirectories(empty.getParent()); Files.write(empty,new byte[0]);
            check(patcher.patchFile(empty.toString(),CROSS)==null,"empty file never redirects");
            Path tooBig=root.resolve("oversize/index.android.bundle"); Files.createDirectories(tooBig.getParent()); byte[] large=new byte[LIMIT+1]; Arrays.fill(large,(byte)' '); Files.write(tooBig,large);
            check(patcher.patchFile(tooBig.toString(),CROSS)==null,"file size gate rejects over 8 MiB");
            try { patcher.patchAsset(new AssetManager(tooBig),"assets://index.android.bundle",CROSS); check(false,"oversized asset must throw bounded read IOException"); }
            catch(IOException expected) { check(expected.getMessage().contains("size limit"),"oversized asset has existing bounded-read exception semantics"); }
            check(Arrays.equals(large,Files.readAllBytes(tooBig)),"oversize exception never modifies input");
            Path malformed=root.resolve("malformed/index.android.bundle"); Files.createDirectories(malformed.getParent()); byte[] bad={(byte)0xc3,(byte)0x28}; Files.write(malformed,bad);
            try { patcher.patchFile(malformed.toString(),CROSS); check(false,"malformed UTF-8 must not be patched"); }
            catch(CharacterCodingException expected) { check(true,"strict UTF-8 decoder keeps existing exception boundary"); }
            check(Arrays.equals(bad,Files.readAllBytes(malformed)),"malformed UTF-8 remains untouched");
            Path blocker=root.resolve("cache-blocker"); Files.writeString(blocker,"test-owned regular file");
            try { new BundleFilePatcher(new Context(blocker),true); check(false,"unavailable cache must refuse construction"); }
            catch(IOException expected) { check(true,"constructor cache failure remains explicit IOException"); }
            originals(dial); originals(common);
        });
    }
    static String json(Object value) {
        if(value==null)return "null";
        if(value instanceof String s) {
            StringBuilder b=new StringBuilder("\"");
            for(int i=0;i<s.length();i++){char c=s.charAt(i);switch(c){case '\\'->b.append("\\\\");case '"'->b.append("\\\"");case '\n'->b.append("\\n");case '\r'->b.append("\\r");case '\t'->b.append("\\t");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}}
            return b.append('"').toString();
        }
        if(value instanceof Number || value instanceof Boolean)return value.toString();
        if(value instanceof Map<?,?> map){List<String> a=new ArrayList<>();for(var e:map.entrySet())a.add(json(String.valueOf(e.getKey()))+":"+json(e.getValue()));return "{"+String.join(",",a)+"}";}
        if(value instanceof Iterable<?> xs){List<String>a=new ArrayList<>();for(Object x:xs)a.add(json(x));return "["+String.join(",",a)+"]";}
        throw new IllegalArgumentException("Unsupported JSON type "+value.getClass());
    }
    public static void main(String[] args) throws Exception {
        if(args.length!=8)throw new IllegalArgumentException("output directory and seven caller-owned fixtures required in README order");
        out=Path.of(args[0]).toAbsolutePath(); Files.createDirectories(out);
        List<Fixture> fixtures=new ArrayList<>();
        for(int i=0;i<7;i++) {
            Path input=Path.of(args[i+1]).toAbsolutePath(); byte[] bytes=Files.readAllBytes(input);
            boolean dial=i==0 || i==1 || i==2 || i==4;
            Set<AdaptiveCapabilityProfile.Capability> expected=EnumSet.noneOf(AdaptiveCapabilityProfile.Capability.class);
            if(dial){expected.add(DOWNLOAD_ONLY);expected.add(CACHE_ISOLATION);if(i!=0){expected.add(REQUEST_MODEL);expected.add(REQUEST_OBSERVER);expected.add(DIAL_CATALOG);}if(i==1)expected.add(DECRYPTED_OBSERVER);}
            else {expected.add(COMMON_CATALOG);expected.add(DECRYPTED_OBSERVER);}
            Fixture f=new Fixture(i,NAMES[i],input,bytes,new String(bytes,StandardCharsets.UTF_8),expected,dial); fixtures.add(f);
            wrappers(f); mutations(f); invalidDigest(f); numericModuleIds(f); malformed(f); strict(f);
        }
        synthetic(fixtures.get(2),fixtures.get(3));
        Map<String,Object> report=new LinkedHashMap<>(); report.put("passed",failures==0);report.put("scenarios",ROWS.size());report.put("assertions",checks);report.put("failures",failures);
        report.put("records",ROWS);report.put("nodeChecks",NODE);report.put("strictSemanticProbes",PROBES);
        report.put("fakes",List.of("catalog75 Android Context/AssetManager/AtomicFile edges","catalog75 diagnostics only"));
        Files.writeString(out.resolve("java-results.json"),json(report),StandardCharsets.UTF_8);
        System.out.println("ADAPTIVE77 "+json(Map.of("passed",failures==0,"scenarios",ROWS.size(),"assertions",checks,"failures",failures,"report",out.resolve("java-results.json").toString())));
        if(failures!=0)System.exit(1);
    }
}
