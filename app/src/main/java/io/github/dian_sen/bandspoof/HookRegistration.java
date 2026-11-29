package io.github.dian_sen.bandspoof;

import java.util.ArrayList;
import java.util.List;

/** Roll back a partially registered safety boundary; a spoof may start only after commit. */
final class HookRegistration implements AutoCloseable {
    private final List<Runnable> undo = new ArrayList<>();
    private boolean committed;
    private boolean closed;

    void add(Runnable unhook) {
        if (closed || committed || unhook == null) throw new IllegalStateException("Registration closed");
        undo.add(unhook);
    }

    void commit(int expected) {
        if (undo.size() != expected) throw new IllegalStateException("Incomplete registration boundary");
        commit();
    }

    void commit() {
        if (closed) throw new IllegalStateException("Registration closed");
        committed = true;
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        if (!committed) {
            for (int i = undo.size() - 1; i >= 0; i--) {
                try {
                    undo.get(i).run();
                } catch (Throwable ignored) {
                    // Still attempt every remaining rollback. No catalog spoof is enabled on failure.
                }
            }
        }
        undo.clear();
    }
}
