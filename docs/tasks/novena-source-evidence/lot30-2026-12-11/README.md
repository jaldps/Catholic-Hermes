# Lote 30 — San Juan Bosco: depuración de notas M3

Base `312199633aa0b421ff7fd47310de9a1ddf00cf0f`. Trabajo directo sin delegación. Se atiende la parte todavía abierta de M3 de CRITICA-R2-G1.md (origin/CatholicGPT), tras la recuperación de familias del lote 28. No se sustituye la forma salesiana ES ni se añaden propias modernas.

D1 EN/PT mantiene fuente, diferencia de familias, procedencia e incertidumbre de autoría/derechos. Se aclara que la sección 2 de Il Giovane Provveduto contiene las nueve invocaciones y que el enlace EWTN de PT es un testigo en inglés. D2–9 EN/PT conserva una nota breve de confianza en Dios, sin garantía de resultados ni obligación de aceptar abusos o rechazar ayuda adecuada. No se repiten los párrafos internos de auditoría. Las nueve notas ES, el cuerpo y las rúbricas de los tres idiomas se mantienen íntegros. El contexto diario de 210 PT ya se depuró en lote 28; se mantiene por repetición legítima del cuerpo y valor doctrinal, no se toca en este lote.

## Evidencia de preservación

`RefineBoscoNotes.ps1`: primer dry run 81250 falló al interpretar apóstrofo tipográfico en literal PS5, antes de escribir. Dry run corregido 7216 y aplicación 38408, ambos exit 0. Reversión exacta de las 18 sustituciones reproduce el texto original byte por byte; 27 pares prayer/meditation y todos los campos no editoriales intactos. Se mantuvo el criterio conservador de nota pastoral diaria, no una nueva aprobación de edición por el propietario.

| Elemento | SHA-256 |
|---|---|
| 096 anterior | 298f25a720fa1b852b868bb07632433b2fce7e8d5d2af75668f6e238cb800e95 |
| 096 nuevo | cc6dc215387f1bb7ec8a856afae6c2dcd3fd1d57829044092642c82b707d5d2d |
| Oración ES, cada día | 004a9b0ac101ae77fe2b6d47e9bbdcaaab3aae1c4ba3ae7a719d17dcbe614717 |
| Oración EN, cada día | bd581d612ded132bf436cceea510ff10c411a961465bba46799d55c4d7514e0d |
| Oración PT, cada día | 0221f1c4e1909085f14daa3c9d62a806f2a8a8158a5fa72c71265543f136fe00 |
| Matriz nueva | 6842523995fdb5294c49ef6ad0c16cdc1c813be087f6c623179f3956525ab586 |
| Cola operativa actualizada | f4a5e2d82a919fdf422d6a8e5bcbd19a52e9245546bbda037c87e704d7b0500a |

Tres filas de matriz y una huella fixture actualizadas; dos filas EN/PT añaden evidencia M3, ninguna cambia de estado. [Cola de 35 combinaciones](acciones-35.csv) conserva el contenido del snapshot del lote 29 salvo el SHA de 096 ES; el snapshot anterior no se sobrescribe. No se restaura ninguna de las nueve propias ES. No se altera la ambigüedad de la rúbrica «Avemaría, Dios te Salve» ni se expande automáticamente.

Sesión 63756 exit 0: 264 activos, 792 filas, 257 hashes de archivos de trabajo no protegidos coinciden tanto con matriz como fixture, 7 excluidos de hash de trabajo. `git diff --ignore-cr-at-eol --name-only -- app/src/main/assets` solo 096. Cero certificaciones y cero permisos inspeccionados; 476 cotejos modernos, 35 omisiones, sin cambio de distribución. `git diff --check` correcto con avisos LF/CRLF fuera del activo. Se añade prueba `boscoShortFormNotesKeepContextWithoutRepeatingTheAudit`: hashes exactos EN/PT, fuentes y límites D1, brevedad y contexto D2–9, ausencia de narración editorial y enlace completo solo ES. Gradle dirigido 2954 con mutex, resultado final pendiente al escribir. No se declara prueba de dispositivo ni revisión visual nueva. Se observa excepción secundaria AWT/KSP durante el arranque del test.

Avance global 68% provisional. Se conservan 263 novenas activas, 3080 jornadas activas, suspensión 232 y exclusiones. No se modifica rama oficial, versión ni publicación; no se contacta a terceros.

## Ampliación de la cola operativa de restauración

`BuildLinkedQueue.ps1`, sesión 45323 exit 0, dry run y escritura. `acciones-49.csv` reúne las 35 filas anteriores y las 14 de `enlace_completo_texto_local_abreviado` (025 ES/EN/PT, 033 ES/EN/PT, 077 ES, 104 ES, 122 ES/EN/PT, 151 ES/EN/PT). 49 claves únicas en 22 IDs, 35 filas anteriores idénticas por campo, cotejo de estados, SHA y permiso con la matriz, sin reclasificar ninguna. SHA-256 `eb2cbcf61238b15a18bdd444640eddfe2aee7e6b9ae4332ffed18282a96ef246`. No implica que sean todos los textos incompletos, ni 49 permisos necesariamente distintos. En 033 y 077 el nombre de la categoría no demuestra que se disponga de una edición completa de la familia local: el alcance de los enlaces se explicita en la acción.

### 033: evidencia bibliográfica y vías de derivación

Consulta directa 11-12-2026: [índice de la edición web](https://www.sing-prayer.org/devotions-for-the-sacred-heart-of-jesus), presentado como libro de Francis Larkin de 1955, coloca la novena en la sección 59 de la parte IV. La [transcripción de dicha sección](https://www.sing-prayer.org/devotions-for-the-sacred-heart-of-jesus/prayers-and-devotions-in-honor-of-the-sacred-heart-of-jesus-and-the-immaculate-heart-of-mary-fr-francis-larkin) conserva la propia D4 distinta de D5, indica 30 de junio a 8 de julio y la vincula al culto de Picpus. D4 trata la unidad de la Iglesia y paz interior, no la súplica de D5. No se reproduce la propia en este expediente ni se resuelve por la fecha de la coronación de la imagen (1906). [Catálogo bibliotecario del Holy Spirit Major Seminary](https://www.hsms-banani.org/library/books/erthronement-of-sacred-heart-of-jesus-1/) registra un ejemplar de Larkin de 1956: no se debe equiparar sin cotejo a la transcripción web fechada 1955. La publicación [Daily Catholic 2005](https://www.dailycatholic.org/issue/05Jun/olpax1.htm) atribuye su testigo a la compilación de Larkin, no aporta un impreso anterior. Las búsquedas de novena de Picpus y de una edición previa no produjeron un testigo reutilizable cotejado. No se inspeccionó facsímil, no se prueba titularidad ni licencia.

Dos vías de consulta: [National Enthronement Center, catálogo](https://www.nationalenthronementcenter.com/copy-of-catalogue) ofrece una edición de bolsillo de Larkin de 275 páginas; [contacto](https://www.nationalenthronementcenter.com/contact): necenter@sscc.org. [CMJ Marian Publishers](https://www.cmjbooks.com/products/enthronement-of-the-sacred-heart) ofrece el libro; [contacto](https://www.cmjbooks.com/pages/contact-us). No se ha probado que la edición de bolsillo contenga el mismo pasaje, ni se ha comprobado su autorización para reproducirlo. Solicitar por vía del propietario identificación de la edición, original previo y derechos específicos cuando lo indique; no se ha enviado nada.

### Otros contactos y límites

La [página institucional de Cebú](https://santoninodecebubasilica.org/contact-us/) confirma rector y centro de medios (bmsn.decebu@gmail.com, bmsnmediacenter@gmail.com), con reserva general del sitio; ello no acredita titularidad individual de cada oración. [Términos de Intercede](https://catholicnovenaapp.com/tos/) y [FAQ](https://catholicnovenaapp.com/faqs/) ofrecen vías de consulta, no una licencia de reproducción. [FAQ EWTN](https://www.ewtn.com/faqs) confirma viewer@ewtn.com. La página de Santagada identificada en el expediente de 077 apareció en resultados pero no fue accesible al abrir en esta ronda; se mantiene la evidencia anterior con su límite. No se adquiere ni declara ningún permiso adicional.

### Captura del lote 29 revisada

Inspección visual propia de `rita-external-d5-pt-130.png`: rótulo portugués completo, aviso de abreviación visible, botón legible sin corte del texto a 130%, alto de tres líneas. Cabecera devocional genérica del arnés; no se certifica imagen iconográfica específica, contraste completo ni experiencia en teléfono físico.

## Validación final

2954 exit 0, BUILD SUCCESSFUL 4m24s, assembleDebug y testDebugUnitTest completados. XML de seis clases contrastados en 32951: R2Alternative (6), AssetIntegrity (1), PrayerCounters (9), Narration (7), EditorialLanguage (3), R2ReaderCapture (3), total 29/29, cero fallos, errores u omitidas. Nueva prueba M3 verde. La excepción secundaria AWT/KSP no fue fatal. No se ejecutó suite general ni prueba de teléfono físico; las seis incidencias generales de paisaje previamente registradas siguen abiertas sin nueva comparación dinámica de base.
