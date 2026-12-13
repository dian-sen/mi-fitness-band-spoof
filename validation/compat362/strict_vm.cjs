'use strict';
const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const manifest=JSON.parse(fs.readFileSync(process.argv[2],'utf8'));
const results=manifest.probes.map(p=>{const actual=vm.runInNewContext(fs.readFileSync(p.path,'utf8'),Object.create(null),{timeout:2000});assert.strictEqual(actual,p.expected,p.id);return {...p,actual,passed:true};});
const report={passed:true,assertions:results.length,records:results};fs.writeFileSync(manifest.result,JSON.stringify(report,null,2));console.log(JSON.stringify({passed:true,assertions:results.length}));
