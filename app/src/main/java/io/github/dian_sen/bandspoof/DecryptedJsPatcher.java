package io.github.dian_sen.bandspoof;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Comparator;

/** Original-SHA-gated, additive metadata observations. No request/authorization changes. */
final class DecryptedJsPatcher {
    static final String MARKER = "__MI_FITNESS_DECRYPTED_BIZ69_V1__";
    private static final int MAX_ORIGINAL_CHARACTERS = 8 * 1024 * 1024;
    private static final String LOGGER = "var __mi_fitness_biz69__ = typeof __mi_fitness_biz69__ === 'function' ? __mi_fitness_biz69__ : (function () {\n    var stages = ['SERVICE_READY','DECRYPT_BEGIN','DECRYPT_OK','PARSED','DECODE_FALLBACK','RPC_CODE','RESULT_SELECTED','URL_SELECTED','LICENSE_BEGIN','LICENSE_OK','RPC_EXCEPTION','FILE_START','DETAIL_ENTER','DETAIL_OFFLINE','DETAIL_RPC_RETURN','DETAIL_RESULT','DETAIL_URL','DETAIL_LICENSE_BEGIN','DETAIL_LICENSE_OK','DETAIL_RPC_EXCEPTION','DETAIL_FILE_START','DETAIL_FILE_OK','DETAIL_FILE_ERROR','COMMON_READY','DETAIL_ACTION','DETAIL_ACTION_OFFLINE'];\n    var counts = Object.create(null), total = 0;\n    function descriptor(object, key) {\n        if (object === null || (typeof object !== 'object' && typeof object !== 'function')) return null;\n        return Object.getOwnPropertyDescriptor(object, key) || null;\n    }\n    function data(descriptor) {\n        return descriptor !== null && Object.prototype.hasOwnProperty.call(descriptor, 'value');\n    }\n    function present(descriptor) {\n        return data(descriptor) && descriptor.value !== null && typeof descriptor.value !== 'undefined';\n    }\n    function paid(request) {\n        var url = descriptor(request, 'url'), options = descriptor(request, 'options');\n        if (!data(url) || url.value !== '/ops/v1/paidwatchface/download' || !data(options)) return false;\n        var host = descriptor(options.value, 'hostType');\n        return data(host) && host.value === 'Watch';\n    }\n    return function (requireModule, stage, payload, selectedUrl, resultSeen, licenseSeen, request, contextSent) {\n        try {\n            if (request !== undefined && !paid(request)) return;\n            if (contextSent === true) {\n                var sent = descriptor(payload, 'sent');\n                if (!data(sent)) return;\n                payload = sent.value;\n            }\n            if ((stage === 'LICENSE_BEGIN' || stage === 'LICENSE_OK' || stage === 'DETAIL_LICENSE_BEGIN' || stage === 'DETAIL_LICENSE_OK') && (!data(descriptor(payload, 'license')) || !descriptor(payload, 'license').value)) return;\n            if (stages.indexOf(stage) < 0 || total >= 128 || (counts[stage] || 0) >= 8) return;\n            var codeDescriptor = descriptor(payload, 'code'), kind = 'MISSING', code = null;\n            if (codeDescriptor !== null && !data(codeDescriptor)) kind = 'OTHER';\n            else if (data(codeDescriptor)) {\n                var value = codeDescriptor.value;\n                if (value === null) kind = 'NULL';\n                else if (typeof value === 'number') {\n                    if (Number.isFinite(value) && Number.isInteger(value) && value >= -2147483648 && value <= 2147483647) { kind = 'FINITE_INTEGER'; code = value; }\n                    else kind = 'NON_INTEGER';\n                } else if (typeof value === 'string') kind = 'STRING';\n                else if (typeof value !== 'undefined') kind = 'OTHER';\n            } else if (payload === null) kind = 'NULL';\n            else if (typeof payload === 'string') kind = 'STRING';\n            var resultDescriptor = descriptor(payload, 'result');\n            var resultObject = resultSeen === true ? payload : (data(resultDescriptor) ? resultDescriptor.value : null);\n            var infoDescriptor = descriptor(resultObject, 'downloadInfo');\n            var info = data(infoDescriptor) && infoDescriptor.value !== null && typeof infoDescriptor.value === 'object' ? infoDescriptor.value : null;\n            function nonempty(key) { var value = descriptor(info, key); return data(value) && typeof value.value === 'string' && value.value.length > 0; }\n            var metadata = {\n                stage: stage,\n                kind: kind,\n                code: code,\n                hasResult: resultSeen === true || present(descriptor(payload, 'result')),\n                hasUrl: typeof selectedUrl === 'string' && selectedUrl.length > 0,\n                hasLicense: licenseSeen === true || present(descriptor(payload, 'license')),\n                hasDownloadInfo: info !== null,\n                hasConfigFile: nonempty('configFile'),\n                hasConfigFileV2: nonempty('configFileV2')\n            };\n            if (typeof requireModule !== 'function') return;\n            var registry = requireModule(25);\n            var nativeModule = registry && typeof registry.get === 'function' ? registry.get('RNFSManager') : null;\n            if (!nativeModule || typeof nativeModule.exists !== 'function') return;\n            total += 1; counts[stage] = (counts[stage] || 0) + 1;\n            var promise = nativeModule.exists('/__mi_fitness_biz69__/' + JSON.stringify(metadata));\n            if (promise && typeof promise.then === 'function') promise.then(function () {}, function () {});\n        } catch (ignored) {}\n    };\n})();\n";
    private static final Plan[] PLANS = {
        new Plan(AdaptiveCapabilityProfile.COMMON_362, new String[] {
            "L().awrap(w.UserServerInfo.getInstance().serviceInfo());case 10:return I=te.sent",
            "e.encryptParameters=function(t,n,s,c,o){",
            "catch(n){c.RRLog.error(j,\"Failed to parse response data: \"+h.url+\", error:\",n),t.data=y}",
            "E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(0,w.setServerTimeDiffWithResponse)(t)",
            "s=t.config,p=t.data,y=!1===(null==(n=(h=s).options)?void 0:n.encrypt)?p:(0,v.decryptResponse)(p,null!==(o=h._nonce)&&void 0!==o?o:\"\",null!==(u=h._ssecurity)&&void 0!==u?u:\"\");try{",
            "__r(90);\n__r(1);",
        }, new String[][] {
            {"L().awrap(w.UserServerInfo.getInstance().serviceInfo());case 10:return I=te.sent",
             "L().awrap(w.UserServerInfo.getInstance().serviceInfo());case 10:return I=te.sent,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"SERVICE_READY\",void 0,void 0,false,false,T,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"s=t.config,p=t.data,y=!1===(null==(n=(h=s).options)?void 0:n.encrypt)?p:(0,v.decryptResponse)(p,null!==(o=h._nonce)&&void 0!==o?o:\"\",null!==(u=h._ssecurity)&&void 0!==u?u:\"\");try{",
             "(function(){try{var __mi_cfg67__=Object.getOwnPropertyDescriptor(t,\"config\");if(__mi_cfg67__&&Object.prototype.hasOwnProperty.call(__mi_cfg67__,\"value\")&&typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECRYPT_BEGIN\",void 0,void 0,false,false,__mi_cfg67__.value,false);}catch(__mi_fitness_biz69_ignored__){}})();s=t.config,p=t.data,y=!1===(null==(n=(h=s).options)?void 0:n.encrypt)?p:(0,v.decryptResponse)(p,null!==(o=h._nonce)&&void 0!==o?o:\"\",null!==(u=h._ssecurity)&&void 0!==u?u:\"\");try{(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECRYPT_OK\",y,void 0,false,false,h,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
            {"E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(0,w.setServerTimeDiffWithResponse)(t)",
             "E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"PARSED\",t.data,void 0,false,false,h,false);}catch(__mi_fitness_biz69_ignored__){}})(),(0,w.setServerTimeDiffWithResponse)(t)"},
            {"catch(n){c.RRLog.error(j,\"Failed to parse response data: \"+h.url+\", error:\",n),t.data=y}",
             "catch(n){(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECODE_FALLBACK\",void 0,void 0,false,false,h,false);}catch(__mi_fitness_biz69_ignored__){}})();c.RRLog.error(j,\"Failed to parse response data: \"+h.url+\", error:\",n),t.data=y}"},
            {"__r(90);\n__r(1);",
             "__r(90);\n__r(1);\n(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(__r,\"COMMON_READY\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
        }),
        new Plan("6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899", new String[] {
            "L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent",
            "e.encryptParameters=function(t,n,s,c,o){",
            "catch(n){c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}",
            "E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(0,y.setServerTimeDiffWithResponse)(t)",
            "s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{",
            "__r(90);\n__r(1);",
        }, new String[][] {
            {"L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent",
             "L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"SERVICE_READY\",void 0,void 0,false,false,_,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{",
             "(function(){try{var __mi_cfg67__=Object.getOwnPropertyDescriptor(t,\"config\");if(__mi_cfg67__&&Object.prototype.hasOwnProperty.call(__mi_cfg67__,\"value\")&&typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECRYPT_BEGIN\",void 0,void 0,false,false,__mi_cfg67__.value,false);}catch(__mi_fitness_biz69_ignored__){}})();s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECRYPT_OK\",w,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
            {"E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(0,y.setServerTimeDiffWithResponse)(t)",
             "E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"PARSED\",t.data,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})(),(0,y.setServerTimeDiffWithResponse)(t)"},
            {"catch(n){c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}",
             "catch(n){(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECODE_FALLBACK\",void 0,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})();c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}"},
            {"__r(90);\n__r(1);",
             "__r(90);\n__r(1);\n(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(__r,\"COMMON_READY\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
        }),
        new Plan("c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153", new String[] {
            "if(0===(f=T.sent).code){T.next=11;break}",
            "T.prev=23,T.t0=T.catch(2),this.streamStatus=R.FaceInstallStream.IDLE",
            "v.license&&(y=JSON.parse(v.license),this.license=v.license,this.trialDuration=y.trial_duration,this.sign=v.sign)",
            "c().awrap(o.default.stat(u));case 5:l=f.sent,s.onComplete(u,l.size)",
            "case 11:v=f.result,S.RRLog.info(this.TAG,\"requestDownload\",v)",
            "F=this.supportZip?v.downloadInfo.configFileV2:v.downloadInfo.configFile",
            "this.streamStatus=R.FaceInstallStream.DOWNLOADING,this.doDownload(F,L,s,o)",
            "c.default.startDownload(t,n,{backgroundTimeout:(0,k.matchDownloadTimeout)",
            "if(E.RRLog.info(Se,\"requestDownload isTrial: \"+t),it){R.next=8;break}return Et.current=!1",
            "case 12:v=R.sent,w=v.result,E.RRLog.info(Se,\"requestDownload\",w)",
            "y=Be?w.downloadInfo.configFileV2:w.downloadInfo.configFile",
            "w.license&&(F=JSON.parse(w.license),Ft.current=w.license,yt.current=F.trial_duration,bt.current=w.sign)",
            "R.prev=22,R.t0=R.catch(8),E.RRLog.error(Se,\"requestDownload fail:\",R.t0)",
            "s.default.startDownload(t,n,{backgroundTimeout:(0,D.matchDownloadTimeout)",
            "onComplete:function(t,n){o?dr(t):nr(n),Gt({progress:100,state:te.FaceProgressDialogState.downloading})}",
            "onError:function(t){E.RRLog.error(Se,\"doDownload fail: \"+t)",
            "$n=(0,v.useMemoizedFn)(function(t){return fe().async(function(n){for(;;)switch(n.prev=n.next){case 0:",
            "case 2:if(it){n.next=8;break}return ze.show({title:p.default.trans(\"common.toast.networkUnavailable\")}),an(!1),en(!1),Gt(void 0),n.abrupt(\"return\");case 8:",
        }, new String[][] {
            {"if(0===(f=T.sent).code){T.next=11;break}",
             "(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"RPC_CODE\",T,void 0,false,false,void 0,true);}catch(__mi_fitness_biz69_ignored__){}})();if(0===(f=T.sent).code){T.next=11;break}"},
            {"T.prev=23,T.t0=T.catch(2),this.streamStatus=R.FaceInstallStream.IDLE",
             "T.prev=23,T.t0=T.catch(2),this.streamStatus=R.FaceInstallStream.IDLE,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"RPC_EXCEPTION\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"case 11:v=f.result,S.RRLog.info(this.TAG,\"requestDownload\",v)",
             "case 11:v=f.result,S.RRLog.info(this.TAG,\"requestDownload\",v),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"RESULT_SELECTED\",v,void 0,v!=null,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"F=this.supportZip?v.downloadInfo.configFileV2:v.downloadInfo.configFile",
             "F=this.supportZip?v.downloadInfo.configFileV2:v.downloadInfo.configFile,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"URL_SELECTED\",v,F,v!=null,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"v.license&&(y=JSON.parse(v.license),this.license=v.license,this.trialDuration=y.trial_duration,this.sign=v.sign)",
             "((function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"LICENSE_BEGIN\",v,void 0,v!=null,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),v.license&&(y=JSON.parse(v.license),this.license=v.license,this.trialDuration=y.trial_duration,this.sign=v.sign),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"LICENSE_OK\",v,void 0,v!=null,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})())"},
            {"c.default.startDownload(t,n,{backgroundTimeout:(0,k.matchDownloadTimeout)",
             "(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"FILE_START\",void 0,t,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),c.default.startDownload(t,n,{backgroundTimeout:(0,k.matchDownloadTimeout)"},
            {"if(E.RRLog.info(Se,\"requestDownload isTrial: \"+t),it){R.next=8;break}return Et.current=!1",
             "if(E.RRLog.info(Se,\"requestDownload isTrial: \"+t),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_ENTER\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),it){R.next=8;break}return (function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_OFFLINE\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),Et.current=!1"},
            {"case 12:v=R.sent,w=v.result,E.RRLog.info(Se,\"requestDownload\",w)",
             "case 12:v=R.sent,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_RPC_RETURN\",v,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),w=v.result,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_RESULT\",w,void 0,w!=null,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),E.RRLog.info(Se,\"requestDownload\",w)"},
            {"y=Be?w.downloadInfo.configFileV2:w.downloadInfo.configFile",
             "y=Be?w.downloadInfo.configFileV2:w.downloadInfo.configFile,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_URL\",w,y,w!=null,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"w.license&&(F=JSON.parse(w.license),Ft.current=w.license,yt.current=F.trial_duration,bt.current=w.sign)",
             "((function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_LICENSE_BEGIN\",w,void 0,w!=null,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),w.license&&(F=JSON.parse(w.license),Ft.current=w.license,yt.current=F.trial_duration,bt.current=w.sign),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_LICENSE_OK\",w,void 0,w!=null,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})())"},
            {"R.prev=22,R.t0=R.catch(8),E.RRLog.error(Se,\"requestDownload fail:\",R.t0)",
             "R.prev=22,R.t0=R.catch(8),E.RRLog.error(Se,\"requestDownload fail:\",R.t0),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_RPC_EXCEPTION\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"s.default.startDownload(t,n,{backgroundTimeout:(0,D.matchDownloadTimeout)",
             "(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_FILE_START\",void 0,t,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),s.default.startDownload(t,n,{backgroundTimeout:(0,D.matchDownloadTimeout)"},
            {"onComplete:function(t,n){o?dr(t):nr(n),Gt({progress:100,state:te.FaceProgressDialogState.downloading})}",
             "onComplete:function(t,n){(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_FILE_OK\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})();o?dr(t):nr(n),Gt({progress:100,state:te.FaceProgressDialogState.downloading})}"},
            {"onError:function(t){E.RRLog.error(Se,\"doDownload fail: \"+t)",
             "onError:function(t){(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_FILE_ERROR\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})();E.RRLog.error(Se,\"doDownload fail: \"+t)"},
            {"$n=(0,v.useMemoizedFn)(function(t){return fe().async(function(n){for(;;)switch(n.prev=n.next){case 0:",
             "$n=(0,v.useMemoizedFn)(function(t){return fe().async(function(n){for(;;)switch(n.prev=n.next){case 0:(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_ACTION\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
            {"case 2:if(it){n.next=8;break}return ze.show({title:p.default.trans(\"common.toast.networkUnavailable\")}),an(!1),en(!1),Gt(void 0),n.abrupt(\"return\");case 8:",
             "case 2:if(it){n.next=8;break}return (function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DETAIL_ACTION_OFFLINE\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})(),ze.show({title:p.default.trans(\"common.toast.networkUnavailable\")}),an(!1),en(!1),Gt(void 0),n.abrupt(\"return\");case 8:"},
        }),
        new Plan("5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa", new String[] {
            "L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent",
            "e.encryptParameters=function(t,n,s,c,o){",
            "catch(n){c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}",
            "E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(0,y.setServerTimeDiffWithResponse)(t)",
            "s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{",
            "__r(90);\n__r(1);",
        }, new String[][] {
            {"L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent",
             "L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"SERVICE_READY\",void 0,void 0,false,false,_,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{",
             "(function(){try{var __mi_cfg67__=Object.getOwnPropertyDescriptor(t,\"config\");if(__mi_cfg67__&&Object.prototype.hasOwnProperty.call(__mi_cfg67__,\"value\")&&typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECRYPT_BEGIN\",void 0,void 0,false,false,__mi_cfg67__.value,false);}catch(__mi_fitness_biz69_ignored__){}})();s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECRYPT_OK\",w,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
            {"E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(0,y.setServerTimeDiffWithResponse)(t)",
             "E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"PARSED\",t.data,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})(),(0,y.setServerTimeDiffWithResponse)(t)"},
            {"catch(n){c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}",
             "catch(n){(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECODE_FALLBACK\",void 0,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})();c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}"},
            {"__r(90);\n__r(1);",
             "__r(90);\n__r(1);\n(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(__r,\"COMMON_READY\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
        }),
        new Plan("e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6", new String[] {
            "L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent",
            "e.encryptParameters=function(t,n,s,c,o){",
            "catch(n){c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}",
            "E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(0,y.setServerTimeDiffWithResponse)(t)",
            "s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{",
            "__r(90);\n__r(1);",
        }, new String[][] {
            {"L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent",
             "L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent,(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"SERVICE_READY\",void 0,void 0,false,false,_,false);}catch(__mi_fitness_biz69_ignored__){}})()"},
            {"s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{",
             "(function(){try{var __mi_cfg67__=Object.getOwnPropertyDescriptor(t,\"config\");if(__mi_cfg67__&&Object.prototype.hasOwnProperty.call(__mi_cfg67__,\"value\")&&typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECRYPT_BEGIN\",void 0,void 0,false,false,__mi_cfg67__.value,false);}catch(__mi_fitness_biz69_ignored__){}})();s=t.config,p=t.data,w=!1===(null==(n=(v=s).options)?void 0:n.encrypt)?p:(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:\"\",null!==(u=v._ssecurity)&&void 0!==u?u:\"\");try{(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECRYPT_OK\",w,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
            {"E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(0,y.setServerTimeDiffWithResponse)(t)",
             "E=\"object\"==typeof O?O:JSON.parse(O),t.data=(0,l.convertToCamelCase)(E),(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"PARSED\",t.data,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})(),(0,y.setServerTimeDiffWithResponse)(t)"},
            {"catch(n){c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}",
             "catch(n){(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(r,\"DECODE_FALLBACK\",void 0,void 0,false,false,v,false);}catch(__mi_fitness_biz69_ignored__){}})();c.RRLog.error(k,\"Failed to parse response data: \"+v.url+\", error:\",n),t.data=w}"},
            {"__r(90);\n__r(1);",
             "__r(90);\n__r(1);\n(function(){try{if(typeof __mi_fitness_biz69__===\"function\")__mi_fitness_biz69__(__r,\"COMMON_READY\",void 0,void 0,false,false,void 0,false);}catch(__mi_fitness_biz69_ignored__){}})();"},
        }),
    };

    private DecryptedJsPatcher() {}

    /** All failures preserve the caller's already-protected bytes, never revert to raw input. */
    static String patch(String original, String alreadyPatched, String originalDigest) {
        if (original == null || alreadyPatched == null
                || original.length() > MAX_ORIGINAL_CHARACTERS) return alreadyPatched;
        String planDigest = AdaptiveCapabilityProfile.resolve(original, originalDigest,
                AdaptiveCapabilityProfile.Capability.DECRYPTED_OBSERVER);
        Plan plan = planForDigest(planDigest);
        if (plan == null || alreadyPatched.contains(MARKER)) return alreadyPatched;
        if (!uniqueNonOverlapping(original, plan.required)) return alreadyPatched;
        String transformed = applyExactGroup(alreadyPatched, plan.required, plan.replacements);
        return transformed == null ? alreadyPatched
                : addLoggerKeepingDirectives(transformed) + "\n/*" + MARKER + "*/\n";
    }

    static boolean supportsDigest(String originalDigest) {
        return planForDigest(originalDigest) != null;
    }

    static boolean hasAdaptiveContract(String source) {
        if (source == null || source.length() > MAX_ORIGINAL_CHARACTERS) return false;
        for (Plan plan : PLANS) if (uniqueNonOverlapping(source, plan.required)) return true;
        return false;
    }

    /** Defensive evidence copies for focused JVM fixtures; patch() owns the SHA gate. */
    static String[] requiredAnchorsForDigest(String originalDigest) {
        Plan plan = planForDigest(originalDigest);
        return plan == null ? null : plan.required.clone();
    }

    static String[][] replacementsForDigest(String originalDigest) {
        Plan plan = planForDigest(originalDigest);
        if (plan == null) return null;
        String[][] copy = new String[plan.replacements.length][];
        for (int i = 0; i < copy.length; i++) copy[i] = plan.replacements[i].clone();
        return copy;
    }

    static String loggerSourceForTests() { return LOGGER; }

    static String addLoggerKeepingDirectives(String source) {
        return addLoggerKeepingDirectives(source, LOGGER);
    }

    static String addLoggerKeepingDirectives(String source, String logger) {
        return addLoggerKeepingDirectives(source, logger, true);
    }

    static String addLoggerKeepingDirectives(String source, String logger, boolean legacyLeadingNewline) {
        int cursor = 0, end = 0;
        while (true) {
            int start = skipTrivia(source, cursor);
            if (start >= source.length()) break;
            char quote = source.charAt(start);
            if (quote != '\'' && quote != '"') break;
            int close = start + 1;
            while (close < source.length()) {
                char c = source.charAt(close);
                if (c == '\\') { close += 2; continue; }
                if (c == '\n' || c == '\r') break;
                if (c == quote) break;
                close++;
            }
            if (close >= source.length() || source.charAt(close) != quote) break;
            int next = skipTrivia(source, close + 1);
            if (next < source.length() && source.charAt(next) == ';') {
                end = next + 1; cursor = end; continue;
            }
            boolean newline = source.substring(close + 1, next).indexOf('\n') >= 0
                    || source.substring(close + 1, next).indexOf('\r') >= 0;
            if (next == source.length() || (newline
                    && "([.`?+-*/%|&^,=<>!:".indexOf(source.charAt(next)) < 0)) {
                end = close + 1; cursor = next; continue;
            }
            break;
        }
        return source.substring(0, end) + (end > 0 || legacyLeadingNewline ? "\n" : "")
                + logger + source.substring(end);
    }

    private static int skipTrivia(String source, int start) {
        int at = start;
        while (at < source.length()) {
            char c = source.charAt(at);
            if (Character.isWhitespace(c) || c == '\ufeff') { at++; continue; }
            if (source.startsWith("//", at)) {
                at += 2;
                while (at < source.length() && source.charAt(at) != '\n' && source.charAt(at) != '\r') at++;
                continue;
            }
            if (source.startsWith("/*", at)) {
                int finish = source.indexOf("*/", at + 2);
                if (finish < 0) return source.length();
                at = finish + 2; continue;
            }
            break;
        }
        return at;
    }


    /** Atomic rebuild from existing protected offsets. This helper never redirects a loader. */
    static String applyExactGroup(String alreadyPatched, String[] required, String[][] replacements) {
        if (alreadyPatched == null || !uniqueNonOverlapping(alreadyPatched, required)
                || replacements == null || replacements.length == 0) return null;
        Range[] ranges = new Range[replacements.length];
        for (int i = 0; i < replacements.length; i++) {
            String[] pair = replacements[i];
            if (pair == null || pair.length != 2 || pair[0] == null || pair[0].isEmpty()
                    || pair[1] == null || pair[0].equals(pair[1])) return null;
            boolean known = false;
            for (String anchor : required) if (anchor.equals(pair[0])) { known = true; break; }
            if (!known) return null;
            int at = alreadyPatched.indexOf(pair[0]);
            if (at < 0 || alreadyPatched.indexOf(pair[0], at + 1) >= 0) return null;
            ranges[i] = new Range(at, at + pair[0].length(), pair[1]);
        }
        Arrays.sort(ranges, Comparator.comparingInt(range -> range.start));
        int cursor = 0;
        for (Range range : ranges) {
            if (range.start < cursor) return null;
            cursor = range.end;
        }
        StringBuilder result = new StringBuilder(alreadyPatched.length());
        cursor = 0;
        for (Range range : ranges) {
            result.append(alreadyPatched, cursor, range.start).append(range.replacement);
            cursor = range.end;
        }
        return result.append(alreadyPatched, cursor, alreadyPatched.length()).toString();
    }

    private static boolean uniqueNonOverlapping(String source, String[] required) {
        if (source == null || required == null || required.length == 0) return false;
        Range[] ranges = new Range[required.length];
        for (int i = 0; i < required.length; i++) {
            String anchor = required[i];
            if (anchor == null || anchor.isEmpty()) return false;
            int at = source.indexOf(anchor);
            if (at < 0 || source.indexOf(anchor, at + 1) >= 0) return false;
            ranges[i] = new Range(at, at + anchor.length(), null);
        }
        Arrays.sort(ranges, Comparator.comparingInt(range -> range.start));
        int end = 0;
        for (Range range : ranges) {
            if (range.start < end) return false;
            end = range.end;
        }
        return true;
    }

    private static Plan planForDigest(String digest) {
        for (Plan plan : PLANS) if (plan.digest.equals(digest)) return plan;
        return null;
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            char[] hex = new char[digest.length * 2];
            final char[] alphabet = "0123456789abcdef".toCharArray();
            for (int i = 0; i < digest.length; i++) {
                int b = digest[i] & 0xff;
                hex[i * 2] = alphabet[b >>> 4];
                hex[i * 2 + 1] = alphabet[b & 15];
            }
            return new String(hex);
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private static final class Plan {
        final String digest;
        final String[] required;
        final String[][] replacements;
        Plan(String digest, String[] required, String[][] replacements) {
            this.digest = digest; this.required = required; this.replacements = replacements;
        }
    }

    private static final class Range {
        final int start, end;
        final String replacement;
        Range(int start, int end, String replacement) {
            this.start = start; this.end = end; this.replacement = replacement;
        }
    }
}
