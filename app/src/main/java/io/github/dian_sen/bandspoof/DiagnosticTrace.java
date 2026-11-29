package io.github.dian_sen.bandspoof;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.Consumer;

/** Bounded technical observations only: never request bodies, identifiers, paths or exception messages. */
final class DiagnosticTrace {
    enum Event { ENTRY, VERSION, CONFIG, GUARD_REGISTER, RN_REGISTER, RN_LOAD, NATIVE_REGISTER,
        READ_OPERATION, READ_V4, READ_V2, READ_DETAIL, BUNDLE_SKIP, BLOCKED, FILE_REQUEST, FILE_RESULT, FAILURE }
    enum Match { MISSING, NON_STRING, EMPTY, SOURCE, TARGET, OTHER_VALID, INVALID }
    enum GuardPhase { NOT_STARTED, CONTRACT, RESOURCES, RNFS, REGISTRATION, ACTIVE }
    static final DiagnosticTrace INSTANCE = new DiagnosticTrace(ModuleLog::log, 128, 8);

    private final Consumer<String> logger;
    private final int totalLimit, eventLimit;
    private final AtomicInteger total = new AtomicInteger();
    private final AtomicIntegerArray counts = new AtomicIntegerArray(Event.values().length);
    private volatile GuardPhase guardPhase = GuardPhase.NOT_STARTED;

    DiagnosticTrace(Consumer<String> logger, int totalLimit, int eventLimit) {
        if (logger == null || totalLimit <= 0 || eventLimit <= 0)
            throw new IllegalArgumentException("Invalid diagnostic budget");
        this.logger = logger;
        this.totalLimit = totalLimit;
        this.eventLimit = eventLimit;
    }

    void entry(boolean mainProcess, int moduleApi) {
        emit(Event.ENTRY, "targetMain=" + mainProcess + " moduleApi=" + moduleApi);
    }

    void version(int code, boolean knownVersion) {
        emit(Event.VERSION, "versionCode=" + code + " knownVersion=" + knownVersion
                + " compatibility=CAPABILITY_PROBE");
    }

    void configuration(RemoteConfigSnapshot snapshot) {
        emit(Event.CONFIG, "complete=" + !snapshot.incomplete + " enabled=" + snapshot.policy.enabled
                + " spoof=" + snapshot.policy.spoofModel);
    }

    void guardPhase(GuardPhase phase) { if (phase != null) guardPhase = phase; }

    void guards(boolean installed) {
        emit(Event.GUARD_REGISTER, "installed=" + installed + " expected=18 phase=" + guardPhase);
    }

    void loader(boolean yrn, boolean registered) {
        emit(Event.RN_REGISTER, "kind=" + (yrn ? "YRN" : "REACT") + " registered=" + registered);
    }

    void loaderHit(boolean yrn, boolean redirected) {
        emit(Event.RN_LOAD, "kind=" + (yrn ? "YRN" : "REACT") + " redirected=" + redirected);
    }

    void nativeGroup(boolean registered) {
        emit(Event.NATIVE_REGISTER, "registered=" + registered + " expected=4");
    }

    static Match classify(Object value, ModelPolicy policy) {
        if (value == null) return Match.MISSING;
        if (!(value instanceof String text)) return Match.NON_STRING;
        if (text.isEmpty()) return Match.EMPTY;
        if (policy != null && text.equals(policy.sourceModel)) return Match.SOURCE;
        if (policy != null && text.equals(policy.targetModel)) return Match.TARGET;
        return ModelPolicy.isValidToken(text) ? Match.OTHER_VALID : Match.INVALID;
    }

    void nativeRead(String name, Match before, boolean changed) {
        Event event = switch (name == null ? "" : name) {
            case "getFaceOperationList" -> Event.READ_OPERATION;
            case "getFaceEntranceV4" -> Event.READ_V4;
            case "getFaceEntranceV2" -> Event.READ_V2;
            case "getFaceDetail" -> Event.READ_DETAIL;
            default -> null;
        };
        if (event != null) emit(event, "modelClass=" + (before == null ? Match.MISSING : before)
                + " changed=" + changed);
    }

    void bundleSkipped(String reason) {
        String category = switch (reason == null ? "" : reason) {
            case "unexpected_basename", "source_unavailable", "size_out_of_bounds",
                 "download_only_group_rejected", "anchor_or_markers_rejected" -> reason;
            default -> reason != null && reason.startsWith("unknown_sha256=") ? "unknown_sha256" : "other";
        };
        emit(Event.BUNDLE_SKIP, "reason=" + category);
    }

    void fileRequest() {
        emit(Event.FILE_REQUEST, "pathClass=WATCHFACE");
    }

    void fileResult(int status, boolean metadataComplete) {
        int boundedStatus = status >= 100 && status <= 599 ? status : -1;
        emit(Event.FILE_RESULT, "httpStatus=" + boundedStatus + " metadataComplete=" + metadataComplete);
    }

    void blocked(Method method) {
        if (method == null) return;
        emit(Event.BLOCKED, "owner=" + symbol(method.getDeclaringClass().getName())
                + " method=" + symbol(method.getName()));
    }

    void failure(Event where, Throwable failure) {
        emit(Event.FAILURE, "at=" + (where == null ? "UNKNOWN" : where.name())
                + " type=" + (failure == null ? "none" : symbol(failure.getClass().getName()))
                + " guardPhase=" + guardPhase);
    }

    private static String symbol(String value) {
        if (value == null || value.length() > 180 || !value.matches("[A-Za-z0-9_.$]+")) return "redacted";
        return value;
    }

    private void emit(Event event, String technical) {
        try {
            int index = event.ordinal();
            int seen;
            do {
                seen = counts.get(index);
                if (seen >= eventLimit) return;
            } while (!counts.compareAndSet(index, seen, seen + 1));
            int emitted;
            do {
                emitted = total.get();
                if (emitted >= totalLimit) return;
            } while (!total.compareAndSet(emitted, emitted + 1));
            logger.accept("DIAG64 #" + (emitted + 1) + " " + event + " " + technical);
        } catch (Throwable ignored) {
            // Diagnostic failure cannot alter callbacks, original results or transfer safety.
        }
    }
}
