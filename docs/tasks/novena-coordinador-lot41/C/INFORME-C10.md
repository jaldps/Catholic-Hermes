# INFORME C10 - seis fallos G2 (LandscapeFoundationsTest, LandscapeModalTest, RosaryLandscapeSheetTest)

Bases: (a) origin/CatholicGPT = 1db6bef5; (b) R2 = origin/ext/novena-restoration-r2 = 96af28a4.
Solo se ejecutaron las tres clases (21 tests). Ambas bases: GRADLE_EXIT=1, 21 completados, 6 fallan. Los mismos 6, con el mismo mensaje.
Logs: base.log, r2.log. XML copiados en xml-base/ y xml-r2/ (misma carpeta).

## Tabla por método (base / R2)
| # | Método | Base | R2 | Mensaje |
|---|--------|------|----|---------|
| 1 | LandscapeFoundationsTest.aHeaderWithoutArtKeepsItsNaturalTitleBlock (:125) | FALLA | FALLA | `no empty 108 dp art strip: Rect(0,0,1782,466)` (233 dp a xhdpi, se exige <108) |
| 2 | LandscapeModalTest.sheetFooterMovesToTheHeader...[SANCTUARY-891x411] (:120) | FALLA | FALLA | `SHEET_GEOMETRY: Rect(437.5,32,883,387) vs Rect(445.5,0,891,411)` |
| 3 | ...realAppearanceIsLateralWithAndWithoutKeyboard[SANCTUARY-891x411] (:95) | FALLA | FALLA | `expected:<891.0> but was:<883.0>` |
| 4 | ...sheetFooterMovesToTheHeader...[SANCTUARY-800x360] (:120) | FALLA | FALLA | `Rect(392,32,792,336) vs Rect(400,0,800,360)` |
| 5 | ...realAppearanceIsLateral...[SANCTUARY-800x360] (:95) | FALLA | FALLA | `expected:<800.0> but was:<792.0>` |
| 6 | RosaryLandscapeSheetTest.optionsAreWideAndVoicesAreThreeAccessibleVerticalRows (:45) | FALLA | FALLA | `Assert failed: The component is not displayed!` (rosary_voice_mode_picker) |

Pasan en ambas bases (15): el resto de Foundations (incl. compactBandRetains...108Dp), los 6 de APPLE en LandscapeModalTest, los 2 de SANCTUARY twoColumnDialog..., y mysteriesStayNormal... del Rosario.
R2 no cambia nada aquí: no es regresión introducida por R2 (R2 solo añade novenas/datos; los fallos son idénticos a la base).

## Causa y clasificación

### 1 - aHeaderWithoutArt (CONTRADICCIÓN con Catholic1: test obsoleto)
`AppLargeTitleHeader` pinta siempre el banner Catholic1. CATHOLIC1.md §5.1 y AGENTS.md: banner de 176 dp (barra de estado incluida) en todas las pantallas, título debajo; ya no existe un "encabezado sin arte" de altura natural. El test impone la identidad antigua (<108 dp sin franja de arte); el código da 233 dp (banner + título), coherente con la spec. No es regresión.
Nota: compactBandRetainsTheCallersTagAndUses108Dp pasa porque `compact_header` (LumenComponents.kt ~1595-1630, ruta de banda compacta) sigue existiendo. La spec dice horizontal = banda de 64 dp "que retomará el rediseño del horizontal"; el test de 108 dp también es previo a esa decisión, pero hoy pasa.

### 2-5 - SANCTUARY x {891x411, 800x360} (CONTRADICCIÓN con Catholic1: test obsoleto)
`DesignLanguage.fromId(id)` devuelve siempre CATHOLIC1 (DesignSystem.kt:55), así que `SANCTUARY` ya no produce la geometría Sanctuary. La hoja sale con la geometría única Catholic1: derecha - 8 dp, arriba 32, abajo -24 (p. ej. 437.5..883 x 32..387). El test espera para SANCTUARY una hoja a sangre (derecha = ancho, 0..alto). Los casos APPLE de las mismas clases (que esperan -8/32/-24) pasan, lo que confirma que el código es consistente. Sanctuary está retirada (AGENTS.md). No es regresión.

### 6 - Rosary options sheet (REGRESIÓN REAL probable, de layout; no contradice Catholic1)
En horizontal, `RosaryOptionsSheet` (RosaryScreen.kt ~2248-2360) apila en la columna izquierda `settings(); voices()`. `settings()` creció con "Vibración en las cuentas grandes" (selector + nota, `rosary_large_bead_feedback`, añadido en d6740baf, 2.5.10, 2025-12-04), posterior al T-048 (2025-11-23) que escribió el test. Eso empuja `rosary_voice_mode_picker` bajo el pliegue de 411 dp, y `assertIsDisplayed` (l.45) falla. La spec Catholic1 no pide ese cambio; el requisito del test (las voces visibles en una pantalla de 411 dp, 3 filas de >=44 dp) es de usabilidad vigente.
Evidencia: causa inferida por lectura de código y cronología (el assert de l.45 falla, y es el primero tras abrir la hoja). No instrumenté (p. ej. rect del picker contra el viewport) para confirmarla.

## Propuesta (NO aplicada)
Test 1 (actualizar a la spec; mantiene la intención "sin franja vacía"): sustituir l.125 por la altura de spec, p. ej.
```
-        assertTrue("no empty 108 dp art strip: $bounds", bounds.height / compose.density.density < 108f)
+        // Catholic1: banner único de 176 dp (estado incluido) + título debajo; sin franja extra.
+        assertTrue("banner 176 + title only: $bounds", bounds.height / compose.density.density <= 176f + 72f)
```
(umbral de título a confirmar con el dueño; hoy son 233 dp).
Tests 2-5: o bien sacar SANCTUARY de `matrix()` (solo APPLE -> CATHOLIC1), o bien quitar la rama `identity == SANCTUARY` de las dos expectativas:
```
-    listOf(DesignLanguage.APPLE, DesignLanguage.SANCTUARY)
+    listOf(DesignLanguage.CATHOLIC1)
...
-    assertEquals(width - if (identity == DesignLanguage.SANCTUARY) 0f else 8f, b.right, 1f)
+    assertEquals(width - 8f, b.right, 1f)
-    val expected = if (identity == SANCTUARY) Rect(width*.5f, 0f, width, height) else Rect(width*.5f - 8f, 32f, width - 8f, height - 24f)
+    val expected = Rect(width*.5f - 8f, 32f, width - 8f, height - 24f)
```
Es cambio de test por decisión del dueño, no relajación: la expectativa vigente (hoja -8/32/-24) ya la cubren los casos APPLE.
Test 6 (código, no test): en `RosaryOptionsSheet`, modo landscape, poner las voces en la columna derecha o antes de la vibración, de modo que el picker de voces quede dentro de la primera pantalla:
```
-  RosarySheetColumn(Modifier.weight(1f)) { settings(); voices() }
-  RosarySheetColumn(Modifier.weight(1f)) { parts() }
+  RosarySheetColumn(Modifier.weight(1f)) { voices(); settings() }
+  RosarySheetColumn(Modifier.weight(1f)) { parts() }
```
(aproximado; `voices()` va tras `settings()` porque este incluye el bloque de vibración; puede requerir mover `largeFeedback` fuera de `settings()`). Pide decisión de diseño al dueño.

## Qué no pude verificar
- Causa exacta del #6 (visibilidad) sin instrumentar; tampoco comprobé que el fix propuesto lo arregle.
- No ejecuté los diffs sugeridos ni capturas (sin screenshots; sin dispositivo). El umbral de altura del test 1 es una propuesta.
- No comparé R2 contra base en RosaryScreen/design más allá de ver que los resultados son idénticos.
- Un primer intento mío de lanzar en segundo plano con `&` dejó un log vacío; lo repetí sin `&` (resultados válidos, bases en 1db6bef5 y 96af28a4).

## Estado final del checkout
Rama CatholicGPT (vuelta con `git checkout CatholicGPT`), `git status --short` vacío, docs/tasks restaurado (no se regeneró nada). Sin commits, merges, push ni cambios en tests ni en R2. HEAD detached usado solo durante las pruebas. Git indica que la rama local va por detrás de origin (no se hizo pull).
