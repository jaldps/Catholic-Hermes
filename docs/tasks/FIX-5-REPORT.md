# FIX-5 · Catecismo: visor oficial

Rama de entrega: `ext/fix-5-catecismo`, fork de Jose. Base: `origin/CatholicGPT` en `7f38f124`. Decisión D1=b del 6-dic-2026. No se integra en `CatholicGPT` ni `main`.

**Estado: entrega parcial, no apta todavía para publicación.**

## Revisión 2 · validación local

- Recompilación de `7067df23`: `assembleDebug` y los cuatro tests dirigidos, `BUILD SUCCESSFUL` (4m 6s). XML: `CatechismCoverageTest` 4/4, `CatechismReaderLogicTest` 6/6, `CatechismStructureCatalogTest` 10/10, `GlobalSearchIndexTest` 10/10. Total 30/30, sin errores ni omisiones.
- APK debug regenerado: 157.358.894 bytes, SHA-256 `1E300D43D1F6610FEBB8DF65640699284DC12EAE798DFF6537AA418049A25A2A`. 909 entradas DEX/assets de texto examinadas: cero coincidencias para los nueve prefijos requeridos y para la clase retirada. No sustituye la revisión de las citas residuales.
- Reparación del arnés: saltos a las claves de las listas lazy en lugar de desplazamientos por búsqueda que bloqueaban la espera de Compose/Robolectric en Windows. La hoja «Ir al número» se captura desde su ventana modal sobre la actividad, no desde la actividad sola. Sin cambios en producción.
- Evidencia en `FIX-5-shots/`: índice, hoja numérica, visor sin conexión, referencia de pregunta y día del plan, ambos temas, ES/EN/PT (30 PNG generados con los tres ensayos satisfactorios). La revisión visual de muestras confirma la hoja real, atribución, acción de reintento, referencias y rango del plan. El selector compacto de referencia muestra parte del título largo; la tarjeta inmediatamente inferior lo muestra entero. El botón flotante de retroceso puede solaparse con el encabezado de una sección al desplazar la pregunta (remitir al crítico).
- ES al 130 %: 10 PNG adicionales, 40 capturas en total. Los cuatro primeros estados por tema se generaron antes de una aserción de margen del arnés en la tarjeta de plan; las dos capturas del plan se generaron después de corregir esa aserción usando la acción semántica de la tarjeta. Las muestras del visor, hoja y plan al 130 % muestran los controles y textos principales completos. No se declara verde la ejecución conjunta: se bloqueó posteriormente en `ReadingPlansUiTest.catechismDaysNameTheDivisionOfTheBookTheyBelongTo` (línea 136, espera de inactividad de Robolectric después del cambio de día). Se terminó exclusivamente nuestro proceso Gradle, sin afectar otras ramas. Las pruebas dirigidas de retorno, marcado y referencias quedan sin resultado final; el crítico y el coordinador deben verificarlas. No se hizo suite completa ni prueba de teléfono.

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
- Arnés original pendiente en la primera entrega; sustituido por la evidencia de la revisión 2, arriba. Los cuatro casos de navegación dirigidos todavía requieren un resultado completo.
- El verificador Python no se ejecutó por no disponer de Python en el equipo Windows; se comprobó el mapeo equivalente con PowerShell.

## Incidencia bloqueante para publicación

El barrido de prefijos de párrafos históricos sobre los assets y fuentes detectó además `app/src/main/assets/novenas/012.json`, día 8, en la enseñanza de la Iglesia (CIC/CCC 2697, ES/EN y su traducción PT; duplicada en meditation/prayer). No se modifica aquí porque el inbox reserva las novenas a otro agente. El coordinador debe encargar la sustitución del extracto por una referencia/enlace o una paráfrasis editorial autorizada, preservando la oración fiel. Hasta que se corrija, no declarar que el APK está libre de todo fragmento del Catecismo ni aprobar publicación. Revisar también las correcciones al curso de Salmos al integrar FIX-2 para no reintroducir el texto.

No se ha verificado el desplazamiento en la web real ni el teléfono. El arnés usa `LocalInspectionMode` para simular sin conexión y nunca necesita acceso a vatican.va. El crítico Opus y la verificación final del coordinador siguen pendientes.
