"""Read-only target DEX audit. Extracted vendor data stays in external evidence."""
import argparse, hashlib, importlib.util, json, re, struct, zipfile
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('--workspace',type=Path,required=True);p.add_argument('--apk',type=Path,required=True);p.add_argument('--evidence',type=Path,required=True);a=p.parse_args()
import dex_tables as dex
scan=dex
a.evidence.mkdir(parents=True,exist_ok=True)
rx=re.compile(r'(DeviceContactImpl;|SyncStateListener;|OnSyncCallback;|/DeviceManager;|/DeviceModel;|/WearableDeviceManager;|HuamiApiImpl;|HuaMiApiCallerImpl;|YRNHMBluetoothModule;|FaceInstall(BleImpl|HuamiImpl|BaseImpl|BleV2Impl|PushCallback);|FaceEditViewModel;|FaceApiRequestV2;|RNFSManager;|JSBundleLoader;|CatalystInstanceImpl;|YRNCatalystInstanceImpl;|/ReadableMap;|/Promise;|/Callback;|/Function[13];|/Continuation;|Lkotlin/Unit;|/ISyncSkinCallback;|^Lcom/xiaomi/wearable/hm/[^/]+;)',re.I)
rows=[];loaded=[];wanted=set()
with zipfile.ZipFile(a.apk) as z:
 for name in z.namelist():
  if not re.fullmatch(r'classes[0-9]*[.]dex',name):continue
  data=z.read(name);s,t,f,m,defs=dex.load(data);loaded.append((name,data,s,t,f,m,defs))
  for cl,sup,anno,fields,methods in defs:
   if cl=='Lcom/xiaomi/fitness/device/contact/DeviceContactImpl;':
    for idx,_ in methods:
     sig=m[idx]
     if '->call(Ljava/lang/String;L' in sig: wanted.add(re.search(r'->call[(]Ljava/lang/String;(L[^;]+;)',sig).group(1))
   if cl in ('Lcom/xiaomi/wearable/HuamiApiImpl;','Lcom/xiaomi/fit/device/huami/HuaMiApiCallerImpl;'):
    for idx,_ in methods:
     sig=m[idx]
     if '->syncSkin(' in sig:wanted.update(re.findall(r'L[^;]+;',sig.split('->')[1]))
code=[]
for name,data,s,t,f,m,defs in loaded:
 for cl,sup,anno,fields,methods in defs:
  if not rx.search(cl) and cl not in wanted:continue
  row={'dex':name,'class':cl,'super':sup,'annotationOffset':anno,'fields':[f[i] for i in fields],'methods':[]}
  for idx,co in methods:
   sig=m[idx];refs=[]
   for off,op,b,args in dex.instructions(data,co):
    kind,val=dex.xop(op,args,s,t,f,m)
    if val:refs.append({'offset':off,'kind':kind,'value':val})
   row['methods'].append({'signature':sig,'codeOffset':co,'references':refs})
   if re.search(r'->(call|sendFile|syncSkin|onStop|preInstall|doInstall|getFilePath|deleteBinFile|sendImgToDevice|transferFontFile|getFaceOperationList|getFaceEntranceV4|getFaceEntranceV2|getFaceDetail|downloadFile|unlink|loadScriptFromFile|createAssetLoader|createFileLoader|[A-Z])[(]',sig):
    code.append(name+' '+sig+' code_item '+hex(co)+' annotation_dir '+hex(anno))
    if co:
     regs,ins,outs,tries=struct.unpack_from('<4H',data,co);code.append(f'REGISTERS {regs} INCOMING {ins} OUTGOING {outs} TRIES {tries}')
    code.extend(scan.fmt(off,op,b,args,(s,t,f,m)) for off,op,b,args in dex.instructions(data,co))
  rows.append(row)
result={'apk':str(a.apk),'sha256':hashlib.sha256(a.apk.read_bytes()).hexdigest(),'derivedTypes':sorted(wanted),'classes':rows}
(a.evidence/'native-signatures.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf8')
(a.evidence/'native-code.txt').write_text(chr(10).join(code),encoding='utf8')
for row in rows:
 if re.search(r'(DeviceContactImpl;|HuamiApiImpl;|FaceApiRequestV2;|RNFSManager;|JSBundleLoader;|CatalystInstanceImpl;|YRNCatalystInstanceImpl;)',row['class']) or row['class'] in wanted:
  print(row['dex'],row['class'])
  for m in row['methods']:
   if re.search(r'->(call|sendFile|syncSkin|getFaceOperationList|getFaceEntranceV4|getFaceEntranceV2|getFaceDetail|downloadFile|unlink|loadScriptFromFile|createAssetLoader|createFileLoader|[A-Z])[(]',m['signature']):print(m['signature'])
print(json.dumps({'classes':len(rows),'derivedTypes':sorted(wanted),'evidence':str(a.evidence)}))
