# Plan de implementación para la siguiente versión

Tareas independientes que se pueden asignar a agentes distintos. Cada una indica los hallazgos que cierra, los archivos
que reserva (un solo responsable por archivo) y la prueba de aceptación. Base sugerida: CatholicGPT `bb112e6e`.
Ninguna tarea cambia textos bíblicos, oraciones auténticas ni citas literales del Catecismo.

## Lote A · se pueden hacer en paralelo desde el primer día

| Tarea | Cierra | Archivos reservados | Esfuerzo | Aceptación |
|---|---|---|---|---|
| **A1 · Amplificador** (integrar el candidato `ext/critico-272-oratorio-bt` tras la prueba en teléfono) | VOZA-01, 02, 04, 05, 06, 07 · LAT-01 a 08 | `OratoryVoice.kt`, `VoiceBuffer.kt`, pruebas de voz | M | `OratoryVoiceSimulationTest`, `VoicePlanTest`, `VoiceLimiterTest`, `VoiceBufferTest`; HARDWARE-PENDING 1–4 |
| **A2 · Encabezados de Misa** | MISA-01, 02, 03, 06 | `data/news/MassReadingSelection.kt`, `VaticanGospelFetcher.kt` | S | `MassHeadingSlotTest`, `VaticanInicioHeadingTest` pasan; MassPolicyTest y Vigilia sin regresión |
| **A3 · Primera vista de Misa** | VIS-01, VIS-03, regresión de `SuggestionGospelJumpTest` | `BibleScreen.kt` (página de Misa), `MassBeginnerGuide.kt` | S–M | botón dorado entero sobre la barra a 360/411/430 dp con gestos y 3 botones; `SuggestionGospelJumpTest` pasa |
| **A4 · Margen inferior compartido** | UI-09, UI-01, UI-02, UI-15 | `LumenExtras.kt` (AppSheet), helper nuevo en `AppComponents.kt`, `ConfessionScreen.kt`, `ScriptureStudyScreen.kt`, `BackupSheet.kt` | M | prueba `PlanActionClearsDockWithNavigationBarsTest` (en notas/ui.md) con barras de 16 y 48 dp y con IME |
| **A5 · Mi oratorio (escena)** | UI-03, UI-04, UI-05, UI-12, UI-13, VOZA-08 | `assets/oratory/ambiences.js`, `model.js`, `oratory.js`, `OratoryActivity.kt` (solo teclado y doble toque) | S | `tools/check_oratory_dom.js` con el caso de UI-03 |
| **A6 · Privacidad de la distribución** | PRIV-01, PERF-01, PERF-02 | `tools/hermes-preview.gradle` y flujo de publicación (decisión del propietario) | S | APK no depurable y perfilable; `abiFilters` arm64-v8a y armeabi-v7a; mismo paquete y firma |
| **A7 · Teología y editorial** (requiere revisión humana) | TEO-01 a TEO-14, CAL-06, CAL-08, CAL-09 | `CatholicQuestionsData.kt`, `ScriptureStudyData.kt` (solo comentarios), textos de interfaz | S–M | `TheologyEditorialConsistencyTest`; lectura de un teólogo y de un editor de PT-BR |
| **A8 · Voces** | VOZ-01 a VOZ-04 | `PiperVoicePack.kt`, `PiperNativeSynthesis.kt` (rama kokoro), `Supertonic.kt` de la rama de Codex | M | `VoiceLicencePolicyTest`; el propietario elige tras escuchar |

## Lote B · dependen de un lote anterior

| Tarea | Depende de | Cierra | Archivos | Esfuerzo |
|---|---|---|---|---|
| **B1 · Mixta con concordancia real** | A2 | MISA-04, MISA-10 | `MassReadingSelection.kt` | S |
| **B2 · Avisos litúrgicos de Misa** | A2, A3 | MISA-05, MISA-09, MISA-11, MISA-12, MISA-13 | `BibleScreen.kt`, `MassReadingSelection.kt` | M |
| **B3 · Guía de Misa** | A3 | MISA-07, MISA-08 | `MassBeginnerGuide.kt` | S |
| **B4 · Misericordia y santos** | — (paralelo a A) | CAL-01, CAL-02, CAL-03, CAL-04 | `MercyNovenaInvitation.kt`, `MyPathSummary.kt`, `RosaryScreen.kt` (tarjeta de la promesa), `SaintsScreen.kt`, `SaintSearch.kt` | S–M |
| **B5 · Diario y escrituras seguras** | A4 si toca los mismos formularios | PRIV-03, PRIV-04, PRIV-05, PRIV-09 | `HabitsAndVirtuesScreen.kt`, pantallas del diario, `PersonalDataCommands` | M |
| **B6 · Narración al girar** | — | PRIV-02, PERF-04 | `MainActivity.kt` | S–M |
| **B7 · Planes** | A4 | UI-06, UI-07, UI-08 | `ReadingPlansScreen.kt` | S |
| **B8 · Itinerarios** | — | TEO-04, TEO-12 | `FaithPathsSheet.kt` | S |
| **B9 · Calendario futuro** | — | CAL-07 | `LiturgicalCalendar.kt` | S |
| **B10 · Resto P3** | — | PRIV-06, PRIV-07, PRIV-08, PERF-03, PERF-05 a 07, VIS-02, UI-10, UI-11, UI-14, CAL-05, CAL-10 | varios | S cada una |

## Orden recomendado

1. **Primero, lo que el usuario nota o protege su intimidad:** A1 (tras la prueba de 10 minutos en teléfono), A2, A3, A6.
2. Después A4 y A5, que afectan a muchas pantallas, con capturas antes y después.
3. A7 y A8 cuando haya revisión humana y elección de voces.
4. El lote B en cuanto termine su dependencia. B4, B6, B8 y B9 pueden empezar en paralelo con el lote A.

Conflictos a vigilar: `BibleScreen.kt` (A3, B2), `MassReadingSelection.kt` (A2, B1, B2: un solo responsable en orden
A2 → B1 → B2) y `OratoryActivity.kt` (A1 no lo toca; A5 sí).
