# T-077 · Revisión 1 (crítico, 4-dic · `ext/T-077` @ `744387c`)

**APROBADO CON CAMBIOS.** A aprobada. B y C con un cambio cada una; todavía no se integra.

**Bien:** alcance correcto (no toca Inicio, Orar, Noche, Rosario ni `MainApp.kt`); títulos en minúscula de oración con «Escritura» y «Reino de Dios»; `ALPHA_8` idéntico byte a byte; miniaturas bien recortadas y ligeras; la línea de apertura no se narra; textos y orden de las coronillas intactos.

**Para Codex, en la misma rama `ext/T-077`:**
1. **(M) La regex borra instrucciones legítimas.** Hoy desaparecen «En las tres últimas cuentas» (Pasiones de Cristo, paso 18; además se sustituye por un falso «En la cuenta actual»), «Tomando la medalla del Santo en la mano» (San Antonio, paso 45) y «En la medalla de S. Charbel». Filtra **solo** cuando la cuenta se pasó de verdad (`planned.home != planned.bead`), **nunca** cuando el paso no tiene cuenta (`def.bead == null`). Ajusta `ChapletWalkInvariantsTest` (Chárbel conserva su rúbrica).
2. **(M) Vistas previas por idioma.** Las tres de Android ≤ 11 salen en español para todos. Pon la inglesa en `drawable-nodpi` como predeterminada y añade `drawable-es-nodpi` y `drawable-pt-nodpi` (genera las portuguesas con `WidgetShotTest`). ≤ 60 KB cada una.
3. **(L) Sin «En la cuenta actual» fuera de la sarta.** Antes de la primera cuenta (p. ej. el primer paso del Rosario del Espíritu Santo) y en las oraciones de cierre, sin pista neutra (o «Antes de las cuentas» / «Al terminar» en ES/EN/PT). Ajusta el test que hoy lo fija.
4. **Ejecuta y anota en el REPORT:** `ChapletWalkInvariantsTest`, `ChapletFlowTest`, `ChapletGuideAuditTest`, `ChapletCatalogTest`, `WidgetRemoteViewsTest`, `WidgetShotTest`, `StudyCourseIntegrityTest`, `StudyCourseCatalogUiTest` (solo esas clases).

Nota del coordinador: las 15 diferencias del validador de fidelidad venían de los arreglos de la 2.5.11 (no de tu rama). Ya está corregido en el validador (entiende `{{nombre}}`/`{{he|she}}` y la corrección «0 → O»); se integrará junto con tu entrega.

# T-077 · Revisión 2 (4-dic · `ext/T-077` @ `7ae194c`)

**APROBADO E INTEGRADO** en `CatholicGPT`, Catholic1 2.5.12.

- **Rúbricas:** el filtro solo actúa si el paso tenía cuenta y la mano ya la pasó (`passedBead`). Las instrucciones de Pasiones de Cristo, san Antonio y san Chárbel se conservan en los tres idiomas. Sin pista neutra antes de la primera cuenta ni en el cierre.
- **Vistas previas:** inglés en `drawable-nodpi`, español y portugués en sus carpetas. Las nueve imágenes están en el idioma de su carpeta.
- **Tests:** el coordinador los repitió aparte. Pasaron 35 de 35 casos en `ChapletWalkInvariantsTest`, `ChapletFlowTest`, `ChapletGuideAuditTest`, `ChapletCatalogTest`, `WidgetRemoteViewsTest`, `StudyCourseIntegrityTest` y `StudyCourseCatalogUiTest`.
- **(L) Seguimiento:** `ChapletFlowTest` ya no entra por el selector del Rosario, que se retiró. Cuando exista la entrada nueva, cúbrela con un test de navegación.

La **parte D** se retira. La sustituye el encargo que Jose le dio directamente a Codex: elegir entre las API de lecturas y mostrar las palabras de los Papas también con ellas.
