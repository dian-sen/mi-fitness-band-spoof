# 0.7.6-owner-package

versionCode: 22. Suggested tag: 22-0.7.6-owner-package.

- Changes applicationId/namespace from io.github.mifitness.bandspoof to io.github.dian_sen.bandspoof to satisfy the LSPosed automatic namespace rule.
- Carries forward the user-confirmed watch-face model, trial/download and installation-protection behavior from 0.7.5; this release changes package identity, not hook behavior.
- The new package is a separate installation with separate local and API 102 remote preferences. Settings are not migrated automatically.
- The old 21-0.7.5-dialcatalog release and APK remain unchanged.

Supported Mi Fitness versions remain 3.59.1/359001, 3.59.2/359002 and 3.61.0/361000. Requirements remain Modern libxposed API 102 and remote preferences.

Before installing, read docs/OWNER-PACKAGE-MIGRATION.md. Do not enable the old and new package against the target process at the same time. Do not clear Mi Fitness data or downgrade it.

Publication status must reflect verified remote state. The new project release and LSPosed automatic submission are separate steps; submitting an issue does not itself prove directory listing.
