package io.github.mifitness.bandspoof;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Per-invocation state; never retains a framework Chain outside its interceptor. */
final class HookCall {
    final Method method;
    final Object thisObject;
    final Object[] args;
    private Object result;
    private Throwable throwable;
    private boolean returnEarly;
    private Map<String, Object> extras;

    HookCall(Method method, Object thisObject, Object[] args) {
        this.method = Objects.requireNonNull(method, "method");
        this.thisObject = thisObject;
        this.args = Objects.requireNonNull(args, "args");
    }

    Object getResult() { return result; }
    Throwable getThrowable() { return throwable; }
    boolean hasThrowable() { return throwable != null; }
    boolean returnsEarly() { return returnEarly; }

    void setResult(Object result) {
        this.result = result;
        throwable = null;
        returnEarly = true;
    }

    void setThrowable(Throwable throwable) {
        this.throwable = Objects.requireNonNull(throwable, "throwable");
        result = null;
        returnEarly = true;
    }

    void originalCompleted(Object result, Throwable throwable) {
        this.result = result;
        this.throwable = throwable;
    }

    void setObjectExtra(String key, Object value) {
        if (extras == null) extras = new HashMap<>();
        extras.put(key, value);
    }

    Object getObjectExtra(String key) {
        return extras == null ? null : extras.get(key);
    }
}
