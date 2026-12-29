// Read-only verifier for an isolated TweakinLab run.
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');
const read = file => fs.readFileSync(path.resolve(__dirname, file), 'utf8').replaceAll('\r','');
const names = read('checks.txt').trim().split('\n').map(line => line.split(' ')[0]).sort();
assert.equal(new Set(names).size,57);
const extra = [...read('Lab.java').matchAll(/^\s*step\(\d+,\s*"([^"]+)"/gm)]
    .map(x=>x[1]).filter(x=>!x.startsWith('feature '));
const expected = [...extra,...names.map(n=>'feature '+n)].sort();
assert.ok(process.argv.length>2, 'Supply a log from each run');
for(const file of process.argv.slice(2)){
    const log = fs.readFileSync(file,'utf8').replaceAll('\r','');
    const failures = log.split('\n').filter(l => /TWNQA (FAIL|INVALID)|[Ee]rror (occurred|occured).*([Tt]weak|registering)|Could not pass event .* to Tweakin|Tweakin.*generated an exception|Error occurred while (enabling|disabling) Tweakin/.test(l));
    assert.deepEqual(failures,[],file+' contains failures');
    const passed = [...log.matchAll(/\[TweakinLab\] TWNQA PASS (.+)$/gm)].map(x=>x[1]).sort();
    assert.deepEqual(passed,expected,file+' incomplete or duplicated');
    assert.match(log,/\[Tweakin-N\] Registered 0 tweaks successfully/);
    assert.match(log,/\[Tweakin-N\] Registered 57 tweaks successfully/);
    console.log(path.basename(file), names.length+' modules, '+passed.length+' checkpoints including fixtures, no test failures');
}
