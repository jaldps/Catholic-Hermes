# INFORME-EXPEDIENTE — Fases I–VI y expediente de aceptación (LOT43d, 12-XII-2026)

Ítem 3 del briefing HISTORICAL-COMPLETION (HIST.md). Análisis estático, solo lectura: sin Gradle, sin contactar titulares ni autoridades, sin tocar el repositorio ni `r2/`. Todo lo calculado sale de `scripts/` (`python3 -I`); `bash scripts/run_all.sh` regenera todo.

Convenciones: **RECALCULADO** = lo produjo un script de esta entrega sobre `r2/`; **CITADO** = se toma de un informe sin reejecutarlo; **NO VERIFICABLE** = no se pudo comprobar aquí. No se afirma «dominio público» en ningún punto; se dice «sin aviso de derechos visible en X» cuando consta en el informe citado, y la fecha de esa consulta es la del informe.

## 0. Entradas y límites

- `r2/` (snapshot R2; sin `.git`, por lo que **no se puede probar que sea d25b3fea**: los hashes de los 264 cuerpos coinciden con `entry-index.csv` del propio snapshot, nada más). En la cadena aparecen tres bases: 5eae56ef (P2), 86ce7ff5 (owner-decisions) y d25b3fea (HIST).
- Entregas previas: los directorios `docs/tasks/novena-coordinador-lot43/{P1,P2,CLOSURE}` **no existen en el checkout** (rama atrasada); se leen de solo lectura en el commit `fbb91ce7` (`git archive`, ver `run_all.sh`; copia en `work/prev/`). «HIST» = entregas de este lote en `lot43d/out/<id>/` (015, 025, 033, 055, 096, 122, 151, 189), **todavía en curso por otros agentes**: SHA tomados en el momento de esta ejecución.
- Lista de las 18+14: **sí se localizó** — `r2/docs/tasks/novena-source-evidence/r2-owner-decisions-2026-12-12/reserve-reconciliation.csv` (32 filas, columna `origin`) y su cola histórica `omissions-coordinator-2026-12-11/acciones-32.csv`. No hizo falta reconstruir por criterio propio; el criterio de tipo es el de R2: `original_omission`+`later_documented_omission` = omisión; `linked_abbreviated_form` = enlace.

## 1. Conciliación de las 18 omisiones y 14 enlaces

Entregable: `omisiones_enlaces_32.csv` (columnas pedidas `id,titulo_real,idioma,tipo,estado_actual_R2,requisito_residual_exacto,candidato_existente` + origen, requisito literal de R2, SHA del cuerpo, etc.), `candidatos_check.csv`, `cruce_CLOSURE_vs_R2.csv`, `cohortes_cola_original_vs_actual.csv`.

**Sin doble conteo (RECALCULADO, `01_conciliar_32.py`):** 32 claves únicas archivo/idioma = 18 omisiones (13 originales + 5 posteriores) + 14 enlaces, en 15 IDs. Ninguna clave está en ambas listas (077: ES = enlace, EN/PT = omisión; sin solape). Cada clave aparece una sola vez; el SHA del cuerpo de las 32 filas coincide con el cuerpo vigente.

**Riesgo real de doble conteo — dos cohortes de «32»:** la cola original de lot47 (`acciones-32.csv`, 32 claves) y la lista actual (32 claves) **solo comparten 13**; unión = **51 claves**. Las 19 que salieron de la lista son 030 EN, 071, 100, 114, 135, 200, 240 (ES/EN/PT): ya tienen restitución local integrada en R2 (estado `omision_restaurada_local_pendiente_revision`) y no cuentan entre las 18+14. Las 19 altas posteriores son los enlaces 025/033/077 ES/104/122/151 y las omisiones 077 EN-PT/096/132/210. Sumar ambas cohortes daría 51/64 y sería un error.

**Estado actual en R2 (RECALCULADO):** 24 retenidas, 3 ampliaciones parciales (122), 3 cláusulas restituidas (161), 2 sustituciones históricas (132 PT Cartaya, 210 PT Vilariño) → 27 filas siguen abiertas materialmente; 5 se cerraron materialmente pero siguen «pendiente revisión/crítica». Cruce con mi entrega CLOSURE (`reservas-32.csv`, fbb91ce7): BLOQUEO 11 → 10 retenidas + 1 sustituida (132); VARIANTE 9 → 6 retenidas + 3 cláusula (161); RESTITUIBLE_YA 12 → 8 retenidas + 3 parciales (122) + 1 sustituida (210). Las 24 retenidas = 10+6+8, cuadra.

| ID (idioma) | Título | Tipo | R2 hoy | Candidato (ver CSV para ruta+SHA) |
|---|---|---|---|---|
| 015 PT | Virgen del Carmen | omisión | retenida | HIST Noronha 1747 `f2c9cb92…` (sustitución de familia) |
| 025 ES/EN/PT | Reina de los Apóstoles | enlace | retenida | HIST Félix SJ 1861 `2bbfe2c3…` (sustitución; cambia identidad a Pentecostés, día 10 fuera) |
| 033 ES/EN/PT | Ntra. Sra. de la Paz | enlace | retenida | HIST Picpus 1899 `25808b5c…`; P1 Crusade `ebd8c072…` (solo D4) |
| 077 EN/PT; ES | San Gabriel | omisión; enlace | retenida | P1 `0aca44d7…`; R2doc Lasance `6fa8481e…` (variante). Asignada a Codex |
| 096 ES | San Juan Bosco | omisión | retenida | HIST Caballeros de la Virgen `a91dc2dc…`; P1 `785b310e…` |
| 104 ES | San Judas Tadeo | enlace | retenida | P1 lecturas Heraldos `36b3daef…` (no es cuerpo). Codex |
| 122 ES/EN/PT | San Pedro Calungsod | enlace | parcial (nueve peticiones) | HIST SMC `f3128afe…`; P1 `440ddb64…` |
| 132 PT | San Sebastián | omisión | sustituida (Cartaya) | instalado; R2doc `c18e0f5e…` (PT idéntico al vigente) |
| 151 ES/EN/PT | Santa Cristina | enlace | retenida | HIST Miles Christi/Piedad Popular `0a168c0b…` |
| 161 ES/EN/PT | Santa Genoveva | omisión | cláusula restituida | R2doc petición francesa `6e0b0872…` (variante no incorporada) |
| 176 ES/EN/PT | Santa Liduvina | omisión | retenida | R2doc variante 2015 `c0258b9b…`. Codex |
| 178 ES/EN/PT | Santa Margarita de Castello | omisión | retenida | **ninguno**. Codex |
| 189 EN, PT | Santa Rita | omisión | retenida | HIST `c973ae9f…` (EN D4/D8/D9; PT D5/D8) |
| 195 EN | Santa Teresita | omisión | retenida | **ninguno para EN**. Codex |
| 210 PT | Sagrado Corazón | omisión | sustituida (Vilariño) | instalado; solo notas P1 |

**Lectura material:** si se aceptaran los candidatos HIST, 16 de las 27 filas abiertas tendrían un candidato completo (015, 025, 033, 096, 122, 151, 189); eso las resolvería materialmente pero **no** acreditaría derechos ni revisión (ver §4). Filas sin ningún candidato: 178 ×3 y 195 EN. Filas asignadas a Codex: 077 ×3, 104, 176 ×3, 178 ×3, 195 (11): no se duplican.

**Comprobaciones estáticas de candidatos (`candidatos_check.csv`, RECALCULADO):** los 16 cuerpos tienen JSON válido, 9 días, 54/54 campos meditation/prayer no vacíos. Los candidatos P1 son sobre base cde400f6, no sobre R2 vigente (requieren rebase). El formato de los cuerpos de R2 es heterogéneo (compacto, 2 espacios, otros): la regla «2 espacios, LF» del brief original no es el formato real de R2; cada candidato HIST declara el suyo. No se re-comprobó contra facsímiles: eso es CITADO de cada INFORME.

## 2. Propuestas 074 / 213 / 270 / 272 / 274

Entregable: `propuestas_074_213_270_272_274.csv`, `candidatos_vs_R2_docs.csv` (comparación exacta de campos, RECALCULADO).

| ID | Candidato listo no incorporado | Veredicto |
|---|---|---|
| **074** | `docs/tasks/novena-restoration-r2-candidates/074-es-lasance-alternative.json` sha256 `b647e357…4446` (Lasance 1914 p. 1032; ES/PT propias, EN ya vigente) | **Listo y legítimo** como variante (sin reserva expresa visible; la antigüedad no prueba dominio público). No restaura las nueve propias de la familia extensa. Decisión de variante: Chaty. Cotejo visual del escaneo no repetido aquí. |
| **213** | `…/213-es-lings-alternative.json` `3c2bb7a7…9ec4` (Lings pp. 199–201) | **No duplicar: Codex.** Solo se registra. |
| **270** | Ninguno pendiente: la edición compuesta `270-suyapa-2026-with-2025-preparatory.json` (`a2e511f0…`) **ya es R2** (54/54 campos iguales, RECALCULADO). | Sin candidato. Quedan correcciones de cita MPF (D5 truncada, D7 comilla sin cerrar, rótulo «SS. León XIV») de la crítica hermana `out/critica/CAMBIOS-PROPUESTOS.csv`: decisión editorial. **Discrepancia de derechos:** P2 (85d3ddd1) no vio aviso en el PDF 2026; la matriz R2 registra «reserva CEH 2026». No reverificado aquí. |
| **272** | `…/272-divino-nino-biblical-annotated.json` `f57ed5f6…` — derivado de la misma fuente EWTN | **Bloqueo de derechos**: activo y candidato dependen de «© 2026 EWTN Inc. Todos los derechos reservados» (procedencia R2). Sin alternativa histórica identificada. No sustituir por analogía. |
| **274** | `…/274-paredes-1869-page-transition.json` `060dc6d4…8280` (9 días ES/EN/PT; Paredes S.I., Aguascalientes 1869) y variante con marcador de laguna `e221ac28…`; versión previa git `85d3ddd1:docs/tasks/novena-alternativas-grupoA/274-candidate.json` `25c36ee6…390e` | **Listo y legítimo como sustitución**: el activo cita «Todos direitos reservados à Biblioteca Católica, @2026» (reserva expresa) y el candidato no tiene aviso visible. Condiciones: la antigüedad no prueba dominio público, condiciones de Google Books no revisadas. **Discrepancia sin resolver:** P2 reconfirmó visualmente un blanco real entre pp. 16–17; lote 35 de R2 retiró el marcador de laguna por razón sintáctica. Nadie cotejó un segundo ejemplar; decidir marcador tras recotejo de pp. 16–17. |

## 3. Transiciones y cobertura histórica (RECALCULADO; `recalculo_cifras.csv`, `timeline_cifras.csv`)

Todas las cifras declaradas **coinciden** al recalcular desde `index.json`, la matriz de 792 filas, los cuerpos y los inventarios:

| Medida | Recalculado | Declarado |
|---|---|---|
| Entradas / cuerpos / ids únicos | 264 / 264 / 264 | 264 |
| Jornadas (index = cuerpos) | 3224 (0 discrepancias de `dayNumbers`) | 3224 |
| Filas / pares únicos de la matriz | 792 / 792 (9672 jornadas-idioma) | 792 |
| Alcance R2 / excluidos | 256 entradas / 8 (012, 262, 263, 267, 268, 269, 271, 276) | 256 / 8 |
| Pares en alcance / excluidos | 768 / 24 | 768 / 24 |
| Hash de cuerpo = `entry-index.sha256_matriz` = matriz `sha256_candidato` | 0 discrepancias en 264 / 792 | — |
| Inventario ritual (lot68) | 611 pares: 609 verificados + 2 reservados (238 EN/PT) | 609/611 |
| Jornadas acreditadas / reservadas | 6621 / 550 (=275×2) | 6621 / 550 |
| Ordinarios / especiales | 591/591 (5319 jornadas) ; 18/20 (1302 acreditadas) | 591/591; 18/20 |
| Fuera de contadores | 157 pares (2285 jornadas); unión con el inventario = exactamente los 768 pares, intersección vacía | 157 |
| Deltas de cuerpo posteriores | 13 archivos (046, 055, 096, 104, 122, 132, 161, 210, 212, 215, 222, 238, 265); el hash «after» del último CSV = hash actual en los 13 | 13 |
| Pruebas conservadas | 42 XML, 28 clases, 116 ejecuciones, 11 fallos históricos, 76 métodos en la última ejecución de cada clase, 0 fallos finales; 9 PNG | igual |

Nota de transición: 586/588 (lot64) y 608/610 (lot67) → 609/611 (lot68) y 587→590→591 ordinarios, 12→18 especiales son cortes con denominadores distintos; la cifra final es internamente coherente, pero **la clasificación ritual no se puede recalcular desde los cuerpos** (depende de reglas Kotlin ausentes del snapshot): solo se recalcula la aritmética del inventario.

**Discrepancias y límites (`critica_expediente.csv`):**
1. **«256 activos no excluidos» es una etiqueta imprecisa:** son 256 entradas en alcance = 255 activas + 1 suspendida (232); sus 3 pares están entre los 157 fuera de contadores. Las cifras son correctas; la etiqueta no (K01).
2. **Crédito histórico sobre cuerpos cambiados:** 8 pares verificados en el inventario de lot68 tienen cuerpo cambiado después (`changed_prayers>0`): 122 ES/EN/PT, 132 PT, 210 PT, 212 EN, 222 EN/PT (`cambios_posteriores_vs_credito.csv`). 132 PT y 210 PT ya son otro texto (Cartaya, Vilariño) bajo `legacy_guard`. R2 declara conservar el crédito «como corte histórico comparable»; no está reejecutado. Sensibilidad aritmética (no medida): sin esos 8 pares sería 601/611 y 6549 jornadas.
3. **Matriz con columnas heredadas:** `permiso_documental_previo`=no_inspeccionado 792/792 y `verificado_integral`=no_certificado 792/792; `rights-792.csv`: `certified_permission`=no 792/792 y 770 filas `no_individual_permission_inspected`. No hay columna actualizada para 055/096/122/132/161/210/215/238/265.
4. **Estados abiertos:** 701 de 768 pares en alcance conservan «pendiente» en el estado de su idioma (80 «pendiente crítica»); los «favorable» son críticas documentales/propias, no aceptación.
5. **Tres bases distintas** en la cadena documental y snapshot sin `.git` (§0).
6. **«Dominio público» sin evidencia** en documentos R2 (`dominio_publico_lineas.csv`, 73 líneas, 37 afirmativas por heurística; revisión manual): sin evidencia propia, `NOVENA-RESTORATION-R2-SOURCES-B.md:24` (Cartaya «de dominio público por antigüedad»), `NOVENA-RESTORATION-PEREGRINO.md:7` y las filas 743/745 de la matriz (Pilar 1855, ID 262 protegido: no tocar). Con marca institucional documentada (Wellcome Public Domain Mark, ficha BVMC) la afirmación es atribuida.
7. La «cohorte de 32» ≠ la actual (§1).

## 4. Crítica del expediente central y criterios de aceptación formal pendientes

Crítica reproducible: `critica_expediente.csv` (K01–K12; `05_critica_expediente.py`). Resultado: la aritmética, la cadena de hashes, las disposiciones (2/3/3/24), los 42 XML/116/11/76 y las 9 capturas **se confirman**; lo discutible es de **alcance y etiquetado**, no de cifra (K01, K03, K04, y §3.2). El expediente es un inventario de revisión, no una decisión final de 264 entradas (lo dice el propio `r2-closeout-index` README).

Criterios formales pendientes (`criterios_aceptacion_formal.csv`, 16 filas con evidencia disponible y faltante):

| Criterio | Estado | Evidencia que falta |
|---|---|---|
| **Derechos específicos** D1–D5 | ABIERTO (0/792 permisos individuales) | Documento/licencia por fuente e idioma y alcance (app offline, traducción, audio, distribución); para reservas expresas en activos (272 EWTN, 274 Biblioteca Católica, 270 CEH sin reverificar, 127 base Frassati/Deeter; 122 candidato SMC con riesgo de titularidad) permiso o sustitución; 24 filas retenidas; condiciones de uso de escaneos (BIDICAM CC BY 4.0 exige atribución); corregir «dominio público» no evidenciado |
| **Revisión competente** R1–R3 | NO INICIADO (0 aprobaciones eclesiales) | 20 `pastoral_review` + 143/232; dictamen competente (005, 122, 143, 189 D9, 232, 270, 151, 025); revisión nativa independiente de las traducciones propias; contextos previos |
| **Validación física** V1–V3 | NO INICIADO; pruebas no reejecutadas aquí | adb en el teléfono del propietario, TalkBack, 320 dp/130 %, audio audible (238, 255, 215, 122); corrida Gradle central de Chaty |
| **Integración** I1–I3 | ABIERTO | decisión de familia por candidato; rebase P1; `index.json` (títulos 096/025), provenance, matriz, fixtures/hash, contadores; SHA del árbol de origen |
| **Versión/firma/publicación** F1–F2 | NO INICIADO | bump, build release con la clave de producción, verificación y publicación del APK; cierre formal no declarable |

## 5. Qué NO se hizo

Sin Gradle; sin recotejar facsímiles ni webs (todo lo bibliográfico es CITADO de P1/P2/CLOSURE/HIST); no se evaluó 213 (Codex); no se tocó 012/262/263/267/268/269/271/276, 143 ni 232; no se contactó a nadie; HIST puede cambiar tras esta ejecución (volver a correr `run_all.sh`).

## 6. Archivos

CSV: `omisiones_enlaces_32.csv`, `candidatos_check.csv`, `cruce_CLOSURE_vs_R2.csv`, `cohortes_cola_original_vs_actual.csv`, `propuestas_074_213_270_272_274.csv`, `candidatos_vs_R2_docs.csv`, `recalculo_cifras.csv`, `cambios_posteriores_vs_credito.csv`, `timeline_cifras.csv`, `critica_expediente.csv`, `dominio_publico_lineas.csv`, `criterios_aceptacion_formal.csv`. Scripts: `scripts/01…06*.py`, `scripts/run_all.sh`, registro `run_all.log`. Hashes: `SHA256SUMS.txt`.
