# 0.7.7-adaptive

Version name: `0.7.7-adaptive`. Version code: **23**. Tag: `23-0.7.7-adaptive`. The user has authorized publication. Actual publication status is determined by the [GitHub Releases](https://github.com/dian-sen/mi-fitness-band-spoof/releases) and [existing LSPosed distribution releases](https://github.com/Xposed-Modules-Repo/io.github.dian_sen.bandspoof/releases) pages; authorization alone does not establish that the remote release is complete. Version 0.7.6 was published and its official LSPosed listing was confirmed. No new LSPosed enrollment is needed.

## Upgrade and identity

The permanent applicationId and namespace remain `io.github.dian_sen.bandspoof`. A 0.7.7 APK signed with the same certificate as 0.7.6 can upgrade it in place and retain module settings; confirm the actual artifact certificate in the verification record. This is not another package migration. The earlier package-name migration and its separate preferences remain documented in the [historical migration guide](docs/OWNER-PACKAGE-MIGRATION.md). Modern libxposed API 102 and remote preferences remain required.

## Capability-based adaptation

- Target version metadata describes historical baselines; it no longer acts as a global allowlist. Native download-protection probing requires one unambiguous complete contract with exact members, types and signatures. Unknown or ambiguous contracts fail closed for the affected capability.
- The four native model reads register independently. React Native loading, asset routing and local storage failures do not turn those reads off globally.
- Download-only protection must commit all 18 required registrations before the related spoofing is installed. Partial registration rolls back, and failure leaves that capability unavailable. The module does not report fake installation success.
- An unfamiliar script SHA requires a valid top-level Metro registration set, globally unique module IDs, canonical safe-integer numeric IDs/dependencies, and a reviewed outer runtime-envelope fingerprint. Complete relevant factory/id/dependency registrations must then match byte for byte, with exact anchors and atomic groups. Unknown outer code or uncertain syntax retains the original loader; production has no short-anchor fallback.
- Cross-model DIAL applies download protection and base cache isolation together or keeps the original loader. Same-model DIAL can retain protection with independent observers; same-model COMMON can apply a verified observer without changing catalog arguments. Optional groups retain already-protected bytes on failure. Derived disk and memory caches use the final output-byte SHA, which reflects policy and patch content.
- New unknown-SHA templates cover three COMMON and four DIAL originals, with distinct per-capability coverage in the [compatibility matrix](docs/COMPATIBILITY.md#当前脚本模板的实际覆盖). The 3.59.1 COMMON is retained only through its LEGACY_COMMON full-SHA catalog path: its complete fixture was not re-audited, so it is outside the new unknown-SHA templates and seven-original matrix. These boundaries do not promise support for arbitrary future versions.
- The DIAL catalog extension stays disabled for the exact historical pairs 3.59.1/359001 and 3.59.2/359002. Other pairs, including unknown version metadata, attempt runtime capability detection. Existing COMMON and base protection/cache paths remain independent of that DIAL extension flag.

Historical user reports cover 3.59.1/359001, 3.59.2/359002 and 3.61.0/361000. They are not current 0.7.7 device verification. Payment, trial eligibility, the real device did, server authorization, signatures and real identity are unchanged.

## Evidence and publication

See [compatibility boundaries](docs/COMPATIBILITY.md), [usage](docs/USAGE.md), [build and comparison commands](docs/BUILDING.md), and the [0.7.7 verification record](VERIFICATION-0.7.7.md). Current test counts, build results, APK checksums and certificate evidence belong in that record only after execution. No current passing count is inferred from older releases.

Publication of this version is authorized through the existing source and LSPosed distribution repositories. Verification remains offline: no phone operation or target-app online business was performed, and release publication does not establish device compatibility. See [publishing status](docs/PUBLISHING.md).
