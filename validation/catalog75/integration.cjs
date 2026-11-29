'use strict';
// Extra integration: complete real COMMON factory/interceptor and exact real caller coroutine.
const fs=require('fs'),path=require('path'),vm=require('vm');
function span(s,start){if(start<0)throw Error('missing function');let depth=0,q='',comment='';for(let i=s.indexOf('{',start);i<s.length;i++){const ch=s[i],next=s[i+1];if(comment==='line'){if(ch==='\n')comment='';continue}if(comment==='block'){if(ch==='*'&&next==='/'){comment='';i++}continue}if(q){if(ch==='\\'){i++;continue}if(ch===q)q='';continue}if(ch==='"'||ch==="'"||ch.charCodeAt(0)===96){q=ch;continue}if(ch==='/'&&next==='/'){comment='line';i++;continue}if(ch==='/'&&next==='*'){comment='block';i++;continue}if(ch==='{')depth++;if(ch==='}'&&!--depth)return s.slice(start,i+1)}throw Error('unterminated function')}
module.exports=async function integrate(f,D){
 const {OUT,modules,environment,payload,METHODS,SOURCE,TARGET,ok,eq,ident,same}=D;
 const original=modules(fs.readFileSync(process.argv[3],'utf8')).get(1243),patched=modules(fs.readFileSync(path.join(OUT,'common-after.js'),'utf8')).get(1243);ok(original&&patched,'real complete COMMON1243 factories');
 let commonCalls=0,callerRuns=0;
 function install(e,mod){
  const captures={sent:[],strings:[],crypto:[],configs:[]};
  e.c.__send=async config=>{const r=await captures.request(config);captures.configs.push(r);return {data:e.response}};
  e.c.__captureRequest=fn=>captures.request=fn;
  e.c.__stringify=x=>{captures.strings.push(x);return JSON.stringify(x)};
  e.c.__crypto=(data,url,method,nonce,key)=>{captures.crypto.push({data,url,method,nonce,key});return e.run('({data:"ENCRYPTED",signature:"ORIGINAL-SIGN",_nonce:"NONCE"})')};
  e.run('var __axios=function(config){return __send(config)};__axios.interceptors={request:{use:function(fn){__captureRequest(fn)}},response:{use:function(){}}};');
  const values=[
   e.run('(function(x){return x&&x.__esModule?x:{default:x}})'),
   e.run('(function(o,k,v){Object.defineProperty(o,k,{value:v,writable:true,enumerable:true,configurable:true});return o})'),
   e.run('({create:function(){return __axios},isCancel:function(){return false}})'),
   e.run('({stringify:function(x){return JSON.stringify(x)}})'),e.run('({})'),
   e.run('({RRLog:{info:function(){},debug:function(){},error:function(){}}})'),
   e.run('({convertToSnakeCase:function(x){return x},convertToCamelCase:function(x){return x}})'),
   e.run('({normalizePrecisionSafeFields:function(){return []},stringifyRequestData:function(x){return __stringify(x)}})'),e.run('({updateToken:function(){}})'),
   e.run('({encryptParameters:function(){return __crypto.apply(null,arguments)},decryptResponse:function(x){return x}})'),
   e.run('({HostType:{watch:"Watch",hlth:"Hlth"},getBaseUrl:function(){return Promise.resolve("https://offline.invalid")}})'),
   e.run('({getServerTimeDiff:function(){return 0},getCurrentLanguageCode:function(){return "en"},UserServerInfo:{getInstance:function(){return {serviceInfo:function(){return Promise.resolve({ssecurity:"ORIGINAL-KEY",serviceToken:"ORIGINAL-TOKEN",cUserId:"ORIGINAL-USER"})}}}}})'),
   e.run('({Nonce:function(){this.base64Nonce="NONCE"}})'),e.run('({addBreadCrumb:function(){}})'),
   e.run('({getSystemName:function(){return "Android"},getSystemVersion:function(){return "1"},getVersion:function(){return "1"},getBrand:function(){return "REAL"},getModel:function(){return "REAL"}})')
  ];
  let factory;e.c.__d=fn=>factory=fn;new vm.Script(mod.text).runInContext(e.c);const table=new Map(mod.deps.map((id,i)=>[id,values[i]]));
  const exp=e.run('({})'),registry=e.run('({get:function(){return {exists:function(){return Promise.resolve(false)}}}})');factory(undefined,id=>table.has(id)?table.get(id):registry,undefined,undefined,e.run('({exports:{}})'),exp,mod.deps);
  ok(typeof captures.request==='function','entire actual COMMON factory registered request interceptor');
  for(const method of ['get','post']){const fn=exp.default[method];e.http[method]=function(url,p,options){captures.sent.push(p);return fn.call(exp.default,url,p,options)}}
  return captures;
 }
 for(const commonMod of [original,patched])for(const [method,index,kind]of METHODS){
  commonCalls++;const e=environment(f.patchedApi),capture=install(e,commonMod),p=payload(e);await e.exports[method](kind==='scalar'?SOURCE:p);
  eq(capture.sent.length,1,'one real DIAL→COMMON request '+method);eq(capture.sent[0].model,TARGET,'replacement precedes actual COMMON factory '+method);ident(capture.strings[0],capture.sent[0],'COMMON retains exact already-target DIAL clone at stringify/encryption boundary '+method);eq(capture.crypto.length,1,'one actual encryption call '+method);eq(JSON.parse(capture.crypto[0].data.data).model,TARGET,'actual encryptParameters receives target JSON '+method);eq(capture.crypto[0].key,'ORIGINAL-KEY','ssecurity never substituted');eq(capture.crypto[0].nonce,'NONCE','nonce unchanged');eq(p.model,SOURCE,'original DIAL input never mutated');eq(capture.configs[0].headers.Cookie,'serviceToken=ORIGINAL-TOKEN; cUserId=ORIGINAL-USER; locale=en','original authentication header path');
 }
 // Select a real caller in each vendor, extracting its complete async coroutine plus original local runtime.
 const candidates=[...f.bm.values()].filter(m=>m.text.includes('DialCategoryAggregation requestData')&&m.text.includes('w.requestCategoryWatchfaceTabV4'));eq(candidates.length,1,'unique actual category caller module');const caller=candidates[0],text=caller.text,pos=text.indexOf('w.requestCategoryWatchfaceTabV4');
 const callbacks=[...text.matchAll(/function\(\)\{/g)].filter(m=>m.index<pos).map(m=>span(text,m.index)).filter(s=>s.includes('w.requestCategoryWatchfaceTabV4')&&s.includes('().async(')&&s.length<5000);eq(callbacks.length,1,'complete real caller coroutine');const cb=callbacks[0],alias=re=>{const m=re.exec(cb);ok(m,'real caller alias '+re);return m[1]},runtimeName=alias(/return (\w+)\(\)\.async/),runtime=span(text,text.indexOf('function '+runtimeName+'(){'));
 for(const behavior of ['success','throw','reject','loading','offline']){
  callerRuns++;const e=environment(f.patchedApi),capture=install(e,patched);const calls={loading:[],list:null,complete:[],errors:[],toast:[]};e.response.result.topTabList=e.run('[{tabName:"Tab",tabId:"TAB"}]');
  e.c.__load=x=>calls.loading.push(x);e.c.__list=x=>calls.list=x;e.c.__done=x=>calls.complete.push(x);e.c.__log=(...x)=>calls.errors.push(x);e.c.__toast=x=>calls.toast.push(x);e.c.w=e.exports;
  e.run(runtime);const set=(name,expr)=>e.c[name]=e.run('('+expr+')');set(alias(/case 0:if\(!([\w$]+)\)/),String(behavior==='loading'));set(alias(/case 2:if\(([\w$]+)\)/),'false');set(alias(/if\(([\w$]+)\)\{p.next=6/),String(behavior!=='offline'));set(alias(/null==([\w$]+)\?void 0:\1\.model/),'{model:"source.model"}');set(alias(/awrap\(([\w$]+)\.default\.supportImageSegment/),'{default:{supportImageSegment:function(){return Promise.resolve(true)}}}');set(alias(/return ([\w$]+)\.show/),'{show:function(x){__toast(x)}}');set(alias(/title:([\w$]+)\.default\.trans/),'{default:{trans:function(x){return x}}}');set(alias(/([\w$]+)\(!0\),p.prev=11/),'function(x){__load(x)}');set(alias(/\),([\w$]+)\(null!==\(c=f\)/),'function(x){__list(x)}');set(alias(/\[\]\),([\w$]+)\(!0\)/),'function(x){__done(x)}');set(alias(/([\w$]+)\.RRLog\.debug/),'{RRLog:{debug:function(){},info:function(){__log.apply(null,arguments)}}}');
  if(behavior==='throw'||behavior==='reject'){e.c.__callerError=e.error;e.run('w.requestCategoryWatchfaceTabV4=function(){'+(behavior==='throw'?'throw __callerError':'return Promise.reject(__callerError)')+'}');}
  const fn=e.run('('+callbacks[0]+')');await fn();
  if(behavior==='success'){eq(capture.sent.length,1,'real caller executes real export plus full COMMON');eq(capture.sent[0].model,TARGET,'caller source becomes target before encryption');same(calls.list,[{title:'Tab',key:'TAB'}],'original caller response mapping retained');same(calls.complete,[true],'original completion callback');same(calls.loading,[true,false],'caller finally clears loading');}
  else if(behavior==='throw'||behavior==='reject'){ident(calls.errors[0][1],e.error,'real caller catches original error identity');same(calls.loading,[true,false],'throw/reject original caller finally semantics');eq(capture.sent.length,0,'failed caller never reaches transport');}
  else{eq(capture.sent.length,0,'loading/offline original caller returns without request');eq(calls.loading.length,0,'early return has no loading mutation');eq(calls.toast.length,behavior==='offline'?1:0,'offline original toast behavior');}
 }
 return {commonFactoryId:1243,commonFactoryCalls:commonCalls,realCallerModule:caller.id,realCallerRuns:callerRuns};
};
