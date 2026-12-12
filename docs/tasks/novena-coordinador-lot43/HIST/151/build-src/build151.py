import json, sys, hashlib, os, re, difflib
sys.dont_write_bytecode = True
B = os.path.dirname(os.path.abspath(__file__)); L = os.path.dirname(B)
sys.path.insert(0, B)
import tr151 as T
base_raw = open(f'{L}/r2/app/src/main/assets/novenas/151.json','rb').read()
base = json.loads(base_raw)
LANGS = ('es','en','pt')
bp = {l: base['days'][0]['prayer'][l].split('\n\n') for l in LANGS}
cross_open = {l: bp[l][:2] for l in LANGS}
cross_close = {l: bp[l][-2:] for l in LANGS}
invoc = {l: bp[l][9] for l in LANGS}
pnag = {l: bp[l][6:9] for l in LANGS}
petition = {l: bp[l][3] for l in LANGS}
# ---- ES from Miles Christi transcription with listed corrections
body = open(f'{B}/mc_body.txt', encoding='utf8').read()
CORR = [('hermanasm','hermanas'),('Augustísmo','Augustísimo'),('mudno','mundo'),('queaba','quedaba'),('delicdas','delicadas'),
 ('castos pecos','castos pechos'),('Así coio','Así como'),('de fu Majestad','de su Majestad'),('un mal ombre','un mal hombre'),
 ('sus sus martirios','sus martirios'),('con tal silencio con tal silencio','con tal silencio'),('que que cuando','que cuando'),
 ('Cirujano,, quien','Cirujano, quien'),('quedándos con sus soldada pierna','quedándose con su soldada pierna'),('brazos ni manos','brazos ni manos'),
 ('frete,','frente,')]
applied = []
for a, b in CORR:
    if a in body and a != b:
        body = body.replace(a, b); applied.append((a, b))
open(f'{B}/corrections151.json','w',encoding='utf8').write(json.dumps(applied, ensure_ascii=False, indent=1))
parts = re.split(r'\n\n+', body)
idx_narr = [5,21,29,37,45,53,60,67,74]; idx_pray = [8,24,32,40,48,55,62,69,76]
ES = {}
ES['contrition'] = parts[1]; ES['allday'] = parts[3]; ES['final'] = parts[11]; ES['coll'] = parts[15]
ES['narr'] = [parts[i] for i in idx_narr]; ES['prayers'] = [parts[i] for i in idx_pray]
ES['sign'] = "Por la señal ✠ de la Santa Cruz, de nuestros ✠ enemigos, líbranos Señor ✠ Dios nuestro. En el nombre del Padre, y del Hijo ✠, y del Espíritu Santo. Amén."
ES['contrition_h'] = "Acto de contrición"; ES['allday_h'] = "Oración para todos los días"; ES['prayer_h'] = "Oración"; ES['final_h'] = "Oración final para todos los días"
ES['day_h'] = ["Día primero – 15 de julio","Día segundo – 16 de julio","Día tercero – 17 de julio","Día cuarto – 18 de julio","Día quinto – 19 de julio","Día sexto – 20 de julio","Día séptimo – 21 de julio","Día octavo – 22 de julio","Día noveno – 23 de julio"]
ES['estacion'] = parts[6]
ES['credo'] = ["Rezar un Credo a la Santísima Trinidad.", "Rézase un Credo a la Santísima Trinidad. Las demás oraciones se rezarán todos los días."]
ES['vr'] = ["℣. Ruega por nosotros, Bienaventurada Cristina.", "℟. Para que seamos dignos de las promesas de Jesucristo."]
ES['mortal'] = "Un Padre nuestro y Ave María por los que están en pecado mortal."
tr = {'es': ES, 'en': T.EN, 'pt': T.PT}
for l in ('en','pt'):
    t = tr[l]
    t['vr'] = [x.replace('V. ', '℣. ').replace('R. ', '℟. ') for x in t['vr']]
assert len(parts) == 78
def pp(x): return x.replace('\n', '\n\n')
def day_text(l, i):
    t = tr[l]
    out = list(cross_open[l]) + [t['sign'], t['contrition_h'], t['contrition'], t['allday_h'], t['allday'], petition[l]]
    out += [t['day_h'][i], pp(t['narr'][i])]
    if i < 5: out += [t['estacion']] + pnag[l]
    out += [t['prayer_h'], t['prayers'][i], t['credo'][0 if i == 0 else 1]]
    out += [t['final_h'], t['final'], t['vr'][0], t['vr'][1], t['prayer_h'], t['coll'], t['mortal']]
    if i >= 5: out += pnag[l][:2]
    out += [invoc[l]] + cross_close[l]
    return '\n\n'.join(out)
URL = 'https://wwwmileschristi.blogspot.com/2020/11/novena-en-honor-santa-cristina-la-admirable.html'
URL2 = 'https://apostoladopiedadpopular.blogspot.com/2018/03/novena-santa-cristina-la-admirable.html'
NOTE1 = {
'es': ("Novenario de Santa Cristina la Admirable, «abogada de las almas benditas del purgatorio y los pecadores arrepentidos». Testigo transcrito: blog Miles Christi (nov. 2020), texto completo con acto de contrición, oración para todos los días, relato y oración de cada día, oración final y rúbricas; segundo testigo parcial: Apostolado de la Piedad Popular (10-03-2018), con las nueve oraciones del día. Ambos coinciden en el texto de las nueve oraciones salvo grafía y erratas (informe). "
 "Fecha y autoría: el propio texto cita la «Vida y Prodigios de Santa Cristina Virgen la Admirable» del P. José Tercero, SJ, impresa en Puebla en 1726, y el Tratado del Purgatorio del P. Dimas Serpi, OFM; por tanto el novenario es posterior a 1726. Los dos blogs lo rotulan «compuesto por el P. José Tercero» (Año 1726), pero su prólogo habla de Tercero en tercera persona y de «quien este Novenario escribe» como otra persona: la vida de 1726 no prueba la autoría del novenario, que queda sin identificar. No se ha localizado el impreso original (edición, imprenta, páginas): se transcribe de los blogs. "
 "Derechos: sin aviso de derechos visible en ninguno de los dos blogs (consulta 12-12-2026); es texto del siglo XVIII o posterior de autor no identificado, pero no se afirma dominio público ni se acredita permiso. EN y PT: traducción propia a partir del ES. Se conservan las oraciones comunes (Padrenuestro, Avemaría, Gloria), las fórmulas de la cruz y la invocación del texto anterior; se retira la súplica moderna de la edición anterior (origen y permiso no acreditados), recuperable con el script de reversión. "
 "Rúbricas: Estación mayor (seis Padrenuestros, Avemarías y Glorias) solo impresa en los días 1–5 del testigo; Credo a la Trinidad en los 9 días; «las demás oraciones se rezarán todos los días»: acto de contrición, oración para todos los días, oración final y V/R se repiten en los nueve días. El testigo de 2018 prescribe en el día 1 «siete Padres nuestros, Aves Marías y Glorias, un Credo y una Salve»: variante no adoptada. "
 "Nota pastoral: el retorno a la vida y las visiones pertenecen al relato hagiográfico, no son hechos clínicos comprobados; los trastornos mentales no prueban posesión y merecen atención profesional; la penitencia cristiana no exige buscar dolor ni dañarse (CEC 2015, 2447); las almas del purgatorio están seguras de su salvación (CEC 1030–1032)."),
'en': ("Novenary to Saint Christina the Astonishing, “advocate of the blessed souls in purgatory and of repentant sinners”. Transcribed witness: Miles Christi blog (Nov. 2020), full text with act of contrition, prayer for every day, narrative and prayer for each day, final prayer and rubrics; second, partial witness: Apostolado de la Piedad Popular (10-03-2018), with the nine daily prayers. They agree on the text of the nine prayers apart from spelling and typos (report). "
 "Date and authorship: the text itself cites the “Vida y Prodigios de Santa Cristina Virgen la Admirable” by Fr José Tercero, SJ, printed at Puebla in 1726, and the Tratado del Purgatorio of Fr Dimas Serpi, OFM; the novenary is therefore later than 1726. Both blogs label it “composed by Fr José Tercero” (Year 1726), but its preface speaks of Tercero in the third person and of “whoever writes this Novenary” as someone else: the 1726 Life does not prove who wrote the novenary, whose author remains unidentified. The original print (edition, press, pages) has not been located: it is transcribed from the blogs. "
 "Rights: no rights notice is visible on either blog (consulted 12-12-2026); it is an eighteenth-century or later text by an unidentified author, but public domain is not claimed and no permission is verified. EN and PT: own translation from the Spanish. The common prayers (Our Father, Hail Mary, Glory Be), the sign-of-the-cross formulas and the invocation of the previous text are kept; the modern petition of the previous edition (origin and permission unverified) is removed and recoverable with the reversal script. "
 "Rubrics: the Greater Station (six Our Fathers, Hail Marys and Glory Bes) is printed only on days 1–5 of the witness; one Creed to the Trinity on all 9 days; “the other prayers are to be said every day”: act of contrition, prayer for every day, final prayer and V/R are repeated on all nine days. The 2018 witness prescribes on day 1 “seven Our Fathers, Hail Marys and Glory Bes, a Creed and a Salve”: a variant not adopted. "
 "Pastoral note: the return to life and the visions belong to the hagiographical account, not verified clinical facts; mental illness is not evidence of possession and deserves professional care; Christian penance does not require seeking pain or self-injury (CCC 2015, 2447); the souls in purgatory are assured of salvation (CCC 1030–1032)."),
'pt': ("Novenário de Santa Cristina, a Admirável, «advogada das almas benditas do purgatório e dos pecadores arrependidos». Testemunho transcrito: blogue Miles Christi (nov. 2020), texto completo com ato de contrição, oração para todos os dias, relato e oração de cada dia, oração final e rubricas; segundo testemunho parcial: Apostolado de la Piedad Popular (10-03-2018), com as nove orações do dia. Coincidem no texto das nove orações salvo grafia e gralhas (relatório). "
 "Data e autoria: o próprio texto cita a «Vida y Prodigios de Santa Cristina Virgen la Admirable» do P. José Tercero, SJ, impressa em Puebla em 1726, e o Tratado del Purgatorio do P. Dimas Serpi, OFM; logo o novenário é posterior a 1726. Os dois blogues intitulam-no «composto pelo P. José Tercero» (Ano 1726), mas o seu prólogo fala de Tercero na terceira pessoa e de «quem este Novenário escreve» como outra pessoa: a vida de 1726 não prova a autoria do novenário, que fica por identificar. Não se localizou o impresso original (edição, tipografia, páginas): transcreve-se dos blogues. "
 "Direitos: sem aviso de direitos visível em nenhum dos dois blogues (consulta 12-12-2026); é texto do século XVIII ou posterior de autor não identificado, mas não se afirma domínio público nem se comprova permissão. EN e PT: tradução própria a partir do espanhol. Mantêm-se as orações comuns (Pai-Nosso, Ave-Maria, Glória), as fórmulas da cruz e a invocação do texto anterior; retira-se a súplica moderna da edição anterior (origem e permissão não comprovadas), recuperável com o script de reversão. "
 "Rubricas: a Estação maior (seis Pais-Nossos, Ave-Marias e Glórias) só está impressa nos dias 1–5 do testemunho; um Credo à Trindade nos 9 dias; «as demais orações rezam-se todos os dias»: ato de contrição, oração para todos os dias, oração final e V/R repetem-se nos nove dias. O testemunho de 2018 prescreve no dia 1 «sete Pais-Nossos, Ave-Marias e Glórias, um Credo e uma Salve»: variante não adotada. "
 "Nota pastoral: o regresso à vida e as visões pertencem ao relato hagiográfico, não são factos clínicos comprovados; as perturbações mentais não provam possessão e merecem atenção profissional; a penitência cristã não exige procurar dor nem ferir-se (CIC 2015, 2447); as almas do purgatório estão seguras da sua salvação (CIC 1030–1032)."),
}
GEN = {
'es': "Relato y oración propios de este día en el novenario transcrito. Las visiones y prodigios pertenecen al relato hagiográfico. La oración final conserva lenguaje de su época sobre paganos, herejes y guerra contra el paganismo: hoy se reza como súplica por la paz, la unidad y la conversión, sin hostilidad hacia las personas (Nostra aetate 2; Dignitatis humanae 2).",
'en': "Narrative and prayer proper to this day in the transcribed novenary. The visions and prodigies belong to the hagiographical account. The final prayer keeps the language of its time about pagans, heretics and war against paganism: today it is prayed as a plea for peace, unity and conversion, without hostility toward persons (Nostra aetate 2; Dignitatis humanae 2).",
'pt': "Relato e oração próprios deste dia no novenário transcrito. As visões e prodígios pertencem ao relato hagiográfico. A oração final conserva linguagem do seu tempo sobre pagãos, hereges e guerra contra o paganismo: hoje reza-se como súplica pela paz, pela unidade e pela conversão, sem hostilidade para com as pessoas (Nostra aetate 2; Dignitatis humanae 2).",
}
SPEC = {
4: {'es': " El día 5 describe penitencias extremas y autolesión: son parte del relato, no un modelo a imitar; quien sufra pensamientos de dañarse debe pedir ayuda profesional y pastoral.",
    'en': " Day 5 describes extreme penances and self-harm: they belong to the narrative and are not a model to imitate; anyone troubled by thoughts of self-harm should seek professional and pastoral help.",
    'pt': " O dia 5 descreve penitências extremas e autolesão: fazem parte do relato e não são modelo a imitar; quem sofra pensamentos de se ferir deve pedir ajuda profissional e pastoral."},
5: {'es': " La Estación mayor no está impresa en los días 6–9 del testigo; no se ha añadido por conjetura.",
    'en': " The Greater Station is not printed on days 6–9 of the witness; it has not been added by conjecture.",
    'pt': " A Estação maior não está impressa nos dias 6–9 do testemunho; não foi acrescentada por conjetura."},
}
days = []
for i, bd in enumerate(base['days']):
    txt = {l: day_text(l, i) for l in LANGS}
    d = {'dayNumber': bd['dayNumber'], 'theme': bd['theme'], 'scripture': bd['scripture'], 'meditation': txt, 'prayer': dict(txt),
         'intentionGuidance': bd['intentionGuidance']}
    d['editorialNote'] = NOTE1 if i == 0 else {l: GEN[l] + SPEC.get(i, {}).get(l, '') for l in LANGS}
    d['editorialSourceUrl'] = URL
    d['editorialNoteBeforePrayer'] = bd['editorialNoteBeforePrayer']
    days.append(d)
    assert list(d.keys()) == list(bd.keys())
out = json.dumps({'days': days}, ensure_ascii=False, separators=(',',':')).encode() + b'\n'
open(f'{L}/out/151/151-candidate.json','wb').write(out)
print(len(out), hashlib.sha256(out).hexdigest(), applied)
