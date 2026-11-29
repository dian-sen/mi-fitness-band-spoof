package io.github.mifitness.bandspoof;

import java.util.Map;
import java.util.Objects;

/** One framework-owned snapshot. Local draft values must never complete a remote configuration. */
final class RemoteConfigSnapshot {
    final ModelPolicy policy;
    final boolean incomplete;

    private RemoteConfigSnapshot(ModelPolicy policy, boolean incomplete) {
        this.policy = policy;
        this.incomplete = incomplete;
    }

    static RemoteConfigSnapshot read(Map<String, ?> values) {
        Objects.requireNonNull(values, "remote values");
        Object enabled = values.get(ConfigContract.ENABLED);
        Object source = values.get(ConfigContract.SOURCE);
        Object target = values.get(ConfigContract.TARGET);
        boolean complete = enabled instanceof Boolean && source instanceof String && target instanceof String;
        boolean requested = Boolean.TRUE.equals(enabled);
        String sourceModel = source instanceof String ? (String) source : "";
        String targetModel = target instanceof String ? (String) target : "";
        ModelPolicy policy = new ModelPolicy(complete && requested, sourceModel, targetModel);
        return new RemoteConfigSnapshot(policy, !complete || (requested && !policy.enabled));
    }
}
