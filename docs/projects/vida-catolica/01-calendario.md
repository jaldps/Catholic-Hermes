# 1 · Un día, una celebración y una explicación fiable

[Reparto](README.md) · [Pruebas reales y autoridades](evidencia.md) · [Entrega](05-verificacion.md)

**Objetivo** · Que Inicio, Calendario, Orar, Misa, Santos, recordatorios y reloj hablen del mismo día. El calendario inteligente consiste en resolver precedencia, traslados y contexto sin conexión. La persona ve el **Calendario Romano General del rito romano**, con ese alcance explicado una vez en la información del calendario. La app no puede deducir la obligación personal de una fecha.

## C01

**Responsable de datos litúrgicos · P0 · contrato que desbloquea el resto.**

**Evidencia.** [LiturgicalCalendar.kt](../../../app/src/main/java/com/example/data/liturgy/LiturgicalCalendar.kt) ya combina fechas fijas, sanctoral importado, tiempos fuertes, móviles y traslados. Algunas memorias tienen la clave de lecturas de la feria. Por ejemplo, el 28-I-2026 devuelve `ot_3_day3`. [CatholicDataRepository.kt](../../../app/src/main/java/com/example/data/repository/CatholicDataRepository.kt) en `profileSaintFor` se apoya en nombres además de la fecha. Un texto corregido o traducido no debe decidir la identidad.

1. Caracterizar `dayInfo(date, rules)` tal como está. Ampliar su resultado o adaptar su salida en el mismo módulo. Dar identificadores independientes a la celebración celebrada, a las memorias opcionales admitidas y al formulario de lecturas. Reutilizar las claves del sanctoral y de `fixedDays` / `movableFor`. Para una feria, permitir identidad litúrgica de feria sin santo. Inventariar las excepciones con alias explícitos.
2. El resultado viaja con fecha civil completa, tiempo, rango, ciclo, color, referencias existentes y, si procede, origen del traslado y fecha de celebración. Exponer la procedencia general de cada identificador. Una opcional nunca reemplaza obligatoriamente la feria. Conservar los textos y claves que usan las lecturas, enlaces guardados y progreso.
3. [GeneralRomanSanctoral.kt](../../../app/src/main/java/com/example/data/liturgy/GeneralRomanSanctoral.kt) es generado. Corregir `thomas_aquinas_priest` en ES («presbítero y doctor de la Iglesia», hoy dice «obispo») y `fabian_i_pope` en PT («papa e mártir», hoy dice «pap e mártir»). Hacer los ajustes reproducibles en [el importador](../../../tools/import-general-roman.py) con referencia, idioma y clave. Regenerar desde el pin sin actualizar todo Romcal. Comparar el diff y documentar los otros títulos dudosos por separado.
4. Verificar el inventario general frente a los decretos del Dicasterio, teniendo en cuenta el año de entrada en vigor. Registrar omisiones confirmadas y decidirlas individualmente. Una discrepancia con una API abre una revisión. No debe cambiar la liturgia automáticamente.
5. Mantener `CalendarRules`, incluidas las elecciones manuales de Epifanía, Ascensión y Corpus. El valor de partida sigue siendo el general. Son traslados de las mismas celebraciones. No descargar propios de países, diócesis u órdenes. Cambiar idioma o viajar no cambia esas elecciones.

**Aceptación** · Ningún consumidor nuevo identifica al santo por texto traducido o por la clave ferial. Mismos IDs para los tres idiomas. La fecha desplazada aparece una sola vez en su fecha observada. Probar 2024–2030 con reglas base y las ocho combinaciones de los tres traslados, incluyendo Bautismo del Señor cuando la Epifanía se traslada al 7 u 8. Añadir casos controlados de coincidencia de solemnidades y de dos memorias opcionales. Usar `LiturgicalCalendarTest`, `LiturgicalRegressionTest` y `CalendarRulesJourneyTest`. Verificar las diferencias contra fuentes, no congelar todos los resultados antiguos.

## C02

**Responsable de contenido contextual · P0 · necesita C01.**

**Evidencia.** [PrayerOccasionsCatalog.highlights](../../../app/src/main/java/com/example/data/repository/PrayerOccasionsCatalog.kt) acepta fecha fija **o** clave del leccionario. [occasions.json](../../../app/src/main/assets/prayers/occasions.json) incluye Anunciación el 25-III, Inmaculada el 8-XII y Aparecida el 12-X. [MainApp.kt](../../../app/src/main/java/com/example/ui/MainApp.kt) pasa `worldOn` al «También hoy» de Inicio. El reemplazo de red en `refreshSaintOfTheDay` puede presentar una biografía ajena a la celebración resuelta.

| Contenido | Presentación permitida |
|---|---|
| Celebración general principal | En su fecha observada, con su rango. Si hay perfil compatible se enlaza por clave. |
| Memoria facultativa general admitida | Secundaria, identificada como opcional. Mantener la feria y sus lecturas disponibles. |
| Fiesta impedida o trasladada | Respetar la decisión del calendario. No conservar una segunda celebración en la fecha habitual. Una breve explicación del traslado puede ir en detalle. |
| Propio local, devoción particular, efeméride biográfica | La ficha, la oración o la historia siguen disponibles para consulta. Ninguna festividad propia ni fecha de fiesta local en listados, búsqueda, avisos, widget, destacados o detalle devocional. Se conservan hechos biográficos. |
| Dato sin correspondencia segura o fallo de red | Omitir el destacado. Conservar el día litúrgico y la búsqueda manual. |

1. Clasificar las 79 ocasiones una por una. Entregar tabla de `key` → ID general, tiempo, intención libre o solo catálogo, con justificación de excepciones. Mantener orden y ventana hoy…+7. Sustituir el criterio de fecha cruda por el resultado de C01 con las mismas reglas del usuario. No perder filtros ni oraciones por necesidad.
2. Pasar fecha y reglas al cálculo y a las claves de `remember` en [PrayersAndNovenasScreen.kt](../../../app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt), incluidos subtítulos y detalles. Las fechas de una devoción privada no certifican una fiesta. Etiquetar una intención como «María» o «Confianza» sigue siendo válido cualquier día.
3. Corregir `alsoToday`, `profileSaintFor` y la rama sin perfil. Solo enriquecer desde red con identidad acreditada. Si no hay santo general idóneo, omitir esa fila, sin hueco ni imagen de otra persona. Revisar `SaintsScreen.kt`, `SaintDateLabels.kt`, `SearchSources.kt` y las superficies que muestran fechas de santos del mundo. Conservar biografías y accesos desde favoritos.
4. La pertenencia al calendario se determina por fuente e ID. Un topónimo por sí solo no excluye una memoria facultativa general. No convertir el rango local de Nuestra Señora de Guadalupe en el de toda la Iglesia.

**Aceptación** · Abrir Orar el 24-III-2024, el 1-IV y el 8-IV. La Anunciación no aparece como «mañana» en marzo, entra en la ventana en abril y coincide con Misa. El 8-XII-2024 rige Adviento II y la Inmaculada se señala para el día 9. El 12-X-2026 Aparecida se encuentra al buscar una oración incluso en PT, sin fecha de fiesta local o promoción en «Hoy». Comprobar también una entrada `worldOn` sin correspondencia general y otra que sí tenga correspondencia. Adaptar `PrayerOccasionsCatalogTest`, `SaintsTodayTest` y `SaintsWorldUiTest` para demostrar ambos comportamientos.

## C03

**Responsable de calendario y Android · P0 · después de C02 y del cambio acotado F01.**

**Evidencia.** `CatholicDataRepository.liturgicalCalendarDays` filtra 28 días con `info.isAbstinenceDay && !date.isFriday`. El viernes 6-III-2026 devuelve abstinencia en el motor pero, como viernes ferial futuro, no pasa el filtro. [PilgrimageAndHabitsScreen.kt](../../../app/src/main/java/com/example/ui/screens/PilgrimageAndHabitsScreen.kt) memoriza la lista sin claves y `datesFor` reconstruye fechas avanzando desde hoy. [TodayObservances.kt](../../../app/src/main/java/com/example/data/notices/TodayObservances.kt) ya distingue la opción personal y la consulta de precepto. Reutilizarlo junto con `NoticeSelector` y `penanceOn`.

1. Transportar la fecha completa en cada fila, sin migrar Room para un modelo de pantalla. Actualizar al volver de Ajustes, al cambiar idioma, día civil, huso horario o reglas. Retirar la reconstrucción por número de día. Nunca cambiar la fecha litúrgica de una vista histórica por el mero hecho de recibir la medianoche.
2. Mantener «Hoy» y la agenda de cuatro semanas. Incluir los viernes relevantes con la disciplina aplicable, sin código paralelo para avisos. Permitir abrir cualquier fecha con el selector existente y volver a hoy. Cargar el texto largo al abrir detalle y evitar resolver 28 pasajes completos en el hilo principal. Medir antes y después.
3. Mantener una señal concisa bajo el saludo solo cuando aporte algo. Al tocarla, abrir el motivo, su alcance y la acción correcta. En el reloj pequeño, priorizar la observancia, reservar la novena para donde quepa y mantener una descripción accesible. Evitar un mensaje de precepto duplicado junto al de domingo. Probar también avisos desactivados.
4. Separar **celebración**, **disciplina** y **preferencia privada**. Los domingos presentar Misa dominical. En solemnidades de precepto variable ofrecer «Consulta el precepto» o «Según tu configuración» si se marcó expresamente, jamás inferir obligación de la categoría solemnidad. Mantener confirmación de traslados por separado. Revisar avisos la víspera para que no cambien la identidad de hoy.
5. Para la Iglesia latina, explicar en detalle los cánones 1246–1253. Distinguir viernes de penitencia y la excepción de solemnidad, Miércoles de Ceniza y Viernes Santo, ayuno y abstinencia, edades y determinación de la conferencia. No prescribir a una persona concreta ni recopilar su edad o salud. En caso de duda orientar al párroco. No marcar como falta un aviso ignorado.

**Aceptación** · Tabla única con fecha, reglas, contexto de avisos y salida de cada superficie. Cubrir cambio de año, 29-II, medianoche en primer plano y tras dormir, dos husos, regreso de Ajustes, domingo con solemnidad, viernes con solemnidad, viernes de Cuaresma, Ceniza, Viernes Santo y precepto no configurado. Si en el motor se observa otra cosa, documentar y resolver en C01 antes de duplicar reglas. Extender `ClockWidgetObservancesTest`, `NoticeSelectorTest`, `NoticeSchedulingTest`, `CalendarSelectionSafetyTest` y `HomePrayerScheduleTest` por separado.

## C04

**Responsable de QA litúrgica · P1 · independiente de la interfaz.**

- Convertir la muestra de [evidencia](evidencia.md) en casos locales pequeños con fuente y expectativa editorial. Identificar la fecha efectiva de los decretos. Repetir al cambiar el importador y antes del siguiente año litúrgico.
- Si se automatiza el contraste, crear una herramienta **solo de desarrollo**, de ejecución manual, con año civil explícito. Usar LitCal general sin parámetro nacional ni diocesano. Cotejar año civil, opciones de traslado, IDs mapeados y rangos normalizados. Separar vigilias, opcionales y celebraciones trasladadas. Agrupar por fecha sin descartar alternativas.
- Entregar tabla de discrepancias con fechas, claves de ambos sistemas, criterio, autoridad y decisión humana. Distinguir fallo de consulta, diferencia de configuración, falta de correspondencia y defecto real. Una respuesta HTTP 200 no garantiza contenido correcto. No copiar nombres, lecturas ni imágenes de la API.
- **Cierre** · Las pruebas ordinarias y el funcionamiento del teléfono pasan en modo avión. Una respuesta 503, JSON truncado, versión desconocida o año litúrgico incorrecto deja el contraste como «sin verificar». Cero permisos, peticiones extra o dependencias nuevas en el APK. El informe debe detectar específicamente la discrepancia de María Magdalena si sigue presente.
