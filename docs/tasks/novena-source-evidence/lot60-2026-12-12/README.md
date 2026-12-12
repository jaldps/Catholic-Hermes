# Lote 60 — Divino Niño Jesús del 20 de Julio (272)

Base fcd5005b8499ba09cec1333b836e6b7f09871647. Recensión local EWTN 2022, sin sustituirla por otras ediciones devocionales. No se modifica el índice, duración, historial, intención ni identidad.

## Cotejo y corrección

- [Edición EWTN 2022](https://www.ewtn.com/es/oracion/novena-al-divino-nino-2022): 36 oraciones comunitarias/finales EN/PT estaban en español, y 14 reflexiones D3–D9 EN/PT no correspondían a la jornada local. Traducción propia de los pasajes locales ES, cotejada contra el testigo, sin incorporar material de otra recensión. D8 conserva dos párrafos de reflexión. Se distinguen los 50 loci de las 27 jornadas de auditoría.
- D3 ES: separación de «a Dios»; D6 ES: cierre corroborado por [otra página de EWTN](https://www.ewtn.com/es/catolicismo/devociones/divino-nino-jesus-15220), con las correspondientes versiones EN/PT. D7: referencia Mt 18,1–4 en los tres idiomas, conforme a los versículos de [Mt 18](https://bible.usccb.org/bible/matthew/18); no se altera la cita bíblica. D6 PT: concordancia verbal y grafía de Evangelho.
- D4, D5, D8 y D9 ES/EN/PT: notas previas independientes del cuerpo, sobre gracia y libertad, responsabilidad educativa y protección de menores, y bienaventuranza sin promesas de prosperidad o ausencia de sufrimiento. CEC 1847, 1996, 2001–2002, 2217, 2222–2223, 2285 y 1716–1724; referencias oficiales localizadas en context-272.json. Sin aprobación eclesial nueva ni examen de permisos.
- La procedencia conserva la identificación de la edición y sus reservas; no afirma traducción integral certificada. Matriz: únicamente las tres filas 272 y campos delimitados. Fixture: únicamente SHA del activo 272. Los 18+14 pendientes siguen abiertos.

## Rúbrica final

Los 27 cuerpos contienen una única rúbrica final inequívoca FHG, seguida de Amén escrito. Guarda por ID/idioma y SHA del cuerpo completo; D8 tiene un párrafo adicional. Narración: desarrolla una vez cada fórmula y preserva literalmente el Amén y los demás párrafos, sin narrar la nota editorial. Contador de tres pasos, identidad, límites y restauración independientes de la finalización de la jornada.

## Reproducción

Repair272.ps1 -Verify reconstruye desde el blob histórico a3f75662 y compara los seis archivos resultantes; -Apply solo admite la base explícita y staging vacío. GenerateDivineChildRitual.ps1 sin -Write verifica el código generado y las 27 filas. RunTargetedTests.ps1 conserva XML y marcadores bajo Global\CatholicHermesGradle. VerifyLot60.ps1 comprueba las clases dirigidas, el inventario acumulado y los invariantes anteriores. VerifyLot56 admite además exactamente el SHA de la matriz sucesora; la transición no se acepta sin la comprobación de Repair272.

SHA-256 de los resultados estáticos:

- 272.json: 5a63074afb695a3015408b3d90039fe2ef3a368869860683dae1fef5864b190c
- provenance/new-d.json: f4fb392efe3689dd6727e29f5965a8d725c43a9a7fde1642a81689fa638decd1
- fixture: 70dd176d21e3aa50c657ea706ffd05e1b43d8eb6c259c908928d6bd17eecdb80
- matriz: a9ec76f053978912bba62a623d734c01d7f20d6e536c8794ba9e29871921e986
- body-evidence.csv: 26c97561c4c1bf62e5eed238322f670f99a29e5fa95d7d9dce008afd3c4660df
- loci-evidence.csv: ef6e962bab30c5e1bbe86ffd0645d4a6145c837b021abcbab3ab0da94dfa5c77
- NovenaDivineChildRitual.kt: 1d698b6b203ce3fa1d9ce2da2036df82ff51b4c142f2d5b52ccdb0e77b49d035
- ritual-bodies.csv: bc48f2dd9f5229f7549e22ecdc89aa5b12a5db5d3ce3dc5ebfee92dc7a2c2662

No se afirma revisión independiente, derecho de publicación ni validación física.

## Validación

Sesión 77620: BUILD SUCCESSFUL, assembleDebug y 31/31 métodos de nueve clases, nueve XML originales, tres marcadores; lector a 320dp/130%, nota antes del audio, callback textual, contador y restauración D4/D8 sin completar jornada. Sin reproducción física. Sesión 26223 exit 0: verificación acumulada, 256 activos, 264 fixture, 792 matriz, cola 18+14, ocho flags y siete modificaciones ajenas. 549/551 ordinarias; 18/18 especiales (1302 jornadas), sin duplicidades. SHA inventario ordinario a24c2f17e84cf2a51fe7d69a670d9d3f09da06df16cd7950d91bcdd96ac64865. Los testigos nuevos se describen en documentary-followup.md, sin incorporación de otra recensión ni nueva autorización.
