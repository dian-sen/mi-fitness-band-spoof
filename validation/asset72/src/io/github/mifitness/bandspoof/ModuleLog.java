package io.github.mifitness.bandspoof;
import java.util.ArrayList;
import java.util.List;
/** OFFLINE TEST STUB: captures diagnostic lines; no Android/Xposed logging. */
final class ModuleLog {
    static final List<String> lines = new ArrayList<>();
    static void log(String message) { lines.add(message); }
    static void reset() { lines.clear(); }
    private ModuleLog() { }
}
