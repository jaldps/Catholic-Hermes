# FIX-5f · Cuatro remates de la crítica de interfaz 5

Rama `ext/fix-5f`, creada desde `9910d7f9` y actualizada por avance rápido a `5d2b1d6c` (solo documentación desde esa base). Sobre Catholic1 2.6.1. No se modifica la apariencia, el contenido ni los enlaces del Catecismo, el JavaScript de inyección, el CSS aplicado ni el plazo de 2500 ms.

## Respuesta a la crítica

1. **Diagnóstico:** lista blanca explícita de motivos procedentes del script. Una respuesta de página con `TIMEOUT` se trata como `SCRIPT_ERROR`, tanto en JSON directo como en la cadena JSON del WebView; conserva el oscurecimiento base y la recarga de respaldo existentes. El temporizador nativo sigue siendo el único origen de `TIMEOUT`. Se añade un test para ambos formatos, día y noche.
2. **A2:** se restringe la muestra geométrica a celdas de imagen sin texto ni tablas internas, con `rowSpan == 1` y comienzo en los primeros 400 px CSS del documento; se descartan imágenes no cargadas, sin dimensiones o múltiples imágenes visibles. Se informa cuántas celdas quedan excluidas y cuántas no son medibles. **A2: límite abierto**; los resultados no prueban continuidad de toda la cabecera.
3. **Capturas:** `C1_SCREENSHOTS=1` es opt-in. Por defecto solo se guardan métricas; la salida se crea en un nuevo directorio temporal del sistema. `C1_SHOTS` permite otra ruta externa; se rechazan las rutas dentro del repositorio (incluida su ruta real, tras resolver enlaces). Se conserva `C1_NO_SCREENSHOTS=1` como veto explícito compatible con comandos anteriores. Nunca se guardan HTML ni párrafos extraídos ni se suben imágenes de páginas oficiales.
4. **Compatibilidad:** frontera de propiedad `(?<![\w-])`, que no confunde `--c1-inset` o `--margin-inline` con propiedades CSS lógicas. Se ejecutan las aserciones del mismo predicado del comprobador (8 casos prohibidos, 4 permitidos) antes de abrir el navegador.

## Comprobación real · Edge Chromium / Playwright

Node 22.16.0, viewport 411 × 900, 18 páginas oficiales del catálogo (6 por idioma), cada una en día/noche y zoom de documento 100/130 %. Resultado **72/72 OK**. El zoom del navegador no equivale a `WebView.textZoom` nativo. Las tres pruebas de estructura inesperada pasan: NO_PARAGRAPHS, SELECTOR_EMPTY, TEXT_HIDDEN; el estilo no queda retenido y el texto de los fixtures se conserva donde se compara.

| Idioma | Celdas excluidas por posición/rowSpan | Candidatas | Medibles | No medibles | Residual vertical ≤1 px | Máximo residual | Pares horizontales |
|---|---:|---:|---:|---:|---:|---:|---:|
| ES | 94 | 48 | 24 | 24 | 24 | 0 px | 0 |
| EN | 24 | 0 | 0 | 0 | 0 | — | 0 |
| PT | 96 | 48 | 24 | 24 | 24 | 0 px | 0 |

Las cifras son observaciones por configuración, no imágenes únicas. No se miden pares horizontales con el criterio nuevo. Las grandes alturas residuales anteriores eran de celdas de maquetación y ya no aparecen en la muestra. No se extrapola el cero a las celdas excluidas o no medibles ni a EN. Se conserva `width: 100%`: las 72 configuraciones alternativas con `width: auto` vuelven a producir métricas idénticas. Desbordamiento máximo ES 13,85 px CSS, EN/PT 0. No se cambia el CSS.

Contrastes de tokens: día 14,26:1 texto/enlace; noche 14,08:1 texto y 9,24:1 enlace. Los seis pies comprobados cumplen (mínimos 14,26:1 / 14,08:1); el aviso legal EN es visible; no se detecta aviso equivalente en los dos capítulos ES/PT seleccionados. Máximo de evaluación 269 ms en este PC, no una garantía para móviles.

### Reproducción y política de salida

En PowerShell con Node y Playwright disponibles:

```powershell
$root = Join-Path $env:TEMP 'c1-fix5c-browser-tools'
$env:C1_PLAYWRIGHT_MODULE = Join-Path $root 'playwright-core'
$env:C1_BROWSER_PATH = 'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe'
$env:C1_SHOTS = Join-Path $env:TEMP 'c1-fix5f-metrics'
Remove-Item Env:C1_SCREENSHOTS,Env:C1_NO_SCREENSHOTS,Env:C1_FIXTURE_ONLY -ErrorAction SilentlyContinue
& (Join-Path $root 'node.exe') --check tools/catechism/check_style.mjs
& (Join-Path $root 'node.exe') tools/catechism/check_style.mjs
```

Sintaxis correcta. `C1_FIXTURE_ONLY=1` sin ruta ni indicadores de captura produjo únicamente `fixtures.json` en TEMP. Una ruta `docs/tasks/FIX-5F-test-reject` se rechazó antes de crear el directorio. La ejecución real 98659 solo produjo `results.json` (127268 bytes), en `%TEMP%/c1-fix5f-metrics-669931a3fd4c482c8823044ae83413ca`. Cero PNG de vatican.va guardados en esta prueba. No se ensaya el opt-in sobre páginas oficiales: no hace falta copiar sus imágenes para validar estos remates.

## Validación Android

Ejecución 54482 bajo el bloqueo compartido y registro de daemon independiente (un trabajador): `:app:assembleDebug :app:testDebugUnitTest --tests com.example.CatechismStyleResultTest --tests com.example.AppLogTest --tests com.example.CatechismReaderLogicTest --tests com.example.CatechismReferenceLinksTest --tests com.example.CatechismCoverageTest --tests com.example.CatechismStructureCatalogTest`. **BUILD SUCCESSFUL**, 49 tareas (17 ejecutadas, 32 al día), 10 min 59 s. XML nuevos de las seis clases: **33/33 aprobadas, cero fallos, errores u omitidas**.

| Clase | Aprobadas |
|---|---:|
| CatechismStyleResultTest | 5/5 |
| AppLogTest | 5/5 |
| CatechismReaderLogicTest | 6/6 |
| CatechismReferenceLinksTest | 3/3 |
| CatechismCoverageTest | 4/4 |
| CatechismStructureCatalogTest | 10/10 |

No se ejecutó la suite completa. La corrección del mapeo de diagnóstico no altera la interfaz ni la estrategia de respaldo; no corresponde una nueva lámina de interfaz por regla 11. No se presentan capturas de páginas oficiales como evidencia de interfaz. `git diff --check` correcto.

## Entrega

No integrar el trabajo propio de Chaty; revisión independiente de Codex o del coordinador anterior. El permiso de escritura en origin ha sido comprobado por dry-run: HTTP 403. La entrega se publica en el fork.
