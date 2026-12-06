// Run from the repository: npm install --no-save playwright; npx playwright install chromium
// node tools/catechism/check_style.mjs
// Optional: C1_PLAYWRIGHT_MODULE (absolute module path), C1_BROWSER_PATH (existing Chromium),
// C1_SHOTS (output directory). Never saves the source HTML or paragraph text.
import { readFile, mkdir, writeFile } from 'node:fs/promises';
import { resolve, dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { createRequire } from 'node:module';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '../..');
const require = createRequire(import.meta.url);
const { chromium } = require(process.env.C1_PLAYWRIGHT_MODULE || 'playwright');
const assets = join(root, 'app/src/main/assets/catechism');
const [js, css, catalog, design] = await Promise.all([
  readFile(join(assets, 'c1-style.js'), 'utf8'), readFile(join(assets, 'c1-style.css'), 'utf8'),
  readFile(join(assets, 'source-pages.json'), 'utf8').then(JSON.parse),
  readFile(join(root, 'app/src/main/java/com/example/ui/theme/DesignSystem.kt'), 'utf8'),
]);
const shots = resolve(process.env.C1_SHOTS || join(root, 'docs/tasks/FIX-5C-shots'));
await mkdir(shots, { recursive: true });

function palette(name) {
  const text = design.split(`private val Catholic1${name} = AppPalette(`)[1]?.split('\n    )')[0];
  if (!text) throw new Error('Catholic1 palette not found');
  const extract = key => {
    const match = text.match(new RegExp(`\\b${key}\\s*=\\s*Color\\(0xFF([0-9A-Fa-f]{6})\\)`));
    if (!match) throw new Error(`Missing token ${key}`);
    return `#${match[1]}`;
  };
  return { canvas: extract('canvas'), text: extract('textPrimary'), link: extract(name === 'Light' ? 'textPrimary' : 'accent') };
}
const colors = { day: palette('Light'), night: palette('Dark') };
function luminance(hex) {
  const rgb = hex.slice(1).match(/../g).map(x => parseInt(x, 16) / 255)
    .map(x => x <= 0.04045 ? x / 12.92 : ((x + 0.055) / 1.055) ** 2.4);
  return 0.2126 * rgb[0] + 0.7152 * rgb[1] + 0.0722 * rgb[2];
}
function contrast(a, b) {
  const values = [luminance(a), luminance(b)].sort((a, b) => b - a);
  return (values[0] + 0.05) / (values[1] + 0.05);
}
const contrasts = Object.fromEntries(Object.entries(colors).map(([mode, c]) => [mode, {
  text: +contrast(c.canvas, c.text).toFixed(2), link: +contrast(c.canvas, c.link).toFixed(2),
}]));
if (Object.values(contrasts).some(c => c.text < 4.5 || c.link < 4.5)) throw new Error('Insufficient contrast');
const wanted = {
  es: ['prologue_sp.html', 'p122a3p3_sp.html', 'p2s2_sp.html', 'p3s2_sp.html', 'p4s1c3_sp.html', 'p2s2c1a3_sp.html'],
  en: ['__P2.HTM', '__P1L.HTM', '__P3E.HTM', '__P78.HTM', '__P9J.HTM', '__P2A.HTM'],
  pt: ['prologo%201-25_po.html', 'p1s2cap2_422-682_po.html', 'p2s2cap1_1210-1419_po.html', 'p3s2-intr_2052-2082_po.html', 'p4s1cap3_2697-2758_po.html', 'p1s2cap3_683-1065_po.html'],
};
const selected = Object.entries(wanted).flatMap(([lang, names]) => names.map(name => {
  const page = catalog.pages[lang].find(p => p.url.endsWith('/' + name));
  if (!page) throw new Error(`Missing catalog page: ${lang}/${name}`);
  return { lang, name, ...page };
}));
function official(url) {
  try { const u = new URL(url); return u.protocol === 'https:' && u.hostname === 'www.vatican.va' &&
    !u.username && !u.password && !u.port; } catch { return false; }
}
const browser = await chromium.launch({ headless: true,
  ...(process.env.C1_BROWSER_PATH ? { executablePath: process.env.C1_BROWSER_PATH } : {}),
});
const context = await browser.newContext({ viewport: { width: 411, height: 900 }, deviceScaleFactor: 1,
  javaScriptEnabled: false, serviceWorkers: 'block' });
// The evaluation uses the DevTools context, even though author scripts are disabled.
await context.route('**/*', route => official(route.request().url()) ? route.continue() : route.abort());
const page = await context.newPage();
const results = [];
const expr = (lang, c, from, to, sheet = css) => `(${js.trim().replace(/;$/, '')})(${JSON.stringify(lang)},${JSON.stringify(sheet)},${JSON.stringify(c)},${from},${to})`;
try {
  await page.setContent('<!doctype html><html><head><title>Fixture</title></head><body><p>Original test sentence without a number.</p><a href="#fixture">Fixture</a></body></html>');
  const simulated = await page.evaluate(expr('es', colors.night, 1, 25));
  const simulatedStyle = await page.locator('#c1-style').count();
  if (simulated.ok !== false || simulated.reason !== 'NO_PARAGRAPHS' || simulatedStyle !== 0) throw new Error('Missing paragraph fallback failed');
  console.log('Fixture:', JSON.stringify(simulated), 'style count:', simulatedStyle);
  const numberedFixture = '<!doctype html><html><head><title>Fixture</title></head><body><table><tr><td><p>1 Original test sentence.</p><a href="#fixture">Fixture</a></td></tr></table></body></html>';
  const extraFixtures = [];
  for (const [reason, sheet] of [
    ['SELECTOR_EMPTY', 'body p {color:var(--c1-text)} .missing {color:var(--c1-link)}'],
    ['TEXT_HIDDEN', 'body p {display:none}'],
  ]) {
    await page.setContent(numberedFixture);
    const before = await page.locator('body').innerText();
    const result = await page.evaluate(expr('es', colors.night, 1, 25, sheet));
    const count = await page.locator('#c1-style').count();
    const after = await page.locator('body').innerText();
    if (result.ok !== false || result.reason !== reason || count !== 0 || before !== after) throw new Error(`Fixture ${reason} did not roll back`);
    extraFixtures.push({ reason, styleCount: count, restored: before === after });
    console.log('Fixture:', JSON.stringify(extraFixtures.at(-1)));
  }
  if (process.env.C1_FIXTURE_ONLY === '1') {
    await writeFile(join(shots, 'fixtures.json'), JSON.stringify({ simulated, simulatedStyle, extraFixtures }, null, 2) + '\n');
  } else {
  for (const p of selected) {
    for (const mode of ['day', 'night']) {
      for (const scale of [100, 130]) {
        const label = `${p.lang}_${p.name.replace(/[^a-zA-Z0-9_-]/g, '_')}_${mode}_${scale}`;
        const entry = { lang: p.lang, page: p.name, url: p.url, mode, scale };
        try {
          const response = await page.goto(p.url, { waitUntil: 'domcontentloaded', timeout: 30000 });
          if (!response?.ok() || !official(page.url()) || page.url() !== p.url) throw new Error('PAGE_LOAD');
          await page.emulateMedia({ colorScheme: mode === 'night' ? 'dark' : 'light' });
          // Zoom only in this harness; Android uses textZoom. No CSS changes to the source script.
          if (scale !== 100) await page.evaluate(`document.documentElement.style.zoom = '${scale}%'`);
          const start = performance.now();
          const style = await page.evaluate(expr(p.lang, colors[mode], p.from, p.to));
          entry.elapsedMs = Math.round(performance.now() - start);
          const retained = await page.locator('#c1-style').count();
          if (retained !== (style.ok ? 1 : 0)) throw new Error('STYLE_ROLLBACK');
          Object.assign(entry, { ok: style.ok, reason: style.reason || null });
          // Capture the top of the actual page, with the Vatican header, and leave the source intact.
          await page.evaluate('window.scrollTo(0,0)');
          await page.screenshot({ path: join(shots, `${label}.png`), timeout: 15000 });
        } catch (error) {
          Object.assign(entry, { ok: false, reason: ['PAGE_LOAD', 'STYLE_ROLLBACK'].includes(error.message) ? error.message : 'BROWSER_ERROR' });
        }
        results.push(entry);
        console.log(`${label}: ${entry.ok ? 'OK' : entry.reason}`);
      }
    }
  }
  await writeFile(join(shots, 'results.json'), JSON.stringify({ colors, contrasts, simulated, simulatedStyle, extraFixtures, results }, null, 2) + '\n');
  console.log(JSON.stringify({ contrasts, total: results.length, success: results.filter(r => r.ok).length }));
  }
} finally {
  await browser.close();
}
