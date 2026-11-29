package io.github.dian_sen.bandspoof;

/** Exact homepage-cache isolation for the inspected dial 11.314.17 script only. */
final class DialCachePatcher {
    static final String MARKER = "__MI_FITNESS_CATALOG_CACHE_V1__";
    private static final String STATS = "OPERATION_STATS:function(t){return\"dial_market_operation_stats_\"+t}";
    private static final String FEED = "WATCHFACE_RESPONSE_SETS:function(n){return\"dial_market_watchface_response_sets_\"+n+\"-\"+t}";
    private static final String GET_TABS = "p.Storage.getValue(\"DIAL_TABS\")";
    private static final String SET_TABS = "p.Storage.setValue(\"DIAL_TABS\",";

    /** Production entry: verify the original scopes before touching an already-protected copy. */
    static String patch(String original, String protectedSource, String digest, ModelPolicy policy) {
        if (AdaptiveCapabilityProfile.resolve(original, digest,
                AdaptiveCapabilityProfile.Capability.CACHE_ISOLATION) == null) return null;
        return patch(protectedSource, policy);
    }

    static String patch(String original, ModelPolicy policy) {
        if (original == null || policy == null || !policy.spoofModel || original.contains(MARKER)
                || count(original, STATS) != 1 || count(original, FEED) != 1
                || count(original, GET_TABS) != 1 || count(original, SET_TABS) != 2) return null;
        // Distinct source/target pairs get separate caches; the genuine device's cache is preserved.
        String suffix = "__mfc_" + policy.sourceModel + "__" + policy.targetModel;
        String statsKey = "\"dial_market_operation_stats_\"+t";
        String feedKey = "\"dial_market_watchface_response_sets_\"+n+\"-\"+t";
        String tabsKey = "/*" + MARKER + "*/(\"DIAL_TABS" + suffix
                + "__\"+(j&&typeof j.model==='string'?j.model:'unknown'))";
        // The memoized key functions must not capture the initial (often null) device state.
        // Stats/feed retain the original device ID; tabs additionally include the actual model.
        return original.replace(STATS, "OPERATION_STATS:function(t){return(" + statsKey
                        + ")+\"" + suffix + "\"}")
                .replace(FEED, "WATCHFACE_RESPONSE_SETS:function(n){return(" + feedKey
                        + ")+\"" + suffix + "\"}")
                .replace(GET_TABS, "p.Storage.getValue(" + tabsKey + ")")
                .replace(SET_TABS, "p.Storage.setValue(" + tabsKey + ",");
    }

    static boolean hasAdaptiveContract(String original) {
        return original != null && count(original, STATS) == 1 && count(original, FEED) == 1
                && count(original, GET_TABS) == 1 && count(original, SET_TABS) == 2;
    }

    private static int count(String text, String needle) {
        int result = 0;
        for (int at = 0; (at = text.indexOf(needle, at)) >= 0; at += needle.length()) result++;
        return result;
    }

    private DialCachePatcher() {}
}
