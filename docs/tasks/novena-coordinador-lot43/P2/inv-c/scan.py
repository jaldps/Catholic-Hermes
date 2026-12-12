import json,re,glob,os,sys
B='/tmp/claude-0/-home-user-catholic-hermes/0a2ceb61-34d3-5c52-ab6a-712dd2b52688/scratchpad/lot43b/r2/app/src/main/assets/novenas/'
idx=json.load(open(B+'index.json'))
bf={e['bodyFile'][:3]:e for e in idx}
PAT={
'salud':r'\b(enferm\w*|sanaci\w+|sanar|cura\w*|curar|cáncer|cancer|diagn\w+|terminal|médic\w+|medic\w+|heal\w*|cure\w*|sick\w*|ill(ness)?|disease|cancer|doctor|saúde|doen\w+|cura\w*|sanar)\b',
'sufrimiento':r'\b(sufrimient\w+|sufrir|dolor\w*|mortific\w+|penitenc\w+|ayun\w+|flagel\w+|castig\w+|expiaci\w+|suffer\w*|penance|fast(ing)?|punish\w*|scourg\w+|sofrimento|jejum|castigo\w*)\b',
'coercion':r'\b(obligaci\w+|obligad\w+|debes|deben|bajo pena|pecado mortal|mortal sin|must|obliged|forced|sob pena|obrigat\w+|condena\w*|damn\w*|infierno|hell|inferno|perdi\w+ eterna|eternal punish\w*|excomu\w+|anatema|anathema)\b',
'antijudaismo':r'\b(jud[ií]o\w*|jew\w*|israelit\w+|deicid\w+|fariseo\w*|pharisee\w*|sinagoga\w*|synagogue|hebre\w+|hebrew\w*|judeu\w*|herej\w+|hereti\w+|infiel\w*|infidel\w*|pagano\w*|pagan\w*|musulm\w+|muslim\w*|mahomet\w*|islam\w*|cism\w+|schism\w*|protestant\w*)\b',
'supersticion':r'\b(milagr\w+|miracle\w*|talism\w+|amuleto\w*|medalla|medal|escapulario|scapular|agua bendita|holy water|aceite|oil|sal bendita|vela|candle|bendit[ao] \w+ (para|contra)|exorc\w+|demoni\w+|devil|diablo|satan\w+|hechiz\w+|brujer\w+|mal de ojo|maleficio|encantament\w+|sorte|sortilég\w+|cadena|chain|chain letter|copi\w+ esta|copy this|envía|envie|send this|difund\w+|divulg\w+|reproduc\w+|pass (it|this) on|spread)\b',
'garantia':r'\b(nunca falla\w*|never fails?|infalible\w*|infallible|garant\w+|guarantee\w*|seguro\w* (de|que)|sure to|certain(ly)? (to|will|obtain)|siempre (concede|obtiene|escucha)|always (grants?|obtains?|hears?|answers?)|nadie (ha|se) \w+|no one (has|ever)|nunca (se ha|ha sido)|never (been|has|was)|jamás|jamas|prometi\w+|promes\w+|promise\w*|prometió|indulgenci\w+|indulgence\w*|plenaria|plenary|lucr\w+|obtendr\w+|obtain\w*|se salv\w+|salvación segura|shall be saved|será salvo|salvar-se|conceder\w*|50 años|\d+ días|\d+ days|\d+ años|quien rece|quien reza|whoever|those who|todo el que|quienquiera|aquele que|quem rezar|quem rezar|todo aquele)\b',
'atribucion':r'\b(revel\w+|aparici\w+|apparition\w*|apareci\w+|visi[oó]n\w*|vision\w*|visión|dictad\w+|dictat\w+|escrit\w+ por|written by|composed by|compuest\w+ por|compost\w+ por|atribuid\w+|attribut\w+|según (la tradición|santa|san)|according to|segundo (a tradição|santa|são)|dijo (la|el) (virgen|jesús|señor)|said to|nos dijo|locución|locution|mensaje de|message from|santa brígida|st\.? bridget|santa brigida|santa gertrudis|gertrude|margarita|margaret mary|faustina|pío|pio|padre pio|aprobad\w+|approved|aprobaci\w+|imprimatur|nihil obstat|vatican\w*|vaticano|ecles\w+ aprob\w+|no aprobad\w+|reconocid\w+)\b',
'doctrina':r'\b(purgatorio|purgatory|purgatório|almas del purgatorio|souls in purgatory|limbo|reparaci\w+|reparation|víctima|victim|inmol\w+|immolat\w+|oblaci\w+|sacrific\w+|ira de dios|wrath|cólera|justicia divina|divine justice|salvaci\w+ de todos|todos se salvar|eternal|eterno|condenaci\w+|perdici\w+|predestin\w+|gracia santificante|estado de gracia|state of grace|comuni\w+ (sacrilega|indigna)|confesi\w+|confession|sacerdote|priest|obispo|bishop|papa\b|pope|magisterio|dogma\w*|herej\w+|solo la|only the (catholic|church)|fuera de la iglesia|outside the church|extra ecclesiam|conversi\w+ de|convert\w+|aborto|abortion|suicid\w+|divorci\w+|homosex\w+|gay|matrimonio|marriage|anticonce\w+|contracepti\w+|embarazo|pregnan\w+|fertilidad|fertility|infertil\w+|esterilid\w+|hijo\w* (varón|varones)|niño no nacido|unborn|adicci\w+|addict\w+|alcohol\w*|drog\w+|depres\w+|ansiedad|anxiety|salud mental|mental|enfermedad mental|demencia|dement\w+|locura|madness)\b',
}
FIELDS=['meditation','prayer','intentionGuidance','editorialNote','editorialNoteBeforePrayer','scripture']
rows=[]
for f in sorted(glob.glob(B+'[0-9][0-9][0-9].json')):
    n=os.path.basename(f)[:3]
    if int(n)<176 or int(n)>275: continue
    e=bf.get(n)
    d=json.load(open(f))
    tit=e['title']['es'] if e else '?'
    # index-level
    if e:
        for fld in ('promises','miraculousHistory','description'):
            for lg,t in (e.get(fld) or {}).items():
                if isinstance(t,str): rows.append((n,tit,0,lg,'index.'+fld,'index',t))
    for day in d['days']:
        for fld in FIELDS:
            v=day.get(fld)
            if isinstance(v,str): v={'_':v}
            if not isinstance(v,dict): continue
            for lg,t in v.items():
                if isinstance(t,str) and t.strip(): rows.append((n,tit,day['dayNumber'],lg,fld,'',t))
out=[]
for n,tit,dn,lg,fld,_,t in rows:
    for cat,p in PAT.items():
        for m in re.finditer(p,t,re.I):
            s=max(0,m.start()-90);e2=min(len(t),m.end()+90)
            out.append(dict(id=n,titulo=tit,dia=dn,lang=lg,field=fld,cat=cat,hit=m.group(0),ctx=t[s:e2].replace('\n',' ')))
json.dump(out,open('hits.json','w'),ensure_ascii=False)
print(len(rows),len(out))
import collections
c=collections.Counter((o['id']) for o in out)
print(len(set(r[0] for r in rows)))
json.dump([dict(id=r[0],tit=r[1],dia=r[2],lang=r[3],field=r[4],text=r[6]) for r in rows],open('texts.json','w'),ensure_ascii=False)
