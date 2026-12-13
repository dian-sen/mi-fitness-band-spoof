'use strict';
// Execute the actual complete 1243, 1244, 1245, 1247 and 2631 registrations from
// the caller's original/derived full bundle. Network/native/platform edges alone are faked.
const fs=require('node:fs'),vm=require('node:vm'),crypto=require('node:crypto'),assert=require('node:assert/strict');
const manifest=JSON.parse(fs.readFileSync(process.argv[2],'utf8'));
let checks=0,scenarios=0;const records=[], receiverMarkers=[], unhandled=[];
process.on("unhandledRejection",error=>unhandled.push(error));
const fileCache=new Map();function sourceFor(p){if(!fileCache.has(p))fileCache.set(p,fs.readFileSync(p,"utf8"));return fileCache.get(p);}
const originalSource=sourceFor(manifest.original);
function check(value,why){checks++;assert.ok(value,why);}
function equal(a,b,why){checks++;assert.deepStrictEqual(a,b,why);}
const serial=x=>x===undefined?undefined:JSON.parse(JSON.stringify(x));
function wordArray(buffer){const b=Buffer.from(buffer),words=[];for(let i=0;i<b.length;i++)words[i>>>2]=(words[i>>>2]||0)|(b[i]<<(24-(i%4)*8));return {words,sigBytes:b.length,buffer:b,toString(){return b.toString('hex');}};}
const crypt={enc:{Base64:{parse:s=>wordArray(Buffer.from(s,'base64')),stringify:a=>a.buffer.toString('base64')}},lib:{WordArray:{create:(w,n)=>{const b=Buffer.alloc(n);for(let i=0;i<n;i++)b[i]=(w[i>>>2]>>>(24-(i%4)*8))&255;return wordArray(b);}}},SHA256:a=>wordArray(crypto.createHash('sha256').update(a.buffer).digest()),SHA1:s=>wordArray(crypto.createHash('sha1').update(s).digest()),MD5:s=>wordArray(crypto.createHash('md5').update(s).digest())};
function boot(path,policy){
 const source=sourceFor(path),original=originalSource,boundary=original.slice(0,100),start=source.indexOf(boundary);
 check(start>=0,'actual original bootstrap boundary exists');
 const definitions=new Map(),cache=new Map(),state={logs:[],biz:[],paths:[],requests:[],responses:[],args:[],argRefs:[],nativeGets:[],mode:{}};
 let handlers={request:[],response:[]};
 const ctx=vm.createContext({Buffer,Promise,console:{log(){}},setTimeout:f=>f(),nativeLoggingHook(){if(state.mode.loggingThrows)throw state.mode.error;}});
 ctx.__d=(factory,id,deps)=>definitions.set(id,{factory,deps});
 vm.runInContext(source.slice(0,start),ctx,{timeout:2000});
 for(const line of source.split('\n'))if(line.startsWith('__d(function(')&&/\},(?:1243|1244|1245|1247|2631),\[/.test(line))vm.runInContext(line,ctx,{timeout:2000});
 equal([...definitions.keys()].sort((a,b)=>a-b),[1243,1244,1245,1247,2631],'all five complete real registrations selected');
 const device={model:()=> policy.source,did:'ORIGINAL_DID',name:()=> 'Band-Original',firmwareVersion:()=> '1.2.3'};
 const deviceStore={get deviceModel(){if(state.mode.bindThrows)throw state.mode.error;return device;},getCurrentDeviceModel:async()=>device};
 const credentials={cUserId:'uid',serviceToken:'token',ssecurity:Buffer.alloc(32,17).toString('base64')};
 function reset(mode={}){state.mode=mode;state.requests=[];state.responses=[];state.args=[];state.argRefs=[];state.logs=[];state.biz=[];state.paths=[];state.nativeGets=[];}
 const ajax=config=>{
   let promise=Promise.resolve(config);for(const pair of handlers.request)promise=promise.then(pair[0],pair[1]);
   promise=promise.then(async selected=>{
   check(selected===config,'actual request interceptor preserves config reference');state.requests.push(selected);state.headerRef=selected.headers;
   if(state.mode.transportThrows){const e=state.mode.error;e.config=selected;e.response={status:503};throw e;}
   const body=state.mode.response===undefined?{code:0,result:{license:'LICENSE_RESPONSE',sign:'SIGN_RESPONSE',trialDuration:60,did:'DID_RESPONSE',downloadInfo:{configFile:'https://offline.invalid/dial.zip'}}}:state.mode.response;
   const plain=state.mode.malformed?'not valid JSON':JSON.stringify(body);
   const cipher=rawEncrypt({data:plain},'/offline-response','get',selected._nonce,selected._ssecurity).data;
   return {config:selected,data:cipher,status:200};
   });
   for(const pair of handlers.response)promise=promise.then(async response=>{const selected=await pair[0](response);check(selected===response,'actual response handler preserves response object identity');return selected;},pair[1]);
   return promise.then(response=>{check(response.config.headers===state.headerRef,'diagnostic and response stages preserve selected headers reference');state.responses.push(response);return response;});
 };
 ajax.interceptors={request:{use:(...p)=>handlers.request.push(p)},response:{use:(...p)=>handlers.response.push(p)}};
 const fake={
  3:o=>o&&o.__esModule?o:{default:o},
  54:(o,k,v)=>{Object.defineProperty(o,k,{value:v,writable:true,enumerable:true,configurable:true});return o;},
  4:(self,ctor)=>{if(!(self instanceof ctor))throw new TypeError('class check');},
  5:(ctor,proto=[],stat=[])=>{for(const p of proto)Object.defineProperty(ctor.prototype,p.key,{...p,enumerable:false,writable:true,configurable:true});for(const p of stat)Object.defineProperty(ctor,p.key,{...p,enumerable:false,writable:true,configurable:true});return ctor;},
  1082:{Buffer},1018:crypt,1072:deviceStore,
  1193:{create:()=>ajax,isCancel:()=>false},
  586:{stringify:o=>Object.keys(o).map(k=>encodeURIComponent(k)+'='+encodeURIComponent(o[k])).join('&'),parse:s=>Object.fromEntries(new URLSearchParams(s))},
  1092:{LoginUser:{getUserInfo:async()=>({})}},558:{RRLog:{info(){},error(){},warn(){}}},
  1246:{uploadErrorToSomePlatform(){},updateToken:async()=>{}},
  1248:{HostType:{hlth:'Health',watch:'Watch'},getBaseUrl:async type=>'offline:'+type},
  1249:{UserServerInfo:{getInstance:()=>({serviceInfo:async()=>{if(state.mode.serviceThrows)throw state.mode.error;return credentials;}})},getServerTimeDiff:()=>0,getCurrentLanguageCode:()=> 'zh_CN',setServerTimeDiffWithResponse(){},getServerTime:()=>0},
  1250:{Nonce:class{constructor(){this.base64Nonce=Buffer.alloc(12,7).toString('base64');}}},
  1118:{addBreadCrumb(){}},567:{getSystemName:()=> 'Android',getSystemVersion:()=> '16',getVersion:()=> '3.62.0',getBrand:()=> 'Original',getModel:()=> 'Original'},
  25:{get:name=>{state.nativeGets.push(name);check(name==='RNFSManager','real native registry module 25 requests exact RNFSManager');return {exists:p=>{if(state.mode.sinkThrows)throw state.mode.error;const prefix=p.startsWith('/__mi_fitness_common79__/')?'/__mi_fitness_common79__/':p.startsWith('/__mi_fitness_biz69__/')?'/__mi_fitness_biz69__/':null;check(prefix!==null,'fake RNFS identifies new COMMON79 JSON and old BIZ69 only');const record=JSON.parse(p.slice(prefix.length));check(!p.includes('ORIGINAL_')&&!p.includes('SECRET_')&&!p.includes('source.model')&&!p.includes('target.model')&&!p.includes('https://'),'diagnostic records reject secret raw model/did/license/sign/url');state.paths.push(p);(prefix.includes('common79')?state.logs:state.biz).push(record);return state.mode.sinkReject?Promise.reject(state.mode.error):Promise.resolve(false);}}}}
 };
 function load(id){if(Object.prototype.hasOwnProperty.call(fake,id))return fake[id];if(cache.has(id))return cache.get(id).exports;const d=definitions.get(id);if(!d)throw Error('unfaked dependency '+id);const m={exports:{}};cache.set(id,m);d.factory(ctx,load,undefined,undefined,m,m.exports,d.deps);return m.exports;}
 const encrypt=load(1247),rawEncrypt=encrypt.encryptParameters;
 encrypt.encryptParameters=function(...args){check(args.length===5,'actual encryptParameters receives all five arguments');state.argRefs.push(args);state.args.push(serial(args));return rawEncrypt(...args);};
 const api=load(1243).default;
 equal(handlers.request.length,1,'actual request interceptor registered once');equal(handlers.response.length,3,'all three real response interceptors registered');
 async function run(spec={}){
   const {route='/ops/v1/paidwatchface/download',method='post',host='Watch',model=policy.source,trial=true,slot,mode={},options={},both=false,nullData=false,opaqueTrial=false,opaqueModel=false,omitModel=false,omitTrial=false}=spec;
   reset(mode);let getterCalls=0;
   let payload={model,did:'ORIGINAL_DID',isTrial:trial,license:'ORIGINAL_LICENSE',sign:'ORIGINAL_SIGN',paid:true,id:'9007199254740993',nested:{model:'source.model',value:7}};
   Object.setPrototypeOf(payload,vm.runInContext('Object.prototype',ctx));
   if(omitModel)delete payload.model;if(omitTrial)delete payload.isTrial;
   if(opaqueTrial)Object.defineProperty(payload,'isTrial',{enumerable:false,get(){getterCalls++;throw new Error('SECRET_TRIAL_GETTER');}});
   if(opaqueModel)Object.defineProperty(payload,'model',{enumerable:false,get(){getterCalls++;return model;}});
   if(spec.accessorOther)Object.defineProperty(payload,'opaque',{enumerable:true,get(){getterCalls++;return 7;}});
   if(spec.inheritedTrial){delete payload.isTrial;Object.setPrototypeOf(payload,Object.assign(Object.create(null),{isTrial:true}));}
   if(spec.hiddenTrial)Object.defineProperty(payload,'isTrial',{enumerable:false,value:true});
   if(spec.arrayPayload)payload=Object.assign(vm.runInContext('[]',ctx),payload);
   if(spec.throwingField)Object.defineProperty(payload,spec.throwingField,{enumerable:true,get(){getterCalls++;throw spec.error;}});
   const snapshot=Object.getOwnPropertyDescriptors(payload),config={url:route,options:{hostType:host,precisionSafeFields:{request:['id']},...options}};
   if(method!==null)config.method=method;
   config[slot||(String(method).toLowerCase()==='post'?'data':'params')]=payload;
   if(both){config.data=payload;config.params={model:'other.model',isTrial:false,did:'ORIGINAL_PARAM_DID'};}
   if(nullData){config.data=null;config.params=payload;}
   if(spec.undefinedData){config.data=undefined;config.params=payload;}
   let response,error=null;try{response=await ajax(config);}catch(e){error=e;}
   equal(Object.getOwnPropertyDescriptors(payload),snapshot,'actual interceptor does not mutate original payload descriptors/references');
   for(const log of [...state.logs,...state.biz])check(!JSON.stringify(log).includes('ORIGINAL_'),'both observer prefixes are metadata only');
   return {config,response,error,args:state.args,argRefs:state.argRefs,requests:state.requests,logs:state.logs,biz:state.biz,paths:state.paths,payload,getterCalls};
 }

 return {run,api,state,reset,rawEncrypt,credentials,ajax,ctx};
}

const path=require('node:path');
const paid='/ops/v1/paidwatchface/download';
function allowed(spec,policy){return policy.source!==policy.target
 &&(spec.route===undefined||spec.route===paid)&&(spec.host===undefined||spec.host==='Watch')
 &&['get','GET','post','POST'].includes(spec.method===undefined?'post':spec.method)
 &&!spec.omitTrial&&!spec.opaqueTrial&&!spec.opaqueModel&&!spec.omitModel
 &&(spec.model===undefined||spec.model===policy.source)&&typeof(spec.trial===undefined?true:spec.trial)==='boolean'
 &&!spec.accessorOther&&!spec.inheritedTrial&&!spec.hiddenTrial&&!spec.arrayPayload&&!spec.throwingField;}
async function pair(spec,policy,output=policy.id){
 const old=boot(path.join(manifest.baseline,output+'.js'),policy),next=boot(path.join(manifest.candidate,output+'.js'),policy);
 const a=await old.run(spec),b=await next.run(spec);scenarios++;
 const selected=allowed(spec,policy)&&!spec.mode?.serviceThrows;
 const expected=serial(a.args);
 if(selected&&expected.length){
  const from='"model":'+JSON.stringify(policy.source),to='"model":'+JSON.stringify(policy.target);
  check(expected[0][0].data.includes(from),'baseline original request contains source model');
  expected[0][0].data=expected[0][0].data.replace(from,to);
 }
 equal(b.args,expected,'all five original encryptParameters arguments differ only in expected top-level model');
 equal(serial(b.config.headers),serial(a.config.headers),'real bind-device/auth headers unchanged');
 equal(b.config._nonce,a.config._nonce,'original nonce unchanged');equal(b.config._ssecurity,a.config._ssecurity,'original security credential unchanged');
 equal(b.getterCalls,a.getterCalls,'no extra original getter invocation');
 equal(b.biz,a.biz,'legacy business diagnostics unchanged');
 if(expected.length){
  const expectedCipher=serial(next.rawEncrypt(...expected[0]));
  if(b.config.data)equal(b.config.data,Object.keys(expectedCipher).map(k=>encodeURIComponent(k)+'='+encodeURIComponent(expectedCipher[k])).join('&'),'transport DATA equals genuine original encryption of expected input');
  else if(b.config.params)equal(serial(b.config.params),expectedCipher,'transport PARAMS equals genuine original encryption of expected input');
  const before=JSON.parse(a.args[0][0].data),after=JSON.parse(b.args[0][0].data);
  for(const k of ['did','license','sign','paid','id','is_trial','isTrial','nested'])equal(after[k],before[k],'original '+k+' stays unchanged');
  if(before.model!==undefined&&!spec.opaqueModel)equal(after.model,selected?policy.target:before.model,'only eligible source model selects configured target');
 }
 if(a.error||b.error){check(a.error===b.error||a.error?.constructor.name===b.error?.constructor.name&&a.error?.message===b.error?.message,'original error type/message retained');if(spec.mode?.error&&(spec.mode.serviceThrows||spec.mode.transportThrows))check(a.error===spec.mode.error&&b.error===spec.mode.error,'exact original Error reference retained');}
 else {check(b.error===null,'original success retained');equal(serial(b.response.data),serial(a.response.data),'entire original decrypted response unchanged');}
 if(b.logs.length&&a.logs.length){const expectedLogs=serial(a.logs);if(selected)for(const l of expectedLogs)l.modelClass='TARGET';equal(b.logs,expectedLogs,'COMMON79 observes selected S while keeping all other metadata');}
 records.push({id:scenarios,policy:policy.id,route:spec.route||paid,method:spec.method===undefined?'post':spec.method,trial:spec.omitTrial?'ABSENT':spec.opaqueTrial?'OPAQUE':String(spec.trial===undefined?true:spec.trial),changed:selected,encryptCalls:b.args.length,getterCalls:b.getterCalls,passed:true});
 return {a,b,old,next};
}
async function main(){
 for(const policy of manifest.policies){
  for(const method of ['get','post','GET','POST'])for(const trial of [true,false])for(const extra of [{slot:'params'},{slot:'data'},{both:true},{nullData:true},{undefinedData:true}])await pair({method,trial,...extra},policy);
  for(const trial of [null,0,1,NaN,Infinity,-Infinity,'true','false',{},[],new Boolean(true),()=>true,Symbol('trial')])await pair({trial},policy);
  for(const throwingField of ['model','isTrial','opaque']){const error=new Error('SECRET_GETTER_SENTINEL');const r=await pair({throwingField,error},policy);check(r.a.error===error&&r.b.error===error,'exact original throwing getter Error reference retained');}
  for(const spec of [{omitTrial:true},{omitModel:true},{model:policy.target},{model:'unrelated.model'},{opaqueTrial:true},{opaqueModel:true},{opaqueTrial:true,opaqueModel:true},{accessorOther:true},{inheritedTrial:true},{hiddenTrial:true},{arrayPayload:true}])await pair(spec,policy);
  for(const spec of [{route:paid+'/'},{route:paid+'?q=1'},{route:paid+'Extra'},{route:'https://watch.invalid'+paid},{route:'/ops/v1/paidwatchface/Download'},{route:'/unknown'},{host:'Health'},{host:null},{method:'put'},{method:'delete'},{method:'Get'},{method:null}])await pair(spec,policy);
  for(const response of [{code:-8,result:false},{code:-8,result:null},{code:-8},{code:0,result:{did:'REAL_SERVER_DID',license:'REAL_SERVER_LIC',sign:'REAL_SERVER_SIGN',paid:false,isTrial:false,downloadInfo:{configFile:'https://offline.invalid/original.zip'}}}])await pair({mode:{response}},policy);
  for(const flag of ['serviceThrows','transportThrows','sinkThrows','sinkReject','loggingThrows','bindThrows'])await pair({mode:{[flag]:true,error:new Error('SECRET_SENTINEL_'+flag)}},policy);
  await pair({mode:{malformed:true}},policy);
  for(const route of ['/ops/v1/mall/watchface/detail','/ops/v1/mall/v4/watchface/detail','/ops/v1/mall/v4/watchface/extend/info'])for(const method of ['get','post']){
   // Existing catalog policy already made the same change in baseline 0.7.9.
   await pair({route,method,trial:true},policy);
  }
 }
 for(const name of ['disabled','unavailable']){
  const policy=manifest.policies[0];
  if(name==='unavailable')await pair({trial:true},policy,name);
  else {const old=boot(path.join(manifest.baseline,name+'.js'),policy),next=boot(path.join(manifest.candidate,name+'.js'),policy);const a=await old.run(),b=await next.run();equal(b.args,a.args,'disabled policy stays byte-identical through genuine encryption');equal(serial(b.response.data),serial(a.response.data),'disabled response unchanged');scenarios++;}
 }
 for(const policy of manifest.policies.slice(0,2))for(const method of ['get','post','put'])for(const root of [manifest.baseline,manifest.candidate]){
  const env=boot(path.join(root,policy.id+'.js'),policy);env.reset();const payload=vm.runInContext('({model:'+JSON.stringify(policy.source)+',isTrial:false,did:"REAL_ID",license:"REAL_LIC",sign:"REAL_SIGN"})',env.ctx);
  const returned=await env.api[method](paid,payload,{hostType:'Watch'});check(returned===env.state.responses[0].data,'actual exported API wrapper returns exact original response.data reference');equal(returned.result.license,'LICENSE_RESPONSE','wrapper license unmodified');equal(returned.result.sign,'SIGN_RESPONSE','wrapper sign unmodified');scenarios++;
 }
 await new Promise(resolve=>setImmediate(resolve));equal(unhandled,[],'no unhandled diagnostic rejection');
 const result={passed:true,scenarios,assertions:checks,actualModules:[1243,1244,1245,1247,2631],records,boundary:['common79 boot/crypto used','five complete actual Metro registrations','real case conversion/precision safe JSON/encrypt/decrypt/bind header','fake transport/device/time/credential/native sink/Babel/Node crypto primitives','no paid qualification or network/device success claim']};fs.writeFileSync(manifest.result,JSON.stringify(result,null,2));console.log(JSON.stringify({passed:true,scenarios,assertions:checks}));
}
main().catch(error=>{fs.writeFileSync(manifest.result,JSON.stringify({passed:false,scenarios,assertions:checks,error:error.stack,records},null,2));console.error(error.stack);process.exitCode=1;});
