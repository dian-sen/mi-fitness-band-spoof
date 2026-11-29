# Publishing

Current package: io.github.dian_sen.bandspoof, version 0.7.6-owner-package, versionCode 22. The application ID was changed from io.github.mifitness.bandspoof to meet the LSPosed automatic namespace rule. All future versions must retain io.github.dian_sen.bandspoof as the applicationId/namespace and keep the matching Modern module entry and configuration identity; the old package is historical only. The old project release 21-0.7.5-dialcatalog is immutable and remains available. The package rename creates a separate installation; see [migration instructions](OWNER-PACKAGE-MIGRATION.md).

The user authorized this order: publish complete source/docs to the project GitHub repository, publish matching release assets, then create a fresh LSPosed automatic submission. Record only observed remote results as complete. The 0.7.6 project source and release are public and verified. The fresh LSPosed submission #2853 was approved, the invitation was accepted, and the LSPosed README/SUMMARY and APK release were published. The repository Description is “表盘商店机型选择”; its Home Page support link is https://github.com/dian-sen/mi-fitness-band-spoof/issues. Both were saved through the GitHub browser and independently read back through the public API. On 2026-11-29 at 18:02:23 Asia/Shanghai, the official module directory returned HTTP 200 and showed the correct package, 0.7.6-owner-package stable release, APK and checksum download links. Directory listing is now verified complete. The timing does not establish that adding the Home Page caused the listing to appear. See [the verified publication status](PUBLICATION_STATUS.md) for the individual steps. This status update does not modify release tags or assets.

## Project repository and release

The project remains https://github.com/dian-sen/mi-fitness-band-spoof, main branch. Before writing, verify the authenticated identity is dian-sen, read the current remote head, and compare every changed file. Preserve unrelated changes; never force-push. Publish the full source, resources, Gradle wrapper, tests and current docs. Exclude private keys, local SDK configuration, raw user logs, full vendor APKs/DEX/JS and generated build outputs. Run the documented build and tests from the exact source to be published.

Create release tag 22-0.7.6-owner-package with the APK signed by the existing release certificate, full public source ZIP and SHA256SUMS.txt. Do not replace or edit the old 21-0.7.5-dialcatalog release. Read back the commit/tag/release and each asset; verify anonymously downloadable bytes and hashes before starting the LSPosed step. A draft or local asset is not a published release.

## Fresh LSPosed automatic submission

The owner-qualified application ID is io.github.dian_sen.bandspoof. The automatic bot normalizes the issue author GitHub login; dian-sen becomes dian_sen. Submit only after the project source and release are public and verified. As the authenticated dian-sen account, create a NEW issue in https://github.com/Xposed-Modules-Repo/submission with title:

~~~text
[submission] io.github.dian_sen.bandspoof
~~~

An edit to the previous rejected issue does not retrigger the opened-event check. Do not reuse the old package, rename an issue to mimic acceptance, or wait on the manual appeal. The official bot may accept and create a repository/invitation; acceptance is not the same as accepting the invitation, publishing the LSPosed repository README/SUMMARY/release, or appearing on the module website. Handle each only after it actually occurs and read back the resulting state. Do not claim the module is listed until the official directory page shows it.

Official rule implementation reviewed at submission commit d0bc3244323a31519a51ea4e2cb6f1e2320b0cce: [bot namespace and issue checks](https://github.com/Xposed-Modules-Repo/submission/blob/d0bc3244323a31519a51ea4e2cb6f1e2320b0cce/src/bot.ts). The package prefix derives from the issue author normalized login, not a display name.

## Historical status

The old manual appeal #2845 and old package submission history are not modified by the package migration. New automatic issue acceptance, repository invite, LSPosed release metadata and website listing must each be recorded separately after remote verification.

The project has not selected a unified source license. Do not add a blanket MIT/Apache grant; preserve third-party notices.
