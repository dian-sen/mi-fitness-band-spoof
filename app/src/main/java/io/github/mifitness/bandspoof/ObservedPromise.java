package io.github.mifitness.bandspoof;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/** Observes a Promise resolve while forwarding every original argument, return and exception. */
final class ObservedPromise {
    private ObservedPromise() {}

    static Object wrap(Class<?> promiseInterface, Object original, Consumer<Object> observer) {
        if (!promiseInterface.isInterface() || !promiseInterface.isInstance(original)) {
            throw new IllegalArgumentException("Expected the target Promise interface");
        }
        AtomicBoolean observed = new AtomicBoolean();
        return Proxy.newProxyInstance(promiseInterface.getClassLoader(),
                new Class<?>[] {promiseInterface}, (proxy, method, args) -> {
                    if (method.getName().equals("resolve") && args != null && args.length == 1
                            && observed.compareAndSet(false, true)) {
                        try {
                            observer.accept(args[0]);
                        } catch (RuntimeException ignored) {
                            // Observation must never replace the real network completion.
                        }
                    }
                    try {
                        return method.invoke(original, args);
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }
}
