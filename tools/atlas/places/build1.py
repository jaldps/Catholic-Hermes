# names + verses -> places.json (stage 1)
import sys,os,csv,json,re,collections,math
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))); os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../..'))
from chk import chap,V,ps
from nm import OS
from nm2 import sim,cands,nz
P=os.environ['ATLAS_WORK']+'/'
R=list(csv.DictReader(open(P+'bd/bible-places/places.csv',encoding='utf-8')))
O={o['id']:o for o in json.load(open(P+'names.json'))}
# es, pt [, en] where the text gives no clear match, or a wrong one
M={'a8a9ff9':('Penuel','Fanuel'),'a057d59':('Camino Real','Caminho Real'),'aaa2177':('Valle de Zéred','Vale de Zared'),'ad41f6e':('Jesimón','Jesimon'),
'afd9259':('Pisgá','Fasga'),'aca767b':('Llanos de Moab','Planícies de Moab'),'a9ef72b':('Monte Peor','Monte Fogor'),'a39267b':('Subida de Acrabím','Subida dos Escorpiões'),
'a529e92':('Ciudad de las Palmeras','Cidade das Palmeiras'),'a6ee047':('Aguas de Merom','Águas de Merom'),'a5bf0bd':('Misrefot Maim','Maserefot'),'a11fadd':('Monte Pelado','Monte Pelado'),
'a03be2e':('Tapúaj','Tafua'),'a2e9e40':('Tapúaj','Tafua'),'a21b934':('Irpeel','Jarefel'),'a0f8af9':('Mispá de Galaad','Masfa de Galaad'),'a40647c':('Piratón','Faraton'),
'a736f6c':('Mispá','Masfa'),'ac24f5f':('Guibeá','Gabaá'),'aab8f2d':('Tifsaj','Tafsa'),'a532b99':('Estanque Superior','Piscina Superior'),'adfab55':None,
'afed46a':('Región de los gadarenos','Terra dos gadarenos'),'ada6b64':('Región de los gerasenos','Terra dos gerasenos'),'ae7836a':('Quibrot Hatavá','Sepulcros da Concupiscência'),
'ab1d954':('Rejobot','Reobot'),'ab80fa1':('Migdal Éder','Migdal-Eder'),'ab0d85b':('Muralla Ancha','Muralha Larga'),'a2cd991':('Bubastis','Bubaste'),'aa805fb':('Mar Mediterráneo','Mar Mediterrâneo'),
'abed304':('Mar Muerto','Mar Morto'),'a62dec4':('Río Éufrates','Rio Eufrates'),'ab6a417':('Entrada de Jamat','Entrada de Emat'),'ad5':None}
DROP={'ae5ede9','a3f0756','a559399','a43608b','aa454f7'}
ED={'es':['es.eldpdd','bundled-es','es.lsb'],'pt':['bundled-pt','pt.bs']}
ALL=['es.eldpdd','bundled-es','es.lsb','es.lbl','bundled-pt','pt.bs','en.ccb','bundled-en']
def clean(s): s=re.sub(r"[-'’]+$",'',s).strip(); return s[0].upper()+s[1:]
ok=lambda t:t and t[1]>=.7
def has(t,forms):
    for c in cands(t):
        for f in forms:
            if sim(c,f)>=.74 or (len(f)>4 and f.lower() in c.lower()): return True
    return False
ALT={'joe':lambda c,n:[(3,n-27)] if c==2 and n>27 else [(4,n)] if c==3 else [],'mal':lambda c,n:[(3,n+18)] if c==4 else [],
 '1ch':lambda c,n:[(5,n+26)] if c==6 and n<16 else [(6,n-15)] if c==6 else [],'1ki':lambda c,n:[(5,n-20)] if c==4 and n>20 else [(5,n+14)] if c==5 else [],
 'neh':lambda c,n:[(3,n+32)] if c==4 and n<7 else [(4,n-6)] if c==4 else [],'num':lambda c,n:[(17,n-35)] if c==16 and n>35 else [(17,n+15)] if c==17 else [],
 'isa':lambda c,n:[(8,23)] if (c,n)==(9,1) else [(c,n-1)],'zec':lambda c,n:[(2,n-17)] if c==1 and n>17 else [(2,n+4)] if c==2 else [],'eze':lambda c,n:[(21,n-44)] if c==20 and n>44 else [(21,n+5)] if c==21 else [],
 'dan':lambda c,n:[(3,n+97)] if c==4 and n<4 else [(4,n-3)] if c==4 else [],'hos':lambda c,n:[(c+1,n-9),(c,n+2),(c,n+1)]}
def locate(ed,b,c,n,forms):
    m=ps(c) if b=='psa' and ed in V else c
    for cc,nn in [(m,n),(m,n+1),(m,n+2)][:3 if b=='psa' else 1]+ALT.get(b,lambda c,n:[])(c,n)+[(m,n-1),(m,n+1)]:
        t=(chap(ed,b,cc) or {}).get(nn)
        if t and has(t,forms): return (c if b=='psa' else cc),nn
def dist(a,b): return math.hypot((a[0]-b[0])*111,(a[1]-b[1])*94)
out=[];lost=0;tot=0
for x in R:
    if x['id'] in DROP: continue
    o=O[x['id']]; m=M.get(x['id'],0)
    if m is None: continue
    forms=set(); N={}
    for i,l in enumerate(('es','pt')):
        N[l]=clean(m[i]) if m else next((clean(o[e][0]) for e in ED[l] if ok(o[e])),None)
    if not N['es'] or not N['pt']: continue
    N['en']=x['name_en']
    if x['name_en']=='Sea': N['en']='Dead Sea' if x['id']=='abed304' else 'Mediterranean Sea'
    if x['id']=='a40647c': N['en']='Pirathon'
    for e in ALL:
        if e in o and ok(o[e]): forms.add(clean(o[e][0]))
    forms|={N['es'],N['pt'],N['en']}|{q for q in(x['name_es'],x['name_pt'],x['name_kjv']) if q}
    if x['id'] in('abed304',): forms|={'Mar Salado','Mar Muerto','Muerto','Arabá','Mar Oriental'}
    if x['id'] in('aa805fb',): forms|={'Mar Grande','Mar'}
    vs=[]
    for v in x['verses'].split('; '):
        a,c,n=v.split('.'); b=OS[a]; c,n=int(c),int(n); tot+=1
        r=locate('es.eldpdd',b,c,n,forms) or locate('es.lsb',b,c,n,forms)
        if not r: lost+=1; continue
        w=locate('bundled-es',b,c,n,forms) or locate('bundled-en',b,c,n,forms)
        vs.append((b,*r,w if w and w!=r and b!='psa' else None))
    bund={l:clean(o[e][0]) for l,e in(('es','bundled-es'),('pt','bundled-pt'),('en','bundled-en')) if ok(o[e])}
    out.append(dict(id=x['id'],n=N,b=bund,forms=sorted(forms),lat=float(x['lat']),lon=float(x['lon']),l=[float(x['label_lat']),float(x['label_lon'])] if x['label_lat'] else None,c=x['certainty'],site=x['site_today'],other=[q for q in x['other_proposed_sites'].split('; ') if q],vs=vs,nv=len(x['verses'].split(';')),paul=x['pauls_journeys']))
# same name on the same spot: one entry
mg=[]
for p in sorted(out,key=lambda p:-p['nv']):
    q=next((q for q in mg if q['n']['en']==p['n']['en'] and dist((q['lat'],q['lon']),(p['lat'],p['lon']))<6),None)
    if q: q['vs']+= [v for v in p['vs'] if v not in q['vs']]; q['nv']+=p['nv']; q['ids']=q.get('ids',[])+[p['id']]; q['paul']=q['paul'] or p['paul']
    else: mg.append(p)
json.dump(mg,open(P+'atl/s1.json','w'),ensure_ascii=False,indent=0)
print(len(out),len(mg),'verses',tot,'lost',lost,'none',[p['n']['en'] for p in mg if not p['vs']]); print(collections.Counter(p['c'] for p in mg))
