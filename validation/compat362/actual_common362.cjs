'use strict';
// Execute the actual complete 1243, 1244, 1245, 1247 and 2631 registrations from
// the caller's original/derived full bundle. Network/native/platform edges alone are faked.
const fs=require('node:fs'),vm=require('node:vm'),crypto=require('node:crypto'),assert=require('node:assert/strict');
const manifest=JSON.parse(fs.readFileSync(process.argv[2],'utf8'));
let checks=0,scenarios=0;const records=[];
function check(value,why){checks++;assert.ok(value,why);}
function equal(a,b,why){checks++;assert.deepStrictEqual(a,b,why);}
const serial=x=>JSON.parse(JSON.stringify(x));
function wordArray(buffer){const b=Buffer.from(buffer),words=[];for(let i=0;i<b.length;i++)words[i>>>2]=(words[i>>>2]||0)|(b[i]<<(24-(i%4)*8));return {words,sigBytes:b.length,buffer:b,toString(){return b.toString('hex');}};}
const crypt={enc:{Base64:{parse:s=>wordArray(Buffer.from(s,'base64')),stringify:a=>a.buffer.toString('base64')}},lib:{WordArray:{create:(w,n)=>{const b=Buffer.alloc(n);for(let i=0;i<n;i++)b[i]=(w[i>>>2]>>>(24-(i%4)*8))&255;return wordArray(b);}}},SHA256:a=>wordArray(crypto.createHash('sha256').update(a.buffer).digest()),SHA1:s=>wordArray(crypto.createHash('sha1').update(s).digest()),MD5:s=>wordArray(crypto.createHash('md5').update(s).digest())};
function boot(path){
 const source=fs.readFileSync(path,'utf8'),original=fs.readFileSync(manifest.original,'utf8'),boundary=original.slice(0,100),start=source.indexOf(boundary);
 check(start>=0,'actual original bootstrap boundary exists');
 const definitions=new Map(),cache=new Map(),state={logs:[],requests:[],responses:[],args:[],mode:{}};
 let handlers={request:[],response:[]};
 const ctx=vm.createContext({Buffer,Promise,console:{log(){}},setTimeout:f=>f(),nativeLoggingHook(){if(state.mode.loggingThrows)throw state.mode.error;}});
 ctx.__d=(factory,id,deps)=>definitions.set(id,{factory,deps});
 vm.runInContext(source.slice(0,start),ctx,{timeout:2000});
 for(const line of source.split('\n'))if(line.startsWith('__d(function(')&&/\},(?:1243|1244|1245|1247|2631),\[/.test(line))vm.runInContext(line,ctx,{timeout:2000});
 equal([...definitions.keys()].sort((a,b)=>a-b),[1243,1244,1245,1247,2631],'all five complete real registrations selected');
 const device={model:()=> 'source.model',did:'ORIGINAL_DID',name:()=> 'Band-Original',firmwareVersion:()=> '1.2.3'};
 const deviceStore={get deviceModel(){if(state.mode.bindThrows)throw state.mode.error;return device;},getCurrentDeviceModel:async()=>device};
 const credentials={cUserId:'uid',serviceToken:'token',ssecurity:Buffer.alloc(32,17).toString('base64')};
 function reset(mode={}){state.mode=mode;state.requests=[];state.responses=[];state.args=[];state.logs=[];}
 const ajax=config=>{
   let promise=Promise.resolve(config);for(const pair of handlers.request)promise=promise.then(pair[0],pair[1]);
   promise=promise.then(async selected=>{
   state.requests.push(selected);
   if(state.mode.transportThrows){const e=state.mode.error;e.config=selected;e.response={status:503};throw e;}
   const body=state.mode.response===undefined?{code:0,result:{license:'LICENSE_RESPONSE',sign:'SIGN_RESPONSE',trialDuration:60,did:'DID_RESPONSE',downloadInfo:{configFile:'https://offline.invalid/dial.zip'}}}:state.mode.response;
   const plain=state.mode.malformed?'not valid JSON':JSON.stringify(body);
   const cipher=rawEncrypt({data:plain},'/offline-response','get',selected._nonce,selected._ssecurity).data;
   return {config:selected,data:cipher,status:200};
   });
   for(const pair of handlers.response)promise=promise.then(async response=>{const selected=await pair[0](response);check(selected===response,'actual response handler preserves response object identity');return selected;},pair[1]);
   return promise.then(response=>{state.responses.push(response);return response;});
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
  25:{get:()=>({exists:p=>{if(state.mode.sinkThrows)throw state.mode.error;state.logs.push(JSON.parse(p.slice('/__mi_fitness_biz69__/'.length)));return Promise.resolve(false);}})}
 };
 function load(id){if(Object.prototype.hasOwnProperty.call(fake,id))return fake[id];if(cache.has(id))return cache.get(id).exports;const d=definitions.get(id);if(!d)throw Error('unfaked dependency '+id);const m={exports:{}};cache.set(id,m);d.factory(ctx,load,undefined,undefined,m,m.exports,d.deps);return m.exports;}
 const encrypt=load(1247),rawEncrypt=encrypt.encryptParameters;
 encrypt.encryptParameters=function(...args){state.args.push(serial(args));return rawEncrypt(...args);};
 const api=load(1243).default;
 equal(handlers.request.length,1,'actual request interceptor registered once');equal(handlers.response.length,3,'all three real response interceptors registered');
 async function run({route='/ops/v1/mall/watchface/index',method='get',host='Watch',model='source.model',slot,mode={},options={}}={}){
   reset(mode);const payload={model,did:'ORIGINAL_DID',isTrial:1,license:'ORIGINAL_LICENSE',sign:'ORIGINAL_SIGN',paid:true,id:'9007199254740993',nested:{model:'source.model',value:7}};
   if(model==='ABSENT')delete payload.model;
   const untouched=JSON.stringify(payload),config={url:route,method,options:{hostType:host,precisionSafeFields:{request:['id']},...options}};
   config[slot||(method.toLowerCase()==='post'?'data':'params')]=payload;
   let response,error=null;try{response=await ajax(config);}catch(e){error=e;}
   equal(JSON.stringify(payload),untouched,'actual interceptor never mutates original payload object');
   for(const log of state.logs)check(!JSON.stringify(log).includes('ORIGINAL_'),'actual observer records metadata only');
   return {config,response,error,args:state.args,requests:state.requests,logs:state.logs,payload};
 }
 return {run,api,state,reset,rawEncrypt,credentials,ajax};
}
const routes=['/ops/v1/mall/watchface/detail','/ops/v1/mall/v4/watchface/detail','/ops/v1/mall/v4/watchface/extend/info','/ops/v1/mall/watchface/index','/ops/v1/mall/watchface/operation','/ops/v1/mall/watchface/tab','/ops/v1/mall/watchface/multi-tab','/ops/v1/mall/v4/watchface/index','/ops/v1/mall/v4/watchface/operation','/ops/v1/mall/v4/watchface/tab','/ops/v1/mall/v4/watchface/tab_navigate_v2','/ops/v1/mall/v4/category/watchface/tab','/ops/v1/mall/v4/watchface/leader_board','/ops/v1/mall/v4/watchface/leader_board/config','/ops/v1/mall/v4/creator/watchface/list','/ops/v1/mall/v4/watchface/topic_list','/ops/v1/mall/v4/watchface/hotwords','/ops/v1/mall/v4/watchface/placeholder','/ops/v1/paidwatchface/list','/ops/v1/paidwatchface/v4/list','/ops/v1/paidwatchface/operation/list','/ops/v1/paidwatchface/tab/all'];
const negative=['/ops/v1/paidwatchface/download','/ops/v1/mall/watchface/download','/ops/v1/paidwatchface/list?extra=1','/ops/v1/mall/watchface/index/','/unreviewed'];
async function main(){
 const original=boot(manifest.original),cross=boot(manifest.cross),same=boot(manifest.same);
 async function scenario(input,changed){
  const a=await original.run(input),b=await cross.run(input),s=await same.run(input);scenarios++;
  check(a.error===null&&b.error===null&&s.error===null,'all actual interceptors complete');
  equal(s.args,a.args,'same-model real encryption inputs byte-for-byte equivalent');
  const expected=serial(a.args);check(expected.length===1,'one actual request encryption call');
  if(changed)expected[0][0].data=expected[0][0].data.replace('"model":"source.model"','"model":"target.model"');
  equal(b.args,expected,'only admitted top-level model changes before actual encryptParameters');
  equal(serial(b.response.data),serial(a.response.data),'actual response data, paid/license/trial/sign/return fields preserved');
  equal(serial(s.response.data),serial(a.response.data),'same-model response data preserved');
  equal(serial(b.config.headers),serial(a.config.headers),'original device binding, credentials and user headers preserved');
  const expectedBind='source.model-Band%2DOriginal-1.2.3-'+crypto.createHash('md5').update('ORIGINAL_DID').digest('hex');
  equal(b.config.headers['Bind-Device-Info'],expectedBind,'real new dependency 2631 uses original model/did');
  const expectedEncrypted=cross.rawEncrypt(...expected[0]);
  if(b.config.params)equal(serial(b.config.params),serial(expectedEncrypted),'actual RC4/signature/nonce output matches independently expected payload');
  else equal(b.config.data,Object.keys(expectedEncrypted).map(k=>encodeURIComponent(k)+'='+encodeURIComponent(expectedEncrypted[k])).join('&'),'actual form body ciphertext/signature preserved for expected payload');
 }
 for(const route of [...routes,...negative])for(const method of ['get','post'])for(const model of ['source.model','target.model','other.model','ABSENT']){
  const changed=routes.includes(route)&&model==='source.model'&&(!(routes.slice(0,3).includes(route))||method==='get');
  await scenario({route,method,model},changed);
 }
 for(const host of ['Health',null])for(const method of ['get','post'])await scenario({host,method},false);
 for(const method of ['GET','POST','put','delete'])await scenario({method},method==='GET'||method==='POST');
 for(const input of [{options:{enableCaseConversion:false}},{slot:'data'},{method:'post',slot:'params'}])await scenario(input,true);
 // Actual error and observer edges: each rejected promise preserves the original Error object.
 for(const flag of ['serviceThrows','transportThrows']){
  const error=new Error('sentinel-'+flag);for(const env of [original,cross,same]){const r=await env.run({mode:{[flag]:true,error},route:'/ops/v1/paidwatchface/download'});check(r.error===error,'original exception identity retained '+flag);}scenarios++;
 }
 for(const flag of ['loggingThrows','sinkThrows','bindThrows']){
  const error=new Error('sentinel-'+flag);for(const env of [original,cross,same]){const r=await env.run({mode:{[flag]:true,error},route:'/ops/v1/paidwatchface/download'});check(r.error===null,'optional edge failure preserves original success '+flag);if(flag==='bindThrows')check(!Object.prototype.hasOwnProperty.call(r.config.headers,'Bind-Device-Info'),'actual bind failure falls back without header');}scenarios++;
 }
 for(const response of [{code:401,message:'denied',result:{license:'L',sign:'S',isTrial:1,did:'D'}},{code:0,result:null}])await scenario({route:'/ops/v1/paidwatchface/download',mode:{response}},false);
 await scenario({route:'/ops/v1/paidwatchface/download',mode:{malformed:true}},false);
 // Execute real exported get/post/put wrappers, including their returned value and exception path.
 for(const env of [original,cross,same])for(const method of ['get','post','put']){
  env.reset();const r=await env.api[method]('/ops/v1/paidwatchface/download',{model:'source.model',did:'D',isTrial:1,license:'L',sign:'S'},{hostType:'Watch'});
  equal(r,env.state.responses[0].data,'actual exported wrapper returns the exact response.data object');check(r.result.license==='LICENSE_RESPONSE'&&r.result.sign==='SIGN_RESPONSE','wrapper retains original license/sign fields');scenarios++;
 }
 const result={passed:true,scenarios,assertions:checks,actualModules:[1243,1244,1245,1247,2631],fakeBoundaries:['Axios transport (no network)','Android/native registry and log edges','device/service credentials/time','Babel helper exports','Node crypto primitives backing CryptoJS interface'],original:manifest.original,cross:manifest.cross,same:manifest.same};
 fs.writeFileSync(manifest.result,JSON.stringify(result,null,2));console.log(JSON.stringify(result));
}
main().catch(e=>{console.error(e.stack);process.exitCode=1;});
