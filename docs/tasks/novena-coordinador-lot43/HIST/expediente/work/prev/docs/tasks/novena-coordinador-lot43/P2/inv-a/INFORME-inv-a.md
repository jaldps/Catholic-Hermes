# Inventario inv-a: promesas, indulgencias, atribuciones y pasajes doctrinales/pastorales (novenas 000–087)

Base: R2 (5eae56ef), `r2/app/src/main/assets/novenas/NNN.json` e `index.json`. Alcance: 88 IDs (000–087), 792 jornadas. LOT43, prioridad 2, ítem 10 (tramo A). Solo lectura: no se modificó ningún archivo de R2.

Este informe no otorga aprobación eclesial ni sustituye la revisión de un competente. «Verificar fuente» y «revisión competente» son propuestas de trabajo, no dictámenes.

## Entregables

- `inventario-novenas-000-087.csv`: 174 filas, al menos una por ID (los 88 IDs presentes). Columnas pedidas más una final, `foco`.
- `scan2.py` (corre con `python3 -I scan2.py <r2> <salida.json>`) y `hits2.json`: la búsqueda de candidatos.
- `rows.py` y `build.py`: la clasificación manual y el generador del CSV. Las citas se extraen del texto por expresión regular, así que son literales. Si una regex no coincidía, el script abortaba.
- `show.py`, `g.py`, `full.py`: ayudas de lectura. `en_hits.txt`: salida de la lectura EN.

## Método

1. `scan2.py` recorre `meditation`, `prayer`, `intentionGuidance`, `editorialNote`, `editorialNoteBeforePrayer` y `scripture` de los 9 días en ES/EN/PT. Agrupa por párrafo único (11 814 párrafos distintos) y marca 10 categorías por patrones multilingües: promesa/garantía, indulgencia/purgatorio, salud, sufrimiento/penitencia, coerción/condena, antijudaísmo, superstición, atribución, doctrina y pastoral. Una primera pasada muy amplia dio 15 432 hits y se descartó por ruido.
2. Lectura manual de los hits. ES: unas 205 líneas de «cuerpo» más todas las notas editoriales ES. EN: unas 209 líneas. PT: unas 140 líneas con patrón estricto. Además, lecturas dirigidas con `full.py` y `g.py` (texto completo del día, ES/EN/PT) para las filas altas.
3. Se revisó también `index.json` (descripciones; `promises` y `miraculousHistory` están vacíos en los 88).
4. La clasificación (tema, riesgo, disposición, revisión competente) es juicio mío sobre el texto leído. La regex solo propone candidatos.

Notas de formato del CSV:
- `tema` usa solo promesa, indulgencia, atribución, doctrina o pastoral. `foco` conserva la prioridad pedida (garantía, salud, sufrimiento, coerción, antijudaísmo, superstición). Las filas de IDs sin pasaje material llevan tema «doctrina» y foco «sin hallazgo».
- `dia`: «1-9» significa que el párrafo idéntico aparece en las 9 jornadas. «índice» indica `index.json`.
- En 072 el cuerpo ES está solo en `prayer` (`meditation` ES vacío en los 9 días). En el resto, `prayer` = `meditation` (792 jornadas; solo difieren esos 9 días de 072 ES). La columna evidencia lo indica.
- `intentionGuidance` está vacío en las 792 jornadas.
- Riesgo: alto = promesa/garantía explícita, afirmación doctrinal discutible o daño potencial sin contrapeso visible. Medio = lenguaje que puede leerse mal sin contexto. Bajo = fórmula tradicional o descriptiva.

## Resultado en cifras

- Filas por riesgo: 28 alto, 89 medio, 57 bajo.
- 48 filas (28 IDs) marcadas `requiere_revision_competente = sí`: 001, 002, 005, 009, 012, 015, 016, 018, 024, 027, 030, 032, 033, 034, 037, 039, 042, 051, 053, 056, 058, 059, 063, 064, 072, 076, 077, 079.
- 11 IDs sin pasaje material tras revisión de hits (021, 025, 028, 031, 061, 068, 070, 075, 081, 083, 086). No equivale a «sin riesgo»: un pasaje que el patrón no detectó podría haberse escapado.

## Hallazgos prioritarios

Antijudaísmo (el único caso)
- 072 día 3 (ES, solo en `prayer`): Ap 2,9 «sinagoga de Satanás». Hay nota del día 3 (contexto, NA 4). Falta comprobar que la UI muestre la nota junto al pasaje y revisar la consistencia con EN/PT, cuyas formas son otras. Propuesta: revisión competente.

Promesas y garantías
- 002 día 7: «Ninguna de ellas irá al fuego del infierno» y «Defenderé… en la hora de la muerte». Nota existente. Verificar contra el Diario de santa Faustina y la edición usada.
- 015 (Carmen) días 7, 8 y 9: escapulario como «escudo de todos los peligros», liberación del infierno y salida pronta del purgatorio. Solo el día 7 tiene nota. Los días 8 y 9 no tienen nota propia. Propuesta: nota separada y revisión competente (privilegio sabatino).
- 009 día 8: Rosario como «remedio más seguro y eficaz para todos los males… del cuerpo». Hay nota general, pero conviene reforzarla en el propio día.
- 012 día 7: «Promete grandes prodigios». 030: «protección especial que has prometido». 053: responsorio «Si milagros deseáis…» (peste, enfermo recobra la salud). 064: «sanaciones milagrosas» y «los milagros que esperas» en el índice. 072 EN: «I promise… propagate this devotion».
- 034 PT día 9: «garantes a tua própria [salvação]». Sin nota.
- Recurrente: Memorare «jamás se ha oído decir…» en 004, 011, 013, 033, 036, 053, 058, 077. Garantía implícita de bajo riesgo. Variante más fuerte: 038 «Nadie te ha rezado jamás en vano».

Indulgencias y purgatorio
- 002 día 8: «Haz uso de todas las indulgencias…». 015 día 9. 033: la nota afirma que no se presentan indulgencias cuantificadas antiguas (comprobar que ninguna figure en el cuerpo). 043 («Cuando esté sufriendo en el Purgatorio»). 059 («remisión de la pena eterna»). 051 (nota sobre indulgencia numérica no reproducida).

Salud y sufrimiento
- 063 día 5: «Querías sus almas, no sus cuerpos» y «la enfermedad más terrible es nuestra pecaminosidad». Riesgo alto de lectura desfavorable a la atención médica. Sin nota.
- 079: oración de parto, infertilidad y curación milagrosa en el índice (cf. 032, que sí tiene nota). 051: protector contra la apoplejía. 059: males de la garganta. 011 EN «you cure the sick». 020: «sanado de todas las enfermedades». 001: el índice presenta el rechazo de la morfina como ejemplo.
- Penitencia y mortificación sin nota: 014, 050 (disposición al martirio), 063 día 7, 074 EN («amando sobre todas las cosas el sufrimiento»), 082 día 7. Sí tienen nota 009, 053, 060, 062, 076. Falta homogeneidad.

Coerción y trato a otros
- 063 día 8: «regreso de los protestantes… reformadores». 039: «hermanos separados… único y verdadero redil» y EN «I promise to be submissive in everything… accept all that you permit». 015 día 1: «herejes, infieles». 002 día 5 EN: «obstinately persisting in their errors». 065: «herejes y paganos». 016 (índice): «invasores islámicos turcos». 034: reproches con culpabilización fuerte y, en PT, «castigos tremendos». 053 y 072 ya tienen nota.

Doctrina mariana
- 005 («Corredentora», «tesorera de todas las gracias»): las notas citan *Mater Populi fidelis*. Verificar números y fecha contra el texto oficial antes de mantener la cita. 042 («intercesora omnipotente», sin nota; cf. 035 que sí la tiene), 037 («única esperanza»), 033 («has revocado la maldición»).

Atribuciones
- 058 «Oración al Santísimo Nombre de Jesús (de San Bernardo de Claraval)». 044 «Oración del Papa Juan Pablo II». 039 (Mercier/Erasmo/Doyle según el santuario). 024 (autoría atribuida a Celeiro, permiso sin identificar). 077 (Santagada). 060 (St Anthony's Treasury, impreso no cotejado). 012 (cita de san Bernardo vía Dante).
- Relatos hagiográficos y apariciones: 015 (muerte de dos opositores), 042 (Mariana de Jesús Torres), 027, 034, 009, 010 (ayate «más de cuatro siglos»), 064 (incorrupción), 087 (dragón), 085 (nombres de Joaquín y Ana).
- Verificar el estado eclesial de cada devoción privada en fuente competente. Aquí no se afirma nada al respecto.

## Cobertura de notas existentes

R2 ya trae `editorialNote` con salvaguardas en 002, 003, 004, 005, 009, 010, 015, 016, 017, 023, 024, 026, 030, 032, 033, 035, 037, 047, 051, 053, 054, 055, 060, 062, 066, 071, 072, 076, 077. Esas filas figuran como «sin acción — nota existente», con la salvedad de comprobar que la nota se muestre en el día correcto y en los tres idiomas. En varias notas la salvaguarda cubre solo algunos días (p. ej. 015, 002 días 1, 7, 8 y 9), y ese hueco es lo que más se repite en las filas «nota separada».

## Límites

- No se consultó ninguna fuente externa (sin Web). Las afirmaciones sobre autoría, reconocimiento de apariciones o historicidad (085, 087, 044, 058, 053 y el privilegio sabatino) son hipótesis de verificación, no hechos comprobados aquí.
- PT y EN se leyeron por patrones y por lecturas dirigidas, no línea a línea en los 9 días. Un pasaje exclusivo de PT o EN con vocabulario fuera de los patrones podría no haberse detectado.
- Las notas existentes se leyeron en ES (y en PT/EN cuando se citó); no se verificó que cada nota esté en los tres idiomas ni que la UI la muestre.
- Los títulos de cada ID son de `index.json` (ES). Los IDs 088–263 no se tratan aquí (tramo de otro inventario).
- El código del Catecismo, Nostra aetate, etc. citados en «disposición» son referencias orientativas para el revisor; no se comprobó su cita textual.
