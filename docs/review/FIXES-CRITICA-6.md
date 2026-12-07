# Crítica 6: remates 6 de Codex, Aparecida y Niño de Atocha

Crítico Opus independiente, de solo lectura. 7 de diciembre de 2026.

| Entrega | Veredicto | Estado |
|---|---|---|
| `origin/ext/fix-remates-codex-6` (`e4d687b9`) | Aprobado con cambios | Integrado |
| `fork/ext/fix-d-mechanical` (`4cd2a649`), Aparecida | Aprobado con cambios | Integrado con los cambios 1–5 aplicados por el coordinador (`56ef05d2`) |
| `fork/ext/novena-translations` (`6336a40a`), Niño de Atocha | Cambios | No integrado |

## 1. Remates 6 de Codex: integrado

Cumple (a)–(e). Fuera del arnés el reloj funciona igual; Inicio, calendario y dock comparten la fecha; `detailsMode` se reutiliza; «0 de 12» cabe al 200 % y no hay regresión al 100 %.

1. **M, columna junto al anillo a 200 %** (`HomeScreen.kt:857-868`). Parte palabras: «Empiez/a», «práctic/a», «Tentacione/s». Con `extraLargeLabels`, apila: anillo centrado arriba y texto a ancho completo debajo, con el `Spacer` de 18 dp. El subtítulo de `AppListRow` en «Tentaciones y victorias» también se parte; corrígelo en la misma pasada, en el kit o apilando.
2. **L, informe.** Dice que se redujo el margen lateral de la tarjeta; solo cambió el `Spacer` (18 → 8 dp).
3. **L, cobertura del reloj.** Siguen con la fecha real del dispositivo `RosaryMysterySchedule.today()`, `FidelityCalendar.kt:211,587`, `HabitsAndVirtuesScreen.kt:296` y `DoctrineQuestions.kt:164`. Pásalos por el mismo reloj o documenta en `AGENTS.md` que la fecha fija solo Inicio, calendario y dock.
4. **L, hora de la captura.** A las 08:00, «Oración del momento» muestra «El Ángelus · Ahora · 6:00». Lógica previa; decisión pendiente de la hora representativa.
5. **L, santo del día en domingo.** El 25-oct y el 6-dic son domingos: sale siempre la ficha genérica «Santo del Día de Hoy», con mayúsculas de título y repitiendo la cabecera. Pasa ese título a minúsculas de frase.

## 2. Aparecida (Hermes): aprobado con cambios

`267.json` no cambia, las tres lenguas dicen lo mismo y no hay «Derechos:». Corrige en los tres `origin`, en `sources[0]` y en el informe:

1. **M, nombre del sitio.** El dominio es `quemrezasesalva.com.br`: «Quem Reza **Se** Salva», no «Quem Reza Salva». Confírmalo en la cabecera del sitio.
2. **M, no sobreafirmar.** «PDF, 2022» sale de la ruta de WordPress, y «la edición CEPAR no está disponible» lo afirma como hecho. Texto propuesto:
   - ES: «Fuente: copia en línea de Quem Reza Se Salva, *Novena a Nossa Senhora Aparecida* (PDF publicado en octubre de 2022). La edición de CEPAR / Misioneros Javerianos citada antes no se pudo localizar en línea ni en Internet Archive (consulta del 7-dic-2026).»
   - EN: «… (PDF posted in October 2022). The CEPAR / Xaverian Missionaries edition cited earlier could not be located online or in the Internet Archive (checked 7 Dec 2026).»
   - PT: «… (PDF publicado em outubro de 2022). A edição CEPAR / Missionários Xaverianos citada antes não foi localizada on-line nem no Internet Archive (consulta de 7/12/2026).»
3. **L, español.** «Misioneros Xaverianos» → «Misioneros Javerianos»; «copia online» → «copia en línea»; «cotejados completos» → «cotejados íntegramente».
4. **L, URL.** Quítala del `origin`: ya está en `sources[0]` y ninguna otra entrada de `new-c.json` la muestra en el texto.
5. **L, apóstrofos EN.** «shrine's», «day's» → «shrine’s», «day’s».

El estado sigue `pastoral_review`, sin «Derechos:».

## 3. Niño de Atocha (Hermes): cambios

**Estructura correcta:** JSON válido, 9 días, 91 párrafos por lengua, ES sin cambios, sin escritura no latina en el JSON. Los 9 días son idénticos en ES, EN y PT: cada corrección va en los **18 campos** de su lengua (9 días × `meditation` y `prayer`).

**Hallazgos:**
1. **H, contrasentidos en EN**, por ejemplo: «intercession of St. Peter of Alcantara» por «la resistencia» (p. 4); «present Me before Thy sight» por «preséntate a mi vista» y «what I know I need» por «lo que sabes necesito» (p. 5); «inconceivable Majesty» por «increada» (p. 17); «as if nothing is hidden» por «pues nada se oculta» (p. 87); «Thou lovest them from danger» por «libras» (p. 75).
2. **H, contrasentidos en PT:** «agradar-Te» por «desagraviar», «mau» por «ingrato», «roga-Te a teu Filho», «Menino prodígio» (niño superdotado), «filhotinhos» (crías), «De ti me despedi».
3. **H, español en el PT:** «clavado», «creo», «me des», «SU», «DÍAS», «fieles», «Panal», «OFRECIMENTO», «Todopoderoso», entre otros.
4. **H, erratas PT:** «Suiplica-Lhe», «CONTRISSÃO», «pobreszas», «desconsos», «Te ofereo», «Às ignorantes», «Dos teus maravilhas», entre otras.
5. **M, mayúsculas de pronombres.** Mayúscula solo para Cristo (Thou/Thee/Thy/He/His; Tu/Te/Teu/Ele). María en minúscula (thou/thy; tu/teu). El orante siempre en minúscula (me/my/we/our; me/meu/nós). Rúbricas al lector con «your». En PT, «tu» en todo el texto.
6. **M, términos EN:** «Ejaculatory» → «aspiration»; «Ave Marias» → «Hail Marys»; «Gloria Patri» → «Glory Be»; «WORSHIPPED» → «VENERATED».
7. **M, el informe afirma verificaciones falsas:** «Às ignorantes 0» (aparece 18 veces), «pregado» (el PT dice «clavado»), «Suiplica-Lhe» como verificado, «miestra» como forma poética (es errata de «nuestra»), «Celebtre» → debe ser «Celebre», «necesdades» → «necesidades», y la palabra cirílica «archiческая».
8. **H, `index.json`.** La descripción ES se reescribió y cambió el sentido («debemos confiar» → «debemos imaginar», «oirá benigno» → «oiga bien»), y EN/PT heredan el error. `patron.pt` dice «Santo padrão de milagros». El título ES sigue «Novena Al Niño De Atocha».
9. **M, laguna de la fuente (decisión del dueño).** La rúbrica del párrafo 14 manda rezar «la Jaculatoria y la oración propia de cada día», pero ninguna de las dos está en el cuerpo. No se inventa nada: o se encuentra la fuente completa, o se declara en la procedencia.
10. **L, hash.** Recalcúlalo **después** de aplicar las correcciones.

**Correcciones exactas.** El crítico dejó el texto EN y PT corregido y comprobado (90 separadores por lengua) en [`docs/tasks/novena-translations-data/atocha-fixes.json`](../tasks/novena-translations-data/atocha-fixes.json):
- `result.en` y `result.pt`: el texto completo corregido de un día, que va igual en `meditation` y `prayer` de los 9 días;
- `full` / `old_full`: los párrafos sustituidos enteros;
- `strings`: las sustituciones sueltas (vieja → nueva).

Correcciones de `index.json`, entrada `novena-al-santo-nino-de-atocha`:
- **title.es:** «Novena al Santo Niño de Atocha». **title.en:** «Novena to the Holy Child of Atocha». **title.pt:** sin cambios.
- **patron:** ES «El Niño Jesús, auxilio de presos, enfermos y caminantes»; EN «The Child Jesus, help of prisoners, the sick and travelers»; PT «O Menino Jesus, auxílio dos presos, dos enfermos e dos viajantes».
- **description.es** (texto de la fuente, solo ortografía): «Incomparables son los beneficios que nos hace diariamente el Santo Niño de Atocha, en quien debemos confiar con fe y en verdad de corazón, que oirá benigno nuestra súplica en el instante, día u hora en que lo llamemos; por tanto, será muy útil que el primero y último día de esta novena estemos con la disposición necesaria para alcanzar lo que pedimos, y los demás días ejercitar algunas obras de piedad, principalmente con los niños pobres de sus padres.»
- **description.en:** «Incomparable are the benefits the Holy Child of Atocha grants us every day. We must trust in Him with faith and sincerity of heart, for He will kindly hear our prayer in the instant, day or hour in which we call on Him. Therefore it is very useful that on the first and last day of this novena we be properly disposed to obtain what we ask, and that on the other days we practice some works of piety, especially toward children deprived of their parents.»
- **description.pt:** «Incomparáveis são os benefícios que diariamente nos concede o Santo Menino de Atocha, em quem devemos confiar com fé e verdade de coração, pois ouvirá benigno a nossa súplica no instante, dia ou hora em que O chamarmos. Por isso, será muito útil que no primeiro e no último dia desta novena estejamos com a disposição necessária para alcançar o que pedimos, e que nos outros dias pratiquemos algumas obras de piedade, principalmente com as crianças privadas de seus pais.»

**Decisión del coordinador (7-dic) sobre «los niños pobres de sus padres».** En el español antiguo, «pobre de» + sustantivo significa «falto de», como en «pobre de espíritu». La frase completa de la fuente pide «ejercitar algunas obras de piedad, principalmente con los niños pobres de sus padres», es decir, con los niños sin padres. Se mantiene la traducción del crítico: EN «children deprived of their parents», PT «crianças privadas de seus pais». El ES conserva el texto de la fuente.

**Encargo nuevo a Hermes:** buscar la edición completa con la jaculatoria y las nueve oraciones propias que pide la rúbrica del párrafo 14 (ver `INBOX-Hermes.md`).
