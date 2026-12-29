// Apply line edits to an exact snapshot. Never edit the user's upstream checkout.
const fs = require('node:fs');
const path = require('node:path');
const { execFileSync } = require('node:child_process');
const commit = '8921ad8ce28a8edaffae67273baaa0c982a41634';
const tree = 'ffb2095e84e4978ab78fb95252cf1671377262bc';
const upstream = 'https://github.com/sachingorkar102/Tweakin.git';
const pkg = 'java/com/github/sachin/tweakin/';
const cache = path.join(__dirname, '.port');

function patch(text, script) {
  const result = text.split('\n');
  const commands = script.trimEnd().split('\n');
  let previous = Infinity;
  for (let i = 0; i < commands.length; i++) {
    const match = /^(\d+)(?:,(\d+))?([acd])$/.exec(commands[i]);
    if (!match) throw Error('Bad patch command at line ' + (i + 1));
    const first = Number(match[1]);
    const last = Number(match[2] ?? first);
    const at = match[3] === 'a' ? first : first - 1;
    const count = match[3] === 'a' ? 0 : last - first + 1;
    if (at < 0 || count < 0 || at + count > Math.min(previous, result.length)) {
      throw Error('Line range out of bounds at ' + commands[i]);
    }
    previous = at;
    const insert = [];
    if (match[3] !== 'd') {
      while (++i < commands.length && commands[i] !== '.') insert.push(commands[i]);
      if (i === commands.length) throw Error('Unterminated patch');
    }
    result.splice(at, count, ...insert);
  }
  return result.join('\n');
}

function prepare(repo, jar) {
  fs.mkdirSync(cache, {recursive: true});
  const git = (...args) => execFileSync('git', ['-C', repo, ...args], {maxBuffer: 16 * 1024 * 1024});
  if (!repo) {
    repo = path.join(cache, 'upstream');
    if (!fs.existsSync(path.join(repo, '.git'))) {
      execFileSync('git', ['init', '--quiet', repo]);
    }
    try { git('cat-file', '-e', tree); }
    catch { git('fetch', '--depth=1', '--no-tags', upstream, commit); }
  }
  // Passing the pinned tree to git archive also works for verified source mirrors.
  const dir = fs.mkdtempSync(path.join(cache, 'source-'));
  const zip = path.join(dir, 'source.zip');
  fs.writeFileSync(zip, git('archive', '--format=zip', tree, 'src/main'));
  execFileSync(jar, ['xf', zip], {cwd: dir});
  const root = path.join(dir, 'src/main');
  const patches = path.join(__dirname, 'patches');
  for (const file of fs.readdirSync(patches, {recursive: true}).filter(x => x.endsWith('.ed'))) {
    const rel = file.split(path.sep).join('/').slice(0, -3).replace(/^java\//, pkg);
    const dest = path.join(root, rel);
    const script = fs.readFileSync(path.join(patches, file), 'utf8').replaceAll('\r\n', '\n');
    try { fs.writeFileSync(dest, patch(fs.readFileSync(dest, 'utf8'), script)); }
    catch (err) { throw Error(file + ' — ' + err.message); }
  }
  fs.cpSync(path.join(__dirname, 'src/main/java'), path.join(root, 'java'), {recursive: true});
  fs.cpSync(path.join(__dirname, 'src/main/resources'), path.join(root, 'resources'), {recursive: true});
  const defaults = fs.readFileSync(path.join(root, 'resources/config.yml'), 'utf8');
  const names = [...defaults.matchAll(/^([a-z-]+):\s+enabled: (true|false)/gm)];
  const checks = fs.readFileSync(path.join(__dirname, 'lab-tests/checks.txt'), 'utf8').trim().split('\n').map(line => line.split(' ')[0]);
  if (names.length !== 57 || names.some(([, key, value]) => value !== 'false' || !checks.includes(key))) {
    throw Error('Unexpected module names or defaults');
  }
  return dir;
}

if (require.main === module) {
  console.log(prepare(process.argv[2] || undefined, process.env.TWEAKIN_JAR_TOOL || 'jar'));
}
