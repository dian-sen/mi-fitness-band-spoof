package io.github.mifitness.bandspoof;
import java.util.ArrayList;
import java.util.List;
/** OFFLINE TEST STUB: records only the diagnostics referenced by the compiled hooks. */
final class DiagnosticTrace {
    enum Event { RN_REGISTER, RN_LOAD, NATIVE_REGISTER }
    enum Match { MISSING, NON_STRING, EMPTY, SOURCE, TARGET, OTHER_VALID, INVALID }
    static final DiagnosticTrace INSTANCE = new DiagnosticTrace();
    final List<String> events = new ArrayList<>();
    void bundleSkipped(String reason) { events.add("skip:" + reason); }
    void loader(boolean yrn, boolean registered) { events.add("loader:" + yrn + ":" + registered); }
    void loaderHit(boolean yrn, boolean redirected) { events.add("hit:" + yrn + ":" + redirected); }
    void failure(Event event, Throwable failure) { events.add("failure:" + event + ":" + failure.getClass().getName()); }
    void nativeGroup(boolean registered) { events.add("native:" + registered); }
    void nativeRead(String name, Match before, boolean changed) { events.add("native-read:" + name); }
    // Not exercised here: native request classes are absent from this isolated classpath.
    static Match classify(Object value, ModelPolicy policy) { return Match.MISSING; }
    private DiagnosticTrace() { }
}
