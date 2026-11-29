'use strict';
// Run against the actual expression emitted by VerifyJsPatch, never an independently copied hook.
const assert = require('node:assert/strict');
const fs = require('node:fs');
if (process.argv.length !== 3) throw Error('Usage: node verify-js-expression.cjs expression-file');
const expression = fs.readFileSync(process.argv[2], 'utf8');
const apply = new Function('C', '_', 'return ' + expression);
let checks = 0;
const request = (url, method = 'get', hostType = 'Watch') => ({url, method, options: {hostType}});
const routes = JSON.parse(fs.readFileSync(process.argv[2] + '.routes.json', 'utf8'));
assert.equal(new Set(routes).size, routes.length);
const expectedRoutes = JSON.parse(fs.readFileSync(require('node:path').join(__dirname, 'verified-catalog-routes.json'), 'utf8')).routes;
assert.deepEqual([...routes].sort(), [...expectedRoutes].sort());
for (const path of routes) {
  for (const method of ['get', 'GET', 'post', 'POST']) {
    const metadata = { untouched: true };
    const original = Object.freeze({ model: 'model.source', firmwareVersion: 'real.firmware',
      firmware_version: 'legacy.firmware', country: 'CN', supportImageSegment: true,
      did: 'fixture-device', page: 2, size: 21, apiVersion: '1.0', routeType: 'recommend',
      exposureIds: Object.freeze(['face-1']), metadata });
    const result = apply(original, request(path, method));
    assert.notEqual(result, original);
    assert.equal(result.model, 'model.target');
    assert.equal(original.model, 'model.source');
    assert.equal(result.firmwareVersion, 'real.firmware');
    assert.equal(result.metadata, metadata);
    assert.deepEqual(result, { ...original, model: 'model.target' });
    assert.equal(result.exposureIds, original.exposureIds);
    checks++;
  }
}
for (const req of [
  request('/ops/v1/mall/watchface/detail'),
  request('/ops/v1/paidwatchface/download'),
  request('/ops/v1/paidwatchface/check'),
  request('/ops/v1/paidwatchface/user/list'),
  request('/ops/v1/mall/watchface/index?x=1'),
  request('/ops/v1/mall/watchface/index/extra'),
  request('https://watch.iot.mi.com/ops/v1/mall/watchface/index'),
  request('/ops/v1/mall/watchface/index', 'delete'),
  request('/ops/v1/mall/watchface/index', 'get', 'watch'),
  {url: '/ops/v1/mall/watchface/index', method: 'get'},
  {url: '/ops/v1/mall/watchface/index', options: {hostType: 'Watch'}},
]) {
  const original = { model: 'model.source' };
  assert.equal(apply(original, req), original);
  checks++;
}
const valid = request('/ops/v1/mall/watchface/index');
for (const data of [null, undefined, [], 'model.source', {model: 'other'},
  Object.create({model: 'model.source'}), {model: 'model.source.extra'}]) {
  assert.equal(apply(data, valid), data);
  checks++;
}
const messages = [];
const applyWithLog = new Function('C', '_', 'nativeLoggingHook', 'return ' + expression);
const payload = { model: 'model.source', account: 'fixture-do-not-log' };
const record = (...args) => messages.push(args);
assert.equal(applyWithLog(payload, valid, record).model, 'model.target');
assert.equal(applyWithLog(payload, request('/ops/v1/mall/watchface/detail'), record), payload);
assert.deepEqual(messages, [['MiFitnessCatalogModel: JS catalog model replaced: ' + valid.url, 1]]);
assert.equal(applyWithLog(payload, valid, () => { throw new Error('log failed'); }).model, 'model.target');
checks += 3;
console.log(`JS expression behavior passed: ${checks} cases`);
