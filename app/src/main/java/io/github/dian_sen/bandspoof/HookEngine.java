package io.github.dian_sen.bandspoof;

import java.lang.reflect.Method;

/** Returns an idempotent unhook action for transactional registration. */
interface HookEngine {
    HookCallback.Unhook hook(Method method, HookCallback callback);
}
