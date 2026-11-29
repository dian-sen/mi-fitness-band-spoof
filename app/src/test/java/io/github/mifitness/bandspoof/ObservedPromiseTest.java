package io.github.mifitness.bandspoof;

import static org.junit.Assert.*;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;

public class ObservedPromiseTest {
    public interface TestPromise {
        void resolve(Object result);
        void reject(String code, String message);
        void reject(String code, Throwable failure);
    }

    private static final class Original implements TestPromise {
        Object resolved;
        int resolveCount;
        String code;
        Object rejected;
        RuntimeException failure;
        @Override public void resolve(Object result) {
            if (failure != null) throw failure;
            resolved = result;
            resolveCount++;
        }
        @Override public void reject(String code, String message) {
            this.code = code;
            rejected = message;
        }
        @Override public void reject(String code, Throwable failure) {
            this.code = code;
            rejected = failure;
        }
    }

    @Test public void preservesResultIdentityAndObservesOnlyOnce() {
        Original original = new Original();
        AtomicInteger observed = new AtomicInteger();
        Object result = new Object();
        TestPromise proxy = (TestPromise) ObservedPromise.wrap(TestPromise.class, original,
                value -> { assertSame(result, value); observed.incrementAndGet(); });
        proxy.resolve(result);
        proxy.resolve(result);
        assertSame(result, original.resolved);
        assertEquals(2, original.resolveCount);
        assertEquals(1, observed.get());
    }

    @Test public void forwardsBothRejectionOverloadsWithoutObservation() {
        Original original = new Original();
        TestPromise proxy = (TestPromise) ObservedPromise.wrap(TestPromise.class, original,
                result -> fail("Rejection must not be observed as a download"));
        proxy.reject("403", "Original access denied");
        assertEquals("403", original.code);
        assertEquals("Original access denied", original.rejected);
        Throwable failure = new IllegalStateException("Original network failure");
        proxy.reject("EIO", failure);
        assertEquals("EIO", original.code);
        assertSame(failure, original.rejected);
        assertEquals(0, original.resolveCount);
    }

    @Test public void observerFailureDoesNotChangeOriginalCompletion() {
        Original original = new Original();
        Object result = new Object();
        TestPromise proxy = (TestPromise) ObservedPromise.wrap(TestPromise.class, original,
                value -> { throw new IllegalStateException("observer unavailable"); });
        proxy.resolve(result);
        assertSame(result, original.resolved);
        assertEquals(1, original.resolveCount);
    }

    @Test public void originalExceptionIsNotSwallowedOrWrapped() {
        Original original = new Original();
        original.failure = new IllegalStateException("Original promise exception");
        TestPromise proxy = (TestPromise) ObservedPromise.wrap(TestPromise.class, original, value -> {});
        try {
            proxy.resolve(new Object());
            fail("Expected original exception");
        } catch (IllegalStateException failure) {
            assertSame(original.failure, failure);
        }
    }

    @Test public void rejectsAnIncompatibleDelegate() {
        assertThrows(IllegalArgumentException.class,
                () -> ObservedPromise.wrap(TestPromise.class, new Object(), result -> {}));
    }
}
