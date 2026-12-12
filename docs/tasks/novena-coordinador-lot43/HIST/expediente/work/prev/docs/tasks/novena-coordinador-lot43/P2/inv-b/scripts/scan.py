import json,re,sys
B='r2/app/src/main/assets/novenas/'
idx=json.load(open(B+'index.json'))
bf={int(e['bodyFile'][:3]):e for e in idx}
PAT={
'salud':r'\b(enferm\w*|sanaci\w+|sanar|curaci\w+|curar\w*|cáncer|cancer|terminal|médic\w+|heal\w*|cure[sd]?|sick\w*|illness|disease|saúde|doen\w+|cura\b|sanidade)\b',
'sufrimiento':r'\b(mortific\w+|penitenc\w+|ayun\w+|flagel\w+|castig\w+|expiaci\w+|expiat\w+|penance|fasting|punish\w*|scourg\w+|jejum|castigo\w*|azot\w+|disciplin\w+|cilicio|hair ?shirt|sufrimiento\w*|suffering\w*)\b',
'coercion':r'\b(obligaci\w+|obligad\w+|bajo pena|pecado mortal|mortal sin|obliged|forced|sob pena|obrigat\w+|condena\w*|damn\w*|infierno|hell|inferno|excomu\w+|anatema|anathema|forzar|coerc\w+|fuerza a)\b',
'antijudaismo':r'\b(jud[ií]o\w*|jew\w*|israelit\w+|deicid\w+|fariseo\w*|pharisee\w*|sinagoga\w*|synagogue|hebre\w+|hebrew\w*|judeu\w*|infiel\w*|infidel\w*|pagano\w*|pagan\w*|musulm\w+|muslim\w*|mahomet\w*|turco\w*|turk\w*|herej\w+|heretic\w*|cism\w+|schism\w*|protestant\w*|ciegos?|blind(ed)?)\b',
'supersticion':r'\b(talism\w+|amuleto\w*|escapulario|scapular|agua bendita|holy water|sal bendita|exorc\w+|demoni\w+|diablo|satan\w+|hechiz\w+|brujer\w+|maleficio|cadena|chain|copi\w+ esta|copy this|difund\w+|divulg\w+|pass (it|this) on|milagr\w+|miracle\w*|medalla|medal|tormenta\w*|rayo|lightning|peste|plague|epidemi\w+|incendi\w+|fire\b)\b',
'garantia':r'\b(nunca falla\w*|never fails?|infalible\w*|infallible|garant\w+|guarantee\w*|seguro\w* (de|que)|sure to|nadie (ha|se) \w+|no one (has|ever)|nunca (se ha|ha sido|fue)|never (been|has|was|yet)|jamás|nunca\b.{0,40}\b(desampar|abandon|rechaz|deja|dej|neg)|prometi\w+|promes\w+|promise\w*|indulgenci\w+|indulgence\w*|plenaria|plenary|días de indulgencia|\d+ (días|days|dias|años|years|anos)|quien\w* (rece|reza|rezare|recite|diga|lleve|use)|whoever|todo el que|todo aquel|quienquiera|quem rezar|quem recitar|todo aquele|aquele que|shall (be saved|never|not)|se salvará|será salvo|salvar-se|salvação|salvation|infaliv\w+|certeza|certain)\b',
'atribucion':r'\b(revel\w+|aparici\w+|apparition\w*|aparec\w+|visi[oó]n\w*|vision\w*|dictad\w+|dictat\w+|escrit[ao]s? por|written by|composed by|compuest\w+ por|composta por|atribuid\w+|attribut\w+|según (la tradición|santa|san)|according to|segundo (a tradição|santa|são)|locución|locution|santa brígida|bridget|brígida|gertrudis|gertrude|margarita maría|margaret mary|faustina|padre pío|aprobad\w+|approved|imprimatur|nihil obstat|oración (de|del|a) .{0,30} (compuesta|dictada)|prayer.{0,30}(composed|dictated)|oração.{0,30}(composta|ditada)|tradici[oó]n|tradition|tradição)\b',
'doctrina':r'\b(purgatorio|purgatory|purgatório|limbo|reparaci\w+|reparation|inmol\w+|immolat\w+|víctima|victim|vítima|justicia divina|divine justice|ira de dios|wrath|cólera|salvaci\w+ de todos|predestin\w+|estado de gracia|state of grace|sacrilegi\w+|fuera de la iglesia|outside the church|extra ecclesiam|aborto|abortion|aborto|suicid\w+|divorci\w+|homosex\w+|anticonce\w+|contracepti\w+|embarazo|pregnan\w+|fertilidad|fertility|infertil\w+|esterilid\w+|hijos? varón|varones|unborn|adicci\w+|addict\w+|alcohol\w*|drog\w+|depres\w+|ansiedad|anxiety|salud mental|mental|locura|madness|demencia|dementia|esclav\w+|slave\w*|escrav\w+|obedien\w+ (ciega|absoluta)|sumisi\w+|submission|submiss\w+|esposa\w*|wives|mujer(es)? (debe|deben)|gender|nacionalism\w+|guerra|war\b|conquer\w+|conquist\w+|cruzad\w+|crusade\w*|enemigos de la iglesia|enemies of the church|conversi\w+|convert\w+)\b',
}
FIELDS=['meditation','prayer','intentionGuidance','editorialNote','scripture']
seen={}
out=[]
for n in range(88,176):
    d=json.load(open(B+'%03d.json'%n)); e=bf[n]
    for day in d['days']:
        for k in day:
            if k in ('dayNumber',): continue
        for fld in [k for k in day if k not in('dayNumber','theme')]:
            v=day[fld]
            if isinstance(v,str): v={'es':v}
            if not isinstance(v,dict): continue
            for lg,t in v.items():
                if not isinstance(t,str): continue
                for pi,para in enumerate(re.split(r'\n\s*\n',t)):
                    if not para.strip(): continue
                    cats={}
                    for c,p in PAT.items():
                        ms=[m.group(0) for m in re.finditer(p,para,re.I)]
                        if ms: cats[c]=sorted(set(x.lower() for x in ms))
                    if not cats: continue
                    key=(n,lg,fld,para)
                    if key in seen:
                        seen[key]['days'].append(day['dayNumber']); continue
                    r=dict(id=n,title=e['title']['es'],days=[day['dayNumber']],lang=lg,field=fld,cats=cats,text=para)
                    seen[key]=r; out.append(r)
json.dump(out,open('work/hits.json','w'),ensure_ascii=False,indent=0)
print(len(out)); 
import collections
print(collections.Counter(r['id'] for r in out).most_common(10))
print(sorted(set(k for n in range(88,176) for k in json.load(open(B+'%03d.json'%n))['days'][0].keys())))
