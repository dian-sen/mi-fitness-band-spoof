# Publishing

Current version: **0.7.7-adaptive / versionCode 23**, tag `23-0.7.7-adaptive`. The permanent applicationId/namespace is `io.github.dian_sen.bandspoof`; keep the matching Modern API 102 entry and remote-configuration identity in every future version. The former `io.github.mifitness.bandspoof` package is historical only.

## Publication authorization and status

**0.7.6-owner-package / versionCode 22 was actually published and successfully listed on the official LSPosed module website**. The public source remains [dian-sen/mi-fitness-band-spoof](https://github.com/dian-sen/mi-fitness-band-spoof), and the existing LSPosed distribution is [Xposed-Modules-Repo/io.github.dian_sen.bandspoof](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof). The existing listing is retained; no new enrollment is needed.

**The user has authorized publication of 0.7.7-adaptive / versionCode 23 with tag `23-0.7.7-adaptive`.** Authorization alone does not establish that a remote release is complete. Actual source and distribution status is determined by the [GitHub Releases](https://github.com/dian-sen/mi-fitness-band-spoof/releases) and [LSPosed distribution releases](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases) pages.

Verification for this version was offline, without operating a phone or executing target-app online business. Current build, test and artifact evidence is recorded in [VERIFICATION-0.7.7.md](../VERIFICATION-0.7.7.md), with scope explained in [validation](VALIDATION.md). Earlier user feedback does not constitute a device test of 0.7.7.

## Release maintenance

Keep the full source, resources, Gradle wrapper, tests and current documentation together. Exclude private keys, local SDK configuration, raw user logs, complete vendor APKs/DEX/JS and generated build output. The public source has no unified project-wide license; do not add a blanket MIT/Apache grant, and preserve [third-party notices](../THIRD_PARTY_NOTICES.md).

The authorized 0.7.7 publication must correspond to the exact verified source and artifact. Retain the existing release certificate, verify the APK package/version, Modern metadata, signature, SHA-256 and ABI alignment, then read back any remote commit/tag/release and downloadable bytes. A local artifact, draft release or historical result is not proof that the new version has been published. Preserve existing published releases; do not force-push or replace old assets as part of this release.

## Package migration history

Version 0.7.6 changed the application ID from `io.github.mifitness.bandspoof` to `io.github.dian_sen.bandspoof` for the LSPosed automatic namespace rule. Different application IDs are separate installations and do not share settings automatically; see [migration instructions](OWNER-PACKAGE-MIGRATION.md). Version 0.7.7 retains the 0.7.6 identity and does not introduce another package migration. Same-package upgrades still require a compatible signing certificate.

The old project release `21-0.7.5-dialcatalog` and old manual appeal #2845 remain historical records. The 0.7.6 publication and official listing have already completed; old submission instructions are not an instruction to repeat them. The namespace rule was reviewed at submission commit `d0bc3244323a31519a51ea4e2cb6f1e2320b0cce`: [official bot implementation](https://github.com/Xposed-Modules-Repo/submission/blob/d0bc3244323a31519a51ea4e2cb6f1e2320b0cce/src/bot.ts). The prefix derives from the issue author's normalized GitHub login, not a display name.
