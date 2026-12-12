#!/usr/bin/env python3
"""(ejecutar siempre: python3 -I) Concilia las 18 omisiones + 14 enlaces historicos (clave archivo/idioma, sin doble conteo) y comprueba los candidatos.
Uso: python3 -I 01_conciliar_32.py <raiz r2> <raiz lot43d> <dir salida>
Entradas: r2/docs/tasks/novena-source-evidence/r2-owner-decisions-2026-12-12/reserve-reconciliation.csv (lista autoritativa en R2),
          r2/.../omissions-coordinator-2026-12-11/acciones-32.csv (cola original), r2/.../NOVENA-PHASE2-SOURCE-MATRIX.csv,
          index.json, cuerpos, candidatos (HIST: lot43d/out/<id>; P1/P2/CLOSURE: work/prev = git archive de fbb91ce7; R2doc: r2/docs/tasks/novena-restoration-r2-candidates)."""
import csv,json,os,sys,hashlib,unicodedata,collections
r2,d43,out=sys.argv[1],sys.argv[2],sys.argv[3]
T=os.path.join(r2,'docs/tasks'); EV=os.path.join(T,'novena-source-evidence'); A=os.path.join(r2,'app/src/main/assets/novenas')
PREV=os.path.join(out,'work/prev/docs/tasks/novena-coordinador-lot43')
rd=lambda p:list(csv.DictReader(open(p,encoding='utf-8')))
sh=lambda p:hashlib.sha256(open(p,'rb').read()).hexdigest()
rr=rd(os.path.join(EV,'r2-owner-decisions-2026-12-12/reserve-reconciliation.csv'))
q0=rd(os.path.join(EV,'omissions-coordinator-2026-12-11/acciones-32.csv'))
mat={(m['archivo'],m['idioma']):m for m in rd(os.path.join(T,'NOVENA-PHASE2-SOURCE-MATRIX.csv'))}
idx={e['bodyFile']:e for e in json.load(open(os.path.join(A,'index.json'),encoding='utf-8'))}
cl={(x['archivo'],x['idioma'].lower()):x for x in rd(os.path.join(PREV,'CLOSURE/reservas/reservas-32.csv'))}
# --- candidatos: (etiqueta, ruta relativa a base, base)
H=lambda i:('HIST',f'out/{i}/{i}-candidate.json',d43)
P1=lambda p:('P1@58ffb453..fbb91ce7','P1/'+p,PREV)
RD=lambda f:('R2doc',f'docs/tasks/novena-restoration-r2-candidates/{f}',r2)
CAND={'015':[H('015'),RD('015-noronha-1747-annotated.json')],'025':[H('025')],
 '033':[H('033'),P1('033-077-151/033/033-candidate.json')],
 '077':[P1('033-077-151/077/077-candidate.json'),RD('077-es-lasance-alternative.json')],
 '096':[H('096'),P1('096/096-candidate.json'),RD('096-short-alternative.json')],
 '104':[P1('crit-025-104-189-195/104-ES-lecturas-Heraldos2022.json')],
 '122':[H('122'),P1('122/122-candidate.json')],
 '132':[RD('132-cartaya-pt-alternative.json'),P1('132/132-variant-pt-martires-candidate.json')],
 '151':[H('151')],'161':[RD('161-french-petition-coordinator.json')],'176':[RD('176-2015-variant-coordinator.json')],
 '178':[],'189':[H('189')],'195':[P1('crit-025-104-189-195/195-ES-nueve-propias-catholic.net.json')],'210':[P1('210/210-notas-editoriales-propuestas.json')]}
def cpath(c): return os.path.join(c[2],c[1])
def ctxt(i,lang):
    xs=[]
    for c in CAND[i]:
        p=cpath(c)
        if not os.path.exists(p): xs.append(f'{c[0]}:{c[1]} (NO ENCONTRADO)'); continue
        base={'HIST':'lot43d/','R2doc':'r2/','P1@58ffb453..fbb91ce7':'git fbb91ce7:docs/tasks/novena-coordinador-lot43/'}[c[0]]
        xs.append(f'{c[0]}: {base}{c[1]} sha256={sh(p)}')
    if (i,lang)==('195','en'): return 'ninguno para EN (el P1 195-ES-nueve-propias... es ES, otra fila no incluida en las 32): '+' || '.join(xs)
    if i=='210': return 'cuerpo PT ya instalado en R2 (Vilarino 1923); solo notas propuestas, no cuerpo: '+' || '.join(xs)
    return ' || '.join(xs) if xs else 'ninguno'
# --- residual exacto por fila (criterio propio; el texto de R2 va aparte, literal)
RES={}
def put(i,langs,txt):
    for l in langs: RES[(i,l)]=txt
put('015',['pt'],'Faltan las nueve meditaciones propias y la letania de la recension Peregrinus/MBC (R2 repite un bloque abreviado x9; sus testigos completos llevan (c)/«todos os direitos reservados» y estan descalificados). Alternativa distinta HIST: Noronha 1747 (BNP R.28079//12 P., purl.pt/39662), PT completo + ES/EN propias = SUSTITUCION de familia (no restauracion). Residual: (a) decision de familia; (b) cotejo independiente del facsimil y de ES/EN propias; (c) condiciones de uso de la reproduccion BNP no comprobadas; (d) revision competente.')
put('025',['es','en','pt'],'Faltan dos parrafos comunes del testigo moderno completo (R2: una oracion x9, prayer_distintos=1); procedencia/edicion no acreditada y los testigos completos (catholicnovenaapp, Intercede) llevan (c) -> no sirven de fuente. Alternativa distinta HIST: P. Felix S.J., «Sodalist\'s Friend» (Filadelfia 1861, pp. 67-93) = SUSTITUCION de familia; residual: decision de familia e identidad (preparacion de Pentecostes, no «Reina de los Apostoles»; dia 10 fuera de 9 dias), OCR EN verificado solo en ~4 de ~24 paginas, ES/PT sin segunda lectura, condiciones de uso del escaneo no revisadas.')
put('033',['es','en','pt'],'D4 de R2 repite la propia del D5 (prayer_distintos=8). Restitucion D4 candidata: HIST = Picpus 1899 (Lattelais, Paris, imprimatur card. Richard 9-XII-1898, pp. 350-351; ES/EN/PT propias desde el frances); P1 = D4 Larkin/Catholic Crusade (pagina sin autor/edicion). Residual: aceptacion del candidato (elegir HIST o P1), atribucion «Jean Eudes» no comprobada, condicion no comercial de Google sobre el escaneo (archivo, no texto), revision competente del D4 propio. Identificacion del impreso de Larkin (ed. 1956/1960/1997) sigue abierta.')
put('077',['en','pt'],'Falta la suplica comun posterior a la peticion personal en D1-D9. La variante Crusade no acredita permiso ni identidad literal. Candidato P1 trae el parrafo x9 (atribucion verificada solo para la Oracion a San Gabriel, boletin Villa Luro 526, imprimatur 1993). Residual: decision de variante (EN/PT), rebase de notas sobre R2 vigente, y testigo sin reserva de la redaccion exacta; asignada a Codex (briefing): no duplicar.')
put('077',['es'],'Segundo parrafo ausente en la forma ES abreviada; el P1 identifica solo la Oracion a San Gabriel (boletin 526) y una forma extensa con lecturas/practicas. Alternativa R2doc: Lasance 1914 p.585 (otra recension, oracion unica x9). Residual: decision de variante, rebase de notas, permiso/edicion de la forma extensa no acreditados; asignada a Codex.')
put('096',['es'],'R2 solo referencia (ES) la edicion Caballeros de la Virgen (ene-2025); el cuerpo vigente es la forma salesiana abreviada. Candidato HIST trilingue completo sobre el PDF de Caballeros (14 pp., ES transcripcion comprobada 21/21 bloques; EN/PT propias). Residual: derechos del PDF sin aviso visible pero sin permiso publico ni individual (la decision editorial de Jose no es licencia); catalogo Smithsonian ref589 no consultable (403); impreso salesiano 1929 no localizado; integracion (index titulo «forma abreviada», contadores) y revision pastoral competente.')
put('104',['es'],'Nuevas referencias sanjudastadeo.org ES/EN: las nueve propias en ES requieren reutilizacion verificada; EN completa es distinta; PT depende de traduccion del ES completo. P1: lecturas ES Heraldos 2022 (variante, sin aviso visible). Residual: decision de variante o permiso; no se acredita licencia de copia ni traduccion; asignada a Codex.')
put('122',['es','en','pt'],'Instaladas las nueve peticiones EN aportadas por Jose + ES/PT propias (D8 «our joy»). Falta continuacion inicial («and intercede for us before the throne of Mercy and Grace...») y Oracion final en D1-D9 x3. Candidato HIST: folleto SMC Honolulu (2 pp., sin aviso de derechos en el PDF, pero el texto coincide con la Basilica de Cebu «All Rights Reserved» y el sitio SMC dice (c) 2025) -> riesgo de titularidad; sin permiso publico/individual. Residual: aceptar el riesgo (decision de Jose/Chaty) o dejar sin cierre; tercer testigo independiente inexistente; folleto Manila 2012 ilegible; ES/PT sin revision nativa.')
put('132',['pt'],'Sustituido por Cartaya (Sevilla, s. XVIII; idus.us.es), PT propia, nueve particulares + comunes + cinco PN/AM escritos; la edicion parroquial anterior queda en Git. ES/EN siguen siendo las formas breves previas (no traducen Cartaya). Residual: revision linguistica/pastoral independiente; unificacion traducida ES/EN de Cartaya pendiente; facsimil/derechos de idus.us.es no documentados; la variante Martires (P1) es otra familia, no intercambiar.')
put('151',['es','en','pt'],'Suplica/novenario completo ausente en R2 (forma abreviada). Candidato HIST: novenario transcrito de Miles Christi 2020 y cotejado con Apostolado de la Piedad Popular 2018 (ES; EN/PT propias); autor NO identificado (Tercero escribio la Vida de 1726, no se prueba que escribiera el novenario); los dos blogs comparten erratas = un solo testigo. Residual: impreso/facsimil no localizado (BDH, Medina, BNM/UNAM, WorldCat no accesibles), derechos de la transcripcion moderna, revision pastoral (autolesion D5, «gentiles y herejes», indulgencias), contadores del lector.')
put('161',['es','en','pt'],'RESTITUIDA en R2 la clausula breve (27 jornadas-idioma). Residual: autoria/alcance de reutilizacion de la fuente parroquial (stgen.info) no acreditados; el cuerpo no traduce linea a linea el frances (variante, P1); revision independiente de traducciones. Candidato R2doc 161-french-petition (peticion francesa completa) no incorporado: variante, no restitucion literal.')
put('176',['es','en','pt'],'Pasaje de la peticion ausente; solo testigo moderno (Intercede, (c)). Candidato R2doc: variante de blog anonimo 2015 (retirando una frase = 27 cuerpos reversibles), no restitucion literal; notas heredadas sin actualizar. Residual: origen del pasaje, decision de familia, contexto no comparativo del sufrimiento; asignada a Codex.')
put('178',['es','en','pt'],'Inicio/invocacion omitido en D1-D9; solo existe en Intercede ((c) expreso); la variante institucional es distinta y no lo restituye. Sin candidato. Residual: testigo no reservado o licencia documentada; buscar impreso (biblio P1 INFORME-BIBLIO-178: Gallica/Hathi/BNDigital bloqueados); asignada a Codex.')
put('189',['en'],'D4/D8/D9 EN ausentes. Candidato HIST restaura D4/D8/D9 desde E1 (PDF) y E2 (blog 2012) sin aviso visible (D9 literal, sin la coma de P1). Residual: edicion/titular de origen no identificados (sin impreso anterior a 2012), aceptacion por Chaty, D9 «Amen.» vs «We pray especially for», revision pastoral de la promesa D9; el marco ES/PT sigue procediendo de Intercede ((c)).')
put('189',['pt'],'D5 PT (suplica vocacional) y clausula final D8 ausentes. Candidato HIST restaura D5 y D8 desde PDF parroquial 2020 (P1) y blog (P2). Residual: autor/edicion del PDF parroquial no declarados; cantidad de Ave Marias 1 vs 10 sin resolver (se mantiene 1); marco PT/ES procede de Intercede ((c)): reemplazo = otra familia.')
put('195',['en'],'Falta la invocacion de la segunda oracion (2 parrafos/dia, D1-D9); garden/gardens posible variante, no corregir por similitud. Candidato: ninguno para EN (P1 trae solo las nueve propias ES de catholic.net, otra fila). Residual: alcance exacto del testigo (Roscrea/carmelita), reserva explicita del sitio carmelita, rebase de notas; asignada a Codex.')
put('210',['pt'],'Sustituido por Vilarino SJ (Bilbao 1923, pp. 349-354; archive.org), PT historica: nueve particulares + tres PN/AM escritos; ES = adaptacion local, EN = forma Efficacious distinta. Residual: revision linguistica/pastoral independiente; CNP prohibe copiar (no usado); notas editoriales P1 de dias 1,2,3,8,9 con citas del Catecismo sin verificar; escaneo archive.org sin condiciones revisadas.')
assert len(rr)==32 and len(RES)==32,(len(rr),len(RES))
rows=[];seen=set()
for x in rr:
    i=x['file'][:3]; l=x['lang']; k=(i,l)
    assert k not in seen; seen.add(k)
    m=mat[(x['file'],l)]
    tipo='omision' if x['origin'] in('original_omission','later_documented_omission') else 'enlace'
    rows.append(dict(id=i,titulo_real=idx[x['file']]['title'][l],idioma=l,tipo=tipo,
      estado_actual_R2=f"{x['current_status']} (disposicion R2: {x['disposition']}; matriz: {m['estado_trabajo']})",
      requisito_residual_exacto=RES[k],candidato_existente=ctxt(i,l),
      origen_en_R2=x['origin'],estado_previo_R2=x['previous_status'],requisito_R2_literal=x['exact_requirement'],
      dias_afectados=cl.get((i,l),{}).get('dias',''),disposicion_CLOSURE=cl.get((i,l),{}).get('disposicion',''),
      sha256_cuerpo_R2=x['sha256'],
      en_cola_original_acciones32=int(any(q['archivo']==x['file'] and q['idioma']==l for q in q0))))
fn=list(rows[0].keys())
with open(os.path.join(out,'omisiones_enlaces_32.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=fn);w.writeheader();w.writerows(rows)
from collections import Counter
print('filas',len(rows),Counter(r['tipo'] for r in rows),'ids',len({r['id'] for r in rows}),'claves unicas',len(seen))
print('en cola original acciones-32:',sum(r['en_cola_original_acciones32'] for r in rows),'de',len(q0))
print('estado R2:',Counter(r['estado_actual_R2'].split(' ')[0] for r in rows))
# --- cruce disposicion CLOSURE (fbb91ce7) x disposicion R2 actual
xt=collections.Counter((cl[(x['file'][:3],x['lang'])]['disposicion'],x['disposition']) for x in rr)
with open(os.path.join(out,'cruce_CLOSURE_vs_R2.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.writer(fh);w.writerow(['disposicion_CLOSURE','disposicion_R2_actual','filas']);[w.writerow([a,b,n]) for (a,b),n in sorted(xt.items())]
print('cruce',dict(xt))
# --- cohortes: cola original (acciones-32, lot47) vs lista actual (reserve-reconciliation)
ent={x['archivo']:x for x in rd(os.path.join(EV,'r2-owner-decisions-2026-12-12/entry-index.csv'))}
qs={(q['archivo'],q['idioma']) for q in q0}; rs={(x['file'],x['lang']) for x in rr}
co=[]
for k in sorted(qs|rs):
    f,l=k; e=ent[f]
    co.append(dict(archivo=f,idioma=l,en_cola_original_32=int(k in qs),en_lista_actual_32=int(k in rs),
      estado_actual_R2=e['estado_'+l],pertenece=('ambas' if k in qs and k in rs else ('solo cola original (salio de la lista: restitucion local ya integrada en R2, pendiente revision)' if k in qs else 'solo lista actual (alta posterior: enlace/omision documentada despues de lot47)'))))
with open(os.path.join(out,'cohortes_cola_original_vs_actual.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=list(co[0]));w.writeheader();w.writerows(co)
print('cohortes: cola original',len(qs),'lista actual',len(rs),'interseccion',len(qs&rs),'union',len(qs|rs))
# --- comprobacion estructural de candidatos (estatica)
N=lambda s:unicodedata.normalize('NFC',s or '')
def fmt(raw):
    j=json.loads(raw)
    for k,v in (('compacto',json.dumps(j,ensure_ascii=False,separators=(',',':'))),('indent2',json.dumps(j,ensure_ascii=False,indent=2))):
        if raw==v: return k+'_sinLF'
        if raw==v+'\n': return k+'+LF'
    return 'otro('+str(raw.count('\n'))+'nl)'
cc=[]
for i,lst in CAND.items():
    cur=json.load(open(os.path.join(A,i+'.json'),encoding='utf-8')); cb={d['dayNumber']:d for d in cur['days']}
    for c in lst:
        p=cpath(c)
        if not os.path.exists(p): cc.append(dict(id=i,etiqueta=c[0],ruta=c[1],existe=0));continue
        try: j=json.load(open(p,encoding='utf-8'))
        except Exception as e: cc.append(dict(id=i,etiqueta=c[0],ruta=c[1],existe=1,json_valido=0,error=str(e)[:80]));continue
        raw=open(p,'rb').read().decode('utf-8')
        days=j.get('days',[]); nv=0;ne=0;nd=0;nt=0
        for d in days:
            for f in('meditation','prayer'):
                for l in('es','en','pt'):
                    v=(d.get(f) or {}).get(l,'') if isinstance(d.get(f),dict) else ''
                    nt+=1; nv+= bool(v.strip())
                    r=(cb.get(d['dayNumber'],{}).get(f) or {}); r=r.get(l,'') if isinstance(r,dict) else ''
                    ne+= N(v)==N(r)
        cc.append(dict(id=i,etiqueta=c[0],ruta=c[1],existe=1,json_valido=1,sha256=sh(p),dias=len(days),
          dayNumbers_1a9=int([d['dayNumber'] for d in days]==list(range(1,10))),campos_med_prayer_no_vacios=f'{nv}/{nt}',
          iguales_a_R2_vigente=f'{ne}/{nt}',formato_candidato=fmt(open(p,encoding='utf-8',newline='').read()),formato_R2_cuerpo=fmt(open(os.path.join(A,i+'.json'),encoding='utf-8',newline='').read()),
          nota='base distinta de R2 vigente: comparar tras rebase' if c[0].startswith('P1') else ''))
keys=['id','etiqueta','ruta','existe','json_valido','sha256','dias','dayNumbers_1a9','campos_med_prayer_no_vacios','iguales_a_R2_vigente','formato_candidato','formato_R2_cuerpo','nota','error']
with open(os.path.join(out,'candidatos_check.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=keys,extrasaction='ignore');w.writeheader();w.writerows(cc)
for c in cc: print(c.get('id'),c.get('etiqueta'),c.get('dias'),c.get('campos_med_prayer_no_vacios'),c.get('iguales_a_R2_vigente'),c.get('formato_candidato'),c.get('formato_R2_cuerpo'),(c.get('sha256') or '')[:10])
