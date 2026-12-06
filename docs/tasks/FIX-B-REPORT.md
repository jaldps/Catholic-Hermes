# FIX-2 — Chaty: correcciones de contenido de la Parte B

## Revisión 1 · remates (ext/fix-b2, base 48515453)

- Hallazgo 12: retirada la mención de san Genaro en los tres idiomas; `miracles` queda nulo, sin afirmaciones de milagros no comprobados. Sede y país corregidos a Brujas, Bélgica, según el [sitio de la basílica](https://www.holyblood.com/homepage-of-the-basilica-of-the-holy-blood) y [Visit Bruges](https://press.visitbruges.be/en/experiencing-bruges/storylines/religious-heritage/basilica-of-the-holy-blood). No se afirma autenticidad de la reliquia.
- Hallazgo 13: no se toca la nomenclatura CEC/CIC, reservada a Codex.
- Hallazgo 14: la sede se denomina Iglesia del Gesù (Santísimo Nombre de Jesús, Roma), no basílica. Verificada en el [sitio oficial](https://www.chiesadelgesu.org/contatti/) y [Turismo Roma](https://www.turismoroma.it/it/luoghi/chiesa-del-ges%C3%B9).
- JSON analizado con PowerShell: 18 entradas; solo se modifican las dos fichas señaladas, conservando IDs. Sin suite ni teléfono. Fuentes añadidas a las fichas.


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
- README regla 11 prohíbe `testDebugUnitTest` en este momento; no se ejecutó suite ni tests unitarios. Se inició `gradlew.bat --offline --no-daemon --max-workers=2 --no-configuration-cache :app:compileDebugKotlin` con Android SDK local; llegó a `:app:compileDebugKotlin`, resultado final aún no confirmado al preparar este avance. Resultado final de la compilación dirigida del bloque 1: BUILD SUCCESSFUL (5m 4s; 8 tareas, 2 ejecutadas, 5 de caché, 1 actualizada). Avisos de API obsoleta preexistentes.
- Fuentes contrastadas con páginas oficiales; las URL están aquí, no en campos sources que el validador exige sin URL. Dos colaboradores revisaron/draftaron en solo lectura; integración y cambios hechos por Chaty. No se valida UI ni se accede a teléfono.

## Bloque 2 — correcciones de contenido

| Hallazgo | Cambio y fuente |
|---|---|
| B-CON02/03 | FAQ: contrición perfecta e imperfecta, propósito firme de confesión cuanto antes y excepción estricta para comulgar. [CEC 1452–1453, 1457](https://www.vatican.va/archive/catechism_sp/p2s2c2a4_sp.html); [c. 916](https://www.vatican.va/archive/cod-iuris-canonici/esp/documents/cic_libro4_cann912-923_sp.html). |
| B-CON05/06/07 | Examen infantil: intención libre, asistencia posible, obediencia justa y segura, revelación de abuso a adulto de confianza. Confesión anual de graves y comunión pascual diferenciadas; ayuno/abstinencia según obligación, edad y salud. Confidencias legítimas, no ocultación de abusos; se conserva el sigilo sacramental absoluto en la FAQ. CEC 1735, 2181–2183, 2217, 2042, 2491; cc. 920, 989, 1252. |
| B-CON08/10 | Erratas PT y persona gramatical, instrucciones brasileñas en pasos y FAQ modificadas, coherencia del tratamiento divino en traducción existente de Señor mío Jesucristo (guía de la Arquidiócesis de Monterrey); traducción ES de invocación de Baltimore alineada con el original EN, sin introducir un acto nuevo. [Baltimore Catechism No. 1, An Act of Contrition](https://www.gutenberg.org/cache/epub/14551/pg14551.html). |
| B-CON11/12/13 | Soltería: libertad y responsabilidades reales; consagración: compromisos de la vocación efectiva, no presuponer instituto ni virginidad. Dos duplicados de preguntas del matrimonio sustituidos por deberes familiares y examen de envidia. CEC 1735, 2201–2231, 2534–2540; cc. 573, 603–604. |
| B-ORD05–07 | Prefectos: [Praedicate Evangelium](https://www.vatican.va/content/francesco/es/apost_constitutions/documents/20220319-costituzione-ap-praedicate-evangelium.html), II.5, arts. 13–14, 17, 31 §3; Secretaría de Estado arts. 29 §2, 34 §2, 44–52; camarlengo arts. 235–237 y Universi Dominici Gregis nn. 1–2, 17. Competencias y límites distinguidos. |
| B-ORD11–14,16 | Vicario judicial: excepción c. 1420 §1; abad: cc. 613, 615, 617–620; superior general: cc. 622–625, 627, 629; decano: cc. 350 §4, 352, 355 §1 y [motu proprio 21-XII-2019](https://www.vatican.va/content/francesco/en/motu_proprio/documents/papa-francesco-motu-proprio-20191221_decano-collegio-cardinalizio.html) y [rescripto 26-VI-2018](https://press.vatican.va/content/salastampa/en/bollettino/pubblico/2018/06/26/180626c.html); ordinariato militar: [Spirituali militum curae I–II, IV](https://www.vatican.va/content/john-paul-ii/es/apost_constitutions/documents/hf_jp-ii_apc_19860421_spirituali-militum-curae.html). |
| B-ORD18–21 | Administración apostólica estable frente al mandato temporal (cc. 368, 371 §2, 381 §2); coadjutor y sucesión legítima, posesión/consultores (cc. 403–410); canciller y remoción (c. 485); PT-BR de títulos y descripciones. |
| Opus Dei / O.Carm. | Conservado kind=prelature e ID opus-dei; fundación 1928 frente a erección como prelatura en 1982, cooperación de los laicos (Ut sit, 28-XI-1982; motu proprio 8-VIII-2023). Abreviatura O.Carm., ID carmelitas-oc intacto. |
| B-ORD22 | Diez aprobaciones antes vacías, documentadas abajo mediante fuentes institucionales (no todos los decretos originales cotejados); 66 permanecen vacías. |
| B-SAN02/03 | Bakhita: 1882 y traslado posterior, bautismo y demás sacramentos de iniciación en 1890, Schio. [Spe salvi 3](https://www.vatican.va/content/benedict-xvi/en/encyclicals/documents/hf_ben-xvi_enc_20071130_spe-salvi.html), [biografía de la canonización](https://www.vatican.va/news_services/liturgy/saints/ns_lit_doc_20001001_giuseppina-bakhita_en.html). Pedro Damián: [audiencia 9-IX-2009](https://www.vatican.va/content/benedict-xvi/en/audiences/2009/documents/hf_ben-xvi_aud_20090909.html), no febrero de 2011. |
| B-SAN04 | Beda: 735 ya era correcto. La [versión italiana](https://www.vatican.va/content/benedict-xvi/it/audiences/2009/documents/hf_ben-xvi_aud_20090218.html) y [portuguesa](https://www.vatican.va/content/benedict-xvi/pt/audiences/2009/documents/hf_ben-xvi_aud_20090218.html) de la audiencia dan 735, frente al 737 de la [inglesa](https://www.vatican.va/content/benedict-xvi/en/audiences/2009/documents/hf_ben-xvi_aud_20090218.html). [English Heritage, Jarrow](https://www.english-heritage.org.uk/visit/places/st-pauls-monastery-jarrow/history/) confirma 735. Se precisa la referencia sin alterar biografía. |
| B-Q01 | Q24: conocimiento humano y divino de Cristo, unión de la naturaleza humana con la persona del Verbo y misión de revelar; [CEC 472–474](https://www.vatican.va/archive/catechism_sp/p122a3p1_sp.html), Hch 1,7. |
| B-Q02 | Q70: indulgencia como remisión de pena temporal, condiciones, reparación del daño; CEC 1459, 1471–1479; [Indulgentiarum doctrina, normas 1 y 7](https://www.vatican.va/content/paul-vi/en/apost_constitutions/documents/hf_p-vi_apc_01011967_indulgentiarum-doctrina.html), Enchiridion 1999, n. 20 §1. |
| B-Q03 | Q15 y ampliación: distinción entre investigación científica y juicio doctrinal de [Humani generis 36–37](https://www.vatican.va/content/pius-xii/en/encyclicals/documents/hf_p-xii_enc_12081950_humani-generis.html); CEC 366, 390, 404. |
| B-Q04/05 | Q20 referencia redundante, Q76 concordancia en ampliación; Q13, 24, 87 y 101 redacción idiomática, distinción oración aprendida/espontánea sin superioridad automática; CEC 66–67, 94, 2700–2704. |
| B-Q06 | Q83: doble efecto (objeto lícito, fin bueno, efecto no elegido como fin ni medio, proporcionalidad); CEC 1750–1756, 2271. Conserva atención médica urgente. |
| B-Q07 | Q76: separación por peligro, protección inmediata, vínculo válido y supuestos canónicos, cc. 1085, 1141–1150, 1153–1154; CEC 1629, 1649, 2383. |
| B-Q08 | Q59: admisión ordinaria de católicos bautizados, preparación, conciencia de pecado grave, excepción, ayuno y comunión de otros cristianos según condiciones; cc. 844 §§1,3–4, 912–916, 919. |
| B-VID02/03/04/08 | Guías: gula no equiparada con trastorno alimentario/impulso; libertad y responsabilidad, atención profesional, opción de penitencia no alimentaria; presencia real bajo especies de pan y vino; ansiedad patrimonial no es pecado en sí; cita mixta de Benito convertida en paráfrasis marcada. CEC 1376, 1735, 1767, 1809, 2288–2290; [OMS, trastornos mentales](https://www.who.int/news-room/fact-sheets/detail/mental-disorders); [Regla de san Benito 48,1](https://archive.osb.org/rb/text/rbemjo3.html). |
| B-PLAN01 | Descripción ES/EN/PT acorde al contenido real. Los 365 días y sus lecturas no cambian. |

### B-ORD22: aprobaciones documentadas

- Mínimos: Sixto IV 17-V-1474, regla aprobada por Alejandro VI ([Vatican News, Francisco de Paula](https://www.vaticannews.va/en/saints/04/02/st---francis-of-paola---hermit--founder-of-the-order-of-minims.html)).
- Premonstratenses: Honorio II, 1126 ([Francisco, carta al abad general, 6-VI-2021](https://www.vatican.va/content/francesco/es/letters/2021/documents/papa-francesco_20210606_lettera-abate-premostratensi.html)).
- Carmelitas descalzos: Gregorio XIII, Pia consideratione, 22-VI-1580, provincia propia ([historia institucional](https://www.carmelholylanddco.org/who-we-are/the-history-of-the-carmelites/)); no se confunde con erección independiente posterior.
- Agustinos recoletos: Pío X, Religiosas familias, 16-IX-1912 ([Orden](https://recoletos.org/constitucion-de-la-orden-de-agustinos-recoletos/)).
- Escolapios: 1617 y 1621 ([Escuelas Pías](https://scolopi.org/somos/)).
- Somascos: Pío V, 6-XII-1568 ([Somascan Fathers](https://somascans.org/history/)).
- Hospitalarios: Sixto V, Etsi pro debito, 1-X-1586 ([Orden Hospitalaria](https://www.ohsjd.org/Common/Pagina.asp?ID=15856)).
- Oratorianos: Gregorio XIII, Copiosus in misericordia, 1575 ([Juan Pablo II, 5-X-2000](https://www.vatican.va/content/john-paul-ii/es/speeches/2000/oct-dec/documents/hf_jp-ii_spe_20001005_san-filippo-neri.html)).
- Marianistas: aprobación de constituciones en 1891 ([NACMS](https://www.nacms.org/node/918)).
- Sacramentinos: Pío IX, 8-V-1863 ([cronología institucional](https://www.ssscongregatio.org/es/quienes-somos/il-fundador/historia-de-vida.html)).

### Remisión a Codex (FIX-1) — no se modifica interfaz

La exclusión expresa de código de interfaz en FIX-2 prevalece: se entregan estos cinco puntos para coordinación, no se declaran corregidos en esta rama.
- B-VID05: MainApp.kt, acciones exploring_our_father y returning_our_father: abrir our_father directamente, no catálogo PRAYERS.
- B-VID06: HabitsAndVirtuesScreen.kt, daily_angelus: subtítulo según tiempo litúrgico (Regina Caeli en Pascua).
- B-VID07: mismo archivo, daily_jaculatorias.titleEn: Short prayers, en vez de Ejaculations.
- B-PLAN02: ReadingPlansCatalog.kt, ScriptureReference.kt y ReadingPlansScreen.kt; días 233/296 (Sal 116/147), representar ambos capítulos en numeración Vulgata, no descartar endChapter. También días 238/240, Sal 119 dividido; respetar rango de versículos.
- B-PLAN03: días 17,19,229,230: salmos hebreos 9/10 y 114/115 confluyen en capítulos Vulgata 9 y 113; abrir porción correcta sin eliminar días.

B-CAT01, contenido nuevo, B-ORD15 (no incluido en FIX-2), UI, imágenes y recursos de oraciones, novenas y coronillas no modificados. No se afirma cierre de toda la auditoría ni autorización de publicación general.

### Validación del bloque 2

- Colaboradores integraron cambios exclusivamente en archivos disjuntos de cargos/órdenes y preguntas; revisión, validación conjunta y entrega por Chaty.
- 101 preguntas base: IDs y orden intactos, 505 campos estructurales; 53 valores localizados modificados según revisión del colaborador. Ampliaciones: 51 + 50 registros, 9 valores modificados.
- Examen de conciencia: cinco perfiles, 60 secciones y 244 preguntas, sin cambios de IDs ni tamaños. Guía de confesión: fórmulas existentes, solo correcciones de traducción/persona gramatical en las indicadas.
- Días del plan bíblico idénticos (365). No se tocaron las lecturas.
- Validación alternativa PowerShell del bloque 2 contra f9f93b1c: 9/9 JSON parseados, 8.091 campos escalares inspeccionados; tipos, claves, tamaños (salvo ampliación intencional de fuentes), IDs, fechas, tipos de institución, bases y lecturas intactos; ninguna cadena anteriormente no vacía quedó vacía. En los catálogos, 34 cargos y 97 instituciones, 31 aprobaciones trilingües completas, 66 vacías, 0 parciales; las fuentes son listas de 2–5 referencias no vacías sin URL. git diff --check sin errores.
- Compilación dirigida del bloque 2 iniciada con el mismo comando del bloque 1, sin resultado final todavía.
- Scripts Python originales no ejecutados (intérprete no disponible); no tests por regla 11 del README de tareas. Sin teléfono ni instalación.
