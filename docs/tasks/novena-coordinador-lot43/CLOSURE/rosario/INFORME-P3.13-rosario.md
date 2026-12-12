# P3.13 - fallo horizontal del Rosario y pruebas positivas Catholic1 (propuesta, NADA EJECUTADO)

Base leída: origin/ext/novena-restoration-r2 = 376a53c8479bf85f1172293a3a60d498f6bdd520 (git show, sin tocar el checkout).
Declaración: no se ejecutó Gradle, ni compilación, ni pruebas, ni capturas. Todo lo siguiente es lectura de código y de informes ya existentes. Lo único comprobado por ejecución es que los parches aplican con `git apply --check` y en orden, sobre copias en un directorio temporal ajeno al checkout (git init aparte). La sintaxis Kotlin se revisó a mano y por grep de símbolos; NO se compiló.

## 0. Hallazgo principal: la corrección mínima ya está en R2

El commit 12e743da ("Resolve six landscape G2 failures for Catholic1", lote 46, citado en docs/tasks/novena-source-evidence/lot46-2026-12-11/README.md) ya aplicó, en R2:
- RosaryScreen.kt `OptionsSheet` (landscape): `RosarySheetColumn { voices(); settings() }` (antes `settings(); voices()`). Es exactamente la corrección mínima que yo sugería en INFORME-C10 (lot41). Vertical sin cambios (`settings(); voices(); ...`).
- RosaryLandscapeSheetTest: añade assertIsDisplayed + assertHasClickAction a las 3 filas, y alcanzabilidad por scroll de vibración, guía, ajustes de lectura y coronillas.
- LandscapeFoundationsTest: la prueba obsoleta se renombró `aHeaderWithoutSectionArtKeepsTheCatholic1BannerAndTitleBelow` (banner 176 dp, título debajo, logo).
- LandscapeModalTest: se conservan los dos alias (APPLE, SANCTUARY) y ambas dimensiones, se asierta `DesignLanguage.fromId(identity.id) == CATHOLIC1` y la expectativa única de hoja (ancho/2-8, 32, ancho-8, alto-24).
- Evidencia citada (NO ejecutada por mí): lote 46, reejecución 97705 exit 0, 21/21 (Foundations 7, Modal 12, Rosario 2), CSV test-results.csv SHA ad2bc756... (según README del lote). Chaty declara que no se inspeccionaron visualmente las capturas ni hubo revisión independiente.

Por tanto NO redacto un parche de producción: el diff que me pedían ya está en R2, y reaplicarlo no aplicaría. Lo que queda por hacer, y entrego, es endurecer la cobertura (lo que el lote 46 declara pendiente: medición, capturas e independencia) sin relajar nada.

Debilidad detectada en la prueba vigente del Rosario: `assertIsDisplayed()` pasa con un nodo PARCIALMENTE visible, de modo que una fila de voz cortada por el pliegue seguiría pasando; la regresión (voz bajo el pliegue) podría reintroducirse a medias sin que la prueba lo vea. El parche 01 lo cierra con rectángulos.

## 1. Parche 01 - arnés de medición del Rosario (891x411 y 800x360)

Archivo: 01-rosary-voices-first-screen.patch (contra app/src/test/java/com/example/RosaryLandscapeSheetTest.kt de 376a53c8).
Añade:
- `heightDp` + `settle()` (el 411 fijo pasa a parámetro; no cambia el comportamiento del test existente).
- `assertVoicesFitTheFirstScreen(width, height)`: mide en dp, en coordenadas de ventana (boundsInRoot / density, tolerancia 1 px):
  1. rect del `rosary_voice_mode_picker`;
  2. viewport = nodo con ScrollBy + VerticalScrollAxisRange bajo `rosary_options_sheet`, el más bajo que contiene horizontalmente al picker (la columna de `RosarySheetColumn`); falla con mensaje si no hay ninguno;
  3. viewport dentro de la ventana (0..alto);
  4. picker dentro del viewport sin scroll (top >= viewport.top, bottom <= viewport.bottom);
  5. exactamente 3 filas RadioButton, cada una >= 44 dp, enteras dentro del viewport y del picker, apiladas en orden;
  6. `rosary_large_bead_feedback` (vibración) queda DESPUÉS del picker (registra la decisión de diseño de orden: voces primero);
  7. escribe build/audit/rosary_voices_<w>x<h>.json (rects) como evidencia, al estilo de LandscapeModalTest.
- Llamada en el test existente (891x411) tras el assertIsDisplayed del picker.
- Test nuevo `voicesStayOnTheFirstScreenAt800x360` con `@Config(qualifiers = "w800dp-h360dp-land-xhdpi")` a nivel de método (mismo patrón que `fiveDestinationsFitTheCompactRail` en LandscapeFoundationsTest), que abre la hoja, mide con el mismo arnés, comprueba que la vibración sigue alcanzable por scroll y que la hoja se cierra.
Cálculo previo (a mano, NO medido): columnHeight = alto - 116 dp => 295 dp a 411 y 244 dp a 360; voces = etiqueta + 3x44 dp, caben con holgura en ambos. Si la medición real contradijera esto, el fallo sería informativo: no subir tolerancias; informar con el JSON.

## 2. Parches 02-05 - pruebas positivas de identidad única Catholic1

Todas derivan de docs/design/CATHOLIC1.md (§0 id guardado se lee como CATHOLIC1; §5.1 banner 176 dp, título debajo; título largeTitle en raíz y title1 debajo) y AGENTS.md. Ninguna sube un umbral a ciegas: los límites salen de constantes del código (Catholic1BannerHeight = 176 dp, padding superior 2 dp y inferior 12 dp del bloque de título en Catholic1Banner).

- 02 (LandscapeFoundationsTest, sustituye a `aHeaderWithoutArtKeepsItsNaturalTitleBlock`): la prueba ya existente se afina: hueco banner->título entre 176 y 184 dp (no hay franja vacía; esto conserva la intención original "sin franja de arte") y fondo del header a <= 16 dp bajo el título.
- 03 (mismo archivo, prueba nueva): `everyHeaderWrapperSharesTheCatholic1BannerAndRanksItsTitle`, en vertical (w411-h891) porque en horizontal con arte las cabeceras usan la banda compacta de 108 dp (AppCompactHeader; excepción vigente cubierta por `compactBandRetainsTheCallersTagAndUses108Dp`, no se toca). Verifica AppHeroHeader (con arte), AppDetailHeader (con arte) y AppLargeTitleHeader: mismo hueco 176 dp, título dentro del header, rango largeTitle (raíz, igual por Hero y LargeTitle) mayor que title1 (detalle), y logotipo "Catholic1" solo en raíces (2 nodos).
- 04 y 05 (LandscapeModalTest, cubren los 4 casos SANCTUARY: 2 métodos x 891x411/800x360; los APPLE ganan lo mismo): en `realAppearanceIsLateralWithAndWithoutKeyboard` (04) y `sheetFooterMovesToTheHeader...` (05) se lee `LocalAppDesign.current.isCatholic1` dentro de la composición con el id heredado y se asierta que es true; en 04 además, sin teclado, top >= 32 dp y bottom <= alto-24 dp. La geometría 8/32/24 ya la asierta la prueba vigente; no se duplica.
- Ya cubierto en R2 y no repetido: Catholic1IdentityContractTest (todo id guardado, null, vacío y desconocido => CATHOLIC1; `selectable == [CATHOLIC1]`), DesignContrastTest (action/onAction >= 4.5:1), canonicalDesign en UserPreferencesStore.

Orden y dependencias: cada parche aplica solo sobre el R2 puro (comprobado) y todos aplican en secuencia (01..05; ALL-IN-ORDER.patch es su concatenación, comprobada con `git apply --check`).

Observación fuera de alcance (NO verificada por ejecución): AppearanceInteractionTest pulsa el texto "Sanctuary" y espera `designLanguage == "SANCTUARY"` guardado, algo que contradice `canonicalDesign` (siempre CATHOLIC1) y la retirada del selector; por lectura parece otra expectativa obsoleta. Chaty ya cita AppNavigationTest como no abordado. Sugiero revisarla en la misma ventana, pero no la toco ni la incluyo.

## 3. Ejecución central (Chaty)

Una sola invocación, bajo el mutex, sin suite general. Aplicar antes: `git apply ALL-IN-ORDER.patch` en un árbol de trabajo de Chaty (no en mi entrega).

```
# mutex Global\CatholicHermesGradle, una sola sesión, sin otras instancias Gradle
gradle --no-daemon --max-workers=1 --no-configuration-cache --console=plain :app:assembleDebug :app:testDebugUnitTest `
  --tests com.example.RosaryLandscapeSheetTest `
  --tests com.example.LandscapeFoundationsTest `
  --tests com.example.LandscapeModalTest `
  --tests com.example.Catholic1IdentityContractTest
```
(En Linux: `flock /tmp/gradle.lock gradle ...` según AGENTS.md; en el host Windows de Chaty el equivalente es el mutex nombrado `Global\CatholicHermesGradle`.) Clases explícitas, forkEvery=1 ya configurado en app/build.gradle.kts.

Capturas (mismas condiciones, mismo mutex, tras la anterior, una sesión por tamaño; usan la clase RosaryLandscapeScreenshotTest ya existente y las propiedades que build.gradle.kts reenvía):
```
gradle --no-daemon --max-workers=1 --no-configuration-cache --console=plain :app:testDebugUnitTest `
  --tests com.example.RosaryLandscapeScreenshotTest -Pshots.ime=options -Pshots.width=891 -Pshots.height=411
gradle ... --tests com.example.RosaryLandscapeScreenshotTest -Pshots.ime=options -Pshots.width=800 -Pshots.height=360
```
Salida esperada: app/build/screenshots/l1/l1_rosary_catholic1_{claro,oscuro}_{891x411,800x360}_options.png y l1_chaplet_..._options.png (la clase pulsa `rosary_options_button` en rosario y coronilla; añadir `-Pshots.mode=light` para solo claro). Estas capturas generan imagen, no verifican nada: requieren inspección visual y, según AGENTS.md, la crítica independiente (Opus, solo lectura) antes de integrar.

## 4. Criterios de aceptación

1. 4 clases, 0 fallos/errores/omitidos. Esperado (a confirmar, no medido): RosaryLandscapeSheetTest 3 (2 + 1 nueva), LandscapeFoundationsTest 8 (7 + 1), LandscapeModalTest 12, Catholic1IdentityContractTest 1.
2. build/audit/rosary_voices_891x411.json y _800x360.json existen, con picker y 3 filas dentro del viewport (los valores quedan como evidencia).
3. Capturas 891x411 y 800x360: las tres filas de voz visibles sin scroll en la columna izquierda, con "Voces" y el texto de ayuda; la vibración debajo, alcanzable por scroll; sin recorte ni solape; la sugerencia de scroll visible donde corresponde. Inspección humana o crítico independiente.
4. Si alguna aserción nueva falla: diagnosticar contra el JSON y la spec; no subir tolerancias ni borrar la aserción. Posibles fallos legítimos de mi propuesta: (a) la prueba 03 depende de que Robolectric cargue los assets del banner (la prueba vigente 02 ya lo exige); (b) el conteo de 2 logotipos depende de `LocalBackOverrides` nulo en el test; (c) el viewport del Rosario se identifica por semántica de scroll y un cambio de estructura del sheet lo haría fallar con mensaje explícito.
5. No se acredita revisión independiente, hardware ni cierre de G2/fase 5 por estas pruebas (consistente con el lote 46).

## 5. Qué no se hizo ni se verificó

- Nada compilado ni ejecutado; los números de la sección 1 y los conteos esperados son estimaciones de lectura.
- No se midió ninguna captura; no se verificó el estado de AppNavigationTest ni AppearanceInteractionTest.
- Los resultados 21/21 son citas del README del lote 46 de R2, no mías.
- No se modificó el checkout ni R2.

## 6. Archivos y SHA-256

Ruta: /tmp/claude-0/-home-user-catholic-hermes/0a2ceb61-34d3-5c52-ab6a-712dd2b52688/scratchpad/lot43c/out/rosario/
- 01-rosary-voices-first-screen.patch 500061e7e2545829757ba96d3164fdc7f9a02e641ee8d66d45cc6070c6678994
- 02-foundations-banner-title-below.patch 9aeaa453641e5bec4cf9c52498bb85fcd24a3b5930924c721268f461dce7104a
- 03-foundations-header-wrappers-share-banner.patch 9bc9b7e9ee0a6593b728ab2da67afab48dc7ce8cc8c2fcc9ec622e5ea9a2762e
- 04-modal-appearance-single-geometry.patch 6bd615ee742813bce76cc3e40e62637e071cf68b1a8381a75835a8ed96990494
- 05-modal-footer-single-geometry.patch 943ccaafcef2b987c0847b2fedf37d2b30a069ae915111492260205b3e587a47
- ALL-IN-ORDER.patch 14118a8d713798451dd0a71494204661175619735c53249c311ae31fa9e12673
- SHA256SUMS.txt
