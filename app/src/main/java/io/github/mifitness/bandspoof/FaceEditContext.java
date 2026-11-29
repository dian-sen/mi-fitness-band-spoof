package io.github.mifitness.bandspoof;

/** Synchronous, thread-local scope for the two verified face-edit file senders. */
final class FaceEditContext {
    private final ThreadLocal<Scope> current = new ThreadLocal<>();

    boolean active() {
        return current.get() != null;
    }

    Scope enter() {
        Scope scope = new Scope(current.get(), Thread.currentThread());
        current.set(scope);
        return scope;
    }

    final class Scope implements AutoCloseable {
        private final Scope previous;
        private final Thread thread;
        private boolean closed;

        private Scope(Scope previous, Thread thread) {
            this.previous = previous;
            this.thread = thread;
        }

        @Override public void close() {
            if (closed) return;
            if (thread != Thread.currentThread() || current.get() != this) {
                throw new IllegalStateException("Face-edit scopes must close on their thread in reverse order");
            }
            if (previous == null) current.remove(); else current.set(previous);
            closed = true;
        }
    }
}
