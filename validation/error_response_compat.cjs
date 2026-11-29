const fs=require('fs'),path=require('path'),vm=require('vm'),assert=require('assert'),crypto=require('crypto');
const ROOT=path.resolve(__dirname,'../../..'),VALID=__dirname,FULL=path.join(VALID,'full'),OUT=__dirname;
let checks=0,scenarios=0;const ok=(v,m)=>{checks++;assert(v,m);},eq=(a,b,m)=>{checks++;assert.strictEqual(JSON.stringify(a),JSON.stringify(b),m);};
const hot=fs.readFileSync((process.argv[2]?path.resolve(process.argv[2]):path.join(ROOT,'downloads/mi-fitness-build/common-original.js')),'utf8');
ok(crypto.createHash('sha256').update(hot).digest('hex')==='5a739cf143f1d8d9aadc9e099a6d0d8c10dc2ef2efbc60981f5ccc2aed6b31aa','fixture is the exact runtime COMMON digest');
const pairs=JSON.parse(fs.readFileSync(path.join(FULL,'common-actual-pairs.json'),'utf8')),LOGGER=fs.readFileSync(path.join(FULL,'actual-logger.js'),'utf8');
for(const i of [1,2,3])eq(hot.split(pairs[i][0]).length-1,1,'actual common response anchor occurs exactly once');
const camel=hot.split(/\r?\n/).find(x=>x.endsWith('},1244,[]);'));ok(camel,'actual camel-case module selected');
function common(observed,body){
 const records=[],events=[],c=vm.createContext({Number,Object,JSON,Promise,records,events,body});
 c.__d=(factory,id)=>{eq(id,1244,'actual converter module id');const exp={};factory(null,null,null,null,null,exp,null);c.convert=exp.convertToCamelCase;};
 vm.runInContext(camel,c);
 c.r=id=>{eq(id,25,'exact observer registry');return{get(name){eq(name,'RNFSManager','fixed metadata native bridge');return{exists(value){records.push(JSON.parse(value.slice('/__mi_fitness_biz69__/'.length)));return Promise.resolve(false);}};}};};
 vm.runInContext(LOGGER,c);
 c.t={config:{url:'/ops/v1/paidwatchface/download',options:{hostType:'Watch'},_nonce:'synthetic-nonce',_ssecurity:'synthetic-security'},data:body};
 c.h={decryptResponse(value,nonce,key){eq([nonce,key],['synthetic-nonce','synthetic-security'],'original decrypt arguments preserved');events.push('decrypt');return value;}};c.l={convertToCamelCase:c.convert};c.y={setServerTimeDiffWithResponse(){events.push('server-time');}};c.c={RRLog:{error(){events.push('fallback');}}};c.k='synthetic';
 const select=i=>pairs[i][observed?1:0];
 vm.runInContext('function execute(){var n,o,u,s,p,w,v,O,E;'+select(1)+'O=w;'+select(2)+';}'+select(3)+'return t;}result=execute();',c);
 return{c,records,events};
}
for(const input of [JSON.stringify({code:-8,message:'synthetic rejection'}),JSON.stringify({code:0,result:{download_info:{config_file:'https://synthetic.invalid/config'}}}),JSON.stringify({code:-17}),JSON.stringify({code:'-8'})]){
 scenarios++;const a=common(false,input),b=common(true,input);eq(b.c.result.data,a.c.result.data,'same data after original and observed parse');eq(b.events,a.events,'same original decrypt and time effects');ok(b.c.result===b.c.t,'same original returned response identity');
 const expected=JSON.parse(input);eq(b.c.result.data.code,expected.code,'response code remains unchanged');
 const parsed=b.records.find(x=>x.stage==='PARSED');ok(parsed,'actual parsed observation exists');eq(parsed.code,typeof expected.code==='number'?expected.code:null,'logger records actual numeric value');
 if(expected.code===-8){eq([parsed.hasResult,parsed.hasDownloadInfo,parsed.hasConfigFile,parsed.hasConfigFileV2],[false,false,false,false],'actual missing result metadata');eq(b.records.map(x=>x.stage),['DECRYPT_BEGIN','DECRYPT_OK','PARSED'],'same observed live common stages');}
 if(expected.result)eq(b.c.result.data.result.downloadInfo.configFile,'https://synthetic.invalid/config','actual recursive converter preserves success result');
}
const flowSource=fs.readFileSync(path.join(VALID,'local_flow.cjs'),'utf8'),mainAt=flowSource.indexOf('(async () => {');ok(mainAt>0,'reuse actual detail runtime without running previous suite');
const flow=new Function('require','__dirname',flowSource.slice(0,mainAt)+';return {runtime,before,after,normal,pending,counters:()=>({checks,scenarios})};')(require,VALID);
const dial=fs.readFileSync((process.argv[3]?path.resolve(process.argv[3]):path.join(ROOT,'downloads/download-only-js/builtin-dial-359002.js')),'utf8'),begin=dial.indexOf('er=(0,v.useMemoizedFn)(function(t,n){'),end=dial.indexOf('nr=(0,v.useMemoizedFn)',begin);ok(begin>=0&&end>begin,'complete original detail continuation located');
const original=dial.slice(begin,end);
(async()=>{
 const results=[];
 for(const mode of ['ok','unavailable','reject-bridge'])for(const zip of [false,true])for(const callbackRoute of [false,true]){
  scenarios++;const cfg={payload:{code:-8},mode,zip};
  const variants=[['original',original],['protected',flow.before],['observed',flow.after]].map(([name,source])=>({name,run:flow.runtime(source,cfg)}));
  for(const v of variants){await v.run.c.er(false,callbackRoute);eq(v.run.downloads,[],'-8 without result never reaches native file downloader '+v.name);ok(v.run.events.some(e=>e[0]==='toast'&&e[1]==='dial.detail.toast.downloadFail'),'original generic download failure key '+v.name);ok(v.run.events.some(e=>e[0]==='en'&&e[1]===false),'waiting state closes '+v.name);eq(v.run.c.Et.current,false,'busy flag clears '+v.name);}
  const raw=variants[0].run;for(const v of variants.slice(1))eq(v.run.events,raw.events,'all original request/toast/cleanup effects unchanged '+v.name);
  const observed=variants[2].run;
  if(mode!=='unavailable'){const rpc=observed.metadata.find(e=>e.stage==='DETAIL_RPC_RETURN');eq(rpc.code,-8,'actual detail response preserves -8');eq(observed.metadata.map(e=>e.stage),['DETAIL_ENTER','DETAIL_RPC_RETURN','DETAIL_RESULT','DETAIL_RPC_EXCEPTION'],'known detail error occurs before selecting URL');}
  results.push({mode,zip,callbackRoute,nativeFileCalls:0,waitingCleared:true,genericFailureKey:true});
 }
 const control=flow.runtime(flow.after,{payload:flow.normal(),mode:'ok',zip:false});await control.c.er(false,false);eq(control.downloads.length,1,'success control actually reaches the same native stub');
 scenarios++;
 const D=JSON.parse(fs.readFileSync(path.join(FULL,'dial-actual-pairs.json'),'utf8'));
 for(const observed of [false,true]){scenarios++;const c=vm.createContext({payload:{code:-8},Number,Object,JSON,Promise});c.r=()=>({get:()=>null});vm.runInContext(LOGGER,c);vm.runInContext('var T={sent:payload},f;function branch(){do{'+D[0][observed?1:0]+';return "nonzero";}while(false);return "zero";}outcome=branch();',c);eq(c.outcome,'nonzero','global original code guard retains nonzero rejection');eq(c.f.code,-8,'global response object remains -8');}
 await new Promise(setImmediate);await new Promise(setImmediate);eq(flow.pending,[],'no unhandled observer rejection');
 const result={passed:true,scenarios,checks:checks+flow.counters().checks,commonResponseCodePreserved:true,missingResultStopsBeforeFileDownload:true,waitingStateCleared:true,successControlReachesNativeStub:true,productionChanged:false,androidRuntimeVerified:false,serverReasonVerified:false,scope:'Exact runtime COMMON response fragments and actual original/protected/observed known DIAL functions with synthetic decrypted responses and mocked native/async runtime.',cases:results};
 fs.mkdirSync(OUT,{recursive:true});fs.writeFileSync(path.join(OUT,'error-response-validation.json'),JSON.stringify(result,null,2)+'\n');console.log(JSON.stringify(result));
})().catch(error=>{console.error(error);process.exitCode=1;});
