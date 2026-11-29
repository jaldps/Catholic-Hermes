# T-074 · Leer y sus lectores en Catholic1

## Revisión 1 (respuesta a la crítica de ronda 1, rama `ext/T-074-coord`)

Base de la ronda 1: `origin/CatholicGPT` @ `291402f` (L16: la línea de la base de Codex de abajo describe solo su entrega de la portada). Un commit por punto. Cada uno compiló con `:app:compileDebugKotlin`. Las capturas (`appleLight`, `appleDark` y `catholic1GlyphSheet`, en ES) terminaron con BUILD SUCCESSFUL. No se ejecutó ninguna suite.

| Punto | Qué se hizo | Commit |
|---|---|---|
| **M1** salto a versículo | El salto deja el versículo a `top + 72 dp`, como en el Catecismo. Al saltar se avisa al scaffold de que el banner se ha ido, y la barra compacta aparece (antes quedaba texto bajo la hora). Se hizo lo mismo en el Catecismo. | f316616 y el commit de capturas |
| **M2** citas del Catecismo | `CatechismScreen(onOpenBible = …)` es opcional. Las citas bíblicas de los párrafos («Mt 28,19-20») y de la «Escritura clave» son enlaces (`LinkAnnotation`), en `accent` y subrayadas, no solo por color. Las reconoce `BibleReferenceQuery`, el mismo analizador que el buscador. Las fuentes que no son bíblicas (DV, Padres) siguen como texto. Están cableadas desde el Catecismo de Leer, que vuelve al Catecismo al salir del lector, y desde `MainApp.kt`, con una línea: `onOpenBible = onOpenBible`. Límite: las abreviaturas que la app no conoce («1 Tm», por ejemplo; sí conoce «1 Tim» y «1 Timoteo») quedan sin enlace. | 9224abe |
| **M3** navegación coherente | Un plan abierto desde Leer lleva sus lecturas del Catecismo al Catecismo dentro de Leer, en el párrafo, y el dock sigue en Leer. Atrás vuelve al plan. Los números 4 y 5 son ahora `LeerPlansTab` y `LeerCatechismTab`. Lo correcto (callbacks de `MainApp` y un enum) sigue pendiente para el coordinador. | 7d2fc8d |
| **M4** lección en horizontal | El banner sale solo en vertical. En un teléfono horizontal el título va en línea, como en el lector bíblico. | 02c0c24 |
| **M5** Misa duplicada (dueño) | Se quita la fila «Lecturas de la Misa» de la raíz. Se entra por el segmento Biblia \| Misa \| Estudio. El tag `bible_mass_entry` desaparece con ella: era nuevo en T-074 y ningún test lo usa. L2 deja de aplicar. | 32d923b |
| **M6** barra única y capa compartida | Hay tres piezas nuevas en la capa compartida, y otro commit las adopta en Biblia y Catecismo (detalle debajo de la tabla). | c1569f6, 1be86c4, 3d552b6, 0a48073 |
| **M7** «Marcar» (dueño) | No se implementa: se hará en T-076. La barra ya tiene un hueco `third` libre para ese botón. | — |
| **M8** capturas | Antes de cada método se borran el sitio de lectura (Biblia y Catecismo) y el progreso de los planes. Día y Noche salen en el mismo estado. Hay capturas nuevas (lista debajo de la tabla). | test de capturas |
| **M9** anillo del plan | La cifra cuenta los días leídos: «0 leídos», «1 leído» (EN «read», PT «lidos»). Ya no contradice «Día 1 de 365». | f316616 |

Detalle de **M6**:
- `AppReadingBar` (`AppComponents.kt`):
  - una sola píldora opaca, con sombra P3 de día;
  - Escuchar como único oro, «Aa» y el hueco `third` para «Marcar» (T-076);
  - huecos `start`, `center` y `end` para los controles propios de cada lector;
  - un velo del lienzo de 24 dp encima de la barra y hasta el borde de la pantalla (L14).
- La adoptan:
  - el lector bíblico: anterior · capítulo y progreso · Escuchar · Aa · siguiente, con todos los tags;
  - el Catecismo: Contenido · Aa. No tiene narración, así que no hay Escuchar.
- `AppSearchBar(clearLabel, clearTag)`: «Borrar», «Clear» o «Limpar». TalkBack ya no dice «Clear» en ES ni en PT. El Catecismo deja su campo propio y usa el común, con `search_clear_button`.
- `AppIconSlot.MASS`: un cáliz propio (copa, nudo, pie; trazo 1,75; contorno y relleno). Va en el pozo de la tarjeta «Misa de hoy». A 24 dp recuerda un poco a un reloj de arena: el dueño aprueba el glifo.

Capturas nuevas de **M8**:
- la raíz después de leer, con la barra en `accent`;
- el salto a Jn 1,14;
- «Continuar la lectura» en el Catecismo;
- una fila «Leído» con ✓;
- la lámina de glifos con el cáliz.

Las hojas «Aa», de versículo y de capítulos se abren en su propia ventana (`Dialog`). Esta captura no las pinta, así que siguen sin evidencia. Hacen falta capturas del teléfono.

**L hechos:**
- textos: «Comienza aquí», «Continuar la lectura» (Leer y Catecismo), EN «In progress» y «Plan in progress»;
- rangos con raya corta (14–17) al mostrarlos en cursos;
- tarjeta de Leer: chevron (L4) y 12 dp antes de la cápsula sin imagen (L3);
- `p.brand` directo (L6);
- descripción de planes en `subhead` (L1);
- «Leyendo ahora» para TalkBack en la Misa (L12);
- velo bajo la barra (L14);
- la base corregida (L16).

**Siguen abiertos:**
- L5: `AppIconWell(text)`;
- L7: la cita repetida en la lección y los dos «completar»;
- L10 y L11: antetítulos;
- L13: cristal restante;
- L15: riesgo de tests no ejecutados, sobre todo `CatechismIndexTest`, que exige un solo `ccc_breadcrumb`. Hay dos sitios, bajo el título y fijado, y solo uno se compone a la vez;
- L17: `waitUntil`;
- la imagen por curso (decide el dueño).

**Tags:** `git diff 7e1b6e5 -- app/src/main | grep -E '^-.*(testTag|tag = )'`. Cada línea quitada vuelve a estar en el código, salvo `bible_mass_entry`, que se quita con la fila (M5). Las que pasan a la barra común (`prev_chapter_button`, `next_chapter_button`, `bible_reader_listen`, `bible_reader_text_button`, `catechism_contents_button`, `catechism_appearance_button`) y al buscador común (`ccc_search_input`, `compendium_search_input`, `search_clear_button`, `bible_search_input`) llegan como parámetros `*Tag`.

Capturas renovadas en `T-074-shots/` (mismos nombres) y nuevas: `leer/*-tras-leer`, `lector-capitulo/*-salto-jn-1-14`, `catecismo/*-continuar`, `planes/*-dia-leido`, `glifos/caliz.png`.

---

Base de la entrega de Codex (pantalla 1): `fork/ext/T-073` en `80755a5`. Consulté el buzón, `AGENTS.md`, el informe de T-073 y la especificación aprobada `CATHOLIC1.md`. La URL de la maqueta devolvió la página contenedora y no pude verificar el contenido de la maqueta en ella. Usé el plano escrito §7.

## 1. Leer (Codex, `ext/T-074` @ `10fe098`)

«Leer» sigue el banner común y el selector Biblia, Misa y Estudio. La tarjeta destacada abre el libro y capítulo guardados o Juan 1 en la primera visita. Su control de audio sigue disponible si falla la imagen. De noche se ve marfil con glifo marino. La primera revisión detectó el recorte del rostro de San Juan y reajusté el encuadre. Debajo van Misa, el buscador, el canon y sus libros. El filtro ya identifica el índice y los Testamentos usan `title3`. Tras los libros quedan Catecismo y los planes, que abren las pantallas existentes. Al volver de una lectura de un plan bíblico se conserva su día.

Capturas verticales al 60 % en [leer](T-074-shots/leer), Día y Noche, arriba, desplazada y al final del índice. Los métodos de captura acotados `appleLight` y `appleDark` completaron correctamente y la compilación Kotlin terminó en ese mismo perfil.

El crítico señaló que el acceso a Misa y su segmento comparten destino. Conservo los dos porque T-074 pide la fila en el plano y el selector de tres opciones. El coordinador puede decidir si se unifican en una revisión posterior. Los tags `bible_continue_reading`, `bible_hero_photo`, `bible_continue_title` y `bible_continue_listen` se movieron a los elementos equivalentes de la tarjeta común.

### 1b. Revisión del coordinador sobre la entrega de Codex (29-nov)

La portada de Codex se trajo tal cual al árbol de trabajo (`cherry-pick -n 10fe098`) y se revisó contra el encargo. Se conserva entera; solo dos ajustes:
- «1 capítulos» → «1 capítulo» (Filemón, Judas, Abdías…), en los tres idiomas.
- La fila «Lecturas de la Misa» lleva como subtítulo la celebración del día («Sábado de la semana XXXIV del Tiempo Ordinario»), o el tiempo litúrgico si no hay; así no es solo un duplicado del segmento.
- Capturas renovadas (mismos nombres) en [leer](T-074-shots/leer): `dia`, `dia-desplazado`, `dia-accesos` (Catecismo y Planes al final), `dia-catecismo-desde-leer`, y lo mismo de `noche`.

Sigue abierto, para el dueño: la fila «Lecturas de la Misa» y el segmento «Misa» llevan al mismo destino (§1.3 «cada cosa una vez» frente al plano de §7). La fila usa el icono de Calendario (`PILGRIMAGE`), que se parece al de Planes (`EventNote`): ver peticiones.

## 2. Lector de capítulo y de la Misa (`BibleScreen.kt`, `CrossReferenceViews.kt`)

**Capítulo**
- Cabecera: el banner de detalle común (`AppDetailHeader`, con flecha y sin logo) y el título «San Juan 1» en `title1` debajo (`bible_reader_title`). Desaparece el título propio «Capítulo N»; la edición elegida (`bible_active_edition`, abre el selector) y el resumen del libro en el capítulo 1 siguen debajo.
- Hoja de lectura opaca en `surface`, un solo papel a lo largo del capítulo (cada versículo es una porción de `groupedItem`), serif `reading`, con margen interior de 20 dp. Su ancho máximo es la medida de `appReadingMeasure()` (66 caracteres) más los márgenes, nunca 640 dp. En un teléfono de 411 dp la pantalla es más estrecha que esa medida y caben unos 45 caracteres por línea: la medida es un tope, no se puede alcanzar en vertical.
- Números de versículo en `accent`. El punto del comentario patrístico, en `accent`. Se conservan el lavado del versículo marcado y del que se está leyendo, el toque que abre la hoja del versículo y todos los tags (`verse_N`, `bible_reader`…).
- Barra inferior: opaca (`appContentSurface` + sombra P3 de día, sin sombra de noche), con anterior · capítulo y progreso (ahora en `accent`) · **Escuchar** (único oro) · **Aa** · siguiente. Tags intactos.
- Hojas: el capítulo actual de la hoja de capítulos y la fuente elegida en «Aa» pasan del oro a `brand` (como el segmento elegido), para que no haya un segundo oro.
- Al abrir el lector (o cambiar de capítulo o de segmento) el banner aparece entero: la barra compacta del scaffold seguía el desplazamiento acumulado de la portada y se pintaba encima del banner; se reinicia como ya hacía el Catecismo.
- Horizontal: sin cambios de diseño. El estudio de referencias en horizontal sigue con su columna compacta (sin banner) y la `CrossReferenceStudy` no se ha tocado.

**Misa**
- La Misa es un segmento de la raíz «Leer», así que comparte su cabecera (banner, «Leer» en `largeTitle` y el segmentado). No lleva banner de detalle propio.
- «Misa de hoy»: tarjeta común (`AppCard`), con la Última Cena como imagen de contenido recortada en su marco (sin degradado sobre la foto), fecha, título en `title2`, píldora `surface.sunken` con el punto del tiempo litúrgico y la celebración.
- **Escuchar las lecturas** pasa a botón principal: es el único oro de la vista. «Ir a la lectura» sigue igual.
- Cada lectura va en su hoja de lectura (`AppCard`, medida de §3): rótulo, cita en `title3`, encabezado del Vaticano, texto en `reading`. El ℟ del salmo y la marca de «leyendo» pasan del color litúrgico a `accent` (el color litúrgico queda solo en el punto del tiempo).
- Reflexión homilética, en la misma hoja. Esqueleto de carga en `surface.sunken`.
- Se conservan sin cambio el texto del Vaticano, la atribución «Fuente: Vatican News · vaticannews.va» (`mass_source_attribution`), el enlace «Abrir en Vatican News» (`missal_open_vatican`), la nota local y la selección incluida.

**Referencias cruzadas (`CrossReferenceViews.kt`)**: la franja de arcos y el comentario patrístico pasan a `AppCard`; el texto del versículo en la hoja usa la medida de lectura. Resto, igual.

Capturas: [lector-capitulo](T-074-shots/lector-capitulo) (`dia`, `dia-desplazado`, `noche`, `noche-desplazado`) y [misa](T-074-shots/misa) (ídem).

## 3. Catecismo (`CatechismScreen.kt`)

**Índice**
- Filas con pozo de icono de 48 dp (`AppIconWell`) en Compendio, Fórmulas y en las filas «Leer» del árbol. Las cinco divisiones del libro llevan un pozo con su numeral (P, I, II, III, IV), decorativo (sin semántica: la fila ya lo dice).
- «Continuar leyendo» pasa a `AppCard(featured = true)`, la única tarjeta destacada, con el icono en `accent` y la barra en `accent`.
- Encabezados en `title3` (ya lo estaban). El buscador conserva su implementación propia, ahora con la forma `field` del común (ver peticiones: `AppSearchBar` no admite la etiqueta ni el tag del botón de borrar).

**Lector**
- Banner de detalle común y el título de la sección en `title1` debajo (`catechism_reader_title`). Debajo, la ruta en el libro (`ccc_breadcrumb`, que abre el índice de la parte), «§§ 1–25 · 25 párrafos» y la Escritura clave.
- Al desplazar, la ruta se fija bajo la barra compacta, sobre el lienzo, con la línea de progreso en `accent`, como antes.
- La misma hoja de lectura que la Biblia: un solo papel en `surface` a lo largo de la sección, `reading`, medida de §3. Los números de párrafo van en `accent`; las citas, en tinta secundaria.
- El salto a un párrafo (enlace profundo, búsqueda) deja el párrafo bajo la barra compacta y la ruta fijada.
- **No hecho:** «las referencias son pulsables». El Catecismo no recibe ninguna forma de abrir la Biblia (`MainApp.kt` llama a `CatechismScreen` sin callback y no puedo tocarlo). Ver peticiones.

Capturas: [catecismo](T-074-shots/catecismo) (`*-indice`, `*-indice-desplazado`, `*-lector`, `*-lector-desplazado`, de día y de noche).

## 4. Cursos bíblicos y lección (`ScriptureStudyScreen.kt`)

- Lista: tarjetas opacas con sombra P3. El curso en marcha (empezado y sin terminar) es la tarjeta destacada (baño marfil o tono cálido de noche) con «En curso ·» delante del progreso y el icono en `accent`; el curso elegido lleva el contorno `brand`. **Imágenes:** los cursos no tienen imagen propia en los datos; no he asignado cuadros arbitrarios. Si el dueño quiere imagen por curso, hace falta elegirla (dato de contenido).
- Filas de lección: círculo numerado en `surface.sunken`, o verde con ✓ y «Hecha» para TalkBack.
- Lección: banner de detalle común con «Lección N» y el título en `title1` (`study_lesson_title`). «Marcar como hecha» pasa a botón con contorno `brand` (verde al completarla). Se conserva el desplegable `lesson_section_picker` con Leer · Comprender · Fuentes · Repasar · Orar · Mis notas, con los mismos índices.
- El pasaje y los apartados «Profundizar» van en la hoja de lectura (`AppCard`, `reading`, medida de §3). Escuchar es secundario; el único oro es «Guardar y completar lección». Píldoras del Catecismo, pasos de la lectio y campo de notas en `surface.sunken`.

Capturas: [cursos](T-074-shots/cursos) (`*-lista`, `*-leccion`, `*-leccion-desplazada`).

## 5. Planes de lectura (`ReadingPlansScreen.kt`)

- Lista: el primer plan empezado es la tarjeta destacada, con «Plan en curso», su línea de progreso y el anillo de §5.9 (72 dp, pista `line`, arco `accent`, cifra en `title1` y «días» en `footnote`). El anillo no se lee dos veces con TalkBack (la línea de progreso ya lo dice). Los demás planes, como estaban.
- Plan: el progreso pasa a tarjeta destacada con el anillo. Las lecturas del día son filas con pozo de icono (Biblia o Catecismo); un día leído muestra un ✓ en el pozo **y** la palabra «Leído» en el subtítulo, no solo color.
- «Ponerse al día» sigue igual de suave (aviso y dos botones secundarios, sin culpa). Un solo oro: «Empezar hoy» o «Marcar como leído».

Capturas: [planes](T-074-shots/planes) (`*-lista`, `*-plan`, `*-plan-en-curso`).

## Capturas

`FullAppScreenshotTest.appleLight` y `appleDark`, `-Pshots.only=bible,catechism,plans -Pshots.lang=es -Pshots.scroll=300 -Pshots.details=true`: BUILD SUCCESSFUL. En el test se añadieron detalles para Leer (`root_end`, `formation_links`, `catechism_entry`, `chapter`, `chapter_scroll`, `mass`, `mass_scroll`, `study`, `lesson`, `lesson_scroll`), Catecismo (`reader`, `reader_scroll`) y Planes (`plan`, `plan_started`), y la captura desplazada también para Leer, Catecismo y Planes. No se regeneró ningún PNG versionado fuera de `T-074-shots`. Sin suite de tests (regla 11); `:app:compileDebugKotlin` correcto tras cada pantalla.

## Tags

`git diff -- app | grep -E '^-.*(testTag|tag = )'`: cada línea quitada vuelve a estar en el elemento equivalente (`bible_screen`, `bible_continue_*`, `missal_today_card`, `catechism_continue`, `catechism_reading_progress`, `catechism_chapter_progress`, `catechism_reader_scroll`, `catechism_cross_references*`, `verse_arc_strip`, `plan_card_*`, `plan_progress*`, `plan_reading_*`, `scripture_study_screen`, `study_teaching_*`). Tags nuevos: `bible_mass_entry`, `bible_catechism_entry`, `bible_plans_entry` (Codex), `bible_reader_title`, `catechism_reader_title`, `study_lesson_title`.

## Peticiones para la capa compartida y otras pantallas

1. **`AppSearchBar`**: parámetros `clearLabel: String` (hoy dice «Clear» en inglés en los tres idiomas) y `clearTag: String?`. Con eso el Catecismo deja su buscador propio sin perder `search_clear_button`.
2. **Icono de la Misa**: un slot `MASS` en `AppIconSet` (p. ej. cáliz propio, o `Icons.Outlined.WineBar` si el dueño lo acepta). Hoy la fila usa Calendario, demasiado parecido a Planes.
3. **`MainApp.kt`**: pasar a `CatechismScreen` un `onOpenBible(bookId, chapter, verse)` para que las citas bíblicas de los párrafos y la «Escritura clave» sean pulsables (las haría `LinkAnnotation` en `buildParagraphText`).
4. **«Marcar» en la barra del lector**: §7 pide Escuchar · Aa · Marcar, pero la app no tiene marcadores de versículo (ni datos ni pantalla donde verlos). No lo he inventado. Decisión del dueño: ¿marcador único («seguir aquí»), lista de marcadores en Leer, o «capítulo leído»? Hasta entonces la barra lleva anterior/siguiente y el capítulo.
5. `appReadingMeasure()` mide 66 caracteres; podría exponerse un `AppReadingSheet` común (papel + medida) para Biblia, Misa, Catecismo, cursos y oraciones, en lugar del `groupedItem` + `readingSheetWidth()` que uso aquí.

## No hecho o pendiente

- «Marcar» (punto 4) y referencias pulsables del Catecismo (punto 3).
- Imágenes por curso (no existen en los datos).
- Compendio, Fórmulas y páginas de Parte del Catecismo siguen con su título en línea (fuera del alcance de índice + lector).
- Sin verificación en el teléfono real ni al 130 %. El crítico independiente aún no ha revisado este lote.
- Riesgo: tests de UI que buscasen textos quitados («Libros», «Capítulo N» como título del lector, la ruta del Catecismo fuera del banner) no se han ejecutado (regla 11).
