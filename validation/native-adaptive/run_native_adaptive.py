#!/usr/bin/env python3
"""Exercise real native installers offline; only Android/storage edges are explicit fakes.

No production source is rewritten. Bytecode remapping gives javac fixtures the
same root-package obfuscated packet names present in the inspected APKs.
"""
from __future__ import annotations
import argparse
import json
import hashlib
from pathlib import Path
import struct
import subprocess
import time

BASE = Path(__file__).resolve().parent
PRODUCTION = BASE.parent.parent / "app/src/main/java/io/github/dian_sen/bandspoof"
REAL = "ConfigContract NativeSignatures PrepareResourceIdentity NativeGuardContract DownloadOnlyGuard ReactDownloadObserver ObservedPromise DownloadedResourceStore WatchFaceDownloadPaths FaceEditContext WatchFaceTransferPolicy HookRegistration HookCall HookCallback HookEngine ModelPolicy NativeCatalogModels NativeCatalogHooks CatalogRequestHooks AssetBundleHooks ModuleLog DiagnosticTrace RemoteConfigSnapshot AssetFactoryTrace".split()

def source(root: Path, name: str, body: str) -> None:
    path = root / (name.replace(".", "/") + ".java")
    path.parent.mkdir(parents=True, exist_ok=True)
    package, _, cls = name.rpartition(".")
    path.write_text(("package " + package + ";\n" if package else "") + body.replace("$CLASS$", cls), encoding="utf-8")

def remap(data: bytes) -> bytes:
    """Rewrite only CONSTANT_Utf8 entries, preserving every other class-file byte."""
    count = struct.unpack_from(">H", data, 8)[0]
    result = bytearray(data[:10]); offset = 10; index = 1
    sizes = {3:4, 4:4, 5:8, 6:8, 7:2, 8:2, 9:4, 10:4, 11:4, 12:4, 15:3, 16:2, 17:4, 18:4, 19:2, 20:2}
    while index < count:
        tag = data[offset]; result.append(tag); offset += 1
        if tag == 1:
            length = struct.unpack_from(">H", data, offset)[0]; offset += 2
            value = data[offset:offset+length].replace(b"wire/oyt", b"oyt").replace(b"wire/cku", b"cku").replace(b"wire/vxu", b"vxu")
            result.extend(struct.pack(">H", len(value))); result.extend(value); offset += length
        else:
            size = sizes[tag]; result.extend(data[offset:offset+size]); offset += size
            if tag in (5, 6): index += 1
        index += 1
    result.extend(data[offset:]); return bytes(result)

def fixtures(root: Path, packet: str, parser: str) -> None:
    # These are exact target method/field shapes, never replacement production implementations.
    definitions = {
        "wire." + packet: "public class $CLASS$ { public int e=4,f=4; public static $CLASS$ " + parser + "(byte[] b){if(b==null || b.length<2)throw new IllegalArgumentException(); $CLASS$ p=new $CLASS$();p.e=b[0];p.f=b[1];return p;} public static Object L(String unrelated){return null;} }",
        "com.xiaomi.fitness.device.contact.export.SyncStateListener": "public interface $CLASS$ { void onFinish(String did,int result); }",
        "com.xiaomi.fitness.device.contact.export.OnSyncCallback": "public interface $CLASS$ { void onError(String did,int type,int code); }",
        "com.xiaomi.fitness.device.manager.DeviceModel": "public interface $CLASS$ { String getDid(); }",
        "com.xiaomi.fitness.device.manager.DeviceManager": "public interface $CLASS$ { DeviceModel getCurrentDeviceModel(); }",
        "com.xiaomi.fitness.device.manager.export.WearableDeviceManager": "public abstract class $CLASS$ implements com.xiaomi.fitness.device.manager.DeviceManager {}",
        "com.xiaomi.fitness.device.contact.DeviceContactImpl": "import com.xiaomi.fitness.device.contact.export.*; public class $CLASS$ { public com.xiaomi.fitness.device.manager.export.WearableDeviceManager mWearableDeviceManager; public int sendFile(String d,int t,int s,String p,int n,SyncStateListener c,int i){return 0;} public void sendFile(int t,int s,String p,int n,SyncStateListener c,int i){} public int call(String d,wire."+packet+" p,boolean b,OnSyncCallback c,int i){return 0;} public int call(String d,int t,byte[] p,boolean b,OnSyncCallback c,int i){return 0;} }",
        "com.xiaomi.wearable.hm.b0": "public interface $CLASS$ { void onStop(int code); }",
        "com.xiaomi.wearable.HuamiApiImpl": "public class $CLASS$ { public void syncSkin(String p,com.xiaomi.wearable.hm.b0 c){} }",
        "com.xiaomi.wearable.hm.m$a$a": "public class $CLASS$ { public void syncSkin(String p,b0 c){} }",
        "com.xiaomi.hm.health.bt.sdk.ISyncSkinCallback": "public interface $CLASS$ { void onStop(int code); }",
        "com.xiaomi.fit.device.huami.HuaMiApiCallerImpl": "public class $CLASS$ { public void syncSkin(String p,com.xiaomi.hm.health.bt.sdk.ISyncSkinCallback c){} }",
        "com.facebook.react.bridge.Callback": "public interface $CLASS$ { void invoke(Object[] values); }",
        "com.xiaomi.wearable.yrn.modules.bluetooth.YRNHMBluetoothModule": "public class $CLASS$ { public void installWatchFace(String p,com.facebook.react.bridge.Callback c){} }",
        "kotlin.jvm.functions.Function3": "public interface $CLASS$ { Object invoke(Object a,Object b,Object c); }",
        "kotlin.jvm.functions.Function1": "public interface $CLASS$ { Object invoke(Object a); }",
        "kotlin.coroutines.Continuation": "public interface $CLASS$ {}",
        "kotlin.Unit": "public final class $CLASS$ { public static final Unit INSTANCE=new Unit(); }",
        "com.xiaomi.fitness.watch.face.install.FaceInstallPushCallback": "public interface $CLASS$ { void onFinish(boolean done,int code); }",
        "com.xiaomi.fitness.watch.face.install.FaceInstallBaseImpl": "public class $CLASS$ { public java.io.File getFilePath(String a,String b){return null;} public Object deleteBinFile(String a,String b,kotlin.coroutines.Continuation c){return kotlin.Unit.INSTANCE;} }",
        "com.xiaomi.fitness.watch.face.install.FaceInstallBleV2Impl": "public class $CLASS$ { public java.io.File getFilePath(String a,String b){return null;} }",
        "com.xiaomi.fitness.watch.face.viewmodel.FaceEditViewModel": "public class $CLASS$ { public void sendImgToDevice(String d,java.util.List a,java.util.List b,String p,int x,Integer[] n){} public void transferFontFile(java.io.File f,int t){} }",
        "com.facebook.react.bridge.ReadableMap": "public interface $CLASS$ { boolean hasKey(String key); String getString(String key); int getInt(String key); double getDouble(String key); }",
        "com.facebook.react.bridge.Promise": "public interface $CLASS$ { void resolve(Object value); }",
        "com.rnfs.RNFSManager": "public class $CLASS$ { public void downloadFile(com.facebook.react.bridge.ReadableMap map,com.facebook.react.bridge.Promise promise){} public void unlink(String path,com.facebook.react.bridge.Promise promise){} }",
        "com.facebook.react.bridge.CatalystInstanceImpl": "public class $CLASS$ { public void loadScriptFromFile(String f,String u,boolean sync){} }",
        "com.facebook.yrn.cxx.bridge.YRNCatalystInstanceImpl": "public class $CLASS$ { public void loadScriptFromFile(String f,String u,boolean sync){} }",
        "com.facebook.react.bridge.JSBundleLoader": "public class $CLASS$ { public static JSBundleLoader createAssetLoader(android.content.Context c,String url,boolean sync){return new JSBundleLoader();} public static JSBundleLoader createFileLoader(String file,String url,boolean sync){return new JSBundleLoader();} }",
        "com.xiaomi.fitness.watch.face.request.FaceApiRequestV2": "import kotlin.jvm.functions.Function1; public class $CLASS$ { public void getFaceOperationList(int a,String b,String c,String model,String region,int d,Function1 ok,Function1 fail){} public void getFaceEntranceV4(String model,boolean a,int b,String c,Function1 ok,Function1 fail){} public void getFaceEntranceV2(String model,String region,Function1 ok,Function1 fail){} public void getFaceDetail(String model,String a,String b,java.util.List c,Function1 ok,Function1 fail){} }",
    }
    for suffix in ("Ble", "Huami"):
        definitions["com.xiaomi.fitness.watch.face.install.FaceInstall"+suffix+"Impl"] = "public class $CLASS$ { public void preInstall(String d,String f,long a,long b,boolean c,String e,String g,Integer h,kotlin.jvm.functions.Function3 callback){} public void doInstall(String d,String f,Integer g,FaceInstallPushCallback c){} }"
    if packet == "ambiguous":
        definitions.pop("wire.ambiguous")
        contact = definitions["com.xiaomi.fitness.device.contact.DeviceContactImpl"].replace("wire.ambiguous", "wire.vxu")
        extra = " public int call(String d,wire.oyt p,boolean b,OnSyncCallback c,int i){return 0;} public int call(String d,wire.cku p,boolean b,OnSyncCallback c,int i){return 0;} "
        definitions["com.xiaomi.fitness.device.contact.DeviceContactImpl"] = contact[:-1] + extra + "}"
        for actual, parse in (("oyt", "L"), ("cku", "M"), ("vxu", "M")):
            definitions["wire."+actual] = "public class $CLASS$ { public int e=4,f=4; public static $CLASS$ "+parse+"(byte[] b){return new $CLASS$();} }"
    for name, body in definitions.items(): source(root, name, body)

def main() -> int:
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--java-home", type=Path, required=True)
    args=parser.parse_args()
    (BASE/"native-results.json").write_text(json.dumps({"passed":False,"stage":"initializing"}),encoding="utf-8")
    exe=".exe" if __import__("os").name=="nt" else ""
    javac=args.java_home/"bin"/("javac"+exe); java=args.java_home/"bin"/("java"+exe)
    build=BASE/"build"/("run-"+str(time.time_ns())); common=build/"common"; common.mkdir(parents=True)
    def run(command: list[str], log: Path):
        result=subprocess.run(command,text=True,encoding="utf-8",errors="replace",stdout=subprocess.PIPE,stderr=subprocess.STDOUT)
        log.write_text(result.stdout,encoding="utf-8")
        if result.returncode: print(result.stdout); raise SystemExit(result.returncode)
        return result.stdout
    files=sorted((BASE/"src").rglob("*.java"))+[PRODUCTION/(name+".java") for name in REAL]
    input_files=[*files,Path(__file__).resolve()]
    def hashes(): return {p.relative_to(BASE.parent.parent).as_posix():hashlib.sha256(p.read_bytes()).hexdigest() for p in input_files}
    initial_hashes=hashes()
    run([str(javac),"-encoding","UTF-8","--release","17","-d",str(common),*map(str,files)],build/"javac-common.log")
    records=[]
    for packet,method in (("oyt","L"),("cku","M"),("vxu","M"),("ambiguous","M")):
        # Keep generated source paths below Windows MAX_PATH even for the ambiguity fixture.
        fixture=build/("amb" if packet=="ambiguous" else packet); src=fixture/"src"; raw=fixture/"raw"; target=fixture/"classes"
        raw.mkdir(parents=True); target.mkdir()
        fixtures(src,packet,method)
        run([str(javac),"-encoding","UTF-8","--release","17","-cp",str(common),"-d",str(raw),*map(str,src.rglob("*.java"))],fixture/"javac.log")
        for path in raw.rglob("*.class"):
            rel=path.relative_to(raw)
            if str(rel).replace("\\","/") in ("wire/oyt.class","wire/cku.class","wire/vxu.class"): rel=Path(rel.name)
            out=target/rel; out.parent.mkdir(parents=True,exist_ok=True); out.write_bytes(remap(path.read_bytes()))
        output=run([str(java),"-cp",str(common),"io.github.dian_sen.bandspoof.NativeAdaptiveIntegration",str(target),packet,str(fixture/"storage")],fixture/"test.log")
        for line in output.splitlines():
            if line.startswith("{"): records.append(json.loads(line))
        print(output.splitlines()[-1])
    assert hashes()==initial_hashes, "native production or test sources changed during verification"
    cases=[record for record in records if record["scenario"]!="summary"]
    assertions=sum(record["assertions"] for record in cases)
    result={"passed":True,"profileRuns":3,"ambiguityFixtureRuns":1,"scenarios":len(cases),"assertions":assertions,"records":records,"productionSources":REAL,"sourceHashes":initial_hashes,"sourcesStable":True,"fakes":["Android Context/AssetManager","DownloadOnlyResources storage edge (counters)","BundleFilePatcher storage edge (availability only)","target APK classes"],"build":str(build)}
    (BASE/"native-results.json").write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding="utf-8")
    print(json.dumps({"passed":True,"profileRuns":3,"ambiguityFixtureRuns":1,"scenarios":len(cases),"assertions":assertions,"report":str(BASE/"native-results.json")}))
    return 0
if __name__=="__main__": raise SystemExit(main())
