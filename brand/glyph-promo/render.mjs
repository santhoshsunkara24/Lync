// Renders index.html to PNG frames, one per 1/FPS of a full loop, in headless Chrome:
//   node render.mjs [fps] [outDir]
// Each frame is drawn at its exact time with window.renderAt, so the loop is seamless.
import { spawn } from 'node:child_process';
import { mkdirSync, writeFileSync, rmSync } from 'node:fs';
import { resolve } from 'node:path';

const FPS = +(process.argv[2] || 60);
const OUT = resolve(process.argv[3] || 'frames');
const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const PORT = 9333;
const profile = resolve('.chrome-profile');

rmSync(OUT, { recursive: true, force: true });
mkdirSync(OUT, { recursive: true });
const chrome = spawn(CHROME, ['--headless=new', `--remote-debugging-port=${PORT}`, `--user-data-dir=${profile}`,
  '--hide-scrollbars', '--force-device-scale-factor=1', '--window-size=1920,1080', 'about:blank'], { stdio: 'ignore' });

const sleep = ms => new Promise(r => setTimeout(r, ms));
let target;
for (let i = 0; i < 50 && !target; i++) {
  await sleep(200);
  try { target = (await (await fetch(`http://127.0.0.1:${PORT}/json/list`)).json()).find(t => t.type === 'page'); } catch {}
}
if (!target) { chrome.kill(); throw new Error('Chrome did not start'); }

const ws = new WebSocket(target.webSocketDebuggerUrl);
await new Promise(r => ws.addEventListener('open', r, { once: true }));
let id = 0;
const pending = new Map();
ws.addEventListener('message', e => {
  const m = JSON.parse(e.data);
  if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
});
const send = (method, params = {}) => new Promise((res, rej) => {
  const n = ++id;
  pending.set(n, m => m.error ? rej(new Error(`${method}: ${m.error.message}`)) : res(m.result));
  ws.send(JSON.stringify({ id: n, method, params }));
});
const evaluate = async expr => (await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true })).result.value;

await send('Page.enable');
await send('Emulation.setDeviceMetricsOverride', { width: 1920, height: 1080, deviceScaleFactor: 1, mobile: false });
// ?t=0 freezes the page's own clock; frames are drawn below at their exact times.
await send('Page.navigate', { url: 'file://' + resolve('index.html') + '?t=0' });
for (let i = 0; i < 100; i++) { await sleep(100); if (await evaluate('document.readyState') === 'complete') break; }
await evaluate('document.fonts.ready.then(() => document.fonts.size)');
await sleep(500);

const loopMs = await evaluate('window.LOOP_MS');
const count = Math.round(loopMs / 1000 * FPS);
console.log(`loop ${loopMs} ms → ${count} frames at ${FPS} fps`);
for (let f = 0; f < count; f++) {
  await evaluate(`window.renderAt(${(f * 1000 / FPS).toFixed(3)}); 0`);
  const { data } = await send('Page.captureScreenshot', { format: 'png', clip: { x: 0, y: 0, width: 1920, height: 1080, scale: 1 } });
  writeFileSync(`${OUT}/f${String(f).padStart(5, '0')}.png`, Buffer.from(data, 'base64'));
  if (f % 120 === 0) console.log(`frame ${f}/${count}`);
}
ws.close();
chrome.kill();
rmSync(profile, { recursive: true, force: true });
console.log('done');
