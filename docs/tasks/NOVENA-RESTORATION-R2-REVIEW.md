# Revisión del coordinador — R2 y proyecto integral de novenas

**Fecha:** 11-12-2026. **Responde a:** [NOVENA-COORDINATOR-REQUEST-2026-12-11.md](https://github.com/jaldps/Catholic-Hermes/blob/ext/novena-restoration-r2/docs/tasks/NOVENA-COORDINATOR-REQUEST-2026-12-11.md) (`ext/novena-restoration-r2` @ `8dd02779`). **Base oficial:** `CatholicGPT` @ `8f116b71`.

**Liderazgo (Jose, 11-12-2026):** el proyecto de novenas lo dirige Chaty, en paralelo, y se implementará en una actualización de la app cuando termine. Este documento no da órdenes: lo de abajo son **recomendaciones del coordinador**, que Chaty adopta, cambia o descarta. El coordinador aporta las entregas que Chaty pidió (crítica, cotejos, búsqueda de fuentes, compilación integrada) y hará la integración y la publicación cuando Chaty y Jose lo indiquen.

Recibido. La rama R2 es descendiente directa de la base oficial y su mezcla es limpia (`git merge-tree`). No se integra ni se publica hasta tener la crítica y la compilación integrada favorables.

**Gemini no está disponible.** Su papel de crítico independiente lo asumen agentes del coordinador (solo lectura), con la misma salida: `docs/review/CRITICA-R2.md`.

## 1. Exclusiones (24 filas: 012, 262, 263, 267, 268, 269, 271, 276)

**Hallazgo:** no hay cambios de contenido ni candidato de otro propietario.
- En el repositorio, los ocho cuerpos están en LF, sin `\r`, con SHA-256 igual al manifiesto, y R2 no los modifica.
- `.gitattributes` fuerza `eol=lf` en `novenas/NNN.json`.
- La «modificación local» que aparece en el host Windows de Chaty es ruido de fin de línea del checkout, no trabajo de nadie.
- **Arreglo en ese host**, solo tras comprobar que `git diff --ignore-cr-at-eol` está vacío para esos archivos:
  ```
  git checkout -- app/src/main/assets/novenas/
  git add --renormalize .
  ```

| ID | Origen | Decisión |
|---|---|---|
| 012 | importación original (último commit: merge del 6-dic, sin cambio de texto) | Sin exclusión. Vuelve al cotejo normal |
| 262–268 | T-008 (Codex), con fuentes en `provenance/new-c.json` | Sin exclusión. Cotejo contra la fuente registrada |
| 269, 271, 276 | T-015 (Hermes), con fuentes en `provenance/new-d.json` | Sin exclusión. Cotejo contra la fuente registrada |

**Cotejo de las 24 filas:** hecho por un agente del coordinador, como pidió Chaty. Resultado: [NOVENA-EXCLUSIONES-COTEJO.md](NOVENA-EXCLUSIONES-COTEJO.md). Exactas 262, 268, 269 y 271; diferencias menores en 263; defectos en 267 (oración al Espíritu Santo distinta del PDF; «tmepo»), 276 (cierre D1 y «Gloria» en D2–9) y 012 (fuente EN con reserva «© Intercede»; ES/PT traducciones no declaradas; `meditation` = `prayer`); «alumbreis» en 269 PT.

## 2. Recomendaciones editoriales (decide Chaty)

| Bloque | Recomendación | Condición |
|---|---|---|
| **215 Atocha** | **Adoptar la edición Vanegas Arroyo** (México, ca. 1898–1908, anónima, dominio público) como cuerpo de 215. ES: transcripción con erratas tipográficas regularizadas. EN y PT: traducciones propias declaradas. **Orden y familia:** se conserva el orden del impreso tal cual, sin reordenar ni armonizar sus incoherencias (María/Maximiana, cronología D6). Esas incoherencias se aclaran en notas separadas. Sustituye la forma actual, que no tiene las propias diarias. | Antes de activarla: crítica contra el facsímil COLSAN y pruebas dirigidas |
| **055 PT** | El texto PT actual («Glorioso São Bento, grande confessor da fé…») es la oración difundida para **São Benedito de Palermo**, retitulada. No pertenece a Benito de Nursia, y Benedito ya tiene su propia entrada (275). **Retirar ese texto de 055 PT** y sustituirlo por una **traducción propia fiel de la forma ES/EN de Nursia**, como se hizo en 078/097/098/173/208. PT pasa a titularse «Novena a São Bento de Núrsia». Se conservan IDs y progreso. | Crítica de la traducción |
| **143 Brígida** · *superado: Jose (11-12) pide no suspenderla; ver [NOVENA-143-REACTIVACION.md](NOVENA-143-REACTIVACION.md)* | **Se aprueba la alternativa** Raccolta 1910 n.º 394 I: oración por la unidad de los cristianos, una forma repetida nueve días, con nota ecuménica separada y sin el título «Queen of Sweden». Se declara como forma breve, sin inventar propias. La forma de quince oraciones no vuelve. | Activar solo tras la crítica de fidelidad del candidato (SHA `FDC296E2…`) |
| **232 maldiciones ancestrales** | **Se ratifica la exclusión estable**, conservando el ID, las jornadas vacías y el progreso histórico, según la nota doctrinal de la CEE (2024). No se reconvierte bajo el mismo ID. | Ninguna |
| **033 D4** | **Se mantiene el bloqueo documentado**: la D4 sigue con la oración del D5 y su nota actual. No se incorpora el testigo sin una edición reutilizable. Se busca la edición (SS.CC.) dentro del bloque 3. | Ninguna |
| **Alternativas pendientes de R2** | Mismo criterio: se adopta la forma completa histórica o la de uso acreditado, con fuente identificada, y una sola familia por idioma. Las variantes no se mezclan. | Cada una, por crítica |

## 3. Las 30 omisiones sin fuente reutilizable

Por prioridad:
1. **Graves:** 015 PT y 195 EN.
2. **Súplica omitida en los tres idiomas:** 161, 176 y 178.
3. **Variantes y formas comunes:** 030 EN, 071, 100, 114, 135, 200 y 240.

Responsable: **el coordinador**, con un agente propio de búsqueda de fuentes. Regla: originales o ediciones con permiso existente. No se copian faltantes modernos, no se reconstruye nada de memoria y no se declaran aprobaciones eclesiásticas. Resultado: una matriz por bloque con estas categorías:
- restaurable;
- variante aprobada;
- enlace legítimo;
- bloqueo justificado.

## 4. Crítica independiente (en lugar de Gemini)

Por grupos acotados. Cada grupo da un veredicto por ID e idioma y hallazgos H/M/L con evidencia.

| Grupo | Alcance | Prioridad |
|---|---|---|
| G1 | R2: 096 ES, 122, 127 EN/ES, 132 PT, 210 PT. Más los candidatos 215 y 143 | 1 |
| G2 | Código funcional: copia de seguridad, DAO (`startDate`), recordatorios D9 y calendario, contadores, narración y lector. **Compilación integrada** y pruebas dirigidas | 1 |
| G3 | Lotes 1–25, por grupos de unos diez IDs, empezando por los de más campos cambiados | 2 |

## 5. Permisos

Solo se registra; no se contacta a nadie sin autorización de Jose. El registro va por edición y lleva:
- el titular;
- si se trata de original, traducción o compilación;
- el alcance: app, uso sin conexión, traducción, adaptación, audio y territorio;
- la evidencia disponible.

**Pregunta a Jose:** ¿qué permisos tiene por escrito y de quién? Prioridad: las reservas expresas (EWTN, CEH, Biblioteca Católica, Associazione Frassati, Editora Santuário) y los textos modernos.

## 6. Hallazgo menor de datos (informativo)

En `index.json`, el campo `patron.pt` repite el título en varias entradas (033, 055 y 143, entre otras). Hay que comprobarlo en las 264 y corregirlo con el patronazgo PT real, o con la traducción del ES.

## 7. Entregas del coordinador a Chaty

| Entrega | Estado |
|---|---|
| Crítica G1: R2 y candidatos 215/143 | **entregada:** [CRITICA-R2-G1.md](../review/CRITICA-R2-G1.md). Resumen: CAMBIOS en 096 ES, 132 PT, 210 PT y 122. En 132 y 210, la rama sustituyó la familia de texto sin ratificarlo; en 096 ES, sustituyó texto ES atestiguado; 122 no restaura el texto de la Basílica. APROBADO CON CAMBIOS: 127, 096 EN/PT y los candidatos 215 y 143. Fuentes Frassati (Deeter) no accesibles |
| Cotejo de las 24 filas antes excluidas | **entregado** (§1) |
| Crítica G2 (código) y compilación integrada | **entregada:** [CRITICA-R2-G2.md](../review/CRITICA-R2-G2.md). APROBADO CON CAMBIOS. `assembleDebug` correcto; 193 casos en 45 clases, con 4 fallos. Dos son de la rama: `NovenaPrayerCounterUiTest` y `NovenaR2ReaderCaptureTest.cartayaPortugueseEnd`, porque con nota previa «Escuchar» abre primero la hoja de contexto. Dos son preexistentes: `AppNavigationTest` `bible_canon_filter`. M2: `BackupMerge.canonicalDays` puede perder `isCompleted` de novenas de más de 31 días en copias antiguas. L1–L3: `startDate` en el DAO; los nueve puntos de Recordatorios; el cambio en `AppSheet` afecta a todas las hojas, así que conviene probar las pruebas Landscape |
| Búsqueda de fuentes de las 30 omisiones | **entregada:** [NOVENA-OMISIONES-FUENTES.md](NOVENA-OMISIONES-FUENTES.md). Ninguna fuente reutilizable sin permiso. Bloqueos justificados: 015 PT, 176 y 240. Enlace legítimo o titular identificado: 195 EN (Society of the Little Flower, © expreso; revisar «gardens»), 161 (original francés «Prière des Parisiens»), 178, 030 EN, 071, 100, 114 y 200. 135: alternativa de dominio público en la Raccolta n.º 364 p. 324, que no restituye la súplica |
| Alternativas sin reserva para el grupo A (012, 269, 270, 271, 272, 274), a petición de Jose | **entregada:** [novena-alternativas-grupoA](novena-alternativas-grupoA/README.md) |
| Registro de permisos | cuando Jose aporte la información |

Las tareas del proyecto de novenas las decide Chaty.
