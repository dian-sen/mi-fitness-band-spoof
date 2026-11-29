package io.github.dian_sen.bandspoof;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Read-only probes at two exact paid-download yield boundaries; does not wrap the RPC. */
final class RequestCallsitePatcher {
    static final String MARKER = "__MI_FITNESS_REQUEST74_V1__";
    private static final int LIMIT = 8 * 1024 * 1024;
    private static final String LOGGER = """
var __mi_fitness_req74__=function(req,stage,route,payload,response,source,target){try{
 if(stage!=="REQUEST"&&stage!=="RETURN")return;
 var own=function(o,k){try{if(o===null||(typeof o!=="object"&&typeof o!=="function"))return {state:"ABSENT"};var d=Object.getOwnPropertyDescriptor(o,k);if(!d)return {state:"ABSENT"};return Object.prototype.hasOwnProperty.call(d,"value")?{state:"DATA",value:d.value}:{state:"OPAQUE"};}catch(ignored){return {state:"OPAQUE"};}};
 var classify=function(d,a,b){return d.state!=="DATA"?d.state:d.value===a?"SOURCE":d.value===b?"TARGET":"OTHER";};
 var md=own(payload,"model"),td=own(payload,"isTrial"),model=classify(md,source,target),trial=td.state!=="DATA"?td.state:td.value===true?"TRUE":td.value===false?"FALSE":"OTHER";
 var bridge=req(25).get("RNFSManager");if(!bridge||typeof bridge.exists!=="function")return;
 var state=__mi_fitness_req74__.state;if(!state){if(typeof WeakMap!=="function")return;state={next:0,calls:new WeakMap};__mi_fitness_req74__.state=state;}
 var id;if(stage==="REQUEST"){if(state.next>=32)return;id=++state.next;state.calls.set(payload,id);}else{id=state.calls.get(payload);if(!id)return;state.calls.delete(payload);}
 var kind=response===null?"null":Array.isArray(response)?"array":typeof response;if(["undefined","null","object","array","string","number","boolean","function","symbol","bigint"].indexOf(kind)<0)return;
 var cd=own(response,"code").value,code=typeof cd==="number"&&cd===Math.floor(cd)&&cd>=-2147483648&&cd<=2147483647?cd:null;
 var result=own(response,"result").value,info=own(result,"downloadInfo").value,hasInfo=info!==null&&typeof info==="object";
 var c1=own(info,"configFile").value,c2=own(info,"configFileV2").value;
 var msg={id:id,stage:stage,route:route,model:model,trial:trial,kind:kind,code:code,hasResult:result!==undefined&&result!==null,hasDownloadInfo:hasInfo,hasConfigFile:typeof c1==="string"&&c1.length>0,hasConfigFileV2:typeof c2==="string"&&c2.length>0};
 var promise=bridge.exists("/__mi_fitness_req74__/"+JSON.stringify(msg));if(promise&&typeof promise.catch==="function")promise.catch(function(){});
}catch(__mi_fitness_req74_ignored__){}};
""";

    static boolean supportsDigest(String digest) { return DownloadRequestModelPatcher.supportsDigest(digest); }

    static String patch(String original, String protectedSource, String digest, ModelPolicy policy) {
        if (original == null || protectedSource == null || policy == null || !policy.enabled
                || original.length() > LIMIT || protectedSource.length() > LIMIT
                || original.contains(MARKER) || protectedSource.contains(MARKER)) return protectedSource;
        try {
            String planDigest = AdaptiveCapabilityProfile.resolve(original, digest,
                    AdaptiveCapabilityProfile.Capability.REQUEST_OBSERVER);
            if (planDigest == null) return protectedSource;
            String[][] pairs = replacementsForDigest(planDigest,policy);
            for (String[] pair : pairs) {
                int at = original.indexOf(pair[0]);
                if (at < 0 || original.indexOf(pair[0],at+1) >= 0) return protectedSource;
            }
            String patched = DownloadOnlyJsPatcher.applyExactGroup(protectedSource,pairs);
            if (patched == null) return protectedSource;
            // Preserve known bytes and every directive in an unknown but reviewed Metro wrapper.
            String observed = supportsDigest(digest) ? LOGGER + patched
                    : DecryptedJsPatcher.addLoggerKeepingDirectives(patched, LOGGER, false);
            return observed + "\n/*" + MARKER + "*/\n";
        } catch (Exception ignored) { return protectedSource; }
    }

    static String[][] replacementsForDigest(String digest, ModelPolicy policy) {
        if (!supportsDigest(digest) || policy == null || !policy.enabled) return null;
        String runtime = digest.startsWith("c9e15") ? "fe()" : "ve()";
        String a="T.next=6,G().awrap((0,u.requestDownload)(h));";
        String b="if(0===(f=T.sent).code)";
        String c="R.next=12,"+runtime+".awrap((0,h.requestDownload)(f));";
        String d="case 12:v=R.sent,";
        return new String[][] {
            {a, probe("REQUEST","MANAGER","h","void 0",policy)+","+a},
            {b, "if(0===(f=T.sent,"+probe("RETURN","MANAGER","h","f",policy)+",f).code)"},
            {c, probe("REQUEST","DETAIL","f","void 0",policy)+","+c},
            {d, d+probe("RETURN","DETAIL","f","v",policy)+","}
        };
    }

    private static String probe(String stage,String route,String request,String response,ModelPolicy policy) {
        return "(function(){try{if(typeof __mi_fitness_req74__===\"function\")__mi_fitness_req74__(r,\""+stage
                +"\",\""+route+"\","+request+","+response+",\""+policy.sourceModel+"\",\""+policy.targetModel
                +"\");}catch(__mi_fitness_req74_error__){}})()";
    }

    static String loggerForTests() { return LOGGER; }
    private RequestCallsitePatcher() {}
}
