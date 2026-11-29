# Mi Fitness watch-face catalog model selection

A Modern LSPosed module that selects a watch-face catalog model, preserves original downloaded resources, and prevents their installation onto a device.

**0.7.6-owner-package / versionCode 22.** The testing user confirmed successful Mi Fitness 3.61.0 adaptation on 2026-11-28, after earlier successful catalog, trial and download tests on 3.59.1 and 3.59.2. User reports are recorded separately from offline test evidence.

[中文](README.md) · [Usage](docs/USAGE.md) · [Compatibility](docs/COMPATIBILITY.md) · [Build](docs/BUILDING.md) · [Validation](docs/VALIDATION.md)

[Download APK and full source](https://github.com/dian-sen/mi-fitness-band-spoof/releases/latest) · [Repository](https://github.com/dian-sen/mi-fitness-band-spoof) · [Issues](https://github.com/dian-sen/mi-fitness-band-spoof/issues)

The project source and release are being updated for the owner-qualified package ID. A fresh LSPosed automatic submission will be opened as dian-sen; submission acceptance, repository invitation, release assets and directory listing are separate steps. See [publishing](docs/PUBLISHING.md).

## Requirements

- Target: com.mi.health main process, exact pairs 3.59.1/359001, 3.59.2/359002, 3.61.0/361000.
- Framework: Modern libxposed API102 and official remote preferences. Legacy-only API93 is unsupported.
- Reliable descriptor retention requires Android8.1/API27 or newer; manifest minSdk is26.
- Different source/target models enable scoped model synchronization; equal models select download-only mode.

Install, enable the Mi Fitness scope, connect settings to the active framework, select models, save and wait for confirmed remote commit, then force-stop and reopen Mi Fitness. Verified originals are preferentially exported to Download/MiFitness-DownloadOnly. A foreign-model file does not become compatible with the real band.

## Package migration

Version 0.7.6 changes the application ID from io.github.mifitness.bandspoof to io.github.dian_sen.bandspoof to meet the LSPosed automatic namespace rule. It is a separate installation and does not inherit the old package preferences. The watch-face, trial/download and installation-protection implementation is carried forward from the user-confirmed 0.7.5 release; no hook logic was changed for this package migration.

Purchase/trial eligibility, did, authorization, license/sign and original responses remain. All18 protection registrations must commit before spoofing. The catalog has83 presets, including56 firmware-archive additions with unconfirmed watch-face capability.

Build with JDK21, Android SDK37 and the included Gradle9.4.1 wrapper: ./gradlew :app:testDebugUnitTest :app:assembleDebug --console=plain. The tested build passed 30 suites / 223 JVM tests, with no failures, errors or skips. Vendor-fixture tests need caller-owned originals; target APKs and full vendor scripts are not distributed.

The new application ID cannot update the old package in place. See [migration instructions](docs/OWNER-PACKAGE-MIGRATION.md) before enabling it. No signing key, account data, raw user logs or local SDK configuration is published. No project-wide source license has been selected; see [third-party notices](THIRD_PARTY_NOTICES.md). Historical reports retain their original package and scope.
