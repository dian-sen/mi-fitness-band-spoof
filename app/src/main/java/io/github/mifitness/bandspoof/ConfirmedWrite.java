package io.github.mifitness.bandspoof;

import java.util.function.BooleanSupplier;

/** Failed remote commit may dirty the SDK's optimistic cache; quarantine until a new connection. */
final class ConfirmedWrite {
    private boolean usable = true;

    boolean usable() { return usable; }

    boolean commit(BooleanSupplier write) {
        if (!usable) return false;
        try {
            if (write.getAsBoolean()) return true;
        } catch (Throwable ignored) {
            // No cache/read-back fallback can turn an unconfirmed RPC into success.
        }
        usable = false;
        return false;
    }
}
