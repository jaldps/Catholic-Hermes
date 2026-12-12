# Ediciones y formularios para revisión de Chaty

Los seis archivos de `candidatos/` están completos en ES/EN/PT para nueve
días. Cada uno conserva las dimensiones y claves de la ficha original.
Los glifos y la puntuación se han normalizado en las transcripciones
inglesas. Las traducciones son propias a partir de los pasajes identificados.
El marco editorial usa las oraciones comunes y el punto de intención
existentes en la app. No se han escrito meditaciones o peticiones nuevas
para simular partes del impreso.

| ID | Material entregado, fuente y alcance |
| --- | --- |
| 077 | Oración única de Lasance, *Prayer Book for Religious*, Benziger 1914, © 1904, p. 585. La página contiene oraciones separadas a Miguel, Rafael y Gabriel. Se tomó la oración de Gabriel solamente. Repartirla en nueve jornadas es una decisión editorial sometida a Chaty. [Imagen del impreso](https://archive.org/download/prayerbookreligi00lasauoft/page/n596.jpg) |
| 104 | «Oración diaria» del impreso de Antonio Ovando, México, 1802, imágenes IIIF 9–12. Transcripción normalizada y traducciones propias ES/EN/PT. El testigo la prescribe como común diaria. Se ofrece como formulario breve para decisión de Chaty, separado de los nueve propios. [Facsímil](https://iiif.wellcomecollection.org/presentation/b29300411) · [Salto del último día](104-OVANDO.md) |
| 176 | Súplica atribuida a Liduvina en J.-K. Huysmans, *Sainte Lydwine de Schiedam*, 1911, p. 138, en el relato de los estigmas («Seigneur, mon Dieu… votre grâce me suffit»). Se propone una forma breve con esa cita completa. El relato explica a qué se refiere «estos signos». Tomás de Kempis, traducción de Scully de 1912, aporta una biografía, sin verificar un novenario. [Huysmans](https://archive.org/details/saintelydwinedes00huys_0) · [Kempis](https://archive.org/details/schiedamvirgin00kempuoft) |
| 178 | Colecta histórica en latín del 13 de abril para «B. Margarita de Castello», *Breviarium iuxta ritum Sacri Ordinis Prædicatorum*, 1909, vol. I, p. 1084. Se preserva su título interno histórico de beata y se explicita que el breve cierre se escribe a partir de «Per.». La repetición de nueve días es editorial. Se requiere revisión pastoral independiente de la cláusula sobre la ceguera. [Breviario](https://archive.org/details/BrevariumIuxtaRitumSacriOrdinisPraedicatorum) |
| 195 | Traducciones propias del manuscrito francés Pri 07, oración a Jesús en el sagrario, recto y verso, 16-VII-1895. Se propone un formulario de nueve jornadas con esta oración de Teresita y se distingue de la petición de una rosa y de la segunda oración de la forma breve. Esa segunda oración sigue siendo un problema documental separado. La edición brasileña de 1926 es una novena histórica distinta. Su portada dice «Direitos de tradução reservados» y no identifica al autor más allá de «um Carmelita Descalço». La verificación de la reserva impide presumir permiso para copiarla o traducirla. [Manuscrito Pri 07](https://archives.carmeldelisieux.fr/archive/priere-a-jesus-au-tabernacle/) · [Impreso 1926](https://drive.google.com/file/d/1UqupNUIGcqBl1oxM8YoKXRxJ2V0_ZPuh/view) |
| 213 | Novena del Inmaculado Corazón en A. A. Lings, *Our Favorite Novenas*, Benziger, copyright indicado 1897, pp. 199–201. Oración y alabanza completas, en párrafos y sin copiar la sección de indulgencias ni la letanía siguiente. La forma repetida sustituiría una recensión distinta si Chaty la adopta. El inglés histórico y la nota distinguen homenaje a María y adoración a Dios. [Impreso](https://archive.org/details/ourfavoritenoven0000revd/page/n206/mode/1up) |

Los candidatos se apoyan en textos antiguos publicados y en la autoría del
manuscrito de Teresita. La lectura del facsímil y la antigüedad no se
extrapolan a las traducciones modernas, licencias digitales, indulgencias o
una aprobación eclesial. En las entradas 104, 176, 178 y 195, el nombre del
formulario debe indicar la práctica real si se activa. La etiqueta propuesta
de cada lengua está en `historical-texts.json`.

## Transición y validación

`python3 docs/tasks/novena-codex-r2-historical-completion/build-historical.py --verify --output docs/tasks/novena-codex-r2-historical-completion/candidatos`
verifica salida byte a byte desde la base fijada. [Huellas](historical-hashes.txt).
El [replay Kotlin](historical-kotlin.txt) usa las funciones del lector.
Confirma narración literal y ausencia de contadores ajenos en 162 jornadas
de candidatos, y revisa 54 jornadas de 215/255, antes de la aplicación de la mejora de 215. Ejecutar
`bash replay-238.sh fee2bfd7 RUTA_CANDIDATOS historical` desde la raíz con
las variables de Kotlin descritas en el propio script.

Chaty puede copiar un candidato seleccionado a su ruta Android con el mismo
`bodyFile`. Mantener ID, intención y días. Actualizar simultáneamente
fixture y tres filas de matriz con las huellas, conteo de cuerpos y decisión
de familia. Revisar que títulos, origen, procedencia y enlace a edición
completa describan la nueva forma si hay adopción. Conservar las aperturas
pastorales y los originales en Git. La acción de 104/176/178/195 es adopción de
un formulario editorial con fuente, no restauración de los propios
históricos ni prueba de autorización de la edición actual. El candidato 213
no conserva el ciclo de Fátima: conciliar ese ámbito en un nuevo inventario
si Chaty decide adoptar Lings. Los cuerpos de estas seis entradas se
entregan en documentación para selección, por lo que no afectan al
inventario en ejecución.

Pruebas centrales propuestas tras selección: `NovenaAssetIntegrityTest`,
`NovenaProvenanceTest`, `NovenaCatalogLoadingTest`,
`NovenaReleasedHistoricalFormsTest` (plantilla adjunta), más
`NovenaLot61SequencesTest` y `NovenaPhase3Lot15And16Test` para conciliar
las expectativas de las familias anteriores con el nuevo conjunto.
