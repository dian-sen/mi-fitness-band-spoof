const fs = require('fs'); const path = require('path'); const vm = require('vm'); const assert = require('assert');
const ROOT=__dirname, FULL=path.join(ROOT,'full');
const LOGGER=fs.readFileSync(path.join(FULL,'actual-logger.js'),'utf8');
const C=JSON.parse(fs.readFileSync(path.join(FULL,'common-actual-pairs.json'),'utf8'));
const D=JSON.parse(fs.readFileSync(path.join(FULL,'dial-actual-pairs.json'),'utf8'));
let checks=0;const ok=(x,m)=>{checks++;assert(x,m);};const eq=(a,b,m)=>{checks++;assert.deepStrictEqual(a,b,m);};
const paid={url:'/ops/v1/paidwatchface/download',options:{hostType:'Watch'}};
const secrets=['opaque-account67','opaque-token67','opaque-license67','https://opaque.invalid/private67?nonce=secret67'];
const rejections=[];process.on('unhandledRejection',e=>rejections.push(e));
function context(mode='ok') {
  const sent=[];const c=vm.createContext({sent,Number,Object,JSON,Promise});
  c.r=id=>{ok(id===25,'verified numeric Registry25 require');if(mode==='require-throw')throw new Error('synthetic bridge unavailable');return {get(name){ok(name==='RNFSManager','only original RNFS native module');if(mode==='unavailable')return null; const native={}; Object.defineProperty(native,'exists',{get(){if(mode==='getter-throw')throw new Error('synthetic getter');return function(p){
    ok(this===native,'native exists receiver preserved');ok(p.startsWith('/__mi_fitness_biz69__/'),'canonical raw prefix');ok(p.length<=512,'bounded raw JSON path');
    const meta=JSON.parse(p.slice('/__mi_fitness_biz69__/'.length));eq(Object.keys(meta).sort(),['stage','kind','code','hasResult','hasUrl','hasLicense','hasDownloadInfo','hasConfigFile','hasConfigFileV2'].sort(),'exact nine keys');
    for(const s of secrets)ok(!p.includes(s),'no body/URL/account/license leakage');sent.push(meta);return mode==='reject'?Promise.reject(new Error('synthetic bridge rejection')):Promise.resolve(false);
  };}});return native;}};};
  vm.runInContext(LOGGER,c);
  if(mode==='logger-missing')c.__mi_fitness_biz69__=undefined;
  if(mode==='logger-throw')c.__mi_fitness_biz69__=()=>{throw new Error('synthetic overwritten logger');};
  return c;
}
function log(c,stage,payload,url,scope) {c.payload=payload;c.selected=url;c.scope=scope;vm.runInContext(`__mi_fitness_biz69__(r,${JSON.stringify(stage)},payload,selected,false,false,scope,false)`,c);}
const CASES=[[{code:0},'FINITE_INTEGER',0],[{code:-2147483648},'FINITE_INTEGER',-2147483648],[{code:2147483647},'FINITE_INTEGER',2147483647],[{code:2147483648},'NON_INTEGER',null],[{code:-2147483649},'NON_INTEGER',null],[{code:0.5},'NON_INTEGER',null],[{code:NaN},'NON_INTEGER',null],[{code:Infinity},'NON_INTEGER',null],[{code:'0'},'STRING',null],[{code:null},'NULL',null],[{code:undefined},'MISSING',null],[{},'MISSING',null],[null,'NULL',null],['encrypted opaque','STRING',null],[{code:false},'OTHER',null]];
for(const [payload,kind,code]of CASES){const c=context();log(c,'PARSED',payload,undefined,paid);eq(c.sent[0].kind,kind,'kind classification');eq(c.sent[0].code,code,'int32/null classification');ok(c.sent[0].hasUrl===false,'PARSED false is unobserved candidate, not NO_URL');}
{
 const c=context();let getter=0;const p={};Object.defineProperty(p,'code',{get(){getter++;throw new Error('business getter must not be read by observer');}});log(c,'PARSED',p,undefined,paid);eq(getter,0,'descriptor does not execute code getter');eq(c.sent[0].kind,'OTHER','accessor is unknown shape');
}
{
 const c=context();for(const req of [{url:'/ops/v1/mall/paidwatchface/download',options:{hostType:'Watch'}},{url:paid.url+'?secret=1',options:{hostType:'Watch'}},{url:paid.url,options:{hostType:'watch'}},{url:'/other',options:{hostType:'Watch'}},null])for(let i=0;i<10;i++)log(c,'PARSED',{code:4},undefined,req);
 eq(c.sent.length,0,'non-paid path/host does not emit or consume budget');log(c,'PARSED',{code:0},undefined,paid);eq(c.sent.length,1,'exact paid/Watch still available');
}
{
 const c=context();for(let i=0;i<40;i++)log(c,'RPC_CODE',{code:i});eq(c.sent.length,8,'per-stage max8');
 const all=['SERVICE_READY','DECRYPT_BEGIN','DECRYPT_OK','PARSED','DECODE_FALLBACK','RPC_CODE','RESULT_SELECTED','URL_SELECTED','LICENSE_BEGIN','LICENSE_OK','RPC_EXCEPTION','FILE_START','DETAIL_ENTER','DETAIL_OFFLINE','DETAIL_RPC_RETURN','DETAIL_RESULT','DETAIL_URL','DETAIL_LICENSE_BEGIN','DETAIL_LICENSE_OK','DETAIL_RPC_EXCEPTION','DETAIL_FILE_START','DETAIL_FILE_OK','DETAIL_FILE_ERROR','COMMON_READY','DETAIL_ACTION','DETAIL_ACTION_OFFLINE'];
 const b=context();for(const st of all)for(let i=0;i<12;i++)log(b,st,{code:0,license:'opaque-license67'},secrets[3]);eq(b.sent.length,128,'global budget actually reaches128 across26 stages');for(let i=0;i<all.length;i++)eq(b.sent.filter(e=>e.stage===all[i]).length,i<16?8:0,'global budget blocks later stages after128');
 log(b,'DETAIL_FILE_ERROR',{code:0});eq(b.sent.length,128,'post-exhaustion call remains bounded');
 const u=context();for(let i=0;i<140;i++)log(u,'UNKNOWN_STAGE',{code:0});eq(u.sent.length,0,'unknown stages consume no budget');log(u,'DETAIL_ENTER',{code:0});eq(u.sent.length,1,'known detail stage retains budget after invalid calls');
}
function rpc(fragment,payload,mode='ok',sentGetter=false){const c=context(mode);c.payload=payload;c.hits=0;c.sentReads=0;vm.runInContext(`var T=${sentGetter?'Object.create(null)':'{sent:payload}'};${sentGetter?'Object.defineProperty(T,"sent",{get:function(){sentReads++;return payload;}});':''}var f;function run(){do{${fragment};return 'fail';}while(false);return 'ok';}var result=run();`,c);return c;}
for(const mode of ['ok','unavailable','require-throw','getter-throw','reject','logger-missing','logger-throw']){
 for(const code of [0,4,'0',null,undefined]){const a=rpc(D[0][0],{code},mode);const b=rpc(D[0][1],{code},mode);eq(b.result,a.result,'original f.code branch result unchanged '+mode);eq(b.f.code,a.f.code,'original f object unchanged');eq(b.T.next,a.T.next,'original next unchanged');}
}
{
 const p={};let calls=0;Object.defineProperty(p,'code',{get(){calls++;return 0;}});rpc(D[0][1],p);eq(calls,1,'original code getter still exactly once');const c=rpc(D[0][1],{code:0},'ok',true);eq(c.sentReads,1,'original T.sent getter still exactly once');ok(c.result==='ok','original Context getter result unchanged');
}
function decrypt(patched,body,mode='ok',throwDecrypt=false){const c=context(mode);c.body=body;c.paid=paid;c.secret=secrets[1];c.sentinel={tag:'same-exception'};c.throwDecrypt=throwDecrypt;c.events=[];c.t={config:paid,data:body};c.h={decryptResponse(){if(throwDecrypt)throw c.sentinel;return body;}};c.l={convertToCamelCase(x){return x;}};c.y={setServerTimeDiffWithResponse(){c.events.push('server-time');}};c.c={RRLog:{error(){c.events.push('original-fallback-log');}}};c.k='tag';
 const begin=C[1][patched?1:0],parsed=C[2][patched?1:0],fallback=C[3][patched?1:0];
 vm.runInContext(`function run(){var s,p,w,v,n,o,u,O,E;${begin}O=w;${parsed};}${fallback}return t;}try{result=run();}catch(error){caught=error;}`,c);return c;}
for(const mode of ['ok','unavailable','require-throw','getter-throw','reject','logger-missing','logger-throw']){
 for(const body of ['{"code":0,"result":{"downloadInfo":{"configFile":"opaque config"}}}', '{broken', {code:7}]){const a=decrypt(false,body,mode);const b=decrypt(true,body,mode);eq(JSON.stringify(b.t.data),JSON.stringify(a.t.data),'original parse/fallback result unchanged '+mode);eq(b.events,a.events,'original effects unchanged');if(body==='{broken'&&mode==='ok')ok(b.sent.some(x=>x.stage==='DECODE_FALLBACK'),'actual fallback covered');}
 const a=decrypt(false,'opaque',mode,true),b=decrypt(true,'opaque',mode,true);ok(a.caught===a.sentinel&&b.caught===b.sentinel,'original decrypt exception identity retained');ok(!b.sent.some(x=>x.stage==='DECRYPT_OK'),'no fabricated DECRYPT_OK after throw');
}
function license(fragment,value,mode='ok',throwParse=false){const c=context(mode);c.v={license:value,sign:secrets[0]};c.target={};c.sentinel={tag:'same-license-exception'};c.JSON={parse(s){if(throwParse)throw c.sentinel;return JSON.parse(s);},stringify:JSON.stringify};vm.runInContext(`function run(){var y;${fragment};return this;}try{result=run.call(target);}catch(error){caught=error;}`,c);return c;}
for(const mode of ['ok','unavailable','reject','logger-missing','logger-throw']){
 for(const value of ['',null,'{"trial_duration":12}']){const a=license(D[4][0],value,mode),b=license(D[4][1],value,mode);eq(b.target,a.target,'original license/sign assignments unchanged');if(value&&mode==='ok')eq(b.sent.map(x=>x.stage),['LICENSE_BEGIN','LICENSE_OK'],'actual license phase pair');if(!value)eq(b.sent.length,0,'no fabricated license parse for empty/null');}
 const b=license(D[4][1],'{bad','ok',true);ok(b.caught===b.sentinel,'original license parse exception identity retained');ok(!b.sent.some(x=>x.stage==='LICENSE_OK'),'license failure does not fake OK');
}
function url(fragment,zip,mode='ok'){const c=context(mode);c.reads=0;c.supportZip=zip;c.v={downloadInfo:{}};for(const [key,val]of [['configFile',secrets[3]],['configFileV2','opaqueV2']])Object.defineProperty(c.v.downloadInfo,key,{get(){c.reads++;return val;}});vm.runInContext(`var F;function run(){${fragment};return F;}result=run.call({supportZip:supportZip});`,c);return c;}
for(const zip of [true,false])for(const mode of ['ok','reject','logger-missing','logger-throw']){const a=url(D[3][0],zip,mode),b=url(D[3][1],zip,mode);eq(b.result,a.result,'original selected F unchanged');eq(b.reads,1,'selected getter exactly once');if(mode==='ok')ok(b.sent[0].hasUrl===true,'selected original F only bool');}
function file(fragment,mode='ok'){const c=context(mode);c.t=secrets[3];c.n='opaque-output';c.calls=[];c.returned={samePromise:true};c.native={startDownload(...args){c.calls.push({sameThis:this===c.native,args});return c.returned;}};c.c={default:c.native};c.k={matchDownloadTimeout(x){return x;}};vm.runInContext(`function run(){return ${fragment}(9)});}result=run();`,c);return c;}
for(const mode of ['ok','reject','logger-missing','logger-throw']){const a=file(D[5][0],mode),b=file(D[5][1],mode);ok(b.result===b.returned&&a.result===a.returned,'original returned Promise identity retained');eq(JSON.stringify(b.calls),JSON.stringify(a.calls),'original URL/path/options and this unchanged');if(mode==='ok')ok(b.sent[0].hasUrl===true,'FILE_START has original argument string');}
// Real vendor return-expression surrounding SERVICE_INFO, not an isolated shortened anchor.
const commonPath=process.argv[2]?path.resolve(process.argv[2]):path.resolve(ROOT,'../../0.6.4-diagnosis/js/builtin-common-359002.js');const source=fs.readFileSync(commonPath,'utf8');const start=source.indexOf('case 10:return F=$.sent'),finish=source.indexOf('case 30:return',start);ok(start>0&&finish>start,'actual service return surrounding located');
const serviceOriginal=source.slice(start+'case 10:'.length,finish);const tailOld=C[0][0].split('case 10:')[1],tailNew=C[0][1].split('case 10:')[1];const serviceObserved=serviceOriginal.replace(tailOld,tailNew);ok(serviceObserved!==serviceOriginal,'exact service return insertion used');
function service(expression,mode='ok'){const c=context(mode);c.promise={originalPromise:true};c.Fdata={cUserId:secrets[0],serviceToken:secrets[1],ssecurity:'opaque security'};c._={url:paid.url,options:{hostType:'Watch',encrypt:false},params:{original:true},method:'get'};c.$={sent:c.Fdata};c.T={base64Nonce:'opaque nonce'};c.N={originalData:true};c.D=undefined;c.b={default:{addBreadCrumb(){}}};c.c={RRLog:{error(){}}};c.v={HostType:{hlth:'HLTH'},getBaseUrl(){return c.promise;}};c.h={encryptParameters(){throw new Error('should stay encrypt=false');}};c.f={stringifyRequestData(x){return x;}};c.u={default:{stringify:JSON.stringify}};c.y={getCurrentLanguageCode(){return 'zh';}};c.P=(...objects)=>Object.assign({},...objects);c.L=()=>({awrap(x){return x;}});
 vm.runInContext(`function run(){var F,I,U,B,G,q,A,R,z,j,M,V,W,Y,H,J,K,Q,X,Z,O,E;${expression}}result=run();`,c);return c;}
for(const mode of ['ok','unavailable','reject','logger-missing','logger-throw']){const a=service(serviceOriginal,mode),b=service(serviceObserved,mode);ok(a.result===a.promise&&b.result===b.promise,'real service original Promise return identity retained '+mode);eq(b._,a._,'real service original config/headers/params unchanged');eq(b.$.next,a.$.next,'real service next unchanged');}
ok(vm.runInNewContext(fs.readFileSync(path.join(FULL,'strict-source.js'),'utf8'))===undefined,'whole bundle original strict semantics preserved');
for(const name of ['common-cross','common-same','dial-cross','dial-same','hot-common-cross','hot-common-same']){
 const before=fs.readFileSync(path.join(FULL,name+'-already.js'),'utf8'),after=fs.readFileSync(path.join(FULL,name+'-observed.js'),'utf8');
 const tokens=name.startsWith('dial')?['if(0===(f=T.sent).code){T.next=11;break}','JSON.parse(v.license)','this.license=v.license','this.sign=v.sign','h={did:this.did,model:this.model,id:t.id,isTrial:n,albumChildId:this.faceId','return p.default.get("/ops/v1/paidwatchface/download",t,{hostType:s.HostType.watch})']:['_._nonce=T.base64Nonce,_._ssecurity=B','(0,h.encryptParameters)','(0,h.decryptResponse)(p,null!==(o=v._nonce)&&void 0!==o?o:"",null!==(u=v._ssecurity)&&void 0!==u?u:"")'];
 for(const token of tokens)eq(after.split(token).length,before.split(token).length,'original auth/control literal count unchanged '+name);
}
(async()=>{await new Promise(setImmediate);await new Promise(setImmediate);eq(rejections.length,0,'all bridge rejected Promises handled');fs.writeFileSync(path.join(ROOT,'node-mini-results.json'),JSON.stringify({checks,passed:true,unhandledRejections:0,actualServiceReturn:true,actualAnchorBehavior:true,noVendorBundleExecution:true},null,2));console.log('Node mini behavior PASS checks='+checks+' unhandledRejections=0');})().catch(e=>{console.error(e);process.exitCode=1;});
