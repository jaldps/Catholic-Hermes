# Catholic1 2.7.2 · Auditoría de privacidad, datos, regresiones (PRIV) y rendimiento (PERF)

- Checkout: `/home/claude/catholic-hermes` (commit `bb112e6e`, rama CatholicGPT, 2.7.2 / código 101), solo lectura.
- Método: inspección estática de Kotlin, JS, XML y assets; lectura de pruebas existentes y de los informes de
  `docs/projects/rendimiento/`; cálculos sobre los assets; fuentes externas citadas con URL.
- Sin SDK de Android, sin emulador y sin teléfono: **ninguna cifra de este documento es una medida**. Las que no
  vienen de un informe previo citado están marcadas como «estimación» o «cálculo».
- Esta revisión la hace una IA. No es una revisión humana ni una aprobación eclesiástica. No toca textos bíblicos,
  oraciones ni magisterio; todas las observaciones son de código, datos y cadenas de la propia app.

## Resumen de hallazgos (priorizados)

| ID | Sev. | Título | Resultado |
|---|---|---|---|
| PRIV-01 | P1 | La APK distribuida es una variante depurable (`assembleDebug`): `run-as` permite volcar el diario y el resto de datos privados por USB | FAIL |
| PRIV-02 | P2 | Girar la pantalla (o cambiar el modo oscuro del sistema) corta la narración en curso fuera del Rosario | FAIL |
| PRIV-03 | P2 | Escrituras del diario y de victorias fuera de `PersonalDataCommands`: un error de E/S cierra la app; la victoria escribe en dos almacenes sin atomicidad | FAIL |
| PRIV-04 | P3 | Corregir una entrada del diario y pulsar Atrás o Cancelar descarta la corrección sin preguntar | FAIL |
| PRIV-05 | P3 | Las notas de victoria y de raíz de las tentaciones se guardan en el estado guardado de Android (`rememberSaveable`), a diferencia del diario y la confesión | FAIL |
| PRIV-06 | P3 | El buscador de parroquias envía las coordenadas sin redondear a tres servicios, uno de ellos un espejo comunitario y otro un worker personal | FAIL |
| PRIV-07 | P3 | «Mis ambientes», favoritos y la foto propia de Mi oratorio no entran en la copia cifrada | FAIL |
| PRIV-08 | P3 | La copia cifrada deriva la clave con PBKDF2-SHA256 de 310 000 iteraciones; la referencia actual de OWASP es 600 000 | PARTIAL |
| PRIV-09 | P3 | Sin protección de capturas en las notas de estudio bíblico, la intención de las coronillas y el nombre de la novena en Recordatorios | PARTIAL |
| PERF-01 | P2 | La variante depurable cuesta rendimiento y tamaño: el candidato B de F3 (no depurable) ya medía −12,2 % de APK y −26 % de DEX | FAIL |
| PERF-02 | P2 | `lib/` lleva cuatro ABI (106,8 MB sin comprimir), dos solo útiles en emuladores x86 | FAIL |
| PERF-03 | P2 | Diálogo con dos voces de paquetes distintos (EN y PT siempre): `:piper` descarga y vuelve a cargar el modelo ONNX (63–77 MB) en cada cambio V/R | PARTIAL / HW |
| PERF-04 | P3 | Cada recreación de `MainActivity` rehace repositorio, motor TTS, ToneGenerator y la carga diaria | PARTIAL |
| PERF-05 | P3 | `BibleTextProvider` analiza la Biblia entera del idioma (≈4,7 MB JSON) con `org.json` y la retiene toda la vida del proceso | PARTIAL |
| PERF-06 | P3 | Hasta 36 MiB de cachés de bitmaps sin liberar ante `onTrimMemory` | PARTIAL |
| PERF-07 | P3 | Mi oratorio: tres lienzos de 760×1140 (≈10,4 MB de búfer) y llama a 30 fps con `shadowBlur`; coste sin medir en teléfono | HW |

## Hallazgos detallados

### PRIV-01 · La APK distribuida es depurable
1. **ID:** PRIV-01
2. **Severidad:** P1. No llega a P0 porque hace falta el teléfono desbloqueado y la depuración USB activada, y con el teléfono desbloqueado la app ya se abre sin bloqueo propio. Lo que añade es la extracción masiva y silenciosa de la base de datos.
3. **Pantalla:** toda la app (diario, examen, tentaciones, novenas, copias).
4. **Ruta:** instalación de Catholic1 2.7.2 desde `dist/README.md` o desde el actualizador interno.
5. **Pasos:** con la APK 2.7.2 instalada y la depuración USB activa: `adb shell run-as com.aistudio.sanctafides.qvmrpx.hermespreview ls databases files` y después `cat databases/sancta_fides_db`.
6. **Esperado:** una app de diario espiritual distribuida a usuarios finales no es depurable. `run-as` se niega y los datos solo salen por la copia cifrada.
7. **Observado:** la distribución se compila con `assembleDebug` y el tipo `debug` no desactiva `debuggable`. F3 lo confirmó en CI con `apkanalyzer` y `dumpsys` (candidato A: «Depurable sí · true · DEBUGGABLE»).
8. **Evidencia:** `tools/hermes-preview.gradle:1-2` («Usage: ./gradlew -I tools/hermes-preview.gradle :app:assembleDebug»); `tools/hermes-preview.gradle:19-22` (solo sufijo y nombre en `debug`); `docs/projects/rendimiento/informes/F3.md:75` (tabla «Depurable … sí · true · DEBUGGABLE»). CERT DRD10-X, ejemplo con `run-as` que lee archivos privados: https://wiki.sei.cmu.edu/confluence/display/android/DRD10-X.+Do+not+release+apps+that+are+debuggable . No hay depuración de WebView (no se llama a `setWebContentsDebuggingEnabled`, y el indicador `debuggable` no la activa: https://developer.android.com/develop/ui/views/layout/webapps/debug-chrome-devtools).
9. **Archivo y líneas:** `tools/hermes-preview.gradle:19-23`; `app/build.gradle.kts:46-50`.
10. **Causa probable:** se reutilizó la variante `debug` para conservar el paquete `.hermespreview` y la firma B634B6B8 sin tocar `release`.
11. **Solución:** en `hermes-preview.gradle`, dentro de `buildTypes.named('debug')`, poner `debuggable = false` y añadir `<profileable android:shell="true"/>` por un manifiesto de la variante (es exactamente el candidato B de F3, ya construido e inspeccionado en CI 50402414713). El paquete, la firma y el `versionCode` no cambian, así que la actualización desde 2.7.2 sigue funcionando.
12. **Riesgo de regresión:** bajo. F3 no encontró lógica que dependa de `FLAG_DEBUGGABLE` o de `BuildConfig.DEBUG`. Se pierde `run-as` para `tools/perf/captura.sh` (Perfetto funciona con `profileable`).
13. **Esfuerzo:** S.
14. **Dependencias:** PERF-01 (mismo cambio); `docs/projects/rendimiento/validacion/guion-telefono.md` (procedimientos con `run-as`); decisión del propietario.
15. **Prueba de aceptación:** `aapt2 dump badging` o `apkanalyzer manifest debuggable` sobre la APK publicada devuelve `false`; `adb shell run-as <paquete> id` responde «package not debuggable»; instalar encima de 2.7.2 conserva los datos.

### PRIV-02 · Girar la pantalla corta la narración fuera del Rosario
1. **ID:** PRIV-02
2. **Severidad:** P2
3. **Pantalla:** Biblia (lectura en voz alta), novenas, coronillas, Oraciones de la noche, Vida espiritual (cantos), estudio.
4. **Ruta:** Biblia → capítulo → Escuchar; o Orar → novena → día → Escuchar.
5. **Pasos:** iniciar la lectura en voz alta y girar el teléfono, o cambiar el tema oscuro del sistema o el tamaño de letra del sistema.
6. **Esperado:** el audio sigue, como ocurre en el Rosario y con la pantalla apagada (servicio en primer plano).
7. **Observado (inspección estática):** `MainActivity` no declara `configChanges`, así que se recrea. `onDestroy` llama a `ttsManager.release()`, que hace `stop()` (para la sesión y el `NarrationService`) salvo que haya un `RosaryNarrationHolder`. El único soporte de recreación con voz es el del Rosario (`RosaryNarrationHolder`, `detach(isChangingConfigurations)`). Las demás pantallas reciben el gestor nuevo.
8. **Evidencia:** `MainActivity.kt:57` (`LiturgicalTtsManager(this)` en cada `onCreate`); `MainActivity.kt:165-168`; `LiturgicalTtsManager.kt:1373-1386` (`release` → `stop`); `RosaryNarration.kt:110-135` y `RosaryScreen.kt:1242` (solo el Rosario); `AndroidManifest.xml` (`MainActivity` sin `configChanges`). `LandscapeRotationTest.thirdDecadeWithVoiceAndOptionsSurvivesBothRotations` solo cubre el Rosario.
9. **Archivo y líneas:** `app/src/main/java/com/example/MainActivity.kt:52-58, 165-169`.
10. **Causa probable:** el gestor de voz pertenece a la actividad y no al proceso. El Rosario se resolvió con un ViewModel propio.
11. **Solución puntual:** en `onDestroy`, si `isChangingConfigurations`, no liberar el gestor y pasarlo a la nueva instancia (por ejemplo, retener el `LiturgicalTtsManager` y el `CatholicDataRepository` en un `ViewModel` de la actividad, o con `onRetainNonConfigurationInstance`). Así se liberan solo en `onCleared`. Esto también resuelve PERF-04.
12. **Riesgo de regresión:** medio. Tocar la propiedad del gestor afecta a `RosaryNarrationHolder` (lease) y a `LiturgicalTtsManager.active`.
13. **Esfuerzo:** M.
14. **Dependencias:** PERF-04.
15. **Prueba de aceptación:** Robolectric. Con `ActivityScenario.recreate()` durante `speakSingle` en la Biblia, `ttsManager.isPlaying` sigue en `true` y el `stopCount` no aumenta. En el teléfono, girar a mitad de un capítulo no interrumpe el audio.

### PRIV-03 · Escrituras privadas fuera de la cola segura
1. **ID:** PRIV-03
2. **Severidad:** P2 (cierre de la app y posible pérdida del texto recién escrito, o contadores inconsistentes).
3. **Pantalla:** Vida espiritual → Diario; Hábitos → Tentaciones.
4. **Ruta:** Mi camino → Diario → «+» → Guardar; Tentaciones → Registrar victoria.
5. **Pasos:** provocar un fallo de SQLite al guardar (disco lleno, base bloqueada; en prueba, un DAO que lanza `IOException`, como el `FailingUpdateDao` existente) y pulsar Guardar en una entrada nueva, marcar «Concedida», eliminar o registrar una victoria.
6. **Esperado:** como en la corrección (`runCatching` + `journal_save_error`) o como en `PersonalDataCommands` (cola con estado ERROR y reintento): mensaje visible, borrador conservado y app abierta.
7. **Observado:** `insertJournalEntry`, `updateJournalEntry` (al conmutar «Concedida») y `deleteJournalEntry` se lanzan con `scope.launch` de `rememberCoroutineScope` sin manejador. Una excepción llega al manejador de excepciones no capturadas y cierra la app. El borrador vive solo en memoria de sesión, así que se pierde con el proceso. `recordVictory` inserta en Room y después incrementa el contador de DataStore sin transacción común ni `catch`: si falla el segundo paso, queda el registro sin el contador (y el widget usa el contador).
8. **Evidencia:** `SpiritualLifeScreen.kt:407` (`scope.launch { dao.updateJournalEntry(entry.copy(isAnswered = …)) }`); `SpiritualLifeScreen.kt:440-444` (insert sin `catch`); `SpiritualLifeScreen.kt:512` (delete); en cambio `SpiritualLifeScreen.kt:464-467` sí usa `runCatching`. `HabitsAndVirtuesScreen.kt:482-496` (`try { insertSinOvercomeLog…; temptationStore.recordVictory… } finally`). Cola segura existente: `data/persistence/PersonalDataCommands.kt:24-60`.
9. **Archivo y líneas:** `ui/screens/SpiritualLifeScreen.kt:405-445, 510-513`; `ui/screens/HabitsAndVirtuesScreen.kt:482-520`.
10. **Causa probable:** el diario es anterior a `PersonalDataCommands` y solo se migró la corrección.
11. **Solución:** pasar las cuatro escrituras del diario a `PersonalDataCommands.submit("journal:…")` o, como mínimo, envolverlas en `runCatching` con el mismo aviso que la corrección y sin limpiar el borrador si falla. En la victoria, capturar el fallo y mostrar un aviso. Para la coherencia, incrementar el contador solo si el insert terminó y, si el contador falla, reintentarlo en el próximo arranque a partir de los registros de Room.
12. **Riesgo de regresión:** bajo. Las pruebas `JournalTemptationInteractionTest` cubren el flujo feliz.
13. **Esfuerzo:** S.
14. **Dependencias:** ninguna.
15. **Prueba de aceptación:** ver «PROPUESTA DE PRUEBA: JournalWriteFailureTest» (insert que falla → la app sigue, se ve el error y el texto continúa en el compositor).

### PRIV-04 · Descartar una corrección sin preguntar
1. **ID:** PRIV-04
2. **Severidad:** P3. La entrada original queda intacta; se pierde solo el texto corregido.
3. **Pantalla:** Diario → Corregir entrada.
4. **Ruta:** Mi camino → Diario → icono lápiz de una entrada.
5. **Pasos:** editar el título o el cuerpo y pulsar Atrás (o Cancelar).
6. **Esperado:** con cambios sin guardar, la misma pregunta que el compositor nuevo («¿Descartar el borrador?», etiqueta `journal_leave_dialog`). La sección 18 pide confirmación al descartar.
7. **Observado:** `onDismiss = { draft.endEdit() }` y el `Dialog` usa `onDismissRequest = onDismiss`, así que Atrás o Cancelar borran `editTitle` y `editContent` sin preguntar. La prueba existente `aFailedCorrectionIsVisibleAndCancelLeavesTheEntryAsItWas` fija este comportamiento solo para Cancelar.
8. **Evidencia:** `SpiritualLifeScreen.kt:469` (`onDismiss = { draft.endEdit() }`); `SpiritualLifeScreen.kt:1092-1093`; `SpiritualLifeScreen.kt:1044-1046` (`endEdit` limpia el texto); compositor nuevo con pregunta en `SpiritualLifeScreen.kt:477-500`.
9. **Archivo y líneas:** `ui/screens/SpiritualLifeScreen.kt:449-473, 1092-1093`.
10. **Causa probable:** la corrección se añadió (A04) reutilizando el compositor sin su guardia de salida.
11. **Solución:** si `draft.editing != null` y (`editTitle`, `editContent` o `editCategory`) difieren del original, Atrás o tocar fuera abren un `AppConfirmDialog` («¿Descartar la corrección?», con Descartar / Seguir corrigiendo). Cancelar puede pedir lo mismo o mantenerse como acción explícita (decisión de producto).
12. **Riesgo de regresión:** bajo. Hay que actualizar la prueba citada si Cancelar también pregunta.
13. **Esfuerzo:** S.
14. **Dependencias:** decisión de producto sobre Cancelar.
15. **Prueba de aceptación:** ver «PROPUESTA DE PRUEBA: JournalEditDiscardTest».

### PRIV-05 · Notas de tentaciones en el estado guardado
1. **ID:** PRIV-05
2. **Severidad:** P3
3. **Pantalla:** Tentaciones → hojas Victoria y Raíz.
4. **Ruta:** Mi camino → Tentaciones → Registrar victoria / una raíz → campo de nota.
5. **Pasos:** escribir una nota y enviar la app a segundo plano (o recrearla).
6. **Esperado:** la misma regla que el diario y el examen de conciencia: el texto privado no viaja en el `Bundle` de estado guardado. El diario lo comprueba con `performSave()` y la confesión restaura un borrador vacío.
7. **Observado:** `var note by rememberSaveable { mutableStateOf("") }` en las dos hojas. El texto entra en el `Bundle` que Android guarda en `system_server` (y puede persistir más allá del proceso).
8. **Evidencia:** `HabitsAndVirtuesScreen.kt:1540` y `:1666`; contraste: `ui/confession/ConfessionDraft.kt:16` («restores an EMPTY draft») y `JournalTemptationInteractionTest.kt` («Android's saved state never carries the draft»).
9. **Archivo y líneas:** `ui/screens/HabitsAndVirtuesScreen.kt:1540, 1666`.
10. **Causa probable:** comodidad al rotar.
11. **Solución:** `remember` dentro de un holder de sesión (como `JournalDraftHolder`), o un `Saver` que restaure vacío.
12. **Riesgo de regresión:** bajo. La nota se pierde si el proceso muere, igual que el diario.
13. **Esfuerzo:** S.
14. **Dependencias:** ninguna.
15. **Prueba de aceptación:** con `StateRestorationTester`, el registro guardado no contiene el texto ficticio de la nota y, tras recrear, la nota sigue visible (holder de sesión).

### PRIV-06 · Coordenadas sin redondear a tres destinos
1. **ID:** PRIV-06
2. **Severidad:** P3
3. **Pantalla:** Parroquias cercanas.
4. **Ruta:** Explorar → Parroquias → Usar mi ubicación.
5. **Pasos:** buscar con la ubicación del dispositivo.
6. **Esperado:** minimización: para un radio de 10 km basta con unos 100 m de precisión (3 decimales). El widget de reloj ya redondea a 2 decimales. Los destinos se nombran en la pantalla.
7. **Observado:** `lat`/`lng` con todos sus decimales a `ember-mass-times.dpgu.workers.dev` y en la consulta Overpass enviada **a la vez** a `overpass-api.de` y `overpass.private.coffee` (espejo comunitario). La pantalla nombra «Ember» y «OpenStreetMap», pero no que la ubicación va a esos servidores.
8. **Evidencia:** `data/location/ParishDirectory.kt:173-176`; `data/location/ParishFinder.kt:49-51, 99, 106-108`; contraste: `widget/ClockWeather.kt:101-102` (`round(city.latitude * 100) / 100`).
9. **Archivo y líneas:** las anteriores.
10. **Causa probable:** se buscó la velocidad (todos los espejos a la vez) sin revisar la minimización.
11. **Solución:** redondear a 3 decimales antes de construir las dos peticiones (también en la clave de caché). Añadir una línea en la pantalla: «Tu ubicación aproximada se envía a Ember y a OpenStreetMap (Overpass) para buscar iglesias». Opcional: preguntar primero al espejo principal y pasar al comunitario solo tras su fallo o tiempo agotado.
12. **Riesgo de regresión:** muy bajo. Un desplazamiento de unos 100 m no cambia un radio de 10 km.
13. **Esfuerzo:** S.
14. **Dependencias:** ninguna.
15. **Prueba de aceptación:** JVM con `MockWebServer`: la URL o el cuerpo recibidos contienen como mucho 3 decimales.

### PRIV-07 · Mi oratorio fuera de la copia cifrada
1. **ID:** PRIV-07
2. **Severidad:** P3
3. **Pantalla:** Mi oratorio → Ambiente / Fondos / Personalizar.
4. **Ruta:** Mi camino → Mi oratorio.
5. **Pasos:** guardar ambientes y favoritos y elegir una foto; exportar la copia; restaurarla en otro teléfono.
6. **Esperado:** las preferencias que la persona crea viajan con la copia (como los marcadores o los planes), o la pantalla de copia dice que no.
7. **Observado:** el oratorio guarda todo en `localStorage` del WebView y la foto en `filesDir/oratory/custom.jpg`. `BackupPreferences` solo lee tres DataStore y cinco SharedPreferences. La copia de Android está desactivada (correcto), así que nada de esto sobrevive a un cambio de teléfono.
8. **Evidencia:** `assets/oratory/oratory.js:59, 72` (`M.load(localStorage…)`, `M.save(localStorage…)`); `ui/screens/OratoryActivity.kt:49`; `data/backup/BackupPreferences.kt:24-25, 82-83`.
9. **Archivo y líneas:** las anteriores.
10. **Causa probable:** el oratorio es una escena web aislada (sin puente de datos, solo de voz).
11. **Solución:** como mínimo, decirlo en el resumen de la copia. Mejor: un mensaje `oratory-prefs` por el `WebMessageListener` existente que guarde el JSON de preferencias (sin la foto) en un DataStore incluido en `BackupPreferences`.
12. **Riesgo de regresión:** bajo o medio (migrar `localStorage` una vez).
13. **Esfuerzo:** M.
14. **Dependencias:** ninguna.
15. **Prueba de aceptación:** exportar → restaurar en una instalación limpia y comprobar que «Mis ambientes» aparece igual.

### PRIV-08 · Factor de trabajo de la copia cifrada
1. **ID:** PRIV-08
2. **Severidad:** P3
3. **Pantalla:** Ajustes → Copia de seguridad.
4. **Ruta:** Exportar copia con contraseña.
5. **Pasos:** exportar.
6. **Esperado:** PBKDF2-HMAC-SHA256 con al menos 600 000 iteraciones (OWASP Password Storage Cheat Sheet: «PBKDF2-HMAC-SHA256: 600,000 iterations», https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html).
7. **Observado:** `ITERATIONS = 310_000`. Lo demás es correcto: AES-GCM, sal de 16 B, IV de 12 B, cabecera como AAD, límite 210 000–1 000 000 al leer y contraseña borrada.
8. **Evidencia:** `data/backup/BackupCodec.kt:24, 99-100`.
9. **Archivo y líneas:** `data/backup/BackupCodec.kt:24`.
10. **Causa probable:** valor de la recomendación OWASP anterior.
11. **Solución:** exportar con 600 000. La lectura ya acepta hasta 1 000 000, así que las copias antiguas siguen abriéndose sin cambiar el formato. Ojo con el camino portátil (HMAC manual, API 24–25), que tardará el doble: medir en un teléfono lento.
12. **Riesgo de regresión:** bajo (exportar tarda más).
13. **Esfuerzo:** S.
14. **Dependencias:** medida en teléfono API 24–25.
15. **Prueba de aceptación:** `BackupCoreTest`: el archivo exportado lleva 600 000 en la cabecera y una copia de 310 000 se sigue importando.

### PRIV-09 · Cobertura de la protección de capturas
1. **ID:** PRIV-09
2. **Severidad:** P3
3. **Pantalla:** Estudio bíblico (notas), Coronilla por difuntos o intención, Recordatorios → Novena.
4. **Ruta:** Estudio → lección → Mis notas; Orar → coronilla → nombre o intención; Ajustes → Recordatorios → Novena.
5. **Pasos:** escribir texto personal y abrir Recientes o hacer una captura.
6. **Esperado:** decisión explícita de producto sobre qué texto personal se protege. Hoy se protegen el diario, el examen de conciencia, las tentaciones y la copia.
7. **Observado:** `SecureWindow` aparece en `SpiritualLifeScreen`, `ConfessionScreen`, `HabitsAndVirtuesScreen` y `BackupSheet`, pero no en `ScriptureStudyScreen` (`NotesField`), `ChapletUi` (`AnswerField`) ni `RemindersScreen` (`novena_name`).
8. **Evidencia:** `grep SecureWindow` (lista anterior); `ScriptureStudyScreen.kt:993`; `ChapletUi.kt:245`; `RemindersScreen.kt:536`.
9. **Archivo y líneas:** las anteriores.
10. **Causa probable:** la protección se añadió por pantalla y no por campo.
11. **Solución:** `SecureWindow(enabled = notesVisible)` en la nota de estudio y en la hoja de intención de la coronilla (el nombre de un difunto). La novena de recordatorios puede quedarse sin protección.
12. **Riesgo de regresión:** muy bajo.
13. **Esfuerzo:** S.
14. **Dependencias:** decisión del propietario.
15. **Prueba de aceptación:** con el patrón `windowSecure()` de `JournalTemptationInteractionTest`, `FLAG_SECURE` aparece con el campo visible y desaparece al salir.

### PERF-01 · Variante depurable en la distribución
1. **ID:** PERF-01
2. **Severidad:** P2
3. **Pantalla:** toda la app (arranque, navegación, voz).
4. **Ruta:** cualquiera.
5. **Pasos:** comparar la APK A (actual) con la B de F3 en el mismo teléfono (`guion-telefono.md`).
6. **Esperado:** distribuir no depurable, con el perfil de bibliotecas de `assets/dexopt` que AGP añade en modo release.
7. **Observado:** F3 midió tamaños en CI: APK 166,9 → 146,5 MB (−12,2 %), DEX 80,2 → 59,2 MB (−26,1 %), 17 → 5 DEX. La documentación oficial dice que las apps depurables «incur significant and varied performance degradation» (https://developer.android.com/guide/topics/manifest/profileable-element). **Las cifras de tiempo en teléfono siguen pendientes** (F3, matriz F4b).
8. **Evidencia:** `docs/projects/rendimiento/informes/F3.md:66-75, 187-189`; `ESTADO.md` (F3 «D/E solo plan», teléfono pendiente). 2.7.x sigue usando A (`tools/hermes-preview.gradle`).
9. **Archivo y líneas:** `tools/hermes-preview.gradle:19-23`.
10. **Causa probable:** la del PRIV-01.
11. **Solución:** la del PRIV-01 (candidato B). C (R8) puede esperar a su prueba en teléfono.
12. **Riesgo de regresión:** bajo (F3 hizo una prueba de humo de B en emulador).
13. **Esfuerzo:** S.
14. **Dependencias:** PRIV-01.
15. **Prueba de aceptación:** `am start -W` con arranque en frío, 5 repeticiones A frente a B en el teléfono del propietario; B no es peor en `TotalTime` ni en `c1.start.content`.

### PERF-02 · Cuatro ABI en la APK de teléfono
1. **ID:** PERF-02
2. **Severidad:** P2 (descarga de unos 167 MB en cada actualización interna).
3. **Pantalla:** instalación y actualización.
4. **Ruta:** Explorar → Ajustes → Actualizaciones.
5. **Pasos:** descargar 2.7.x.
6. **Esperado:** la APK de teléfono solo con `arm64-v8a` y `armeabi-v7a`; x86/x86_64 solo en las compilaciones de laboratorio o emulador.
7. **Observado:** `lib/` = 106 756 276 B sin comprimir para cuatro ABI (F3). `jniLibs` propios: 0,78–1,05 MB por ABI (`libcatholic_phonemize.so`). **Cálculo:** (106,76 − 3,84) / 4 ≈ 25,7 MB de Sherpa/ONNX por ABI, suponiendo un reparto igual, así que quitar dos ABI ahorraría unos 50 MB sin comprimir. Lo comprimido dentro de la APK (`useLegacyPackaging = true`) **no está medido** (estimación: decenas de MB).
8. **Evidencia:** `informes/F3.md:74, 97-98`; `app/build.gradle.kts:59` (`useLegacyPackaging`), sin `abiFilters`; `ls -la app/src/main/jniLibs/*`.
9. **Archivo y líneas:** `app/build.gradle.kts:57-60` o `tools/hermes-preview.gradle` (mejor aquí, para no tocar la compilación base).
10. **Causa probable:** el AAR de Sherpa trae las cuatro ABI y no se filtra.
11. **Solución:** en `hermes-preview.gradle`, `defaultConfig.ndk.abiFilters 'arm64-v8a','armeabi-v7a'` (y la misma lista para `jniLibs`). El laboratorio y la CI con emulador x86_64 lo dejan sin filtro.
12. **Riesgo de regresión:** medio. Un teléfono x86 (muy raro) dejaría de instalar la app. Verificar que el fonemizador ejecutable se sigue extrayendo (depende de `useLegacyPackaging`).
13. **Esfuerzo:** S.
14. **Dependencias:** decisión del propietario sobre los emuladores.
15. **Prueba de aceptación:** `unzip -l` de la APK publicada sin `lib/x86*`; síntesis Piper correcta en el teléfono arm64.

### PERF-03 · Recarga del modelo Piper con dos paquetes en diálogo
1. **ID:** PERF-03
2. **Severidad:** P2 (pausas audibles largas en V/R mientras no hay caché). Resultado PARTIAL / HARDWARE REQUIRED.
3. **Pantalla:** Rosario, coronillas y diálogos V/R con voces sin conexión.
4. **Ruta:** Ajustes → Voces → instalar dos voces EN (o PT) → Rosario → Escuchar.
5. **Pasos:** rezar la primera decena en inglés o portugués con dos paquetes instalados.
6. **Esperado:** cambio de voz sin recargar el modelo.
7. **Observado (inspección estática):** `PiperNativeSynthesis` guarda **un** motor. `engineFor` libera el modelo si cambia el paquete. Las voces EN (LJ Speech, Cori, Norman, John) y PT (Miro, Dii, Cadu, Tugão) tienen un locutor cada una, así que `choosePiperSpeakers` toma la respuesta de **otro** paquete y cada V→R→V carga un ONNX de 63–77 MB. F1C prepara el fragmento siguiente, pero esa preparación también recarga. La caché F1B evita la síntesis desde la segunda vez solo en las fórmulas admitidas. El plan (`01-voces.md:29`) dejó el segundo motor para cuando hubiera medidas en teléfono, y no las hay.
8. **Evidencia:** `data/audio/PiperNativeSynthesis.kt:20-24, 51-58`; `data/audio/PiperVoicePack.kt` (géneros por paquete); `PiperVoicePack.kt:145-161` (`choosePiperSpeakers`); `informes/F1A.md:80-83`.
9. **Archivo y líneas:** `PiperNativeSynthesis.kt:51-80`.
10. **Causa probable:** la regla de un solo modelo protege la memoria.
11. **Solución:** medir primero (`c1.piper.model` y `c1.n.model.release` por decena en el teléfono). Si la carga pasa de unos 300 ms, mantener **dos** motores LRU con liberación ante `onTrimMemory`, como prevé el plan. Para el pedido de 6 voces por idioma, preferir paquetes con varios locutores (como Sharvard) para que V/R comparta modelo.
12. **Riesgo de regresión:** medio (memoria nativa del proceso `:piper`).
13. **Esfuerzo:** M.
14. **Dependencias:** teléfono; el pedido de voces nuevas del propietario.
15. **Prueba de aceptación:** traza Perfetto de una decena EN con dos paquetes: `c1.n.model.release` ≤ 1 y sin huecos de más de 1 s entre V y R.

### PERF-04 · Recreación costosa de MainActivity
1. **ID:** PERF-04
2. **Severidad:** P3. PARTIAL (sin medida).
3. **Pantalla:** toda la app.
4. **Ruta:** girar; cambiar el tema del sistema; volver tras cambiar el tamaño de letra del sistema.
5. **Pasos:** girar en Inicio.
6. **Esperado:** reutilizar el repositorio y el motor de voz.
7. **Observado:** cada recreación construye otro `CatholicDataRepository` (clase de datos `DevotionsAndHistoryData` ya cargada, nueva carga diaria en E/S, nueva consulta del santo por red), otro `TextToSpeech` con su enlace, otro `ToneGenerator` y otro `BackupService`, y vuelve a pasar por `finishStartup` (recuperación de copia, siembra y reprogramación de avisos).
8. **Evidencia:** `MainActivity.kt:52-62, 72-115, 165-169`; `CatholicDataRepository.kt:438-483`.
9. **Archivo y líneas:** `MainActivity.kt:43-62`.
10. **Causa probable:** la del PRIV-02.
11. **Solución:** la del PRIV-02 (retener en un ViewModel o con `onRetainNonConfigurationInstance`).
12. **Riesgo de regresión:** medio.
13. **Esfuerzo:** M.
14. **Dependencias:** PRIV-02.
15. **Prueba de aceptación:** `StartupTrace.calls(REPOSITORY) == 1` tras `scenario.recreate()`.

### PERF-05 · Biblia completa en memoria
1. **ID:** PERF-05
2. **Severidad:** P3. PARTIAL (estimación).
3. **Pantalla:** Inicio (lecturas del día), Misa y estudio.
4. **Ruta:** arranque (la carga diaria resuelve las citas con `bundledScriptureResolver`).
5. **Pasos:** abrir la app con idioma ES.
6. **Esperado:** cargar solo el libro o el capítulo citado.
7. **Observado:** `root(language)` lee `bible/bible_<idioma>.json` entero con `readText()` y lo retiene en `bundledRoots` mientras vive el proveedor. **Cálculo** sobre los assets: ES 35 818 versículos y 4 435 765 caracteres; EN 35 746 y 4 609 169; PT 35 816 y 4 395 330. Con cadenas UTF-16 serían unos 9 MB por idioma retenidos (más cabeceras), y con `fallbackToEnglish` hasta dos idiomas. El pico transitorio al analizar es de unos 2–3 veces el texto. **Sin medir** (requiere un volcado de memoria).
8. **Evidencia:** `data/repository/BibleTextProvider.kt:50-67, 91-115`; `CatholicDataRepository.kt:93-105`.
9. **Archivo y líneas:** `BibleTextProvider.kt:50-67`.
10. **Causa probable:** simplicidad; la caché por idioma evita volver a analizar.
11. **Solución:** dividir el asset por libro (como ya hace `assets/bibles/<edición>/`) y usar una LRU de 4–8 libros, o leer con `JsonReader` en streaming hasta el libro pedido.
12. **Riesgo de regresión:** medio (resolución de lecturas: hay pruebas de referencias).
13. **Esfuerzo:** M.
14. **Dependencias:** ninguna.
15. **Prueba de aceptación:** volcado de memoria tras el arranque: menos de 2 MB retenidos por `BibleTextProvider`, y las pruebas de lecturas siguen en verde.

### PERF-06 · Cachés de bitmaps sin liberar ante presión de memoria
1. **ID:** PERF-06
2. **Severidad:** P3. PARTIAL.
3. **Pantalla:** cabeceras, santos, créditos y doctrina.
4. **Ruta:** navegar por varias secciones y entrar en Mi oratorio (WebView en el mismo proceso de la app).
5. **Pasos:** usar la app en un teléfono de 3–4 GB y pasar a segundo plano.
6. **Esperado:** soltar las cachés con `onTrimMemory` (`TRIM_MEMORY_RUNNING_LOW` / `BACKGROUND`).
7. **Observado:** `HeroCache` (24 MiB), la de `DoctrineParts` (8 MiB) y `thumbCache` (4 MiB) están acotadas (bien), pero solo se vacían en pruebas (`HeroCache.clear()`). Solo `PiperNarrator` atiende `onTrimMemory`.
8. **Evidencia:** `ui/design/LumenFoundation.kt:466-469, 626-636`; `ui/screens/DoctrineParts.kt:200-201`; `ui/components/ImageCredits.kt:255-256`; `data/audio/PiperNarrator.kt:327-331`.
9. **Archivo y líneas:** las anteriores.
10. **Causa probable:** no se consideró.
11. **Solución:** registrar un `ComponentCallbacks2` en `SanctaFidesApplication` que llame a `trimToSize(max/2)` con `RUNNING_LOW` y a `evictAll()` con `TRIM_MEMORY_BACKGROUND` o superior.
12. **Riesgo de regresión:** bajo (volver a decodificar al regresar).
13. **Esfuerzo:** S.
14. **Dependencias:** ninguna.
15. **Prueba de aceptación:** Robolectric: `application.onTrimMemory(TRIM_MEMORY_BACKGROUND)` deja `HeroCache` vacía.

### PERF-07 · Coste gráfico de la vela de Mi oratorio
1. **ID:** PERF-07
2. **Severidad:** P3. HARDWARE REQUIRED.
3. **Pantalla:** Mi oratorio.
4. **Ruta:** Mi camino → Mi oratorio con la vela encendida.
5. **Pasos:** dejar la vela encendida 10 minutos con el fondo difuminado.
6. **Esperado:** consumo de CPU, GPU y batería moderado; la animación se para en segundo plano.
7. **Observado (estático):** bien resuelto: límite de 30 fps, parada con `document.hidden`, `pauseOratory` en `onPause` y humo de 5,2 s como máximo. Coste: `#wax`, `#fire` y `#smoke` de 760×1140 → **cálculo** 3 × 760 × 1140 × 4 B ≈ 10,4 MB de búferes de lienzo. Cada fotograma de la llama hace `putImageData` de 208×304 (subida de textura), gradientes radiales de hasta 378 px de radio con `lighter` y dos `drawImage` con `shadowBlur` 15 y 7. El fondo lleva `filter: blur()` sobre una capa a pantalla completa. Detección de soplido: FFT de 4096 cada 50 ms → **cálculo** unos 20 × 4096·log2(4096) ≈ 1 M operaciones/s, despreciable. Ningún valor medido en Android (F2D solo midió memoria de audio en Chromium de escritorio).
8. **Evidencia:** `assets/oratory/index.html:122`; `assets/oratory/oratory.js:179-250, 252-255, 543-566, 616`; `assets/oratory/backdrops.js:48`; `informes/F2D.md`.
9. **Archivo y líneas:** `oratory.js:181-249`.
10. **Causa probable:** lienzos a 2× pensados para pantallas densas.
11. **Solución:** medir con `dumpsys gfxinfo` y la batería. Si hace falta, ajustar el tamaño de los lienzos a `devicePixelRatio × tamaño CSS` real y sustituir `shadowBlur` por un halo pre-renderizado en un lienzo fuera de pantalla.
12. **Riesgo de regresión:** medio (aspecto de la llama: requiere capturas).
13. **Esfuerzo:** M.
14. **Dependencias:** teléfono.
15. **Prueba de aceptación:** en el teléfono, p90 del tiempo de fotograma por debajo de 33 ms y menos del 10 % de CPU de la app con la vela encendida.

## Comprobaciones

| Área | Comprobación | Método | Resultado | Evidencia |
|---|---|---|---|---|
| Datos | Editar una entrada conserva id, fecha (`timestamp`), «Concedida» y notas | inspección estática + prueba existente | PASS | `SpiritualLifeScreen.kt:461-463`; `correctingAnEntryKeepsItsIdDateAndMark` |
| Datos | Intención concedida: «Concedida» solo en intenciones o si ya estaba marcada | inspección estática | PASS | `SpiritualLifeScreen.kt:194-198` |
| Datos | Borrador del diario: solo en memoria de sesión, fuera del estado guardado y de la copia; aviso de que se pierde si la app se cierra | inspección estática + prueba existente | PASS | `JournalDraftHolder`, `SpiritualLifeScreen.kt:480-484` |
| Datos | Confirmación al eliminar una entrada del diario y al terminar una novena | inspección estática | PASS | `SpiritualLifeScreen.kt:503-516`; `PrayersAndNovenasScreen.kt:2844-2866` |
| Datos | Descartar una corrección del diario | inspección estática | FAIL | PRIV-04 |
| Datos | Escrituras del diario y de las victorias ante un error de E/S | inspección estática | FAIL | PRIV-03 |
| Datos | Novenas en curso: días en tabla propia, transacciones (`setNovenaDay`, `finishNovena`, importación con marcador) | inspección estática | PASS | `SanctaFidesDao.kt:71-122` |
| Datos | Victorias y caídas: contadores separados; el widget solo muestra victorias | inspección estática | PASS | `TemptationStore.kt:50-57`; `TemptationsWidget.kt:19` |
| Actualización | Room: versión 5, migraciones 3→4 y 4→5, **sin `fallbackToDestructiveMigration`** | inspección estática | PASS | `SanctaFidesDatabase.kt:26, 37-75` |
| Actualización | Columnas de las 13 entidades iguales al esquema exportado 5.json | cálculo (script de comparación) | PASS | `app/schemas/.../5.json`, `Entities.kt` |
| Actualización | 2.7.1 → 2.7.2: sin cambios en entidades, DAO, DataStore ni claves; solo `versionCode` 100→101 y la clave de un elemento perezoso | inspección estática (`git diff e14a92c bb112e6`) | PASS | `tools/hermes-preview.gradle:5-6`; `MyPathScreen.kt` (`my_path_oratory`) |
| Actualización | Comprobación de la huella de firma B634B6B8 antes de empaquetar | inspección estática | PASS | `tools/hermes-preview.gradle:32-45` |
| Actualización | Huella SHA-256 y tamaño de 2.7.2 en `dist/README.md` (las versiones anteriores los tienen) | inspección estática | PARTIAL | `dist/README.md`, sección 2.7.2 sin línea SHA-256 |
| Actualización | Actualizador interno: SHA-256, paquete, versión y certificado verificados antes de `PackageInstaller` | inspección estática | PASS | `AppUpdater.kt:62-64, 359-366, 421-433, 466-529` |
| Avisos | PendingIntent único por aviso (`id.hashCode()`), `FLAG_UPDATE_CURRENT`, reprogramación idempotente, sin WorkManager | inspección estática | PASS | `ReminderScheduler.kt:117-123, 169-190, 224-244` |
| Avisos | Reprogramación al arrancar, cambiar la hora o la zona, actualizar el paquete, cambiar el idioma o el permiso de alarmas exactas | inspección estática | PASS | `AndroidManifest.xml` (`ReminderBootReceiver`); `ReminderScheduler.kt:331-346` |
| Avisos | Notificaciones de avisos y novena: `VISIBILITY_PRIVATE` con versión pública; recordatorios con texto de catálogo | inspección estática | PASS | `NoticeScheduler.kt:184-185`; `MercyNovenaInvitation.kt:181-182` |
| Avisos | Aviso intrusivo sobre la pantalla de bloqueo: «Ir a la oración» pide desbloquear antes | inspección estática | PASS | `PrayerAlertActivity.kt:160-183` |
| Widgets | Sin texto personal en RemoteViews (tentaciones: solo victorias); la configuración del reloj valida el proveedor | inspección estática | PASS | `TemptationsWidget.kt:19-67`; `ClockWidgetSetupActivity.kt:59-69` |
| Copia | `allowBackup=false`, `fullBackupContent` y `dataExtractionRules` excluyen todos los dominios en la nube y entre dispositivos (necesario en Android 12+) | inspección estática + fuente externa | PASS | `res/xml/backup_rules.xml`, `data_extraction_rules.xml`; https://developer.android.com/about/versions/12/behavior-changes-12 |
| Copia | Copia propia: AES-GCM, PBKDF2, cabecera como AAD, límites de tamaño e iteraciones, contraseña borrada, diario de restauración en `noBackupFilesDir` | inspección estática | PASS (factor: PRIV-08) | `BackupCodec.kt`, `BackupService.kt:32, 95-121` |
| Copia | Cobertura: diario, novenas, días, versículos, estadísticas, hábitos, registros, tentaciones, estudio, ajustes, marcadores, planes, días extra de novena | inspección estática | PASS (excepto Mi oratorio, PRIV-07) | `BackupModels.kt:6-20`; `BackupPreferences.kt:24`; `BackupService.kt:62` |
| Componentes | Exportados: solo el lanzador, los widgets (`APPWIDGET_UPDATE`) y la configuración del reloj; servicios y receptores internos con `exported=false` | inspección estática | PASS | `AndroidManifest.xml` |
| Componentes | FileProvider limitado a `cache/error-reports/` | inspección estática | PASS | `res/xml/error_report_paths.xml` |
| Registros | `AppLog`: eventos fijos, solo nombres de clase y método, sin mensajes; dos archivos de 256 KiB; el registro de cierres usa el mismo formato | inspección estática | PASS | `AppLog.kt:96-120, 123-150, 180-196` |
| Registros | `Log.w` solo en catálogos empaquetados (nombre del asset y mensaje del parser); nada del diario, la confesión ni las intenciones | inspección estática (`grep Log.`) | PASS | `PrayerDetailsCatalog.kt:79` y similares |
| Registros | Instrumentación `NarrationTrace` / `StartupTrace` sin texto, disco ni logcat | inspección estática | PASS | `informes/F4a.md` (API) y código |
| Red | Sin SDK de analítica, anuncios ni Firebase; `logging-interceptor` declarado pero sin usar | inspección estática | PASS | `app/build.gradle.kts:96-150`; sin uso de `HttpLoggingInterceptor` |
| Red | Datos personales en peticiones: solo la ubicación en Parroquias y Reloj | inspección estática | PARTIAL (PRIV-06) | `ParishDirectory.kt:173`; `ParishFinder.kt:99` |
| Capturas | `FLAG_SECURE` en el diario y su compositor, la confesión, las tentaciones y sus hojas, y la copia; recuento de usuarios por ventana | inspección estática + prueba existente | PASS | `SecureWindow.kt`; `JournalTemptationInteractionTest.windowSecure` |
| Capturas | Otros textos personales (estudio, coronilla, novena en recordatorios) | inspección estática | PARTIAL (PRIV-09) | — |
| Audio | Foco de audio, pérdida transitoria y `BECOMING_NOISY` en la narración | inspección estática | PASS | `LiturgicalTtsManager.kt:279-333` |
| Audio | Rotación con voz fuera del Rosario | inspección estática | FAIL | PRIV-02 |
| Audio | Caché de audio generado solo para fórmulas públicas; el resto es efímero y se borra | inspección estática | PASS | `NarrationAudioCache.kt` (cabecera) |
| Oratorio | Amplificador de voz: ningún archivo, registro ni red; muestras en un `ShortArray` que se pone a cero; para al desconectar o con `BECOMING_NOISY`; receptor dado de baja | inspección estática (nivel alto) | PASS | `OratoryVoice.kt:17-173` |
| Oratorio | WebView: `allowFileAccess`/`ContentAccess` desactivados, `blockNetworkLoads`, origen propio, micrófono solo para el origen de la escena, `WebMessageListener` limitado a `https://oratory.invalid` | inspección estática | PASS | `OratoryActivity.kt:109-200` |
| Oratorio | Foto propia: se vuelve a codificar a JPEG (sin EXIF ni GPS), máx. 2048 px, decodificación fuera del hilo principal | inspección estática | PASS | `OratoryActivity.kt:236-310` |
| Oratorio | FFT de 4096 cada 50 ms con la detección de soplido activada | cálculo | PASS (coste despreciable) | `oratory.js:543-566` |
| Arranque | `Application.onCreate`: 14 `install()` que solo guardan `AssetManager` (lectura diferida) | inspección estática | PASS | `SanctaFidesApplication.kt`; `NovenaCatalog.kt:42` |
| Arranque | Sin `runBlocking` en `src/main` | inspección estática | PASS | `grep runBlocking` sin resultados |
| Arranque | `MainActivity` y `Application` sin cambios desde 2.6.16 (F2A medido en CI); widgets y avisos fuera del hilo principal y agrupados | inspección estática | PASS (sin regresión en el código) | `git diff 556cd90 bb112e6`; `informes/F2A.md` |
| Arranque | Tiempo de arranque frío y caliente en teléfono | — | HARDWARE REQUIRED | `ESTADO.md`, matriz F4b: «pendiente» |
| Navegación | Catálogos con caché acotada (novenas, 8 MiB LRU) y análisis en E/S | inspección estática | PASS | `NovenaCatalog.kt:53-56`; `ConfessionScreen.kt:58-62` |
| Listas | 38 llamadas a `items`/`itemsIndexed`: todas con `key` salvo el selector-rueda de horas (índice, aceptable) | inspección estática | PASS | `grep items(` en `ui/` |
| Memoria | Cachés de bitmaps acotadas por bytes (24 + 8 + 4 MiB) | inspección estática | PASS (liberación: PERF-06) | `LumenFoundation.kt:467`… |
| Memoria | Biblia completa retenida | cálculo | PARTIAL (PERF-05) | — |
| Voz | Modelos de 63–77 MB con SHA-256 fijado; un solo motor en `:piper`; 2 hilos | inspección estática | PASS / PARTIAL (PERF-03) | `PiperVoicePack.kt`; `PiperNativeSynthesis.kt` |
| Voz | Latencia hasta el primer sonido, carga del modelo, memoria de `:piper` | — | HARDWARE REQUIRED | matriz F4b (todo «pendiente») |
| Tamaño | APK 2.7.1: 167 286 842 B; 2.7: 167 267 824 B; F3-A (2.6.15+): 166 895 136 B → +0,39 MB en 2.7.x | cálculo (`dist/README.md`, F3) | PASS (sin regresión notable) | `dist/README.md`; `informes/F3.md:68` |
| Tamaño | `lib/` de 106,8 MB con cuatro ABI | fuente interna (F3) | FAIL (PERF-02) | — |
| Accesibilidad, idioma, día/noche | Fuera del alcance de esta área; cubiertos por otros especialistas | — | BLOCKED (fuera del alcance) | — |
| Reanudar | Sesión de oración sin terminar persistida (`unfinished_prayer_session`); diario por diseño solo en sesión | inspección estática | PASS | `RosarySessionStore.kt:10` |

## PROPUESTA DE PRUEBA: JournalEditDiscardTest

```kotlin
package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertTextContains
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.JournalEntryEntity
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.SpiritualFocus
import com.example.ui.screens.SpiritualLifeScreen
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** PRIV-04: Back while correcting an entry asks before throwing the correction away. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class JournalEditDiscardTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private var database: SanctaFidesDatabase? = null
    private var repository: CatholicDataRepository? = null
    private var narration: LiturgicalTtsManager? = null

    @After fun close() { narration?.release(); repository?.close(); database?.close() }

    private fun tag(t: String) = compose.onNodeWithTag(t, useUnmergedTree = true)
    private fun exists(t: String) = compose.onAllNodesWithTag(t, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test fun backWhileCorrectingAsksAndKeepsTheCorrection() {
        val repo = CatholicDataRepository(context).apply { setLanguage(AppLanguage.ES); repository = this }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        val id = runBlocking { db.dao().insertJournalEntry(JournalEntryEntity(title = "Fictitious title", category = "Intención", content = "Fictitious body")) }
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    SpiritualLifeScreen(repo, db.dao(), tts, AppLanguage.ES, focus = SpiritualFocus.JOURNAL)
                }
            }
        }
        compose.waitUntil(10_000) { exists("journal_edit_$id") }
        tag("journal_edit_$id").performClick()
        compose.waitUntil(10_000) { exists("journal_title_field") }
        tag("journal_title_field").performTextClearance()
        tag("journal_title_field").performTextInput("Fictitious corrected title")

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        // Expected after the fix: a question appears and the typed correction is still there.
        compose.waitUntil(5_000) { exists("journal_edit_leave_dialog") }
        tag("journal_edit_leave_dialog_dismiss").performClick()
        tag("journal_title_field").assertTextContains("Fictitious corrected title")
        // Nothing was written meanwhile.
        assert(runBlocking { db.dao().getAllJournalEntries().first().single().title } == "Fictitious title")
    }
}
```

## PROPUESTA DE PRUEBA: JournalWriteFailureTest

```kotlin
package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.JournalEntryEntity
import com.example.data.local.SanctaFidesDao
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.SpiritualFocus
import com.example.ui.screens.SpiritualLifeScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** PRIV-03: a failed save of a new entry is reported and keeps the draft instead of closing the app. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class JournalWriteFailureTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private var database: SanctaFidesDatabase? = null
    private var repository: CatholicDataRepository? = null
    private var narration: LiturgicalTtsManager? = null

    private class FailingInsertDao(private val delegate: SanctaFidesDao) : SanctaFidesDao by delegate {
        override suspend fun insertJournalEntry(entry: JournalEntryEntity): Long = throw java.io.IOException("Fictitious write failure")
    }

    @After fun close() { narration?.release(); repository?.close(); database?.close() }

    private fun tag(t: String) = compose.onNodeWithTag(t, useUnmergedTree = true)
    private fun exists(t: String) = compose.onAllNodesWithTag(t, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test fun aFailedSaveIsVisibleAndTheDraftStays() {
        val repo = CatholicDataRepository(context).apply { setLanguage(AppLanguage.EN); repository = this }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    SpiritualLifeScreen(repo, FailingInsertDao(db.dao()), tts, AppLanguage.EN, focus = SpiritualFocus.JOURNAL)
                }
            }
        }
        compose.waitUntil(10_000) { exists("add_journal_entry_fab") }
        tag("add_journal_entry_fab").performClick()
        tag("journal_title_field").performTextInput("Fictitious unsaved title")
        // Today the exception escapes rememberCoroutineScope and fails the test as an uncaught error.
        tag("journal_save_button").performClick()
        compose.waitUntil(10_000) { exists("journal_save_error") }
        tag("journal_title_field").assertTextContains("Fictitious unsaved title")
    }
}
```

## Conocimiento para la memoria (sin datos personales)

- El proyecto de rendimiento (F1–F4) está completo en código y CI, pero sin ninguna medida en teléfono ni hoja de
  escucha (`docs/projects/rendimiento/validacion/matriz.md`). Los candidatos B y C de F3 no se han adoptado.
