# Remates de Codex · revisión 3

Rama `ext/fix-remates-codex-2`, desde `CatholicGPT` en `2e7dff66`. Responde al mensaje del buzón del 6 de diciembre y a los puntos asignados en las revisiones de contenido e interfaz.

## Contenido

- El Credo en portugués reproduce el Compendio de la Santa Sede con ortografía brasileña. La comparación de ambas mitades del texto contra la página oficial confirmó que solo cambian «Unigénito», «Baptismo», «Ámen» y «há-de» por sus formas brasileñas. La ficha inglesa identifica el texto que ya trae la app como traducción independiente del símbolo latino para la oración personal. [Compendio en portugués](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_po.html) · [Compendio en inglés, con el símbolo latino](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_en.html).
- La ficha española de la Salve conserva el Compendio y vuelve a citar Completas y la concesión 17 §2, 3.º. La del Regina Caeli dice «Indulgencia parcial», con la concesión 17 §2, 2.º. [Compendio en español](https://www.vatican.va/archive/compendium_ccc/documents/archive_2005_compendium-ccc_sp.html) · [Salve en Completas](https://universalis.com/usa.ordinariate/20261114/compline.htm) · [Enchiridion Indulgentiarum, 4.ª edición](https://www.clerus.org/bibliaclerusonline/es/fjc.htm).
- La nota visible de Teresita explica en ES, EN y PT que el lector omite las 24 invocaciones y señala el tríptico donde pueden rezarse. La página 2 del tríptico contiene las 24 y las intercala con los Glorias. [Fundación La Santa Faz, pág. 2](https://santafaz.org.ar/wp-content/uploads/2022/07/Trii%CC%80ptico-Santa-Teresita-5.pdf).

## Interfaz y búsqueda

- Los indicadores de Profundizar usan CEC, CCC y CIC según el idioma. El portugués usa «detectada». Al escribir «CIC» seguido de un número en la búsqueda global en español, ya no se ofrece ese número como referencia directa al Catecismo. «CEC» sigue funcionando en español y «CIC», en portugués.
- El botón del decreto y los dos enlaces de Primeros pasos anuncian su destino con la descripción accesible, en los tres idiomas.
- Santos muestra el nombre del mes una vez al filtrar por un mes. En el calendario completo aparecen encabezados para separar cada mes. El subtítulo de «Tu perfil» ahora describe el punto de partida y el tiempo disponible.
- Confesión oculta «Tu lista está vacía» cuando hay notas personales aunque todavía no se haya marcado ninguna pregunta.
- Por decisión de Jose, el dock conserva «Path» en inglés y «Rota» en portugués. Las etiquetas se mantienen en una sola línea.

## Validación

- Detalles de oraciones (`validate_prayers.py details`): `34 entries · 0 errors · 0 warnings`.
- Teresita (`validate_chaplets.py --partial --images`): `1 files · 0 errors · 1 warnings`. El aviso corresponde a la validación parcial de una ficha de 55.
- `git diff --check`: correcto.
- Compilación de Kotlin de la app y de las pruebas completada. Las 23 pruebas dirigidas pasaron, incluida la apertura de referencias desde la búsqueda global en español, la descripción accesible del enlace externo y Confesión con notas sin preguntas marcadas.
- Captura de Santos en español, modo día, 360 × 780 dp y texto al 130 %. El filtro dice «Diciembre» y la primera ficha aparece inmediatamente debajo. La captura y las pruebas de interfaz se hicieron con el arnés Android, sin un teléfono físico. [Captura de Santos](fix-remates-codex-2-shots/saints-es-360.webp).
