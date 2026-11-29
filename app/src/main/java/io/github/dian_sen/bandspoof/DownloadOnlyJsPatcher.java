package io.github.dian_sen.bandspoof;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Exact, all-or-nothing download-only terminals for the four inspected dial bundles.
 * Never changes HTTP, purchase/trial fields, authorization results, or license/signature data.
 * The original input is returned to the loader by the caller whenever this class returns null.
 */
final class DownloadOnlyJsPatcher {
    static final String MARKER = "__MI_FITNESS_DOWNLOAD_ONLY_V1__";
    private static final int MAX_CHARACTERS = 8 * 1024 * 1024;
    private static final Plan[] PLANS = {
        new Plan("3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96", new String[][] {
            // global-download-mode; original L183:C10828.
            {"this.upgradeMode=D.default.canUpgrade(n)",
             "this.upgradeMode=\"DOWNLOAD_ONLY\",this.autoInstall=!1"},
            // global-bin-and-zip-terminal; original L183:C19259.
            {"this.controller.findFile(this.faceId,this.fileHash,function(t,o){",
             "this.controller.findFile(this.faceId,this.fileHash,function(t,o){if(\"DOWNLOAD_ONLY\"===s.upgradeMode&&(t||o)){s.streamStatus=_.FaceInstallStream.IDLE;s.progress={progress:0,state:\"idle\"};s.emitter&&s.emitter.emit(_.FaceInstallStream.FINISHED,{faceId:s.faceId,__bsDownloadOnly:!0,path:t||o});return;}"},
            // global-truthful-finished-handler; original L627:C15781.
            {"dt=(0,u.useMemoizedFn)(function(n){",
             "dt=(0,u.useMemoizedFn)(function(n){if(n&&n.__bsDownloadOnly){if(n.faceId===t){qe({progress:0,state:\"idle\"});B.show({title:\"\\u8d44\\u6e90\\u5df2\\u4e0b\\u8f7d\\uff0c\\u672a\\u4f20\\u8f93\\u6216\\u5b89\\u88c5\\u5230\\u624b\\u73af\"});}return;}"},
            // local-download-mode; original L711:C15216.
            {"Mt.current=j.default.canUpgrade(Ge)",
             "Mt.current=\"DOWNLOAD_ONLY\""},
            // local-bin-and-zip-terminal; original L711:C17665.
            {"_t.findFile(Pe,null!==(n=null==Ye?void 0:Ye.fileHash)&&void 0!==n?n:\"\",function(t,n){",
             "_t.findFile(Pe,null!==(n=null==Ye?void 0:Ye.fileHash)&&void 0!==n?n:\"\",function(t,n){if(\"DOWNLOAD_ONLY\"===Mt.current&&(t||n)){Rt.current=!1;an(!1);Kt(void 0);Ce.show({title:\"\\u8d44\\u6e90\\u5df2\\u4e0b\\u8f7d\\uff0c\\u672a\\u4f20\\u8f93\\u6216\\u5b89\\u88c5\\u5230\\u624b\\u73af\"});return;}"},
        }),
        new Plan("5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622", new String[][] {
            // Builtin dial 11.301.23 from com.mi.health 3.61.0/361000.
            // global-download-mode; original L182:C10828.
            {"this.upgradeMode=D.default.canUpgrade(n)",
             "this.upgradeMode=\"DOWNLOAD_ONLY\",this.autoInstall=!1"},
            // global-bin-and-zip-terminal; original L182:C19259.
            {"this.controller.findFile(this.faceId,this.fileHash,function(t,o){",
             "this.controller.findFile(this.faceId,this.fileHash,function(t,o){if(\"DOWNLOAD_ONLY\"===s.upgradeMode&&(t||o)){s.streamStatus=_.FaceInstallStream.IDLE;s.progress={progress:0,state:\"idle\"};s.emitter&&s.emitter.emit(_.FaceInstallStream.FINISHED,{faceId:s.faceId,__bsDownloadOnly:!0,path:t||o});return;}"},
            // global-truthful-finished-handler; original L620:C15781.
            {"dt=(0,u.useMemoizedFn)(function(n){",
             "dt=(0,u.useMemoizedFn)(function(n){if(n&&n.__bsDownloadOnly){if(n.faceId===t){qe({progress:0,state:\"idle\"});B.show({title:\"\\u8d44\\u6e90\\u5df2\\u4e0b\\u8f7d\\uff0c\\u672a\\u4f20\\u8f93\\u6216\\u5b89\\u88c5\\u5230\\u624b\\u73af\"});}return;}"},
            // local-download-mode; original L704:C15216.
            {"Mt.current=j.default.canUpgrade(Ge)",
             "Mt.current=\"DOWNLOAD_ONLY\""},
            // local-bin-and-zip-terminal; original L704:C17665.
            {"_t.findFile(Pe,null!==(n=null==Ye?void 0:Ye.fileHash)&&void 0!==n?n:\"\",function(t,n){",
             "_t.findFile(Pe,null!==(n=null==Ye?void 0:Ye.fileHash)&&void 0!==n?n:\"\",function(t,n){if(\"DOWNLOAD_ONLY\"===Mt.current&&(t||n)){Rt.current=!1;an(!1);Kt(void 0);Ce.show({title:\"\\u8d44\\u6e90\\u5df2\\u4e0b\\u8f7d\\uff0c\\u672a\\u4f20\\u8f93\\u6216\\u5b89\\u88c5\\u5230\\u624b\\u73af\"});return;}"},
        }),
        new Plan("cfdcc38a3bf4d5d3d228aae065d4e2fae0fd54c017cfa3f22cef00376f6ae181", new String[][] {
            // global-download-mode; original L182:C10703.
            {"this.upgradeMode=D.default.canUpgrade(n)",
             "this.upgradeMode=\"DOWNLOAD_ONLY\",this.autoInstall=!1"},
            // global-bin-and-zip-terminal; original L182:C18478.
            {"this.controller.findFile(this.faceId,this.fileHash,function(t,o){",
             "this.controller.findFile(this.faceId,this.fileHash,function(t,o){if(\"DOWNLOAD_ONLY\"===s.upgradeMode&&(t||o)){s.streamStatus=R.FaceInstallStream.IDLE;s.progress={progress:0,state:\"idle\"};s.emitter&&s.emitter.emit(R.FaceInstallStream.FINISHED,{faceId:s.faceId,__bsDownloadOnly:!0,path:t||o});return;}"},
            // global-truthful-finished-handler; original L571:C15220.
            {"$t=(0,u.useMemoizedFn)(function(n){",
             "$t=(0,u.useMemoizedFn)(function(n){if(n&&n.__bsDownloadOnly){if(n.faceId===t){Ot({progress:0,state:\"idle\"});z.show({title:\"\\u8d44\\u6e90\\u5df2\\u4e0b\\u8f7d\\uff0c\\u672a\\u4f20\\u8f93\\u6216\\u5b89\\u88c5\\u5230\\u624b\\u73af\"});}return;}"},
            // local-download-mode; original L619:C14944.
            {"xt.current=N.default.canUpgrade(je)",
             "xt.current=\"DOWNLOAD_ONLY\""},
            // local-bin-and-zip-terminal; original L619:C17178.
            {"bt.findFile(be,null!==(n=null==He?void 0:He.fileHash)&&void 0!==n?n:\"\",function(t,n){",
             "bt.findFile(be,null!==(n=null==He?void 0:He.fileHash)&&void 0!==n?n:\"\",function(t,n){if(\"DOWNLOAD_ONLY\"===xt.current&&(t||n)){yt.current=!1;Kt(!1);jt(void 0);De.show({title:\"\\u8d44\\u6e90\\u5df2\\u4e0b\\u8f7d\\uff0c\\u672a\\u4f20\\u8f93\\u6216\\u5b89\\u88c5\\u5230\\u624b\\u73af\"});return;}"},
        }),
        new Plan("c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153", new String[][] {
            // global-download-mode; original L182:C10828.
            {"this.upgradeMode=D.default.canUpgrade(n)",
             "this.upgradeMode=\"DOWNLOAD_ONLY\",this.autoInstall=!1"},
            // global-bin-and-zip-terminal; original L182:C19259.
            {"this.controller.findFile(this.faceId,this.fileHash,function(t,o){",
             "this.controller.findFile(this.faceId,this.fileHash,function(t,o){if(\"DOWNLOAD_ONLY\"===s.upgradeMode&&(t||o)){s.streamStatus=R.FaceInstallStream.IDLE;s.progress={progress:0,state:\"idle\"};s.emitter&&s.emitter.emit(R.FaceInstallStream.FINISHED,{faceId:s.faceId,__bsDownloadOnly:!0,path:t||o});return;}"},
            // global-truthful-finished-handler; original L585:C15482.
            {"ot=(0,u.useMemoizedFn)(function(n){",
             "ot=(0,u.useMemoizedFn)(function(n){if(n&&n.__bsDownloadOnly){if(n.faceId===t){We({progress:0,state:\"idle\"});W.show({title:\"\\u8d44\\u6e90\\u5df2\\u4e0b\\u8f7d\\uff0c\\u672a\\u4f20\\u8f93\\u6216\\u5b89\\u88c5\\u5230\\u624b\\u73af\"});}return;}"},
            // local-download-mode; original L657:C14989.
            {"Rt.current=W.default.canUpgrade(Ve)",
             "Rt.current=\"DOWNLOAD_ONLY\""},
            // local-bin-and-zip-terminal; original L657:C17332.
            {"Lt.findFile(Ee,null!==(n=null==qe?void 0:qe.fileHash)&&void 0!==n?n:\"\",function(t,n){",
             "Lt.findFile(Ee,null!==(n=null==qe?void 0:qe.fileHash)&&void 0!==n?n:\"\",function(t,n){if(\"DOWNLOAD_ONLY\"===Rt.current&&(t||n)){Et.current=!1;en(!1);Gt(void 0);ze.show({title:\"\\u8d44\\u6e90\\u5df2\\u4e0b\\u8f7d\\uff0c\\u672a\\u4f20\\u8f93\\u6216\\u5b89\\u88c5\\u5230\\u624b\\u73af\"});return;}"},
        }),
    };

    /** Null means disabled, unknown hash, or incomplete/ambiguous evidence: do not redirect. */
    static String patch(String original, ModelPolicy policy) {
        if (original == null || policy == null || !policy.enabled
                || original.length() > MAX_CHARACTERS || original.contains(MARKER)) return null;
        String digest = sha256(original);
        Plan plan = planForDigest(digest);
        if (plan == null) plan = planForAdaptive(original, digest);
        if (plan == null) return null;
        String patched = applyExactGroup(original, plan.replacements);
        return patched == null ? null : patched + "\n/*" + MARKER + "*/\n";
    }

    static boolean supportsDigest(String digest) {
        return planForDigest(digest) != null;
    }

    /** Full-scope evidence for a source whose outer bundle SHA is not in the legacy table. */
    static boolean supportsSource(String source, String digest) {
        if (source == null || digest == null || source.length() > MAX_CHARACTERS
                || !digest.equals(sha256(source))) return false;
        return planForDigest(digest) != null || planForAdaptive(source, digest) != null;
    }

    static boolean hasAdaptiveContract(String source) {
        return source != null && planForAdaptive(source, sha256(source)) != null;
    }

    /** Read-only evidence copy, also used by small JVM fixtures without third-party bundles. */
    static String[][] replacementsForDigest(String digest) {
        Plan plan = planForDigest(digest);
        if (plan == null) return null;
        String[][] copy = new String[plan.replacements.length][];
        for (int i = 0; i < copy.length; i++) copy[i] = plan.replacements[i].clone();
        return copy;
    }

    /**
     * Validates every old anchor on the original before creating any result. Rebuilds from
     * original offsets, rather than cascading String.replace into earlier inserted code.
     * Package-private only for pure JVM fixture verification; patch() owns the full hash gate.
     */
    static String applyExactGroup(String original, String[][] replacements) {
        if (original == null || replacements == null || replacements.length == 0) return null;
        Range[] ranges = new Range[replacements.length];
        for (int i = 0; i < replacements.length; i++) {
            String[] replacement = replacements[i];
            if (replacement == null || replacement.length != 2 || replacement[0] == null
                    || replacement[0].isEmpty() || replacement[1] == null
                    || replacement[0].equals(replacement[1])) return null;
            String old = replacement[0];
            int start = original.indexOf(old);
            // +1 rejects overlapping duplicate occurrences as well as ordinary duplicates.
            if (start < 0 || original.indexOf(old, start + 1) >= 0) return null;
            ranges[i] = new Range(start, start + old.length(), replacement[1]);
        }
        Arrays.sort(ranges, Comparator.comparingInt(range -> range.start));
        int cursor = 0;
        for (Range range : ranges) {
            if (range.start < cursor) return null;
            cursor = range.end;
        }
        StringBuilder result = new StringBuilder(original.length());
        cursor = 0;
        for (Range range : ranges) {
            result.append(original, cursor, range.start).append(range.replacement);
            cursor = range.end;
        }
        return result.append(original, cursor, original.length()).toString();
    }

    private static Plan planForDigest(String digest) {
        if (digest == null) return null;
        for (Plan plan : PLANS) if (plan.digest.equals(digest)) return plan;
        return null;
    }

    private static Plan planForAdaptive(String source, String digest) {
        return planForDigest(AdaptiveCapabilityProfile.resolve(source, digest,
                AdaptiveCapabilityProfile.Capability.DOWNLOAD_ONLY));
    }

    private static String sha256(String original) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(original.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(64);
            for (byte value : digest) {
                hex.append(Character.forDigit((value >>> 4) & 15, 16));
                hex.append(Character.forDigit(value & 15, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 unavailable", impossible);
        }
    }

    private static final class Plan {
        final String digest;
        final String[][] replacements;

        Plan(String digest, String[][] replacements) {
            this.digest = digest;
            this.replacements = replacements;
        }
    }

    private static final class Range {
        final int start;
        final int end;
        final String replacement;

        Range(int start, int end, String replacement) {
            this.start = start;
            this.end = end;
            this.replacement = replacement;
        }
    }

    private DownloadOnlyJsPatcher() {}
}
