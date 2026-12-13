# COMMON79 offline validation

Scope is limited to this directory. Production sources, the 0.7.8 baseline and the caller-owned full vendor fixture are read-only inputs. Full vendor and derived bundles are generated only below `build/`.

This historical comparison requires the original 0.7.8 and 0.7.9 source trees. Run it from the repository root. The model80 suite covers the subsequent change in download model selection.

```powershell
$env:MIFITNESS_JDK='<JDK21>'
$env:MIFITNESS_NODE='<path to node executable>'
$env:MIFITNESS_CANDIDATE='<0.7.9 source tree>'
$env:MIFITNESS_BASELINE='<0.7.8 source tree>'
$env:MIFITNESS_COMMON362='<builtin-common-362000.js>'
python validation/common79/run_common79.py
```

The runner freshly compiles real baseline and frozen candidate Java sources at release 17. Android file adapters and explicit RNFS hook dispatch are faked; BusinessDiagnostics, CommonRequestTrace, ModuleLog, patchers and BundleFilePatcher are production sources. It invokes patchAsset and patchFile and checks cache File identity and complete protected outputs.

The Node driver executes complete real Metro registrations 1243, 1244, 1245, 1247 and 2631 extracted from the actual generated full production bundles. It compares old/new five-argument encryptParameters inputs, headers, ciphertext, decrypted result and original exception/result references. Native registry module 25 identifies both exact JSON metadata prefixes COMMON79 and BIZ69. Network/native transport, platform/device/time/service credentials, Babel helper exports and Node crypto primitives behind the original CryptoJS interface are test boundaries.

Paid DOWNLOAD model, isTrial, did, license and sign retain the existing behavior. The existing business converter represents isTrial as is_trial before encryption; the diagnostic does not add any rewriting.

Direct calls to the production-generated logger cover descriptor getters, opaque states, WeakMap correlation, finite id/record budgets, missing WeakMap, throwing sinks and rejected promises. These are distinguished from complete module pipeline cases in the JSON results.

No Gradle, legacy342 matrix, device, network, paid authorization or Android AtomicFile crash-recovery claim is made. The parent owns Gradle and the legacy matrix. Final report records commands, actual assertion counts, detailed cases, input/source/test SHA-256 before/after and these boundaries.
