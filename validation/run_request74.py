#!/usr/bin/env python3
"""Compile actual request-probe classes and validate full caller-supplied DIAL fixtures.
No vendor bundle is distributed. Generated bundles are written under validation/request74/build.
"""
from pathlib import Path
import argparse, hashlib, json, os, shutil, subprocess
BASE=Path(__file__).resolve().parent
p=argparse.ArgumentParser(description=__doc__)
p.add_argument("builtin359002",type=Path)
p.add_argument("hot359002",type=Path)
p.add_argument("builtin361000",type=Path)
p.add_argument("--java-home",type=Path,default=Path(os.environ["JAVA_HOME"]) if os.environ.get("JAVA_HOME") else None)
p.add_argument("--node",default=shutil.which("node"))
a=p.parse_args()
if a.java_home is None or not a.node:p.error("set JAVA_HOME/--java-home and provide node/--node")
exe=".exe" if os.name=="nt" else ""
J=a.java_home/"bin"
O=BASE/"request74/build";O.mkdir(parents=True,exist_ok=True)
C=O/"classes";C.mkdir(exist_ok=True)
P=BASE.parent/"app/src/main/java/io/github/dian_sen/bandspoof"
commands=[]
def run(args):
 q=subprocess.run(list(map(str,args)),cwd=BASE,text=True,encoding="utf-8",errors="replace",capture_output=True)
 commands.append(dict(command=list(map(str,args)),exitCode=q.returncode,stdout=q.stdout,stderr=q.stderr))
 (BASE/"request74/run74-results.json").write_text(json.dumps(dict(commands=commands),ensure_ascii=False,indent=2),encoding="utf-8")
 if q.returncode:raise SystemExit(q.stdout+q.stderr)
 if q.stdout:print(q.stdout[-4000:])
names=["ModelPolicy","JsBundlePatcher","CommonDownloadModelPatcher","DownloadOnlyJsPatcher","DialCachePatcher","DecryptedJsPatcher","DownloadRequestModelPatcher","RequestCallsitePatcher","AdaptiveCapabilityProfile"]
run([J/("javac"+exe),"-encoding","UTF-8","-d",C,*[P/(x+".java") for x in names],BASE/"RequestFixture74.java"])
run([J/("java"+exe),"-cp",C,"io.github.dian_sen.bandspoof.RequestFixture74",O,a.builtin359002.resolve(),a.hot359002.resolve(),a.builtin361000.resolve()])
for f in sorted(O.glob("*-traced.js")):run([a.node,"--check",f])
run([a.node,BASE/"request74_behavior.cjs",O])
print("Actual production request-probe validation passed")
