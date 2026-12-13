# Source updates and releases

Current source version: **0.7.11-export / versionCode 27**. The user authorized updating the project repository after the export reliability fix. This update includes source, tests and documentation; it does not create a tag, GitHub Release, LSPosed distribution update or enrollment request. The permanent package remains `io.github.dian_sen.bandspoof` and requires Modern libxposed API 102 with official remote preferences.

## Historical publications

0.7.6 was published and listed by LSPosed. 0.7.7, tag `23-0.7.7-adaptive`, was published to both the [project releases](https://github.com/dian-sen/mi-fitness-band-spoof/releases) and the [existing LSPosed distribution](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases). Those releases and the existing listing remain unchanged. Versions 0.7.8 through 0.7.10 were local deliveries.

## Current validation and repository update

The signed 0.7.11 APK has the existing certificate. Actual commands, checksums, test results and limits are in [VERIFICATION-0.7.11.md](../VERIFICATION-0.7.11.md). The repository update must be verified by reading back its branch and commit SHA. A local file, draft, successful build or older release is not evidence of a completed push. No new device execution or target-app online transaction was performed.

Keep the Gradle wrapper, source, resources, tests, notices and current documentation together. Exclude private keys, local SDK configuration, original user logs, complete vendor APK/DEX/scripts and generated build results. Future binary publication requires its own authorization. Do not overwrite historical release assets or force-push shared branches.

## Package and license boundaries

The package changed from `io.github.mifitness.bandspoof` in 0.7.6. Different IDs are independent installations; see [migration](OWNER-PACKAGE-MIGRATION.md). Same-package upgrades require matching signatures. CI debug builds normally use another certificate and are not the signed local delivery.

The repository has no unified project-wide license. Preserve [third-party notices](../THIRD_PARTY_NOTICES.md); public visibility does not grant a blanket MIT or Apache license.
