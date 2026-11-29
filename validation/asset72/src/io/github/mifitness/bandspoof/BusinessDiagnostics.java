package io.github.mifitness.bandspoof;
/** OFFLINE TEST STUB: an explicitly controlled ready() bit, not an RNFS receiver. */
public final class BusinessDiagnostics {
    static boolean simulatedReady;
    public static boolean ready() { return simulatedReady; }
    private BusinessDiagnostics() { }
}
