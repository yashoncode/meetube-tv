// Builds the app into apps/meetube: the TypeScript to ES5 (build/tsc), each entry as one script (rollup) with
// the version from appinfo.json, then compact: no comments or indentation, in plain ASCII (the TV holds such a script
// at one byte per character, else at two). Usage: npm run build
import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import * as acorn from 'acorn';

const folder = 'apps/meetube';
const version = JSON.parse(fs.readFileSync(folder + '/appinfo.json', 'utf8')).version;
const bundles = {"main":"app.js","parse-worker":"parse.js"};
// (node on the tools' own scripts: node_modules/.bin has no runnable file on Windows)
const run = (script, args) => execFileSync(process.execPath, [script, ...args], { stdio: 'inherit' });
run('node_modules/typescript/bin/tsc', ['-p', '.']);
for (const [entry, file] of Object.entries(bundles)) {
    const out = folder + '/' + file;
    run('node_modules/rollup/dist/bin/rollup', ['build/tsc/src/youtube/' + entry + '.js', '--format', 'iife', '--file', out, '--silent']);
    fs.writeFileSync(out, compact(fs.readFileSync(out, 'utf8').split('__MEETUBE_VERSION__').join(version)));
}
// The Android app's own scripts (README.md: copied into its assets with the app): built outside the app's folder,
// which webOS's package takes whole. Each runs beside app.js, which has the app's modules: a module a script uses
// nothing of stays out of it whole
const android = {"android/native":"native.js"};
fs.mkdirSync('build/android', { recursive: true });
for (const [entry, file] of Object.entries(android)) {
    const out = 'build/android/' + file;
    run('node_modules/rollup/dist/bin/rollup', ['build/tsc/src/youtube/' + entry + '.js', '--format', 'iife', '--file', out, '--silent', '--no-treeshake.moduleSideEffects']);
    fs.writeFileSync(out, compact(fs.readFileSync(out, 'utf8')));
}

// The Android project's assets: the web app, with the page laid out 1280 wide and the Android scripts beside it
const assets = 'android/app/src/main/assets';
fs.rmSync(assets, { recursive: true, force: true });
fs.cpSync(folder, assets, { recursive: true });
fs.copyFileSync('build/android/native.js', assets + '/native.js');
fs.copyFileSync('android/app/src/main/web/native.css', assets + '/native.css');
const page = fs.readFileSync(assets + '/index.html', 'utf8')
    .replace('<meta charset="utf-8">', '$&\n<meta name="viewport" content="width=1280, user-scalable=no">')
    .replace('</head>', '<link rel="stylesheet" href="native.css">\n$&')
    .replace('<script src="app.js"></script>', '$&\n<script src="native.js"></script>');
if (!page.includes('width=1280') || !page.includes('native.css') || !page.includes('native.js')) {
    throw new Error('index.html: a line the Android app needs was not added');
}
fs.writeFileSync(assets + '/index.html', page);

function compact(code) {
    const comments = [];
    acorn.parse(code, { ecmaVersion: 5, onComment: (block, text, start, end) => comments.push([start, end]) });
    let out = '';
    let at = 0;
    for (const [start, end] of comments) {
        out += code.slice(at, start) + (/[\n\r]/.test(code.slice(start, end)) ? '\n' : ' ');
        at = end;
    }
    out += code.slice(at);
    return out.replace(/^[ \t]+/gm, '').replace(/[ \t]+$/gm, '').replace(/\n{2,}/g, '\n')
        .replace(/[\u0080-￿]/g, (c) => '\\u' + c.charCodeAt(0).toString(16).padStart(4, '0'));
}
