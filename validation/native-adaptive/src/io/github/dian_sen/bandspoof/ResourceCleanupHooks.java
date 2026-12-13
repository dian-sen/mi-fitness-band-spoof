package io.github.dian_sen.bandspoof;

/** Cleanup installer is outside the native 18-registration contract in this harness. */
final class ResourceCleanupHooks {
    private ResourceCleanupHooks() {}
    static void install(ClassLoader loader, HookEngine engine, DownloadOnlyResources resources) {}
}
