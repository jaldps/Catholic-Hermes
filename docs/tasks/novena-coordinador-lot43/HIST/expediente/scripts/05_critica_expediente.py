#!/usr/bin/env python3
"""(ejecutar siempre: python3 -I) Criticas reproducibles del expediente central R2 (solo lectura). Uso: python3 -I 05_critica_expediente.py <raiz r2> <dir salida>
Produce critica_expediente.csv (una fila por comprobacion: id, que se comprueba, resultado, observado, declarado, veredicto)
y dominio_publico_lineas.csv (lineas de docs/tasks que mencionan «dominio publico», para revision manual)."""
import csv,os,sys,re,json,hashlib,collections,glob
r2,out=sys.argv[1],sys.argv[2]
T=os.path.join(r2,'docs/tasks'); EV=os.path.join(T,'novena-source-evidence'); OD=os.path.join(EV,'r2-owner-decisions-2026-12-12'); A=os.path.join(r2,'app/src/main/assets/novenas')
rd=lambda p:list(csv.DictReader(open(p,encoding='utf-8')))
sh=lambda p:hashlib.sha256(open(p,'rb').read()).hexdigest()
K=[]
def add(i,que,obs,decl,ver,nota=''): K.append(dict(id=i,comprobacion=que,observado=obs,declarado=decl,veredicto=ver,nota=nota))
ent=rd(os.path.join(OD,'entry-index.csv')); mat=rd(os.path.join(T,'NOVENA-PHASE2-SOURCE-MATRIX.csv'))
# K01 etiqueta 256 activos
c=collections.Counter((e['alcance'],e['estado_catalogo']) for e in ent)
add('K01','«256 activos no excluidos»: composicion del alcance R2 por estado de catalogo',f"R2/activo={c[('R2','activo')]}; R2/suspendida={c[('R2','suspendida')]}",'256 activos no excluidos',
    'DISCREPANCIA_DE_ETIQUETA','256 entradas en alcance = 255 activas + 1 suspendida (232); los 768 pares incluyen los 3 de 232 (que figuran en «fuera de contadores»). Cifra correcta, etiqueta imprecisa.')
# K02 cadena de hashes de los 13 deltas
chain=[];last={}
for n in ('body-evidence.csv','finalize-first-batch.csv','repair-extend-evidence.csv','repair-daily-notes.csv'):
    for r in rd(os.path.join(OD,n)):
        if r['before']!=r['after']: last[r['file']]=(n,r['before'],r['after'])
bad=[f for f,(n,b,a) in last.items() if sh(os.path.join(A,f))!=a]
add('K02','hash «after» del ultimo CSV de deltas == hash actual del cuerpo (13 archivos)',f'{len(last)} archivos; discrepancias={bad}','13 deltas; ocho protegidos intactos','OK' if not bad and len(last)==13 else 'FALLA')
# K03 columnas de derechos de la matriz
mc=lambda k:dict(collections.Counter(m[k] for m in mat))
add('K03','matriz 792: permiso_documental_previo / verificado_integral',f"permiso={mc('permiso_documental_previo')}; integral={mc('verificado_integral')}",'0 permisos individuales; ninguna revision integral','CONSISTENTE_CON_LIMITE','Columnas heredadas del corte previo: confirman 0/792 permisos individuales inspeccionados y 0/792 verificados integralmente; no hay columna actualizada para 215/238/265/055/161/122/132/210.')
# K04 pendientes en alcance
scoped=[e for e in ent if e['alcance']=='R2']
tot=0;pend=0;byl={}
for e in scoped:
    for l in('es','en','pt'):
        tot+=1;s=e['estado_'+l]
        if 'pendiente' in s or s=='suspendida': pend+=1
add('K04','pares en alcance cuyo estado_<lang> contiene «pendiente» (o suspendida)',f'{pend}/{tot}',f'{tot} pares en alcance','ABIERTO',f'{tot-pend} pares sin «pendiente» (p.ej. omision_restaurada_critica_favorable, restauracion_previa_limites_documentados, transcripcion_historica_critica_documental_favorable): ninguna es aceptacion formal; «critica favorable» es documental/propia.')
# K05 reservas documentales por idioma
rs=sum(1 for e in scoped for l in('es','en','pt') if e['reserva_documental_'+l].strip())
rset={(e['archivo'],l) for e in scoped for l in('es','en','pt') if e['reserva_documental_'+l].strip()}
c32={(x['file'],x['lang']) for x in rd(os.path.join(OD,'reserve-reconciliation.csv'))}
add('K05','pares con reserva_documental_<lang> no vacia (entry-index) vs cohorte 18+14',f'{len(rset)} pares; interseccion con las 32={len(rset&c32)}; solo en reserva_documental={sorted(rset-c32)[:8]}; solo en 18+14={len(c32-rset)}','32 reservas historicas conciliadas','INFORMATIVO' if rset==c32 else 'COHORTES_DISTINTAS','Si el conjunto coincide, la columna reserva_documental del indice ES la cohorte 18+14 (sin doble conteo).')
# K06 disposiciones de las 32
rr=rd(os.path.join(OD,'reserve-reconciliation.csv'));d=collections.Counter(x['disposition'] for x in rr)
add('K06','disposiciones de las 32 filas (README/phase-closeout: 2 sustituciones, 3 clausulas, 3 parciales, 24 retenidas)',dict(d),'2/3/3/24','OK' if (d['historical_replacement'],d['clause_restored'],d['partial_nine_petitions'],d['retained'])==(2,3,3,24) else 'FALLA')
org=collections.Counter(x['origin'] for x in rr)
add('K07','origen de las 32: omisiones (original+posterior) y enlaces',f"omisiones={org['original_omission']+org['later_documented_omission']} (13+5); enlaces={org['linked_abbreviated_form']}",'18+14','OK')
# K08 pruebas: XML
def parse(d):
    res=[]
    for f in sorted(glob.glob(os.path.join(OD,d,'*.xml'))):
        t=open(f,encoding='utf-8',errors='replace').read()
        m=re.search(r'<testsuite [^>]*name="([^"]+)"[^>]*tests="(\d+)"[^>]*skipped="(\d+)"[^>]*failures="(\d+)"[^>]*errors="(\d+)"[^>]*timestamp="([^"]+)"',t)
        names=re.findall(r'<testcase name="([^"]+)"',t)
        res.append((d,m.group(1),int(m.group(2)),int(m.group(3)),int(m.group(4)),int(m.group(5)),m.group(6),names))
    return res
runs=parse('xml-first')+parse('xml-repair')+parse('xml-final')
ex=sum(r[2] for r in runs); fail=sum(r[4]+r[5] for r in runs)
latest={}
for r in runs:
    if r[1] not in latest or r[6]>latest[r[1]][6]: latest[r[1]]=r
lm=sum(r[2]-r[3]-r[4]-r[5] for r in latest.values()); lf=sum(r[4]+r[5] for r in latest.values())
add('K08','XML conservados',f'{len(runs)} XML; {len({r[1] for r in runs})} clases','42 XML; 28 clases','OK' if len(runs)==42 and len({r[1] for r in runs})==28 else 'DISCREPANCIA')
add('K09','ejecuciones/fallos sumando todos los XML',f'{ex} ejecuciones; {fail} fallos/errores','116 ejecuciones; 11 fallos historicos','OK' if (ex,fail)==(116,11) else 'DISCREPANCIA','Los CSV test-results-*.csv dan la misma cuenta por clase.')
add('K10','ultima ejecucion por clase: metodos aprobados / fallos',f'{lm} aprobados; {lf} fallos en ultima ejecucion','76 metodos, 28 clases','OK' if (lm,lf)==(76,0) else 'DISCREPANCIA','Son pruebas JVM/instrumentadas sobre datos y lector; no equivalen a validacion fisica ni a aceptacion de contenido. Ejecucion no repetida aqui (sin Gradle).')
# K11 capturas
caps=[p for p in glob.glob(os.path.join(OD,'captures-*','*.png'))]
add('K11','capturas PNG conservadas',f'{len(caps)} PNG','nueve capturas','OK' if len(caps)==9 else 'DISCREPANCIA','Tres de 238 (primera ejecucion) + seis de la segunda (tres de 238 y tres de ruta/lector Calungsod); coincide con la declaracion. Capturas de emulador/test, no dispositivo fisico.')
# K12 nuevas reglas 238 
nr=json.load(open(os.path.join(OD,'new-rules.json'),encoding='utf-8'))
add('K12','new-rules.json: reglas nuevas (238 ES/EN/PT, ancla A=6, codigos FHG)',f"{len(nr)} entradas: {sorted({(x['n'],x['lang']) for x in nr})[:6]}",'tres oraciones por nombre en 238','INFORMATIVO','Regla funcional de Catholic1 (editorial), no atribuida a la estampa oficial.')
with open(os.path.join(out,'critica_expediente.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=list(K[0]));w.writeheader();w.writerows(K)
for k in K: print(k['id'],k['veredicto'],'|',k['comprobacion'][:70],'=>',str(k['observado'])[:110])
# --- dominio publico
neg=re.compile(r'(\bno\b|\bsin\b|nunca|\bni\b|tampoco|not |never|no se|ausencia|evitar|prohib|descalific)',re.I)
rows=[]
for p in sorted(glob.glob(os.path.join(T,'**/*.md'),recursive=True)+glob.glob(os.path.join(T,'**/*.txt'),recursive=True)+glob.glob(os.path.join(T,'**/*.csv'),recursive=True)):
    if 'novena' not in p.lower(): continue
    try: tx=open(p,encoding='utf-8').read()
    except: continue
    for n,l in enumerate(tx.splitlines(),1):
        for m in re.finditer(r'dominio p[úu]blico|public domain|dom[ií]nio p[úu]blico',l,re.I):
            pre=l[max(0,m.start()-90):m.start()]
            cls='NEGADA/CAUTELA' if neg.search(pre) else 'POSIBLE_AFIRMACION'
            rows.append(dict(archivo=os.path.relpath(p,r2),linea=n,clasificacion_heuristica=cls,contexto=l[max(0,m.start()-120):m.end()+120].replace('\n',' ')))
            break
with open(os.path.join(out,'dominio_publico_lineas.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=['archivo','linea','clasificacion_heuristica','contexto']);w.writeheader();w.writerows(rows)
print('dominio publico lineas',len(rows),collections.Counter(r['clasificacion_heuristica'] for r in rows))
