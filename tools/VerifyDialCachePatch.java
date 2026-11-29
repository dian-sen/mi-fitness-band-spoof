package io.github.mifitness.bandspoof;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Offline fixture validation. Never included in the module's runtime source set. */
public final class VerifyDialCachePatch {
    public static void main(String[] args) throws Exception {
        if (args.length != 2 && args.length != 4) {
            throw new IllegalArgumentException("original-dial output-dial [source-model target-model]");
        }
        byte[] bytes = Files.readAllBytes(Path.of(args[0]));
        String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        if (!digest.equals("3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96")) {
            throw new IllegalStateException("Unexpected fixture digest");
        }
        String original = new String(bytes, StandardCharsets.UTF_8);
        ModelPolicy policy = new ModelPolicy(true, args.length == 4 ? args[2] : "model.source",
                args.length == 4 ? args[3] : "model.target");
        if (!policy.enabled) throw new IllegalArgumentException("Invalid model pair");
        String patched = DialCachePatcher.patch(original, policy);
        if (patched == null) throw new IllegalStateException("Dial rejected");
        if (DialCachePatcher.patch(original, ModelPolicy.DISABLED) != null
                || DialCachePatcher.patch(patched, policy) != null
                || DialCachePatcher.patch(original + "p.Storage.getValue(\"DIAL_TABS\")", policy) != null) {
            throw new IllegalStateException("Dial rejection checks failed");
        }
        Files.writeString(Path.of(args[1]), patched, StandardCharsets.UTF_8);
        System.out.println("Verified dial cache fixture emitted; disabled/repeated/ambiguous patch rejected.");
    }
}
