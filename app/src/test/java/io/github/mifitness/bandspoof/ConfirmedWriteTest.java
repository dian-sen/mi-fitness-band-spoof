package io.github.mifitness.bandspoof;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public final class ConfirmedWriteTest {
    @Test public void confirmedCommitsKeepConnectionUsable() {
        ConfirmedWrite state = new ConfirmedWrite();
        assertTrue(state.commit(() -> true));
        assertTrue(state.usable());
        assertTrue(state.commit(() -> true));
    }
    @Test public void falseCommitQuarantinesOptimisticCache() {
        ConfirmedWrite state = new ConfirmedWrite();
        assertFalse(state.commit(() -> false));
        assertFalse(state.usable());
        AtomicInteger calls = new AtomicInteger();
        assertFalse(state.commit(() -> { calls.incrementAndGet(); return true; }));
        assertEquals(0, calls.get());
    }
    @Test public void thrownFailureDoesNotFakeSuccess() {
        ConfirmedWrite state = new ConfirmedWrite();
        assertFalse(state.commit(() -> { throw new AssertionError("RPC"); }));
        assertFalse(state.usable());
    }
    @Test public void newConnectionStartsFreshRatherThanTrustingOldCache() {
        ConfirmedWrite old = new ConfirmedWrite();
        assertFalse(old.commit(() -> false));
        ConfirmedWrite fresh = new ConfirmedWrite();
        assertTrue(fresh.commit(() -> true));
        assertFalse(old.usable());
    }
}
