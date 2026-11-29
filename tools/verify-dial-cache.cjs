'use strict';
const assert = require('node:assert/strict');
const fs = require('node:fs');
if (process.argv.length !== 4) throw new Error('Usage: node verify-dial-cache.cjs original patched');
const original = fs.readFileSync(process.argv[2], 'utf8');
const patched = fs.readFileSync(process.argv[3], 'utf8');
function keyFunction(script, name) {
  const matches = [...script.matchAll(new RegExp(name + ':(function\\([tn]\\)\\{return[^}]+\\})', 'g'))];
  assert.equal(matches.length, 1);
  return new Function('t', 'return (' + matches[0][1] + ');')('recommend');
}
const suffix = '__mfc_model.source__model.target';
let cases = 0;
for (const name of ['OPERATION_STATS', 'WATCHFACE_RESPONSE_SETS']) {
  const plain = keyFunction(original, name);
  const isolated = keyFunction(patched, name);
  for (const id of ['device-a', 'device-b', '']) {
    assert.equal(isolated(id), plain(id) + suffix);
    assert.notEqual(isolated(id), plain(id));
    cases++;
  }
}
// Owned faces use the same original key function: no account/list cache is rewritten.
assert.equal(keyFunction(patched, 'MY_WATCHFACE_LIST')('device-a'), keyFunction(original, 'MY_WATCHFACE_LIST')('device-a'));
cases++;
function firstArgument(start) {
  let depth = 0, quote = '', end = start;
  for (; end < patched.length; end++) {
    const c = patched[end];
    if (quote) { if (c === '\\') end++; else if (c === quote) quote = ''; continue; }
    if (c === '"' || c === "'") { quote = c; continue; }
    if (c === '(') depth++;
    if (c === ')') { if (depth === 0) break; depth--; }
    if (c === ',' && depth === 0) break;
  }
  return patched.slice(start, end);
}
const tabExpressions = [...patched.matchAll(/p\.Storage\.(?:getValue|setValue)\(\/\*__MI_FITNESS_CATALOG_CACHE_V1__\*\//g)]
  .map(x => firstArgument(x.index + x[0].indexOf('(') + 1));
assert.equal(tabExpressions.length, 3);
assert.equal(new Set(tabExpressions).size, 1);
const tabs = new Function('j', 'return ' + tabExpressions[0]);
for (const model of ['model.source', 'other', '']) {
  assert.equal(tabs({model}), 'DIAL_TABS' + suffix + '__' + model);
  cases++;
}
assert.equal(tabs(null), 'DIAL_TABS' + suffix + '__unknown');
cases++;
// No route, network, install or original list behavior can change through a cache-only patch.
assert.deepEqual(patched.match(/"\/ops\/v1\/[^" ]+"/g), original.match(/"\/ops\/v1\/[^" ]+"/g));
assert.equal((patched.match(/__MI_FITNESS_CATALOG_CACHE_V1__/g) || []).length, 3);
const restored = patched
  .replace(/OPERATION_STATS:function\(t\)\{return[^}]+\}/, original.match(/OPERATION_STATS:function\(t\)\{return[^}]+\}/)[0])
  .replace(/WATCHFACE_RESPONSE_SETS:function\(n\)\{return[^}]+\}/, original.match(/WATCHFACE_RESPONSE_SETS:function\(n\)\{return[^}]+\}/)[0])
  .split(tabExpressions[0]).join('"DIAL_TABS"');
assert.equal(restored, original);
cases += 3;
console.log(`Dial cache behavior passed: ${cases} cases; restoring exactly five cache anchors reproduces original bytes.`);
