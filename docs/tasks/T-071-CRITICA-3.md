# Crítica T-071b (Chaty) · `fork/ext/T-071b` @ 12e3658

**Veredicto: APROBADO CON CAMBIOS.** Se puede integrar con M1 y M2 resueltos. M3 es una decisión del coordinador. T-071 no se cierra todavía: falta el lector de **Noche** (punto 6), del que solo existe el fixture `t071night`.

## Revisión 2, puntos 1–6
1. **Básicas:** ✓. Cruz latina de 1,75 dp en el mosaico y en la categoría. Se distingue bien de las manos del dock (captura `revision-2/orar`).
2. **Enlaces:** ✓. Miden 48 dp, usan Medium como el antetítulo y dejan 8 dp antes del segmentado. El cambio de 44 a 48 dp en el antetítulo va en un commit aparte «Shared fix», y solo lo usa el Rosario.
3. **Accesibilidad:** ✓.
   - Guía usa `Role.Switch` y `ToggleableState`, sin «Expandido».
   - Opciones dice «del rosario» o «de la coronilla».
   - «Cambiar misterios» se pasa con `onClick(label, action = null)`; la acción la conserva el `clickable`.
4. **Capturas:** ✓. Hay Siete Dolores compacto con crédito, crédito del Rosario, último paso 85/85 y 320 dp al 130 %.
5. **Menores:** ✓. 8 dp sobre el transporte, anillo nocturno de 1,75 dp y la etiqueta.
6. **Lectores:** Oración y Día de novena ✓ con `AppReadingBar`, con un único oro en Escuchar y el tercer hueco libre para T-076. **Falta Noche.**

## Comprobaciones generales
- **Textos religiosos intactos:** ✓. No se toca `assets/` ni `data/`; los cambios son solo de presentación (℣/℟ en `accent` al pintar).
- **testTags:** ✓. No se elimina ninguno.
  - `share_prayer_*`, `play_prayer_audio_*`, `prayer_text_settings`, `novena_listen_button`, `novena_text_settings` y `complete_novena_day_button` se conservan. Cada uno aparece una vez por orientación.
  - Se añade `rosary_image_credit`.
- **Un oro por vista:** ✓.
  - En los lectores, solo Escuchar.
  - El día activo de la novena va en `brand`.
  - «Completar día» pasa a contorno.
- **Brief §4:**
  - Banner de detalle y `title1`: ✓.
  - Hoja `AppCard` opaca en serif con `appReadingMeasure`: ✓. En el teléfono salen unos 43–45 caracteres por línea, que es lo correcto porque manda el ancho.
  - La imagen de contenido va en una tarjeta: ✓.

## Cambios

**M1 · Regresión de alineación (ambas orientaciones).** `horizontalAlignment = Alignment.CenterHorizontally` en la LazyColumn de `NovenaDayView` centra cada elemento que no ocupa todo el ancho:
- el `theme` (`title2`), con 72 días en los assets que lo tienen, por ejemplo novenas/266 «¡Alégrate, María!»;
- el bloque «Revisión pastoral pendiente».

Arreglo: quitar el alineado de la lista y centrar solo las hojas con `Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) { AppCard(...) }`. Si se mantiene el alineado, añadir `.fillMaxWidth()` al `Text(theme)` y a la `Column` pastoral. Lo ideal es acotar tema, intención, selector y botones a `widthIn(max = sheetWidth)`, para que en una tablet vertical compartan columna con la hoja. Revisar lo mismo en `PrayerDetailView`.

**M2 · Faltan evidencias del final del día de novena.** Faltan:
- «Completar día» en contorno;
- Compartir;
- la tarjeta 16:9;
- el estado rezado, con «Deshacer día»;
- un día con tema, meditación e intención.

Hay que capturarlos con un viewport alto (por ejemplo 411×1600, como en Orar) o con `performScrollToIndex` en `novena_day_reader`, en lugar de `performScrollToNode`, que bloqueó el worker. Usar la novena 266 o cualquiera con tema.

**M3 · Dock incoherente (decisión del coordinador).** El lector de oración mantiene el dock bajo la `AppReadingBar`: son dos píldoras apiladas, unos 150 dp. Novena, Biblia y Catecismo lo ocultan con `AppHideTabBar`. La razón es `RetainedNavigationTest`. Recomiendo ocultarlo como en el resto de lectores y adaptar ese test, o dejar documentada la excepción.

**L**
1. **Novena «Día 1» / «de 9»:** la meta suelta lee mal. Mejor `title = "Día 1 de 9"`, como «Década 1 de 5» del Rosario, y `meta = "Rezado"` solo cuando lo esté.
2. **Compartir** está en la barra (`start`) en Oración, pero es una cápsula al final en Novena. Unificar: en Novena, pasarlo a `start` y quitar la cápsula.
3. **Etiqueta TalkBack de Aa:** «Aa, tamaño y fuente del texto» se lee como «A a». Unificar con la Biblia: «Texto: tamaño y tipo de letra».
4. **Icono de Escuchar:** la barra pinta Pausa mientras suena, pero la acción es detener (`onStopAudio`, etiqueta «Detener»). Pedir a la capa compartida un icono Stop, o implementar la pausa.
5. **Medida por párrafo:** `PrayerReadingText(measured = true)` llama a `appReadingMeasure()` en cada párrafo (un TextMeasurer y una lectura de preferencias por cada uno). Calcularla una vez y pasarla como parámetro.
6. **Meditación de la novena:** en vertical es un solo `Text` y pierde el espaciado de párrafo de `PrayerReadingParagraphs`. Dividirla como la oración.
7. **Tarjeta 16:9 de la novena:** queda al final, después de Compartir, sin crédito. Confirmarlo con una captura y añadir el crédito en `footnote` si existe.
8. **Rosario y Coronilla:**
   - Guía, Aa y Opciones siguen con `heightIn(min = 44.dp)`; pasarlos a 48.
   - Al 130 % / 320 dp, las etiquetas del transporte y la fila de herramientas quedan a unos 6 dp: añadir 4–8 dp.
9. **«Opciones de la coronilla» en Siete Dolores**, que es una «Corona»: valorar «Opciones de esta devoción» o usar el nombre de `spec`.
10. **Cruz de Básicas:** con 1,75 dp es algo más ligera que los Material Outlined vecinos. Opcional: 2 dp.

**Para la capa compartida (no son de Chaty)**
- La cabecera compacta, con logo y wordmark, trunca el título: «Coro…» a 320 dp y «Corona de los Siete...» a 411 dp.
- En la hoja Texto al 130 %, el «✓» de «Predeterminada» salta a una segunda línea.

**Sin verificar:** TalkBack real, audio, teléfono por adb, suite de tests (no se ha ejecutado nada, por norma).
