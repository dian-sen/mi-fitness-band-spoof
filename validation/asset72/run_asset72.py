#!/usr/bin/env python3
"""Compile/run the real 0.7.3 asset patching Java sources in an offline JVM harness.
Every simulated Android/RN edge and every output path stays inside this directory.
"""
from __future__ import annotations
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import time

BASE = Path(__file__).resolve().parent
WORKSPACE = next((parent for parent in BASE.parents if (parent / "downloads/download-only-js").is_dir()), BASE)
PACKAGED_PRODUCTION = BASE.parent.parent / "app/src/main/java/io/github/dian_sen/bandspoof"
WORKSPACE_PRODUCTION = BASE.parents[1] / "app/src/main/java/io/github/dian_sen/bandspoof"
PRODUCTION = PACKAGED_PRODUCTION if (PACKAGED_PRODUCTION / "AssetBundleHooks.java").is_file() else WORKSPACE_PRODUCTION
FIXTURES = WORKSPACE / "downloads/download-only-js"
EXE = ".exe" if os.name == "nt" else ""
JAVA = Path(shutil.which("java") or ("java" + EXE))
JAVAC = Path(shutil.which("javac") or ("javac" + EXE))
EXPECTED = {
    "builtin-common-361000.js": "e899f33ecbbead23262b1efda2de9b0bdd6ee42cb72906f0b7c869a11e7c44c6",
    "builtin-dial-361000.js": "5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622",
}
REAL_SOURCES = [
    "AssetBundleHooks.java", "AssetBundlePath.java", "AssetFactoryTrace.java", "BundleFilePatcher.java", "CatalogRequestHooks.java",
    "HookCall.java", "HookCallback.java", "HookEngine.java", "ModelPolicy.java", "DownloadOnlyJsPatcher.java",
    "DialCachePatcher.java", "JsBundlePatcher.java", "CommonDownloadModelPatcher.java", "DecryptedJsPatcher.java", "DownloadRequestModelPatcher.java",
    "NativeCatalogModels.java", "HookRegistration.java", "RequestCallsitePatcher.java", "DialCatalogPatcher.java",
    "AdaptiveCapabilityProfile.java", "NativeSignatures.java", "NativeCatalogHooks.java",
    "CommonRequestPatcher.java", "CommonRequestTrace.java",
]

def sha(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for block in iter(lambda: f.read(1024 * 1024), b""):
            h.update(block)
    return h.hexdigest()

def run(command: list[str], cwd: Path) -> subprocess.CompletedProcess[str]:
    return subprocess.run(command, cwd=cwd, text=True, encoding="utf-8", errors="replace",
                          stdout=subprocess.PIPE, stderr=subprocess.STDOUT, check=False)

def main() -> int:
    global JAVA, JAVAC
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("common_fixture", nargs="?", type=Path, default=FIXTURES / "builtin-common-361000.js")
    parser.add_argument("dial_fixture", nargs="?", type=Path, default=FIXTURES / "builtin-dial-361000.js")
    parser.add_argument("--java-home", type=Path, default=Path(os.environ["JAVA_HOME"]) if os.environ.get("JAVA_HOME") else None)
    args = parser.parse_args()
    if args.java_home is not None:
        JAVA = args.java_home / "bin" / ("java" + EXE)
        JAVAC = args.java_home / "bin" / ("javac" + EXE)
    common = args.common_fixture.resolve()
    dial = args.dial_fixture.resolve()
    for path, expected in ((common, EXPECTED["builtin-common-361000.js"]), (dial, EXPECTED["builtin-dial-361000.js"])):
        if not path.is_file():
            print(f"fixture missing: {path}", file=sys.stderr); return 2
        actual = sha(path)
        if actual != expected:
            print(f"fixture SHA mismatch for {path}: {actual} != {expected}", file=sys.stderr); return 2
    if not JAVA.is_file() or not JAVAC.is_file():
        print(f"configured JDK tools not found: {JAVA} / {JAVAC}", file=sys.stderr); return 2
    # Keep runs self-contained and avoid deleting any prior evidence or caller data.
    build = BASE / "build" / f"run-{time.time_ns()}"
    classes = build / "classes"
    variants = build / "factory-variants"
    work = build / "runs"
    classes.mkdir(parents=True)
    output_path = BASE / "asset-results.json"
    jsonl_path = BASE / "asset-checks.jsonl"
    files = sorted((BASE / "src").rglob("*.java")) + [PRODUCTION / name for name in REAL_SOURCES]
    compile_result = run([str(JAVAC), "-encoding", "UTF-8", "-source", "17", "-target", "17", "-d", str(classes), *map(str, files)], BASE)
    (BASE / "javac.log").write_text(compile_result.stdout, encoding="utf-8")
    if compile_result.returncode:
        print(compile_result.stdout[-12000:]); return compile_result.returncode

    def write_variant(name: str, body: str | None) -> None:
        if body is None: return
        target = variants / name / "com/facebook/react/bridge/JSBundleLoader.java"
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(body, encoding="utf-8")
    prefix = "package com.facebook.react.bridge; import android.content.Context; public abstract class JSBundleLoader {"
    ctor = "protected JSBundleLoader(){}"
    valid = prefix + " public static JSBundleLoader createAssetLoader(Context c,String s,boolean b){return new JSBundleLoader(){};}"
    suffix = " }"
    write_variant("bad-file-return", valid + " public static Object createFileLoader(String f,String s,boolean b){return new Object();}" + suffix)
    write_variant("bad-asset-return", prefix + " public static Object createAssetLoader(Context c,String s,boolean b){return new Object();} public static JSBundleLoader createFileLoader(String f,String s,boolean b){return new JSBundleLoader(){};}" + suffix)
    write_variant("nonstatic-file", valid + " public JSBundleLoader createFileLoader(String f,String s,boolean b){return new JSBundleLoader(){};}" + suffix)
    write_variant("nonstatic-asset", prefix + " public JSBundleLoader createAssetLoader(Context c,String s,boolean b){return new JSBundleLoader(){};} public static JSBundleLoader createFileLoader(String f,String s,boolean b){return new JSBundleLoader(){};}" + suffix)
    write_variant("missing-file", valid + suffix)
    write_variant("missing-asset", prefix + " public static JSBundleLoader createFileLoader(String f,String s,boolean b){return new JSBundleLoader(){};}" + suffix)
    for variant in variants.iterdir():
        vclasses = variant / "classes"; vclasses.mkdir()
        java_sources = sorted((variant / "com").rglob("*.java"))
        compiled = run([str(JAVAC), "-encoding", "UTF-8", "-source", "17", "-target", "17", "-cp", str(classes), "-d", str(vclasses), *map(str, java_sources)], BASE)
        (variant / "javac.log").write_text(compiled.stdout, encoding="utf-8")
        if compiled.returncode:
            print(compiled.stdout[-8000:]); return compiled.returncode

    execute = run([str(JAVA), "-cp", str(classes), "io.github.dian_sen.bandspoof.Asset72Validation",
                   str(common), str(dial), str(work), str(variants)], BASE)
    (BASE / "java.stdout.jsonl").write_text(execute.stdout, encoding="utf-8")
    if execute.returncode:
        print(execute.stdout[-16000:]); print(f"Java exited {execute.returncode}; see {BASE / 'java.stdout.jsonl'}", file=sys.stderr)
        return execute.returncode
    rows = [json.loads(line) for line in execute.stdout.splitlines() if line.lstrip().startswith("{")]
    summary = next((row for row in reversed(rows) if row.get("kind") == "summary"), None)
    if summary is None:
        print("Java runner emitted no JSON summary", file=sys.stderr); return 3
    failed_rows = [row for row in rows if row.get("kind") == "scenario" and row.get("status") != "passed"]
    scenarios = [row for row in rows if row.get("kind") == "scenario"]
    failures = [row for row in rows if row.get("kind") == "check" and row.get("status") != "passed"]
    report = {
        "passed": execute.returncode == 0 and summary["failedChecks"] == 0 and not failed_rows,
        "mode": "OFFLINE_DESKTOP_JVM_WITH_SIMULATED_ANDROID_RN_EDGES",
        "claim_boundary": "Not Android, emulator, phone, LSPosed, React Native, Hermes, or JavaScript runtime testing.",
        "runner": {"python": sys.executable, "java": str(JAVA), "javac": str(JAVAC), "args": sys.argv[1:],
                   "javac_exit": compile_result.returncode, "java_exit": execute.returncode},
        "inputs": [{"path": str(common), "bytes": common.stat().st_size, "sha256": sha(common), "expected_sha256": EXPECTED["builtin-common-361000.js"]},
                   {"path": str(dial), "bytes": dial.stat().st_size, "sha256": sha(dial), "expected_sha256": EXPECTED["builtin-dial-361000.js"]}],
        "results": {"scenarios": summary["scenarios"], "passed_scenarios": len(scenarios) - len(failed_rows),
                    "failed_scenarios": summary["failedScenarios"], "checks": summary["checks"],
                    "failed_checks": summary["failedChecks"], "output_sha256": summary.get("outputHashes", {})},
        "failed_scenarios": failed_rows,
        "failed_checks": failures,
        "coverage": ["complete original common+dial 3.61 fixtures", "real patchAsset vs independent patchFile outputs",
                     "same/cross model policies; observer readiness; marker support matrix", "original byte preservation",
                     "asset URL syntax/path safety and zero-open assertion", "unknown SHA; empty; exact/over 8 MiB; stream open/read/close errors",
                     "factory success/null/Throwable identity and URL/boolean retention", "bad static/return/missing factory contracts",
                     "real HookEngine callback capture and registration failure isolation", "actual RN/YRN loadScriptFromFile before-callback behavior"],
        "boundary_notes": ["The file factory contract check rejects wrong return type/static status/missing methods at registration. Given the production guard requires a static method whose declared return type is the exact owner and the JVM enforces that return type, a reachable wrong-runtime-type replacement result cannot be fabricated without a production test seam.",
                           "Same-model common bundle with BusinessDiagnostics.ready()==false intentionally returns null from both patch paths; this is checked as the production readiness gate, not a failure.",
                           "DecryptedJsPatcher has no dial 361000 digest plan; observer marker is therefore expected only on common 361000 with diagnostics ready.",
                           "AtomicFile is a labeled desktop .new/replace simulator, not Android AtomicFile durability validation.",
                           "Context/AssetManager, RN factory and callback integration are explicit stubs; no physical target was touched."],
        "artifact_paths": {"report": str(output_path), "checks": str(jsonl_path), "java_output": str(BASE / "java.stdout.jsonl"),
                           "compile_log": str(BASE / "javac.log"), "classes_and_runs": str(build)},
    }
    output_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    jsonl_path.write_text("\n".join(json.dumps(row, ensure_ascii=False) for row in rows) + "\n", encoding="utf-8")
    print(json.dumps({"passed": report["passed"], **report["results"], "report": str(output_path), "checks": str(jsonl_path)}, ensure_ascii=False, indent=2))
    return 0 if report["passed"] else 1

if __name__ == "__main__":
    raise SystemExit(main())
