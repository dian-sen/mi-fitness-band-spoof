# Mi Fitness watch-face catalog model selection

A Modern LSPosed module that selects a watch-face catalog model, preserves original downloaded resources, and prevents their installation onto a device.

**0.7.5-dialcatalog / versionCode 21.** The testing user confirmed successful Mi Fitness 3.61.0 adaptation on 2026-11-28, after earlier successful catalog, trial and download tests on 3.59.1 and 3.59.2. User reports are recorded separately from offline test evidence.

[中文](README.md) · [Usage](docs/USAGE.md) · [Compatibility](docs/COMPATIBILITY.md) · [Build](docs/BUILDING.md) · [Validation](docs/VALIDATION.md)

[Download APK and full source](https://github.com/dian-sen/mi-fitness-band-spoof/releases/latest) · [Repository](https://github.com/dian-sen/mi-fitness-band-spoof) · [Issues](https://github.com/dian-sen/mi-fitness-band-spoof/issues)

The GitHub Release is published and all five assets passed anonymous download and SHA-256 verification. [LSPosed appeal #2845](https://github.com/Xposed-Modules-Repo/submission/issues/2845) is awaiting human review; the module is not yet listed. See [publication status](docs/PUBLICATION_STATUS.md).

## Requirements

- Target: com.mi.health main process, exact pairs 3.59.1/359001, 3.59.2/359002, 3.61.0/361000.
- Framework: Modern libxposed API102 and official remote preferences. Legacy-only API93 is unsupported.
- Reliable descriptor retention requires Android8.1/API27 or newer; manifest minSdk is26.
- Different source/target models enable scoped model synchronization; equal models select download-only mode.

Install, enable the Mi Fitness scope, connect settings to the active framework, select models, save and wait for confirmed remote commit, then force-stop and reopen Mi Fitness. Verified originals are preferentially exported to Download/MiFitness-DownloadOnly. A foreign-model file does not become compatible with the real band.

## Changes and verification

The native device preview and internal RN market use different request chains. A 3.61.0-only DIAL boundary covers20 read routes/23 call sites before COMMON encryption and isolates7 market cache keys. Existing3.59.1/3.59.2 behavior remains. Full SHA, size, unique-anchor and mandatory protection gates are retained.

Purchase/trial eligibility, did, authorization, license/sign and original responses remain. All18 protection registrations must commit before spoofing. The catalog has83 presets, including56 firmware-archive additions with unconfirmed watch-face capability.

Build with JDK21, Android SDK37 and the included Gradle9.4.1 wrapper: ./gradlew :app:testDebugUnitTest :app:assembleDebug --console=plain. The tested build passed30 suites/222 JVM tests. Vendor-fixture tests need caller-owned originals; target APKs and full vendor scripts are not distributed.

The release reuses the same signed debug APK that received successful user feedback. Local/CI debug builds normally use a different certificate. No signing key, account data, raw user logs or local SDK configuration is published. No project-wide source license has been selected; see [third-party notices](THIRD_PARTY_NOTICES.md). Historical reports retain their original scope; current support is documented in the compatibility guide.
