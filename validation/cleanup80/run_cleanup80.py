"""Fresh real resource-pipeline JUnit validation. No Gradle/device/network."""
import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import time
from pathlib import Path

BASE = Path(__file__).resolve().parent
PROJECT = BASE.parent.parent
PROD = PROJECT / 'app/src/main/java/io/github/dian_sen/bandspoof'
TESTS = PROJECT / 'app/src/test/java/io/github/dian_sen/bandspoof'
NAMES = 'PendingExports DownloadedResourceStore WatchFaceDownloadPaths ScopedResourceCleanup ResourceStaging DownloadOnlyResources DownloadedResourceExport ReactDownloadObserver HookCall NativeSignatures HookEngine HookCallback PrepareResourceIdentity ResourceCleanupHooks'.split()
UNIT_NAMES = 'ScopedResourceCleanupTest ScopedPreparationCleanupTest ResourceStagingTest DownloadedResourceStoreTest DownloadedResourceSourceTest WatchFaceDownloadPathsTest ResourceCleanupHooksTest PrepareResourceIdentityTest PendingExportsTest'.split()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--java-home', type=Path, required=True)
    parser.add_argument('--junit', type=Path, required=True)
    parser.add_argument('--hamcrest', type=Path, required=True)
    args = parser.parse_args()
    temp = BASE / 'build' / 'tmp'
    temp.mkdir(parents=True, exist_ok=True)
    os.environ.update(TEMP=str(temp), TMP=str(temp), PYTHONDONTWRITEBYTECODE='1')
    build = BASE / 'build' / ('run-' + str(time.time_ns()))
    classes = build / 'classes'
    classes.mkdir(parents=True)
    files = (sorted((BASE / 'stubs').rglob('*.java'))
             + [PROD / (name + '.java') for name in NAMES]
             + [PROD / 'WatchFaceTransferPolicy.java']
             + [TESTS / (name + '.java') for name in UNIT_NAMES]
             + [TESTS / 'HostFileIdentity.java']
             + [PROJECT / 'app/src/test/java' / (name + '.java') for name in ['vxu', 'vvu', 'tvu']]
             + [BASE / 'ResourcePipeline80Test.java', BASE / 'ExportRecovery81Test.java'])
    for name in NAMES:
        assert not list((BASE / 'stubs').rglob(name + '.java')), 'Production class is stubbed: ' + name
    adapter = BASE / 'host_file_identity.py'
    inputs = files + [adapter, Path(__file__).resolve()]
    hashes = {file.relative_to(PROJECT).as_posix(): hashlib.sha256(file.read_bytes()).hexdigest() for file in inputs}
    source_hash = hashlib.sha256(json.dumps(hashes, sort_keys=True, separators=(',', ':')).encode('utf8')).hexdigest()
    (build / 'source-hashes.json').write_text(json.dumps(hashes, ensure_ascii=False, indent=2), encoding='utf8')
    classpath = os.pathsep.join(map(str, [args.junit, args.hamcrest]))
    ext = '.exe' if os.name == 'nt' else ''
    commands = []

    def run(command, name):
        command = [str(part) for part in command]
        result = subprocess.run(command, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                text=True, encoding='utf8', errors='replace')
        (build / name).write_text(result.stdout, encoding='utf8')
        commands.append({'command': command, 'exitCode': result.returncode, 'log': str(build / name)})
        return result

    compile_result = run([args.java_home / 'bin' / ('javac' + ext), '-J-Djava.io.tmpdir=' + str(temp),
                          '-encoding', 'UTF-8', '--release', '17', '-cp', classpath, '-d', classes, *files], 'javac.log')
    test_names = UNIT_NAMES + ['ResourcePipeline80Test', 'ExportRecovery81Test']
    test_result = None
    if compile_result.returncode == 0:
        test_result = run([args.java_home / 'bin' / ('java' + ext), '-Djava.io.tmpdir=' + str(temp),
                           '-Dcleanup80.python=' + sys.executable, '-Dcleanup80.statScript=' + str(adapter),
                           '-cp', str(classes) + os.pathsep + classpath, 'org.junit.runner.JUnitCore',
                           *['io.github.dian_sen.bandspoof.' + name for name in test_names]], 'junit.log')
    out = '' if test_result is None else test_result.stdout
    stable = all(hashlib.sha256(file.read_bytes()).hexdigest() == hashes[file.relative_to(PROJECT).as_posix()] for file in inputs)
    match = re.search(r'OK [(]([0-9]+) tests[)]', out)
    failure = re.search(r'Tests run: ([0-9]+),  Failures: ([0-9]+)', out)
    tests = int(match.group(1)) if match else int(failure.group(1)) if failure else 0
    failures = 0 if match else int(failure.group(2)) if failure else None
    calls = re.search(r'cleanup80-host-stat freshLookups=([0-9]+)', out)
    lookups = int(calls.group(1)) if calls else 0
    passed = bool(compile_result.returncode == 0 and test_result is not None and test_result.returncode == 0
                  and match and stable and lookups > 0)
    report_dir = BASE / 'reports' / source_hash
    report_dir.mkdir(parents=True, exist_ok=True)
    result = {'passed': passed, 'tests': tests, 'counts': {'tests': tests, 'failures': failures},
              'NAMES': NAMES, 'unitNames': test_names, 'sourceHash': source_hash, 'sourceHashes': hashes,
              'sourceStable': stable, 'sourcesStable': stable,
              'hostIdentity': {'reader': 'Python os.stat(path, follow_symlinks=False)', 'freshEveryLookup': True,
                               'cached': False, 'keyFields': ['st_dev', 'st_ino'], 'python': sys.executable,
                               'script': str(adapter), 'freshLookups': lookups},
              'build': str(build), 'report': str(report_dir / 'cleanup80-results.json'), 'temp': str(temp),
              'commands': commands,
              'fakes': ['Android Context/Looper/Handler/Toast', 'MediaStore provider close/read/publish/query fault injector',
                        'AndroidResourceDescriptor replaced by host NIO NOFOLLOW FileChannel',
                        'RNFS/Promise/CommonBridgeModule interface shapes; real ResourceCleanupHooks installer'],
              'stdout': out}
    data = json.dumps(result, ensure_ascii=False, indent=2)
    (report_dir / 'cleanup80-results.json').write_text(data, encoding='utf8')
    (BASE / 'cleanup80-results.json').write_text(data, encoding='utf8')
    print(json.dumps({key: result[key] for key in ['passed', 'counts', 'sourceHash', 'sourceStable', 'report', 'build']}, ensure_ascii=False))
    if not passed:
        print(compile_result.stdout if compile_result.returncode else out)
        raise SystemExit(compile_result.returncode or (test_result.returncode if test_result else 1) or 1)


if __name__ == '__main__':
    main()
