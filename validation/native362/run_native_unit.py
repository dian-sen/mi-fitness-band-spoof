"""Compile real native sources and their JUnit tests offline; never invokes Gradle."""
import argparse, hashlib, importlib.util, json, os, re, subprocess, time
from pathlib import Path
BASE=Path(__file__).resolve().parent;PROJECT=BASE.parent.parent;ADAPTIVE=BASE.parent/'native-adaptive';PRODUCTION=PROJECT/'app/src/main/java/io/github/dian_sen/bandspoof';TESTS=PROJECT/'app/src/test/java/io/github/dian_sen/bandspoof'
p=argparse.ArgumentParser();p.add_argument('--java-home',type=Path,required=True);p.add_argument('--junit',type=Path,required=True);p.add_argument('--hamcrest',type=Path,required=True);a=p.parse_args()
spec=importlib.util.spec_from_file_location('adaptive_runner',ADAPTIVE/'run_native_adaptive.py');adaptive=importlib.util.module_from_spec(spec);spec.loader.exec_module(adaptive)
names='ConfigContractTest NativeGuardContractTest NativeSignaturesTest NativeCatalogModelsTest NativeCatalogHooksTest ReactDownloadObserverSignatureTest ObservedPromiseTest HookRegistrationTest WatchFaceDownloadPathsTest FaceEditContextTest'.split()
build=BASE/'build'/('junit-'+str(time.time_ns()));build.mkdir(parents=True);classes=build/'classes';classes.mkdir()
buildconfig=build/'BuildConfig.java';buildconfig.write_text('package io.github.dian_sen.bandspoof; public final class BuildConfig { public static final String APPLICATION_ID="io.github.dian_sen.bandspoof"; }',encoding='utf8')
files=sorted((ADAPTIVE/'src').rglob('*.java'))+[PRODUCTION/(n+'.java') for n in adaptive.REAL]+[TESTS/(n+'.java') for n in names]+[buildconfig]
hashes={str(f.relative_to(PROJECT)):hashlib.sha256(f.read_bytes()).hexdigest() for f in files}
def run(command,log):
 r=subprocess.run([str(v) for v in command],stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,encoding='utf8',errors='replace');log.write_text(r.stdout,encoding='utf8')
 if r.returncode:print(r.stdout);raise SystemExit(r.returncode)
 return r.stdout
ext='.exe' if os.name=='nt' else '';cp=os.pathsep.join(map(str,[a.junit,a.hamcrest]))
run([a.java_home/'bin'/('javac'+ext),'-encoding','UTF-8','--release','17','-cp',cp,'-d',classes,*files],build/'javac.log')
out=run([a.java_home/'bin'/('java'+ext),'-cp',str(classes)+os.pathsep+cp,'org.junit.runner.JUnitCore',*['io.github.dian_sen.bandspoof.'+n for n in names]],build/'junit.log')
assert all(hashlib.sha256(f.read_bytes()).hexdigest()==hashes[str(f.relative_to(PROJECT))] for f in files),'verification source changed'
m=re.search(r'OK [(]([0-9]+) tests[)]',out);assert m,out
result={'passed':True,'tests':int(m.group(1)),'classes':names,'sourceHashes':hashes,'sourcesStable':True,'build':str(build),'fakeEdges':['Android Context/AssetManager','DownloadOnlyResources storage counters','BundleFilePatcher availability','BuildConfig APPLICATION_ID copied from inspected Gradle configuration'],'stdout':out}
(BASE/'junit-results.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf8');print(json.dumps({'passed':True,'tests':int(m.group(1)),'classes':len(names),'report':str(BASE/'junit-results.json')}))
