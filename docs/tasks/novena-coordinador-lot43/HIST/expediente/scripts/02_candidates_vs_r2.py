#!/usr/bin/env python3
"""(ejecutar siempre: python3 -I) Compara candidatos documentales (docs/tasks/novena-restoration-r2-candidates) con el cuerpo vigente de R2.
Uso: python3 -I 02_candidates_vs_r2.py <raiz r2> <salida csv>
Criterio: igualdad exacta de cadena (NFC) por dia/campo/idioma. Solo lectura."""
import json,sys,csv,hashlib,unicodedata,os
root,out=sys.argv[1],sys.argv[2]
cd=os.path.join(root,'docs/tasks/novena-restoration-r2-candidates')
bd=os.path.join(root,'app/src/main/assets/novenas')
pairs=[('074','074-es-lasance-alternative.json'),('213','213-es-lings-alternative.json'),
('270','270-suyapa-2026-with-2025-preparatory.json'),('270','270-suyapa-2026-annotated.json'),
('272','272-divino-nino-biblical-annotated.json'),('274','274-paredes-1869-page-transition.json'),('274','274-paredes-1869-annotated.json')]
N=lambda s:unicodedata.normalize('NFC',s or '')
rows=[]
for nid,cf in pairs:
    raw=open(os.path.join(cd,cf),'rb').read()
    cand=json.loads(raw); cur=json.load(open(os.path.join(bd,nid+'.json'),encoding='utf-8'))
    cb={d['dayNumber']:d for d in cand['days']}; rb={d['dayNumber']:d for d in cur['days']}
    tot=eq=0; diffs={}
    for dn,cdy in cb.items():
        for f in ('meditation','prayer','intentionGuidance','scripture','theme'):
            for l in ('es','en','pt'):
                cv=cdy.get(f); rv=rb.get(dn,{}).get(f)
                cv=cv.get(l) if isinstance(cv,dict) else cv
                rv=rv.get(l) if isinstance(rv,dict) else rv
                if cv is None or cv=='': continue
                tot+=1
                if N(cv)==N(rv): eq+=1
                else: diffs.setdefault((f,l),[]).append(dn)
    rows.append(dict(id=nid,candidato=cf,sha256_candidato=hashlib.sha256(raw).hexdigest(),
      campos_no_vacios=tot,iguales_a_R2=eq,distintos=tot-eq,
      detalle_distintos='; '.join(f'{f}.{l}:D{",".join(map(str,v))}' for (f,l),v in sorted(diffs.items()))))
with open(out,'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
for r in rows: print(r['id'],r['candidato'],r['campos_no_vacios'],r['iguales_a_R2'],r['distintos'],r['detalle_distintos'][:200])
