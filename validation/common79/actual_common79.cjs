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
function boot(path){
 const source=sourceFor(path),original=originalSource,boundary=original.slice(0,100),start=source.indexOf(boundary);
 check(start>=0,'actual original bootstrap boundary exists');
 const definitions=new Map(),cache=new Map(),state={logs:[],biz:[],paths:[],requests:[],responses:[],args:[],argRefs:[],nativeGets:[],mode:{}};
 let handlers={request:[],response:[]};
 const ctx=vm.createContext({Buffer,Promise,console:{log(){}},setTimeout:f=>f(),nativeLoggingHook(){if(state.mode.loggingThrows)throw state.mode.error;}});
 ctx.__d=(factory,id,deps)=>definitions.set(id,{factory,deps});
 vm.runInContext(source.slice(0,start),ctx,{timeout:2000});
 for(const line of source.split('\n'))if(line.startsWith('__d(function(')&&/\},(?:1243|1244|1245|1247|2631),\[/.test(line))vm.runInContext(line,ctx,{timeout:2000});
 equal([...definitions.keys()].sort((a,b)=>a-b),[1243,1244,1245,1247,2631],'all five complete real registrations selected');
 const device={model:()=> 'source.model',did:'ORIGINAL_DID',name:()=> 'Band-Original',firmwareVersion:()=> '1.2.3'};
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
   const {route='/ops/v1/paidwatchface/download',method='post',host='Watch',model='source.model',trial=true,slot,mode={},options={},both=false,nullData=false,opaqueTrial=false,opaqueModel=false,omitModel=false,omitTrial=false}=spec;
   reset(mode);let getterCalls=0;
   const payload={model,did:'ORIGINAL_DID',isTrial:trial,license:'ORIGINAL_LICENSE',sign:'ORIGINAL_SIGN',paid:true,id:'9007199254740993',nested:{model:'source.model',value:7}};
   if(omitModel)delete payload.model;if(omitTrial)delete payload.isTrial;
   if(opaqueTrial)Object.defineProperty(payload,'isTrial',{enumerable:false,get(){getterCalls++;throw new Error('SECRET_TRIAL_GETTER');}});
   if(opaqueModel)Object.defineProperty(payload,'model',{enumerable:false,get(){getterCalls++;return model;}});
   const snapshot=Object.getOwnPropertyDescriptors(payload),config={url:route,options:{hostType:host,precisionSafeFields:{request:['id']},...options}};
   if(method!==null)config.method=method;
   config[slot||(String(method).toLowerCase()==='post'?'data':'params')]=payload;
   if(both){config.data=payload;config.params={model:'other.model',isTrial:false,did:'ORIGINAL_PARAM_DID'};}
   if(nullData){config.data=null;config.params=payload;}
   let response,error=null;try{response=await ajax(config);}catch(e){error=e;}
   equal(Object.getOwnPropertyDescriptors(payload),snapshot,'actual interceptor does not mutate original payload descriptors/references');
   for(const log of [...state.logs,...state.biz])check(!JSON.stringify(log).includes('ORIGINAL_'),'both observer prefixes are metadata only');
   return {config,response,error,args:state.args,argRefs:state.argRefs,requests:state.requests,logs:state.logs,biz:state.biz,paths:state.paths,payload,getterCalls};
 }

 return {run,api,state,reset,rawEncrypt,credentials,ajax,ctx};
}

const path=require('node:path');
const catalogRoutes=['/ops/v1/mall/watchface/index','/ops/v1/mall/watchface/operation','/ops/v1/mall/watchface/tab','/ops/v1/mall/watchface/multi-tab','/ops/v1/mall/v4/watchface/index','/ops/v1/mall/v4/watchface/operation','/ops/v1/mall/v4/watchface/tab','/ops/v1/mall/v4/watchface/tab_navigate_v2','/ops/v1/mall/v4/category/watchface/tab','/ops/v1/mall/v4/watchface/leader_board','/ops/v1/mall/v4/watchface/leader_board/config','/ops/v1/mall/v4/creator/watchface/list','/ops/v1/mall/v4/watchface/topic_list','/ops/v1/mall/v4/watchface/hotwords','/ops/v1/mall/v4/watchface/placeholder','/ops/v1/paidwatchface/list','/ops/v1/paidwatchface/v4/list','/ops/v1/paidwatchface/operation/list','/ops/v1/paidwatchface/tab/all'];
const representative=[['/ops/v1/paidwatchface/download','PAID_DOWNLOAD'],['/ops/v1/mall/watchface/detail','DETAIL'],['/ops/v1/mall/v4/watchface/detail','DETAIL_V4'],['/ops/v1/mall/v4/watchface/extend/info','EXTEND_INFO'],[catalogRoutes[0],'CATALOG']];
const schema=['route','method','slot','localId','modelClass','trial','stage','code','hasResult','hasDownloadInfo'];
function metadata(log){equal(Object.keys(log),schema,'COMMON79 contains only ordered metadata whitelist');check(['REQUEST','RETURN','ERROR'].includes(log.stage),'exact stage classification');check(log.localId>=1&&log.localId<=32&&Number.isInteger(log.localId),'bounded local correlation id');check(log.code===null||Number.isInteger(log.code)&&log.code>=-2147483648&&log.code<=2147483647,'code null or exact int32');check(typeof log.hasResult==='boolean'&&typeof log.hasDownloadInfo==='boolean','flags boolean only');}
function expectedModel(spec,same){if(spec.omitModel)return 'ABSENT';return (spec.model||'source.model')==='source.model'?'SOURCE':spec.model==='target.model'?(same?'OTHER':'TARGET'):'OTHER';}
async function pair(spec={},policy='cross',expected={}){
 const old=boot(path.join(manifest.baseline,policy+'.js')),next=boot(path.join(manifest.candidate,policy+'.js'));
 const a=await old.run(spec),b=await next.run(spec);scenarios++;
 equal(b.args,a.args,'old-vs-new all five genuine encryptParameters values preserved');equal(b.args.length,a.args.length,'same number of encryption calls');
 equal(serial(b.config.headers),serial(a.config.headers),'old-vs-new genuine headers including bind/credentials preserved');
 equal(serial(b.config.data),serial(a.config.data),'old-vs-new complete transport DATA preserved');equal(serial(b.config.params),serial(a.config.params),'old-vs-new complete transport PARAMS preserved');
 equal(b.getterCalls,a.getterCalls,'diagnostics perform no additional original getter invocations');
 if(spec.mode&&spec.mode.serviceThrows||spec.mode&&spec.mode.transportThrows){check(a.error===spec.mode.error&&b.error===spec.mode.error,'same original Error object propagated in both production paths');}
 else {check(a.error===null&&b.error===null,'old and new preserve original success');equal(serial(b.response.data),serial(a.response.data),'old-vs-new full decrypted result bytes/fields preserved');}
 equal(b.biz,a.biz,'old BIZ69 metadata and stages unchanged');check(a.logs.length===0,'baseline contains no COMMON79 diagnostic');
 for(const l of b.logs)metadata(l);
 const negative=expected.none===true||spec.mode&&spec.mode.sinkThrows;
 if(negative)equal(b.logs,[],'unsupported route/host or sink failure emits no COMMON79');
 else if(spec.mode&&spec.mode.serviceThrows)equal(b.logs,[],'request preparation Error before insertion creates no local entry');
 else {
  equal(b.logs.map(l=>l.stage),spec.mode&&(spec.mode.transportThrows||spec.mode.malformed)?['REQUEST','ERROR']:['REQUEST','RETURN'],'actual request-to-return/error correlation');
  equal(b.logs[0].localId,b.logs[1].localId,'request and terminal diagnostics preserve exact localId');
  if(expected.route)equal(b.logs[0].route,expected.route,'exact route/store/detail/paid category');
  if(expected.model)equal(b.logs[0].modelClass,expected.model,'selected post-catalog payload model class');
  if(expected.trial)equal(b.logs[0].trial,expected.trial,'actual request trial classification');
  if(expected.slot)equal(b.logs[0].slot,expected.slot,'DATA/PARAMS priority classification before encryption');
  if(expected.code!==undefined)equal(b.logs[1].code,expected.code,'real decrypted response code');
  if(expected.hasResult!==undefined)equal(b.logs[1].hasResult,expected.hasResult,'result false is present, null/undefined absent');
  if(expected.hasDownloadInfo!==undefined)equal(b.logs[1].hasDownloadInfo,expected.hasDownloadInfo,'downloadInfo container presence is read-only');
 }
 if((spec.route||representative[0][0])===representative[0][0]&&a.args.length){
  const sent=JSON.parse(a.args[0][0].data);if(!spec.omitModel&&!spec.opaqueModel)equal(sent.model,spec.model||'source.model','paid DOWNLOAD source/target/other model untouched by both production pipes');
  for(const key of ['did','license','sign'])equal(sent[key],a.payload[key],'paid '+key+' remains original before encryption');
  if(!spec.omitTrial&&!spec.opaqueTrial)equal(sent.is_trial,a.payload.isTrial,'paid isTrial retains baseline snake-case representation before encryption');
 }
 const saved={id:scenarios,policy,route:expected.route||'NEGATIVE_OR_ERROR',method:spec.method||'post',model:expected.model||'UNASSERTED',trial:expected.trial||'UNASSERTED',stages:b.logs.map(l=>l.stage),localIds:b.logs.map(l=>l.localId),encryptionCalls:b.args.length,getterCalls:b.getterCalls,passed:true};records.push(saved);
 if(receiverMarkers.length===0&&b.paths.some(p=>p.startsWith('/__mi_fitness_common79__/'))&&b.paths.some(p=>p.startsWith('/__mi_fitness_biz69__/')))receiverMarkers.push(...b.paths);
 return {old,next,a,b};
}
function loggerEnv({weak=true,sink='ok'}={}){
 const logs=[],calls=[];const error=new Error('SECRET_SINK_ERROR');
 const ctx=vm.createContext({WeakMap:weak?WeakMap:undefined,Promise});vm.runInContext(sourceFor(manifest.logger),ctx,{timeout:2000});
 const requireModule=id=>{check(id===25,'logger uses native registry id 25');return {get:name=>{check(name==='RNFSManager','logger identifies RNFSManager');return {exists:p=>{if(sink==='throw')throw error;check(p.startsWith('/__mi_fitness_common79__/'),'logger only emits COMMON79 prefix');check(!/SECRET_|source\.model|target\.model|https:\/\//.test(p),'opaque getters and secrets are never serialized');logs.push(JSON.parse(p.slice('/__mi_fitness_common79__/'.length)));return sink==='reject'?Promise.reject(error):Promise.resolve(false);}};}};};
 const observe=(stage,config,payload,response,errorConfig=false)=>{calls.push(config);ctx.__mi_fitness_common79__(requireModule,stage,config,payload,response,'source.model','target.model',errorConfig);};
 return {logs,observe,calls,ctx};
}
function directBoundary(){
 const routes=representative.map(x=>x[0]);let getterReads=0;
 for(const [route,category] of representative){const env=loggerEnv();const config={url:route,method:'post',options:{hostType:'Watch'},data:{}};const payload={};Object.defineProperty(payload,'model',{get(){getterReads++;throw Error('SECRET_MODEL_GETTER');}});Object.defineProperty(payload,'isTrial',{get(){getterReads++;throw Error('SECRET_TRIAL_GETTER');}});env.observe('REQUEST',config,payload);env.observe('RETURN',config,undefined,{data:{code:-8,result:false}});equal(env.logs.map(x=>x.modelClass),['OPAQUE','OPAQUE'],'opaque model classification survives exact local correlation');equal(env.logs.map(x=>x.trial),['OPAQUE','OPAQUE'],'opaque isTrial classification survives exact local correlation');equal(env.logs[0].route,category,'direct route whitelist');equal(env.logs[1].code,-8,'direct -8 code retained');equal(env.logs[1].hasResult,true,'result false classified present');}
 equal(getterReads,0,'COMMON79 own-descriptor classifier invokes no getter');
 for(const [payload,modelClass,trial] of [[{model:'source.model',isTrial:true},'SOURCE','TRUE'],[{model:'target.model',isTrial:false},'TARGET','FALSE'],[{model:'other.model',isTrial:1},'OTHER','OTHER'],[{},'ABSENT','ABSENT']]){const env=loggerEnv();const config={url:routes[0],method:'GET',options:{hostType:'Watch'},params:payload};env.observe('REQUEST',config,payload);equal([env.logs[0].modelClass,env.logs[0].trial,env.logs[0].slot,env.logs[0].method],[modelClass,trial,'PARAMS','GET'],'descriptor classes SOURCE/TARGET/OTHER/ABSENT and trial true/false/other/absent');}
 const interleaved=loggerEnv();const a={url:routes[0],method:'post',options:{hostType:'Watch'},data:{}},b={url:routes[1],method:'get',options:{hostType:'Watch'},params:{}};
 interleaved.observe('REQUEST',a,{});interleaved.observe('REQUEST',a,{});interleaved.observe('REQUEST',b,{});interleaved.observe('RETURN',b,undefined,{data:{code:0,result:{downloadInfo:{}}}});interleaved.observe('ERROR',{config:a},undefined,undefined,true);interleaved.observe('RETURN',a,undefined,{data:{}});
 equal(interleaved.logs.map(x=>[x.localId,x.stage]),[[1,'REQUEST'],[2,'REQUEST'],[2,'RETURN'],[1,'ERROR']],'WeakMap duplicate and out-of-order return/error consume only associated entry');
 const finite=loggerEnv();for(let i=0;i<100;i++){const config={url:routes[0],method:'post',options:{hostType:'Watch'},data:{}};finite.observe('REQUEST',config,{});finite.observe('RETURN',config,undefined,{data:{code:0,result:false}});}equal(finite.logs.length,64,'exact finite 32 ids / 64 metadata records');equal(Math.max(...finite.logs.map(x=>x.localId)),32,'WeakMap localId bound 32');
 const disabled=loggerEnv({weak:false});disabled.observe('REQUEST',a,{});equal(disabled.logs,[],'no WeakMap disables optional observer only');
 const throwing=loggerEnv({sink:'throw'});throwing.observe('REQUEST',a,{});throwing.observe('ERROR',a);equal(throwing.logs,[],'sync throwing sink cannot propagate or replace original outcomes');
 const reject=loggerEnv({sink:'reject'});reject.observe('REQUEST',a,{});reject.observe('RETURN',a,undefined,{data:{code:0,result:false}});equal(reject.logs.length,2,'rejected promise sink records are observed while rejection is handled');
 const slot=loggerEnv();let slotReads=0;const c={url:routes[0],method:'post',options:{hostType:'Watch'},params:{model:'target.model'}};Object.defineProperty(c,'data',{get(){slotReads++;throw Error('SECRET_DATA_GETTER');}});slot.observe('REQUEST',c,{});equal(slot.logs[0].slot,'OPAQUE','opaque DATA does not read PARAMS fallback');equal(slotReads,0,'opaque config.data getter never executed');
 const response=loggerEnv();let responseReads=0;const d={};Object.defineProperty(d,'data',{get(){responseReads++;throw Error('SECRET_RESPONSE_GETTER');}});response.observe('REQUEST',a,{});response.observe('RETURN',a,undefined,d);equal(responseReads,0,'response.data getter never executed');equal(response.logs[1].code,null,'opaque response gives null code without execution');
 return {passed:true,finiteRecords:64,maxLocalId:32,getterReads,covered:['model/trial own descriptors','interleaved REQUEST/RETURN/ERROR WeakMap','duplicate config request','bounded ids and total','missing WeakMap','throwing/rejected sink','opaque config DATA and response DATA']};
}
async function main(){
 for(const [route,category] of representative){
  for(const model of ['source.model','target.model','other.model',null])for(const trial of [true,false]){
   const method=category==='DETAIL'||category==='DETAIL_V4'||category==='EXTEND_INFO'?'get':'post';const spec={route,method,model:model||undefined,omitModel:model===null,trial};
   const modelClass=model===null?'ABSENT':category==='PAID_DOWNLOAD'?(model==='source.model'?'SOURCE':model==='target.model'?'TARGET':'OTHER'):(model==='source.model'||model==='target.model'?'TARGET':'OTHER');
   await pair(spec,'cross',{route:category,model:modelClass,trial:trial?'TRUE':'FALSE',slot:method==='post'?'DATA':'PARAMS'});
  }
 }
 for(const route of catalogRoutes.slice(1))await pair({route,method:'get',trial:false},'cross',{route:'CATALOG',model:'TARGET',trial:'FALSE',slot:'PARAMS'});
 for(const [route,category] of representative)await pair({route,method:'get',trial:true},'same',{route:category,model:'SOURCE',trial:'TRUE',slot:'PARAMS'});
 for(const [spec,expected] of [[{both:true},{slot:'DATA'}],[{method:'post',slot:'params'},{slot:'PARAMS'}],[{method:'get',slot:'data'},{slot:'DATA'}],[{nullData:true},{slot:'PARAMS'}],[{omitTrial:true},{trial:'ABSENT'}],[{trial:1},{trial:'OTHER'}]])await pair(spec,'cross',{route:'PAID_DOWNLOAD',...expected});
 for(const method of ['GET','POST','put','delete'])await pair({method},'cross',{route:'PAID_DOWNLOAD'});
 for(const [spec,expected] of [[{opaqueTrial:true},{model:'SOURCE',trial:'OPAQUE'}],[{opaqueModel:true},{model:'OPAQUE',trial:'TRUE'}],[{opaqueTrial:true,opaqueModel:true},{model:'OPAQUE',trial:'OPAQUE'}]]){const r=await pair(spec,'cross',{route:'PAID_DOWNLOAD',...expected});equal(r.b.getterCalls,r.a.getterCalls,'actual full COMMON preserves baseline business getter count without diagnostic reads');if(!spec.opaqueModel)equal(r.b.getterCalls,0,'opaque isTrial getter is never executed by original request or diagnostics');}
 for(const spec of [{route:'/ops/v1/paidwatchface/download?secret=1'},{route:'/ops/v1/paidwatchface/download/'},{route:'/unreviewed'},{host:'Health'},{host:null}])await pair(spec,'cross',{none:true});
 for(const response of [{code:-8,result:false},{code:-8,result:null},{code:-8},{code:0,result:{downloadInfo:{},license:'ORIGINAL_LICENSE_RESPONSE',sign:'ORIGINAL_SIGN_RESPONSE',isTrial:false,did:'ORIGINAL_DID_RESPONSE'}}])await pair({mode:{response}},'cross',{route:'PAID_DOWNLOAD',code:response.code,hasResult:response.result!==null&&response.result!==undefined,hasDownloadInfo:!!(response.result&&response.result.downloadInfo)});
 for(const flag of ['serviceThrows','transportThrows','sinkThrows','sinkReject','loggingThrows','bindThrows']){const error=new Error('SECRET_SENTINEL_'+flag);await pair({mode:{[flag]:true,error}},'cross',{route:'PAID_DOWNLOAD'});}
 await pair({mode:{malformed:true}},'cross',{route:'PAID_DOWNLOAD'});
 for(const policy of ['cross','same'])for(const method of ['get','post','put']){
  for(const root of [manifest.baseline,manifest.candidate]){const env=boot(path.join(root,policy+'.js'));env.reset();const payload={model:'source.model',isTrial:false,did:'ORIGINAL_DID',license:'ORIGINAL_LICENSE',sign:'ORIGINAL_SIGN'};const returned=await env.api[method](representative[0][0],payload,{hostType:'Watch'});check(returned===env.state.responses[0].data,'actual exported wrapper returns exact response.data reference');check(returned.result.license==='LICENSE_RESPONSE'&&returned.result.sign==='SIGN_RESPONSE','wrapper retains original license/sign');}scenarios++;
 }
 const boundary=directBoundary();
 const strict=[];for(const root of [manifest.baseline,manifest.candidate])for(let i=0;i<2;i++){const probe=path.join(root,'strict-probe'+i+'.js');const result=vm.runInNewContext(sourceFor(probe),{}, {timeout:2000});equal(result,true,'Node strict directive semantics survive logger insertion and BOM/comments');strict.push({path:probe,result:true});}
 for(const policy of ['cross','same']){const env=boot(path.join(manifest.candidate,'disabled.js'));const r=await env.run();equal(r.logs,[],'disabled policy emits original full bundle with no diagnostic');scenarios++;}
 await new Promise(resolve=>setImmediate(resolve));equal(unhandled,[],'no unhandled rejected RNFS diagnostic promise');check(receiverMarkers.length>0,'actual pipe produces both COMMON79 and legacy BIZ69 markers for native receiver');fs.writeFileSync(manifest.markers,receiverMarkers.join('\n')+'\n');
 const result={passed:true,scenarios,assertions:checks,actualModules:[1243,1244,1245,1247,2631],boundary,strict,unhandledRejections:unhandled.length,receiverMarkers:receiverMarkers.length,records};fs.writeFileSync(manifest.result,JSON.stringify(result,null,2));console.log(JSON.stringify({passed:true,scenarios,assertions:checks,receiverMarkers:receiverMarkers.length}));
}
main().catch(error=>{fs.writeFileSync(manifest.result,JSON.stringify({passed:false,scenarios,assertions:checks,error:error.stack,records},null,2));console.error(error.stack);process.exitCode=1;});
