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
- **Martirologio romano tradicional**, edición de 1960: 3204 entradas, los 365 días, en español, inglés, portugués y latín. Se abre desde «Hoy en la Iglesia».

| Idioma | Texto | Procedencia |
|---|---|---|
| Latín | Divinum Officium | MIT, commit `5b0a9d04` |
| Español, por defecto | Traducción propia de todas las entradas, hecha del latín en diciembre de 2026 por Claude | De este proyecto |
| Español, alternativa | Divinum Officium, 3054 entradas. Las que faltan van en la traducción propia | Subido en 2020 sin indicar la fuente. Incluido por decisión del dueño (23-dic) |
| Portugués | Divinum Officium | MIT, traducido del latín en septiembre de 2026 |
| Inglés | Divinum Officium; 205 entradas que le faltan, traducidas aquí del latín | Importado en 2011 sin indicar la fuente |

- **Dos entradas no se muestran en ningún idioma:** 24 de marzo, Simón de Trento (acusación de crimen ritual contra los judíos; la Iglesia suprimió el culto en 1965), y 9 de noviembre, imagen de Beirut (leyenda del mismo tipo). La segunda la propone el coordinador y espera el visto bueno del dueño. La lista está en `tools/martyrology/build.py`.
- **Comprobado:** cada fecha romana del latín coincide con la fecha moderna de las dos traducciones propias; todos los días tienen texto en cada versión.
- **Inglés:** Divinum Officium anunciaba 54 fiestas la víspera. `build.py` las pasa a su propio día.
- **Crítico (23-dic):** 60 entradas en español y 25 en inglés contra el latín, sin sentidos cambiados ni datos perdidos. Sus correcciones están aplicadas; la versión corregida no ha pasado otra revisión.
- **Sin comprobar:** ninguna persona ha revisado las traducciones propias.
- **Falta:** los anuncios de las fiestas movibles (Pascua, Pentecostés y otras).
- Datos y script: `tools/martyrology/`.

## Explorar · hecho

Dos grupos, «Conocer la fe» y «Vida de la Iglesia», con los mismos ocho destinos y las mismas etiquetas de prueba.
