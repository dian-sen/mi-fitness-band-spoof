#!/usr/bin/env python3
"""Fresh javac model stages + borrowed common79 actual-five-module VM; no Gradle."""
from pathlib import Path
import hashlib,json,subprocess,time,traceback
import os
import shutil

BASE = Path(__file__).resolve().parent
ROOT = BASE.parent.parent
OLD = Path(os.environ['MIFITNESS_BASELINE']).resolve()
FIXTURE = Path(os.environ['MIFITNESS_COMMON362']).resolve()
JDK = os.environ.get('MIFITNESS_JDK') or os.environ.get('JAVA_HOME')
JAVA = Path(JDK).resolve() / 'bin' if JDK else Path(shutil.which('javac') or 'javac').parent
EXE = '.exe' if os.name == 'nt' else ''
NODE = os.environ.get('MIFITNESS_NODE') or shutil.which('node') or 'node'

NAMES='ModelPolicy JsBundlePatcher DownloadOnlyJsPatcher DialCachePatcher DecryptedJsPatcher DownloadRequestModelPatcher RequestCallsitePatcher DialCatalogPatcher CatalogReadTrace AdaptiveCapabilityProfile BusinessDiagnostics BusinessTrace RequestCallTrace ModuleLog HookEngine HookCallback HookCall HookRegistration CommonRequestPatcher CommonRequestTrace'.split()
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def main():
 build=BASE/'build'/('run-'+str(time.time_ns()));build.mkdir(parents=True)
 sources={label:[tree/'app/src/main/java/io/github/dian_sen/bandspoof'/(name+'.java') for name in NAMES] for label,tree in [('baseline',OLD),('candidate',ROOT)]}
 sources['candidate'].append(ROOT/'app/src/main/java/io/github/dian_sen/bandspoof/CommonDownloadModelPatcher.java')
 tests=[BASE/'Model80.java',BASE/'actual_model80.cjs',BASE/'run_model80.py']
 inputs=[p for paths in sources.values() for p in paths]+tests+[FIXTURE]
 before={str(p):sha(p) for p in inputs}
 report=dict(passed=False,commands=[],build=str(build),sourceHashesBefore=before,fixture=dict(path=str(FIXTURE),bytes=FIXTURE.stat().st_size,sha256=sha(FIXTURE)),java={})
 def save():
  text=json.dumps(report,ensure_ascii=False,indent=2);(build/'report.json').write_text(text,encoding='utf8');(BASE/'report.json').write_text(text,encoding='utf8')
 def run(argv,label):
  q=subprocess.run(list(map(str,argv)),cwd=BASE,capture_output=True,text=True,encoding='utf8',errors='replace');log=build/(label+'.log');log.write_text(q.stdout+'\n'+q.stderr,encoding='utf8');report['commands'].append(dict(label=label,argv=list(map(str,argv)),exitCode=q.returncode,log=str(log)));save()
  if q.returncode:raise RuntimeError(label+': '+q.stdout+q.stderr)
 try:
  assert report['fixture']['sha256']=='4335c08fb7405725eb2c5f0c00ddeaab1bea0dbe97aa2ded0031a72c856b1b53'
  stubs=sorted((ROOT/'validation/common79/stubs').rglob('*.java'))
  for label in ['baseline','candidate']:
   classes=build/label/'classes';classes.mkdir(parents=True);output=build/label/'output';output.mkdir()
   run([JAVA / ('javac' + EXE),'-encoding','UTF-8','--release','17','-d',classes,*sources[label],*stubs,BASE/'Model80.java'],label+'-javac')
   run([JAVA / ('java' + EXE),'-Xmx2g','-cp',classes,'io.github.dian_sen.bandspoof.Model80',output,FIXTURE],label+'-generate')
   report['java'][label]=json.loads((output/'java-results.json').read_text(encoding='utf8'))
  manifest=dict(original=str(FIXTURE),baseline=str(build/'baseline/output'),candidate=str(build/'candidate/output'),result=str(build/'actual-results.json'),policies=report['java']['candidate']['outputs'])
  mp=build/'manifest.json';mp.write_text(json.dumps(manifest),encoding='utf8')
  for label in ['baseline','candidate']:
   for p in (build/label/'output').glob('*.js'):run([NODE,'--check',p],label+'-syntax-'+p.stem)
  run([NODE,BASE/'actual_model80.cjs',mp],'actual-model80')
  report['actualNode']=json.loads((build/'actual-results.json').read_text(encoding='utf8'));report['passed']=True
 except BaseException as error:
  report['error']=str(error);report['traceback']=traceback.format_exc();print(str(error))
 finally:
  report['sourceHashesAfter']={str(p):sha(p) for p in inputs};report['sourceHashesStable']=before==report['sourceHashesAfter'];report['passed']=report['passed'] and report['sourceHashesStable'];report['assertions']=sum(r['assertions'] for r in report['java'].values())+report.get('actualNode',{}).get('assertions',0);save()
 print(json.dumps({k:report.get(k) for k in ['passed','assertions','sourceHashesStable','build']}));return 0 if report['passed'] else 1
if __name__=='__main__':raise SystemExit(main())
