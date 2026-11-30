# T-076 · Marcadores de lectura

## Revisión 2 · T-076c

Rama `ext/T-076c`, desde CatholicGPT `0f1032b8`. [Revisión del coordinador](T-076-REVIEW.md)

- **L10.** Los avisos usan la superficie de marca y su color de texto. Esto separa «Marcado · Ver» de la hoja de lectura blanca en Día.
- **L11.** Deshacer recupera el marcador original y su fecha. La fila que reaparece confirma el cambio sin un segundo aviso.
- **L12.** La fila de Mi camino explica qué lecturas contiene, en español, inglés y portugués.
- **L14.** Los lectores de oración y día de novena muestran «Marcado · Ver» y «Marcador quitado · Deshacer» por encima de la barra de lectura. Al volver desde «Mis marcadores», se conserva la lectura de origen, incluido el día si se llegó mediante un enlace de novena.

Los recorridos acotados en Robolectric guardaron el Ave María y el primer día de la Novena a la Divina Misericordia. En ambos, el aviso quedó por encima de la barra. El arnés abrió la lista con «Ver», reabrió la lectura correspondiente y comprobó que Deshacer recuperaba el mismo marcador, incluida su fecha, sin un segundo aviso. Atrás devolvió a la lectura original. El ensayo usó progreso de prueba. Queda la verificación en un teléfono físico.

`PrayersScreenshotTest.light` y `FullAppScreenshotTest.appleLight` terminaron con `BUILD SUCCESSFUL`. El crítico independiente disponible aprobó las tres capturas al 60 %. El aviso se superpone brevemente a la lectura. El día 9 queda al final de la tira desplazable de la novena. La captura de Mi camino muestra una franja del contenido anterior durante la transición de su cabecera compacta.

- [Aviso del Ave María, Día](T-076c-shots/avemaria-dia.png)
- [Aviso de novena, Día](T-076c-shots/novena-dia.png)
- [Subtítulo en Mi camino, Día](T-076c-shots/mi-camino-dia.png)

## Revisión 1 · T-076b

Rama `ext/T-076b`, desde CatholicGPT `42cd028f`. Cambios de [la revisión del coordinador](T-076-REVIEW.md).

1. **M1 · Barra de la Biblia.** El marcador ocupa 48 dp. La barra conserva una fila cuando dispone de 320 dp útiles con letra normal. El nombre del libro se abrevia cuando hace falta. En pantallas estrechas con letra grande, el selector de capítulo ocupa su propia fila.
2. **M2 · Copias.** La validación de cada marcador comprueba que sea una cadena con un objeto JSON, un tipo de texto no vacío y hasta 4 KB en UTF-8. Los tipos futuros llegan a DataStore y vuelven a exportarse en la siguiente copia. La lista los omite hasta que la app pueda abrirlos.
3. **M3 · Títulos.** La pantalla resuelve los nombres de los libros, las secciones del Catecismo y los títulos de los catálogos en el idioma actual. El título guardado sirve de reserva cuando falta la referencia en el catálogo.
4. **M4 · Confirmación y deshacer.** Después de guardar aparece «Marcado» con la acción «Ver». Después de quitar aparece «Marcador quitado» con «Deshacer», tanto desde el lector como desde la lista. Se recupera el marcador original con su fecha. Si ya se guardó otro en esa ubicación, Deshacer lo conserva.
5. **M5 · Accesibilidad.** El control se expone como un interruptor con el nombre de la lectura y el estado «Marcado» o «Sin marcar». En la Biblia, el nombre indica el versículo que se quitaría si ya hay un marcador en el capítulo.
6. **M6 · Lista vacía.** El texto identifica el icono del marcador y «Abrir la Biblia» vuelve a Leer.
7. **M7 · Ubicación y arnés.** «Mis marcadores» queda al final de «Secciones» en Mi camino, también en horizontal. El arnés recorre Leer → Mis marcadores sin abrir la pantalla como destino inicial.

La Biblia calcula el punto al pulsar y omite el versículo si el capítulo todavía está en su cabecera. Los marcadores de novena usan el icono del Rosario. Combinar conserva el registro con fecha más reciente cuando coinciden las claves y conserva el importado si empatan. El texto de la copia menciona los marcadores, y el panel de recuperación identifica el fallo de guardado y ofrece reintentar. La salida conserva la clave del lector durante su animación y limpia el estado una vez que se vuelve a la lista.

### Validación y arnés

`ReadingBookmarkCodecTest` verifica la ida y vuelta de las cuatro referencias, la copia antigua, la conservación de un marcador futuro, el límite en bytes y la elección por fecha. El arnés `FullAppScreenshotTest` usa la entrada real desde Leer, guarda al desplazarse hasta el versículo 13, comprueba que sigue marcada la pestaña Leer y verifica que Deshacer restaura el objeto original desde la lista y el lector.

La compilación terminó correctamente. Pasaron los cuatro casos de `ReadingBookmarkCodecTest` y los tres recorridos finales de Robolectric, Día en español, Noche en portugués y Día en inglés. Cada recorrido final terminó con `BUILD SUCCESSFUL`. Los casos verifican los 48 dp del interruptor, la disposición de la barra y que la acción del estado vacío y las dos filas de la lista quedan por encima del dock al capturarlas.

Para reproducir el recorrido de Día en el entorno Android, usa `-Pshots.only=bookmarks,my_path -Pshots.details=true -Pshots.lang=es -Pshots.width=360 -Pshots.height=800` con el filtro `--tests com.example.screenshots.FullAppScreenshotTest.appleLight`. Para Noche, usa `appleDark` y `-Pshots.lang=pt -Pshots.width=320 -Pshots.height=760 -Pshots.scale=1.3`. Las capturas entregadas conservan el 60 % de las dimensiones originales.

| Recorrido | Día · ES · 360 dp · 100 % | Noche · PT · 320 dp · 130 % |
| --- | --- | --- |
| Barra de lectura | [Captura](T-076b-shots/dia-barra.png) | [Captura](T-076b-shots/noche-barra.png) |
| Marcado · Ver | [Captura](T-076b-shots/dia-marcado.png) | [Captura](T-076b-shots/noche-marcado.png) |
| Lista vacía y acción | [Captura](T-076b-shots/dia-vacio.png) | [Captura](T-076b-shots/noche-vacio.png) |
| Lista con Leer seleccionado | [Captura](T-076b-shots/dia-lista.png) | [Captura](T-076b-shots/noche-lista.png) |
| Volver al versículo 13 | [Captura](T-076b-shots/dia-versiculo.png) | [Captura](T-076b-shots/noche-versiculo.png) |
| Quitado · Deshacer | [Captura](T-076b-shots/dia-quitado.png) | [Captura](T-076b-shots/noche-quitado.png) |
| Marcador recuperado | [Captura](T-076b-shots/dia-restaurado.png) | [Captura](T-076b-shots/noche-restaurado.png) |
| Fila al final de Mi camino | [Captura](T-076b-shots/dia-mi-camino.png) | [Captura](T-076b-shots/noche-mi-camino.png) |

La variante inglesa conserva «Read» seleccionado y localiza el libro, la fecha y el título de la sección del Catecismo. La ficha de prueba del Catecismo partía de un título guardado en español. [Estado vacío](T-076b-shots/en-vacio.png) · [Lista en inglés](T-076b-shots/en-lista.png)

El crítico independiente disponible aprobó Día, Noche e inglés. Opus no estaba disponible en el entorno. A 320 dp con letra al 130 %, el encabezado compacto compartido abrevia «Meu caminho» y «São João 1». La fila y el selector de capítulo se leen completos. El salto de prueba de la captura «Marcado» puede dejar una línea bajo el botón Atrás mientras se ajusta la cabecera. El aviso tras Deshacer se superpone brevemente a la última fila en Noche.

La revisión de accesibilidad cubre la semántica de Compose. Queda por comprobar TalkBack en un teléfono físico.

### Entrega original

Rama `ext/T-076`, desde CatholicGPT `9eee807`.

## Parte 1 · Datos y copia de seguridad

Se guardan la referencia estable, el título y la fecha en DataStore. Las referencias admiten capítulos de la Biblia con versículo opcional, párrafos del Catecismo, oraciones y días de novena. Cada capítulo tiene un marcador con su propio punto de regreso.

La copia cifrada ya incluye las preferencias de la app. Los marcadores usan ese recorrido y se validan al importar. Combinar conserva las ubicaciones distintas y usa el marcador importado cuando la clave coincide. Las copias anteriores siguen siendo válidas.

`:app:compileDebugKotlin` terminó correctamente.

## Parte 2 · Lectores de Biblia y Catecismo

El control usa el hueco `third` de `AppReadingBar`. Alterna contorno y relleno, anuncia «Marcado» y «Sin marcar» y expone la acción en el idioma de la app. La Biblia guarda el primer versículo visible si hay uno. El Catecismo usa el párrafo que identifica la línea de lugar del lector.

La barra permite dos filas en anchos estrechos para conservar visibles todos los controles al añadir el marcador. Las capturas de Día se hicieron a 360 × 800 dp con letra al 130 %. Las de Noche, a 411 × 891 dp con letra al 100 %. Los archivos se redujeron al 60 % de las dimensiones originales.

| Lector | Día | Noche |
| --- | --- | --- |
| Biblia, sin marcar | [Captura](T-076-shots/lectores/dia-biblia-sin-marcar.png) | [Captura](T-076-shots/lectores/noche-biblia-sin-marcar.png) |
| Biblia, marcado | [Captura](T-076-shots/lectores/dia-biblia-marcada.png) | [Captura](T-076-shots/lectores/noche-biblia-marcada.png) |
| Catecismo, marcado | [Captura](T-076-shots/lectores/dia-catecismo-marcado.png) | [Captura](T-076-shots/lectores/noche-catecismo-marcado.png) |

La revisión independiente de código y capturas aprobó la legibilidad y la distinción por forma entre ambos estados. El agente revisor disponible fue GPT‑6.2 Astra.

## Parte 3 · Mis marcadores

La pantalla abre desde Leer → Biblia y desde Mi camino. Presenta las lecturas por tipo, muestra cuándo se guardaron y permite quitarlas con un botón identificado para lectores de pantalla. Cada fila abre la referencia guardada. Al volver a un versículo, la Biblia lo destaca. La pantalla incluye un estado vacío y un reintento si no se pueden cargar los datos.

Las acciones y los estados tienen textos en español, inglés y portugués. La lista reconoce las referencias de oraciones y días de novena, y puede abrirlas. Sus controles para guardar se añadirán cuando se integren esos lectores de T-071.

| Flujo | Día | Noche |
| --- | --- | --- |
| Entrada desde Leer | [Captura](T-076-shots/lista/dia-entrada.png) | [Captura](T-076-shots/lista/noche-entrada.png) |
| Lista vacía | [Captura](T-076-shots/lista/dia-vacio.png) | [Captura](T-076-shots/lista/noche-vacio.png) |
| Marcadores agrupados | [Captura](T-076-shots/lista/dia-agrupados.png) | [Captura](T-076-shots/lista/noche-agrupados.png) |
| Versículo recuperado | [Captura](T-076-shots/lista/dia-lectura-recuperada.png) | [Captura](T-076-shots/lista/noche-lectura-recuperada.png) |
| Tras quitar el marcador de Biblia | [Captura](T-076-shots/lista/dia-eliminado.png) | [Captura](T-076-shots/lista/noche-eliminado.png) |

## Validación y revisión

- La captura acotada con `FullAppScreenshotTest` en Robolectric terminó con `BUILD SUCCESSFUL`. Pasaron `appleLight` y `appleDark`, 2 pruebas y 0 fallos. El recorrido comprobó la entrada desde Leer, el estado vacío, el guardado desde Biblia y Catecismo, la reapertura del versículo y la eliminación desde la lista.
- En ambos modos se exportaron dos marcadores a través del códec cifrado existente, se quitaron temporalmente y se recuperaron mediante Combinar en el adaptador de preferencias. La comparación confirmó que las referencias, los títulos y las fechas coincidían con los originales. Ese recorrido usó datos de prueba.
- El revisor encontró que un lector podía recuperar estado de una apertura anterior. Cada apertura explícita tiene ahora su propio estado. El revisor también señaló la barra estrecha y comprobó el ajuste de dos filas. Aprobó ambas apariencias, incluida la lista agrupada con la acción de quitar y el versículo resaltado.
- La revisión de accesibilidad cubrió las etiquetas, el estado y las acciones en la semántica de Compose. Quedan sin verificación directa TalkBack, el selector de archivos, el dispositivo físico y el aspecto en inglés y portugués. Se siguió la indicación de evitar la suite larga.
