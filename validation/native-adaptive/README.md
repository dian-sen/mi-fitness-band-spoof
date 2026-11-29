# Native adaptive offline integration validation

Run from the project root with Python 3 and a JDK 17 or newer. Set `$Jdk` to that JDK's root directory:

```powershell
python validation/native-adaptive/run_native_adaptive.py --java-home $Jdk
```

The runner directly compiles the current production guard installation path, signature detection, RNFS observation, registration transaction, native catalogue hooks, RN/YRN loader hooks and asset factory hooks. It does not copy or rewrite those production sources. Exact target signatures are generated as local fixture classes; the packet classes are remapped from Java-source-friendly names to the real root-package names `oyt` and `cku` by rewriting only class-file constant-pool UTF-8 entries. Both profiles are tested independently with no version input.

The Android Context/AssetManager, target APK classes, storage-edge DownloadOnlyResources and bundle-storage-edge BundleFilePatcher are explicit fakes. Resource creation/close/capture/rejection counters test installer lifecycle. Bundle storage can deliberately fail. This suite does not test Android filesystem/MediaStore behavior, script contents, libxposed framework behavior or real devices. Existing resource, JS, asset72 and Gradle suites cover their own layers. No network, device or publishing action occurs.

For each profile, 51 scenarios exercise the real install methods:

- Every guard registration failure at positions 1 through 18; all acquired handles must roll back in reverse order, install must return false, resource edge must close, and all callbacks remain inactive both during registration and after failure.
- The same 18 failures with every unhook itself throwing; all remaining rollbacks must still be attempted.
- All 18 registrations succeed; all callbacks become active only after the complete commit. A face transfer returns failure, the real did remains untouched, and generic gallery transfer remains unchanged.
- Missing mandatory RNFS observer rejects readiness before the first hook and closes resources.
- All seven optional capabilities present; each RN/YRN/asset/native owner absent independently; each of the seven hook registrations throws independently; bundle storage unavailable. Other registrations must remain active, and native replacement changes only the verified model slot while preserving all other argument references.

The JSON report records 102 scenarios and 5,210 assertions across both profiles. Per-profile summary rows are metadata and excluded from the scenario/assertion totals. Each run has a new build directory retaining compilation and execution logs; the current report is written only after both profiles succeed.
