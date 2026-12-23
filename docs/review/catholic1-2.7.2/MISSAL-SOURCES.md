# Fuentes alternativas para la Misa del día (búsqueda en GitHub, 23 de diciembre de 2026)

Búsqueda hecha con la API de GitHub (`search/repositories`) y lectura de la página de cada proyecto. Fuente externa:
no se ejecutó ninguno de estos servicios. Lo que dice cada proyecto de sí mismo está citado como afirmación suya.

**Lo primero que hay que saber.** La licencia de un proyecto de GitHub (MIT, Apache) cubre su **código**, no el texto
de las lecturas. Los textos del Leccionario pertenecen a quien los edita: la Conferencia Episcopal Española en España,
la CNBB en Brasil y la Confraternity of Christian Doctrine (NABRE) y la USCCB en Estados Unidos. Ninguno de los proyectos
encontrados ofrece el texto completo de las lecturas en español o portugués con una licencia que permita redistribuirlo.

## Lo que la app ya usa (2.7.4)

| Fuente | Uso actual |
|---|---|
| Vatican News (`/es/evangelio-de-hoy`, `/pt/palavra-do-dia`, `/en/word-of-the-day`) | fuente «Vaticano» |
| `liturgia.up.railway.app/v2/` (proyecto Dancrf/liturgia-diaria) | fuente «API» en portugués |
| `lecturasdeldia.org` | lecturas en español |
| `bible.usccb.org`, `ave-daily.vercel.app` | inglés |

## Candidatos encontrados

| Proyecto | Qué ofrece | Código | Textos | Comentario |
|---|---|---|---|---|
| [Dancrf/liturgia-diaria](https://github.com/Dancrf/liturgia-diaria) (★230) | API en portugués con oraciones, antífonas y lecturas; **v3** admite varias celebraciones el mismo día | sin licencia visible | no lo dice | Es la que ya usa la app, en v2. La v3 permitiría elegir entre varias celebraciones del mismo día. Sin licencia: uso tolerado, no garantizado |
| [zeanuri/lecturasdeldia](https://github.com/zeanuri/lecturasdeldia) | generador de lecturasdeldia.org desde el Leccionario de la CEE, también en euskera | MIT | «Los textos litúrgicos son propiedad de la Conferencia Episcopal Española» | Es la fuente española que ya usa la app. No da permiso para los textos |
| [cpbjr/catholic-readings-api](https://github.com/cpbjr/catholic-readings-api) (★43) | JSON en GitHub Pages: **solo citas** de las lecturas, santos y calendario, en inglés | MIT | no reproduce textos | Útil como **segunda opinión** de las citas del día |
| [westhong/catholic-daily-readings](https://github.com/westhong/catholic-daily-readings) | **solo citas** y número de Leccionario, independiente de la traducción | MIT | declara que los textos NABRE y del Leccionario son de sus titulares, uso privado | Mismo papel: comprobar citas, no mostrar textos |
| [rcolfin/catholic-mass-readings](https://github.com/rcolfin/catholic-mass-readings) | consulta las lecturas de USCCB | Apache-2.0 | los de USCCB (NABRE, con derechos) | Solo inglés; depende de raspar USCCB |
| [Liturgical-Calendar/LiturgicalCalendarAPI](https://github.com/Liturgical-Calendar/LiturgicalCalendarAPI) (★117) | calendario romano general y nacionales, con API | Apache-2.0 | no incluye lecturas | Para comprobar la celebración del día, no las lecturas |
| [romcal/romcal](https://github.com/romcal/romcal) (★154) | calendario litúrgico | MIT | sin lecturas | Ya está en la app |

## Recomendación

1. **No cambiar de proveedor de textos.** Ninguna alternativa tiene mejor licencia para los textos que las actuales, y
   todas dependen de las mismas editoriales.
2. **Añadir una segunda opinión de las citas, sin textos** (cpbjr o westhong, ambos MIT, o una tabla propia del
   Leccionario dominical y ferial). Con la cita esperada de cada lectura, la app puede comprobar que lo que llega del
   Vaticano o de la API está en el lugar correcto antes de mostrarlo. Esto ataca la causa de MISA-01 y MISA-02 aunque
   cambie el formato de una fuente, que es lo que pide «que no vuelva a pasar».
3. **Pasar la fuente portuguesa a la v3** de liturgia-diaria para los días con varias celebraciones.
4. **Antes de mostrar textos de una fuente nueva, pedir permiso a la editorial** (CEE, CNBB) si la app se distribuye
   fuera del uso personal.

Esto es una recomendación técnica. La decisión sobre licencias de textos litúrgicos conviene confirmarla con la
editorial correspondiente.
