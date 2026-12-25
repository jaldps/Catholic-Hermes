import sys,os,json,re,collections,csv,math
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))); os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../..'))
import chk
from chk import chap,V
P=os.environ['ATLAS_WORK']+'/'
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'build1.py')).read().split("def dist")[0].split("ALT=")[0].split("R=list")[0])
src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'build1.py')).read(); exec(src[src.index('def clean'):src.index('def dist')])
s=json.load(open(P+'atl/s1.json'))
by=collections.defaultdict(list)
for p in s: by[p['n']['en']].append(p)
def big(en): return max(by[en],key=lambda p:p['nv'])
DEL={'Gittite','Naphath','Most Holy Place','Ramathite','Angle','Mearah','Sheba:small','Azal','Mizpeh:Josh','Ebron','Kartan','Dimnah','Helbah','Gammad','Broad Wall','Upper Pool','Dan:','Hall of Pillars','Suph','Suphah','Shallecheth'}
idd={'aca'}
s=[p for p in s if p['n']['en'] not in DEL and not (p['n']['en']=='Sheba' and p['c']=='unsure') and not (p['n']['en']=='Mizpeh' and p['n']['pt']=='Mosa')]
EN={'Ammonites':'Ammon','Amalekites':'Amalek','Philistines':'Philistia','Shunammite':'Shunem','Netophathite':'Netophah','Ethiopians':'Ethiopia','Hushathite':'Hushah','Naamathite':'Naamah','Gebalites':'Gebal','Moreshite':'Moresheth','Harodite':'Harod','Shaalbonite':'Shaalbon','Meronothite':'Meronoth','Aroerite':'Aroer','Elkoshite':'Elkosh','Lycaonian cities':'Lycaonia','Adramyttian':'Adramyttium','Lower':'Lower Beth-horon','House of the Forest':'House of the Forest of Lebanon'}
FIX={'Persia':(0,'Pérsia'),'Sidon':(0,'Sidônia'),'Aram':('Siria (Arám)','Síria (Aram)'),'Memphis':('Menfis','Mênfis'),'Thebes':('Tebas (No)','Tebas (Nô)'),'Iconium':(0,'Icônio'),'Lycaonia':(0,'Licaônia'),'Apollonia':(0,'Apolônia'),
'Lower Beth-horon':(0,'Bet-horon de Baixo'),'Upper Beth-horon':(0,'Bet-horon de Cima'),'Straight Street':('Calle Recta','Rua Direita'),'Beautiful Gate':('Puerta Hermosa',0),'Adriatic Sea':('Mar Adriático',0),'Adramyttium':('Adramitio',0),
'Acco':(0,'Aco'),'House of the Forest of Lebanon':('Casa del Bosque del Líbano',0),'Foundation Gate':(0,'Porta do Fundamento'),'Puteoli':('Putéoli',0),'Erech':(0,'Arac'),'Enam':('Enam',0),'Sin':(0,0),'Gebal':('Biblos (Guebal)','Biblos (Gebal)'),'Capernaum':('Cafarnaúm',0),'Abel':(0,'Abel'),'Mahalab':(0,0)}
for p in s:
    p['n']['en']=EN.get(p['n']['en'],p['n']['en']); f=FIX.get(p['n']['en'])
    if f: p['n']['es']=f[0] or p['n']['es']; p['n']['pt']=f[1] or p['n']['pt']
for p in s:
    if p['id'].startswith('a7a59b4'): p['n']={'es':'Torrente de Egipto','en':'Brook of Egypt','pt':'Torrente do Egito'}; p['b']={}
MAN={'Region of the Gerasenes':[('mar',5,1),('luk',8,26)],'Region of the Gadarenes':[('mat',8,28)],'King’s Highway':[('num',20,17),('num',21,22)],'waters of Merom':[('jos',11,5),('jos',11,7)],'Straight Street':[('act',9,11)]}
for p in s:
    if p['n']['en'] in MAN: p['vs']=[(*v,None) for v in MAN[p['n']['en']]]
by=collections.defaultdict(list)
for p in s: by[p['n']['en']].append(p)
s=[p for p in s if p['vs']]
# --- deuterocanonical books
D={'tob':14,'jdt':16,'1ma':16,'2ma':15,'bar':6,'sir':51,'wis':19}
SKIP={'En','No','Señor','Sin','Mira','Adán','Dan','Judá','Lud','Sur','Labán','Cus','Zimrí','Sirá','Adar','Jobá','Ramá','Gueba','Efrón','Cedrón','Quitím','Temán','Berea','Efraím','Pisón','Guijón','Cades','Emaús'}
al={'Azoto':'Ashdod','Gázara':'Gezer','Betsur':'Beth-zur','Betjorón':'Beth-horon','Bet Jorón':'Beth-horon','Betsán':'Beth-shean','Escitópolis':'Beth-shean','Dora':'Dor','Dotaim':'Dothan','Iamnia':'Jabneel','Asor':'Hazor','Adidá':'Hadid','Adorá':'Adoraim','Madabá':'Medeba','Marisa':'Mareshah','Odolám':'Adullam','Esdrelón':'Valley of Jezreel','Tolemaida':'Ptolemais','Siria':'Syria','Media':'Media'}
idx={}
for p in sorted(s,key=lambda p:p['nv']): idx[p['n']['es']]=p
idx={k:v for k,v in idx.items() if k not in SKIP}
for k,v in al.items():
    if by[v]: idx[k]=big(v) if by[v][0] in s else None; idx[k] and idx[k]['forms'].append(k)
    else: print('no alias',v)
N=lambda es,en,pt:{'es':es,'en':en,'pt':pt}
NEW=[('betulia',N('Betulia','Bethulia','Betúlia'),32.40,35.27,'unsure',None),('modin',N('Modín','Modein','Modin'),31.934,34.991,'likely','El Midya'),('rages',N('Ragués','Rages','Ragés'),35.59,51.44,'sure','Rey'),
('betzacaria',N('Betzacaría','Beth-zechariah','Betzacarias'),31.660,35.124,'likely','Beit Zakariyyah'),('adasa',N('Adasa','Adasa','Adasa'),31.851,35.209,'likely','Khirbet Adasa'),('elasa',N('Elasá','Elasa','Laisa'),31.90,35.18,'unsure',None),
('betbasi',N('Betbasí','Beth-basi','Betbessen'),31.690,35.220,'likely','Khirbet Beit Bassa'),('doc',N('Doc','Dok','Doc'),31.875,35.431,'likely','Jebel Quruntul'),('dafne',N('Dafne','Daphne','Dafne'),36.122,36.142,'sure','Harbiye'),
('persepolis',N('Persépolis','Persepolis','Persépolis'),29.935,52.891,'sure',None),('esparta',N('Esparta','Sparta','Esparta'),37.082,22.425,'sure',None),('elimaida',N('Elimaida','Elymais','Elimaida'),31.6,49.6,'region',None),
('emaus-mac',N('Emaús (Nicópolis)','Emmaus (Nicopolis)','Emaús (Nicópolis)'),31.839,34.989,'sure','Imwas'),('tripoli',N('Trípoli','Tripolis','Trípoli'),34.436,35.850,'sure',None),('celesiria',N('Celesiria','Coele-Syria','Celessíria'),33.9,36.1,'region',None)]
NF={'betulia':['Betulia','Betúlia','Bethulia'],'modin':['Modín','Modin'],'rages':['Ragués','Rages'],'betzacaria':['Betzacaría','Betzacara'],'adasa':['Adasa','Adarsa'],'elasa':['Elasá','Laisa'],'betbasi':['Betbasí','Betbessen'],'doc':['Doc','Doch'],'dafne':['Dafne'],'persepolis':['Persépolis'],'esparta':['Esparta'],'elimaida':['Elimaida'],'emaus-mac':['Emaús'],'tripoli':['Trípoli'],'celesiria':['Celesiria']}
for i,n,la,lo,c,site in NEW:
    p=dict(id='x-'+i,n=n,b={},forms=NF[i]+list(n.values()),lat=la,lon=lo,l=None,c=c,site=site or '',other=[],vs=[],nv=1,paul=''); s.append(p); idx[NF[i][0]]=p
allnames=sorted(idx,key=len,reverse=True)
for b,k in D.items():
    for c in range(1,k+1):
        for n,t in sorted((chap('es.eldpdd',b,c) or {}).items()):
            for m in re.finditer(r"(?:[A-ZÁÉÍÓÚ][\wáéíóúñü]+)(?: (?:de |del |la |el |los )*[A-ZÁÉÍÓÚ][\wáéíóúñü]+)*",t):
                w=m[0]; w={'Ragués de Media':'Ragués','Ecbátana de Media':'Ecbátana','Mesopotamia de Siria':'Mesopotamia'}.get(w,w); p=idx.get(w)
                if not p or p['id']=='x-emaus-mac' and b!='1ma': continue
                w2=locate('bundled-es',b,c,n,p['forms']+[w])
                v=(b,c,n,w2 if w2 and tuple(w2)!=(c,n) else (None if w2 else 'x'))
                if v not in p['vs']: p['vs'].append(v)
for p in s:
    if any(v[3]!='x' for v in p['vs']): p['vs']=[v for v in p['vs'] if v[3]!='x']
print('new',[(p['n']['es'],len(p['vs']),p['vs'][:2]) for p in s if p['id'][0]=='x'])
# --- key passages
KEY={'Jerusalem':'psa 122:3','Egypt':'exo 1:8','Babylon':'2ki 25:11','Jordan':'jos 3:17','Samaria':'1ki 16:24','Galilee':'mat 4:23','Bethel':'gen 28:19','Bethlehem':'mic 5:1','Jericho':'jos 6:2','Hebron':'2sa 5:3','Damascus':'act 9:3','Lebanon':'1ki 5:20','Sodom':'gen 19:24','Shechem':'jos 24:1','Nazareth':'luk 4:16','Nineveh':'jon 3:3','Mount Sinai':'exo 19:20','Zion':'psa 48:3','Shiloh':'1sa 1:3','Mount of Olives':'act 1:12','Capernaum':'mat 4:13','Antioch':'act 11:26','Caesarea':'act 10:1','Rome':'act 28:16','Ephesus':'act 19:1','Corinth':'act 18:1','Gethsemane':'mat 26:36','Golgotha':'joh 19:17','Bethany':'joh 11:1','Cana':'joh 2:11','Nain':'luk 7:11','Emmaus':'luk 24:13','Bethsaida':'joh 1:44','Sea of Galilee':'joh 6:1','Philippi':'act 16:12','Thessalonica':'act 17:1','Athens':'act 17:16','Tarsus':'act 22:3','Patmos':'rev 1:9','Horeb':'exo 3:1','Red Sea':'exo 15:4','Ur':'gen 11:31','Haran':'gen 12:4','Ararat':'gen 8:4','Mamre':'gen 35:27','Hazeroth':'num 33:17','Tyre':'mar 7:24','Sidon':'mar 7:31','Joppa':'act 9:43','Troas':'act 16:8','Malta':'act 28:1','Bethesda':'joh 5:2','Siloam':'joh 9:7','Sychar':'joh 4:5','Caesarea Philippi':'mat 16:13','Dead Sea':'jos 3:16','Moab':'rut 1:1','Carmel':'1ki 18:20','Lystra':'act 14:8','Iconium':'act 14:1','Cyprus':'act 13:4','Judea':'mat 2:1','Dan':'1ki 12:29','Gibeon':'1ki 3:5','Tekoa':'amo 1:1','Tabor':'jdg 4:6','Susa':'neh 1:1','Machpelah':'gen 23:19','City of David':'2sa 5:7','Chorazin':'mat 11:21','Tiberias':'joh 6:23','Arimathea':'mat 27:57'}
OB=json.load(open('app/src/main/assets/bible/bible_es.json')); order={b:i for i,b in enumerate(OB)}
def cap(vs,key,n=24):
    if len(vs)<=n: return vs
    g=collections.defaultdict(list)
    for v in vs: g[v[0]].append(v)
    pick=[key] if key else []; r=0
    while len(pick)<n:
        for b in g:
            if r<len(g[b]) and g[b][r] not in pick and len(pick)<n: pick.append(g[b][r])
        r+=1
    return pick
WT={'River':('Río ','Rio '),'Valley':('Valle de ','Vale de '),'Mount':('Monte ','Monte ')}
SITE={'Gulf of Aqaba':('Golfo de Áqaba','Golfo de Aqaba'),'Gulf of Suez':('Golfo de Suez','Golfo de Suez'),'Antioch on the Orontes':('Antioquía del Orontes, hoy Antakya','Antioquia do Orontes, hoje Antakya'),'Antioch in Pisidia':('Antioquía de Pisidia','Antioquia da Pisídia'),'Church of the Holy Sepulchre':('Iglesia del Santo Sepulcro','Igreja do Santo Sepulcro'),'Cave of the Patriarchs':('Tumba de los Patriarcas','Túmulo dos Patriarcas'),'Pool of Bethesda':('Estanque de Betesda','Piscina de Betesda'),'Pool of Siloam':('Estanque de Siloé','Piscina de Siloé'),'Antonia Fortress':('Fortaleza Antonia','Fortaleza Antônia'),'Caesarea Maritima':('Cesarea Marítima','Cesareia Marítima'),'Upper Egypt':('Alto Egipto','Alto Egito'),'Asia Minor':('Asia Menor','Ásia Menor'),'Thessaloniki':('Tesalónica','Tessalônica'),'Izmir':('Esmirna (Izmir)','Esmirna (Izmir)'),'Byblos':('Biblos','Biblos'),'Palmyra':('Palmira','Palmira'),'Jaffa':('Jaffa','Jafa'),'Reggio Calabria':('Reggio Calabria','Reggio Calabria'),'Gihon Spring':('Fuente de Guijón','Fonte de Gion'),'Well of Harod':('Fuente de Jarod','Fonte de Harod'),'mouth of the Kishon River':('Desembocadura del Quisón','Foz do Quison'),'Laodicea on the Lycus':('Laodicea del Lico','Laodiceia do Lico'),'Nile':('Nilo','Nilo'),'Babylonia':('Babilonia','Babilônia'),'Hinnom Valley':('Valle de Hinnom','Vale de Hinnom'),'Valley of Hinnom':('Valle de Hinnom','Vale de Hinnom'),'Jezreel Valley':('Llanura de Esdrelón','Planície de Esdrelon'),'Jordan Valley':('Valle del Jordán','Vale do Jordão'),'Jordan River':('Río Jordán','Rio Jordão'),'Euphrates River':('Río Éufrates','Rio Eufrates'),'Tigris River':('Río Tigris','Rio Tigre'),'Beqaa Valley':('Valle de la Becá','Vale do Beca'),'Sharon Plain':('Llanura de Sarón','Planície de Saron'),'Persian Gulf':('Golfo Pérsico','Golfo Pérsico'),'Hama':('Hama','Hama'),'Acre':('Acre','Acre'),'New Paphos':('Nea Pafos','Nea Pafos'),'Alexandria Troas':('Alejandría de Tróade','Alexandria da Tróade')}
BAD=re.compile(r'\b(of|near|the|in|name|same|on|between|north|south|east|west|road|unknown|km|about|within|mouth|theater|Forest|Gate|Place|canal|Lower|Cape|Plain|Peninsula|Desert|Seas|Spring|region|mountains)\b')
LOC={}
for p in sorted(s,key=lambda p:p['nv']): LOC[p['n']['en']]=p['n']
def site(q,own):
    q=re.sub(r'^another name for ','',q); q=re.sub(r' \d$','',q)
    if not q or q in own or q in('Holy Place',): return None
    if q in SITE: r=(SITE[q][0],q,SITE[q][1])
    elif q in LOC: r=(LOC[q]['es'],q,LOC[q]['pt'])
    elif re.fullmatch(r"[\w’‘'\- ]+ River",q): r=('Río '+q[:-6],q,'Rio '+q[:-6])
    elif re.fullmatch(r"[\w’‘'\- ]+ Valley",q): r=('Valle de '+q[:-7],q,'Vale de '+q[:-7])
    elif q.startswith('Mount '): r=('Monte '+q[6:],q,'Monte '+q[6:])
    elif BAD.search(q): return None
    else: return q
    return None if r[0] in own else {'es':r[0],'en':r[1],'pt':r[2]}
nt=set(list(order)[list(order).index('mat'):]); gos={'mat','mar','luk','joh'}
def ref(v): return f"{v[0]} {v[1]}:{v[2]}"+(f"={v[3][0]}:{v[3][1]}" if v[3] and v[3]!='x' else '')
WATER={'Dead Sea':{},'Sea of Galilee':{'lat':32.82,'lon':35.59},'Mediterranean Sea':{'lat':33.6,'lon':32.6},'Adriatic Sea':{'lat':42.6,'lon':16.2},'Red Sea':{}}
NOT_A_PLACE={'Joram','Recem','Elcesite','Arorite','Pharathonite','Meronathite','Naamathite','Salaboni'}
def printed(l,v):
    r,_,o=v.partition('='); b=r.split()[0]; c,a=map(int,(o or r.split()[1]).split(':'))
    if not o and b=='psa': c=chk.ps(c)
    return chk.chap('bundled-'+l,b,c).get(a,'')
out=[]
for p in s:
    vs=sorted({tuple(tuple(q) if isinstance(q,list) else q for q in v) for v in p['vs']},key=lambda v:(order[v[0]],v[1],v[2]))
    # one entry per verse: the same number in every Bible, when there is one, before a renumbered match
    one={}
    for v in sorted(vs,key=lambda v:(v[3] is not None,str(v[3]))): one.setdefault(v[:3],v)
    vs=sorted(one.values(),key=lambda v:(order[v[0]],v[1],v[2]))
    kv=None
    if p is max((q for q in s if q['n']['en']==p['n']['en']),key=lambda q:q['nv']) and p['n']['en'] in KEY:
        kv=next((v for v in vs if f"{v[0]} {v[1]}:{v[2]}"==KEY[p['n']['en']].replace('jdg','jud')),None)
        if not kv: print('key?',p['n']['en'],KEY[p['n']['en']])
    if not kv: kv=next((v for v in vs if v[0] in gos),vs[0])
    total=len(vs); vs=sorted(cap(vs,kv),key=lambda v:(order[v[0]],v[1],v[2]))
    own=set(p['n'].values())
    o={'id':p['id'],'name':p['n'],'lat':round(p['l'][0] if p['l'] else p['lat'],4),'lon':round(p['l'][1] if p['l'] else p['lon'],4),'sure':p['c'],'verses':[ref(v) for v in vs],'key':vs.index(kv),'total':total}
    t={l:n for l,n in p['b'].items() if nz(n)!=nz(p['n'][l]) and nz(n) not in nz(p['n'][l])}
    # only what the verse shown with the place prints, so that anyone can check it; never a people or a person
    kr=ref(kv)
    t={l:n for l,n in t.items() if n not in NOT_A_PLACE and re.search(r'(?<!\w)'+re.escape(n)+r'(?!\w)',printed(l,kr))}
    if t: o['also']=t
    if p['c']!='region':
        q=site(p['site'],own)
        if q: o['site']=q
        if p['c']=='unsure':
            r=[z for z in (site(q,own) for q in p['other']) if z]; r=[z for i,z in enumerate(r) if z not in r[:i] and z!=o.get('site')][:4]
            if r: o['other']=r
    if any(v[0] in gos for v in p['vs']): o['gospel']=True
    # a tradition kept since the fourth century: our reading, where the source says disputed
    if o['name']['en']=='India': o['name']={**o['name'],'pt':'Índia'}
    if o['name']['en']=='Golgotha': o['sure']='likely'
    if o['name']['en'] in WATER: o['water']=True; o.pop('site',None); o.update(WATER[o['name']['en']])
    for k in('site',):
        if isinstance(o.get(k),str): o[k]={l:o[k] for l in('es','en','pt')}
    if 'other' in o: o['other']=[{l:q for l in('es','en','pt')} if isinstance(q,str) else q for q in o['other']]
    out.append(o)
out.sort(key=lambda o:(-o['total'],o['id']))
print(len(out),collections.Counter(o['sure'] for o in out),sum(1 for o in out if o.get('gospel')))
# --- Paul
ob={r['place_id']:r['openbible_id'] for r in csv.DictReader(open(P+'bd/pauls-journeys/places.csv',encoding='utf-8'))}
ids={o['id']:o['id'] for o in out}
for p in s:
    for i in p.get('ids',[]): ids[i]=p['id']
from importlib.machinery import SourceFileLoader
bm=SourceFileLoader('bm','tools/atlas/basemap.py').load_module()
J=[]; miss=set()
legs=json.load(open(P+'bd/pauls-journeys/legs.geojson',encoding='utf-8'))['features']
stops=list(csv.DictReader(open(P+'bd/pauls-journeys/stops.csv',encoding='utf-8')))
for j in ('first','second','third','rome'):
    st=[]
    for r in stops:
        if r['journey_id']!=j: continue
        i=ids.get(ob[r['place_id']])
        if not i: miss.add((r['place_id'],ob[r['place_id']])); continue
        a,c,n=r['bible_ref_osis'].split('.')[:3]; st.append({'place':i,'verse':f"{OS[a]} {c}:{n.split('-')[0]}",**({'reading':True} if r['kind']=='reading' else {})})
    ln=[]
    for f in legs:
        if f['properties']['journey_id']!=j: continue
        for l in f['geometry']['coordinates']: ln.append(bm.flat(bm.simplify([tuple(q[:2]) for q in l],lambda p:.02)))
    J.append({'id':j,'stops':st,'lines':ln})
print('miss',miss,[(j['id'],len(j['stops']),sum(map(len,j['lines']))//2) for j in J])
base=json.load(open(P+'atl/base.json'))
json.dump({'places':out,'journeys':J,'map':base},open(P+'atl/atlas.json','w'),ensure_ascii=False,separators=(',',':'))
print(os.path.getsize(P+'atl/atlas.json'))
