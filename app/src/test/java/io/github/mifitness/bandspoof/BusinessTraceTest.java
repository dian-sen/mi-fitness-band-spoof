package io.github.mifitness.bandspoof;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static org.junit.Assert.*;

/** Pure JVM schema/privacy/rate tests: no Android, filesystem request, HTTP or framework required. */
public final class BusinessTraceTest {
    private static String marker(String stage, String kind, String code) {
        return BusinessTrace.PREFIX + "{\"stage\":\"" + stage + "\",\"kind\":\"" + kind
                + "\",\"code\":" + code + ",\"hasResult\":false,\"hasUrl\":false,\"hasLicense\":false,\"hasDownloadInfo\":false,\"hasConfigFile\":false,\"hasConfigFileV2\":false}";
    }
    private static String valid() { return marker("RPC_CODE", "FINITE_INTEGER", "0"); }
    private static void rejected(String input) { assertNull(input, BusinessTrace.parseMarker(input)); }

    @Test public void validIntegerAndBooleansHaveExactTypes() {
        String input = valid().replace("\"hasResult\":false", "\"hasResult\":true")
                .replace("\"hasUrl\":false", "\"hasUrl\":true")
                .replace("\"hasDownloadInfo\":false", "\"hasDownloadInfo\":true")
                .replace("\"hasConfigFile\":false", "\"hasConfigFile\":true")
                .replace("\"hasConfigFileV2\":false", "\"hasConfigFileV2\":true");
        BusinessTrace.Entry e = BusinessTrace.parseMarker(input);
        assertNotNull(e);
        assertEquals(BusinessTrace.Stage.RPC_CODE, e.stage);
        assertEquals(BusinessTrace.Kind.FINITE_INTEGER, e.kind);
        assertEquals(Integer.valueOf(0), e.code);
        assertTrue(e.hasResult);
        assertTrue(e.hasUrl);
        assertFalse(e.hasLicense);
        assertTrue(e.hasDownloadInfo);
        assertTrue(e.hasConfigFile);
        assertTrue(e.hasConfigFileV2);
    }

    @Test public void allKnownStagesAndKindsWorkWithoutCrossStageAssumptions() {
        for (BusinessTrace.Stage stage : BusinessTrace.Stage.values()) {
            for (BusinessTrace.Kind kind : BusinessTrace.Kind.values()) {
                String code = kind == BusinessTrace.Kind.FINITE_INTEGER ? "-1" : "null";
                assertNotNull(stage + "/" + kind, BusinessTrace.parseMarker(marker(stage.name(), kind.name(), code)));
            }
        }
    }

    @Test public void finiteIntegerRequiresNonNullAndOtherKindsRequireNull() {
        rejected(marker("RPC_CODE", "FINITE_INTEGER", "null"));
        for (BusinessTrace.Kind kind : BusinessTrace.Kind.values()) {
            if (kind != BusinessTrace.Kind.FINITE_INTEGER)
                rejected(marker("PARSED", kind.name(), "1"));
        }
    }

    @Test public void int32EdgesAndExactWholeNumberFormsAreAccepted() {
        for (String code : new String[]{"-2147483648", "2147483647", "-0", "1.0", "1e2", "1E+0"})
            assertNotNull(code, BusinessTrace.parseMarker(marker("RPC_CODE", "FINITE_INTEGER", code)));
    }

    @Test public void unsafeNumbersAndNonJsonNumeralsAreRejected() {
        for (String code : new String[]{"2147483648", "-2147483649", "1.25", "1e-1", "NaN", "Infinity",
                "-Infinity", "1e999999999", "+1", "01", "-01", "0x1", "1.", ".1", "1e", "1e+",
                "\"1\"", "true", "[]", "{}"})
            rejected(marker("RPC_CODE", "FINITE_INTEGER", code));
    }

    @Test public void prefixIsExactAndNonStringInputsCannotBeSignals() {
        assertNull(BusinessTrace.parseMarker(null));
        assertNull(BusinessTrace.parseMarker(Integer.valueOf(1)));
        rejected(valid().substring(1));
        rejected("file://" + valid());
        rejected(valid().replace("/__mi_fitness_biz69__/", "/__mi_fitness_biz69_other__/"));
        rejected(BusinessTrace.PREFIX);
        rejected("/storage/emulated/0/ordinary.json");
    }

    @Test public void completeMarkerLimitIs512IncludingPrefix() {
        String base = valid();
        String atLimit = base + " ".repeat(BusinessTrace.MAX_MARKER_CHARS - base.length());
        assertEquals(512, atLimit.length());
        assertNotNull(BusinessTrace.parseMarker(atLimit));
        rejected(atLimit + " ");
    }

    @Test public void allNineFieldsAreRequiredAndUnknownKeysAreRejected() {
        for (String field : new String[]{"\"stage\":\"RPC_CODE\",", "\"kind\":\"FINITE_INTEGER\",",
                "\"code\":0,", "\"hasResult\":false,", "\"hasUrl\":false,", ",\"hasLicense\":false", ",\"hasDownloadInfo\":false", ",\"hasConfigFile\":false", ",\"hasConfigFileV2\":false"})
            rejected(valid().replace(field, ""));
        rejected(valid().replace("}", ",\"seq\":1}"));
        rejected(valid().replace("}", ",\"url\":\"https://private.example/secret\"}"));
        rejected(valid().replace("}", ",\"body\":\"SECRET_TOKEN\"}"));
    }

    @Test public void duplicateAndEscapedDuplicateKeysAreRejected() {
        rejected(valid().replace("}", ",\"stage\":\"PARSED\"}"));
        rejected(valid().replace("}", ",\"hasUrl\":true}"));
        rejected(valid().replace("}", ",\"\\u0073tage\":\"PARSED\"}"));
    }

    @Test public void standardEscapedKeysAndFieldOrderAreSupported() {
        assertNotNull(BusinessTrace.parseMarker(valid().replace("\"stage\"", "\"\\u0073tage\"")));
        String reversed = BusinessTrace.PREFIX
                + "{\"hasDownloadInfo\":false,\"hasConfigFile\":false,\"hasConfigFileV2\":false,\"hasLicense\":false,\"hasUrl\":false,\"hasResult\":false,\"code\":0,\"kind\":\"FINITE_INTEGER\",\"stage\":\"RPC_CODE\"}";
        assertNotNull(BusinessTrace.parseMarker(reversed));
    }

    @Test public void stageAndKindMustBeExactWhitelistStrings() {
        rejected(valid().replace("RPC_CODE", "REGISTER"));
        rejected(valid().replace("RPC_CODE", "rpc_code"));
        rejected(valid().replace("RPC_CODE", "RPC_CODE\\nSECRET_TOKEN"));
        rejected(valid().replace("FINITE_INTEGER", "integer"));
        rejected(valid().replace("\"RPC_CODE\"", "null"));
        rejected(valid().replace("\"FINITE_INTEGER\"", "1"));
    }

    @Test public void flagsMustBeBooleanNotCoerced() {
        for (String value : new String[]{"\"true\"", "1", "null", "[]", "{}"}) {
            for (String key : new String[]{"hasResult", "hasUrl", "hasLicense", "hasDownloadInfo", "hasConfigFile", "hasConfigFileV2"})
                rejected(valid().replace("\"" + key + "\":false", "\"" + key + "\":" + value));
        }
    }

    @Test public void malformedJsonCommentsTrailingDataAndControlsAreRejected() {
        for (String input : new String[]{BusinessTrace.PREFIX + "[]", BusinessTrace.PREFIX + "{}",
                valid() + "x", valid() + valid(), valid().replace("}", ",}"),
                valid().replace("\"stage\"", "stage"), valid().replace("{", "{/*comment*/"),
                valid().replace("RPC_CODE", "RPC_CODE\n"), valid().replace("RPC_CODE", "RPC_CODE\\x00")})
            rejected(input);
    }

    @Test public void logHasOnlyFixedFieldsAndLocalSequenceNotPayload() {
        List<String> lines = new ArrayList<>();
        BusinessTrace trace = new BusinessTrace(lines::add);
        assertTrue(trace.observe(marker("DECRYPT_BEGIN", "MISSING", "null")));
        assertTrue(trace.observe(valid()));
        assertEquals("BIZDIAG69 seq=1 stage=DECRYPT_BEGIN kind=MISSING code=null hasResult=false hasUrl=false hasLicense=false hasDownloadInfo=false hasConfigFile=false hasConfigFileV2=false", lines.get(0));
        assertEquals("BIZDIAG69 seq=2 stage=RPC_CODE kind=FINITE_INTEGER code=0 hasResult=false hasUrl=false hasLicense=false hasDownloadInfo=false hasConfigFile=false hasConfigFileV2=false", lines.get(1));
        assertFalse(lines.toString().contains(BusinessTrace.PREFIX));
        assertFalse(lines.toString().contains("http"));
        assertFalse(lines.toString().contains("SECRET_TOKEN"));
    }

    @Test public void invalidSensitiveMetadataProducesNoOutputOrBudgetUse() {
        List<String> lines = new ArrayList<>();
        BusinessTrace trace = new BusinessTrace(1, 1, lines::add);
        assertFalse(trace.observe(valid().replace("}", ",\"url\":\"https://private.example/SECRET_TOKEN\"}")));
        assertFalse(trace.observe(marker("SECRET_TOKEN", "MISSING", "null")));
        assertTrue(trace.observe(valid()));
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).contains("seq=1 "));
        assertFalse(lines.get(0).contains("SECRET_TOKEN"));
    }

    @Test public void eachStageStopsAtEightButOtherStagesRemainAvailable() {
        List<String> lines = new ArrayList<>();
        BusinessTrace trace = new BusinessTrace(lines::add);
        for (int i = 0; i < 8; i++) assertTrue(trace.observe(valid()));
        for (int i = 0; i < 20; i++) assertFalse(trace.observe(valid()));
        assertTrue(trace.observe(marker("FILE_START", "MISSING", "null")));
        assertEquals(9, lines.size());
        assertTrue(lines.get(8).startsWith("BIZDIAG69 seq=9 "));
    }

    @Test public void totalBudgetStopsEvenWithNewStages() {
        List<String> lines = new ArrayList<>();
        BusinessTrace trace = new BusinessTrace(2, 2, lines::add);
        assertTrue(trace.observe(marker("SERVICE_READY", "MISSING", "null")));
        assertTrue(trace.observe(valid()));
        assertFalse(trace.observe(marker("FILE_START", "MISSING", "null")));
        assertFalse(trace.observe(marker("URL_SELECTED", "MISSING", "null")));
        assertEquals(2, lines.size());
    }

    @Test public void sinkThrowableDoesNotEscapeOrUndoTheRateLimit() {
        BusinessTrace trace = new BusinessTrace(1, 1, line -> { throw new AssertionError("PRIVATE_BODY"); });
        assertTrue(trace.observe(valid()));
        assertFalse(trace.observe(valid()));
    }

    @Test public void testConstructorsCannotRaiseProductionLimits() {
        try { new BusinessTrace(129, 8, line -> {}); fail(); } catch (IllegalArgumentException expected) {}
        try { new BusinessTrace(128, 9, line -> {}); fail(); } catch (IllegalArgumentException expected) {}
        try { new BusinessTrace(0, 8, line -> {}); fail(); } catch (IllegalArgumentException expected) {}
    }

    @Test public void concurrentCallsStayBoundedAndSequencesAreUnique() throws Exception {
        List<String> lines = Collections.synchronizedList(new ArrayList<>());
        BusinessTrace trace = new BusinessTrace(lines::add);
        ExecutorService workers = Executors.newFixedThreadPool(12);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        try {
            BusinessTrace.Stage[] stages = BusinessTrace.Stage.values();
            for (int i = 0; i < 240; i++) {
                String input = marker(stages[i % stages.length].name(), "MISSING", "null");
                futures.add(workers.submit(() -> { start.await(); trace.observe(input); return null; }));
            }
            start.countDown();
            for (Future<?> future : futures) future.get(5, TimeUnit.SECONDS);
        } finally {
            workers.shutdownNow();
        }
        assertEquals(Math.min(BusinessTrace.Stage.values().length * 8, BusinessTrace.MAX_TOTAL), lines.size());
        Set<Integer> sequences = new HashSet<>();
        Pattern pattern = Pattern.compile("^BIZDIAG69 seq=(\\d+) stage=([A-Z_]+) ");
        for (String line : lines) {
            Matcher match = pattern.matcher(line);
            assertTrue(line, match.find());
            int seq = Integer.parseInt(match.group(1));
            assertTrue(seq >= 1 && seq <= 128);
            assertTrue(sequences.add(seq));
        }
        for (int i = 1; i <= lines.size(); i++) assertTrue(sequences.contains(i));
    }
}
