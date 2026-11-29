'use strict';
// Offline: consume Java-emitted production fixtures; never patch a fixture or contact Android.
const fs = require('fs'), path = require('path'), vm = require('vm'), assert = require('assert'), crypto = require('crypto');
const V = __dirname;
const F = process.argv[2] && !process.argv[2].startsWith('--') ? path.resolve(process.argv[2]) : path.join(V, 'request74');
const LOGGER = fs.readFileSync(path.join(F, 'request-logger.js'), 'utf8');
const MARKER = '\n/*__MI_FITNESS_REQUEST74_V1__*/\n', PREFIX = '/__mi_fitness_req74__/';
const SOURCE = 'source.model', TARGET = 'target.model';
const unhandled = []; let checks = 0, scenarios = 0;
process.on('unhandledRejection', error => unhandled.push(error));
const ok = (value, message) => { checks++; assert(value, message); };
const eq = (a, b, message) => { checks++; assert.deepStrictEqual(a, b, message); };
const serial = value => {
  if (value === null || typeof value !== 'object') return value;
  if (Array.isArray(value)) return Array.from(value, serial);
  if (Object.prototype.toString.call(value).endsWith('Error]')) return {errorName:value.name,errorMessage:value.message};
  return Object.fromEntries(Object.keys(value).map(key => [key, serial(value[key])]));
};
const same = (a, b, message) => eq(serial(a), serial(b), message);
const count = (text, needle) => text.split(needle).length - 1;
const load = name => fs.readFileSync(path.join(F, name), 'utf8');
const specs = [
  {name:'builtin', entry:'er', native:'tr', end:'nr', device:'Ae', state:['Et','Ft','yt','bt']},
  {name:'hot', entry:'or', native:'ir', end:'lr', device:'Oe', state:['Rt','xt','bt','Et']},
  {name:'builtin361', entry:'or', native:'ir', end:'lr', device:'Oe', state:['Rt','xt','bt','Et']}
];
const fields = ['id','stage','route','model','trial','kind','code','hasResult','hasDownloadInfo','hasConfigFile','hasConfigFileV2'];
function record(raw) {
  ok(raw.startsWith(PREFIX), 'independent fixed REQTRACE74 channel');
  const value = JSON.parse(raw.slice(PREFIX.length));
  eq(Object.keys(value), fields, 'metadata contains only fixed whitelisted fields');
  ok(Number.isInteger(value.id) && value.id >= 1 && value.id <= 32, 'bounded request id');
  ok(['REQUEST','RETURN'].includes(value.stage), 'bounded stage');
  ok(['MANAGER','DETAIL'].includes(value.route), 'bounded route');
  ok(['SOURCE','TARGET','OTHER','ABSENT','OPAQUE'].includes(value.model), 'bounded model category');
  ok(['TRUE','FALSE','OTHER','ABSENT','OPAQUE'].includes(value.trial), 'bounded trial category');
  ok(['undefined','null','object','array','string','number','boolean','function','symbol','bigint'].includes(value.kind), 'bounded return kind');
  ok(value.code === null || Number.isInteger(value.code) && value.code >= -2147483648 && value.code <= 2147483647, 'nullable int32 code');
  for (const key of fields.slice(7)) eq(typeof value[key], 'boolean', 'presence flag is boolean '+key);
  for (const secret of [SOURCE, TARGET, 'synthetic-', 'SECRET', 'https://', 'token', 'license', 'sign'])
    ok(!raw.includes(secret), 'request, URL, license and other original values excluded');
  return value;
}
function expressions(pairs) {
  ok(Array.isArray(pairs) && pairs.length === 4, 'exactly four Java-generated production pairs');
  for (const pair of pairs) ok(Array.isArray(pair) && pair.length === 2 && pair.every(v => typeof v === 'string' && v.length), 'actual nonempty replacement pair');
  const pre = index => {
    const [old, replacement] = pairs[index];
    ok(replacement.endsWith(','+old), 'REQUEST precedes original next/awrap expression');
    return replacement.slice(0, -old.length-1);
  };
  const prefix = 'if(0===(f=T.sent,', suffix = ',f).code)';
  ok(pairs[1][1].startsWith(prefix) && pairs[1][1].endsWith(suffix), 'manager RETURN follows sent assignment before original code read');
  ok(pairs[3][1].startsWith(pairs[3][0]) && pairs[3][1].endsWith(','), 'detail RETURN follows case12 sent assignment');
  return {
    managerRequest:pre(0), managerReturn:pairs[1][1].slice(prefix.length,-suffix.length),
    detailRequest:pre(2), detailReturn:pairs[3][1].slice(pairs[3][0].length,-1)
  };
}
function fixture(spec, policy) {
  scenarios++;
  const name = spec.name+'-'+policy, before = load(name+'-before.js'), traced = load(name+'-traced.js');
  const pairs = JSON.parse(load(name+'-pairs.json')), expr = expressions(pairs);
  new vm.Script(before, {filename:name+'-before.js'}); checks++;
  new vm.Script(traced, {filename:name+'-traced.js'}); checks++;
  ok(traced.startsWith(LOGGER), name+' exact actual logger prefix');
  ok(traced.endsWith(MARKER), name+' exact diagnostic marker suffix');
  let forward = before;
  for (const [old,replacement] of pairs) {
    eq(count(forward,old),1,name+' unique old anchor');
    eq(count(traced,replacement),1,name+' unique actual inserted replacement');
    forward = forward.replace(old,()=>replacement);
  }
  eq(traced,LOGGER+forward+MARKER,name+' entire output has exactly four pairs and fixed prefix/suffix');
  let inverse = traced.slice(LOGGER.length,-MARKER.length);
  for (const [old,replacement] of [...pairs].reverse()) {
    eq(count(inverse,replacement),1,name+' unique inverse anchor');
    inverse = inverse.replace(replacement,()=>old);
  }
  ok(Buffer.from(inverse).equals(Buffer.from(before)),name+' byte exact inverse to entire before file');
  const a = before.indexOf(spec.entry+'=(0,v.useMemoizedFn)(function(t,n){');
  const b = before.indexOf(spec.end+'=(0,v.useMemoizedFn)',a);
  const x = traced.indexOf(spec.entry+'=(0,v.useMemoizedFn)(function(t,n){');
  const y = traced.indexOf(spec.end+'=(0,v.useMemoizedFn)',x);
  ok(a>=0&&b>a&&x>=0&&y>x,name+' actual complete detail/native continuations');
  const detailBefore = before.slice(a,b), detailTraced = traced.slice(x,y);
  ok(detailBefore.includes(spec.native+'=(0,v.useMemoizedFn)(function(t,n,o){'),name+' complete native continuation included');
  let detailInverse=detailTraced;
  for (const [old,replacement] of pairs.slice(2).reverse()) detailInverse=detailInverse.replace(replacement,()=>old);
  eq(detailInverse,detailBefore,name+' entire detail differs only by two actual probes');
  let oldLogger=''; const oldAt=before.indexOf('var __mi_fitness_biz69__ =');
  if(oldAt>=0&&oldAt<100) {
    const end=before.indexOf('})();',oldAt);
    ok(end>oldAt && end<20000,name+' complete actual prior business logger prefix');
    oldLogger=before.slice(oldAt,end+5);new vm.Script(oldLogger);checks++;
  }
  return {spec,policy,name,pairs,expr,detailBefore,detailTraced,oldLogger,
    beforeSha256:crypto.createHash('sha256').update(before).digest('hex'),
    tracedSha256:crypto.createHash('sha256').update(traced).digest('hex')};
}
function harness(f, mode='ok') {
  const records=[], timeline=[]; let diagnosticCatch=0, diagnostics=0;
  const c=vm.createContext({Promise,Object,Array,WeakMap,JSON,Math,Number,Symbol,BigInt});
  const req=id=>{
    eq(id,25,'actual Metro require argument25');
    if(mode==='require-throw')throw new Error('synthetic registry exception');
    return {get(name){
      eq(name,'RNFSManager','TurboModuleRegistry RNFSManager lookup');
      if(mode==='get-throw')throw new Error('synthetic get exception');
      if(mode==='missing')return null;
      return {exists(raw){
        diagnostics++;if(mode==='exists-throw')throw new Error('synthetic exists exception');
        const value=record(raw);records.push(value);timeline.push('trace:'+value.stage);
        const promise=mode==='reject-bridge'?Promise.reject(new Error('synthetic diagnostic rejection')):Promise.resolve(false);
        Object.defineProperty(promise,'catch',{value:function(fn){diagnosticCatch++;return Promise.prototype.catch.call(this,fn);}});
        return promise;
      }};
    }};
  };
  new vm.Script(LOGGER).runInContext(c);
  if(mode==='logger-missing')c.__mi_fitness_req74__=undefined;
  if(mode==='logger-throw')c.__mi_fitness_req74__=()=>{throw new Error('synthetic replaced logger');};
  const compile=(args,body)=>new vm.Script('(function('+args+'){'+body+'})').runInContext(c);
  const call={
    managerRequest:compile('r,h','return ('+f.expr.managerRequest+');'),
    managerReturn:compile('r,h,f','return ('+f.expr.managerReturn+');'),
    detailRequest:compile('r,f','return ('+f.expr.detailRequest+');'),
    detailReturn:compile('r,f,v','return ('+f.expr.detailReturn+');')
  };
  return {c,req,records,timeline,call,compile,counts:()=>({diagnosticCatch,diagnostics})};
}
function observed(f, payload, response, route='MANAGER', mode='ok') {
  const run=harness(f,mode), pre=route==='MANAGER'?'managerRequest':'detailRequest', post=route==='MANAGER'?'managerReturn':'detailReturn';
  run.call[pre](run.req,payload);run.call[post](run.req,payload,response);
  return run;
}
function classifications(f) {
  const expected=f.policy==='same'?'SOURCE':'TARGET';
  const cases=[
    ['source',()=>({model:SOURCE,isTrial:false}),'SOURCE','FALSE'],
    ['target',()=>({model:TARGET,isTrial:true}),f.policy==='same'?'OTHER':'TARGET','TRUE'],
    ['other',()=>({model:'SECRET-model',isTrial:'SECRET-trial'}),'OTHER','OTHER'],
    ['absent',()=>({}),'ABSENT','ABSENT'],
    ['inherited',()=>Object.create({model:SOURCE,isTrial:true}),'ABSENT','ABSENT'],
    ['undefined',()=>({model:undefined,isTrial:undefined}),'OTHER','OTHER'],
    ['null',()=>({model:null,isTrial:null}),'OTHER','OTHER']
  ];
  for(const [name,make,model,trial] of cases) {
    scenarios++;const payload=Object.freeze(make()),run=observed(f,payload,{code:0});
    eq(run.records.length,2,f.name+' '+name+' paired records');
    for(const rec of run.records)eq([rec.model,rec.trial],[model,trial],f.name+' '+name+' classification');
  }
  scenarios++;let getterCalls=0;
  const payload=Object.freeze(Object.defineProperties({}, {
    model:{get(){getterCalls++;throw Error('SECRET model getter');}},
    isTrial:{get(){getterCalls++;throw Error('SECRET trial getter');}}
  }));
  const getterResponse=Object.defineProperties({}, {
    code:{get(){getterCalls++;throw Error('SECRET code getter');}},
    result:{get(){getterCalls++;throw Error('SECRET result getter');}}
  });
  const access=observed(f,payload,getterResponse);
  eq(getterCalls,0,'all request/response accessor getters untouched by actual probes');
  eq(access.records.map(r=>[r.model,r.trial]),[['OPAQUE','OPAQUE'],['OPAQUE','OPAQUE']],'accessors classified OPAQUE');
  eq(access.records[1].code,null,'accessor code excluded');
  eq(access.records[1].hasResult,false,'accessor result excluded');
  scenarios++;const traps=[];
  const proxy=new Proxy({isTrial:false},{getOwnPropertyDescriptor(o,k){traps.push(k);if(k==='model')throw Error('SECRET descriptor');return Reflect.getOwnPropertyDescriptor(o,k);}});
  const trapped=observed(f,proxy,{code:0});
  eq(trapped.records.length,2,'throwing request descriptor still emits paired metadata');
  eq(trapped.records.map(r=>[r.model,r.trial]),[['OPAQUE','FALSE'],['OPAQUE','FALSE']],'one field descriptor throw does not suppress remaining field');
  eq(traps,['model','isTrial','model','isTrial'],'only own field descriptor traps touched');
  scenarios++;const revoked=Proxy.revocable({},{});revoked.revoke();
  const rev=observed(f,revoked.proxy,{code:0});
  eq(rev.records.length,2,'revoked request Proxy emits paired OPAQUE metadata');
  eq(rev.records.map(r=>[r.model,r.trial]),[['OPAQUE','OPAQUE'],['OPAQUE','OPAQUE']],'revoked request Proxy OPAQUE');
  scenarios++;const nested=Object.defineProperties({}, {configFile:{get(){getterCalls++;throw Error('SECRET URL');}},configFileV2:{get(){getterCalls++;throw Error('SECRET ZIP');}}});
  const nestedRun=observed(f,{model:f.policy==='same'?SOURCE:TARGET,isTrial:true},{code:0,result:{downloadInfo:nested}});
  eq(getterCalls,0,'nested download URL getters untouched');
  eq([nestedRun.records[0].model,nestedRun.records[1].model],[expected,expected],'REQUEST model observed after existing sync');
  eq([nestedRun.records[1].hasResult,nestedRun.records[1].hasDownloadInfo,nestedRun.records[1].hasConfigFile,nestedRun.records[1].hasConfigFileV2],[true,true,false,false],'nested accessor presence reflects own data descriptors only');
  scenarios++;const badResponse=new Proxy({}, {getOwnPropertyDescriptor(){throw Error('SECRET response descriptor');}});
  const responseRun=observed(f,{},badResponse);
  eq(responseRun.records.length,2,'throwing response descriptors do not suppress RETURN');
  eq([responseRun.records[1].code,responseRun.records[1].hasResult],[null,false],'throwing response descriptors excluded');
}
function responseMatrix(f) {
  for(const [code,expected] of [[-2147483648,-2147483648],[2147483647,2147483647],[-8,-8],[0,0],[-0,0],[-2147483649,null],[2147483648,null],[0.5,null],[NaN,null],[Infinity,null],[-Infinity,null],['0',null],[0n,null],[null,null],[undefined,null]]) {
    scenarios++;const run=observed(f,Object.freeze({model:SOURCE,isTrial:false}),{code});
    eq(run.records[1].code,expected,'RETURN only finite exact int32: '+String(code));
    eq(run.records[0].kind,'undefined','REQUEST has no response');
  }
  for(const [response,kind] of [[undefined,'undefined'],[null,'null'],[{},'object'],[[],'array'],['SECRET','string'],[7,'number'],[true,'boolean'],[()=>{},'function'],[Symbol('SECRET'),'symbol'],[3n,'bigint']]) {
    scenarios++;const run=observed(f,{},response,'DETAIL');
    eq(run.records[1].kind,kind,'RETURN exact type classification');
  }
  const matrix=[
    [{},[false,false,false,false]],
    [{result:null},[false,false,false,false]],
    [{result:0},[true,false,false,false]],
    [{result:{downloadInfo:null}},[true,false,false,false]],
    [{result:{downloadInfo:{configFile:'',configFileV2:17}}},[true,true,false,false]],
    [{result:{downloadInfo:{configFile:'SECRET-url',configFileV2:'SECRET-zip'}}},[true,true,true,true]],
    [Object.create({result:{downloadInfo:{configFile:'SECRET'}}}),[false,false,false,false]],
    [{result:Object.create({downloadInfo:{configFile:'SECRET'}})},[true,false,false,false]],
    [{result:{downloadInfo:Object.create({configFile:'SECRET',configFileV2:'SECRET'})}},[true,true,false,false]]
  ];
  for(const [response,expected] of matrix) {
    scenarios++;const run=observed(f,{},response);
    eq(fields.slice(7).map(k=>run.records[1][k]),expected,'presence uses only own data values');
  }
}
function actualBoundaries(f) {
  for(const route of ['MANAGER','DETAIL'])for(const mode of ['ok','missing','require-throw','get-throw','exists-throw','reject-bridge','logger-missing','logger-throw']) {
    scenarios++;
    const index=route==='MANAGER'?0:2,run=harness(f,mode),business=[];
    const payload=Object.freeze({did:'SECRET-device',model:f.policy==='same'?SOURCE:TARGET,id:'SECRET-id',isTrial:false,albumChildId:'SECRET-album',promotionId:'SECRET-promo'});
    let thenReads=0,catchReads=0;
    const rpcPromise=Promise.resolve({code:0});
    Object.defineProperty(rpcPromise,'then',{get(){thenReads++;return Promise.prototype.then;}});
    Object.defineProperty(rpcPromise,'catch',{get(){catchReads++;return Promise.prototype.catch;}});
    const api={requestDownload(value){eq(value,payload,'original RPC receives identical frozen request');business.push('rpc');return rpcPromise;}};
    const wrap=()=>({awrap(value){eq(value,rpcPromise,'awrap receives identical original RPC Promise');business.push('awrap');return {awaited:value};}});
    const vars=route==='MANAGER'?'r,G,u,h,T':'r,fe,ve,h,f,R';
    const invoke=pair=>run.compile(vars,'return '+pair);
    const state={};const args=route==='MANAGER'?[run.req,wrap,api,payload,state]:[run.req,wrap,wrap,api,payload,state];
    const before=invoke(f.pairs[index][0])(...args);eq(business,['rpc','awrap'],'before original RPC/wrap exactly once');business.length=0;
    const traced=invoke(f.pairs[index][1])(...args);eq(business,['rpc','awrap'],'traced original RPC/wrap exactly once');
    eq(traced.awaited,before.awaited,'original yield input identity retained');
    eq(thenReads,0,'probe never reads or wraps original RPC Promise.then');eq(catchReads,0,'probe never reads original RPC Promise.catch');
    eq(state.next,route==='MANAGER'?6:12,'original next label preserved');
    const rpcError=new Error('synthetic synchronous original RPC failure'),throwingApi={requestDownload(value){eq(value,payload,'throwing RPC receives identical payload');business.push('rpc-throw');throw rpcError;}};
    const throwArgs=route==='MANAGER'?[run.req,wrap,throwingApi,payload,state]:[run.req,wrap,wrap,throwingApi,payload,state];
    for(const pair of [f.pairs[index][0],f.pairs[index][1]]) {
      business.length=0;let caught;try{invoke(pair)(...throwArgs);}catch(error){caught=error;}
      eq(caught,rpcError,'original synchronous RPC error identity retained');eq(business,['rpc-throw'],'original RPC throw does not reach awrap');
    }
    eq(Object.keys(payload),['did','model','id','isTrial','albumChildId','promotionId'],'frozen original six-field request unchanged');
    if(mode==='ok'||mode==='reject-bridge') {
      eq(run.records.map(r=>[r.stage,r.route,r.model,r.trial]),Array.from({length:2},()=>['REQUEST',route,f.policy==='same'?'SOURCE':'TARGET','FALSE']),'actual REQUEST probe precedes both successful and synchronously throwing original RPC');
      eq(run.counts().diagnosticCatch,2,'catch attached only to separate diagnostic Promises');
    }else eq(run.records.length,0,'bridge failure never prevents original request');
  }
  for(const route of ['MANAGER','DETAIL'])for(const throwing of [false,true]) {
    scenarios++;const run=harness(f),payload=Object.freeze({model:SOURCE,isTrial:true}),error=new Error('synthetic original property exception');
    const result={};const response=Object.defineProperty({},route==='MANAGER'?'code':'result',{get(){run.timeline.push('original:get');if(throwing)throw error;return route==='MANAGER'?0:result;}});
    const state={get sent(){run.timeline.push('sent:get');return response;}};
    run.call[route==='MANAGER'?'managerRequest':'detailRequest'](run.req,payload);run.timeline.length=0;
    const index=route==='MANAGER'?1:3;
    const body=route==='MANAGER'?'var f;'+f.pairs[index][1]+'return f;return f;':'var v,w;switch(12){'+f.pairs[index][1]+'w=v.result;return {v:v,w:w};}';
    const fn=run.compile(route==='MANAGER'?'r,h,T':'r,f,R',body);
    if(throwing) {let caught;try{fn(run.req,payload,state);}catch(e){caught=e;}eq(caught,error,'actual original getter exception identity retained');}
    else {const value=fn(run.req,payload,state);if(route==='MANAGER')eq(value,response,'manager sent response identity');else {eq(value.v,response,'detail sent response identity');eq(value.w,result,'detail original result identity');}}
    eq(run.timeline,['sent:get','trace:RETURN','original:get'],'RETURN follows yield.sent before original getter, once each');
    eq(run.records.length,2,'getter throw happens after RETURN metadata');
  }
  for(const route of ['MANAGER','DETAIL']) {
    scenarios++;const run=harness(f),payload={model:SOURCE,isTrial:false},error=new Error('synthetic original sent getter failure');
    run.call[route==='MANAGER'?'managerRequest':'detailRequest'](run.req,payload);run.timeline.length=0;
    const state={get sent(){run.timeline.push('sent:throw');throw error;}};
    const index=route==='MANAGER'?1:3;
    for(const text of [f.pairs[index][0],f.pairs[index][1]]) {
      const body=route==='MANAGER'?'var f;'+text+'return f;':'var v,w;switch(12){'+text+'w=v.result;return w;}';
      let caught;try{run.compile(route==='MANAGER'?'r,h,T':'r,f,R',body)(run.req,payload,state);}catch(e){caught=e;}
      eq(caught,error,'sent getter exception identity retained before RETURN');
    }
    eq(run.timeline,['sent:throw','sent:throw'],'sent getter evaluated exactly once in both variants');
    eq(run.records.length,1,'sent getter throw emits no RETURN');
  }
}
function correlation(f) {
  scenarios++;const run=harness(f),requests=Array.from({length:34},()=>Object.freeze({model:SOURCE,isTrial:false}));
  run.call.managerReturn(run.req,{},{});eq(run.records.length,0,'unpaired RETURN ignored');
  for(const request of requests)run.call.managerRequest(run.req,request);
  eq(run.records.length,32,'exact32 REQUEST budget');
  for(const request of [...requests].reverse())run.call.managerReturn(run.req,request,{code:-8});
  eq(run.records.length,64,'all admitted out-of-order RETURN events retain independent correlation');
  eq(run.records.slice(32).map(r=>r.id),Array.from({length:32},(_,i)=>32-i),'RETURN IDs correlate by exact request object');
  for(const request of requests)run.call.managerReturn(run.req,request,{});
  eq(run.records.length,64,'duplicate RETURN removed after first observation');
  eq(run.c.__mi_fitness_req74__.state.next,32,'budget never exceeds32');
  scenarios++;const c=vm.createContext({});let globalReads=0;
  for(const name of ['Object','WeakMap','Math','Array','JSON'])Object.defineProperty(c,name,{get(){globalReads++;throw Error('synthetic early global access');}});
  new vm.Script(LOGGER).runInContext(c);
  eq(globalReads,0,'logger installation has no early global/WeakMap reads');
}
// Reuse only the actual complete-detail runtime declarations; do not execute another suite or read its fixtures.
const localSource=fs.readFileSync(path.join(V,'local_flow.cjs'),'utf8');
const runtimeStart=localSource.indexOf('function runtime(source, config) {'),runtimeEnd=localSource.indexOf('async function compare(',runtimeStart);
ok(runtimeStart>=0&&runtimeEnd>runtimeStart,'existing complete-detail runtime declaration boundaries');
const createEngine=oldLogger=>new Function('vm','ok','eq','LOGGER',localSource.slice(runtimeStart,runtimeEnd)+';return {runtime,normal};')(vm,ok,same,oldLogger);
function fullRuntime(f,source,config,traced) {
  const engine=createEngine(f.oldLogger),run=engine.runtime(source,config),c=run.c,records=[],rpc={calls:0,thenReads:0,catchReads:0,awrap:0};
  if(f.spec.name!=='builtin')Object.assign(c,{ut:c.it,Ne:c.Be,Me:c.Se,Oe:c.Ae,Ye:c.qe,qe:c.He,Pe:c.Ee,Ge:c.Ve,Rt:c.Et,xt:c.Ft,bt:c.yt,Et:c.bt,Gn:c.jn,ve:c.fe,Ce:c.ze,sn:c.an,an:c.en,Kt:c.Gt,_t:c.Lt,re:c.te,hr:c.dr,lr:c.nr,ie:c.ae});
  c[f.spec.device].model=SOURCE;
  c.r=id=>{eq(id,25,'complete runtime module25');return {get(name){eq(name,'RNFSManager','complete runtime existing registry');if(config.bridge==='missing')return null;return {exists(raw){
    if(config.bridge==='exists-throw')throw new Error('synthetic diagnostic exists throw');
    if(raw.startsWith(PREFIX))records.push(record(raw));
    else {ok(raw.startsWith('/__mi_fitness_biz69__/'),'prior business observer fixed channel');run.metadata.push(JSON.parse(raw.slice('/__mi_fitness_biz69__/'.length)));}
    return config.bridge==='reject-bridge'?Promise.reject(new Error('synthetic diagnostic rejection')):Promise.resolve(false);
  }};}};};
  if(config.bridge==='require-throw')c.r=()=>{throw new Error('synthetic registry failure');};
  c.h.requestDownload=value=>{
    rpc.calls++;Object.freeze(value);run.events.push(['request',value]);
    if(config.rpcThrow)throw config.rpcThrow;
    const promise=config.reject?Promise.reject(config.reject):Promise.resolve(config.payload);rpc.promise=promise;
    Object.defineProperty(promise,'then',{get(){rpc.thenReads++;return Promise.prototype.then;}});
    Object.defineProperty(promise,'catch',{get(){rpc.catchReads++;return Promise.prototype.catch;}});
    return promise;
  };
  const runtime=c[f.spec.name==='builtin'?'fe':'ve'],runtimeFactory=runtime;
  c[f.spec.name==='builtin'?'fe':'ve']=()=>{
    const asyncRuntime=runtimeFactory(),wrap=asyncRuntime.awrap;
    asyncRuntime.awrap=value=>{rpc.awrap++;eq(value,rpc.promise,'complete actual generator awaits identical original RPC Promise');return wrap(value);};
    return asyncRuntime;
  };
  if(traced)new vm.Script(LOGGER).runInContext(c);
  run.invoke=(trial,route)=>c[f.spec.entry](trial,route);run.records=records;run.rpc=rpc;
  run.states=()=>f.spec.state.map(key=>c[key].current);return run;
}
function compareRuns(a,b,label) {
  same(b.events,a.events,label+' all original events');same(b.downloads,a.downloads,label+' selected URL/path/options');
  same(b.states(),a.states(),label+' busy/license/duration/sign state');same(b.metadata,a.metadata,label+' existing observer metadata');
  eq(b.rpc.calls,1,label+' original RPC once');eq(b.rpc.awrap,a.rpc.awrap,label+' original await count');
  eq(b.rpc.thenReads,a.rpc.thenReads,label+' no extra original Promise.then access');eq(b.rpc.catchReads,0,label+' no original Promise.catch access');
  eq(b.c[b.c.Oe?'Oe':'Ae'].model,SOURCE,label+' device model unchanged');
}
async function detailFlows(f) {
  const normal=()=>({code:0,result:{downloadInfo:{configFile:'https://synthetic.invalid/normal?synthetic-token',configFileV2:'https://synthetic.invalid/zip?synthetic-token'},license:'{"trial_duration":12,"synthetic-license":true}',sign:'synthetic-sign'}});
  const cases=[['minus8',()=>({code:-8})],['missing-result',()=>({code:0})],['success',normal],['no-license',()=>{const r=normal();r.result.license='';return r;}],['bad-license',()=>{const r=normal();r.result.license='{broken';return r;}],['reject',normal],['rpc-throw',normal],['native-throw',normal]];
  for(const [name,make] of cases)for(const trial of [false,true])for(const zip of [false,true])for(const route of [false,true]) {
    scenarios++;const payload=make(),unchanged=JSON.stringify(payload),error=new Error('synthetic original '+name);
    const config={payload,zip,mode:'ok',...(name==='reject'?{reject:error}:{}),...(name==='rpc-throw'?{rpcThrow:error}:{}),...(name==='native-throw'?{nativeThrow:error}:{})};
    const a=fullRuntime(f,f.detailBefore,config,false),b=fullRuntime(f,f.detailTraced,config,true);
    const av=await a.invoke(trial,route),bv=await b.invoke(trial,route);
    eq(bv,av,'complete original async return unchanged');compareRuns(a,b,f.name+' '+name);
    eq(JSON.stringify(payload),unchanged,'server response unchanged');
    const original=a.events.find(event=>event[0]==='request')[1],sent=b.events.find(event=>event[0]==='request')[1];
    same(sent,original,'complete original request unchanged by probes');ok(Object.isFrozen(sent),'complete RPC argument frozen');
    eq(sent.model,f.policy==='same'?SOURCE:TARGET,'actual model synchronization precedes REQUEST/RPC');eq(sent.isTrial,trial,'trial strict boolean untouched');
    eq(b.records.map(r=>r.stage),name==='reject'||name==='rpc-throw'?['REQUEST']:['REQUEST','RETURN'],'RETURN emitted only after successful original yield resolution');
    for(const rec of b.records)eq([rec.route,rec.model,rec.trial],['DETAIL',f.policy==='same'?'SOURCE':'TARGET',trial?'TRUE':'FALSE'],'actual full detail request categories');
    if(name==='reject'||name==='rpc-throw'||name==='native-throw')ok(a.errors.includes(error)&&b.errors.includes(error),'original exception object identity retained');
    if(name==='bad-license')ok(b.errors.some(e=>e&&e.name==='SyntaxError'),'original license parse failure retained');
    if(a.callback())for(const [callback,args]of [['onProgress',[34]],['onComplete',['synthetic-complete','synthetic-path']],['onError',[error]]]) {
      eq(b.callback()[callback](...args),a.callback()[callback](...args),'native callback return retained');compareRuns(a,b,f.name+' '+callback);
    }
  }
  for(const bridge of ['missing','require-throw','exists-throw','reject-bridge']) {
    scenarios++;const config={payload:normal(),zip:false,mode:'ok',bridge};
    const a=fullRuntime(f,f.detailBefore,config,false),b=fullRuntime(f,f.detailTraced,config,true);
    await a.invoke(false,false);await b.invoke(false,false);compareRuns(a,b,f.name+' '+bridge);
    eq(b.records.length,bridge==='reject-bridge'?2:0,'complete detail bridge failure does not affect original flow');
  }
}
(async()=>{
  const fixtures=specs.flatMap(spec=>['cross','same'].map(policy=>fixture(spec,policy)));
  for(const f of fixtures) {
    classifications(f);responseMatrix(f);actualBoundaries(f);correlation(f);await detailFlows(f);
  }
  await new Promise(setImmediate);await new Promise(setImmediate);
  eq(unhandled,[],'no unhandled original or diagnostic Promise rejections');
  const result={passed:true,scenarios,checks,unhandledRejections:unhandled.length,fullSyntaxFiles:12,fullByteExactInverses:6,actualJavaFixtures:true,originalRpcPromiseUnwrapped:true,ownDescriptorGetterInvocations:0,opaqueDescriptorThrowAndRevokedProxy:true,requestBudget:32,outOfOrderReturnCorrelation:true,variants:fixtures.map(f=>({variant:f.name,functions:f.spec.entry+'/'+f.spec.native,beforeSha256:f.beforeSha256,tracedSha256:f.tracedSha256})),scope:'Offline actual Java-generated full source and complete detail/native continuations; synthetic RPC/native/async runtime, no Android or server verification'};
  if(!process.argv.includes('--no-write'))fs.writeFileSync(path.join(V,'request74-behavior-results.json'),JSON.stringify(result,null,2)+'\n');
  console.log(JSON.stringify(result));
})().catch(error=>{console.error(error);process.exitCode=1;});
