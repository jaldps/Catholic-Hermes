# 4 · Profundizar con fuentes y ediciones identificables

[Reparto](README.md) · [Protocolo de fuentes](05-verificacion.md) · [Autoridades consultadas](evidencia.md)

## F01

**Responsable documental · P0 · adelantar en la primera tanda.**

[El texto visible de Santuarios](../../../app/src/main/java/com/example/ui/screens/PilgrimageAndHabitsScreen.kt) anuncia «la indulgencia plenaria que ofrecen» y usa `Icons.Outlined.Verified`. [Los datos de las cinco fichas](../../../app/src/main/java/com/example/data/repository/PilgrimageAndHabitsData.kt) aplican el mismo `indulgenceGuidance`, que reconoce que la ficha no documenta ninguna concesión concreta. [La revisión anterior](../../quality/M1-LITURGY-FIXES.md) corrigió la advertencia. Queda alinear la promesa visual con ella.

1. Corregir introducción, etiqueta, icono y semántica en ES/EN/PT. Ejemplo editorial «Historia y orientación para tu peregrinación» y «Sobre las indulgencias». Mantener el contenido explicativo y su prudencia. No afirmar que un santuario carezca de concesiones por faltar documentación en la app.
2. Revisar `rome_vatican`, `holy_sepulchre`, `fatima_sanctuary`, `lourdes_sanctuary` y `santiago_compostela`. Dejar una fila por lugar con fuente, vigencia, alcance y decisión. Mantener la introducción general si no se acredita una concesión. No convertir un decreto jubilar temporal en permanente.
3. Remitir, si hay acceso estable, a la [pregunta 70 de Profundizar](../../../app/src/main/java/com/example/data/repository/CatholicQuestionsData.kt) y al Catecismo 1471–1479. Separar condiciones generales de la obra prescrita. Para cualquier concesión concreta exigir cuarta edición del Enchiridion o decreto de la Penitenciaría Apostólica, número o pasaje verificable, destinatarios y ámbito. No inventar números, fechas o itinerarios.
4. Ningún distintivo automático de concesión ni registro de «indulgencia obtenida». Ninguna incorporación de fechas locales a la agenda.

**Cierre** · Prueba de catálogo y de las etiquetas accesibles para las cinco fichas en tres idiomas. Verificar que al leer solo título, icono y resumen tampoco se entiende una garantía. Entregar la corrección acotada antes de que C03 edite la misma pantalla.

## F02

**Responsables de Estudio · P1 · cuatro entregas pequeñas.**

El repositorio [concatena](../../../app/src/main/java/com/example/data/repository/CatholicDataRepository.kt) un curso inicial de 5 lecciones, [tres series anteriores](../../../app/src/main/java/com/example/data/repository/ScriptureStudyData.kt) con 15 y [cuatro cursos JSON](../../../app/src/main/assets/courses) con 20. El problema es de calidad desigual. En la primera lección de Bautismo, `biblicalReference` dice «Juan 3, 1-8 y Mateo 28, 19-20» en cualquier idioma. [ScriptureStudyScreen.kt](../../../app/src/main/java/com/example/ui/screens/ScriptureStudyScreen.kt) usa esa cadena en la lista y como alternativa en detalle. El botón que abre el pasaje depende de `scriptureReferences`. El recorrido de estudio ya dispone de fuentes, repaso y pasos de lectio.

| Subentrega | Alcance exacto | Riesgo a cubrir |
|---|---|---|
| F02a · Infraestructura | Lista y detalle en los 8 itinerarios. Un formateador localizado con `studyScriptureLabel`, resolución por edición e idioma y prueba parametrizada de las 40 lecciones. | No cambiar el orden heredado, los ID, el curso activo, notas, progreso ni la numeración de salmos. No resolver textos completos para dibujar la lista. |
| F02b · Sacramentos | 6 lecciones `sac_1_baptism` … `sac_6_vocation`. Verificar el tratamiento de Matrimonio y Orden en la última, sin presentar seis como número de sacramentos. | Preservar ambos pasajes cuando los haya y verificar lo que afirma cada fuente magisterial. |
| F02c · Parábolas | 6 lecciones `par_1_sower` … `par_6_pharisee_tax_collector`. | En Mt 13,24–30.36–43 conservar los dos fragmentos, no introducir versículos intermedios. Distinguir contenido del texto, interpretación y aplicación. |
| F02d · Enseñanza apostólica | 3 lecciones `apo_1_justification`, `apo_2_charity`, `apo_3_spiritual_armor`. | Mantener separados los pasajes de Rom 5 y 8. Revisar justificación, gracia y caridad contra el texto y la enseñanza citados. |

**Una lección terminada** debe cumplir lo siguiente.

- Tener referencias estructuradas que abren los pasajes exactos y retornan a la lección, con el nombre de libro adecuado a cada idioma. Usar las ediciones ya autorizadas y el mecanismo actual. Comparar el texto anterior con el pasaje completo y documentar fragmentos, omisiones y procedencia. No reemplazar silenciosamente una cita auténtica por una paráfrasis.
- Dar al principiante una explicación breve y, al ampliar, contexto, significado y fundamento comprobable con documento y apartado. Verificar la atribución al autor, rango de números del Catecismo y si la cita realmente trata esa afirmación. Evitar comentarios anónimos presentados como magisterio. No crear oraciones.
- Separar contemplación de acción. Hoy, cuando falta `actionStep`, la pantalla reutiliza `contemplatioStep` como acción y aporta silencio genérico. Revisar la intención original de cada fragmento. Incluir preguntas de repaso con respuesta fundamentada, sin convertirlas en requisito para marcar la lección.
- Una primera lección completa y revisada de cada serie sirve de referencia antes de repetir el formato. Para evitar conflictos, si se reparte la investigación, un editor integra en `ScriptureStudyData.kt`. Mantener las respuestas, notas y progreso fuera de registros de diagnóstico.

**Cierre** · [StudyCourseIntegrityTest](../../../app/src/test/java/com/example/StudyCourseIntegrityTest.kt) recorre todas las claves, pero su verificación profunda de textos y fuentes recorre `CatholicBibleCourseData.track.lessons`. Ampliarla progresivamente al conjunto, incluyendo fuentes que no sean el Catecismo. Usar `StudyCoursesCatalogTest`, `StudyCourseCatalogUiTest`, `StudyJourneyTest` y `LearningProgressReliabilityTest`. Entregar matriz de las 15 lecciones, idiomas, referencias resueltas, fuente y revisión humana. Cero etiquetas en castellano heredadas por EN/PT y ningún enlace a una cita distinta. No exigir un mínimo arbitrario de palabras como prueba de calidad.

## F03

**Responsable de Santos · P1 · después de C02.**

[Los archivos trimestrales](../../../app/src/main/assets/saints) tienen 215 fichas. En 57 de ellas `patronages.es` tiene algún valor. En las 56 fichas del mundo el recuento correspondiente es cero. El dato vacío puede ser la respuesta honesta. [SaintsScreen.worldMatches](../../../app/src/main/java/com/example/ui/screens/SaintsScreen.kt) busca nombre, país y biografía. Comprobar paridad con la búsqueda global, que ya trata campos de patronazgo.

1. Corregir primero la búsqueda dentro de Santos y la global para que una expresión ya documentada encuentre la misma persona en ambas. Verificar acentos, formas de nombre y lenguaje local. Probar un patronazgo real ya presente y una consulta sin resultados. Mantener búsqueda por nombre incluso si faltan campos opcionales.
2. Seleccionar un pequeño lote de fichas que pueda ayudar con necesidades existentes de A03. Establecer por cada dato si existe proclamación formal, invocación tradicional documentada o una mera asociación biográfica. Solo el primer caso se presenta como declaración oficial. Si el modelo no permite el matiz, usar nota documental o dejar el campo vacío.
3. Verificar cada biografía contra sus fuentes, omitir citas sin obra y localizador, registrar edición y derechos de traducción. Una oración existente vinculada al santo resulta más útil que una frase dudosa. No rellenar vacíos inventando patronazgos o imágenes. No crear nuevas fechas en el calendario.
4. Mostrar al usuario una fuente legible y una acción pertinente si ya hay destino válido. Preservar claves, favoritos y atribuciones. Si no hay retrato autorizado, usar el tratamiento tipográfico existente.

**Cierre** · `SaintsCatalogTest`, `SaintsWorldCatalogTest`, `SaintsScreenTest`, `GlobalSearchIndexTest` y contrapueba de C02. Sin cuotas de citas o santos. Cada afirmación nueva debe tener respaldo recuperable.

## F04

**Responsable de ediciones y enlaces · P2 · solo con base documental.**

- **Horas.** [PrayerGuides.kt](../../../app/src/main/java/com/example/ui/screens/PrayerGuides.kt) ofrece Laudes, Vísperas y Completas mediante enlaces externos. Probar los tres idiomas, la fecha enviada, la hora abierta, redirecciones, acceso sin navegador y modo avión. Si el destino no respeta la hora o el idioma, identificarlo antes de salir. No incrustar un propio particular ni espejar textos sin licencia. Una oración devocional de la mañana no equivale al Oficio.
- **Planes y lectura espiritual.** Los [dos planes anuales](../../../app/src/main/assets/plans) y [CatechismSourceCatalog](../../../app/src/main/java/com/example/data/repository/CatechismSourceCatalog.kt) ya organizan recorridos. Distinguir claramente lo que abre offline de lo que requiere conexión. Probar una lectura pendiente, una ya completada, un enlace a párrafo, volver al mismo punto y recuperar red sin perder progreso. No marcar un enlace abierto como leído.
- **Piloto editorial condicionado.** Antes de encargar una biblioteca, probar una lectura breve vinculada a una lección existente. Reutilizar una obra disponible en la app si su edición lo permite. Para una nueva, verificar autor, obra, edición concreta, traductor, localizador y derecho de distribución en cada idioma. Conservar solo referencia y enlace autorizado si la traducción no está libre. Si no aporta algo distinto de Estudio, Profundizar o Historia, cerrar con la evidencia y no añadir otra sección.

**Cierre** · `CompactPrayerGuidesTest`, `CatechismReaderLogicTest`, `CatechismInteractionTest` y `LearningProgressReliabilityTest`. Matriz real de destinos y estado de red. Ninguna dependencia de un proveedor para abrir una oración ya almacenada.
