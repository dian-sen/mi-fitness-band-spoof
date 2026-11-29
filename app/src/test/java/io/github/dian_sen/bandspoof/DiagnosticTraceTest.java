package io.github.dian_sen.bandspoof;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class DiagnosticTraceTest {
    @Test public void readClassificationNeverPrintsModelsOrRequestSecrets() {
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        ModelPolicy policy = new ModelPolicy(true, "source.secret", "target.secret");
        trace.nativeRead("getFaceEntranceV4", DiagnosticTrace.classify("source.secret", policy), true);
        trace.nativeRead("getFaceDetail", DiagnosticTrace.classify("did_license_sign_SECRET", policy), false);
        assertEquals(2, log.size());
        assertTrue(log.get(0).contains("modelClass=SOURCE changed=true"));
        assertTrue(log.get(1).contains("modelClass=OTHER_VALID changed=false"));
        assertFalse(log.toString().contains("source.secret"));
        assertFalse(log.toString().contains("target.secret"));
        assertFalse(log.toString().contains("did_license_sign_SECRET"));
    }

    @Test public void classificationsDistinguishMissingInvalidAndTargets() {
        ModelPolicy p = new ModelPolicy(true, "source", "target");
        assertEquals(DiagnosticTrace.Match.MISSING, DiagnosticTrace.classify(null, p));
        assertEquals(DiagnosticTrace.Match.NON_STRING, DiagnosticTrace.classify(7, p));
        assertEquals(DiagnosticTrace.Match.EMPTY, DiagnosticTrace.classify("", p));
        assertEquals(DiagnosticTrace.Match.TARGET, DiagnosticTrace.classify("target", p));
        assertEquals(DiagnosticTrace.Match.INVALID, DiagnosticTrace.classify(" source ", p));
    }

    @Test public void configurationDoesNotPrintStoredValues() {
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        trace.configuration(RemoteConfigSnapshot.read(Map.of("enabled", true,
                "source_model", "source.secret", "target_model", "target.secret")));
        assertTrue(log.get(0).contains("complete=true enabled=true spoof=true"));
        assertFalse(log.get(0).contains("secret"));
    }

    @Test public void failuresNeverPrintExceptionMessagesOrBundleHash() {
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        trace.guardPhase(DiagnosticTrace.GuardPhase.RNFS);
        trace.failure(DiagnosticTrace.Event.GUARD_REGISTER, new IllegalStateException("did=SECRET license=TOKEN"));
        trace.bundleSkipped("unknown_sha256=SECRET_ACCOUNT_TEXT");
        assertTrue(log.get(0).contains("guardPhase=RNFS"));
        assertTrue(log.get(1).contains("reason=unknown_sha256"));
        assertFalse(log.toString().contains("SECRET"));
        assertFalse(log.toString().contains("TOKEN"));
    }

    @Test public void unexpectedReasonAndUnknownMethodDoNotLeak() {
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        trace.bundleSkipped("/private/path?token=SECRET");
        trace.nativeRead("SECRET_METHOD", DiagnosticTrace.Match.SOURCE, true);
        assertEquals(1, log.size());
        assertTrue(log.get(0).endsWith("reason=other"));
        assertFalse(log.get(0).contains("SECRET"));
    }

    @Test public void unknownVersionIsMetadataAndStillReportsCapabilityProbe() {
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        trace.version(999999, false);
        assertEquals(1, log.size());
        assertTrue(log.get(0).contains("versionCode=999999 knownVersion=false"));
        assertTrue(log.get(0).endsWith("compatibility=CAPABILITY_PROBE"));
        assertFalse(log.get(0).contains("supported=false"));
    }

    @Test public void budgetIsBoundedPerEventAndGlobally() {
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 3, 2);
        for (int i = 0; i < 100; i++) trace.version(361000, true);
        for (int i = 0; i < 100; i++) trace.guards(true);
        assertEquals(3, log.size());
        assertTrue(log.get(2).contains("DIAG64 #3"));
    }

    @Test public void throwingLoggerDoesNotEscape() {
        DiagnosticTrace trace = new DiagnosticTrace(s -> { throw new AssertionError("boom"); }, 128, 8);
        trace.entry(true, 102);
        trace.nativeRead("getFaceDetail", DiagnosticTrace.Match.SOURCE, true);
        trace.failure(DiagnosticTrace.Event.CONFIG, new RuntimeException("private"));
    }

    @Test public void onlyPublicMethodMetadataIsPrintedWhenBlocked() throws Exception {
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        Method method = DiagnosticTraceTest.class.getDeclaredMethod("publicFixture");
        trace.blocked(method);
        assertTrue(log.get(0).contains("method=publicFixture"));
    }

    @Test public void observerDoesNotMutatePolicyOrArguments() {
        ModelPolicy p = new ModelPolicy(true, "source", "target");
        Object[] args = {"source", "did_PRIVATE", "license_PRIVATE"};
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        trace.nativeRead("getFaceDetail", DiagnosticTrace.classify(args[0], p), false);
        assertArrayEquals(new Object[] {"source", "did_PRIVATE", "license_PRIVATE"}, args);
        assertTrue(p.enabled && p.spoofModel);
        assertFalse(log.toString().contains("PRIVATE"));
    }

    @Test(expected = IllegalArgumentException.class) public void badBudgetRejectedAtConstruction() {
        new DiagnosticTrace(s -> {}, 0, 8);
    }

    @Test public void fileStagesContainOnlyBoundedMetadata() {
        List<String> log = new ArrayList<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        trace.fileRequest();
        trace.fileResult(200, true);
        trace.fileResult(Integer.MAX_VALUE, false);
        assertEquals(3, log.size());
        assertTrue(log.get(0).contains("pathClass=WATCHFACE"));
        assertTrue(log.get(1).contains("httpStatus=200 metadataComplete=true"));
        assertTrue(log.get(2).contains("httpStatus=-1 metadataComplete=false"));
        assertFalse(log.toString().contains("toFile"));
        assertFalse(log.toString().contains("2147483647"));
    }

    @Test public void concurrentObservationsRespectPerEventBudgets() throws Exception {
        java.util.concurrent.ConcurrentLinkedQueue<String> log = new java.util.concurrent.ConcurrentLinkedQueue<>();
        DiagnosticTrace trace = new DiagnosticTrace(log::add, 128, 8);
        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            Thread worker = new Thread(() -> {
                for (int n = 0; n < 100; n++) {
                    trace.fileRequest();
                    trace.fileResult(200, true);
                }
            });
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) worker.join();
        assertEquals(16, log.size());
        java.util.Set<Integer> sequence = new java.util.HashSet<>();
        for (String entry : log) {
            int start = entry.indexOf('#') + 1;
            sequence.add(Integer.parseInt(entry.substring(start, entry.indexOf(' ', start))));
        }
        assertEquals(16, sequence.size());
        assertTrue(sequence.contains(1) && sequence.contains(16));
    }

    public static void publicFixture() {}
}
