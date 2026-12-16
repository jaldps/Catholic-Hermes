# R2 — Cartaya y Vilariño en tres lenguas (12-XII-2026)

Base de contenido: `d25b3fea31bbfb2919e5e79a167ee7bb215dbc67` (cuerpos de `fee2bfd7`). Por decisión de Jose se priorizan impresos históricos reutilizables frente a recopilaciones modernas de derechos no acreditados, sin presentar una decisión editorial como licencia o certificación.

- **132, San Sebastián:** Francisco de Paula Cartaya y Barco, siglo XVIII, pp. 3–13, [Universidad de Sevilla](https://idus.us.es/items/3bb179bd-e034-44d2-a160-d1f0d9cf1206). Transcripción ES y traducción EN completas; PT ya incorporado. Nueve propias, acto de contrición, común, cinco Padrenuestros y cinco Avemarías escritos, colecta. No se añade Gloria. Se conservan las particularidades del impreso; alternancia F/H como disposición local.
- **210, Sagrado Corazón:** Remigio Vilariño, Devocionario completo, 5.ª ed., Bilbao, 1923, pp. 349–354; [facsímil](https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up). ES cotejado y EN traducido; PT previo intacto. Nueve propias, tres Padrenuestros y tres Avemarías escritos, antífona, versículo y oración final; se mantiene la elipsis D3. El margen recortado de p. 353 se contrastó con la recensión local previa, PT y el final reiterado. Signo y contrición con apoyo del OCR histórico, pendientes de cotejo visual independiente.
- 36 jornadas-idioma cambiadas, 18 PT con oraciones preservadas; 16 precisiones pastorales adicionales ES/EN alineadas con PT. Identidades, días, fixture, matriz, catálogo y procedencia conciliados. Las 132/210 ya no esperan implementación ES/EN. No se afirma revisión independiente ni certificación.
- Dos assembleDebug aprobados; 39 métodos distintos aprobados en doce clases, 44 ejecuciones y 15 XML originales. El primer lote precede al complemento pastoral; el segundo verifica las notas, integridad y catálogo. No se altera ningún XML histórico.
- 264 entradas, 3224 jornadas históricas, 792 filas, 256 hashes en alcance, 768 pares; ocho hashes protegidos y flags H. Las 32 reservas históricas siguen trazables. Sin duplicar crédito de cobertura: 609/611, 6621 jornadas, 550 reservadas.

## Reproducción

Sobre la base indicada, ejecutar `IntegrateHistorical.ps1 -Apply` y después `AddPastoralParity.ps1 -Apply` mediante scriptblock UTF-8. Las traducciones y referencias están en los dos JSON de fuente. Las diferencias exactas de pruebas están en Git. `RunTargetedTests.ps1` conserva XML y resultados bajo mutex. `VerifyHistoricalTranslations.ps1 -Verify` verifica el expediente de este corte sin sustituir verificadores históricos. `entry-index.csv` y `reserve-reconciliation.csv` son sucesores de las instantáneas anteriores.

## 127 — investigación de derechos, sin sustitución en este corte

El formulario brasileño previamente ratificado tiene nueve días en las tres lenguas, pero la [novena italiana publicada por la archidiócesis de Turín](https://www.diocesi.torino.it/wp-content/uploads/2025/06/Preghiera_Novena_Frassati_25-giugno-4-luglio-2025.pdf), p. 6, identifica a Timothy Deeter y copyright de Associazione Pier Giorgio Frassati; el parecido textual exige no extrapolar el permiso genérico del sitio brasileño. No se ha verificado una edición dedicada de dominio público. Una vía independiente es el método genérico de José Mach, Áncora de salvación (ed. 1897, pp. 183–185, novena a cualquier santo), con oración de patrono de The Family Prayer-Book (London, Thomas Jones, 1839, pp. 157–158), adaptada expresamente a Frassati; todavía requiere cotejo de fuente, formulación trilingüe y revisión antes de sustituir el cuerpo. No se declara resuelto el requisito de derechos de 127.

## Cooperación y siguientes requisitos

Encargos ampliados por Jose, publicados en `d25b3fea`: [Codex](../../NOVENA-CODEX-REQUEST-R2-HISTORICAL-COMPLETION.md), [Coordinador](../../NOVENA-COORDINATOR-REQUEST-R2-HISTORICAL-COMPLETION.md). Codex ha publicado un candidato 238 en `3a74f651`, con replay `6d61a5c8`; el Coordinador ha publicado reservas y pruebas propuestas en `fbb91ce7`. No están integrados ni validados por este expediente. Ausencia de copyright visible no equivale a licencia; las propuestas que dependen de ese criterio no se activan automáticamente. Las restantes restauraciones y crítica de traducciones, revisión doctrinal competente, derechos territoriales, validación física y cierre formal siguen abiertos.

Ad maiorem Dei gloriam.
