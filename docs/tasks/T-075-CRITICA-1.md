# T-075 · Crítica independiente (Estudio y vida interior)

Rama `origin/ext/T-075` @ 196adb6. Revisión de solo lectura: diff de `app`, el informe y las 54 capturas, todas vistas.

## Veredicto global: **APROBADO CON CAMBIOS**

Para integrar faltan:
- H1: `clearLabel`.
- M1: iconos fuera de su concepto.
- M3: Parroquias.
- M4: marcas del calendario.
- M5: filas pulsables.
- M7: semántica del calendario litúrgico.
- M8: textos.
- M6 y M9: capturas de horizontal y de lo que cambió.

## Comprobaciones

- **Alcance: OK.** Solo cambian los 15 archivos del encargo, más el informe y las capturas. No toca `ui/design`, `ui/theme`, `DoctrineOrders` ni archivos de otros agentes.
- **Contenido religioso: sin cambios.** No hay cambios en los datos: respuestas, guías, oraciones, Profundizar y fuentes siguen iguales. Solo cambian textos de interfaz. El aviso «depende de tu conferencia episcopal» sale del subtítulo, pero sigue en la nota de la hoja (`obligation_note`).
- **Tags: todos conservados.**
  - `habits_today_ring` pasa a ir por semántica.
  - `qa_deeper_synthesis` queda en la página; el resto de secciones de Profundizar están en la hoja.
  - Tags nuevos: `journey_progress`, `news_saved`, `qa_deeper_sheet`, `qa_deeper_close`, `reminder_time_*` y `practice_*`.
  - `QuestionDeeperUiTest` no se ha ejecutado tras pasar el contenido a la hoja. Basta esa clase sola.
- **Un oro por vista: OK.** El oro de Recordatorios pasa a «Permitir» cuando las notificaciones ya están concedidas. En Primeros pasos, el texto pasa a secundario.
- **Aviso de Noticias sin conexión: OK.** Los textos ES/EN/PT coinciden con el encargo y el aviso va sobre la lista. Hay pegas en L1.
- **Horizontal:** Recordatorios conserva su fila. Pero `TodayRing`, `JournalEmptyCard` y `MonthCalendar` se comparten con el horizontal y cambian (M6).

## H

1. **No se pasa `clearLabel` a `AppSearchBar`.** TalkBack dice «Clear» en ES y en PT. Lo exigía T-074-REVIEW §3.
   - Dónde: `ParishFinderScreen.kt:114` y `DoctrineQuestions.kt:187`.
   - Arreglo: `clearLabel = strings("Borrar","Clear","Limpar")` y `language.tr(...)`, más un `clearTag`.

## M

1. **Iconos fuera de su concepto (§6):**
   - **Tu primera Misa** usa `PILGRIMAGE` (calendario), aunque existe `MASS` («never a calendar»). `BeginnerJourneyScreen.kt:281`, captura `lista-de-pasos`.
   - **Los cismas** llevan `ORDERS` (columnas de «Órdenes»). Quitar el pozo o usar `HISTORY`. `DoctrineHistory.kt:242`.
   - **La entrada Fuentes** usa `MenuBook`, que es el glifo de Leer/Biblia. Pasar a `STUDY_DOCTRINE` o `CATECHISM`. `DoctrineQuestions.kt:413`.
2. **Parroquias redundante.** Captura `parroquias-dia`, de y≈520 a 830.
   - Se repite la misma idea cuatro veces: «Se abre en Google Maps», tres subtítulos «Abrir en Google Maps» y tres pozos `OpenInNew` iguales.
   - Arreglo: el pozo a la izquierda con el concepto (Misa → `MASS`, Confesiones → `CONFESSION`). `OpenInNew` de 16 dp como accesorio a la derecha. Quitar el subtítulo repetido.
   - Dónde: `ParishFinderScreen.kt:158-163`.
3. **Marcas del calendario.** El brief pide no depender del color. Captura `calendario-tentaciones-dia`, días 26–28 y 29.
   - Las marcas de recuento son puntos de 2 dp, casi invisibles.
   - Además tienen la misma forma que la marca de selección de 4 dp bajo el día.
   - Arreglo: marcas de 3–4 dp y la selección como barra de 12×2 dp o como anillo.
   - Dónde: `FidelityCalendar.kt:472`, y la selección en `:332`.
4. **Filas pulsables por `modifier = Modifier.lumenPress(...)` en `AppGroupedRow`.** Dónde: `NoticeSettings.kt:290` y `RemindersScreen.kt:708`.
   - El clic va antes del margen de `groupedItem`: el área táctil y el anillo de foco invaden los 20 dp de margen, fuera de la tarjeta.
   - Se pierde la etiqueta «Cambiar la hora del recordatorio».
   - Arreglo: `AppGroupedRow(onClick = ...)` (con `trailing` no sale chevron) y `semantics { onClick(label = …) }`.
5. **Horizontal en pausa («no lo rediseñes»).** Sin capturas en horizontal.
   - `TodayRing` pasa de 216 a 72 dp, en fila y con margen propio, dentro de la media columna del horizontal (`HabitsAndVirtuesScreen.kt:654`).
   - `JournalEmptyCard` y `MonthCalendar` también se usan en horizontal.
   - Arreglo: capturar el horizontal de Hábitos y de Vida espiritual. Si hace falta, quitar el margen horizontal en horizontal.
6. **Calendario litúrgico.** Dónde: `PilgrimageAndHabitsScreen.kt:381`.
   - La fila ya no fusiona su semántica: antes era una sola parada con la fecha primero, ahora son dos.
   - La fecha queda en un subtítulo de dos líneas, con «Color litúrgico: rojo» en todas las filas.
   - Arreglo: `Modifier.semantics(mergeDescendants = true)`. Subtítulo «lunes 30 nov · Fiesta». Dejar el color en la tarjeta de hoy y en el texto accesible.
7. **Textos.**
   - **Santuarios.** Ahora dice «Abrir en otra app de mapas» (`PilgrimageAndHabitsScreen.kt:566`). «otra» sugiere que la app tiene mapa propio, y no coincide con EN ni con PT. Cambiar a «Abrir en una app de mapas».
   - **Recordatorios.** Ahora dice «Toca la fila … añadirlo» (`RemindersScreen.kt:485`): no concuerda y es jerga. Volver a «Toca un recordatorio para cambiar la hora o añadirlo a tu calendario.», «Tap a reminder…» y «Toque num lembrete…».
8. **Faltan pruebas de lo que cambió.**
   - No hay captura de:
     - las filas con pozo de Doctrina (vicios y pecado);
     - Fuentes;
     - los cismas;
     - la lista de virtudes con escudo de Tentaciones;
     - el bloque Profundizar con «Leer más»;
     - la hoja de días de precepto;
     - EN, PT y el 130 %.
   - Noticias guardadas se capturó en la pantalla aislada, sin volver ni dock.

## L

1. **Noticias.**
   - La línea del aviso va 4 dp más adentro que la tarjeta (captura `noticias-guardadas`: x 29 frente a 24 px).
   - Con noticias guardadas no se puede reintentar.
   - La detección depende del texto de la excepción: un tiempo de espera se muestra como aviso genérico.
   - Un feed vacío sin noticias guardadas muestra «Comprueba tu conexión», que engaña.
   - Arreglo: alinear, añadir un enlace «Reintentar» y `liveRegion` polite.
2. **Filete vertical sin función en la tarjeta de hoy.** Era el acento litúrgico (`PilgrimageAndHabitsScreen.kt:320`). Quitarlo.
3. **`TwoSegments` invisible de día.** La pista es `groupedSurface` sobre una tarjeta blanca (`TemptationCalendar.kt:148`). Usar `sunken`.
4. **Diario vacío.** Hay un filete de más bajo la última sugerencia, y los filetes llegan al borde de la tarjeta (captura `diario-vacio`, y≈835). Usar posiciones de grupo, o no poner filete en la última.
5. **Pozos idénticos repetidos.** Decisión del dueño, porque el brief pedía pozos.
   - Casos: un icono de Historia en cada época, junto al punto de la cronología; 13 campanas en Recordatorios; un escudo en cada vicio; una iglesia en cada pecado.
   - Es decoración que se repite.
6. **`Icons.Outlined.*` sueltos en vez de `AppIcons.pair(slot)`** (el glifo es el mismo):
   - `HabitsAndVirtuesScreen.kt:1354`;
   - `NoticeSettings.kt:289`;
   - `RemindersScreen.kt:707`;
   - `PilgrimageAndHabitsScreen.kt:384, 454, 481, 519`;
   - `ParishFinderScreen.kt:130`.
7. **Icono por un atajo en la hoja de días de precepto.** Sale un calendario solo porque `subtitle == null` (`NoticeSettings.kt:289`). Pasar el icono de forma explícita.
8. **Mapas.** `setPackage("com.google.android.apps.maps")` (`ParishFinderScreen.kt:79`) manda a la web a quien usa otra app de mapas. Añadir un `geo:` genérico como paso intermedio.
9. **`journey_progress`.** Tiene `stateDescription` en un nodo que no recibe foco y repite el antetítulo. Quitarlo o darle `contentDescription`.
10. **Anteriores a T-075, fuera de alcance.**
    - «Fuentes: Matthew 6:9–13 / John 1:35–39» en inglés en la interfaz ES.
    - En horizontal, «Tentaciones y victorias» llama a `onOpenConfession` (`SpiritualLifeScreen.kt:502`).
    - La fila elegida de «El camino», de noche, tiene un velo oliváceo (componente compartido).

## Veredicto por sección

| Sección | Veredicto | Pendiente |
|---|---|---|
| 1. Estudio | Aprobado con cambios | H1 (preguntas), M1 (cismas y Fuentes), M8, L1. Profundizar en hoja y aviso sin conexión, bien. |
| 2. Hábitos y Tentaciones | Aprobado con cambios | M3, M5, L3. Anillo de §5.9, segmento `brand` y plurales, bien. |
| 3. Vida interior | Aprobado | L4 |
| 4. Calendario y Parroquias | Cambios | H1 (Parroquias), M2, M6, M7, L2 |
| 5. Recordatorios y Avisos | Aprobado con cambios | M4, M7. Permisos y un solo oro, bien. |
| 6. Primeros pasos | Aprobado con cambios | M1 (Misa → `MASS`) |

---

# Ronda 2 · T-075b (`origin/ext/T-075b` @ 1c3fc24)

## Veredicto: **APROBADO CON CAMBIOS menores**

- No queda ningún H ni M abierto. Se puede integrar.
- Los L pendientes no bloquean.
- Revisión de solo lectura: diff y las 35 capturas nuevas, todas vistas.

## Capa compartida: `AppGroupedRow(clickLabel, supportingText)`

**Compatible hacia atrás.**
- Los parámetros nuevos tienen valor por defecto y van antes de `trailing`, así que la lambda final sigue funcionando.
- Los 14 usos existentes pasan argumentos con nombre.
- Con `clickLabel == null`, el tag sigue en la `Column`, como antes.

**El tag va en el nodo correcto.**
- Con `clickLabel`, el tag pasa a la `Row` pulsable, que es lo que necesitan `performClick` y TalkBack.
- Esto vale para `notice_row_*` y `reminder_time_*`.

**La etiqueta de clic está bien resuelta.**
- `semantics { onClick(label, action = null) }` va junto al `clickable` de `lumenPress`, en el mismo nodo. Es el patrón documentado: la etiqueta viene de `semantics` y la acción del `clickable`.
- Solo se aplica cuando `onClick != null`.

**Nota de forma.** Que el tag cambie de nodo según `clickLabel` no es obvio para quien use el componente. Más claro: el tag en la `Row` siempre que haya `onClick`, o un KDoc que lo explique. Es L.

**Norma de la capa.** El cambio toca `ui/design`, que el encargo dejaba fuera. Es aditivo y razonable, pero lo tiene que asumir el coordinador.

## Puntos M

| Punto | Estado | Comprobación |
|---|---|---|
| M1 | Resuelto | Misa → `MASS`, cismas → `HISTORY`, Fuentes → `STUDY_DOCTRINE`. Capturas `beginner-pasos`, `study-history-cismas` y `questions-fuentes`. |
| M2 | Resuelto | Pozo por destino (cáliz, iglesia, manos), externo de 16 dp a la derecha y sin subtítulo repetido. Capturas `parishes` ES, EN y PT al 130 %. |
| M3 | Resuelto | Marcas de 3,5 dp, legibles; la selección es una barra de 12 × 2. Captura `habits-virtues-marcas`. |
| M4 | Resuelto | `onClick` va dentro de la fila (sin invadir el margen), con `clickLabel` en ES, EN y PT. |
| M5 | Resuelto | Horizontal de Hábitos y de Vida espiritual capturado de Día y de Noche. Ver L-b. |
| M6 | Resuelto | `mergeDescendants` con la fecha completa primero; subtítulo «lunes 30 nov · Fiesta»; ayuno y Evangelio en `supportingText`. |
| M7 | Resuelto | «Abrir en una app de mapas» y «Toca un recordatorio…» en los tres idiomas. |
| M8 | Casi resuelto | Falta la hoja de precepto de Día (el generador agotó el tiempo; solo hay Noche). Noticias sigue aislada. |

## Puntos L

**Resueltos:**
- L2: filete fuera.
- L3: pista `sunken` visible.
- L4: sin filete bajo la última sugerencia.
- L6: iconos sueltos de mi lista.
- L7: icono explícito.
- L8: `geo:` genérico antes de la web.
- L9: `stateDescription` retirado.

**Pendientes, no bloquean:**
- **a. Noticias (L1), sin tocar.**
  - El aviso va 4 dp más adentro que la tarjeta.
  - Con noticias guardadas no se puede reintentar.
  - La detección depende del texto de la excepción.
  - Un feed vacío dice «Comprueba tu conexión».
- **b. Horizontal de Hábitos.**
  - «Ofrecimien / to del día» se corta a mitad de palabra en el panel de apoyo (captura `habits-virtues-horizontal-dia`, abajo a la izquierda).
  - «Hábitos de hoy» se repite: está en la cabecera del grupo y otra vez en la unidad del anillo.
  - Arreglo: en horizontal, quitar la cabecera o la unidad; y el título de `RuleRow` con `hyphens`/`softWrap` correcto o un ancho mínimo del panel.
- **c. Diario vacío.**
  - Las filas agrupadas meten 20 dp de margen dentro de la tarjeta: los pozos quedan en x≈70, frente a x≈48 de la ilustración, el título y el botón (captura `spiritual-life-dia`).
  - Arreglo: quitar el margen de `groupedItem` en este caso, o volver a `AppListRow` sin el último filete.
- **d. Placeholder de Parroquias en PT al 130 %.** Se corta en «ende…». Proponer «Cidade ou endereço».
- **e. Hoja de precepto.** La fila y el interruptor hacen lo mismo, así que TalkBack se detiene dos veces por día. Valdría con solo el interruptor, o con la fila como `toggleable`.
- **f. Fuera de alcance, ya anotado.** «Fuentes: John 1:35–39» en inglés en ES; `onOpenConfession` en «Tentaciones» en horizontal; pozos repetidos (decisión del dueño).
