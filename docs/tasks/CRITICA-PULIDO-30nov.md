# Crítica · ronda de pulido (T-071c, T-075c, T-076c) · 30-nov-2026

Base: `origin/CatholicGPT` (Catholic1 2.4.0). Revisé el diff de código y el REPORT de cada rama, y las capturas nuevas. No hice cambios en el repositorio ni ejecuté Gradle.

## 1. `fork/ext/T-071c` (Noche) · **APROBADO CON CAMBIOS**

Puntos de la «Revisión 4»:
- **M1 (resuelto):** hay capturas a 411×1800 de:
  - Completas con el latín abierto (V/R en accent);
  - el salmo 91 con los números de versículo en accent;
  - la antífona mariana con su selector y la Salve completa;
  - el Examen con la lista de pasos y la tarjeta «Examen completado» 5/5 con Deshacer.

  El test comprueba el contador en cada paso.
- **M2 (resuelto):** la barra muestra «Paso n de N» en ES/EN/PT, con el tag `*_bar_step`. A 320 dp o al 130 % pasa a dos filas y se reservan 152 dp. Las acciones y los tags de transporte se conservan.
- **L (todos resueltos):**
  - En Completas vertical, `meta = null` y 20 dp menos antes de la primera parte (28 → 8).
  - Se quitó «Narrando / Detenido» de los dos contenedores.
  - El botón dice «Hecho / Done / Feito».
  - La tarjeta de la novena usa `BiasAlignment(0f, -0.4f)`.
  - En tableta, los encabezados de las partes, el aviso, el selector y el progreso quedan acotados a `sheetWidth`.

Alcance, textos y tags:
- Solo cambian `NightPrayersScreen`, `PrayersAndNovenasScreen` (una línea), el test y el REPORT.
- No se tocan los textos religiosos ni los datos.
- Se conservan los tags (`compline_text_settings`, `ttsTag`, `*_done`, `*_complete`, `marian_antiphon_picker`).
- Un solo oro por vista: Escuchar.

Cambios pedidos:
1. **Tableta, Examen y Tradicional:** el botón «Hecho» y «Los pasos» siguen al ancho del gutter (x=135), mientras la intro, el progreso y la tarjeta del paso están a `sheetWidth` (x=161). El botón queda más ancho que la tarjeta y hay dos bordes izquierdos. Hay que acotarlos también a `sheetWidth`.
2. **Tableta, Completas:** el título «Oración de la noche / Completas» del header común empieza en x=135 y el aviso y las partes en x=237. Hay que alinear el aviso con el título, o aceptarlo y documentarlo. Es menor.

Notas (no bloquean):
- `pasos_*.png` son idénticas byte a byte a `examen_*.png`, porque `performScrollToIndex(2)` no se movió en el viewport alto. No falta evidencia, porque la lista ya se ve en `examen`, pero sobran 4 PNG.
- `stackedBar` copia a mano el umbral interno de `AppReadingBar` (320 dp / 22 sp). Si alguien cambia uno, se desincronizan.
- Al 100 %, la imagen de la novena sale vacía en Robolectric (el autor lo documenta). Falta comprobar el encuadre en el teléfono.
- El botón Atrás flotante tapa texto en los desplazamientos (`salmo`, `antifona`) y «Mi camino» se recorta en el riel de tableta al 130 %. Las dos cosas son de la capa compartida y ya se conocen.

## 2. `origin/ext/T-075c` (estudio y vida interior) · **APROBADO CON CAMBIOS**

- **Noticias (resuelto):**
  - el aviso comparte el gutter con la tarjeta (x=24 en ambos);
  - «Reintentar» funciona con lo guardado a la vista;
  - la detección se hace por tipo (`UnknownHostException`, `NoRouteToHost`, `ErrnoException` ENETUNREACH/EHOSTUNREACH en la cadena de causas);
  - un feed vacío dice «Aún no hay noticias», con su ilustración y sin «Comprueba tu conexión».
- **Hábitos en horizontal:** «Hábitos de hoy» aparece una sola vez y ya no se corta a mitad de palabra.
- **Diario vacío (resuelto):** los pozos se alinean con el título y la ilustración (x=48).
- **Parroquias PT (resuelto):** el campo dice «Cidade ou endereço» y cabe al 130 %.
- **Preceptos (resuelto):** hay una sola fila accionable (Role.Switch más `toggleableState`). El `AppSwitch` pasa a ser un indicador sin semántica. Se conservan los tags `notice_row_obligation_*` y `notice_switch_obligation_*`. Hay captura de Día. El KDoc de `AppGroupedRow` está documentado y el cambio es aditivo y compatible.
- **Un solo oro:** sí, Parroquias tiene solo «perto de mim».

Cambios pedidos:
1. **El nombre de la práctica cambia según la orientación.** En horizontal, «Ofrecimiento del día» pasa a «Ofrenda del día», y en PT a «Ofereça o dia», que es un verbo y además repite el subtítulo «Ofereça o dia a Deus». Hay que mantener el título canónico. Con el padding compacto y sin chevron, «Ofrecimiento» ya cabe y saltaría de línea por palabra. Si no cabe, PT necesita un sustantivo, como «Oferecimento».
2. **En horizontal compacto se quita el chevron,** pero tocar el texto sigue abriendo la práctica (`onOpen`). La acción queda sin pista visual y se confunde con marcar. Hay que conservar el chevron o hacer que la fila solo marque.

Notas:
- En cada arranque con caché aparece «Actualizando noticias…» con un «Reintentar» desactivado. Sugiero ocultar el botón mientras `refreshing`.
- En horizontal, el «·» del contador cae al inicio de la segunda línea (el autor lo documenta).
- La fecha de «Asunción de la Virgen (15 / ago)» se parte. Con un espacio duro en las fechas de `ObligationDays` se evita. Ya ocurría antes.

## 3. `origin/ext/T-076c` (marcadores) · **APROBADO**

- **L10:** el aviso usa la superficie `brand`/`onBrand`. De día es navy con texto blanco y se ve claramente sobre la hoja blanca. De noche es marfil con texto navy. No es oro.
- **L11:** se eliminan `Restored` y su aviso. Deshacer reescribe el marcador con `onlyIfMissing`, y el test comprueba que no aparece «Marcador restaurado».
- **L12:** la fila tiene el subtítulo localizado en ES/EN/PT y conserva el tag `my_path_bookmarks` en las dos ramas de la disposición.
- **L14:** se añadió PRAYERS a la condición del host, con una holgura de 80 dp. El aviso queda por encima de la barra en el Ave María y en el día de la novena.
- Hay un extra razonable: `prayersBeforeBookmarks` restaura la oración, la novena y el día de origen al volver de «Mis marcadores», con el mismo patrón que Biblia y Catecismo.
- Alcance correcto. No se tocan los textos religiosos.
- Nota: la captura de Mi camino sale a media transición de la cabecera compacta (contenido visible bajo el título). Es de la capa compartida y no de esta rama.

---

# Addendum · T-071e y T-075d (30-nov)

## `fork/ext/T-071e` · **APROBADO**
- `titleContentMaxWidth: Dp? = null` se añade a `AppDetailHeader`, `AppHeaderFrame` y `Catholic1Banner`.
- **Con null, el comportamiento es idéntico:** la columna pasa a `align(CenterHorizontally).fillMaxWidth().padding(gutter)`. Con `fillMaxWidth` el centrado no tiene efecto, y no se añade `widthIn`.
- Solo `GuidedOfficeView` lo usa, y solo en vertical.
- El banner de 176 dp, las acciones y las variantes de panel y compacta no cambian.
- La medida es `sheetWidth + 2·gutter` menos el gutter, igual que la intro.
- En las capturas, en tableta coinciden los bordes del antetítulo, el título, la intro, el progreso, la hoja, «Hecho» y la lista. A 320 dp se conserva el gutter.

## `origin/ext/T-075d` · **APROBADO**
- **Hábitos:** se muestra «Ofrecimiento del día» / «Oferecimento do dia» en las dos orientaciones.
  - En horizontal, el chevron vuelve junto al subtítulo y se añade `onClickLabel` «Abrir práctica».
  - La casilla anuncia el nombre del hábito.
  - El recuento sale en su propia línea, sin el «·».
  - En PT al 130 % el nombre cabe sin cortar palabras.
- **Noticias:** «Reintentar» se oculta mientras se actualiza y `heightIn(50 dp)` evita el salto de altura.
- **Preceptos:** hay ` ` en las fechas fijas en ES/EN/PT. Las claves no cambian y ningún test busca esos textos.
- Nota menor (no bloquea): en horizontal, `AppGlassSurface` con la forma `listGroup` sustituye a `AppListGroup` para ganar margen. Se ve opaca y coherente. Si se repite el patrón, conviene añadir un parámetro de padding a `AppListGroup`.
