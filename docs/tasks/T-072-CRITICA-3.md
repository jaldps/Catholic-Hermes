# Crítico · T-072, ronda 3 (fork/ext/T-072 @ 3574a86, sobre la base 02e9da3 con T-073)

Nota: el modo plan está activo, así que este informe solo se pudo escribir aquí y no en `scratchpad/critic-t072-r3.md`. Además, por error volqué una copia de solo lectura de `AppComponents.kt` en `scratchpad/AppComponents_base.kt`; se puede borrar.

## Veredicto: **CAMBIOS (acotados)**

No hay capturas nuevas. Los 39 PNG de `t072r/…/T-072-shots` son idénticos, md5 a md5, a los de la ronda 2, y Hermes lo admite porque el teléfono se desconectó. Por eso todo lo que sigue se ha comprobado **solo en el código**. N1, M3, N5 y N6 no tienen evidencia visual.

## Punto por punto

| | Estado | Evidencia |
|---|---|---|
| **N1** mosaicos | ✓ en código | `HomeScreen.kt` (bloque `home_quick_access`): solo Catecismo va dentro de `Box(m.testTag("home_gate_catechism"))` con `fillMaxSize()`; el resto recibe `m`. Ya no quedan tags inventados. Falta la captura |
| **N2** Primeros pasos | ✓ | `MainApp` pasa `showBeginner = journey.completed`. Explorar muestra la fila con `nav_beginner` dentro de `explore_start_here`, sin oro, en vertical y en horizontal. El icono está mal (N4) |
| **M3** liturgia como fila | ✓ en forma, con pérdidas | Ver A3 |
| **M4** sin `home_search_row` | ✓ | Solo queda `global_search_button` |
| **N3** tags | Parcial | `my_path_today`, `my_path_today_highlight` y `my_path_today_habits` van en nodos distintos, bien. Pero `saint_detail_back` está en el marco de la cabecera y no en la flecha (A6), y hay clics anidados (A5) |
| **N4** iconos | **Regresión frente a T-073** | Ver A2 |
| **N5** cabecera doble del santo | **No atendido** | El REPORT no lo menciona y el diff de `SaintsScreen` no toca el contenedor. Sin captura |
| **N6** imagen única | **Roto en el santo** | Ver A1 |
| **N7** Confesión | Casi | `AppSecondaryButton` sin `material3.Button` ni `Color.White`, pero **sin** `destructive = true`, y el kit ya lo tiene (`AppComponents.kt:176`). «Entendido» sigue siendo un `TextButton` crudo con `offset(-8.dp)`; es aceptable, porque el kit no tiene botón de texto |
| **Capturas de Confesión y de Explorar de noche** | **Faltan** | |
| **T-073 no revertido** | Casi | Se conservan `AppCard(featured)`, las cabeceras, el grupo Ajustes con Créditos y Licencias, los iconos por ranura en Mi camino y la vista horizontal (`settings + information`). Pero en Inicio, Explorar y Búsqueda los iconos de las ranuras de T-073 se pisan con iconos sueltos (A2) |

## Hallazgos

### Para integrar

**A1 (H). En la ficha de santo, el crédito sale encima del cuadro.**
- **Dónde:** `SaintsScreen.kt`, en `content_image`. El `Spacer` y el `Text` del crédito están **dentro** del `Box(...clip(card))`. Un `Box` apila sus hijos, así que el crédito se pinta arriba a la izquierda, sobre la pintura, y además queda recortado.
- **Comparación:** en la devoción el crédito va fuera del `Box` y está bien.
- **Arreglo:** cerrar el `Box` tras `AsyncImage` y poner el crédito debajo, con `padding(horizontal = gutter)`, igual que en `DevotionsExplorerScreen`.

**A2 (M+). Los iconos pisan las ranuras de T-073 y repiten conceptos (§6).**
- **Inicio:**
  - Catecismo = `MenuBook`, que en T-073 es la ranura **BIBLE**, el icono de Leer. T-073 le da `School`.
  - Santos = `Person`, cuando T-073 tiene el halo propio.
- **Explorar, Descubre:** seis iconos fijados a mano en lugar de las ranuras:
  - Catecismo `MenuBook`, otra vez el de Leer;
  - Doctrina `LibraryBooks`, **el mismo** que Cursos bíblicos en «Leer más», en la misma pantalla;
  - Historia `HistoryEdu`, Preguntas `Quiz` y Órdenes `Groups`, distintos de T-073.
- **Explorar, otros grupos:**
  - Calendario = `Event` y Planes = `CalendarMonth`: Planes se queda con el icono del Calendario.
  - Primeros pasos = rosario, que choca con Novenas. T-073 tiene la ranura `BEGINNER` (bombilla).
- **Búsqueda:** Santo `Person`, Plan `CalendarMonth` y Curso `LibraryBooks`.
- **Arreglo:** borrar todos los `when`/`copy(icon = …)` y usar `AppIcons.pair(slot)`, con las ranuras CATECHISM, SAINTS, ROSARY, CONFESSION, PLANS, PARISH, PILGRIMAGE y BEGINNER, y la de cada destino de estudio.
  - El REPORT afirma que «Catecismo usa el mismo libro en Inicio y Explorar». Lo hizo coherente, pero con el icono equivocado.

**A3 (M). Al pasar la liturgia a fila se perdió el día litúrgico y queda código muerto.**
- Se quitó `AppSeasonCard`: el nombre del tiempo y el punto de color litúrgico ya no aparecen en Inicio.
  - En feria el subtítulo es solo «Semana 1»: desde hoy, en Adviento, Inicio no dice «Adviento» en ningún sitio.
  - §7 Inicio 5 pide «fecha con el punto litúrgico, celebración **y** Liturgia del día como fila».
- El acceso al calendario desde Inicio también se perdió (`onNavigateToPilgrimage` ya no se usa).
- `liturgical_calendar_widget` ahora envuelve una fila que abre el Misal, no el calendario.
- Inicio **sigue descargando** las lecturas de Vatican News (`produceState`, :253-265) y calculando `gospelPreview`, `meditation`, `resumeReading` y `listeningToGospel` sin mostrarlos. Es una petición de red inútil en cada visita.
- **Arreglo:**
  - volver a poner la tarjeta del tiempo litúrgico (`AppSeasonCard` → calendario, con su tag);
  - debajo, la fila «Liturgia del día» con `daily_mass_card` y, como subtítulo, la cita del Evangelio, para no perder la referencia de lectura;
  - borrar la descarga y las variables muertas.

**A4 (M). Explorar: «Leer más» queda entre dos «Ajustes».**
- El orden resultante es Descubre › Iglesia cerca de ti › **Ajustes** › Leer más › **Ajustes** (`MoreScreen.kt`, `settings_first` antes de `read_more`).
- **Arreglo:** Descubre › Leer más › Iglesia cerca de ti › Ajustes.
- Que haya dos cabeceras «Ajustes» viene de T-073 (`settings_first` + `settings`). Es una decisión del coordinador: fundirlas o llamar a la segunda «Información».

**A5 (M). Mi camino: clics anidados.**
- `AppCard(onClick → Hábitos)` contiene filas con su propio `onClick`, incluidos los planes y las novenas.
- Al tocar el margen alrededor de una novena se abren los Hábitos, y TalkBack ofrece dos destinos superpuestos.
- **Arreglo:** volver a la estructura de T-073, sin `onClick` en la tarjeta y con `my_path_today_habits` en la fila de Hábitos, como estaba en la base. Basta con el `Box` externo para `my_path_today`. `my_path_today_highlight` es un tag de Hermes y sobra.

**A6 (M). `saint_detail_back` está en el nodo equivocado.**
- Está en el `modifier` de `AppDetailHeader`, es decir, en el marco entero, no en la flecha.
- `AppBackHandler(onBack)` está bien: la flecha del scaffold vuelve a la lista. Pero los 4 tests que hacen clic en `saint_detail_back` pulsarán el centro del banner y no pasará nada.
- **Arreglo:** que los tests usen el tag de la flecha del scaffold, o anotarlo en el REPORT. Lo que afirma el REPORT («la flecha lleva `saint_detail_back`») es falso.

**A7 (M). Semana en inglés: «thirtieth» da 21.**
- **Dónde:** `ordinalWeek`. «thirtieth» se añadió al final de la lista y queda en el índice 20, así que devuelve **21**.
- **Efecto:** la semana XXX del Tiempo Ordinario saldrá «Week 21».
- **Arreglo:** quitarlo de la lista y añadir `"thirtieth" -> 30` en el bloque de decenas.

**A8 (M). Confesión: `destructive = true` en «Terminar y borrar».**

**A9. Capturas.**
- Faltan las de Confesión (Mi lista › Terminar y borrar › diálogo) y la parte alta de Explorar de noche.
- Además hay que rehacer Inicio, Explorar, Mi camino y la ficha de santo, porque su maquetación cambió. Ahí se verán N1, A1, A3 y N5.

### Tests que el REPORT debe listar para actualizar

Ya no existen en vertical ni en tableta, o cambiaron de significado:
- `nav_saints`: SaintsScreenTest, TabletLayoutTest y TabletScreenshotTest;
- `nav_confession`: ConfessionInteractionTest y MyPathUiTest;
- `read_mass_full_button`: AppNavigationTest y HomePrayerPrioritiesTest;
- `daily_missal_error`: EmptyStatesTest y EmptyStatesScreenshotTest;
- `liturgical_calendar_widget`: HomePrayerPrioritiesTest; ahora abre el Misal;
- `daily_mass_card`: LandscapeParityTest y DevotionalPrioritiesScreenshotTest; ya no tiene el Evangelio;
- `saint_detail_back`: 4 tests (A6);
- `home_gate_spiritual` y `home_gate_trivia`: ya anotados.

### L (pulido)

- El REPORT conserva «con默认值 compatibles» en la línea 8, aunque la revisión pedía quitarlo.
- Parámetros de `HomeScreen` sin usar: `onNavigateToPilgrimage`, `onNavigateToChurches`, `onNavigateToShrines` y `onNavigateToQuiz`. También imports muertos.
- `liturgicalWeek(title, language)` no usa `language`.
- Se reconoce la ranking por texto traducido («Feria», «Weekday»…). Es frágil: mejor pasar el `CelebrationRank` del modelo.

## Lista corta para integrar

1. **A1:** crédito del santo fuera de la imagen.
2. **A2:** iconos solo con las ranuras de T-073.
3. **A3:** volver a poner la tarjeta del tiempo litúrgico, la cita como subtítulo de la fila y fuera la descarga muerta.
4. **A4:** orden de Explorar.
5. **A5:** Mi camino sin clics anidados.
6. **A7:** «thirtieth».
7. **A8:** `destructive = true`.
8. **A6:** tag o tests del volver, y la lista de tests en el REPORT.
9. **A9:** capturas, incluida la verificación de N5.
