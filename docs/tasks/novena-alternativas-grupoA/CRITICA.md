# Crítica independiente — novenas candidatas, grupo A (012, 269, 270, 271, 272, 274)

Fecha: 11-12-2026. Crítico de solo lectura. Nada del repositorio ni de los archivos de candidatos fue modificado. Descargas en `scratchpad/critica-grupoA-src/` (por ID), scripts de cotejo en `scratchpad/critica-grupoA-tools/`.

Método: descargué todas las fuentes de nuevo (mdrevelation.org ×10 páginas, coromotoboston.org ×10, PDF de ACN Perú, feed del blog 272, PDF Suyapa, y el escaneo de Google Books con Playwright/Chromium). Cotejé las 9 jornadas completas, palabra por palabra y por script (normalizando solo tildes/mayúsculas/puntuación), para 269, 270, 271 y 272 en ES; 012 en EN (fuente en inglés). Las traducciones EN/PT las revisé por estructura (párrafos y longitud, 9 días × 3 lenguas) y por lectura de muestras. Para 274 leí el facsímil en pantalla (ver su sección).

## Veredictos

| ID | Veredicto | Resumen |
|---|---|---|
| 012 | **APROBADO CON CAMBIOS** | EN fiel a MDR; solo ajustes menores (L). Una cuestión M sobre ES/PT del magisterio. |
| 269 | **APROBADO** | ES idéntico a la fuente salvo las 3 erratas declaradas. Solo L. |
| 270 | **APROBADO CON CAMBIOS** | ES fiel; oraciones iniciales y marianas en los 9 días. Pendientes: oración preparatoria truncada y presentación del arzobispo. |
| 271 | **APROBADO** (rechazo la recomendación del README de omitir «deicidas») | ES fiel; «judíos deicidas» está verbatim en ES/EN/PT. |
| 272 | **APROBADO CON CAMBIOS** | ES completo y fiel salvo erratas; quedan 3 erratas evidentes sin corregir (L). |
| 274 | **CAMBIOS (no integrar)** | El candidato NO es el texto del escaneo de 1869: añade Gozos/versículo/colecta que no están, omite prólogo, advertencia y «Oración breve», y reescribe la letra de las oraciones. Hay que rehacerlo desde el facsímil. |

---

## 012 — Virgen de la Revelación (mdrevelation.org)

Cotejo EN vs páginas MDR (9 días + suplicación de la página índice): coincide palabra por palabra salvo lo listado.

Diferencias candidato ↔ fuente (todas):
- Correcciones declaradas, correctas: d2 «when the feel»→«they feel», «a raging storms»→«raging storms»; d5 «Harietis»→«Haurietis»; d8 «surmountable»→«insurmountable»; d4 se quita el «11» suelto.
- Añadidos que la fuente NO trae: señal de la cruz («In the Name of the Father… Amen.») al inicio y al final de cada día; etiquetas «Meditation:»/«Teaching of the Church:» con dos puntos; `theme`="Day N". No figuran en la lista de correcciones.
- d9: se suprime un «The» en «The Teaching of the Church» (encabezado pegado al texto); no declarado.
- Se omite el párrafo de uso de la página índice («To make the novena, the meditation for the day is read followed by the prayer of supplication…»).

Hallazgos:
1. **M — ES/PT del «Teaching of the Church» no son traducción del EN de la fuente.** Usan las versiones oficiales de la Santa Sede, que no coinciden con el EN de MDR. Ej. d3: el ES trae una frase que el EN no tiene («Precisamente con el énfasis dado al nombre de Jesús… que caracteriza la recitación consciente y fructuosa del Rosario, al repetir el nombre de Jesús…»), el PT no la trae. d4 ES 214 palabras vs EN 186. Además se pierden las comillas de cita en ES/PT (en EN sí están). Corrección: declarar en la ficha que ES/PT del magisterio son las versiones oficiales (RVM, DCE, LG), no traducción del EN de MDR; o traducir el EN literal. No es mutilación; sí divergencia entre idiomas.
2. **L — comilla inicial de d3 EN.** El informe dice que se «añade la comilla inicial perdida (d3)», pero en el JSON sigue sin ella: `The Hail Marys that you say… Jesus.”` Corrección: anteponer `“`.
3. **L — señal de la cruz añadida** (ver arriba). Está bien como convención de la app, pero declararla como añadido de la app, no como texto de MDR.
4. **L — `meditation` = `prayer` duplicado** (9 días). Convención declarada; verificar que la app no muestre el texto dos veces.
5. **L (nota aparte, no editar)** — CEC 696 (d2) y «cinco constituciones» (d9) se conservan verbatim: correcto según la regla. Mantener la nota pastoral separada.
Comunes: la súplica está en los 9 días (cumple). Sin aviso de derechos en la fuente.

---

## 269 — Coromoto (coromotoboston.org)

Cotejo ES de los 9 días vs las 9 páginas: idéntico palabra por palabra. Únicas diferencias: «Elle»→«Ella» (d9), «Santísimo»→«Santísima» (d8), «Dá»→«Da» (d8), y espacios «eterna.Amén»→«eterna. Amén» (d3, d4). Todo declarado o trivial. Quedan sin tocar erratas menores de la fuente («margen derecho», «ardian», «tu me mandes»), correcto por la regla.

Oraciones comunes: señal de la cruz, acto de contrición y oración para todos los días están en los 9 días (cumple).

Hallazgos:
1. **M — rúbrica del día 1 distinta de d2–9, en la propia fuente.** D1: «rezando luego tres Avemarías alternando con la siguiente jaculatoria». D2–9: «un Padre Nuestro, tres Avemarías… y un Gloria». El candidato reproduce la asimetría (fiel). Según la regla de oraciones comunes («lo que se menciona una vez se reza todos los días»), el Padrenuestro y Gloria deberían figurar también el día 1. Decisión del propietario: o se deja verbatim con nota, o se unifica añadiendo el Padrenuestro y el Gloria al d1 declarándolo como añadido de la app.
2. **L — se omiten** el subtítulo «Virgen de Coromoto, Patrona de Venezuela» de cada página y la nota del índice «Esta Novena se reza entre el día 2 al 10 de Septiembre». Ninguno es oración; sí información útil. Corrección: llevar la fecha a la ficha/cita de fuente.
3. **L — `theme` «Día N»** pierde el título de cada consideración (p. ej. «Los Indios Cospes»), que sí va dentro de `prayer`. Opcional: usarlo como `theme` («Día 1 · Los Indios Cospes»).
EN/PT: fieles (muestras d2, d4, d5, d9; EN/PT d1 sin Padrenuestro, como el ES). Sin aviso de derechos en la fuente (comprobado en las 10 páginas).

---

## 270 — Suyapa (PDF Suyapa Medios 2026)

Cotejo ES de los 9 días vs texto del PDF (pdftotext + imagen de las págs. 3, 16, 17): sin ninguna palabra faltante ni sobrante salvo las 17 correcciones declaradas y los marcadores de página («Día N», «Realizar las oraciones iniciales de la página 3»), que sí corresponde omitir. Todas las erratas corregidas son reales (confirmé «Espítu», «Contcción», «Preparatoa», «Peciones», «ene a mí», «serAl»).

Comunes: Oraciones Iniciales (señal de la cruz, Contrición, Preparatoria) en los 9 días **y** Oraciones Marianas al final de cada día en los 9 (confirmado por el cotejo; el informe REPORT-270 sigue obsoleto en este punto, como dice el README).
Orden de páginas: confirmo la inferencia del informe. El PDF alterna (pág. par = portada del día, impar = reflexión), salvo días 7: la p. 16 trae la Reflexión sobre Lc 2,41-49 y la p. 17 el banner del Día 7 con esa lectura. Asignar p. 16 al D7 es la única lectura coherente.

Hallazgos:
1. **M — Oración Preparatoria truncada en la fuente** (verificado en imagen: «…que dormía bajo las estrellas, Guíanos por el camino de la reconciliación y condúcenos a Jesús.»). El candidato la reproduce con la coma y mayúscula intermedias, y EN/PT calcan («…slept beneath the stars, guide us…»). Es correcto no completar. Pero se repite 9 veces y se verá como error. Corrección: dejarla tal cual y añadir nota aparte («texto impreso incompleto en la fuente; pendiente de fe de erratas de la Arquidiócesis»). No inventar el texto faltante.
2. **L — la «Presentación» del Arzobispo (p. 2) y la portada («279 aniversario… ¡Donde María está, renace la paz!») no están.** No son oración diaria; pero el lema es el hilo de la novena. Sugerencia: citarlos en la ficha de fuente, no en los días.
3. **L — `theme`** lleva la intención («Por los hondureños…») sin «Día N». La app ya tiene `dayNumber`; verificar que el encabezado muestre el número.
4. **L — rúbrica «Padre Nuestro, Ave María, Gloria.»** solo se menciona (sin texto): queda como línea final de cada día. Cumple la regla (aparece los 9 días); si la app tiene esas oraciones en otro sitio, enlazar.
5. **L — erratas visibles dejadas** (declaradas en el informe, D.1–6): «Enmanuel» vs «Emmanuel» (d2), comillas sin cerrar (d2, d7), lecturas parciales respecto del título (d5–d9), «; Y la mujer…» (d8). Correcto por la regla; ninguna es error de extracción.
6. **L — EN/PT:** estructura idéntica en las 3 lenguas (32–34 párrafos por día), muestras d7 fieles; declarar las citas bíblicas como traducción propia (ya lo hace el informe). «Yavé» → «Yahweh»/«Javé» se mantiene: bien.
Derechos: el PDF no tiene aviso (grepeé «derecho/copyright/©/reserv»: sin resultados; solo marca «SUYAPAMEDIOS» en el pie). Utilizable citando fuente.

---

## 271 — Señor de los Milagros (ACN Perú, pp. 5–26)

Cotejo ES de los 9 días vs PDF: igual palabra por palabra. Diferencias: correcciones declaradas («sus bondadosas», «alcánzanos», «entra en espíritu», «amor, y»); se omite el título «Novena al Señor de los Milagros» y las rúbricas de paginación («Comenzar con el Acto de contrición…», «Hacer la Oración a la Santísima Virgen María», la última sustituida por el texto de la oración, correcto). «Pedir la gracia…» y la súplica «Aplaca, Señor, tu ira…» con los «cinco Padrenuestros…» se repiten los 9 días: cumple la regla.

Hallazgos:
1. **H (contra el README, no contra el JSON) — «los judíos deicidas» debe quedar verbatim, y está.** El README del grupo dice: «Hay que omitirlo declarándolo, o ponerle nota». Eso contradice la regla del propietario (nada se omite ni suaviza). Comprobado: D9 ES «Ante este Soberano Jesús comparecerán los judíos deicidas que le blasfemaron y crucificaron…», EN «the Jews who killed God, who blasphemed and crucified him» y PT «os judeus deicidas…» (literal, sin suavizar). El juicio final severo (D9) y Sodoma/Jerusalén (D2) también están completos. Corrección: **corregir el README** (quitar «omitirlo»); la advertencia *Nostra aetate* 4 / CIC 597-598 va solo en nota pastoral separada.
2. **M — fuente puede derivar de EWTN** (ya reconocido en el informe, sin cotejar). Cotejarlo antes de publicar para no sustituir una reserva por otra.
3. **L — «entra en espíritu»** es corrección razonable (PDF: «entre el espíritu»); listada.
4. **L — dos erratas de la fuente se corrigieron** («sus bondadosas»; «amor ,y») y están listadas; el PDF mantiene además «alcanzános»: corregido y listado. Sin objeciones.
EN/PT: 14 párrafos por día en las 3 lenguas, ratios 0.97–1.00; muestra D6, D9 fiel. «Aplaca/Appease/Aplaca» correcto.
Derechos: sin aviso en el PDF.

---

## 272 — Divino Niño (blog novenadeldivinoniniojesus.blogspot.com)

Cotejo ES de los 9 días vs entrada única del feed JSON (66 037 caracteres HTML) con script, normalizando tildes: en los 9 días sin una palabra de menos ni de más. Las únicas diferencias de letra son: «estaba los»→«estaban los», «pera»→«pero» (×2), «en ensayo»→«el ensayo», «del mi vida»→«de mi vida» (Gozos), «o Niño»→«oh Niño», «promesa hecho»→«hecha», «a los hombre»→«hombres», «o tengo»→«no tengo», «casia»→«caía». Todas listadas. Los títulos «Día N · …» y los títulos de lectura salen del encabezado de la fuente.

Comunes: Credo, oración para todos los días, oración a la Virgen, «Rezar Padre Nuestro, Ave María y Gloria», y Gozos+Oración final (que la fuente solo imprime en D1 y remite en D2–9 como «GOZOS y Oración Final») están en los 9 días. Cumple.

Hallazgos:
1. **L — tres erratas evidentes quedaron sin corregir** (la regla permite corregirlas, y el informe ya corrige ~80 del mismo tipo):
   - d6 «se me fugo» → «se me fugó».
   - d6 «Que a nuestros Señor o se le regalan las sobras» → «Que a nuestro Señor no se le regalan…» (el EN del candidato ya traduce «does not give leftovers»; el ES no coincide).
   - d1 «la esclava de Señor» → «la esclava del Señor» (el informe la lista como «rareza» sin corregir; es errata evidente y el texto de Lc 1,38 es conocido).
   También «mareada humana» (d5): dejarla y anotarla (puede ser «marejada»).
2. **L — comprobar los acentos añadidos** (≈80): los verifiqué en conjunto por script (sin palabras tocadas), pero una revisión nativa de EN/PT y ES sigue recomendable en nombres propios y cifras (los $1.000/$5.000 y años se conservan).
3. **L — EN/PT:** estructura 38–45 párrafos por día idéntica en 3 lenguas; D6 (señora tacaña) traducido fielmente, sin suavizar («God does not accept that we give him garbage»). Bien.
Derechos: sin aviso (feed y portada; Blogger no lo da). Citar blog y fecha 7-VII-2013.

---

## 274 — Santa Eduvige, P. Antonio de Paredes SJ (Google Books LXWQW2PNjKEC, Aguascalientes 1869)

**Acceso al escaneo:** funciona con Chromium real (Playwright), sin trucos; una sola carga, vista de libro completa. Capturé el visor página por página (34 capturas) en `critica-grupoA-src/274/s00…s33.png`. Leí portada, prólogo (pp. 3–8), advertencia (pp. 8–10), día 1 completo (pp. 10–18), día 2 (pp. 18–20), día 3 y arranque del día 4 (pp. 20–22), inicio del día 5 (pp. 23–24), día 9 y final (pp. 29–32). Los días 5 (resto), 6, 7 y 8 solo los inspeccioné por sus encabezados, no palabra por palabra.

**Estructura real del facsímil (1869):** portada «NOVENA DE LA GLORIOSA SANTA EDUVIGE, PRINCESA DE POLONIA: Patrona de los adeudados insolventes desvalidos y pobres. Por el P. Antonio de Paredes, de la Compañía de Jesús. Aguascalientes, 1869. Reimp. por Higinio Aleriano». Prólogo biográfico (pp. 3–8) → advertencia de uso (pp. 8–10) → «PRIMER DIA» (Acto de contrición «Señor mío Jesucristo…» → «ORACION» «Clementísimo Dios…» → «ORACION que se ha de variar cada día» = «Gloriosa Princesa…» → «Tres Padre nuestros, y tres Ave Marías con gloria Patri» → «Bienaventurada Santa Eduvige…» con la rúbrica en cursiva «Aquí se hace la petición, y después se prosigue») → «SEGUNDO DIA»… «NOVENO DIA» (cada uno: solo la oración variable, que cierra «…á mayor gloria de Dios. Amen») → «ORACION BREBE» → «LAUS DEO.» (p. 32). No hay licencias eclesiásticas visibles en las páginas leídas.

Hallazgos:
1. **H — Añadidos que NO están en el escaneo.** El candidato lleva, en los 9 días: «Gozos en honor de Santa Eduviges» (9 estrofas), «℣./℟. Ruega por nosotros…», la colecta «Oh Dios, que enseñaste a la bienaventurada Eduviges…», señal de la cruz inicial con ✠ y final. Ninguno aparece en las pp. 1–32 del facsímil (el libro acaba en «Oración breve / Laus Deo»). Provienen del blog (1906 PR). Con la regla de integridad, no se puede atribuir a P. Paredes lo que él no escribió. Corrección: retirarlos del candidato, o presentarlos explícitamente como «adiciones de ediciones posteriores (no del texto de 1869)» fuera de `prayer`. El README ya dice «sin verificar»; hay que declarar que el cotejo **falló**.
2. **H — Omisiones del texto real.** Faltan: el Prólogo (pp. 3–8), la Advertencia (pp. 8–10, que fija la novena nueve días antes del 17 de octubre, o ante un apuro, con comunión al principio y al fin, misa diaria y obra de piedad), la «ORACION BREBE» final (p. 32: «¡O bendita Virgen, que todo lo podéis con Dios… Amén») y el «Laus Deo». El informe ya decía que «se omiten el prólogo biográfico y las fechas»: el prólogo SÍ está en la fuente y debe reproducirse (con las notas históricas aparte). Las fechas del blog («7 de octubre…») no figuran: la fuente dice «diez y siete de Octubre» solo como fiesta de la Santa.
3. **H — La letra de las oraciones difiere de la del facsímil** (el candidato sigue la recensión de PR 1906 modernizada). Ejemplos verificados contra la imagen:
   - Contrición: escaneo «Redentor mio recurro arrepentido al tribunal de tu Misericordia… en la que, deseo preservar hasta la muerte. Pequé Señor, ten misericordia de mí» (sin «Amén»). Candidato: «tu gran misericordia… perseverar… Amén».
   - Clementísimo: escaneo «que acuden á vuestra misericordia… libertes de las que… os quiero para que proveyéndoles…»; candidato «que acudan… libraréis… os requiero, para que…», más «presentando» añadido en «que continuará presentando la Santa».
   - Gloriosa (d1): «…que te ofrecia el Palacio de las delicias…»: candidato «el palacio, de las delicias».
   - Bienaventurada: escaneo «Encomiéndote así mismo… finalmente el remedio»; candidato «también… y finalmente»; escaneo parte la oración con la rúbrica «Aquí se hace la petición, y después se prosigue»; candidato la reduce a «(Aquí se hace la petición)».
   - d2: escaneo «…a la Madre de la pureza María Santísima, con consentimiento de tu esposo te obligaste…»; candidato inserta un punto: «María Santísima. Con consentimiento».
   - d4: escaneo «realzando tu misericordia con lo mas duro de la caridad… señalándote trece pobres que te representasen… y su santa familia»; candidato «lo más puro… que representen».
   - d5: escaneo «que habiendo quitado la muerte la dulce compañía de tu esposo, repitió golpe mas doloroso…»; candidato «que habiéndote quitado la muerte…».
   - d9: «esperando el consuelo»; candidato «esperando al consuelo» (errata introducida).
   El candidato es, por tanto, otra recensión retocada, no la edición de 1869 que cita.
4. **M — rótulos inventados:** «Acto de Contrición», «Oración inicial», «Oración del día», «Oración para todos los días» no existen en el facsímil (solo «PRIMER DIA», «ORACION», «ORACION que se ha de variar cada día»). Aceptable como etiquetas de la app si se declaran; no como texto del autor.
5. **M — repetición diaria:** el impreso da Contrición, Clementísimo y Bienaventurada una sola vez (día 1) y los días 2–9 solo traen la oración variable; no hay rúbrica «todos los días» en las páginas leídas (el informe cita una que no localicé). Por la regla de oraciones comunes sí deben ir los 9 días, pero entonces hay que declararlo como decisión del propietario, no como lo que dice la edición.
6. **M — EN/PT** reflejan el texto no verificado; hay que rehacerlos tras corregir el ES.
7. **L — fuente de derechos:** dominio público; citar «Novena de la gloriosa Santa Eduvige… Aguascalientes, 1869, Google Books». Las notas pastorales del informe (Duque de Polonia, «seis hijos», «treinta años») aplican al **prólogo** y a las oraciones d2/d6, no a lo transcrito.
Corrección exacta: reconstruir el ES desde el facsímil (pp. 10–32), conservar la ortografía antigua o modernizarla solo en tildes/ortografía y declararlo; incluir prólogo y advertencia como textos introductorios (no del día); quitar Gozos/colecta/versículo; añadir «Oración breve» y «Laus Deo»; repetir Contrición, Clementísimo, «Tres Padrenuestros…» y Bienaventurada en los 9 días según la regla; volver a traducir EN/PT.

---

## Observaciones transversales

- **Oraciones comunes:** cumplen los 9 días 012, 269, 270, 271, 272 (y el candidato 274 las repite, pero su texto no es el del escaneo).
- **Esquema JSON:** los 6 archivos tienen 9 `dayNumber` y las mismas 6 claves (`dayNumber, theme, scripture, meditation, prayer, intentionGuidance`).
- **README (grupo):** corregir la fila 271 («omitirlo declarándolo» contradice la regla) y la fila 274 («sin verificar» → «cotejado: no coincide con el escaneo»).
- **Nada se suaviza:** confirmo en 271 (D9), 272 (D6 y D9 con tono transaccional) y 269 («indios», «regiones salvajes») que el texto está íntegro; las advertencias pastorales deben ir solo en notas separadas.
