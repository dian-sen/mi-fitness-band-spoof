package io.github.mifitness.bandspoof;

import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.Test;

public class NetworkTraceTest {
    @Test public void exactPaidPathOnly() {
        assertTrue(NetworkTrace.matchesUrl("https://example.test/ops/v1/paidwatchface/download"));
        assertTrue(NetworkTrace.matchesUrl("https://example.test/ops/v1/paidwatchface/download?private=not-logged"));
        assertFalse(NetworkTrace.matchesUrl("https://example.test/ops/v1/mall/watchface/detail"));
        assertFalse(NetworkTrace.matchesUrl("https://example.test/ops/v1/paidwatchface/download/extra"));
        assertFalse(NetworkTrace.matchesUrl("https://example.test/ops/v1/paidwatchface/download/"));
    }
    @Test public void unrelatedOrInvalidUrlRejected() {
        assertFalse(NetworkTrace.matchesUrl(null));
        assertFalse(NetworkTrace.matchesUrl(5));
        assertFalse(NetworkTrace.matchesUrl("file:///ops/v1/paidwatchface/download"));
        assertFalse(NetworkTrace.matchesUrl("/ops/v1/paidwatchface/download"));
        assertFalse(NetworkTrace.matchesUrl("not a url"));
        assertFalse(NetworkTrace.matchesUrl("https://example.test/ops%2fv1/paidwatchface/download"));
        assertFalse(NetworkTrace.matchesUrl("https://example.test/" + "a".repeat(8193)));
    }
    @Test public void codeZeroAndNonzeroIntegersDistinguished() {
        assertEquals(NetworkTrace.CodeKind.ZERO, NetworkTrace.codeKind(0));
        assertEquals(NetworkTrace.CodeKind.ZERO, NetworkTrace.codeKind(0.0));
        assertEquals(NetworkTrace.CodeKind.NON_ZERO, NetworkTrace.codeKind(-7));
        assertEquals(NetworkTrace.CodeKind.NON_ZERO, NetworkTrace.codeKind(123));
    }
    @Test public void missingAndShapeErrorsAreNotServerRejection() {
        assertEquals(NetworkTrace.CodeKind.MISSING, NetworkTrace.codeKind(null));
        assertEquals(NetworkTrace.CodeKind.NON_INTEGER, NetworkTrace.codeKind("0"));
        assertEquals(NetworkTrace.CodeKind.NON_INTEGER, NetworkTrace.codeKind(true));
        assertEquals(NetworkTrace.CodeKind.NON_INTEGER, NetworkTrace.codeKind(new Object()));
    }
    @Test public void nonfiniteFractionalAndOutOfRangeCodesNotPrinted() {
        for (double value : new double[]{Double.NaN, Double.POSITIVE_INFINITY, 1.5, (double)Integer.MAX_VALUE + 1})
            assertEquals(NetworkTrace.CodeKind.NON_INTEGER, NetworkTrace.codeKind(value));
        assertEquals(NetworkTrace.CodeKind.NON_ZERO, NetworkTrace.codeKind(Integer.MIN_VALUE));
        assertEquals(NetworkTrace.CodeKind.NON_ZERO, NetworkTrace.codeKind(Integer.MAX_VALUE));
    }
    @Test public void httpMetadataIsBounded() {
        List<String> logs = new ArrayList<>(); NetworkTrace trace = new NetworkTrace(logs::add);
        trace.http(200); trace.http(Integer.MAX_VALUE); trace.http(-5);
        assertTrue(logs.get(0).endsWith("status=200"));
        assertTrue(logs.get(1).endsWith("status=-1"));
        assertTrue(logs.get(2).endsWith("status=-1"));
        assertFalse(String.join(" ", logs).contains("2147483647"));
    }
    @Test public void codeLogsOnlyValidatedIntegerOrShape() {
        List<String> logs = new ArrayList<>(); NetworkTrace trace = new NetworkTrace(logs::add);
        trace.code(42); trace.code("SECRET_BODY_LICENSE"); trace.code(null);
        assertTrue(logs.get(0).endsWith("codeClass=NON_ZERO code=42"));
        assertTrue(logs.get(1).endsWith("codeClass=NON_INTEGER"));
        assertTrue(logs.get(2).endsWith("codeClass=MISSING"));
        assertFalse(String.join(" ", logs).contains("SECRET_BODY_LICENSE"));
    }
    @Test public void exceptionMessageNeverLogged() {
        List<String> logs = new ArrayList<>(); NetworkTrace trace = new NetworkTrace(logs::add);
        trace.failure(NetworkTrace.Stage.TRANSPORT, new IllegalStateException("did=SECRET licence=SECRET path=SECRET"));
        assertTrue(logs.get(0).contains("type=java.lang.IllegalStateException"));
        assertFalse(logs.get(0).contains("SECRET"));
    }
    @Test public void unreadPayloadClassesDoNotImplyCodeZero() {
        List<String> logs = new ArrayList<>(); NetworkTrace trace = new NetworkTrace(logs::add);
        trace.unreadCode(NetworkTrace.CodeKind.NOT_JSON); trace.unreadCode(NetworkTrace.CodeKind.TOO_LARGE);
        trace.unreadCode(NetworkTrace.CodeKind.ZERO);
        assertEquals(2, logs.size());
        assertFalse(String.join(" ", logs).contains(" code="));
    }
    @Test public void loggerFailureDoesNotEscape() {
        NetworkTrace trace = new NetworkTrace(value -> { throw new AssertionError("SECRET"); });
        trace.registered(true); trace.request(); trace.http(200); trace.code(1); trace.callback(true, false);
    }
    @Test public void eventBudgetsAndSequencesAreBounded() {
        List<String> logs = new ArrayList<>(); NetworkTrace trace = new NetworkTrace(logs::add);
        for (int i = 0; i < 100; i++) { trace.request(); trace.http(200); trace.code(0); }
        assertEquals(24, logs.size());
        for (int i = 0; i < logs.size(); i++) assertTrue(logs.get(i).startsWith("NETDIAG65 #" + (i + 1) + " "));
    }
    @Test public void concurrentEventsKeepUniqueSequences() throws Exception {
        List<String> logs = Collections.synchronizedList(new ArrayList<>());
        NetworkTrace trace = new NetworkTrace(logs::add);
        ExecutorService threads = Executors.newFixedThreadPool(8);
        try {
            List<Future<?>> jobs = new ArrayList<>();
            for (int i = 0; i < 16; i++) jobs.add(threads.submit(() -> { for (int j = 0; j < 100; j++) { trace.request(); trace.http(200); } }));
            for (Future<?> job : jobs) job.get();
            assertEquals(16, logs.size());
            Set<Integer> sequences = new HashSet<>();
            for (String line : logs) sequences.add(Integer.parseInt(line.split(" ")[1].substring(1)));
            assertEquals(16, sequences.size());
            for (int i = 1; i <= 16; i++) assertTrue(sequences.contains(i));
        } finally { threads.shutdownNow(); }
    }
    @Test public void callbackExplicitlyMarksUnobservedPayload() {
        List<String> logs = new ArrayList<>(); NetworkTrace trace = new NetworkTrace(logs::add);
        trace.callback(false, false); trace.callback(true, false);
        assertTrue(logs.get(0).endsWith("binding=UNOBSERVED"));
        assertTrue(logs.get(1).endsWith("binding=ORIGINAL_REFERENCE"));
        assertFalse(String.join(" ", logs).contains(" code="));
    }
    @Test public void originalDialContractFixtureMatchesTheObserver() throws Exception {
        Properties metadata = new Properties();
        try (java.io.InputStream input = getClass().getResourceAsStream("/paid-download-contract.properties")) {
            assertNotNull("Source-derived contract fixture must be available", input);
            metadata.load(input);
        }
        String originalPath = metadata.getProperty("paid.path");
        assertEquals("/ops/v1/paidwatchface/download", originalPath);
        assertEquals("359002", metadata.getProperty("source.versionCode"));
        assertEquals("requestDownload", metadata.getProperty("source.method"));
        assertEquals("c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153",
                metadata.getProperty("source.sha256"));
        assertEquals("Observer must match original source, not a test derived from its constant",
                originalPath, NetworkTrace.PAID_PATH);
        assertTrue(NetworkTrace.matchesUrl("https://watch.iot.mi.com" + originalPath));
        assertTrue(NetworkTrace.matchesUrl("http://example.test" + originalPath + "?not_logged=fixture"));
        assertFalse(NetworkTrace.matchesUrl("https://example.test" + metadata.getProperty("old.wrongDiagnosticPath")));
    }
    @Test public void oldIncorrectMallInsertionMustNotMatch() {
        assertFalse(NetworkTrace.matchesUrl("https://watch.iot.mi.com/ops/v1/mall/paidwatchface/download"));
        assertFalse(NetworkTrace.matchesUrl("http://example.test/ops/v1/mall/paidwatchface/download?not_logged=fixture"));
    }
}
