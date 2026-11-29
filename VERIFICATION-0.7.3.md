# 0.7.3-assettrace verification

2026-11-28. This is a diagnostic-only build for the still-unresolved 3.61.0 download failure. It adds bounded asset-factory callback correlation; it does not claim the failure is fixed.

## Build and tests

| Check | Result |
|---|---|
| Gradle | :app:testDebugUnitTest and :app:assembleDebug passed; 45 actionable tasks (8 executed, 37 up-to-date) |
| JVM unit tests | 27 suites / 206 tests; failures, errors, skipped: 0 |
| Asset loader integration | 51 scenarios / 473 checks; failures: 0 |
| Derived COMMON/DIAL output hashes | All seven comparable outputs match the 0.7.2 baseline exactly |
| JDK / Android SDK | JDK 21, SDK 37, Gradle 9.4.1 wrapper |

The integration harness compiles the real production patcher and hook classes against explicit Android/RN test doubles. It is not Android, LSPosed, React Native, Hermes, network, or server verification.

## APK

- Package: io.github.mifitness.bandspoof; version 0.7.3-assettrace / 19; minSdk 26; targetSdk 29.
- Modern API/service 102 metadata, CatalogHook entry and com.mi.health scope; no Legacy entry/types or bundled framework API definitions.
- 5 DEX files; 4507 COUI class definitions; AssetFactoryTrace and ASSETTRACE73 strings present in DEX.
- Four ABI libraries stored uncompressed, ZIP data offsets 16 KiB aligned, ELF PT_LOAD alignments at least 16 KiB.
- Existing upgrade test certificate SHA-256: 13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f; v2/v3 signatures and zipalign verification passed.
- APK bytes: 13745910; SHA-256: 5c7086488f8219cc4eea6206af3128abc9199ae856556cd4bf4b11081fe21ebf.

## Diagnostic boundary

The new ASSETTRACE73 events correlate asset-factory ENTER, at most one sanitized SKIP, and OUTCOME within one process callback. IDs are not server/request IDs, and the per-process budget is 16 callbacks. No new trace does not prove the hook was not called. REDIRECTED means only a derived-file loader was created; it does not prove script execution or successful download. The 0.7.2 inherited module logs may still include bundle SHA values; only the new ASSETTRACE73 records redact the digest value.

The 2026-11-28 02:14–02:15 log contained four HTTP 200 paid requests with business payloads unobserved, two unclassified bundle hashes and no current asset callback records. The archive ended before the full reported 02:15–02:17 interval. The failure cause remains unknown. No physical device, app data, network endpoint, trial entitlement, purchase flow, BLE, or UI was exercised for this build.
