#!/usr/bin/env python3
"""COMMON79 only: fresh production baseline/candidate Java pipe + actual Metro Node + native receiver."""
from pathlib import Path
import argparse, hashlib, json, subprocess, time, traceback, sys
import os
import shutil

BASE = Path(__file__).resolve().parent
# This suite compares the diagnostic-only 0.7.9 change against 0.7.8.
ROOT = Path(os.environ['MIFITNESS_CANDIDATE']).resolve()
OLD = Path(os.environ['MIFITNESS_BASELINE']).resolve()
FIXTURE = Path(os.environ['MIFITNESS_COMMON362']).resolve()
JDK = os.environ.get('MIFITNESS_JDK') or os.environ.get('JAVA_HOME')
JAVA = Path(JDK).resolve() / 'bin' if JDK else Path(shutil.which('javac') or 'javac').parent
EXE = '.exe' if os.name == 'nt' else ''
NODE = os.environ.get('MIFITNESS_NODE') or shutil.which('node') or 'node'

NAMES='ModelPolicy JsBundlePatcher DownloadOnlyJsPatcher DialCachePatcher DecryptedJsPatcher DownloadRequestModelPatcher RequestCallsitePatcher DialCatalogPatcher CatalogReadTrace BundleFilePatcher AssetBundlePath AdaptiveCapabilityProfile BusinessDiagnostics BusinessTrace RequestCallTrace ModuleLog HookEngine HookCallback HookCall HookRegistration'.split()
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def snap(paths):return {str(p):sha(p) for p in paths}
def main():
 parser=argparse.ArgumentParser();parser.add_argument('--java-only',action='store_true');parser.add_argument('--reuse-build',type=Path);args=parser.parse_args()
 build=args.reuse_build.resolve() if args.reuse_build else BASE/'build'/('run-'+str(time.time_ns()));build.mkdir(parents=True,exist_ok=True)
 production={label:sorted((tree/'app/src/main').rglob('*')) for label,tree in [('baseline',OLD),('candidate',ROOT)]}
 production={label:[p for p in paths if p.is_file()] for label,paths in production.items()}
 tests=[p for p in BASE.rglob('*') if p.is_file() and 'build' not in p.relative_to(BASE).parts and p.suffix in ['.java','.py','.cjs']]
 before={label:snap(paths) for label,paths in production.items()};test_before=snap(tests);fixture_before=sha(FIXTURE)
 path=build/'report.json'
 report=dict(schemaVersion=1,passed=False,phase='start',build=str(build),commands=[],java={},sourceHashBefore=before,testHashBefore=test_before,fixtureHashBefore=dict(path=str(FIXTURE),sha256=fixture_before,bytes=FIXTURE.stat().st_size),boundary=['Offline Java 17 freshly compiled real production patchers, pipeline, diagnostics and HookCall','Fake Android Context/AssetManager/AtomicFile adapters (no Android crash-recovery claim)','Fake RNFS/PROMISE method and explicit hook dispatch; production receiver and ModuleLog are real','Actual complete Metro modules 1243,1244,1245,1247,2631; Axios transport/platform/credentials/time/Babel helpers and CryptoJS primitive interface faked','No device, network, paid authorization, firmware, APK install, Gradle, legacy342 matrix or production writes','Full vendor bundles only copied/generated under validation/common79/build, never source fixtures'])
 def save():
  path.write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
  (BASE/'report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
 def run(argv,label,required=True):
  started=time.time();q=subprocess.run(list(map(str,argv)),cwd=BASE,text=True,encoding='utf-8',errors='replace',capture_output=True)
  log=build/(label+'.log');log.write_text(q.stdout+('\nSTDERR:\n'+q.stderr if q.stderr else ''),encoding='utf-8')
  report['commands'].append(dict(label=label,argv=list(map(str,argv)),exitCode=q.returncode,seconds=round(time.time()-started,3),log=str(log)));save()
  if required and q.returncode:raise RuntimeError(label+': '+q.stdout+q.stderr)
  return q
 try:
  assert (FIXTURE.stat().st_size,fixture_before)==(6526811,'4335c08fb7405725eb2c5f0c00ddeaab1bea0dbe97aa2ded0031a72c856b1b53'),'fixture pin mismatch'
  for label,tree in [('baseline',OLD),('candidate',ROOT)]:
   classes=build/label/'classes';classes.mkdir(parents=True,exist_ok=True)
   sources=[tree/'app/src/main/java/io/github/dian_sen/bandspoof'/(n+'.java') for n in NAMES]
   if label=='candidate':sources += [tree/'app/src/main/java/io/github/dian_sen/bandspoof'/(n+'.java') for n in ['CommonRequestPatcher','CommonRequestTrace']]
   helpers=[BASE/'Pipeline79.java',*sorted((BASE/'stubs').rglob('*.java'))]
   if label=='candidate':helpers+=[BASE/'Boundary79.java']
   if not args.reuse_build:
    report['phase']=label+'-fresh-javac';save();run([JAVA / ('javac' + EXE),'-encoding','UTF-8','--release','17','-d',classes,*sources,*helpers],label+'-javac')
    for mode in ['installed','unavailable']:
     output=build/label/mode;report['phase']=label+'-'+mode;save();run([JAVA / ('java' + EXE),'-Xmx2g','-cp',classes,'io.github.dian_sen.bandspoof.Pipeline79',output,mode,FIXTURE],label+'-'+mode)
   report['java'][label]={mode:json.loads((build/label/mode/'java-results.json').read_text(encoding='utf-8')) for mode in ['installed','unavailable']}
  report['boundaryJava']=json.loads((build/'candidate/installed/boundary-results.json').read_text(encoding='utf-8'))
  assert (build/'baseline/unavailable/cross.js').read_bytes()==(build/'candidate/unavailable/cross.js').read_bytes(),'receiver unavailable protected outputs differ'
  report['unavailableFullOutputByteIdentical']=True
  if not args.java_only:
   manifest=dict(original=str(FIXTURE),baseline=str(build/'baseline/installed'),candidate=str(build/'candidate/installed'),result=str(build/'actual-results.json'),markers=str(build/'markers.txt'),logger=str(build/'candidate/installed/logger.js'))
   manifest_path=build/'actual-manifest.json';manifest_path.write_text(json.dumps(manifest),encoding='utf-8')
   syntax=[]
   for label in ['baseline','candidate']:
    for name in ['cross','same','strict0','strict1']:
     p=build/label/'installed'/(name+'.js');run([NODE,'--check',p],'syntax-'+label+'-'+name);syntax.append(dict(path=str(p),sha256=sha(p)))
   report['syntax']=syntax;report['phase']='actual-node';save()
   run([NODE,BASE/'actual_common79.cjs',manifest_path],'actual-common79')
   report['actualNode']=json.loads((build/'actual-results.json').read_text(encoding='utf-8'))
   report['phase']='native-receiver';save();run([JAVA / ('java' + EXE),'-cp',build/'candidate/classes','io.github.dian_sen.bandspoof.Pipeline79',build/'receiver','receiver',build/'markers.txt'],'native-receiver79')
   report['receiver']=json.loads((build/'receiver/receiver-results.json').read_text(encoding='utf-8'))
  report['phase']='java-complete' if args.java_only else 'complete';report['passed']=True
 except BaseException as error:report['error']=str(error);report['traceback']=traceback.format_exc();print(report['error'])
 finally:
  after={label:snap(paths) for label,paths in production.items()};test_after=snap(tests)
  report['sourceHashAfter']=after;report['sourceHashesStable']=before==after;report['testHashAfter']=test_after;report['testHashesStable']=test_before==test_after
  report['fixtureHashAfter']=sha(FIXTURE);report['fixtureUnchanged']=report['fixtureHashAfter']==fixture_before
  if not all(report[k] for k in ['sourceHashesStable','testHashesStable','fixtureUnchanged']):report['passed']=False
  report['assertions']=sum(m['assertions'] for v in report['java'].values() for m in v.values())+report.get('boundaryJava',{}).get('assertions',0)+report.get('actualNode',{}).get('assertions',0)+report.get('receiver',{}).get('assertions',0)
  save()
 print(json.dumps({k:report.get(k) for k in ['passed','phase','assertions','sourceHashesStable','testHashesStable','fixtureUnchanged']}));print('report='+str(path))
 return 0 if report['passed'] else 1
if __name__=='__main__':raise SystemExit(main())
