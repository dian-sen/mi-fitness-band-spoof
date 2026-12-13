package io.github.dian_sen.bandspoof;

/** Model-only compatibility for the reviewed COMMON 3.62 request/encryption contract. */
final class CommonDownloadModelPatcher {
    static final String MARKER = "__MI_FITNESS_COMMON_DOWNLOAD_MODEL80_V1__";
    private static final String ROUTE = "/ops/v1/paidwatchface/download";

    private CommonDownloadModelPatcher() {}

    /** No full-SHA shortcut: all five complete registrations must retain their reviewed bytes. */
    static boolean supportsSource(String source, String digest) {
        if (!AdaptiveCapabilityProfile.COMMON_362.equals(AdaptiveCapabilityProfile.resolve(
                source, digest, AdaptiveCapabilityProfile.Capability.DECRYPTED_OBSERVER))) return false;
        return reviewed(source, "e.toSnakeCase=e.toCamelCase=e.convertToSnakeCase=e.convertToCamelCase=void 0;",
                1244, 738, "8f7627324813c836314549c6e137ff7008239c19a9121d5686fa761088d6754b")
                && reviewed(source, "e.normalizePrecisionSafeFields=function(t){", 1245, 1591,
                "b182e17d712339614e793b2467204c717f43bbd95e1560b4dfc80151746714a6");
    }

    private static boolean reviewed(String source, String anchor, int id, int length, String digest) {
        int at = source.indexOf(anchor);
        if (at < 0 || source.indexOf(anchor, at + 1) >= 0) return false;
        int start = source.lastIndexOf('\n', at) + 1, end = source.indexOf('\n', at);
        if (end < 0) end = source.length();
        if (end - start != length || !source.startsWith("__d(function(", start)) return false;
        String registration = source.substring(start, end);
        return registration.contains("}," + id + ",[") && registration.endsWith("]);")
                && digest.equals(AdaptiveCapabilityProfile.sha256(registration));
    }

    /** Apply after the original data ?? params selection; never change request identity or authorization. */
    static String expression(ModelPolicy policy, String payload, String request) {
        if (policy == null || !policy.spoofModel) return payload;
        // Read only own data descriptors. Opaque/accessor inputs retain the original path and exceptions.
        return "/*" + MARKER + "*/(function(payload,request){try{"
                + "function own(o,k){var d=o&&Object.getOwnPropertyDescriptor(o,k);"
                + "return d&&Object.prototype.hasOwnProperty.call(d,'value')?d:null;}"
                + "if(!payload||typeof payload!=='object'||Array.isArray(payload))return payload;"
                + "var proto=Object.getPrototypeOf(payload);if(proto!==Object.prototype&&proto!==null)return payload;"
                + "var url=own(request,'url'),method=own(request,'method'),options=own(request,'options');"
                + "if(!url||url.value!=='" + ROUTE + "'||!method||"
                + "['get','GET','post','POST'].indexOf(method.value)===-1||!options)return payload;"
                + "var host=own(options.value,'hostType'),model=own(payload,'model'),trial=own(payload,'isTrial');"
                + "if(!host||host.value!=='Watch'||!model||!model.enumerable||model.value!=='"
                + policy.sourceModel + "'||!trial||!trial.enumerable||typeof trial.value!=='boolean')return payload;"
                + "var descriptors=Object.getOwnPropertyDescriptors(payload),keys=Object.keys(descriptors);"
                + "for(var i=0;i<keys.length;i++)if(!Object.prototype.hasOwnProperty.call(descriptors[keys[i]],'value'))return payload;"
                + "descriptors.model.value='" + policy.targetModel + "';return Object.create(proto,descriptors);"
                + "}catch(ignored){return payload;}})(" + payload + "," + request + ")";
    }
}
