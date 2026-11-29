package io.github.mifitness.bandspoof;

import static org.junit.Assert.*;
import java.util.concurrent.*;
import org.junit.Test;

public class NetworkObservationContextTest {
    @Test public void outsideCallbackHasNoPayloadScope() { assertNull(NetworkObservationContext.current()); }
    @Test public void scopeTracksOnlyOriginalCallbackPayload() {
        NetworkObservationContext.Scope scope = NetworkObservationContext.enter();
        try { assertSame(scope, NetworkObservationContext.current()); assertFalse(scope.hasPayload()); scope.payloadObserved(); assertTrue(scope.hasPayload()); }
        finally { scope.close(); }
        assertNull(NetworkObservationContext.current());
    }
    @Test public void nestedScopesRestoreParent() {
        NetworkObservationContext.Scope parent = NetworkObservationContext.enter();
        try {
            NetworkObservationContext.Scope child = NetworkObservationContext.enter();
            try { assertSame(child, NetworkObservationContext.current()); child.payloadObserved(); }
            finally { child.close(); }
            assertSame(parent, NetworkObservationContext.current()); assertFalse(parent.hasPayload());
        } finally { parent.close(); }
    }
    @Test public void originalExceptionStillPermitsFinallyCleanup() {
        RuntimeException original = new RuntimeException("Original");
        try {
            NetworkObservationContext.Scope scope = NetworkObservationContext.enter();
            try { throw original; } finally { scope.close(); }
        } catch (RuntimeException failure) { assertSame(original, failure); }
        assertNull(NetworkObservationContext.current());
    }
    @Test public void closeIsIdempotent() {
        NetworkObservationContext.Scope scope = NetworkObservationContext.enter(); scope.close(); scope.close();
        assertNull(NetworkObservationContext.current());
    }
    @Test public void otherThreadsCannotObserveOrCloseTheOriginalScope() throws Exception {
        NetworkObservationContext.Scope owner = NetworkObservationContext.enter();
        ExecutorService thread = Executors.newSingleThreadExecutor();
        try {
            thread.submit(() -> { assertNull(NetworkObservationContext.current()); try { owner.close(); fail(); } catch (IllegalStateException expected) {} }).get();
            assertSame(owner, NetworkObservationContext.current());
        } finally { thread.shutdownNow(); owner.close(); }
    }
    @Test public void invalidCloseOrderDoesNotLoseTheActiveScope() {
        NetworkObservationContext.Scope parent = NetworkObservationContext.enter();
        NetworkObservationContext.Scope child = NetworkObservationContext.enter();
        try { try { parent.close(); fail(); } catch (IllegalStateException expected) {} assertSame(child, NetworkObservationContext.current()); }
        finally { child.close(); parent.close(); }
        assertNull(NetworkObservationContext.current());
    }
    @Test public void onlyExactOriginalBodyReferenceIsBound() {
        Object original = new Object(); Object other = new Object();
        NetworkObservationContext.Scope scope = NetworkObservationContext.enter();
        try {
            scope.expectPaidBody(original);
            assertTrue(scope.isPaidResponse()); assertTrue(scope.matchesBody(original));
            assertFalse(scope.matchesBody(other)); assertFalse(scope.matchesBody(null));
        } finally { scope.close(); }
        assertFalse(scope.matchesBody(original));
    }
    @Test public void unrelatedNestedCallbackMasksTheOuterPaidBody() {
        Object original = new Object();
        NetworkObservationContext.Scope parent = NetworkObservationContext.enter(); parent.expectPaidBody(original);
        try {
            NetworkObservationContext.Scope child = NetworkObservationContext.enter();
            try { assertFalse(child.isPaidResponse()); assertFalse(NetworkObservationContext.current().matchesBody(original)); }
            finally { child.close(); }
            assertTrue(NetworkObservationContext.current().matchesBody(original));
        } finally { parent.close(); }
    }
    @Test public void metadataFailureKeepsInactiveMaskUntilOriginalCallbackEnds() {
        Object original = new Object();
        NetworkObservationContext.Scope parent = NetworkObservationContext.enter(); parent.expectPaidBody(original);
        try {
            NetworkObservationContext.Scope child = NetworkObservationContext.enter();
            try {
                try { throw new IllegalStateException("metadata failure"); } catch (IllegalStateException ignored) {}
                assertSame(child, NetworkObservationContext.current()); assertFalse(child.matchesBody(original));
            } finally { child.close(); }
            assertSame(parent, NetworkObservationContext.current());
        } finally { parent.close(); }
    }
}
