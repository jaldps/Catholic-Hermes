# Lote 29 — acceso al testigo externo y paridad de idiomas

Base R2 `1a7a3e4115705dfa6a5db7a27dee1ccb0af528e8`; consulta de `origin/CatholicGPT` en `ecb91c86` sin novedades respecto al cierre del lote 28. Trabajo propio, sin delegación. No se altera ningún activo, índice, procedencia, hash de fixture ni estado de la matriz.

## Correcciones

1. El lector distinguía español de «otros idiomas» y rotulaba como inglés las ediciones externas PT de 132 (San Sebastián) y 210 (Sagrado Corazón). El nuevo selector exhaustivo de `AppLanguage` usa el idioma de la fuente y el idioma del lector de manera independiente, conservando los textos anteriores ES/EN y añadiendo PT. Se comprueban las nueve combinaciones de idioma.
2. Para 189 (Santa Rita), los cotejos residuales y las notas de lote 26 ya documentan cuatro particulares ausentes. Ahora se puede abrir el testigo de la familia local desde el mismo día afectado, en lugar de regresar al día 1. El enlace es específico de idioma y jornada y requiere la misma URL registrada en D1 y cuerpo no vacío.

| ID | Idioma | Jornadas con acceso directo nuevo | Testigo ya registrado |
|---|---|---|---|
| 189 | EN | 4, 8, 9 | https://catholicnovenaapp.com/novenas/st-rita-novena/ |
| 189 | PT | 5 | https://catholicnovenaapp.com/pt/novenas/novena-a-santa-rita/ |

La acción solo abre un navegador: no registra jornada, no activa TTS y no importa textos. Permanecen las notas pastorales previas de EN/PT y su confirmación para audio. No se marca como abreviado ES ni los restantes días por esta regla. Se conserva la atribución de fuente al D1 y la URL de la familia concreta. Se consultaron ambas páginas el 11-12-2026: se recuperaron los apartados EN D4 (reconciliación), D8 (apertura al prójimo), D9 (petición y compromiso), y PT D5 (vocaciones); sin copiar sus textos. El botón abre la página de la edición, no un ancla de día; el sitio dispone de su propio índice de jornadas. El lenguaje de concesión de D9 EN requiere mantener la cautela pastoral. Los enlaces no acreditan permiso, autoría ni restauración integral, y la consulta web no sustituye comprobar el navegador real del teléfono.

Se revisaron además los otros estados de enlace: 033 D4 ya dirige al testigo distinto documentado en la nota de ese día, sin afirmar edición íntegra de la familia local; 077 ES tiene enlace de fuente en las notas diarias, pero las lecturas de la versión extensa no están identificadas. No se les añade aquí un rótulo de edición completa que sobrepase el alcance de la evidencia.

## Comprobaciones

Sesión estática 47283, exit 0: 264 archivos numerados y 792 filas (tres por archivo); hashes SHA-256 de los 257 activos no protegidos iguales a la matriz. Los siete activos ajenos siguen excluidos de verificación de bytes de trabajo; `git diff --ignore-cr-at-eol --stat -- app/src/main/assets` no mostró diferencias semánticas. Matriz SHA-256 `a6a746f4f275d9ecc6f32279fd9d7e766eee4b1bf1a5931f8cca58b69c610c89`, 792 `no_certificado`, 792 `no_inspeccionado`. `git diff --check` exit 0 (avisos de finales de línea de Kotlin, sin errores de whitespace). No se modifica 012, 232, 274 ni los siete activos ajenos.

Pruebas añadidas: nueve etiquetas fuente/lector; 33 casos de día/idioma en Santa Rita incluyendo días inválidos, más guardas de URL ausente y cuerpo vacío; prueba Robolectric de 189 PT D5 con etiqueta, URL interceptada, captura a 130% y ausencia de registro/narración al abrir el enlace. Ejecución Gradle dirigida sesión 38362 bajo mutex global; resultado pendiente de cierre y no declarado aprobado en este registro inicial.

## Investigación bibliográfica

Véase [confirmación de 274](../groupA-review-2026-12-11/274-bibliography-confirmation.md): catálogo UCM confirmado directamente; no nueva inspección de todas las páginas ni activación del candidato de 1869. No se resuelve la laguna del impreso ni el Gloria ambiguo.

## Cola operativa de omisiones

[acciones-35.csv](acciones-35.csv) consolida el snapshot anterior de 32 filas y las tres combinaciones recuperadas por familia (096 ES, 132 PT y 210 PT). `BuildOmissionQueue.ps1` comprueba la huella de la matriz, claves, estado, permiso y SHA de cada fila antigua antes de añadir las nuevas; conserva las 32 filas completas. Sesión 39499: dry run y aplicación exit 0; 35 claves únicas en 16 IDs, CSV SHA-256 `005d1f96fd687ff2354b84530cb9b3919c7dde39f536a7eb7e74f8832ea75543`. Los contactos proceden del registro existente y son vías de consulta/derivación, no titulares acreditados. No se ha enviado solicitud. Las otras 14 filas abreviadas con enlace y las restantes categorías no forman parte de esta cola específica.

Avance general conservado en 68% provisional: 263 novenas activas, 3080 jornadas activas, 35 omisiones en 16 IDs, otras 14 filas de texto abreviado con enlace, 24 exclusiones y ninguna certificación integral. La mejora de acceso no constituye reposición textual. No se inspeccionaron documentos individuales de autorización, no se enviaron consultas, no se publicó APK ni se integró la rama oficial.

## Validación final recuperada

38362 exit 0, BUILD SUCCESSFUL 10m34s; assembleDebug y testDebugUnitTest completados. XML de nueve clases: Phase3Lot26 (4), R2Alternative (5), R2ReaderCapture (3), Phase3Lot18 (2), CalungsodSourceUi (1), PrayerCounters (9), AssetIntegrity (1), Narration (7), EditorialLanguage (3): 35/35, cero fallos/errores/omitidas. Captura local `app/build/screenshots/novena-r2/rita-external-d5-pt-130.png` (266422 bytes) generada; no prueba física ni aprobación visual integral. Excepción secundaria AWT/KSP no fatal. Commit de implementación `519ef7a4` confirmado.
