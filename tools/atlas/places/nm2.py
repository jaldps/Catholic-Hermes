import sys,os; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))); os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../..'))
import csv,re,json,unicodedata,difflib,collections
from chk import chap,V,ps
from nm import OS
LOW='mar monte montes valle torrente arroyo puerta camino fuente llanura rio río desierto encina encinas bosque laguna piscina torre roca peña cuesta subida tierra colina cueva estanque isla campo casa lago piscina teatro altos serra rio vale ribeira porta caminho deserto planície fonte campo monte lagoa tanque rochedo subida terra colina caverna ilha torre mar carvalho vale sea mount valley brook gate way spring plain river desert wilderness oak forest pool tower rock ascent land hill cave island field house lake torrent'.split()
CON='de del la el los las da do das dos of the o a e y'.split()
SK=str.maketrans({'k':'c','q':'c','j':'h','y':'i','z':'s','x':'s','v':'b','w':'b'})
def nz(s):
    s=unicodedata.normalize('NFD',s.lower()).encode('ascii','ignore').decode()
    s=re.sub('[^a-z ]','',s.replace('-',' '))
    s=s.replace('ph','f').replace('th','t').replace('ch','c').replace('sh','s').translate(SK)
    s=re.sub(r'(.)\1',r'\1',s); return s.replace('h','')
memo={}
def sim(a,b):
    k=(a,b)
    if k not in memo:
        x,y=nz(a),nz(b); X,Y=[re.sub('[aeiou ]','',q) for q in(x,y)]
        memo[k]=.6*difflib.SequenceMatcher(None,x,y).ratio()+.4*difflib.SequenceMatcher(None,X,Y).ratio()
    return memo[k]
W=re.compile(r"[A-Za-zÀ-ÿ’'\-]+")
def cands(t):
    out=set()
    for seg in re.split(r'[.,;:!?¿¡()«»“”"\[\]]',t):
        w=W.findall(seg)
        for i in range(len(w)):
            cap=w[i][0].isupper()
            if not cap and w[i].lower() not in LOW: continue
            if cap: out.add(w[i])
            for j in range(i+1,min(i+5,len(w))):
                if w[j][0].isupper():
                    if all(z[0].isupper() or z.lower() in CON for z in w[i+1:j]): out.add(' '.join(w[i:j+1]))
                elif w[j].lower() not in CON: break
    return out
def refs(v,ed):
    m=re.match(r'(\w+)\.(\d+)\.(\d+)$',v)
    if not m: return
    b,c,n=OS[m[1]],int(m[2]),int(m[3])
    if b=='psa' and ed in V: c=ps(c)
    return b,c,n
def texts(vs,ed):
    for v in vs[:14]:
        r=refs(v,ed)
        if not r: continue
        ch=chap(ed,r[0],r[1]) or {}
        yield ' . '.join(ch.get(r[2]+d,'') for d in ((0,1,2) if r[0]=='psa' else (0,)))
if __name__=='__main__':
    R=list(csv.DictReader(open(os.environ['ATLAS_WORK']+'/bd/bible-places/places.csv',encoding='utf-8')))
    E={'es':['es.eldpdd','bundled-es','es.lsb'],'pt':['bundled-pt','pt.bs'],'en':['en.ccb','bundled-en']}
    out=[]
    for x in R:
        vs=[v.strip() for v in x['verses'].split(';')]; o={'id':x['id'],'en0':x['name_en'],'es0':x['name_es'],'pt0':x['name_pt']}
        g={'es':[x['name_es'],x['name_en'],x['name_it'],x['name_pt'],x['name_fr']],'pt':[x['name_pt'],x['name_es'],x['name_en'],x['name_it']],'en':[x['name_en'],x['name_kjv'],x['name_it']]}
        for l,eds in E.items():
            for ed in eds:
                n=collections.Counter(); T=0
                for t in texts(vs,ed): T+=bool(t.strip(' .')); n.update(cands(t))
                best=None
                for c,k in n.items():
                    s=max([sim(c,q)-(0 if i==0 else .04) for i,q in enumerate(g[l]) if q] or [0])
                    sc=s+.25*min(1,k/max(T,1))
                    if not best or sc>best[0]: best=(sc,c,round(s,2),round(k/T,2))
                o[ed]=best[1:] if best else None
        out.append(o)
    json.dump(out,open(os.environ['ATLAS_WORK']+'/names.json','w'),ensure_ascii=False)
    for ed in sum(E.values(),[]): print(ed,sum(1 for o in out if not o[ed]),sum(1 for o in out if o[ed] and o[ed][1]<.7),sum(1 for o in out if o[ed] and o[ed][1]<.55))
