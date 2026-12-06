# FIX-5 · Catecismo: visor oficial

Rama de entrega: `ext/fix-5-catecismo`, fork de Jose. Base: `origin/CatholicGPT` en `7f38f124`. Decisión D1=b del 6-dic-2026. No se integra en `CatholicGPT` ni `main`.

**Estado: entrega parcial, no apta todavía para publicación.**

## Cambios

- Retirados los 30 `CatechismFullData*.kt` y los datos/modelos del lector y Compendio locales (4.231.532 bytes en total). Se mantiene `structure.json` y `source-pages.json`, sin modificar sus datos, con índice ES/EN/PT y los 2865 números.
- `CatechismSourceCatalog`: valida rangos contiguos, cobertura, idiomas, URLs únicas y origen exacto HTTPS `www.vatican.va`; resuelve el número y las páginas vecinas. Un catálogo inválido falla cerrado.
- `CatechismWebViewer`: cabecera con número y título del artículo, atribución, WebView sin acceso a archivos/contenido, sin cookies de terceros, sin contenido mixto y sin JS durante la carga. Tras cargar, una única búsqueda DOM desplaza al número exacto y desactiva JS al terminar. Si no se encuentra el número, permanece arriba. No se extrae ni almacena el texto. Navegación por páginas oficiales, marcador numérico y navegador externo; otros destinos se abren fuera al pulsar. Errores de carga principal/HTTP/TLS muestran el estado ilustrado y reintento.
- Índice local y búsqueda por títulos/números, hoja «Ir al número» con intervalo 1–2865, continuación por último número, rutas de preguntas, cursos, Biblia, plan y marcadores. Los días conservan marcado de progreso. No se cambian IDs persistidos de marcadores ni planes. La referencia vuelve al contexto de origen. La búsqueda global ya no indexa texto del Catecismo.
- Licencias y procedencia: enlaces oficiales en ES/EN/PT, no distribución local; el antiguo importador queda como verificador offline del catálogo y rechaza `--rebuild`. Se conserva el historial de procedencia. Se actualizaron las explicaciones del curso de Salmos que repetían texto de §§1174–1178 y 2639, con las mismas referencias y sin cambiar IDs.
- No se tocan novenas, coronillas ni oraciones, ni el trabajo de santos posterior. FIX-2 se entregó por separado; no se incorpora aquí su rama.

## Tags

Se conservan los tags del índice y navegación estructural (`catechism_screen`, `ccc_index`, `ccc_tree`, `ccc_node_*`, `catechism_part_*`, `ccc_search_input`, `catechism_continue`, `catechism_search_result_*`), y `reader_bookmark_toggle`, `plan_reading_0`, `plan_mark_done`, `foundation_ref_open_*`, `study_source_*`.

Nuevos: `catechism_viewer`, `catechism_viewer_offline`, `catechism_viewer_title`, `catechism_viewer_prev`, `catechism_viewer_next`, `catechism_viewer_open_browser`, `catechism_viewer_retry`, `catechism_goto_open`, `catechism_goto_sheet`, `catechism_goto_input`, `catechism_goto_button`.

Retirados con el lector local: `catechism_reader_title`, `catechism_reader_scroll`, `catechism_article_*`, `catechism_chapter_progress`, `catechism_reading_progress`, `catechism_contents_*`, `catechism_cross_references*`, `ccc_breadcrumb`, `paragraph_prev_button`, `paragraph_next_button`, controles de tamaño y narración, `back_to_catechism_index`, `back_to_catechism_outline`, `catechism_back_to_index`, `catechism_key_*`, `catechism_open_compendium`, `catechism_open_formulas`, `catechism_formulas_title`, `compendium_*`, `catechism_source_*` y `foundation_ref_text_ccc_*`. La búsqueda de texto y su lista de coincidencias dejan de existir; la búsqueda de títulos y números sustituye ese comportamiento.

## Validación

- `assembleDebug`: BUILD SUCCESSFUL (2m 23s) en Windows, JDK 21, Gradle wrapper 9.3.1, SDK local; compilación serializada. Sin firma de producción ni APK histórico modificado.
- Comparación offline de catálogo con procedencia mediante PowerShell: ES 107, EN 368, PT 27 páginas; 2865 números por idioma, sin huecos ni mapeos discrepantes. ES §512 → `https://www.vatican.va/archive/catechism_sp/p122a3p3_sp.html`. No quedan fuentes `CatechismFullData*.kt`.
- Primer APK debug: búsqueda de nueve prefijos de 100 caracteres (o longitud disponible) de §§1, 1234 y 2865, ES/EN/PT, extraídos del commit base y contrastados con los DEX y assets de texto: cero coincidencias. El muestreo no es una certificación de ausencia de toda cita residual.
- Tests adaptados a la navegación y catálogo. `compileDebugUnitTestKotlin` completó durante el primer intento dirigido. La ejecución quedó bloqueada en Robolectric/Compose, esperando inactividad durante el desplazamiento a planes (`ReadingPlansUiTest.launch`); se terminó únicamente el proceso propio. Sin XML de resultados ni capturas nuevos. Se simplificó la entrada del test a `AppDestination.PLANS` para evitar ese desplazamiento. Los últimos ajustes de tags y tests necesitan recompilación y ejecución.
- Arnés pendiente: `:app:testDebugUnitTest --tests 'com.example.screenshots.CatechismScreenshotTest' -Pshots.lang=es` (repetir `en`, `pt`, y `es -Pshots.scale=1.3`). Los cinco estados en ambos temas quedan definidos en el test, pero no se han producido ni inspeccionado imágenes nuevas. No se ejecutó la suite completa.
- El verificador Python no se ejecutó por no disponer de Python en el equipo Windows; se comprobó el mapeo equivalente con PowerShell.

## Incidencia bloqueante para publicación

El barrido de prefijos de párrafos históricos sobre los assets y fuentes detectó además `app/src/main/assets/novenas/012.json`, día 8, en la enseñanza de la Iglesia (CIC/CCC 2697, ES/EN y su traducción PT; duplicada en meditation/prayer). No se modifica aquí porque el inbox reserva las novenas a otro agente. El coordinador debe encargar la sustitución del extracto por una referencia/enlace o una paráfrasis editorial autorizada, preservando la oración fiel. Hasta que se corrija, no declarar que el APK está libre de todo fragmento del Catecismo ni aprobar publicación. Revisar también las correcciones al curso de Salmos al integrar FIX-2 para no reintroducir el texto.

No se ha verificado el desplazamiento en la web real ni el teléfono. El arnés usa `LocalInspectionMode` para simular sin conexión y nunca necesita acceso a vatican.va. El crítico Opus y la verificación final del coordinador siguen pendientes.
