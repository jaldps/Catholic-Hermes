# Crítico · T-072, ronda 2

**Revisado:**
- `fork/ext/T-072` @ 3a42a35: el diff de 186967b y también el total contra 7f4b78c.
- `docs/tasks/T-072-REVIEW.md`, incluidas las decisiones del dueño.
- El apartado «Revisión de CatholicGPT (segunda entrega)» del REPORT.
- Las capturas de `t072b/.../T-072-shots/`, tomadas en el teléfono al 130 %.
- La lámina del arnés `t072_merge.png`, a 360 dp y 100 %.

## Veredicto: **CAMBIOS**

La mayor parte está bien resuelta: H1, H2, H5, M5, M7, la parte de copia de M9 y la limpieza de H4. Quedan dos cosas que bloquean:
- una **regresión visual** nueva en Inicio, los accesos rápidos rotos;
- un **destino que se pierde**: Primeros pasos.

Además, **M3 y M4 no están aplicadas**.

---

## Punto por punto

| | Estado | Evidencia |
|---|---|---|
| **H1** destinos | **Resuelto en lo pedido; hay una regresión nueva (N2)** | `MoreScreen.kt` monta los grupos «Iglesia cerca de ti» (Parroquias, Calendario y santuarios, Noticias) y «Leer más» (Cursos bíblicos, Planes, Santos, Confesión). `preferences_recovery_settings` ya está en `SettingsTags`. Capturas: `more/despues/more-dia-2.png` (y 790-1750) y `more-noche-2.png` |
| **H2** semana | **Resuelto** | Sin la regex de «Tiempo Ordinario». Se lee el rango de `rank`; en feria y domingo se usa `liturgicalWeek()`, y siempre `· fastingRule`. Adviento sale «Semana 1» y Cuaresma «Semana 2 · Abstinencia…», nunca con el tiempo equivocado. `home-dia-2.png`: «Tiempo Ordinario / Semana 34». Restos en L1 |
| **H3** tags | **Parcial** (N3) | Volvieron `home_open_temptations` (abre Tentaciones), `home_fidelity_open_habits` (en la fila), los `nav_*`, `saint_image_credit`, `devotion_image_credit`, `order_emblem_credit` y `my_path_today`. Faltan otros y hay tags inventados |
| **H4** capturas | **Resuelto en limpieza; falta una secuencia** | Ninguna versión de la rama contiene los PNG antiguos: busqué los tamaños 1 743 347 y 786 928 en 7f4b78c..3a42a35 y el resultado sale vacío. Las capturas nuevas no muestran ni escritorio ni lanzador. **Falta otra vez** la secuencia de Confesión, Mi lista › Terminar y borrar › diálogo, que la revisión exigía. `more-noche.png` y `-noche-2.png` son casi idénticas (las dos muestran Ajustes), así que no hay captura de noche de la parte de arriba |
| **H5** margen | **Resuelto** | `mypath/despues/mypath-dia.png`: la tarjeta va de x 42 a 858, alineada con los grupos |
| **M1** Comienza aquí | **Resuelto, con una regresión (N2)** | Ya solo sale en Inicio, con `!journey.completed`. El texto es único, «Comienza aquí» |
| **M2** botones de texto | **Aceptable** | Siguen siendo `material3.TextButton` crudos, ahora con `textSecondary`. El kit no tiene botón de texto: se acepta hasta T-073 |
| **M3** Liturgia en «Hoy en la Iglesia» | **No aplicada** | `daily_mass_card` sigue siendo una tarjeta grande después de `my_practices` (`HomeScreen.kt:522`). Hermes dice que esperaba la decisión, pero la decisión ya estaba en el REVIEW |
| **M4** quitar `home_search_row` | **No aplicada** | Sigue en `HomeScreen.kt:427-436`. El coordinador lo confirma en `t072_merge.png`, en los paneles 1 y 3, con la lupa del banner encima |
| **M5** Mi camino | **Resuelto** | Tarjeta clicable sin fila repetida, anillo de 72 dp con la cifra en `title1`, plural correcto, todos los planes y 2 novenas con «· N %», y sin el hueco doble. El fallo de tags está en N3 |
| **M6** iconos | **Parcial** (N4) | Bien en Descubre: Catecismo `School`, Doctrina `LibraryBooks`, Historia `HistoryEdu`, 101 preguntas `Quiz`, Órdenes `Groups`. También en Búsqueda y en Novenas (rosario), Confesión (iglesia), Diario (`EditNote`) y Tentaciones (escudo). El REPORT dice «Catecismo/escudo», y es falso: el código pone Catecismo = `School` en Explorar y `MenuBook` en Inicio |
| **M7** fichas | **Casi resuelto** | La orden ya no tiene la tarjeta 4:5 y conserva la placa y el crédito clicable. Los créditos vuelven a ser clicables con su tag antiguo. «Dominio público» está traducido. La devoción está bien (`devocion-detalle-dia.png`). Quedan dos tratamientos distintos (N6) |
| **M8** santo | **Mitad** | Se quitó «Todos los santos». **La cabecera doble sigue**, y ahora también de día (N5) |
| **M9** Confesión | **Copia resuelta; el botón destructivo no está bien** | «Sacramento» cabe (`confesion-dia.png` y 570-685). «Entendido» es un botón de texto. El aviso es un `AppCard`. El destructivo se hizo a mano (N7) |

---

## Hallazgos nuevos o abiertos

### H (bloquean)

**N1. Los accesos rápidos de Inicio salen con anchos distintos (regresión de f8f953a).** Lo confirmo.
- **Dónde:** `HomeScreen.kt:449-460`. Para colgar los tags «legacy», cada mosaico va dentro de `Box(m.testTag(…))` y llama a `AppCategoryTile` **sin modifier**, así que cada uno se encoge al ancho de su texto.
- **Evidencia:**
  - `t072_merge.png`, paneles 1 y 3: Santos estrecho, Catecismo y Confesión anchos, con huecos irregulares.
  - En el teléfono al 130 % es peor (`home/despues/home-dia.png`, y 848-1300): la rejilla de 4 queda como 2×2 descolgada, con mosaicos de 140-210 px dentro de celdas de 420.
- **Arreglo:** `AppCategoryTile(…, modifier = Modifier.fillMaxSize(), …)` dentro del `Box(m…)`, o mejor quitar el `Box`.
  - Los «legacy» `home_gate_saints`, `home_gate_novenas` y `home_gate_confession` **nunca existieron**; solo `home_gate_catechism` era real. Basta con conservar ese.

**N2. Primeros pasos se queda sin acceso.**
- **Por qué:**
  - Explorar perdió `explore_start_here` / `nav_beginner` en vertical y en horizontal, y `onOpenBeginner` ya no se usa (`MoreScreen.kt:142`).
  - Inicio oculta la tarjeta cuando `step >= 6`.
  - Con el perfil «practicante», `welcome(2, …)` pone `step = 6` **al instante**: la tarjeta desaparece sin haber dado un paso, y `AppDestination.BEGINNER` queda inaccesible.
- **Arreglo, que es lo que dice §7 Explorar 3 («solo si no está ya en Inicio»):** en Explorar, cuando `journey.completed`, una fila sin oro «Primeros pasos» con tag `nav_beginner`. El contenedor puede conservar `explore_start_here`, que usa `ExploreLandscapeL6Test`.

### M (antes de publicar)

**N3. Tags.**
- `my_path_today_habits` desaparece con la fila y lo usan 4 tests (AppNavigationTest, MyPathUiTest, MyPathScreenshotTest, MyPathTabScreenshotTest). Hay que ponerlo en la tarjeta clicable.
- `MyPathScreen.kt:206` encadena `.testTag("my_path_today").testTag("my_path_today_highlight")` en el mismo nodo. Solo uno de los dos es visible para los tests. Arreglo: un `Box` exterior con uno de ellos.
- `saint_detail_back` desaparece y lo usan 4 tests (SaintsScreenTest, TabletLayoutTest, SaintsLandscapeL5Test, NarrationEntryPointsTest).
  - Hay que confirmar que la flecha del banner vuelve a la **lista** (`state.showList()`) y no sale de Santos.
  - Después, mover el tag a esa flecha o actualizar los tests.
- `home_gate_spiritual` y `home_gate_trivia` (MyPathUiTest:210-216) se retiraron junto con su UI. Es correcto, pero el REPORT debe decirlo para que se actualicen los tests.
- `confession_review_item_` es un tag nuevo y `confession_selected_` pasó al modifier: hay que verificar que sigue en el nodo clicable.
- La tarjeta clicable usa `Modifier.clickable` en vez de `AppCard(onClick = …)`: no tiene feedback de pulsación del kit ni rol de botón.

**N4. Iconos (M6, resto).**
- En Explorar › «Leer más»:
  - Santos lleva `HistoryEdu`, **el mismo que Historia** en la misma pantalla.
  - Confesión lleva la vela (el icono de Orar).
  - Cursos bíblicos y Planes comparten el libro del dock de Leer (`more-dia-2.png`, y 1530-1740).
- «Iglesia cerca de ti»: Parroquias = iglesia, que choca con Confesión en Inicio, y Calendario = alfiler. §6 pide Parroquias `location_on` y Calendario `calendar_month`.
- El Catecismo de Inicio sigue en `MenuBook`; en Explorar es `School`.
- «María y Jesús» usa un corazón **relleno** entre iconos de contorno.
- **Arreglo:** dar `icon` en `moreSections` o en el `when` de Descubre: Santos `Person`, Confesión `Church`, Planes `CalendarMonth`, Cursos `LibraryBooks`, Parroquias `Place`, Calendario `CalendarMonth`… Hay que evitar el choque con Planes, quizá con `Event`. María y Jesús con `FavoriteBorder`.
- Tampoco tiene sentido Santos y Confesión bajo «Leer más»: quitarlos, porque ya están en Inicio, o llevarlos a otro grupo.

**N5. La ficha de santo sigue con la cabecera doble, ahora también de día.**
- **Evidencia:** `details/santo/santo-detalle-dia.png`, y 0-200. Hay una franja marfil con la flecha encima, el banner empujado a y 200-390 y aplastado, la Virgen diminuta y sin logotipo. La devoción y la orden están bien.
- **Causa:** está en `SaintsScreen.kt`, no en la capa compartida: algún contenedor de Santos añade su propia barra o margen encima del `AppDetailHeader`. Hermes lo apuntó como pendiente de la capa compartida.
- **Arreglo:** que el detalle de santo use el mismo contenedor que la devoción.

**N6. Dos tratamientos de imagen de contenido.**
- La devoción va a sangre, recortada, con `TopCenter`.
- El santo va **dentro** de un `AppCard` con relleno, con radios que no son concéntricos y **sin** `TopCenter` (`SaintsScreen.kt:318-325`).
- Hay que unificarlos con el modelo de la devoción.

**N7. Botón destructivo hecho a mano.**
- `ConfessionScreen.kt:225-232` usa `material3.Button` con `colorScheme.error` y `Color.White` literal. Rompe «nada de colores sueltos» y «usa los wrappers».
- El botón destructivo es de T-073. Mientras tanto, mejor `AppSecondaryButton` con el diálogo rojo, que ya marca el peligro, o esperar al wrapper.
- Además, «Entendido» queda sangrado unos 25 px respecto al texto, por el relleno interno del `TextButton` (`confesion-dia.png`, x 108 frente a 83).

### L (pulido)

- **L1. H2, restos:**
  - En `ordinalWeek` hay un `" fifteenth"` con espacio, y «thirtieth» no se reconoce. En inglés, la semana 15 y la 30 caen en el título completo y repiten el día.
  - Los domingos en español, «Domingo XXXII del Tiempo Ordinario», repiten el tiempo.
  - `seasonDetail` quedó sin uso y pasó a público. Su KDoc se quedó suelto encima de `liturgicalWeek` (`HomeScreen.kt:1178-1222`). Hay que borrarlo.
- **L2. Inicio, «Mis prácticas»:**
  - Al 130 % se lee «de 12» en grande y «Hoy» debajo, con mayúscula (`home-noche-2.png`, y 1460-1570).
  - La fila «Abrir Mi camino · Hábitos, diario y tentaciones» va seguida de «Tentaciones y victorias»: el subtítulo debería quitar «y tentaciones».
- **L3. REPORT:**
  - «Catecismo/escudo» es falso.
  - Dice que M3 y M4 están «en espera» cuando ya estaban decididas.
  - Dice «ninguna muestra… apps ajenas»: es cierto, pero faltan las capturas de borrado.
  - Hay que revisar si «默认值» sigue en el apartado 1.
- **L4.** Las búsquedas del teléfono y del arnés muestran el cursor verde litúrgico (`search/search-dia.png`). Es de la capa compartida, para T-073.

---

## Para integrar (lista corta)

1. **N1:** que los mosaicos llenen su celda; quitar los tags inventados.
2. **N2:** fila «Primeros pasos» en Explorar cuando `completed`.
3. **M3:** «Liturgia del día» como fila dentro de «Hoy en la Iglesia».
4. **M4:** quitar `home_search_row`.
5. **N3:** `my_path_today_habits` en la tarjeta, separar los dos tags, `saint_detail_back` (o actualizar los tests) y `AppCard(onClick)`.
6. **N5:** cabecera doble del santo.
7. **H4:** capturas de Confesión › lista › borrar › diálogo, y una captura de noche de la parte alta de Explorar.

N4, N6 y N7 pueden ir en el mismo commit o justo después, antes de publicar.
