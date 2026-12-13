#!/usr/bin/env python3
"""Run the actual adaptive Java pipeline against seven caller-owned bundles, then Node syntax/semantics."""
from pathlib import Path
import argparse
import hashlib
import json
import os
import subprocess
import sys
import time

BASE = Path(__file__).resolve().parent
ROOT = BASE.parent.parent
NAMES = ["ModelPolicy", "JsBundlePatcher", "CommonDownloadModelPatcher", "DownloadOnlyJsPatcher", "DialCachePatcher",
         "DecryptedJsPatcher", "DownloadRequestModelPatcher", "RequestCallsitePatcher",
         "DialCatalogPatcher", "CatalogReadTrace", "BundleFilePatcher", "AssetBundlePath",
         "AdaptiveCapabilityProfile", "CommonRequestPatcher", "CommonRequestTrace"]


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--java-home", type=Path, required=True)
    parser.add_argument("--node", type=Path, required=True)
    parser.add_argument("fixtures", type=Path, nargs=7,
                        help="dial359001 dial359002 dial361000 common361000 dialHot commonHot common359002")
    args = parser.parse_args()
    fixtures = [p.resolve(strict=True) for p in args.fixtures]
    build = BASE / "build" / ("run-" + str(time.time_ns()))
    build.mkdir(parents=True)
    classes = build / "classes"
    classes.mkdir()
    source = ROOT / "app/src/main/java/io/github/dian_sen/bandspoof"
    production = [source / (name + ".java") for name in NAMES]
    test_sources = [BASE / "AdaptivePipeline77.java", ROOT / "validation/catalog75/CatalogFixture75.java",
                    *sorted((ROOT / "validation/catalog75/stubs").rglob("*.java"))]
    original_fixtures = [{"path": str(p), "bytes": p.stat().st_size, "sha256": digest(p)} for p in fixtures]
    source_before = {str(p): digest(p) for p in [*production, *test_sources]}
    commands = []

    def run(argv, name):
        command = list(map(str, argv))
        result = subprocess.run(command, cwd=ROOT, text=True, encoding="utf-8", errors="replace", capture_output=True)
        log = build / (name + ".log")
        log.write_text(result.stdout + ("\nSTDERR:\n" + result.stderr if result.stderr else ""), encoding="utf-8")
        commands.append({"argv": command, "exitCode": result.returncode, "log": str(log)})
        return result

    exe = ".exe" if os.name == "nt" else ""
    compiler = run([args.java_home / "bin" / ("javac" + exe), "-encoding", "UTF-8", "--release", "17",
                    "-d", classes, *production, *test_sources], "javac")
    if compiler.returncode:
        report = {"passed": False, "phase": "compile", "commands": commands, "fixtures": original_fixtures,
                  "productionSourceSha256": source_before, "build": str(build)}
        (build / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
        print(compiler.stdout + compiler.stderr)
        print("ADAPTIVE77 compile failed; report=" + str(build / "report.json"))
        return 1

    java = run([args.java_home / "bin" / ("java" + exe), "-Xmx2g", "-cp", classes,
                "io.github.dian_sen.bandspoof.AdaptivePipeline77", build / "cases", *fixtures], "java")
    java_report_path = build / "cases/java-results.json"
    if not java_report_path.is_file():
        report = {"passed": False, "phase": "java_no_report", "commands": commands,
                  "fixtures": original_fixtures, "build": str(build)}
        (build / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
        print(java.stdout + java.stderr)
        print("ADAPTIVE77 Java did not finish; report=" + str(build / "report.json"))
        return 1
    java_report = json.loads(java_report_path.read_text(encoding="utf-8"))
    syntax = []
    syntax_cache = {}
    for n, entry in enumerate(java_report["nodeChecks"]):
        path = Path(entry["path"])
        key = digest(path)
        if key not in syntax_cache:
            checked = run([args.node, "--check", path], "node-check-" + str(n))
            syntax_cache[key] = {"passed": checked.returncode == 0, "exitCode": checked.returncode,
                                 "error": checked.stderr.strip(), "checkedPath": str(path)}
        syntax.append({**entry, "sha256": key, **syntax_cache[key]})

    probe_manifest = build / "strict-probes.json"
    probe_manifest.write_text(json.dumps(java_report["strictSemanticProbes"], ensure_ascii=False), encoding="utf-8")
    probe_runner = build / "strict-probes.cjs"
    probe_runner.write_text(r'''const fs=require('node:fs'),vm=require('node:vm');
const probes=JSON.parse(fs.readFileSync(process.argv[2],'utf8'));
let failures=0;
const results=probes.map(p=>{let actual=null,error=null;try{actual=vm.runInNewContext(fs.readFileSync(p.path,'utf8'),Object.create(null),{timeout:2000});}catch(e){error=String(e);}
const passed=error===null&&actual===p.expected;if(!passed)failures++;return {...p,actual,error,passed};});
process.stdout.write(JSON.stringify({passed:failures===0,assertions:results.length,failures,results}));
if(failures)process.exitCode=1;
''', encoding="utf-8")
    probe_run = run([args.node, probe_runner, probe_manifest], "node-strict-vm")
    try:
        probes = json.loads(probe_run.stdout)
    except json.JSONDecodeError:
        probes = {"passed": False, "assertions": 0, "failures": 1, "error": probe_run.stdout + probe_run.stderr}

    unchanged = all(p.stat().st_size == old["bytes"] and digest(p) == old["sha256"]
                    for p, old in zip(fixtures, original_fixtures))
    source_after = {str(p): digest(p) for p in [*production, *test_sources]}
    stable = source_after == source_before
    passed = (java.returncode == 0 and java_report["passed"] and all(e["passed"] for e in syntax)
              and probe_run.returncode == 0 and probes["passed"] and unchanged and stable)
    report = {"passed": passed, "build": str(build), "fixtures": original_fixtures,
              "originalsUnchanged": unchanged, "productionAndTestSourcesStable": stable,
              "productionSourceSha256": source_before, "productionSourceSha256After": source_after,
              "scenarios": java_report["scenarios"], "javaAssertions": java_report["assertions"],
              "javaFailures": java_report["failures"], "javaReport": str(java_report_path),
              "nodeOutputCount": len(syntax), "nodeDistinctSyntaxChecks": len(syntax_cache),
              "nodeSyntaxFailures": sum(not e["passed"] for e in syntax), "nodeSyntax": syntax,
              "strictSemanticProbes": probes, "commands": commands,
              "boundaries": ["real production Java patchers, capability profile and BundleFilePatcher",
                             "only existing catalog75 Android storage and diagnostic stubs reused",
                             "no vendor bundle source committed; fixtures and outputs generated under this run",
                             "Node --check every distinct output byte stream; all output paths record its verdict",
                             "Node VM executes actual output prologue including all inserted loggers",
                             "no Gradle, Android device, network or publishing action"]}
    report_path = build / "report.json"
    report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    for entry in java_report["records"]:
        if not entry["passed"]:
            print("FAIL " + entry["id"] + ": " + entry.get("error", "unknown failure"))
    for entry in probes.get("results", []):
        if not entry["passed"]:
            print("STRICT FAIL " + entry["id"] + ": actual=" + str(entry["actual"]) + " error=" + str(entry["error"]))
    print(json.dumps({"passed": passed, "scenarios": java_report["scenarios"],
                      "javaAssertions": java_report["assertions"], "javaFailures": java_report["failures"],
                      "nodeOutputs": len(syntax), "nodeDistinctSyntaxChecks": len(syntax_cache),
                      "nodeSyntaxFailures": report["nodeSyntaxFailures"],
                      "strictSemanticAssertions": probes.get("assertions", 0),
                      "strictSemanticFailures": probes.get("failures", 1),
                      "originalsUnchanged": unchanged, "sourcesStable": stable,
                      "report": str(report_path)}, ensure_ascii=False))
    return 0 if passed else 1


if __name__ == "__main__":
    raise SystemExit(main())
