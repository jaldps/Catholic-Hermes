# FIX-5d · Remates del visor del Catecismo

Entrega de Chaty desde `origin/CatholicGPT` en `2e7dff66`, conforme al buzón y a la crítica de interfaz 3. Rama: `ext/fix-5d`.

## Revisión de los hallazgos

- F1: ya resuelto por el coordinador en FIX-5c; se conserva `appTextScale()` sin cambios.
- F2: tiempo límite de evaluación ampliado de 1.500 a 2.500 ms. Se mantienen el ticket de generación, la desactivación de JavaScript y la recarga de respaldo una sola vez. No se extrapolan las mediciones de PC a móviles.
- F3: interlineado de 1,6 limitado a los párrafos; cuerpo y celdas con interlineado normal. Alineación vertical inferior de imágenes. No se eliminan imágenes ni se reescribe su contenido. Se reduce el hueco asociado al interlineado, aunque las piezas de pergamino del encabezado ES/PT conservan pequeñas discontinuidades visuales al ajustarse a la pantalla estrecha. No se afirma una reconstrucción perfecta del encabezado original.
- F4: sustituidos `:is()`, `margin-inline` y `margin-block` por selectores agrupados y márgenes físicos. No se ha ejecutado un Chromium anterior a 88, por lo que la compatibilidad se mejora estáticamente sin certificar un proveedor WebView concreto.
- F5 (opcional): no se altera la recarga de respaldo. Si falla la red durante esa recarga, puede perderse la página que había cargado. Se conserva la recuperación existente para no debilitar la garantía de retirada del CSS parcial.

## Evidencia

Se ejecutó el comprobador de navegador con los assets de producción y los colores del tema Catholic1, usando Node 22.16.0, Playwright Core y Microsoft Edge en Windows, viewport 411 × 900, escalas CSS 100 % y 130 %. Se añadió el control del interlineado efectivo de las celdas con imágenes sin texto y del contraste efectivo del texto al pie, a partir de colores computados de primer plano y fondo opaco. No se recopilan textos de párrafos ni HTML de las páginas.

- 18 páginas oficiales (6 por idioma), 2 temas y 2 escalas: **72/72** configuraciones correctas.
- 312 observaciones de celdas gráficas (incluidas las repeticiones por modo/escala), 312 con interlineado normal.
- Tres simulaciones de fallo: NO_PARAGRAPHS, SELECTOR_EMPTY y TEXT_HIDDEN; retirada del estilo confirmada.
- Evaluación en PC, sin carga de red: 4–265 ms, media 55,01 ms. Peor caso PT 683–1065 al 130 % en Noche.
- Contraste de la paleta: Día texto/enlace 14,26:1; Noche texto 14,08:1 y enlace 9,24:1.

| Página de evidencia (100 %) | Aviso legal encontrado | Muestras medidas por tema | Día | Noche |
|---|---|---:|---:|---:|
| ES prologue_sp.html | No | 10/10 nodos al pie | 14,26:1 | 14,08:1 |
| EN __P2.HTM | Sí, Copyright © Libreria Editrice Vaticana | 1/1 aviso visible | 14,26:1 | 14,08:1 |
| PT prologo%201-25_po.html | No | 20/20 nodos al pie | 14,26:1 | 14,08:1 |

En ES/PT se examinaron además las diez primeras y las cinco últimas páginas del catálogo de cada idioma buscando un aviso legal equivalente, sin localizarlo en esa muestra. No se afirma su ausencia en todo el catálogo. Se capturó el final auténtico de una página por idioma, sin inventar ni añadir un aviso. Las seis capturas de pie permiten revisar la evidencia de Día y Noche; las de EN muestran la atribución legal original.

Evidencia: `docs/tasks/FIX-5D-shots/` (72 capturas superiores, 6 de pie y `results.json`). Solo evidencia para revisión, no assets de producción. Como en FIX-5c, se recomienda al coordinador excluir las capturas de la integración en CatholicGPT.

Comando reproducible, desde el checkout:

```powershell
$root = Join-Path $env:TEMP 'c1-fix5c-browser-tools'
$env:C1_PLAYWRIGHT_MODULE = Join-Path $root 'playwright-core'
$env:C1_BROWSER_PATH = 'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe'
$env:C1_SHOTS = 'docs/tasks/FIX-5D-shots'
& (Join-Path $root 'node.exe') tools/catechism/check_style.mjs
```

## Límites de validación

- `node --check` correcto; comprobación real en navegador correcta; `git diff --check` correcto.
- No se ejecutó `testDebugUnitTest` por regla 11. Se intentó adquirir el bloqueo de compilación, pero la comprobación de procesos detectó un Gradle de otro checkout (t072e), de modo que no se lanzó `assembleDebug`. No se interrumpió ningún proceso ajeno.
- ADB sin dispositivos conectados. El navegador de PC no sustituye la prueba del WebView nativo, su textZoom, ni la medición de 2,5 s en un móvil lento.
- Pendientes compilación de la app y revisión independiente del coordinador/Opus. No se modifica el contenido del Catecismo, las citas, novenas ni sus fuentes.
