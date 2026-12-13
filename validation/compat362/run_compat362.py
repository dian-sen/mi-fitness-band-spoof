#!/usr/bin/env python3
"""Offline 362000 exact production profile/file-pipeline audit with immutable baseline outputs."""
from pathlib import Path
import argparse
import hashlib
import json
import os
import subprocess
import time
import traceback
from compare_samples import ROOT, BASE, EVIDENCE, WORKSPACE, comparisons
NAMES = ["ModelPolicy", "JsBundlePatcher", "DownloadOnlyJsPatcher", "DialCachePatcher", "DecryptedJsPatcher", "DownloadRequestModelPatcher", "RequestCallsitePatcher", "DialCatalogPatcher", "CatalogReadTrace", "BundleFilePatcher", "AssetBundlePath", "AdaptiveCapabilityProfile"]
PINS = {"common":(6526811,"4335c08fb7405725eb2c5f0c00ddeaab1bea0dbe97aa2ded0031a72c856b1b53"),"dial":(7372268,"3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96")}
def digest(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def snapshot(paths):return {str(p):digest(p) for p in paths}
def details(path):return dict(path=str(path),bytes=path.stat().st_size,sha256=digest(path))
def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--java-home",type=Path,required=True)
    parser.add_argument("--node",type=Path,required=True)
    parser.add_argument("--baseline",type=Path,default=WORKSPACE/"downloads/0.7.7-adaptive/work/mi-fitness-band-spoof")
    parser.add_argument("--common",type=Path,default=EVIDENCE/"builtin-common-362000.js")
    parser.add_argument("--dial",type=Path,default=EVIDENCE/"builtin-dial-362000.js")
    parser.add_argument("--probe",action="store_true",help="candidate only; omit old fixture output comparisons")
    args=parser.parse_args()
    build=BASE/"build"/("run-"+str(time.time_ns()));build.mkdir(parents=True)
    fixtures=[args.common.resolve(strict=True),args.dial.resolve(strict=True)]
    if not args.probe:
        fixtures += [WORKSPACE/x for x in ["downloads/download-only-js/builtin-dial-359001.js","downloads/download-only-js/builtin-dial-359002.js","downloads/download-only-js/builtin-dial-361000.js","downloads/download-only-js/builtin-common-361000.js","downloads/mi-fitness-build/common-original.js","downloads/0.6.4-diagnosis/js/builtin-common-359002.js"]]
    fixture_before=snapshot(fixtures)
    trees=[("candidate",ROOT)] if args.probe else [("baseline",args.baseline.resolve(strict=True)),("candidate",ROOT)]
    helpers=[BASE/"Compat362.java",ROOT/"validation/adaptive77/AdaptivePipeline77.java",ROOT/"validation/catalog75/CatalogFixture75.java",*sorted((ROOT/"validation/catalog75/stubs").rglob("*.java"))]
    sources={label:[tree/"app/src/main/java/io/github/dian_sen/bandspoof"/(name+".java") for name in NAMES] for label,tree in trees}
    all_sources=[p for ps in sources.values() for p in ps]+helpers+[BASE/"actual_common362.cjs",BASE/"strict_vm.cjs",Path(__file__).resolve(),BASE/"compare_samples.py"]
    source_before=snapshot(all_sources)
    report=dict(schemaVersion=1,passed=False,probe=args.probe,phase="start",build=str(build),fixtures=[details(p) for p in fixtures],sampleComparisons=comparisons(),productionSourceSha256={label:snapshot(paths) for label,paths in sources.items()},sourceInputsSha256=source_before,java={},commands=[])
    path=build/"report.json"
    def save():path.write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding="utf-8")
    def run(argv,label):
        q=subprocess.run(list(map(str,argv)),cwd=ROOT,text=True,encoding="utf-8",errors="replace",capture_output=True)
        log=build/(label+".log");log.write_text(q.stdout+("\nSTDERR:\n"+q.stderr if q.stderr else ""),encoding="utf-8")
        report["commands"].append(dict(argv=list(map(str,argv)),exitCode=q.returncode,log=str(log)));save()
        if q.returncode:raise RuntimeError(label+" failed: "+q.stdout+q.stderr)
        return q
    exe=".exe" if os.name=="nt" else ""
    try:
        for name,p in zip(["common","dial"],fixtures[:2]):assert (p.stat().st_size,digest(p))==PINS[name],"caller-supplied pinned "+name+" mismatch"
        report["expectedPinsMatch"]=True
        for label,tree in trees:
            report["phase"]=label+"-java";save()
            classes=build/label/"classes";classes.mkdir(parents=True)
            run([args.java_home/"bin"/("javac"+exe),"-encoding","UTF-8","--release","17","-d",classes,*sources[label],*helpers],label+"-javac")
            run([args.java_home/"bin"/("java"+exe),"-Xmx2g","-cp",classes,"io.github.dian_sen.bandspoof.Compat362",build/label/"cases",label,*fixtures],label+"-java")
            report["java"][label]=json.loads((build/label/"cases/java-results.json").read_text(encoding="utf-8"));save()
        if not args.probe:
            baseline={r["id"]:r for r in report["java"]["baseline"]["records"]};candidate={r["id"]:r for r in report["java"]["candidate"]["records"]}
            comparisons_out=[]
            for id,old in baseline.items():
                if old["category"]=="matrix" and id.startswith("fixture0-"):continue
                new=candidate[id];a,b=Path(old["output"]).read_bytes(),Path(new["output"]).read_bytes()
                assert a==b,"complete output byte regression: "+id
                comparisons_out.append(dict(id=id,byteIdentical=True,bytes=len(a),sha256=hashlib.sha256(a).hexdigest(),baseline=old["output"],candidate=new["output"]))
            report["fullOutputByteComparisons"]=dict(passed=True,total=len(comparisons_out),records=comparisons_out);save()
        report["phase"]="node-syntax";syntax=[];cache={}
        paths=[r["output"] for j in report["java"].values() for r in j["records"] if r["redirected"] or r["category"]=="matrix"]
        paths.extend(str(p) for p in fixtures[:2])
        for n,p in enumerate(paths):
            key=digest(Path(p))
            if key not in cache:
                q=run([args.node,"--check",p],"node-check-"+str(n));cache[key]=dict(passed=True,exitCode=q.returncode,checkedPath=p)
            syntax.append(dict(path=p,sha256=key,**cache[key]))
        report["syntax"]=dict(passed=True,total=len(syntax),uniqueOutputs=len(cache),records=syntax)
        candidate=report["java"]["candidate"]
        strict_result=build/"node-strict-results.json";strict_manifest=build/"node-strict-manifest.json"
        strict_manifest.write_text(json.dumps(dict(probes=candidate["strictProbes"],result=str(strict_result))),encoding="utf-8")
        run([args.node,BASE/"strict_vm.cjs",strict_manifest],"node-strict-vm");report["strictVm"]=json.loads(strict_result.read_text(encoding="utf-8"))
        actual_result=build/"node-actual-results.json";actual_manifest=build/"node-actual-manifest.json"
        matrix={r["id"]:r for r in candidate["records"]}
        actual_manifest.write_text(json.dumps(dict(original=str(fixtures[0]),cross=matrix["fixture0-samefalse-catalogtrue"]["output"],same=matrix["fixture0-sametrue-catalogtrue"]["output"],result=str(actual_result))),encoding="utf-8")
        run([args.node,BASE/"actual_common362.cjs",actual_manifest],"node-actual-modules");report["actualNode"]=json.loads(actual_result.read_text(encoding="utf-8"))
        report["sourcesStable"]=source_before==snapshot(all_sources);report["fixturesUnchanged"]=fixture_before==snapshot(fixtures)
        assert report["sourcesStable"],"source files changed during validation"
        assert report["fixturesUnchanged"],"caller-owned input fixtures modified"
        report["phase"]="complete";report["passed"]=True
    except Exception as error:
        report["error"]=str(error);report["traceback"]=traceback.format_exc();print(report["error"])
        report["sourcesStable"]=source_before==snapshot(all_sources);report["fixturesUnchanged"]=fixture_before==snapshot(fixtures)
    finally:save()
    print("report="+str(path))
    print(json.dumps({k:report.get(k) for k in ["passed","phase","sourcesStable","fixturesUnchanged"]}))
    if report.get("fullOutputByteComparisons"):print("full-output byte comparisons="+str(report["fullOutputByteComparisons"]["total"]))
    for label,j in report["java"].items():print(label+": "+json.dumps({k:j[k] for k in ["assertions","fullByteAssertions","rejectionCases","adaptiveCases"]}))
    if not report["passed"]:return 1
    return 0
if __name__=="__main__":raise SystemExit(main())
