package io.github.mifitness.bandspoof;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONException;
import org.json.JSONObject;

/** Optional, read-only metadata observation. No request/body/response is replaced or consumed twice. */
final class PaidDownloadDiagnostics {
    private static final String SCOPE_KEY = "MiFitnessNetworkObservation65";
    private static final int MAX_JSON_CHARS = 65536;

    static void install(ClassLoader loader, HookEngine engine) {
        AtomicBoolean ready = new AtomicBoolean();
        try {
            Contract c = new Contract(loader);
            try (HookRegistration registration = new HookRegistration()) {
                registration.add(engine.hook(c.sendRequest, new HookCallback() {
                    @Override protected void beforeHookedMethod(HookCall call) {
                        if (!ready.get()) return;
                        try {
                            if (NetworkTrace.matchesUrl(call.args[1])) NetworkTrace.INSTANCE.request();
                        } catch (Throwable failure) { observeFailure(NetworkTrace.Stage.REQUEST, failure); }
                    }
                })::unhook);
                registration.add(engine.hook(c.onResponse, new HookCallback() {
                    @Override protected void beforeHookedMethod(HookCall call) {
                        if (!ready.get()) return;
                        NetworkObservationContext.Scope scope = null;
                        boolean attached = false;
                        try {
                            // Even an unrelated nested callback shadows the outer paid scope.
                            scope = NetworkObservationContext.enter();
                            call.setObjectExtra(SCOPE_KEY, scope);
                            attached = true;
                            Object response = call.args[1];
                            Object request = c.responseRequest.invoke(response);
                            if (!c.matchesRequest(request)) return;
                            scope.expectPaidBody(c.responseBody.invoke(response));
                            int status = (Integer) c.responseCode.invoke(response);
                            NetworkTrace.INSTANCE.http(status);
                        } catch (Throwable failure) {
                            if (scope != null && !attached) try { scope.close(); } catch (Throwable ignored) {}
                            observeFailure(NetworkTrace.Stage.RESPONSE, failure);
                        }
                    }
                    @Override protected void afterHookedMethod(HookCall call) {
                        try {
                            Object value = call.getObjectExtra(SCOPE_KEY);
                            if (!(value instanceof NetworkObservationContext.Scope)) return;
                            NetworkObservationContext.Scope scope = (NetworkObservationContext.Scope) value;
                            scope.close();
                            if (scope.isPaidResponse())
                                NetworkTrace.INSTANCE.callback(scope.hasPayload(), call.hasThrowable());
                        } catch (Throwable failure) { observeFailure(NetworkTrace.Stage.CALLBACK, failure); }
                    }
                })::unhook);
                registration.add(engine.hook(c.onFailure, new HookCallback() {
                    @Override protected void beforeHookedMethod(HookCall call) {
                        if (!ready.get()) return;
                        try {
                            Object request = c.callRequest.invoke(call.args[0]);
                            if (c.matchesRequest(request)) observeFailure(NetworkTrace.Stage.TRANSPORT, (Throwable) call.args[1]);
                        } catch (Throwable failure) { observeFailure(NetworkTrace.Stage.TRANSPORT, failure); }
                    }
                })::unhook);
                registration.add(engine.hook(c.bodyString, new HookCallback() {
                    @Override protected void afterHookedMethod(HookCall call) {
                        if (!ready.get()) return;
                        try {
                            NetworkObservationContext.Scope scope = NetworkObservationContext.current();
                            if (scope == null || !scope.matchesBody(call.thisObject)) return;
                            scope.payloadObserved();
                            if (call.hasThrowable()) {
                                observeFailure(NetworkTrace.Stage.PAYLOAD, call.getThrowable());
                                return;
                            }
                            Object result = call.getResult();
                            if (!(result instanceof String)) {
                                NetworkTrace.INSTANCE.unreadCode(NetworkTrace.CodeKind.MISSING);
                                return;
                            }
                            String text = (String) result;
                            if (text.length() > MAX_JSON_CHARS) {
                                NetworkTrace.INSTANCE.unreadCode(NetworkTrace.CodeKind.TOO_LARGE);
                                return;
                            }
                            try {
                                JSONObject metadata = new JSONObject(text);
                                NetworkTrace.INSTANCE.code(metadata.opt("code"));
                            } catch (JSONException malformedOrEncrypted) {
                                NetworkTrace.INSTANCE.unreadCode(NetworkTrace.CodeKind.NOT_JSON);
                            }
                        } catch (Throwable failure) { observeFailure(NetworkTrace.Stage.PAYLOAD, failure); }
                    }
                })::unhook);
                registration.commit();
                ready.set(true);
                NetworkTrace.INSTANCE.registered(true);
            }
        } catch (Throwable failure) {
            NetworkTrace.INSTANCE.registered(false);
            observeFailure(NetworkTrace.Stage.REGISTER, failure);
            // Optional observation failure cannot disable the already committed download-only guard.
        }
    }

    private static void observeFailure(NetworkTrace.Stage stage, Throwable error) {
        try { NetworkTrace.INSTANCE.failure(stage, error); } catch (Throwable ignored) {}
    }

    private static final class Contract {
        final Method sendRequest, onResponse, onFailure, bodyString;
        final Method responseRequest, responseCode, responseBody, callRequest, requestUrl, encodedPath;
        Contract(ClassLoader loader) throws ReflectiveOperationException {
            Class<?> module = Class.forName("com.facebook.react.modules.network.NetworkingModule", false, loader);
            Class<?> callback = Class.forName("com.facebook.react.modules.network.NetworkingModule$b", false, loader);
            Class<?> call = Class.forName("okhttp3.Call", false, loader);
            Class<?> response = Class.forName("okhttp3.Response", false, loader);
            Class<?> request = Class.forName("okhttp3.Request", false, loader);
            Class<?> url = Class.forName("okhttp3.HttpUrl", false, loader);
            Class<?> body = Class.forName("okhttp3.ResponseBody", false, loader);
            Class<?> array = Class.forName("com.facebook.react.bridge.ReadableArray", false, loader);
            Class<?> map = Class.forName("com.facebook.react.bridge.ReadableMap", false, loader);
            sendRequest = hookMethod(module, "sendRequestInternal", void.class,
                    String.class, String.class, int.class, array, map, String.class, boolean.class, int.class, boolean.class);
            onResponse = hookMethod(callback, "onResponse", void.class, call, response);
            onFailure = hookMethod(callback, "onFailure", void.class, call, IOException.class);
            bodyString = hookMethod(body, "string", String.class);
            responseRequest = getter(response, "request", request);
            responseCode = getter(response, "code", int.class);
            responseBody = getter(response, "body", body);
            callRequest = getter(call, "request", request);
            requestUrl = getter(request, "url", url);
            encodedPath = getter(url, "encodedPath", String.class);
        }
        boolean matchesRequest(Object request) throws ReflectiveOperationException {
            Object url = requestUrl.invoke(request);
            return NetworkTrace.PAID_PATH.equals(encodedPath.invoke(url));
        }
        private static Method getter(Class<?> owner, String name, Class<?> result) throws NoSuchMethodException {
            Method method = owner.getMethod(name);
            if (method.getReturnType() != result || Modifier.isStatic(method.getModifiers()))
                throw new NoSuchMethodException("Unexpected metadata getter");
            return method;
        }
        private static Method hookMethod(Class<?> owner, String name, Class<?> result, Class<?>... args) throws NoSuchMethodException {
            Method method = owner.getDeclaredMethod(name, args);
            int flags = method.getModifiers();
            if (method.getReturnType() != result || Modifier.isStatic(flags)
                    || Modifier.isAbstract(flags) || Modifier.isNative(flags))
                throw new NoSuchMethodException("Unexpected observation method contract");
            method.setAccessible(true);
            return method;
        }
    }
    private PaidDownloadDiagnostics() {}
}
