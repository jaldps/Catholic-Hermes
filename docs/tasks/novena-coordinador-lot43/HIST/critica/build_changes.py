#!/usr/bin/env python3
# Genera out/critica/CAMBIOS-PROPUESTOS.csv a partir del snapshot R2 en ../../r2 (solo lectura).
# Ejecutar: python3 -I build_changes.py   (cada "antes" se comprueba como subcadena literal del campo R2)
import csv, json, glob, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
B = os.path.join(ROOT, 'r2', 'app', 'src', 'main', 'assets', 'novenas') + os.sep
MATRIX = os.path.join(ROOT, 'r2', 'docs', 'tasks', 'NOVENA-PHASE2-SOURCE-MATRIX.csv')

IDX = json.load(open(B + 'index.json'))
IX = {e['bodyFile'][:3]: e for e in IDX}
PROV = {}
for f in glob.glob(B + 'provenance/*.json'):
    for e in json.load(open(f)):
        PROV[e['id']] = e
BODY = {}


def body(i):
    if i not in BODY:
        BODY[i] = json.load(open(B + i + '.json'))['days']
    return BODY[i]


ROWS = []
ERR = []


def add(id_, dia, lang, campo, antes, despues, just, clase):
    ROWS.append(dict(id=id_, dia=dia, idioma=lang, campo=campo, antes=antes, despues=despues, justificacion=just, clase=clase))


def check(id_, dia, lang, campo, text, antes):
    if antes and antes not in text:
        ERR.append((id_, dia, lang, campo, antes[:80]))


def field(i, day, name, lang):
    d = body(i)[day - 1]
    v = d.get(name)
    return v[lang] if isinstance(v, dict) else v


def note_row(i, days, lang, antes, despues, just, clase, campo='editorialNote'):
    for dy in days:
        t = field(i, dy, campo, lang)
        check(i, dy, lang, campo, t or '', antes)
    add(i, '-'.join(map(str, [days[0], days[-1]])) if len(days) > 1 else str(days[0]), lang, campo, antes, despues, just, clase)


def both_prayer(i, day, lang, antes, despues, just, clase):
    for f in ('prayer', 'meditation'):
        check(i, day, lang, f, field(i, day, f, lang), antes)
    add(i, str(day), lang, 'prayer+meditation (campos idénticos)', antes, despues, just, clase)


def pv(i_index_key, name, lang):
    e = IX[i_index_key]
    return PROV[e['id']][name][lang]


# --------------------------------------------------------------------------------------------
# 132 San Sebastián
# --------------------------------------------------------------------------------------------
tail132 = 'por nosso Senhor Jesus Cristo, que convosco vive e reina na unidade do Espírito Santo por todos os séculos dos séculos. Amém.'
latin132 = ('Antífona e oração final do impresso (após o nono dia)\n\n'
            'Antífona. Bem-aventurado sois, e bem vos irá, egrégio mártir Sebastião, porque com os santos vos alegrareis e com os anjos exultareis eternamente.\n\n'
            'V. Rogai por nós, bem-aventurado Sebastião.\nR. Para que sejamos feitos dignos das promessas de Cristo.\n\n'
            'Oremos. Ó Deus, que, pelos méritos do bem-aventurado e gloriosíssimo mártir Sebastião, fizestes recuar a peste mortífera dos homens: concedei-nos propício que, celebrando nós a sua memória, sejamos livres de toda peste, tribulação e morte súbita. Por Cristo, nosso Senhor. Amém.')
d9 = field('132', 9, 'prayer', 'pt')
assert d9.rstrip().endswith(tail132)
both_prayer('132', 9, 'pt', tail132, tail132 + '\n\n' + latin132,
            'OMISSÃO no PT instalado. O impresso de Cartaya (p. 14; PDF pág. 16, lido a 220 dpi) fecha a novena com «Antiphona. Beatus es, et bene tibi erit, Egregie Martir Sebastiane, quia cum Sanctis gaudebis, et cum Angelis exultabis in aeternum. V. Ora pro nobis beate Sebastiane. R. Ut digni efficiamur promissionibus Christi. Oremus. Deus, qui meritis Beatissimi (sic: Beatisimi), ac Gloriosissimi Martiris tui Sebastiani pestem hominum mortiferam revocasti: Concede propitius, ut qui ejus commemorationem colimus, ab omni peste, tribulatione, et morte subitanea liberemur. Per Christum Dominum nostrum. Amen.» Está dentro das pp. 3–13 declaradas? NÃO: está em p. 14, fora do intervalo citado. Colocada só no D9 porque o impresso a põe após o «Dia nono» sem dizer que se repita; se Chaty preferir repeti-la nos nove dias deve declará-lo (a rubrica do impresso não o diz). Tradução do latim: própria (esta revisão); «revocasti» traduzido «fizestes recuar» (literal «chamastes de volta»).',
            'I (restauração documentada)')
note_row('132', [9], 'pt',
         'Os relatos do martírio pertencem à tradição hagiográfica.',
         'Os relatos do martírio pertencem à tradição hagiográfica. A antífona, o versículo e a oração final (em latim no impresso, p. 14) são tradução própria e o impresso os apresenta depois do nono dia.',
         'Declarar na nota do D9 a origem e a língua do acréscimo; mesmo campo que já está antes da oração (editorialNoteBeforePrayer=true).', 'I')
both_prayer('132', 2, 'pt', 'e de que vosso santo corpo desnudo fosse coberto', 'e de ter vosso santo corpo desnudo coberto',
            'Sintaxe: «tormento de ser amarrado ... e de que ... fosse coberto» não é português correto; o espanhol é «y que tu santo Cuerpo desnudo fuese cubierto» (mesma estrutura frouxa). «de ter ... coberto» preserva o sentido sem acrescentar verbo de visão.', 'A (correção segura)')
both_prayer('132', 8, 'pt', 'com uma paciência imponderável', 'com uma paciência inestimável',
            'Falso amigo: «imponderable» (esp. séc. XVIII) = que não se pode avaliar bastante; em PT «imponderável» soa a «imprevisível/sem peso». OPCIONAL, baixa prioridade.', 'A (opcional)')
es132 = field('132', 1, 'editorialNote', 'es')
en132 = field('132', 1, 'editorialNote', 'en')
note_row('132', list(range(1, 10)), 'es', es132,
         'Forma breve repetida durante nueve días; se desarrollan las tres oraciones tradicionales (Padrenuestro, Avemaría y Gloria) en su posición original. La narración de las flechas pertenece a la tradición hagiográfica del martirio: la fe no garantiza inmunidad física ni exige exponerse al daño, tolerar violencia o renunciar a atención médica. El santo intercede ante Dios. En portugués se ofrece otra forma, más extensa e histórica (Cartaya, siglo XVIII).',
         'Quitar del texto lector las referencias a otros sitios («coincidente con Intercede», «The Catholic Handbook», «no son omisiones demostradas») y la frase de licencia; la reserva de derechos NO se borra: pasa a procedencia (fila siguiente). Se añade que el PT es otra familia para que el lector ES/EN no crea que ve el mismo texto.', 'B/R (retirada de aviso editorial, reubicado)')
note_row('132', list(range(1, 10)), 'en', en132,
         'A short form repeated for nine days; the three traditional prayers (Our Father, Hail Mary, Glory Be) are written out in their original position. The account of the arrows belongs to the hagiographic tradition of the martyrdom: faith does not guarantee physical immunity or require exposure to harm, tolerance of violence or refusal of medical care. The saint intercedes with God. A longer, historical form is offered in Portuguese (Cartaya, 18th century).',
         'Idem para EN.', 'B/R')
for lang, extra in (('es', ' No se acredita licencia del texto moderno ni se conoce su autor o edición original (cotejado con Intercede y The Catholic Handbook, que publica una variante más extensa; no se demuestran omisiones).'),
                    ('en', ' No licence is established for the modern text and its author and original edition are unknown (compared with Intercede and The Catholic Handbook, which publishes a longer variant; no omissions are demonstrated).')):
    o = pv('132', 'origin', lang)
    add('132', 'provenance', lang, 'provenance.origin', o, o + extra,
        'Destino de lo retirado de la nota lectora: la reserva de derechos y el cotejo con terceros se conservan, pero en procedencia y no como texto de oración.', 'R (reubicación, sin acreditar derechos)')
note_row('132', [1], 'pt', '(Jo 9,1–3; CIC 1505)', '(Jo 9,1–3; cf. CIC 1502 e 1505)',
         'CIC 1502 recorda a relação genérica entre enfermidade e pecado que o Antigo Testamento atesta; completa a distinção que Jo 9,1–3 faz entre pecado em geral e culpa pessoal do doente. CITADO de memória, sem verificar nesta sessão.', 'B')
# index title/patron
t = IX['132']
add('132', 'index', 'pt', 'title.pt', t['title']['pt'], 'Novena a São Sebastião', 'O subtítulo «Fortaleza e Proteção» não consta do impresso Cartaya (título real: «Novena del glorioso mártir San Sebastián, abogado contra la peste»); é resíduo da forma moderna.', 'A')
add('132', 'index', 'pt', 'patron.pt', t['patron']['pt'], 'Santo padroeiro dos soldados e dos esportistas; invocado contra a peste', 'O campo repete o título; falta o conteúdo de «padroeiro». Alinha com ES/EN e com o próprio impresso («abogado contra la peste»).', 'A')
add('132', 'index', 'es', 'patron.es', t['patron']['es'], 'Santo patrón de los soldados y los deportistas; invocado contra la peste', 'Quitar «las pruebas difíciles» y «quienes desean una muerte santa»: ni el impreso de Cartaya ni el Martirologio atestiguan ese patronazgo (en Cartaya aparece solo la petición de preservación de la «muerte súbita» en la oración final).', 'B')
add('132', 'index', 'en', 'patron.en', t['patron']['en'], 'Patron saint of soldiers and athletes; invoked against the plague', 'Idem.', 'B')

# --------------------------------------------------------------------------------------------
# 210 Sagrado Corazón
# --------------------------------------------------------------------------------------------
o = pv('210', 'origin', 'pt')
add('210', 'provenance', 'pt', 'provenance.origin',
    'Edição histórica portuguesa: tradução própria de Remigio Vilariño',
    'Tradução portuguesa própria de edição histórica espanhola: Remigio Vilariño',
    'INEXATIDÃO: Vilariño 1923 é edição espanhola (Bilbao, El Mensajero del Corazón de Jesús); não existe «edição histórica portuguesa». Verificado no djvu de archive.org (pp. 349–354).', 'A')
check('210', 'prov', 'pt', 'origin', o, 'Edição histórica portuguesa: tradução própria de Remigio Vilariño')
add('210', 'provenance', 'pt', 'provenance.origin', 'mesma família da forma espanhola abreviada existente', 'mesma família da adaptação espanhola existente (nove orações particulares distintas)',
    'INEXATIDÃO: o ES instalado tem nove orações particulares diferentes (verificado: 9 prayer distintos em ES), não é «abreviada».', 'A')
check('210', 'prov', 'pt', 'origin', o, 'mesma família da forma espanhola abreviada existente')
h = pv('210', 'history', 'pt')
check('210', 'prov', 'pt', 'history', h, 'A edição histórica portuguesa contém')
add('210', 'provenance', 'pt', 'provenance.history', 'A edição histórica portuguesa contém', 'A edição histórica espanhola, aqui traduzida, contém', 'Idem (mesma inexatidão).', 'A')
n = field('210', 1, 'editorialNote', 'pt')
note_row('210', [1], 'pt', 'Edição histórica portuguesa, distinta da série de meditações anteriormente disponível: tradução própria de Remigio',
         'Tradução portuguesa própria de edição histórica espanhola, distinta da série de meditações anteriormente disponível: Remigio',
         'Mesma inexatidão, agora no texto leitor.', 'A')
note_row('210', [1], 'pt', 'A forma já presente em espanhol pertence a esta família, mas ES e EN permanecem inalterados.',
         'A forma já presente em espanhol é uma adaptação local desta família (nove orações particulares); ES e EN permanecem inalterados. O marcador «(mencione o pedido aqui…)» corresponde à rubrica «Petición» do impresso.',
         'Corrige «abreviada» e declara o marcador de petição (não declarado hoje).', 'A/B')
both_prayer('210', 7, 'pt', 'pelo qual o Pai eterno ofereceu que ouviria sempre nossas orações', 'pelo qual o Pai eterno prometeu que ouviria sempre nossas orações',
            'FALSO AMIGO com peso doutrinal: «ofreció» (impresso, séc. XX) = «prometió». «Ofereceu» em PT apaga que a oração atribui ao Pai uma PROMESSA; a nota do D7 já a qualifica como atribuição sem fonte, por isso o texto deve dizer o que o impresso diz. Impresso (p. 353) lido no djvu: «por el cual ofreció el Eterno Padre que oiría siempre nuestras oraciones, diciendo: «Piden [Pídeme] por el Corazón de mi amantísimo Hijo Jesús…».', 'A (correção segura)')
both_prayer('210', 7, 'es', 'diciendo, Pídeme por el Corazón de mi amantísimo Hijo Jesús; por este Corazón te oiré, y alcanzarás cuanto me pides.',
            'diciendo: «Pídeme por el Corazón de mi amantísimo Hijo Jesús; por este Corazón te oiré, y alcanzarás cuanto me pides».',
            'Falta marcar la cita atribuida al Padre (el impreso usa «…»; el PT instalado sí las usa). Sin comillas, el ES presenta como palabra directa de Dios lo que la nota llama «atribución no bíblica».', 'A')
add('210', '7', 'es', 'editorialNoteBeforePrayerLanguages', "['pt']", "['pt', 'es']",
    'La nota de D7 (promesa atribuida al Padre) debe verse ANTES de la oración también en ES; hoy solo PT.', 'B')
sh_es = 'La adoración se dirige a la persona divina de Cristo, Verbo encarnado (CEC 478); la petición está subordinada a la voluntad de Dios, sin garantía de un resultado temporal.'
long_es = 'Reposición parcial de la familia del Devocionario completo de Remigio Vilariño, S.J., 5.ª ed., Bilbao, 1923, pp. 349–354. Se conserva la versión española local de las oraciones y se restituyen la rúbrica de p. 349, tres Padrenuestros y tres Avemarías, y la conclusión castellana de p. 351. No se añade indulgencia histórica ni se identifica esta adaptación con el impreso literal. '
note_row('210', [2, 3, 4, 5, 6, 8, 9], 'es', long_es, '',
         'En D2–D9 (salvo D1 y D7 con texto propio) la nota ES repite ocho veces el párrafo de procedencia; el lector solo necesita la línea doctrinal. La procedencia queda íntegra en D1 y en provenance. Misma estructura que ya usa PT (D2–9 solo pastoral).', 'B/R')
note_row('210', [7], 'es', long_es, '', 'Idem en D7 (se conserva la frase específica del D7 sobre el dicho atribuido al Padre).', 'B/R')
note_row('210', [1], 'es', 'Reposición parcial de la familia del Devocionario completo de Remigio Vilariño, S.J., 5.ª ed., Bilbao, 1923, pp. 349–354 (facsímil:',
         'Versión española local de la familia del Devocionario completo de Remigio Vilariño, S.J., 5.ª ed., Bilbao, 1923, pp. 349–354 (facsímil:',
         'Lenguaje lector: «Reposición parcial» es jerga del expediente.', 'B')
en210 = 'Author, exact translation and reuse rights remain unverified. '
for dy in range(1, 10):
    check('210', dy, 'en', 'editorialNote', field('210', dy, 'editorialNote', 'en'), en210)
add('210', '1-9', 'en', 'editorialNote', en210, '', 'Aviso de derechos dentro del texto lector: se traslada a procedencia (fila siguiente); NO se retira como reserva de fondo.', 'R (reubicación)')
oe = pv('210', 'origin', 'en')
add('210', 'provenance', 'en', 'provenance.origin', oe, oe + ' Author, exact translation and reuse rights of the English form are not established.', 'Destino del aviso retirado de la nota lectora.', 'R')
oes = pv('210', 'origin', 'es')
add('210', 'provenance', 'es', 'provenance.origin', oes,
    'Devoción al Sagrado Corazón (siglo XVII, Paray-le-Monial). La forma española local pertenece a la familia del Devocionario completo de Remigio Vilariño, S.J. (Bilbao, 1923, pp. 349–354), en adaptación; la forma inglesa (Novena eficaz, asociada por tradición al padre Pío, de autor desconocido) es otra familia.',
    'INEXATIDÃO/LECTOR: el origen ES describe la forma inglesa (padre Pío) y no la española instalada, que es Vilariño. EN conserva su origen actual.', 'A')
t = IX['210']
add('210', 'index', 'es', 'patron.es', t['patron']['es'], 'Devoción al Sagrado Corazón de Jesús; intenciones del Apostolado de la Oración',
    'ERROR DOCTRINAL DE ETIQUETA: «Santo patrón de» no se aplica a Cristo; el Apostolado de la Oración es una obra dedicada al Corazón de Jesús, no al revés.', 'A')
add('210', 'index', 'en', 'patron.en', t['patron']['en'], 'Devotion to the Sacred Heart of Jesus; intentions of the Apostleship of Prayer', 'Idem.', 'A')
add('210', 'index', 'pt', 'title.pt', t['title']['pt'], 'Novena ao Sagrado Coração de Jesus', 'Residuo «Amor Divino» sin base en Vilariño (título impreso: «Novena al Sagrado Corazón de Jesús»).', 'A')
dd = field('210', 3, 'prayer', 'pt')
add('210', '3', 'pt', 'prayer+meditation', 'se for para maior glória de Deus…', 'se for para maior glória de Deus [, vosso culto e bem da minha alma. Amém]…',
    'OPCIONAL (decisión de Chaty): el impreso corta la fórmula con puntos suspensivos y remite a la misma cláusula de los otros ocho días. Completarla entre corchetes, declarada, no inventa texto (idéntica en D1, D2, D4–D9). Sin completarla el lector ve una oración sin «Amém» antes de los PN/AM.', 'C (decisión)')
check('210', 3, 'pt', 'prayer', dd, 'se for para maior glória de Deus…')

# --------------------------------------------------------------------------------------------
# 215 Niño de Atocha
# --------------------------------------------------------------------------------------------
tail = {
    'es': ' Disposición editorial ratificada: oración común inicial, propias del día, oración común final y ofrecimiento mariano; no se atribuye este orden a una rúbrica inequívoca del impreso. La indicación general de p. 7 rige las nueve jornadas; D2–6 reiteran la petición y D7–9 no la repiten expresamente. El Gloria se menciona en D3–9; no se añade en D1–2. El orden de las comunes es editorial, conforme a la ratificación.',
    'en': ' Approved editorial arrangement: common opening prayer, proper daily prayers, common closing prayer and Marian offering; this is not claimed to be an unambiguous rubric in the print. The general rubric on p. 7 applies to the nine days; D2–6 repeat the petition instruction and D7–9 do not explicitly repeat it. The Glory Be is mentioned on D3–9, not added on D1–2. The order of common prayers is an approved editorial arrangement.',
    'pt': ' Disposição editorial ratificada: oração comum inicial, próprias do dia, oração comum final e oferecimento mariano; não se atribui esta ordem a uma rubrica inequívoca do impresso. A rubrica geral da p. 7 aplica-se aos nove dias; D2–6 repetem a indicação do pedido e D7–9 não a reiteram expressamente. O Glória é mencionado em D3–9; não se acrescenta em D1–2. A ordem das comuns é editorial, conforme a ratificação.',
}
new_d1 = {
    'es': ' Orden de las oraciones: disposición editorial de esta edición (oración común inicial, propias del día, oración común final y ofrecimiento mariano); el impreso no lo fija con claridad. El Gloria se indica a partir del día 3.',
    'en': ' Order of prayers: an editorial arrangement of this edition (common opening prayer, proper daily prayers, common closing prayer and Marian offering); the print does not fix it clearly. The Glory Be is indicated from day 3.',
    'pt': ' Ordem das orações: disposição editorial desta edição (oração comum inicial, próprias do dia, oração comum final e oferecimento mariano); o impresso não a fixa com clareza. O Glória é indicado a partir do dia 3.',
}
d1x = {'es': ' El «Acto de contrición» se dirige al Niño Jesús y no sustituye el sacramento de la Penitencia cuando hay pecado grave (CEC 1456). El saludo atribuido al arcángel Gabriel une Lc 1,28 con las palabras de Isabel (Lc 1,42). Llamar «Padre» al Niño se apoya en Is 9,5 («Padre eterno»).',
       'en': ' The “Act of contrition” is addressed to the Child Jesus and does not replace the sacrament of Penance where there is grave sin (CCC 1456). The greeting attributed to the Archangel Gabriel joins Lk 1:28 with the words of Elizabeth (Lk 1:42). Calling the Child “Father” rests on Isaiah 9:5 (“Everlasting Father”).',
       'pt': ' O «Ato de contrição» dirige-se ao Menino Jesus e não substitui o sacramento da Penitência quando há pecado grave (CIC 1456). A saudação atribuída ao arcanjo Gabriel une Lc 1,28 com as palavras de Isabel (Lc 1,42). Chamar «Pai» ao Menino apoia-se em Is 9,6 («Pai para sempre»).'}
for lang in ('es', 'en', 'pt'):
    note_row('215', [1], lang, tail[lang], new_d1[lang] + d1x[lang],
             'Retirada de la reserva editorial ratificada del texto lector («ratificada/ratificación», referencias internas a D2–6/D7–9 y a la p. 7). El orden sigue declarado como editorial; el detalle del impreso queda en el expediente. No toca derechos ni acredita el orden como rúbrica del impreso. ADEMÁS añade tres aclaraciones del D1 que faltan (verificadas en facsímil p. 7): (a) el saludo de Gabriel mezcla Lc 1,28 y 1,42; (b) el acto de contrición se dirige al Niño y no sustituye la Penitencia (CEC 1456, CITADO); (c) «Padre» aplicado al Niño (Is 9,5 ES/EN; 9,6 PT/Vulgata: CITADO).', 'R + B (retirada de reserva ratificada y aclaración)')
    note_row('215', list(range(2, 10)), lang, tail[lang], '',
             'D2–D9 repiten el mismo bloque técnico; D1 ya lo declara.', 'R')
add('215', '1', 'es', 'editorialNote', 'se conservan en el expediente histórico, no como concesión vigente ni oración diaria.',
    'no se incluyen en la aplicación: no son concesión vigente ni oración diaria.', '«expediente histórico» es inaccesible para el lector.', 'B')
check('215', 1, 'es', 'editorialNote', field('215', 1, 'editorialNote', 'es'), 'se conservan en el expediente histórico, no como concesión vigente ni oración diaria.')
add('215', '1', 'en', 'editorialNote', 'remain in the documentary dossier, not as a current grant or daily prayer.', 'are not included in the app: they are not a current grant or a daily prayer.', 'Idem EN.', 'B')
check('215', 1, 'en', 'editorialNote', field('215', 1, 'editorialNote', 'en'), 'remain in the documentary dossier, not as a current grant or daily prayer.')
add('215', '1', 'pt', 'editorialNote', 'ficam no expediente, não como concessão vigente nem oração diária.', 'não são incluídas no aplicativo: não são concessão vigente nem oração diária.', 'Idem PT.', 'B')
check('215', 1, 'pt', 'editorialNote', field('215', 1, 'editorialNote', 'pt'), 'ficam no expediente, não como concessão vigente nem oração diária.')
# jornadas
ph = {'es': 'Las peregrinaciones imaginadas de la infancia y los relatos de favores pertenecen a la piedad popular, no son afirmaciones del Evangelio ni milagros comprobados aquí.',
      'en': 'The imagined journeys of his infancy and the accounts of favors belong to popular devotion, not to the Gospel or miracles verified here.',
      'pt': 'As peregrinações imaginadas da infância e os relatos de favores pertencem à piedade popular, não são afirmações do Evangelho nem milagres aqui comprovados.'}
phn = {'es': 'Las «jornadas» o peregrinaciones sitúan al Niño, aún en el seno de María, en escenas de su infancia, de su vida pública y de su Pasión (Naín, el pozo de Sicar, los diez leprosos, el Tabor, Jerusalén): son meditación devota imaginada, no cronología evangélica. Los relatos de favores pertenecen a la piedad popular, no son afirmaciones del Evangelio ni milagros comprobados aquí.',
       'en': 'The “journeys” place the Child, still in Mary’s womb, in scenes of his infancy, public life and Passion (Nain, Jacob’s well, the ten lepers, Tabor, Jerusalem): they are imagined devout meditation, not Gospel chronology. The accounts of favors belong to popular devotion, not to the Gospel or miracles verified here.',
       'pt': 'As «jornadas» ou peregrinações situam o Menino, ainda no seio de Maria, em cenas da infância, da vida pública e da Paixão (Naim, o poço de Sicar, os dez leprosos, o Tabor, Jerusalém): são meditação devota imaginada, não cronologia evangélica. Os relatos de favores pertencem à piedade popular, não são afirmações do Evangelho nem milagres aqui comprovados.'}
for lang in ('es', 'en', 'pt'):
    note_row('215', list(range(1, 10)), lang, ph[lang], phn[lang],
             'El texto de las propias del día coloca episodios de la vida pública (Naín, Samaría y los leprosos, el pozo de Sicar, el Tabor, Jerusalén y la Pasión) en la «jornada» del Niño en el seno materno. La nota actual dice «peregrinaciones imaginadas de la infancia», que no describe ese desajuste cronológico y Cristológico; solo D6 lo menciona. CONTRASTADO con la transcripción R2 (D1–D9 ES) y, para D1 y D2, con el facsímil COLSAN (pp. 7 y 9).', 'B')
fa = {'es': 'Las expresiones antiguas sobre el demonio no permiten', 'en': 'Period language about the devil does not justify', 'pt': 'A linguagem de época sobre o demônio não permite'}
d3x = {'es': ' La jaculatoria sobre los presos («les perdonas sus culpas dándoles la salvación») no significa perdón o salvación sin arrepentimiento, reparación y sacramentos (CEC 1451–1453).',
       'en': ' The invocation about prisoners (“you forgive their sins, granting them salvation”) does not mean forgiveness or salvation without repentance, reparation and the sacraments (CCC 1451–1453).',
       'pt': ' A jaculatória sobre os presos («perdoas as suas culpas dando-lhes a salvação») não significa perdão ou salvação sem arrependimento, reparação e sacramentos (CIC 1451–1453).'}
for lang in ('es', 'en', 'pt'):
    cur = field('215', 3, 'editorialNote', lang)
    # ancla: último frase específica del D3
    anc = {'es': 'Nadie debe exponerse al peligro esperando un prodigio.', 'en': 'One should not expose oneself to danger expecting a wonder.', 'pt': 'Ninguém deve se expor ao perigo esperando um prodígio.'}[lang]
    note_row('215', [3], lang, anc, anc + d3x[lang], 'La jaculatoria D3 (ES: «Y les perdonas sus culpas / Dándoles la salvación») es la única afirmación de salvación sin condiciones del ciclo y no tiene nota propia.', 'B')
both_prayer('215', 1, 'es', 'la devoción a la Sagrado Familia', 'la devoción a la Sagrada Familia',
            'Errata del propio impreso («á la Sagrado Familia», facsímil COLSAN p. 7, leído a 130 dpi). Corrección ortográfica segura; si Chaty prefiere fidelidad literal, conservar y no tocar.', 'A (opcional)')
add('215', 'provenance', 'es', 'approval', PROV[IX['215']['id']]['approval']['es'], 'Piedad popular; este texto histórico no cuenta con aprobación eclesiástica específica.',
    'El campo está vacío: un lector puede suponer lo contrario. Es una declaración negativa verificable (no se ha hallado aprobación), no una afirmación de aprobación.', 'B')
add('215', 'provenance', 'en', 'approval', PROV[IX['215']['id']]['approval']['en'], 'Popular devotion; this historical text has no specific ecclesiastical approval.', 'Idem.', 'B')
add('215', 'provenance', 'pt', 'approval', PROV[IX['215']['id']]['approval']['pt'], 'Piedade popular; este texto histórico não conta com aprovação eclesiástica específica.', 'Idem.', 'B')

# --------------------------------------------------------------------------------------------
# 127 Frassati
# --------------------------------------------------------------------------------------------
for lang, mark_key in (('es', 'El sitio pide'), ('en', 'The site asks'), ('pt', 'O site pede')):
    n = field('127', 1, 'editorialNote', lang)
    i = n.find(mark_key)
    antes = n[i:]
    keep = {'es': 'La fuente se cita arriba y el sitio solicita que se indique. No se ha confirmado el origen de todas las palabras atribuidas al santo.',
            'en': 'The source is credited above, as the site requests. The origin of all the words attributed to the saint has not been confirmed.',
            'pt': 'A fonte é citada acima, como o site solicita. Não se confirmou a origem de todas as palavras atribuídas ao santo.'}[lang]
    add('127', '1', lang, 'editorialNote', antes, keep,
        'Los avisos de derechos (filiación con Deeter, FrassatiUSA/Associazione) son contenido de procedencia, no de la nota lectora de la primera jornada; el lector conserva el crédito de la fuente y la reserva sobre las palabras atribuidas. NADA se afirma sobre derechos. Los textos retirados pasan a provenance.origin (fila siguiente).', 'R (reubicación)')
    check('127', 1, lang, 'editorialNote', n, antes)
rights127 = {'es': ' El sitio pide indicar la fuente (https://www.piergiorgio.com.br/?page_id=520). No se acredita el alcance de derechos de traducciones o ediciones de terceros; FrassatiUSA atribuye los derechos de su edición a la Associazione Pier Giorgio Frassati y ese permiso no se presume extensivo a este formulario. Se ha señalado una semejanza con la novena del P. Timothy Deeter sin que conste filiación.',
             'en': ' The site asks users to credit the source (https://www.piergiorgio.com.br/?page_id=520). The scope of rights in translations or third-party editions is not established; FrassatiUSA credits the rights in its edition to the Associazione Pier Giorgio Frassati and that permission is not presumed to extend to this form. A similarity to Fr Timothy Deeter’s novena has been noted without established descent.',
             'pt': ' O site pede indicação da fonte (https://www.piergiorgio.com.br/?page_id=520). Não se comprova o alcance dos direitos de traduções ou edições de terceiros; a FrassatiUSA credita os direitos de sua edição à Associazione Pier Giorgio Frassati e não se presume que essa autorização abranja este formulário. Assinalou-se uma semelhança com a novena do Pe. Timothy Deeter, sem filiação demonstrada.'}
jose127 = {'es': 'Jose ratificó esta base y la atribución; no se afirma filiación con Deeter ni licencia de terceros.',
           'en': 'Jose approved this source and attribution; no claim of descent from Deeter or third-party licence.',
           'pt': 'Jose ratificou esta base e a atribuição; não se afirma filiação a Deeter nem licença de terceiros.'}
jose127n = {'es': 'Base y atribución adoptadas por decisión editorial de la aplicación; no se afirma filiación con Deeter ni licencia de terceros.',
            'en': 'Source and attribution adopted by editorial decision of the app; no claim of descent from Deeter or third-party licence.',
            'pt': 'Base e atribuição adotadas por decisão editorial do aplicativo; não se afirma filiação a Deeter nem licença de terceiros.'}
for lang in ('es', 'en', 'pt'):
    o = pv('127', 'origin', lang)
    check('127', 'prov', lang, 'origin', o, jose127[lang])
    add('127', 'provenance', lang, 'provenance.origin', jose127[lang], jose127n[lang] + rights127[lang],
        'Retirada de la reserva editorial ratificada («Jose ratificó»): la ratificación es un hecho del proyecto, no un dato para el lector, y el nombre propio no debe figurar en la app. Se conserva íntegra la reserva de DERECHOS (que no es la ratificada).', 'R (retirada de reserva ratificada)')
fr = {'es': ('Ayúdame a salir del dolor presente de tal manera que mi alma pueda vaciarse', 'Ayúdame a emerger en el dolor presente de tal manera que mi alma pueda vaciarse'),
      'en': ('Help me to emerge from my present sorrow so that my soul may empty itself', 'Help me to emerge in my present sorrow so that my soul may empty itself')}
for lang in ('es', 'en'):
    both_prayer('127', 2, lang, fr[lang][0], fr[lang][1],
                'DESACUERDO ENTRE IDIOMAS no resuelto: el testigo brasileño (consultado el 12-12-2026 en piergiorgio.com.br/?p=167, leído en esta sesión) dice «emergir NA dor presente»; ES/EN dicen «salir DEL dolor / emerge FROM», lo que además contradice la frase anterior («afrontar mi dolor, sin evitarlo»). Opción recomendada (decisión de Chaty): alinear ES/EN al testigo («emerger en») con la nota de lectura difícil ya existente, en vez de conservar una traducción que invierte la preposición. Alternativa: conservar y subrayarlo en la nota. NO conjeturar «imergir/immerse» (no hay segundo testigo accesible: frassatiusa.org devolvió 403).', 'C (decisión; propuesta de alinear al testigo)')
for dy in (5, 8, 9):
    add('127', str(dy), 'es/en/pt', 'editorialNoteBeforePrayer', '(ausente)', 'true',
        {5: 'D5: «destruir la personalidad» y «sin ese fuego no seríamos cristianos» se leen antes de la nota; la nota lo matiza y debe verse antes de la oración.',
         8: 'D8: «enséñame a guardar silencio ante las humillaciones y las críticas injustas»; la nota (no obliga a callar abusos) debe verse antes.',
         9: 'D9: «aceptar los sufrimientos que me son infligidos»; la nota (no significa buscar sufrimiento ni permanecer en peligro) debe verse antes.'}[dy], 'B')
t = IX['127']
add('127', 'index', 'es', 'patron.es', t['patron']['es'], 'Invocado como modelo e intercesor de estudiantes, jóvenes católicos, montañistas, grupos juveniles, la Acción Católica, los terciarios dominicos y la Jornada Mundial de la Juventud',
    'REVISIÓN COMPETENTE: «Santo patrón de» enumera patronazgos no verificados en esta sesión (Acción Católica, terciarios dominicos, JMJ); sustituir por «invocado como modelo e intercesor» evita afirmar un patronazgo formal. Aplica el mismo criterio a EN/PT.', 'C (revisión competente)')

# --------------------------------------------------------------------------------------------
# 122 Calungsod
# --------------------------------------------------------------------------------------------
j122 = {
    'es': [('texto inglés aportado por Jose', 'texto inglés aportado por el editor de la aplicación'), ('Petición propia aportada por Jose;', 'Petición aportada por el editor de la aplicación;')],
    'en': [('English text supplied by Jose', 'English text supplied by the app editor'), ('Daily petition supplied by Jose;', 'Daily petition supplied by the app editor;')],
    'pt': [('texto inglês fornecido por Jose', 'texto inglês fornecido pelo editor do aplicativo'), ('Súplica própria fornecida por Jose;', 'Súplica fornecida pelo editor do aplicativo;')],
}
for lang in ('es', 'en', 'pt'):
    note_row('122', [1], lang, j122[lang][0][0], j122[lang][0][1], 'El texto lector no debe nombrar a una persona privada (el propietario); la procedencia «aportado por el editor» es suficiente y verdadera.', 'R')
    note_row('122', [2, 3, 4, 6, 7], lang, j122[lang][1][0], j122[lang][1][1], 'Idem.', 'R')
    o = pv('122', 'origin', lang)
    for a, b in (j122[lang][0],):
        pass
for lang, (a, b) in (('es', ('texto inglés aportado por Jose', 'texto inglés aportado por el editor de la aplicación')), ('en', ('English text supplied by Jose', 'English text supplied by the app editor')), ('pt', ('texto inglês fornecido por Jose', 'texto inglês fornecido pelo editor do aplicativo'))):
    o = pv('122', 'origin', lang)
    if a in o:
        add('122', 'provenance', lang, 'provenance.origin', a, b, 'Idem en procedencia.', 'R')
    else:
        ERR.append(('122', 'prov', lang, 'origin', a))
d8 = {'es': 'D8: el testigo de Cebú y el texto aportado dicen «our joy» y terminan la súplica con coma; el folleto de Manila 2012 dice «your joy» y termina con punto. Se conserva el pronombre del testigo aportado y se regulariza únicamente el punto final, sin inventar una continuación. ',
      'en': 'D8: the Cebu witness and supplied text read “our joy” and end the petition with a comma; the 2012 Manila booklet reads “your joy” and ends with a full stop. The supplied pronoun is retained and only the final punctuation regularized, without inventing a continuation. ',
      'pt': 'D8: o testemunho de Cebu e o texto fornecido dizem “our joy” e terminam a súplica com vírgula; o folheto de Manila de 2012 diz “your joy” e termina com ponto. Conserva-se o pronome do testemunho fornecido e regulariza-se apenas o ponto final, sem inventar continuação. '}
for lang in ('es', 'en', 'pt'):
    note_row('122', [8], lang, d8[lang], '', 'Cotejo textual (coma/punto, our/your) = contenido de procedencia, no de la nota lectora; la nota de D8 debe abrir con la aclaración pastoral. Se traslada a provenance.origin: «D8: testigo de Cebú y texto aportado “our joy” + coma; Manila 2012 “your joy” + punto; se conserva el primero y se regulariza el punto».', 'B/R (reubicación)')
d5x = {'es': ' Se distingue el folleto de Manila de 2012 de la edición de Cebú.', 'en': ' The 2012 Manila booklet is distinct from the Cebu edition.', 'pt': ' O folheto de Manila de 2012 distingue-se da edição de Cebu.'}
for lang in ('es', 'en', 'pt'):
    note_row('122', [5], lang, d5x[lang], '', 'Frase sin función para el lector (jerga de cotejo); mismo traslado a procedencia.', 'B/R')
d2x = {'es': ('Petición aportada por el editor de la aplicación; comunes locales.', 'Petición aportada por el editor de la aplicación; comunes locales. La propia oración reconoce que no se ha hallado documento escrito de su bautismo y lo infiere de su servicio y del testimonio de sus compañeros: es una inferencia, no un dato documental.'),
       'en': ('Daily petition supplied by the app editor; local common prayers.', 'Daily petition supplied by the app editor; local common prayers. The prayer itself admits that no written record of his baptism has been found and infers it from his service and his companions’ testimony: an inference, not a documented fact.'),
       'pt': ('Súplica fornecida pelo editor do aplicativo; comuns locais.', 'Súplica fornecida pelo editor do aplicativo; comuns locais. A própria oração reconhece que não se encontrou documento escrito do seu batismo e o infere do seu serviço e do testemunho dos companheiros: é uma inferência, não um dado documental.')}
for lang in ('es', 'en', 'pt'):
    add('122', '2', lang, 'editorialNote', d2x[lang][0], d2x[lang][1], 'D2 afirma «son pruebas seguras de tu bautismo» aunque admite que no hay documento: la nota debe decir que es inferencia. (Encadena con la fila de supresión de «Jose»; aplicar ambas.)', 'B')
add('122', '8', 'es/en/pt', 'prayer (sin cambio de texto)', 'haznos comprender que el pecado es la verdadera causa de nuestras angustias y tristezas', '(sin cambio)',
    'RIESGO PASTORAL residual: la oración D8 (texto aportado) afirma que el pecado es «la verdadera causa» de la angustia y la tristeza; la nota D8 (ya antes de la oración) lo cubre con Jn 9,1–3 y CEC 1500–1501. Mantener texto y nota; tras retirar el cotejo (fila anterior) la nota queda corta y clara. No se propone cambiar la oración (decisión de integridad).', 'C (sin cambio; seguimiento)')

# --------------------------------------------------------------------------------------------
# 238 Burke
# --------------------------------------------------------------------------------------------
n238 = {
    'es': (' El formulario digital anterior presentaba las tres oraciones como facultativas. Por decisión editorial de Jose, en Catholic1 se deben rezar, por sus nombres; no se atribuye esta disposición al cardenal.'.strip(),
           'Esta novena de Catholic1 indica cada día, por su nombre, el Padrenuestro, el Avemaría y el Gloria al Padre. Es una disposición de la aplicación, no del cardenal.'),
    'en': ('The previous digital form presented the three prayers as optional. By the editorial decision of Jose, Catholic1 directs that they be prayed, by name; this arrangement is not attributed to the Cardinal.',
           'This Catholic1 novena indicates, each day and by name, the Our Father, the Hail Mary and the Glory Be. This is an arrangement of the app, not of the Cardinal.'),
    'pt': ('O formulário digital anterior apresentava as três orações como facultativas. Por decisão editorial de Jose, em Catholic1 devem ser rezadas, pelos nomes; não se atribui esta disposição ao cardeal.',
           'Esta novena do Catholic1 indica, a cada dia e pelo nome, o Pai-Nosso, a Ave-Maria e o Glória ao Pai. É uma disposição do aplicativo, não do cardeal.'),
}
for lang in ('es', 'en', 'pt'):
    note_row('238', list(range(1, 276)), lang, n238[lang][0], n238[lang][1],
             'Tres problemas del texto lector: (1) nombra a una persona privada («Jose»); (2) «se deben rezar / devem ser rezadas» puede leerse como obligación de conciencia sobre una devoción privada: es una disposición de la app (la UI puede exigir el paso), no un precepto; (3) «el formulario digital anterior» es historia interna que el lector no conoce. 275×3 notas con el mismo texto.', 'R (retirada de reserva ratificada) + B')
o = PROV[IX['238']['id']]['history']
for lang in ('es', 'en', 'pt'):
    h = o[lang]
    add('238', 'provenance', lang, 'provenance.history', ' con oraciones compuestas por él y un acto de consagración. Esta versión sigue ese texto.' if lang == 'es' else (' with prayers composed by him and an act of consecration. This version follows that text.' if lang == 'en' else ' com orações compostas por ele e um ato de consagração. Esta versão segue esse texto.'),
        ' con oraciones compuestas por él y un acto de consagración. Esta versión incluye la oración diaria; el acto de consagración no está incluido.' if lang == 'es' else (' with prayers composed by him and an act of consecration. This version includes the daily prayer; the act of consecration is not included.' if lang == 'en' else ' com orações compostas por ele e um ato de consagração. Esta versão inclui a oração diária; o ato de consagração não está incluído.'),
        'INTEGRIDAD: la historia dice que la novena incluye un acto de consagración, y el cuerpo R2 (275 días × 3 idiomas, un solo bloque de oración repetido: verificado) no lo contiene. Hay que decirlo (no se añade texto).', 'B')
    check('238', 'prov', lang, 'history', h, ' con oraciones compuestas por él y un acto de consagración.' if lang == 'es' else (' with prayers composed by him and an act of consecration.' if lang == 'en' else ' com orações compostas por ele e um ato de consagração.'))
t = IX['238']
add('238', 'index', 'es', 'patron.es', t['patron']['es'], 'Patrona de las Américas; intenciones: la vida, la conversión y el retorno a Nuestra Señora',
    'ERROR DE ETIQUETA: «Santo patrón de las Américas» aplicado a la Virgen (masculino y «santo»); Juan Pablo II la proclamó «Madre y Patrona de toda América» (Ecclesia in America, 1999; CITADO, sin verificar aquí). «Provida» no es patronazgo.', 'A')
add('238', 'index', 'en', 'patron.en', t['patron']['en'], 'Patroness of the Americas; intentions: respect for life, conversion, return to Our Lady', 'Idem EN.', 'A')
add('238', 'index', 'pt', 'patron.pt', t['patron']['pt'], 'Padroeira das Américas; intenções: a vida, a conversão e o retorno a Nossa Senhora', 'En PT el campo repite el título: faltaba el contenido.', 'A')
add('238', '1-275', 'es/en/pt', 'prayer: párrafo «Cardenal Raymond Leo Burke»', 'Cardenal Raymond Leo Burke', '(presentar como atribución, no como línea de la oración; excluir de la narración de audio)',
    'La firma figura como un párrafo más del cuerpo, leído como parte de la oración y de la secuencia. Es un cambio de presentación (etiqueta de atribución) y no de texto; confirmar en pantalla/TTS.', 'C (presentación)')

# --------------------------------------------------------------------------------------------
# 222: jerga interna FIX-1
# --------------------------------------------------------------------------------------------
fx = {'es': 'Las traducciones propias EN/PT de FIX-1 fueron revisadas contra el español.', 'en': 'The local FIX-1 English and Portuguese translations have been reviewed against the Spanish, and specific translation errors corrected.', 'pt': 'As traduções próprias EN/PT de FIX-1 foram revisadas em confronto com o espanhol, com correções pontuais.'}
fxn = {'es': 'Las traducciones propias EN/PT fueron revisadas contra el español.', 'en': 'The English and Portuguese translations (our own) were reviewed against the Spanish, with specific corrections.', 'pt': 'As traduções próprias EN/PT foram revisadas em confronto com o espanhol, com correções pontuais.'}
for lang in ('es', 'en', 'pt'):
    note_row('222', list(range(1, 10)), lang, fx[lang], fxn[lang], '«FIX-1» es un rótulo interno de lote que el lector no puede interpretar. Retirada de la reserva editorial ratificada «contraste causal / símil EN» del texto lector (queda en matriz/expediente).', 'R')
src = [s for s in PROV[IX['222']['id']]['sources'] if s.startswith('FIX-1')]
add('222', 'provenance', 'es', 'sources[última entrada]', src[0] if src else '', 'Traducciones propias EN/PT, cotejo de 11-12-2026', 'Etiqueta interna («FIX-1 3b05d579; NOVENA-TRANSLATIONS-HERMES.md») en la lista visible de fuentes; el hash queda en el expediente.', 'B/R')

# --------------------------------------------------------------------------------------------
# Matriz: retirada de reservas editoriales ratificadas (046,127,132,210,212,215,222,238,265)
# --------------------------------------------------------------------------------------------
ids = {'046', '127', '132', '210', '212', '215', '222', '238', '265'}
for r in csv.DictReader(open(MATRIX, encoding='utf-8-sig')):
    a = r['archivo'][:3]
    if a not in ids:
        continue
    est = r['estado_trabajo']
    acc = r['accion_siguiente']
    new_est, new_acc, why = est, acc, None
    if est.endswith('_pendiente_critica'):
        new_est = est.replace('_pendiente_critica', '_critica_independiente_lot43d')
        why = 'La reserva «pendiente_critica» se cierra con esta crítica (out/critica/INFORME-%s.md). No equivale a aceptación eclesial ni acredita derechos.' % a
    if 'Revisión independiente pendiente; no se afirma nueva licencia de terceros.' in acc:
        new_acc = acc.replace('Revisión independiente pendiente; no se afirma nueva licencia de terceros.', 'Crítica independiente LOT43d realizada (propia, no eclesial); no se afirma nueva licencia de terceros.')
        why = (why or '') + ' Acción siguiente: quitar «revisión independiente pendiente».'
    if 'Derechos territoriales, ratificacion y pruebas pendientes.' in acc:
        new_acc = acc.replace('Derechos territoriales, ratificacion y pruebas pendientes.', 'Derechos territoriales y pruebas pendientes (la ratificación editorial de la familia ya consta).')
        why = (why or '') + ' Se retira «ratificacion» pendiente: la familia 210 PT fue decidida; ES es adaptación local.'
    if 'Revisión lingüística y derechos subyacentes según corresponda.' in acc:
        new_acc = acc.replace('Revisión lingüística y derechos subyacentes según corresponda.', 'Revisión lingüística realizada (LOT43d, sin ratificación eclesial); derechos subyacentes por acreditar.')
        why = (why or '') + ' Idem 046.'
    if 'Derechos de la oración moderna y traducciones por acreditar.' in acc:
        why = (why or '') + ' 238: sin cambio de derechos; solo se retira el nombre propio.'
        new_acc = acc.replace('Jose ratificó rezar', 'Decisión editorial de Catholic1: rezar')
    if a == '265' and 'Jose ratificó ofrecer el Magníficat' in acc:
        new_acc = acc.replace('Jose ratificó ofrecer', 'Decisión editorial de Catholic1: ofrecer')
        why = (why or '') + ' 265: se retira el nombre propio; el estado «pendiente_cotejo_edicion» se mantiene (es una reserva de fuente, no editorial) y no se tocan derechos (contacto_o_fuente_investigados).'
    if a in ('046', '212') and 'Jose ratificó' in new_acc:
        new_acc = new_acc.replace('Jose ratificó', 'Decisión editorial de Catholic1:')
    if new_est != est or new_acc != acc:
        add(a, 'matriz', r['idioma'], 'NOVENA-PHASE2-SOURCE-MATRIX.csv: estado_trabajo | accion_siguiente',
            'estado_trabajo=' + est + ' || accion_siguiente=' + acc, 'estado_trabajo=' + new_est + ' || accion_siguiente=' + new_acc, why.strip(), 'R (retirada de reserva editorial ratificada; derechos intactos)')

# --------------------------------------------------------------------------------------------
# Catálogo: etiqueta «Santo patrón de»
# --------------------------------------------------------------------------------------------
add('catálogo', 'index', 'es', 'patron.es (229 de 264 entradas empiezan por «Santo patrón de»)', 'Santo patrón de …', 'Intenciones de oración: … (Cristo, Trinidad, Espíritu Santo, Sagrada Familia, advocaciones marianas); Santa patrona de … (santas); Santo patrón de … (santos)',
    'ERROR DE CATEGORÍA catálogo-wide: 62 entradas ES atribuyen «Santo patrón de» a Cristo, la Virgen o devociones (p. ej. 006 Preciosa Sangre «Santo patrón de la salvación»; 009 Fátima «Santo patrón de Diocese of Leiria-Fátima»; 010 Guadalupe; 042 Buen Suceso «…contra la masonería, contra el comunismo»; 242 fertilidad «Santo patrón de concebir un bebé…»). El catálogo ya tiene precedente (122: «Intenciones de oración: …»). Lista completa en PATRON-ETIQUETA.csv. Protegidos 012/262/263/267/268/269/271/276: NO tocar.', 'B/C (decisión de formato)')

# --------------------------------------------------------------------------------------------
# P2 residual (mejoras concretas)
# --------------------------------------------------------------------------------------------
t = IX['153']
add('153', 'index', 'es', 'description.es', 'por los judíos conversos,', 'por los cristianos de origen judío y por la fraternidad entre cristianos y judíos,',
    'RIESGO ALTO P2 aún sin acción: «por los judíos conversos» puede leerse como oración por la conversión de los judíos; cf. Nostra aetate 4 y la Comisión para las Relaciones Religiosas con el Judaísmo (2015, «Los dones y la llamada de Dios son irrevocables», n. 40; CITADOS de memoria). Edith Stein es ella misma judía conversa: «cristianos de origen judío» describe sin ambigüedad. REVISIÓN COMPETENTE antes de cambiar texto de tercero.', 'C (revisión competente)')
check('153', 'index', 'es', 'description', t['description']['es'], 'por los judíos conversos,')
add('153', 'index', 'en', 'description.en', 'converted Jews,', 'Christians of Jewish origin and fraternity between Christians and Jews,', 'Idem EN.', 'C')
check('153', 'index', 'en', 'description', t['description']['en'], 'converted Jews,')
add('153', 'index', 'pt', 'description.pt', 'pelos judeus convertidos,', 'pelos cristãos de origem judaica e pela fraternidade entre cristãos e judeus,', 'Idem PT.', 'C')
check('153', 'index', 'pt', 'description', t['description']['pt'], 'pelos judeus convertidos,')
add('153', 'provenance', 'es', 'pastoralNote', '', 'Santa Teresa Benedicta de la Cruz, judía de nacimiento, murió mártir en Auschwitz (1942). Orar por los cristianos de origen judío y por la fraternidad entre cristianos y judíos es coherente con Nostra aetate 4; la oración no presupone ni promueve una acción de proselitismo dirigida a los judíos.',
    'Campo vacío (verificado) para un ID con riesgo alto P2. Hechos: nacimiento judío, conversión, carmelita, mártir, canonizada 1998 (JPII), copatrona de Europa 1999: estándar, CITADOS sin verificar aquí.', 'C (revisión competente)')
add('205', 'provenance', 'es', 'pastoralNote', '', 'Las peticiones de sanación son súplicas «si es tu santa voluntad»; no garantizan curación ni sustituyen la atención médica. La sanación milagrosa es don de Dios y no se debe esperar como resultado de una fórmula (CEC 1508, 2735).',
    'ID 205 sin NINGUNA nota ni pastoralNote (verificado) y con descripción «pide una sanación milagrosa». El cuerpo condiciona «Si es tu santa voluntad…» y también pide «devuélveme la salud»: la nota evita lectura de garantía.', 'B')
add('205', 'index', 'es', 'description.es', 'y pide una sanación milagrosa y la guía de Dios.', 'y pide la salud y la guía de Dios, si es la voluntad del Señor.', '«pide una sanación milagrosa» sin condición contradice el «si es tu santa voluntad» del cuerpo. EN/PT: «Seek miraculous healing…» / «peça uma cura milagrosa…» igual.', 'B')
add('051', 'provenance', 'es', 'pastoralNote', '', 'San Andrés Avelino murió de una apoplejía en el altar (1608). Su invocación contra la muerte súbita no es garantía de inmunidad ni sustituye la atención médica y el reconocimiento de los síntomas; si hay síntomas de ictus, llamar a emergencias.',
    'RIESGO P2 (protector contra la apoplejía): solo hay nota D1 de fuentes; ninguna nota de no-garantía/atención médica. Hechos biográficos CITADOS.', 'B')
add('042', 'provenance', 'es', 'pastoralNote (añadir)', 'conviene evitar usos polémicos o miedosos y no dar certeza a profecías no aprobadas.', 'conviene evitar usos polémicos o miedosos y no dar certeza a profecías no aprobadas. La expresión «intercesora omnipotente» es una forma devota: la intercesión de María es la de una criatura, subordinada al único Mediador (1 Tim 2,5; CEC 970).',
    'El cuerpo (D1–D3 al menos) dice «tú que eres la intercesora omnipotente ante la Santísima Trinidad»; no hay nota específica. Mismo patrón que 035 (que sí la tiene).', 'B')
add('131', 'index', 'es', 'description.es', 'Reza esta novena contra el coronavirus para que Dios lo detenga.', 'Reza esta novena por el fin de las epidemias y por quienes las sufren.',
    'Descripción fechada (2020) y con petición de resultado; la pastoralNote ya cubre el fondo. Aplica a EN/PT. Si Chaty conserva «coronavirus» por fidelidad a la fuente, al menos conservar la nota.', 'C')
# 270
d270 = field('270', 5, 'prayer', 'es')
add('270', '5', 'es', 'prayer+meditation', 'Precisamente porque Cristo tiene un poder infinitamente supremo.', 'Precisamente porque Cristo tiene un poder infinitamente supremo, Él puede promover a sus hermanos para hacerles capaces de una verdadera cooperación en la realización de sus designios.',
    'Cita truncada: Mater Populi fidelis n. 28 (texto oficial ES, descargado y leído en LOT43b w9/mpf/sp.html el 12-12-2026) sigue con esa oración; el folleto la corta. R2 conserva el recorte con nota. Si Chaty quiere conservar el folleto, al menos cerrar la frase con puntos suspensivos y mantener la nota; si adopta la cita oficial, EN/PT oficial: EN «he can elevate his brothers and sisters to make them capable of a genuine cooperation in the accomplishment of his plans»; PT «Ele pode promover os seus irmãos e torná-los capazes de uma verdadeira cooperação na realização dos seus desígnios». Decisión de Chaty/propietario (se aparta del folleto).', 'C (decisión)')
check('270', 5, 'es', 'prayer', d270, 'Precisamente porque Cristo tiene un poder infinitamente supremo.')
d270 = field('270', 7, 'prayer', 'es')
add('270', '7', 'es', 'prayer+meditation', 'sino en su papel de madre.', 'sino en su papel de madre, consciente de que como tal puede —más bien “tiene el derecho de”— hacer presente al Hijo las necesidades de los hombres».',
    'Cita sin cerrar: abre «se pone “en medio”… y no tiene comilla de cierre (verificado en ES y EN). MPF n. 38 (leído): «…sino en su papel de madre, consciente de que como tal puede —más bien “tiene el derecho de”— hacer presente al Hijo las necesidades de los hombres». [92]. Mínimo seguro: cerrar la comilla; completar es opcional.', 'A (cerrar comilla) / C (completar)')
check('270', 7, 'es', 'prayer', d270, 'sino en su papel de madre.')
add('270', '2-9', 'es/en/pt', 'prayer (atribución de los extractos MPF)', 'Mater Populi fidelis - SS. León XIV', 'Mater Populi fidelis - Dicasterio para la Doctrina de la Fe (4-XI-2025), aprobada por León XIV',
    'ATRIBUCIÓN: MPF es una nota doctrinal del DDF aprobada por el Papa, no un escrito de León XIV; la procedencia R2 ya lo dice así, el encabezado del cuerpo no. (Rótulo exacto: ver el cuerpo; el texto «SS. León XIV» existe en D7 verificado.)', 'A')
# 272/274
add('274', '-', 'es/en/pt', 'procedencia y cuerpo', 'Fuente: Biblioteca Católica … «Todos direitos reservados à Biblioteca Católica, @2026»', '(sustituir por el candidato Paredes 1869: 274-paredes-1869-page-transition.json, SHA 060dc6d4…, o dejar en suspenso)',
    'Reserva EXPRESA (©/derechos reservados) en el activo: la regla del propietario la descalifica; la delegación histórica de Jose (12-12) autoriza sustituir por alternativa histórica sin nueva ratificación. El candidato Paredes ya existe, con laguna p. 16–17 reconocida y sin inventar. NO sustituyo yo (activos de Chaty/Codex).', 'C (decisión de sustitución)')
add('272', '-', 'es/en/pt', 'procedencia y cuerpo', 'Fuente: EWTN … «© 2026 EWTN Inc. Todos los derechos reservados.»', '(sin alternativa verificada: dejar en suspenso o retirar del catálogo hasta hallar edición histórica; no sustituir por analogía)',
    'Reserva EXPRESA (©) en el activo. No conozco alternativa histórica verificable del Divino Niño del 20 de julio (la devoción es del siglo XX, P. Juan del Rizzo, 1914–1935: dato CITADO). Bloqueo concreto: sin facsímil no hay candidato. Crítica pastoral: pastoralNote ya cubre salud/favores.', 'C (bloqueo)')

# --------------------------------------------------------------------------------------------
if ERR:
    print('ERRORES de comprobación (antes no encontrado):')
    for e in ERR:
        print(' ', e)
    sys.exit(1)

fn = os.path.join(HERE, 'CAMBIOS-PROPUESTOS.csv')
with open(fn, 'w', encoding='utf-8', newline='\n') as f:
    w = csv.DictWriter(f, fieldnames=['id', 'dia', 'idioma', 'campo', 'antes', 'despues', 'justificacion', 'clase'], lineterminator='\n')
    w.writeheader()
    for r in ROWS:
        w.writerow(r)
print('filas', len(ROWS))
