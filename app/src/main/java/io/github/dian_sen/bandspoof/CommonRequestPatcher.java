package io.github.dian_sen.bandspoof;

/** Additive, read-only request/response metadata for the reviewed COMMON 3.62 plan only. */
final class CommonRequestPatcher {
    static final String MARKER = "__MI_FITNESS_COMMON_REQUEST79_V1__";
    private static final int LIMIT = 8 * 1024 * 1024;
    // This anchor is after catalog selection of S and immediately before encryptParameters/stringify.
    private static final String REQUEST =
            "q&&\"string\"==typeof q&&(A=null==T?void 0:null==(z=T.url)?void 0:z.replace(q,\"\")),M=";
    // After the original parse/camel-case path; ERROR consumes the same local entry on fallback.
    // This separate return anchor also coexists with the earlier BIZ69 parse observer unchanged.
    private static final String PARSED =
            "return L.abrupt(\"return\",t);case 5:case\"end\":return L.stop()";
    private static final String PARSE_ERROR =
            "c.RRLog.error(j,\"Failed to parse response data: \"+h.url+\", error:\",n),t.data=y";
    private static final String REJECTED =
            "},function(t){var n=t.config;t.response,\"post\"===(null==n?void 0:n.method)";

    private static final String LOGGER = """
var __mi_fitness_common79__=(function(){try{
 var calls=typeof WeakMap==="function"?new WeakMap():null,next=0,total=0;
 function own(object,key){try{
  if(object===null||object===undefined)return {state:"ABSENT"};
  if(typeof object!=="object"&&typeof object!=="function")return {state:"OPAQUE"};
  var d=Object.getOwnPropertyDescriptor(object,key);
  if(!d)return {state:"ABSENT"};
  return Object.prototype.hasOwnProperty.call(d,"value")?{state:"DATA",value:d.value}:{state:"OPAQUE"};
 }catch(ignored){return {state:"OPAQUE"};}}
 function present(d){return d.state==="DATA"&&d.value!==null&&d.value!==undefined;}
 function route(config){
  var options=own(config,"options"),url=own(config,"url");
  if(options.state!=="DATA"||own(options.value,"hostType").value!=="Watch"||url.state!=="DATA")return null;
  switch(url.value){
   case "/ops/v1/paidwatchface/download":return "PAID_DOWNLOAD";
   case "/ops/v1/mall/watchface/detail":return "DETAIL";
   case "/ops/v1/mall/v4/watchface/detail":return "DETAIL_V4";
   case "/ops/v1/mall/v4/watchface/extend/info":return "EXTEND_INFO";
   case "/ops/v1/mall/watchface/index":case "/ops/v1/mall/watchface/operation":
   case "/ops/v1/mall/watchface/tab":case "/ops/v1/mall/watchface/multi-tab":
   case "/ops/v1/mall/v4/watchface/index":case "/ops/v1/mall/v4/watchface/operation":
   case "/ops/v1/mall/v4/watchface/tab":case "/ops/v1/mall/v4/watchface/tab_navigate_v2":
   case "/ops/v1/mall/v4/category/watchface/tab":case "/ops/v1/mall/v4/watchface/leader_board":
   case "/ops/v1/mall/v4/watchface/leader_board/config":case "/ops/v1/mall/v4/creator/watchface/list":
   case "/ops/v1/mall/v4/watchface/topic_list":case "/ops/v1/mall/v4/watchface/hotwords":
   case "/ops/v1/mall/v4/watchface/placeholder":case "/ops/v1/paidwatchface/list":
   case "/ops/v1/paidwatchface/v4/list":case "/ops/v1/paidwatchface/operation/list":
   case "/ops/v1/paidwatchface/tab/all":return "CATALOG";
   default:return null;
  }
 }
 function method(config){var d=own(config,"method");return d.state!=="DATA"?d.state:
  d.value==="get"||d.value==="GET"?"GET":d.value==="post"||d.value==="POST"?"POST":"OTHER";}
 function slot(config){var d=own(config,"data");if(d.state==="OPAQUE")return "OPAQUE";
  if(present(d))return "DATA";d=own(config,"params");return d.state==="OPAQUE"?"OPAQUE":present(d)?"PARAMS":"ABSENT";}
 function model(payload,source,target){var d=own(payload,"model");return d.state!=="DATA"?d.state:
  d.value===source?"SOURCE":d.value===target?"TARGET":"OTHER";}
 function trial(payload){var d=own(payload,"isTrial");return d.state!=="DATA"?d.state:
  d.value===true?"TRUE":d.value===false?"FALSE":"OTHER";}
 return function(requireModule,stage,config,payload,response,source,target,errorConfig){try{
  if(!calls||total>=64||(stage!=="REQUEST"&&stage!=="RETURN"&&stage!=="ERROR"))return;
  if(errorConfig===true)config=own(config,"config").value;
  if(config===null||(typeof config!=="object"&&typeof config!=="function"))return;
  var entry;
  if(stage==="REQUEST"){
   if(next>=32||calls.has(config))return;
   var category=route(config);if(category===null)return;
   entry={route:category,method:method(config),slot:slot(config),localId:++next,
    modelClass:model(payload,source,target),trial:trial(payload)};
   calls.set(config,entry);
  }else{entry=calls.get(config);if(!entry)return;calls.delete(config);}
  // Only an own data descriptor of the ORIGINAL response container is inspected.
  var body=stage==="RETURN"?own(response,"data").value:undefined;
  var cd=own(body,"code"),code=cd.state==="DATA"&&typeof cd.value==="number"
   &&cd.value===Math.floor(cd.value)&&cd.value>=-2147483648&&cd.value<=2147483647?cd.value:null;
  var result=own(body,"result"),info=present(result)?own(result.value,"downloadInfo"):{state:"ABSENT"};
  var record={route:entry.route,method:entry.method,slot:entry.slot,localId:entry.localId,
   modelClass:entry.modelClass,trial:entry.trial,stage:stage,code:code,
   hasResult:present(result),hasDownloadInfo:present(info)&&typeof info.value==="object"};
  ++total;
  var bridge=requireModule(25).get("RNFSManager");if(!bridge||typeof bridge.exists!=="function")return;
  var pending=bridge.exists("/__mi_fitness_common79__/"+JSON.stringify(record));
  if(pending&&typeof pending.catch==="function")pending.catch(function(){});
 }catch(__mi_fitness_common79_ignored__) {}};
}catch(__mi_fitness_common79_init_ignored__){return function(){};}})();
""";

    /** Every failure returns the very same alreadyPatched reference, not a rebuilt copy. */
    static String patch(String original, String alreadyPatched, String digest, ModelPolicy policy) {
        if (original == null || alreadyPatched == null || policy == null || !policy.enabled
                || original.length() > LIMIT || alreadyPatched.length() > LIMIT
                || original.contains(MARKER) || alreadyPatched.contains(MARKER)) return alreadyPatched;
        try {
            if (!BusinessDiagnostics.ready()) return alreadyPatched;
            // Existing DECRYPTED_OBSERVER resolve checks complete registrations 1243, 2631, 1247,
            // including their ids, dependency vectors, lengths and reviewed scope SHA-256 values.
            if (!AdaptiveCapabilityProfile.COMMON_362.equals(AdaptiveCapabilityProfile.resolve(
                    original, digest, AdaptiveCapabilityProfile.Capability.DECRYPTED_OBSERVER)))
                return alreadyPatched;
            if (!reviewed(original, JsBundlePatcher.ANCHOR_362, 1243, 16557,
                    "1c014902d0c060fae1f5d28795243333c47fd274174e2b8f246d81865a67dd65")
                    || !reviewed(original, "e.encryptParameters=function(t,n,s,c,o){", 1247, 2781,
                    "a25aaea69c75254e6553934cad57004a7d5b05436163b79b336dc4588467ae72")
                    || !reviewed(original, "e.getBindDeviceInfo=function(){", 2631, 7636,
                    "769d623171e218d8822159c1591cc90fd6a9d9d1f894beb3f7bafb9333b914e5"))
                return alreadyPatched;
            String[][] pairs = replacementsForTests(policy);
            for (String[] pair : pairs) if (!unique(original, pair[0])) return alreadyPatched;
            String observed = DownloadOnlyJsPatcher.applyExactGroup(alreadyPatched, pairs);
            if (observed == null) return alreadyPatched;
            return DecryptedJsPatcher.addLoggerKeepingDirectives(observed, LOGGER, false)
                    + "\n/*" + MARKER + "*/\n";
        } catch (Throwable ignored) { return alreadyPatched; }
    }

    private static boolean reviewed(String source, String anchor, int id, int length, String digest) {
        if (!unique(source, anchor)) return false;
        int at = source.indexOf(anchor), start = source.lastIndexOf('\n', at) + 1;
        int end = source.indexOf('\n', at);
        if (end < 0) end = source.length();
        if (end - start != length || !source.startsWith("__d(function(", start)) return false;
        String registration = source.substring(start, end);
        return registration.contains("}," + id + ",[") && registration.endsWith("]);")
                && digest.equals(AdaptiveCapabilityProfile.sha256(registration));
    }

    private static boolean unique(String text, String anchor) {
        int at = text.indexOf(anchor);
        return at >= 0 && text.indexOf(anchor, at + 1) < 0;
    }

    static String[][] replacementsForTests(ModelPolicy policy) {
        return new String[][] {
            {REQUEST, REQUEST.substring(0, REQUEST.length() - 2)
                    + probe("REQUEST", "T", "S", "void 0", false, policy) + ",M="},
            {PARSED, "return " + probe("RETURN", "h", "void 0", "t", false, policy)
                    + ",L.abrupt(\"return\",t);case 5:case\"end\":return L.stop()"},
            {PARSE_ERROR, probe("ERROR", "h", "void 0", "void 0", false, policy) + "," + PARSE_ERROR},
            {REJECTED, "},function(t){"
                    + probe("ERROR", "t", "void 0", "void 0", true, policy)
                    + ";var n=t.config;t.response,\"post\"===(null==n?void 0:n.method)"}
        };
    }

    private static String probe(String stage, String config, String payload, String response,
            boolean errorConfig, ModelPolicy policy) {
        return "(function(){try{if(typeof __mi_fitness_common79__===\"function\")"
                + "__mi_fitness_common79__(r,\"" + stage + "\"," + config + "," + payload + "," + response
                + ",\"" + policy.sourceModel + "\",\"" + policy.targetModel + "\"," + errorConfig
                + ");}catch(__mi_fitness_common79_probe_ignored__){}})()";
    }

    static String loggerForTests() { return LOGGER; }
    private CommonRequestPatcher() {}
}
