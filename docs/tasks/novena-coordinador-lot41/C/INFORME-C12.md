# INFORME C12 — LOT41 ítem 12 (solo lectura)

Rama revisada: `origin/ext/novena-restoration-r2` @ 96af28a4 (11-12-2026). Crítica G1 leída de `origin/CatholicGPT:docs/review/CRITICA-R2-G1.md`. No se modificó el repo. Copias de trabajo en el scratchpad (`/tmp/w`).

## A. Novena 127 (Frassati, familia brasileña)

### A1. Canonización y tratamiento (verificado)
- Pier Giorgio Frassati es SANTO. Fue canonizado junto a Carlo Acutis por León XIV el 7-9-2025 en la plaza de San Pedro. Vatican News informa que la fecha se fijó en el consistorio y que las fechas originales (27-4 Acutis; 3-8 Frassati) se cambiaron tras la muerte de Francisco (21-4).
  - https://www.vaticannews.va/en/pope/news/2025-06/carlo-acutis-and-pier-giorgio-frassati-to-be-canonized-together.html
  - https://www.vaticannews.va/en/pope/news/2025-09/pope-leo-saints-call-us-to-god-make-masterpieces-of-our-lives.html
  - https://www.vatican.va/content/leo-xiv/en/events/event.dir.html/content/vaticanevents/en/2025/9/7/canonizzazioni.html
  - Verifiqué por búsqueda en esos dominios; no abrí la página de vatican.va. Mi verificación es de la fecha y del hecho, no de la fórmula de canonización.
- 127.json: 0 apariciones de «Beato/Blessed/Bem-aventurado Pier Giorgio» en meditation/prayer (regex sobre los 9 días × 3 idiomas). Todas las invocaciones dicen San/Saint/São (D1–D9; p. ej. D1 ES «San Pier Giorgio, enséñame…», D9 PT «São Pier Giorgio, mostra-me…»).
- La fuente (https://www.piergiorgio.com.br/?p=167, consultada hoy) titula «Novena ao Beato Pier Giorgio Frassati», 12-10-2010, act. 8-1-2011, y usa «Beato» en D1/D2 y «Bem aventurado Pier Giorgio» en D8. La app actualiza a São, por decisión de Jose, y lo declara en la nota D1 ES/EN/PT. Coherente. El D8 fuente no dice «Beato», pero la nota habla solo de «beato→santo»; la variante «Bem aventurado» no se menciona (menor, BAJA).
- Títulos del índice (`index.json`, entrada `novena-a-san-pier-giorgio-frassati`): «Novena a San Pier Giorgio Frassati» / «St Pier Giorgio Frassati Novena» / «Novena a São Pier Giorgio Frassati». Correctos. Esos títulos ya eran así en la base `origin/CatholicGPT`.
- Procedencia `provenance/p3.json`: `history` y `approval` dicen «canonizado por León XIV el 07-09-2025» en ES/EN/PT, correcto. `approval` también afirma «Memoria el 4 de julio (Martirologio Romano)» y la beatificación del 20-05-1990. NO verifiqué la memoria 4-7 ni el Martirologio contra fuente primaria. Su fuente «Dicasterio para las Causas de los Santos…» y «Martirologio Romano, 4 de julio» no son URL: no es evidencia comprobable por un lector.

### A2. Hallazgos de coherencia (127)
1. MEDIA — `index.json`, `patron.pt` = «Novena a São Pier Giorgio Frassati» (copia del título), mientras `patron.es/en` describen el patronazgo. El campo patron PT está mal. En CatholicGPT ya era así (heredado).
2. BAJA — `imageUrl` = `https://catholicnovenaapp.com/assets/images/blessed-pier-giorgio-frassati-novena.png`. El archivo remoto se llama «blessed-…»; no pude comprobar si la imagen lleva texto «Blessed/Beato». Si lo lleva, contradice el tratamiento de santo. Pendiente de captura visual.
3. MEDIA — Las notas editoriales existen solo en D1, D2, D5, D8 y D9 (D3, D4, D6, D7 sin clave `editorialNote`). Es decisión declarada («no se añaden notas en días sin nota», 127-143-report.md) y D1 contiene el resumen de la edición. Aceptable, pero un lector que abra D3/D4/D6/D7 no ve la declaración de traducción propia ni de adiciones editoriales.
4. MEDIA — Referencias «(Mt 5,x)» insertadas dentro del texto «Jesús dijo (Mt 5,3): …» (G1 M8). El cuerpo sigue llevándolas; se resolvió declarándolas editoriales en la nota D1, no sacándolas del cuerpo. Es lo que pedía G1 como alternativa; queda como decisión del dueño (regla EDITORIAL-RULES §2: cuerpo íntegro).
5. MEDIA — Bienaventuranzas ES/EN traducidas del PT, no de una Biblia identificada (G1 M7). Persiste el calco de D1: ES «porque de ellos está hecho el reino de los cielos», EN «for the kingdom of heaven is made up of them», mientras D7 EN usa «they shall be called children of God». La nota D1 lo declara; el texto no cambió. Estado: declarado, no corregido.
6. BAJA — Comillas «» dentro del texto inglés (D1 EN «Blessed are…»). Tipografía no idiomática; no hay evidencia de decisión.
7. BAJA — Mezcla tu/vós/você en PT, heredada del testigo y declarada en nota D1 PT (G1 L1 resuelto como nota).
8. D9: PT usa «Oração:» en lugar de «Oremos:» como los otros días (el regex de «Oremos» no lo encuentra). Es fiel al testigo según la nota (no verificado por mí contra la fuente en D9).
- Estructura: 9 días, `scripture` Mt 5,3…5,11-12 alineado con las referencias del cuerpo; `meditation == prayer` en 9/9 días (intencional, declarado en el informe R2); `intentionGuidance` vacío.

### A3. Traducciones heredadas vs nuevas
- PT: texto del testigo brasileño con regularizaciones (erratas D1 «me Ele me», D2 «culminada→cumulada» y «necessário→necessária», D3, D5, D8 «perseveram→perseverar», D9) — declaradas en NOVENA-RESTORATION-R2-FRASSATI-BR.md y notas D2/D8/D9. G1: similitud 0,94–0,96 contra la fuente en los 9 días.
- ES y EN: traducciones NUEVAS propias del PT (FRASSATI-BR.md «Las versiones EN/ES son traducciones propias del testigo brasileño»; provenance p3 `origin`: «Traducción propia ES/EN… no edición de FrassatiUSA»). No son heredadas. Lo que había en CatholicGPT (cuerpo repetido nueve veces) fue sustituido. El hash de 127.json en R2 es 3a40ce56… (coincide con `novena-body-hashes.json` y con la matriz) y difiere del de CatholicGPT (71d0d00d…).
- Límite: G1 colacionó ES/EN solo en D1, D4, D7, D8 (no D2, D3, D5, D6, D9). Hoy NO existe revisión lingüística independiente de los 27 cuerpos ES/EN completos: FRASSATI-BR.md lo declara pendiente («revisión lingüística independiente completa y prueba Android de este candidato pendientes»). R2-REPORT (línea ~94) menciona «crítica independiente favorable de 127 y 132» sin ruta de archivo.

### A4. Familia brasileña / procedencia / derechos
- Se usa la familia Deeter/FrassatiUSA como parentesco, pero el cuerpo es el testigo brasileño. Atribución declarada: autor/traductor brasileño sin identificar; FrassatiUSA acredita derechos a Associazione PGF; nada se presume extensivo. Coherente entre FRASSATI-BR.md, provenance p3, notas D1 y matriz (estado `reserva_o_titular_identificado`, permiso `no_inspeccionado`).
- No se cotejó Deeter/FrassatiUSA en la crítica G1 (403). El informe 127-143-report.md afirma haber comprobado la página pública el 11-12; el PDF Deeter sigue sin cotejar.
- Matriz `NOVENA-PHASE2-SOURCE-MATRIX.csv`: filas 127 ES/EN/PT con `hallazgo_auditoria` obsoleto «D1 repetido en los nueve días; omite ocho particulares…» (describe la base, ya no el estado actual); `cotejo_previo` = parcial (ES, EN) y pendiente (PT); `verificado_integral` = no_certificado. La fila PT dice «pendiente» aunque G1 colacionó los 9 días PT: matriz desactualizada respecto de G1.
- G1 veredicto: 127 PT y EN/ES «APROBADO CON CAMBIOS». M7/M8/L1 se atendieron solo con notas (seis cadenas D1/D2 × 3 idiomas, hash de prayer/meditation inmutable). No hay segunda crítica sobre el estado post-notas.
- Evidencia visual: R2-REPORT línea ~104 dice que «permanece una tarjeta de arte vacía en Frassati, posible carrera de carga del arnés aún por demostrar»; no hay captura posterior que lo cierre en lo que leí.

## B. Condiciones de cierre, fases 3, 4 y 6
Fuente de las condiciones: tabla «Fases y entregables» de NOVENA-EXCELLENCE-PROJECT.md (columna «Cierre verificable») y tabla «Pendiente real de cierre» (lotes 29–34). Cifras globales actuales: 264 IDs, 792 combinaciones ID/idioma, 792 `no_certificado`, 792 `permiso_no_inspeccionado`, 765 `cotejo_previo=pendiente` (recalculado de la matriz); el documento dice «68 % provisional, ninguna fase cerrada, seis fases abiertas».

### Fase 3 — Calidad lingüística
Criterio de cierre definido: «Traducciones contrastadas, lenguas deliberadamente no disponibles documentadas o resueltas; no convertir variantes legítimas en errores».
Evidencia que existe:
- Cobertura trilingüe activa: 262 contenidos, 3071 jornadas, 9213 campos de oración no vacíos (PROJECT, «Hito lote 04»). Es presencia de texto, no fidelidad (el propio documento lo dice).
- Correcciones puntuales con pruebas dirigidas: clases `NovenaPhase3Lot06Test` … `Lot27Test`, `NovenaEditorialLanguageTest`, `NovenaEditorialCorrectionTest`; sesiones Gradle citadas (p. ej. 94408: 73/73; 72117; 82328: 36/36; 31047: 24/24).
- Crítica independiente parcial: «162 pares» (lote 22), 14 fichas de lote 23 (worker-10), «294 registros día/idioma, 63 cambios» (lote 25), G1/G2 sobre 096/122/127/132/210 (docs/review/CRITICA-R2-G1.md, CRITICA-R2-G2.md).
- 465–476 combinaciones «exactas frente a testigo moderno» (matriz: 476 `cotejo_exacto_testigo_moderno_pendiente_derechos`).
Evidencia que FALTA:
- Contraste interlingüístico: PROJECT línea 161: «no confundir igualdad frente a testigo moderno con fidelidad interlingüística». 476 exactas prueban igualdad con un testigo, no fidelidad de EN/PT frente a ES o al original.
- Cotejo literal de la mayoría: 765 de 792 combinaciones con `cotejo_previo=pendiente`.
- Sin revisión competente de traducciones propias: 127 ES/EN (A3), 143, 215 EN/PT, 222, etc.
- Sin lista de lenguas «deliberadamente no disponibles»: no encontré un documento que las enumere.
- Erratas listadas y sin corregir en NOVENA-PHASE2-REPORT («Próximas correcciones», 011 ES, 016 EN, 155 EN, 187 EN, 145 EN, 094 EN); no verifiqué cuáles se aplicaron después.
- 047/054/073/098/104/110/154: «14 defectos de expansión» (lote 41) son de función, pero afectan a la lectura por idioma.
- Muchas pruebas citadas son «dirigidas»: AGENTS.md prohíbe la suite completa; por tanto no hay regresión global. Ninguna entrega de lote indica revisión por hablante nativo de PT/EN.
Veredicto: NO cerrable; el documento mismo lo declara abierto.

### Fase 4 — Doctrina y pastoral
Criterio de cierre: «Notas externas, revisión competente de ambigüedades materiales, sustitución legítima o resolución documentada de las suspendidas». Pendiente real (PROJECT): «Decisiones competentes sobre pasajes materiales, 143 ya reactivada por Jose y 232 excluida estable con historia intacta; no sustituir la revisión doctrinal por notas genéricas».
Evidencia que existe:
- NOVENA-PHASE4-SUSPENSIONS.md: 143 (alternativa Raccolta, hash 969EBBB4…, no activada; luego reemplazada por la decisión de Jose del 11-12 en NOVENA-143-REACTIVACION.md, @e376450a: 15 oraciones recuperadas, contexto Nostra aetate 4 y CEC 597–598, 27 pares) y 232 (exclusión estable propuesta con la nota doctrinal CEE 2024).
- Notas externas por día en muchas fichas (lote 26 «pastoral-g1», 189 con CIC 2268/2288/2735–2737 y Amoris laetitia 241; 127 D2/D5/D8/D9; 005 D4/D9).
- Segunda lectura independiente de 232 «favorable»; crítica G1 «L7» sobre 143.
Evidencia que FALTA:
- «Revisión competente»: PHASE4-SUSPENSIONS dice textualmente que la ratificación competente y del coordinador está pendiente («Ratificación competente y del coordinador pendiente»). 005: «pendiente decisión pastoral». Notas de 189/122 «pendientes de crítica pastoral, no aprobación eclesial».
- Inventario de «ambigüedades materiales»: no hay lista cerrada de IDs con pasaje material ni su disposición; la matriz tiene `prioridad_provisional=pastoral_fase4` en solo 6 filas.
- Promesas/indulgencias: no hay tabla ID-por-ID de promesas atribuidas, ni verificación contra fuente.
- 232: «exclusión» no es sustitución legítima ni restauración; el cierre exige «resolución documentada» y la ratificación sigue pendiente. El propio doc admite que el cambio de 143 vino por decisión del dueño, que supera la propuesta anterior; la evidencia de revisión competente de esa reactivación no está.
- Permisos: «0 permisos individuales inspeccionados»; «Jose declara permisos existentes, sin evidencia documental disponible aquí» (PROJECT, mapa de derechos). Los derechos no son Fase 4, pero condicionan «atribuciones».
- 127: `approval` de provenance cita «Martirologio Romano» sin enlace (A1).
- Prueba automatizada de Fase 4: no encontré una clase `NovenaPhase4*Test`; el único soporte son pruebas de Lot26 y de procedencia.
Veredicto: NO cerrable. Falta revisión competente y decisión del coordinador sobre 232.

### Fase 6 — Cierre y publicación
Criterio de cierre: «264 decisiones documentadas, todos los defectos conocidos resueltos o excepciones explícitamente justificadas, APK firmada y publicada verificada, informe al coordinador».
Evidencia que existe:
- Compilación dirigida: `assembleDebug` BUILD SUCCESSFUL (sesión 31047, 9m42s, 24/24 pruebas dirigidas; lote 41), 264 hashes de cuerpo exactos (NovenaAssetIntegrityTest).
- Disposición inicial documentada en 768/792 combinaciones (24 excluidas), no equivale a decisión final.
- Lote 41 README: «Sin prueba física ni release».
Evidencia que FALTA:
- 264 decisiones: ninguna certificación integral (0/792 `verificado_integral`). El mismo PROJECT dice que las 768 disposiciones no son 768 cotejos terminados.
- Defectos conocidos abiertos: 14 defectos de expansión de ciclos (047 EN, 054 EN, 073, 098, 104 EN, 110, 154 ES/PT) + 5 reservados (060/238); 4 fallos G2 (193 casos/45 clases: dos propios, dos preexistentes AppNavigationTest) y M2/L1/L2/L3 abiertos; seis fallos horizontales compartidos G2 por confirmar; 30 omisiones sin fuente reutilizable y 35 omisiones + 14 enlaces en cola.
- APK firmada y publicada: no hay. Último APK en el árbol: `docs/quality/release-1.8.1/APK.json` (14-11-2026, commit 9ad3bcea; `device_installation_tested: false`), anterior a R2. No hay etiqueta ni asset de release para R2. Las notas dicen «No confundir commit R2 con release», «sin publicación oficial», «no se reserva versión».
- Crítica independiente del árbol final: no hay informe único; «Crítica e integración coordinadas del árbol final» figura como pendiente. 210 sin crítica independiente (R2-REPORT línea ~94: la reactivación del agente falló).
- Pruebas físicas/hardware: «sin prueba física» en lotes 36–41; AGENTS.md pide captura de teléfono vía adb si hay, y no hay evidencia.
- Firma/IDs: AGENTS.md exige conservar firmas e IDs de producción; no vi verificación de firma para una APK R2.
- Sin informe de cierre al coordinador ni expediente de cierre.
Veredicto: NO cerrable. Dependen de Fases 1–5.

## C. Nota metodológica y límites
- No ejecuté Gradle ni pruebas; todas las cifras de pruebas son citas de los informes, no verificadas por mí.
- Verifiqué por mí: contenido de 127.json, p3.json, index.json, matriz CSV (recuento), hash 3a40ce56… vs manifiesto, presencia de «Beato» en la fuente brasileña, fecha de canonización. No verifiqué: Martirologio Romano 4-7, contenido de las imágenes remotas, frassatiusa.org, PDF Deeter.
- No se certifica ninguna fase por inventario: los números de «cobertura», «hashes» y «pruebas dirigidas» prueban integridad y compilación, no fidelidad, doctrina o publicación.

## Resumen de acciones sugeridas (127)
1. Corregir `patron.pt` en index.json (campo repetido del título).
2. Revisar `imageUrl` (nombre «blessed-…») y la tarjeta de arte vacía.
3. Ampliar la nota a D3/D4/D6/D7 o aclarar en la UI que la nota D1 rige toda la novena.
4. Decidir (dueño) si las referencias «(Mt)» y el calco de D1 EN/ES quedan en el cuerpo o se sustituyen por traducción bíblica identificada.
5. Actualizar `hallazgo_auditoria` y `cotejo_previo` de las filas 127 de la matriz.
6. Encargar revisión lingüística independiente de los 27 cuerpos ES/EN completos.
7. Sustituir la fuente «Martirologio Romano» por un enlace comprobable o retirar la frase de memoria.
