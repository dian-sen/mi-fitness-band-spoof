package io.github.mifitness.bandspoof;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.junit.Test;
import static org.junit.Assert.*;

public class AssetFactoryTraceTest {
    @Test public void skipAndOutcomeShareCallbackIdWithoutExposingInput() {
        List<String> log = new ArrayList<>();
        AssetFactoryTrace trace = new AssetFactoryTrace(log::add, 1);
        AssetFactoryTrace.Call call = trace.enter();
        trace.skipped("unknown_sha256=PRIVATE_DIGEST");
        trace.finish(call, AssetFactoryTrace.Outcome.NO_REDIRECT);
        assertEquals(3, log.size());
        assertTrue(log.get(0).contains("ASSETTRACE73 #1 ENTER source=ASSET"));
        assertTrue(log.get(1).contains("ASSETTRACE73 #1 SKIP source=ASSET reason=unknown_sha256"));
        assertTrue(log.get(2).contains("ASSETTRACE73 #1 OUTCOME source=ASSET state=NO_REDIRECT"));
        assertFalse(log.toString().contains("PRIVATE_DIGEST"));
    }

    @Test public void callbackBudgetReservesEntryAndOutcomePair() {
        List<String> log = new ArrayList<>();
        AssetFactoryTrace trace = new AssetFactoryTrace(log::add, 1);
        AssetFactoryTrace.Call first = trace.enter();
        AssetFactoryTrace.Call untraced = trace.enter();
        trace.skipped("size_out_of_bounds");
        trace.finish(untraced, AssetFactoryTrace.Outcome.NO_REDIRECT);
        trace.finish(first, AssetFactoryTrace.Outcome.REDIRECTED);
        assertEquals(2, log.size());
        assertTrue(log.get(0).contains("#1 ENTER"));
        assertTrue(log.get(1).contains("#1 OUTCOME"));
    }

    @Test public void nestedCallsKeepSkipOnTheInnermostCallback() {
        List<String> log = new ArrayList<>();
        AssetFactoryTrace trace = new AssetFactoryTrace(log::add, 2);
        AssetFactoryTrace.Call outer = trace.enter();
        AssetFactoryTrace.Call inner = trace.enter();
        trace.skipped("anchor_or_markers_rejected");
        trace.finish(inner, AssetFactoryTrace.Outcome.NO_REDIRECT);
        trace.skipped("download_only_group_rejected");
        trace.finish(outer, AssetFactoryTrace.Outcome.NO_REDIRECT);
        assertEquals(6, log.size());
        assertTrue(log.get(2).contains("#2 SKIP"));
        assertTrue(log.get(4).contains("#1 SKIP"));
        assertTrue(log.get(3).contains("#2 OUTCOME"));
        assertTrue(log.get(5).contains("#1 OUTCOME"));
    }

    @Test public void concurrentCallbacksHaveIsolatedCorrelatedRecords() throws Exception {
        ConcurrentLinkedQueue<String> log = new ConcurrentLinkedQueue<>();
        AssetFactoryTrace trace = new AssetFactoryTrace(log::add, 32);
        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < 32; i++) {
            Thread worker = new Thread(() -> {
                AssetFactoryTrace.Call call = trace.enter();
                trace.skipped("size_out_of_bounds");
                trace.finish(call, AssetFactoryTrace.Outcome.NO_REDIRECT);
            });
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) worker.join();
        assertEquals(96, log.size());
        Map<Integer, List<String>> byId = new HashMap<>();
        for (String line : log) {
            int start = line.indexOf('#') + 1;
            int end = line.indexOf(' ', start);
            int id = Integer.parseInt(line.substring(start, end));
            byId.computeIfAbsent(id, ignored -> new ArrayList<>()).add(line);
        }
        assertEquals(32, byId.size());
        for (List<String> events : byId.values()) {
            assertEquals(3, events.size());
            assertTrue(events.stream().anyMatch(line -> line.contains(" ENTER source=ASSET")));
            assertTrue(events.stream().anyMatch(line -> line.contains(" SKIP source=ASSET reason=size_out_of_bounds")));
            assertTrue(events.stream().anyMatch(line -> line.contains(" OUTCOME source=ASSET state=NO_REDIRECT")));
        }
    }

    @Test public void throwingLoggerNeverEscapes() {
        AssetFactoryTrace trace = new AssetFactoryTrace(line -> { throw new AssertionError("logger failure"); }, 1);
        AssetFactoryTrace.Call call = trace.enter();
        trace.skipped("/private/path?token=SECRET");
        trace.finish(call, AssetFactoryTrace.Outcome.REDIRECTED);
    }
}
