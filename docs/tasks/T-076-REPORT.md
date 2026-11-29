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

## Pendiente

Publicar la pantalla «Mis marcadores» y las capturas de la navegación.
