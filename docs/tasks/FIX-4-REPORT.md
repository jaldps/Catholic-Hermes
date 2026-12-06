# FIX-4 · Decisiones de Jose y contenido nuevo

Base `7f38f124` de `origin/CatholicGPT`. Rama `ext/fix-4-codex`.

## Avance 1 · Nombres y ritual

- El dock usa una sola línea. El ajuste de Jose posterior a D2 deja «Mi camino» en ES, «Path» en EN y «Rota» en PT-BR. En las pantallas raíz se leen «Mi camino», «My path» y «Meu caminho». El dock ajusta el tamaño cuando hace falta para que el nombre se lea completo. Inicio conserva el saludo aprobado en D3.
- Inicio, Mi camino y el widget usan «Tentaciones y victorias» y sus equivalentes EN/PT-BR. El widget conserva sus dimensiones y muestra el título en hasta dos líneas.
- Inicio y Orar usan el mismo título para «Ritual de la noche», «Night ritual» y «Ritual da noite».
- Compilación Kotlin y test `catholic1DockMatrix` aprobados. El arnés verifica el texto exacto, una sola línea y la posición de los glifos dentro de la pestaña en 16 configuraciones. Incluye los 12 cruces de idioma, ancho y tamaño de texto, más cuatro muestras de apariencia y color del dock. [360 dp](fix-4-shots/dock-360.webp) · [411 dp](fix-4-shots/dock-411.webp).
- La referencia anterior generó los 16 PNG. La comprobación auxiliar de su ruta esperaba otra carpeta y devolvió error. Las láminas usan los PNG reales escritos en `app/build/screenshots/app`.

## Avance 2 · Precepto, ayuno y abstinencia

- En Recordatorios, Días de precepto permite indicar si el precepto se conserva en la fecha trasladada. La opción empieza apagada. Si se deja apagada, la víspera de la fecha original informa del traslado y orienta a consultar a la parroquia. Los domingos mantienen su aviso propio.
- El aviso de ayuno y abstinencia empieza apagado, a las 19:00 de la víspera. Al activarlo se elige la práctica local de los viernes fuera de Cuaresma. Ceniza y Viernes Santo usan el aviso de ayuno y abstinencia. Una solemnidad en viernes queda exenta. «Hoy en la Iglesia» muestra la observancia que corresponde con el canon aplicable.
- Las preferencias viajan en el grupo de recordatorios de la copia de seguridad. Pasaron los 23 casos de `NoticeSelectorTest`, `NoticeBackupTest`, `NoticeUiTest`, `WidgetRemoteViewsTest` y `HomePrayerMomentNavigationTest`, incluidos los traslados de la Inmaculada y San José, las tres opciones de viernes y la restauración de la copia.
- Fuentes para las condiciones de edad y la autoridad de las conferencias episcopales. [Código de Derecho Canónico, cc. 1244–1253](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann1244-1253_en.html) · [USCCB, ayuno y abstinencia](https://www.usccb.org/prayer-and-worship/liturgical-year-and-calendar/lent/catholic-information-on-lenten-fast-and-abstinence).

## Avance 3 · Procedencia de la Misa y respaldo

- Debajo de las lecturas aparece el calendario que corresponde al material mostrado, junto con su fuente. Para las API se indica el país de su calendario. Para la selección incluida se identifican los traslados elegidos cuando cambian la celebración del día.
- La fuente alternativa en línea precede a la caché de esa fecha e idioma. Si ambas fuentes fallan, se muestran las selecciones incluidas que estén disponibles. El selector conserva la preferencia del usuario. El texto de Vatican News se mantiene aparte, con el aviso de celebración distinta cuando se puede comprobar por la cita evangélica o por el traslado del calendario.
- Pasaron 24 casos de `MassReadingsApiTest`, `MassReadingSelectionTest`, `MassVaticanSourceTest`, `MassBundledReadingsTest` y `MissalTest`, incluidos la fuente alternativa y el comentario de otra celebración. Las pruebas usan respuestas controladas y el leccionario incluido.
- Fuentes identificadas en la app. [Vatican News](https://www.vaticannews.va/es/evangelio-de-hoy.html) · [Lecturas del Día](https://lecturasdeldia.org/) · [Ave](https://ave-daily.vercel.app/#mass) · [Liturgia Diária](https://github.com/Dancrf/liturgia-diaria).
