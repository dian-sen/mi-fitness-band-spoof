# Mi Fitness watch-face catalog model selection

A Modern LSPosed module that selects a watch-face catalog model, preserves original downloaded resources, and prevents their installation onto a device.

**The user has authorized publication of 0.7.7-adaptive / versionCode 23, tag `23-0.7.7-adaptive`.** Actual publication status is determined by the [GitHub Releases](https://github.com/dian-sen/mi-fitness-band-spoof/releases) and [existing LSPosed distribution releases](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases) pages. Version 0.7.6-owner-package was actually published and successfully listed on the official LSPosed module website. The existing listing is retained; no new submission is planned. Current build and verification evidence belongs in [VERIFICATION-0.7.7.md](VERIFICATION-0.7.7.md) and [validation](docs/VALIDATION.md).

[中文](README.md) · [Usage](docs/USAGE.md) · [Compatibility](docs/COMPATIBILITY.md) · [Build](docs/BUILDING.md) · [Publishing](docs/PUBLISHING.md)

[Published APK and full source](https://github.com/dian-sen/mi-fitness-band-spoof/releases/latest) · [Repository](https://github.com/dian-sen/mi-fitness-band-spoof) · [Issues](https://github.com/dian-sen/mi-fitness-band-spoof/issues)

Publication authorization does not establish that the remote release is already complete. Earlier user reports confirmed catalog, trial and download behavior on 3.59.1/3.59.2, and successful 3.61.0 adaptation on 2026-11-28. **Those reports do not establish a device test of 0.7.7.** Verification for this version was offline, without operating a phone or executing target-app online business; publication and device verification are recorded separately.

## Requirements and adaptation

- Target: com.mi.health main process. Existing verification baselines are 3.59.1/359001, 3.59.2/359002 and 3.61.0/361000; they are not an exhaustive runtime version allowlist.
- Framework: Modern libxposed API 102 and official remote preferences. Legacy-only API 93 is unsupported.
- Reliable descriptor retention requires Android 8.1/API 27 or newer; manifest minSdk is 26.
- Different source/target models enable scoped model synchronization; equal models select download-only mode.
- The permanent applicationId/namespace is io.github.dian_sen.bandspoof, including future versions.

An unknown or mismatched app version-name/code pair does not disable the whole module. Each native capability must match its actual complete signature; an unknown script must pass recognition of the complete top-level Metro registration set, globally unique module IDs, canonical safe-integer numeric IDs/dependencies, an audited outer runtime-envelope fingerprint, and byte-identical complete relevant factory/id/dependency fingerprints with exact anchors and atomic edit groups. Unknown outer code or uncertain syntax retains the original loader; production has no short-anchor fallback. Missing, ambiguous or incomplete capabilities are skipped independently and retain the corresponding original app behavior. All 18 protection registrations must commit before spoofing. This is conservative capability detection, not a promise of compatibility with every version or hot update. The known exact pairs 3.59.1/359001 and 3.59.2/359002 retain the old DIAL catalog=false behavior; other pairs, including unknown ones, permit independent script detection. Cross-model DIAL requires download protection and base cache isolation together; same-model mode may retain protection with independent observers. New unknown-SHA templates come from three COMMON and four DIAL originals with different capability coverage. The 3.59.1 COMMON retains only its LEGACY_COMMON full-SHA catalog path and is outside those templates and the seven-original matrix. See [compatibility](docs/COMPATIBILITY.md) and [architecture](docs/ARCHITECTURE.md).

## Use

Install the APK matching the verified deliverable or public release, enable the Mi Fitness scope, connect settings to the active framework, select models, save and wait for confirmed remote commit, then force-stop and reopen Mi Fitness. Verified originals are preferentially exported to Download/MiFitness-DownloadOnly. A foreign-model file does not become compatible with the real band. The real device name and global identity remain intact.

Purchase/paid and trial eligibility, did, license/sign, original authorization and server success/failure results remain unchanged. The catalog has 83 presets, including 56 firmware-archive additions with unconfirmed watch-face capability. A skipped capability does not prove that all capabilities are unavailable; an enabled setting, registered hook or generated script does not prove business success.

## Package and build

Version 0.7.6 changed the application ID from io.github.mifitness.bandspoof to io.github.dian_sen.bandspoof to meet the LSPosed automatic namespace rule. Different IDs are separate installations and do not inherit preferences. Version 0.7.7 retains the 0.7.6 identity; same-package upgrades still require a compatible signing certificate. See [migration instructions](docs/OWNER-PACKAGE-MIGRATION.md) before enabling it.

Build with JDK 21, Android SDK 37 and the included Gradle 9.4.1 wrapper:

~~~text
./gradlew :app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

Actual commands, test counts, build results and APK checks for this version are recorded in [VERIFICATION-0.7.7.md](VERIFICATION-0.7.7.md). Historical passing counts are not current results. Vendor-fixture baseline tests need caller-owned originals; target APKs and full vendor scripts are not distributed. No signing key, account data, raw user logs or local SDK configuration is published. Self-built debug APKs normally use a different certificate from the existing public release.

No project-wide source license has been selected; see [third-party notices](THIRD_PARTY_NOTICES.md). Historical reports retain their original version, package and verification scope.
