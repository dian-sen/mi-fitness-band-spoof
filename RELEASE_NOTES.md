# 0.7.11-export

VersionCode **27**, package `io.github.dian_sen.bandspoof`. The signed APK and source update are published as the [project Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/27-0.7.11-export) and the matching [LSPosed distribution Release](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases/tag/27-0.7.11-export). The original certificate and all 18 installation guards are retained.

## Export reliability

- Copy successful downloads independently of whether their cleanup generation remains eligible. A new download to a retained path can export its new bytes without deleting an ambiguous original.
- Observe exact cached ZIP extraction; copy only after the original successful extraction and source identity check, without granting cleanup rights to old cache files.
- Retain failed public exports and an exact pending marker where possible; retry verified private copies on target-process startup, up to 16 per run. Recovery never deletes original files or triggers online downloads.
- Retry a null MediaStore insert at most three times, checking existing content before each attempt. Exceptions end the current attempt; a valid pending copy can be retried on the next startup.
- Correlate an early prepare packet with the current generation, then wait for verified extraction and publication before scoped deletion. Missing identity, failure, conflicts, old files and unverified events preserve originals.

Model selection, paid/trial eligibility, `isTrial`, `did`, license/sign, server responses and real device identity are unchanged. The update contains no Band 11 special case.

## Verification and retest

295 Gradle JVM tests, 112 export/cleanup tests, 163 native-protection scenarios and 782 actual COMMON-model scenarios passed. The signed APK passed version, certificate, v2/v3, framework metadata and 16 KiB checks. See [the exact verification record](VERIFICATION-0.7.11.md). This export update still requires device retesting; it does not claim to resolve all server errors or every storage-provider failure.
