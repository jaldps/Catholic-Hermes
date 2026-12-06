# Santos del mundo en la app · REPORT (coordinador)

Rama `integ/world-saints`, desde `origin/CatholicGPT` (`47364223`). Encargo: [SAINTS-WORLD-UI](SAINTS-WORLD-UI.md), más N3 de [FIXES-CRITICA-INTERFAZ-3](../review/FIXES-CRITICA-INTERFAZ-3.md). Lo hizo el coordinador porque Codex se quedó sin cuota.

## Qué cambia

**Catálogo (`SaintsCatalog.kt`, `SaintProfile.kt`).**
- Nuevo `SaintsCatalog.world: List<WorldSaint>`, leído de `saints-world-americas.json` y `saints-world-asia-africa-oceania.json`. No entra en `byKey`, así que el santo del día sigue siendo el del Calendario Romano General.
- Un archivo que falta o está mal formado se ignora y se registra con `AppLog`, como los trimestres.
- Se descarta una entrada sin clave, sin nombre o con fecha imposible, y una clave ya usada.
- Una región desconocida va a «Otras». Solo una fuente `https://` se convierte en enlace.
- `worldOn(month, day)` y `worldByKey`.
- Entra `saints-world-americas.json` de Chaty (`4e315b54`), aprobado con cambios en [FIXES-CRITICA-CONTENIDO-4](../review/FIXES-CRITICA-CONTENIDO-4.md). Los cambios (M1, M2 y los L) se los pide su buzón.

**Santos (`SaintsScreen.kt`, `SaintsWorldText.kt`).**
- Arriba, «Calendario general / Santos del mundo» (`saints_scope_general`, `saints_scope_world`). Al 130 % usa «General / Del mundo». Si no hay ningún archivo del mundo, el selector no aparece.
- En «Santos del mundo»: chips de región (`saints_region_all`, `saints_region_<id>`). Solo salen las regiones que tienen santos, para no llevar a una lista vacía; hoy son Américas, Brasil, Europa, África, Asia y Oceanía.
  - Lista agrupada por región (`saints_region_header_<id>`). Con una región elegida, el chip ya la nombra y no se repite el encabezado.
  - Cada fila lleva «país · fecha», con tag `saint_row_<key>`.
- **Búsqueda:** `saints_search` busca en los dos ámbitos. Los resultados van bajo «Calendario general» (`saints_results_general`) y «Santos del mundo» (`saints_results_world`). Mientras se busca, el selector se oculta.
- **Ficha:** reutiliza `saint_detail`. Para un santo del mundo, el antetítulo es «país · fecha» y hay una tarjeta con:
  - `observance` tal cual (`saint_observance`);
  - «Canonización: papa León XIV, 2025», con su enlace (`saint_canonized`; se anuncia «Se abre en el navegador»).
  
  La redacción es neutra en género y vale también para grupos de mártires. Los nombres de los papas se dicen en cada idioma. No se usa la imagen de ningún otro santo.
- **N3:**
  - Con un mes filtrado, no se repite el encabezado del mes.
  - Al borrar la búsqueda se vuelve al mes que había.
  - La lista abre en el mes del santo con el que se entra (búsqueda, «También hoy»). En tableta, la ficha inicial es la primera del mes en pantalla.
- **Horizontal:** el filtro de mes sigue en la hoja; en «Santos del mundo» no hay botón de filtros y las regiones van en la lista.

**Inicio (`HomeScreen.kt`, `MainApp.kt`).**
- «También hoy» va debajo del santo del día, dentro de «Más para hoy», que es donde está el santo. Lleva una fila por santo del mundo con nombre y país (`home_also_today`, `home_also_today_<key>`).
- Si no hay ninguno, no se muestra nada.
- La fila abre la ficha; al volver se regresa a Inicio.

**Búsqueda global (`SearchSources.kt`).** Los santos del mundo entran en el grupo de santos, con «país · fecha» como subtítulo.

## Pruebas (sin la suite larga)
- Nuevos:
  - `SaintsWorldCatalogTest` (4): carga, archivos que faltan o están rotos, archivos incluidos con recuento leído del JSON sin claves repetidas, y textos de canonización.
  - `SaintsWorldUiTest` (5): selector, región, ficha, búsqueda en los dos ámbitos, N3, y «También hoy» con y sin santos.
  - `GlobalSearchIndexTest.saintsOfTheWorldAreSaintsWithTheirCountry`.
- Verdes: `SaintsCatalogTest`, `SaintsScreenTest`, `SaintsLandscapeL5Test`, `TabletLayoutTest` (44), `GlobalSearchIndexTest`.
  - Tres fallos anteriores, por la apertura en el mes en curso, quedan arreglados: `SaintsScreenTest` en Lumen, los dos de `SaintsLandscapeL5Test` y los de santos de `TabletLayoutTest`.
  - Se añade el gancho `saintsStartMonthForTests`, y el test horizontal ya no corre en vertical.
- **Capturas:** `FullAppScreenshotTest` con `-Pshots.only=saints,home -Pshots.details=true -Pshots.date=2026-01-04`, en ES, PT y ES al 130 %. Son nuevas las vistas `saints_*_world`, `_world_region`, `_world_detail` y `home_*_saint_today`. `-Pshots.date` es una propiedad nueva del arnés.

**Fechas adicionales (decisión de Jose, Narcisa el 8 y el 9 de diciembre).**
- Campo opcional `alsoOn: [{month, day}]`, justo después de `day`. Lo aceptan el validador y el catálogo, que descarta fechas imposibles o repetidas.
- `worldOn` lista la misma ficha una vez en cualquiera de sus fechas; en Santos y en la búsqueda sigue habiendo una sola ficha.
- Entra la entrega `ext/saints-world-americas-2` de Chaty (`05037072`), y se añade `alsoOn` a Narcisa (12/9).

## Crítica de interfaz (Opus) y correcciones (`a6f9f8f5`)
- **Primera ronda:** APROBADO CON CAMBIOS, con M1–M5 y L1–L12.
- **Corregido:**
  - **M1:** las fuentes web ya no muestran la URL cruda. Son enlaces con el nombre del sitio, numerados si se repite el sitio («vatican.va (1)»). Las citas siguen como texto (`sourceLabels`).
  - **M2:** la canonización es un `AppTextButton` con icono de abrir fuera y se anuncia «Se abre en el navegador».
  - **M3:** en tableta, la ficha inicial sigue al ámbito y a la región.
  - **M4:** la búsqueda es perezosa y se memoriza con `remember`.
  - **M5:** mientras se busca no hay chips de mes.
  - **L1:** subtítulo en plural de «Más para hoy».
  - **L2:** alineación del rótulo «También hoy».
  - **L3:** fechas con espacio duro.
  - **L4:** antetítulo «Calendario Romano General» solo cuando no hay santos del mundo.
  - **L9, L11 y L12:** comentario, mes del arnés y comillas tipográficas.
- **No aplicado:**
  - L5, «Mundo» compacto: lo decide Jose; se queda «Del mundo».
  - L6 y L7: menores.
  - L8: `SearchSources` repite el formato de fecha.
  - L10: solo en parte.
- Pruebas añadidas: `sourceLabels`, `alsoOn` (Narcisa una vez el 8 y una vez el 9 de diciembre) y la vuelta al mes. `SaintsWorldCatalogTest` 5 y `SaintsWorldUiTest` 6, en verde.

## Confirmación del crítico (ronda 2)
- Pidió un cambio: al 130 % el enlace de canonización perdía el icono. `AppTextButton` ahora da `weight(1f, fill = false)` al texto (`AppComponents.kt`), así que el icono se mantiene aunque el texto ocupe dos líneas. Los nombres de los papas van con espacio duro («Pablo VI»). Comprobado en `saints_*_es_scale_130_*_world_detail`.
- Con eso queda **APROBADO**.
- Seguimientos menores:
  - El 9 de diciembre la ficha de Narcisa dice «8 de diciembre»; el texto de celebración explica las dos fechas.
  - En Kateri, «(también fecha del Dicasterio)» no dice a qué fecha se refiere.
