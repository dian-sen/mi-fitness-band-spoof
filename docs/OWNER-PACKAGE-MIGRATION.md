# Owner package migration

The 0.7.6-owner-package release uses application ID io.github.dian_sen.bandspoof, required by the LSPosed automatic namespace check for the dian-sen GitHub account. It is a separate Android package from io.github.mifitness.bandspoof (0.7.5 and earlier). It cannot update the old package in place, and Android does not share either package private preferences. The old 0.7.5 release remains unchanged.

The application behavior and verified model-hook paths are carried forward; this package-only change does not change the user-confirmed 3.59.1/3.59.2/3.61.0 hook behavior. The new app ID has a fresh module preference store. Existing values are not copied automatically. Framework API 102 remote preferences are also keyed under the module package, so the new package needs its own explicit configuration and confirmed remote save.

## Safe sequence

1. In the old module, record the exact source and target model values and whether spoofing is enabled. Do not clear Mi Fitness data.
2. Install 0.7.6-owner-package alongside the old module. Disable the old module in LSPosed before enabling the new one.
3. Enable only the new module for com.mi.health and wait for its framework connection. Set the recorded source/target pair, explicitly save, and wait for confirmed API 102 remote commit.
4. Only after the save is confirmed, force-stop and restart Mi Fitness once. Do not run both module package IDs enabled against the same process; duplicate hooks may cause conflicting behavior.
5. Check internal catalog behavior and an existing-entitlement download. Keep the old package installed but disabled until the new package is confirmed working.

To revert, disable the new package and re-enable the old one, then restart Mi Fitness. Do not downgrade Mi Fitness or clear its data.
