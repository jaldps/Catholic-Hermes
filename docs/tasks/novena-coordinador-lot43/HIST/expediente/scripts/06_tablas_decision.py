#!/usr/bin/env python3
"""(ejecutar siempre: python3 -I) Genera propuestas_074_213_270_272_274.csv y criterios_aceptacion_formal.csv.
Cifras que se pueden recalcular se leen de R2; el resto es juicio documentado (columna 'tipo_evidencia').
Uso: python3 -I 06_tablas_decision.py <raiz r2> <dir salida>"""
import csv,os,sys,hashlib,glob,collections,json
r2,out=sys.argv[1],sys.argv[2]
T=os.path.join(r2,'docs/tasks'); EV=os.path.join(T,'novena-source-evidence'); CD=os.path.join(T,'novena-restoration-r2-candidates')
rd=lambda p:list(csv.DictReader(open(p,encoding='utf-8')))
sh=lambda p:hashlib.sha256(open(p,'rb').read()).hexdigest()
def c(f): return f"docs/tasks/novena-restoration-r2-candidates/{f} sha256={sh(os.path.join(CD,f))}"
rights=rd(os.path.join(EV,'scope-rights-2026-12-11/rights-792.csv'))
ent=rd(os.path.join(EV,'r2-owner-decisions-2026-12-12/entry-index.csv'))
rg=collections.Counter(r['rights_group'] for r in rights); ec=collections.Counter(r['evidence_class'] for r in rights)
resv_ids=sorted({r['file'] for r in rights if r['rights_group']=='reserva_o_titular_identificado'})
scoped=[e for e in ent if e['alcance']=='R2']
pend=sum(1 for e in scoped for l in('es','en','pt') if 'pendiente' in e['estado_'+l] or e['estado_'+l]=='suspendida')
crit_pend=sum(1 for e in scoped for l in('es','en','pt') if 'critica' in e['estado_'+l] and 'pendiente' in e['estado_'+l])
prov=[]
for f in glob.glob(os.path.join(r2,'app/src/main/assets/novenas/provenance/*.json')): prov+=json.load(open(f,encoding='utf-8'))
pr=sum(1 for p in prov if p['status']=='pastoral_review')
# ---------------- propuestas
P=[
dict(id='074',titulo='Novena a San Francisco de Asis',estado_R2='ES/PT variante_documentada_pendiente_cotejo_integral; EN omision_restaurada_critica_favorable (matriz/entry-index)',
 candidato_listo_no_incorporado=c('074-es-lasance-alternative.json')+'; fuente Lasance, Prayer-Book for Religious, Benziger 1914, p.1032 (archive.org prayerbookreligi00lasauoft)',
 estado_candidato='ES/PT: traduccion propia de las tres invocaciones (EN ya vigente = Lasance, 45/81 campos iguales a R2). Es VARIANTE de alcance reducido: no restaura las nueve propias de la familia extensa.',
 bloqueo='Derechos: sin aviso en el escaneo, antiguedad no prueba dominio publico; imprimatur del impreso no se traslada a la traduccion. Cotejo visual del escaneo NO repetido aqui.',
 veredicto='CANDIDATO_LISTO_NO_INCORPORADO_LEGITIMO (decision de variante/familia delegada a Chaty; cumple la regla: sin reserva expresa visible)',accion='Chaty decide variante; si se adopta, alinear nota (ya trilingue) y no declarar dominio publico.'),
dict(id='213',titulo='Novena al Inmaculado Corazon de Maria',estado_R2='ES/PT orden_y_erratas_corregidos_pendiente_critica (nueve meditaciones ausentes); EN cotejo testigo moderno pendiente derechos',
 candidato_listo_no_incorporado=c('213-es-lings-alternative.json')+'; fuente Lings, Our Favorite Novenas pp.199-201 (c.1897; ejemplar posterior a 1906)',
 estado_candidato='Alternativa distinta (traduccion propia; 27 campos iguales a R2, 54 distintos). ASIGNADA A CODEX.',
 bloqueo='No duplicar: Codex asume 213 (briefing). Solo se registra el candidato existente y su SHA.',veredicto='NO_DUPLICAR_CODEX',accion='Ninguna por parte de esta entrega.'),
dict(id='270',titulo='Novena a Nuestra Senora de Suyapa',estado_R2='edicion_compuesta_ratificada_pendiente_validacion_integral; procedencia pastoral_review',
 candidato_listo_no_incorporado=c('270-suyapa-2026-with-2025-preparatory.json')+' (YA INCORPORADO: 54/54 campos meditation/prayer iguales a R2, recalculado por scripts/02)',
 estado_candidato='Integrado en R2 (lote 34). No hay candidato de cuerpo pendiente. Quedan correcciones de cita MPF (D5 truncada hasta «...supremo.»; D7 comilla sin cerrar; rotulo «SS. Leon XIV») propuestas por la critica hermana out/critica/CAMBIOS-PROPUESTOS.csv (clases A/B/C).',
 bloqueo='Discrepancia de derechos: P2 (85d3ddd) no vio aviso de derechos en el PDF 2026; la matriz R2 registra «reserva CEH 2026»; reserva no re-verificada aqui (yumpu/vatican.va no consultados). Permiso individual no inspeccionado.',
 veredicto='SIN_CANDIDATO_PENDIENTE; correcciones de cita = decision editorial (completar cita oficial vs. conservar recorte del folleto)',accion='Recotejar PDF/aviso CEH; decidir completar citas con texto oficial (nn. 28, 38) o mantener recorte con nota.'),
dict(id='272',titulo='Novena al Divino Nino Jesus del 20 de Julio',estado_R2='orden_lector_corregido_pendiente_cotejo_edicion; procedencia pastoral_review; fuente activa EWTN',
 candidato_listo_no_incorporado=c('272-divino-nino-biblical-annotated.json')+' (derivado de la misma fuente EWTN)',
 estado_candidato='0/81 campos iguales a R2 (R2 ya corrigio 50 bloques EN/PT y erratas en lote 60). El candidato hereda la fuente con reserva.',
 bloqueo='RESERVA EXPRESA en el activo y en el candidato: «© 2026 EWTN Inc. Todos los derechos reservados» (procedencia R2). Sin alternativa historica identificada (devocion del s. XX); PDF del santuario (irp.cdn-website.com) citado como alternativa no usada, sin evaluar derechos.',
 veredicto='BLOQUEO_DERECHOS (ningun candidato legitimo)',accion='Permiso documentado, o edicion sin reserva (p.ej. PDF del santuario tras comprobar aviso), o suspension; no sustituir por analogia.'),
dict(id='274',titulo='Novena a Santa Eduviges',estado_R2='orden_lector_corregido_pendiente_cotejo_edicion; procedencia pastoral_review; fuente activa Biblioteca Catolica',
 candidato_listo_no_incorporado=c('274-paredes-1869-page-transition.json')+'; variante con marcador de laguna: '+c('274-paredes-1869-annotated.json')+'; version previa: git 85d3ddd1:docs/tasks/novena-alternativas-grupoA/274-candidate.json sha256=25c36ee6c41c808aaeb6e389370b9c7107e62cdbfc76b2d68f052ddbb836390e (verificado: coincide con el archivo local de la entrega P2; no figura en el snapshot r2/)',
 estado_candidato='9 dias ES/EN/PT completos (54 campos distintos del activo: familia distinta). Fuente: Paredes S.I., Aguascalientes (Higinio Aleriano) 1869, pp.10-32, Google Books LXWQW2PNjKEC, sin aviso de derechos visible.',
 bloqueo='Activo vigente: «Todos direitos reservados a Biblioteca Catolica, @2026» (reserva expresa -> descalifica el texto activo salvo permiso documentado). Candidato: antiguedad no prueba dominio publico; condiciones de Google Books del escaneo no revisadas; DISCREPANCIA P2/R2 sobre pp.16-17: P2 reconfirmo visualmente un blanco real; lote 35 de R2 retiro el marcador de laguna (27 oraciones) argumentando que «pidote» rige los complementos. Nadie ha cotejado un 2.o ejemplar.',
 veredicto='CANDIDATO_LISTO_NO_INCORPORADO_LEGITIMO (sustitucion de familia autorizada por la delegacion del 12-XII; reemplaza un texto con reserva expresa)',accion='Chaty: sustituir activo por candidato; decidir marcador de laguna (annotated) vs transicion (page-transition) tras recotejo visual pp.16-17; Gloria Patri sin cantidad inferida.'),
]
with open(os.path.join(out,'propuestas_074_213_270_272_274.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=list(P[0]));w.writeheader();w.writerows(P)
# ---------------- criterios
Cr=[]
def a(i,grupo,crit,estado,disp,falta,quien,tipo): Cr.append(dict(id=i,grupo=grupo,criterio=crit,estado=estado,evidencia_disponible=disp,evidencia_que_falta=falta,quien_puede_cerrarlo=quien,tipo_evidencia=tipo))
a('D1','Derechos especificos','Permiso o licencia individual documentado por entrada/idioma (texto, traduccion, audio, distribucion en app)','ABIERTO (0/792)',
  f"rights-792.csv: permission_state no_inspeccionado=792; certified_permission=no 792/792; clases de evidencia: {dict(ec)}",
  'Documento de licencia/permiso (o declaracion formal escrita del propietario citada por ID e idioma) por cada fuente en uso; alcance explicito (app offline, traduccion, audio, distribucion). Una declaracion global del propietario no figura como documento individual.',
  'Propietario (Jose) / titulares; el Coordinador no contacta titulares','recalculado (rights-792.csv)')
a('D2','Derechos especificos','Texto activo con reserva expresa (©/derechos reservados)','ABIERTO',
  f"IDs con rights_group=reserva_o_titular_identificado: {resv_ids} (en alcance R2: 127, 232 suspendida, 270, 272, 274; fuera: 269, 271). Activos: 272 EWTN «© 2026»; 274 «Todos direitos reservados»; 270 «reserva CEH 2026» (sin reverificar); 127 base brasileña/Deeter ©; 122 (SMC © 2025 / Basilica «All Rights Reserved») solo en el candidato.",
  'Para cada ID: permiso documentado, o sustitucion por fuente sin reserva (274: candidato Paredes 1869 listo; 272: ninguno legitimo), o retirada.',
  'Chaty/Jose (decision de familia delegada) + titulares','recalculado (rights-792.csv) + citado (procedencia)')
a('D3','Derechos especificos','24 de las 32 reservas historicas (18 omisiones + 14 enlaces) retenidas','ABIERTO (24/32)',
  'omisiones_enlaces_32.csv (columna requisito_residual_exacto) y reserve-reconciliation.csv (disposition=retained: 24)',
  'Por fila: testigo sin reserva expresa de la recension exacta, o permiso documentado, o decision de sustituir familia (candidatos HIST 015/025/033/096/122/151/189 existen, ninguno incorporado).',
  'Chaty/Jose para sustituciones; Codex para 077/104/176/178/195','recalculado')
a('D4','Derechos especificos','Afirmaciones «dominio publico» sin evidencia en docs de R2','ABIERTO (correccion documental)',
  'dominio_publico_lineas.csv: lineas POSIBLE_AFIRMACION a revisar; sin evidencia de marca institucional: NOVENA-RESTORATION-R2-SOURCES-B.md:24 (Cartaya «de dominio publico por antiguedad»), NOVENA-RESTORATION-PEREGRINO.md:7, NOVENA-PHASE2-SOURCE-MATRIX.csv filas Pilar 1855 (743/745, ID 262 protegido: no tocar)',
  'Sustituir por «sin aviso de derechos visible en X (fecha)» o aportar evidencia (marca de dominio publico institucional + jurisdiccion). Con marca documentada (Wellcome Public Domain Mark; ficha BVMC) la afirmacion es atribuida, no propia.',
  'Chaty (edicion de docs R2)','recalculado (heuristica de regex; revision manual)')
a('D5','Derechos especificos','Condiciones de uso de reproducciones (escaneos) y licencias de catalogo','ABIERTO',
  'HIST: 055 (BIDICAM 1842 CC BY 4.0: atribucion obligatoria; 1850 Google Libros sin licencia declarada); 033 (Google Books: no comercial sobre el archivo); 025 (NYPL/archive.org no revisadas); 132 (idus.us.es); 210 (archive.org)',
  'Registro por reproduccion de la condicion aplicable y de que la app cumple (atribucion, uso no comercial).','Chaty (nota de procedencia por idioma)','citado de informes HIST/P1')
a('R1','Revision competente','Aprobacion o revision eclesial/teologica','NO INICIADO (0 aprobaciones)',
  f"provenance: {pr} entradas pastoral_review (+143 activa con contexto, 232 suspendida); informes pastorales propios (P2: 28+9+30 IDs a revision competente en inventarios)",
  'Dictamen de persona competente (teologo/obispo/censor segun el caso) sobre: 005 Corredentora, 122, 143 notas obligatorias, 189 D9, 232, 270 Co-redemptrix, 151 D5 autolesion/«herejes», 025 lenguaje severo, nueve contextos 127.','Autoridad eclesiastica competente; el Coordinador no contacta autoridades','citado (P2) + recalculado (provenance)')
a('R2','Revision competente','Critica independiente de traducciones propias ES/EN/PT','ABIERTO',
  f"entry-index: {crit_pend} pares en alcance con estado «...critica» + «pendiente»; candidatos HIST con traducciones propias sin revision nativa (015,025,033 D4,055,096,122,151,189)",
  'Revision por hablante competente de cada idioma, con cotejo palabra por palabra frente a la fuente; registro por dia.','Revisor independiente (no el autor de la traduccion)','recalculado + citado')
a('R3','Revision competente','Revision independiente de contextos previos y notas pastorales (267 decisiones acumuladas)','ABIERTO',
  'phase-closeout.md fase IV: «quedan critica competente y ambiguedades materiales»','Revision independiente documentada de contextos y atribuciones (270 MPF, 255, 024, 063/098/162).','Revisor competente','citado')
a('V1','Validacion fisica','Dispositivo real: accesibilidad (TalkBack), escala 130%/180%, 320 dp, orientacion, dock','NO INICIADO',
  'Capturas de pruebas/emulador: 9 PNG en r2-owner-decisions (recalculado, K11); 76 metodos aprobados en 28 clases (K10)','Capturas por adb en el telefono del propietario; sesion TalkBack; verificacion de lectura de los 9 dias largos (151, 025) a 320 dp/130%.','Propietario/Chaty (hardware)','recalculado (conteo) + citado (naturaleza)')
a('V2','Validacion fisica','Audio audible (TTS) y contadores manuales (238 nombres, 255, 215, 122)','NO INICIADO',
  'verification.txt: 825 jornadas-idioma de 238 con control manual; narracion simulada en tests','Escucha fisica; confirmar que la narracion de nombres sin desarrollar formulas es aceptable.','Propietario','citado')
a('V3','Validacion fisica','Ejecucion de pruebas en esta entrega','NO EJECUTADO',
  'Sin Gradle (regla del encargo). Las cifras de pruebas se recalcularon solo desde los XML/CSV conservados (K08-K10).','Una corrida central por Chaty con el mutex Global\\CatholicHermesGradle (--max-workers=1) tras integrar candidatos.','Chaty','declarado')
a('I1','Integracion','Candidatos de restauracion HIST (015,025,033,055,096,122,151,189) y P1/P2/CLOSURE no integrados','ABIERTO',
  'omisiones_enlaces_32.csv + candidatos_check.csv (SHA, estructura); scripts apply/revert por candidato (HIST)','Decision de familia por candidato; rebase sobre R2 vigente (P1 trae base cde400f6); ajustar index.json (titulos/descripciones: 096 «forma salesiana abreviada», 025 identidad Pentecostes, 015), provenance, matriz, fixtures/hashes, contadores del lector; 9 dias a 320 dp/130%.','Chaty (integrador unico)','recalculado (estructura) + citado')
a('I2','Integracion','Correccion de etiquetas/cifras del expediente central','ABIERTO (menor)',
  'critica_expediente.csv K01 («256 activos» = 255 activos + 232 suspendida); K04 (701/768 pares con estado pendiente)','Reformular «256 activos no excluidos» como «256 entradas en alcance (255 activas, 1 suspendida)»; incluir columna de permiso/estado actual en la matriz (la heredada marca 0/792).','Chaty','recalculado')
a('I3','Integracion','Base exacta del snapshot','NO VERIFICABLE aqui',
  'r2/ no contiene .git: hashes de cuerpos y entry-index coinciden entre si (K02, 03_recalc_counts), pero no se puede probar que sea d25b3fea','SHA del arbol de origen (git rev-parse) junto a la entrega.','Chaty','declarado')
a('F1','Version/firma/publicacion','Version, firma de produccion, APK historica intacta, publicacion','NO INICIADO (fuera de alcance)',
  'AGENTS.md: mantener firma de produccion y application IDs; ninguna entrega toca version/firma','Bump de version, build release firmado con la clave de produccion, verificacion del APK, publicacion; actuaciones externas.','Propietario/Chaty','declarado')
a('F2','Version/firma/publicacion','Cierre formal','NO DECLARABLE',
  'phase-closeout.md: «No se declara agotamiento de tareas materiales aun viables ni cierre formal»','D1-D5, R1-R3, V1-V3, I1-I3 cerrados o aceptados con excepcion escrita.','Propietario','citado')
with open(os.path.join(out,'criterios_aceptacion_formal.csv'),'w',newline='',encoding='utf-8') as fh:
    w=csv.DictWriter(fh,fieldnames=list(Cr[0]));w.writeheader();w.writerows(Cr)
print(len(P),'propuestas;',len(Cr),'criterios; pend',pend,'crit_pend',crit_pend,'pr',pr)
