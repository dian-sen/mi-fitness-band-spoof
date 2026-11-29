package io.github.dian_sen.bandspoof;

/** Exact, pre-encryption Axios catalog substitution for inspected common bundles only. */
final class JsBundlePatcher {
    static final String ANCHOR = "C=null!==(n=_.data)&&void 0!==n?n:_.params,S=";
    static final String MARKER = "__MI_FITNESS_CATALOG_DETAIL_V2__";
    static final String[] CATALOG_ROUTES = {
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
            "/ops/v1/paidwatchface/list",
            "/ops/v1/paidwatchface/v4/list",
            "/ops/v1/paidwatchface/operation/list",
            "/ops/v1/paidwatchface/tab/all"
    };

    static boolean hasAdaptiveContract(String original) {
        return original != null && count(original, ANCHOR) == 1
                && count(original, "AxiosRequest") == 1
                && count(original, "_.interceptors.request.use(function(t)") == 1
                && count(original, "encryptParameters") == 1
                && count(original, "t.watch=\"Watch\"") == 1;
    }

    static boolean supportsSource(String original, String digest) {
        return AdaptiveCapabilityProfile.resolve(original, digest,
                AdaptiveCapabilityProfile.Capability.COMMON_CATALOG) != null;
    }

    private static int count(String source, String needle) {
        int count = 0;
        for (int at = 0; (at = source.indexOf(needle, at)) >= 0; at += needle.length()) count++;
        return count;
    }

    private JsBundlePatcher() {}

    /** Null means keep the original bundle; no fuzzy matching or broad replacements. */
    /** Production entry: either exact legacy SHA or an exact complete Axios Metro registration. */
    static String patch(String original, String digest, ModelPolicy policy) {
        if (AdaptiveCapabilityProfile.resolve(original, digest,
                AdaptiveCapabilityProfile.Capability.COMMON_CATALOG) == null) return null;
        return patch(original, policy);
    }

    static String patch(String original, ModelPolicy policy) {
        if (original == null || policy == null || !policy.spoofModel || original.contains(MARKER)
                || !original.contains("AxiosRequest")
                || !original.contains("_.interceptors.request.use(function(t)")
                || !original.contains("encryptParameters")
                || !original.contains("t.watch=\"Watch\"")) return null;
        int start = original.indexOf(ANCHOR);
        if (start < 0 || original.indexOf(ANCHOR, start + ANCHOR.length()) >= 0) return null;
        String replacement = ANCHOR.substring(0, ANCHOR.length() - 2)
                + "C=" + expression(policy) + ",S=";
        return original.substring(0, start) + replacement
                + original.substring(start + ANCHOR.length());
    }

    static String expression(ModelPolicy policy) {
        StringBuilder routes = new StringBuilder("[");
        for (int i = 0; i < CATALOG_ROUTES.length; i++) {
            if (i != 0) routes.append(',');
            routes.append('"').append(CATALOG_ROUTES[i]).append('"');
        }
        routes.append(']');
        // ModelPolicy accepts no quotes, slashes, backslashes or other JS syntax.
        return "/*" + MARKER + "*/(C&&typeof C==='object'&&!Array.isArray(C)"
                + "&&Object.prototype.hasOwnProperty.call(C,'model')"
                + "&&C.model===\"" + policy.sourceModel + "\""
                + "&&_.options&&_.options.hostType==='Watch'"
                + "&&(_.method==='get'||_.method==='post'||_.method==='GET'||_.method==='POST')"
                + "&&" + routes + ".indexOf(_.url)!==-1"
                + "&&(['/ops/v1/mall/watchface/detail','/ops/v1/mall/v4/watchface/detail',"
                + "'/ops/v1/mall/v4/watchface/extend/info'].indexOf(_.url)===-1"
                + "||_.method==='get'||_.method==='GET')"
                + "?(function(payload,path){var out=Object.assign({},payload,{model:\""
                + policy.targetModel + "\"});try{if(typeof nativeLoggingHook==='function'){"
                + "nativeLoggingHook('MiFitnessCatalogModel: JS catalog model replaced: '+path,1);"
                + "}}catch(ignored){}return out;})(C,_.url):C)";
    }
}
