# Crítica independiente de FIX A, B y C (solo lectura)

Coincido contigo: el botón de borrado de Confesión falla solo en el arnés, no en la app. Ninguna de las tres entregas queda aprobada sin cambios, y C tiene el único hallazgo de prioridad alta.

**Lo que revisé.** El código de UI de las tres ramas y las capturas de `fix-shots/{es,pt,en,es130}`: el dock en 360 y 411 dp al 100 y 130 % en ES, EN y PT; el visor sin conexión del Catecismo en ES y PT; Orar, Misa, la lista de Confesión, Inicio y Santos. También vi las láminas WebP de A y de B.

**Lo que no pude ver.** `fix-shots2/done` no existe todavía; solo está `es.log`. Por eso no vi en tu lote Explorar, Versiones, Primeros pasos, Recordatorios ni el diálogo de borrado; los vi solo en las láminas propias de A. Tampoco vi la línea de origen de la Misa: queda debajo de las lecturas y ninguna captura llega hasta ella.

## Confesión: el fallo era del arnés

- **El botón siempre se alcanza.** En `ConfessionScreen.kt:131-247` está fuera de la lista y fijo encima del dock (la lista tiene `weight(1f)`).
- **Aparece al marcar algo.** La condición `canErase` lee la selección, que es estado observable.
- **Las pruebas lo confirman.** `ConfessionInteractionTest` comprueba que el botón aparece tras marcar, y la lámina de A `es-130-2` («Diálogo · Después») lo muestra junto con el diálogo.
- **El fallo venía de la ruta vieja.** El XML registraba «Failed to inject touch input … confession_finish_erase» en `FullAppScreenshotTest.kt:519` (HEAD anterior): la ruta antigua pulsaba el botón con la lista vacía, y además buscaba el texto «Mi lista», que solo existe en ES. Tu commit `e0aa9f60` la elimina.
- **Si `fix-shots2` imprime el aviso «SHOT-NOTE»,** comprueba antes de cambiar a «Mi lista» que la casilla `confession_question_single:c1:0` quedó marcada.

## A · `ext/fix-ui-blockers` — APROBADO CON CAMBIOS

1. **M · Las mismas siglas nombran dos documentos.**
   - Primeros pasos (`BeginnerJourneyScreen.kt:218-226`) usa «CEC» para el Catecismo y «CIC» para el Código, como pedía el brief.
   - El resto de la app en ES llama «CIC» al Catecismo: el índice («CIC 1–25»), Tentaciones («CIC 2847»), `DoctrineQuestions.kt:786`, `FaithPathsSheet.kt:77` y `SearchSources.kt:157`.
   - **Decisión del dueño:** unificar en «CEC» en toda la app, o mantener «CIC» y escribir «Código de Derecho Canónico» completo.
2. **M · Confesión en horizontal está incompleta.** Es anterior a esta rama, pero entra en el encargo de Confesión. En `ConfessionScreen.kt:84-128`:
   - las pestañas «Mi lista» y «Sacramento» no muestran nada;
   - no hay botón «Terminar y borrar»;
   - las pestañas no indican cuál está seleccionada.
   - **Arreglo:** usar `AppSegmentedTabs` y las mismas secciones que en vertical.
3. **M · Cabecera de nivel equivocado.** Confesión ahora es una pantalla hija de Mi camino, pero usa `AppHeroHeader` con título `largeTitle` (línea 137). La regla pide `AppDetailHeader` con `title1`.
4. **L · `SecureWindow` puede quitar una protección ajena.** Si `BackupSheet` pone `FLAG_SECURE` por su cuenta mientras Confesión está abierta, al salir de Confesión se borra la bandera con la hoja aún visible. **Arreglo:** que `BackupSheet` use también `SecureWindow`.
5. **L · Dos controles distintos para la misma acción.** «Consultar el Catecismo» es un enlace y «Consultar el Código» es una cápsula (`BeginnerJourneyScreen.kt:280-292`). Además, el enlace del Código en PT abre un PDF sin avisar.
6. **L · Botones del diálogo de borrado.** «Cancelar / Borrar» debería ser «Cancelar / Borrar lista».
7. **L · Lista vacía al 130 %.** El aviso de privacidad, mientras no se confirma, empuja el estado vacío fuera de la pantalla (`confession_*_scale_130*_list`).
8. **L · Tarjetas de Orar al 130 %.** Con una sola columna, la tarjeta del Rosario ocupa unos 470 dp y la de la Coronilla apenas asoma. Conviene una proporción más baja, por ejemplo 16:9.
9. **L · `AppNavigationTest` sigue bloqueado.** Busca `read_mass_full_button`, una etiqueta que ya no existe.

## B · `ext/fix-4-codex` — APROBADO CON CAMBIOS

1. **M · El dock encoge las etiquetas en lugar de partirlas** (`LumenKit.kt:518-529`).
   - Cada etiqueta se reduce por separado y sin mínimo (el bucle puede bajar hasta 1 sp).
   - En `dock_es_360_130`, «Mi camino» sale más pequeño que el resto, y en PT pasa lo mismo con «Explorar».
   - Esto anula en parte la escala de texto del usuario.
   - **Arreglo:** un único tamaño para todo el dock, con un mínimo de unos 11 sp; por debajo, permitir dos líneas.
2. **M · Opciones de los viernes con aspecto de interruptores.** En `NoticeSettings.kt:240-246` son tres opciones excluyentes, pero se ven y se anuncian como interruptores independientes.
   - **Arreglo:** usar botones de opción (`Role.RadioButton` y `selectableGroup()`).
   - «No avisar» puede leerse como desactivar todo el aviso; mejor «Sin aviso los viernes».
3. **L · Etiqueta de calendario desigual.** En `BibleScreen.kt:2229`, EN («Your calendar (selected transfers)») omite «país», que sí aparece en ES y PT.
4. **L · Desapareció el aviso de respaldo.** Ya no se dice «API no disponible… Mostrando Vatican News». Quien prefiere la API no sabe que se usó la otra fuente.
5. **L · Guía de la Misericordia.**
   - El enlace «Decreto de la Iglesia · 2002» (`MercyPracticeGuide.kt:101`) no empieza por verbo ni lleva icono de enlace externo; mejor «Leer el decreto (2002)».
   - Las nueve intenciones no tienen encabezado.
6. **L · Segundo `NoticeStore` en Inicio.** `HomeScreen.kt:275` crea el suyo dentro de la composición. Mejor pasar el ajuste desde `MainApp`.
7. **Sin observaciones:** «Ritual de la noche» ya sale de un solo texto, y el dock muestra siempre la etiqueta completa con su descripción accesible.

## C · `fork/ext/fix-5-catecismo` — CAMBIOS

1. **H · Sigue habiendo texto del Catecismo en la app.**
   - `app/src/main/assets/novenas/012.json` contiene «La oración es la vida del corazón nuevo…» (CEC 2697) en los tres idiomas. El propio informe lo avisa.
   - No se puede afirmar que la app está libre del Catecismo hasta sustituirlo por una referencia.
   - **Limpio:** no queda ningún `CatechismFullData*` ni `CatechismCompendiumData`, y las frases del §1 en ES, EN y PT dan cero coincidencias.
2. **M · Pruebas sin resultado.** Las pruebas de navegación desde preguntas, planes y marcadores no tienen resultado final, y `ReadingPlansUiTest:136` se queda bloqueado. Hay que ejecutarlas de forma dirigida antes de integrar.
3. **M · El error siempre culpa a la conexión.** `CatechismWebViewer.kt:121` muestra el mensaje de falta de conexión también ante errores HTTP, de certificado o redirecciones bloqueadas.
   - **Arreglo:** guardar el motivo en `fail()` y, cuando no sea la red, mostrar un texto neutro como «No se pudo cargar la página oficial» con «Abrir en el navegador».
4. **L · Seguridad del WebView: correcta, con mejoras menores.**
   - **Correcto:**
     - el dominio se compara exacto (`URI.host` igual a `www.vatican.va`), solo por HTTPS y puerto 443, y sin usuario en la URL;
     - rechaza `www.vatican.va.evil.com` y `vatican.va@evil.com`;
     - no expone ninguna interfaz a JavaScript;
     - el acceso a archivos está desactivado y el contenido mixto, prohibido.
   - **Mejorable:**
     - mientras JS está activo para el desplazamiento (líneas 208-211), también pueden ejecutarse los manejadores de eventos escritos en el HTML;
     - siguen aceptándose las cookies del propio vatican.va;
     - el WebView no se pausa ni se reanuda con el ciclo de vida;
     - en Android anterior a la API 33 la página sale blanca en modo noche.
5. **L · Información repetida.** El estado sin conexión repite «Párrafo 1 · Prólogo», que ya está en la cabecera; se puede quitar del cuerpo.
6. **L · Poco espacio para leer al 130 % en 360 × 780.** Cabecera, título, subtítulo y atribución dejan unos 330 dp a la página. Sin tocar el banner de 176 dp, la atribución puede ir en la línea de metadatos o al pie.
7. **L · Texto de búsqueda cortado.** «Buscar en el índice o p…» se corta al 130 %. Como ya existe el botón «Ir al número», basta «Buscar en el índice».
8. **L · Barra inferior del visor.** «Anterior» queda sola a la izquierda, separada de «Siguiente». Conviene agruparlas y aclarar que saltan de página, por ejemplo «Página anterior».

## Fuera de estas ramas

- En el dock al 130 %, «Explorar» activo toca los bordes de su píldora.
- Santos usa `largeTitle` siendo una pantalla hija, y la lista empieza en enero en lugar de en el mes actual.

Cuando exista `fix-shots2/done` puedo revisar Explorar con Santos, Versiones, Primeros pasos, Recordatorios y el diálogo de borrado.