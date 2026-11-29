package io.github.mifitness.bandspoof;

/** Framework-neutral before/after contract shared by all verified hooks. */
abstract class HookCallback {
    interface Unhook { void unhook(); }
    static final int PRIORITY_HIGHEST = 10_000;
    final int priority;

    HookCallback(int priority) { this.priority = priority; }
    HookCallback() { this(50); }

    protected void beforeHookedMethod(HookCall call) throws Throwable {}
    protected void afterHookedMethod(HookCall call) throws Throwable {}
}
