package io.github.mifitness.bandspoof;

import java.net.URI;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.Consumer;

/** Fixed public metadata only. Never accepts a request/response body for logging. */
final class NetworkTrace {
    static final String PAID_PATH = "/ops/v1/paidwatchface/download";
    static final NetworkTrace INSTANCE = new NetworkTrace(ModuleLog::log);
    static final int TOTAL_LIMIT = 64;
    static final int EVENT_LIMIT = 8;
    enum Event { REGISTER, REQUEST, HTTP, CODE, CALLBACK, FAILURE }
    enum CodeKind { MISSING, NON_INTEGER, ZERO, NON_ZERO, TOO_LARGE, NOT_JSON }
    enum Stage { REGISTER, REQUEST, RESPONSE, PAYLOAD, CALLBACK, TRANSPORT }
    private final Consumer<String> logger;
    private final AtomicInteger total = new AtomicInteger();
    private final AtomicIntegerArray counts = new AtomicIntegerArray(Event.values().length);

    NetworkTrace(Consumer<String> logger) { this.logger = Objects.requireNonNull(logger); }

    static boolean matchesUrl(Object value) {
        if (!(value instanceof String)) return false;
        String url = (String) value;
        if (url.length() > 8192) return false;
        try {
            URI parsed = new URI(url);
            return ("https".equalsIgnoreCase(parsed.getScheme()) || "http".equalsIgnoreCase(parsed.getScheme()))
                    && parsed.getRawAuthority() != null && PAID_PATH.equals(parsed.getRawPath());
        } catch (Exception ignored) { return false; }
    }

    static CodeKind codeKind(Object value) {
        if (value == null) return CodeKind.MISSING;
        if (!(value instanceof Number)) return CodeKind.NON_INTEGER;
        double number = ((Number) value).doubleValue();
        if (!Double.isFinite(number) || number != Math.rint(number)
                || number < Integer.MIN_VALUE || number > Integer.MAX_VALUE) return CodeKind.NON_INTEGER;
        return number == 0 ? CodeKind.ZERO : CodeKind.NON_ZERO;
    }

    void registered(boolean ready) { emit(Event.REGISTER, "ready=" + ready); }
    void request() { emit(Event.REQUEST, "pathClass=PAID_DOWNLOAD"); }
    void http(int status) { emit(Event.HTTP, "status=" + (status >= 100 && status <= 599 ? status : -1)); }
    void code(Object value) {
        CodeKind kind = codeKind(value);
        String fields = "codeClass=" + kind;
        if (kind == CodeKind.ZERO || kind == CodeKind.NON_ZERO) fields += " code=" + ((Number) value).intValue();
        emit(Event.CODE, fields);
    }
    void unreadCode(CodeKind kind) {
        if (kind != CodeKind.TOO_LARGE && kind != CodeKind.NOT_JSON && kind != CodeKind.MISSING) return;
        emit(Event.CODE, "codeClass=" + kind);
    }
    void callback(boolean payloadObserved, boolean originalFailed) {
        emit(Event.CALLBACK, "payloadObserved=" + payloadObserved + " originalFailed=" + originalFailed
                + " binding=" + (payloadObserved ? "ORIGINAL_REFERENCE" : "UNOBSERVED"));
    }
    void failure(Stage stage, Throwable error) {
        String type = error == null ? "Unknown" : error.getClass().getName();
        if (type.length() > 180 || !type.matches("[A-Za-z0-9_.$]+")) type = "Unknown";
        emit(Event.FAILURE, "stage=" + stage + " type=" + type);
    }

    private void emit(Event event, String fields) {
        try {
            int index = event.ordinal();
            int count;
            do { count = counts.get(index); if (count >= EVENT_LIMIT) return; }
            while (!counts.compareAndSet(index, count, count + 1));
            int sequence;
            do { sequence = total.get(); if (sequence >= TOTAL_LIMIT) return; }
            while (!total.compareAndSet(sequence, sequence + 1));
            logger.accept("NETDIAG65 #" + (sequence + 1) + " " + event + " " + fields);
        } catch (Throwable ignored) { /* Observation can never change the original request. */ }
    }
}
