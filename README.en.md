# Mi Fitness watch-face catalog model selection

**0.7.11-export / versionCode 27** improves watch-face export on repeated downloads and cache hits. Cleanup requires verified public bytes, successful extraction and an exact match to the current operation. See the [verification record](VERIFICATION-0.7.11.md). This build still needs on-device testing.

[中文](<README.md>) · [Chinese index](<README.zh-CN.md>) · [Diagnosis and four device retests](<LOG-DIAGNOSIS80.md>) · [Changelog](<CHANGELOG.md>) · [Usage](<docs/USAGE.md>) · [Compatibility](<docs/COMPATIBILITY.md>) · [Build](<docs/BUILDING.md>)

[Published releases](https://github.com/dian-sen/mi-fitness-band-spoof/releases/latest) · [Repository](https://github.com/dian-sen/mi-fitness-band-spoof) · [Issues](https://github.com/dian-sen/mi-fitness-band-spoof/issues)

Version /27 is published in the [project Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/27-0.7.11-export) and the existing [LSPosed distribution](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases/tag/27-0.7.11-export). The project Release carries the source and verification assets; the distribution carries the same signed APK and checksum file. At the last check, the official module index still showed 0.7.7; index synchronization is separate from repository publication. The permanent package is `io.github.dian_sen.bandspoof`.

## Model synchronization and historical evidence from 0.7.10

- Cross-model PID14500 already sent TARGET for detail requests, but all 11 paid-download requests sent SOURCE (8 trial TRUE, 3 FALSE) and returned `code=-8` without result/downloadInfo. Same-model PID17758 had one TRUE and one FALSE request, both returning `code=0` with downloadInfo, followed by FILE HTTP 200 and a blocked `DeviceContactImpl.call`. The latter is installation protection after a file response, not evidence of a network download failure. The observations do not establish model mismatch as the only cause of -8.
- The fix uses configured source/target models, not a band11 exception. Within the fully audited COMMON 3.62 contract, after original `data ?? params` selection and before conversion/encryption, it changes only the top-level SOURCE model in a qualifying cloned payload. The exact Watch paid-download route, supported GET/POST method, own enumerable model and primitive boolean isTrial must match. Other inputs retain the original path.
- Paid/trial eligibility, original isTrial value and type, authorization, license/sign, did, headers, real device identity, original response code and exceptions remain intact. The unknown `cc62fd56…` script remains rejected; no capability allowlist or fingerprint gate was relaxed. All 18 installation protections remain required; blocked installation is never turned into success.

## Export and cleanup

Originals are preferentially exported to `Download/MiFitness-DownloadOnly`. Cleanup requires **all** of: successful export with writer closed and stored bytes read back and verified; confirmed public publication (including MediaStore `IS_PENDING=0` and recheck); successful original extraction; and exact, unique association with this operation's resource. Only this operation's newly created ZIP and newly created extraction directory may then be removed.

A successful cache extraction can trigger a copy without authorizing deletion. After a failed public export, a verified private copy with a pending marker can be retried on startup, up to 16 copies per run. A full queue or failed private write can leave no recoverable copy. Keep the original app data when investigating.

## Verification boundary

| Check | Confirmed result |
| --- | --- |
| Generic model sync | 782 scenarios / 61,515 assertions passed |
| Export and cleanup suite | 112 tests passed |
| Native capabilities and guards | 163 scenarios / 8,631 assertions passed |
| Gradle JVM tests | 295 tests in 41 suites passed |
| Build and signed-APK checks | PASS; commands and artifact evidence are in the [0.7.11 verification record](<VERIFICATION-0.7.11.md>) |
| New Android/LSPosed or server validation | Not performed |

Check repeated downloads, cached ZIP extraction, pending exports and the preservation of existing files using the [device checklist](VERIFICATION-0.7.11.md#附录真机核对要点). See the [0.7.10 record](VERIFICATION-0.7.10.md) for historical adaptive regression results.

## Requirements and use

Target `com.mi.health` main process; Modern libxposed API 102 with official remote preferences is required. Legacy-only API 93 is unsupported. Reliable descriptor retention requires Android 8.1/API 27 or newer; manifest minSdk is 26. The target audited chain is Mi Fitness 3.62.0/362000; previous 3.59.1, 3.59.2 and 3.61.0 reports remain historical evidence.

Unknown version-name/code pairs do not disable the whole module. Each native capability must match its complete unique signature. Scripts must satisfy the complete Metro registration set, globally unique IDs, canonical safe-integer IDs/dependencies, audited outer envelope, complete relevant factory/id/dependency fingerprints and atomic edits. Unknown or uncertain syntax retains the original loader, with no short-anchor fallback. Missing/ambiguous capabilities fail closed; mandatory protections must commit before spoofing. See [compatibility](<docs/COMPATIBILITY.md>) and [architecture](<docs/ARCHITECTURE.md>).

Install a verified local or published APK, enable the Mi Fitness scope, connect settings to the active framework, select source/target models, save and wait for remote commit, then force-stop and reopen Mi Fitness. Equal models select download-only mode. A foreign-model file does not become compatible with the real band. Real device name and global identity remain unchanged. The catalog has 83 presets, including 56 firmware-archive additions whose watch-face capability is unconfirmed.

## Package, build and privacy

Version 0.7.6 changed the package from `io.github.mifitness.bandspoof` to the permanent `io.github.dian_sen.bandspoof`. Different IDs are separate installations and do not inherit preferences. Same-package updates require a compatible certificate; self-built debug APKs usually cannot replace public releases. See [migration](<docs/OWNER-PACKAGE-MIGRATION.md>) and [build instructions](<docs/BUILDING.md>).

Use JDK 21, Android SDK 37 and the included Gradle 9.4.1 wrapper:

~~~text
./gradlew :app:testDebugUnitTest :app:assembleDebug --console=plain
~~~

Full fixture regressions require caller-owned vendor originals. Raw private logs, original payloads, target APKs, full vendor scripts, credentials, signing keys and local SDK settings do not belong in the source package. Retest reports need only sanitized event metadata; do not submit did, license/sign or raw payloads. No project-wide source license has been selected; see [third-party notices](<THIRD_PARTY_NOTICES.md>). Historical reports retain their original scope.
