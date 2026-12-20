# Evidencia de partida y fuentes

[Plan y encargos](README.md) · **Consulta y revisión del 20 de diciembre de 2026** · [CatholicGPT 29b52a74](https://github.com/jaldps/Catholic-Hermes/commit/29b52a74275c428477543f776ff89f6338a6978d).

## Alcance

Revisión del código, datos y pruebas existentes de 2.6.17. La etiqueta [v2.6.17](https://github.com/jaldps/Catholic-Hermes/tree/v2.6.17) apunta a `0bd298ad`. La única diferencia entre esa etiqueta y la base revisada es `dist/README.md`. Se ejecutó el motor de calendario Kotlin de esa base en la JVM y se consultaron fuentes públicas. Esto no constituye una auditoría exhaustiva de todas las traducciones, una comparación de leccionarios nacionales, una prueba de dispositivo o una escucha de voces. Las pruebas Android indicadas en las fichas son **para las implementaciones futuras**.

| Evidencia comprobada | Qué significa para el reparto |
|---|---|
| [Última entrega documentada](../../../dist/README.md) y [plan anterior](../mejoras-6/PLAN.md) | Avisos a pantalla completa opcionales, reloj con avisos, fin de novena, filtros de una línea, fondos y vela ya están en la base. |
| [Mi oratorio](../mi-oratorio/fase-3.md) y [rendimiento](../rendimiento/ESTADO.md) | Preservar el producto independiente y lo trabajado en audio. Los informes previos no acreditan escucha o mediciones en todos los teléfonos. |
| [Importador](../../../tools/import-general-roman.py), [datos generados](../../../app/src/main/java/com/example/data/liturgy/GeneralRomanSanctoral.kt) y [origen Romcal](https://github.com/romcal/romcal/tree/0671305334e0a5ae7eec8f50a46c7a21e3e40347) | 219 filas fijas importadas, además de reglas propias. No sustituir el motor por una consulta diaria. El número de filas no equivale a días de celebración. |
| [Ocasiones](../../../app/src/main/assets/prayers/occasions.json), [novenas](../../../app/src/main/assets/novenas/index.json), [coronillas](../../../app/src/main/assets/chaplets), [perfiles](../../../app/src/main/assets/onboarding/profiles.json) | 79 ocasiones, 25 del grupo NEED, 264 registros en índice, 55 archivos JSON de coronillas y 19 sugerencias repartidas en tres perfiles. Son conteos estructurales. |
| [Estudio inicial](../../../app/src/main/java/com/example/data/repository/CatholicBibleCourseData.kt), [series heredadas](../../../app/src/main/java/com/example/data/repository/ScriptureStudyData.kt), [cursos](../../../app/src/main/assets/courses) y [planes](../../../app/src/main/assets/plans) | 5 + 15 + 20 lecciones. Las 15 referencias antiguas están como cadenas en español. Los dos planes tienen 365 entradas cada uno. |
| [Santos](../../../app/src/main/assets/saints) | La suma de las longitudes de `saints-q*.json` es 215 y de `saints-world*.json` es 56. La presencia de `patronages.es` no vacío da 57 y 0 respectivamente. No implica que falten patronazgos para todos los demás. |

## Resultado del motor real

Se compiló el subconjunto sin dependencias Android y se llamó a `dayInfo` para **2.557 fechas consecutivas**, desde 2024-01-01 hasta 2030-12-31 con las reglas predeterminadas. Es una muestra de comportamiento reproducible, no una certificación litúrgica de las 2.557 fechas. La comprobación de las combinaciones de traslados y de las pantallas es trabajo de C01–C03.

| Fecha civil | Salida observada | Contraste de interés |
|---|---|---|
| 2024-03-25 / 04-08 | Lunes de Semana Santa / Anunciación | El catálogo de ocasiones fija 03-25. La celebración ocurre el 8 de abril. |
| 2024-12-08 / 12-09 | Domingo II de Adviento / Inmaculada Concepción | Otra fecha fija en Orar. Un traslado litúrgico no determina por sí solo el precepto. |
| 2026-01-20 | Dos opcionales, Fabián y Sebastián | Conservar alternativas. La cadena PT de Fabián contiene «pap». |
| 2026-01-28 | `ot_3_day3`, memoria de Tomás de Aquino | El título ES lo llama obispo. La clave de la ficha y EN/PT identifican al presbítero. |
| 2026-02-18 / 03-06 | Ceniza con ayuno y abstinencia / feria con abstinencia | El filtro actual de agenda omite ese viernes como día futuro. |
| 2026-04-02 a 04-05 | `holy_thursday_evening`, `good_friday`, `holy_saturday_no_daytime_mass`, `easter_sunday` | No equivale a cuatro celebraciones con el mismo orden de Misa. |
| 2026-04-12 | `divine_mercy` | Fecha de cierre de referencia para comprobar la preparación devocional del 3 al 11. |
| 2026-05-14 | Ascensión en jueves | Probar también la regla explícita de domingo y que una fuente remota no la silencie. |
| 2026-06-12 | Sagrado Corazón, solemnidad en viernes, abstinencia falsa | Caso de control para no aplicar un aviso genérico a todo viernes. |
| 2026-07-22 | `mary_magdalene`, `FEAST` | Correcto frente al decreto. El proveedor de contraste dio otro rango. |
| 2026-10-12 | Feria del tiempo ordinario | Aparecida está en las ocasiones. Conservar su oración sin anunciar una fiesta general. |
| 2026-12-12 | Opción de Nuestra Señora de Guadalupe | No excluir automáticamente un nombre geográfico. |

### Reproducción en un directorio temporal

Desde la raíz del SHA indicado con el entorno preparado. Se usa el compilador incluido en Gradle, sin iniciar tareas de Android. La salida contiene fecha, clave del leccionario, título ES, rango, marca de precepto del motor, ayuno, abstinencia, tiempo y opcionales. `ObligationDays` y `FridayPenance` añaden contexto en otros consumidores.

```sh
source /workspace/.cloud-setup/env.sh
out=$(mktemp -d)
lib=/tmp/catholic-toolchain/gradle-9.3.1/lib
k=app/src/main/java/com/example
cat > "$out/Probe.kt" <<'KOTLIN'
import com.example.data.liturgy.*
fun main() {
  for (year in 2024..2030) {
    var date = CalendarDate(year,1,1)
    while(date.year==year){
      val x = LiturgicalCalendar.dayInfo(date)
      println(listOf("%04d-%02d-%02d".format(year,date.month,date.day),x.lectionaryKey,x.title.es,x.rank,x.isHolyDayOfObligation,x.isFastDay,x.isAbstinenceDay,x.season,x.optionalCelebrations.joinToString { it.es }).joinToString("\t"))
      date=date.plusDays(1)
    }
  }
}
KOTLIN
java -cp "$lib/*" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect \
  -cp "$lib/kotlin-stdlib-2.2.21.jar" "$k/data/models/Language.kt" \
  "$k/data/liturgy/LiturgicalCalendar.kt" "$k/data/liturgy/GeneralRomanSanctoral.kt" \
  "$out/Probe.kt" -d "$out/probe.jar"
java -cp "$out/probe.jar:$lib/*" ProbeKt > "$out/days.tsv"
wc -l "$out/days.tsv"
sha256sum "$out/days.tsv"
```

SHA-256 observado del TSV en el entorno de revisión · `6ea682b69e72bf27707b81b0bf10718fd6f39a9a1b558b4abaf702aa281ef79f`. Solo identifica el resultado de partida. No se debe exigir que siga igual al corregir datos.

## Comparación de servicios de calendario

Consulta HTTP real, sin credenciales ni datos del usuario. Los estados pertenecen a esta prueba y pueden cambiar. Ninguno se adopta como dependencia de ejecución.

| Petición | Resultado recibido |
|---|---|
| [LitCal v5, 2026 sin parámetros](https://litcal.johnromanodorazio.com/api/v5/calendar/2026) | HTTP 200, versión 5.7, latín. Año **litúrgico** por defecto. 547 eventos entre 2025-11-29 y 2026-11-28, incluyendo vigilias. |
| [LitCal v5, año CIVIL](https://litcal.johnromanodorazio.com/api/v5/calendar/2026?year_type=CIVIL) | HTTP 200, versión 5.7, latín. 548 eventos en 366 fechas distintas, 62 marcados como vigilias. Incluye 2025-12-31. Epifanía 6-I, Ascensión y Corpus en jueves. |
| [Mismo año, EN](https://litcal.johnromanodorazio.com/api/v5/calendar/2026?year_type=CIVIL&locale=en) | HTTP 200, `locale=en_US` en las opciones de respuesta. No deducir el ámbito de celebración del código lingüístico. |
| [ES](https://litcal.johnromanodorazio.com/api/v5/calendar/2026?year_type=CIVIL&locale=es) y [PT](https://litcal.johnromanodorazio.com/api/v5/calendar/2026?year_type=CIVIL&locale=pt) | HTTP 503 en ambas pruebas. El servicio informó que faltaba el archivo del sanctoral del leccionario en ese idioma. |
| [CalAPI, 8-XII](https://calapi.inadiutorium.cz/api/v0/en/calendars/default/2026/12/8) y [hoy](https://calapi.inadiutorium.cz/api/v0/en/calendars/default/today) | HTTP 503 en ambas consultas desde este entorno. No se pudo comprobar su contenido. No implica indisponibilidad permanente. |

**Diferencia decisiva** · Para el 22-VII-2026, LitCal devolvió `event_key=StMaryMagdalene`, `grade=3` y `grade_lcl=Memoria obligatoria` en latín, `Memorial` en inglés. El [decreto del 3 de junio de 2016](https://www.vatican.va/roman_curia/congregations/ccdds/documents/sanctae-m-magdalenae-decretum_sp.pdf) elevó la celebración al grado de fiesta en el Calendario Romano General. Prevalece el decreto. No degradar el dato correcto de Catholic1.

**Cómo repetir el contraste** · [Documentación del servicio](https://litcal.johnromanodorazio.com/). Usar el mismo terminal del ejemplo anterior, donde ya se definió `$out`. Comprobar HTTP, tipo de contenido, `metadata.version` y `settings`, luego separar `is_vigil_mass` y comparar `year/month/day` como fecha civil. No convertir medianoche UTC a la zona del teléfono. No importar los valores de preceptos del servicio ni los textos del leccionario. La licencia del código de un servidor no concede por sí sola derechos sobre cada edición devuelta.

```sh
curl --fail --location --max-time 30 'https://litcal.johnromanodorazio.com/api/v5/calendar/2026?year_type=CIVIL' -o "$out/litcal.json"
python3 - "$out/litcal.json" <<'PY'
import json, sys
with open(sys.argv[1], encoding="utf-8") as f:
    data = json.load(f)
events = data["litcal"]
print(data["metadata"]["version"], data["settings"]["year_type"], data["settings"]["locale"])
print(len(events), len({(e["year"],e["month"],e["day"]) for e in events}))
for e in events:
    if e["event_key"] == "StMaryMagdalene":
        print(e["date"], e["grade"], e["grade_lcl"])
PY
```

## Autoridades y uso preciso

- [Pablo VI, Mysterii paschalis](https://www.vatican.va/content/paul-vi/es/motu_proprio/documents/hf_p-vi_motu-proprio_19690214_mysterii-paschalis.html) y [Sacrosanctum Concilium, 106 y 111](https://www.vatican.va/archive/hist_councils/ii_vatican_council/documents/vat-ii_const_19631204_sacrosanctum-concilium_sp.html). Domingo, año litúrgico y distinción entre celebración general y particular. Para cambios concretos comprobar el decreto aplicable en el [Dicasterio para el Culto Divino](https://www.cultodivino.va/en/documenti.html). El motu proprio por sí solo no es una lista actualizada.
- [CIC, cc. 1244–1253](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann1244-1253_en.html). Días de precepto, celebraciones, penitencia y competencia de conferencias episcopales. No universalizar la disciplina de un país.
- [IGMR, 27–28, 42–43, 46–90](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20030317_ordinamento-messale_sp.html) y [CIC, cc. 838 y 846](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann834-878_en.html). Estructura de la Misa, posturas y autoridad sobre los textos. [Triduo](https://www.usccb.org/prayer-worship/liturgical-year/triduum) se consulta por la distinción entre celebraciones, sin importar propios nacionales.
- [CIC, cc. 916, 919 y 921–922](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann879-958_en.html) y [998–1007](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann998-1165_en.html). Comunión, Viático y Unción de los enfermos.
- [Santo Tomás de Aquino, 28-I-2026](https://bible.usccb.org/bible/readings/012826.cfm). Se utiliza para cotejar el título de presbítero y doctor, no para adoptar el calendario estadounidense.
- [CIC, cc. 992–997](https://www.vatican.va/archive/cod-iuris-canonici/eng/documents/cic_lib4-cann959-997_en.html) y [Penitenciaría Apostólica, The Gift of the Indulgence, 2–5](https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_pro_20000129_indulgence_en.html). Fundamento y condiciones, insuficientes por sí mismos para acreditar una concesión particular.
- [Benedicto XVI, Verbum Domini, 87](https://www.vatican.va/content/benedict-xvi/es/apost_exhortations/documents/hf_ben-xvi_exh_20100930_verbum-domini.html). Lectura orante, contemplación y acción. Para las Horas consultar además Sacrosanctum Concilium 83–101.

Las referencias justifican las decisiones de alcance. No autorizan por sí mismas a copiar plegarias, traducciones de misales, imágenes ni cartografía.
