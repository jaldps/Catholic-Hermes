# Avance

## Biblia en portugués · hecho

- **Causa.** Nuestro texto sale de la edición de Matos Soares de 1956. El escáner leyó comas gastadas como puntos.
- **Cotejo.** 146 puntos seguidos de minúscula, vistos uno a uno en el [escaneado de la página](https://archive.org/details/sagradasescriturasbibliasagradape.matossoares) y comparados con la [edición de 1927–1950](https://archive.org/details/biblia-vulgata-pe-matos-soares-4-volumes-compactos).
- **Resultado.** 140 correcciones: comas restauradas, 8 motas eliminadas y mayúscula inicial en los Salmos 13 y 85. Los otros 7 puntos son correctos: las letras hebreas de Lamentaciones y «i. e.» en Amós. En los mismos versículos se corrigieron «era pé» (Daniel 8,6) y «fazei mal» (Eclesiástico 19,19).
- **Dónde.** `tools/bibles/pt_misread_commas.tsv` y su script, que se puede repetir sin cambiar nada más.
- **Sin revisar.** Un punto mal leído delante de mayúscula no se detecta con este método. No equivale a una revisión completa de la Biblia. Mateo 5,37 dice «não não», sin coma, también en la página: se deja igual.

## Calendario de 2026 · primera pasada, parejas sin aprobar

- LitCal 5.7, año civil 2026, consultado el 23-XII-2026. [Tabla](calendario-2026.tsv): 429 de las 430 filas son nombres sin emparejar con la app y siguen pendientes de decisión.
- **Una sola diferencia de rango entre lo ya emparejado:** María Magdalena, 22 de julio. La app da fiesta, como el decreto de 2016.
- Si se aprueban las parejas propuestas en [C04V](../vida-catolica/informes/C04V.md), ningún santo cae en otra fecha. LitCal todavía no incluye a Newman el 9 de octubre.
- La app no ofrece la memoria libre de Santa María en sábado, que LitCal da 18 veces en 2026. Queda como mejora.
- Falta la segunda fuente independiente.

## Hoy en la Iglesia · antífona y martirologio hechos

- Del 17 al 23 de diciembre, la sección empieza con la antífona «Oh» del día. El texto se lee de la propia oración de Orar, sin copias. El latín sale de Divinum Officium (MIT), con su licencia en Licencias. Se añadieron dos comas donde la fuente marca la pausa con un asterisco, los días 19 y 21.
- **Martirologio romano tradicional**, edición de 1960: 3206 entradas, los 365 días, en español, inglés, portugués y latín. Se abre desde «Hoy en la Iglesia».

| Idioma | Texto | Procedencia |
|---|---|---|
| Latín | Divinum Officium | MIT, commit `5b0a9d04` |
| Español, por defecto | Traducción propia de todas las entradas, hecha del latín en diciembre de 2026 por Claude | De este proyecto |
| Español, alternativa | Divinum Officium, 3056 entradas. Las que faltan van en la traducción propia | Subido en 2020 sin indicar la fuente. Incluido por decisión del dueño (23-dic) |
| Portugués | Divinum Officium | MIT, traducido del latín en septiembre de 2026 |
| Inglés | Divinum Officium; 205 entradas que le faltan, traducidas aquí del latín | Importado en 2011 sin indicar la fuente |

- **Texto íntegro:** no se omite ninguna entrada (decisión del dueño, 23-dic).
- **Comprobado:** cada fecha romana del latín coincide con la fecha moderna de las dos traducciones propias; todos los días tienen texto en cada versión.
- **Inglés:** Divinum Officium anunciaba 54 fiestas la víspera. `build.py` las pasa a su propio día.
- **Crítico (23-dic):** 60 entradas en español y 25 en inglés contra el latín, sin sentidos cambiados ni datos perdidos. Sus correcciones están aplicadas; la versión corregida no ha pasado otra revisión.
- **Sin comprobar:** ninguna persona ha revisado las traducciones propias.
- **Falta:** los anuncios de las fiestas movibles (Pascua, Pentecostés y otras).
- Datos y script: `tools/martyrology/`.

## Explorar · hecho

Dos grupos, «Conocer la fe» y «Vida de la Iglesia», con los mismos ocho destinos y las mismas etiquetas de prueba.

## Seis piezas del plan · en la 2.7.6

Rama `claude/plan-piezas-nuevas`.

| Pieza | Dónde | Contenido |
|---|---|---|
| Latín al lado | Orar y Rosario | Texto latino junto al vernáculo. Solo las oraciones con latín en las fuentes; ninguna completada a mano |
| Temas de la Biblia | Leer → Estudio | 30 temas, 309 pasajes en la Biblia elegida |
| Mirar para rezar | Leer → Estudio | Las 20 pinturas de los misterios, con detalles para mirar |
| Atlas bíblico | Leer → Estudio | 1.113 lugares (194 conocidos, 421 probables, 350 discutidos, 148 regiones) y los cuatro viajes de Pablo |
| Ramillete espiritual | Mi camino | Ofrendas por una persona y tarjeta para enviar. Entra en la copia de seguridad |
| Canto con partitura | Mi camino → Prácticas | Doce cantos con notas cuadradas, melodía guía y traducción por estrofa |

- **Atlas.** Quince lugares de los libros deuterocanónicos no están en la fuente; su posición la pusimos nosotros. Lo mismo la certeza «probable» del Gólgota, que la fuente da como discutido. Datos y guiones: `tools/atlas/`.
- **Canto.** No lleva los signos rítmicos que añadió Solesmes: solo las notas de la edición vaticana. La melodía guía usa notas iguales. Datos y guiones: `tools/chant/`.
- **Salmos · corregido en la 2.7.6.** La Biblia inglesa incluida omite el título de 58 salmos y cuenta un versículo menos en cada uno: ahora la cita se ajusta, y la etiqueta muestra los dos números. El versículo del día y las citas de las respuestas de doctrina usaban el número moderno en Biblias que cuentan un salmo menos, y mostraban el salmo siguiente en los tres idiomas. También quedan bien los versículos de los salmos 10, 11, 115, 116 y 147, que la Vulgata une o divide. Prueba: `PsalmVersesTest`.
- **Crítico (25 dic).** Quince hallazgos (1 grave, 5 importantes, 9 menores): catorce corregidos y uno a medias: en el segundo viaje, con el mapa sin acercar, «Atenas» queda entre dos puntos y Éfeso sin nombre. El latín de «Alma Redemptoris» está corregido; el otro caso de ese hallazgo no era un fallo: «Ven, Espíritu Santo» no muestra ninguna respuesta sin latín, porque el texto que se ve es la secuencia entera.
- **Nombres del atlas.** «En la Biblia …» solo aparece si ese nombre está impreso en el versículo que se muestra: 565 de los 688 anteriores.
- **Sin comprobar en un teléfono:** sonido de la melodía guía, gestos del mapa, TalkBack y envío de la tarjeta.

## El sonido de Mi oratorio en toda la app · para la 2.7.7

Rama `claude/velita-ambiente`.

- **Qué hace.** Los dos sonidos siguen mientras se cambia de pantalla. Una velita de 12 dp, en el margen lateral, indica que hay sonido; al tocarla se pausa, se apaga o se abre Mi oratorio. Se mueve manteniéndola pulsada y se puede ocultar.
- **Cuándo calla.** La narración lo baja al 30 % y la melodía guía de los cantos lo silencia. Se pausa con una llamada, con música de otra app, al desconectar los auriculares y al salir de la app o apagarse la pantalla. La app siempre arranca en silencio.
- **Tiempo de silencio.** Si se sale de Mi oratorio con el tiempo en marcha, el sonido termina a su hora.
- **Cómo.** `OratoryAmbience` (estado, foco y pausas) y `AmbienceLoop` (reproduce el archivo sin cargarlo entero). La página solo elige. En un WebView antiguo sigue sonando la página, como antes.
- **Pruebas:** `OratoryAmbienceTest`, `tools/check_oratory_dom.js`, y empalmes medidos con los siete archivos reales. Capturas: `-Pshots.details=velita`.
- **Sin comprobar en un teléfono:** el sonido real, una llamada, auriculares y TalkBack.
