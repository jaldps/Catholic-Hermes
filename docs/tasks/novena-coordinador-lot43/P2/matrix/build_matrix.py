#!/usr/bin/env python3
# LOT43 item 12 - reconciliacion matriz 792 filas vs informes de cotejo y derechos.
# Solo lectura sobre insumos; escribe unicamente en OUT. Ejecutar: python3 -I build_matrix.py
# No certifica nada: clasifica el TIPO de respaldo que existe en los ficheros.
import csv, glob, hashlib, json, os, re, sys, collections, datetime, unicodedata
csv.field_size_limit(10**9)

SP = '/tmp/claude-0/-home-user-catholic-hermes/0a2ceb61-34d3-5c52-ab6a-712dd2b52688/scratchpad'
B = SP + '/lot43b'
R2 = B + '/r2'                                   # export R2 (5eae56ef) entregado: matriz + 3 docs + cuerpos
R2DOCS = B + '/w/r2b/docs/tasks'                 # git archive origin/ext/novena-restoration-r2 (5eae56ef), misma matriz (cmp ok)
ORIG = B + '/w/git/docs/tasks'                   # git show origin/CatholicGPT (lot33/36/38/grupoA/lot41/lot43)
PREV = SP + '/lot43/prev'                        # mis entregas LOT41 A/B/C
P1 = SP + '/lot43/out'                           # mis entregas LOT43 P1
OUT = B + '/out/matrix'
EV = R2DOCS + '/novena-source-evidence'
BODIES = R2 + '/app/src/main/assets/novenas'
LANGS = ('es', 'en', 'pt')

def rd(p):
    return list(csv.DictReader(open(p, encoding='utf-8-sig', newline='')))
def sha(p):
    return hashlib.sha256(open(p, 'rb').read()).hexdigest()
def norm_id(x):
    return str(x).strip().zfill(3)[:3]

# ------------------------------------------------------------------ matriz
MATRIX = R2 + '/docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
M = rd(MATRIX)
KEY = {}
for r in M:
    KEY[(r['archivo'][:3], r['idioma'])] = r
IDS = sorted({k[0] for k in KEY})
assert len(M) == 792 and len(KEY) == 792 and len(IDS) == 264

# ------------------------------------------------------------------ cuerpos R2 (ejecutado)
BODY = {}
for i in IDS:
    BODY[i] = json.load(open('%s/%s.json' % (BODIES, i), encoding='utf-8'))
INDEX = {e['bodyFile'][:3]: e for e in json.load(open(BODIES + '/index.json', encoding='utf-8'))}
PROV = {}
for f in sorted(glob.glob(BODIES + '/provenance/*.json')):
    for e in json.load(open(f, encoding='utf-8')):
        PROV[e['id']] = e

def paras(t):
    return [p for p in (t or '').split('\n\n') if p.strip()]
def digits(t):
    return sorted(re.findall(r'\d+', t or ''))

body_facts = {}   # (id,lang) -> dict
for i in IDS:
    days = BODY[i]['days']
    for l in LANGS:
        pr = [d['prayer'].get(l, '') for d in days]
        ne = [p for p in pr if p.strip()]
        body_facts[(i, l)] = dict(
            dias=len(days), pr_nonempty=len(ne), pr_distinct=len(set(ne)),
            npar=[len(paras(p)) for p in pr], dig=[digits(p) for p in pr])

# ------------------------------------------------------------------ evidencia por-dia (CSV R2)
def nhash(t):
    # normalizacion declarada por R2 (NFC + espacios colapsados + trim); verificada en esta sesion contra local_norm_sha256
    return hashlib.sha256(re.sub(r'\s+', ' ', unicodedata.normalize('NFC', t or '')).strip().encode('utf-8')).hexdigest()

def is_exact(res):
    r = (res or '').lower()
    return r.startswith('exacto') or r.startswith('exact normalized') or r.startswith('exact normalised')

DAY = collections.defaultdict(list)   # (id,lang) -> [dict(src, day, exact, res, witness, kind)]
def add_day(i, l, day, res, wit, src, kind, src_norm='', loc_norm='', asset=''):
    DAY[(norm_id(i), l)].append(dict(src=src, day=str(day), exact=is_exact(res), res=res, wit=wit, kind=kind,
                                     src_norm=(src_norm or '').lower(), loc_norm=(loc_norm or '').lower(), asset=(asset or '').lower()))

def dom(u):
    m = re.match(r'https?://([^/]+)', u or '')
    return m.group(1).lower() if m else (u or '')[:40]

p = EV + '/intercede-2026-12-11-01/days.csv'
for r in rd(p):
    add_day(r['id'], r['lang'], r['day'], r['result'], r['url'], 'intercede-2026-12-11-01/days.csv', 'mecanico_hash_normalizado', r['source_norm_sha256'], r['local_norm_sha256'], r['asset_sha256'])
p = EV + '/intercede-2026-12-11-02/all-days.csv'
for r in rd(p):
    add_day(r['id'], r['lang'], r['day'], r['result'], r['url'], 'intercede-2026-12-11-02/all-days.csv', 'mecanico_hash_normalizado', r['source_norm_sha256'], r['local_norm_sha256'], r['asset_sha256'])
for r in rd(EV + '/residual-2026-12-11/A/day-evidence.csv'):
    add_day(r['id'], r['lang'], r['day'], r['result'], r['url'], 'residual-2026-12-11/A/day-evidence.csv', 'mecanico_hash_normalizado', r['source_norm_sha256'], r['local_norm_sha256'], r['asset_sha256'])
for r in rd(EV + '/residual-2026-12-11/B/days.csv'):
    add_day(r['id'], r['lang'], r['day'], r['result'], r['url'], 'residual-2026-12-11/B/days.csv', 'mecanico_hash_normalizado', r['source_norm_sha256'], r['local_norm_sha256'], r['base_sha256'])
for r in rd(EV + '/priority-2026-12-11-03/phase3-055-074-015-195-worker9/day-evidence.csv'):
    add_day(r['id'], r['lang'], r['day'], r['comparison'], r['source'], 'priority-03/phase3-055-074-015-195/day-evidence.csv', 'mecanico_hash_normalizado')
for r in rd(EV + '/priority-2026-12-11-03/worker10-024-055-233/day-evidence.csv'):
    add_day(r['id'], r['language'], r['day'], r['finding'], r['url'], 'priority-03/worker10-024-055-233/day-evidence.csv', 'mecanico_hash_normalizado', r['normalized_source_sha256'], r['normalized_local_sha256'], r['base_text_sha256'])
for r in rd(EV + '/priority-2026-12-11-03/digital-close-worker9/comparison.csv'):
    k = 'transcripcion_secundaria_1956' if r['id'] == '222' else 'edicion_historica_OCR_1871'
    add_day(r['id'], r['lang'], r['day'], r['comparison'], r['source_url'], 'priority-03/digital-close-worker9/comparison.csv', k)

# ------------------------------------------------------------------ evidencia de trabajo por fila (estructurada)
WORK = collections.defaultdict(list)   # (id,lang) -> [dict(kind, src, note)]
def add_work(i, l, kind, src, note=''):
    langs = LANGS if l in ('*', None, '') else (l,)
    for ll in langs:
        WORK[(norm_id(i), ll)].append(dict(kind=kind, src=src, note=note[:160]))

for p in sorted(glob.glob(EV + '/*/acciones-*.csv')):
    rel = p.replace(EV + '/', '')
    for r in rd(p):
        add_work(r['archivo'][:3], r['idioma'], 'accion_documental', rel, '%s | testigos: %s' % (r['estado'], r['testigos'][:90]))
for p in sorted(glob.glob(EV + '/lot*/*body-evidence*.csv') + glob.glob(EV + '/lot*/editorial-body-evidence.csv')):
    rel = p.replace(EV + '/', '')
    for r in rd(p):
        i = r.get('id') or r.get('file', '')[:3]
        l = r.get('lang') or r.get('language') or '*'
        if i:
            add_work(i, l, 'cuerpo_modificado_o_revisado', rel, '')
for r in rd(EV + '/scope-rights-2026-12-11/scope-60.csv'):
    add_work(r['file'][:3], r['language'], 'revision_alcance_60', 'scope-rights-2026-12-11/scope-60.csv', r['proposal'] + ' | ' + r['change_scope'])
for r in rd(EV + '/lot25-2026-12-11/lot24-independent-days.csv'):
    add_work(r['id'], r['lang'], 'revision_independiente_dia', 'lot25-2026-12-11/lot24-independent-days.csv', r['rule'])
for r in rd(EV + '/priority-2026-12-11-03/lot22-review-worker9/day-review.csv'):
    add_work(r['id'], r['lang'], 'revision_independiente_dia', 'priority-03/lot22-review-worker9/day-review.csv', '')
for r in rd(EV + '/priority-2026-12-11-03/worker10-210-213-202/day-evidence.csv'):
    add_work(r['id'], r['language'], 'revision_independiente_dia', 'priority-03/worker10-210-213-202/day-evidence.csv', r['finding'])
for r in rd(EV + '/priority-2026-12-11-03/critica-210-213-worker9/day-review.csv'):
    add_work(r['id'], r['lang'], 'revision_independiente_dia', 'priority-03/critica-210-213-worker9/day-review.csv', r['check'])
for r in rd(EV + '/pastoral-g1-2026-12-11/127-143-day-evidence.csv'):
    add_work(r['id'], r['lang'], 'cotejo_pasaje_fuente', 'pastoral-g1-2026-12-11/127-143-day-evidence.csv', r['verification'])
for r in rd(EV + '/lot24-2026-12-11/ordinary-day-evidence.csv') + rd(EV + '/lot25-2026-12-11/ordinary-day-evidence.csv'):
    add_work(r['id'], r['lang'], 'cotejo_pasaje_fuente', 'lot24-25/ordinary-day-evidence.csv', r['finding'])
for r in rd(EV + '/intercede-2026-12-11-02/manual-groups.csv'):
    add_work(r['id'], r['lang'], 'revision_discrepancia_intercede', 'intercede-2026-12-11-02/manual-groups.csv', r['classification'])
for r in rd(EV + '/lot66-2026-12-12/residual-pairs.csv'):
    add_work(r['file'][:3], r['lang'], 'inventario_ritual_residual', 'lot66-2026-12-12/residual-pairs.csv', r['decision'][:100])

# resumen de comparaciones de pagina (estado por fila Intercede)
PAGE = {}
for p, lc in ((EV + '/intercede-2026-12-11-01/pages.csv', 'lang'), (EV + '/intercede-2026-12-11-02/all-pages.csv', 'lang')):
    for r in rd(p):
        PAGE[(norm_id(r['id']), r[lc])] = r

# ------------------------------------------------------------------ rights-792 (R2)
RIGHTS = {}
for r in rd(EV + '/scope-rights-2026-12-11/rights-792.csv'):
    RIGHTS[(r['file'][:3], r['language'])] = r

# ------------------------------------------------------------------ narrativa (mencion estricta)
LANGTOK = {
    'es': re.compile(r'\bES\b|espa[nñ]ol|espanhol'),
    'en': re.compile(r'\bEN\b|ingl[eé]s|ingl[eê]s|English'),
    'pt': re.compile(r'\bPT\b|portugu[eê]s'),
}
ID_PAT = (r'\b%s\.json\b|^\s*#{1,4}\s*(?:\S+\s+)?%s\b|^\s*\|\s*%s\b|\b%s\s+(?:ES|EN|PT)\b|'
          r'\b%s\s*[\u2014\u2013]\s*[A-Z\u00c1\u00c9\u00cd\u00d3\u00da]|\b%s\s*\([A-Z]|'
          r'^\s*[-*]\s*\**%s\b|^(?:INFORME|CRITICA)(?:\s+BIBLIOGRAFICO)?\s+(?:[A-Z]+\s+)?%s\b')
SEG = re.compile(r'(?<=[.;])\s+')
def id_segments(line):
    """devuelve {id: texto del segmento (frase) donde aparece la mencion estricta}; en filas de tabla, la fila entera."""
    out = {}
    for i in IDS:
        if i not in line:
            continue
        rx = re.compile(ID_PAT % ((i,) * 8), re.M)
        mm = rx.search(line)
        if not mm:
            continue
        if line.lstrip().startswith('|') or line.lstrip().startswith('#') or len(line) < 400:
            out[i] = line
        else:
            a = 0; b = len(line)
            for m in SEG.finditer(line):
                if m.end() <= mm.start(): a = m.end()
                elif m.start() >= mm.end(): b = m.start(); break
            out[i] = line[a:b]
    return out

DOC_KIND = {}
def kind_of(path):
    b = os.path.basename(path)
    if re.match(r'NOVENA-AUDIT-(TANDA|HANDOFF|CIERRE)', b):
        return 'auditoria_tanda'
    return 'informe_trabajo'

NARR = collections.defaultdict(lambda: collections.defaultdict(set))  # (id) -> doc -> set(lang tokens or 'ID')
NARR_KIND = {}
def scan_doc(path, label, kind=None):
    try:
        lines = open(path, encoding='utf-8').read().split('\n')
    except Exception:
        return
    NARR_KIND[label] = kind or kind_of(path)
    for ln in lines:
        if len(ln) > 3000:
            ln = ln[:3000]
        for i, seg in id_segments(ln).items():
            toks = {l for l, rx in LANGTOK.items() if rx.search(seg)}
            NARR[i][label] |= (toks or {'ID'})

docs = sorted(glob.glob(R2DOCS + '/NOVENA-*.md'))
for d in docs:
    scan_doc(d, os.path.basename(d))
for d in sorted(glob.glob(EV + '/*/*.md')) + sorted(glob.glob(EV + '/*/*/*.md')):
    scan_doc(d, d.replace(R2DOCS + '/', ''), 'informe_trabajo')
for d in sorted(glob.glob(R2DOCS + '/novena-restoration-r2-candidates/README.md')):
    scan_doc(d, 'novena-restoration-r2-candidates/README.md', 'informe_trabajo')
# entregas del coordinador: origin/CatholicGPT (lot33/36/38/grupoA) y mis P1/prev
for d in sorted(glob.glob(ORIG + '/novena-coordinador-lot3[368]/*') + glob.glob(ORIG + '/novena-alternativas-grupoA/*')):
    if d.endswith(('.md', '.txt')):
        scan_doc(d, 'coord/' + d.replace(ORIG + '/', ''), 'entrega_coordinador')
for d in sorted(glob.glob(PREV + '/*/*.txt') + glob.glob(PREV + '/*/*.md') + glob.glob(P1 + '/*/*.txt') + glob.glob(P1 + '/*/*/*.txt')):
    scan_doc(d, 'coord/' + d.replace(SP + '/', ''), 'entrega_coordinador')
# nombre de fichero con ID (entrega del coordinador) -> mencion fuerte del ID, ambito segun cabecera
for d in sorted(glob.glob(PREV + '/*/*.txt') + glob.glob(PREV + '/*/*.md') + glob.glob(P1 + '/*/*.txt') + glob.glob(P1 + '/*/*/*.txt')
                + glob.glob(ORIG + '/novena-coordinador-lot3[368]/*.txt') + glob.glob(ORIG + '/novena-alternativas-grupoA/REPORT-*')):
    b = os.path.basename(d)
    lab = 'coord/' + d.replace(SP + '/', '').replace(ORIG + '/', '') if not d.startswith(ORIG) else 'coord/' + d.replace(ORIG + '/', '')
    head = open(d, encoding='utf-8').read(600)
    toks = {l for l, rx in LANGTOK.items() if rx.search(head)}
    for i in set(re.findall(r'(?<!\d)(\d{3})(?!\d)', b)) & set(IDS):
        NARR[i][lab] |= (toks or {'ID'})
        NARR_KIND[lab] = 'entrega_coordinador'

# ------------------------------------------------------------------ entregas del coordinador: curacion manual (leidas en esta sesion)
# (id, langs, tipo, docs, hallazgo breve, derechos/permiso, pendientes)
COORD = [
 ('096', 'es', 'candidato_restitucion_no_activo', 'prev/A/INFORME-096.txt; out/096/INFORME-096.txt',
  'nueve particulares ES (devocionario.com), textos coinciden en 7 sitios (cotejo por palabras ejecutado)',
  'devocionario.com: permiso PUBLICO con condiciones (no comercial, citar fuente; PDF: uso privado); EWTN (c) expreso solo cotejo; copias sin aviso no prueban permiso',
  'sin testigo salesiano completo sin condicion; rubrica "Avemaria, Dios te Salve" sin resolver; impreso 1938 no legible'),
 ('122', 'es;en;pt', 'candidato_restitucion_no_activo', 'prev/A/INFORME-122.txt; out/122/INFORME-122.txt',
  'novena a Calungsod: D8 "cortado" no es corte (coma+rubrica en folleto SMC); candidato cierra frase con punto segun 2.o testigo',
  'folleto SMC sin (c) en el PDF; Basilica (c) expreso solo cotejo; sin permiso individual',
  'folleto Manila 2012 no localizado; traducciones ES/PT propias sin revision externa; aprobaciones y titular no comprobados'),
 ('132', 'pt', 'candidato_restitucion_y_variante_no_activos', 'prev/A/INFORME-132.txt; out/132/INFORME-132.txt',
  'original parroquial Afonso Claudio con "Direitos reservados (c)" de sitio; copia Pocket Terco sin aviso; variante Martires con omision de rubrica final',
  'riesgo de titularidad: el cuerpo vigente ya contiene texto de la pagina reservada; sin permiso individual',
  'edicion primaria y version biblica no localizadas; decision del dueno sobre titularidad'),
 ('210', 'pt', 'candidato_restitucion_no_activo', 'prev/A/INFORME-210.txt; out/210/INFORME-210.txt',
  'ocho meditaciones D2-D9: 24/24 comparaciones iguales a CNP/Oremus/Com Fe (ejecutado)',
  'CNP: Termos de uso 5.5 reserva expresa de sitio (no (c) de pie); fuente de registro propuesta Oremus/Com Fe/Tudo Catolico (sin aviso, sin permiso individual)',
  'edicion historica no identificada; revision pastoral de tres pasajes'),
 ('240', 'es;en;pt', 'candidato_restitucion_no_activo', 'prev/B/INFORME-240.txt; out/210/INFORME-240-riesgos.txt',
  'seccion IV y siete dolores/gozos; riesgos nuevos (promesa universal atribuida a Santa Teresa, nota D1 obsoleta)',
  'Divine Mercy for America PDF: "Permission granted to print, make copies, and share" = permiso PUBLICO de compartir el folleto, no autorizacion individual de traduccion/app; Intercede/blessedjoseph (c) expreso solo localizar',
  'ES/PT traduccion propia; edicion original no identificada; nota D1 a reescribir'),
 ('033', 'es;en;pt', 'candidato_restitucion_no_activo', 'prev/B/CRITICA-VINCULOS-025-033-077-104-151.md; out/033-077-151/033/INFORME-033.txt',
  'D4: propia erronea (repeticion de D5) sustituible por Larkin/Catholic Crusade (restauracion, EN ejecutado)',
  'Catholic Crusade sin (c) ni licencia visible (consulta 2026-12-11): sin permiso',
  'identificar traductor ES/PT; edicion Larkin'),
 ('077', 'es;en;pt', 'candidato_restitucion_no_activo', 'prev/B/CRITICA-VINCULOS-025-033-077-104-151.md; out/033-077-151/077/INFORME-077.txt',
  'parrafo omitido x9 dias; base vigente procede de Intercede ((c) 2017-2026 verificado ejecutado)',
  'Intercede (c) expreso -> no sirve de fuente; Crusade sin aviso; PT traduccion propia',
  'atribucion Santagada sin verificar; derechos del texto vigente derivado de Intercede: decision del coordinador'),
 ('151', 'es;en;pt', 'bloqueo_sin_candidato', 'prev/B/CRITICA-VINCULOS-025-033-077-104-151.md; out/033-077-151/151/INFORME-151-BLOQUEO.txt',
  'invocacion "Querida Santa Cristina..." x9 solo en Intercede ((c) expreso); busqueda de testigo sin reserva sin exito',
  'sin fuente legitimamente reutilizable', 'bloqueo'),
 ('015', 'pt', 'bloqueo_variante_y_bibliografia', 'prev/A/INFORME-015.txt; out/biblio/INFORME-BIBLIO-015.txt; coord/lot33/INFORME-015.txt',
  'cuerpo PT sin las nueve meditaciones ni letania; testigos de la familia con (c) expreso',
  'MBC y Peregrinus/Regina (c) expreso solo localizar; variantes 1747/Uberlandia aparte', 'origen impreso no localizado'),
 ('161', 'es;en;pt', 'bloqueo_bibliografico', 'out/biblio/INFORME-BIBLIO-161.txt; coord/lot36/INFORME-161.txt',
  'texto del cuerpo no es traduccion linea a linea del frances; frase omitida solo en testigos con (c) expreso',
  'Aleteia (c) 2025; Hozana/blog sin aviso pero origen no resuelto', 'edicion original no hallada'),
 ('176', 'es;en;pt', 'variante_y_bibliografia', 'coord/lot38/INFORME-176.txt; out/biblio/INFORME-BIBLIO-176.txt',
  'frase de Intercede inexistente en otra fuente; familia anterior en Catholic Doors/Columban (derechos distintos)',
  'Intercede (c) expreso', 'aceptar variante o mantener bloqueo'),
 ('178', 'es;en;pt', 'bloqueo_bibliografico', 'coord/lot38/INFORME-178.txt; out/biblio/INFORME-BIBLIO-178.txt',
  'invocacion inicial solo en Intercede y testigos (c) expreso; 0 hits en busquedas exactas',
  'Intercede (c) expreso', 'sin candidato'),
 ('200', 'es;en;pt', 'candidato_restitucion_no_activo', 'coord/lot38/INFORME-200.txt',
  'suplica por vivos y difuntos desde folleto SMC (sin (c) en el PDF)', 'sin (c) en PDF; decision del dueno 11-12-2026 sobre (c) de pie de sitio; sin permiso individual', 'ES/PT traduccion propia'),
 ('071', 'es;en;pt', 'candidato_restitucion_no_activo', 'coord/lot36/INFORME-071.txt', 'suplica "Cease not to intercede" x9 (SMC PDF)', 'sin (c) en PDF; (c) 2025 de pie de sitio resuelto por el dueno; sin permiso individual', 'ES/PT traduccion propia'),
 ('135', 'es;en;pt', 'candidato_restitucion_no_activo', 'coord/lot36/INFORME-135.txt', 'suplica restituida x9 (SMC PDF)', 'idem 071', 'ES/PT traduccion propia'),
 ('100', 'es;en;pt', 'candidato_restitucion_no_activo', 'coord/lot33/INFORME-100-114.txt', 'frase "Intercede for me..." x9 (SMC PDF 2024)', 'sin (c) en PDF; sin permiso individual', 'ES/PT traduccion propia'),
 ('114', 'es;en;pt', 'candidato_restitucion_no_activo', 'coord/lot33/INFORME-100-114.txt', 'PN/AM/Gloria + "Concluding Prayer" + frase final x9 (SMC PDF)', 'sin (c) en PDF; sin permiso individual', 'decidir Credo'),
 ('025', 'es;en;pt', 'critica_sin_candidato', 'out/crit-025-104-189-195/CRITICA-025.txt',
  'dos parrafos omitidos x9; cuerpo vigente y unico testigo = Intercede ((c) expreso)', 'Famiglia Paolina (c) expreso, otra novena', 'ningun testigo sin reserva'),
 ('104', 'es;en;pt', 'critica_sin_candidato', 'out/crit-025-104-189-195/CRITICA-104.txt',
  'ES == Intercede 52/52; lecturas D2-D9 solo en EWTN (c) expreso; PDF Heraldos 2022 sin aviso', 'Catholic.net: terminos de uso libre con condiciones (permiso PUBLICO condicionado)', 'enlace y nota D1 inexactos'),
 ('189', 'es;en;pt', 'critica_sin_candidato', 'out/crit-025-104-189-195/CRITICA-189.txt; prev/B/INFORME-189.txt',
  'EN D4/D8/D9 y PT D5: candidato B parcial; marco ES/PT/EN procede de Intercede ((c) expreso)', 'E1/P1/P2 sin aviso visible (no es licencia)', 'candidato B sigue PARCIAL'),
 ('195', 'es;en;pt', 'critica_sin_candidato', 'out/crit-025-104-189-195/CRITICA-195.txt; prev/B/INFORME-195.txt',
  'ES: nueve propios disponibles en Catholic.net (permiso PUBLICO condicionado); EN dos lineas omitidas (Roscrea sin aviso)', 'Catholic.net: reproduccion con condiciones; Roscrea sin aviso', 'candidato B sigue PARCIAL'),
 ('012', 'es;en;pt', 'alternativa_sin_activar', 'coord/novena-alternativas-grupoA/REPORT-270-274-012.md', 'texto MDR con nihil obstat sin aviso', 'sin aviso de derechos', 'listo para critica'),
 ('269', 'es;en;pt', 'alternativa_sin_activar', 'coord/novena-alternativas-grupoA/REPORT-269-271-272.md', 'alternativa Asociacion Venezolana (sin aviso)', 'sin aviso', 'listo para critica'),
 ('271', 'es;en;pt', 'alternativa_sin_activar', 'coord/novena-alternativas-grupoA/REPORT-269-271-272.md', 'ACN Peru devocionario 2025 sin aviso', 'sin aviso', 'aprobada por la critica segun README'),
 ('272', 'es;en;pt', 'alternativa_sin_activar', 'coord/novena-alternativas-grupoA/REPORT-269-271-272.md', 'ver informe', 'ver informe', 'ver informe'),
 ('270', 'es;en;pt', 'alternativa_sin_activar', 'coord/novena-alternativas-grupoA/REPORT-270.txt', 'ver informe', 'ver informe', 'ver informe'),
 ('274', 'es;en;pt', 'alternativa_sin_activar', 'coord/novena-alternativas-grupoA/REPORT-274.txt', 'laguna no inventada', 'ver informe', 'ver informe'),
]
COORD_BY = collections.defaultdict(list)
for c in COORD:
    for l in c[1].split(';'):
        COORD_BY[(c[0], l)].append(c)

# ------------------------------------------------------------------ permiso publico documentado (curado + rights-792)
def permiso_publico(i, l):
    notes = []
    rr = RIGHTS.get((i, l))
    if rr and rr['evidence_class'] == 'public_terms_partial_scope_not_app_license':
        notes.append('R2 rights-792: terminos publicos, alcance parcial, no licencia de la app (clase asignada por regla de id en Analyze.ps1, no por inspeccion individual)')
    if rr and rr['evidence_class'] == 'public_domain_mark_documented_prior_report':
        notes.append('R2 rights-792: marca de dominio publico citada de informe previo (clase asignada por regla de id)')
    for c in COORD_BY.get((i, l), []):
        if 'permiso PUBLICO' in c[5] or 'Permission granted' in c[5]:
            notes.append('coordinador: ' + c[5][:200])
    r_ = KEY[(i, l)]
    if re.search(r'devocionario\.com', r_['fuente_auditoria'] + ' ' + r_['fuentes_registradas'], re.I) and not notes:
        notes.append('testigo devocionario.com: terminos publicos parciales (web/impreso no comercial; sin APK/traduccion/audio explicitos) segun NOVENA-EDITORIAL-PERMISOS.md fila 273; no verificado para este ID')
    return notes

def reserva_expresa(i, l):
    n = []
    for c in COORD_BY.get((i, l), []):
        if '(c) expreso' in c[5] or 'reserva expresa' in c[5] or '(c) expreso' in c[4]:
            n.append('coordinador P1/prev: ' + c[5][:220])
            break
    return n

# IDs cuyo informe P1/prev del coordinador registra, tras ejecutar la descarga, el pie "(c) 2017-2026 Intercede"
P1_C_VERIFIED = set()
for d in sorted(glob.glob(P1 + '/*/*.txt') + glob.glob(P1 + '/*/*/*.txt') + glob.glob(PREV + '/*/*.txt') + glob.glob(PREV + '/*/*.md')):
    t = open(d, encoding='utf-8').read()
    if re.search(r'\((?:c|\u00a9)\)\s*2017-2026\s*Intercede|\u00a9\s*2017-2026\s*Intercede|\(c\)\s*2017-2026\s*Intercede', t):
        for i_ in set(re.findall(r'(?<!\d)(\d{3})(?!\d)', os.path.basename(d))) & set(IDS):
            P1_C_VERIFIED.add(i_)

# ------------------------------------------------------------------ importacion desde catholicnovenaapp (origen de los cuerpos)
def intercede_indicio(i, l, exact_full):
    r = KEY[(i, l)]
    if re.search(r'catholicnovenaapp|importaci[o\u00f3]n|importa\u00e7', r['origen_registrado'], re.I):
        return 'origen_registrado_en_matriz'
    if exact_full:
        return 'coincidencia_exacta_con_pagina_Intercede_todos_los_dias'
    if 'catholicnovenaapp' in (INDEX[i].get('imageUrl') or '').lower():
        return 'solo_imageUrl_del_index_en_catholicnovenaapp'
    return 'sin_indicio'
def exact_intercede_full(days_l, n):
    ex = {d['day'] for d in days_l if d['exact'] and 'catholicnovenaapp' in d['wit']}
    return len(ex) >= n

# ------------------------------------------------------------------ construir filas
rows = []
disc = []   # (code, id, lang, detalle)
def D(code, i, l, det):
    disc.append((code, i, l, det))

claim_re = re.compile(r'(\d+)\s*/\s*(\d+)\s+(?:exactos|igualdad normalizada)')
TRAD_RE = re.compile(r'traducci[oó]n(?:es)? (?:propia|propias|local|fiel)|traduç[oõ]es pr[oó]prias|own translation|traducciones? ES/PT|traducci[oó]n.{0,20}propia', re.I)
LANGNAME = {'es': 'ES', 'en': 'EN', 'pt': 'PT'}

for r in M:
    i = r['archivo'][:3]; l = r['idioma']
    k = (i, l)
    bf = body_facts[k]
    out = collections.OrderedDict()
    out['id_num'] = i; out['id'] = r['id']; out['idioma'] = l; out['titulo'] = r['titulo']
    out['jornadas_cuerpo_r2'] = bf['dias']
    # matriz
    out['mx_estado_trabajo'] = r['estado_trabajo']
    out['mx_cotejo_previo'] = r['cotejo_previo']
    out['mx_derechos_previo'] = r['derechos_previo']
    out['mx_permiso_documental'] = r['permiso_documental_previo']
    out['mx_verificado_integral'] = r['verificado_integral']
    out['mx_informe'] = r['informe']
    out['mx_sha256'] = r['sha256_candidato']
    fh = sha('%s/%s.json' % (BODIES, i))
    out['sha_igual_fichero_r2_ejecutado'] = 'si' if fh == r['sha256_candidato'] else 'NO'
    # ---------- cotejo previo
    days = DAY.get(k, [])
    byday = collections.defaultdict(list)
    for d in days:
        byday[(d['kind'], d['day'])].append(d)
    exact_days = {d['day'] for d in days if d['exact']}
    all_days = {d['day'] for d in days}
    srcs = sorted({d['src'] for d in days})
    kinds = sorted({d['kind'] for d in days})
    wits = sorted({dom(d['wit']) for d in days})
    n_total = bf['dias']
    if days:
        # una fila puede estar en dos pasadas; contar dias distintos
        if len(exact_days) >= n_total and len(all_days) >= n_total:
            lvl = 'EXT_DIA_EXACTO_%d/%d' % (len(exact_days), n_total)
        elif exact_days:
            lvl = 'EXT_DIA_PARCIAL_%d_exactos_de_%d_comparados_de_%d' % (len(exact_days), len(all_days), n_total)
        else:
            lvl = 'EXT_DIA_SIN_EXACTOS_%d_comparados_de_%d' % (len(all_days), n_total)
    else:
        lvl = ''
    # revalidacion ejecutada: el prayer normalizado ACTUAL del cuerpo R2 frente al hash del texto-testigo registrado (sin volver a descargar el testigo)
    vig = set(); obs = set(); noreval = set()
    for d in days:
        if not d['exact']:
            continue
        if not d['src_norm']:
            noreval.add(d['day']); continue
        try:
            cur_h = nhash(BODY[i]['days'][int(d['day']) - 1]['prayer'].get(l, ''))
        except Exception:
            noreval.add(d['day']); continue
        (vig if cur_h == d['src_norm'] else obs).add(d['day'])
    obs -= vig
    noreval -= (vig | obs)
    out['cotejo_dias_exactos_vigentes_hoy'] = len(vig)
    out['cotejo_dias_exactos_obsoletos_cuerpo_cambio'] = len(obs)
    out['cotejo_dias_exactos_no_revalidables'] = len(noreval)
    assets = {d['asset'] for d in days if d['asset']}
    out['cotejo_registro_sobre_version_actual_del_fichero'] = ('n/a' if not assets else ('si' if assets == {fh} else 'NO(hash %d version(es) anteriores)' % len(assets - {fh})))
    out['cotejo_dias_exactos'] = len(exact_days)
    out['cotejo_dias_comparados'] = len(all_days)
    out['cotejo_tipo_registro'] = ';'.join(kinds)
    out['cotejo_registros_csv'] = ';'.join(srcs)
    out['cotejo_testigo_dominio'] = ';'.join(wits)
    out['cotejo_nivel_basico'] = lvl
    # ---------- trabajo estructurado y narrativa
    work = WORK.get(k, [])
    wk = sorted({w['kind'] for w in work})
    wsrc = sorted({w['src'] for w in work})
    narr_lang = []; narr_id = []; tanda = []
    for doc, toks in NARR.get(i, {}).items():
        kd = NARR_KIND.get(doc, 'informe_trabajo')
        hit_lang = l in toks or (toks & {'es', 'en', 'pt'}) == set() and 'ID' in toks
        if kd == 'auditoria_tanda':
            tanda.append(doc)
        elif l in toks:
            narr_lang.append(doc)
        elif 'ID' in toks:
            narr_id.append(doc)
    out['trabajo_registros_por_fila'] = ';'.join(wk)
    out['trabajo_ficheros_por_fila'] = ';'.join(wsrc)
    out['informes_trabajo_con_lengua'] = ';'.join(sorted(narr_lang))
    out['informes_trabajo_ID_sin_lengua'] = ';'.join(sorted(narr_id))
    out['ficha_auditoria_tanda'] = ';'.join(sorted(tanda))
    co = COORD_BY.get(k, [])
    out['entregas_coordinador_ejecutadas'] = ' || '.join('%s: %s [%s]' % (c[2], c[3], c[4][:110]) for c in co)
    # ---------- tipo de respaldo
    informe_fila = bool(set(wk) - {'inventario_ritual_residual'}) or bool(co)
    informe_narr = bool(narr_lang) or bool(narr_id)
    if informe_fila:
        resp = 'R1_registro_estructurado_o_entrega_por_fila'
    elif informe_narr:
        resp = 'R2_solo_mencion_narrativa_en_informe_de_trabajo'
    elif days:
        resp = 'R3_solo_igualdad_hash_por_dia'
    elif tanda:
        resp = 'R4_solo_ficha_auditoria_preliminar'
    else:
        resp = 'R5_solo_matriz_y_hash_de_fichero'
    out['respaldo_principal'] = resp
    out['respaldo_solo_hash'] = 'si' if resp in ('R3_solo_igualdad_hash_por_dia', 'R5_solo_matriz_y_hash_de_fichero') else 'no'
    # cotejo (nivel final, separando afirmacion matriz)
    mx_exact_claim = r['estado_trabajo'].startswith('cotejo_exacto') or bool(claim_re.search(r['accion_siguiente']))
    out['mx_afirma_cotejo_exacto'] = 'si' if mx_exact_claim else 'no'
    exact_ok = len(vig) + len(noreval) >= n_total and len(obs) == 0 and bool(days)
    if lvl.startswith('EXT_DIA_EXACTO') and obs:
        c_lvl = 'EXTERNO_POR_DIA_REGISTRO_EXACTO_OBSOLETO_EL_CUERPO_CAMBIO'
    elif lvl.startswith('EXT_DIA_EXACTO'):
        c_lvl = 'EXTERNO_POR_DIA_IGUALDAD_HASH_NORMALIZADO' + ('+informe_fila' if informe_fila else ('+solo_mencion_narrativa' if informe_narr else '+sin_informe_por_fila'))
    elif lvl.startswith('EXT_DIA'):
        c_lvl = 'EXTERNO_POR_DIA_PARCIAL_O_CON_DIFERENCIAS' + ('+informe_fila' if informe_fila else ('+solo_mencion_narrativa' if informe_narr else '+sin_informe_por_fila'))
    elif {'cotejo_pasaje_fuente'} & set(wk) or co:
        c_lvl = 'EXTERNO_SOLO_PASAJE'
    elif mx_exact_claim:
        c_lvl = 'AFIRMADO_EN_MATRIZ_SIN_REGISTRO_LOCALIZADO'
    elif tanda:
        c_lvl = 'SOLO_AUDITORIA_ESTRUCTURAL_SIN_COTEJO_LITERAL'
    else:
        c_lvl = 'NINGUNO'
    out['cotejo_nivel'] = c_lvl
    # ---------- testigo moderno
    pg = PAGE.get(k)
    if pg:
        ver = (pg.get('status') == 'pagina_verificada') and pg.get('source_language_verified') == 'True'
        t_lvl = 'PAGINA_VERIFICADA_URL_IDIOMA_TITULO' if ver else 'PAGINA_NO_VERIFICADA_REVISION_MANUAL'
        t_url = pg['url']
    elif days:
        t_lvl = 'REGISTRO_POR_DIA_OTRA_FUENTE'; t_url = days[0]['wit']
    else:
        urls = re.findall(r'https?://\S+', r['fuente_auditoria'])
        t_lvl = 'SOLO_URL_EN_MATRIZ_SIN_VERIFICACION' if urls else 'NINGUNO'
        t_url = urls[0] if urls else ''
    out['testigo_nivel'] = t_lvl
    out['testigo_url'] = t_url
    is_int = any('catholicnovenaapp.com' in w for w in wits) or ('catholicnovenaapp.com' in t_url)
    out['testigo_es_Intercede'] = 'si' if is_int else 'no'
    ind = intercede_indicio(i, l, exact_intercede_full(days, n_total))
    out['indicio_cuerpo_derivado_de_Intercede'] = ind
    out['testigo_circular_con_origen'] = 'si' if (is_int and ind != 'sin_indicio') else 'no'
    # ---------- fidelidad interlinguistica
    txt_all = ' '.join([r['estado_trabajo'], r['origen_registrado'], r['accion_siguiente'], r['hallazgo_auditoria']])
    nrm = [w for w in work if 'traduc' in (w['note'] or '').lower()]
    has_own = False
    for m_ in TRAD_RE.finditer(txt_all):
        win = txt_all[max(0, m_.start() - 90): m_.end() + 90]
        toks_ = {ll for ll, rx_ in LANGTOK.items() if rx_.search(win)}
        if not toks_ or l in toks_ or 'ES/EN/PT' in win:
            has_own = True
            break
    has_own = has_own or any(('traduccion propia' in c[4].lower() or 'traduccion propia' in c[6].lower()) and l in ('es', 'pt') for c in co)
    crit_trad = 'traduccion' in r['estado_trabajo'] and 'critica' in r['estado_trabajo']
    # paridad estructural ejecutada (esta sesion): parrafos y digitos por dia frente a las otras dos lenguas
    nes, nen, npt = (body_facts[(i, x)]['npar'] for x in LANGS)
    cur = body_facts[k]['npar']
    others = [x for x in LANGS if x != l]
    same_all = sum(1 for a, b, c in zip(nes, nen, npt) if a == b == c)
    same_one = sum(1 for d_, (a, b) in enumerate(zip(body_facts[(i, others[0])]['npar'], body_facts[(i, others[1])]['npar'])) if cur[d_] in (a, b))
    dig_div = sum(1 for d_ in range(bf['dias']) if body_facts[(i, l)]['dig'][d_] != body_facts[(i, 'es')]['dig'][d_]) if l != 'es' else 0
    out['paridad_parrafos_dias_iguales_en_3_lenguas'] = '%d/%d' % (same_all, bf['dias'])
    out['paridad_parrafos_dias_igual_a_alguna_otra'] = '%d/%d' % (same_one, bf['dias'])
    out['paridad_digitos_dias_distintos_vs_ES'] = ('n/a' if l == 'es' else '%d/%d' % (dig_div, bf['dias']))
    if crit_trad:
        f_lvl = 'CRITICA_DE_TRADUCCION_DOCUMENTADA_EN_ESTADO_MATRIZ'
    elif has_own:
        f_lvl = 'TRADUCCION_PROPIA_DECLARADA_SIN_CRITICA_LOCALIZADA'
    else:
        f_lvl = 'SIN_EVIDENCIA_DE_FIDELIDAD_INTERLINGUISTICA'
    out['interling_nivel'] = f_lvl
    out['interling_nota'] = ('cada lengua cotejada solo con su propia pagina; no equivale a comparar ES/EN/PT entre si' if is_int and days else '')
    # ---------- permiso
    pp = permiso_publico(i, l)
    out['permiso_publico'] = ' | '.join(pp) if pp else 'ninguno_documentado'
    rs = reserva_expresa(i, l)
    if is_int and not rs:
        rs = ['testigo/origen Intercede: "(c) 2017-2026 Intercede" verificado en entregas P1 077/104/151/189 [EJEC]; no registrado en rights-792']
    out['reserva_expresa_registrada'] = ' | '.join(rs) if rs else 'ninguna_registrada'
    out['permiso_individual'] = 'ninguno_inspeccionado' if r['permiso_documental_previo'] == 'no_inspeccionado' else r['permiso_documental_previo']
    rr = RIGHTS.get(k)
    out['rights792_clase'] = rr['evidence_class'] if rr else ''
    # ---------- revision integral
    indep = [w for w in work if w['kind'] == 'revision_independiente_dia']
    crit_fav = 'critica_favorable' in r['estado_trabajo'] or 'critica_documental_favorable' in r['estado_trabajo']
    ext_crit = any(c[2].startswith('critica') for c in co)
    parts = []
    if indep: parts.append('revision_independiente_por_dia(%d registros)' % len(indep))
    if crit_fav: parts.append('critica_favorable_de_alcance_puntual_segun_estado')
    if ext_crit: parts.append('critica_coordinador_sin_candidato')
    out['revision_integral'] = 'no_certificada' if r['verificado_integral'] == 'no_certificado' else r['verificado_integral']
    out['revision_parcial_registrada'] = ';'.join(parts) if parts else 'ninguna_localizada'
    # ---------- pendientes
    pend = []
    if not c_lvl.startswith('EXTERNO_POR_DIA_IGUALDAD'):
        pend.append('cotejo_externo_por_dia')
    pend.append('edicion_original_y_cotejo_historico')
    if f_lvl.startswith('SIN') or f_lvl.startswith('TRAD'):
        pend.append('fidelidad_interlinguistica')
    pend.append('permiso_individual_no_inspeccionado')
    if out['permiso_publico'] == 'ninguno_documentado':
        pend.append('permiso_publico_no_documentado')
    pend.append('revision_integral_no_certificada')
    if rs and is_int:
        pend.append('decision_sobre_reserva_expresa_Intercede')
    for c in co:
        pend.append('coord:' + c[6][:140].replace(';', ','))
    out['pendiente_codigos'] = ';'.join(pend)
    out['pendiente_matriz'] = r['accion_siguiente'][:240]
    rows.append(out)

# ------------------------------------------------------------------ discrepancias (ejecutadas)
RK = {(x['id_num'], x['idioma']): x for x in rows}
for r in M:
    i = r['archivo'][:3]; l = r['idioma']; k = (i, l)
    x = RK[k]; bf = body_facts[k]
    # D01 jornadas matriz vs cuerpo vs index
    if int(r['jornadas']) != bf['dias'] or len(INDEX[i]['dayNumbers']) != bf['dias']:
        D('D01_jornadas', i, l, 'matriz %s, cuerpo %d, index %d' % (r['jornadas'], bf['dias'], len(INDEX[i]['dayNumbers'])))
    if int(r['prayer_no_vacios']) != bf['pr_nonempty'] or int(r['prayer_distintos']) != bf['pr_distinct']:
        D('D02_contadores_prayer', i, l, 'matriz no_vacios/distintos %s/%s; recalculado %d/%d' % (r['prayer_no_vacios'], r['prayer_distintos'], bf['pr_nonempty'], bf['pr_distinct']))
    if INDEX[i]['title'].get(l, '') != r['titulo']:
        D('D03_titulo_matriz_vs_index', i, l, 'matriz "%s" / index "%s"' % (r['titulo'], INDEX[i]['title'].get(l, '')))
    # D04 cotejo_previo=pendiente con evidencia por dia exacta
    if r['cotejo_previo'] == 'pendiente' and x['cotejo_dias_comparados'] > 0:
        D('D04_cotejo_previo_pendiente_con_registro_por_dia', i, l, '%s exactos de %s comparados (%s)' % (x['cotejo_dias_exactos'], x['cotejo_dias_comparados'], x['cotejo_registros_csv']))
    # D05 afirma exacto sin registro
    if x['mx_afirma_cotejo_exacto'] == 'si' and x['cotejo_dias_comparados'] == 0:
        D('D05_matriz_afirma_exacto_sin_registro_por_dia', i, l, r['estado_trabajo'])
    # D06 afirma exacto pero registro no exacto completo
    if r['estado_trabajo'].startswith('cotejo_exacto') and x['cotejo_dias_comparados'] > 0 and x['cotejo_dias_exactos'] < bf['dias']:
        D('D06_estado_exacto_pero_registro_con_dias_no_exactos', i, l, '%s/%d exactos' % (x['cotejo_dias_exactos'], bf['dias']))
    # D07 N/N en accion_siguiente vs exactos
    for m in claim_re.finditer(r['accion_siguiente']):
        a, b = int(m.group(1)), int(m.group(2))
        if x['cotejo_dias_comparados'] and (x['cotejo_dias_exactos'] != a or bf['dias'] != b) and x['cotejo_dias_exactos'] < bf['dias']:
            D('D07_cifra_N/N_en_matriz_vs_registro', i, l, 'matriz %d/%d; registro %s exactos de %d' % (a, b, x['cotejo_dias_exactos'], bf['dias']))
    # D08 registro exacto completo pero matriz no marca exacto (ni estado posterior justificado)
    if x['cotejo_nivel'].startswith('EXTERNO_POR_DIA_IGUALDAD') and not x['mx_afirma_cotejo_exacto'] == 'si':
        D('D08_registro_exacto_completo_matriz_no_lo_refleja', i, l, 'estado %s' % r['estado_trabajo'])
    # D09 derechos: testigo/origen Intercede con (c) vs matriz identificacion_pendiente
    if x['testigo_es_Intercede'] == 'si' and r['derechos_previo'] in ('identificacion_pendiente', 'contacto_o_edicion_candidata'):
        D('D09_testigo_Intercede_con_reserva_expresa_matriz_dice_%s' % r['derechos_previo'], i, l,
          'testigo = pagina Intercede; (c) 2017-2026 Intercede %s; rights-792 no registra reserva expresa' % ('verificado en informe P1/prev de este ID' if i in P1_C_VERIFIED else 'NO verificado para este ID (inferido del pie comun del sitio)'))
    # D10 hash por ID igual en las 3 lenguas
    # D11 sha
    if x['sha_igual_fichero_r2_ejecutado'] != 'si':
        D('D11_sha_matriz_distinto_de_fichero', i, l, '')
    if x['cotejo_dias_exactos_obsoletos_cuerpo_cambio']:
        D('D16_registro_exacto_obsoleto_el_cuerpo_cambio_despues', i, l, '%s dia(s) exactos en el registro ya no coinciden con el hash del testigo registrado; registro sobre version anterior: %s' % (x['cotejo_dias_exactos_obsoletos_cuerpo_cambio'], x['cotejo_registro_sobre_version_actual_del_fichero']))
    if re.search(r'antes de (desarrollar|corregir|expandir|restaur)', r['accion_siguiente'], re.I):
        D('D17_exacto_referido_a_estado_previo_del_cuerpo_segun_texto_matriz', i, l, r['accion_siguiente'][:140])
    # D12 critica favorable sin registro
    if 'critica_favorable' in r['estado_trabajo'] and 'revision_independiente_por_dia' not in x['revision_parcial_registrada'] and not x['informes_trabajo_con_lengua']:
        D('D12_critica_favorable_sin_registro_localizado', i, l, r['estado_trabajo'])
    # D13 hallazgo ID-level copiado a las tres lenguas
    # (se calcula despues por ID)
    # D14 paridad estructural
    if x['paridad_parrafos_dias_iguales_en_3_lenguas'].split('/')[0] != str(bf['dias']) and r['hallazgo_auditoria'].startswith('estructura_preliminar_correcta'):
        D('D14_hallazgo_estructura_correcta_pero_parrafos_difieren_entre_lenguas', i, l, 'dias con igual n.o de parrafos en las 3 lenguas: %s' % x['paridad_parrafos_dias_iguales_en_3_lenguas'])
    # D15 matriz informe no existe en r2/ export
    if not os.path.exists(R2 + '/docs/tasks/' + r['informe'].split(';')[0].strip()):
        pass  # contado aparte (todos salvo 2 ficheros)

# D18 condiciones de licencia publica conocidas que la matriz no puede representar (campo unico permiso_documental_previo)
LIC = [('096', 'es', 'devocionario.com: reproduccion de novenas permitida citando la fuente, uso no comercial (PDF: uso privado) [P1 096, EJEC]'),
       ('195', 'es', 'Catholic.net: reproduccion/difusion libre con condiciones (integridad, autor, fuente, enlace) [P1 195, EJEC]'),
       ('104', 'es', 'Catholic.net: idem condiciones [P1 104, EJEC]; laverdadcatolica.org (c) expreso'),
       ('240', 'es', 'Divine Mercy for America PDF: "Permission granted to print, make copies, and share" (compartir folleto; no traduccion/app) [prev B, R2 lote 43]'),
       ('240', 'en', 'idem'), ('240', 'pt', 'idem'),
       ('210', 'pt', 'CNP: Termos de uso 5.5 prohiben copia/reproduccion (reserva expresa sin (c) de pie) [P1 210, EJEC]'),
       ('132', 'pt', 'original parroquial (c) de sitio; copia Pocket Terco sin aviso: sin licencia [P1 132, EJEC]'),
       ('273', 'es', 'devocionario.com: permiso parcial web/impreso no comercial [R2 PERMISOS l.39]'),
       ('273', 'en', 'idem'), ('273', 'pt', 'idem')]
for i_, l_, det in LIC:
    D('D18_condicion_de_licencia_conocida_no_representable_en_matriz', i_, l_, det + ' | matriz: permiso_documental_previo=%s, derechos_previo=%s' % (KEY[(i_, l_)]['permiso_documental_previo'], KEY[(i_, l_)]['derechos_previo']))
# D20 estados 'restaurada ... critica_favorable' cuyo propio texto declara omisiones aun pendientes
for r in M:
    if r['estado_trabajo'].startswith('omision_restaurada_critica_favorable') and re.search(r'siguen ausentes|faltan|ausente|no restaurad|fuente reutilizable|pendiente de fuente|no importad', r['accion_siguiente'], re.I):
        D('D20_estado_restaurada_critica_favorable_con_omision_pendiente_en_su_propio_texto', r['archivo'][:3], r['idioma'], r['accion_siguiente'][:150])

# D13 hallazgo identico en 3 lenguas con estados de trabajo distintos
byid = collections.defaultdict(dict)
for r in M:
    byid[r['archivo'][:3]][r['idioma']] = r
for i, d in byid.items():
    if len({d[l]['hallazgo_auditoria'] for l in LANGS}) == 1 and len({d[l]['estado_trabajo'] for l in LANGS}) > 1:
        D('D13_hallazgo_unico_por_ID_estados_distintos_por_lengua', i, '*', ' | '.join('%s:%s' % (l, d[l]['estado_trabajo']) for l in LANGS))
# D10 hash unico por ID
hs = collections.defaultdict(set)
for r in M: hs[r['archivo'][:3]].add(r['sha256_candidato'])
assert all(len(v) == 1 for v in hs.values())

# discrepancia: informe de la matriz no esta en el export r2 entregado
miss = collections.Counter()
for r in M:
    for part in r['informe'].split(';'):
        part = part.strip()
        if part and not os.path.exists(R2 + '/docs/tasks/' + part):
            miss[part] += 1
# fuera de la matriz: ficheros referenciados que existen en rama R2 pero no en export
for part, n in miss.items():
    ex = os.path.exists(R2DOCS + '/' + part)
    D('D15_informe_citado_ausente_del_export_r2', '*', '*', '%s (%d filas); existe en rama R2 5eae56ef: %s' % (part, n, 'si' if ex else 'NO'))

per_row = collections.defaultdict(list)
for code, i_, l_, det in disc:
    if l_ == '*':
        for ll in LANGS: per_row[(i_, ll)].append(code.split('_')[0])
    else:
        per_row[(i_, l_)].append(code.split('_')[0])
TXT = {
 'cotejo_externo_por_dia': 'cotejo literal por dia contra testigo externo',
 'edicion_original_y_cotejo_historico': 'edicion original/historica y cotejo contra ella',
 'fidelidad_interlinguistica': 'comparacion fiel ES/EN/PT entre si (traduccion)',
 'permiso_individual_no_inspeccionado': 'permiso individual (ninguno inspeccionado)',
 'permiso_publico_no_documentado': 'permiso publico/licencia (no documentado)',
 'revision_integral_no_certificada': 'revision integral independiente',
 'decision_sobre_reserva_expresa_Intercede': 'decision del dueno sobre cuerpo derivado de Intercede ((c) expreso)',
}
for x in rows:
    x['discrepancias_con_matriz'] = ';'.join(sorted(set(per_row.get((x['id_num'], x['idioma']), []))))
    parts = []
    for c_ in x['pendiente_codigos'].split(';'):
        if c_.startswith('coord:'):
            parts.append('[coordinador] ' + c_[6:])
        elif c_ in TXT:
            parts.append(TXT[c_])
    x['pendiente_texto'] = ' | '.join(parts)

# ------------------------------------------------------------------ escribir
os.makedirs(OUT, exist_ok=True)
cols = list(rows[0].keys())
with open(OUT + '/matriz-evidencia-792.csv', 'w', encoding='utf-8', newline='') as f:
    w = csv.DictWriter(f, fieldnames=cols, lineterminator='\n', quoting=csv.QUOTE_MINIMAL)
    w.writeheader()
    for x in rows:
        w.writerow(x)
with open(OUT + '/discrepancias.csv', 'w', encoding='utf-8', newline='') as f:
    w = csv.writer(f, lineterminator='\n')
    w.writerow(['codigo', 'id', 'idioma', 'detalle'])
    for d in sorted(disc):
        w.writerow(d)

# ------------------------------------------------------------------ totales
def cnt(key, rs=None):
    return collections.Counter((rs or rows) and [x[key] for x in (rs or rows)])
T = collections.OrderedDict()
T['filas'] = len(rows)
for key in ('respaldo_principal', 'cotejo_nivel', 'testigo_nivel', 'interling_nivel', 'revision_integral', 'permiso_individual',
            'testigo_es_Intercede', 'indicio_cuerpo_derivado_de_Intercede', 'testigo_circular_con_origen', 'mx_afirma_cotejo_exacto', 'mx_estado_trabajo', 'mx_cotejo_previo'):
    T[key] = dict(collections.Counter(x[key] for x in rows).most_common())
T['permiso_publico_documentado'] = sum(1 for x in rows if x['permiso_publico'] != 'ninguno_documentado')
T['revision_parcial_registrada'] = sum(1 for x in rows if x['revision_parcial_registrada'] != 'ninguna_localizada')
T['discrepancias_por_codigo'] = dict(collections.Counter(d[0] for d in disc).most_common())
T['ids_con_entregas_coordinador'] = sorted({c[0] for c in COORD})
T['filas_con_entrega_coordinador'] = sum(1 for x in rows if x['entregas_coordinador_ejecutadas'])
T['cotejo_exacto_completo_por_dia_filas'] = sum(1 for x in rows if x['cotejo_nivel'].startswith('EXTERNO_POR_DIA_IGUALDAD'))
T['cotejo_exacto_completo_sin_informe_fila'] = sum(1 for x in rows if x['cotejo_nivel'] == 'EXTERNO_POR_DIA_IGUALDAD_HASH_NORMALIZADO+sin_informe_por_fila')
T['cotejo_exacto_completo_solo_mencion'] = sum(1 for x in rows if x['cotejo_nivel'] == 'EXTERNO_POR_DIA_IGUALDAD_HASH_NORMALIZADO+solo_mencion_narrativa')
T['cotejo_exacto_completo_con_informe_fila'] = sum(1 for x in rows if x['cotejo_nivel'] == 'EXTERNO_POR_DIA_IGUALDAD_HASH_NORMALIZADO+informe_fila')
T['ids_con_ficha_tanda'] = sum(1 for i in IDS if any(NARR_KIND.get(d) == 'auditoria_tanda' for d in NARR.get(i, {})))
T['docs_narrativos_escaneados'] = len(NARR_KIND)
T['dias_exactos_vigentes_hoy'] = sum(int(x['cotejo_dias_exactos_vigentes_hoy']) for x in rows)
T['dias_exactos_obsoletos'] = sum(int(x['cotejo_dias_exactos_obsoletos_cuerpo_cambio']) for x in rows)
T['filas_exactas_completas_y_vigentes_hoy'] = sum(1 for x in rows if x['cotejo_dias_exactos_vigentes_hoy'] >= x['jornadas_cuerpo_r2'])
T['dias_registro_externo_total'] = sum(len(v) for v in DAY.values())
T['dias_exactos_registro_externo'] = sum(1 for v in DAY.values() for d in v if d['exact'])
json.dump(T, open(OUT + '/totales.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
print(json.dumps(T, ensure_ascii=False, indent=1))
