# Niño de Atocha — traducción EN/PT y correcciones de contenido

## 1. Entrega por partes (rama `ext/novena-translations`, desde `origin/CatholicGPT`)

| Parte | Commit | Contenido | Push |
|---|---|---|---|
| 1 | `6ede4099` | `215.json` días 1–3 EN/PT + `index.json` (título, patrón y descripción) | `fork/ext/novena-translations` |
| 2 | `84d5e263` | `215.json` días 4–6 EN/PT | `fork/ext/novena-translations` |
| 3 | `7f56e0b0` | `215.json` días 7–9 EN/PT (traducción completa de los 9 días) | `fork/ext/novena-translations` |

El `215.json` final completo es el commit `7f56e0b0` (SHA-256 `713a2854cfc4111e3b2c18ed1e9f2f57cdade3e77c173ab7dcc41b1d67b7f9e7`, 550.220 bytes). El `index.json` final aporta los 7 campos cambiados de la entrada `novena-al-santo-nino-de-atocha` (`title.en/pt`, `patron.en/pt`, `description.es/en/pt`); el resto de las 262 entradas no cambia.

**Nota de traducción para `provenance/p4.json`** (el coordinador la añade):

> EN y PT: traducción propia y fiel del texto español de la edición cotejada.

## 2. Lo que se tradujo y cómo

- `215.json` es el cuerpo de la novena: 9 días, 91 párrafos por día. Los 9 días comparten el mismo texto común (ver punto 5), por eso EN y PT son idénticos entre días: la traducción es fiel al ES y no se ha inventado contenido.
- `meditation`, `prayer` e `intentionGuidance`: `intentionGuidance` está vacío en los 9 días en ES, así que no había nada que traducir.
- `theme.es` = «Día N», `theme.en` = «Day N», `theme.pt` = «Dia N» (corregido; antes decía «Day N» en PT).
- Oraciones comunes: el texto de la señal de la cruz y las demás oraciones se mantuvieron fieles; en EN/PT se respetó la formulación oficial de la app donde aplica (el ES original usa «y del Hijo, y del Espíritu» y no se tocó el ES).
- Las 18 apariciones de cada frase corregida (9 días × `meditation`/`prayer`) se verificaron: `Implore Him` 18, `Suiplica-Lhe` 18, `Thou sawest` 18, `cristãos` 18; las antiguas 0.

## 3. Erratas reales del ES (anotadas, no corregidas en ES)

El ES es el texto de origen y se dejó intacto. Todos los días 1–9 comparten el mismo texto común, así que la ubicación es «días 1–9 (texto común)».

- «conñado» por «confiado» — «…llego conñado en que Tú eres el insondable piélago de bondade…» (Acto de contrición).
- «por tod los méritos» por «por todos los méritos».
- «Celebtre» por «Celebremos» (sección ALABANZAS).
- «Avemarias» sin tilde por «Avemarías».
- «necesdades» por «necessidades» (si aparece en el cuerpo; el punto 17 dice «necesidades»).
- «mas» por «más» y «dia» por «día» si aparecen en el cuerpo.
- Falsos positivos descartados: «Adórente los Ángeles» (correcto), «Extremaunción» (no es errata del cuerpo), «miestra» (forma poética/archiческая, correcta). «limpiar»→«limpiar» no es cambio. Las erratas del índice viejo («sera», «fé») no se trasladan: la descripción de `index.json` se reescribió.

## 4. Correcciones de la revisión (nuevo texto EN/PT)

| Revisión | Nuevo texto (verificado) |
|---|---|
| grillos → grilletes | EN «shackles» 2, PT «grilhões» 2; «dogs»/«cães» 0 |
| PRAYER TO HER → HIS | EN «PRAYER TO HIS» 1; «PRAYER TO HER» 0 |
| Alcanza de tu Hijo → Obtain from | EN «Obtain from» 2 |
| Suplícale → Implore Him | EN «Implore Him» 18; PT «Suiplica-Lhe» 18; «I beg Her»/«Rogo-a» 0 |
| Sagrario → Tabernacle | EN «Tabernacle» 1 |
| apolillada → moth-eaten | EN «moth-eaten» 1 |
| A Jesús, Pastor divino → ... | EN «Divine Shepherd» 1; «A divine Jesus» 0 |
| ALABANZAS → PRAISES | EN «PRAISES» 2; «ALABANZAS» 0 |
| Jaculatoria sin traducir | EN «Ejaculatory» 1; «Jaculatoria» 0 |
| Trono delicadísimo… | EN «Throne» 1 |
| con lo que sabes necesito → since | EN «since» 1 |
| como que Tú eres el Autor de miestra vida → since…our life | EN «our life» 1 |
| Enodado Menino → amado Menino | PT «amado Menino»; «Enodado Menino» 0 |
| Obtendoremos → Obteremos | PT «Obteremos o socorro» 1; «Obtendoremos» 0 |
| Touhapoderoso / consolas / auxília | PT 0 |
| tuviste / falabas / Jardín / cediendo / juicio / cristianos | PT «tiveste» 2, «Jardim» 1, «cedendo» 2, «juízo» 1, «cristãos» 18; «tuviste»/«Jardín»/«juicio»/«cristianos»/«falabas» 0 |
| Santísima → Santíssima | PT «Santíssima» 7; «Santísima» 0 |
| Sugere-lhe → Suplica-lhe | PT «Suplica» 2; «Sugere-lhe» 0 |
| rendição → resignação | PT «resignação» 1; «rendição» 0 |
| AS NOVENAS AVE-MARIAS → NOVE | PT «NOVE AVE» 1; «AS NOVENAS AVE» 0 |
| Com pena, Senhora → Compadece-te | PT «Compadece-te» 2; «Com pena» 0 |
| lançado → pregado | PT «lançado» 0; el sentido se mantiene (la antigua palabra desaparece) |
| Às ignorantes… / para te louvando / aquela leite | PT 0 |
| Thou hadst seeing → Thou sawest | EN «Thou sawest» 18; «Thou hadst seeing» 0 |

Las dos frases de contexto que cambiaron de persona/género son las que la revisión señalaba: «Suplícale» (par. 9) pasa a «Implore Him» / «Suiplica-Lhe», y «Rogo-a»/«I beg Her» desaparecen. En el par. 17 el ES dice «tuviste viéndole clavado»; el EN pasa a «Thou sawest Him nailed» y el PT mantiene «vendo-o clavado».

## 5. Aviso importante: los 9 días son idénticos en ES

El `215.json` original contiene el mismo texto común de 9.808 caracteres en los 9 días (`meditation.es` y `prayer.es` idénticos, 91 párrafos), y `intentionGuidance`/`scripture` están vacíos en todos. La traducción es fiel a ese ES, por eso EN/PT también son idénticos entre días (9.933 / 9.547 caracteres). Si el coordinador espera 9 meditaciones o intenciones distintas, hay que corregir el ES con una fuente; no se ha inventado contenido. La descripción del índice dice «Nueve días», pero el cuerpo aporta el mismo texto repetido.

## 6. Pruebas y commit

- `./gradlew :app:testDebugUnitTest --tests 'com.example.NovenaAssetIntegrityTest' --tests 'com.example.NovenaProvenanceTest' --tests 'com.example.NovenaIndexJourneyTest' --tests 'com.example.NovenaCatalogLoadingTest'` → 7 tests, 6 pasan y **1 falla por el hash del cuerpo**, que es del coordinador:
  - `NovenaAssetIntegrityTest > everyPrayerBodyStillMatchesThePreservedCorpus FAILED`: `215.json` expected `6a71689a6e7889ab6211052dd80b1d794922e43473f588eb35de6c9024f8b2eb` but was `713a2854cfc4111e3b2c18ed1e9f2f57cdade3e77c173ab7dcc41b1d67b7f9e7`.
  - El coordinador actualiza `app/src/test/resources/novena-body-hashes.json` a `713a2854...`.
- `./gradlew :app:assembleDebug` → BUILD SUCCESSFUL (18 s).
- `NovenaProvenanceTest`, `NovenaIndexJourneyTest` y `NovenaCatalogLoadingTest` pasan.
- No hay capturas: el cambio es de contenido, no de interfaz. Las capturas de pantalla del teléfono son T-069 (Catholic1 2.6.0), pendientes de tener el dispositivo.

## 7. Actualizaciones del coordinador

1. `novena-body-hashes.json`: `215.json` → `713a2854cfc4111e3b2c18ed1e9f2f57cdade3e77c173ab7dcc41b1d67b7f9e7`.
2. `provenance/p4.json`: añadir la nota «EN y PT: traducción propia y fiel del texto español de la edición cotejada».
3. `index.json`: la entrada de Atocha ya está actualizada en esta rama (`6ede4099`); la entrada `222` (Aguinaldos) no se tocó porque el encargo la asigna a Codex en `ext/fix-a-content`, no a esta rama.
4. El `215.json` final es el commit `7f56e0b0`; si se quiere rehacer por partes en el remoto, los commits `6ede4099`/`84d5e263`/`7f56e0b0` ya están en `fork/ext/novena-translations`.
## Lote 60 — corrección y contexto pastoral de 272 (2026-12-12)

Base fcd5005b. Divino Niño Jesús del 20 de Julio: 36 oraciones comunitarias/finales EN/PT traducidas del español local, 14 reflexiones D3–D9 EN/PT reasignadas/traducidas; correcciones puntuales D3/D6/D7 y cuatro notas previas trilingües D4/D5/D8/D9. Recensión EWTN conservada; tres filas de procedencia/matriz y un hash de fixture actualizados sin acreditar permiso ni certificación. Rúbrica final FHG en 27 jornadas con guarda íntegra y Amén escrito preservado. 77620 exit 0: assembleDebug, 31/31 métodos de nueve clases, nueve XML originales, tres marcadores y regresión de lector/nota/restauración. 26223 exit 0: 256 activos, 264 fixture, 792 matriz, cola 18+14, 549/551 ordinarias y 18/18 especiales sin duplicidades. Pistas 161 (facsímil histórico distinto), 189 PT (variante vocacional con cantidades diferentes y PDF no inspeccionable visualmente); ninguna restitución ni cambio de estado documental. [Expediente](novena-source-evidence/lot60-2026-12-12/README.md). Seis fases abiertas; sin hardware, crítica independiente ni integración oficial.

## Lote 63 (12-XII-2026) — 002, 192, 199

20 loci gramaticales (199 EN en nueve días y 192 ES D2/D9); 41 notas previas día/idioma (002 D1/D7/D8/D9 trilingües, 199 nueve días trilingües, 192 ES D2/D6), 81 cuerpos reconstruidos y cotejados. 002 locuciones y variantes intactas; 192 EN/PT preservados, cuantificador ES reservado. 199 transcripción secundaria de 1913 solo corroboración de una cláusula, sin nueva autorización ni cambio de recensión. assembleDebug; primer intento de compilación de tests falló por when no exhaustivo, corregido en test; reintento 67481: 48/48, 12 XML, 9 marcadores; verificación 1514 exit 0. Matriz 792, fixture 264, 256 activos no excluidos, cola 18+14 y cobertura 580/582 ordinarias, 18/18 especiales intactas. Expediente [lote 63](novena-source-evidence/lot63-2026-12-12/README.md). No crítica independiente, prueba física, integración, publicación ni cierre de fases.

## Lote 66 — entrega consolidada (12-XII-2026)

182/198: 54 notas ES/EN/PT cotejadas con los pasajes y fuentes doctrinales, sin cambios de oración, meditación, intención ni otras variantes. 212 ES/EN conserva candidato de 20 erratas previamente condicionado a ratificación; no se adopta sin esa decisión. No se extrapola el orden EN a ES.

[Expediente reproducible](novena-source-evidence/lot66-2026-12-12/README.md) · [Entrega y condiciones de revisión](novena-source-evidence/lot66-2026-12-12/review-handoff.md).

## Lote 67 — Rosario segmentado, investigación y conciliación (12-XII-2026)

Base 78cb0565. 024 ES/EN/PT: 27 cuerpos completos, dos registros manuales independientes de tres y dos decenas alrededor de la oración propia, navegación contextual, narración literal y restauración por identidad. No se altera oración, meditación, nota, intención ni activo. 90997 exit 0: assembleDebug y 7/7; 24142 exit 0: 98/98 adicionales. Total 105/105 métodos, 27 clases/XML originales, 25 capturas. Verificador acumulado 89070 exit 0; contextualización de 191 indicios 62301 exit 0. 590/590 ordinarios (5310 jornadas), 18/20 especiales (1302 acreditadas, 550 reservadas), 608/610 rituales (6612), 158 fuera del inventario incluidos 016 EN/PT solo navegación. Universo 768; 256 activos no excluidos, 264 fixture, 792 matriz, 18 omisiones +14 enlaces, permisos y certificación intactos.

024 variantes ES/EN/PT examinadas individualmente, PT mistérios do Terço no se interpreta como otro Rosario. No se traducen ni reescriben las fórmulas; 212 candidato condicionado no aplicado. Sin cierre lingüístico.

[Expediente reproducible](novena-source-evidence/lot67-2026-12-12/README.md) · [Entrega consolidada](novena-source-evidence/lot67-2026-12-12/review-handoff.md).

## Lote 68 — 12-XII-2026

Lote 68: candidato 046 ES/PT de concordancia y orden de la frase, 18 jornadas-idioma, reversible y no aplicado. Los cuerpos actuales coinciden con el testigo moderno; no se confunde adaptación con cotejo literal. No aplicar 212 sin ratificación. Las notas y roles 024/255 no reescriben los textos históricos.

[Expediente reproducible](novena-source-evidence/lot68-2026-12-12/README.md) y [entrega consolidada](novena-source-evidence/lot68-2026-12-12/review-handoff.md).

## Lote 69 — 12-XII-2026

Lote 69: notas nuevas trilingües independientes de los cuerpos; no se alteran ortografía, traducciones, variantes históricas ni 046/212. La semántica de encabezado conserva el texto literal y las variantes diarias.

[Expediente reproducible](novena-source-evidence/lot69-2026-12-12/README.md) y [entrega consolidada](novena-source-evidence/lot69-2026-12-12/review-handoff.md).

## Lote 70 — 2026-12-12

Lote 70: preservación íntegra de cuerpos y notas ES/EN/PT. 261 encabezados literales sin reescritura; enlace inglés 152 corregido. Candidatos 046 y 212 no aplicados; sin nuevas traducciones acreditadas.

[Expediente reproducible](novena-source-evidence/lot70-2026-12-12/README.md) · [Entrega](novena-source-evidence/lot70-2026-12-12/review-handoff.md).

## Lote 71 — 2026-12-12

Lote 71: se mantienen puntuación, agrupación de respuestas y variantes de los cuerpos ES/EN/PT; no se introducen nuevas traducciones ni correcciones de candidatos reservados.

[Expediente reproducible](novena-source-evidence/lot71-2026-12-12/README.md) · [Entrega](novena-source-evidence/lot71-2026-12-12/review-handoff.md).


## Consolidación R2 posterior al lote 71 — 12-XII-2026

Las notas nuevas trilingües 034/157 se redactan separadamente a partir de fuentes doctrinales oficiales por lengua. 54 pares prayer/meditation y campos de intención permanecen semánticamente idénticos; 48 notas, 57 loci. No cambiar fórmulas, variantes ni atribuciones por analogía. 046 ES/PT y 212 candidatas no ratificadas; 127 y 143/215/222/270/274 en revisión LOT43 P2 del Coordinador.

[Expediente sucesor](novena-source-evidence/r2-consolidation-2026-12-12/README.md) · [Condiciones de salida](novena-source-evidence/r2-consolidation-2026-12-12/review-handoff.md).


## Integración de entregas reales LOT43 P2 y Codex — 12-XII-2026

Coordinador 85d3ddd y Codex ff130845 recibidos por GitHub. [Expediente reproducible](novena-source-evidence/r2-p2-integration-2026-12-12/README.md) · [Condiciones de salida](novena-source-evidence/r2-p2-integration-2026-12-12/review-handoff.md).

127: relación con Deeter no demostrada, crux PT D2 sin conjetura, comillas D9 precisadas. No sustitución integral del candidato ni alteración de oraciones. 046 ES/PT, 212 y 215 reservadas. Las diferencias estructurales/numéricas P2 son indicios, no errores probados.

## R2 — recepción final A–E (12-XII-2026)

B de Codex `6bb1b99d`: 56 IDs estructurales y 29 señales numéricas conciliadas con matriz/hash; nueve metadatos de intención 146/150/234 aplicados sin alterar textos de oración ni traducciones. 222 D1 EN/PT conserva ambas ideas causales, propuesta alternativa reservada; símil EN D1–9 requiere decisión sobre traducción propia en la estrofa, no se impone la sustitución. Se mantienen 005 PT D3, 127, 243 EN/PT y candidatos 046/212/215. No se certifica traducción integral.

[Expediente de recepción](novena-source-evidence/r2-codex-final-reception-2026-12-12/README.md) · [Seis fases y reservas](novena-source-evidence/r2-codex-final-reception-2026-12-12/phase-closeout.md).
