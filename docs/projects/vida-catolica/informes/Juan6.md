# Juan 6 · Lecturas de Misa y widget con el pasaje completo

**Fuera del plan** · Propuesto en el informe de F02 y pedido por Jose el 21-XII-2026 · **Responsable** Claude (coordinador) · **Base** `ext/vida-catolica` (44eb6d4) · **Rama** `ext/vida-juan6`.

## Hallazgo

El leccionario cita Juan 6 con la división moderna. Las Biblias incluidas en inglés y portugués dividen en dos el 6,51 moderno, así que desde el 6,52 sus números van uno por delante (72 versículos frente a 71 de la española). F02 lo corrigió solo en Estudio (`VerseDivisionMap`). En Misa, la referencia «joh 6:51-58» del Corpus del año A abría en EN y PT los versículos 51 a 58 de esas Biblias y dejaba fuera el último («shall live for ever», 6,59 en Douay-Rheims). Lo mismo pasaba con 6,41-51 (perdía la mitad del 51) y 6,60-69 (empezaba un versículo antes y perdía el último).

## Cambio

- `ScriptureResolver` acepta la edición que se lee en cada idioma (`divisionEditionOf`). Con ella, el pasaje, los versículos y la etiqueta pasan a la división de esa Biblia. No hay conversión de salmos: el leccionario ya usa la numeración de las Biblias incluidas.
- El resolvedor de Misa, el versículo del día, Profundizar y Oración de la noche usan la Biblia incluida de cada idioma. La etiqueta muestra los dos números solo donde difieren: «John 6:51-58 (6:51-59)», «João 6,51-58 (6,51-59)». En español no cambia nada.
- Widget del día: la misma etiqueta. La etiqueta abreviada del widget compacto se queda con el número del leccionario, por espacio.

## Pruebas

`JohnSixLectionaryTest` (nueva): el Corpus 2026 lee 51–59 en EN y PT y 51–58 en ES, y termina en «live for ever»; etiquetas con y sin paréntesis; los rangos 6,41-51, 6,60-69, 6,37-40 y 6,1-15; la lectura de Misa del 4-VI-2026; el widget en EN y ES. Lista en `ci/pruebas/juan6.txt`.

## Pendiente

- Prueba en el teléfono (Jose): Misa del Corpus del año A en inglés y portugués, y el widget del día.
- Las lecturas de proveedores en línea que se completan con la Biblia incluida (`massPassage`) también leen el pasaje entero, pero su etiqueta sigue siendo la del proveedor, sin el número de la edición entre paréntesis.

## Reversión

Un commit. Revertirlo vuelve a las referencias sin conversión.
