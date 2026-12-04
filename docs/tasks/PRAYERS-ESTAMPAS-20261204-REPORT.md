# Chaty · Oraciones de las estampas (4 de diciembre de 2026)

Petición directa del usuario. Rama ext/prayers-estampas-20261204 desde origin/CatholicGPT 27926353 (Catholic1 2.5.13). T-071e ya integrado; no se reabre el lote de diseño.

## Cambio solicitado por el propietario · 4-dic, después de revisión 1

El propietario pide sustituir la versión abreviada de `immaculate_conception_supplication` por la oración íntegra de Pío XII en ES/EN/PT, manteniendo el mismo ID. Esta decisión sustituye la indicación anterior de conservar los tres párrafos de la estampa. El original de seis párrafos está identificado en el [archivo vaticano](https://www.vatican.va/content/pius-xii/it/prayers/documents/hf_p-xii_19531121_prayer-immacolata.html), fechado el 21-XI-1953. No se ha localizado en el catálogo otra versión íntegra.

**Pendiente de resolver derechos antes de incorporar el texto adicional:** el original web indica copyright del Dicasterio para la Comunicación; sus [condiciones de uso](https://www.vatican.va/content/vatican/en/legal-notes.html), apartados 4 y 7, limitan la reproducción y difusión fuera del uso personal sin autorización escrita. La [Ley vaticana CXCVII de 2017](https://www.wipo.int/wipolex/en/text/598028), arts. 2, 3 y 5, protege también los actos oficiales y escritos pontificios y establece plazos de explotación. No se ha acreditado una licencia aplicable al texto íntegro ni su dominio público. Conforme a EDITORIAL-RULES-1.8.md, se solicita una fuente íntegra reutilizable o documentación de autorización para la incorporación y traducción. No se marca esta ampliación como realizada: el catálogo permanece exactamente como en d210a7af, con los tres párrafos de la estampa. No hay cambios de código ni nueva compilación necesaria para esta actualización exclusivamente documental.

## Revisión 1 · 4-dic (f86f8d50, revisión de 5af8c381)

- **M1 / L8 — Autoría y título:** confirmada en el [archivo oficial de la Santa Sede](https://www.vatican.va/content/pius-xii/it/prayers/documents/hf_p-xii_19531121_prayer-immacolata.html): Pío XII, *Rapiti dal fulgore*, oración a la Virgen Inmaculada para el Año Mariano, fiesta de la Presentación de María, 21-XI-1953; *Discorsi e Radiomessaggi*, XV, p. 595. Los tres párrafos de la estampa corresponden a los párrafos 1, 4 y 6 del original italiano (se omiten 2, 3 y 5 completos y la referencia al Año Mariano dentro del cuarto). Faltan las alabanzas a los dones de María, las peticiones de fe, santidad y rechazo del pecado, y la fraternidad y paz universal. Cotejados ES/EN con el PT de la estampa y los pasajes italianos correspondientes: se conservan las variantes del impreso (corazón de los malos frente a mente, humillados frente a humildes, y formulación de las tempestades), sin restaurar el texto omitido ni sustituirlo por una traducción oficial. Nuevo título «Súplica a la Inmaculada (Pío XII)» y equivalentes EN/PT; mismo ID. Fuente y nota identifican expresamente la versión abreviada. La página vaticana lleva aviso de copyright del Dicasterio para la Comunicación; la atribución del original no establece licencia de la versión de la estampa.
- **M2 — Fuentes:** eliminadas las menciones al usuario y al flujo de trabajo del catálogo; se identifica el idioma de las estampas (portugués, no procedencia portuguesa), sin fecha ni edición identificadas. Se conservan Editora Santo Expedito y ajudadivina.com.br como identificadores, no enlaces promocionales.
- **M3 — PT:** corregidos «sois» y «têm»; normalizadas las mayúsculas de Santo Expedito y su marcador de petición entre paréntesis en ES/EN/PT.
- **M4 — Nota cristológica:** se conserva «Ó Pai e Senhor do Universo» y se explica en los tres idiomas el título mesiánico de Cristo (Is 9,5; EN Isaiah 9:6), sin confundirlo con la Persona del Padre.
- **L5 — Traducción:** «innumerables veces» / «countless times» y «the leper be cleansed».
- **L6 — Rúbricas:** trasladadas a `instructions`. En la Medalla Milagrosa se indica rezar los dos primeros párrafos, tres Avemarías con la invocación completa tras cada una y luego el último párrafo, cuya oración final permanece íntegra en los tres idiomas. Se preservan las indicaciones de rezos finales de Conversa y Santo Expedito. El lector de audio actual reproduce los párrafos de `leaderText` seguidos; no intercala automáticamente las Avemarías. No se modifica el lector ni el esquema.
- **L7 — Derechos:** según la inspección previa de las caras fotografiadas, no se distingue «direitos reservados» en Conversa (ajudadivina.com.br) ni una reserva legible en Santo Expedito (Editora Santo Expedito); en esta última hay reflejo parcial en el sector comercial inferior. Las fotos no están disponibles de nuevo en este contexto para reinspección independiente; no se vieron reversos ni se ha verificado licencia, titularidad o dominio público. Se mantienen las omisiones editoriales de impresión/distribución, publicidad, testimonio y afirmaciones promocionales ya documentadas en la entrega inicial.

### Validación de la revisión

- `python3 docs/tasks/tools/validate_prayers.py extra app/src/main/assets/prayers/extra.json`: salida 9009, Python no encontrado (alias de Microsoft Store). No se ha ejecutado el validador Python. Comprobación equivalente en PowerShell del catálogo completo: 29 entradas, ningún error de esquema, idiomas, IDs, categorías, patrones prohibidos o promesas; 10 avisos (6 de longitud: instrucciones de la Inmaculada e historia de la Medalla Milagrosa; 4 de textos latinos idénticos en idiomas, preexistentes). No se añade relleno artificial para eliminar avisos de longitud. Los 25 registros de base son idénticos a 27926353 y los cuatro IDs/categorías nuevos no cambian respecto a 5af8c381. El cotejo específico de la Medalla Milagrosa confirma que, excluida la rúbrica inicial, el último párrafo es idéntico al anterior en ES/EN/PT; las tres Avemarías y la invocación constan en instrucciones. Comprobaciones de ortografía, traducción, marcadores, nota cristológica, referencias internas y rúbricas superadas. `git diff --check` correcto. Los 29/0/13 avisos informados por el coordinador corresponden a 5af8c381, no a esta revisión.
- Compilación de revisión `:app:assembleDebug` con Android SDK local, `--no-daemon --max-workers=4 --no-configuration-cache`: BUILD SUCCESSFUL in 55s, 39 tareas (3 ejecutadas, 36 actualizadas), salida 0.
- Pendiente revisión independiente e integración por el coordinador. Sin cambios de versión, firma, UI o persistencia; sin suite general ni instalación en teléfono.

## Contenido

Cuatro entradas nuevas en app/src/main/assets/prayers/extra.json, con identificadores estables, títulos, cuerpo, ocasión de rezo, historia, instrucciones y fuente en ES/EN/PT:

| ID | Categoría | Fuente |
| --- | --- | --- |
| immaculate_conception_supplication | MARIAN | Estampa Oração à Imaculada Conceição |
| miraculous_medal_supplication | MARIAN | Estampa Súplica a Nossa Senhora + Oração final |
| conversation_with_jesus_christ | INTERCESSION | Estampa Conversa com Jesus Cristo (ajudadivina.com.br) |
| saint_expeditus_urgent_causes | INTERCESSION | Estampa Oração a Santo Expedito (Editora Santo Expedito) |

Se transcribió el portugués de las fotografías y se hicieron traducciones propias al español y al inglés. La súplica a la Inmaculada no sustituye la invocación breve existente (immaculate_conception). Se conserva la secuencia de la Medalla Milagrosa, incluidas las tres Ave-Marías, la invocación en cada una y la oración final. Se mantienen las indicaciones de rezos finales de las otras estampas.

Conforme a EDITORIAL-RULES-1.8.md, se omiten el compromiso de imprimir/distribuir de Conversa com Jesus Cristo y los añadidos promocionales/testimoniales y anuncios de Santo Expedito; se documenta la omisión en las propias entradas. La introducción de cada estampa se refleja en las indicaciones de uso. No se atribuyen autores, aprobaciones, indulgencias ni promesas sin documentación. Las fechas de devoción de Santo Expedito se indican como datos de la estampa, no como declaración del calendario litúrgico. Las fuentes identifican las fotografías suministradas por el usuario; no se ha comprobado una edición independiente ni la titularidad de derechos.

## Integración y validación

- El catálogo existente PrayerDetailsCatalog carga extra.json y CatholicDataRepository.mergeInto incorpora las entradas en las categorías habituales de Orar. No se modifica código de producción, diseño, datos persistidos, versiones ni firma.
- JSON validado en PowerShell: 25 entradas anteriores intactas + 4 nuevas = 29; esquema completo, ES/EN/PT presentes, IDs únicos y sin colisión con las oraciones base. git diff --check correcto.
- El script validate_prayers.py no se pudo ejecutar porque Python no está instalado en el host Windows; se aplicó la comprobación equivalente de esquema, idiomas, categorías, IDs y preservación de entradas mediante PowerShell.
- :app:assembleDebug correcto (7m 58s, 39 tareas: 26 ejecutadas, 13 actualizadas; salida 0). No se ejecutó suite general ni se comprobó en teléfono físico.
