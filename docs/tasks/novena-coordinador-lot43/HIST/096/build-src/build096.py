import json, sys, hashlib, os
sys.dont_write_bytecode = True
B = os.path.dirname(os.path.abspath(__file__)); L = os.path.dirname(B)
sys.path.insert(0, B)
import tx096 as T
base_raw = open(f'{L}/r2/app/src/main/assets/novenas/096.json','rb').read()
base = json.loads(base_raw)
b151 = json.load(open(f'{L}/r2/app/src/main/assets/novenas/151.json'))
LANGS = ('es','en','pt')
def paras(n, l, d=0): return base['days'][d]['prayer'][l].split('\n\n') if n=='096' else b151['days'][d]['prayer'][l].split('\n\n')
# commons: crosses from base 096 (first 2 / last 2), PN/AM/Gloria from base 096 (en,pt) or 151 (es)
cross_open = {l: paras('096', l)[:2] for l in LANGS}
cross_close = {l: paras('096', l)[-2:] for l in LANGS}
pnag = {'es': paras('151','es')[6:9], 'en': paras('096','en')[-5:-2], 'pt': paras('096','pt')[-5:-2]}
for l in LANGS:
    assert pnag[l][0].lower().startswith(('padre','our','pai')), (l,pnag[l][0][:30])
    assert pnag[l][2].lower().startswith(('gloria','glory','glória')), (l,pnag[l][2][:30])
tr = {'es': T.ES, 'en': T.EN, 'pt': T.PT}
invoc = {'es': 'San Juan Bosco, ruega por nosotros y por todos los jóvenes del mundo.',
         'en': 'Saint John Bosco, pray for us and for all the young people of the world.',
         'pt': 'São João Bosco, rogai por nós e por todos os jovens do mundo.'}
def day_text(l, i):
    t = tr[l]
    out = list(cross_open[l]) + [t['init_h']] + t['init'].split('\n\n') + [t['petition']] + pnag[l] + [invoc[l]]
    out += [t['refl_h']] + t['refl'][i].split('\n\n') + [t['pray_h'], t['pray'][i], t['final_h'], t['final']]
    if i == 8: out += [t['cons_h']] + t['cons'].split('\n\n')
    out += cross_close[l]
    return '\n\n'.join(out)
URL = 'https://caballerosdelavirgen.org/wp-content/uploads/2025/01/NOVENA-A-SAN-JUAN-BOSCO.pdf'
NOTE1 = {
'es': ("Edición elegida: «Novena a San Juan Bosco», Caballeros de la Virgen, PDF de 14 páginas (metadatos: creado el 14-01-2025; cabecera HTTP Last-Modified 22-01-2025), pp. 2–13: oración para todos los días, nueve reflexiones con oración propia y oración final para todos los días; la consagración (p. 13) se ofrece en el día 9. "
 "Es una novena moderna: no es el ciclo salesiano de nueve particulares ni una novena escrita por Don Bosco, y no se atribuye al santo. Sin aviso de derechos visible en el PDF ni en la página principal del sitio (consulta 12-12-2026); no hay permiso público ni individual comprobado. Edición adoptada por decisión editorial delegada. "
 "ES: transcripción fiel (se añade la comilla de apertura de la primera frase, ausente en el impreso). EN y PT: traducción propia a partir del ES. Sustituye la forma abreviada anterior (inicial salesiana, oración de gracia y oración final de 2012–2015, y la forma breve EN/PT), recuperable con el script de reversión. "
 "La rúbrica del PDF dice «Padre Nuestro, Ave María y Gloria»: tres oraciones, que se desarrollan una vez en su posición; la antigua rúbrica «Avemaría, Dios te Salve» no figura en esta edición. "
 "Los milagros los obra Dios; el santo intercede. La confianza en Dios no garantiza resultados ni exige tolerar abusos o rechazar ayuda adecuada."),
'en': ("Chosen edition: “Novena a San Juan Bosco”, Caballeros de la Virgen, 14-page PDF (metadata: created 14-01-2025; HTTP Last-Modified 22-01-2025), pp. 2–13: prayer for every day, nine reflections each with its own prayer, and a final prayer for every day; the consecration (p. 13) is offered on day 9. "
 "It is a modern novena: it is not the Salesian cycle of nine particular prayers nor a novena written by Don Bosco, and it is not attributed to the saint. No rights notice is visible in the PDF or on the site's home page (consulted 12-12-2026); no public or individual permission has been verified. Adopted by delegated editorial decision. "
 "ES: faithful transcription (the opening quotation mark of the first sentence, missing in print, is added). EN and PT: own translation from the Spanish. It replaces the previous abridged form (Salesian opening prayer, prayer for a grace and final prayer of 2012–2015, and the EN/PT short form), recoverable with the reversal script. "
 "The PDF's rubric reads “Our Father, Hail Mary and Glory Be”: three prayers, written out once in position; the former rubric “Ave María, Dios te Salve” does not appear in this edition. "
 "God works miracles; the saint intercedes. Trust in God does not guarantee an outcome or require accepting abuse or refusing appropriate help."),
'pt': ("Edição escolhida: «Novena a San Juan Bosco», Caballeros de la Virgen, PDF de 14 páginas (metadados: criado em 14-01-2025; cabeçalho HTTP Last-Modified 22-01-2025), pp. 2–13: oração para todos os dias, nove reflexões com oração própria e oração final para todos os dias; a consagração (p. 13) é oferecida no dia 9. "
 "É uma novena moderna: não é o ciclo salesiano de nove orações particulares nem uma novena escrita por Dom Bosco, e não se atribui ao santo. Sem aviso de direitos visível no PDF nem na página principal do sítio (consulta 12-12-2026); não há permissão pública nem individual comprovada. Adotada por decisão editorial delegada. "
 "ES: transcrição fiel (acrescenta-se a abertura de aspas da primeira frase, ausente no impresso). EN e PT: tradução própria a partir do espanhol. Substitui a forma abreviada anterior (inicial salesiana, oração de graça e oração final de 2012–2015, e a forma breve EN/PT), recuperável com o script de reversão. "
 "A rubrica do PDF diz «Padre Nuestro, Ave María y Gloria»: três orações, desenvolvidas uma vez na sua posição; a antiga rubrica «Avemaría, Dios te Salve» não figura nesta edição. "
 "Os milagres são obra de Deus; o santo intercede. A confiança em Deus não garante resultados nem exige aceitar abusos ou recusar ajuda adequada."),
}
GEN = {
'es': "Reflexión y oración propias de este día en la edición de Caballeros de la Virgen. La petición se confía a Dios por intercesión de san Juan Bosco y de María, sin garantía de un resultado determinado.",
'en': "Reflection and prayer proper to this day in the Caballeros de la Virgen edition. Entrust your request to God through the intercession of Saint John Bosco and Mary, without any guarantee of a particular outcome.",
'pt': "Reflexão e oração próprias deste dia na edição Caballeros de la Virgen. O pedido confia-se a Deus pela intercessão de São João Bosco e de Maria, sem garantia de um resultado determinado.",
}
SPEC = {
6: {'es': " El lenguaje de combate espiritual («rechacen radicalmente al demonio») no sustituye el acompañamiento pastoral y, cuando hace falta, profesional de los jóvenes.",
    'en': " The language of spiritual combat (“radically reject the devil”) does not replace pastoral and, where needed, professional accompaniment of young people.",
    'pt': " A linguagem de combate espiritual («rejeitem radicalmente o demónio») não substitui o acompanhamento pastoral e, quando necessário, profissional dos jovens."},
7: {'es': " La pureza se propone como virtud (castidad, CEC 2337–2350), no como motivo de escrúpulo o de estigmatización.",
    'en': " Purity is proposed as a virtue (chastity, CCC 2337–2350), not as a reason for scruples or stigmatization.",
    'pt': " A pureza propõe-se como virtude (castidade, CIC 2337–2350), não como motivo de escrúpulo ou estigmatização."},
8: {'es': " La consagración se encuentra en el impreso tras la oración final, sin rúbrica de frecuencia: se ofrece en el día 9. Una consagración a un santo no sustituye la consagración bautismal ni la de María.",
    'en': " In print the consecration follows the final prayer with no frequency rubric: it is offered on day 9. A consecration to a saint does not replace baptismal consecration or consecration to Mary.",
    'pt': " No impresso a consagração segue a oração final, sem rubrica de frequência: é oferecida no dia 9. Uma consagração a um santo não substitui a consagração batismal nem a consagração a Maria."},
}
days = []
for i, bd in enumerate(base['days']):
    d = {'dayNumber': bd['dayNumber'], 'theme': bd['theme'], 'scripture': bd['scripture']}
    txt = {l: day_text(l, i) for l in LANGS}
    d['meditation'] = txt; d['prayer'] = dict(txt)
    d['intentionGuidance'] = bd['intentionGuidance']
    if i == 0:
        d['editorialNote'] = NOTE1
        d['editorialSourceUrls'] = {l: URL for l in LANGS}
        d['editorialSourceUrl'] = None
    else:
        d['editorialNote'] = {l: GEN[l] + SPEC.get(i, {}).get(l, '') for l in LANGS}
    # keep the exact key order of the base file
    days.append({k: d[k] for k in bd.keys() if k in d} | {k: v for k, v in d.items() if k not in bd})
out = json.dumps({'days': days}, ensure_ascii=False, separators=(',',':')).encode() + b'\n'
open(f'{L}/out/096/096-candidate.json','wb').write(out)
print(len(out), hashlib.sha256(out).hexdigest())
