package io.github.dian_sen.bandspoof;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public final class ReactDownloadObserverSignatureTest {
    interface ReadMap { String getString(String key); }
    static class Concrete {
        public void downloadFile(ReadMap values, Object promise) { }
        public static void staticDownload(ReadMap values, Object promise) { }
        public native void nativeDownload(ReadMap values, Object promise);
        public Object wrongResult(ReadMap values, Object promise) { return null; }
        public static String staticGetString(String key) { return ""; }
    }
    abstract static class Abstract { public abstract void downloadFile(ReadMap values, Object promise); }

    @Test public void onlyConcreteInstanceDownloadBodiesCanBeHooked() throws Exception {
        Method exact = Concrete.class.getMethod("downloadFile", ReadMap.class, Object.class);
        assertSame(exact, ReactDownloadObserver.concrete(exact));
        for (String name : new String[]{"staticDownload", "nativeDownload", "wrongResult"}) {
            Method miss = Concrete.class.getMethod(name, ReadMap.class, Object.class);
            assertThrows(NoSuchMethodException.class, () -> ReactDownloadObserver.concrete(miss));
        }
        assertThrows(NoSuchMethodException.class, () -> ReactDownloadObserver.concrete(
                Abstract.class.getMethod("downloadFile", ReadMap.class, Object.class)));
    }
    @Test public void reflectiveInterfaceMethodsRemainValidButStaticNearMissesDoNot() throws Exception {
        Method method = ReadMap.class.getMethod("getString", String.class);
        assertSame(method, ReactDownloadObserver.required(method, String.class));
        assertThrows(NoSuchMethodException.class, () -> ReactDownloadObserver.required(method, Object.class));
        assertThrows(NoSuchMethodException.class, () -> ReactDownloadObserver.required(
                Concrete.class.getMethod("staticGetString", String.class), String.class));
    }
}
