# FIX-2 — Chaty: correcciones de contenido de la Parte B

Base: `08736a60` (`origin/CatholicGPT`, Catholic1 2.5.22). Entrega: `ext/fix-b-content` al fork de Jose. Encargo `FIX-2-CHATY.md`. No se modifica el Catecismo íntegro (decisión del dueño), no se añade contenido nuevo y no se toca interfaz, novenas, catálogo de oraciones, coronillas, widgets, teléfono ni configuración de firma.

## Bloque 1 — bloqueantes

Redacción propia ES/EN/PT. Se conservan identificadores, grupos, referencias bíblicas y contratos JSON. No se introducen citas textuales ni oraciones nuevas.

| Hallazgo | Archivo / clave | Corrección y fuente |
|---|---|---|
| B-CON01 | confession/guide.json · faq.forgotten | Olvido involuntario en confesión válida, obligación de acusar el grave recordado, invalidez por ocultación deliberada de un grave; no absolución parcial. [CEC 1456](https://www.vatican.va/archive/catechism_sp/p2s2c2a4_sp.html), [cc. 987–989](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro4_cann987-991_sp.html). |
| B-CON04 | confession/examen.json · children/church/3 | Sustituida pregunta sobre ayuno y abstinencia por oración, caridad y penitencia adecuada a edad. [cc. 1249–1253](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro4_cann1249-1253_sp.html), especialmente c. 1252. |
| B-ORD01 | orders/offices-new.json · office_obispo_auxiliar | Distingue auxiliar ordinario, auxiliar con facultades especiales y ausencia de sucesión. [cc. 403–411](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro2_cann403-411_sp.html). |
| B-ORD02 | office_vicario_episcopal | Ámbito de potestad y mandato determinado cuando no es auxiliar. [cc. 476–481](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro2_cann475-481_sp.html). |
| B-ORD03 | office_prelado_personal | Moderador dotado de facultades de ordinario, asimilación a asociaciones públicas clericales de derecho pontificio, estatutos, incardinación y cooperación de laicos respetando c. 107. [Motu proprio 8-VIII-2023, arts. 1–3 (original italiano)](https://www.vatican.va/content/francesco/it/motu_proprio/documents/20230808-motu-proprio-prelature-personali.html). |
| B-ORD04 | office_viuda_consagrada | Distingue consagración de viudas/viudos reconocida por Juan Pablo II de régimen del orden de las vírgenes; no inventa un rito universal. [Vita consecrata 7](https://www.vatican.va/content/john-paul-ii/en/apost_exhortations/documents/hf_jp-ii_exh_25031996_vita-consecrata.html), c. 604. |
| B-ORD08 | office_delegado_apostolico | Misión estable eclesial sin acreditación diplomática inherente, distinta de delegado/observador internacional. [cc. 362–364](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro2_cann362-367_sp.html). |
| B-ORD09 | office_capellan | Condiciones de remisión de censuras: lugares, latae sententiae no reservadas ni declaradas, sin perjuicio de c. 976. [cc. 564–569](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro2_cann564-572_sp.html). |
| B-ORD10 | office_ministro_extraordinario_comunion | Limita designación a distribución de comunión, necesidad real y no delegación; distingue ministros ordinarios. [cc. 900, 910](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro4_cann900-911_sp.html), c. 230 §3; [Redemptionis Sacramentum 154–160](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20040423_redemptionis-sacramentum_en.html). |
| B-ORD17 | office_diacono_permanente | Asiste en Misa, proclama Evangelio y distribuye comunión; no consagra, preside ni concelebra el sacrificio. cc. 236, 288, 1031 §§2–3, [900 §1, 907, 910 §1](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro4_cann900-911_sp.html). |
| B-SAN01 | saints/saints-q1.json · basil_the_great_and_gregory_nazianzen_bishops | Basilio murió en 379; Gregorio presidió parte del concilio de 381. [Benedicto XVI, 4-VII-2007](https://www.vatican.va/content/benedict-xvi/en/audiences/2007/documents/hf_ben-xvi_aud_20070704.html), [8-VIII-2007](https://www.vatican.va/content/benedict-xvi/en/audiences/2007/documents/hf_ben-xvi_aud_20070808.html). |
| B-DEV01 | devotions/christ-new.json · preciosa_sangre | Fiesta histórica retirada del calendario general, subsiste en particulares; adoración y letanía propias, misa votiva según normas. PT título y concordancia corregidos. [Directorio sobre piedad popular y liturgia 175–179](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20020513_vers-direttorio_en.html). |
| B-DEV02 | mismo archivo · santisimo_nombre_de_jesus | Memoria facultativa el 3 de enero; historia, reconocimiento, fecha y práctica coherentes. [USCCB calendario 2026](https://www.usccb.org/resources/2026cal.pdf), p. 14 impresa (PDF p. 16, inspeccionada visualmente). |
| B-VID01 | DoctrineAndSpiritualData.kt · capitalSinsVsVirtues LUST.sinMeaning | Deseo/disfrute desordenado no restringido a fuera del matrimonio; fines unitivo/procreador. [CEC 2351](https://www.vatican.va/archive/catechism_sp/p3s2c2a6_sp.html). |
| B-C01 / B-C02 | courses/track_psalms_prayer.json · psalms_3_lament | Respuesta ES completa, objetivos, resumen, título y lectio precisan que Jesús pronuncia el inicio de Sal 22 (21), no se afirma que el relato documente recitación íntegra. Mc 15,34; CEC 603. |

### Validación del bloque 1

- PowerShell de solo lectura: comparación recursiva de seis JSON contra `08736a60`: 2.910 campos escalares, tipos, orden de claves y tamaños de arrays (excepto listas de fuentes, comprobadas 2–5 entradas no vacías sin URL), IDs, fechas, grupos, enlaces after, números de lección y referencias bíblicas intactos. Ningún texto antes no vacío quedó vacío. 6/6 JSON parseados; sin errores. Primer control detectó cambio intencional en longitud de sources del cargo viuda consagrada; se ajustó el control a contrato real de fuentes 2–5, no se ignoraron otros cambios.
- `git diff --check`: sin errores.
- No hay Python funcional en Windows (alias Microsoft Store; tampoco WSL instalado), por lo que no se ejecutaron los scripts Python originales. El control alternativo no equivale a esos validadores.
- README regla 11 prohíbe `testDebugUnitTest` en este momento; no se ejecutó suite ni tests unitarios. Se inició `gradlew.bat --offline --no-daemon --max-workers=2 --no-configuration-cache :app:compileDebugKotlin` con Android SDK local; llegó a `:app:compileDebugKotlin`, resultado final aún no confirmado al preparar este avance. No se declara compilación exitosa hasta obtener su salida final.
- Fuentes contrastadas con páginas oficiales; las URL están aquí, no en campos sources que el validador exige sin URL. Dos colaboradores revisaron/draftaron en solo lectura; integración y cambios hechos por Chaty. No se valida UI ni se accede a teléfono.

## Bloque 2 — pendiente

Se entregará en segundo avance. B-PLAN02/03 y las partes de B-VID05/06 que requieran código de UI se remitirán a Codex según exclusión de interfaz. No se implementan nuevas fichas ni se toma decisión de derechos del Catecismo.
