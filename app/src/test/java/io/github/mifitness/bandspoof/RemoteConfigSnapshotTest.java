package io.github.mifitness.bandspoof;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public final class RemoteConfigSnapshotTest {
    private static Map<String, Object> values(boolean enabled, String source, String target) {
        Map<String, Object> values = new HashMap<>();
        values.put(ConfigContract.ENABLED, enabled);
        values.put(ConfigContract.SOURCE, source);
        values.put(ConfigContract.TARGET, target);
        return values;
    }

    @Test public void enabledOnlyNeverGetsModelsFromAnyLocalDraft() {
        Map<String, Object> remote = new HashMap<>();
        remote.put(ConfigContract.ENABLED, true);
        remote.put("local_source", "model.A");
        remote.put("local_target", "model.B");
        RemoteConfigSnapshot snapshot = RemoteConfigSnapshot.read(remote);
        assertTrue(snapshot.incomplete);
        assertFalse(snapshot.policy.enabled);
        assertEquals("", snapshot.policy.sourceModel);
        assertEquals("", snapshot.policy.targetModel);
    }

    @Test public void missingOneModelFailsClosedWithoutCompletingFromOtherKeys() {
        Map<String, Object> remote = values(true, "model.A", "model.B");
        remote.remove(ConfigContract.TARGET);
        RemoteConfigSnapshot snapshot = RemoteConfigSnapshot.read(remote);
        assertTrue(snapshot.incomplete);
        assertFalse(snapshot.policy.enabled);
        assertEquals("model.A", snapshot.policy.sourceModel);
        assertEquals("", snapshot.policy.targetModel);
    }

    @Test public void completeDifferentModelsEnableProtectedSubstitution() {
        RemoteConfigSnapshot snapshot = RemoteConfigSnapshot.read(values(true, "model.A", "model.B"));
        assertFalse(snapshot.incomplete);
        assertTrue(snapshot.policy.enabled);
        assertTrue(snapshot.policy.spoofModel);
        assertEquals("model.B", snapshot.policy.replacementFor("model.A"));
    }

    @Test public void completeSameModelEnablesOnlyDownloadProtection() {
        RemoteConfigSnapshot snapshot = RemoteConfigSnapshot.read(values(true, "model.A", "model.A"));
        assertFalse(snapshot.incomplete);
        assertTrue(snapshot.policy.enabled);
        assertFalse(snapshot.policy.spoofModel);
    }

    @Test public void completeOffValuesCanKeepEmptyModels() {
        RemoteConfigSnapshot snapshot = RemoteConfigSnapshot.read(values(false, "", ""));
        assertFalse(snapshot.incomplete);
        assertFalse(snapshot.policy.enabled);
    }

    @Test public void wrongTypesNeverCoerceIntoConfirmedConfiguration() {
        Map<String, Object> remote = values(true, "model.A", "model.B");
        remote.put(ConfigContract.ENABLED, "true");
        remote.put(ConfigContract.SOURCE, 123);
        RemoteConfigSnapshot snapshot = RemoteConfigSnapshot.read(remote);
        assertTrue(snapshot.incomplete);
        assertFalse(snapshot.policy.enabled);
        assertEquals("", snapshot.policy.sourceModel);
    }

    @Test public void invalidRemoteTokensAreNotTrimmedIntoAnEnabledState() {
        RemoteConfigSnapshot snapshot = RemoteConfigSnapshot.read(values(true, " model.A ", "model.B"));
        assertTrue(snapshot.incomplete);
        assertFalse(snapshot.policy.enabled);
        assertEquals(" model.A ", snapshot.policy.sourceModel);
    }

    @Test(expected = NullPointerException.class) public void missingSnapshotMustBeHandledByTheConnectionBoundary() {
        RemoteConfigSnapshot.read(null);
    }
}
