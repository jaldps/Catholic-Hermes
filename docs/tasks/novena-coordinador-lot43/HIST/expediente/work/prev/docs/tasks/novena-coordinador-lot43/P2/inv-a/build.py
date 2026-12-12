import json,re,csv,sys
sys.path.insert(0,'.')
from rows import R
B='../../r2/app/src/main/assets/novenas/'
idx=json.load(open(B+'index.json'))
def rng(ds):
    ds=sorted(set(ds))
    if ds==list(range(1,10)): return '1-9'
    return ','.join(map(str,ds))
def paras(day,fld,lang):
    v=day.get(fld)
    if isinstance(v,dict): t=v.get(lang,'') or ''
    elif isinstance(v,str): t=v if lang=='es' else ''
    else: t=''
    return [p.strip() for p in re.split(r'\n\s*\n',t) if p.strip()]
def quote(p,m):
    w=p.split(); pos=len(p[:m.start()].split())
    a=max(0,pos-6); b=min(len(w),a+25)
    q=' '.join(w[a:b]); return ('…' if a>0 else '')+q+('…' if b<len(w) else '')
out=[];errs=[]
for (fid,tema,day,lang,rx,src,riesgo,dispo,rev) in R:
    n=int(fid); e=idx[n]; assert e['bodyFile']==fid+'.json'
    rc=re.compile(rx,re.I)
    title=e['title']['es']
    if src=='i':
        t=e['description'][lang]; m=rc.search(t)
        if not m: errs.append((fid,rx,'idx')); continue
        out.append([fid,title,tema,'índice',lang,quote(t,m),'index.json description (id %s)'%e['id'],riesgo,dispo,rev]); continue
    d=json.load(open(B+fid+'.json'))
    flds=('meditation','prayer') if src=='m' else ('editorialNote','editorialNoteBeforePrayer')
    days=[];q=None;fld=None
    for x in d['days']:
        for f in flds:
            for p in paras(x,f,lang):
                m=rc.search(p)
                if m:
                    if q is None: q=quote(p,m); fld=f; key=p
                    if p==key or rc.search(p): days.append(x['dayNumber'])
    if q is None: errs.append((fid,rx,lang)); continue
    # restrict days to those paragraphs equal to chosen paragraph
    days2=[]
    for x in d['days']:
        for f in flds:
            if key in paras(x,f,lang): days2.append(x['dayNumber'])
    ev='%s (%s.json; %s)'%({'meditation':'meditation','prayer':'prayer (sin meditation en este idioma)'}.get(fld,fld) if src=='m' else fld,fid,lang)
    if src=='m' and fld=='meditation': ev='meditation = prayer (%s.json)'%fid
    out.append([fid,title,tema,rng(days2) if days2 else rng(days),lang,q,ev,riesgo,dispo,rev])
if errs: print('ERR',errs); sys.exit(1)
MAP={'salud':'pastoral','sufrimiento':'pastoral','coerción':'doctrina','superstición':'doctrina','antijudaísmo':'doctrina'}
cols=['id','titulo','tema','dia','idioma','cita corta','evidencia (campo/archivo)','riesgo','disposición concreta propuesta','requiere_revision_competente','foco']
for row in out:
    t=row[2]; row.append('sin hallazgo' if 'sin pasaje material' in row[8] else ('garantía' if t=='promesa' else t))
    row[2]=MAP.get(t,t)
    if row[-1]=='sin hallazgo': row[2]='doctrina'
out.sort(key=lambda r:(r[0],{'alto':0,'medio':1,'bajo':2}[r[7]]))
with open('inventario-novenas-000-087.csv','w',newline='',encoding='utf-8') as f:
    w=csv.writer(f,lineterminator='\n'); w.writerow(cols); w.writerows(out)
print(len(out),len({r[0] for r in out}))
