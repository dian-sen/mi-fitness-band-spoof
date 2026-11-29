package io.github.mifitness.bandspoof;

import java.lang.reflect.Method;
import java.util.Objects;
import io.github.libxposed.api.XposedInterface;

/** Real libxposed API 102 interceptor; no Legacy API classes are referenced. */
final class ModernHookEngine implements HookEngine {
    private final XposedInterface framework;

    ModernHookEngine(XposedInterface framework) {
        this.framework = Objects.requireNonNull(framework, "framework");
    }

    @Override public HookCallback.Unhook hook(Method method, HookCallback callback) {
        XposedInterface.HookHandle handle = framework.hook(method)
                .setPriority(callback.priority)
                .setExceptionMode(XposedInterface.ExceptionMode.PASSTHROUGH)
                .setId("MiFitnessCatalogModel:" + method.toString())
                .intercept(chain -> {
                    HookCall call = new HookCall(method, chain.getThisObject(), chain.getArgs().toArray());
                    // API 102 getArgs() is immutable. Explicitly forward our modified argument array.
                    return HookDispatcher.invoke(call, callback, chain::proceed);
                });
        return handle::unhook;
    }
}
