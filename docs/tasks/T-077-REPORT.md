# T-077 · Informe de entrega

## Revisión 1

Base actualizada a `01200306` de `CatholicGPT`. La parte A ya estaba aprobada.

1. **Rúbricas de las coronillas.** El filtro de ubicación solo se aplica si la oración tenía una cuenta asignada y el carrete ya la pasó. Se conservan literalmente las indicaciones de Pasiones de Cristo, san Antonio y san Chárbel en los tres idiomas. Se conserva la pista neutra del Gloria de Lourdes con la guía activada.
2. **Vistas previas localizadas.** `WidgetShotTest` generó nueve PNG en modo Día. Inglés es el recurso predeterminado en `drawable-nodpi`, español usa `drawable-es-nodpi` y portugués usa `drawable-pt-nodpi`. AAPT2 compiló las nueve variantes y los tres PNG en español coinciden byte a byte con la entrega anterior.

   | Widget | Inglés | Español | Portugués |
   | --- | ---: | ---: | ---: |
   | Liturgia del día | 39 309 B | 34 527 B | 38 748 B |
   | Mi camino | 30 760 B | 29 959 B | 31 094 B |
   | Mis prácticas | 21 691 B | 20 470 B | 20 128 B |

3. **Apertura y cierre.** Las oraciones fuera de la sarta conservan las instrucciones de su fuente cuando existen. Las que carecen de rúbrica no reciben una indicación automática de cuenta, como el comienzo del Rosario del Espíritu Santo y el cierre de santa Rita.
4. **Verificación.** La tarea temporal `:app:checkT077Review` ejecutó solo las ocho clases pedidas. La primera pasada detectó que `ChapletFlowTest` intentaba usar el selector de Rosario retirado. Actualicé la prueba para recrear el lector como al entrar de nuevo al Rosario y mantuve las comprobaciones del paso guardado.

   Resultado final de compilación y recursos **BUILD SUCCESSFUL**. Pasaron **38 casos**.

   | Clase | Casos aprobados |
   | --- | ---: |
   | `ChapletWalkInvariantsTest` | 12 |
   | `ChapletFlowTest` | 7 |
   | `ChapletGuideAuditTest` | 1 |
   | `ChapletCatalogTest` | 10 |
   | `WidgetRemoteViewsTest` | 2 |
   | `WidgetShotTest` | 3 |
   | `StudyCourseIntegrityTest` | 2 |
   | `StudyCourseCatalogUiTest` | 1 |

La revisión independiente aprobó las rúbricas y las nueve vistas previas. El contraste del arco dorado decorativo en modo Día sigue siendo de 2,07:1 y el progreso también se indica con un número legible. La selección de idioma en un dispositivo con Android 11 o anterior queda por comprobar. El ajuste del validador histórico de fidelidad corresponde a la integración del coordinador, según su nota en [la revisión](T-077-REVIEW.md).

## Entrega original

Base `b870d360` de `CatholicGPT` (Catholic1 2.5.11). Entrega A, B y C en `ext/T-077`.

### A · Títulos de cursos

Revisé los ocho títulos del catálogo. Ajusté las mayúsculas de tres cursos integrados en español y portugués. Los cuatro títulos de los cursos en JSON y el de «Aprender a leer la Biblia» ya seguían el criterio editorial.

### B · Widgets

Los tres selectores declaran `previewImage` para Android 11 y anteriores y conservan `previewLayout` para Android 12 en adelante. Los PNG se generan a partir de los `RemoteViews` del ensayo de captura, en español y modo Día, con datos de ejemplo.

| Widget | Dimensiones | Tamaño |
| --- | ---: | ---: |
| Liturgia del día | 640 × 320 | 34 527 bytes |
| Mi camino | 640 × 320 | 29 959 bytes |
| Mis prácticas | 320 × 320 | 20 470 bytes |

Los dos mapas del anillo conservan su geometría y usan `ALPHA_8`. A 288 × 288 px por mapa, la memoria de los píxeles baja de 663 552 a 165 888 bytes por par (75 %). La cifra mide los mapas de bits y excluye los demás datos de `RemoteViews`.

La comparación píxel a píxel dio cero diferencias en Día y Noche, incluidas las variantes compacta y ancha. Las tres imágenes empaquetadas también coinciden con las capturas finales. [Antes](T-077-shots/before) · [Después](T-077-shots/after)

### C · Coronillas

- Cuando el carrete mantiene la cuenta actual, la guía usa una referencia neutra en ES, EN y PT. Se mantienen las indicaciones de intención, momento y recitación en grupo. Las instrucciones de origen que señalan físicamente otra cuenta se filtran mediante el texto canónico inglés, de forma coherente en los tres idiomas. Con la guía desactivada se omite la pista neutra.
- Siete coronillas dicen dónde empezar cuando la primera oración está asignada a la primera cuenta grande inmediatamente después de la medalla. Si comienza con una oración fuera de la sarta, como el Rosario del Espíritu Santo, se respeta ese comienzo.
- Se ajustaron las expectativas existentes de `ChapletWalkInvariantsTest` para cubrir el Gloria de Lourdes en los tres idiomas, la medalla de san Chárbel, la petición de santa Rita y el comienzo de santa Dimpna. El plan de cuentas, los archivos de oraciones y su orden se conservan.

### Verificación

- `:app:compileDebugKotlin` · **BUILD SUCCESSFUL**.
- `WidgetShotTest` · las tres escenas de captura funcionaron antes y después. Para generar las láminas usé una tarea temporal limitada a esa clase, de acuerdo con la excepción de capturas de `AGENTS.md`. Las clases funcionales quedan sin ejecutar según la regla 11 del README.
- Comprobaciones de alcance, títulos, catálogo y recursos · **0 errors**. El comprobador documental preexistente `tools/chaplets/validate_chaplets_fidelity.py` ya señalaba 15 discrepancias en la base (Difuntos, Guadalupe y Madre de la Eucaristía). Sus archivos, fuentes y entradas del validador permanecen idénticos en esta rama.
- Revisión independiente de las miniaturas, el anillo y las pistas. El revisor de solo lectura aprobó B y C. Revisó las capturas de widgets y el código de las coronillas. Observó que el arco decorativo de Día tiene un contraste previo de 2,07:1 sobre marfil y que el número legible transmite el mismo avance. La revisión se hizo con el agente disponible en Codex.

### Fuentes y datos pendientes

- Consulté el catálogo de `assets/chaplets/`, el contrato `docs/content/CORONILLAS-SPEC.md` y las reglas `docs/content/EDITORIAL-RULES-1.8.md`.
- Android Developers documenta el recurso estático para el selector anterior a Android 12 y el formato alfa de un byte por píxel. [Vistas previas](https://developer.android.com/develop/ui/views/appwidgets/previews) · [Bitmap.Config.ALPHA_8](https://developer.android.com/reference/android/graphics/Bitmap.Config#ALPHA_8)
- Queda por verificar el selector y la actualización real del widget en Android 11 o anterior, y la guía de las coronillas en un dispositivo. La parte D queda pendiente del aviso del coordinador.
