# Crítica T-076 «Marcadores de lectura» · `origin/ext/T-076` @ 0ba2567

**Veredicto: APROBADO CON CAMBIOS.** No hay ningún hallazgo de prioridad alta. Hay 7 de prioridad media y 9 de prioridad baja.

He leído el diff de `app`, el informe y el brief, y he mirado las 16 capturas. No he ejecutado Gradle ni tests.

## Lo que está bien

- **Los datos están seguros.**
  - Se guardan en el DataStore de ajustes, con una clave por ubicación: `reading_bookmark/<kind>/<ref>`.
  - No toca Room ni cambia el esquema, así que no hay migración que pueda destruir datos.
  - Las referencias son estables: `bookId` + capítulo + versículo opcional, el número de párrafo del Catecismo, el id de la oración y el id de la novena + el día.
  - `decode` valida los límites: id de 1 a 200 caracteres y sin caracteres de control, números entre 1 y 10 000, título de hasta 512 caracteres, fecha mayor que 0, y la clave tiene que coincidir con la referencia. Un registro malformado se ignora (`mapNotNull`) y no rompe la lista.
  - Las claves caben en el límite de 256 que impone `BackupValidation`.
- **La copia de seguridad está cubierta.**
  - Los marcadores viajan en el grupo `settings`, que ya se exporta.
  - Al importar se validan con el mismo códec.
  - Una copia antigua, sin marcadores, sigue siendo válida, porque no hay ningún campo nuevo obligatorio.
  - Una app antigua acepta una copia nueva: las claves que no conoce tienen `expected = null`.
  - Combinar une los marcadores por clave.
- **No veo riesgos de crash.**
  - Un `require` que falle dentro de `PersonalDataCommands` acaba en estado `ERROR`, no en un crash.
  - Un día de novena fuera de rango se acota con `coerceIn`.
  - La reserva `UserPreferencesStore(context)` usa el mismo delegado de DataStore, así que no crea una segunda instancia.
- **La capa compartida solo añade.**
  - `AppActionBarItem` gana `modifier` y `enabled` con valores por defecto.
  - `AppReadingBar` solo cambia el umbral cuando `third != null`.
  - `AppIconSlot.BOOKMARKS` se añade al final del enum.
- **El control «Marcar» funciona como pide el brief.**
  - Ocupa el hueco `third` en la Biblia y en el Catecismo, con el tag `reader_bookmark_toggle`.
  - Cambia de contorno a relleno (lo distingue la forma, no el color) y anuncia el estado con `stateDescription`.
  - No añade oro: el oro sigue siendo solo Escuchar.
- **«Mis marcadores» cumple lo pedido.**
  - Tiene banner de detalle con título `title1` y está agrupada por tipo, con `AppGroupedRow` y `clickLabel`.
  - Cada fila tiene un botón para quitar con nombre accesible («Quitar marcador. San Juan 1,1»), sin depender de deslizar.
  - El vacío usa `AppEmptyState` con `ill_empty_book`.
  - Tiene un estado de error con «Reintentar».
  - La fila de entrada en Leer lleva el tag `nav_bookmarks`.
  - Se conservan los tags existentes.
- **Los textos están en ES, EN y PT** y el tono es correcto.
- **Archivos de otros agentes:**
  - **`MyPathScreen` (Hermes):** 3 líneas, con un parámetro opcional. T-072 ya está integrado, así que el brief lo permite.
  - **`PrayersAndNovenasScreen` (Chaty):** solo el enlace profundo `initialNovenaDay` y el «atrás» de contexto, sin tocar el lector. No se solapa por líneas con `fork/ext/T-071b`.
  - Las dos ediciones son mínimas y aceptables, con los matices de M7.

## Cambios

### Prioridad media

**M1 · La barra de la Biblia pasa a dos filas en todos los teléfonos de 360 dp.**
- **Problema:** con `third`, el umbral sube a 352 dp. El ancho útil a 360 dp es 360 − 2·20 = 320, menor que 352, así que la barra se apila aunque la letra esté al 100 %. Antes iba en una fila. Es una de las anchuras más comunes de Android y se pierden unos 56 dp de lectura.
- **Falta evidencia:** la captura de Día era de 360 dp con letra al 130 %, que se apila de todos modos. No hay captura a 360 dp con letra al 100 %.
- **Arreglo:** que `ReadingBookmarkButton` use 48 dp, como Aa y Escuchar (hoy `AppActionBarItem` mide 52), y bajar el umbral a unos 320–330 dp, apoyándose en `FittedPlace`, que ya abrevia («Jn 1»). Capturar a 360 dp con letra al 100 % y a 320 dp con letra al 130 %.

**M2 · Una copia de una versión más nueva se rechazaría entera.**
- **Problema:** `BackupValidation` exige que cada `reading_bookmark/*` se decodifique con los tipos de hoy. El spec §7 ya prevé «Marcar» en el lector de la Misa. Cuando exista un tipo nuevo, como `mass`, la app de hoy rechazaría la copia completa con `INVALID_FILE`, por ejemplo al restaurar en otro teléfono con una versión anterior.
- **Arreglo:** en la validación, comprobar solo la forma: `STRING`, JSON con objeto, un `kind` no vacío y un tamaño de 4 KB como máximo. Que los tipos desconocidos se conserven y se ignoren en la lista, cosa que `mapNotNull` ya hace.

**M3 · El título queda congelado en el idioma en que se guardó.**
- **Problema:** se guarda «Catecismo §1». Si se cambia la app a inglés, aparece bajo el encabezado «Catechism» con el título en español. Con la Biblia pasa lo mismo («San Juan 1,1»). Además, «Catecismo §1» dentro del grupo «Catecismo» es redundante y no dice nada.
- **Arreglo:** componer el título al pintar la lista, a partir de la referencia:
  - **Biblia:** buscar `book.name` por `bookId` en el repositorio, que ya está en `MainApp`.
  - **Catecismo:** «§1 · <título de la sección>».
  - **Oración y novena:** el título del catálogo.
  - Dejar el título guardado solo como reserva.

**M4 · Quitar es inmediato y no se puede deshacer.**
- **Problema:** un toque en la papelera, en la lista, o en «Marcado», en el lector, borra el marcador sin confirmación y sin forma de recuperarlo.
- **Arreglo:**
  - Mostrar un snackbar «Marcador quitado · Deshacer» (ES/EN/PT) que vuelva a guardar el mismo `ReadingBookmark`, con su fecha original.
  - En el lector, mostrar también «Marcado · Ver» al guardar, para que se sepa dónde encontrarlo. Hoy no hay ninguna confirmación ni camino visible desde el lector.

**M5 · La semántica del interruptor está mezclada y no dice qué se marca.**
- **Problema:** hoy el nombre cambia con el estado («Marcar» o «Quitar marcador») y además lleva `stateDescription`. TalkBack lee «Quitar marcador, Marcado».
- **En el Catecismo confunde más:** el marcador es por párrafo, así que el icono se rellena y se vacía al desplazarse, sin indicar qué párrafo es.
- **Arreglo:**
  - Un nombre estable que incluya el objetivo: «Marcar San Juan 1,3» o «Marcar §27».
  - Añadir `role = Role.Switch` y `toggleableState = ToggleableState(saved)`, o usar `Modifier.toggleable`.
  - Conservar `stateDescription` («Marcado» / «Sin marcar»).

**M6 · El vacío no tiene acción y su texto nombra una etiqueta invisible.**
- **Problema:** el spec §5.8 pide una acción secundaria y no hay ninguna. El texto dice «Toca Marcar», pero el botón es solo un icono y la palabra «Marcar» no aparece en pantalla.
- **Arreglo:**
  - Añadir un `AppSecondaryCapsule` «Abrir la Biblia» que lleve a Leer.
  - Texto: «Toca el icono de marcador al leer la Biblia o el Catecismo para volver a ese punto.» (y su versión en EN y PT).

**M7 · Faltan capturas de lo que se tocó en Mi camino y el arnés de capturas no está en la rama.**
- **Mi camino:**
  - La fila se coloca la primera del grupo «Secciones», por encima de Diario, en vertical y en horizontal.
  - Mis marcadores no es una sección de Mi camino y desplaza el orden de Hermes.
  - **Arreglo:** ponerla al final del grupo, o pedir la decisión al dueño, y capturar Mi camino de Día y de Noche.
- **El arnés no se puede reproducir:** la rama no trae ningún test o arnés de capturas nuevo. El diff no tiene cambios en `app/src/test`.
- **El dock no coincide con el recorrido real:** en «agrupados» y «eliminado» el dock marca **Explorar/Más**. Por el camino real, Leer → Mis marcadores, debería marcar **Leer**, como en «vacío».
- **Arreglo:** subir el arnés y recapturar por el recorrido real.

### Prioridad baja

- **L1 · Clave de estado durante la transición.** `fromBookmarks = target == current && stack.last == BOOKMARKS` cambia de clave para la pantalla que sale. Al volver del lector a la lista, el lector saliente se recompone con la clave normal durante la animación, lo que puede dar un parpadeo de carga, y el estado `bookmark-reader:N` queda huérfano en el holder.
  - **Arreglo:** recordar la bandera por entrada, con `remember(target, bookmarkReaderEntryId)`, o llamar a `removeState` al hacer pop. Verificar con una captura de la transición.
- **L2 · La captura de «versículo recuperado» no demuestra mucho.** Usa el versículo 1, el caso trivial. Recapturar con un versículo de 10 o más, para probar el desplazamiento.
- **L3 · El versículo nunca es nulo.** `verseIndexForVisibleItem` acota a 0, así que al principio del capítulo el título es «San Juan 1,1» y no «San Juan 1».
  - Además, `listState.firstVisibleItemIndex` se lee en la composición de la barra y la recompone en cada cambio de ítem.
  - **Arreglo:** calcular el versículo y el título dentro de `onClick`, o usar `derivedStateOf`.
- **L4 · Novenas con el icono equivocado.** En «Mis marcadores» usan el icono de Oraciones; el spec §6 pide `rosary`. **Arreglo:** `BookmarkKind.NOVENA -> AppIconSlot.ROSARY`.
- **L5 · Combinar no mira la fecha.** Al combinar, el marcador importado gana aunque el local sea más reciente. **Arreglo:** conservar el de `createdAtMillis` mayor.
- **L6 · El texto de la copia no menciona los marcadores.** `BackupSheet` dice «diario, prácticas, novenas y estudio».
  - **Arreglo:** añadir «marcadores».
  - Ojo: con Reemplazar, una copia antigua borra los marcadores locales. Es la semántica de restaurar, pero conviene que el texto lo deje claro.
- **L7 · Los fallos de guardado no se ven.** El estado `ERROR` de `PersonalDataCommands` no se muestra: si falla el guardado, el icono vuelve al contorno sin aviso.
- **L8 · Faltan tests y capturas.**
  - No hay un test pequeño de `ReadingBookmarkCodec` ni de la validación de una copia con y sin marcadores. Una sola clase es rápida y respeta la regla de no correr la suite larga.
  - Faltan capturas en EN y PT.
- **L9 · Detalles de API y de texto.**
  - En `AppActionBarItem`, `modifier` no es el primer parámetro opcional (convención de Compose). Es aceptable para no romper llamadas.
  - Los tags `open_bookmark_bible/JHN/1` llevan barras: funcionan, pero conviene sanearlas.
  - Texto de error más útil: «No se pudieron cargar tus marcadores. Siguen guardados en el teléfono.»
