#!/usr/bin/env python3
"""Portable, offline 0.7.5 verification against caller-owned full vendor bundles.
Requires only Python 3, JDK 17+, and Node.js. Does not download or package vendor JS.
All generated artifacts stay in validation/catalog75/build; Android I/O is explicitly stubbed.
"""
from pathlib import Path
import argparse, hashlib, json, os, shutil, subprocess, sys, time
BASE = Path(__file__).resolve().parent
ROOT = BASE.parent
OUT = BASE / "catalog75" / "build"
parser = argparse.ArgumentParser(description=__doc__)
for name in ("builtin359002", "hot359002", "builtin361000", "common361000"):
    parser.add_argument(name, type=Path)
parser.add_argument("--java-home", type=Path, default=Path(os.environ["JAVA_HOME"]) if os.environ.get("JAVA_HOME") else None)
parser.add_argument("--node", default=shutil.which("node"))
parser.add_argument("--java-only", action="store_true", help="Run JVM fixture only (development; not a complete acceptance run)")
a = parser.parse_args()
if a.java_home is None or not a.node:
    parser.error("provide JAVA_HOME/--java-home and node/--node")
inputs = [getattr(a, name).resolve() for name in ("builtin359002", "hot359002", "builtin361000", "common361000")]
for f in inputs:
    if not f.is_file(): parser.error("missing caller-owned vendor fixture: " + str(f))
OUT.mkdir(parents=True, exist_ok=True)
classes = OUT / "classes"
classes.mkdir(exist_ok=True)
source = ROOT / "app" / "src" / "main" / "java" / "io" / "github" / "dian_sen" / "bandspoof"
names = ["ModelPolicy", "JsBundlePatcher", "CommonDownloadModelPatcher", "DownloadOnlyJsPatcher", "DialCachePatcher", "DecryptedJsPatcher", "DownloadRequestModelPatcher", "RequestCallsitePatcher", "DialCatalogPatcher", "CatalogReadTrace", "BundleFilePatcher", "AssetBundlePath", "AdaptiveCapabilityProfile", "CommonRequestPatcher", "CommonRequestTrace"]
compiled_production = [source / (name + ".java") for name in names]
production = compiled_production + [source / name for name in ("CatalogHook.java", "CatalogRequestHooks.java", "ConfigContract.java", "NativeGuardContract.java", "NativeCatalogHooks.java", "NativeSignatures.java")]
commands = []
report = dict(passed=False, javaOnly=a.java_only, inputs=[dict(path=str(f), sha256=hashlib.sha256(f.read_bytes()).hexdigest(), bytes=f.stat().st_size) for f in inputs], production=[dict(path=str(f.relative_to(ROOT)), sha256=hashlib.sha256(f.read_bytes()).hexdigest()) for f in production], commands=commands)
result_path = BASE / "catalog75" / "results.json"
def save(): result_path.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
def run(argv):
    args = list(map(str, argv)); start = time.monotonic()
    q = subprocess.run(args, cwd=ROOT, text=True, encoding="utf-8", errors="replace", capture_output=True)
    commands.append(dict(command=args, exitCode=q.returncode, seconds=round(time.monotonic()-start, 3), stdout=q.stdout, stderr=q.stderr))
    save()
    if q.stdout: print(q.stdout[-5000:])
    if q.returncode:
        if q.stderr: print(q.stderr, file=sys.stderr)
        raise SystemExit(q.returncode)
exe = ".exe" if os.name == "nt" else ""
run([a.java_home / "bin" / ("javac"+exe), "-encoding", "UTF-8", "-d", classes, *compiled_production, BASE / "catalog75" / "CatalogFixture75.java", *sorted((BASE / "catalog75" / "stubs").rglob("*.java"))])
run([a.java_home / "bin" / ("java"+exe), "-cp", classes, "io.github.dian_sen.bandspoof.CatalogFixture75", OUT, *inputs])
report["java"] = json.loads((OUT / "java-results.json").read_text(encoding="utf-8"))
if not a.java_only:
    for f in sorted(OUT.glob("*-after.js")): run([a.node, "--check", f])
    run([a.node, BASE / "catalog75_behavior.cjs", OUT, inputs[3]])
    report["node"] = json.loads((OUT / "node-results.json").read_text(encoding="utf-8"))
hook_source = (source / "CatalogHook.java").read_text(encoding="utf-8")
request_source = (source / "CatalogRequestHooks.java").read_text(encoding="utf-8")
guard_source = (source / "DownloadOnlyGuard.java").read_text(encoding="utf-8")
# Source sanity only. Native contract, exception and partial-registration behavior
# are executed by the JVM unit tests; this runner executes the complete JS outputs.
report["runtimeWiring"] = dict(versionMetadataOnly="ConfigContract.catalogProbeEnabled(info.versionName, info.versionCode)" in hook_source, noVersionReturn="if (wire == null)" not in hook_source, completeGuardStillMandatory="if (!DownloadOnlyGuard.install(context, loader, engine)) return;" in hook_source, guardUsesStructuralDetection="NativeGuardContract.detect(loader)" in guard_source, forwardedToBundlePatcher="new BundleFilePatcher(context, catalogFor361)" in request_source, directInstallProbesCapabilities="install(context, loader, policy, engine, true);" in request_source)
if not all(report["runtimeWiring"].values()):
    save()
    raise SystemExit("runtime adaptive source sanity check failed")
report["productionUnchanged"] = all(hashlib.sha256((ROOT / p["path"]).read_bytes()).hexdigest() == p["sha256"] for p in report["production"])
save()
if not report["productionUnchanged"]: raise SystemExit("production changed during verification; rerun against a stable revision")
report["passed"] = not a.java_only
save()
print("catalog75 " + ("JVM-only development checks" if a.java_only else "complete portable offline validation") + " PASS")
