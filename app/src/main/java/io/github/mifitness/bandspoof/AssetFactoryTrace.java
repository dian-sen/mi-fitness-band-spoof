package io.github.mifitness.bandspoof;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/** Path-free, bounded correlation for the native asset-loader callback. */
final class AssetFactoryTrace {
    enum Outcome { ORIGINAL_THROWABLE, ORIGINAL_RESULT_REJECTED, ARGUMENTS_REJECTED,
        NO_REDIRECT, REDIRECTED, FILE_FACTORY_REJECTED, PATCH_ERROR }

    static final AssetFactoryTrace INSTANCE = new AssetFactoryTrace(ModuleLog::log, 16);

    static final class Call {
        final int id;
        final Call parent;
        final AtomicBoolean skipReported = new AtomicBoolean();

        Call(int id, Call parent) { this.id = id; this.parent = parent; }
    }

    private final Consumer<String> logger;
    private final int callbackLimit;
    private final AtomicInteger issued = new AtomicInteger();
    private final ThreadLocal<Call> active = new ThreadLocal<>();

    AssetFactoryTrace(Consumer<String> logger, int callbackLimit) {
        if (logger == null || callbackLimit <= 0) throw new IllegalArgumentException("Invalid asset trace budget");
        this.logger = logger;
        this.callbackLimit = callbackLimit;
    }

    Call enter() {
        Call parent = null;
        try { parent = active.get(); } catch (Throwable ignored) { }
        Call call = new Call(reserveId(), parent);
        try {
            active.set(call);
            if (call.id != 0) emit(call.id, "ENTER", "");
        } catch (Throwable ignored) {
            // Diagnostics cannot affect the factory callback.
        }
        return call;
    }

    void skipped(String reason) {
        try {
            Call call = active.get();
            if (call == null || call.id == 0 || !call.skipReported.compareAndSet(false, true)) return;
            emit(call.id, "SKIP", " reason=" + category(reason));
        } catch (Throwable ignored) {
            // Diagnostics cannot affect bundle processing.
        }
    }

    void finish(Call call, Outcome outcome) {
        if (call == null) return;
        try {
            if (call.id != 0) emit(call.id, "OUTCOME", " state=" + (outcome == null ? Outcome.PATCH_ERROR : outcome));
        } catch (Throwable ignored) {
            // Diagnostics cannot affect the factory callback.
        } finally {
            try {
                if (active.get() == call) {
                    if (call.parent == null) active.remove();
                    else active.set(call.parent);
                }
            } catch (Throwable ignored) { }
        }
    }

    private int reserveId() {
        int value;
        do {
            value = issued.get();
            if (value >= callbackLimit) return 0;
        } while (!issued.compareAndSet(value, value + 1));
        return value + 1;
    }

    private void emit(int id, String event, String detail) {
        try { logger.accept("ASSETTRACE73 #" + id + " " + event + " source=ASSET" + detail); }
        catch (Throwable ignored) { }
    }

    private static String category(String reason) {
        if (reason == null) return "other";
        return switch (reason) {
            case "unexpected_basename", "source_unavailable", "size_out_of_bounds",
                    "download_only_group_rejected", "anchor_or_markers_rejected" -> reason;
            default -> reason.startsWith("unknown_sha256=") ? "unknown_sha256" : "other";
        };
    }
}
