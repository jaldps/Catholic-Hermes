import json,re,sys,collections
R=sys.argv[1]; OUT=sys.argv[2]
B=R+'/app/src/main/assets/novenas/'
idx=json.load(open(B+'index.json')); meta={e['bodyFile']:e for e in idx}
PAT={
 'promesa':r'promes[ao]s?\b|prometi[óo]|prometid|promis(e|es|ed)\b|prometeu|promete\b|never[- ]fail|nunca (ha )?fall|jam[áa]s (ha )?fall|n[aã]o falha|infal[íi]vel|infallible|garant[íi]|guarante|sure(ly)? (to|will)|sin falta|seguramente|certainly (obtain|receive|grant)|todo(s)? (el|los)? ?que (rece|rec[ií]ten|haga|reze|hiciere)|whoever (prays|recites|says|makes|wears|dies)|everyone who (prays|recites|says|wears)|quem rezar|quem (usar|trouxer)|cadena|chain|copias|copies of this|difunde|spread this|share this|ten (days|times)|nueve (d[íi]as|primeros|viernes|jueves)|nine (first|consecutive) (fridays|tuesdays)|primeros viernes|first fridays|escapular|scapular|saturday.{0,30}(release|free|deliver)|s[áa]bado.{0,30}(libr|sacar)|dies? (in|with).{0,20}(will not|shall not|never)|no (morir|perecer|se condenar)|will not (die|perish|be damned|suffer eternal)|no (sufrir|padecer)á.{0,20}fuego',
 'indulgencia':r'indulgen|plenaria|plenary|remisi[óo]n de (la |las )?pena|temporal punishment|pena temporal|apostolic penitentiary|penitenciar|liberar(\w*)? .{0,25}(almas|purgatorio)|release.{0,20}souls|souls in purgatory|almas del purgatorio|purgatori|purgatory|pena[s]? del purgatorio',
 'salud':r'sanaci[óo]n|sanar\b|sane\b|sana(s|n)? (a|mis|nuestr)|curaci|curar\b|cure[sd]?\b|enfermedad|c[áa]ncer|cancer|heal(ing|ed|s)?\b|illness|diseas|doen[çc]a|cura[çc][aã]o|milagr|miracle|suicid|depresi|tumor|leprosy|lepra|epilep|parto|pregnan|embaraz|gestante|aborto|abortion|infertil|esteril|barren|fertil|plague|peste|epidemi|pandemi|cirug|surgery|enferm[oa]s?\b|\bsick\b|the sick|dolor de|toothache|garganta|throat|eyes?\b.{0,20}(heal|cure|sight)|blind|ceguera|c[oó]lera|fever|fiebre|rabia|hydrophob|snake|serpiente|mordedura',
 'sufrimiento':r'mortific|penitenc|penance|ayun|fasting|flagel|cilicio|hair shirt|scourg|disciplin|self[- ]?inflict|offer(ing)? (up )?.{0,15}suffer|ofrec\w+ .{0,20}sufrim|v[íi]ctima|victim|expiaci|atone|reparaci[óo]n|suffer(ing|s)? (with|for)|sufrir (con|por)|sufrimientos? (como|es|son)|cruz (es|como)|carry (your|the) cross|llevar la cruz|wounds? (of|as)|llagas|stigma|estigma|abnegaci|self-denial',
 'coercion':r'obedi[eê]n|obey|obedecer|submiss|sumis|wives|esposas|husband|marido|forzar|forced?\b|coerc|castigo|punish|amenaz|threat|condena|damn|infierno|\bhell\b eterno|eternal (fire|punish|damnation)|perdici[óo]n|perish|ira de dios|wrath|vengan|vengeance|venganza|divine justice|justo juicio|just judgment|obligaci[óo]n|obliged|must\b.{0,20}(pray|obey|confess|submit|convert)|convert\w* .{0,25}(herej|infiel|jud|musulman|prot)|heretic|herej|cism|schism|infiel|infidel|moros|moors|turcos|turks|musulman|muslim|mahomet|islam|hereg',
 'antijudaismo':r'jud[íi]o|\bjews?\b|jewish|judaism|judeu|judas|hebre[ow]|farise|pharisee|sinagoga|synagogue|deicid|perfid|\bblind(ed)?\b.{0,20}(people|nation|synagogue)|sanhedr|sanedr|crucificaron|crucified|christ.killer|asesin\w+ de (cristo|dios)|pueblo (elegido|de israel)|chosen people|new covenant|nueva alianza|old covenant|antigua alianza|superseded|reemplaz|reprob|rejected (him|christ)',
 'supersticion':r'amuleto|amulet|talism|medalla.{0,40}(protege|salva|libra|prote[gc])|medal.{0,40}(protect|save|free)|agua bendita|holy water|sal bendita|blessed salt|exorc|demoni|demon|diablo|devil|satan|maldici|curse|hechic|witch|brujer|mal de ojo|evil eye|spell|conjuro|conjur|posesi[óo]n|possess|veladora|cord[óo]n|relic|reliquia|rel[íi]quia|bolsit|earth from|water from|agua de|\bwater\b.{0,20}(heal|cure|drink)|bread.{0,15}(bless|bless)|lotter|loter[íi]a|wealth|riqueza|prosper|find.{0,15}(husband|wife)|encontrar.{0,15}(espos|novi|marido)|lost (objects|things|items)|objetos perdidos|cosas perdidas|robo|thief|ladr|\bthieves\b|tempest|rayo|lightning|incendio|flood|inunda|earthquake|terremoto|accident|accidente',
 'atribucion':r'revel(ó|ada|aci[óo]n|ed|ation)|apparit|aparici|apareci[óo]|dict(ó|ada|ated)|dijo a (santa|san|sor|la|el)|told (st\.|saint|sister|blessed|bl\.)|attribut|atribu|composed by|compuest|escrit[ao] por|written by|autor\b|author\b|according to (the )?tradition|seg[úu]n (la )?tradici|tradition (holds|says)|legend|leyenda|lenda|pseudo|ap[óo]crif|apocryph|(st\.?|saint|santa|san) (bridget|bernard|gertrude|alphonsus|ambrose|augustine|thomas|francis|anthony|pio|pius|faustina|margaret mary|brígida|gertrudis)|sant[ao] (brígida|gertrudis|faustina)|private revelation|revelaci[óo]n privada|not approved|no aprobad|vaticano|vatican|bull of|imprimatur|nihil obstat|approved by|aprobad[oa] por|hagi[oó]grafi|tradici[óo]n.{0,30}(afirma|dice|cuenta)|se dice que|it is said|dice la tradici|cuenta la|se cree|is believed',
 'doctrina':r'extra ecclesiam|only (way|path)|salvaci[óo]n|salvation|predestin|m[ée]rito|merit|justificaci|sola (fe|gracia)|faith alone|transubstan|real presence|presencia real|corredent|co-?redempt|mediadora de todas|mediatrix|todopoderosa|omnipotent.{0,10}(mary|mar[ií]a)|todo(s)? (lo|se) (puede|alcanz).{0,30}mar[ií]a|mar[ií]a.{0,40}(todo lo puede|omnipotent)|through mary (alone|only)|por mar[ií]a (sola|solamente)|mortal sin|pecado mortal|state of grace|estado de gracia|sin cometer|condenar|condenaci|reprobat|limbo|sin bautizar|unbaptized|infant.{0,20}(baptis|limbo)? (sin|no) bautiz|abortiv|stillborn|muerte[s]? (subit|repentin)|sudden death|muerte sin|buena muerte|happy death|good death|ex opere|unica verdadera|one true church|[úu]nica (iglesia|religi)|true church|iglesia cat[óo]lica es la',
 'pastoral':r'moribund|agon[íi]a|agony|dying|enfermos? (grave|terminal)|terminal|anciano|abuso|abuse|violenc|divorci|homosex|gay\b|lgbt|vicio|addict|adicci|alcohol|drogas|drugs|suicid|unemploy|desempleo|desemple|pobre|poverty|prison|c[áa]rcel|encarcel|vocaci[óo]n|vocation|sacerdote.{0,20}(vocation|vocaci)|sterile|abortion|aborto|euthan|eutanasia|psych|psiqu|insane|madness|locura|trastorno|anxiety|ansiedad|depress|despair|desesper|desperat|embarazad|pregnan|miscarr|aborto espont[áa]neo|lactan|nursing|parto|dolores de parto|difficult labor',
}
CP={k:re.compile(v,re.I) for k,v in PAT.items()}
FIELDS=('meditation','prayer','intentionGuidance','editorialNote','editorialNoteBeforePrayer','scripture')
def norm(t): return re.sub(r'\W+',' ',t.lower()).strip()
agg=collections.OrderedDict()
for n in range(88):
    fn='%03d.json'%n; e=meta[fn]; d=json.load(open(B+fn))
    for day in d['days']:
        for f in FIELDS:
            v=day.get(f)
            items=[(l,v[l]) for l in('es','en','pt') if isinstance(v,dict) and v.get(l)] if isinstance(v,dict) else ([('*',v)] if isinstance(v,str) and v else [])
            for l,t in items:
                for p in [x for x in re.split(r'\n\s*\n',t) if x.strip()]:
                    key=(fn,l,f,norm(p))
                    if key in agg: agg[key]['days'].add(day['dayNumber']); continue
                    hit=[k for k,c in CP.items() if c.search(p)]
                    agg[key]=dict(file=fn,id=e['id'],lang=l,field=f,days={day['dayNumber']},tags=hit,text=p.strip())
rows=[]
for k,v in agg.items():
    v['days']=sorted(v['days']); rows.append(v)
json.dump(rows,open(OUT,'w'),ensure_ascii=False)
c=collections.Counter(t for r in rows for t in r['tags']); print(len(rows),c)
