const fs = require('fs');
const path = require('path');
const vm = require('vm');
const assert = require('assert');
const FULL = path.join(__dirname, 'full');
const LOGGER = fs.readFileSync(path.join(FULL, 'actual-logger.js'), 'utf8');
let checks = 0, scenarios = 0;
function ok(value, message) { checks++; assert(value, message); }
function eq(a, b, message) { checks++; assert.strictEqual(JSON.stringify(a), JSON.stringify(b), message); }
function extract(name) {
  const full = fs.readFileSync(path.join(FULL, name), 'utf8');
  const begin = full.indexOf('er=(0,v.useMemoizedFn)(function(t,n){');
  const end = full.indexOf('nr=(0,v.useMemoizedFn)', begin);
  ok(begin >= 0 && end > begin, 'actual complete detail er/tr continuation found');
  return full.slice(begin, end);
}
const before = extract('dial-cross-already.js');
const after = extract('dial-cross-observed.js');
const pending = [];
process.on('unhandledRejection', error => pending.push(error));
function runtime(source, config) {
  const events = [], metadata = [], downloads = [], errors = [];
  let callback, bridgeReady = config.mode !== 'late-bridge';
  const c = vm.createContext({ Promise, Error, Math, Date: {now: () => 2000}, Number, Object, JSON });
  Object.assign(c, {
    events, metadata, downloads, errors,
    it: config.online !== false, Be: config.zip === true, Se: 'test',
    Ae: {did: 'synthetic-device', model: 'synthetic-original-model'},
    He: {current: 'synthetic-face'}, Ee: 'synthetic-album',
    Ve: {promotion: {id: 'synthetic-promotion'}}, qe: {fileHash: 'synthetic-hash', fileSize: 123},
    Et: {current: true}, Ft: {current: undefined}, yt: {current: undefined}, bt: {current: undefined},
    jn: {current: 1000},
    v: {useMemoizedFn: fn => fn},
    p: {default: {trans: key => key}},
    ze: {show: value => events.push(['toast', value.title])},
    an: value => events.push(['an', value]), en: value => events.push(['en', value]),
    Gt: value => events.push(['progress', value]),
    Lt: {getFilePath: (...args) => { events.push(['path', ...args]); return 'synthetic-local-path'; }},
    te: {FaceProgressDialogState: {downloading: 'downloading'}},
    dr: value => events.push(['original-complete-a', value]),
    nr: value => events.push(['original-complete-b', value]),
    D: {matchDownloadTimeout: size => { events.push(['timeout', size]); return 20000; }},
    E: {RRLog: {info: (...args) => events.push(['info', ...args]), error: (...args) => {events.push(['error', ...args]); errors.push(args[args.length - 1]);}}},
    ae: {trackInstall: (...args) => events.push(['track', ...args])},
    h: {requestDownload: args => {
      events.push(['request', args]);
      if (config.reject) return Promise.reject(config.reject);
      return Promise.resolve(config.payload);
    }},
    s: {default: {startDownload: (url, localPath, options, callbacks) => {
      events.push(['native', url, localPath, options]);
      downloads.push({url, localPath, options}); callback = callbacks;
      if (config.nativeThrow) throw config.nativeThrow;
      return config.nativeReturn;
    }}},
    r: id => {
      if (config.mode === 'require-throw') throw new Error('synthetic unavailable registry');
      ok(id === 25, 'existing registry25 only');
      return {get(name) {
        ok(name === 'RNFSManager', 'existing RNFS manager only');
        if (!bridgeReady || config.mode === 'unavailable') return null;
        return {exists(value) {
          if (config.mode === 'exists-throw') throw new Error('synthetic exists error');
          ok(value.startsWith('/__mi_fitness_biz69__/'), 'raw metadata prefix');
          const record = JSON.parse(value.slice('/__mi_fitness_biz69__/'.length));
          eq(Object.keys(record).sort(), ['stage','kind','code','hasResult','hasUrl','hasLicense','hasDownloadInfo','hasConfigFile','hasConfigFileV2'].sort(), 'nine metadata fields only');
          for (const secret of ['synthetic-device','synthetic-face','synthetic-album','synthetic-promotion','synthetic-token','synthetic-license','https://synthetic.invalid/'])
            ok(!value.includes(secret), 'no request or response content in metadata');
          metadata.push(record);
          return config.mode === 'reject-bridge' ? Promise.reject(new Error('synthetic bridge rejection')) : Promise.resolve(false);
        }};
      }};
    }
  });
  c.fe = () => ({
    awrap: value => ({awaited: value}),
    async: async (fn, a, b, locations) => {
      eq(locations, [[8,22]], 'actual original catch interval retained');
      let done = false, caught;
      const state = {next: 0, prev: 0, sent: undefined, stop() {done = true;}, abrupt(kind, value) {done = true; return value;}, catch(location) {eq(location, 8, 'original catch entry'); return caught;}};
      for (let steps = 0; steps < 20 && !done; steps++) {
        try {
          const value = fn(state);
          if (value && Object.prototype.hasOwnProperty.call(value, 'awaited')) state.sent = await value.awaited;
          else if (done) return value;
        } catch(error) {
          if (state.prev >= 8 && state.prev < 22) { caught = error; state.next = 22; }
          else throw error;
        }
      }
      ok(done, 'actual detail continuation terminated');
    }
  });
  vm.runInContext(LOGGER, c);
  if (config.mode === 'logger-missing') c.__mi_fitness_biz69__ = undefined;
  if (config.mode === 'logger-throw') c.__mi_fitness_biz69__ = () => { throw new Error('synthetic overwritten logger'); };
  vm.runInContext('var ' + source + ' detailReady=true;', c);
  return {c, events, metadata, downloads, errors, callback: () => callback, ready: () => {bridgeReady = true;}};
}
function normal(payload = {}) {
  return {code: 0, result: {downloadInfo: {configFile: 'https://synthetic.invalid/normal?synthetic-token', configFileV2: 'https://synthetic.invalid/zip?synthetic-token'}, license: '{"trial_duration":12,"synthetic-license":true}', sign: 'synthetic-sign'}, ...payload};
}
async function compare(config, expectedStages) {
  scenarios++;
  const a = runtime(before, config), b = runtime(after, config);
  const av = await a.c.er(false, config.callbackRoute === true);
  const bv = await b.c.er(false, config.callbackRoute === true);
  eq(bv, av, 'original completion return unchanged');
  eq(b.events, a.events, 'all original request, native, toast, assignment effects unchanged');
  eq(b.downloads, a.downloads, 'original selected URL/path/options unchanged');
  eq([b.c.Et.current,b.c.Ft.current,b.c.yt.current,b.c.bt.current], [a.c.Et.current,a.c.Ft.current,a.c.yt.current,a.c.bt.current], 'original flags/license/duration/sign unchanged');
  if (config.reject) ok(b.errors.includes(config.reject), 'original request rejection identity retained');
  if (config.nativeThrow) ok(b.errors.includes(config.nativeThrow), 'original native exception identity retained');
  if (expectedStages) eq(b.metadata.map(x => x.stage), expectedStages, 'actual detail stages');
  if (a.callback()) {
    for (const [name,args] of [['onProgress',[34]],['onComplete',['synthetic-complete','synthetic-path']],['onError',[new Error('synthetic file error')]]]) {
      eq(b.callback()[name](...args), a.callback()[name](...args), 'callback return unchanged');
      eq(b.events, a.events, 'original callback effects unchanged '+name);
    }
    if (config.mode === 'ok') {
      ok(b.metadata.some(x => x.stage === 'DETAIL_FILE_OK'), 'native complete observed');
      ok(b.metadata.some(x => x.stage === 'DETAIL_FILE_ERROR'), 'native error observed');
    }
  }
  return b;
}
(async () => {
  const success = ['DETAIL_ENTER','DETAIL_RPC_RETURN','DETAIL_RESULT','DETAIL_URL','DETAIL_LICENSE_BEGIN','DETAIL_LICENSE_OK','DETAIL_FILE_START'];
  for (const mode of ['ok','unavailable','require-throw','exists-throw','reject-bridge','logger-missing','logger-throw']) {
    for (const zip of [false,true]) for (const callbackRoute of [false,true])
      await compare({payload: normal(), zip, callbackRoute, mode}, mode === 'ok' || mode === 'reject-bridge' ? success : []);
    await compare({payload: normal(), online: false, mode}, mode === 'ok' || mode === 'reject-bridge' ? ['DETAIL_ENTER','DETAIL_OFFLINE'] : []);
    const returned = ['DETAIL_ENTER','DETAIL_RPC_RETURN','DETAIL_RESULT'];
    const invalid = [
      [{code:4}, [...returned,'DETAIL_RPC_EXCEPTION']],
      [{code:0,result:null}, [...returned,'DETAIL_RPC_EXCEPTION']],
      [normal({result:{}}), [...returned,'DETAIL_RPC_EXCEPTION']],
      [normal({result:{downloadInfo:{configFile:''},license:''}}), [...returned,'DETAIL_URL','DETAIL_FILE_START']],
      [normal({result:{downloadInfo:{configFile:'https://synthetic.invalid/x'},license:'{broken'}}), [...returned,'DETAIL_URL','DETAIL_LICENSE_BEGIN','DETAIL_RPC_EXCEPTION']]
    ];
    const emitting = mode === 'ok' || mode === 'reject-bridge';
    for (const [payload, stages] of invalid) {
      const observed = await compare({payload, mode}, emitting ? stages : []);
      if (emitting) {
        const rpc = observed.metadata.find(x=>x.stage==='DETAIL_RPC_RETURN');
        eq(rpc.code,payload.code,'actual returned business code preserved');
        const result = observed.metadata.find(x=>x.stage==='DETAIL_RESULT');
        eq(result.hasResult,payload.result!=null,'actual result presence classified');
        if(stages.includes('DETAIL_URL'))eq(observed.metadata.find(x=>x.stage==='DETAIL_URL').hasUrl,Boolean(payload.result.downloadInfo.configFile),'only selected original URL presence observed');
      }
    }
    await compare({payload: normal(), reject: new Error('synthetic request failure'), mode}, emitting ? ['DETAIL_ENTER','DETAIL_RPC_EXCEPTION'] : []);
    await compare({payload: normal(), nativeThrow: new Error('synthetic native failure'), mode}, emitting ? [...success,'DETAIL_RPC_EXCEPTION'] : []);
  }
  const late = runtime(after, {payload:normal(), mode:'late-bridge'});
  for(let i=0;i<12;i++) await late.c.er(false,false);
  eq(late.metadata.length, 0, 'unavailable bridge produces no events');
  late.ready();
  await late.c.er(false,false);
  eq(late.metadata.map(x=>x.stage), success, 'late bridge still has full stage budget');
  const budget = runtime(after, {payload:normal(), mode:'ok'});
  for(let i=0;i<20;i++) await budget.c.er(false,false);
  eq(budget.metadata.length, 8 * success.length, 'actual repeated detail flow obeys per-stage limit8');
  for(const stage of success) eq(budget.metadata.filter(x=>x.stage===stage).length,8,'stage limit preserved');
  await new Promise(resolve=>setImmediate(resolve));
  eq(pending, [], 'observer bridge rejections are handled');
  const result = {passed:true,scenarios,checks,scope:'actual full detail er/tr continuation with mocked native/async runtime; not Android/server verification'};
  fs.writeFileSync(path.join(__dirname,'local-flow-results.json'),JSON.stringify(result,null,2)+'\n');
  console.log(JSON.stringify(result));
})().catch(error=>{console.error(error);process.exitCode=1;});
