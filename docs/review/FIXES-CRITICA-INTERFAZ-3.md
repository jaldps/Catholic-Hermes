# Crítica de interfaz 3 · integ/fixes3 (remates Codex + FIX-5c Chaty)

Crítico Opus, solo lectura. Diff `origin/CatholicGPT...integ/fixes3` (HEAD `94e36912`). Sin Gradle.
Capturas: `fix-shots4/{es,pt,en,es130}` (Robolectric; el WebView no pinta) y `fix5c-ev/` (Playwright con Edge, solo el viewport de 411 × 900).
Listas de comprobación: better-interface, better-layout, better-typography, better-writing, better-accessibility, impeccable-native, dxe-android-native-ui y baseline-ui.

## 1 · Remates de Codex (interfaz) — APROBADO CON CAMBIOS

### Ronda 1 (A y B)
- **A2 · RESUELTO.** Se eliminó la rama horizontal propia (`ConfessionScreen.kt`, −60 líneas).
  - Horizontal y vertical comparten `AppSegmentedTabs` con selección y las tres secciones.
  - «Terminar y borrar» queda fijo fuera de la lista, con un relleno de 4 dp en horizontal.
  - `ConfessionLandscapeL6Test` (891 × 411) recorre las tres pestañas con `assertIsSelected`.
- **A3 · RESUELTO.** Confesión, Recordatorios (sin `root = true`), Primeros pasos y Santos usan `AppDetailHeader` con `title1`.
  - En las capturas, «Confesión», «Recordatorios», «Santos» y «Primeros pasos» salen más pequeños que «Orar» y «Explorar».
  - Las cuatro pantallas siguen llamando a `AppEdgeToEdge()`, así que el banner llega bajo la barra de estado.
- **A3 · Santos · RESUELTO, con un detalle NUEVO (N3).** Santos abre en el mes en curso (`SaintsScreen.kt:124, 448`); en `es130/saints_*` se ve diciembre. Al empezar a buscar, el filtro pasa a todo el año (144, 483).
- **A4 · RESUELTO.** `AppSheet(secure = true)` usa `SecureFlagPolicy.SecureOn` y además `SecureWindow()`, que lleva la cuenta de usuarios. Es redundante pero inocuo: `wasSecure` queda en verdadero y no se borra una bandera ajena.
- **A5 · RESUELTO.** Los dos enlaces usan `AppTextButton` con `OpenInNew`, y PT dice «Consultar o Código (PDF)» (`BeginnerJourneyScreen.kt:280-291`). No sale en las capturas, porque el paso 1 no tiene enlaces.
- **A6 · RESUELTO.** El diálogo confirma con «Borrar lista», «Erase list» o «Apagar lista».
- **A7 · RESUELTO.** Al 130 %, el estado vacío va encima de la tarjeta de privacidad y se ve sin desplazarse (`es130/confession_lumen_light_…_list.png`).
- **A8 · RESUELTO.** Con una columna, la tarjeta mide 16:9; al 130 % son 640 × 360 px y ya asoma la Coronilla.
- **A9 · RESUELTO.** `AppNavigationTest` usa `daily_mass_card` y «Today’s liturgy», que existen (`HomeScreen.kt:419-421`). Buscar por texto es algo frágil (L).
- **A10 · RESUELTO.** Planes completa la rejilla impar y desaparece de «Leer más», así que solo aparece una vez (`pt/more_sanctuary_dark_pt.png`).
- **A11 · RESUELTO.** La fila activa usa `sunken` de noche y el título va en oro (`es/bible_versions_sanctuary_dark_es.png`). El parámetro `selectedContainerColor` es opcional y solo cambia esta pantalla.
- **A12 · RESUELTO.** «Tu perfil», «Your profile» y «Seu perfil» aparecen en Explorar y en el título de la hoja. Con el subtítulo hay un detalle de texto (N4).
- **B1 · RESUELTO.** El dock (`LumenKit.kt:460-552`):
  - usa un único tamaño para todas las etiquetas, con un mínimo de 11 sp, en una sola línea;
  - mide las etiquetas en SemiBold, así que la versión Medium siempre cabe;
  - reparte el espacio sobrante cuando hace falta;
  - la lente sigue a los pesos con `lerp` y `placeRelative`, así que en RTL se refleja bien;
  - deja 8 dp a cada lado de la etiqueta.
  - **Captura:** en `dock_es_360_130_day_theme_4` hay unos 13 dp entre «Explorar» activo y el borde de la píldora; en `dock_pt_360_130_night_theme_4`, unos 10 dp.
  - **Contexto, no es defecto:** «Path» y «Rota» están pendientes de decisión del dueño.
- **B2 · RESUELTO con un defecto NUEVO (N1).** Las opciones usan `selectable(role = RadioButton)` dentro de `selectableGroup()`. El `RadioButton` es decorativo (`onClick = null`). Los textos son «Sin aviso los viernes», «No Friday reminder» y «Sem aviso às sextas-feiras».
- **B3 · RESUELTO.** EN dice «Your country's calendar (selected transfers)».
- **B4 · RESUELTO.** Hay una nota `mass_api_fallback` con la condición correcta (`preference == API && !usesApi && usesVatican`), en los tres idiomas.
- **B5 · RESUELTO.** La referencia al Diario 1209–1229 va con la novena. La nota del §796 es la frase corta que propuse.
- **B6 · RESUELTO.** `MainApp` lee `NoticeStore` una sola vez y pasa `fridayPenance` a `HomeScreen`. El almacén comparte `backupDataStore`, así que no hay dos DataStore sobre el mismo archivo.

### Ronda 2
- **Icono de 18 dp con 8 dp de separación · RESUELTO** (`AppComponents.kt:205-210`).
- **«Se abre en el navegador» · RESUELTO EN PARTE (N2).**
- **Velo de Orar · RESUELTO.**
  - `captionVeil` sigue la altura real del pie, con un fundido de 36 dp y negro del 66 al 84 % (`LumenComponents.kt:1110-1126`).
  - En `es130/prayers_lumen_light` el título de dos líneas de la Coronilla se lee bien, y en PT de noche también.
  - Solo cambia `AppGuidedPrayerCard`; el resto de `AppImageCard` conserva el degradado anterior.
- **N1 de la crítica 2 (atribución tapada) · RESUELTO.** `fadeAbove = false` más un relleno de 4 y 8 dp hacen legible «vatican.va» al 130 % (`es130/catechism_lumen_dark_…_viewer_offline.png`).
- **N4 y N5 de la crítica 2 · RESUELTOS.**
  - «Reintentar» anuncia «Comprobando conexión…» y luego «Sigues sin conexión» en una `liveRegion`.
  - El botón se oculta si `page == null`.
  - El arreglo del coordinador del parámetro `action` en `AppEmptyState` es correcto.

### Nuevos
- **N1 · M · Las opciones del viernes tienen doble sangría y van desalineadas** (`NoticeSettings.kt:231, 245, 252`).
  - La hoja ya aplica el margen lateral (`Column(padding(horizontal = gutter))`, línea 231).
  - `AppListGroup` vuelve a añadir otro margen lateral (`LumenKit.kt:934`).
  - **Resultado:** el grupo queda unos 20 dp más adentro que el título, la frase «En mi país…», la nota de Cuaresma y el selector de hora. A 360 dp se pierden unos 80 dp de ancho, y «Otra penitencia u obra de caridad» se parte antes de tiempo.
  - Las filas usan además 12 dp de relleno y no tienen separadores, a diferencia de las filas agrupadas del resto de la app.
  - **Arreglo:** quitar el margen de la hoja solo en este bloque, o envolver el grupo en `Modifier.padding(horizontal = -gutter)`. Mejor aún, darle a `AppListGroup` un parámetro `inset = false`. Usar el relleno estándar de fila (16-18 dp) y separadores.
  - Ninguna captura llega a esta hoja; lo verifiqué en el código.
- **N2 · L · El anuncio de destino externo usa una semántica equivocada y solo existe en un enlace.**
  - `AppComponents.kt:201` lo pone en `stateDescription`, que sirve para estados (marcado, activo). Lo correcto es añadirlo al `contentDescription`, o usar `onClick(label = …)`.
  - Los dos enlaces de Primeros pasos tienen el mismo icono `OpenInNew` y no lo anuncian (`BeginnerJourneyScreen.kt:280-291`).
  - **Propuesta:** el parámetro ya existe; que `AppTextButton` lo active por sí solo cuando `trailingIcon == OpenInNew`, o pasarlo también en Primeros pasos.
- **N3 · L · Santos repite el mes.** El filtro «Diciembre» y el encabezado de sección «Diciembre» salen uno encima del otro (`es130/saints_lumen_light…`).
  - Con un solo mes filtrado, conviene omitir el encabezado.
  - **Opcional:** desplazar hasta el santo de hoy. Hoy es 6 de diciembre y la lista empieza el día 3.
  - Al borrar la búsqueda, el filtro se queda en «Todos» y no vuelve al mes.
- **N4 · L · Texto repetido en «Tu perfil».** El título es «Tu perfil» y el subtítulo «Perfil y tiempo para hoy» (`MainApp.kt:1157`).
  - **Propuesta:** «Cómo vienes y tu tiempo para hoy», o «Punto de partida y tiempo».
- **N5 · L · Confesión con notas y sin preguntas marcadas.** Se ve «Tu lista está vacía» encima de las notas y junto a «Terminar y borrar» (`ConfessionScreen.kt:89`). Es coherente si «lista» solo significa preguntas, pero a la vista se contradice. **Propuesta:** con notas, ocultar el aviso, o decir «Aún no hay preguntas marcadas».
- **N6 · L · Tipografía.**
  - El punto medio sigue colgando al final de la primera línea de la atribución al 130 %: «…Vaticana ·» y debajo «vatican.va». El espacio duro está antes del punto; falta otro después (`CatechismWebViewer.kt:438`).
  - En Primeros pasos PT, la palabra «um.» queda sola en la última línea del subtítulo (`pt/beginner_lumen_light_pt.png`).
- **Regresiones en la capa compartida: no encontré ninguna.**
  - `selectedContainerColor` tiene un valor por defecto `null`.
  - `secure` vale `false` por defecto.
  - `captionVeil` solo se activa en `AppGuidedPrayerCard`.
  - Hay una sola implementación de `AppKit` (`LumenKit`).
  - El dock mantiene el área táctil de al menos 48 dp, el rol de pestaña, `selected` y las etiquetas.

## 2 · FIX-5c de Chaty — APROBADO CON CAMBIOS

### Límites de la especificación
- **CSS · CUMPLE** (`c1-style.css`).
  - No usa `display`, `visibility`, `opacity`, `content`, `order`, `position`, `font-size`, `@import` ni `url()`.
  - Solo cambia fondo, color, márgenes, ancho, interlineado y familia tipográfica.
  - Los colores entran como variables desde los tokens, validados con `^#[0-9a-f]{6}$`.
- **Texto intacto · CUMPLE.** El script compara `innerText` de cada bloque y de todo `body` antes y después de inyectar. También comprueba `getComputedStyle` en los antecesores y el número de reglas.
  - En la muestra de 72 páginas, todas devolvieron `ok`.
  - Los tres fallos simulados no dejan `#c1-style`.
- **Marca, avisos y atribución · CUMPLE en lo visible.**
  - El escudo, las flechas y la franja «Catecismo de la Iglesia Católica» se conservan.
  - La atribución de la app y «Abrir en el navegador» no cambian.
  - **Sin verificar:** las capturas solo cubren el viewport, y el pie legal de cada página no se ve. El control de `innerText` de `body` garantiza que no se oculta, pero no garantiza su contraste.
- **Una sola evaluación · CUMPLE.** Estilo, comprobación y desplazamiento van en un único `evaluateJavascript` (`CatechismWebViewer.kt:109-125`), con el CSS y el idioma en `JSONObject.quote`.
  - No hay `addJavascriptInterface`, `postWebMessage` ni `WebMessagePort`.
  - JavaScript se apaga al revelar, al recargar, al fallar y al liberar.
- **Respaldo · CUMPLE.** Si el resultado no es válido o se agota el tiempo, apaga JS, restaura el oscurecimiento base y recarga una sola vez con `skipStyle`. La siguiente carga solo desplaza y revela.
- **Oscurecimiento · CUMPLE.**
  - Se apaga al aplicar el estilo (`CatechismStyleResult.kt:25-28`).
  - `update` usa `isDark && !view.styleApplied` (415), que se fija antes de `styled`.
  - El `ContextThemeWrapper` de Material oscuro o claro hace que `isLightTheme` coincida con el modo.
  - La nota de fondo claro solo aparece si no hay estilo.
- **AppLog · CUMPLE.** Solo `rawPath` de las tres rutas del archivo, después de `isOfficial`, sin `..` ni `%` salvo `%20`, más el código del enum.
  - Se escribe la URL del catálogo, no la de la página.
  - El test cubre query, fragmento, usuario, http, salto de línea codificado y `..`.
- **Concurrencia · CORRECTA.**
  - El contador `generation` y la comprobación `active()` (`!released && generation == ticket && failure == null`) protegen la devolución de llamada, el temporizador y la recarga.
  - `finished` evita una segunda evaluación si `onPageFinished` llega dos veces, por ejemplo al navegar a un ancla.
  - Cada `key(...)` crea su propio WebView y su propio cliente.
  - El estado de Compose solo se escribe desde el hilo principal, después de `active()`.
- **Seguridad · CORRECTA.**
  - La página no ejecuta scripts propios, porque JS está apagado al analizarla. Así no puede alterar los prototipos que usa el asset.
  - Del resultado solo pasan `ok` y los cuatro motivos fijos; un texto desconocido se convierte en `SCRIPT_ERROR`.
  - `isMinifyEnabled = false`, así que Moshi por reflexión no corre riesgo.

### Hallazgos
- **F1 · M · `textZoom` ya no sigue la escala de texto del sistema** (`CatechismWebViewer.kt:215`).
  - Ahora vale `LocalAppFontScale × 100`.
  - Un `textZoom` explícito sustituye al valor por defecto del WebView, que sí sigue la escala del sistema. El código anterior usaba `LocalDensity.fontScale`.
  - **Consecuencia:** con el sistema al 130 % y la app al 100 %, el resto de la app se ve al 130 % y el Catecismo al 100 %. Es una regresión de accesibilidad (WCAG 1.4.4) y no la detectan las capturas de Playwright, que simulan el 130 % con `zoom`.
  - **Arreglo:** `(appTextScale() * 100).roundToInt().coerceAtLeast(100)`. La función ya existe (`AppComponents.kt:79`) y combina la escala de la app con la del sistema.
- **F2 · L · Respaldo de 1,5 s.**
  - El peor caso en un PC fue de 266 ms, en PT 422–682 al 130 %. En un móvil de gama baja puede rondar el límite.
  - Cada vez que se agota el tiempo, la página se descarga dos veces (`LOAD_NO_CACHE`) y se muestra sin estilo.
  - **Propuesta:** 2,5 s, o medirlo en un dispositivo antes de publicar.
- **F3 · L · La cabecera de vatican.va sale fragmentada.**
  - `body * { line-height: 1.6 }` también se aplica a las celdas que solo contienen las imágenes de pergamino. Junto con `td { width: auto }`, abre huecos entre el escudo, las flechas y la franja (`es_p4s1c3_*_night_100`, `pt_*`).
  - No oculta nada, pero se ve roto, y de noche los pergaminos claros destacan sobre el navy.
  - **Propuesta:** `body img { vertical-align: bottom !important }` y no tocar el interlineado de las celdas que solo tienen imágenes, por ejemplo con `body td { line-height: normal }` y el interlineado de 1,6 solo en `p`. Revisar que cada selector siga encontrando elementos.
- **F4 · L · WebView antiguo (Chromium anterior a 88).** `:is()` y `margin-inline` / `margin-block` hacen que `querySelector` lance una excepción o falten reglas, y el resultado es `SCRIPT_ERROR` con recarga en cada página.
  - El respaldo es seguro, pero repetido.
  - **Propuesta:** selectores sin `:is()` y `margin-left` / `margin-right`, o saltarse el estilo si la versión del WebView es antigua.
- **F5 · L · El fallo de la recarga convierte una página buena en un error.** Si la recarga de respaldo falla por red, el lector pierde una página que había cargado bien. Aceptable; anotarlo.
- **Evidencia visual (Playwright con Edge; no es el WebView nativo).**
  - Día: marfil con texto navy y enlaces navy subrayados (14,3:1).
  - Noche: navy con texto marfil (14,1:1) y enlaces en oro subrayados (9,2:1).
  - El interlineado de 1,6 y la medida de 68 caracteres se leen bien al 100 y al 130 % en ES, EN y PT.
  - Las notas al pie y «Previous / Next» siguen siendo enlaces visibles.
  - La tipografía de prueba es Georgia; en Android será Noto Serif, y no EB Garamond, por la prohibición de `url()`. Es aceptable según la especificación.

### Pendiente fuera de mi alcance
- Compilar y ejecutar los tests JVM dirigidos: `AppLogTest` y `CatechismStyleResultTest`.
- Verificar en un dispositivo real con WebView nativo: API 33 o superior y API inferior a 33, cambio de tema y el 130 % del sistema, que es donde se ve F1.

## Veredictos
- **Remates de Codex (interfaz): APROBADO CON CAMBIOS.**
  - **Obligatorio:** N1, la doble sangría y el aspecto de las opciones del viernes.
  - **Recomendados:** N2 (anuncio en `contentDescription` y en Primeros pasos), N3, N4 y N5.
  - **Opcional:** N6.
- **FIX-5c de Chaty: APROBADO CON CAMBIOS.**
  - **Obligatorio:** F1, `textZoom` con `appTextScale()`.
  - **Recomendados:** F2 (tiempo límite) y F3 (cabecera fragmentada).
  - **Opcionales:** F4 y F5.
  - Seguridad, límites del CSS, una sola evaluación, respaldo, oscurecimiento y AppLog están correctos.
