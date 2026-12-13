package io.github.dian_sen.bandspoof;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

/**
 * Immutable capability evidence, independent of the host app's version name/code.
 * Known full SHAs retain their exact legacy plans. A new full SHA is admitted only when every
 * reviewed complete Metro registration (factory, module id and dependency vector) for that
 * capability is byte-identical. The existing patcher still validates every exact edit anchor.
 * There is no minifier guessing, partial-anchor fallback or vendor bundle embedded here.
 */
final class AdaptiveCapabilityProfile {
    static final int MAX_CHARACTERS = 8 * 1024 * 1024;
    enum Capability { DOWNLOAD_ONLY, CACHE_ISOLATION, REQUEST_MODEL, REQUEST_OBSERVER,
        DECRYPTED_OBSERVER, COMMON_CATALOG, DIAL_CATALOG }

    private static final Scope S0 = new Scope("this.upgradeMode=D.default.canUpgrade(n)",
            "7e904a171f3df69363420a605d0e6737cae9efb116846ca9e0e9683a9927ff60", 31939, 1);
    private static final Scope S1 = new Scope("dt=(0,u.useMemoizedFn)(function(n){",
            "5099fb0e1165eaedd7a81fd7f0dac2e907393f0857484e92fbb21ef7661b6f7a", 19940, 1);
    private static final Scope S2 = new Scope("Mt.current=j.default.canUpgrade(Ge)",
            "e23fd27e988668db77780d67e74b793ea8ad54da844eeabf914233c6c4b352cb", 39085, 1);
    private static final Scope S3 = new Scope("this.upgradeMode=D.default.canUpgrade(n)",
            "5dabb2bee5bda7410c8f220163df2b4c0a5ec7f0549966d58d1098dd72037596", 31939, 1);
    private static final Scope S4 = new Scope("dt=(0,u.useMemoizedFn)(function(n){",
            "b05aa713bfe0900a8680778de487c10f2f7b6e6f899b44722420c5575ddde7ca", 19940, 1);
    private static final Scope S5 = new Scope("Mt.current=j.default.canUpgrade(Ge)",
            "6498fb26cdd142679878442989056d9fe104caa2621f7bc2e4e44256bc0030af", 39085, 1);
    private static final Scope S6 = new Scope("this.upgradeMode=D.default.canUpgrade(n)",
            "fa5a35592dd624d9c2cd288f353ab5b7f96b1852adadda6d06805aec1b5ac325", 30352, 1);
    private static final Scope S7 = new Scope("$t=(0,u.useMemoizedFn)(function(n){",
            "8ad6d7152f646f11e4260e6da67d4bd6ed1ca0e670e3e150353e4982813b9c3a", 18597, 1);
    private static final Scope S8 = new Scope("xt.current=N.default.canUpgrade(je)",
            "46317a551ab981cedab3d6285b8da1f763ef5ccea3b5bf696c4b0a6d7f7e150b", 37213, 1);
    private static final Scope S9 = new Scope("this.upgradeMode=D.default.canUpgrade(n)",
            "cad83b7bd4a674aae7bc8013e0c5f8cb12ba04843ac5e234c8203b52ae2f1eb4", 31754, 1);
    private static final Scope S10 = new Scope("ot=(0,u.useMemoizedFn)(function(n){",
            "9c032ef396fccfae6ddb6f04e8a00cd06952d379d92353d1eba6d8cdfd613de3", 18878, 1);
    private static final Scope S11 = new Scope("Rt.current=W.default.canUpgrade(Ve)",
            "7e20fe55a71238724d8f765568839fca16eabe3143ccbd2300e2e36db423e762", 37970, 1);
    private static final Scope S12 = new Scope("h={did:this.did,model:this.model,id:t.id,isTrial:n,albumChildId:this.faceId,promotionId:null==t?void 0:null==(l=t.promotion)?void 0:l.id},T.next=6,G().awrap((0,u.requestDownload)(h));",
            "cad83b7bd4a674aae7bc8013e0c5f8cb12ba04843ac5e234c8203b52ae2f1eb4", 31754, 1);
    private static final Scope S13 = new Scope("f={did:null!==(o=null==Ae?void 0:Ae.did)&&void 0!==o?o:\"\",model:null!==(l=null==Ae?void 0:Ae.model)&&void 0!==l?l:\"\",id:He.current,isTrial:t,albumChildId:Ee,promotionId:null==Ve?void 0:null==(u=Ve.promotion)?void 0:u.id},R.next=12,fe().awrap((0,h.requestDownload)(f));",
            "7e20fe55a71238724d8f765568839fca16eabe3143ccbd2300e2e36db423e762", 37970, 1);
    private static final Scope S14 = new Scope("h={did:this.did,model:this.model,id:t.id,isTrial:n,albumChildId:this.faceId,promotionId:null==t?void 0:null==(l=t.promotion)?void 0:l.id},T.next=6,G().awrap((0,u.requestDownload)(h));",
            "7e904a171f3df69363420a605d0e6737cae9efb116846ca9e0e9683a9927ff60", 31939, 1);
    private static final Scope S15 = new Scope("f={did:null!==(o=null==Oe?void 0:Oe.did)&&void 0!==o?o:\"\",model:null!==(l=null==Oe?void 0:Oe.model)&&void 0!==l?l:\"\",id:qe.current,isTrial:t,albumChildId:Pe,promotionId:null==Ge?void 0:null==(u=Ge.promotion)?void 0:u.id},R.next=12,ve().awrap((0,h.requestDownload)(f));",
            "e23fd27e988668db77780d67e74b793ea8ad54da844eeabf914233c6c4b352cb", 39085, 1);
    private static final Scope S16 = new Scope("h={did:this.did,model:this.model,id:t.id,isTrial:n,albumChildId:this.faceId,promotionId:null==t?void 0:null==(l=t.promotion)?void 0:l.id},T.next=6,G().awrap((0,u.requestDownload)(h));",
            "5dabb2bee5bda7410c8f220163df2b4c0a5ec7f0549966d58d1098dd72037596", 31939, 1);
    private static final Scope S17 = new Scope("f={did:null!==(o=null==Oe?void 0:Oe.did)&&void 0!==o?o:\"\",model:null!==(l=null==Oe?void 0:Oe.model)&&void 0!==l?l:\"\",id:qe.current,isTrial:t,albumChildId:Pe,promotionId:null==Ge?void 0:null==(u=Ge.promotion)?void 0:u.id},R.next=12,ve().awrap((0,h.requestDownload)(f));",
            "6498fb26cdd142679878442989056d9fe104caa2621f7bc2e4e44256bc0030af", 39085, 1);
    private static final Scope S18 = new Scope("L().awrap(y.UserServerInfo.getInstance().serviceInfo());case 10:return F=$.sent",
            "a7c86ef18a99e8de7796d7b2ffe6b7d0e2d345e8a1c85024dfa633b831dd7f57", 16167, 1);
    private static final Scope S19 = new Scope("e.encryptParameters=function(t,n,s,c,o){",
            "a25aaea69c75254e6553934cad57004a7d5b05436163b79b336dc4588467ae72", 2781, 1);
    private static final Scope S20 = new Scope("if(0===(f=T.sent).code){T.next=11;break}",
            "cad83b7bd4a674aae7bc8013e0c5f8cb12ba04843ac5e234c8203b52ae2f1eb4", 31754, 1);
    private static final Scope S21 = new Scope("c().awrap(o.default.stat(u));case 5:l=f.sent,s.onComplete(u,l.size)",
            "9b012284ae7cb1d1b257cc586e86d922081f2f9636e716aabbe2fb7d6d8d2d53", 8308, 1);
    private static final Scope S22 = new Scope("if(E.RRLog.info(Se,\"requestDownload isTrial: \"+t),it){R.next=8;break}return Et.current=!1",
            "7e20fe55a71238724d8f765568839fca16eabe3143ccbd2300e2e36db423e762", 37970, 1);
    private static final Scope S23 = new Scope("OPERATION_STATS:function(t){return\"dial_market_operation_stats_\"+t}",
            "07d4a2f906fed06e85057f8423c648627b0633a4e5d689ecfda293743a2497fa", 17057, 1);
    private static final Scope S24 = new Scope("p.Storage.getValue(\"DIAL_TABS\")",
            "e221b1873607b533c6faaddec75721b5b6cf83378b6dfffc4205f22db2009d9d", 9223, 1);
    private static final Scope S25 = new Scope("OPERATION_STATS:function(t){return\"dial_market_operation_stats_\"+t}",
            "a5514b89cb844acc2d77e87bd59f01993d537b9a3f48aca14b37544122741443", 17056, 1);
    private static final Scope S26 = new Scope("p.Storage.getValue(\"DIAL_TABS\")",
            "599b0d743a5832c39768be662227e0ba21025f8546c34bdbfbbc24e12d56dca9", 9222, 1);
    private static final Scope S27 = new Scope("OPERATION_STATS:function(t){return\"dial_market_operation_stats_\"+t}",
            "3bb58f17d01af393d869b572b811b6519ed73a780601390fbfdb5e0395342d00", 16417, 1);
    private static final Scope S28 = new Scope("p.Storage.getValue(\"DIAL_TABS\")",
            "ae520e64b190dbe988623ee0ab3d2d35a63b256ca588f6b29db250f3626d414c", 9212, 1);
    private static final Scope S29 = new Scope("OPERATION_STATS:function(t){return\"dial_market_operation_stats_\"+t}",
            "242c6796a060d2317010ede7ec4751ae04d88b29c26b72c0d7fd1a3bd3c63688", 16803, 1);
    private static final Scope S30 = new Scope("p.Storage.getValue(\"DIAL_TABS\")",
            "940ea1412973a3b33e21f28062f9b55c5e0a5c40d9a7a181d35e5a7b418f3f7b", 9222, 1);
    private static final Scope S31 = new Scope("C=null!==(n=_.data)&&void 0!==n?n:_.params,S=",
            "a7c86ef18a99e8de7796d7b2ffe6b7d0e2d345e8a1c85024dfa633b831dd7f57", 16167, 1);
    private static final Scope S32 = new Scope("s=r(d[5]),p=t(r(d[6]));function l(t,n)",
            "5cd10adf0c29f0ed69c60de4db3bacb0e05960a0587f0e9648ff6592b653f2db", 16423, 1);
    private static final Scope S33 = new Scope("var D=function(t){return\"dial_market_operation_stats_\"+t},F=function(t){return\"dial_market_watchface_response_sets_\"+t},I=",
            "08d89a8daed4f5977d3983e5098ef6e81c33b716d72acf181e5a12dee2b84d1e", 17453, 1);
    private static final Scope S34 = new Scope("s=r(d[5]),p=t(r(d[6]));function l(t,n)",
            "72eed53cfebe6de7767e0fcc122b108f2630a522d53d4c220250398656f555d1", 16423, 1);
    private static final Scope S35 = new Scope("var D=function(t){return\"dial_market_operation_stats_\"+t},F=function(t){return\"dial_market_watchface_response_sets_\"+t},I=",
            "3f68c2749f84585fea19a341aae8e49b5ae75c25f4a5b084659e1514620619b0", 17621, 1);
    private static final Scope S36 = new Scope("var D=function(t){return\"dial_market_operation_stats_\"+t},F=function(t){return\"dial_market_watchface_response_sets_\"+t},I=",
            "4e2506a9b8a55be214825344bc31fb2504779d78503700692f191925ae33e35f", 17621, 1);

    // Structural plan key: never an unconditional full-source SHA allowance.
    static final String COMMON_362 = "common362-axios1243-v1";
    private static final Scope S37 = new Scope("S=null!==(n=T.data)&&void 0!==n?n:T.params,D=",
            "1c014902d0c060fae1f5d28795243333c47fd274174e2b8f246d81865a67dd65", 16557, 1);
    private static final Scope S38 = new Scope("e.getBindDeviceInfo=function(){",
            "769d623171e218d8822159c1591cc90fd6a9d9d1f894beb3f7bafb9333b914e5", 7636, 1);

    private static final Contract[] CONTRACTS = {
        new Contract(Capability.COMMON_CATALOG, COMMON_362, new Scope[] {S37, S38}),
        new Contract(Capability.DECRYPTED_OBSERVER, COMMON_362, new Scope[] {S37, S38, S19}),
        new Contract(Capability.DOWNLOAD_ONLY, "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96",
                new Scope[] {S0, S1, S2}),
        new Contract(Capability.DOWNLOAD_ONLY, "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622",
                new Scope[] {S3, S4, S5}),
        new Contract(Capability.DOWNLOAD_ONLY, "cfdcc38a3bf4d5d3d228aae065d4e2fae0fd54c017cfa3f22cef00376f6ae181",
                new Scope[] {S6, S7, S8}),
        new Contract(Capability.DOWNLOAD_ONLY, "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
                new Scope[] {S9, S10, S11}),
        new Contract(Capability.REQUEST_MODEL, "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
                new Scope[] {S12, S13}),
        new Contract(Capability.REQUEST_OBSERVER, "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
                new Scope[] {S12, S13}),
        new Contract(Capability.REQUEST_MODEL, "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96",
                new Scope[] {S14, S15}),
        new Contract(Capability.REQUEST_OBSERVER, "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96",
                new Scope[] {S14, S15}),
        new Contract(Capability.REQUEST_MODEL, "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622",
                new Scope[] {S16, S17}),
        new Contract(Capability.REQUEST_OBSERVER, "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622",
                new Scope[] {S16, S17}),
        new Contract(Capability.DECRYPTED_OBSERVER, "6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899",
                new Scope[] {S18, S19}),
        new Contract(Capability.DECRYPTED_OBSERVER, "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
                new Scope[] {S20, S21, S22}),
        new Contract(Capability.DECRYPTED_OBSERVER, "5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa",
                new Scope[] {S18, S19}),
        new Contract(Capability.DECRYPTED_OBSERVER, "e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6",
                new Scope[] {S18, S19}),
        new Contract(Capability.CACHE_ISOLATION, "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96",
                new Scope[] {S23, S24}),
        new Contract(Capability.CACHE_ISOLATION, "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622",
                new Scope[] {S25, S26}),
        new Contract(Capability.CACHE_ISOLATION, "cfdcc38a3bf4d5d3d228aae065d4e2fae0fd54c017cfa3f22cef00376f6ae181",
                new Scope[] {S27, S28}),
        new Contract(Capability.CACHE_ISOLATION, "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
                new Scope[] {S29, S30}),
        new Contract(Capability.COMMON_CATALOG, "e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6",
                new Scope[] {S31}),
        new Contract(Capability.COMMON_CATALOG, "5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa",
                new Scope[] {S31}),
        new Contract(Capability.COMMON_CATALOG, "6cf3289b34d0e6fad3f4b99704ccf3f674d44e4876368566cba84c34770ef899",
                new Scope[] {S31}),
        new Contract(Capability.DIAL_CATALOG, "c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
                new Scope[] {S32, S33}),
        new Contract(Capability.DIAL_CATALOG, "3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96",
                new Scope[] {S34, S35}),
        new Contract(Capability.DIAL_CATALOG, "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622",
                new Scope[] {S32, S36})
    };
    // 3.59.1 COMMON is retained as a full-SHA-only legacy contract: no full fixture was re-audited.
    private static final String LEGACY_COMMON = "33dc558e77900a564081611c57b0801b93a4c1cb63b4ca84ab8fca90af1773bb";

    final String sourceDigest;
    private final Map<Capability,String> plans = new HashMap<>();

    private AdaptiveCapabilityProfile(String digest) { sourceDigest = digest; }

    static AdaptiveCapabilityProfile inspect(String source, String suppliedDigest) {
        AdaptiveCapabilityProfile result = new AdaptiveCapabilityProfile(suppliedDigest);
        if (source == null || source.isEmpty() || source.length() > MAX_CHARACTERS
                || suppliedDigest == null || !suppliedDigest.equals(sha256(source))) return result;
        Map<String, Boolean> verifiedScopes = new HashMap<>();
        MetroIndex index = null;
        for (Capability capability : Capability.values()) {
            // Exact legacy SHA selects its original plan, preserving all known output bytes.
            boolean exact = false;
            for (Contract contract : CONTRACTS) {
                if (contract.capability == capability && contract.digest.equals(suppliedDigest)) {
                    result.plans.put(capability, suppliedDigest); exact = true; break;
                }
            }
            if (exact) continue;
            if (capability == Capability.COMMON_CATALOG && LEGACY_COMMON.equals(suppliedDigest)) {
                result.plans.put(capability, suppliedDigest); continue;
            }
            if (index == null) index = MetroIndex.parse(source);
            if (index == null || !index.valid) continue;
            for (Contract contract : CONTRACTS) {
                if (contract.capability != capability) continue;
                boolean matches = true;
                for (Scope scope : contract.scopes) {
                    String key = scope.digest + ":" + scope.anchor;
                    Boolean valid = verifiedScopes.get(key);
                    if (valid == null) { valid = scope.matches(source, index); verifiedScopes.put(key, valid); }
                    if (!valid) { matches = false; break; }
                }
                if (matches) { result.plans.put(capability, contract.digest); break; }
            }
        }
        // A source advertising both unrelated families is ambiguous. Never choose one by order.
        if (result.has(Capability.DOWNLOAD_ONLY) && result.has(Capability.COMMON_CATALOG)) {
            result.plans.clear();
        }
        return result;
    }

    static String resolve(String source, String suppliedDigest, Capability capability) {
        return inspect(source, suppliedDigest).plan(capability);
    }
    String plan(Capability capability) { return plans.get(capability); }
    boolean has(Capability capability) { return plans.containsKey(capability); }

    static boolean digestMatches(String source, String digest) {
        return source != null && digest != null && digest.equals(sha256(source));
    }
    static String sha256(String source) {
        if (source == null) return "";
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(64);
            for (byte value : bytes) result.append(Character.forDigit((value >>> 4) & 15, 16))
                    .append(Character.forDigit(value & 15, 16));
            return result.toString();
        } catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }

    /** A complete reviewed one-line Metro registration; length and SHA include id and dependencies. */
    private static final class Scope {
        final String anchor, digest;
        final int characters, occurrences;
        Scope(String anchor, String digest, int characters, int occurrences) {
            this.anchor=anchor; this.digest=digest; this.characters=characters; this.occurrences=occurrences;
        }
        boolean matches(String source, MetroIndex index) {
            int at=source.indexOf(anchor), count=0;
            for (int p=at; p>=0; p=source.indexOf(anchor,p+1)) if (++count>occurrences) return false;
            if (count!=occurrences || at<0) return false;
            int start=source.lastIndexOf('\n',at)+1, end=source.indexOf('\n',at);
            if (end<0) end=source.length();
            if (!index.contains(start, end) || end-start!=characters || !source.startsWith("__d(function(",start)
                    || end<3 || !source.substring(end-3,end).equals("]);")) return false;
            return digest.equals(sha256(source.substring(start,end)));
        }
    }

    /**
     * Bounded recognizer for the reviewed Metro form. It accepts only complete top-level
     * __d(function(...){...},id,[dependencies]); registrations and the two audited runtime
     * envelopes. Unknown outer executable statements, unbalanced syntax, duplicate ids,
     * comments/templates hiding a registration and multiline registrations are refused.
     */
    private static final class MetroIndex {
        private static final java.util.regex.Pattern PARAMETERS = java.util.regex.Pattern.compile(
                "__d\\(function\\([A-Za-z_$][A-Za-z0-9_$]*(?:,[A-Za-z_$][A-Za-z0-9_$]*)*\\)\\{");
        private static final String ID = "(?:\\\"di-[0-9]+\\\"|(?:0|[1-9][0-9]*))";
        private static final java.util.regex.Pattern TAIL = java.util.regex.Pattern.compile(
                ",(" + ID + "),\\[(?:" + ID + "(?:," + ID + ")*)?\\]\\);" );
        private static final java.util.regex.Pattern IDS = java.util.regex.Pattern.compile(ID);
        final Map<Integer,Integer> registrations = new HashMap<>();
        final java.util.Set<String> ids = new java.util.HashSet<>();
        boolean valid;

        boolean contains(int start, int end) {
            Integer actual = registrations.get(start);
            return valid && actual != null && actual == end;
        }
        static MetroIndex parse(String source) {
            MetroIndex result = new MetroIndex();
            StringBuilder envelope = new StringBuilder();
            int cursor=0, modules=0;
            while (cursor<source.length()) {
                cursor=trivia(source,cursor,source.length());
                if(cursor<0) return result;
                if(cursor==source.length()) break;
                char first=source.charAt(cursor);
                // A complete directive statement is safe framing; its semantics are retained
                // when a logger is inserted after the entire original directive prologue.
                if(first=='\'' || first=='"') {
                    int end=quoted(source,cursor,source.length(),first);
                    if(end<0) return result;
                    int semicolon=trivia(source,end,source.length());
                    if(semicolon<0) return result;
                    if(semicolon<source.length() && source.charAt(semicolon)==';') {
                        cursor=semicolon+1; continue;
                    }
                    // A quoted expression such as the reviewed globalThis feature check
                    // is executable envelope code, not a directive statement.
                }
                int end=source.indexOf('\n',cursor);
                if(end<0)end=source.length();
                String line=source.substring(cursor,end);
                if(line.startsWith("__d(function(")) {
                    java.util.regex.Matcher head=PARAMETERS.matcher(line);
                    if(!head.lookingAt())return result;
                    int finish=group(line,head.end()-1,line.length(),0);
                    if(finish<0)return result;
                    java.util.regex.Matcher tail=TAIL.matcher(line.substring(finish));
                    if(!tail.matches() || !safeNumericIds(tail.group())
                            || !result.ids.add(tail.group(1)))return result;
                    if(++modules>16384)return result;
                    result.registrations.put(cursor,end);
                } else {
                    if(envelope.length()>0)envelope.append('\n');
                    envelope.append(sha256(line));
                }
                cursor=end;
            }
            String fingerprint=sha256(envelope.toString());
            result.valid=modules>0 && (fingerprint.equals("2fae974d76b49c776597fc711f8c023a615a399857925d3417208b1d091af5de")
                    || fingerprint.equals("9ab5fff02ee95b5d66882aab95c59cd7693b0e13210b7b4699b109d0d2c8a142"));
            return result;
        }
        // Canonical decimal tokens make raw keys identical to JavaScript Number keys.
        // Every numeric id and dependency must also be exactly representable as a Number.
        private static boolean safeNumericIds(String tail) {
            java.util.regex.Matcher ids=IDS.matcher(tail);
            while(ids.find()) {
                String id=ids.group();
                if(id.charAt(0)=='"')continue;
                if(id.length()>16 || (id.length()==16
                        && id.compareTo("9007199254740991")>0))return false;
            }
            return true;
        }
        private static int trivia(String s,int at,int end) {
            while(at<end) {
                char c=s.charAt(at);
                if(Character.isWhitespace(c)||c=='\ufeff'){at++;continue;}
                if(at+1<end&&c=='/'&&s.charAt(at+1)=='/') {
                    int close=s.indexOf('\n',at+2);at=close<0?end:close+1;continue;
                }
                if(at+1<end&&c=='/'&&s.charAt(at+1)=='*') {
                    int close=s.indexOf("*/",at+2);if(close<0||close+2>end)return -1;
                    at=close+2;continue;
                }
                break;
            }
            return at;
        }
        private static int quoted(String s,int at,int end,char quote) {
            for(int i=at+1;i<end;i++) {
                char c=s.charAt(i);
                if(c=='\\'){if(++i>=end)return -1;continue;}
                if(c==quote)return i+1;
                if(c=='\n'||c=='\r')return -1;
            }
            return -1;
        }
        private static int template(String s,int at,int end,int depth) {
            for(int i=at+1;i<end;i++) {
                char c=s.charAt(i);
                if(c=='\\'){if(++i>=end)return -1;continue;}
                if(c=='')return -1;
                if(c=='')return -1;
                if(c==96)return i+1;
                if(c=='$'&&i+1<end&&s.charAt(i+1)=='{') {
                    int next=group(s,i+1,end,depth+1);if(next<0)return -1;i=next-1;
                }
            }
            return -1;
        }
        private static int regex(String s,int at,int end) {
            boolean bracket=false;
            for(int i=at+1;i<end;i++) {
                char c=s.charAt(i);
                if(c=='\\'){if(++i>=end)return -1;continue;}
                if(c=='\n'||c=='\r')return -1;
                if(c=='[')bracket=true;else if(c==']')bracket=false;
                else if(c=='/'&&!bracket) {
                    i++;while(i<end&&Character.isLetter(s.charAt(i)))i++;return i;
                }
            }
            return -1;
        }
        private static int group(String s,int at,int end,int depth) {
            if(depth>256||at>=end)return -1;
            char open=s.charAt(at),close=open=='{'?'}':open=='('?')':']';
            boolean operand=true;
            for(int i=at+1;i<end;) {
                char c=s.charAt(i);
                if(Character.isWhitespace(c)){i++;continue;}
                if(c==close)return i+1;
                if(c==')'||c==']'||c=='}')return -1;
                if(c=='\''||c=='"') {
                    i=quoted(s,i,end,c);if(i<0)return -1;operand=false;continue;
                }
                if(c==96){i=template(s,i,end,depth+1);if(i<0)return -1;operand=false;continue;}
                if(c=='('||c=='['||c=='{') {
                    i=group(s,i,end,depth+1);if(i<0)return -1;operand=false;continue;
                }
                if(c=='/') {
                    if(i+1<end&&(s.charAt(i+1)=='/'||s.charAt(i+1)=='*')) {
                        int next=trivia(s,i,end);if(next<0||next==i)return -1;i=next;continue;
                    }
                    if(operand){i=regex(s,i,end);if(i<0)return -1;operand=false;}
                    else {i+=(i+1<end&&s.charAt(i+1)=='=')?2:1;operand=true;}
                    continue;
                }
                if(Character.isJavaIdentifierStart(c)||c=='$') {
                    int start=i++;while(i<end&&(Character.isJavaIdentifierPart(s.charAt(i))||s.charAt(i)=='$'))i++;
                    String word=s.substring(start,i);
                    operand=word.equals("return")||word.equals("throw")||word.equals("case")
                            ||word.equals("delete")||word.equals("void")||word.equals("typeof")
                            ||word.equals("new")||word.equals("in")||word.equals("instanceof")
                            ||word.equals("yield")||word.equals("await")||word.equals("else")||word.equals("do");
                    continue;
                }
                if(Character.isDigit(c)) {
                    i++;while(i<end&&(Character.isLetterOrDigit(s.charAt(i))||s.charAt(i)=='.'||s.charAt(i)=='_'))i++;
                    operand=false;continue;
                }
                if(c==';'||c==','||c==':'||c=='?'||c=='='||c=='!'||c=='~'||c=='+'||c=='-'
                        ||c=='*'||c=='%'||c=='&'||c=='|'||c=='^'||c=='<'||c=='>') {operand=true;i++;continue;}
                if(c=='.'){operand=false;i++;continue;}
                return -1;
            }
            return -1;
        }
    }

    private static final class Contract {
        final Capability capability; final String digest; final Scope[] scopes;
        Contract(Capability capability, String digest, Scope[] scopes) {
            this.capability=capability; this.digest=digest; this.scopes=scopes;
        }
    }
}
