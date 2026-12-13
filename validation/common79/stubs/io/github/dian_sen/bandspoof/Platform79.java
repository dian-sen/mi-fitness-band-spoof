package io.github.dian_sen.bandspoof;
final class CatalogHook { static void log(String text){ModuleLog.log(text);} }
final class AssetFactoryTrace {static final AssetFactoryTrace INSTANCE=new AssetFactoryTrace();void skipped(String ignored){} }
final class DiagnosticTrace {static final DiagnosticTrace INSTANCE=new DiagnosticTrace();void bundleSkipped(String ignored){} }
