'use strict';
// Offline only: run complete builtin er/tr and hot or/ir from Java-generated production fixtures.
const fs=require('fs'),path=require('path'),vm=require('vm'),assert=require('assert'),crypto=require('crypto');
const V=__dirname,F=path.join(V,'full-model'),ROOT=path.resolve(V,'../../..');
const SOURCE='source.model',TARGET='target.model';
let checks=0,scenarios=0;const pending=[];process.on('unhandledRejection',e=>pending.push(e));
const ok=(x,m)=>{checks++;assert(x,m)},eq=(a,b,m)=>{checks++;assert.strictEqual(JSON.stringify(a),JSON.stringify(b),m)};
const count=(text,needle)=>text.split(needle).length-1;
const load=name=>fs.readFileSync(path.join(F,name),'utf8');
const specs=[
 {name:'builtin',arg:2,original:'downloads/download-only-js/builtin-dial-359002.js',sha256:'c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153',entry:'er',native:'tr',end:'nr',device:'Ae',state:['Et','Ft','yt','bt'],observedDetail:true},
 {name:'hot',arg:3,original:'downloads/mi-fitness-build/dial-current.js',sha256:'3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96',entry:'or',native:'ir',end:'lr',device:'Oe',state:['Rt','xt','bt','Et'],observedDetail:false},
 {name:'builtin361',arg:4,original:'downloads/download-only-js/builtin-dial-361000.js',sha256:'5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622',entry:'or',native:'ir',end:'lr',device:'Oe',state:['Rt','xt','bt','Et'],observedDetail:false}
];
const src=fs.readFileSync(path.join(V,'local_flow.cjs'),'utf8'),at=src.indexOf('(async () => {');
ok(at>0,'actual detail runtime extracted without executing another suite');
const engine=new Function('require','__dirname',src.slice(0,at)+';return {runtime,normal,pending,counters:()=>({checks,scenarios})};')(require,V);
function extract(text,spec,label){
 const a=text.indexOf(spec.entry+'=(0,v.useMemoizedFn)(function(t,n){'),b=text.indexOf(spec.end+'=(0,v.useMemoizedFn)',a);
 ok(a>=0&&b>a,spec.name+' '+label+' actual complete detail '+spec.entry+'/'+spec.native+' function');
 const source=text.slice(a,b);
 ok(source.includes(spec.native+'=(0,v.useMemoizedFn)(function(t,n,o){'),spec.name+' '+label+' complete original native-download continuation included');
 return source;
}
function fixtures(spec){
 const original=fs.readFileSync(process.argv[spec.arg]?path.resolve(process.argv[spec.arg]):path.join(ROOT,spec.original));
 eq(crypto.createHash('sha256').update(original).digest('hex'),spec.sha256,'exact original '+spec.name+' SHA');
 const pairs=JSON.parse(load(spec.name+'-pairs.json'));
 ok(Array.isArray(pairs)&&pairs.length===2,spec.name+' exactly two actual production replacement pairs');
 for(const pair of pairs){
  ok(Array.isArray(pair)&&pair.length===2&&pair.every(x=>typeof x==='string'&&x.length>0),spec.name+' actual nonempty [old,new] production pair');
  eq(count(original.toString('utf8'),pair[0]),1,spec.name+' actual old anchor unique in original');
 }
 const detailPairs=pairs.filter(pair=>pair[0].startsWith('f={did:'));
 eq(detailPairs.length,1,spec.name+' one actual detail constructor/request pair');
 const detail=detailPairs[0];
 const full=['safe','experiment','observed'].map(name=>({name,text:load(spec.name+'-cross-'+name+'.js')}));
 const variants=full.map(v=>({name:v.name,source:extract(v.text,spec,v.name)}));
 eq(count(extract(original.toString('utf8'),spec,'original'),detail[0]),1,spec.name+' actual original full detail functions contain production old detail pair');
 for(const v of variants)eq(count(v.source,detail[v.name==='safe'?0:1]),1,spec.name+' '+v.name+' full detail functions contain the actual generated request pair');
 eq(variants[1].source.replace(detail[1],()=>detail[0]),variants[0].source,spec.name+' entire experiment detail/native functions differ only by actual production detail pair');
 if(!spec.observedDetail)eq(full[2].text,full[1].text,spec.name+' entire observed fixture equals experiment without added detail observer');
 return variants;
}
function runtime(spec,source,config){
 const run=engine.runtime(source,config),c=run.c;
 if(spec.name!=='builtin'){
  // Evaluate every RHS before assigning globals: qe, bt, Et and an have different hot roles.
  Object.assign(c,{ut:c.it,Ne:c.Be,Me:c.Se,Oe:c.Ae,Ye:c.qe,qe:c.He,Pe:c.Ee,Ge:c.Ve,Rt:c.Et,xt:c.Ft,bt:c.yt,Et:c.bt,Gn:c.jn,ve:c.fe,Ce:c.ze,sn:c.an,an:c.en,Kt:c.Gt,_t:c.Lt,re:c.te,hr:c.dr,lr:c.nr,ie:c.ae});
 }
 run.spec=spec;run.device=c[spec.device];run.device.model=SOURCE;
 run.states=spec.state.map(name=>c[name]);
 run.invoke=(trial,route)=>c[spec.entry](trial,route);
 return run;
}
const state=run=>run.states.map(value=>value.current);
function normalize(events){return events.map(e=>e[0]==='request'?[e[0],{...e[1],model:'normalized-model'}]:e)}
function request(run,variant,trial){
 const sent=run.events.filter(e=>e[0]==='request');
 eq(sent.length,1,'one original RPC');
 eq(sent[0][1],{did:'synthetic-device',model:variant==='safe'?SOURCE:TARGET,id:'synthetic-face',isTrial:trial,albumChildId:'synthetic-album',promotionId:'synthetic-promotion'},'strict false and true use target only in production experiment/observed request');
 ok(Object.is(sent[0][1].isTrial,trial),'original isTrial boolean value preserved');
 eq(run.device.model,SOURCE,'device model unchanged');
 if(!run.spec.observedDetail)eq(run.metadata,[],run.spec.name+' original runtime has no added detail observer metadata');
}
function compareRuns(runs,label){
 for(const run of runs.slice(1)){
  eq(normalize(run.events),normalize(runs[0].events),label+' all remaining original events unchanged');
  eq(run.downloads,runs[0].downloads,label+' original selected URL/path/options unchanged');
  eq(state(run),state(runs[0]),label+' busy/license/duration/sign state unchanged');
 }
}
(async()=>{
 const reports=[];
 const cases=[
  ['minus-8',()=>({code:-8})],['minus-17',()=>({code:-17})],
  ['missing-result',()=>({code:0})],['null-result',()=>({code:0,result:null})],
  ['success',()=>engine.normal()],
  ['no-license',()=>engine.normal({result:{downloadInfo:{configFile:'https://synthetic.invalid/normal?synthetic-token',configFileV2:'https://synthetic.invalid/zip?synthetic-token'},license:'',sign:'synthetic-sign'}})],
  ['bad-license',()=>engine.normal({result:{downloadInfo:{configFile:'https://synthetic.invalid/x'},license:'{broken',sign:'synthetic-sign'}})]
 ];
 for(const spec of specs){
 const variants=fixtures(spec),firstScenario=scenarios;
 for(const [name,payload]of cases)for(const trial of [false,true])for(const zip of [false,true])for(const callbackRoute of [false,true]){
  scenarios++;const runs=[];
  for(const v of variants){
   const response=payload(),unchanged=JSON.parse(JSON.stringify(response));
   const run=runtime(spec,v.source,{payload:response,zip,mode:'ok'});
   await run.invoke(trial,callbackRoute);
   request(run,v.name,trial);
   eq(response,unchanged,'server result/code/license/sign never mutated');
   if(name!=='success'&&name!=='no-license'){
    eq(run.downloads,[],'missing result or invalid license never downloads');
    ok(run.events.some(e=>e[0]==='toast'&&e[1]==='dial.detail.toast.downloadFail'),'original failure toast');
    eq(state(run)[0],false,'busy cleared');ok(run.events.some(e=>e[0]==='en'&&e[1]===false),'waiting cleared');
   }
   if(name==='success'||name==='no-license'){
    eq(run.downloads,[{url:unchanged.result.downloadInfo[zip?'configFileV2':'configFile'],localPath:'synthetic-local-path',options:{backgroundTimeout:20000}}],'success reaches original native URL/path/options');
    eq(state(run).slice(1),name==='success'?[unchanged.result.license,12,unchanged.result.sign]:[undefined,undefined,undefined],'original license gates duration/sign assignments');
   }
   if(name==='bad-license')ok(run.errors.some(e=>e&&e.name==='SyntaxError'),'original invalid license parse exception retained');
   if(v.name==='observed'&&spec.observedDetail){
    const rpc=run.metadata.find(m=>m.stage==='DETAIL_RPC_RETURN');ok(rpc,'original response observed');eq(rpc.code,response.code,'server code preserved');
   }
   runs.push(run);
  }
  compareRuns(runs,spec.name+' '+name);
  if(name==='success'){
   const callbackError=new Error('synthetic original file error');
   for(const [callback,args]of [['onProgress',[34]],['onComplete',['synthetic-complete','synthetic-path']],['onError',[callbackError]]]){
    const returns=runs.map(run=>run.callback()[callback](...args));
    eq(returns,[undefined,undefined,undefined],'original native callback returns unchanged');
    compareRuns(runs,spec.name+' callback '+callback);
   }
   for(const run of runs)ok(run.events.some(e=>e[0]===(callbackRoute?'original-complete-a':'original-complete-b')&&e[1]===(callbackRoute?'synthetic-complete':'synthetic-path')),'original completion route preserved');
  }
 }
 for(const trial of [false,true])for(const failure of ['reject','nativeThrow']){
  scenarios++;const originalError=new Error('synthetic original '+failure),runs=[];
  for(const v of variants){
   const run=runtime(spec,v.source,{payload:engine.normal(),[failure]:originalError,mode:'ok'});
   await run.invoke(trial,false);request(run,v.name,trial);
   ok(run.errors.includes(originalError),'original request/native exception object preserved');
   eq(run.downloads.length,failure==='reject'?0:1,'original failure point relative to native call retained');
   runs.push(run);
  }
  compareRuns(runs,spec.name+' '+failure);
 }
 reports.push({variant:spec.name,sha256:spec.sha256,functions:spec.entry+'/'+spec.native,scenarios:scenarios-firstScenario,actualProductionPairs:true,entireFunctionsDifferOnlyByActualPair:true,detailObserver:spec.observedDetail});
 }
 await new Promise(setImmediate);await new Promise(setImmediate);eq(pending,[],'no unhandled model-response rejections');eq(engine.pending,[],'no unhandled bridge rejections');
 const result={passed:true,scenarios,checks:checks+engine.counters().checks,unhandledRejections:0,strictTrialTrueUsesTarget:true,isTrialValuePreserved:true,actualProductionPairs:true,variants:reports,hotObservedMatchesExperiment:true,hotHasNoDetailObserver:true,scope:'Actual builtin full er/tr and hot full or/ir with Java-generated production pairs from safe/experiment/observed pipelines, synthetic responses, mocked native/async runtime; not server or Android evidence'};
 fs.writeFileSync(path.join(V,'model-response-results.json'),JSON.stringify(result,null,2)+'\n');console.log(JSON.stringify(result));
})().catch(e=>{console.error(e);process.exitCode=1});
