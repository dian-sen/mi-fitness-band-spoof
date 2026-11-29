package io.github.dian_sen.bandspoof;
/** OFFLINE TEST STUB: excludes the actual Xposed module entry and device configuration. */
final class CatalogHook {
    static void log(String message) { ModuleLog.log(message); }
    private CatalogHook() { }
}
