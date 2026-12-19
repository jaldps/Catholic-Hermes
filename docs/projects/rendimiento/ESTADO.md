# Estado del proyecto de rendimiento

Registro del coordinador para que otra sesión pueda retomar el trabajo. Se actualiza en
`ext/perf-integracion` después de revisar cada encargo.

## Referencia

- Base congelada: CatholicGPT 2.6.15, código 96, SHA `c7983e842e4d6275e7c2b05b4d6d68a4bd323ff7`.
- Plan: `6ec538a7` (solo documentación sobre la base).
- Rama de integración: `ext/perf-integracion`. Ninguna rama de este proyecto se fusiona en
  CatholicGPT ni cambia versión, firma, paquete, `dist/` o el flujo de publicación.
- Comprobación automática: `.github/workflows/perf-check.yml` se ejecuta al subir cualquier
  rama `ext/perf-*`. Compila, ejecuta solo las clases de `ci/pruebas.txt` y genera un APK de
  depuración con una clave desechable que no se publica. No sustituye la prueba en teléfono
  ni la escucha.

## Reparto y orden

| Encargo | Rama | Parte de | Estado | SHA aceptado |
|---|---|---|---|---|
| F4a · Medición inicial | ext/perf-base | integración | aceptado (CI 50208931163, 50210280226) | `939334db` código · `8946a2fe` informe |
| F1A · Voces e inicio | ext/perf-voces | F4a | integrado y criticado; arreglo de conexión integrado (CI 50220281397) | `d13e474b` + arreglo `d98c889a` · informes `2189968d`, `d9643f85` |
| F1B · Caché | ext/perf-cache | F4a | integrado y criticado; conectado por F1C con sus correcciones | `22217212` · informe `324f46b8` |
| F1C · Reproducción | ext/perf-cola | F1A + F1B | integrado, criticado y corregido (CI 50224854255; arreglo 50314183205) | `eead88da` + arreglo `9cd0bce6` · informes `2d41b1c0`, `f0e6935e` |
| F1D · Lectores y experiencia | ext/perf-lectores | F1C | integrado (CI 50266359662) | `4f623b7a` · informe `f94c80dc` |
| F2A · Inicio | ext/perf-inicio | F1 aceptada | integrado (CI 50326531608), crítica: aceptable | `f4296407` · informe `8bb94edc` |
| F2B · Lectura | ext/perf-lectura | F1 aceptada | integrado (CI 50387153437 / informe 50390237045), crítica: dos arreglos hechos e integrados | `2e8b2a9` · informe `9e13787` |
| F2C · Interfaz | ext/perf-ui | F1 aceptada | integrado (CI 50329472708, 249/250: el fallo es previo, ver registro), crítica: aceptable | `4e026fe` · informe `27b72d3` |
| F2D · Oratorio | ext/perf-oratorio | F4a | integrado y criticado: correcto, pendiente de medir en teléfono (CI 50215579247 / oratorio 50215579366) | `78a74ba0` · informe `02692021` |
| F3 · Compilación | ext/perf-build | F1 + F2 | integrado (Perf check 50402414752, lab 50402414713): A/B/C construidos e inspeccionados; D/E solo plan | `397aa58e` · informe `d97dc6a2` |
| F4b · Dictamen | ext/perf-validacion | cada corte | dictamen del 19-12 en `validacion/matriz.md`: automatización y crítica aceptables en `3722016d` (CI 50426179683); escucha, teléfono y actualización pendientes | `beef25e` · informe `15767da` |

## Limitaciones del entorno

- Las sesiones en la nube no tienen Android SDK ni teléfono. Compilan y prueban en GitHub
  Actions. Toda medida física, escucha y prueba en dispositivo queda pendiente hasta tener
  el teléfono del propietario.

## Registro

- 2026-12-18: creada la integración sobre el plan, con la comprobación automática.
- 2026-12-18: F4a revisado e integrado (merge `800f64c1`). Instrumentación `NarrationTrace` sin
  cambio de conducta; cifras base con motor simulado en `informes/F4a.md`. Los 8 defectos del
  diagnóstico de F1 siguen presentes. CI trae el commit histórico que usa NovenaNarrationTest.
  Base para F1A, F1B y F2D: la integración tras este registro.
- 2026-12-18: integrados F1A (idioma idempotente, inventario por instantánea, una conexión
  :piper por sesión; preparación en campanilla apagada), F1B (caché aislada, sin conectar) y
  F2D (Mi oratorio suelta búferes al callar). Interruptores: `LiturgicalTtsManager.idempotentLanguage`,
  `inventorySnapshot`, `PiperNarrator.sharedConnection`, `prepareOnIntent` (apagado),
  `NarrationAudioCache.enabled`, constantes `RELEASE_AFTER`/`KEEP_PREVIOUS` de audio.js.
  Siguiente: F1C sobre esta integración.
- 2026-12-18: crítica independiente (solo lectura) de F1A, F1B y F2D. F1A requería dos arreglos
  (la conexión con :piper no tenía plazo; una liberación durante la conexión pasaba la oración a
  voz Android): corregidos en `ext/perf-voces-arreglo` con pruebas. F1B y F2D aceptables; F2D
  pendiente de medir en teléfono (latencia al volver a sonar, pico al cambiar de canto).
- 2026-12-18: integrado F1C (preparar antes de reproducir, un fragmento por delante, caché F1B
  conectada con identidad por compilación instalada). Interruptores: `LiturgicalTtsManager.prepareAhead`,
  `LiturgicalTtsManager.audioCache`, `NarrationAudioCache.enabled`. Siguiente: F1D sobre esta integración.
- 2026-12-18: la prueba de plazo de conexión fallaba al combinar el arreglo con F1C porque usaba hilos
  IO reales con reloj virtual; corregida en la prueba (`d29fbf5e`), sin cambios en la app. La rama
  `ext/perf-depura` fue solo de diagnóstico y puede borrarse.
- 2026-12-18: crítica de F1C: un fallo importante (una pista fallida dejaba la petición siguiente en
  voz Android) y menores (onStart dentro del try del reproductor, descartar antes de iniciar,
  invalidación del inventario en cada reanudación). Integrado F1D; se corrigen esos puntos antes de
  dar por cerrada la fase 1. Interruptores de F1D en `NarrationReaderSwitches`.
- 2026-12-18: integrados los arreglos de la crítica de F1C (pista fallida no se adopta y se
  reintenta Piper; onStart fuera del try del reproductor; descarte antes de iniciar; el inventario
  se relee en segundo plano sin anular la instantánea; reintento solo ante DeadObjectException).
  Fase 1 completa en código y CI; queda pendiente lo que necesita teléfono y escucha (ver informes
  F1A, F1C, F1D). Siguiente: F2A, F2B y F2C.
- 2026-12-18: integrados F2A (arranque de widgets en segundo plano, reprogramación de avisos agrupada;
  interruptores `AppWidgets.startupRefreshInBackground`, `ReminderScheduler.coalesceRequests`) y F2C
  (caché de existencia de recursos y créditos, lecturas de estado más estrechas, decodificaciones
  compartidas, precarga de la siguiente imagen del Rosario; interruptores en `UiPerf`).
  `RetainedNavigationTest.ordinaryPrayerReaderHidesDockAndRestoresItOnBack` falla igual en 2.6.15 sin
  cambios (runs 50332463780 sobre `c7983e84` y 50332476240 sobre `d29fbf5e`): fallo previo, no
  regresión. Se saca de `ci/pruebas.txt` con nota; conviene revisarlo aparte, fuera de este proyecto.
  Ramas de diagnóstico que se pueden borrar: `ext/perf-ui-base-diag`, `ext/perf-diag-base`,
  `ext/perf-diag-prev` (y `ext/perf-depura`).
- 2026-12-18: integrado F2B (concordancias fuera del hilo principal, referencias ligeras, búsqueda que
  descarta respuestas de otro idioma o edición; interruptores `CrossReferenceTuning.asyncViews`,
  `lightFocus`, `reuseChapters`, `SearchTuning.latestOnly`). Los tres fallos de su primera CI venían de
  las pruebas (toque tapado por la barra flotante; recomposición sin notificar con el reloj en pausa).
  `CrossReferencesUiTest.planDayReadingOpens…` venció una vez en 11 recorridos sin causa hallada; a
  vigilar. Fase 2 completa en código; siguen en paralelo la crítica de F2 (y de F1D) y F3.
- 2026-12-18: crítica independiente (solo lectura) de F1D, F2A, F2B y F2C: sin bloqueos. Importantes:
  F1D anuncia «Preparando voz…» a TalkBack casi en cada paso del Rosario (región viva); F2B con
  `asyncViews` apagado no reproduce exactamente 2.6.15 y no tiene prueba; la búsqueda puede dejar a la
  vista la respuesta anterior si el gate devuelve nulo. Arreglos en `ext/perf-arreglo-lectores` y `ext/perf-arreglo-busqueda`.
- 2026-12-18: integrados F3 (laboratorio `.perflab`, clave desechable, solo con `-I
  tools/perf-lab/perf-lab.gradle`; compilación normal idéntica byte a byte; A 166,9 MB, B 146,5 MB,
  C 133,6 MB con R8 de código; `perf-build.yml` solo en push a `ext/perf-build`) y la preparación de
  F4b (`validacion/`). Sin publicar nada.
- 2026-12-19: integrados los arreglos de la crítica. Lectores (`7b6eb36`, CI 50413749847): sin región
  viva para «Preparando voz…» (interruptor `NarrationReaderSwitches.quietPreparingState`), aviso si
  falla borrar el audio generado (`generatedAudioOutcome`), prueba de recordatorios que llegan durante
  una pasada, prioridad normal para la imagen pedida en primer plano (`UiPerf.quietDecodeYields`) y
  `tools/perf/captura.sh` exige `PKG` y rechaza la app personal. Búsqueda (`a9c9e1d`, CI 50418669967
  dos veces en verde): con cualquier interruptor de F2B apagado vuelve el camino de 2.6.15 (prueba
  `ReadingSwitchesOffUiTest`), cada pantalla de búsqueda tiene su propia puerta y nunca deja la
  respuesta anterior, «ver todos» con aviso y reintento, arcos retenidos entre versículos. Sigue sin
  causa el tiempo de espera intermitente de `planDayReadingOpens…` (74 recorridos verdes) y apareció
  una vez un fallo de `AppNavigationTest[SANCTUARY]` («thread must have a looper»), verde al repetir.
- 2026-12-19: las cuatro fases quedan completas en código y CI. Lo que falta es del propietario:
  probar en teléfono con el paquete de laboratorio (`validacion/guion-telefono.md`) y escuchar A/B.
  No se ha publicado nada; publicar requiere su sí explícito.
- 2026-12-19: con el sí de Jose tras probar Catholic1 Lab en su teléfono, publicada Catholic1 2.6.16
  (código 97) desde `556cd90e` en CatholicGPT por el flujo de siempre (run 50503305105). APK
  SHA-256 `8b5ca1fb…add3`, certificado `b634b6b8…83d9`, paquete `.hermespreview`.
