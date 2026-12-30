// Draws the tutorial's «Mi oratorio» pictures 2.. from the bundled page. Picture 1 (the card in Mi camino)
// comes from TutorialShotsTest, so run this after it: node tools/tutorial/oratory.cjs es|en|pt
const http = require('http'), fs = require('fs'), path = require('path');
const { chromium } = require('playwright');
const lang = process.argv[2] || 'es', root = path.resolve(__dirname, '../..');
const assets = path.join(root, 'app/src/main/assets'), out = path.join(root, 'app/build/screenshots/tutorial', lang);
const W = 411, H = 891, types = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.webp': 'image/webp', '.jpg': 'image/jpeg', '.png': 'image/png', '.json': 'application/json', '.svg': 'image/svg+xml' };
const server = http.createServer((q, r) => {
  const f = path.join(assets, decodeURIComponent(q.url.split('?')[0]));
  if (!f.startsWith(assets) || !fs.existsSync(f)) { r.writeHead(404); return r.end(); }
  r.writeHead(200, { 'Content-Type': types[path.extname(f)] || 'application/octet-stream' }); fs.createReadStream(f).pipe(r);
}).listen(0, '127.0.0.1', async () => {
  const browser = await chromium.launch(), page = await browser.newPage({ viewport: { width: W, height: H }, deviceScaleFactor: 2 });
  page.setDefaultTimeout(8000);
  await page.goto(`http://127.0.0.1:${server.address().port}/oratory/index.html?lang=${lang}`);
  await page.waitForTimeout(2500);
  const list = path.join(out, 'oratory.txt'), lines = [fs.readFileSync(list, 'utf8').split('\n')[0]];
  // The controls fade when nobody touches the screen; wake() is what a touch does.
  const press = s => page.locator(s).first().evaluate(e => { wake(); e.click(); });
  async function shot(selector) {
    await page.evaluate('wake()'); await page.waitForTimeout(700);
    let line = '-';
    if (selector) { const l = page.locator(selector).first(); await l.scrollIntoViewIfNeeded(); await page.waitForTimeout(200); const b = await l.boundingBox(); line = [b.x / W, b.y / H, b.width / W, b.height / H].map(v => v.toFixed(4)).join(' '); }
    await page.screenshot({ path: path.join(out, `oratory_${lines.length + 1}.png`) }); lines.push(line);
  }
  await shot('#sound');
  await shot('#swap');
  await press('#swap'); await press('#swap'); await press('#swap');
  await shot('#choose');
  await press('#choose');
  await page.selectOption('#minutes', { index: 2 }).catch(() => {});
  await page.addStyleTag({ content: '#voiceMsg{display:none!important}' });
  await shot('#begin');
  await shot('label:has(#keepOn)');
  await page.locator('#blow').evaluate(e => { e.closest('details').open = true; });
  await shot('label:has(#blow)');
  await page.locator('#musicTrack').evaluate(e => e.closest('.group').scrollIntoView());
  await shot('#musicTrack');
  await page.locator('#ambName').evaluate(e => e.closest('.group').scrollIntoView());
  await page.fill('#ambName', { es: 'Noche', en: 'Night', pt: 'Noite' }[lang]);
  await shot('#ambSave');
  await page.locator('#current').scrollIntoViewIfNeeded(); await press('#current');
  await page.fill('#find', 'santa rita'); await page.waitForTimeout(800);
  await shot('#grid .card:not([hidden]) .pick');
  await press('#grid .card:not([hidden]) .pick'); await page.waitForTimeout(500);
  if (await page.locator('#ok').isVisible()) await press('#ok');
  await shot();
  fs.writeFileSync(list, lines.join('\n')); console.log(lang, lines.length, 'pictures');
  await browser.close(); server.close();
});
