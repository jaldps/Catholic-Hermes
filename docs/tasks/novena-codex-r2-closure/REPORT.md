# Consolidación funcional R2 de las novenas

**Codex · 12 de diciembre de 2026 · Entrega para Chaty**

## RESULT

Revisé el alcance de los 157 pares del seguimiento residual del lote 71. Apliqué las reglas de producción del lector a los cuerpos completos de sus 2.285 jornadas por idioma y contrasté los pasajes señalados con el contexto de la oración y, cuando era distinta, la meditación. Retomé las decisiones específicas acreditadas. La [disposición por par](disposiciones.csv) marca los 82 casos del subgrupo lexical sin intervención posterior, conserva la decisión previa en su propia columna y registra la conclusión funcional. El examen contextual se centra en los indicios y los casos materiales, con el alcance documental y editorial reservado al encargo correspondiente.

Entrego un candidato de audio para 238 ES y dejo documentados los requisitos pendientes de los casos donde la edición no permite decidir cómo automatizar la recitación. El candidato aporta una opción en 275 jornadas y acredita **cero rituales nuevos**. Se mantienen 591/591 pares rituales ordinarios (5.319 jornadas) y 18/20 especiales (1.302 acreditadas y 550 reservadas de 238 EN/PT), para un total de 609/611 y 6.621 jornadas acreditadas. Los 51 seguimientos específicos comunicados por Chaty y los 82 casos lexicales designan alcances del expediente y no constituyen una partición de los 157.

| Referencia | SHA |
| --- | --- |
| Base acreditada del lote 71 | `5eae56ef4961b83884107887fba56885b4c0e5a8` |
| R2 con el encargo y padre del candidato | `376a53c8479bf85f1172293a3a60d498f6bdd520` |
| Candidato que Chaty puede aplicar | `ddc700aedbb6b030c0f9cd06de5f9eb45359a382` |

La rama de entrega es `ext/novena-codex-r2-closure`. Chaty puede aplicar el candidato por SHA con `git cherry-pick ddc700aedbb6b030c0f9cd06de5f9eb45359a382` después de revisarlo. También se adjunta el [parche aplicable](238-es-optional-audio.patch). El árbol de entrega está fuera de R2. Se preservan los activos, la matriz, los frentes editoriales y las ramas oficiales.

## CHANGES

- **238 ES · audio de la novena del cardenal Burke a Nuestra Señora de Guadalupe.** La única acción existente enviaba toda la oración al narrador, incluidas las fórmulas que la propia edición local declara opcionales. Ahora «Escuchar» ofrece texto completo o audio sin las fórmulas opcionales. La versión abreviada conserva P1–6 y P29–32, incluyendo atribución, petición personal, invocación y despedida. Excluye la nota P7 y el bloque optativo P8–28. El lector conserva el cuerpo completo. La acción sigue siendo explícita y conserva el aviso contextual previo cuando corresponde. Guarda por ID, idioma y huella del cuerpo acreditado, con la ruta literal como alternativa si la guarda falla. SHA-256 normalizado de las 275 jornadas: `75d29959e5c7ca91bf5f869afa11fbeef0ee42d12d8507a1c812cf326e023ce7`.
- **010 ES · requisito pendiente.** P10 de D1–9 indica cuatro Ave Marías en recuerdo de las apariciones y después la oración diaria. La petición propia figura en P8, antes de la rúbrica. Conviene identificar en el mismo testimonio cuál es exactamente la oración diaria y dónde colocarla. Agregar un contador aislado después de P10 atribuiría al lector un orden que el cuerpo actual no permite resolver.
- **237 ES/EN/PT · correcto tal cual.** En D10, P3 introduce el Acordaos, Memorare o Lembrai-vos y P4 ya lo contiene íntegro. El lector lo narra una vez. La coincidencia surge del cotejo contextual incluso cuando el cribado previo dejó la entrada genérica.
- **024 ES/EN/PT y 016 EN/PT · controles.** Las 27 jornadas de 024 mantienen dos bloques de tres y dos decenas separados por la oración propia. El progreso restaurable se separa por identidad de jornada. Las 18 jornadas de 016 mantienen un solo anclaje de enlace, con el párrafo íntegro en la narración. La inspección del destino confirma que enlazar y avanzar una sesión son acciones distintas.
- **Cambio de idioma · comportamiento existente.** El flujo de idioma en `MainApp.kt` llama a `LiturgicalTtsManager.setLanguage`, que detiene la reproducción activa o interrumpida al cambiar de idioma. La sospecha inicial de que faltaba esa detención quedó descartada al seguir el flujo completo.

Las referencias P del informe se cuentan desde 1 y se refieren al campo `prayer`. En el CSV, `p:D.P` y `m:D.P` señalan indicios en la oración y la meditación. Las rutas de código y pruebas son `app/src/main/java/com/example/ui/screens/{NovenaOptionalPrayer,PrayersAndNovenasScreen}.kt` y `app/src/test/java/com/example/{NovenaOptionalPrayerTest,NovenaOptionalPrayerUiTest}.kt`.

## VALIDATION

**Ejecutado.** Compilación directa con el compilador Kotlin 2.2.21 de las funciones puras del lector y el control [Review.kt](Review.kt). Verifiqué 2.312 filas, incluidas las 27 jornadas externas de 024. En los residuales hubo 1.853 cuerpos con texto y 432 jornadas históricas vacías de la suspensión de 232 (144 por idioma). El motor de narración devolvió texto literal en las 2.312 filas. Solo las 27 de 024 activaron contadores. Las 18 de 016 generaron el anclaje esperado. Se verificaron casos positivos de 238 ES para los 275 cuerpos y negativos con ID, idioma o cuerpo alterado. También se verificaron la identidad y restauración de 024 y el fallo cerrado al alterar su oración intermedia o el anclaje de 016.

[Reproducción](replay.sh) desde la raíz del repo con `bash docs/tasks/novena-codex-r2-closure/replay.sh` y las variables descritas en el encabezado. La extracción usa [replay.py](replay.py) y las referencias de Git. El resultado reproducido coincidió byte a byte con [observaciones.tsv](observaciones.tsv). Sus columnas son archivo, ID, idioma, día, párrafos, huella normalizada, número de bloques, narración literal, anclaje de guía desde cero, encabezados, roles y tramos de estribillo. El modelo no monta Compose ni el motor de voz de Android. La igualdad literal medida es la del generador previo al filtro de URL del lector.

**Para ejecutar y conservar por Chaty.** Con el bloqueo `Global\CatholicHermesGradle`, un trabajador y filtros explícitos, comenzar por `NovenaOptionalPrayerTest`, `NovenaOptionalPrayerUiTest` y `NovenaNarrationTest`. Regresión del recorrido con `NovenaLot67SegmentsTest`, `NovenaLot67SegmentsUiTest`, `NovenaRosaryGuideJourneyTest`, `NovenaReaderDockRegressionTest` y `NovenaExactCycleCoverageTest`. Si se repite el control de restauración integrada, usar `AtomicPersonalProgressTest` y `BackupCoreTest`. Guardar XML, hashes y capturas de las dos opciones de 238 ES, cierre sin reproducir, e inicio y detención. Comprobar el flujo del aviso contextual previo y las opciones a ancho estrecho. Gradle y el recorrido gráfico quedaron pendientes por el reparto del encargo.

## BLOCKERS

| Responsable | Requisito antes de cambiar comportamiento |
| --- | --- |
| Chaty y frente documental | 010 ES necesita localizar y ordenar la oración diaria según el mismo testimonio. Para 009 EN, 015 PT, 082 ES, 099 ES, 192 ES y 255 ES/EN/PT hace falta un orden atestiguado de las fórmulas. En 055 PT sigue pendiente la identidad Nursia/Palermo. En 096 ES falta identificar la fórmula y cotejar los propios con el mismo testimonio. Los detalles por par figuran en el CSV. |
| Chaty y Coordinador | Mantener las reservas 212, 215, 238 EN/PT, 265 y 046 ES/PT. Conservar 143 activa, 232 suspendida, 012/262/263/267/268/269/271/276, los tratamientos pastorales 034/157, G1/G2 y las excepciones señaladas por R2. Sigue asignado al Coordinador el caso LOT43 P3.13 del Rosario horizontal. |
| Chaty | Revisar el candidato y reconciliar el eventual informe auxiliar de Codex CLI. No se localizó ese informe en las referencias accesibles durante esta entrega. |
| Chaty y crítico independiente | Validar Compose y la narración en las condiciones centrales, conservar sus evidencias y emitir el veredicto. Chaty decide la integración y la sincronización de R2. El cierre formal queda a cargo de esa revisión. |

Ad maiorem Dei gloriam.
