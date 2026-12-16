# Source updates and releases

Current source version: **0.7.11-export / versionCode 27**. The project Release and the existing LSPosed distribution Release are published under tag `27-0.7.11-export`; the permanent package remains `io.github.dian_sen.bandspoof` and requires Modern libxposed API 102 with official remote preferences.

## Historical publications

0.7.6 was published and listed by LSPosed. 0.7.7, tag `23-0.7.7-adaptive`, was published to both the [project releases](https://github.com/dian-sen/mi-fitness-band-spoof/releases) and the [existing LSPosed distribution](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases). Those releases and the existing listing remain unchanged. Versions 0.7.8 through 0.7.10 were local deliveries.

## 0.7.11 publication

- [Project Release](https://github.com/dian-sen/mi-fitness-band-spoof/releases/tag/27-0.7.11-export): tag `27-0.7.11-export` points to source commit `3ab89a383ff4d0254c34ed0048a6e2742e1196b6`; it is stable, non-draft and latest, with seven assets.
- [LSPosed distribution Release](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases/tag/27-0.7.11-export): the distribution documentation commit is `b642185323f3f62151f418b5c49c01e08e3e9597`; it is stable, non-draft and latest, with the same APK and `SHA256SUMS.txt`.
- APK SHA-256: `f78104f1ac5176e92258acdbc1e5a7cc3e4d0a0f319817460b555ceab8b31c18`; source ZIP SHA-256: `0cda909f1bd748c6a595ee50c0bce1c3ffac8fbfbb47c86e7813b8bebbc4d775`.
- Anonymous downloads from both Release URLs returned a 13,623,229-byte APK with the same SHA-256. The source archive contains 297 files matching the pinned source commit.
- The official [LSPosed module index](https://modules.lsposed.org/module/io.github.dian_sen.bandspoof/) returned HTTP 200 during the 0.7.11 check but still showed 0.7.7-adaptive as its latest stable entry and did not show a 0.7.11 download link. Index synchronization is separate from these repository Releases.

## Current validation and repository update

The signed 0.7.11 APK has the existing certificate. Actual commands, checksums, test results and limits are in [VERIFICATION-0.7.11.md](../VERIFICATION-0.7.11.md). The repository update must be verified by reading back its branch and commit SHA. A local file, draft, successful build or older release is not evidence of a completed push. No new device execution or target-app online transaction was performed.

Keep the Gradle wrapper, source, resources, tests, notices and current documentation together. Exclude private keys, local SDK configuration, original user logs, complete vendor APK/DEX/scripts and generated build results. Future binary publication requires its own authorization. Do not overwrite historical release assets or force-push shared branches.

## Package and license boundaries

The package changed from `io.github.mifitness.bandspoof` in 0.7.6. Different IDs are independent installations; see [migration](OWNER-PACKAGE-MIGRATION.md). Same-package upgrades require matching signatures. CI debug builds normally use another certificate and are not the signed local delivery.

The repository has no unified project-wide license. Preserve [third-party notices](../THIRD_PARTY_NOTICES.md); public visibility does not grant a blanket MIT or Apache license.
