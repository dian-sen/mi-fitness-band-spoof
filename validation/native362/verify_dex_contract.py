"""Verify the complete reflection contract against definitions in the supplied APK DEX.
No target code is executed. All vendor definitions/results are written only to --evidence.
"""
import argparse, hashlib, importlib.util, json, re, struct, zipfile
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('--workspace',type=Path);p.add_argument('--apk',type=Path,required=True);p.add_argument('--evidence',type=Path,required=True);a=p.parse_args()
import dex_tables as dex
a.evidence.mkdir(parents=True,exist_ok=True)
metadata={};checks=[]
with zipfile.ZipFile(a.apk) as apk:
 for name in apk.namelist():
  if not re.fullmatch(r'classes[0-9]*[.]dex',name):continue
  data=apk.read(name);strings,types,fields,methods,_=dex.load(data)
  count,offset=struct.unpack_from('<2I',data,96)
  for ci,flags,sup,itf,_,annotation,pos,_ in struct.iter_unpack('<8I',data[offset:offset+count*32]):
   cl=types[ci]
   if not (cl in ('Loyt;','Lcku;','Lvxu;','Lkotlin/Unit;') or cl.startswith(('Lcom/xiaomi/fitness/device/contact/','Lcom/xiaomi/fitness/device/manager/','Lcom/xiaomi/fitness/watch/face/install/','Lcom/xiaomi/fitness/watch/face/viewmodel/FaceEditViewModel;','Lcom/xiaomi/fitness/watch/face/request/FaceApiRequestV2;','Lcom/xiaomi/wearable/','Lcom/xiaomi/fit/device/huami/','Lcom/xiaomi/hm/health/bt/sdk/','Lcom/facebook/react/bridge/','Lcom/facebook/yrn/cxx/bridge/','Lcom/rnfs/','Lkotlin/jvm/functions/','Lkotlin/coroutines/'))):continue
   interfaces=[]
   if itf:
    n=struct.unpack_from('<I',data,itf)[0];interfaces=[types[i] for i in struct.unpack_from('<'+str(n)+'H',data,itf+4)]
   row={'dex':name,'class':cl,'flags':flags,'super':types[sup] if sup<len(types) else None,'interfaces':interfaces,'fields':{},'methods':{}}
   if pos:
    counts=[]
    for _ in range(4):n,pos=dex.uleb(data,pos);counts.append(n)
    for kind,n in enumerate(counts):
     idx=0
     for _ in range(n):
      delta,pos=dex.uleb(data,pos);idx+=delta;access,pos=dex.uleb(data,pos)
      if kind>=2:
       code,pos=dex.uleb(data,pos);row['methods'][methods[idx]]={'flags':access,'codeOffset':code}
      else:row['fields'][fields[idx]]={'flags':access}
   if cl in metadata:raise AssertionError('duplicate definition '+cl)
   metadata[cl]=row

def require(label, condition, evidence):
 checks.append({'label':label,'passed':bool(condition),'evidence':evidence})
 if not condition:raise AssertionError(label+': '+str(evidence))
def typ(name):return 'L'+name.replace('.','/')+';'
def method(owner,name,args,result,hook=False,static=False):
 cl=typ(owner);sig=cl+'->'+name+'('+''.join(args)+')'+result;row=metadata.get(cl,{}).get('methods',{}).get(sig)
 require(sig+' declared',row is not None, {'dex':metadata.get(cl,{}).get('dex'),'definition':row})
 f=row['flags'];require(sig+' dispatch',bool(f&8)==static,hex(f))
 if hook:require(sig+' concrete Java body',row['codeOffset']>0 and not f&(0x100|0x400|0x40|0x1000),{'flags':hex(f),'codeOffset':row['codeOffset']})
 return sig
def field(owner,name,t,static=False,final=False):
 cl=typ(owner);sig=cl+'->'+name+':'+t;row=metadata.get(cl,{}).get('fields',{}).get(sig)
 require(sig+' declared',row is not None,{'dex':metadata.get(cl,{}).get('dex'),'definition':row})
 require(sig+' modifiers',bool(row['flags']&8)==static and (not final or bool(row['flags']&16)),hex(row['flags']))
 return sig
S='Ljava/lang/String;';B='Z';I='I';V='V';O='Ljava/lang/Object;';F='Ljava/io/File;';L='Ljava/util/List;';J='J';BY='[B'
contact='com.xiaomi.fitness.device.contact.DeviceContactImpl';sync=typ('com.xiaomi.fitness.device.contact.export.SyncStateListener');on=typ('com.xiaomi.fitness.device.contact.export.OnSyncCallback');packet=typ('vxu');huami=typ('com.xiaomi.wearable.hm.b0');sdk=typ('com.xiaomi.hm.health.bt.sdk.ISyncSkinCallback');cb=typ('com.facebook.react.bridge.Callback');fn3=typ('kotlin.jvm.functions.Function3');push=typ('com.xiaomi.fitness.watch.face.install.FaceInstallPushCallback');cont=typ('kotlin.coroutines.Continuation');fn1=typ('kotlin.jvm.functions.Function1');readable=typ('com.facebook.react.bridge.ReadableMap');promise=typ('com.facebook.react.bridge.Promise')
registrations=[]
registrations.append(method(contact,'sendFile',[S,I,I,S,I,sync,I],I,hook=True))
registrations.append(method(contact,'call',[S,packet,B,on,I],I,hook=True))
registrations.append(method(contact,'call',[S,I,BY,B,on,I],I,hook=True))
field('vxu','e',I);field('vxu','f',I);method('vxu','M',[BY],packet,hook=True,static=True)
method('com.xiaomi.fitness.device.contact.export.SyncStateListener','onFinish',[S,I],V)
method('com.xiaomi.fitness.device.contact.export.OnSyncCallback','onError',[S,I,I],V)
manager='com.xiaomi.fitness.device.manager.DeviceManager';model='com.xiaomi.fitness.device.manager.DeviceModel';wearable='com.xiaomi.fitness.device.manager.export.WearableDeviceManager'
field(contact,'mWearableDeviceManager',typ(wearable));method(manager,'getCurrentDeviceModel',[],typ(model));method(model,'getDid',[],S)
def ancestors(cl,seen=None):
 seen=set() if seen is None else seen
 if cl in seen:return seen
 seen.add(cl);row=metadata.get(cl,{})
 for parent in [row.get('super'),*row.get('interfaces',[])]:
  if parent:ancestors(parent,seen)
 return seen
require('WearableDeviceManager extends/implements DeviceManager',typ(manager) in ancestors(typ(wearable)),metadata.get(typ(wearable)))
method('com.xiaomi.wearable.hm.b0','onStop',[I],V);method('com.xiaomi.hm.health.bt.sdk.ISyncSkinCallback','onStop',[I],V);method('com.facebook.react.bridge.Callback','invoke',['[Ljava/lang/Object;'],V)
for owner,param in [('com.xiaomi.wearable.HuamiApiImpl',huami),('com.xiaomi.wearable.hm.m$a$a',huami),('com.xiaomi.fit.device.huami.HuaMiApiCallerImpl',sdk)]:registrations.append(method(owner,'syncSkin',[S,param],V,hook=True))
registrations.append(method('com.xiaomi.wearable.yrn.modules.bluetooth.YRNHMBluetoothModule','installWatchFace',[S,cb],V,hook=True))
method('kotlin.jvm.functions.Function3','invoke',[O,O,O],O);method('com.xiaomi.fitness.watch.face.install.FaceInstallPushCallback','onFinish',[B,I],V)
for suffix in ['Ble','Huami']:
 owner='com.xiaomi.fitness.watch.face.install.FaceInstall'+suffix+'Impl'
 registrations.append(method(owner,'preInstall',[S,S,J,J,B,S,S,'Ljava/lang/Integer;',fn3],V,hook=True))
 registrations.append(method(owner,'doInstall',[S,S,'Ljava/lang/Integer;',push],V,hook=True))
base='com.xiaomi.fitness.watch.face.install.FaceInstallBaseImpl';v2='com.xiaomi.fitness.watch.face.install.FaceInstallBleV2Impl';edit='com.xiaomi.fitness.watch.face.viewmodel.FaceEditViewModel'
for owner in [base,v2]:registrations.append(method(owner,'getFilePath',[S,S],F,hook=True))
registrations.append(method(base,'deleteBinFile',[S,S,cont],O,hook=True))
registrations.append(method(edit,'sendImgToDevice',[S,L,L,S,I,'[Ljava/lang/Integer;'],V,hook=True))
registrations.append(method(edit,'transferFontFile',[F,I],V,hook=True))
field('kotlin.Unit','INSTANCE',typ('kotlin.Unit'),static=True,final=True)
for name,args in [('downloadFile',[readable,promise]),('unlink',[S,promise])]:registrations.append(method('com.rnfs.RNFSManager',name,args,V,hook=True))
for name,ret in [('hasKey',B),('getString',S),('getInt',I),('getDouble','D')]:method('com.facebook.react.bridge.ReadableMap',name,[S],ret)
method('com.facebook.react.bridge.Promise','resolve',[O],V)
require('Promise public interface',metadata[promise]['flags']&0x201==0x201,metadata[promise]['flags'])
require('18 unique concrete guard/observer registrations',len(registrations)==18 and len(set(registrations))==18,registrations)
reads=[]
for name,args in [('getFaceOperationList',[I,S,S,S,S,I,fn1,fn1]),('getFaceEntranceV4',[S,B,I,S,fn1,fn1]),('getFaceEntranceV2',[S,S,fn1,fn1]),('getFaceDetail',[S,S,S,L,fn1,fn1])]:reads.append(method('com.xiaomi.fitness.watch.face.request.FaceApiRequestV2',name,args,V,hook=True))
for owner in ['com.facebook.react.bridge.CatalystInstanceImpl','com.facebook.yrn.cxx.bridge.YRNCatalystInstanceImpl']:method(owner,'loadScriptFromFile',[S,S,B],V,hook=True)
for name,args in [('createAssetLoader',[typ('android.content.Context'),S,B]),('createFileLoader',[S,S,B])]:method('com.facebook.react.bridge.JSBundleLoader',name,args,typ('com.facebook.react.bridge.JSBundleLoader'),hook=True,static=True)
legacy={}
for owner,parser in [('oyt','L'),('cku','M')]:
 cl=typ(owner);legacy[owner]={'exists':cl in metadata,'parserPresent':cl+'->'+parser+'('+BY+')'+cl in metadata.get(cl,{}).get('methods',{}),'contactPacketPresent':typ(contact)+'->call('+S+cl+B+on+I+')'+I in metadata[typ(contact)]['methods']}
 require(owner+' legacy complete contract absent',not legacy[owner]['contactPacketPresent'],legacy[owner])
sha=hashlib.sha256(a.apk.read_bytes()).hexdigest();require('target APK sha256 exact',sha=='0ff1a091c7732bfd5d09f82dfd94124e381577d045d0f70fba47e22193b475fa',sha)
result={'passed':True,'apk':str(a.apk),'apkSha256':sha,'checks':checks,'assertions':len(checks),'registrations':registrations,'catalogReads':reads,'legacy':legacy,'boundaries':'DEX static verification only; no target execution, network, device, Gradle or publication'}
(a.evidence/'complete-contract.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf8')
used=set(re.match(r'(L[^;]+;)',s).group(1) for s in registrations+reads)
(a.evidence/'contract-definitions.json').write_text(json.dumps({k:v for k,v in metadata.items() if k in used or k in [typ('vxu'),typ('oyt'),typ('cku')]},ensure_ascii=False,indent=2),encoding='utf8')
print(json.dumps({'passed':True,'assertions':len(checks),'registrations':len(registrations),'catalogReads':len(reads),'legacy':legacy,'report':str(a.evidence/'complete-contract.json')}))
