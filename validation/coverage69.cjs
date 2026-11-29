const fs = require('fs'), path = require('path'), vm = require('vm'), assert = require('assert');
const F=path.join(__dirname,'full'), LOGGER=fs.readFileSync(path.join(F,'actual-logger.js'),'utf8');
let checks=0, scenarios=0; const rejected=[]; process.on('unhandledRejection', e=>rejected.push(e));
function ok(value,why){checks++;assert(value,why);}
function eq(a,b,why){checks++;assert.strictEqual(JSON.stringify(a),JSON.stringify(b),why);}
function env(mode='ok'){
 const records=[],events=[];const c=vm.createContext({Number,Object,JSON,Promise,records,events});
 c.r=id=>{ok(id===25,'only verified module25');if(mode==='require-throw')throw Error('registry');return {get(name){ok(name==='RNFSManager','only existing native manager');if(mode==='unavailable')return null;return {exists(marker){const record=JSON.parse(marker.slice('/__mi_fitness_biz69__/'.length));ok(marker.startsWith('/__mi_fitness_biz69__/')&&marker.length<=512,'bounded reserved metadata path');eq(Object.keys(record).sort(),['stage','kind','code','hasResult','hasUrl','hasLicense','hasDownloadInfo','hasConfigFile','hasConfigFileV2'].sort(),'all9 metadata fields');ok(!marker.includes('private-secret'),'values never emitted');records.push(record);events.push(['stage',record.stage]);if(mode==='exists-throw')throw Error('bridge');return mode==='reject'?Promise.reject(Error('bridge rejection')):Promise.resolve(false);}};}};};
 vm.runInContext(LOGGER,c);if(mode==='logger-throw')c.__mi_fitness_biz69__=()=>{throw Error('overwritten logger');};if(mode==='logger-missing')c.__mi_fitness_biz69__=undefined;
 return c;
}
function probe(c,payload,resultSeen=false){c.payload=payload;c.resultSeen=resultSeen;vm.runInContext('__mi_fitness_biz69__(r,"PARSED",payload,void 0,resultSeen,false,void 0,false)',c);return c.records[0];}
for(const selected of [false,true])for(const entry of [
 {info:null,flags:[false,false,false]}, {info:undefined,flags:[false,false,false]},
 {info:{},flags:[true,false,false]}, {info:{configFile:'private-secret',configFileV2:''},flags:[true,true,false]},
 {info:{configFile:17,configFileV2:'private-secret'},flags:[true,false,true]},
 {info:{configFile:'private-secret',configFileV2:'private-secret'},flags:[true,true,true]}
]){scenarios++;const c=env();const value={downloadInfo:entry.info};const r=probe(c,selected?value:{code:0,result:value},selected);eq([r.hasDownloadInfo,r.hasConfigFile,r.hasConfigFileV2],entry.flags,'nested data flags reflect structure only');ok(!r.hasUrl,'structure does not fabricate selected URL');}
for(const at of ['result','downloadInfo','configFile','configFileV2']){
 scenarios++;let reads=0;const getter={get(){reads++;throw Error('must not run business getter');}};let payload;
 if(at==='result')payload=Object.defineProperty({},'result',getter);
 else if(at==='downloadInfo')payload={result:Object.defineProperty({},'downloadInfo',getter)};
 else payload={result:{downloadInfo:Object.defineProperty({},at,getter)}};
 const c=env();probe(c,payload);eq(reads,0,'observer never invokes '+at+' accessor');ok(c.records.length===1,'accessor does not drop basic metadata');
}
{
 const inherited=Object.create({configFile:'private-secret',configFileV2:'private-secret'});const c=env();const r=probe(c,{result:{downloadInfo:inherited}});eq([r.hasDownloadInfo,r.hasConfigFile,r.hasConfigFileV2],[true,false,false],'inherited config not inspected');
}
for(const name of ['common','hot-common']){
 const pairs=JSON.parse(fs.readFileSync(path.join(F,name+'-actual-pairs.json'),'utf8'));const pair=pairs.find(p=>p[0]==='__r(90);\n__r(1);');ok(pair,'real exact startup pair exists');
 for(const spoof of ['cross','same']){const full=fs.readFileSync(path.join(F,name+'-'+spoof+'-observed.js'),'utf8');ok(full.includes(pair[1]),'compiled production startup injection present');}
 for(const mode of ['ok','unavailable','require-throw','exists-throw','reject','logger-throw','logger-missing'])for(const bootThrows of [false,true]){
  scenarios++;const c=env(mode),sentinel={sameOriginalError:true};c.__r=id=>{if(id===25)return c.r(id);c.events.push(['boot',id]);if(id===1&&bootThrows)throw sentinel;};
  let caught;try{vm.runInContext(pair[1],c);}catch(e){caught=e;}
  eq(c.events.filter(x=>x[0]==='boot'),[['boot',90],['boot',1]],'original bootstrap order unchanged');ok(bootThrows?caught===sentinel:caught===undefined,'bootstrap exception identity retained');
  const expected=!bootThrows&&['ok','reject','exists-throw'].includes(mode)?['COMMON_READY']:[];eq(c.records.map(r=>r.stage),expected,'ready only after successful original bootstrap and available logger/bridge');
  if(expected.length)eq(c.events.slice(0,2),[['boot',90],['boot',1]],'ready emitted after both original boot calls');
 }
}
const pairs=JSON.parse(fs.readFileSync(path.join(F,'dial-actual-pairs.json'),'utf8'));
function actualAction(name){const full=fs.readFileSync(path.join(F,name),'utf8'),start=full.indexOf('$n=(0,v.useMemoizedFn)(function(t){'),tail='case 23:case"end":return n.stop()}},null,null,null,Promise)})',end=full.indexOf(tail,start);ok(start>=0&&end>start,'complete actual action located');return full.slice(start,end+tail.length);}
const variants=['cross','same'].map(suffix=>{const before=actualAction('dial-'+suffix+'-already.js'),after=actualAction('dial-'+suffix+'-observed.js');let expected=before;for(const pair of pairs)if(expected.includes(pair[0]))expected=expected.replace(pair[0],pair[1]);eq(after,expected,'actual protected action plus exact production probes matches compiled output');ok(!before.includes('DETAIL_ACTION')&&after.includes('DETAIL_ACTION'),'action stages inserted on protected baseline');return {before,after};});
async function action(source,config){
 const c=env(config.mode),effects=[];const val=config.online;
 Object.assign(c,{v:{useMemoizedFn:f=>f},it:val,Et:{current:config.busy===true},Ve:config.missingMeta?null:{existing:true},qe:{fileHash:'private-secret'},Ee:'private-secret',Se:'tag',Rt:{current:null},jn:{current:0},Date:{now:()=>1234},p:{default:{trans:x=>x}},ze:{show:x=>effects.push(['toast',x.title])},an:x=>effects.push(['an',x]),en:x=>effects.push(['en',x]),Gt:x=>effects.push(['Gt',x]),E:{RRLog:{info:(...x)=>effects.push(['info',...x])}},W:{default:{canUpgrade:x=>{effects.push(['canUpgrade',x]);return true;}}},Xn:()=>{effects.push(['permission']);return config.permissionError?Promise.reject(config.permissionError):Promise.resolve(config.permission!==false);},er:(...x)=>effects.push(['er',...x])});
 c.fe=()=>({awrap:value=>({awaited:value}),async:async(fn,a,b,locations)=>{ok(locations===null,'action original no-catch metadata');let done=false;const s={next:0,prev:0,sent:undefined,stop(){done=true;},abrupt(kind,value){eq(kind,'return','original abrupt kind');done=true;return value;}};for(let n=0;n<15&&!done;n++){const out=fn(s);if(out&&Object.prototype.hasOwnProperty.call(out,'awaited'))s.sent=await out.awaited;else if(done)return out;}ok(done,'action continuation terminates');}});
 vm.runInContext('action='+source.slice('$n='.length),c);let result,error;try{result=await c.action('private-secret');}catch(e){error=e;}return {c,effects,result,error};
}
(async()=>{
 const modes=['ok','unavailable','require-throw','exists-throw','reject','logger-throw','logger-missing'];
 for(const variant of variants)for(const mode of modes)for(const config of [{online:true},{online:false},{online:null},{online:undefined},{online:0},{online:''},{online:'0'},{online:false,busy:true},{online:true,missingMeta:true},{online:true,permission:false},{online:true,permissionError:{originalError:true}}]){
  scenarios++;config.mode=mode;const a=await action(variant.before,config),b=await action(variant.after,config);eq(b.effects,a.effects,'all original action effects and call arguments unchanged');eq(b.result,a.result,'action return unchanged');ok(b.error===a.error,'original permission rejection identity retained');eq([b.c.Et.current,b.c.Rt.current,b.c.jn.current],[a.c.Et.current,a.c.Rt.current,a.c.jn.current],'original action flags unchanged');
  const delivers=['ok','reject','exists-throw'].includes(mode);const expected=delivers?['DETAIL_ACTION',...(!config.busy&&!config.online?['DETAIL_ACTION_OFFLINE']:[])]:[];eq(b.c.records.map(r=>r.stage),expected,'actual busy/offline/truthy action stages');
 }
 await new Promise(setImmediate);await new Promise(setImmediate);eq(rejected.length,0,'bridge rejections handled');
 fs.writeFileSync(path.join(__dirname,'coverage69-results.json'),JSON.stringify({passed:true,checks,scenarios,metadataAccessorSafety:true,actualCommonReadyPair:true,actualActionPair:true,deviceVerification:false,unhandledRejections:rejected.length},null,2));console.log('69 coverage PASS scenarios='+scenarios+' checks='+checks);
})().catch(e=>{console.error(e);process.exitCode=1;});
