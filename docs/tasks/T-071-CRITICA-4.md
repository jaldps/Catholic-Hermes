# Crítica ronda 4 · T-071b @ 3b2e07e (Revisión 3 + Noche)

**Veredicto: APROBADO CON CAMBIOS.** No hay ningún bloqueante de código. Antes de cerrar T-071 hacen falta dos cosas: las capturas de M1 y la barra de los lectores guiados (M2).

## Ronda 3: verificación
- **M1, alineación:** ✓. Ya no hay centrado global. Las hojas, el tema, el contexto pastoral, el selector, la intención y los botones se alinean a `sheetWidth`. En Chiquinquirá (266), «¡Alégrate, María!» queda a la izquierda.
- **M2, capturas de novena:** ✓. Hay capturas del final, del día rezado con «Deshacer día» y de Chiquinquirá con tema, meditación e intención. «Completar día» va en contorno y la pulsación real funciona.
- **M3, dock:** ✓. El lector de oración en vertical lo oculta con `AppHideTabBar(hidden = portrait)`.
- **L de la ronda 3:**
  - Cerrados: «Día N de M» con «Rezado» como meta, Compartir en el `start` de la barra, la etiqueta «Texto: tamaño y tipo de letra», la meditación por párrafos y la medida calculada una vez.
  - Rosario: herramientas a 48 dp y 6 dp más de separación (sin captura nueva, aceptable).
  - El arte de la novena no tiene crédito porque el modelo no lo trae. Aceptado.
  - No se tocaron, y son aceptables: «Opciones de la coronilla» y el grosor de la cruz.
- **Marcar (T-076):** ✓.
  - `ReadingBookmarkButton` va en el hueco `third` de los dos lectores, con `ReadingReference.Prayer(prayer.id)` y `ReadingReference.Novena(novena.id, día)`.
  - Las referencias ya existían. No se toca `data/` ni el almacenamiento.
  - Expone el estado «Marcado» / «Sin marcar». La barra queda Compartir · Escuchar · Aa · Marcar, con un solo oro.

## Noche (Completas, Examen y Tradicional)
- **Brief §4:** ✓.
  - Banner de detalle y `title1`, sin pintura en vertical.
  - Las partes, la antífona y el paso guiado van en `AppCard` opaca, con serif reading y `SelectionContainer`.
  - Números de versículo y ℣/℟ en `accent`.
  - `AppReadingBar` sin dock, con Escuchar como único oro. Latín, paso actual y completado en `brand`; «Marcar como hecho» en contorno.
- **Contenido religioso:** ✓ intacto. Los cambios solo envuelven y dan estilo: las mismas fuentes (`compline.*`, `ConfiteorLatin`, `PsalmLatin`, `ConcludingLatin`, `step.prayer`, antífonas), la misma lógica de Latín y el mismo selector de antífona. No se toca `data/` ni `assets/`.
- **testTags:** ✓.
  - Se conservan `compline_text_settings`, `compline_tts_button`, `${ttsTag}` y `${ttsTag}_transport_{play,previous,next}`, `${rootTag}_done`, `_complete` y `_step_N`, `marian_antiphon_*` y los tags de los readers.
  - Se añade `${rootTag}_text_settings`.
  - Cada tag se renderiza una sola vez por orientación.
- **Accesibilidad:**
  - Anterior y Siguiente de la barra miden 48 dp, con etiqueta y estado deshabilitado.
  - El chip de Latín mide 48 dp en vertical.
  - Al cambiar de paso se detiene la narración.

## Cambios
**M1 · Faltan evidencias de Noche más allá del primer encuadre.** La hoja de la antífona y los números de versículo cambian de estilo, pero no hay ninguna captura que lo muestre. Con un viewport alto (411×1800) faltan:
- Completas con el Latín abierto (parte 1);
- el salmo, con los números en `accent`;
- la tarjeta de la antífona mariana con su selector;
- la lista de pasos y la tarjeta de finalización del Examen.

**M2 · Barra de los lectores guiados descompensada.**
- Hoy se ve [Anterior] … vacío … [Escuchar][Aa][Siguiente]. Anterior queda aislado y Siguiente pegado a Aa.
- Arreglo: pasar `center = { Text("Paso n de N") }`, como el capítulo en la Biblia, para agrupar el transporte igual que en T-074. También vale con dejar el contador como etiqueta no interactiva.

## Menores (L)
1. **Completas:** la meta repite la primera frase del aviso («Selección devocional abreviada inspirada en Completas»). En vertical, `meta = null` (el aviso ya lo dice). Además sobran unos 20 dp entre el aviso y «1 Invocación inicial».
2. **`stateDescription` «Narrando» / «Detenido»** está en el contenedor de la `AppReadingBar`. Ese nodo no es enfocable, así que TalkBack no lo anuncia nunca. Se puede quitar, o pedir un parámetro en la barra común para el botón Escuchar.
3. **«Marcar como hecho»** choca con «Marcar» (el marcador de T-076) en la misma familia de lectores. Propuesta: «Hecho» o «Completar paso».
4. **Tarjeta 16:9 de la novena:** recorta el Ecce Homo de Reni a la altura de la nariz. Usar 4:5 (§7) o una alineación `BiasAlignment(0f, -0.4f)`. Al 100 % sale vacía en Robolectric: comprobarlo en el teléfono.
5. **Tablet vertical:** `PartHeading` y el progreso de Noche no se acotan a `sheetWidth`, así que no se alinean con las hojas centradas.
6. **`RetainedNavigationTest`** pierde la cobertura de «el lector sobrevive al cambiar de pestaña». Sigue siendo relevante en horizontal y con riel, donde el dock no se oculta. El coordinador decide si mantenerla.
7. **Decisión del coordinador:** «Marcar» en Noche necesita un tipo de referencia nuevo de T-076. Chaty no lo inventa, y está bien que no lo haga.

## Para el coordinador, capa compartida (no cuenta para Chaty)
- En las capturas desplazadas de la novena, el botón Atrás flota sobre el texto sin barra compacta. Al desplazarse lejos, la LazyColumn elimina el banner (`onDispose` → `bannerBottomPx = null`), y la barra cae al contador `scrolled`, que el desplazamiento programático no mueve.
  - Probablemente sea un artefacto del fixture.
  - Aun así, conviene que `onDispose` recuerde que el banner salió por arriba, para que un `scrollToItem` real (un marcador o un enlace profundo) no deje el Atrás sobre el texto.

**Sin verificar:** TalkBack real, audio, persistencia del marcador en el teléfono, horizontal y la suite. No se ha ejecutado nada.
