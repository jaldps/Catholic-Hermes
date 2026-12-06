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

## Avance 4 · Cómo se reza la Divina Misericordia

- La ficha de la Novena ofrece «Cómo se reza» y un resumen de las nueve intenciones con su número del *Diario*. Distingue las intenciones de cada día del rezo de la Coronilla. El resumen va del Viernes Santo al sábado anterior al Domingo de la Divina Misericordia.
- La hoja de la Coronilla explica las cuentas iniciales, las cinco decenas, el cierre y la Hora de la Misericordia. Las dos citas del *Diario* son traducciones propias del polaco, con atribución a las palabras de Jesús según santa Faustina en revelación privada. «Te permitiré penetrar en Mi tristeza mortal» figura con su número, 1320. Los textos ya incluidos de la novena y la coronilla se conservan.
- Ambas guías presentan las condiciones de la indulgencia plenaria y los actos previstos por la Penitenciaría Apostólica para el segundo domingo de Pascua. El lector puede abrir el decreto en el idioma de la app. [Español](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_sp.html) · [English](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_en.html) · [Português](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_po.html).
- Fuente del *Diario*, índice de la Congregación de las Hermanas de Nuestra Señora de la Misericordia. [§475](https://www.faustyna.pl/zmbm/konkordancja-do-dzienniczka-sw-siostry-faustyny/?diary=475) · [§476](https://www.faustyna.pl/zmbm/konkordancja-do-dzienniczka-sw-siostry-faustyny/?diary=476) · [§796](https://www.faustyna.pl/zmbm/konkordancja-do-dzienniczka-sw-siostry-faustyny/?diary=796) · [§§1209–1229](https://www.faustyna.pl/zmbm/konkordancja-do-dzienniczka-sw-siostry-faustyny/?diary=1209) · [§1320](https://www.faustyna.pl/zmbm/konkordancja-do-dzienniczka-sw-siostry-faustyny/?diary=1320) · [§1572](https://www.faustyna.pl/zmbm/konkordancja-do-dzienniczka-sw-siostry-faustyny/?diary=1572).
- Referencia para distinguir la novena de intenciones y la novena de coronillas. [Marianos de la Inmaculada Concepción](https://www.thedivinemercy.org/articles/difference-between-chaplet-and-novena).

## Cierre · evidencia

- Compilar Kotlin de producción y de tests pasó. La última ejecución dirigida terminó con 36 casos aprobados entre Misa, caché, misal y novenas. Incluye las tres capturas de Misa con datos controlados y la apertura de la guía, sus nueve intenciones y el enlace al decreto. El arnés de precepto aprobó su caso diurno, con otras tres parametrizaciones omitidas por el propio arnés.
- Capturas del arnés, posteriores al cambio. [Misa ES, Día](fix-4-shots/es_day_api.webp) · [Mass EN, Night](fix-4-shots/en_night_api.webp) · [Missa PT, Dia](fix-4-shots/pt_day_api.webp) · [Novena ES, texto al 130 %](fix-4-shots/mercy-novena-es-130.webp). La matriz completa de anchos, apariencias e idiomas corresponde al dock. Faltan las láminas antes/después de todos los demás paneles, incluida la hoja de la Coronilla.
- El primer intento de Gradle agotó la memoria. Se separaron compilación y ejecución dirigida. Los dos selectores de pruebas ajustados aceptan el botón de la fila y distinguen el pie de procedencia del texto del selector. La última ejecución completó ambas verificaciones.
