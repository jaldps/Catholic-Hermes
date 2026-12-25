// Lays out each syllable of a chant with exsurge-ts 2.8.7 (MIT; its glyphs, OFL) and prints what the app draws.
// Usage: node layout.js <exsurge.min.js> <in.json>   in.json: [{id, clef, stanzas: [gabc without rhythmic signs]}]
const { chromium } = require('playwright'), fs = require('fs')
;(async () => {
  const browser = await chromium.launch(), page = await browser.newPage()
  await page.setContent('<div></div>')
  await page.addScriptTag({ path: process.argv[2] })
  const out = await page.evaluate(pieces => {
    const round = v => Math.round(v * 100) / 100
    const used = {}
    const chants = pieces.map(piece => ({
      id: piece.id,
      stanzas: piece.stanzas.map(gabc => {
        const c = new exsurge.ChantContext()
        const score = new exsurge.ChantScore(c, exsurge.Gabc.createMappingsFromSource(c, `(${piece.clef}) ${gabc}`), false)
        score.performLayout(c)
        const units = []
        let unit = null, x = 0
        for (const n of score.notations) {
          const kind = n.constructor.name, lyric = (n.lyrics || [])[0]
          if (kind === 'TextOnly' || kind === 'DoClef' || kind === 'FaClef' || kind === 'Custos') continue
          const bar = { Virgula: 1, QuarterBar: 2, HalfBar: 3, FullBar: 4, DoubleBar: 5 }[kind]
          if (bar) { units.push({ b: bar }); unit = null; continue }
          const isNew = lyric && lyric.originalText !== '', sign = kind === 'Accidental'
          // a flat goes before the syllable it opens
          if (unit && unit.wait) { if (!isNew) throw Error(piece.id + ': flat without a syllable'); unit.t = lyric.originalText; unit.h = lyric.lyricType === 1 || lyric.lyricType === 2; delete unit.wait }
          else if (sign) { unit = { t: '', h: false, wait: 1, g: [], r: [], n: [] }; units.push(unit); x = 0 }
          else if (isNew || !unit) { unit = { t: lyric ? lyric.originalText : '', h: !!lyric && (lyric.lyricType === 1 || lyric.lyricType === 2), g: [], r: [], n: [] }; units.push(unit); x = 0 }
          const box = document.createElement('div')
          box.innerHTML = '<svg>' + n.visualizers.map(v => v.createSvgFragment(c)).join('') + '</svg>'
          for (const e of box.querySelectorAll('use, rect, path, line')) {
            if (e.tagName === 'use') {
              const name = (e.getAttribute('xlink:href') || e.getAttribute('href')).slice(1)
              if (name === 'None') continue
              used[name] = 1; unit.g.push([name, round(x + +e.getAttribute('x')), round(+e.getAttribute('y'))])
            } else if (e.tagName === 'rect') unit.r.push(['x', 'y', 'width', 'height'].map(k => round(+e.getAttribute(k) + (k === 'x' ? x : 0))))
            else throw Error(piece.id + ': ' + e.outerHTML)
          }
          for (const note of n.notes || []) unit.n.push([note.pitch.toInt(), note.staffPosition])
          unit.w = round(x + n.bounds.width)
          x += n.bounds.width + n.calculatedTrailingSpace
        }
        return units
      })
    }))
    for (const k of ['DoClef', 'FaClef', 'CustosShort']) used[k] = 1
    const glyphs = {}
    for (const k of Object.keys(used).sort()) glyphs[k] = (exsurge.Glyphs[k].paths).map(p => p.data).join('')
    return { scale: new exsurge.ChantContext().glyphScaling, glyphs, chants }
  }, JSON.parse(fs.readFileSync(process.argv[3], 'utf8')))
  console.log(JSON.stringify(out))
  await browser.close()
})().catch(e => { console.error(e); process.exit(1) })
