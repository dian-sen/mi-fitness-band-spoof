#!/usr/bin/env python3
"""Compare full old/new outputs using caller-owned bundles and a caller-owned baseline tree."""
from pathlib import Path
import argparse, hashlib, json, subprocess, os
BASE=Path(__file__).resolve().parent
ROOT=BASE.parent
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('--baseline',type=Path,required=True)
p.add_argument('--java-home',type=Path,required=True)
p.add_argument('fixtures',type=Path,nargs='+')
a=p.parse_args()
OUT=BASE/'legacy77'/'build'
OUT.mkdir(parents=True,exist_ok=True)
exe='.exe' if os.name=='nt' else ''
names=['ModelPolicy','JsBundlePatcher','DownloadOnlyJsPatcher','DialCachePatcher','DecryptedJsPatcher','DownloadRequestModelPatcher','RequestCallsitePatcher','DialCatalogPatcher','CatalogReadTrace','BundleFilePatcher','AssetBundlePath']
commands=[]
def run(argv):
 q=subprocess.run(list(map(str,argv)),cwd=ROOT,text=True,encoding='utf-8',errors='replace',capture_output=True)
 commands.append(dict(command=list(map(str,argv)),exitCode=q.returncode,stdout=q.stdout,stderr=q.stderr))
 if q.returncode: raise RuntimeError(q.stdout+'\n'+q.stderr)
 return q.stdout
all_outputs=[]
for label,tree in [('baseline',a.baseline.resolve()),('adaptive',ROOT)]:
 source=tree/'app/src/main/java/io/github/dian_sen/bandspoof'
 classes=OUT/label/'classes';classes.mkdir(parents=True,exist_ok=True)
 extra=[source/(name+'.java') for name in ['AdaptiveCapabilityProfile','CommonRequestPatcher','CommonRequestTrace','CommonDownloadModelPatcher'] if (source/(name+'.java')).is_file()]
 run([a.java_home/'bin'/('javac'+exe),'-encoding','UTF-8','-d',classes,*[source/(name+'.java') for name in names],*extra,BASE/'LegacyOutput77.java',BASE/'catalog75/CatalogFixture75.java',*sorted((BASE/'catalog75/stubs').rglob('*.java'))])
 stdout=run([a.java_home/'bin'/('java'+exe),'-cp',classes,'io.github.dian_sen.bandspoof.LegacyOutput77',OUT/label/'outputs',*[x.resolve() for x in a.fixtures]])
 rows=[line for line in stdout.splitlines() if line.startswith('RESULT ')]
 assert len(rows)==len(a.fixtures)*4,(label,len(rows))
 all_outputs.append(rows)
assert all_outputs[0]==all_outputs[1],[(x,y) for x,y in zip(*all_outputs) if x!=y]
report=dict(passed=True,combinations=len(all_outputs[0]),byteIdentical=True,originalsUnchanged=True,disabledRedirects=0,fixtures=[dict(name=x.name,sha256=hashlib.sha256(x.read_bytes()).hexdigest()) for x in a.fixtures],outputs=all_outputs[1],commands=commands)
(BASE/'legacy77/results.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
print('legacy77 PASS: '+str(len(all_outputs[0]))+' full-output SHA256/length comparisons; originals unchanged; disabled never redirects')
