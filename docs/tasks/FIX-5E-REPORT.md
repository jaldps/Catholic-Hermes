# FIX-5e · Seguimiento A1–A5 de la crítica de interfaz 4

Rama independiente `ext/fix-5e` desde `origin/CatholicGPT` (7262405b). No se cambian las citas del Catecismo, las páginas oficiales, los enlaces, el permiso de JavaScript ni la regla `img`.

## A1–A3 · Interlineado y geometría real

El interlineado 1,6 se aplica con el selector agrupado `body p, body li, body dd, body blockquote`; las declaraciones de márgenes y medida permanecen exclusivas de `p`. Se conserva `line-height: normal` de las celdas de imagen. El comprobador cuenta los bloques visibles no anidados de lista, definición y cita, y las celdas con texto suelto (sin guardar texto). En 24 configuraciones por lengua, ES y PT no tuvieron bloques de la primera clase; EN tuvo 24 observaciones de bloques, todas con interlineado 1,6. Se hallaron 48 observaciones de celdas con texto suelto en EN (hasta 49 caracteres), 16 en PT (hasta 2060), ninguna en ES. No se presupone que todo ese texto suelto sea navegación: la muestra PT puede contener lectura. No se impone 1,6 a todas las celdas, para no reintroducir el problema de cabecera. Este es un límite del estilo sobre HTML ajeno.

Medición en Edge/Playwright, viewport 411 × 900, seis páginas oficiales por idioma, día/noche, zoom de documento 100/130 %. Son observaciones por configuración (no imágenes únicas), en píxeles CSS normalizados por el zoom. Se excluyen tablas contenedoras, celdas sin dimensiones, imágenes no cargadas y celdas con varias imágenes visibles. Se mide la altura de celda menos altura de imagen, y las distancias horizontales entre imágenes y entre sus celdas consecutivas en una misma fila. El anterior indicador `normalLineHeight` se mantiene como comprobación de regla, pero no sustituye estas medidas.

| Idioma | Celdas medibles | No medibles | Altura residual ≤1 px | Máxima residual | Pares horizontales | Huecos imagen–imagen |
|---|---:|---:|---:|---:|---:|---|
| ES | 118 | 24 | 48 | 42784,65 | 24 | 253,86–330 px |
| EN | 24 | 0 | 24 | 0 | 0 | Sin pares medibles |
| PT | 120 | 24 | 48 | 188152,19 | 24 | 253,86–330 px |

Los máximos verticales incluyen celdas muy altas del diseño de tabla original (no son una medida de una costura de cabecera). En ES/PT las dos imágenes laterales de la fila pueden estar separadas por otras celdas; las medidas incluyen ese espacio, sin tratarlo como un hueco pequeño entre imágenes contiguas. No se ha demostrado una cabecera continua de ≤1 px; el indicador anterior de interlineado normal no permite afirmarlo. El máximo hueco entre celdas medidas horizontalmente fue 330 px en ES/PT. El desbordamiento máximo detectado por el comprobador fue 13,85 en ES y 0 en EN/PT; es una métrica del navegador, no una medida nativa de WebView.

**A3:** en cada una de las 72 configuraciones se volvió a aplicar el mismo CSS cambiando exclusivamente `body table { width: 100% }` por `width: auto`, con `max-width: 100%` intacto. Las 72 aplicaciones alternativas fueron válidas; las métricas de geometría/texto resultaron idénticas configuración por configuración. Se restauró la hoja definitiva en cada página. Por tanto se conserva `width: 100%` y se documenta que esta alternativa no corrige la fragmentación del diseño legado. No se modifica la regla de imágenes (A6).

## A4–A5 · Diagnóstico y comprobador

- `STYLE_EVAL_TIMEOUT_MS = 2_500L`; `TIMEOUT` se registra cuando se agota el plazo de evaluación del estilo, separado de `SCRIPT_ERROR`. No cambia la duración, generación, recarga única de respaldo ni apagado de JS. Se añade al test de registro un caso de TIMEOUT con redacción de query privada; no se ejecuta la prueba por regla 11.
- El comprobador rechaza `:is(`, `:where(`, `:has(`, `margin-inline`, `margin-block`, `inset` (incluidas variantes de propiedad) y `@layer`, ignorando comentarios. `C1_NO_SCREENSHOTS=1` permite recopilar solo métricas y resultados, sin guardar imágenes o texto de páginas.

## Validación disponible

- `:app:assembleDebug`: BUILD SUCCESSFUL, 39 tareas (9 ejecutadas, 30 al día). Sin errores de compilación o empaquetado; advertencias preexistentes.
- Sintaxis Node correcta; prueba aislada del mismo predicado de compatibilidad: 8 construcciones prohibidas rechazadas y 3 casos permitidos aceptados (incluida la hoja definitiva).
- Dos pasadas de 72 configuraciones, 72/72 válidas en ambas; la segunda incorpora agrupación horizontal y exclusión explícita de tablas contenedoras. Las tres simulaciones de respaldo devolvieron `NO_PARAGRAPHS`, `SELECTOR_EMPTY` y `TEXT_HIDDEN`, sin estilo retenido y conservando el texto donde se comparó. Ninguna página oficial se copia al repositorio.
- Contraste de tokens: día texto/enlace 14,26:1; noche texto 14,08:1 y enlace 9,24:1. En los seis pies de página comprobados el contraste mínimo fue 14,26 día / 14,08 noche; el aviso legal EN está presente y visible, ES/PT no tienen aviso legal equivalente en esas páginas. Máximo de evaluación medido en la segunda pasada: 309 ms en el equipo de trabajo (no garantiza la latencia de un móvil).
- Reproducción: configurar `C1_PLAYWRIGHT_MODULE`, `C1_BROWSER_PATH`, `C1_SHOTS` fuera del repositorio y `C1_NO_SCREENSHOTS=1`; ejecutar `node tools/catechism/check_style.mjs`. El informe JSON contiene métricas, códigos y URL, no párrafos ni HTML.
- La comprobación Chromium no es una captura de Android ni simula fielmente `WebView.textZoom`. La regla 11 reserva los tests Gradle al coordinador; no se ha ejecutado `testDebugUnitTest`.
