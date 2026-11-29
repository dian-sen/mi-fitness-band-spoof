package io.github.dian_sen.bandspoof;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Exact interactive-callsite model-selection experiment; server outcomes remain authoritative. */
final class DownloadRequestModelPatcher {
    static final String MARKER = "__MI_FITNESS_DOWNLOAD_MODEL72_V1__";
    private static final int MAX_CHARACTERS = 8 * 1024 * 1024;
    private static final Plan[] PLANS = {
        new Plan("c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153", new String[]{
            "h={did:this.did,model:this.model,id:t.id,isTrial:n,albumChildId:this.faceId,promotionId:null==t?void 0:null==(l=t.promotion)?void 0:l.id},T.next=6,G().awrap((0,u.requestDownload)(h));",
            "f={did:null!==(o=null==Ae?void 0:Ae.did)&&void 0!==o?o:\"\",model:null!==(l=null==Ae?void 0:Ae.model)&&void 0!==l?l:\"\",id:He.current,isTrial:t,albumChildId:Ee,promotionId:null==Ve?void 0:null==(u=Ve.promotion)?void 0:u.id},R.next=12,fe().awrap((0,h.requestDownload)(f));"
        }),
        new Plan("3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96", new String[]{
            "h={did:this.did,model:this.model,id:t.id,isTrial:n,albumChildId:this.faceId,promotionId:null==t?void 0:null==(l=t.promotion)?void 0:l.id},T.next=6,G().awrap((0,u.requestDownload)(h));",
            "f={did:null!==(o=null==Oe?void 0:Oe.did)&&void 0!==o?o:\"\",model:null!==(l=null==Oe?void 0:Oe.model)&&void 0!==l?l:\"\",id:qe.current,isTrial:t,albumChildId:Pe,promotionId:null==Ge?void 0:null==(u=Ge.promotion)?void 0:u.id},R.next=12,ve().awrap((0,h.requestDownload)(f));"
        }),
        new Plan("5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622", new String[]{
            "h={did:this.did,model:this.model,id:t.id,isTrial:n,albumChildId:this.faceId,promotionId:null==t?void 0:null==(l=t.promotion)?void 0:l.id},T.next=6,G().awrap((0,u.requestDownload)(h));",
            "f={did:null!==(o=null==Oe?void 0:Oe.did)&&void 0!==o?o:\"\",model:null!==(l=null==Oe?void 0:Oe.model)&&void 0!==l?l:\"\",id:qe.current,isTrial:t,albumChildId:Pe,promotionId:null==Ge?void 0:null==(u=Ge.promotion)?void 0:u.id},R.next=12,ve().awrap((0,h.requestDownload)(f));"
        })
    };

    private DownloadRequestModelPatcher() {}

    static boolean supportsDigest(String digest) { return find(digest) != null; }

    /** Refusal keeps the already protected input, never the unprotected original. */
    static String patch(String original, String alreadyPatched, String originalDigest, ModelPolicy policy) {
        if (original == null || alreadyPatched == null || policy == null || !policy.spoofModel
                || original.length() > MAX_CHARACTERS || alreadyPatched.length() > MAX_CHARACTERS
                || original.contains(MARKER) || alreadyPatched.contains(MARKER)) return alreadyPatched;
        String planDigest = AdaptiveCapabilityProfile.resolve(original, originalDigest,
                AdaptiveCapabilityProfile.Capability.REQUEST_MODEL);
        Plan plan = find(planDigest);
        if (plan == null || !alreadyPatched.contains(DownloadOnlyJsPatcher.MARKER)
                || !alreadyPatched.contains(DialCachePatcher.MARKER)) return alreadyPatched;
        for (String anchor : plan.anchors) {
            int at = original.indexOf(anchor);
            if (at < 0 || original.indexOf(anchor, at + 1) >= 0) return alreadyPatched;
        }
        String result = DownloadOnlyJsPatcher.applyExactGroup(alreadyPatched,
                replacementsForDigest(planDigest, policy));
        return result == null ? alreadyPatched : result + "\n/*" + MARKER + "*/\n";
    }

    /** New arrays each time; the full six-field construction and original continuation stay intact. */
    static String[][] replacementsForDigest(String digest, ModelPolicy policy) {
        Plan plan = find(digest);
        if (plan == null || policy == null || !policy.spoofModel) return null;
        String[][] result = new String[plan.anchors.length][2];
        for (int i = 0; i < plan.anchors.length; i++) {
            String original = plan.anchors[i];
            String variable = i == 0 ? "h" : "f";
            String boundary = i == 0 ? ",T.next=6," : ",R.next=12,";
            int at = original.indexOf(boundary);
            if (at < 0) throw new IllegalStateException("Invalid verified callsite plan");
            String selection = "(\"boolean\"==typeof " + variable + ".isTrial)&&" + variable + ".model===\""
                    + policy.sourceModel + "\"&&(" + variable + "=Object.assign({}," + variable
                    + ",{model:\"" + policy.targetModel + "\"})),";
            result[i][0] = original;
            result[i][1] = original.substring(0, at + 1) + selection + original.substring(at + 1);
        }
        return result;
    }

    private static Plan find(String digest) {
        for (Plan plan : PLANS) if (plan.digest.equals(digest)) return plan;
        return null;
    }

    private static String sha256(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(64);
            for (byte value : bytes) {
                hex.append(Character.forDigit((value >>> 4) & 15, 16));
                hex.append(Character.forDigit(value & 15, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }

    private static final class Plan {
        final String digest;
        final String[] anchors;
        Plan(String digest, String[] anchors) { this.digest = digest; this.anchors = anchors; }
    }
}
