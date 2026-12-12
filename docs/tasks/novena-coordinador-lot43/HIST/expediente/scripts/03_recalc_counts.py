#!/usr/bin/env python3
"""(ejecutar siempre: python3 -I) Recalcula cifras del expediente (264/792/256/768/3224; 609/611; 6621; 550) desde index.json, la matriz CSV y los cuerpos
y contrasta con los inventarios documentales. Solo lectura. Uso: python3 -I 03_recalc_counts.py <raiz r2> <dir salida>"""
import json,csv,sys,os,hashlib,collections
root,out=sys.argv[1],sys.argv[2]
T=os.path.join(root,'docs/tasks'); A=os.path.join(root,'app/src/main/assets/novenas')
ev=os.path.join(T,'novena-source-evidence')
rd=lambda p:list(csv.DictReader(open(p,encoding='utf-8')))
idx=json.load(open(os.path.join(A,'index.json'),encoding='utf-8'))
mat=rd(os.path.join(T,'NOVENA-PHASE2-SOURCE-MATRIX.csv'))
ent=rd(os.path.join(ev,'r2-owner-decisions-2026-12-12/entry-index.csv'))
cov=rd(os.path.join(ev,'lot68-2026-12-12/duration-coverage.csv'))
outs=rd(os.path.join(ev,'lot68-2026-12-12/outside-counter-inventory.csv'))
res=[]
def R(k,calc,decl,note=''):
    res.append(dict(medida=k,recalculado=calc,declarado=decl,coincide=('SI' if str(calc)==str(decl) else ('n/a' if decl=='' else 'NO')),nota=note))
# --- 1. estructura
R('entradas index.json',len(idx),264)
R('ids unicos',len({e['id'] for e in idx}),264)
files=[f for f in os.listdir(A) if f[:3].isdigit() and f.endswith('.json')]
R('cuerpos NNN.json',len(files),264)
R('bodyFile index == cuerpos',int({e['bodyFile'] for e in idx}=={f for f in files}),1)
days_idx=sum(len(e['dayNumbers']) for e in idx)
bodies={f:json.load(open(os.path.join(A,f),encoding='utf-8')) for f in files}
days_body=sum(len(b['days']) for b in bodies.values())
R('jornadas (suma dayNumbers index)',days_idx,3224); R('jornadas (suma days[] de cuerpos)',days_body,3224)
bad=[e['bodyFile'] for e in idx if [d['dayNumber'] for d in bodies[e['bodyFile']]['days']]!=e['dayNumbers']]
R('index.dayNumbers == cuerpo.days[].dayNumber (discrepancias)',len(bad),0,','.join(bad))
R('filas matriz',len(mat),792)
R('pares archivo-idioma unicos en matriz',len({(m['archivo'],m['idioma']) for m in mat}),792)
R('suma jornadas por fila matriz',sum(int(m['jornadas']) for m in mat),3224*3, 'cada fila cuenta las jornadas del archivo: 3224 x 3 idiomas')
sha={f:hashlib.sha256(open(os.path.join(A,f),'rb').read()).hexdigest() for f in files}
R('entry-index.sha256_matriz != hash real del cuerpo',sum(1 for e in ent if sha[e['archivo']]!=e['sha256_matriz']),0)
R('matriz.sha256_candidato != hash real del cuerpo (filas)',sum(1 for m in mat if sha[m['archivo']]!=m['sha256_candidato']),0)
exc={e['archivo'] for e in ent if e['alcance']!='R2'}
R('archivos excluidos (alcance != R2)',len(exc),8,','.join(sorted(exc)))
R('activos en alcance R2',len([e for e in ent if e['alcance']=='R2']),256)
scoped={(m['archivo'],m['idioma']) for m in mat if m['archivo'] not in exc}
R('pares en alcance (256x3)',len(scoped),768); R('pares excluidos',len(mat)-len(scoped),24)
# --- 2. cobertura ritual historica
cv={(c['file'],c['lang']):c for c in cov}
ou={(o['file'],o['lang']):o for o in outs}
R('pares en inventario ritual (lot68 duration-coverage)',len(cov),611)
R('  verificados',sum(c['status']=='verified' for c in cov),609)
R('  reservados',sum(c['status']=='reserved' for c in cov),2,'; '.join(f"{c['file']}/{c['lang']}" for c in cov if c['status']=='reserved'))
vd=sum(int(c['actual_days']) for c in cov if c['status']=='verified')
R('  jornadas acreditadas (suma actual_days verificados)',vd,6621)
rd_=sum(int(c['actual_days']) for c in cov if c['status']=='reserved')
R('  jornadas reservadas (suma actual_days reservados)',rd_,550)
R('  suma recorded_days verificados',sum(int(c['recorded_days']) for c in cov if c['status']=='verified'),6621,'campo recorded vs actual')
ordn=[c for c in cov if c['duration']=='ordinary']; spc=[c for c in cov if c['duration']!='ordinary']
R('  ordinarios pares',len(ordn),591); R('  ordinarios verificados',sum(c['status']=='verified' for c in ordn),591)
R('  ordinarios jornadas',sum(int(c['actual_days']) for c in ordn),5319)
R('  especiales pares',len(spc),20); R('  especiales verificados',sum(c['status']=='verified' for c in spc),18)
R('  especiales jornadas acreditadas',sum(int(c['actual_days']) for c in spc if c['status']=='verified'),1302)
R('pares fuera de contadores (outside-counter-inventory)',len(outs),157)
R('  interseccion inventario/fuera',len(set(cv)&set(ou)),0)
R('  union inventario+fuera == pares en alcance',int((set(cv)|set(ou))==scoped),1,'dif: '+str(sorted((set(cv)|set(ou))^scoped)[:6]))
R('  pares de inventario fuera de alcance',len(set(cv)-scoped),0); R('  pares de alcance sin clasificar',len(scoped-set(cv)-set(ou)),0)
R('  fuera de contadores: jornadas',sum(int(o['actual_days']) for o in outs),'' ,'solo informativo')
R('  fuera de contadores con estado contextual_link_verified',sum(o['status']=='contextual_link_verified' for o in outs),2,','.join(f"{o['file']}/{o['lang']}" for o in outs if o['status']=='contextual_link_verified'))
# 550 y 238
j238=[(m['idioma'],m['jornadas']) for m in mat if m['archivo']=='238.json']
R('238: jornadas por idioma (matriz)',';'.join(f'{a}={b}' for a,b in j238),'es=275;en=275;pt=275')
R('238 en el inventario ritual',';'.join(f"{l}:{cv[('238.json',l)]['status']}/{cv[('238.json',l)]['actual_days']}" if ('238.json',l) in cv else f'{l}:no' for l in('es','en','pt')),'es:no;en:reserved/275;pt:reserved/275')
R('550 = 275 x 2',275*2,550)
# jornadas-idioma fuera del inventario
tot_scoped_days=sum(int(m['jornadas']) for m in mat if (m['archivo'],m['idioma']) in scoped)
R('jornadas-idioma en alcance (suma matriz)',tot_scoped_days,'' ,'verificadas+reservadas+fuera = '+str(vd+rd_+sum(int(o['actual_days']) for o in outs)))
# --- 3. cambios posteriores al inventario (13 deltas) vs credito
be=[]
for n in ('body-evidence.csv','finalize-first-batch.csv','repair-extend-evidence.csv','repair-daily-notes.csv'):
    be+=rd(os.path.join(ev,'r2-owner-decisions-2026-12-12',n))
chg=sorted({b['file'] for b in be if b['before']!=b['after']})
cp=collections.defaultdict(int)
for b in be: cp[(b['file'],b['lang'])]+=int(b['changed_prayers'] or 0)
rows=[]
for f in chg:
    for l in('es','en','pt'):
        c=cv.get((f,l)); o=ou.get((f,l))
        rows.append(dict(archivo=f,idioma=l,en_alcance=int(f not in exc),inventario=(c['status']+'/'+c['kind']) if c else '',fuera_contadores=o['status'] if o else '',
                         dias=(c or o or {}).get('actual_days',''),changed_prayers_declarados=cp[(f,l)]))
with open(os.path.join(out,'cambios_posteriores_vs_credito.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=list(rows[0]));w.writeheader();w.writerows(rows)
R('archivos con before!=after (union de 4 CSV de owner-decisions)',len(chg),13,','.join(chg))
vc=[r for r in rows if r['inventario'].startswith('verified') and r['changed_prayers_declarados']>0]
R('pares VERIFICADOS en el inventario con cuerpo cambiado (changed_prayers>0) tras lot68',len(vc),'','; '.join(r['archivo'][:3]+'/'+r['idioma'] for r in vc))
with open(os.path.join(out,'recalculo_cifras.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=list(res[0]));w.writeheader();w.writerows(res)
for r in res: print(r['coincide'].ljust(4),r['medida'],'=',r['recalculado'],'| declarado',r['declarado'],'|',r['nota'][:90])
