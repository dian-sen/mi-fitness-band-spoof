package io.github.mifitness.bandspoof;

import java.util.function.Consumer;

/** Diagnostics must never reset a safety gate or throw into an application callback. */
final class ModuleLog {
    private static volatile Consumer<String> sink = ignored -> {};

    private ModuleLog() {}

    static void attach(Consumer<String> logger) {
        if (logger != null) sink = logger;
    }

    static void log(String message) {
        try {
            sink.accept("[MiFitnessCatalogModel] " + message);
        } catch (Throwable ignored) {
            // A failed logger is not permission to run a blocked transfer.
        }
    }
}
