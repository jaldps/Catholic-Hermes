# LOT43 ítem 12 — Reconciliación de la matriz (792 filas) con los informes reales de cotejo y derechos

Consulta: 12-12-2026. Base: R2 `5eae56ef`. No se modificó ningún archivo activo. No se contactó a nadie. No se descargó ninguna página web: todo lo ejecutado se hizo sobre ficheros locales. Este informe **no certifica** nada; clasifica qué tipo de respaldo existe detrás de cada fila.

## 0. Qué se ejecutó y qué solo se cita

Ejecutado (script `build_matrix.py`, `python3 -I`, 1,6 s, reproducible):

- Lectura de la matriz de `r2/docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv` (792 filas, 264 IDs × es/en/pt) y de los 264 cuerpos de `r2/app/src/main/assets/novenas`.
- `sha256(fichero NNN.json)` frente a `sha256_candidato`: 792/792 coinciden.
- Recomputo de jornadas, `prayer_no_vacios`, `prayer_distintos` y título frente al cuerpo y al `index.json`: 0 diferencias en las 792.
- Lectura de la evidencia CSV de R2 (`novena-source-evidence`: 56 carpetas, 262 CSV) y escaneo de 198 documentos narrativos (informes `NOVENA-*.md`, READMEs de lote, mis entregas LOT41 A/B/C y LOT43 P1, y LOT33/36/38/grupo A leídos con `git show origin/CatholicGPT`).
- Revalidación de 6 202 días «exactos» (filas-día distintas) contra el hash del texto-testigo que el propio registro guardó (sin volver a descargar el testigo), usando la normalización declarada por R2 (NFC + espacios colapsados). La normalización la verifiqué contra `local_norm_sha256`.
- Comprobación estructural propia ES/EN/PT: párrafos por día y dígitos por día.

Citado, no reverificado: todo lo que digan los informes sobre páginas web, ediciones, derechos o permisos. Mis propios informes P1/prev se citan como «ejecutado» solo donde ellos mismos lo marcan así.

Nota de insumo: el export `r2/` entregado solo trae 3 documentos (`NOVENA-RESTORATION-R2-REPORT.md`, `NOVENA-EXCELLENCE-PROJECT.md` y la matriz). Los informes que la matriz cita en su columna `informe` (27 tandas/HANDOFF y `g1-family/README.md`, 789 filas) y las 56 carpetas de evidencia no están en `r2/`; los leí con `git archive origin/ext/novena-restoration-r2` (mismo commit `5eae56ef`; `cmp` confirma matriz e informe R2 idénticos a los del export). Es lectura, no cambio.

## 1. Resultado en cifras (792 filas)

| Respaldo principal de la fila (el más fuerte localizado) | Filas | Qué significa |
|---|---:|---|
| R1 registro estructurado o entrega por fila | 193 | Existe un registro por ID/idioma (acciones, revisión de alcance, revisión independiente por día, cambio de cuerpo, cotejo de pasaje, revisión de discrepancias Intercede) o una entrega mía con informe. |
| R2 solo mención narrativa en un informe de trabajo | 318 | Algún informe nombra el ID con patrón estricto (heurístico por frase). Una mención no es un cotejo ni una revisión. |
| R3 solo igualdad de hash por día | 267 (91 IDs) | Solo existe el CSV por día «exacto_normalizado» contra el testigo; ningún informe nombra el ID salvo su ficha de tanda. |
| R4 solo ficha de auditoría preliminar | 14 | 001, 004, 167 (es/pt) y los IDs excluidos 262 y 263. |
| R5 solo matriz y hash de fichero | 0 | Los 264 IDs tienen ficha de tanda. |

Lectura: **511 filas (R1+R2)** tienen algún informe que las nombra; solo **193** tienen registro o informe específico de esa combinación ID/idioma. **267 filas** descansan solo en igualdad de hash normalizado por día. Ninguna fila está respaldada por una revisión integral.

Las fichas de tanda (264 IDs) no son cotejo: su propio cierre dice «El 100 % es cobertura de examen estructural, no certificación crítica palabra por palabra, aprobación eclesial, autorización editorial ni corrección de contenido» (`NOVENA-AUDIT-CIERRE.md`, l. 5), y varias tandas declaran el cotejo literal pendiente.

## 2. Por dimensión

| Dimensión | Con registro o informe localizado | Solo hash o afirmación de la matriz | Sin evidencia |
|---|---|---|---|
| **Cotejo previo** (texto R2 frente a un testigo) | 462 filas con todos los días exactos por hash normalizado; 53 parciales o con diferencias, todas con registro por fila; 55 solo de pasaje | 13 filas afirman «9/9 exactos» sin registro por día localizado; 5 filas con registro exacto obsoleto | 204 solo ficha estructural, sin cotejo literal |
| **Testigo moderno** | 490 páginas verificadas (URL canónica, idioma, título, secuencia de días); 22 con registro por día de otra fuente | 261 solo URL en `fuente_auditoria`, sin verificación; 8 páginas con revisión manual no resuelta | 11 sin testigo |
| **Fidelidad interlingüística** | 10 filas con crítica de traducción documentada en el estado de la matriz (003 PT, 215 EN/PT, 222 EN/PT, 243 PT, 277 EN/PT, 278 EN/PT) | 62 «traducción propia» declarada sin crítica localizada | 720 sin evidencia |
| **Permiso público** | 26 filas con alguna condición pública documentada, siempre de alcance parcial: 9 `rights-792` «términos públicos» (127, 232, 273; clase asignada por regla de ID), 4 «marca de dominio público» (128 ES, 255), 3 Catholic.net (104), 3 folleto Divine Mercy for America (240), 1 devocionario.com verificado (096 ES) y 6 (003, 074) solo porque devocionario.com figura entre sus fuentes, sin verificar por ID | — | 766 sin documentar |
| **Permiso individual** | 0 | 792 `no_inspeccionado` | — |
| **Revisión integral** | 0 (`no_certificado` en 792) | — | — |
| Revisión parcial registrada | 92 filas: revisión independiente por día, crítica favorable de alcance puntual o crítica mía sin candidato | — | 700 sin ninguna |

Totales de días: 6 696 días distintos comparados con un testigo (6 795 registros, con duplicados entre lotes), 6 202 exactos; de esos, **6 119 siguen coincidiendo hoy** con el hash del testigo registrado, 38 ya no coinciden y 45 no son revalidables (el CSV no guarda hash del testigo). De los 462 IDs/idioma completos, 457 se revalidan hoy; 141 de 264 IDs tienen las tres lenguas exactas y vigentes.

## 3. Lo que prueba y lo que no prueba la igualdad de hash

1. `sha256_candidato` es el hash del **fichero entero** de cada ID: 264 valores distintos para 792 filas; las tres lenguas comparten uno. Su coincidencia con el fichero (792/792) prueba integridad de lo empaquetado, no cotejo, derechos ni fidelidad, y no distingue idioma.
2. «Exacto_normalizado» prueba que el prayer de ese día, tras NFC y espacios, tiene el mismo hash que la página testigo en la fecha del registro. No prueba edición original, autoría, traducción fiel entre lenguas ni permiso.
3. **Testigo circular.** El testigo de 461 de las 462 filas exactas completas es `catholicnovenaapp.com` (Intercede). `imageUrl` de 248 de 264 entradas del `index.json` está en ese dominio, y el cuerpo coincide exactamente con su página en 466 filas. Es indicio fuerte de que el texto procede de ese sitio, aunque no prueba la dirección causal. El cotejo exacto muestra entonces que la importación fue fiel a la página, no que el texto sea fiel a una edición independiente. La matriz registra el origen Intercede solo en 3 filas (`origen_registrado`).
4. Cada lengua se cotejó solo con su propia página (`/es/`, `/pt/`, EN). Ningún registro compara ES, EN y PT entre sí.

## 4. Discrepancias entre la matriz y la evidencia real

Detalle por fila en `discrepancias.csv` (1 234 líneas; las columnas `discrepancias_con_matriz` del CSV principal las enlazan).

| Código | Filas | Hallazgo |
|---|---:|---|
| D05 | 13 | La matriz dice «9/9 exactos» o estado `cotejo_exacto…` y no hay registro por día en la evidencia R2: 003 ES/EN, 037 EN, 047 ES/PT, 054 ES/PT, 096 EN/PT, 132 EN/ES, 154 EN, 213 EN. Afirmación sin soporte localizado. |
| D16 | 5 | Estado `cotejo_exacto…` pero el cuerpo cambió después: 060 ES/EN/PT (9 días), 192 ES (2), 199 EN (9). El registro exacto ya no coincide con el hash del testigo. |
| D17 | 4 | El texto de la matriz dice «exactos … antes de desarrollar/corregir» (037 EN, 047 ES/PT, 154 EN): el cotejo se refiere a un estado previo del cuerpo, no al actual. |
| D08 | 4 | Registro exacto completo y estado variante: 055 PT, 074 ES/PT, 222 ES. La matriz no refleja el cotejo ejecutado. |
| D20 | 2 | `omision_restaurada_critica_favorable` con la omisión aún declarada pendiente en su propio texto: 055 ES, 195 ES («nueve propias … siguen ausentes»). La etiqueta sobrestima. |
| D14 | 6 | Hallazgo «estructura preliminar correcta» (002, 014) pero 0/9 días con igual número de párrafos en las 3 lenguas. |
| D09 | 592 | El testigo del cotejo es Intercede. Mis entregas P1 verificaron «© 2017-2026 Intercede» (reserva expresa por la regla del dueño) en las páginas de 025, 077, 151, 178, 189 y 240; en los demás IDs es inferencia del pie común del sitio. `rights-792.csv` los deja en `identificacion_pendiente` (549) o `contacto_o_edicion_candidata` (43). `NOVENA-EDITORIAL-PERMISOS.md` ya reconocía posibles derechos de Devoted Coders y mandaba revisar atribuciones, sin registrar la reserva. |
| D18 | 11 | Condiciones de licencia pública conocidas que la matriz no puede representar con un campo `permiso_documental_previo` de un solo valor: 096 ES y 273 (devocionario.com, no comercial, citar fuente), 195 ES y 104 ES (Catholic.net, integridad, fuente, enlace), 240 (folleto con «Permission granted to print, make copies, and share»: compartir, no traducir ni app), 210 PT (términos de uso que prohíben la copia, sin © de pie), 132 PT (original con «Direitos reservados ©» de sitio; copia sin aviso). Un permiso público no es individual y no equivale a «sin aviso». |
| D15 | 28 | La columna `informe` cita 27 tandas/HANDOFF y un README que no están en el export `r2/`; existen en la rama R2. |
| D04 | 518 | `cotejo_previo=pendiente` en filas con cotejo por día ya registrado. La columna parece medir el cotejo anterior a R2 y no el estado actual; no sirve como indicador. |
| D13 | 51 IDs | Un único `hallazgo_auditoria` copiado a las tres lenguas con estados de trabajo distintos; el hallazgo de una lengua figura en las otras. |

Sin discrepancia: jornadas, contadores de prayer, títulos, hash de fichero (792/792), existencia de la ficha de tanda que la matriz cita en `informe` (789/789).

Rejilla de derechos de R2: `rights-792.csv` clasifica por **regla de ID** en `Analyze.ps1` (127, 232 y 273 como «términos públicos»; 128 ES y 255 como «marca de dominio público»), no por inspección de documento; 770 filas quedan en `no_individual_permission_inspected`. Además 102 de sus 792 `sha256_candidato` ya no coinciden con el cuerpo actual (snapshot anterior a lotes posteriores).

Registros sobre versión anterior del fichero: 97 de 515 filas con registro de Intercede o residual guardan un hash de fichero que ya no es el actual (el texto del prayer suele seguir igual; los 38 días obsoletos son los de D16).

## 5. Fidelidad interlingüística: lo único ejecutado es estructural

- 207 de 264 IDs tienen igual número de párrafos por día en las tres lenguas en todos sus días; 56 no coinciden en ningún día (002, 003, 009, 010, 011, 013, 014, 015, 016, 035, 037, 041, 043, 045, 053, 055, 059, 063, 072, 074, 077, 078, 082, 088, 092, 096, 099, 104, 118, 125, 128, 132, 133, 139, 146, 147, 148, 150, 164, 182, 189, 192, 195, 204, 208, 210, 212, 213, 214, 222, 227, 231, 234, 235, 238, 243); 1 es parcial (265, 8/9).
- Solo 18 de esos 56 mencionan familia, variante, otra edición, distinto o breve en el hallazgo de la matriz (búsqueda por esas palabras). No es un error por sí mismo (desarrollo de rúbricas, ediciones distintas por lengua), pero es la lista de revisión de traducción más corta y objetiva que sale de los ficheros.
- Dígitos distintos frente a ES en al menos un día: 29 de 528 filas EN/PT (002 EN/PT, 005 PT, 012 EN/PT, 016 EN, 024 PT, 035 PT, 043 PT, 072 EN/PT, 074 EN, 092 PT, 098 EN, 104 EN/PT, 106 EN, 126 PT, 141 EN, 189 PT, 195 PT, 212 EN/PT, 235 PT, 239 EN, 243 EN/PT, 271 EN, 274 EN). Es un indicador de cita bíblica, numeral o cantidad que difiere, no un juicio.
- Esto no es fidelidad: la crítica de traducción documentada cubre 10 filas.

## 6. Mis entregas LOT41 y LOT43 P1 frente a la matriz

27 IDs, 73 filas (096, 122, 132, 210, 240, 033, 077, 151, 015, 161, 176, 178, 200, 071, 135, 100, 114, 025, 104, 189, 195, 012, 269, 270, 271, 272, 274). Están todas como candidatos o críticas **no activados**: aparecen en la columna `entregas_coordinador_ejecutadas` y no cambian el respaldo del cuerpo R2. Rasgos que la matriz no recoge:

- 096 ES: permiso público con condiciones (no comercial, citar fuente, PDF «uso privado») y rúbrica «Avemaría, Dios te Salve» sin resolver.
- 195 ES: nueve propias recuperables bajo condiciones públicas de Catholic.net; la matriz dice «siguen ausentes» y la etiqueta de estado es `restaurada_critica_favorable`.
- 025, 077, 104, 189: según mis críticas ejecutadas, el cuerpo vigente deriva de la página de Intercede (© expreso); 151: las tres páginas Intercede contienen la invocación omitida. La matriz los ve como «derechos identificación pendiente». 033: el candidato D4 (Larkin/Catholic Crusade) no figura en la matriz, que mantiene «D4=D5 no restaurado».
- 122: el «tramo cortado» de D8 es la coma y la rúbrica del folleto, no un corte de texto.

## 7. Pendiente por dimensión (792 filas, columna `pendiente_codigos` y `pendiente_texto`)

| Pendiente | Filas |
|---|---:|
| Edición original o histórica y cotejo contra ella | 792 |
| Permiso individual (ninguno inspeccionado) | 792 |
| Revisión integral independiente | 792 |
| Comparación fiel ES/EN/PT entre sí | 782 |
| Permiso público o licencia no documentado | 766 |
| Decisión del dueño sobre cuerpo derivado de Intercede (© expreso) | 592 |
| Cotejo literal por día contra testigo externo | 330 |
| Pendientes específicos de mi entrega (`coord:`) | 73 |

Hechos que no cambian y condicionan cualquier cierre: 24 filas (012, 262, 263, 267, 268, 269, 271, 276) siguen en `pendiente_cotejo_fuente` por exclusión; 232 suspendida; `permiso_documental_previo` es `no_inspeccionado` en 792.

## 8. Propuesta de uso (sin certificar)

1. Tratar como **cotejadas contra testigo moderno** solo las 457 filas con todos los días exactos y vigentes, y decirlo así: contra Intercede, con © expreso y origen común, sin edición histórica, sin traducción comparada, sin permiso.
2. Corregir en la matriz (decisión de Chaty/coordinador) D05, D16, D17, D08 y D20 antes de citarla como estado.
3. Añadir a la matriz un campo `condicion_licencia_publica` y otro `reserva_expresa_registrada`, separados de `permiso_individual`.
4. Para fidelidad interlingüística, empezar por los 56 IDs sin alineación de párrafos y los 29 casos de dígitos; después las 62 «traducciones propias» sin crítica.

## 9. Archivos (en `out/matrix/`)

- `matriz-evidencia-792.csv`: una fila por ID/idioma, 53 columnas: `mx_*` (matriz), `cotejo_*`, `testigo_*`, `interling_*`/`paridad_*`, `permiso_publico`, `reserva_expresa_registrada`, `permiso_individual`, `revision_*`, `respaldo_principal`, `pendiente_codigos`, `pendiente_texto`, `discrepancias_con_matriz`.
- `discrepancias.csv`: 1 234 líneas con código, ID, idioma y detalle.
- `totales.json`, `run-stdout.json`, `build_matrix.py`, `RUN.txt` (hashes de entrada y salida).

Límites del método: el escaneo narrativo usa patrones estrictos por frase (ID con `.json`, encabezado, fila de tabla, «NNN ES/EN/PT», «NNN — Nombre»). Puede dejar fuera menciones con otra forma y atribuir idioma de más cuando la frase nombra varias lenguas; por eso R2 se llama «mención» y no «informe». La clasificación de licencias de mis entregas es curada a mano desde mis propios informes. Ninguna página fue consultada de nuevo.
