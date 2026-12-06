# FIX-5c · Estilo Catholic1 en el visor oficial

## Revisión 2 · buzón actualizado (base `origin/CatholicGPT` 7fc96aef)

Al publicar la primera entrega, el coordinador integró FIX-2b/FIX-5b (`0ec87dc3`) y añadió los hallazgos N4–N6 y las notas del crítico. Se incorpora esa base por merge, sin reescribir la rama. Los dos conflictos de novenas se resuelven usando **exactamente** los blobs del coordinador, incluida la cita restaurada de §2697 y su procedencia. No hay diferencia de novenas respecto a `origin/CatholicGPT`; se conserva N1 (`fadeAbove = false`, espacio duro y padding) y N2 (enlace de referencia sin URL visible ni narrada).

- El script hace estilo, comprobación y desplazamiento en una sola evaluación; devuelve `JSON.stringify` y el parser acepta objeto JSON o su representación entrecomillada. Sin observadores, temporizadores JS, `@import`, `url()` ni `font-size` declarado. CSS con `!important` para los colores heredados y fondos de tablas. En Día, enlace navy subrayado; Noche, oro subrayado. `textZoom` toma `LocalAppFontScale`, redondeado a entero y mínimo 100 (100/130). Indicador `styleApplied` en el WebView respetado por `update`, y estado reiniciado en cada carga. Un resultado de fallo o timeout de **1,5 s** desactiva JS y recarga una vez en base, evitando conservar CSS parcial; después se desplaza y revela sin volver a intentar el estilo. Se corrige el reinicio de `finished` al comenzar una nueva carga.
- Noche: se usa `ALGORITHMIC_DARKENING` cuando el proveedor lo admite, también si está disponible por debajo de API 33; de lo contrario se intenta FORCE_DARK en API anteriores. Se crea el WebView con un `ContextThemeWrapper` Material de Día/Noche conforme a la preferencia de la app (independiente del sistema). No se promete que FORCE_DARK funcione con target 36. Si hay fallback, persiste el aviso de posible fondo claro en Noche. `adb devices -l` devolvió lista vacía; no se pudo comprobar el dispositivo ni el efecto del tema nativo en un WebView real.
- N4: comprobación visible al reintentar sin red, seguida de «Sigues sin conexión» en `liveRegion` polite, con tag `catechism_viewer_retry_status`. N5: sin página de catálogo no hay acción Reintentar. Se añade aserción en `CatechismInteractionTest` y caso de doble codificación JSON en el test JVM. No se añade la navegación opcional de la novena al visor; se conserva la solución del coordinador.
- **Nueva ejecución de Playwright:** 72/72 y tres fallos simulados correctos. Se sustituyen las 72 imágenes y `results.json` con la versión final navy/subrayada; los 18 resultados de la tabla de abajo siguen siendo OK. Duración de `evaluate` (incluye IPC, sin carga de red): 6–266 ms, media 55,68 ms en PC; la más lenta fue PT 422–682 al 130 %. Se conserva 1,5 s como respaldo; no se extrapola ese tiempo a móviles. Contraste final Día texto/enlace **14,26:1 / 14,26:1**; Noche 14,08:1 / 9,24:1.
- Compilación, tests JVM y marco Android: pendientes. Sigue un Gradle ajeno en t072e; no se interrumpe ni se compila en paralelo. Regla 11 vigente. La evidencia del navegador no prueba el WebView nativo. Revisión crítica final pendiente.

## Primera entrega (histórico)

Rama `ext/fix-5c` (fork de Jose). Base `ext/fix-5b` (`5ca614ff`), según el brief: FIX-5b no era ancestro de `origin/CatholicGPT` (`07c76d77`). Como esa base heredaba la retirada anterior de la cita de la novena 012, el commit de preparación `2c44a3d3` recupera **exactamente** los dos blobs de la novena y su procedencia de `origin/CatholicGPT`. `git diff origin/CatholicGPT -- app/src/main/assets/novenas` queda vacío. No se redacta, recorta ni corrige contenido devocional en FIX-5c. No integrar la retirada anterior de la cita al incorporar FIX-5b.

## Implementación

- Capa base: `androidx.webkit:webkit:1.12.1`, versión fija. `WebViewFeature.ALGORITHMIC_DARKENING` (API ≥33) con `WebSettingsCompat.setAlgorithmicDarkeningAllowed`; `FORCE_DARK` en anteriores si se admite. Día apaga el oscurecimiento; Noche conserva el aviso de fondo claro si no hay soporte. Se conserva `textZoom` con escala de la app, mínimo 100. El cálculo produce 100 y 130 para 1,0 y 1,3.
- `c1-style.js` recibe idioma, CSS, colores y rango. ES: `p[align="left"], p:not([align])`, por los párrafos alineados y secciones sin atributo. EN: `p.MsoNormal`, por el HTML exportado a partir de Word. PT: `p`, en tablas heredadas con alineación variable. Se reconoce el número inicial completo, no un prefijo de otro número; al menos uno debe pertenecer al rango oficial. Los selectores se comprobaron sobre el HTML real de las 18 páginas.
- Antes de inyectar, comprueba los selectores de todas las reglas planas del CSS y los bloques numerados mediante `innerText`, `getComputedStyle` y sus rectángulos. Después comprueba los mismos bloques y la igualdad del texto visible del cuerpo (normalizado solo en espacios). Cualquier fallo retira `#c1-style` y devuelve un código fijo. No serializa texto de la página hacia Android.
- `c1-style.css`: lienzo, texto y enlace de `DesignSystem.kt` pasados por parámetro; pila `"Noto Serif", Georgia, serif`; interlineado, márgenes y máximo de línea. Se adapta el ancho de tablas antiguas e imágenes sin ocultar, reordenar ni sustituir imágenes, texto, atribución o marca. No hay fuentes remotas ni reglas que oculten elementos. No se duplica ningún hex en el CSS.
- En `onPageFinished` se ejecuta el mismo asset junto al desplazamiento numérico en una única ventana de evaluación. Ante resultado correcto se desactiva el oscurecimiento automático. Ante fallo se registra el motivo y se vuelve a cargar una sola vez con la capa base, también en caso de timeout, callback mal formado o excepción. En todo caso se apaga JS. Los callbacks anteriores se invalidan por generación; el ciclo de vida C4 y la política de origen se conservan. El cambio de tema recrea el visor para aplicar los colores correspondientes. La actualización de escala no reactiva el oscurecimiento sobre CSS. Sin bridge JS, mensajes WebView ni acceso nuevo a archivos.
- `AppLog`: evento WARN `CATECHISM_VIEWER_STYLE`, enum de cuatro códigos, formato de detalle cerrado. La URL debe pasar `CatechismWebPolicy.isOfficial` y tener una ruta del archivo del Catecismo, sin query, fragmento, segmentos ascendentes ni escapes distintos de `%20`. La comprobación de esa lista blanca en PowerShell admite 502/502 rutas del catálogo. Se actualiza la cabecera del informe técnico para reflejar esta excepción. Sin párrafo consultado, marcador, texto del usuario o mensaje de excepción. `AppLogTest` verifica URL oficial, consulta/fragmento retirados y URL no admitida redactada; `CatechismStyleResultTest` verifica que un resultado negativo mantiene la capa base de Noche y emite un motivo fijo, que uno positivo apaga el oscurecimiento y que respuestas inválidas no se registran como texto libre.

## Validación del navegador

`tools/catechism/check_style.mjs` usa los assets de producción, los rangos de `source-pages.json` y los tokens extraídos directamente de `DesignSystem.kt`. Se ejecutó en el PC de Jose con Node 22.16.0 y Playwright Core 1.58.2 portátiles, comprobados contra SHA-256/SHA-512 de distribución, y Microsoft Edge Chromium instalado. No se instaló ningún programa en el sistema ni se guardó HTML fuente. Solo una instancia headless; se cerró al finalizar. Contexto con scripts de página desactivados y tráfico limitado a HTTPS `www.vatican.va`. Viewport 411 × 900; Día y Noche a 100 % y 130 % (zoom CSS equivalente en este arnés; Android usa `textZoom`).

| Idioma | Página | Día 100/130 | Noche 100/130 | Motivo |
|---|---|---|---|---|
| ES | `prologue_sp.html` | OK/OK | OK/OK | — |
| ES | `p122a3p3_sp.html` | OK/OK | OK/OK | — |
| ES | `p2s2_sp.html` | OK/OK | OK/OK | — |
| ES | `p3s2_sp.html` | OK/OK | OK/OK | — |
| ES | `p4s1c3_sp.html` | OK/OK | OK/OK | — |
| ES | `p2s2c1a3_sp.html` | OK/OK | OK/OK | — |
| EN | `__P2.HTM` | OK/OK | OK/OK | — |
| EN | `__P1L.HTM` | OK/OK | OK/OK | — |
| EN | `__P3E.HTM` | OK/OK | OK/OK | — |
| EN | `__P78.HTM` | OK/OK | OK/OK | — |
| EN | `__P9J.HTM` | OK/OK | OK/OK | — |
| EN | `__P2A.HTM` | OK/OK | OK/OK | — |
| PT | `prologo%201-25_po.html` | OK/OK | OK/OK | — |
| PT | `p1s2cap2_422-682_po.html` | OK/OK | OK/OK | — |
| PT | `p2s2cap1_1210-1419_po.html` | OK/OK | OK/OK | — |
| PT | `p3s2-intr_2052-2082_po.html` | OK/OK | OK/OK | — |
| PT | `p4s1cap3_2697-2758_po.html` | OK/OK | OK/OK | — |
| PT | `p1s2cap3_683-1065_po.html` | OK/OK | OK/OK | — |

**Resultado: 72/72 configuraciones.** Las 18 URLs y los resultados individuales constan en `FIX-5C-shots/results.json`. Las 72 imágenes están en el mismo directorio (solo evidencia en la rama del fork; **no integrar PNG ni copiar las páginas a los assets**). Se revisaron muestras visuales ES/EN/PT, ambos temas y escalas; el texto es legible, la marca vaticana se mantiene y las imágenes originales conservan su fondo de pergamino. En ES/PT la pieza decorativa derecha de la cabecera antigua toca el borde del viewport en las muestras; no se ha certificado el ajuste de todas las imágenes/controles antiguos ni la presentación en un teléfono. No se afirma que se haya estilizado cada una de las 502 páginas: las demás se validan en tiempo de ejecución y pueden caer a la capa base.

| Tema | Lienzo | Texto (contraste) | Enlace (contraste) |
|---|---|---|---|
| Día | `#FCFAF6` | `#0C2848` — 14,26:1 | `#8A5E14` — 5,46:1 |
| Noche | `#0E1A2B` | `#EDE6D8` — 14,08:1 | `#E3B65A` — 9,24:1 |

Medición WCAG por luminancia relativa sRGB, calculada por el propio arnés; las cuatro parejas superan 4,5:1. Son contrastes de los tokens sobre el lienzo, no una auditoría de cada imagen original o estado de enlace.

### Fallos simulados (sin texto del Catecismo)

`fixtures.json`: HTML escrito a mano, sin números → `NO_PARAGRAPHS`, 0 estilos; selector ausente → `SELECTOR_EMPTY`, 0 estilos y texto restaurado; CSS de prueba que oculta deliberadamente un bloque → `TEXT_HIDDEN`, 0 estilos y texto restaurado. Ese CSS de prueba no forma parte del asset. La ejecución del arnés con `C1_FIXTURE_ONLY=1` terminó con código 0.

## Pendiente antes de integrar

- El PC tenía un Gradle activo en el checkout ajeno `t072e` durante la validación. No se lanza una compilación en paralelo ni se detiene otro agente. **Compilación Android de esta entrega aún no confirmada**, incluida resolución de la dependencia WebKit. La regla 11 del README prevalece: no se ejecuta `testDebugUnitTest`; quedan pendientes los tests JVM escritos y las capturas del marco en `FullAppScreenshotTest` (100/130). Las capturas actuales son del navegador, no del WebView nativo. Revisar también el fallback de oscurecimiento con API antiguas y el cambio de tema en un dispositivo.
- El crítico Opus debe revisar esta entrega antes de integrar. Los dos colaboradores previstos no arrancaron en el navegador de la herramienta; se implementaron sus tareas directamente. No se hizo revisión independiente ni se tocó `CatholicGPT`, `main`, teléfono, firma, identificador ni APK históricos.
