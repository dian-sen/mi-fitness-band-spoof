package io.github.mifitness.bandspoof;

import java.util.regex.Pattern;

/** Pure immutable policy: protection can remain enabled without changing a model. */
final class ModelPolicy {
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,95}");
    static final ModelPolicy DISABLED = new ModelPolicy(false, "", "");

    final boolean enabled;
    final boolean spoofModel;
    final String sourceModel;
    final String targetModel;

    ModelPolicy(boolean enabled, String sourceModel, String targetModel) {
        this.sourceModel = sourceModel == null ? "" : sourceModel;
        this.targetModel = targetModel == null ? "" : targetModel;
        this.enabled = enabled && isValidToken(this.sourceModel) && isValidToken(this.targetModel);
        this.spoofModel = this.enabled && !this.sourceModel.equals(this.targetModel);
    }

    static boolean isValidToken(String token) {
        return token != null && TOKEN.matcher(token).matches();
    }

    String replacementFor(String actualModel) {
        return spoofModel && sourceModel.equals(actualModel) ? targetModel : actualModel;
    }
}
