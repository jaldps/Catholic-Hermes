# UI · Auditoría crítica Catholic1 2.7.2 (márgenes inferiores, Mi camino / Mi oratorio, Planes de lectura)

Agente: UI- · Checkout de solo lectura `/home/claude/catholic-hermes` (bb112e6e + herramientas de auditoría).
Método general: inspección estática del Kotlin, JS, HTML y CSS; cálculo de márgenes a partir del código; decodificación de los
audios del oratorio con `ffmpeg`/`ffprobe` ya instalados (PCM temporal en /tmp, fuera del repositorio, borrado al terminar) y análisis con numpy. No se
compiló ni se ejecutó ninguna prueba Android: no hay SDK. Nada de lo que sigue se ha comprobado en un teléfono.

---

## 0. Modelo de márgenes inferiores (cálculo a partir del código)

**Quién consume qué inset**

| Componente | Archivo:línea | Insets que usa | Observación |
|---|---|---|---|
| Scaffold Catholic1 | `ui/design/LumenKit.kt:121-197` | `navigationBars` (navInset) y la altura medida del `bottomBar` | `contentWindowInsets = 0`. `chrome.dockInset = padding.bottom.coerceAtLeast(navInset)`; si el dock está oculto o hay riel, vale `navInset`. Nadie consume `ime`. |
| Dock (GlassDock) | `LumenKit.kt:466-468, 528` | `navigationBarsPadding()` + 6 dp arriba y 10 dp abajo; píldora de 5+56+5 dp | No usa `systemGestures` ni `mandatorySystemGestures`. |
| Franja opaca de gesto | `LumenKit.kt:305-308` | `navInset + 10 dp`, color `canvasBottom` | Solo con el dock visible. |
| Velo opaco sobre el dock | `LumenKit.kt:286-301` | Caja de `dockInset + 24 dp` con degradado (0 → 55 % → 92 % → 97 %) | Se dibuja **por encima** del contenido: los 24 dp justo por encima de la caja del dock quedan velados. |
| Marco por pantalla | `MainApp.kt:781-801` | Pantalla normal: el marco la rellena con `innerPadding` (abajo = dockInset). `AppEdgeToEdge()`: no la rellena y la pantalla se rellena sola. | Hay dos convenciones (ver UI-09). |
| `appDockInset()` | `LumenExtras.kt:229` | `chrome.dockInset`, o `navigationBars` sin Scaffold | — |
| `AppPageLayout` | `AppComponents.kt:476-603` | `ime` solo en horizontal; `appScreenInsets()` solo si hay `contentFooter` | En vertical la lista se rellena sola. |
| `AppSheet` vertical | `LumenExtras.kt:619-760` | Pie y final de contenido = `max(navigationBars, systemGestures, safe.bottom, 24 dp) + 20 dp` | En vertical **no usa `ime`** (ver UI-02). |
| `AppSheet` compacto (horizontal) | `LumenExtras.kt:645-647` | `max(safe.bottom, systemGestures, ime) + 12 dp` | Correcto. |
| `AppReadingBar` | `AppComponents.kt:967+` | Lo coloca cada lector, con el dock oculto (`AppHideTabBar`) | Velo propio de 24 dp. |
| Transporte del Rosario | `RosaryScreen.kt:1389-1390, 2221` | `insets.bottom + 2 dp` (dock oculto ⇒ navInset) + 3 dp de relleno | — |
| OratoryActivity | `OratoryActivity.kt:178-182` | `systemBars | displayCutout` como padding del FrameLayout; devuelve los insets originales | No usa `ime`. El CSS usa además `env(safe-area-inset-bottom)` (`index.html` `#controls`). |

**Margen inferior resultante** (letra al 100 %; caption 12/16 sp ⇒ fila del dock de 56 dp). Método: cálculo.

| Magnitud | Gestos, barra de 16 dp | Gestos, barra de 24 dp | 3 botones, 48 dp |
|---|---|---|---|
| `dockInset` (caja del dock) = 82 + nav | 98 | 106 | 130 |
| Borde superior de la píldora (`bottom_nav_bar`) = nav + 76 | 92 | 100 | 124 |
| Inicio del velo opaco = dockInset + 24 | 122 | 130 | 154 |
| Base de la píldora = nav + 10 (con zona de gestos de 32 dp se solapa) | 26 (6 dp dentro) | 34 (fuera) | 58 |
| AppSheet vertical: separación del pie | 52 (con gestos de 32) | 52 | 68 |
| Planes, último elemento (dockInset + 32) | 130 (8 dp sobre el velo) | 138 | 162 |
| Mi camino y Ajustes, final (dockInset + 24) | 122 (justo en el velo) | 130 | 154 |
| Rosario y coronillas, base del transporte (nav + 2 + 3) | 21 (11 dp dentro de 32 dp de gestos) | 29 (3 dp dentro) | 53 |
| Oratorio, `#controls` (nav + max(25, env)) | 41 | 49 | 73, o 96 si la WebView reenvía el inset (UI-05) |

Con letra al 130 % la fila del dock pasa a ~60 dp (+4 dp) y al 200 % a ~71 dp (+15 dp). Todo se mide con `dockInset`, así que se adapta solo.

---

## 1. Hallazgos (por prioridad)

### UI-01 · P2 · Con el teclado abierto se suman el dock y el teclado (doble margen) en Confesión y en la lección de Itinerarios
1 ID: UI-01
2 Severidad: P2
3 Pantalla: Confesión (notas) · Itinerarios de fe › lección (notas del lector)
4 Ruta: Mi camino › Confesión › Mi lista › Notas · Leer › Estudio › Itinerarios de fe › lección › notas
5 Pasos: abrir la pantalla en vertical y tocar el campo de notas para que salga el teclado.
6 Esperado: el contenido termina justo encima del teclado, con un solo margen: `max(dock, ime)`.
7 Observado (estático): `padding(bottom = appDockInset()).imePadding()`. `padding()` no consume insets, así que `imePadding()` añade la altura completa del IME, que ya incluye la barra de navegación. El margen queda en `dockInset + ime`: 98–130 dp de más, invisibles bajo el teclado. En un teléfono de 640 dp con 3 botones y un teclado de unos 300 dp, el área útil baja de unos 316 dp a unos 186 dp. Además, el `BringIntoViewSpec` del Scaffold resta otra vez `dock + 8 dp` (`LumenKit.kt:271-277`).
8 Evidencia: `ui/confession/ConfessionScreen.kt:91` `Column(Modifier.fillMaxSize().padding(bottom = appDockInset()).imePadding())`; `ui/screens/ScriptureStudyScreen.kt:629` `.padding(bottom = insets.calculateBottomPadding()).imePadding()`. La guía de Android encadena insets que se consumen (`navigationBarsPadding().imePadding()`): https://developer.android.com/develop/ui/compose/system/keyboard-animations?authuser=0
9 Archivo y líneas: ConfessionScreen.kt:91; ScriptureStudyScreen.kt:629
10 Causa probable: un padding fijo combinado con un modificador de insets que no lo descuenta.
11 Solución: un helper compartido (ver UI-09), por ejemplo `Modifier.windowInsetsPadding(WindowInsets(bottom = appDockInset()).union(WindowInsets.ime))`, o `padding(bottom = max(dock, imeBottom))`. Además, ocultar el dock mientras el IME esté visible (`AppHideTabBar(imeVisible)`).
12 Riesgo de regresión: bajo; solo cambia el margen con el teclado abierto.
13 Esfuerzo: S
14 Dependencias: UI-09 (helper).
15 Prueba de aceptación: con el IME de prueba de `LandscapeInsetsHarness.dispatch(ime = true)` en vertical, el borde inferior del campo de notas queda a ≤ 24 dp del borde superior del IME, y nunca a dockInset + 24 dp.

### UI-02 · P2 · Las hojas `AppSheet` en vertical no reservan sitio para el teclado: el campo o el botón final quedan tapados
1 ID: UI-02 · 2 P2
3 Pantalla: Tentaciones y victorias › «Registrar victoria» (`victory_sheet`); Coronillas › «Antes de empezar» (`chaplet_variables_sheet`, nombre e intención, pie «Empezar»); buscador de «Otras coronillas»; hojas de búsqueda de Doctrina.
4 Ruta: Mi camino › Tentaciones y victorias › Registrar victoria; Orar › Otras coronillas › coronilla con datos.
5 Pasos: en vertical, abrir la hoja y tocar «Nota u ofrenda» o «Intención».
6 Esperado: la hoja sube sobre el teclado y «Registrar victoria» o «Empezar» siguen visibles.
7 Observado (estático): `AppSheet` calcula `keyboard` pero en vertical solo lo usa en `compact`. La hoja va alineada abajo, en un `Dialog(decorFitsSystemWindows = false)` que no se redimensiona por el IME, así que el teclado tapa la parte baja. En `victory_sheet` el botón «Registrar victoria» está debajo del campo de nota (`HabitsAndVirtuesScreen.kt:1575-1585`). `BackupSheet` sí lo resolvió a mano (`BackupSheet.kt:61`, `Modifier.imePadding()`), lo que confirma el hueco en el componente compartido.
8 Evidencia: `LumenExtras.kt:637-647` (`val bottom = if (compact && …) maxOf(safe.bottom, gestureBottom, keyboard) + 12.dp else 0.dp`); `LumenExtras.kt:692-693` (`actionInset` sin IME); `ChapletUi.kt:276-307`; `HabitsAndVirtuesScreen.kt:1541-1586`.
9 Archivo y líneas: LumenExtras.kt:619-760
10 Causa: el arreglo de 2.7.2 («Reservar una vez el mayor margen…», V03 plan 1) añadió el teclado solo al panel compacto.
11 Solución: en vertical, aplicar al `Layout` de la hoja `windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))` y calcular `actionInset` como `max(nav, gestos, 24) + 20` **solo** sin IME; con IME, 8–12 dp. Después, quitar el `imePadding()` manual de BackupSheet para no duplicarlo (UI-15).
12 Riesgo: medio; afecta a 52 hojas. Revisar las capturas de Misa e Itinerarios.
13 Esfuerzo: S–M
14 Dependencias: ninguna.
15 Prueba: Robolectric con `victory_sheet`, `LandscapeInsetsHarness.dispatch(ime = true)` en vertical y clic en `victory_note`: `confirm_victory_button.bottom <= rootHeight - imeHeight`.

### UI-03 · P2 · «Mis ambientes»: guardar sin nombre puede sobrescribir sin aviso un ambiente existente (pérdida de datos del usuario)
1 ID: UI-03 · 2 P2 (pérdida de un dato que el usuario guardó; no es P0 porque se puede rehacer)
3 Pantalla: Mi oratorio › Ambiente › Mis ambientes
4 Ruta: Mi camino › Mi oratorio › Ambiente
5 Pasos: guardar dos veces con el nombre vacío («Ambiente 1» y «Ambiente 2»). Borrar «Ambiente 1» con dos toques. Cambiar la vela o el fondo y pulsar Guardar con el nombre vacío.
6 Esperado: se crea un ambiente nuevo («Ambiente 3») o se pide confirmación antes de reemplazar.
7 Observado (estático): `ambDefault()` devuelve `'Ambiente ' + (ambiences.length + 1)`, que vuelve a ser «Ambiente 2». `M.addAmbience` reemplaza en silencio el que tiene el mismo nombre plegado. El aviso dice «Ambiente guardado: Ambiente 2»; no dice «reemplazado». Lo mismo pasa al teclear a propósito un nombre existente.
8 Evidencia: `assets/oratory/ambiences.js:4` `function ambDefault(){return tr('Ambiente ',…)+(prefs.ambiences.length+1)}`; `ambiences.js:43-49`; `assets/oratory/model.js:96-97` `const same=next.ambiences.findIndex(x=>fold(x.name)===fold(a.name)); if(same>=0)next.ambiences[same]=a;else next.ambiences.unshift(a);`
9 Archivo y líneas: ambiences.js:4, 43-50; model.js:94-99
10 Causa: el nombre por defecto se basa en el número de elementos, no en el primer número libre.
11 Solución: `ambDefault` toma el menor N cuyo «Ambiente N» no exista. Ante un nombre tecleado que coincide, armar el botón con dos toques («Reemplazar»), como ya hace el borrado, y anunciarlo en `#notice`.
12 Riesgo: bajo.
13 Esfuerzo: S
14 Dependencias: ninguna.
15 Prueba: en `tools/check_oratory_dom.js`, guardar ×2 sin nombre, borrar el primero, guardar sin nombre y comprobar `ambiences.length === 2` y nombres distintos.

### UI-04 · P2 · HARDWARE REQUIRED · Mi oratorio no gestiona el teclado: el campo de nombre del ambiente puede quedar bajo el IME
1 ID: UI-04 · 2 P2 (PARTIAL: depende de la versión de WebView)
3 Pantalla: Mi oratorio › Ambiente › Mis ambientes (campo `#ambName` + Guardar)
4 Ruta: Mi camino › Mi oratorio › Ambiente › bajar hasta «Mis ambientes»
5 Pasos: en Android 15 o superior (targetSdk 36: edge-to-edge obligatorio), tocar el campo de nombre.
6 Esperado: el campo y «Guardar» quedan sobre el teclado.
7 Observado (estático): el `FrameLayout` solo se rellena con `systemBars | displayCutout`; no hay `ime`, ni `windowSoftInputMode`, ni `visualViewport` en el JS. Según la documentación de Android, solo desde WebView M139 el IME redimensiona el *visual viewport* de la WebView; antes, con edge-to-edge y sin relleno de IME, la WebView no se redimensiona. El `#ambEditor` es `position:sticky; bottom:0` dentro de un `<dialog>` centrado de `max-height:90dvh`, es decir, en la mitad inferior de la pantalla. La comprobación de V03 («guardar un ambiente en Chromium a 320, 380 y 760 px») se hizo en Chromium de escritorio, sin teclado.
8 Evidencia: `OratoryActivity.kt:178-182`; `index.html` (`#ambEditor{position:sticky;bottom:0…}`, `dialog{max-height:90dvh}`); `grep visualViewport assets/oratory` → sin resultados. Fuente externa: https://developer.android.com/develop/ui/views/layout/webapps/understand-window-insets?hl=en («Starting in M139, the input method editor (IME) directly resizes the visual viewport.»)
9 Archivo y líneas: OratoryActivity.kt:178-182
10 Causa: la gestión de insets de la actividad nativa no incluye el IME.
11 Solución: en el listener, `val ime = insets.getInsets(ime())`; `v.setPadding(l, t, r, max(bars.bottom, ime.bottom))` y devolver los insets con `systemBars`, `displayCutout` e `ime` puestos a `Insets.NONE` (técnica de *zeroing* de la misma guía). Así la WebView se redimensiona en todas las versiones y no hay doble relleno (UI-05).
12 Riesgo: bajo–medio; el layout CSS cambia cuando la WebView encoge (la vela usa `dvh`).
13 Esfuerzo: S
14 Dependencias: UI-05.
15 Prueba: HARDWARE REQUIRED. En un teléfono con Android 15 o 16 y la WebView anterior a M139, y también con M139 o posterior, `#ambName` debe seguir visible con el teclado abierto. Captura antes y después.

### UI-05 · P3 · PARTIAL · El oratorio puede duplicar el margen inferior de los controles en navegación de 3 botones
1 ID: UI-05 · 2 P3
3 Pantalla: Mi oratorio (barra `#controls`: Cambiar vela · Apagar · Sonido · Ambiente)
4 Ruta: Mi camino › Mi oratorio
5 Pasos: con navegación de 3 botones y en vertical, mirar la distancia de la barra al borde.
6 Esperado: un solo margen, nav + unos 25 dp (≈ 73 dp).
7 Observado (estático): el FrameLayout ya rellena la barra de 48 dp y **devuelve los insets originales**. La guía avisa de que devolverlos «can cause double-padding». El CSS hace `bottom:max(25px, env(safe-area-inset-bottom))`; si la WebView reenvía 48 dp, la barra queda a 48 + 48 = 96 dp del borde. Con gestos, `max(25, 16–24) = 25`, así que no cambia nada.
8 Evidencia: `OratoryActivity.kt:181` (`insets` sin modificar); `index.html` `#controls{…bottom:max(25px,env(safe-area-inset-bottom))}`. Fuente: la misma URL que UI-04 («Returning the original windowInsets object overrides WebView's default bounds-checking, but can cause double-padding…»).
9 Archivo: OratoryActivity.kt:178-182; index.html (estilos de `#controls`)
10 Causa: no se hace *zeroing* de los insets que ya consumió el contenedor.
11 Solución: la misma que UI-04: devolver `Insets.NONE` para los tipos ya aplicados.
12 Riesgo: bajo. 13 Esfuerzo: S. 14 Dependencias: UI-04.
15 Prueba: HARDWARE REQUIRED. La base de `#controls` queda a 73 ± 4 dp del borde inferior con 3 botones.

### UI-06 · P3 · Planes: al elegir un día, «Hoy · Día N» queda bajo la barra de estado y la fila de volver
1 ID: UI-06 · 2 P3
3 Pantalla: Planes de lectura › detalle del plan
4 Ruta: Leer › Estudio › Planes de lectura › un plan › «Ver pendientes», Anterior, Siguiente o una ficha de día
5 Pasos: en un plan bíblico con varias lecturas y referencias cruzadas (lista larga), tocar «Siguiente».
6 Esperado: el título del día queda bajo la barra compacta, visible, y la acción «Marcar como leído» también se ve.
7 Observado (estático): `detailState.scrollToItem(dayIndex)` sin desplazamiento pone `day_title` en y = 0 de una pantalla edge-to-edge. Ahí están la franja opaca de la barra de estado (24 dp o más) y el botón flotante `nav_back` (barra de 52 dp), así que el título queda medio tapado. Con el banner fuera de pantalla, `bannerBottomPx` es nulo y la barra compacta no aparece tras un salto por código (solo `scrolled`, que se alimenta de arrastres). Tampoco se comprueba que `mark` quede encima del dock con letra grande. La Biblia ya resuelve esto con desplazamiento y un `dispatchPostScroll`.
8 Evidencia: `ReadingPlansScreen.kt:338-343` `dayScope.launch { detailState.scrollToItem(dayIndex) }`; compárese con `BibleScreen.kt:1564-1566` `listState.scrollToItem(leading + i, -… (top + 72.dp …))` + `jumpDispatcher.dispatchPostScroll(…)`; `LumenExtras.kt`/`LumenComponents.kt:690-705` (bannerBottomPx = null al salir el banner).
9 Archivo: ReadingPlansScreen.kt:336-343, 375-376
10 Causa: el salto no tiene en cuenta el área superior reservada.
11 Solución: `scrollToItem(dayIndex, -(appScreenInsets().top + 8.dp).roundToPx())`. Después, si `mark` no está entero en `layoutInfo` por encima de `viewportEnd − dockInset`, desplazar lo que falte. Avisar a la barra compacta como hace la Biblia.
12 Riesgo: bajo. 13 Esfuerzo: S. 14 Dependencias: ninguna.
15 Prueba: en ReadingPlansUiTest, tras `plan_next_day`, `plan_day_title.top >= statusBar + 52 dp` y `plan_mark_done.bottom <= bottom_nav_bar.top`.

### UI-07 · P3 · Planes en horizontal: tras elegir un plan, el primer «Atrás» no hace nada visible
1 ID: UI-07 · 2 P3
3 Pantalla: Planes de lectura en teléfono horizontal (dos paneles)
4 Ruta: Leer › Estudio › Planes de lectura, en horizontal
5 Pasos: tocar un plan de la lista (detalle a la derecha) y pulsar Atrás.
6 Esperado: Atrás sale de Planes, porque en dos paneles no hay una página que cerrar.
7 Observado (estático): `AppBackHandler(enabled = selected != null)` está activo porque el clic hace `selectedId = plan.id`. El primer Atrás pone `selectedId = null`, pero el panel de detalle sigue a `paneState.selectedKey`, que no cambia: no pasa nada visible. Hace falta un segundo Atrás. `AppTwoPane` desactiva su propio manejador en dos paneles (`!twoPane && state.explicit`).
8 Evidencia: `ReadingPlansScreen.kt:159-161` y `:197` (`onClick = { selectedId = plan.id; paneState.select(plan.id) }`); `AppComponents.kt:874` (`AppBackHandler(enabled = !twoPane && state.explicit)`).
9 Archivo: ReadingPlansScreen.kt:159-161
10 Causa: el estado de selección vertical sigue vivo en horizontal.
11 Solución: `AppBackHandler(enabled = selected != null && !twoPane)`, manteniendo la rama `onExitContext`.
12 Riesgo: bajo. 13 Esfuerzo: S. 14 Dependencias: ninguna.
15 Prueba: Robolectric con `qualifiers = "w891dp-h411dp-land"`: elegir un plan, pulsar Atrás una vez y comprobar que `plans_screen` deja de existir (o que se navega a la pantalla anterior).

### UI-08 · P3 · Planes: en el arranque en frío se ve «Sin empezar / Empezar hoy» antes de que llegue el progreso guardado
1 ID: UI-08 · 2 P3
3 Pantalla: Planes de lectura (lista y detalle; también desde la búsqueda global con `initialPlanId`)
4 Ruta: cerrar la app › abrir › Leer › Estudio › Planes de lectura (o la búsqueda › un plan)
5 Pasos: con un plan empezado, abrir en frío y tocar rápido.
6 Esperado: el progreso real (o un estado de carga) desde el primer fotograma en que se ve el plan.
7 Observado (estático): `store.planProgress.collectAsState(initial = emptyMap())`. Si el catálogo (IO) llega antes que la primera emisión de DataStore, se pinta «Sin empezar · 365 días» y el botón `plan_start`. Si se toca, `setPlanStart` vuelve a fechar el plan (conserva los días leídos, pero mueve «Día N» y los pendientes). Es una carrera de baja probabilidad.
8 Evidencia: `ReadingPlansScreen.kt:96` (`collectAsState(initial = emptyMap())`); `:145-151` (el catálogo se carga por separado); `:350-354` (`plan_start`); `UserPreferencesStore.kt:224-228` («Starts (or re-dates) a plan»).
9 Archivo: ReadingPlansScreen.kt:96, 145-151
10 Causa: un valor inicial que no se distingue de «sin datos».
11 Solución: `collectAsState<Map<…>?>(initial = null)` y `loading = plans == null || progress == null`.
12 Riesgo: bajo. 13 Esfuerzo: S. 14 Dependencias: ninguna.
15 Prueba: unitaria con un `planProgress` retrasado (por ejemplo `delay`): `plan_start` no existe hasta la primera emisión.

### UI-09 · P3 · Sistémico: cada pantalla calcula su propio margen final (24/32/40/104 + 2 dp…) con dos convenciones distintas
1 ID: UI-09 · 2 P3 (raíz común de UI-01, UI-06 y de los informes V02/V03)
3 Pantalla: transversal
4 Ruta: —
5 Pasos: comparar el final de las listas de Planes, Mi camino, Ajustes, Doctrina, Itinerarios, Primeros viernes y Compline.
6 Esperado: un único margen final compartido, que deje el último control fuera del velo opaco del dock (dockInset + 24 dp) con al menos 8 dp de aire.
7 Observado (estático):
   (a) Convención A: `Column(padding(bottom = appDockInset()))` con `contentPadding 32` (Planes, Confesión, Búsqueda, Santos, Catecismo).
   (b) Convención B: `contentPadding = dock + N`, con N = 24 (Mi camino, Ajustes, Catecismo), 32 (Itinerarios, Biblia, Santos), 40 (Doctrina) o 104 (Compline).
   (c) Mi camino y Ajustes terminan en dockInset + 24: el último elemento toca el inicio del velo (0 dp de aire).
   (d) Primeros viernes en horizontal (Reader) suma `dock + 32` además del `safe.bottom` de `AppPageLayout` (`FirstFridaysScreen.kt:187, 209`, `AppComponents.kt:513`).
   (e) La prueba existente `PlanReadingAccessTest:98-100` comprueba `action.bottom <= dock.top`, pero sin insets reales de navegación y sin tener en cuenta el velo.
8 Evidencia: la tabla de la sección 0 y las líneas citadas.
9 Archivos: LumenKit.kt:286-308; LumenExtras.kt:229; ReadingPlansScreen.kt:221; MyPathScreen.kt:279; MoreScreen.kt:268; DoctrineAndHistoryScreen.kt:205; NightPrayersScreen.kt:434, 973.
10 Causa: no hay un helper de «fin de contenido» en `AppComponents.kt`.
11 Solución compartida, en lugar de parches por pantalla:
   1. `@Composable fun appContentEndPadding(extra: Dp = 32.dp): Dp = appScreenInsets().bottom.takeIf { it > 0.dp } ?: appDockInset()` + `max(extra, DockVeil + 8.dp)`, con `DockVeil = 24.dp`, que sale del Scaffold como constante pública.
   2. `Modifier.appBottomClearance()` = `windowInsetsPadding(WindowInsets(bottom = dock).union(WindowInsets.ime))` para pantallas con campos (UI-01).
   3. `Modifier.appBringIntoViewEnd()`: un único `scrollToItem` con el desplazamiento superior (UI-06).
   4. Una prueba de contrato (la propuesta de la sección 3) que recorra las pantallas prioritarias con barras de 16 y 48 dp.
12 Riesgo: medio, porque se toca mucho; hacerlo por lotes y revisar con capturas.
13 Esfuerzo: M
14 Dependencias: ninguna.
15 Prueba: la propuesta de la sección 3, aplicada también a `my_path_confession_entry` y a `plan_restart`.

### UI-10 · P3 · Mi camino en vertical compone el banner dos veces (el hueco de cabecera de AppPageLayout no se usa)
1 ID: UI-10 · 2 P3 (rendimiento y consistencia)
3 Pantalla: Mi camino (vertical)
4 Ruta: dock › Mi camino
5 Pasos: abrir Mi camino en vertical.
6 Esperado: el `header` de `AppPageLayout` se coloca con `headerItem()` (es su contrato, como en Primeros viernes).
7 Observado (estático): `content = { _ -> LazyColumn { item("header") { AppHeroHeader(...) } … } }`. La lambda `headerItem` no se usa, así que el marcador nunca se mide y el panel, que también compone un `AppHeroHeader` con `LocalHeaderPoster = true`, se compone y se mide pero nunca se coloca. Resultado: dos banners compuestos, y el banner visible no recibe `LocalHeaderPoster = true`.
8 Evidencia: `MyPathScreen.kt:269-282`; `AppComponents.kt:561-566` y `:579-583` (el panel solo se coloca si `marker` es finito).
9 Archivo: MyPathScreen.kt:269-282
10 Causa: la migración a `AppPageLayout` quedó a medias.
11 Solución: `content = { header -> LazyColumn { item("header") { header() } … } }`.
12 Riesgo: bajo; revisar la captura de Mi camino. 13 Esfuerzo: S. 14 Dependencias: ninguna.
15 Prueba: `onAllNodesWithTag("my_path_title", useUnmergedTree = true)` debe devolver exactamente 1 nodo colocado.

### UI-11 · P3 · La tarjeta de Mi oratorio cambia de alto al terminar de decodificar la imagen (arranque en frío, letra grande)
1 ID: UI-11 · 2 P3
3 Pantalla: Mi camino › tarjeta «Mi oratorio»
4 Ruta: arranque en frío › Mi camino
5 Pasos: con letra grande (`appLargeText()`), abrir Mi camino tras matar el proceso.
6 Esperado: el alto de la tarjeta no cambia; la imagen aparece con un fundido o con un hueco reservado.
7 Observado (estático): `rememberAssetBitmap` devuelve null hasta que termina la decodificación en IO. En modo de letra grande, la franja de imagen de 72 dp solo se compone `if (bitmap != null)`, así que la tarjeta crece 72 dp y empuja «Secciones» y «Confesión» (salto de layout). Con letra normal, la imagen va en `matchParentSize` y no hay salto, solo aparece de golpe. En caliente se lee de la caché en el primer fotograma: PASS.
8 Evidencia: `MoreScreen.kt:475` (`rememberAssetBitmap(assetPath, 900)`); `MoreScreen.kt:~493-505` (`if (bitmap != null) { Box(Modifier.fillMaxWidth().height(72.dp)) …`); `LumenFoundation.kt:645-680`. V03 ya reconoce que la prueba visual «precarga la imagen local para evitar fotografiar la tarjeta antes de terminar su decodificación».
9 Archivo: MoreScreen.kt (StudyCard, rama de letra grande)
10 Causa: el hueco depende de que haya imagen.
11 Solución: reservar siempre la franja de 72 dp cuando `assetPath != null`, con fondo `mist`, y fundir la imagen al llegar.
12 Riesgo: bajo. 13 Esfuerzo: S. 14 Dependencias: ninguna.
15 Prueba: con `resetAssetImageCachesForTest()` y `fontScale = 2`, el alto de `nav_oratory_explore` es igual antes y después de `waitForIdle`.

### UI-12 · P3 · Dos toques rápidos en «Mi oratorio» abren dos actividades
1 ID: UI-12 · 2 P3
3 Pantalla: Mi camino › Mi oratorio
4 Ruta: Mi camino › tocar la tarjeta dos veces
5 Pasos: tocar dos veces seguidas la tarjeta.
6 Esperado: una sola instancia; Atrás vuelve a Mi camino.
7 Observado (estático): `startActivity(Intent(context, OratoryActivity::class.java))` sin `launchMode` ni `FLAG_ACTIVITY_SINGLE_TOP`, y `lumenPress` no tiene antirrebote. Pueden apilarse dos oratorios (dos WebViews, dos mezcladores de audio) y hacen falta dos Atrás.
8 Evidencia: `MoreScreen.kt:374-377`; `AndroidManifest.xml:58-62` (sin `launchMode`).
9 Archivo: MoreScreen.kt:374-377; AndroidManifest.xml:58-62
10 Causa: falta de protección ante un toque repetido.
11 Solución: `android:launchMode="singleTop"` en `OratoryActivity`, o `addFlags(FLAG_ACTIVITY_SINGLE_TOP or FLAG_ACTIVITY_REORDER_TO_FRONT)`.
12 Riesgo: bajo. 13 Esfuerzo: S. 14 Dependencias: ninguna.
15 Prueba: Robolectric con `ShadowApplication.getNextStartedActivity()` y dos clics; o en un teléfono, `adb shell dumpsys activity activities | grep OratoryActivity` → 1.

### UI-13 · P3 · «Mis ambientes» descarta en silencio el ambiente más antiguo al pasar de 24
1 ID: UI-13 · 2 P3
3 Pantalla: Mi oratorio › Mis ambientes · 4 Ruta: igual que UI-03
5 Pasos: guardar 25 ambientes con nombres distintos.
6 Esperado: avisar del límite (o desactivar Guardar) antes de borrar nada.
7 Observado (estático): `next.ambiences = next.ambiences.slice(0, 24)` tras un `unshift`: el más antiguo desaparece sin aviso; `clean()` también recorta a 24.
8 Evidencia: `model.js:98`, `model.js:42`.
9 Archivo: model.js:42, 98 · 10 Causa: un límite que no se comunica.
11 Solución: con 24, `#ambSave` anuncia «Has llegado a 24 ambientes; borra uno para guardar otro» y no guarda.
12 Riesgo: bajo · 13 S · 14 — · 15 Una comprobación en check_oratory_dom.js con 25 guardados.

### UI-14 · P3 · HARDWARE REQUIRED · El transporte del Rosario y de las coronillas queda casi pegado al área de gestos
1 ID: UI-14 · 2 P3
3 Pantalla: Rosario, Coronilla de la Divina Misericordia, otras coronillas (vertical)
4 Ruta: Orar › Rosario
5 Pasos: con navegación por gestos, pulsar «Siguiente» con el pulgar en la parte baja.
6 Esperado: los controles de 48 a 64 dp quedan por encima del área de gestos, con una separación para el dedo (V03 plan 1: «más una separación para el dedo»; §5.2 lo pide para el dock).
7 Observado (cálculo): el dock está oculto, así que `insets.bottom = navInset`. El transporte se coloca con `padding(bottom = navInset + 2 dp)` + 3 dp internos, y su base queda a nav + 5 dp: 21 dp con una barra de 16 dp, frente a una zona de gestos típica de 32 dp. Los 11 dp inferiores de los botones de 48 dp quedan dentro de la zona de gestos. Los toques llegan a la app, pero un deslizamiento corto puede iniciar el gesto de Inicio. AppSheet, en cambio, reserva 20 dp.
8 Evidencia: `RosaryScreen.kt:1389-1390` (`padding(bottom = … insets.calculateBottomPadding() + 2.dp)`), `RosaryScreen.kt:2221` (`vertical = 3.dp`); `LumenKit.kt:196` (dock oculto ⇒ `navInset`).
9 Archivo: RosaryScreen.kt:1389-1390
10 Causa: se usa `navigationBars` en lugar de `max(navigationBars, mandatorySystemGestures)`.
11 Solución: `bottom = max(nav, WindowInsets.mandatorySystemGestures.bottom) + 8.dp` en un helper `appBottomControlsInset()` compartido con AppReadingBar.
12 Riesgo: bajo (se pierden unos 10 dp de alto en el Rosario). 13 S · 14 UI-09
15 Prueba: HARDWARE REQUIRED en un teléfono con gestos; en CI, con el harness de 16 y 32 dp, `rosary_next.bottom <= root.bottom − 32 dp`.

### UI-15 · P3 · BackupSheet con el teclado abierto: la barra de navegación cuenta dos veces
1 ID: UI-15 · 2 P3
3 Pantalla: Ajustes › Copia de seguridad (campo de contraseña o nombre) · 4 Ruta: Explorar › Ajustes › Copia de seguridad
5 Pasos: abrir la hoja y enfocar un campo.
6 Esperado: el pie, justo sobre el teclado.
7 Observado (estático): `AppSheet(modifier = Modifier.imePadding())` suma el IME completo (que incluye la barra) y además `actionInset = nav + 20` en el pie: entre 48 y 68 dp de hueco sobre el teclado.
8 Evidencia: `backup/BackupSheet.kt:61`; `LumenExtras.kt:692-693, 718-720`.
9 Archivo: BackupSheet.kt:61 · 10 Causa: el IME se resolvió a mano fuera del componente.
11 Solución: lo arregla UI-02; después, quitar el `imePadding()` local.
12 Bajo · 13 S · 14 UI-02 · 15 Igual que UI-02.

---

## 2. Comprobación de los problemas conocidos de V02 y V03

| Problema conocido | Arreglo afirmado en 2.7.2 | Verificación | Resultado |
|---|---|---|---|
| Planes: «Marcar como leído» bajo el dock al seleccionar el día (V02) | «Continúan juntos Ver pendientes y Reajustar. Al elegir un día, la lista se desplaza hasta su contenido» (V03) | Inspección estática: la fila de dos botones existe (`ReadingPlansScreen.kt:370-376`) y `selectDay` hace `scrollToItem(dayIndex)`. Captura `V03/pending.png`: la acción queda por encima del dock. Prueba: `PlanReadingAccessTest:98-100` (`action.bottom <= dock.top`), pero **sin insets de navegación** (Robolectric da 0). | PARTIAL: arreglado para el caso de la captura; el título queda tapado (UI-06) y falta una prueba con barras de 16 y 48 dp (sección 3). |
| Misa en horizontal: solo se ve parte de la primera fila de lecturas (V02) | Columnas contiguas a ≥ 700 dp, y lecturas antes de la explicación por debajo de esa anchura | Inspección estática: la condición existe (`MassBeginnerGuide.kt:137`, `appIsLandscapePhone() && width >= 700.dp`). No se pudo renderizar. | PARTIAL (BLOCKED para la parte visual: no hay SDK). |
| Ambiente: parte del control anterior visible bajo la cabecera fija (V03) | Ninguno; se dejó como «detalle menor» | `#options header{position:sticky;top:-20px;background:#111e30;box-shadow…}` y `#options{scroll-padding-top:80px}`; en `V03/or272-380.png` se ve «Volumen» cortado bajo la cabecera, que es el desplazamiento normal con una cabecera opaca. | PASS con observación: no hay solapamiento real, porque la cabecera es opaca. Un velo degradado de 12 px bajo la cabecera evitaría ver media fila. |
| Mi oratorio: Listo y Guardar del mismo color; Guardar parcialmente visible (V02) | Listo en dorado relleno y Guardar con contorno; editor `sticky` | `#ok{background:#e5b85e}` frente a `#ambSave{background:none;color:#ecd197;border-color:#ecd19780}`; `#ambEditor{position:sticky;bottom:0}` | PASS (inspección estática). El teclado sigue pendiente (UI-04). |
| AppSheet: margen inferior en vertical (V03 plan 1) | `max(nav, gestos, safe, 24) + 20` | `LumenExtras.kt:690-693`; cálculo: 52 dp con gestos y 68 dp con 3 botones | PASS sin teclado; FAIL con teclado (UI-02). |

---

## 3. PROPUESTA DE PRUEBA: PlanActionClearsDockWithNavigationBarsTest

Renderiza Planes de lectura (prioritaria) en vertical, 360×640 dp, con insets **reales** de plataforma, como hace
`LandscapeInsetsHarness`, para una barra de 3 botones de 48 dp y una de gestos de 16 dp (con 32 dp de gestos). Comprueba
con los límites semánticos que «Marcar como leído» (`plan_mark_done`) queda entero por encima del dock (`bottom_nav_bar`)
y que el dock queda por encima de la barra de navegación. Usa tags que ya existen: `plan_card_catechism_year`,
`plan_catch_up`, `plan_view_pending`, `plan_mark_done`, `bottom_nav_bar`.

```kotlin
package com.example

import android.app.Application
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.AppDestination
import com.example.ui.MainApp
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** UI-09: the day's action of a pending plan day stays above the dock and the dock above the system bar, portrait. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-xhdpi")
class PlanActionClearsDockWithNavigationBarsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var db: SanctaFidesDatabase? = null
    private var repo: CatholicDataRepository? = null
    private var tts: LiturgicalTtsManager? = null
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle(); runBlocking { PersonalDataCommands.awaitIdle() }
        tts?.release(); repo?.close(); db?.close()
    }

    /** Same mechanism as LandscapeInsetsHarness.dispatch, with a bottom bar of [navDp] in portrait. */
    private fun dispatchPortrait(navDp: Int, gestureDp: Int) = compose.runOnUiThread {
        val activity = compose.activity
        val holder = Class.forName("androidx.compose.foundation.layout.WindowInsetsHolder")
        val companion = holder.getField("Companion").get(null)
        companion.javaClass.getMethod("setUseTestInsets", Boolean::class.javaPrimitiveType).invoke(companion, true)
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)
        val d = activity.resources.displayMetrics.density
        fun px(dp: Int) = (dp * d).toInt()
        val value = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, px(24), 0, 0))
            .setVisible(WindowInsetsCompat.Type.statusBars(), true)
            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, px(navDp)))
            .setVisible(WindowInsetsCompat.Type.navigationBars(), true)
            .setInsets(WindowInsetsCompat.Type.systemGestures(), Insets.of(px(32), 0, px(32), px(gestureDp)))
            .setInsets(WindowInsetsCompat.Type.mandatorySystemGestures(), Insets.of(0, 0, 0, px(gestureDp)))
            .build()
        fun apply(view: View) {
            if (view is AbstractComposeView || view === activity.window.decorView)
                ViewCompat.setOnApplyWindowInsetsListener(view) { _, _ -> value }
            ViewCompat.dispatchApplyWindowInsets(view, value)
            if (view is ViewGroup && view !is AbstractComposeView) for (i in 0 until view.childCount) apply(view.getChildAt(i))
        }
        apply(activity.window.decorView)
    }

    private fun check(navDp: Int, gestureDp: Int) {
        val store = UserPreferencesStore(app)
        runBlocking { store.setLanguage(AppLanguage.ES); store.restartPlan("catechism_year") }
        val repository = CatholicDataRepository(app).apply { setLanguage(AppLanguage.ES) }.also { repo = it }
        val today = repository.currentDate.value.toEpochDay()
        // Today is day 3; day 1 is read; day 2 is pending (as PlanReadingAccessTest).
        runBlocking { store.setPlanStart("catechism_year", today - 2); store.setPlanDayDone("catechism_year", 1, true) }
        val prefs = runBlocking { store.preferences.first() }
        val database = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { db = it }
        val narrator = LiturgicalTtsManager(app).also { tts = it }
        compose.setContent { SanctaFidesTheme(reduceMotion = true) { CompositionLocalProvider(LocalInspectionMode provides true) {
            MainApp(repository, database.dao(), narrator, store, prefs, initialDestination = AppDestination.PLANS)
        } } }
        dispatchPortrait(navDp, gestureDp)
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("plan_card_catechism_year").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("plan_card_catechism_year").performClick()
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("plan_catch_up", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("plan_view_pending").performClick()
        dispatchPortrait(navDp, gestureDp) // Robolectric may re-dispatch empty insets after navigation.
        compose.waitForIdle()

        val root = compose.onRoot().getBoundsInRoot()
        val dock = compose.onNodeWithTag("bottom_nav_bar", useUnmergedTree = true).getBoundsInRoot()
        val action = compose.onNodeWithTag("plan_mark_done", useUnmergedTree = true).assertIsDisplayed().getBoundsInRoot()
        val slack = 0.5.dp
        // The dock follows the real system bar: its capsule ends 10 dp above it (CATHOLIC1.md §5.2, LumenKit GlassDock).
        assertTrue("dock bottom ${dock.bottom} must clear the $navDp dp bar (root ${root.bottom})",
            dock.bottom <= root.bottom - navDp.dp + slack)
        assertTrue("dock should sit 10 dp above the bar", (root.bottom - navDp.dp - dock.bottom - 10.dp).value in -1f..1f)
        // The day's one action is wholly visible, above the dock and the system bar.
        assertTrue("action top ${action.top} on screen", action.top >= 0.dp)
        assertTrue("«Marcar como leído» bottom ${action.bottom} must be above the dock top ${dock.top} (nav $navDp dp)",
            action.bottom <= dock.top + slack)
    }

    @Test fun threeButtonBar48dp() = check(navDp = 48, gestureDp = 48)

    @Test fun gestureBar16dp() = check(navDp = 16, gestureDp = 32)
}
```

Nota: `assertIsDisplayed()` y los límites en la raíz no ven el velo opaco de 24 dp que hay sobre el dock (UI-09). Si el
dueño quiere exigir que la acción quede fuera del velo, la última comprobación pasaría a
`action.bottom <= dock.top - 30.dp` (los 6 dp de relleno superior de la caja del dock más los 24 dp del velo).

---

## 4. Comprobaciones

| Área | Comprobación | Método | Resultado | Evidencia |
|---|---|---|---|---|
| Márgenes | El dock aplica la barra de navegación real (`navigationBarsPadding`) | inspección estática | PASS | LumenKit.kt:467 |
| Márgenes | `dockInset` se publica antes de componer el contenido (primer fotograma correcto) | inspección estática | PASS | LumenKit.kt:196-197 |
| Márgenes | La franja de gesto bajo el dock es opaca (no se ve texto tras la barra de gestos) | inspección estática | PASS | LumenKit.kt:305-308 |
| Márgenes | La píldora del dock queda por encima del área de gestos (32 dp) | cálculo | PASS (≤ 1 dp de solape del área de toque con una barra de 16 dp; los toques llegan igual) | sección 0 |
| Márgenes | Pantalla normal frente a `AppEdgeToEdge`: no hay doble relleno en Planes, Búsqueda, Santos, Catecismo ni Confesión sin teclado | inspección estática | PASS | MainApp.kt:790-791; ReadingPlansScreen.kt:141, 221 |
| Márgenes | AppSheet vertical sin teclado: final y pie a 52 o 68 dp | cálculo | PASS | LumenExtras.kt:690-693 |
| Márgenes | AppSheet compacto en horizontal: gestos + teclado + 12 dp | inspección estática | PASS | LumenExtras.kt:645-647 |
| Márgenes | Mi camino, Ajustes y Catecismo terminan por encima del dock | cálculo | PASS (con 0 dp de aire sobre el velo, UI-09c) | MyPathScreen.kt:279; MoreScreen.kt:268 |
| Márgenes | Doctrina (101 preguntas) y Itinerarios: margen final ampliado (V03) | inspección estática | PASS | DoctrineAndHistoryScreen.kt:205; ScriptureStudyScreen.kt:189 |
| Márgenes | Diario: el editor usa `imePadding` y luego `navigationBarsPadding`, consumiendo bien los insets | inspección estática | PASS | SpiritualLifeScreen.kt:1106, 1166 |
| Márgenes | Lectores (Biblia, oración y novena en vertical) ocultan el dock y calculan su barra | inspección estática | PASS | BibleScreen.kt:1417; PrayersAndNovenasScreen.kt:1738 |
| Márgenes | Ajustes, Novenas y Diario (lista): revisión completa de cada último elemento | — | PARTIAL (solo se miró el `contentPadding`; no hubo render) | — |
| Mi camino | Orden: Hoy, Mi oratorio, Secciones (Diario, Tentaciones, Prácticas), Confesión aparte (§7) | inspección estática | PASS | MyPathScreen.kt:285-370 |
| Mi camino | Mi oratorio no se repite en Explorar (solo se usa en MyPath) | inspección estática | PASS | `grep OratoryCard(` → MyPathScreen.kt:223, 327 |
| Mi camino | En horizontal, Mi oratorio va en la columna izquierda bajo Hoy (§7) | inspección estática | PASS | MyPathScreen.kt:220-224 |
| Mi camino | Se conserva el estado (la lista dentro de `SaveableStateProvider` "MY_PATH:id") | inspección estática | PASS | MainApp.kt:775 |
| Mi camino | Volver del oratorio regresa a Mi camino (`finish`) | inspección estática | PASS | OratoryActivity.kt:184-188 |
| Mi camino | Imagen en caliente: caché en el primer fotograma | inspección estática | PASS | LumenFoundation.kt:653-680 |
| Oratorio | Idioma ES/EN/PT: llega por `language`; las cadenas `data-t` están traducidas (la prueba cubre PT y EN) | inspección estática | PASS | OratoryActivity.kt:107; check_oratory_dom.js:280, 289 |
| Oratorio | Encender y apagar la vela, humo, cinco tipos de vela | inspección estática + lectura de check_oratory_dom.js | PASS (la prueba solo cubre el tipo 3 de 5) | index.html `#kind`; dom.js:150-151, 214 |
| Oratorio | Fondos, santos, favoritos, desenfoque, oscuridad, brillo, encuadre | lectura de prueba | PASS | dom.js:155-197 |
| Oratorio | Sonido de vela y música independientes (4 combinaciones; cambiar uno no reinicia el otro) | lectura de prueba + audio.js | PASS | dom.js:199-215; audio.js:44-170 |
| Oratorio | Amplificador: interruptor independiente, no se guarda (no se auditó la parte interna) | lectura de prueba | PASS | dom.js:337-350 («voice» fuera de localStorage) |
| Oratorio | Temporizador y «Mantener pantalla encendida» (libre, temporizador, pausa, fin, apagar) | lectura de prueba + Activity | PASS | dom.js:243-257; OratoryActivity.kt:133, 207 |
| Oratorio | Guardar, restaurar y borrar ambientes (borrado en dos toques) y persistencia entre visitas | lectura de prueba | PASS con UI-03 y UI-13 | dom.js:218-232, 261 |
| Oratorio | Listo (oro relleno) frente a Guardar (contorno) | inspección estática | PASS | index.html `#ok` / `#ambSave` |
| Oratorio | Teclado al escribir el nombre del ambiente | inspección estática | PARTIAL / HARDWARE REQUIRED (UI-04) | — |
| Oratorio | La cobertura de tools/check_oratory_*.js no incluye teclado, tamaños de pantalla reales, colisión de nombres de ambiente ni el límite de 24 | lectura | PARTIAL | dom.js completo |
| Audio | Estrategia sin cortes: AudioBuffer con `loop = true` + fundido cruzado hacia las muestras previas al inicio del bucle (continuidad de muestra por construcción) | inspección estática + cálculo | PASS | audio.js:26-39 |
| Audio | Organ, drone y psalm: periodo exacto (residuo 0,000–0,001 al comparar x[off+P] con x[off]), salto en la unión ≈ paso mediano (0,0016 frente a 0,0021…) | ffmpeg + numpy | PASS | script temporal en /tmp (ffmpeg → f32le → numpy), borrado al terminar |
| Audio | Embers (textura de ruido, no periódica, residuo de 0,078): unión sin clic (salto 0,0012 frente a una mediana de 0,0011) y sin bajón de energía en el fundido (1,08) | ffmpeg + numpy | PASS | ídem |
| Audio | Vela (candle.mp3, 45,17 s, fundido de 1 s de igual potencia): salto 0,00003 frente a 0,00005; energía del fundido 1,44 × la de los 2 s anteriores (variación de contenido, no un hueco) | ffmpeg + numpy | PASS | ídem |
| Audio | Los MP3 tienen la etiqueta LAME/Info (retardo de 576 + relleno) y los desplazamientos de 2 s y la cola de 0,06 s quedan fuera del relleno del códec | ffprobe + análisis de cabecera | PASS | duraciones de 28,03/68,05/52,04/41,01 s ≥ offset + periodo |
| Audio | Cantos Opus (vidi 113,8 s, sicut 236,7 s): unión continua (salto ≤ 0,00001); 0,2 s de silencio al principio y 1,2–1,7 s al final = la «respiración» de 2 s intencionada del preparador, no un hueco del códec | ffmpeg + numpy + lectura de tools/prepare_oratory_chants.py:45-58 | PASS | — |
| Planes | Empezar, marcar, deshacer, progreso, pendientes, reajustar sin perder días leídos, día concreto, anterior y siguiente, reiniciar con confirmación | lectura de ReadingPlansUiTest + código | PASS | ReadingPlansUiTest.kt:73-163 |
| Planes | Persistencia al cerrar la app (DataStore `plan_start_*` y `plan_done_*`, codificación compacta y robusta) | inspección estática | PASS | UserPreferencesStore.kt:200-253; ReadingPlansCatalog.kt:128-151 |
| Planes | Lectura sin conexión de la Biblia y aviso de conexión del Catecismo («necesita conexión»); abrir una lectura no marca el día | lectura de PlanReadingAccessTest | PASS | PlanReadingAccessTest.kt:88-165 |
| Planes | Recuperación de un error de red en el visor del Catecismo (reintento sin perder el progreso) | lectura de prueba | PASS | PlanReadingAccessTest.kt:105-120 |
| Planes | Error de carga del catálogo con «Reintentar» | inspección estática | PASS | ReadingPlansScreen.kt:229-234 |
| Planes | «Hoy» vuelve al día de hoy | inspección estática | PASS (la ficha «Hoy» nunca aparece seleccionada; detalle menor) | ReadingPlansScreen.kt:487 |
| Planes | Acciones enteras por encima del dock con barras reales de 16 y 48 dp | — | BLOCKED (no hay SDK); prueba propuesta en la sección 3 | — |
| Planes | Volver en horizontal | inspección estática | FAIL (UI-07) | — |

**Recuento:** Comprobaciones: PASS 37 · FAIL 1 · PARTIAL 3 · BLOCKED 1 · HARDWARE REQUIRED 1 (la fila del teclado del oratorio). Hallazgos: 15. FAIL 12 (UI-01, 02, 03, 06, 07, 08, 09, 10, 11, 12, 13, 15). PARTIAL o HARDWARE REQUIRED 3 (UI-04, UI-05, UI-14). Problemas conocidos de V02 y V03 (sección 2): PASS 2 · PARTIAL 2 (uno de ellos BLOCKED en lo visual) · PASS sin teclado y FAIL con teclado 1. Total: PASS 39 · FAIL 13 · PARTIAL 7 · BLOCKED 2 · HARDWARE REQUIRED 3 (UI-04, UI-05, UI-14; UI-04 y UI-05 se cuentan también como PARTIAL).

Nota: esta revisión es técnica y de interfaz. No toca textos bíblicos, oraciones ni el Catecismo, y no es una revisión teológica.
