# R2 — ejecución de las decisiones editoriales de Jose, 12-XII-2026

Base: `86ce7ff5b5938a9b013b7a873b3022ff7f94229c`. Sucesor de [la recepción Codex A–E](../r2-codex-final-reception-2026-12-12/phase-closeout.md). Se mantienen LOT43 P1/P2, las entregas Codex y los expedientes precedentes, no se crean nuevas asignaciones. Las decisiones de Jose autorizan la selección editorial y las traducciones propias, no acreditan por sí solas derechos de terceros.

## Aplicación material

| ID | Disposición actual |
|---|---|
| 046 | Concordancia gramatical ES/PT ratificada, 36 sustituciones exactas. |
| 055 | Identidad PT corregida a São Bento de Núrsia: traducción propia de las comunes españolas preexistentes; cuatro Avemarías, un Padrenuestro y un Gloria escritos. Nueve propias ES/PT aún ausentes. |
| 096 | Remisión ES a Caballeros de la Virgen, enero de 2025. Se identifica como recensión alternativa, no como complemento idéntico del cuerpo salesiano; texto protegido no importado. |
| 104 | Nuevas referencias sanjudastadeo.org ES/EN; la larga española corrobora la familia y la inglesa es una forma diferente. No se finge que se hayan recuperado las propias o traducido al PT. |
| 122 | Nueve peticiones EN aportadas por Jose y nueve traducciones ES y PT incorporadas; D8 conserva our joy y termina en punto editorial, no se inventa continuación. Comunes locales intactas, pausa meditativa y ciclo de tres fórmulas conservados en lector/audio. Continuación inicial y conclusión íntegras de Cebú aún pendientes de reutilización. |
| 127 | Base brasileña ratificada; edición activa de nueve días ya distinta en ES/EN/PT. Se aclara que es decisión de familia, no nueva licencia. |
| 132 | Alternativa histórica Cartaya, siglo XVIII, PT instalada: nueve particulares, comunes y cinco PN/AM escritos; edición parroquial anterior conservada en histórico Git. ES/EN son sus formas breves preexistentes, no se declara que traduzcan Cartaya. |
| 161 | Cláusula breve testimoniada por la parroquia incorporada en ES/EN/PT (27 jornadas-idioma); letanía, anclas y cuerpos restantes conservados. |
| 210 | Alternativa Vilariño, 1923, PT instalada: nueve particulares y tres PN/AM escritos; ES adaptación local de la misma familia, EN forma Efficacious distinta. No se reproducen las meditaciones modernas CNP. |
| 212 | Veinte operaciones ratificadas aplicadas. |
| 215 | Novena histórica Vanegas Arroyo: nueve particulares y relatos en ES, EN y PT, común inicial y final, ofrecimiento; el orden editorial autorizado se distingue de la rúbrica del impreso. Gloria D3–9, no D1–2. Se conservan las indicaciones de tres PN, tres AM y nueve AM finales sin contador ni alternancia conjeturales. |
| 222 | Contraste causal EN/PT y símil EN ratificados e incorporados. |
| 238 | Tres oraciones prescritas por nombre en Catholic1, ES/EN/PT; se elimina la opción de omitirlas. Contador manual, narración de nombres sin desarrollar fórmulas. La obligación es editorial, no atribuida a la estampa oficial. |
| 265 | Magníficat íntegro escrito y enlace melódico externo; sin música incorporada ni crédito de canto por navegación. |

13 activos de cuerpo modificados (incluye dos cambios de referencias/notas); 127 es una decisión de procedencia/matriz, no cambio de cuerpo. 143 activa y 232 suspendida, 255 sin cambio. Véanse los CSV de transición de cada script. La versión anterior de cada cuerpo permanece en Git; no se borra la evidencia de las variantes ni las reservas originales.

## Fuentes nuevas y límites concretos

- 096: https://caballerosdelavirgen.org/wp-content/uploads/2025/01/NOVENA-A-SAN-JUAN-BOSCO.pdf (páginas indexadas: común inicial p. 2, primer día p. 3, común final p. 12, consagración p. 13; no se pudo abrir íntegramente el PDF en la consulta web). No atribuir autoría ni licencia; no fusionar con forma salesiana local.
- 122: https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/ ; el testigo de Cebú confirma el texto aportado y D8 our joy con coma. El folleto de Manila 2012 tiene your joy y punto; no se ha obtenido nueva imagen del original. Las peticiones suministradas se archivan con sus traducciones en `122-owner-petitions.json`; el sitio reserva derechos y no se extraen de él las comunes restantes.
- 127: https://www.piergiorgio.com.br/?p=167 ; se ratifica la edición ya traducida. No atribuir el permiso de la edición Deeter a la brasileña.
- 132: https://idus.us.es/items/3bb179bd-e034-44d2-a160-d1f0d9cf1206 ; [expediente de facsímil y candidato](../../NOVENA-RESTORATION-R2-SOURCES-B.md), pp. impresas 3–13. Conserva registro penitencial con contexto previo, sin hacer promesas de inmunidad. Testigo parroquial moderno separado.
- 210: https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up ; Remigio Vilariño SJ, quinta edición, Bilbao, 1923, pp. 349–354 y comunes de pp. 9, 11–12. Se activa la traducción histórica PT, con D3 reticencia del impreso y D7 advertencia de atribución no bíblica. No se sustituye la forma EN de Padre Pío por una traducción no cotejada.
- 215: https://biblio.colsan.edu.mx/coleccion_VAyP/col_vayp/z_lib_fc/i_novena.pdf ; candidato `215-vanegas-fragments-annotated.json`, ca. 1898–1908 estimado por domicilio. No se presenta fecha estimada ni narración popular como hecho certificado, ni las indulgencias históricas como vigentes.
- 238: https://guadalupeshrine.org/post/multiple-novena-translations/ ; las tres estampas de 2024 se contrastaron: contienen la oración principal, no el ciclo final añadido. El texto principal local se conserva sin atribuirle identidad literal con la estampa. El nuevo requisito de rezar los nombres es de Jose/Catholic1, no del cardenal; las fórmulas no se reproducen automáticamente.
- 104: https://www.sanjudastadeo.org/ y https://www.sanjudastadeo.org/st-jude-novena.html ; nueve propias presentes en los testigos, distintas disposiciones ES/EN. No se acredita licencia de copia ni de traducción completa.
- 077: https://mundocatolico.tv/wp-content/uploads/2021/05/Novena-a-San-Gabriel-Arcangel.pdf ; facsímil de diez imágenes, pp. 252, 255 y 270–271 inspeccionadas. Novena de meditaciones de otra recensión, consagración cortada al final. No hay edición/autor/reutilización acreditados. Lasance histórico, p. 585, es candidato separado y no reproduce esta recensión ni las omisiones actuales.
- 151: https://wwwmileschristi.blogspot.com/2020/11/novena-en-honor-santa-cristina-la-admirable.html ; novenario histórico diferente. La introducción menciona la Vida publicada por José Tercero en Puebla en 1726; no basta para atribuir la composición de la novena ni su fecha exacta. Referencia archivística https://www.archivo.cehmcarso.com.mx/janium/BCEHM/30645/index.html no accesible en la consulta. Los registros de ADABI corroboran las ediciones de la Vida, no aportan el facsímil de la novena. No se importa redacción moderna ni se sustituye por una composición inventada.
- 176: https://www.saintsbooks.net/books/Thomas%20a%20Kempis%20-%20St.%20Lydwine%20of%20Schiedam.pdf ; recurso biográfico de Tomás de Kempis, PDF no abierto en la consulta, no acredita el pasaje ausente de la novena. La variante 2015 no identifica autoría/reutilización.
- 161: https://stgen.info/wp/prayer-to-saint-genevieve/ ; testigo parroquial de la cláusula de intercesión por los corazones cristianos devotos, breve restitución, no licencia para reproducir toda la edición.
- 055: https://sercatolico.es/devocionario/devociones-varias/estampas-de-santos-y-santas/san-benito-abad/novena-san-benito-abad/novena-19/ ; corroboración española de las comunes. https://monasteriodelsocorro.com/2024/07/01/novena-a-san-benito-abad-introduccion/ remite a impreso Barcelona 1850, Torras y Corominas, menciona indulgencia de Claret, no prueba que él sea autor. La búsqueda del facsímil no produjo ejemplar inspeccionable; no se importa toda la versión de blogs.
- 265: https://accueil.ch/phonotheque/schola-antienne-magnificat/ ; enlace a melodía, no se descarga o redistribuye grabación.
- 033/189/195: conservar las alternativas y requisitos individualizados del expediente anterior; no se confunde coincidencia temática con identidad o autorización. 189 conserva D4/D8/D9 EN y D5 PT identificados, sin fabricar la oración vocacional.

## Reproducción y validación

Los scripts Integrate, FinalizeFirstBatch, RepairAndExtend y RepairDailyNotes registran los deltas sucesivos desde la base; no ejecutar de nuevo en el árbol final. `VerifyOwnerDecisions.ps1 -Verify` verifica el estado final, la cadena con los expedientes anteriores y los XML. Se conservan XML, CSV y capturas originales por ejecución; se emplea únicamente el mutex Global\CatholicHermesGradle y --max-workers=1. No hay hardware, escucha física, release, integración oficial, cambio de versión ni firma de publicación.

La primera ronda (19 clases, 54 métodos, 44 aprobados y 10 fallos) compiló assembleDebug. Los fallos de notas PT nulas, apóstrofe tipográfico interpretado por PowerShell y expectativas de cierre anteriores a los lotes 62/64 se conservan y se corrigen explícitamente. La segunda ronda (21 clases, 59 métodos, 58 aprobados y un fallo) volvió a compilar assembleDebug y verificó las nuevas traducciones parciales, fuentes, contadores, lector y audio simulado. No se transforma un fallo histórico de test en una regresión de código; se ajustan las expectativas independientes a las reglas ya acreditadas, comprobando anclas, fórmulas, índices escritos y narración exacta.

El crédito de 609/611 y 6.621 jornadas del inventario previo se conserva como corte histórico comparable. 238 se prueba separadamente para sus 825 jornadas-idioma: 550 EN/PT antes reservadas y 275 ES antes fuera de ese inventario. El requisito nuevo es manual por nombres, no una reproducción audible de las fórmulas. 055 PT aporta nueve jornadas con controles de fórmulas escritas fuera del inventario anterior. No hay doble crédito de jornadas.

## Expediente sucesor

Tercera ejecución, limitada a las dos clases afectadas por la corrección final: 3/3 métodos aprobados. Total: 42 XML, 116 ejecuciones de métodos (105 aprobaciones y 11 fallos históricos); la última ejecución de cada una de las 28 clases acredita 76 métodos aprobados sin fallos ni omisiones. Se preservan tres capturas iniciales de 238 y seis de la segunda ejecución (tres de 238 y tres de la ruta/lector 122), con sus hashes. Los marcadores finales acreditan las tres lenguas de 238, 275 jornadas por lengua, únicamente nombres y contador manual.

[Índice de 264 entradas](entry-index.csv) · [32 reservas históricas conciliadas](reserve-reconciliation.csv) · [Estado por fases](phase-closeout.md). Dos pares sustituidos por edición histórica autorizada (132 PT, 210 PT); tres restituciones de cláusula (161); tres recuperaciones parciales (122). Las otras 24 filas conservan requisitos documentales (096/104 con referencia actualizada). La reducción material de omisiones no certifica derechos.

Ad maiorem Dei gloriam.
