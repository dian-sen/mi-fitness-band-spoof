package io.github.mifitness.bandspoof;

/** Preserves original results/exceptions while still running after-hooks for cleanup. */
final class HookDispatcher {
    @FunctionalInterface interface Original {
        Object proceed(Object[] arguments) throws Throwable;
    }

    private HookDispatcher() {}

    static Object invoke(HookCall call, HookCallback callback, Original original) throws Throwable {
        // A before-hook failure must never make a safety gate silently run the original.
        // The Modern adapter explicitly uses PASSTHROUGH, not the framework's protective fallback.
        callback.beforeHookedMethod(call);
        if (!call.returnsEarly()) {
            try {
                call.originalCompleted(original.proceed(call.args), null);
            } catch (Throwable failure) {
                call.originalCompleted(null, failure);
            }
        }
        callback.afterHookedMethod(call);
        if (call.hasThrowable()) throw call.getThrowable();
        return call.getResult();
    }
}
