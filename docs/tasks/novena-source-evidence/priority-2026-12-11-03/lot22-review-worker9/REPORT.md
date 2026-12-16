# Crítica independiente del lote 22 activo

Base Git `3e5fcf8813ab3402f8257572ce8df5da72f8fe1f`. Alcance: 015/055/074/195/210/213, diff de counters, Lot22Test y regresiones anteriores. No inspeccioné ni modifiqué los siete activos ajenos. No Gradle ni intervención en sesión 59317. Resultado referido a las huellas de `hash-review.csv`, no a cambios posteriores concurrentes.

## Hallazgos que requieren decisión

**1. Regresión de fuente visible por idioma (concreta, corregir antes de declarar enlaces fieles).** `PrayersAndNovenasScreen.kt:2625` usa el scalar `dayData.editorialSourceUrl` si la nota de la lengua no está vacía; `:2721–2732` abre ese valor bajo «Consultar la fuente / View the source / Consultar a fonte». `:2630` lo pasa también al texto compartido. El texto de la nota contiene los enlaces correctos, pero el botón no los utiliza. Al introducir notas nuevas se activa un botón de otra familia/idioma. No es fallo de cuerpo ni afirmación de edición completa (la lista blanca de `NovenaCompleteEdition.kt:9–24` no incluye ninguno de estos seis IDs). Casos comprobados:

| ID/lengua | Días | URL que abriría el botón | Fuente de esa nota |
|---|---|---|---|
| 015 EN | 1 | EWTN ES, novena del Carmen | Intercede EN, nueve propias distintas |
| 015 EN | 2–9 | Biblioteca Católica PT, novena do Carmo | Intercede EN |
| 055 EN/PT | 1 | EWTN ES San Benito 2022 | Intercede EN/PT; EWTN medalla EN / arquidiócesis BH PT |
| 074 ES/PT | 1 | Lasance 1914 n1043, variante EN | Intercede breve ES/PT; Devocionario / Canção Nova |
| 195 EN | 1 | Catholic.net ES | Intercede EN y Society of Little Flower |
| 210 EN | 1 | Vilariño 1923 p349 | National Centre for Padre Pio y Sacred Heart Parish |
| 213 EN/PT | 1–9 | EWTN ES Fátima, familia distinta | ADW/AMM/Intercede EN; Intercede/parroquia/PocketTerço PT |

No cambiar globalmente el scalar a otra lengua: rompería las fuentes ya preservadas. Solución sugerida al coordinador: resolver la URL por ID/lengua y contexto (incluido texto compartido), o no presentar CTA singular si el enlace no acredita la familia de la nota. Conservar los localizadores históricos existentes en los datos. Una prueba de lector/compartición debe verificar D1 y días siguientes en cada lengua, especialmente 015 y 213. `note-review.csv` muestra los 91 cambios de nota, la URL común y URLs internas, sin cuerpos.

**2. Identidad 055 PT sigue sin resolución y advertencia posterior a la oración.** El texto y título activos permanecen dirigidos a Bento de Núrsia; la nota nueva reconoce que el núcleo se publica para Benedito de Palermo y no transfiere aprobación. El candidato correctamente NO expande PN/AM/Gloria ni cambia santo. Sin embargo `editorialNoteBeforePrayer` sigue ausente/falso y `PrayersAndNovenasScreen.kt:2626,2648–2651` no exige presentar nota antes del audio. El usuario puede comenzar la oración antes de ver el conflicto de identidad. Recomendación: decisión explícita sobre contexto previo o disponibilidad; no incorporar el bloque del candidato PT anterior ni sustituir de santo sin decisión. No confundir este límite editorial con fallo de recuento: el test exige que la rúbrica se quede y que no haya contador.

**3. Cobertura de prueba.** `NovenaPhase3Lot22Test.kt:18–46` comprueba posiciones, cantidades, audio intacto, duplicación y permutación; 49–72 comprueba 3+1 y D4; 75–97 comprueba 210 ES y tres intenciones EN; 100–109 protege identidad 055 y omisión moderna 195. Es buena cobertura de las nuevas reglas, pero no comprueba que el texto de 195 y 055 quede idéntico a HEAD, que 015 EN revierta exactamente el ciclo abreviado, ni los dos bloques de 210 ES completos palabra por palabra. Tampoco comprueba enlaces de lector. El manifiesto de hashes y reversión de regresiones 074/213 cubren parte del riesgo, no la semántica de notas o enlace. El verificador de esta revisión cubre independientemente los 162 pares y las inserciones de 210 contra el candidato ya criticado. Recomiendo añadir reversión exacta/controles de nota/URL como pruebas permanentes. No he ejecutado la suite 59317 ni afirmo su resultado.

## Resultado por activo y anclas

Todos los cuerpos fuera de seis combinaciones objetivo coinciden byte por byte como cadena con HEAD. Los 54 cuerpos modificados revierten exactamente al cuerpo HEAD con solo las operaciones documentadas; 162 pares `prayer/meditation` literales, nueve días numerados por activo, propiedades diarias restantes intactas. 91 notas cambiaron en 11 combinaciones (210 PT solo D1). `Verify-Lot22.ps1` reconstruye las fórmulas existentes de RosaryScreen; 210 usa además la comprobación contra el candidato criticado previamente en `../critica-210-213-worker9/`.

| ID | Resultado corporal | Posiciones 0-based del lector |
|---|---|---|
| 015 EN | solo reemplaza rúbrica original multilineal por PN/AM/Gloria; 9/9 reversión exacta | 10–12, ancla 9, intención 7, invocación 13, 16 párrafos |
| 055 EN/PT | sin cambio de cuerpo; PT no desarrolla por conflicto de identidad | sin contador nuevo |
| 074 ES | PN/AM/Gloria después de final de forma breve, 9/9 reversión | 8–10, ancla 7, intención 4, 13 párrafos |
| 074 PT | 3 PN + 3 AM + 3 Gloria agrupados, dos erratas Absorbeat; 9/9 reversión | 28–36, ancla/intención 27, 39 párrafos |
| 195 EN | sin cambio; invocación moderna no restaurada | conserva regla EN anterior |
| 210 ES | 9/9 cuerpos exactamente iguales a candidato histórico criticado, inserciones reversibles | 8–13 seis alternados, ancla 7, Padre 14, intención 15, antífona/V-R/colecta 17–19, 22 párrafos |
| 213 EN | desarrolla únicamente ciclo PN/AM/Gloria | 7–9, ancla 6, intención 4, 12 párrafos |
| 213 PT | intención trasladada al primer lugar y cuatro AM escritas, 9/9 reversión exacta | 7–9,11; anclas 6,10; intención 3, 17 párrafos |

Las nuevas ramas de `NovenaPrayerCounters.kt` para esas combinaciones usan los mismos tamaños, anclas y fórmulas comprobados por el script. `writtenGroups` comprueba consecutividad y ausencia de una fórmula extra inmediata. Los grupos escritos hacen que `NovenaNarration.kt:12` (retorno temprano cuando hay `writtenParagraphs`) no vuelva a expandir las fórmulas. No encontré un defecto concreto de orden, cardinalidad ni de reversión en los activos capturados. Las ramas ES 015, EN 074, ES 213 y EN/PT 210 se preservan en el diff; la rama 213 PT pasa de triple abreviada a dos grupos escritos, sin contador residual de la rúbrica vieja. El antiguo 213 PT abreviado no debe reemplazar este activo.

Notas: 015 EN advierte escapulario no inmunidad/garantía; 055 EN no presume autor; 074 ES/PT distingue familia breve de extensa y no importa propias modernas; 195 EN explica hueco y no garantía de rosas; 210 ES D7 no presume cita bíblica, 210 EN conserva tres intenciones, y 210 PT D1 ya corrige la antigua afirmación «ES inalterado»; 213 PT D4 incorpora reserva explícita sobre Corredentora/Medianeira y D7 advierte que la oración no libera condenados definitivos. D4 sigue pendiente de decisión pastoral, no aprobado por nota. El contexto de «entre todas las criaturas» de 210 ES puede precisarse como el PT previo; no se introdujo una afirmación falsa de autor o permiso. No se han reabierto las fuentes ni se certifican derechos.

## Regresiones anteriores

Los cambios de `NovenaPhase3Lot15And16Test.kt` revierten las fórmulas ES/PT de 074 y las dos versiones EN/PT de 213 y conservan sus digests protegidos anteriores, incluidos los dos vocablos corregidos PT. Comprobación literal independiente de estas cuatro reversiónes PASS. `NovenaPhase3Lot12Test.kt` y `NovenaPhase3Lot18Test.kt` siguen comprobando 015 ES y PT, que no cambian. `NovenaR2AlternativeTest.kt` conserva cuerpo/contadores de PT 210 y reemplaza la expectativa de notas ES/EN vacías por las nuevas notas, pertinente. `NovenaPrayerCountersTest.kt` actualiza 213 a 5 / 3 / 3+1 y añade ES 210 seis; `NovenaNarrationTest.kt` clasifica los grupos escritos como texto intacto. No detecté un viejo assert inequívocamente incompatible en los archivos inspeccionados. No equivale a resultado de ejecución.

## Reproducción

`base-*.json` son exactamente los blobs de los seis activos en `3e5fcf88`, recuperados vía `git show` a staging, no candidatos nuevos. Desde este directorio:

```powershell
& ([scriptblock]::Create((Get-Content './Verify-Lot22.ps1' -Raw -Encoding UTF8)))
```

PASS, 162 cuerpos, 54 cambios reversibles, 91 notas; CSV `day-review.csv`, `note-review.csv`, `hash-review.csv`. La primera consulta exploratoria de Git falló por precedencia de PowerShell al aplicar `-join` dentro de la llamada; se descartó esa salida y se recuperaron los blobs por `cmd /c git show` antes de ejecutar el verificador exitoso. Solo escrituras en este staging. Sin Gradle ni ejecución de tests de la suite del coordinador.
