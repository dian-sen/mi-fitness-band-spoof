package io.github.mifitness.bandspoof;

/** Only the original synchronous paid-response callback thread may observe its payload result. */
final class NetworkObservationContext {
    private static final ThreadLocal<Scope> CURRENT = new ThreadLocal<>();
    static Scope current() { return CURRENT.get(); }
    static Scope enter() {
        Scope scope = new Scope(CURRENT.get(), Thread.currentThread());
        CURRENT.set(scope);
        return scope;
    }
    static final class Scope implements AutoCloseable {
        private final Scope previous;
        private final Thread owner;
        private boolean closed;
        private boolean payloadObserved;
        private boolean paidResponse;
        private Object expectedBody;
        private Scope(Scope previous, Thread owner) { this.previous = previous; this.owner = owner; }
        void expectPaidBody(Object body) { paidResponse = true; expectedBody = body; }
        boolean isPaidResponse() { return paidResponse; }
        boolean matchesBody(Object body) { return paidResponse && expectedBody != null && body == expectedBody; }
        void payloadObserved() { payloadObserved = true; }
        boolean hasPayload() { return payloadObserved; }
        @Override public void close() {
            if (closed) return;
            if (Thread.currentThread() != owner || CURRENT.get() != this)
                throw new IllegalStateException("Observation scope must close on its original thread in order");
            closed = true;
            expectedBody = null;
            if (previous == null) CURRENT.remove(); else CURRENT.set(previous);
        }
    }
    private NetworkObservationContext() {}
}
