# Crítica T-073 (Chaty) · capa compartida Catholic1 · `fork/ext/T-073` @80755a5

Revisión de solo lectura: el diff `origin/CatholicGPT...fork/ext/T-073` (46 archivos), el REPORT y 20 capturas del coordinador a 360 dp y 100 % en Robolectric, sin barra de estado real. Como contraste he usado las capturas de teléfono de T-072 (`t072b/`), anteriores a T-073. Como listas de comprobación he aplicado better-interface/ui/accessibility, impeccable-native, dxe-android-native-ui, baseline-ui y apple-design.

**Veredicto global: APROBADO CON CAMBIOS.** La arquitectura es buena: un controlador único de la barra de estado, pares de iconos registrados, la reflexión eliminada, las ilustraciones fieles y las licencias reutilizan los créditos. Antes de integrar hay que corregir H1, y antes de cerrar T-073, M1 a M8.

---

## H · bloquea la integración

**H1 · La precomposición del banner reclama la barra de estado antes de estar en pantalla, y eso provoca parpadeo del velo y de los iconos.**
- **Dónde:**
  - `LumenComponents.kt:609-617`: `bannerUnderStatus` arranca en `true` y la reclamación se registra en `SideEffect` antes del primer `onGloballyPositioned`.
  - `LumenExtras.kt:221-251`: en el controlador gana la última reclamación insertada.
- **Qué pasa:**
  - `LazyColumn` precompone el ítem anterior al subir (prefetch). `HorizontalPager` hace lo mismo con la página vecina (Vía Crucis, `SpiritualLifeScreen.kt:1332`, que tiene un banner por página).
  - En los dos casos el banner, aún invisible, reclama «cubre la barra y quiere iconos claros» y gana por ser el último.
  - En Inicio y Orar, al subir despacio desde abajo, la secuencia es: velo, luego sin velo con iconos claros sobre marfil, luego velo otra vez, luego sin velo. Si el prefetch queda precompuesto sin colocarse, el velo puede faltar mucho rato.
- **Arreglo:**
  - Estado `Boolean?` que empieza en `null`. No se llama a `AppStatusBarGlyphs` (o se libera la reclamación) hasta la primera medición.
  - En el controlador, solo cuentan las reclamaciones ya posicionadas.
- **Teléfono:** desplazar unos 400 dp y subir despacio en Inicio, Orar y Vía Crucis (deslizando entre estaciones).

## M · antes de cerrar T-073 o de la release

**M1 · 6.2: la regla del logo también rebaja el título.**
- **Dónde:** `LumenComponents.kt:411` pasa `root && back == null` como `root`, y ese `root` decide también `largeTitle` o `title1` (`:680`).
- **Efecto:**
  - Las raíces abiertas desde Explorar (Santos, Devociones, Confesión; Buscar ya sale en `title1` en la captura) pasan a `title1`. Eso contradice AGENTS.md y el KDoc de `AppHeroHeader` («destination opened from Explore» es raíz).
  - Una raíz que registre `AppBackHandler` sin cambiar de cabecera cambia de tamaño de título en directo.
- **Arreglo:** separar `showLogo = root && back == null` y mantener el estilo del título por `root`. Si el dueño quiere `title1` en todo lo que tenga flecha, que lo decida él.

**M2 · 5: la resolución forzada de Día y Noche es frágil.**
- **Dónde:** `AppComponents.kt:233-258`.
- **Por qué falla:**
  - `painterResource` cachea el `ImageVector` por `Key(theme, id)`.
  - Los dos contextos de `createConfigurationContext` (Día y Noche) tienen el mismo `ThemeKey`, y `Resources.Theme.equals` compara la clave.
  - Cambiar Día o Noche dentro de la app no es un cambio de configuración, así que la caché no se purga.
  - Resultado probable: tras alternar, la medalla se queda en la variante anterior.
- **Coste:** además crea un contexto de configuración por cada instancia.
- **Arreglo, cualquiera de dos:**
  - recursos con nombre explícito (`ill_empty_search_night` en `drawable/`) elegidos con `if (dark)`;
  - `remember(dark, id) { ImageVector.vectorResource(ctx.theme, ctx.resources, id) }` más `rememberVectorPainter`.
- **Teléfono:** con el teléfono de Día, abrir una búsqueda vacía y alternar Día y Noche en la app.

**M3 · 2: el glifo `halo` se lee como «auriculares» o «soporte».**
- **Evidencia:** fila Santos en `more_lumen_light_es_licenses_entry.png`.
- **Dónde:** `DevotionalGlyphs.kt` (`halo`): el arco baja hasta y = 8,2 a ambos lados de la cabeza.
- **Arreglo:** un nimbo como anillo cerrado sobre la cabeza (elipse cx 12, cy 4,2, rx 5,2, ry 1,9, trazo de 1,75) o un círculo detrás, con 1,5 u de aire y sin caídas laterales. Rehacer la lámina a 24 y 48 dp.

**M4 · 2: «un solo peso» no se cumple en Leer.**
- **Evidencia:** en todas las capturas del dock, el icono inactivo de Leer pesa más que los demás.
- **Dónde:** `AppIconSet.kt`, slot BIBLE. `Icons.Outlined.MenuBook` trae la página derecha maciza.
- **Arreglo:** glifo propio de libro con contorno de 1,75 (hay una base en `DevotionalGlyphs.book`) y su versión rellena.
- **Mismo problema en Licencias:** `LicensesScreen.kt` usa `Icons.Outlined.MenuBook` y `Collections` directos en vez de `AppIcons.pair(AppIconSlot.BIBLE_VERSIONS)`; el slot existe y no se usa.

**M5 · 3: las licencias de fuentes están incompletas.**
- **Dónde:** la APK incluye y usa Roboto y Cinzel (`res/font`, `AppFonts.kt:41-55`), pero la pantalla solo lista tres fuentes.
- **Arreglo:** añadir Cinzel (OFL) y Roboto (Apache 2.0 u OFL, según la fuente de la que se copió), o retirar esas fuentes si ya no se ofrecen. Decisión del dueño o legal.

**M6 · 1: las reclamaciones heredadas tapan el velo.**
- **Dónde:** `RosaryScreen.kt:1249` y `LumenComponents.kt:1632` llaman a `AppStatusBarGlyphs` con `coversStatusBar = true` por defecto.
- **Efecto:** en Rosario, en cuanto el banner se va, el velo no aparece y los iconos siguen el tono de la lámina (claros sobre marfil si la lámina es oscura).
- **Arreglo:**
  - que el valor por defecto sea `false`;
  - que Rosario pase el valor explícito, o que no reclame en Catholic1, donde el fondo es el lienzo.

**M7 · 6.4: tarjeta destacada sin evidencia visual, y cambia el ritmo de las filas.**
- **Qué cambia:** `AppCard` proporciona `LocalInsideCard`, así que las filas de «Hoy en mi camino» pierden los separadores y el sangrado de 18 dp, y ganan 20 dp de relleno.
- **Dónde:** `MyPathScreen.kt:134`, `:197`; `LumenKit.kt:932-990`.
- **Falta:** no hay captura de Mi camino.
- **Noche al 8 %:** da `#283545`. El texto marfil queda a 10,0:1 y el secundario a 5,95:1, así que el contraste es correcto. Pero se ve como una superficie más clara y fría, no como un «baño marfil». **Puerta para el dueño:** aceptar el 8 % o usar un tono cálido propio, por ejemplo `#1E2A3C` con un 4 % de oro.

**M8 · 4: la etiqueta del dock puede cambiar al seleccionar la pestaña.**
- **Dónde:** `LumenKit.kt:493-506` mide con el peso real: Medium si está inactiva y SemiBold si está activa.
- **Efecto:** en el límite, una pestaña muestra «Mi camino» inactiva y «Ruta» al tocarla.
- **Arreglo:** medir siempre en SemiBold y `remember` el resultado por `(label, estilo, ancho)`.
- **Sin evidencia:** no hay capturas a 130 % (ES, EN, PT, 360 y 411 dp). La lógica (ranura − 8 dp, que coincide con el relleno de 4 dp; escala de sistema y de app; semántica con nombre completo) es correcta.

## L · pulido

- **L1 · Lector de licencias.** Los separadores `-----` y las líneas cortadas del OFL se parten en dos (`licenses_lumen_dark_es_reader.png`). Solo en presentación, sin tocar el texto: pintar las filas de guiones como `AppDivider` y unir los saltos simples dentro de cada párrafo.
- **L2 · Tag de la pantalla.** `licenses_screen` desaparece con el lector abierto, porque el `testTag` alterna. Mejor `licenses_screen` fijo fuera y `license_reader` dentro.
- **L3 · Lectura en composición.** El asset se lee en la composición; es pequeño, pero va mejor con `produceState` en IO.
- **L4 · Colores sueltos.** Destructivo `#9B2C2C` y `#E59A8E`, baño `#FCF4E0`: deberían ser tokens de paleta (`destructive`, `featuredWash`). Contrastes medidos:
  - destructivo de día: 7,2:1 sobre el lienzo y 7,5:1 sobre blanco;
  - destructivo de noche: 7,8:1 sobre el lienzo y 7,0:1 sobre la tarjeta.
- **L5 · KDoc huérfano.** `MainApp.kt`: `compactTabLabel` quedó entre el KDoc de `tabLabel` y su función.
- **L6 · Tag repetido.** `AppDestination.BIBLE_VERSIONS` usa el tag `licenses_bible_credits`, igual que el de la fila; mejor `nav_bible_versions`.
- **L7 · Imports sin uso.** En `MyPathScreen` sobran `Icons`, `MenuBook`, `AutoStories`, `CalendarMonth`, `Church`, `Shield`, `Spa` y `VolunteerActivism`. En `MoreScreen` sobran `Newspaper` y `Place`.
- **L8 · Drawables sin uso.** Seis ilustraciones (book, candle, cross, dove, heart, rosary) se incluyen dos veces, Día y Noche, sin usarse. Se pueden aceptar como reserva, pero conviene anotarlo.
- **L9 · Corte del velo.** Al aparecer, cambia de golpe el resto marino de la onda bajo la hora. Valorar en el teléfono un fundido de 120 ms (sin fundido si se reduce el movimiento).
- **L10 · Etiquetas cortas.** «Explorar» pasa a «Más» y «Mi camino» a «Ruta», y no coinciden con el título de la pantalla. Es un patrón heredado, pero el dueño debería saberlo.
- **L11 · Peso de las filas.** En Licencias, las filas sin subtítulo salen en un peso mayor que las que lo tienen. Es el comportamiento de `AppListRow`, pero se nota en la misma pantalla.
- **L12 · Capturas no entregadas.** El brief pedía capturas al 60 % en `docs/tasks/T-073-shots/` y no están en la rama; el REPORT dice «pendientes».

---

## Veredicto por punto

| Punto | Veredicto | Nota |
|---|---|---|
| 1 · Barra de estado y velo | **CAMBIOS** (H1, M6) | Se restaura al salir; Noche siempre claro (`night ‖ …`); sin tormenta de recomposición: el escrito de estado es idempotente y la recomposición del scaffold solo ocurre al cruzar. |
| 2 · Iconos | **APROBADO CON CAMBIOS** (M3, M4) | Reflexión eliminada; un par por slot; §6 sin repetidos (Hábitos `check_circle` ≠ Tentaciones `shield`, Parroquias `location_on` ≠ Confesión `church`); `folded_hands` limpio y legible en el dock. |
| 3 · Licencias | **APROBADO CON CAMBIOS** (M5, L1, L2) | Tags correctos; los 3 OFL completos (93 líneas; PJS idéntico a `docs/licenses`); reutiliza `ImageCreditsSheet` y Versiones. |
| 4 · Dock al 130 % | **SIN EVIDENCIA** (M8) | El enfoque es correcto; el margen de 12 dp está aplicado. |
| 5 · Ilustraciones | **APROBADO CON CAMBIOS** (M2) | Los VectorDrawable son fieles (8 de 8 comprobados: mismo número de elementos y grupos; trazados idénticos en búsqueda); 96 dp, recortado y `contentDescription = null`; usos correctos y textos intactos. |
| 6.1 · Velo | Ver punto 1 | |
| 6.2 · Logo solo en raíces | **CAMBIOS** (M1) | |
| 6.3 · Botón destructivo | **APROBADO** | Contrastes según L4. |
| 6.4 · Tarjeta destacada | **SIN EVIDENCIA** (M7) | Más la puerta de Noche al 8 %. |
| 6.5 · Hojas | **APROBADO en código** | El pie reserva `navInset`; confirmar en el teléfono que no queda doble margen. |
| 6.6 · Franja bajo el dock | **APROBADO en código** | `navInset + 10 dp`, opaca, encaja con el borde inferior del dock. |

## AGENTS.md y cambios en pantallas de T-072

- **AGENTS.md:** no hay sistemas paralelos: todo vive en `ui/design` o pasa por los wrappers. **No se ha eliminado ningún `testTag`:** todos los que salen en el diff se reponen.
- **Pantallas de Hermes:**
  - Búsqueda y Santos: solo una línea `illustration = …`. Mínimo.
  - Explorar: el grupo de información se saca a una lista común, y en horizontal ahora sí se puede llegar a los créditos (antes no). `glyphFor` se simplifica: Calendario pasa de `Place` a `calendar_month`, según §6. Razonable, pero Hermes debe saberlo.
  - Mi camino: cambio de grupo a tarjeta e iconos por slot. Correcto en intención, pero ver M7 y L7.

## Regresiones en las capturas

- No encuentro roturas frente al aspecto anterior.
- El corte recto del contenido al borde superior del dock ya existía; también se ve en la captura de teléfono de T-072.
- Fuera de T-073 (para T-072): de Noche, en Explorar, los iconos de las filas no muestran el «pozo» (`surface.sunken`), que de Día sí se ve.

## Solo el teléfono puede confirmar

1. El color de los iconos de estado al cruzar la onda (Día) y siempre claros (Noche); H1 subiendo despacio; Vía Crucis entre estaciones.
2. El velo bajo la hora con muesca o cámara y la barra compacta debajo, sin solaparse.
3. Que la franja bajo el dock cubra el hueco del asa con gestos y con 3 botones.
4. El último botón de la hoja de Apariencia sobre el asa (6.5), sin doble margen.
5. M2: alternar Día y Noche con una medalla visible.
6. El dock con letra del sistema al 130 % más la escala de la app.
7. El parpadeo de un fotograma del velo al entrar en una pantalla cuyo banner vive en una lista perezosa: el scaffold compone antes que el ítem.
