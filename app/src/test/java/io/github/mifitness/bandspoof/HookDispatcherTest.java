package io.github.mifitness.bandspoof;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public final class HookDispatcherTest {
    private static Object sample(Object value) { return value; }
    private static HookCall call(Object... args) throws Exception {
        Method method = HookDispatcherTest.class.getDeclaredMethod("sample", Object.class);
        return new HookCall(method, null, args);
    }

    @Test public void forwardsModifiedArrayNotOriginalImmutableFrameworkArgs() throws Throwable {
        Object[] original = {"source"};
        HookCall call = call(original.clone());
        Object result = HookDispatcher.invoke(call, new HookCallback() {
            @Override protected void beforeHookedMethod(HookCall c) { c.args[0] = "target"; }
        }, args -> args[0]);
        assertEquals("target", result);
        assertEquals("source", original[0]);
    }

    @Test public void earlyFailureResultNeverInvokesOriginal() throws Throwable {
        AtomicInteger calls = new AtomicInteger();
        Object result = HookDispatcher.invoke(call("file"), new HookCallback() {
            @Override protected void beforeHookedMethod(HookCall c) { c.setResult(-1); }
        }, args -> { calls.incrementAndGet(); return 0; });
        assertEquals(-1, result);
        assertEquals(0, calls.get());
    }

    @Test public void originalResultIsUnchanged() throws Throwable {
        Object result = new Object();
        assertSame(result, HookDispatcher.invoke(call("a"), new HookCallback() {}, args -> result));
    }

    @Test public void originalExceptionRunsAfterCleanupAndKeepsIdentity() throws Exception {
        RuntimeException failure = new RuntimeException("original");
        AtomicInteger after = new AtomicInteger();
        try {
            HookDispatcher.invoke(call("a"), new HookCallback() {
                @Override protected void afterHookedMethod(HookCall c) {
                    assertSame(failure, c.getThrowable());
                    after.incrementAndGet();
                }
            }, args -> { throw failure; });
            fail();
        } catch (Throwable thrown) { assertSame(failure, thrown); }
        assertEquals(1, after.get());
    }

    @Test public void beforeFailureCannotProtectivelyResumeOriginal() throws Exception {
        Error failure = new AssertionError("gate failure");
        AtomicInteger original = new AtomicInteger();
        try {
            HookDispatcher.invoke(call("a"), new HookCallback() {
                @Override protected void beforeHookedMethod(HookCall c) { throw failure; }
            }, args -> { original.incrementAndGet(); return null; });
            fail();
        } catch (Throwable thrown) { assertSame(failure, thrown); }
        assertEquals(0, original.get());
    }

    @Test public void stateExtrasAreIsolatedPerInvocation() throws Exception {
        HookCall first = call("a"), second = call("b");
        first.setObjectExtra("scope", 1);
        assertEquals(1, first.getObjectExtra("scope"));
        assertNull(second.getObjectExtra("scope"));
    }

    @Test public void afterMayReplaceResultUsingExplicitContract() throws Throwable {
        assertEquals("after", HookDispatcher.invoke(call("a"), new HookCallback() {
            @Override protected void afterHookedMethod(HookCall c) { c.setResult("after"); }
        }, args -> "original"));
    }

    @Test public void originalExceptionStillRestoresEditorScope() throws Exception {
        FaceEditContext context = new FaceEditContext();
        RuntimeException failure = new RuntimeException("editor");
        try {
            HookDispatcher.invoke(call("a"), new HookCallback() {
                @Override protected void beforeHookedMethod(HookCall c) {
                    c.setObjectExtra("scope", context.enter());
                }
                @Override protected void afterHookedMethod(HookCall c) {
                    ((FaceEditContext.Scope) c.getObjectExtra("scope")).close();
                }
            }, args -> { assertTrue(context.active()); throw failure; });
            fail();
        } catch (Throwable thrown) { assertSame(failure, thrown); }
        assertFalse(context.active());
    }
}
