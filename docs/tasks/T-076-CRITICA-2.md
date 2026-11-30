# Crítica T-076, ronda 2 · `origin/ext/T-076b` @ 9753fda

**Veredicto: APROBADO CON CAMBIOS.**
- Los siete cambios de prioridad media (M1–M7) están resueltos y los cambios baratos de prioridad baja (L) también.
- Queda **un cambio de prioridad media nuevo**, que introduce esta misma ronda y se arregla en dos líneas, más algunos detalles de prioridad baja.

He revisado el diff, el informe y las 18 capturas. Ha sido solo lectura: no he ejecutado Gradle.

## Comprobación de la ronda 1

| | Estado | Evidencia |
|---|---|---|
| **M1 · Barra de la Biblia en una fila** | Resuelto | El umbral vuelve a 320 dp, el botón mide 48 dp y `FittedPlace` pasa de nombre completo a abreviatura y luego a letra compacta. `dia-barra`: 360 dp al 100 %, una fila con «Jn 1». `noche-barra`: 320 dp al 130 %, dos filas. El tag `bible_reader_chapter_title` se conserva. |
| **M2 · Copia tolerante con tipos futuros** | Resuelto | `isPortableShape` comprueba que sea un objeto JSON, que `kind` sea un texto no vacío y que ocupe 4 KB o menos en UTF-8. Los tipos desconocidos se guardan, la lista los omite y se vuelven a exportar. Un test cubre una copia antigua, el tipo futuro «mass», las formas no válidas y el límite de bytes. |
| **M3 · Títulos en el idioma actual** | Resuelto | `displayTitle` toma el libro por su `bookId`, «§n · sección» y los títulos de los catálogos, y usa el título guardado como reserva. `en-lista`: «John 1:13», «§27 · Man's capacity for God». |
| **M4 · Avisos Deshacer y Ver** | Resuelto | «Marcado · Ver» al guardar. «Marcador quitado · Deshacer» desde el lector y desde la lista. Deshacer restaura el original con su fecha y no pisa otro marcador guardado después (`onlyIfMissing`). |
| **M5 · Accesibilidad del interruptor** | Resuelto | Nombre «Marcar San Juan 1,13» o «Marcar §27», `Role.Switch`, `toggleableState` y `stateDescription` «Marcado» / «Sin marcar». |
| **M6 · Estado vacío con acción** | Resuelto | «Abrir la Biblia» (`bookmarks_open_bible`), a través de un `action` añadido a `AppEmptyState` que solo suma. Texto nuevo en ES, EN y PT. |
| **M7 · Mi camino y arnés** | Resuelto | La fila está al final de «Secciones», en vertical y en horizontal. El arnés está en `FullAppScreenshotTest`, entra por Leer → Mis marcadores y comprueba que el dock queda en Leer, tanto en las capturas como en una aserción. |

**Cambios baratos de prioridad baja, resueltos:**
- el versículo se calcula al tocar, y es nulo mientras se ve la cabecera del capítulo;
- las novenas usan el icono del Rosario;
- al combinar copias gana el marcador más reciente, comprobado en los dos sentidos;
- el texto de la copia menciona los marcadores, también en Reemplazar;
- el panel de recuperación avisa del fallo al guardar un marcador;
- `ReadingBookmarkCodecTest`;
- la clave del lector se mantiene durante la animación de salida (el L1 anterior).

**Datos:** siguen seguros. No hay migraciones, las referencias son estables y la compatibilidad funciona en los dos sentidos. La capa compartida solo suma cosas: `targetSize` y `role` con valores por defecto en `AppActionBarItem`, y `action` en `EmptyState`, que solo implementa `LumenKit`.

## Cambios

### M8 · Regresión: tocar la pestaña del dock ya no vuelve a la raíz
- **Causa:** `bookmarkState = remember(target) { … }` se calcula una sola vez mientras el destino no cambie.
- **Qué pasa:**
  1. Abro un marcador de la Biblia desde la lista, así que la pila es [BIBLE, BOOKMARKS] y la pantalla actual es BIBLE.
  2. Toco «Leer» en el dock. `onNavSelected` vacía la pila, pero el destino sigue siendo BIBLE.
  3. Se mantiene la clave `bookmark-reader:N`, así que el lector se queda en pantalla en lugar de volver a la raíz de Leer.
  4. Ahora «atrás» lleva a Inicio.
- **Antes:** en T-076 y en `origin/CatholicGPT`, la clave cambiaba y se volvía a la raíz.
- **Más casos:** lo mismo pasa con una oración abierta desde la lista al tocar «Orar».
- **Arreglo:**
  1. Usar `remember(target, bookmarkReaderEntryId)`.
  2. Al principio de `onNavSelected`, añadir: `if (stack.lastOrNull() == AppDestination.BOOKMARKS) { screenStateHolder.removeState("bookmark-reader:$bookmarkReaderEntryId"); bookmarkReaderEntryId++ }`.

### Prioridad baja (L)
- **L10 · El aviso apenas se ve de día en el lector.** En `dia-marcado`, el aviso blanco (`glassStrong` = #FFFFFF) queda encima de la hoja de lectura, también blanca, y «Marcado · Ver» parece texto de la página. En la lista sí se distingue. Es posible que en un teléfono la sombra lo separe. Arreglo:
  - un filete `line` de 1 dp o la superficie `brand` con `onBrand`;
  - comprobarlo en un teléfono.
- **L11 · De noche, a 320 dp con letra al 130 %, «Marcador restaurado» tapa la última fila.** Es breve. Como la fila ya reaparece sola, se puede quitar ese aviso y dejar que lo confirme la propia fila.
- **L12 · La fila «Mis marcadores» de Mi camino no tiene subtítulo**, y sus hermanas sí. Propuesta: «Lecturas guardadas de la Biblia y el Catecismo».
- **L13 · Línea de texto bajo «Atrás» en `dia-marcado`.** Hay una línea de texto bajo el botón «Atrás» y no aparece la cabecera compacta. El informe lo atribuye al salto de prueba del arnés. Hay que confirmarlo en un teléfono.
- **L14 · Aviso para cuando se integre T-071.** El host de avisos solo existe en BIBLE, CATECHISM y BOOKMARKS. Cuando los lectores de oración y novena de T-071 añadan «Marcar», hay que incluir PRAYERS en esa condición de `MainApp`.
