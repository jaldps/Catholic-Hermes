#!/usr/bin/env python3
"""(ejecutar siempre: python3 -I) Linea temporal de cifras de cobertura/alcance citadas en docs/tasks (lectura). Uso: python3 -I 04_timeline_cifras.py <raiz r2> <csv salida>"""
import os,re,sys,csv
root,out=sys.argv[1],sys.argv[2]
pats={'pares_rituales':r'\b(\d{3})/(\d{3}) pares','ordinarios':r'\b(\d{3})/(\d{3}) ordinarios','especiales':r'\b(\d{2})/(\d{2}) especiales',
'jornadas_acreditadas':r'\b(\d)\.?(\d{3}) jornadas acreditadas','inventario_586_588':r'Inventario histórico (\d{3})/(\d{3})'}
rows=[]
for dp,dn,fn in os.walk(os.path.join(root,'docs/tasks')):
    for f in fn:
        if not f.endswith(('.md','.txt')): continue
        p=os.path.join(dp,f)
        try: t=open(p,encoding='utf-8').read()
        except: continue
        for ln,l in enumerate(t.splitlines(),1):
            for k,pt in pats.items():
                for m in re.finditer(pt,l):
                    rows.append((os.path.relpath(p,root),ln,k,''.join(m.groups()) if k.startswith('jornadas') else '/'.join(m.groups())))
rows.sort()
with open(out,'w',newline='',encoding='utf-8') as fh:
    w=csv.writer(fh);w.writerow(['archivo','linea','medida','valor']);w.writerows(rows)
from collections import Counter
print(Counter((k,v) for _,_,k,v in rows))
