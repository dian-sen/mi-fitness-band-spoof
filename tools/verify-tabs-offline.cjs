'use strict';
// Execute the unmodified useTabs module from each complete fixture with controlled external I/O.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const crypto = require('node:crypto');
if (process.argv.length !== 5) throw Error('Usage: node verify-tabs-offline.cjs original patched-a patched-b');
const scripts = process.argv.slice(2).map(p => fs.readFileSync(p, 'utf8'));
assert.equal(crypto.createHash('sha256').update(scripts[0]).digest('hex'),
  '3c9d66da69a54db03a6d54a9b335a7a49b6543dac75ec3e0e3d7afde4019cf96');
const source = 'model.source';
const storage = new Map();
const reads = [], writes = [], requests = [];
const copy = x => x === undefined ? undefined : JSON.parse(JSON.stringify(x));
let checks = 0;
function loadTabs(script, {target, model = source, network = false, region = 'CN', failRequest = false}) {
  const needle = script.indexOf('e.useTabs=function()');
  assert.ok(needle >= 0);
  const begin = script.lastIndexOf('__d(function', needle);
  const next = script.indexOf('\n__d(function', needle);
  let moduleFactory, dependencyIds;
  vm.runInNewContext(script.slice(begin, next === -1 ? script.length : next), {
    __d(factory, name, deps) { assert.equal(name, 'di-1023'); moduleFactory = factory; dependencyIds = deps; }
  }, {timeout: 5000});
  assert.equal(dependencyIds.length, 12);
  const cells = [], effectCells = [], effects = [];
  let cursor = 0, effectCursor = 0, dirty = false;
  const same = (a, b) => !!a && a.length === b.length && a.every((x, i) => Object.is(x, b[i]));
  const hooks = {
    useState(initial) {
      const at = cursor++;
      if (!cells[at]) cells[at] = {value: typeof initial === 'function' ? initial() : initial};
      return [cells[at].value, value => { cells[at].value = typeof value === 'function' ? value(cells[at].value) : value; dirty = true; }];
    },
    useRef() { const at = cursor++; if (!cells[at]) cells[at] = {}; return cells[at]; },
    useCallback(fn, deps) {
      const at = cursor++;
      if (!cells[at] || !same(cells[at].deps, deps)) cells[at] = {fn, deps};
      return cells[at].fn;
    },
    useEffect(fn, deps) {
      const at = effectCursor++;
      if (!effectCells[at] || !same(effectCells[at], deps)) { effects.push(fn); effectCells[at] = deps; }
    }
  };
  const dependencies = [
    value => value && value.__esModule ? value : {default: value},
    (o, k, v) => { o[k] = v; return o; },
    value => value,
    hooks,
    {getTabNavigateApi: async payload => {
      requests.push(copy(payload));
      if (failRequest) throw Error('offline fixture network failure');
      const effective = target && payload.model === source ? target : payload.model;
      return [{title: effective, key: 'recommend', redPoint: true}];
    }},
    {CommonBridge: {currentRegion: callback => callback(region)}},
    {useDeviceInfo: () => ({deviceInfo: {model, did: 'fixture-device'}, deviceInfoLoading: false})},
    {getEnterFaceMarketTime: async () => undefined},
    {RRLog: {info() {}, debug() {}}},
    {Storage: {
      getValue: async key => { reads.push(key); return copy(storage.get(key)); },
      setValue: (key, value) => { writes.push(key); storage.set(key, copy(value)); }
    }},
    {useNetworkInfo: () => ({isNetworkAvailable: network})},
    {MAEKET_TAB_API_VERSION: '1.0'}
  ];
  const exports = {};
  const requireDependency = id => dependencies[dependencyIds.indexOf(id)];
  moduleFactory({}, requireDependency, null, null, {}, exports, dependencyIds);
  let result;
  async function settle() {
    for (let pass = 0; pass < 12; pass++) {
      cursor = 0; effectCursor = 0; dirty = false;
      result = exports.useTabs();
      while (effects.length) effects.shift()();
      for (let tick = 0; tick < 20; tick++) await Promise.resolve();
      if (!dirty && !effects.length) return result;
    }
    throw Error('Fixture did not settle');
  }
  return {settle, clear: async () => { result.clearTabRedPoint('recommend'); return settle(); }};
}
const title = result => result.tabList && result.tabList[0] && result.tabList[0].title;
(async () => {
  // Seed original cache; patched models must never consume or overwrite it.
  const genuine = await loadTabs(scripts[0], {network: true}).settle();
  assert.equal(title(genuine), source); checks++;
  const originalCache = copy(storage.get('DIAL_TABS'));
  const coldA = await loadTabs(scripts[1], {target: 'model.target', network: false}).settle();
  assert.deepEqual(Array.from(coldA.tabList), []); checks++;
  const a = loadTabs(scripts[1], {target: 'model.target', network: true});
  assert.equal(title(await a.settle()), 'model.target'); checks++;
  assert.equal(title(await loadTabs(scripts[1], {target: 'model.target', network: false}).settle()), 'model.target'); checks++;
  assert.equal(title(await loadTabs(scripts[1], {target: 'model.target', network: true, failRequest: true}).settle()), 'model.target'); checks++;
  // Different target pair starts empty offline, then only uses its own successful cache.
  assert.deepEqual(Array.from((await loadTabs(scripts[2], {target: 'model.other', network: false}).settle()).tabList), []); checks++;
  assert.equal(title(await loadTabs(scripts[2], {target: 'model.other', network: true}).settle()), 'model.other'); checks++;
  assert.equal(title(await loadTabs(scripts[2], {target: 'model.other', network: false}).settle()), 'model.other'); checks++;
  assert.equal(title(await loadTabs(scripts[1], {target: 'model.target', network: false}).settle()), 'model.target'); checks++;
  // Another actual model cannot read the source model's tabs through the same module policy.
  assert.deepEqual(Array.from((await loadTabs(scripts[1], {target: 'model.target', model: 'device.other', network: false}).settle()).tabList), []); checks++;
  assert.equal(title(await loadTabs(scripts[1], {target: 'model.target', model: 'device.other', network: true}).settle()), 'device.other'); checks++;
  // Red-point clearing must write the same namespaced key, not DIAL_TABS.
  const cleared = await a.clear();
  assert.equal(cleared.tabList[0].redPoint, false); checks++;
  assert.equal((await loadTabs(scripts[1], {target: 'model.target', network: false}).settle()).tabList[0].redPoint, false); checks++;
  assert.deepEqual(storage.get('DIAL_TABS'), originalCache); checks++;
  assert.equal(title(await loadTabs(scripts[0], {network: false}).settle()), source); checks++;
  // Simulate cache eviction, preserving genuine data.
  for (const key of storage.keys()) if (key.startsWith('DIAL_TABS__mfc_')) storage.delete(key);
  assert.deepEqual(Array.from((await loadTabs(scripts[1], {target: 'model.target', network: false}).settle()).tabList), []); checks++;
  assert.equal(title(await loadTabs(scripts[0], {network: false}).settle()), source); checks++;
  assert.ok(writes.every(key => key === 'DIAL_TABS' || key.startsWith('DIAL_TABS__mfc_'))); checks++;
  assert.ok(requests.every(req => req.country === 'CN' && req.apiVersion === '1.0')); checks++;
  console.log(`Full useTabs offline simulation passed: ${checks} scenarios; ${reads.length} reads, ${writes.length} writes, ${requests.length} simulated requests.`);
})().catch(error => { console.error(error); process.exitCode = 1; });
