# Crítica G2 — origin/ext/novena-restoration-r2 (vs origin/CatholicGPT)

## Veredicto: APROBADO CON CAMBIOS

El código principal es correcto y la compilación pasa. Hay 2 tests de la propia rama en rojo porque no reflejan el nuevo flujo de contexto previo al audio (M1). Hay además un riesgo de pérdida del indicador de completado en backups antiguos de 6 novenas largas (M2). Ningún hallazgo alto demostrable.

## Build
`gw.sh :app:assembleDebug` sobre origin/ext/novena-restoration-r2: BUILD SUCCESSFUL (6 min 1 s), GRADLE_EXIT=0, 0 líneas `^e: `.

## Tests dirigidos
Clases cambiadas en la rama (41, sin FakeCalendarProvider) más las 7 pedidas. Total 45 clases, 193 casos, 4 fallos.
En dos invocaciones por tamaño: 37 clases unitarias y 8 clases UI/Robolectric. Gradle borra el XML entre ejecuciones, así que la primera tanda se repitió para recoger las cifras.

| Clase | Casos | Fallos |
|---|---|---|
| AtomicPersonalProgressTest | 6 | 0 |
| BackupCoreTest | 26 | 0 |
| CalendarSelectionSafetyTest | 6 | 0 |
| EditorialReliabilityTest | 3 | 0 |
| NoticeSchedulingTest | 8 | 0 |
| NovenaAssetIntegrityTest | 1 | 0 |
| NovenaCalungsodSourceTest | 1 | 0 |
| NovenaCatalogLoadingTest | 2 | 0 |
| NovenaEditorialLanguageTest | 3 | 0 |
| NovenaNarrationTest | 7 | 0 |
| NovenaPhase2Lot04Test / Lot05Test / OmissionsTest | 4 / 3 / 8 | 0 |
| NovenaPhase3Lot06 ... Lot25 (18 clases) | 2–6 cada una | 0 |
| NovenaPhase5Lot05Test | 2 | 0 |
| NovenaPrayerCountersTest | 9 | 0 |
| NovenaProvenanceTest | 3 | 0 |
| NovenaR2AlternativeTest | 4 | 0 |
| NovenaRosaryGuideTest | 1 | 0 |
| RemindersTest | 4 | 0 |
| NovenaCalungsodSourceUiTest | 1 | 0 |
| NovenaEditorialLanguageUiTest | 1 | 0 |
| NovenaProvenanceUiTest | 9 | 0 |
| NovenaRosaryGuideJourneyTest | 2 | 0 |
| RosaryInteractionTest | 12 | 0 |
| **NovenaPrayerCounterUiTest** | 1 | **1** |
| **NovenaR2ReaderCaptureTest** | 2 | **1** (cartayaPortugueseEnd) |
| AppNavigationTest | 6 | 2 |

Los 18 Lot de Phase3 son Lot06, 07, 08, 09, 10, 11, 12, 13, 14, 15And16, 17, 18, 19, 20And21, 22, 23, 24 y 25; todos pasan.

- AppNavigationTest: falla `tabsSecondaryDestinationsAndSettingsRemainReachable` con `bible_canon_filter` no encontrado. También falla igual en origin/CatholicGPT (2 de 6 allí). La rama no toca BibleScreen ni ese test. Es preexistente y no es regresión de la rama.
- Los otros 3 fallos son de la rama (ver M1).

## Hallazgos

### M1 (media). Dos tests UI nuevos están en rojo: el botón Escuchar ya no narra directamente cuando hay nota previa
- `PrayersAndNovenasScreen.kt:2649-2653` (`listenAction`): si `noteBeforePrayer` es true, el clic abre la hoja `novena_context_before_audio` y no llama a `onListen`.
- `NovenaPrayerCounterUiTest.kt:84-88` (Lourdes PT) hace clic en `novena_listen_button` y espera `narrated == novenaNarrationText(...)`. Recibe `""`.
- `NovenaR2ReaderCaptureTest.kt:62` (`cartayaPortugueseEnd`, san-sebastian PT) hace lo mismo y recibe `""`.
- El comportamiento del producto parece intencional: el contexto debe leerse antes de rezar, y la hoja envía solo `narrationText` desde `novena_context_listen`. Los tests están desactualizados.
- Fix: en esos tests, tras pulsar `novena_listen_button`, pulsar `novena_context_listen` (o comprobar que el sheet aparece). Mientras tanto la rama no tiene verde.
- Cobertura: no hay test verde que ejercite `novena_context_listen` enviando el texto correcto sin nota editorial. Conviene añadir uno.

### M2 (media, condicional). Backups antiguos pierden `isCompleted` en novenas de más de 31 días
- `BackupMerge.kt` (nuevo `canonicalDays`, línea de `p.copy(currentDay=mask, isCompleted=expected?.all { it in completed } ?: p.isCompleted)`): para IDs conocidos, `isCompleted` se recalcula solo desde las filas `novenaDays`.
- La máscara heredada solo cubre los días 1–31. Seis novenas del índice tienen más de 31 días: 54 días (2), cuaresma de San Miguel (46), 144 y 275 (2).
- Escenario: backup antiguo (DB v3–5, sin `novenaDays`) de la novena del Rosario de 54 días con `isCompleted=true` y máscara de 31 bits. Tras importar o fusionar, `isCompleted` pasa a false. Antes se conservaba el flag histórico.
- Los días 32+ ya no existían en ese backup, así que el completado se pierde.
- Fix: si `completed` no contiene ningún día mayor que 31 y el parent trae `isCompleted=true` con máscara incompleta para una novena con días 32+, conservar `p.isCompleted` (por ejemplo `|| (p.isCompleted && required.any { it > 31 } && completed.none { it > 31 })`). Añadir test de backup legacy.
- No lo he podido reproducir con un backup real; es deducción de código.

### L1. `setNovenaDay` pisa un `startDate` previo cuando no había días
- `SanctaFidesDao.kt:97-101`: con `!hadDays` y `days` no vacío, `startDate = now` aunque `previous.startDate > 0` (por ejemplo, fila restaurada con fecha pero sin días).
- Efecto: «iniciada el» se mueve a hoy. Es menor, pero antes se conservaba con `takeIf{>0}`.
- Fix: `!hadDays -> previous?.startDate?.takeIf { it > 0L } ?: now`.

### L2. Novena en texto libre: tras el día 9 todos los puntos aparecen como hechos
- `RemindersScreen.kt:~889-915`: `done = complete || i < day-1`. Con «Período concluido» los 9 puntos se pintan completados.
- El propio KDoc de `NovenaState` dice que el paso de fechas no certifica la oración. La etiqueta es correcta, pero la barra afirma lo contrario.
- Fix: pintar los puntos como «período transcurrido» (estilo neutro) cuando `complete`, o dejarlos sin relleno.
- Además hay sangrías extra en `text = status` / `modifier = ...` (cosmético).

### L3. `AppSheet` (`LumenExtras.kt:695-745`) cambia el layout de todas las hojas con título en vertical
- Cambio transversal en una rama de novenas. Ahora toda hoja con título muestra el botón `sheet_close` y el título se centra con ancho reducido.
- Las hojas sin título ya no muestran `sheet_close`; su cabecera (`LumenSheetHeader`, `close_language_dialog`) lo sustituye, como en `LanguageSelectorDialog.kt:30-37`.
- Los tests Landscape que usan `sheet_close` no estaban en el lote; conviene pasarlos antes de integrar.
- Por esto conviene capturar al menos una hoja titulada (Apariencia, Perfil) en vertical, 130 % de fuente.

## Comprobado sin hallazgos
- **Narración:** `NovenaNarration.kt` solo recibe `prayerText` (nunca `editorialNote`). Todos los ids de la narración existen en `novenaCountBlocks`. Falla cerrada (devuelve el texto original) si hay `writtenParagraphs`, si la siguiente fórmula ya está escrita o si el ancla no coincide. No vi duplicación de oraciones.
- **Contadores:** `counterIdentity` incluye id, idioma, día, texto y bloques. `rememberSaveable` y `restoreNovenaCounts` validan el rango, así que no hay estado rancio al cambiar de día o idioma. `getOrElse` y `copyOf(size)` evitan índices fuera de rango. Los pasos escritos cumplen `steps.size == prayers.size`. Etiquetas `stateDescription` y liveRegion presentes; se usan `AppSecondaryCapsule` y `AppProgressBar` (sin sistema paralelo).
- **Progreso de novenas:** `setNovenaDay` mantiene máscara, `isCompleted` y `startDate=0` al desmarcar todo. `resetNovenaDays` intacto.
- **Backup:** `validateNovenaRows` con límites, unicidad y orfandad coherentes con `validate`. La excepción del catálogo se absorbe con `AppLog`, así que un catálogo roto no impide el backup. Los tests BackupCoreTest (26) pasan.
- **Calendario Google:** la propiedad se valida por `CUSTOM_APP_PACKAGE` y marcador también con el ID cacheado. El `update` lleva `managedSelection`, así que no puede tocar eventos del usuario. No encontré borrado de eventos ajenos.
- **Novena en texto libre y avisos:** `isComplete` pasa a `>= 9` y se añade `isActive`. Solo lo usan `RemindersScreen` y `NoticeProgress`; el día 9 ya no se marca completo el propio día 9. Un inicio futuro devuelve null en NoticeProgress, sin crash.
- **Navegación:** `openRosary(preserveNovenaContext)` conserva los campos de deep link y apila PRAYERS, así que Atrás vuelve a la novena.
- **Tags y accesibilidad:** se conservan `novena_day_editorial_note`, `novena_day_editorial_source`, `complete_novena_day_button` y `novena_listen_button`.

## Limitaciones
- No hay capturas ni dispositivo real en esta pasada; es crítica de código y de pruebas dirigidas.
- No se corrieron las clases Landscape ni la suite completa (norma de AGENTS.md).
- Repo restaurado a la rama CatholicGPT, `git status --short` limpio.
