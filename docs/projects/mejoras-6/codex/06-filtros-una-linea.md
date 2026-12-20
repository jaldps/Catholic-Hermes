# Encargo para Codex · Filtros de novenas en una sola línea (mejora 6)

Repositorio `jaldps/Catholic-Hermes`. Crea una rama nueva desde `CatholicGPT` (por ejemplo `codex/filtros-novenas`)
y abre un pull request en borrador hacia `CatholicGPT`. **No fusiones, no cambies la versión y no publiques nada.**
Lee antes `AGENTS.md`: no ejecutes la suite completa de pruebas, solo las clases indicadas abajo.

## Objetivo

En Orar → Novenas, los tres menús de filtro «A quién: Todas», «Intención» y «Origen: Todos» están en un `FlowRow`
y ocupan dos o tres líneas. El propietario quiere los tres **en una misma línea**.

Código: `app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt`, `item(key = "novena_filters")`
(cerca de la línea 2140), que usa `AppMenuChip` de `app/src/main/java/com/example/ui/design/LumenExtras.kt`.

## Comportamiento

- Cambia el `FlowRow` por una `Row` de tres chips con el mismo ancho (`Modifier.weight(1f)` cada uno) y 8 dp entre
  ellos, con el mismo relleno lateral que hoy (`design.spacing.gutter`). Conserva la etiqueta `novena_filter_chips`
  en la fila y las etiquetas de cada chip y de cada opción (`novena_kind_picker`, `novena_intention_picker`,
  `novena_origin_picker`, `novena_filter_*`, `novena_intention_*`, `novena_origin_*`).
- Etiquetas cortas para que quepan:
  - Sin filtro, cada chip muestra solo su nombre: «A quién» / «To whom» / «A quem», «Intención» / «Intention» /
    «Intenção», «Origen» / «Origin» / «Origem».
  - Con filtro, el chip muestra solo el valor elegido: «María», «Salud», «Aprobadas»… y queda resaltado
    (usa el estilo seleccionado que tenga `AppMenuChip`; si no tiene, añade un parámetro `selected: Boolean` que
    pinte el borde o el fondo con `palette.accent`, sin colores sueltos).
  - La descripción accesible (`spokenLabel`) dice siempre las dos partes: «A quién: María», «Intención: todas»,
    «Origen: todos», en los tres idiomas.
- En `AppMenuChip`, añade a `Text` `overflow = TextOverflow.Ellipsis` y `Modifier.weight(1f, fill = false)` para que
  una etiqueta larga se corte con «…» en lugar de empujar la flecha fuera del chip. Reduce el relleno horizontal del
  chip de 16 a 12 dp **solo** cuando se usa en esta fila (nuevo parámetro opcional con el valor actual por defecto),
  para no cambiar los demás usos.
- El menú desplegable de cada chip no cambia.
- Con texto muy grande (escala 1.5 o más) o pantallas de menos de 340 dp de ancho, la fila puede desplazarse en
  horizontal (`horizontalScroll`) en lugar de romperse en varias líneas.

## Diseño

- Componentes de `ui/design`, sin colores ni tamaños sueltos fuera de ese paquete.
- Debe verse bien en vertical, horizontal y tableta (en horizontal la lista usa dos columnas; la fila de filtros va
  arriba, en una línea).
- ES, EN y PT. Portugués de Brasil.

## Pruebas

- Nueva clase `app/src/test/java/com/example/NovenaFilterRowUiTest.kt` (Robolectric, mismo patrón que
  `NovenaOriginBadgeUiTest.kt`, `@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")`):
  1. Los tres chips tienen la misma coordenada superior (están en una sola línea) en ES, EN y PT.
  2. Ninguno sobresale del ancho de la pantalla.
  3. Elegir «María» en «A quién» cambia la etiqueta del chip a «María» y su descripción accesible a «A quién: María».
  4. En `qualifiers = "w320dp-h640dp"` con escala de fuente 1.5, los tres siguen en una línea (con desplazamiento).
- Ejecuta solo: `./gradlew :app:testDebugUnitTest --tests com.example.NovenaFilterRowUiTest --tests com.example.NovenaOriginBadgeUiTest --tests com.example.NovenaIndexJourneyTest`
  y compila con `:app:assembleDebug`.
- Si `NovenaOriginBadgeUiTest` buscaba textos como «Origen: Todos», actualízala para que busque por etiqueta o por
  descripción accesible.

## Criterios de aceptación

- [ ] «A quién», «Intención» y «Origen» en una sola línea en un teléfono de 411 dp, en los tres idiomas.
- [ ] Etiquetas cortas; el valor elegido se ve en el chip y la descripción accesible dice nombre y valor.
- [ ] Ningún otro uso de `AppMenuChip` cambia de aspecto.
- [ ] Pruebas nuevas y existentes indicadas en verde; la app compila.

Al terminar, responde con el enlace al pull request, una captura si puedes generarla
(`screenshots.FullAppScreenshotTest` con `-Pshots.only=prayers`) y cualquier duda.
