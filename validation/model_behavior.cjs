'use strict';
// Offline only: executes extracted request expressions inside node:vm.
// This script opens local fixtures and writes only model-behavior-results.json.
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const crypto = require('node:crypto');
const assert = require('node:assert/strict');
const FULL = path.join(__dirname, 'full-model');
const ROOT = path.resolve(__dirname, '../../..');
const OUTPUT = path.join(__dirname, 'model-behavior-results.json');
const SOURCE = 'source.model', TARGET = 'target.model';
const FIELDS = ['did','model','id','isTrial','albumChildId','promotionId'];
const SPECS = [
  { name:'builtin', file:'downloads/download-only-js/builtin-dial-359002.js', sha:'c9e15cb4bff283f3fd0da5ecda2593adeb8c1cd259bd6afff28f2d064405a153', signModule:'di-186' },
  { name:'hot', file:'downloads/mi-fitness-build/dial-current.js', sha:'3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96', signModule:'di-187' },
  { name:'builtin361', file:'downloads/download-only-js/builtin-dial-361000.js', sha:'5df3b5c03cec799ff9d42c789659a2f4e6445828338a70ffb5f5122aa881b622', signModule:'di-186' }
];
let checks = 0, scenarios = 0;
const summaries = [];
function ok(value, message) { checks++; assert.ok(value, message); }
function same(a, b, message) { checks++; assert.ok(Object.is(a,b), message); }
function deep(a, b, message) { checks++; assert.deepEqual(a,b,message); }
function count(text, needle) { assert.ok(needle.length); return text.split(needle).length-1; }
function load(name) { return fs.readFileSync(path.join(FULL,name),'utf8'); }
function sameFields(a,b,except,label) {
  deep(Object.keys(a).sort(), FIELDS.slice().sort(), label+' exact own keys');
  deep(Object.keys(b).sort(), FIELDS.slice().sort(), label+' baseline own keys');
  for (const key of FIELDS) if (key !== except) same(a[key],b[key],label+' '+key+' preserved by identity/value');
}
function describePair(pair, variant) {
  ok(Array.isArray(pair) && pair.length===2 && pair.every(x=>typeof x==='string'), variant+' actual [old,new] pair');
  const [before,after]=pair;
  ok(before!==after,variant+' cross pair changes text');
  const stream=before.includes('h={did:this.did,model:this.model,id:t.id,isTrial:n,');
  const kind=stream?'stream':'detail';
  ok(stream || /^f=\{did:/.test(before),variant+' recognized complete constructor');
  const objectEnd=before.indexOf('},'+(stream?'T':'R')+'.next=');
  ok(objectEnd>0,variant+' constructor end and async label found');
  const originalObject=before.slice(2,objectEnd+1);
  ok(originalObject.startsWith('{')&&originalObject.endsWith('}'),variant+' original object literal');
  same(count(after,originalObject),1,variant+' original constructor retained exactly for shallow-copy test');
  const device=stream?null:(before.includes('null==Ae?')?'Ae':before.includes('null==Oe?')?'Oe':null);
  ok(stream || device!==null,variant+' recognized deviceInfo binding');
  return {before,after,kind,stream,device,originalObject,payload:stream?'h':'f',state:stream?'T':'R',next:stream?6:12};
}
function run(anchor, info, config) {
  const getters={}, setters=[], originals=[], payloads=[], wrappers=[];
  const backing={};
  const sentinelError={syntheticGetterError:true,at:config.throwAt};
  const response={syntheticResponse:true,code:-8};
  function getter(object,key,value,label) {
    backing[label]=value;
    Object.defineProperty(object,key,{enumerable:true,configurable:true,
      get(){ getters[label]=(getters[label]||0)+1; if(config.throwAt===label)throw sentinelError; return backing[label]; },
      set(next){setters.push(label);backing[label]=next;}
    });
  }
  const defaultFields={did:'synthetic.did',id:'synthetic.id',albumChildId:'synthetic.album',promotionId:'synthetic.promotion'};
  const values=config.values || defaultFields;
  const manager={}, device={}, face={}, promotion={}, route={};
  getter(manager,'did',values.did,'manager.did');
  getter(manager,'model',config.model,'manager.model');
  getter(manager,'faceId',values.albumChildId,'manager.faceId');
  getter(device,'did',values.did,'device.did');
  getter(device,'model',config.model,'device.model');
  getter(face,'id',values.id,'face.id');
  getter(promotion,'id',values.promotionId,'promotion.id');
  getter(face,'promotion',config.missingPromotion?undefined:promotion,'face.promotion');
  getter(route,'current',values.id,'route.current');
  const managerDescriptors=Object.getOwnPropertyDescriptors(manager);
  const deviceDescriptors=Object.getOwnPropertyDescriptors(device);
  const initialBacking={...backing};
  const request = value => { payloads.push(value); return response; };
  const runtime = () => ({awrap(value){wrappers.push(value);return {awaited:value};}});
  const context={Object,Number,JSON,Promise,Error,
    t:info.stream?face:config.trial,n:info.stream?config.trial:false,
    T:{next:0},R:{next:0},G:runtime,fe:runtime,ve:runtime,
    __manager:manager,
    __capture(value){originals.push({object:value,keys:Object.keys(value),values:{...value}});return value;}
  };
  if(info.stream)context.u={requestDownload:request};
  else {
    context.h={requestDownload:request};
    context[info.device]=device;
    context[info.device==='Ae'?'He':'qe']=route;
    context[info.device==='Ae'?'Ee':'Pe']=values.albumChildId;
    context[info.device==='Ae'?'Ve':'Ge']=face;
  }
  same(count(anchor,info.originalObject),1,'exact original constructor appears once before instrumentation');
  const instrumented=anchor.replace(info.originalObject,()=> '__capture('+info.originalObject+')');
  let error;
  try { vm.runInNewContext('(function(){'+instrumented+'}).call(__manager)',context,{timeout:1000}); }
  catch(e){error=e;}
  deep(setters,[],'manager/deviceInfo/original inputs never assigned');
  deep(backing,initialBacking,'manager/deviceInfo/original source state unchanged');
  deep(Object.getOwnPropertyDescriptors(manager),managerDescriptors,'manager descriptors unchanged');
  deep(Object.getOwnPropertyDescriptors(device),deviceDescriptors,'deviceInfo descriptors unchanged');
  return {error,sentinelError,getters,payloads,originals,wrappers,response,next:context[info.state].next};
}
function compare(info,config,label) {
  scenarios++;
  const before=run(info.before,info,config), after=run(info.after,info,config);
  deep(after.getters,before.getters,label+' original getter evaluation counts/order-independent totals');
  if(config.throwAt) {
    same(before.error,before.sentinelError,label+' baseline propagates original getter exception');
    same(after.error,after.sentinelError,label+' experiment propagates original getter exception');
    same(before.payloads.length,0,label+' baseline no request after getter failure');
    same(after.payloads.length,0,label+' experiment no request after getter failure');
    same(after.next,before.next,label+' original async label unchanged on constructor throw');
    return;
  }
  same(before.error,undefined,label+' baseline executes');
  same(after.error,undefined,label+' experiment executes'+(after.error?': '+after.error.stack:''));
  for(const [name,result]of [['before',before],['after',after]]) {
    same(result.originals.length,1,label+' '+name+' constructs one original payload');
    same(result.payloads.length,1,label+' '+name+' performs exactly one request');
    same(result.wrappers.length,1,label+' '+name+' calls original awrap exactly once');
    same(result.wrappers[0],result.response,label+' '+name+' passes original response identity to awrap');
    same(result.next,info.next,label+' '+name+' preserves asyncnext label '+info.next);
    const original=result.originals[0];
    deep(Object.keys(original.object),original.keys,label+' '+name+' original payload keys unchanged');
    for(const key of FIELDS) same(original.object[key],original.values[key],label+' '+name+' original payload '+key+' never mutated');
  }
  const oldPayload=before.payloads[0], newPayload=after.payloads[0];
  const changes=oldPayload.model===SOURCE && (config.trial===false || config.trial===true);
  sameFields(newPayload,oldPayload,'model',label);
  same(newPayload.model,changes?TARGET:oldPayload.model,label+' only strict false/true + source changes model');
  same(before.payloads[0],before.originals[0].object,label+' original passes constructed object directly');
  same(after.payloads[0]===after.originals[0].object,!changes,label+' shallow copy only on model change; otherwise original payload identity');
  if(changes) {
    same(after.originals[0].object.model,SOURCE,label+' shallow-copy source model remains source');
    for(const key of FIELDS)if(key!=='model')same(newPayload[key],after.originals[0].object[key],label+' shallow-copy keeps '+key+' identity');
  }
}
function main() {
  for(const spec of SPECS) {
    const originalPath=process.argv[spec.name==='builtin'?2:spec.name==='hot'?3:4]?path.resolve(process.argv[spec.name==='builtin'?2:spec.name==='hot'?3:4]):path.join(ROOT,spec.file);
    const original=fs.readFileSync(originalPath,'utf8');
    same(crypto.createHash('sha256').update(fs.readFileSync(originalPath)).digest('hex'),spec.sha,spec.name+' original exact SHA');
    const signLines=original.split(/\r?\n/).filter(line=>line.includes('},"'+spec.signModule+'",['));
    same(signLines.length,1,spec.name+' one complete signWatchFace module');
    const signLine=signLines[0];
    ok(signLine.includes('signWatchFace:function'),spec.name+' original signWatchFace function present');
    const pairs=JSON.parse(load(spec.name+'-pairs.json'));
    ok(Array.isArray(pairs)&&pairs.length===2,spec.name+' exactly two actual production replacement pairs');
    const infos=pairs.map(pair=>describePair(pair,spec.name));
    deep(infos.map(x=>x.kind).sort(),['detail','stream'],spec.name+' one stream + one detail pair');
    const full={};
    for(const mode of ['cross','same'])for(const stage of ['safe','experiment','observed']) {
      const name=spec.name+'-'+mode+'-'+stage+'.js';
      full[mode+'-'+stage]=load(name);
      same(count(full[mode+'-'+stage],signLine),1,name+' complete signWatchFace module byte-preserved');
      same(count(full[mode+'-'+stage],'__MI_FITNESS_DOWNLOAD_MODEL70_V1__'),0,name+' previous model marker absent');
      same(count(full[mode+'-'+stage],'MODELTEST71'),0,name+' compile-time test records absent from runtime JS');
      same(count(full[mode+'-'+stage],'__MI_FITNESS_DOWNLOAD_MODEL72_V1__'),mode==='cross'&&stage!=='safe'?1:0,name+' model marker only on cross-model experiment/observed');
    }
    same(full['same-experiment'],full['same-safe'],spec.name+' same-model experiment equals safe full file');
    let expected=full['cross-safe'];
    for(const info of infos) {
      same(count(original,info.before),1,spec.name+' '+info.kind+' old anchor unique in original');
      same(count(expected,info.before),1,spec.name+' '+info.kind+' old anchor unique in safe/transitional file');
      same(count(signLine,info.before),0,spec.name+' '+info.kind+' does not match signWatchFace four-key call');
      same(count(signLine,info.after),0,spec.name+' '+info.kind+' experiment anchor absent from signWatchFace');
      expected=expected.replace(info.before,()=>info.after);
      same(count(full['cross-experiment'],info.after),1,spec.name+' '+info.kind+' new anchor unique in experiment');
      same(count(full['cross-observed'],info.after),1,spec.name+' '+info.kind+' actual request preserved through observer');
      same(count(full['same-safe'],info.before),1,spec.name+' '+info.kind+' same-model safe retains original request');
      same(count(full['same-experiment'],info.before),1,spec.name+' '+info.kind+' same-model experiment retains original request');
      same(count(full['same-observed'],info.before),1,spec.name+' '+info.kind+' same-model observed retains original request');
    }
    const modelMarker='\n/*__MI_FITNESS_DOWNLOAD_MODEL72_V1__*/\n';
    same(count(expected,'/*__MI_FITNESS_DOWNLOAD_MODEL72_V1__*/'),0,spec.name+' safe/two-pair baseline has no experiment marker');
    same(count(full['cross-experiment'],'/*__MI_FITNESS_DOWNLOAD_MODEL72_V1__*/'),1,spec.name+' cross experiment has exactly one model marker');
    same(full['cross-experiment'],expected+modelMarker,spec.name+' cross full file differs from safe by exactly two actual pairs plus one appended marker');
    const fieldCases=[
      ['strings',null],
      ['undefined',{did:undefined,id:undefined,albumChildId:undefined,promotionId:undefined}],
      ['null',{did:null,id:null,albumChildId:null,promotionId:null}],
      ['zero',{did:0,id:0,albumChildId:0,promotionId:0}],
      ['false',{did:false,id:false,albumChildId:false,promotionId:false}],
      ['references',{did:{tag:'did'},id:{tag:'id'},albumChildId:{tag:'album'},promotionId:{tag:'promotion'}}]
    ];
    const models=[SOURCE,TARGET,'other.model',null,undefined];
    const trials=[false,true,undefined,null,0,1,'false','true',new Boolean(false)];
    const start=scenarios;
    for(const info of infos) {
      for(const model of models)for(const trial of trials)for(const [fieldName,values]of fieldCases)
        compare(info,{model,trial,values},spec.name+'/'+info.kind+'/'+String(model)+'/'+typeof trial+':'+String(trial)+'/'+fieldName);
      const throwing=info.stream?['manager.did','manager.model','face.id','manager.faceId','face.promotion','promotion.id']:['device.did','device.model','route.current','face.promotion','promotion.id'];
      for(const trial of [false,true]) {
        compare(info,{model:SOURCE,trial,missingPromotion:true},spec.name+'/'+info.kind+'/'+trial+'/missing-promotion');
        for(const throwAt of throwing)compare(info,{model:SOURCE,trial,throwAt},spec.name+'/'+info.kind+'/'+trial+'/throw/'+throwAt);
      }
    }
    summaries.push({variant:spec.name,sha256:spec.sha,scenarios:scenarios-start,fullFileCrossExactlyTwoPairs:true,sameModelUnchanged:true,signWatchFaceCompleteModuleUnchanged:true,observedRetainsRequests:true});
  }
  return {passed:true,checks,scenarios,source:SOURCE,target:TARGET,modelCases:5,isTrialCases:9,fieldCases:6,variants:summaries,scope:'Actual local constructor+requestDownload replacement pairs; full-file preservation checks; simulated request and awrap only.',deviceVerification:false,networkRequests:0};
}
try {
  const result=main();
  fs.writeFileSync(OUTPUT,JSON.stringify(result,null,2)+'\n');
  console.log('MODEL BEHAVIOR PASS scenarios='+scenarios+' checks='+checks+' result='+OUTPUT);
} catch(error) {
  fs.writeFileSync(OUTPUT,JSON.stringify({passed:false,checks,scenarios,error:String(error&&error.stack||error),variants:summaries,deviceVerification:false,networkRequests:0},null,2)+'\n');
  console.error(error&&error.stack||error);
  process.exitCode=1;
}
