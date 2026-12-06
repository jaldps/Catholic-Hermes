# FIX-5 · El Catecismo pasa a visor de vatican.va (Chaty, tras FIX-2)

**Decisión de Jose (D1 = b, 6-dic).** La app no publica el texto del Catecismo (© Libreria Editrice Vaticana). Conserva el índice, los números y la navegación, y cada párrafo se lee en la página oficial de vatican.va, dentro de un visor de la app. Bloquea la publicación.

Rama `ext/fix-5-catecismo` en tu fork, desde `origin/CatholicGPT`, con `FIX-5-REPORT.md`. Sin suite larga: compilar, tests dirigidos y capturas del arnés (ES/EN/PT, Día y Noche, ES al 130 %). El coordinador lo revisa con el crítico Opus.

## Datos que ya existen

- **`assets/catechism/structure.json`:** índice completo con títulos en ES/EN/PT y rangos de párrafos (T-036). Se queda.
- **`assets/catechism/source-pages.json`**, nuevo, generado por el coordinador desde `docs/content/catechism-provenance.json`:
  - por idioma, una lista `{from, to, url}` que cubre del 1 al 2865;
  - ES tiene 107 páginas, EN 368 y PT 27;
  - es la página oficial donde está cada párrafo.
- **Se quitan** `data/repository/CatechismFullData*.kt` (el texto de la LEV, unos 4 MB) y lo que solo sirva para leerlo.

## Qué hacer

1. **Visor.** Una pantalla `CatechismWebViewer` con `AppDetailHeader` y el título del nodo del índice: «Párrafo 1234 · {título del artículo}».
   - **Contenido:** un `WebView` que carga la `url` del párrafo.
     - Solo se permite `https://www.vatican.va/`. Los enlaces a cualquier otro sitio se abren fuera, en el navegador.
     - JavaScript solo para localizar el párrafo: al terminar la carga, buscar el bloque cuyo texto empieza por el número y hacer `scrollIntoView`. Si no lo encuentra, se queda arriba sin error.
     - Sin cookies de terceros.
   - **Pie** con `AppReadingBar`, con estas acciones:
     - «Anterior» y «Siguiente», que pasan a la página oficial anterior o siguiente según `source-pages.json`;
     - «Marcar», que guarda el número del párrafo (T-076);
     - «Abrir en el navegador».
   - **Sin conexión:** estado vacío con ilustración: «Para leer el texto oficial necesitas conexión», con el número, el título del artículo y «Reintentar». Nunca una página de error del WebView.
   - **Atribución visible:** «Texto: Libreria Editrice Vaticana · vatican.va».
   - **Tags:** `catechism_viewer`, `catechism_viewer_offline`, `catechism_viewer_prev`, `catechism_viewer_next` y `catechism_viewer_open_browser`.
2. **Índice** (`CatechismScreen`): sigue igual de navegable, por partes, secciones, capítulos y artículos con sus rangos. Al tocar un artículo o un número, se abre el visor en su primer párrafo.
   - «Ir al número»: un campo que acepta 1–2865 y abre el visor.
   - Se conservan las tags existentes de la lista. Las del lector de texto que ya no existe se documentan en el REPORT.
3. **Quien abría el texto, ahora abre el visor:**
   - las referencias «CIC/CEC n» de las 101 preguntas (`DoctrineQuestions.kt`), los cursos y la Biblia (`BibleScreen.kt`): número más título del artículo, y al tocar, el visor;
   - el plan de lectura del Catecismo (T-029): el día muestra su rango («Párrafos 512–534 · {artículo}») y «Leer» abre el visor en el primero; el día se marca como leído igual que hoy;
   - los marcadores de párrafos del Catecismo (T-076) se conservan: guardan el número y abren el visor;
   - en la búsqueda (`SearchSources.kt`) se quita la búsqueda en el texto; se busca por número («1234») y por títulos del índice.
4. **Lo que no vuelve:** «Escuchar» y el tamaño de letra propio del texto del Catecismo. Lo decidió Jose al elegir el visor.
5. **Documentación:**
   - `docs/content/catechism-provenance.json` dice que la app ya no incluye el texto y solo enlaza;
   - en Licencias, la línea del Catecismo pasa a ser «enlaces a vatican.va».
6. **Comprobación del coordinador:** ningún fragmento del texto del Catecismo queda en el APK. Se verifica buscando frases de los párrafos 1, 1234 y 2865 en los tres idiomas dentro de `classes*.dex` y `assets`.

## Tests y capturas

**Tests:**
- `source-pages.json` cubre del 1 al 2865 en los tres idiomas sin huecos;
- un número da su URL correcta, por ejemplo 512 en ES → `p122a3p3_sp.html`;
- el plan, el marcador y la referencia de una pregunta abren el visor con el número correcto;
- sin conexión aparece el estado vacío. El WebView se simula: los tests no salen a la red.

**Capturas:**
- índice;
- «Ir al número»;
- visor sin conexión, que es lo que puede capturar el arnés;
- una referencia en una pregunta;
- el día del plan.

Todas en ES/EN/PT, Día y Noche, y ES al 130 %.
