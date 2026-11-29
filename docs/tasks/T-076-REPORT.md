# T-076 · Marcadores de lectura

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
