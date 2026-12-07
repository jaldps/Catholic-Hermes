// Run from the repository: npm install --no-save playwright; npx playwright install chromium
// node tools/catechism/check_style.mjs
// Optional: C1_PLAYWRIGHT_MODULE (absolute module path), C1_BROWSER_PATH (existing Chromium),
// C1_SHOTS (output directory outside the repository; defaults to a new temporary directory).
// C1_SCREENSHOTS=1 explicitly enables local screenshots; default is metrics only.
// C1_NO_SCREENSHOTS=1 still disables screenshots even if explicitly enabled.
// Never saves source HTML or extracted paragraph text. Never commit official-page screenshots.
import { readFile, mkdir, mkdtemp, realpath, writeFile } from 'node:fs/promises';
import { resolve, dirname, join, relative, isAbsolute, sep } from 'node:path';
import { tmpdir } from 'node:os';
import assert from 'node:assert/strict';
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
const incompatible = /:(?:is|where|has)\s*\(|(?<![\w-])(?:margin-inline|margin-block|inset)(?:-[\w-]+)?\s*:|@layer\b/i;
const incompatibleCss = sheet => incompatible.test(sheet.replace(/\/\*[\s\S]*?\*\//g, ''));
if (incompatibleCss(css)) throw new Error('CSS_COMPATIBILITY');
for (const sheet of ['a:is(b) {}', 'a:where(b) {}', 'a:has(b) {}', 'a { margin-inline: 0 }',
  'a { margin-block-start: 0 }', 'a { inset: 0 }', 'a { inset-inline-end: 0 }', '@layer base {}']) {
  assert.equal(incompatibleCss(sheet), true, 'Expected incompatible CSS: ' + sheet);
}
for (const sheet of ['a { --c1-inset: 0 }', 'a { --margin-inline: 0 }',
  '/* inset: 0 */ a { margin-left: 0 }', 'a { padding: 0 }']) {
  assert.equal(incompatibleCss(sheet), false, 'Expected compatible CSS: ' + sheet);
}
const capture = process.env.C1_SCREENSHOTS === '1' && process.env.C1_NO_SCREENSHOTS !== '1';
const shots = process.env.C1_SHOTS ? resolve(process.env.C1_SHOTS) :
  await mkdtemp(join(tmpdir(), 'c1-catechism-'));
const withinRepo = (base, path) => {
  const rel = relative(base, path);
  return rel === '' || (!isAbsolute(rel) && rel !== '..' && !rel.startsWith('..' + sep));
};
// Check both the spelling and the resolved path (including symlinks/junctions).
if (withinRepo(root, shots)) throw new Error('C1_SHOTS must be outside the repository');
await mkdir(shots, { recursive: true });
if (withinRepo(await realpath(root), await realpath(shots))) throw new Error('C1_SHOTS must be outside the repository');
console.log('Evidence:', shots, capture ? '(screenshots enabled)' : '(metrics only)');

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
const footerPages = { es: 'prologue_sp.html', en: '__P2.HTM', pt: 'prologo%201-25_po.html' };
// Read only the actual rendered footer. ES/PT archive chapters may not carry
// an explicit legal line; distinguish that case from a hidden legal notice.
async function footerEvidence(page) {
  return page.evaluate(() => {
    const legal = /copyright|\u00a9|libreria editrice|derechos reservados|direitos reservados/i;
    const rgb = value => {
      const match = value.match(/^rgba?\((\d+),\s*(\d+),\s*(\d+)(?:,\s*([\d.]+))?\)$/);
      return match && [Number(match[1]), Number(match[2]), Number(match[3]), match[4] === undefined ? 1 : Number(match[4])];
    };
    const luminance = channels => channels.slice(0, 3).map(x => x / 255)
      .map(x => x <= .04045 ? x / 12.92 : ((x + .055) / 1.055) ** 2.4)
      .reduce((sum, x, i) => sum + x * [.2126, .7152, .0722][i], 0);
    const ratio = (a, b) => {
      const values = [luminance(a), luminance(b)].sort((x, y) => y - x);
      return (values[0] + .05) / (values[1] + .05);
    };
    const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
    const nodes = [];
    while (walker.nextNode()) {
      const node = walker.currentNode;
      if (!node.textContent.trim() || ['SCRIPT', 'STYLE'].includes(node.parentElement.tagName)) continue;
      nodes.push(node);
    }
    const notices = nodes.filter(n => legal.test(n.textContent));
    window.scrollTo(0, document.documentElement.scrollHeight);
    if (notices.length) notices[notices.length - 1].parentElement.scrollIntoView({ block: 'center' });
    const visible = nodes.filter(n => {
      const range = document.createRange();
      range.selectNodeContents(n);
      const r = range.getBoundingClientRect();
      return r.width > 0 && r.height > 0 && r.bottom > 0 && r.top < innerHeight &&
        r.right > 0 && r.left < innerWidth;
    });
    const sample = notices.length ? notices.filter(n => visible.includes(n)) : visible.slice(-20);
    const measured = sample.map(n => {
      const fg = rgb(getComputedStyle(n.parentElement).color);
      let bg = null, image = false;
      for (let el = n.parentElement; el; el = el.parentElement) {
        const style = getComputedStyle(el);
        if (style.backgroundImage !== 'none') image = true;
        const c = rgb(style.backgroundColor);
        if (c && c[3] === 1) { bg = c; break; }
        if (c && c[3] !== 0) return null;
      }
      return fg && fg[3] === 1 && bg && !image ? ratio(fg, bg) : null;
    });
    const ratios = measured.filter(n => n !== null);
    return { legalNotice: notices.length > 0, legalNodes: notices.length,
      visibleLegalNodes: notices.filter(n => visible.includes(n)).length,
      sampled: sample.length, measured: ratios.length,
      minimumContrast: ratios.length ? +Math.min(...ratios).toFixed(2) : null };
  });
}
// CSS pixels, not screenshot pixels; document zoom in this harness is not Android textZoom.
// Only measurable, loaded, single-image cells without text, rowSpan=1 and
// starting within the first 400 CSS pixels enter the header gap sample.
async function layoutEvidence(page, scale) {
  return page.evaluate(zoom => {
    const px = value => +((value / zoom).toFixed(2));
    const visible = el => {
      const r = el.getBoundingClientRect();
      return r.width > 0 && r.height > 0 && getComputedStyle(el).visibility === 'visible';
    };
    const imageOnlyCells = Array.from(document.querySelectorAll('td')).filter(td =>
      !td.querySelector('table, td') && td.querySelector('img') && !td.innerText.trim() && visible(td));
    const cells = imageOnlyCells.filter(td => {
      const top = (td.getBoundingClientRect().top + window.scrollY) / zoom;
      return td.rowSpan === 1 && top >= 0 && top < 400;
    });
    const sampled = cells.flatMap(td => {
      const images = Array.from(td.querySelectorAll('img')).filter(visible);
      if (images.length !== 1 || !images[0].complete || !images[0].naturalWidth) return [];
      return [{ td, cell: td.getBoundingClientRect(), image: images[0].getBoundingClientRect() }];
    });
    const vertical = sampled.map(({ cell, image }) => px(cell.height - image.height));
    const horizontal = [], horizontalCells = [];
    const rows = new Map();
    for (const s of sampled) {
      const row = s.td.parentElement;
      if (!rows.has(row)) rows.set(row, []);
      rows.get(row).push(s);
    }
    for (const group of rows.values()) {
      group.sort((a, b) => a.cell.left - b.cell.left);
      for (let i = 1; i < group.length; i++) {
        const s = group[i - 1], next = group[i];
        horizontal.push(px(next.image.left - s.image.right));
        horizontalCells.push(px(next.cell.left - s.cell.right));
      }
    }
    const stats = values => ({ count: values.length, within1px: values.filter(v => Math.abs(v) <= 1).length,
      min: values.length ? Math.min(...values) : null, max: values.length ? Math.max(...values) : null });
    const textBlocks = Array.from(document.querySelectorAll('li, dd, blockquote')).filter(el =>
      visible(el) && el.innerText.trim() && !el.querySelector('p, li, dd, blockquote'));
    const looseCellText = new Map();
    const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
    while (walker.nextNode()) {
      const n = walker.currentNode, el = n.parentElement;
      const td = el?.closest('td');
      if (!td || el.closest('p, li, dd, blockquote, script, style') || !n.textContent.trim() || !visible(el)) continue;
      looseCellText.set(td, (looseCellText.get(td) || 0) + n.textContent.trim().length);
    }
    return {
      imageOnlyCells: imageOnlyCells.length, excludedOutsideHeaderOrRowspan: imageOnlyCells.length - cells.length,
      imageCells: cells.length, sampled: sampled.length, unsampled: cells.length - sampled.length,
      vertical: stats(vertical), horizontal: stats(horizontal), horizontalCells: stats(horizontalCells),
      overflow: px(Math.max(0, document.documentElement.scrollWidth - document.documentElement.clientWidth)),
      nonParagraphBlocks: textBlocks.length,
      nonParagraphAt1_6: textBlocks.filter(el => {
        const s = getComputedStyle(el);
        return Math.abs(parseFloat(s.lineHeight) / parseFloat(s.fontSize) - 1.6) < .03;
      }).length,
      looseTextCells: looseCellText.size,
      looseTextMaxChars: Math.max(0, ...looseCellText.values()),
    };
  }, scale / 100);
}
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
          if (style.ok) {
            entry.imageCells = await page.evaluate(() => {
              const cells = Array.from(document.querySelectorAll('td')).filter(td =>
                td.querySelector('img') && !td.innerText.trim());
              return { count: cells.length, normalLineHeight: cells.filter(td =>
                getComputedStyle(td).lineHeight === 'normal').length };
            });
            if (entry.imageCells.count !== entry.imageCells.normalLineHeight) throw new Error('IMAGE_CELL_LINE_HEIGHT');
            await page.waitForLoadState('load', { timeout: 10000 }).catch(() => {});
            entry.layout = await layoutEvidence(page, scale);
            // A3: compare only the width declaration; never change image rules.
            const auto = css.replace(/(body table\s*\{\s*width:\s*)100%/, '$1auto');
            if (auto !== css) {
              const alternative = await page.evaluate(expr(p.lang, colors[mode], p.from, p.to, auto));
              entry.autoWidth = alternative.ok ? await layoutEvidence(page, scale) : { reason: alternative.reason };
              const restored = await page.evaluate(expr(p.lang, colors[mode], p.from, p.to));
              if (!restored.ok) throw new Error('STYLE_ROLLBACK');
            }
          }
          // Capture the top of the actual page, with the Vatican header, and leave the source intact.
          await page.evaluate('window.scrollTo(0,0)');
          if (capture) await page.screenshot({ path: join(shots, `${label}.png`), timeout: 15000 });
          if (style.ok && p.name === footerPages[p.lang] && scale === 100) {
            entry.footer = await footerEvidence(page);
            if (capture) await page.screenshot({ path: join(shots, `${label}_footer.png`), timeout: 15000 });
            const f = entry.footer;
            if (!f.sampled || f.sampled !== f.measured || f.minimumContrast < 4.5 ||
                (f.legalNotice && f.visibleLegalNodes !== f.legalNodes)) throw new Error('FOOTER_CONTRAST');
          }
        } catch (error) {
          Object.assign(entry, { ok: false, reason: ['PAGE_LOAD', 'STYLE_ROLLBACK', 'IMAGE_CELL_LINE_HEIGHT', 'FOOTER_CONTRAST'].includes(error.message) ? error.message : 'BROWSER_ERROR' });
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
