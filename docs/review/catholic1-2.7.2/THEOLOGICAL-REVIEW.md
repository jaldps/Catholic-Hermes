# Revisión teológica y lingüística · Catholic1 2.7.2

**Aviso.** Es una revisión asistida por inteligencia artificial. No es una aprobación eclesiástica, un *nihil obstat* ni una
revisión teológica humana. Cada discrepancia cita una fuente real (vatican.va y documentos citados por la propia app) y debe
pasar por un teólogo y, para el portugués, por un editor brasileño antes de cambiar nada.

**Restricción respetada.** No se propone modificar textos bíblicos, traducciones, oraciones auténticas, citas literales del
Catecismo ni documentos magisteriales. Las propuestas afectan solo a explicaciones propias de la app y textos de interfaz.

Alcance: las 15 lecciones de Sacramentos, Parábolas y Enseñanza apostólica (§15); los cuatro Itinerarios de fe, incluida
«Conciencia, dudas y escrúpulos», y 33 de las 101 preguntas, entre ellas todas las sensibles (§11). Unas 60 citas del
Catecismo se contrastaron con su texto en vatican.va, además de LG 8 y 11, SC 73, DV 21, DCE 15, MV 9, GE 158 y 162 y
*Dives in misericordia*. Ficha completa: [notas/teologia.md](notas/teologia.md).

Recuento de la tabla de comprobaciones: PASS 34 · FAIL 10 · PARTIAL 4 · BLOCKED 1 · HARDWARE REQUIRED 2.

## Valoración

- **Las 15 lecciones heredadas son doctrinalmente sanas.** No encontré errores ni atribuciones falsas. La corrección
  CIC 733 → 1820 hecha en F02T es correcta.
- **La pastoral de «Conciencia, dudas y escrúpulos» es prudente**: remite a un confesor estable y, si hace falta, a un
  profesional de la salud (CIC 1785).
- **El portugués de Brasil es natural**, con «você» uniforme y la terminología católica correcta (Crisma, Unção dos
  Enfermos, Missa, Eucaristia).
- **No hay ningún error doctrinal crítico (P0).** El hallazgo más serio (TEO-01, P1) es una formulación que rebaja a
  «interpretación teológica» una doctrina definida.

## Hallazgos

| ID | Sev. | Área | Hallazgo | Ficha completa (15 campos) |
|---|---|---|---|---|
| TEO-01 | P1 | Teología, Itinerarios y 101 preguntas | Pregunta 52: la aclaración presenta el carácter sacrificial de la Misa como «interpretación teológica» | [ficha](notas/teologia.md) |
| TEO-02 | P2 | Teología, Itinerarios y 101 preguntas | Pregunta 53: la analogía del embajador sugiere un cambio de representación, no de sustancia | [ficha](notas/teologia.md) |
| TEO-03 | P2 | Teología, Itinerarios y 101 preguntas | ES: las lecciones heredadas abrevian el Catecismo como «CIC», sigla que la propia app trata en español como el Código de Derecho Canónico | [ficha](notas/teologia.md) |
| TEO-04 | P2 | Teología, Itinerarios y 101 preguntas | Itinerarios de fe: «Atrás» y los enlaces cierran todo el itinerario; no se vuelve al tema | [ficha](notas/teologia.md) |
| TEO-05 | P3 | Teología, Itinerarios y 101 preguntas | Pregunta 57: «La Iglesia responde que no» va más allá del Magisterio sobre los niños sin bautismo | [ficha](notas/teologia.md) |
| TEO-06 | P3 | Teología, Itinerarios y 101 preguntas | Pregunta 87: el cambio sobre la pena de muerte se presenta sin la precisión de continuidad de la CDF | [ficha](notas/teologia.md) |
| TEO-07 | P3 | Teología, Itinerarios y 101 preguntas | Preguntas 71 y 72: la respuesta breve no da el porqué que pide la pregunta | [ficha](notas/teologia.md) |
| TEO-08 | P3 | Teología, Itinerarios y 101 preguntas | Pregunta 61: «con la culpa ya perdonada» es impreciso sobre el purgatorio | [ficha](notas/teologia.md) |
| TEO-09 | P3 | Teología, Itinerarios y 101 preguntas | Divorcio y nueva unión: ninguna de las 101 respuestas lo trata, aunque la 77 cita 1644-1651 | [ficha](notas/teologia.md) |
| TEO-10 | P3 | Teología, Itinerarios y 101 preguntas | Errata ES en la pregunta 77: «ayuda professional» | [ficha](notas/teologia.md) |
| TEO-11 | P3 | Teología, Itinerarios y 101 preguntas | La marca retirada «Catholic Hermes» aparece en contenido visible | [ficha](notas/teologia.md) |
| TEO-12 | P3 | Teología, Itinerarios y 101 preguntas | Itinerarios: las lecciones relacionadas de «Trabajo y dignidad» y «La fe en casa» no corresponden al tema | [ficha](notas/teologia.md) |
| TEO-13 | P3 | Teología, Itinerarios y 101 preguntas | EN: ortografía mixta británica y estadounidense en las lecciones heredadas | [ficha](notas/teologia.md) |
| TEO-14 | P3 | Teología, Itinerarios y 101 preguntas | Pregunta 36: la respuesta breve omite el argumento propio del Catecismo (CIC 500) sobre los «hermanos» de Jesús | [ficha](notas/teologia.md) |

## Decisiones que corresponden al propietario

1. **Sigla del Catecismo en español (TEO-03).** Las lecciones usan «CIC» y el código de la app usa «CEC», reservando «CIC»
   para el Código de Derecho Canónico. Las reglas editoriales 1.8 dicen otra cosa que el código. Hay que elegir una sigla; la
   prueba `TheologyEditorialConsistencyTest` (ejecutada en CI) detecta las 66 apariciones.
2. **Preguntas 52 y 53 (TEO-01, TEO-02).** Propuesta de redacción en la ficha, para revisión humana.
3. **Marca retirada «Catholic Hermes» (TEO-11)** en la pregunta 66 y en el texto compartido desde Inicio.
