# T-072 · Catholic1 lote B — informe progresivo

## 1. Inicio (`HomeScreen.kt`)

### Qué cambió

- El encabezado saluda ahora con `largeTitle` «¡Bienvenido!» y el subtítulo «Tu día con Dios»; la fecha queda solo en el antetítulo.
- Se añadieron, en este orden y antes de la tarjeta litúrgica: buscador (`home_search_row`) y cuatro accesos rápidos (`home_quick_catechism`, `home_quick_saints`, `home_quick_novenas`, `home_quick_confession`) con `AppGrid` + `AppCategoryTile`. Santos y Confesión abren ahora sus destinos reales mediante dos callbacks nuevos con valores por defecto.
- «Comienza aquí» subió justo después de los accesos y es la **única** acción dorada de la vista; la acción de la Misa se degradó a secundaria.
- «Hoy en la Iglesia» muestra ahora solo `Semana 34 do Tempo Comum`, sin repetir la fecha del antetítulo.
- «Mis prácticas» conserva el anillo y pasa a **una sola** fila «Abrir Mi camino»; se eliminaron el botón «Ver mis prácticas» y la fila «Tentaciones y victorias» duplicadas.
- Se eliminó la rejilla «Explorar la fe», que repetía Catecismo/Santos/Explorar del dock y de los accesos rápidos.
- Se conservaron las etiquetas de test existentes de las piezas que siguen en pantalla.

### Crítica (autocrítica con evidencia, no sub-agente)

La cuota del modelo libre impidió lanzar un crítico independiente; se revisó con `vision_analyze` sobre las capturas reales del teléfono a 130 % y con lectura de código (`file:line`). Hallazgos corregidos antes de entregar:

1. El icono de Santos era de iglesia, no de persona: se cambió a `Icons.Outlined.Person` (evidencia: captura `home-dia.png`, segunda fila de accesos).
2. Los accesos rápidos de Santos y Confesión abrían hubs genéricos: se cablearon a `AppDestination.SAINTS` y `AppDestination.CONFESSION`.
3. El botón dorado de la Misa competía con «Comienza aquí»: se degradó a secundario; queda `AppPrimaryCapsule(` una sola vez en el fichero.

Sin defectos abiertos en los ejes revisados: un solo oro, sin fecha duplicada, jerarquía clara, filas ≥52 dp y texto legible a 130 %.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/home/antes/` y `docs/tasks/T-072-shots/home/despues/`, Día y Noche (más una segunda captura tras desplazar).
- Teléfono: motorola edge 60, Android 17, 1220×2712, fuente A++ (130 %).
- Compilación: `BUILD SUCCESSFUL in 3m 37s` con el overlay Hermes Preview. **Tests no ejecutados**, según la regla 11.
- Commit base compilado: `7f4b78c0`.

### Peticiones para la capa compartida

Ninguna. Todos los cambios caben en `HomeScreen.kt` y en el cableado de `MainApp.kt`.

## 2. Mi camino (`MyPathScreen.kt`)

### Qué cambió

- La tarjeta de «Hoy en mi camino» es ahora una tarjeta destacada con anillo de progreso, título «Hábitos» y una sola fila «Abrir Mi camino»; conserva el tag `my_path_today_habits` y `my_path_today_habits_card`.
- El grupo de secciones (Diario, Tentaciones y victorias, Prácticas) y la entrada independiente de Confesión quedan intactos, con sus tags.
- Solo rama vertical; el panel `AppPageLayout` de `LandscapePhone` no se tocó.

### Crítica

Hallazgo corregido: la primera versión de la tarjeta repetía el encabezado «Hoje no meu caminho» dentro de la tarjeta, justo debajo del encabezado de sección. Se sustituyó por «Hábitos», que es el contenido de la tarjeta. Evidencia: dump de UI a 130 % mostró dos nodos con el mismo texto antes del arreglo y uno después.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/mypath/antes/` y `docs/tasks/T-072-shots/mypath/despues/`, Día y Noche.
- Compilación: `BUILD SUCCESSFUL in 4m 03s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

Ninguna.

## 3. Explorar y Ajustes (`MoreScreen.kt`)

### Qué cambió

- El contenido vertical pasa a: búsqueda, CTA «Empieza aquí», **Descubre** con rejilla 2×3 de seis destinos de estudio y un único grupo **Ajustes**.
- Se eliminaron el grupo duplicado de ajustes al principio, las tarjetas grandes de estudio y los grupos «Misa y comunidad», «Vida interior» y «Estudio» que repetían destinos del dock o de la rejilla.
- El grupo final de Ajustes incluye ahora los créditos de imágenes, con el mismo estilo de fila y pozo de icono.
- El CTA dorado de «Empieza aquí» sigue siendo el único de la vista; el horizontal no se tocó.

### Crítica

Revisión con capturas del teléfono a 130 % y dump de UI: la primera compilación no había incorporado el cambio (la APK instalada seguía mostrando «Missa e comunidade»). Se fuerza el reinicio de la app y se verifica que el árbol contiene `Descubra` con seis entradas y un solo `Ajustes`. Sin defectos abiertos.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/more/antes/` y `docs/tasks/T-072-shots/more/despues/`, Día y Noche.
- Compilación: `BUILD SUCCESSFUL in 4m 34s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

Ninguna.

## 4. Confesión (`ui/confession/ConfessionScreen.kt`)

### Qué cambió

- El aviso de privacidad vertical es ahora una tarjeta `surface.sunken` con título `headline`, cuerpo `body` y botón «Entendido»; conserva el tag `confession_privacy_notice`.
- «Terminar y borrar» pasó de botón principal dorado a secundario y abre un `AppConfirmDialog(destructive = true)` antes de borrar. El borrado sigue siendo el mismo `draft.clear()`: la lista y las notas continúan sin escribirse en disco.
- La rama horizontal y la persistencia no se tocaron.

### Crítica

Se revisaron las capturas del teléfono a 130 % y el código. Hallazgo: el botón destructivo no tiene un token propio en la capa compartida (solo `AppConfirmDialog` lo tiñe de rojo). La acción queda claramente marcada por el diálogo, pero se solicita un botón destructivo al wrapper. Sin otros defectos.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/confession/`, Día y Noche.
- Compilación: `BUILD SUCCESSFUL in 3m 19s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

- `AppDestructiveButton` (o parámetro `destructive` en `AppSecondaryButton`) con el rojo de iglesia del §5.6, para no depender del diálogo como única señal visual.

## 5. Búsqueda (`SearchScreen.kt`)

### Qué cambió

- Las filas de resultados llevan ahora `leadingIcon` según el tipo (Biblia/Catecismo/Referencia, oración/novena/devoción, santo, curso/plan, otros), de modo que cada resultado usa el pozo de icono compartido.
- El campo sigue siendo el `AppSearchBar` común y se conservan todos los tags de resultado y de grupo.

### Crítica

Sin defectos en las capturas a 130 %: campo en lo alto, grupos con título y filas con pozo visible, sin duplicados. No se encontró ninguna fila sin icono en los resultados visibles (`Deus`, 55 resultados).

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/search/`, Día y Noche.
- Compilación: `BUILD SUCCESSFUL in 2m 37s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

Ninguna.

## 6. Fichas (`SaintsScreen.kt`, `DevotionsExplorerScreen.kt`, `DoctrineOrders.kt`)

### Qué cambió

- Las tres fichas muestran ahora una imagen de contenido en tarjeta 4:5 con el crédito debajo en `footnote`.
- Se eliminaron los créditos duplicados que quedaban junto al banner o al final de la ficha; cada imagen tiene un solo crédito, bajo su tarjeta.
- El banner sigue siendo el común (`AppDetailHeader` / `ReaderPage`), y las secciones siguen en tarjetas con sus tags.

### Crítica

El primer render mostró dos veces «Imagem: Public domain · Wikimedia Commons» en la ficha de devoción. Se rastreó al crédito antiguo junto al banner y al nuevo crédito bajo la tarjeta; se eliminó el antiguo en las tres fichas. El segundo render muestra un solo crédito por imagen.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/details/{santo,devocion,orden}/`, Día y Noche (con segunda captura tras desplazar).
- Compilación: `BUILD SUCCESSFUL in 2m 40s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

Ninguna nueva además del botón destructivo de la sección 4.

## Cierre

Las 6 pantallas del lote B están entregadas con un push por pantalla. No se tocaron los archivos de T-071 (`RosaryScreen`, `ChapletUi`, `PrayersAndNovenasScreen`, `BibleScreen`, lector de `CatechismScreen`), `ui/design`, `ui/theme`, contenido religioso, `assets/`, `data/`, versiones, firma ni Room.

## Revisión de CatholicGPT (segunda entrega)

### Retirada inmediata de capturas sensibles

Las dos capturas `details/orden/orden-detalle-dia.png` y `orden-detalle-dia-2.png` del commit `de79ca53` mostraban el escritorio y las apps del teléfono de Jose. Se eliminaron del árbol y del historial con `git rm` + `git commit --amend` y se subió `ext/T-072` con `git push --force-with-lease`. `git log --all -- <ambas rutas>` devuelve vacío; el remoto tampoco las contiene.

### Hallazgos corregidos (un commit por bloque)

- `H1 + H3` (`f8f953aa`): se restauraron en Más los destinos Iglesia cerca de ti y Leer más (con `nav_parishes`, `nav_churches_news`, `nav_plans`, `nav_scripture_study`, `nav_saints`, `nav_confession`, `preferences_recovery_settings`) y las etiquetas estables (`home_gate_*`, `my_path_today`, `home_open_temptations`, `home_fidelity_open_habits`, créditos antiguos).
- `H2` (`23ebf333`): la semana litúrgica sale de `celebrationTitle` y `fastingRule`; feria/domingo muestran «Semana 34 · Regla…» y una solemnidad muestra su nombre completo, sin duplicar el tiempo.
- `H5 + M5` (`1a23a324`): tarjeta de Hábitos con padding lateral, clicable en toda su area, métrica correcta «0 de 12 hoy / 0 días seguidos», anillo de 72 dp y lista completa de planes y dos novenas con porcentaje; se quitó la fila repetida de Hábitos.
- `M1 + M2` (`d7e30916`): «Comienza aquí» solo existe en Inicio, se oculta al completar el recorrido (`JourneyChoice.completed`) y desaparece de Explorar; los dos «TextButton» usan `textSecondary` en vez del verde litúrgico.
- `M6` (`35b9ff47`): un icono por concepto (Catecismo/libro, Santos/persona, Novenas/rosario, Confesión/iglesia, Diario/editar, Tentaciones/escudo, etc.).
- `M7 + M8` (`1049223e`): se eliminó la tarjeta 4:5 de la ficha de orden, se conservo el emblema y su crédito clicable; se unificó el crédito de contenido, se tradujo «Dominio público», se alineó la imagen arriba y se quitó el botón «Todos os santos» duplicado.
- `M9` (`4fa1a179`): pestañas cortas «Sacramento», aviso con `AppCard` y «Entendido» terciario, etiquetas de repaso restauradas y acción final en rojo de error.

### Capturas rehechas

Se reinstaló el APK firmado de esta revisión y se tomaron de nuevo **todas** las capturas de `home/despues`, `mypath/despues`, `more/despues`, `confession`, `search` y `details/{santo,devocion,orden}` a 1220×2712, fuente 130 %, Día y Noche (modo oscuro de la app, no del sistema), con sus segundas capturas tras desplazar. Cada imagen se abrio y revisó con `vision_analyze` antes de incluirla; ninguna muestra el escritorio, el lanzador ni apps ajenas, y se añadió `orden-detalle-dia-3.png` para documentar el final de la ficha. Las capturas `home/antes` y `more/antes` se conservan como línea base.

### Verificación

- `:app:compileDebugKotlin` y el `assembleDebug` firmado con Hermes Preview terminaron en `BUILD SUCCESSFUL`.
- No se ejecutaron tests, según la regla 11 y la instrucción del encargo.

### Pendiente (no tocado)

- `M3` y `M4`: en espera de la decisión de Jose.
- Para la capa compartida: `AppNotice(sunken)`, botón destructivo con token propio, barra compacta opaca bajo la barra de estado y corrección de la compensación de dock en las fichas de santo/devoción/orden (`M10`, `M11`, `M12`).

## Revisión 2 (CatholicGPT, `ext/T-072` @ `3a42a35`)

Tras el aviso de Jose se hizo `git fetch origin` y `git merge origin/CatholicGPT` en `ext/T-072` (`02e9da3f`). Los conflictos de `MoreScreen` y `MyPathScreen` se resolvieron conservando la capa de T-073: iconos del kit, cabeceras y `AppCard(featured = true)`. Encima se reaplicaron los arreglos de T-072 que faltaban.

- **N1** (`4884ddc9`): los cuatro accesos rápidos vuelven a llenar su celda; solo queda el tag real `home_gate_catechism`, retirados `home_gate_saints`, `home_gate_novenas` y `home_gate_confession`.
- **N2** (`ca1e0d13`): Explorar muestra una fila «Primeros pasos» con `nav_beginner` dentro de `explore_start_here` cuando Inicio ya no muestra «Comienza aquí» (`journey.completed`). Sin oro.
- **M3** (`4767398e`): «Liturgia del día» es una fila dentro de «Hoy en la Iglesia» con `daily_mass_card`; desapareció la tarjeta grande que seguía a «Mis prácticas».
- **M4** (`06e9539a`): eliminada `home_search_row`; la búsqueda queda solo en la lupa del banner.
- **N3** (`ac6a838c`): `my_path_today_habits` en la tarjeta clicable, `my_path_today` y `my_path_today_highlight` en nodos distintos y `AppCard(onClick = …)`; la flecha de la ficha de santo vuelve a la lista y lleva `saint_detail_back`. Se retiran `home_gate_spiritual` y `home_gate_trivia` con su UI; los tests que los referencian deben actualizarse.
- **N4** (`6a903e49`): Santos = persona, Confesión = iglesia, Planes = calendario, Cursos = libro, Parroquias = ubicación, Calendario = evento; Catecismo usa el mismo libro en Inicio y Explorar; «María y Jesús» va en contorno. Santos y Confesión salieron de «Leer más».
- **N6** (`8915a74d`) y arreglo de import: la imagen de contenido de santo y devoción comparte el mismo tratamiento a sangre, recorte `TopCenter` y crédito debajo.
- **N7** (`162e26a0`): «Terminar y borrar» vuelve a `AppSecondaryButton`; el diálogo sigue marcando el peligro. «Entendido» se alinea con el texto.
- **L** (`534a5d8a`): `fifteenth` y `thirtieth` reconocidos en inglés; suprimido `seasonDetail` sin uso; «Mis prácticas» al 130 % muestra «de 12 hoy» y el subtítulo completo, sin «Hoy» aislado.

`:app:compileDebugKotlin` y el `assembleDebug` firmado con Hermes Preview terminaron en `BUILD SUCCESSFUL`. Sin tests (regla 11). Durante la resolución del merge se restauró además el grupo «Ajustes» de T-073 en Explorar (`3574a860`), que se había perdido en la rama anterior y dejaba sin acceso a Apariencia/Fuente/Idioma.

**Capturas que faltaban, ya tomadas y revisadas** (60 %, teléfono a 130 %, sin escritorio ni otras apps):

- `docs/tasks/T-072-shots/confession/confesion-lista-dia.png` — «Minha lista» con «Terminar e apagar» como botón secundario.
- `docs/tasks/T-072-shots/confession/confesion-dialogo-dia.png` — diálogo con «Apagar» en rojo.
- `docs/tasks/T-072-shots/more/despues/more-top-noche.png` — parte alta de Explorar en modo noche, con barra compacta y dock legibles.

## Revisión 3 (crítico, 29-nov · `ext/T-072` @ `3574a86`)

Tras el aviso se hizo `git fetch origin` y un segundo merge de `origin/CatholicGPT` (`73fa91a0`), que trae la 2.0.2 y la revisión 3. Correcciones aplicadas:

- **A1** (`e83f1cd6`): el crédito de la ficha de santo sale del `Box` de la imagen, como en la devoción.
- **A2** (`a70ad9d5`): se borraron los `when`/`copy(icon = …)` de Inicio, Explorar y Búsqueda; todo usa `AppIcons.pair(slot)` con las ranuras de T-073 (Catecismo `CATECHISM`, Santos `SAINTS`, Primeros pasos `BEGINNER`, Planes `PLANS`, Cursos `SCRIPTURE_STUDY`, etc.). Queda sin efecto lo que este informe decía antes sobre «Catecismo/libro»: el libro es la ranura de Biblia.
- **A3** (`1dce9542`): vuelve `AppSeasonCard` con el punto del tiempo, accesible al calendario (`liturgical_calendar_widget`); debajo queda la fila «Liturgia del día» con la cita del Evangelio (`daily_mass_card`). Se eliminó la descarga de Vatican News y las variables muertas.
- **A4** (`33f63cb8`): Explorar queda Descubre › Leer más › Iglesia cerca de ti › Ajustes, con un solo grupo «Ajustes».
- **A5** (`6192f815`): «Hoy en mi camino» vuelve a la estructura de T-073, sin `onClick` en la tarjeta; `my_path_today_habits` está en la fila de Hábitos y desaparece `my_path_today_highlight`.
- **A6 + A7 + A8** (`2783ef0b`): el tag `saint_detail_back` pasa a la flecha del scaffold (`nav_back`) y los tests que lo usaban se actualizan; `thirtieth` devuelve 30; «Terminar y borrar» usa `AppSecondaryButton(destructive = true)`.
- **N5** (`6ae8f7ef`): la ficha de santo declara `AppEdgeToEdge()` para que el banner arranque bajo la barra y no bajo una franja marfil adicional. Queda pendiente de confirmación visual con el teléfono.

`:app:compileDebugKotlin` terminó en `BUILD SUCCESSFUL in 8m 12s`. Sin tests (regla 11).

### Tests que hay que actualizar

`nav_saints` (SaintsScreenTest, TabletLayoutTest, TabletScreenshotTest), `nav_confession` (ConfessionInteractionTest, MyPathUiTest), `read_mass_full_button` (AppNavigationTest, HomePrayerPrioritiesTest), `daily_missal_error` (EmptyStatesTest, EmptyStatesScreenshotTest), `liturgical_calendar_widget` (HomePrayerPrioritiesTest; ahora abre el calendario), `daily_mass_card` (LandscapeParityTest, DevotionalPrioritiesScreenshotTest; ahora abre el Misal), `saint_detail_back` → `nav_back` (NarrationEntryPointsTest, SaintsLandscapeL5Test, SaintsScreenTest, TabletLayoutTest), además de `home_gate_spiritual` y `home_gate_trivia`.

### Capturas A9 (revisión 3), ya tomadas

Con el teléfono reconectado se instaló el APK firmado de `c3023d9f` y se tomaron, revisaron y subieron al 60 % (732×1627, fuente al 130 %, sin escritorio ni apps ajenas):

- `docs/tasks/T-072-shots/confession/confesion-lista-rev3-dia.png` — «Mi lista» con «Terminar y borrar» en rojo.
- `docs/tasks/T-072-shots/confession/confesion-dialogo-rev3-dia.png` — diálogo con «Borrar» en rojo.
- `docs/tasks/T-072-shots/more/despues/explorar-top-rev3-noche.png` — Explorar de Noche, barra compacta y dock legibles.
- `docs/tasks/T-072-shots/home/despues/inicio-rev3-dia.png` — Inicio con tarjeta del tiempo y accesos del kit.
- `docs/tasks/T-072-shots/mypath/despues/mi-camino-rev3-dia.png` — tarjeta destacada sin clics anidados.
- `docs/tasks/T-072-shots/details/santo/santo-rev3-dia-top.png` y `santo-rev3-dia-scroll.png` — N5 verificado: el banner empieza justo bajo la barra de estado, sin franja marfil adicional; el crédito queda fuera de la imagen.

`:app:assembleDebug` firmado con Hermes Preview: `BUILD SUCCESSFUL in 6m 19s`. Sin tests (regla 11).

## Revisión 5 (crítico, 30-nov · `ext/T-072b` @ `8890fbb`)

T-072b quedó aprobado e integrado en Catholic1 2.3.1. El coordinador corrigió al integrar la regla dominical (C4a) y el doble margen de «Liturgia del día» y «Primeros pasos» (C4b).

Trabajo de `ext/T-072c`, creada desde `origin/CatholicGPT` @ `0f1032b8` (2.4.0):

- **Imports muertos** (`16dddf9f`): retirados los 12 iconos y `heading` de `MoreScreen`, 4 de `SearchScreen`, 8 de `HomeScreen`, y `clickable`, `heading`, `AppProgressRing`, `LocalAppTextStyles` y el `AppCard` duplicado de `MyPathScreen`. La afirmación anterior de que ya se habían retirado era incorrecta; queda corregida aquí.
- **TabletLayoutTest** (`8fed1726`): restaurado `saints_screen.assertDoesNotExist()` antes del atrás del sistema.
- **C5** (`fc6f6fc2`): tocar el chip del último paso también marca el recorrido como completado, además del botón «Paso siguiente».

Pendiente de teléfono: instalar la última versión de Releases con `adb install -r` y capturar en `ext/T-069` la ficha de santo, el diálogo de Confesión, Búsqueda con resultados y la marca sobre «Domingo» al desplazar. Sin tests largos: basta con compilar.