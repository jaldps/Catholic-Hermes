import json,re,csv,hashlib,sys,collections
sys.path.insert(0,'.')
from findings import F
B='../../r2/app/src/main/assets/novenas/'
idx=json.load(open(B+'index.json'));bf={e['bodyFile'][:3]:e for e in idx}
cache={}
def body(i):
    if i not in cache: cache[i]=json.load(open(B+i+'.json'))
    return cache[i]
def texts(i,field,lang):
    """yield (day,text)"""
    if field.startswith('index.'):
        e=bf[i];v=e.get(field[6:]) or {}
        t=v.get(lang)
        if t: yield ('índice',t)
        return
    for d in body(i)['days']:
        v=d.get(field)
        if isinstance(v,dict): v=v.get(lang)
        if isinstance(v,str) and v.strip(): yield (d['dayNumber'],v)
def rng(days):
    nums=sorted(d for d in days if isinstance(d,int))
    out=[];s=None
    for n in nums:
        if s is None: s=p=n
        elif n==p+1: p=n
        else: out.append((s,p));s=p=n
        
    if s is not None: out.append((s,p))
    r=','.join(f'{a}' if a==b else f'{a}-{b}' for a,b in out)
    if any(d=='índice' for d in days): r=('índice,'+r).strip(',')
    return r
def quote(t,m,maxw=25):
    toks=[(x.start(),x.end()) for x in re.finditer(r'\S+',t)]
    i0=next(k for k,(a,b) in enumerate(toks) if b>m.start())
    i1=max(k for k,(a,b) in enumerate(toks) if a<m.end())
    n=i1-i0+1
    if n>=maxw: i1=i0+maxw-1
    else:
        room=maxw-n;left=min(i0,room//3);right=min(len(toks)-1-i1,room-left)
        left=min(i0,room-right)
        i0-=left;i1+=right
    return t[toks[i0][0]:toks[i1][1]]
rows=[]
for (i,tema,lang,fields,rx,riesgo,disp,rev,nota) in F:
    hit=None;days=[];fld=None
    for f in fields.split('|'):
        ds=[];first=None
        for d,t in texts(i,f,lang):
            m=re.search(rx,t,re.I)
            if m:
                ds.append(d); first=first or (d,t,m)
        if ds: hit=first;days=ds;fld=f;break
    if not hit: raise SystemExit(f'NO MATCH {i} {fields} {rx}')
    d0,t,m=hit
    q=' '.join(quote(t,m).split())
    # verify verbatim (normalize whitespace)
    assert ' '.join(q.split()) in ' '.join(t.split()),(i,q)
    path='novenas/index.json' if fld.startswith('index.') else f'novenas/{i}.json'
    ev=f"{fld} ({lang}); r2/app/src/main/assets/{path}"
    TM={'salud':'pastoral','sufrimiento':'pastoral','antijudaismo':'doctrina','supersticion':'pastoral'}
    rows.append(dict(subtema=tema,id=i,titulo=bf[i]['title']['es'],tema=TM.get(tema,tema),dia=rng(days) or str(d0),idioma=lang,cita=q,evidencia=ev,riesgo=riesgo,disposicion=disp,requiere_revision_competente=rev,nota=nota))
cols=['id','titulo','tema','dia','idioma','cita','evidencia','riesgo','disposicion','requiere_revision_competente','subtema']
def write(p,rs,c):
    with open(p,'w',newline='',encoding='utf-8') as f:
        w=csv.DictWriter(f,fieldnames=c,lineterminator='\n',extrasaction='ignore');w.writeheader();w.writerows(rs)
order={'alto':0,'medio':1,'bajo':2}
write('inv-c-hallazgos.csv',rows,cols+['nota'])
# primary: highest risk, first listed among ties
prim={}
for r in rows:
    if r['id'] not in prim or order[r['riesgo']]<order[prim[r['id']]['riesgo']]: prim[r['id']]=r
write('inv-c-inventario.csv',[prim[k] for k in sorted(prim)],cols)
print(len(rows),len(prim))
c=collections.Counter(r['riesgo'] for r in prim.values());print(c)
print(collections.Counter(r['riesgo'] for r in rows))
print(sum(1 for r in prim.values() if r['requiere_revision_competente']=='sí'))
