package io.github.mifitness.bandspoof;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Offline validator driver; does not belong to the Android application's source set. */
public final class VerifyJsPatch {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("input-bundle output-js");
        String original = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8);
        ModelPolicy policy = new ModelPolicy(true, "model.source", "model.target");
        String patched = JsBundlePatcher.patch(original, policy);
        if (patched == null) throw new IllegalStateException("Bundle rejected");
        Path output = Path.of(args[1]);
        Files.writeString(output, patched, StandardCharsets.UTF_8);
        Files.writeString(Path.of(args[1] + ".expression.js"),
                JsBundlePatcher.expression(policy), StandardCharsets.UTF_8);
        Files.writeString(Path.of(args[1] + ".expression.js.routes.json"),
                "[\"" + String.join("\",\"", JsBundlePatcher.CATALOG_ROUTES) + "\"]", StandardCharsets.UTF_8);
        System.out.println("Patched fixture; original preserved. Output bytes: " + Files.size(output));
    }
}
