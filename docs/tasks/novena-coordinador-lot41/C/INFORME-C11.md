# INFORME C11 — Revisión independiente de los lotes 38–40 (Chaty), rama `origin/ext/novena-restoration-r2`

Solo lectura. Se leyó con `git show origin/ext/novena-restoration-r2:<ruta>` y se extrajeron los activos a un directorio temporal del scratchpad. No se tocó el repo ni se hizo checkout. Cabeza de la rama revisada: `96af28a4`.

Método independiente: se portó a Python la regla de huella de `reviewedClosingCycleStart` (partir por `\n\s*\n`, `trim`, descartar vacíos, unir con `\n\n`, SHA-256 UTF-8). Con ella se recalcularon contra los JSON reales las dos tablas Kotlin y la huella de 030. Las rutas de código citadas son de la rama.

## 0. Resumen

Lo que se verificó como correcto:

- Las tablas son coherentes con los activos. Los 277 pares ID/idioma (96 IDs; 170 en `NovenaReviewedClosingCycles.kt`, 107 en `NovenaReviewedContextCycles.kt`) y sus 2493 jornadas/idioma cumplen las tres condiciones: etiquetas exactas en `start..start+2`, cada etiqueta aparece una sola vez, y la huella del cuerpo normalizado coincide. Los nueve días de cada par son idénticos entre sí. No hay claves duplicadas.
- La huella de 030 (`NovenaPrayerCounters.kt:591-604`) coincide en ES/EN/PT. Las etiquetas están en 18–20 y el contador en 20.
- Ningún ID de las tablas figura también en `NovenaPrayerCounters.kt` ni en `NovenaNarration.kt`. Hoy no hay reglas que se tapen entre sí.
- No hay caracteres invisibles, CR ni texto no NFC en los 277 cuerpos.
- `reviewed-contexts.csv` (lote 40) coincide exacto con el Kotlin: 107 de 107, sin deriva de activos.

Lo que no funciona o es frágil, por gravedad:

| # | Gravedad | Resumen |
|---|---|---|
| H1 | Alta | La cobertura de tablas se declara por ID, no por par ID/idioma/día. Quedan pares con ciclo exacto sin contador ni audio desarrollado. |
| H2 | Alta | El criterio «tres etiquetas exactas» deja fuera variantes de etiqueta, y esas lagunas no están en ningún inventario. |
| H3 | Media | La huella cubre todo el cuerpo del día: una errata corregida apaga contador y audio sin aviso al usuario. Las tablas se editan a mano y ya divergen de su CSV. |
| H4 | Media | La tabla no distingue ciclo obligatorio de opcional ni tiene modo. Eso condiciona 238. |
| H5 | Media | Las pruebas son una sola mega-prueba y los casos negativos y de progreso solo se ejercen en el día 1. |
| H6 | Baja | Fricción de audio y notas en 030, ES/PT. |
| H7 | Baja | Otros detalles: reproducibilidad, ZWJ, tres convenciones de huella. |
| — | — | 060 y 238: atribución y firma separables con fidelidad (sección 3), y diseño de ciclo opcional (sección 4). |

---

## 1. Hallazgos por gravedad

### H1 (Alta) — Hay pares con las tres recitaciones exactas que no se habilitan, y la exclusión por ID las oculta

Mecanismo:

- Ambos generadores excluyen un par si el ID aparece como texto `"id"` en `NovenaPrayerCounters.kt`. Para lote 40, ver `GenerateReviewedContexts.ps1:22` (`$code.Contains('"'+$r.id+'"')`); para lote 38, `GenerateReviewedClosings.ps1:21`.
- La exclusión es por ID, no por idioma. Si una regla antigua cubre un solo idioma, los demás idiomas del mismo ID no entran en la tabla y tampoco los cubre la regla antigua. El README del lote 40 lo admite («66 pares de IDs mencionados… no demuestran que todas las recitaciones hayan sido realmente habilitadas»).
- El lote 41 (`exact-cycle-coverage.csv`, README) ya inventarió 14 defectos: 047 EN, 054 EN, 073 ×3, 098 ×3, 104 EN, 110 ×3 y 154 ES/PT.

Confirmación por estructura, con el reader tal como está. En todos estos casos el contador del ciclo no existe y el audio lee solo las etiquetas.

| Caso | Jornadas | Ubicación | Por qué no funciona |
|---|---|---|---|
| `novena-a-santa-elena` ES y PT (`154.json`) | D1–9 | párr. 11–13: «Padre nuestro.» / «Dios te salve, María.» / «Gloria al Padre.» (PT: «Pai-Nosso.» / «Ave-Maria.» / «Glória ao Pai.») | `NovenaPrayerCounters.kt:154` solo acepta `language == EN`. El ID figura en el código, así que el generador lo excluyó. |
| `novena-a-san-alberto-magno` EN (`047.json`) | D1–9 | párr. 10–12 | La regla de `NovenaPrayerCounters.kt:141` exige `language != EN`. |
| `novena-a-san-antonio-maria-claret` EN (`054.json`) | D1–9 | párr. 9–11 | La regla de `NovenaPrayerCounters.kt:147` exige `language != EN`. |
| `novena-a-san-judas-tadeo` EN (`104.json`) | D1–9 | párr. 14–16 | La regla de `NovenaPrayerCounters.kt:664` es solo ES. |

Los otros 9 defectos del lote 41 (073, 098 y 110 en los tres idiomas) tienen una regla de invocación «3 veces» en el código (`NovenaPrayerCounters.kt:432-441`). Su ciclo de etiquetas PN/AM/Gloria no tiene contador ni desarrollo en audio (los pares son los del inventario del lote 41; no se simuló la expansión).

Qué decir: el lote 40 cerró «280 de 285» sobre la cola original. La cola solo contiene combinaciones que el escáner de entonces clasificó, y ese escáner ya excluía por ID. Que el lote 41 haya inventariado después los 14 defectos es evidencia de ello. «Atendidos» no equivale a «funcionan»: estos 5 pares ID/idioma (047 EN, 054 EN, 104 EN y 154 ES/PT) están sin resolver en la rama.

### H2 (Alta) — Variantes de etiqueta fuera de todo inventario

`reviewedClosingCycleStart` (`NovenaReviewedClosingCycles.kt:197-203`) compara con tres cadenas fijas por idioma (`"Glory Be"`, `"Padre nuestro."`, etc.). `NovenaExactCycleCoverageTest.kt:~38` usa la misma igualdad exacta para su inventario, así que cualquier variante de mayúsculas o puntuación es invisible para él.

Un barrido propio con normalización (minúsculas, sin acentos ni puntuación) halló ciclos en estos pares, todos fuera de tablas y de código:

| Par | Ubicación | Nota |
|---|---|---|
| `novena-a-san-isidro-labrador` ES (`084.json`) | párr. 14–16: «Padre Nuestro» / «Dios te salve, María» / «Gloria al Padre» | Cuerpo idéntico los 9 días, sin nota editorial. EN y PT del mismo ID sí están en la tabla (`NovenaReviewedClosingCycles.kt:59-60`, start 14). |
| `novena-a-san-joaquin-y-santa-ana` EN (`085.json`) | párr. 13–15: «Our Father» / «Hail Mary» / «Glory be» | ES/PT en tabla de contextos, start 13. |
| `novena-a-san-pedro-y-san-pablo` EN (`125.json`) | párr. 6–8, con «Glory be» | PT en tabla, start 6. |
| `novena-a-santa-lucia` PT (`177.json`) | párr. 8–10: «Pai-Nosso» / «Ave-Maria» / «Glória ao Pai» | Sin punto final; ES/EN en tabla, start 8. |
| `novena-de-los-santos-reyes-magos` EN (`233.json`) | párr. 22–24, con «Glory be» | ES/PT en tabla, start 22. Tiene nota editorial. |
| `novena-a-santa-ana` PT (`139.json`) | párr. 7–9: «Pai-Nosso» / «Ave-Maria» / «Glória ao Pai» | Los 9 cuerpos PT no son idénticos entre días. El modelo de tabla (un hash por idioma) no puede expresarlo. ES/EN de este ID no tienen etiquetas. |

Cinco de esos pares (084 ES, 085 EN, 125 EN, 177 PT, 233 EN) son cinco de los 11 pares que `NovenaReviewedClosingCyclesTest.kt:93` fija como `excludedLanguages` (`assertEquals(11, …)`). El lote 38 dice «siete pares… no habilitados», sin motivo por par. Los otros 6 de los 11 son: san-gabriel-de-la-dolorosa ES, san-luis-rey-de-francia ES, san-pedro-y-san-pablo ES, san-valentin ES, apostol-santiago-el-mayor ES y gracia-a-san-francisco-javier ES. San-gabriel-de-la-dolorosa, san-pedro-y-san-pablo y san-valentin (ES) escriben las fórmulas completas (el audio ya las recita); luis-rey ES tiene «Padre nuestro.» y «Gloria al Padre.» en los párr. 70 y 72, no consecutivos (requiere revisión propia); santiago-el-mayor ES y javier ES no mostraron etiquetas en el barrido.

Causa raíz: la entrada de tabla no lleva sus etiquetas. Una variante exige un `when` nuevo y una nueva fingerprint por idioma. Recomendación: añadir `labels` a `ReviewedClosingCycle` o aceptar comparación normalizada, sin cambiar la huella.

### H3 (Media) — La huella cubre todo el cuerpo: errata corregida = pérdida silenciosa de contador y audio; tablas editadas a mano

Mecanismo:

- `reviewedClosingCycleStart` devuelve `null` si cualquier carácter del cuerpo del día difiere (`NovenaReviewedClosingCycles.kt:204-207`). Es una decisión explícita del lote 38 («incluso una errata corregida, exige revisión de huella»). Falla cerrado, que es lo correcto.
- La consecuencia no es visible. El usuario pierde el contador y el audio queda con etiquetas, sin aviso. Solo avisa la prueba `NovenaReviewedClosingCyclesTest`, que exige 277 pares y 2493 jornadas (líneas 90-93).
- No hay herramienta para recalcular. El generador del lote 38 emite todo el `.kt` y su versión de archivo no coincide con la actual: `private data class` (línea 58 del `.ps1`) frente a `internal`, y sin `reviewedContextCycles`. Tampoco puede ejecutarse hoy: fija el SHA de la cola del lote 37 y de los activos (línea 25), y `200.json` ya cambió.
- Ejemplo real ya ocurrido: el lote 41 editó a mano los tres pares de 200 (start 9→12, huellas nuevas). El `reviewed-closings.csv` del lote 38 sigue con los valores antiguos para `novena-a-santo-tomas-becket` es/en/pt (3 de 170 filas divergen del Kotlin; `asset_sha256` de `200.json` también). Lo remedia el CSV complementario `lot41-…/reviewed-cycle-updates.csv`. Hay dos fuentes de verdad para esos pares.
- Mantenimiento: la huella no incluye `meditation`, `scripture` ni las notas. Hoy `meditation == prayer` en los 277 pares (comprobado). Si un día difieren, el reader muestra la meditación (`PrayersAndNovenasScreen.kt:2633`) y el audio solo usa `prayerText`. Eso es correcto, pero conviene dejarlo documentado.

Propuesta: una herramienta `Verify-/Update-ReviewedCycles` idempotente que recalcule el campo hash desde los activos y deje diff; una sola tabla (CSV o JSON en `assets`) cargada por Kotlin en lugar de dos `mapOf` generados; y que el test falle con mensaje por par (ID, idioma, día), no por conteo global.

### H4 (Media) — La tabla no tiene «modo»: obligatorio frente a opcional

`reviewedCycle`/`reviewedClosingCycleStart` devuelven un único tipo de regla. En cuanto un par está en la tabla, el contador aparece y el audio recita (`NovenaNarration.kt:194-201`). No existe forma de decir «ciclo opcional». Eso es lo que impide hoy incluir 238 EN/PT sin imponerlo. El generador de lote 40 lo excluía por la cuenta de días (275, estado `partial_or_non_nine_days`), no por un criterio de diseño: el código de contador no asume 9 días. Ver sección 4.

### H5 (Media) — Cobertura de pruebas

- `NovenaReviewedClosingCyclesTest.allReviewedDaysReciteExactlyOneCycle…` es un único método para 2493 jornadas/idioma (README del lote 38: «no equivale a 1530 métodos JUnit»). El primer fallo corta el recorrido y oculta los demás.
- Identidad de contador, `restoreNovenaCounts` y las 7 mutaciones negativas se ejercen solo en `dayNumber == 1` (líneas 66-84). Los días 2–9 y 238 (275 días) no se prueban para progreso.
- La prueba deduce `start` del propio texto (línea 53) y no lo compara con una lista independiente. Se salva porque el conteo `blocks.size == 1` sigue pasando por la tabla, pero un `start` correcto con tabla con ID mal escrito solo se detecta por el recuento 96/277.
- `NovenaCommonRestorationTest` (Diego y Martín) fija a mano `start = 10/11` (línea 50) y compara `sha(d.prayer)` sobre el texto crudo (línea 32), no sobre párrafos normalizados. Es una tercera convención de huella; ver H7.
- `attributionAndOptionalContextsRemainUnexpanded` (líneas 96-107) solo afirma que 060 y 238 siguen sin expandir. No protege los datos: no detectaría que alguien añada 060 a la tabla con una huella nueva.

### H6 (Baja) — Fricción de audio y notas en 030

`030.json` marca `editorialNoteBeforePrayer: true` en los 9 días y los 3 idiomas, sin `editorialNoteBeforePrayerLanguages`. Con eso `requiresEditorialContext` es verdadero y pulsar «Escuchar» abre el diálogo de contexto cada día (`PrayersAndNovenasScreen.kt`, `listenAction`, tras la línea 2650). Los días 2–9 solo llevan el aviso médico («la confianza no garantiza una curación…»). En ES y PT, la nota del D1 describe una restitución EN («Se recupera el pasaje omitido en inglés…») que no afecta al texto que el usuario está leyendo. No es defecto de lote 38–40 pero sí del flujo que activó el lote 39.

### H7 (Baja) — Otros

- Tres convenciones de huella conviven: párrafos normalizados con `\n\n` (tablas y 030); `sha(d.prayer)` crudo (`NovenaCommonRestorationTest`); y los hashes de `novena-body-hashes.json`. Un cambio de espaciado entre párrafos cambia unas y no otras.
- `238` EN tiene un carácter U+200D (ZWJ) al comienzo del párrafo 2 («‍O Virgin Mother…»). Estando 238 fuera de tablas no rompe nada hoy, pero sí rompería una huella o una comparación futura, y un TTS puede leerlo mal. Solo se halló ese caso entre los activos revisados.
- Líneas del `.ps1` del lote 40: la regla de «lenguaje ritual adicional» (línea 41) usa `padre\s*nuestro`, que no discrimina «Dios, Padre nuestro» (prosa). Es más estricta que lote 38, que no tiene ese filtro. Ya se comprobó que los 8 pares del lote 38 con coincidencias son prosa (Leche EN «our Father in heaven», Belarmino ES/EN, McGivney ES/EN, Neumann ES/PT, Estrella del Mar EN «One same glory be.»), sin recitación adicional.

---

## 2. Reglas de huella y expansión, audio/contador, progreso y cobertura

Reglas de huella y expansión:

- La comprobación es necesaria y suficiente para las 2493 jornadas: etiquetas exactas, una sola aparición de cada etiqueta y huella del cuerpo completo. Los paréntesis de «3 veces»/invocaciones se rechazan en el generador del lote 40.
- El guardián de `NovenaNarration.kt:27-34` rechaza el desarrollo si el párrafo siguiente a la etiqueta empieza como fórmula completa. En los 277 pares no hay fórmula completa pegada al ciclo: el escaneo de frases de las tres fórmulas encontró solo prosa («full of grace», «Our Father» en oraciones, «glória» en prosa).
- Riesgo residual de mantenimiento: la narración solo mira el párrafo posterior (`block.paragraph + 1`), no el anterior. Una fórmula completa escrita justo antes de las etiquetas duplicaría la recitación. Hoy no ocurre en los 277 pares, y el generador del lote 40 lo rechaza.

Audio/contador:

- Para las tablas, contador y narración coinciden: `NovenaPrayerCounters.kt:707-710` crea un bloque en `start+2` y `NovenaNarration.kt:194-201` sustituye `i-2..i`. Bloque y desarrollo comparten la misma fuente (`blocks`).
- El desarrollo se hace sobre el texto de oración; las notas editoriales nunca entran al audio (`prayerText` solo). En los 277 pares con nota (151 jornadas/idioma con nota) no se mezcla.
- En el reader, `countBlocks`, `narrationText` y `counterIdentity` se calculan sobre `prayerText` (`PrayersAndNovenasScreen.kt:2645, 2654, 2663`), de modo que no hay divergencia entre contador y audio.

Conservación de progreso:

- Los lotes 38–40 no tocan datos de progreso (`daysPrayed`), recordatorios ni respaldo; el cambio es aditivo en contador y narración. Esto se infiere del diff de `app/src/main` de los lotes: las tablas, `NovenaNarration.kt`, `NovenaPrayerCounters.kt` y los activos de ciclos.
- La identidad del contador es `SHA-256(id, idioma, día, texto, blocks.toString())` (`NovenaPrayerCounters.kt:34-36`). Cambia si cambia cualquier palabra del día o la estructura del bloque (por ejemplo, el cambio de start de 200). Los conteos del día se reinician sin aviso; el avance de la jornada no.
- El estado del contador es `rememberSaveable(counterIdentity)` (`PrayersAndNovenasScreen.kt:2666`). Sobrevive a cambio de configuración y muerte de proceso, pero no se guarda en base de datos. No se verificó si sobrevive a cambiar de día y volver (depende del `SaveableStateHolder` de la navegación).

Cobertura por idioma (tablas lotes 38+40): ES 89 pares, EN 93, PT 95 (suma 277). IDs con los tres idiomas: 86; con dos: 9; con uno: 1. A ello se suma 030 en los tres idiomas (27 jornadas) por regla propia. Las lagunas están en H1 y H2.

---

## 3. 060 y 238: ¿se puede separar la atribución con fidelidad?

### 060 `novena-a-san-brandan` (`060.json`, ES/EN/PT, 9 días)

Los 9 cuerpos de cada idioma son idénticos (17 párrafos). La atribución es **un párrafo propio, el índice 10**, en los tres idiomas. No está mezclada con el texto de la oración. Texto exacto:

- ES: «Tomado de St Anthony’s Treasury, 1916»
- EN: «from St Anthony’s Treasury, 1916»
- PT: «Do St Anthony’s Treasury, 1916»

El párrafo 9 es «Amén.» (cierre de la oración); las etiquetas del ciclo están en 11–13; 14 es la invocación final. `meditation == prayer` los 9 días; no hay `editorialNote`. La procedencia de 060 (`provenance/p1.json`) lista `sources` (Martirologio Romano, Navigatio, Diócesis de Kerry y Clonfert) sin St Anthony’s Treasury. Hoy la **única** constancia de la fuente del texto es ese párrafo.

Estado actual (verificable con los datos): el audio lee «…Amén. Tomado de St Anthony’s Treasury, 1916. Padre nuestro. Dios te salve, María. Gloria al Padre…». Es decir, la atribución se narra como si fuera oración y el ciclo solo se nombra.

Opciones, de menor a mayor riesgo:

1. **Separación solo de audio y presentación, sin tocar el texto** (recomendada). Regla con huella igual que las tablas: «el párrafo 10, con esta cadena exacta, es atribución». El reader lo muestra como leyenda de fuente (estilo secundario) y el audio lo omite. Contador y ciclo en start 11 (misma tabla). Ni `prayer` ni `meditation` cambian, así que no hay que tocar `novena-body-hashes.json` ni la matriz, ni los hashes 060 de esas pruebas. El texto original queda íntegro y se pasa por la misma validación de huella.
2. **Mover la atribución a metadatos** (`editorialNote` + `editorialSourceUrl`, o `provenance.sources`) y retirar el párrafo del cuerpo. Es lo más limpio, pero obliga a: recalcular huellas (start pasa de 11 a 10), actualizar fixture y matriz, y **cotejar con el facsímil de 1916** (no se hizo aquí). Añade además una decisión editorial: el PT «Do St Anthony’s Treasury» es un calco defectuoso («Do» en lugar de «Do/Da fonte…»), y EN usa «from» en minúscula. Reescribirlo en metadatos requiere traducir bien sin inventar. Si se hace, conviene añadir la fuente a `sources`, porque hoy no consta allí.

El mismo patrón existe en `novena-a-nuestra-senora-de-chiquinquira` (párr. 13 en ES/EN/PT: «De la Oración y Homilía del Beato Juan Pablo II, Chiquinquirá julio de 1986.»). Conviene que la regla sea genérica para ese tipo de párrafo.

### 238 `novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe` (`238.json`, 275 jornadas, ES/EN/PT)

Los 275 cuerpos son idénticos por idioma (14 párrafos EN/PT, 32 ES). La **firma impresa** es también un párrafo propio, índice 5: «Raymond Leo Cardinal Burke» (EN), «Cardeal Raymond Leo Burke» (PT), «Cardenal Raymond Leo Burke» (ES). Separable con la misma regla que en 060.

Juicio de fidelidad: la firma sí forma parte de lo impreso. Se puede mantener visible como firma tras la oración y excluirla solo del audio; no hay que borrarla. La procedencia (`p4.json`) ya recoge que las oraciones fueron compuestas por el cardenal Burke, así que no hay riesgo de perder la atribución.

Inmediatamente después, el párrafo 6 es la rúbrica: «(These closing prayers are optional but traditional for novenas.)». En PT y ES equivalentes. Luego, en EN/PT, tres etiquetas en 7–9 (idéntica estructura a las tablas, start 7); en ES las tres oraciones están escritas completas, una frase por párrafo (párr. 7–27), sin contador.

Estado actual: en EN/PT el audio lee la firma, la rúbrica y las etiquetas sueltas, sin recitar. En ES el audio **sí** recita las oraciones completas, porque están escritas en el texto. Eso contradice la rúbrica «opcionales» y es una asimetría entre idiomas que hoy nadie ha decidido.

---

## 4. Cómo ofrecer el ciclo opcional sin imponerlo (238)

Fundamento: el contador ya es una ayuda voluntaria e independiente de que el día se marque como rezado (`PrayersAndNovenasScreen.kt`, comentario previo a `counterIdentity`). Lo que impondría algo es el audio, no el contador. Propuesta, no implementada:

1. **Una regla con modo.** Añadir a la entrada de tabla un campo `mode` (`REQUIRED`/`OPTIONAL`) y la posición de la rúbrica. 238 EN/PT entra con `OPTIONAL`, start 7, y misma huella de cuerpo que las demás. El código ya no depende de que haya 9 días (la huella se calcula sobre el texto de cada día), por lo que no hay que tocar la identidad del contador.
2. **Contador visible pero marcado «opcional».** Mismo control, sin que condicione el estado «rezado». Etiqueta localizada («Oraciones finales (opcional)»). No añade cantidad: sigue siendo un solo PN/AM/Gloria.
3. **Audio desarrollado solo si el usuario lo activa.** Un conmutador junto al botón de escuchar («Incluir las oraciones finales opcionales») que se guarda como preferencia de usuario, no como estado del día. Apagado, el audio se lee exactamente como está hoy (rúbrica incluida, etiquetas sin desarrollar). Encendido, `novenaNarrationText` desarrolla el ciclo como en el resto de tablas. Esto no cambia texto visible ni progreso.
4. **Paridad ES.** En ES las oraciones están escritas, así que hay que decidirlo expresamente: o bien aceptar que el audio ES las incluye siempre, o bien que apagado omita los párrafos 7–27 del audio (nunca de la pantalla). Debe decidirlo el propietario: es una decisión de producto, no técnica.
5. **Firma de 238 y atribución de 060** con la regla del apartado 3, opción 1.
6. **Pruebas que faltan:** interruptor apagado (audio idéntico al texto), encendido (un solo PN/AM/Gloria), ES con ambos estados, y que el día 275 y el 138 tengan identidad de contador y restauración (hoy solo se prueba el día 1).

Alternativa mínima: no crear conmutador y dejar el audio EN/PT sin desarrollar y el ES como está, pero entonces hay que documentar la asimetría ES frente a EN/PT.

---

## 5. Qué no pude verificar

- No se ejecutó Gradle ni ninguna prueba (instrucción del repo: sin suites largas, y esta revisión es de solo lectura). Los resultados «24/24», «22/22» y «assembleDebug» de los READMEs no están corroborados por mí.
- No se verificó la salida real de `novenaNarrationText` ni del reader. El análisis de audio y contador se deriva de leer el código y de reproducir en Python solo la regla de huella; no se portó la expansión.
- No se ejecutaron los scripts `.ps1` (no hay PowerShell en este entorno); se leyeron.
- No se comprobó en dispositivo ni en captura el aspecto del contador, el diálogo de contexto previo ni el comportamiento de `rememberSaveable` al cambiar de jornada.
- No se consultaron fuentes externas: ni The Daily Companion (1862), ni The Ursuline Manual (1851), ni el folleto de Saint Michael Center, ni St Anthony’s Treasury (1916). Las conclusiones sobre 060 y 238 se limitan a la estructura de sus JSON. La conveniencia de mover la atribución a metadatos exige cotejo editorial.
- Permisos y certificación de los 792 pares: no se inspeccionaron (los README tampoco).
- No se revisó el diff completo de `app/src/main` fuera de lo relacionado con los ciclos (BackupMerge, Reminders, etc.), ni `NovenaCompleteEdition.kt`, que los lotes 38–40 no modifican.
- La lista de lagunas de H2 sale de un barrido normalizado propio sobre los 264 activos; no se comprobó si hay otras rúbricas (por ejemplo, cantidades distintas) fuera de las tres etiquetas consecutivas.
