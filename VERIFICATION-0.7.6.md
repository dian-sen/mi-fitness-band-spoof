# Verification: 0.7.6-owner-package

## Scope

This release changes the Android package identity to satisfy the LSPosed automatic namespace rule. It carries forward the 0.7.5 implementation; it is not a new hook-behavior change. Because the application ID differs, Android installs it separately and does not migrate either local or API 102 remote preferences.

The user confirmed successful behavior on Mi Fitness 3.61.0 and earlier 3.59.1/3.59.2 using 0.7.5. That is user-reported validation of the prior package, not a runtime test of this 0.7.6 package. No phone was modified or used for this release verification.

## Build

Command:

~~~text
:app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

Environment: JDK 21, Gradle Wrapper 9.4.1, Android SDK 37, Android Gradle Plugin 9.2.1. Gradle completed 45/45 tasks successfully. The XML report contains 30 suites and 223 tests, with zero failures, errors, or skips.

Non-fatal build warnings were limited to the Android SDK android-37.0 directory inconsistency, one AndroidX native library that was not stripped, Kotlin unnecessary non-null assertions, and a deprecated API use.

## APK

- Package: io.github.dian_sen.bandspoof
- Version: 0.7.6-owner-package (versionCode 22)
- SDK: min 26, target 29, compile 37
- APK: mi-fitness-band-spoof-0.7.6-owner-package-debug.apk
- Size: 13,577,974 bytes
- SHA-256: 4bf29ed4f92356d7433ad38f8afe04c9e45b2c6c054ff5d53437fd886a83f9d8
- Signing certificate SHA-256: 13abedd0f80aaf3ab5b1db09319c754cd4c9ed6cd429c762540a919559175c9f
- APK Signature Scheme v2 and v3: verified
- 16 KiB ZIP alignment: verified with zipalign -c -P 16 -v 4
- LSPosed metadata: Modern API 102, static scope com.mi.health, entry point io.github.dian_sen.bandspoof.CatalogHook; no Legacy API 93 metadata or embedded framework API.

The release APK was signed using the existing test/release certificate. The private keystore and passwords are not included in the source archive.

## Source

The public source snapshot retains the 194-file 0.7.5 public allowlist with the owner-package migration and current documentation. This report and docs/OWNER-PACKAGE-MIGRATION.md add two files, giving 196 source files. The existing remote-only publication-status page is preserved separately when publishing the source tree. Build outputs, local.properties, SDK paths, signing material, raw user logs, and full vendor APK/DEX/JavaScript inputs are excluded. The source ZIP is independently checked against the working tree before publication.

## Runtime boundary

The package migration itself was not installed on a phone during this build. Follow the separate-package migration guide: record the old settings, disable the old module before enabling the new package, wait for the new API 102 remote settings save to be confirmed, then restart Mi Fitness. Do not clear Mi Fitness data, downgrade Mi Fitness, or enable both packages together.

GitHub source publication, Release assets, the fresh LSPosed automatic submission, invitation handling, and website listing are tracked as separate remote states in docs/PUBLISHING.md. A local artifact or an opened submission issue is not evidence of directory listing.
