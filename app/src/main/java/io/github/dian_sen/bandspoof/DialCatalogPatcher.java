package io.github.dian_sen.bandspoof;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** 3.61-only catalog read boundary in inspected DIAL API modules, before COMMON encryption. */
final class DialCatalogPatcher {
    static final String MARKER = "__MI_FITNESS_DIAL_CATALOG75_V1__";
    private static final int LIMIT = 8 * 1024 * 1024;
    private static final String API_BODY_SHA = "d6caa2ff433829e4a849b42c8c36cb464603f11a19781c1758d456f7d0c56755";
    private static final String INJECT = "s=r(d[5]),p=t(r(d[6]));function l(t,n)";
    private static final String[] ROUTES = {
        "/ops/v1/mall/watchface/detail",
        "/ops/v1/mall/v4/watchface/detail",
        "/ops/v1/mall/v4/watchface/extend/info",
        "/ops/v1/mall/watchface/index",
        "/ops/v1/mall/watchface/operation",
        "/ops/v1/mall/watchface/tab",
        "/ops/v1/mall/watchface/multi-tab",
        "/ops/v1/mall/v4/watchface/index",
        "/ops/v1/mall/v4/watchface/operation",
        "/ops/v1/mall/v4/watchface/tab",
        "/ops/v1/mall/v4/watchface/tab_navigate_v2",
        "/ops/v1/mall/v4/category/watchface/tab",
        "/ops/v1/mall/v4/watchface/leader_board",
        "/ops/v1/mall/v4/watchface/leader_board/config",
        "/ops/v1/mall/v4/creator/watchface/list",
        "/ops/v1/mall/v4/watchface/topic_list",
        "/ops/v1/mall/v4/watchface/hotwords",
        "/ops/v1/mall/v4/watchface/placeholder",
        "/ops/v1/paidwatchface/operation/list",
        "/ops/v1/paidwatchface/tab/all",
    };
    private static final Call[] CALLS = {
        new Call(14, "get", "t", 1),
        new Call(18, "get", "t", 1),
        new Call(16, "get", "t", 1),
        new Call(6, "get", "t", 1),
        new Call(17, "get", "t", 1),
        new Call(12, "get", "t", 1),
        new Call(13, "get", "{model:t}", 1),
        new Call(9, "get", "t", 3),
        new Call(10, "get", "t", 1),
        new Call(15, "get", "t", 1),
        new Call(2, "get", "t", 1),
        new Call(0, "get", "t", 1),
        new Call(1, "get", "t", 1),
        new Call(5, "get", "t", 2),
        new Call(19, "get", "t", 1),
        new Call(11, "get", "t", 1),
        new Call(4, "get", "{model:n,supportImageSegment:o,country:c}", 1),
        new Call(3, "post", "{model:n,page:o,size:c,firmwareVersion:u,exposureIds:l,supportImageSegment:f}", 1),
        new Call(7, "post", "t", 1),
        new Call(8, "get", "{model:n,supportImageSegment:o,country:c}", 1),
    };
    private static final String HELPER = """
function __mi_fitness_catalog75__(payload,route){
 var out=payload,before="ABSENT",after="ABSENT",changed=false;
 try{
  if(payload!==null&&typeof payload==="object"&&!Array.isArray(payload)){
   var md=Object.getOwnPropertyDescriptor(payload,"model");
   if(md){
    if(!Object.prototype.hasOwnProperty.call(md,"value"))before="OPAQUE";
    else before=md.value===__SOURCE__?"SOURCE":md.value===__TARGET__?"TARGET":"OTHER";
    if(before==="SOURCE"&&md.enumerable){
     var proto=Object.getPrototypeOf(payload);
     if(proto===Object.prototype||proto===null){
      var descriptors=Object.getOwnPropertyDescriptors(payload);
      descriptors.model.value=__TARGET__;
      out=Object.create(proto,descriptors);changed=true;
     }
    }
   }
  }
 }catch(ignored){out=payload;changed=false;before="OPAQUE";}
 after=changed?"TARGET":before;
 try{
  var bridge=r(25).get("RNFSManager");
  if(bridge&&typeof bridge.exists==="function"){
   var count=__mi_fitness_catalog75__.count||0;
   if(count<64){__mi_fitness_catalog75__.count=count+1;
    var promise=bridge.exists("/__mi_fitness_catalog75__/"+JSON.stringify({route:route,before:before,after:after,changed:changed}));
    if(promise&&typeof promise.catch==="function")promise.catch(function(){});
   }
  }
 }catch(ignored){}
 return out;
}
""";

    static boolean hasAdaptiveContract(String source) {
        if (source == null || source.length() > LIMIT) return false;
        int at = source.indexOf(INJECT);
        if (at < 0 || source.indexOf(INJECT, at + 1) >= 0) return false;
        int start = source.lastIndexOf('\n', at) + 1, end = source.indexOf('\n', at);
        if (end < 0) end = source.length();
        String module = source.substring(start, end);
        int bodyEnd = module.lastIndexOf("},\"di-");
        if (bodyEnd < 0) return false;
        try {
            if (!API_BODY_SHA.equals(sha256(module.substring(0, bodyEnd + 1)))) return false;
            for (Call call : CALLS) if (count(module, call.text(false)) != call.count) return false;
            return true;
        } catch (Exception ignored) { return false; }
    }

    static boolean supportsDigest(String digest) {
        return "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153".equals(digest)
                || "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96".equals(digest)
                || "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622".equals(digest);
    }

    /** Rejects preserve the already-protected object, including every original outcome and guard. */
    static String patch(String original, String protectedSource, String digest, ModelPolicy policy, boolean for361) {
        if (!for361 || original == null || protectedSource == null || policy == null || !policy.spoofModel
                || original.length() > LIMIT || protectedSource.length() > LIMIT
                || original.contains(MARKER) || protectedSource.contains(MARKER)
                || !protectedSource.contains(DownloadOnlyJsPatcher.MARKER)
                || !protectedSource.contains(DialCachePatcher.MARKER)) return protectedSource;
        try {
            if (AdaptiveCapabilityProfile.resolve(original, digest,
                    AdaptiveCapabilityProfile.Capability.DIAL_CATALOG) == null) return protectedSource;
            int at = original.indexOf(INJECT);
            if (at < 0 || original.indexOf(INJECT, at + 1) >= 0) return protectedSource;
            int start = original.lastIndexOf('\n', at) + 1;
            int end = original.indexOf('\n', at);
            if (end < 0) end = original.length();
            String module = original.substring(start, end);
            int bodyEnd = module.lastIndexOf("},\"di-");
            if (bodyEnd < 0 || !API_BODY_SHA.equals(sha256(module.substring(0, bodyEnd + 1)))) return protectedSource;
            String modified = module;
            for (Call call : CALLS) {
                String old = call.text(false);
                if (count(module, old) != call.count) return protectedSource;
                modified = modified.replace(old, call.text(true));
            }
            String helper = helperForTests(policy);
            modified = modified.replace(INJECT, "s=r(d[5]),p=t(r(d[6]));" + helper + "function l(t,n)");
            String result = DownloadOnlyJsPatcher.applyExactGroup(protectedSource, new String[][]{{module,modified}});
            if (result == null) return protectedSource;
            // Rotate only market caches: never delete the genuine device's data or ownership lists.
            String pair = "__mfc_" + policy.sourceModel + "__" + policy.targetModel;
            if (count(result, pair) != 5) return protectedSource;
            result = result.replace(pair, pair + "__cat75");
            String legacy = "var D=function(t){return\"dial_market_operation_stats_\"+t},F=function(t){return\"dial_market_watchface_response_sets_\"+t},I=";
            if (count(result, legacy) != 1) return protectedSource;
            String legacyNew = "var D=function(t){return(\"dial_market_operation_stats_\"+t)+\""+pair+"__cat75\"},F=function(t){return(\"dial_market_watchface_response_sets_\"+t)+\""+pair+"__cat75\"},I=";
            result = result.replace(legacy, legacyNew);
            return result + "\n/*" + MARKER + "*/\n";
        } catch (Exception ignored) { return protectedSource; }
    }

    static String helperForTests(ModelPolicy policy) {
        return HELPER.replace("__SOURCE__", "\"" + policy.sourceModel + "\"")
                .replace("__TARGET__", "\"" + policy.targetModel + "\"");
    }
    static String route(int index) { return index >= 0 && index < ROUTES.length ? ROUTES[index] : null; }
    private static int count(String value, String part) {
        int count=0;
        for (int i=0; (i=value.indexOf(part,i))>=0; i+=part.length()) count++;
        return count;
    }
    private static String sha256(String value) throws Exception {
        byte[] bytes=MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        StringBuilder out=new StringBuilder(64);
        for(byte b:bytes)out.append(Character.forDigit((b>>>4)&15,16)).append(Character.forDigit(b&15,16));
        return out.toString();
    }
    private static final class Call {
        final int route; final String method,payload; final int count;
        Call(int route,String method,String payload,int count) { this.route=route;this.method=method;this.payload=payload;this.count=count; }
        String text(boolean patched) {
            return "p.default."+method+"(\""+ROUTES[route]+"\","+(patched?"__mi_fitness_catalog75__("+payload+","+route+")":payload)+",{hostType:s.HostType.watch})";
        }
    }
    private DialCatalogPatcher() {}
}
