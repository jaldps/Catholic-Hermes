# Residual A — 002 EN/PT, 078 ES/PT, 097 ES/EN, 098 ES/PT

Base solicitada 3b055e27109d67b7288a08aa081153e5fb445396. Solo staging, no repo ni Gradle. Durante el trabajo avanzó HEAD por actividad del coordinador; el script verifica cada uno de los cuatro blobs contra la base solicitada, SHA256 contra fixture y matriz actual y estabilidad de la matriz durante la lectura. Se reutiliza Compare-Helpers.ps1 de la evidencia archivada, sin reabrir los idiomas corregidos por 427316a9. El archivo all-days.csv previo no incluía estos cuatro ID, por lo que se recuperaron únicamente las ocho páginas necesarias y sus enlaces hreflang. No se guardaron nuevas oraciones modernas.

## Resultados

| ID | Idioma | Días | Resultado | Propuesta |
|---|---|---:|---|---|
| 002 | EN | 9 | Núcleo diario exacto; encabezado y rúbrica de coronilla | Variante de presentación documentada |
| 002 | PT | 9 | Núcleo diario exacto; encabezado de coronilla adicional | Variante de presentación documentada |
| 078 | ES | 9 | Exacto normalizado | Cotejo exacto testigo moderno, derechos pendientes |
| 078 | PT | 9 | Exacto normalizado | Igual |
| 097 | ES | 9 | Exacto normalizado | Igual |
| 097 | EN | 9 | Exacto normalizado | Igual |
| 098 | ES | 9 | Exacto normalizado | Igual |
| 098 | PT | 9 | Exacto normalizado | Igual |

54/72 comparaciones de cuerpo entero exactamente iguales después de NFC y normalización de espacios. Otras 18/72 conservan todas las palabras de oración y solo difieren en presentación de rúbricas. Todas las jornadas tienen paridad prayer/meditation, numeración 1–9, URLs canónicas, hreflang y encabezados de identidad correctos. No se detectó faltante que requiera candidato. Los CSV proponen estados sin certificar integralidad de los textos ni derechos.

### 002 Divina Misericordia

Testigos por lengua: https://catholicnovenaapp.com/novenas/divine-mercy-novena/ y https://catholicnovenaapp.com/pt/novenas/novena-a-divina-misericordia/ . Cada uno tiene nueve propios distintos, en el orden del Diario: humanidad/pecadores, sacerdotes y religiosos, fieles, no creyentes y quienes no conocen a Cristo, separados de la Iglesia, mansos/humildes y niños, devotos de la misericordia, purgatorio y tibios. Comparación exacta del núcleo de cada día (18/18) delimitado por el título local de coronilla, incluyendo D7 que tiene un cuarto párrafo. El testigo web usa cinco elementos p y siete li dentro de ol; se extrajeron todos en orden, comprobando que no quedara contenido sin analizar. No basta el extractor de párrafos ordinario.

EN: el encabezado local «Chaplet of Divine Mercy» y la rúbrica nominal «Optional Opening Prayers» difieren del título ausente y rúbrica verbal en el testigo. Ventana de tokens 23/21 cada día. PT: el encabezado «Terço da Divina Misericórdia» (4/0 tokens) es la única diferencia. La prueba elimina exactamente el encabezado local en una cadena temporal de comparación, y en EN equipara únicamente la rúbrica de apertura opcional; luego exige igualdad normalizada de la totalidad del cuerpo. No se altera ningún archivo de oración. Se conservan los pasos de una coronilla de cinco decenas, las fórmulas de apertura/cierre opcionales y la única intención preexistente; no convertir en dos coronillas ni añadir recitaciones por analogía. No se ejecutó la UI ni se probó TTS.

Fuentes independientes: https://thedivinemercy.org/message/devotions/novena/ninthday y https://shrineofdivinemercy.org/novenas/divine-mercy-novena para tradición del Diario 1209–1229; https://shrineofdivinemercy.org/how-recite-divine-mercy-chaplet para coronilla. PT https://misericordia.org.br/reze-a-novena-a-divina-misericordia/ y https://misericordia.org.br/devocao-antiga/formas-de-devocao-divina-misericordia/novena-a-divina-misericordia/ corroboran familia y nueve intenciones, pero usan variantes de traducción (p. ej. D4 lenguaje anterior). No se atribuye toda compilación moderna a Faustina ni se certifica traducción del Diario. Derechos: https://shrineofdivinemercy.org/house/copyright identifica Marian Fathers para EN/ES y exige permiso escrito incluso en apps gratuitas; PT identificar edición/titular específico, no presumir que el permiso EN cubre traducción PT. La concordancia con Intercede no demuestra autorización. Nota futura puede distinguir promesas devocionales del Diario, confianza en misericordia y no garantía automática de salvación; no reescribir locuciones sin decisión.

### 078 Gabriel de la Dolorosa

Testigos exactos https://catholicnovenaapp.com/es/novenas/novena-a-san-gabriel-de-la-dolorosa/ y https://catholicnovenaapp.com/pt/novenas/novena-a-sao-gabriel-de-nossa-senhora-das-dores/ . Nueve repeticiones legítimas del mismo formulario. Se conserva intercesión antes de PN/AM/Gloria en ambas lenguas, sin nuevas propias. Paralelo más temprano de la primera oración: https://stgabriel.wordpress.com/prayers/1-prayers-to-st-gabriel/ (2008 según indexación); https://www.sainttherse.com/prayers-to-st-gabriel-of-our-lady-of-sorrows/ (2015 según indexación). Ambos son testigos modernos de familia, no acreditan autor, fecha original o licencia; no se localizó un impreso antiguo exacto de toda la compilación. El OCR disponible de Raccolta 1910 con «mirror of innocence» se refiere a San Pablo de la Cruz (n351, p318), no a Gabriel; no usarlo como prueba. Preservar ES con fórmulas escritas y PT con rúbricas existentes. No modificar EN ya revisado.

### 097 Juan Damasceno

Testigos exactos https://catholicnovenaapp.com/es/novenas/novena-a-san-juan-damasceno/ y https://catholicnovenaapp.com/novenas/st-john-of-damascus-novena/ . Cada día repite el mismo cuerpo; párrafo de guía del habla presente en ambos idiomas; conservar intención, colecta, ciclo PN/AM/Gloria e invocación final. Tanda11 y https://liturgies.net/saints/johndamascene/readings.htm identifican texto antiguo PG 95,417–419, cap.1, incorporado al Oficio de Lecturas. El responsorio de oficio no demuestra que falte en la novena. La traducción EN del oficio se atribuye a ICEL 1973–75 y la colecta a versión moderna ICEL 2010 según auditoría; verificar la edición exacta y permiso. ES no se atribuye a ICEL; identificar edición litúrgica, traductor y titular. No dar por probado que el ensamblaje devocional procede del autor antiguo, ni importar responsorio, Amén o traducción moderna faltante. No modificar PT ya revisado.

### 098 Juan de Dios

Testigos exactos https://catholicnovenaapp.com/es/novenas/novena-a-san-juan-de-dios/ y https://catholicnovenaapp.com/pt/novenas/novena-a-sao-joao-de-deus/ . Nueve repeticiones legítimas, incluida súplica condicional de curación, intención y rúbrica de tres invocaciones especiales, no tres ciclos PN/AM/Gloria. https://columban.org/prayers/prayer-st-john-god y https://saintmichaelusa.org/0308johnofgod/ corroboran la primera oración EN. Publicaciones modernas, no autoría, licencia ni prueba literal de compilaciones ES/PT. No localizado impreso antiguo de toda esta forma. No sustituir petición condicional por promesa de salud ni presentar oración como alternativa a asistencia sanitaria. Conservar ES/PT y EN ya revisado.

## Reproducción

```powershell
$stage=(Resolve-Path ../audit-staging/worker10-residual-A).Path
& ([scriptblock]::Create((Get-Content (Join-Path $stage 'Compare.ps1') -Raw -Encoding UTF8))) -Repo (Get-Location).Path -Stage $stage
& ([scriptblock]::Create((Get-Content (Join-Path $stage 'Assess.ps1') -Raw -Encoding UTF8))) -Stage $stage
```

Sesión 84581 exit 0: 72 pares, 8 testigos, cuatro hashes y paridad, 18 equivalencias completas de rúbricas demostradas. Primer intento falló explícitamente por listas de coronilla; se corrigió extracción sin descartar elementos. Otra iteración detectó que una sustitución global del título PT afectaría también la instrucción inmediatamente posterior; se corrigió para eliminar solo primera aparición. D7 se delimitó por encabezado para incluir los cuatro párrafos. No hubo discrepancia textual sustantiva. CSV originales conservan clasificación algorítmica y hashes; assessment-* añade decisiones. snapshot.json fija base, HEAD de ejecución y matriz. La propuesta de estado no cambia matriz ni certifica autoría, licencia, traducción, pastoral o funcionamiento. No se generan JSON candidatos ni se modifica el repo.
