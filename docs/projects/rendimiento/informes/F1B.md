# Informe de F1B · Caché de audio generado

## Identidad

- **Responsable, rama y fecha.** Agente F1B, rama `ext/perf-cache`, 18 de diciembre de 2026.
- **SHA de referencia.** `f40dc4a6f80629581de02c6dfcec905a69b590ba` (integración: base 2.6.15 + plan + CI + F4a).
- **SHA del código ensayado.** `2221721222923e4e5035fb8d4e78b7a78d2a1579` (CI 50214037371, verde).
- **Dependencias.** Ninguna sobre F1A. Trabajo solo en archivos nuevos y en `ci/pruebas.txt`.
  La caché **no está conectada** al gestor ni a la reproducción: la conducta de la app no cambia.
  La conexión corresponde a F1C sobre F1A + F1B aceptados.
- **Hipótesis.** Una caché aislada, con admisión explícita y clave completa, reduce el caso
  cuantitativo del plan a 6 síntesis y 124 reutilizaciones, y a 0 en la segunda pasada, sin
  persistir nada personal ni servir audio parcial. Quedaría refutada si una prueba mostrara
  claves compartidas entre ajustes distintos, una entrada de texto privado, un archivo parcial
  servido o un recuento distinto de 6/124/0.
- **Alcance.** Clase de almacén, identidad, catálogo de fórmulas, contrato para F1C/F1D y
  pruebas JVM/Robolectric. Sin teléfono ni escucha.

### Archivos

| Archivo | Cambio |
|---|---|
| `app/src/main/java/com/example/data/audio/NarrationAudioIdentity.kt` | Nuevo. `NarrationRole`, `NarrationFormula`, `PiperSynthesisProfile`, `NarrationAudioIdentity` |
| `app/src/main/java/com/example/data/audio/NarrationAudioCache.kt` | Nuevo. `NarrationAudio` (préstamo), `NarrationAudioCache`, `NarrationAudioException` |
| `app/src/main/java/com/example/ui/screens/NarrationFormulaCatalog.kt` | Nuevo. Catálogo derivado de `buildRosaryGuide` y `buildMercyGuide` |
| `app/src/test/java/com/example/NarrationAudioTestSupport.kt` | Nuevo. Datos ficticios y productor de prueba |
| `app/src/test/java/com/example/NarrationAudioIdentityTest.kt` | Nuevo (7 pruebas) |
| `app/src/test/java/com/example/NarrationFormulaCatalogTest.kt` | Nuevo (6 pruebas) |
| `app/src/test/java/com/example/NarrationAudioCacheTest.kt` | Nuevo (16 pruebas) |
| `app/src/test/java/com/example/NarrationAudioCacheRosaryTest.kt` | Nuevo (2 pruebas, caso cuantitativo) |
| `app/src/test/java/com/example/PiperSynthesisProfileTest.kt` | Nuevo (2 pruebas, Robolectric por org.json) |
| `docs/projects/rendimiento/ci/pruebas.txt` | **Compartido**: añade las 5 clases nuevas, conserva las de F4a |

Ningún archivo de F1A (`LiturgicalTtsManager`, `PiperNarrator`, `PiperTtsService`,
`PiperNativeSynthesis`, `PiperVoiceStore`) ni `RosaryScreen.kt` se ha modificado: solo se leen.

### Decisiones deliberadas

- **Catálogo sin copias.** Las mitades salen de las mismas funciones que lee la pantalla:
  para Padrenuestro, Avemaría y Gloria, los pasos de `buildRosaryGuide` cuyas dos mitades unidas
  son exactamente `commonPrayerText` (la regla del recuento de F4a); para la Coronilla, los pasos
  de `buildMercyGuide` por estructura (primer paso de cada decena, las diez repeticiones, las tres
  de la medalla). Cada fórmula solo entra si su fuente da exactamente un par no vacío; si algo
  cambia de forma, queda fuera y no se guarda nada (falla cerrado). Un cambio de redacción cambia
  el texto y, con él, la clave.
- **Identificadores estables**: `common.our_father`, `common.hail_mary`, `common.glory_be`,
  `mercy.eternal_father`, `mercy.sorrowful_passion`, `mercy.holy_god`. El Padrenuestro y el
  Avemaría de la Coronilla son los mismos textos que los del Rosario y comparten id.
- **La admisión la decide la caché, no quien llama.** `obtain` compara carácter a carácter el
  texto de la identidad con el del catálogo para esa fórmula, papel e idioma. Cualquier otra cosa
  va al camino efímero.
- **Sin segundo intento ante un fallo del productor** (servicio muerto, tiempo agotado): se
  propaga al momento para que F1C pase a la voz Android como hoy, sin esperar dos veces hasta 30 s.
  Solo un resultado corrupto (cabecera, tamaño, frecuencia o longitud inválidos) se regenera una vez.
- **Nombre de archivo** `<paquete>-<clave>-<nonce>.wav`: el paquete permite borrar el audio de un
  paquete retirado; el nonce hace inmutable cada archivo, de modo que borrar mientras suena y
  regenerar la misma clave nunca pisan el archivo prestado.
- **Huellas del modelo.** Se usan las constantes fijadas en `PiperVoicePack.modelSha256` y
  `configSha256`, que ya se verificaron al instalar (lo atestigua `verificationMarker`). Al rezar no
  se calcula ninguna huella del modelo; `PiperSynthesisProfile.load` lee una vez por paquete y proceso
  el `model.json` (5–7 KB), comprueba su SHA-256 contra la constante y obtiene escalas, voz eSpeak y
  frecuencia con el mismo `PiperModelDefinition.read` que usa `:piper`.
- **Aplazado**: oraciones de una sola voz estáticas (señal de la cruz, Fátima, «Oh Sangre y Agua»),
  coronillas del catálogo y variantes de toma. El plan pide empezar solo por las fórmulas.

## Contrato

### Identidad (`NarrationAudioIdentity.piper`)

Clave = SHA-256 de una descripción con esquema `c1.narration.audio/1`, campos en orden fijo y cada
valor con prefijo de longitud en bytes (`nombre=longitud:valor\n`), así que ningún texto puede
imitar otro campo. Campos: fórmula, papel V/R, idioma, variante (`es_ES`, `es_MX`, `pt_BR`…),
**texto exacto** (sin recortar ni normalizar tildes, espacios o saltos), paquete, modelo,
`modelSha256`, `configSha256`, locutor, velocidad efectiva (bits del `Float`), voz eSpeak,
`noiseScale`, `noiseScaleW`, `lengthScale`, `silenceScale` (0,65), frecuencia, fonemizador
(`piper-phonemizer-1.6.1`), motor (`sherpa-onnx-2.0.3/vits/prepared-1`), formato y toma (siempre 0).
Una prueba comprueba contra el código fuente que `silenceScale`, la versión del fonemizador y la de
Sherpa siguen siendo las registradas, y que las escalas se pasan desde la definición del modelo.
`toString()` no muestra ni texto ni clave. Solo se construye desde un `PiperSpeaker`: la voz Android
no puede tener identidad.

### Para F1C: obtener o preparar

```kotlin
val cache = NarrationAudioCache.get(context)            // único propietario del proceso de la app
val profile = PiperSynthesisProfile.load(speaker.pack, PiperVoiceStore.directory(context, speaker.pack))
val formula = NarrationFormulaCatalog.match(step.leader, step.response, lang)   // solo Rosario y Coronilla de la Divina Misericordia
val audio = if (formula != null && profile != null && text == mitadCompleta) {
    val id = NarrationAudioIdentity.piper(formula, role, lang, text, speaker, speedMultiplier, profile)
    cache.obtain(id) { file -> PiperNarrator.synthesize(context, id.speaker, id.text, id.speed, file) }
} else {
    cache.ephemeral { file -> PiperNarrator.synthesize(context, speaker, text, speedMultiplier, file) }
}
audio.use { piperPlayer.play(it.file) }                 // se libera también al cancelar
```

- `obtain` y `ephemeral` son `suspend`, pueden llamarse desde `Main.immediate`: todo acceso a disco
  va a `Dispatchers.IO`. El productor se ejecuta en la corrutina de quien llama, sin ningún bloqueo
  de la caché, y debe devolver solo con el archivo completo y su descriptor cerrado (así lo hace
  `PiperNarrator.synthesize`). El archivo que recibe ya existe vacío (`PiperNarrator` abre sin
  `MODE_CREATE`).
- Devuelve `NarrationAudio` (`Closeable`) con `file` y `origin` (`REUSED`, `STORED`, `EPHEMERAL`).
  Un acierto no carga ONNX ni conecta con `:piper`: F1C puede saltarse la conexión si el origen es
  `REUSED`.
- Errores: la excepción del productor sin cambios, o `NarrationAudioException` si el resultado sale
  corrupto dos veces. En ambos casos F1C conserva la alternativa Android actual.
- `ephemeral` sustituye a `File.createTempFile("piper-", …, cacheDir)`: deja el archivo en el
  directorio propio, lo borra al cerrar y, si el proceso muere, al siguiente arranque.
- Trazas: `Span.CACHE` en cada consulta y publicación; `Count.CACHE_HITS` y `Count.CACHE_MISSES`
  solo para textos admitidos.

### Para F1A

- `cache.invalidate()` al instalar, reparar, retirar o reinstalar: sube la generación y olvida
  los perfiles leídos. No suspende, es barato y puede llamarse dentro de `PiperNarrator.remove { }`.
- `cache.forget(pack)` (suspendida, en IO) tras retirar un paquete: borra su audio guardado.

### Para F1D: tamaño y borrado

- `usage()`: bytes y número de archivos guardados, archivos prestados y bytes pendientes de borrar.
- `clear()`: sube la generación, borra ya todo lo guardado que no esté prestado y saca del índice
  lo prestado, que se borra en cuanto se cierra su préstamo (devuelve `Cleared(deletedBytes,
  deferredFiles)`). Si el proceso muere antes, un marcador `.del` hace que se borre al arrancar.
  Nunca toca paquetes de voz, progreso, ajustes ni archivos de otros subsistemas.
- `enabled = false` desactiva la reutilización y el guardado al instante (todo pasa a efímero) sin
  reinstalar ni borrar.

### Orden de bloqueos

`lock` es un monitor que solo protege el índice y el renombrado/borrado de archivos del directorio
propio; nunca se mantiene durante la síntesis, una espera, la reproducción ni una llamada Binder. La
carga inicial usa un `Mutex` aparte. Orden permitido: `PiperNarrator.requests` (el mutex que toma
`PiperNarrator.remove`) → `NarrationAudioCache.lock`. La caché nunca toma el mutex de Piper, así que
el orden inverso no puede darse.

### Almacenamiento y respaldo (comprobado por lectura)

- Directorio `cacheDir/narration-audio-v1/`, exclusivo de la caché.
- `AndroidManifest.xml`: `allowBackup="false"`; `backup_rules.xml` y `data_extraction_rules.xml`
  excluyen todos los dominios en copia en la nube y traspaso. Android nunca incluye `cacheDir` en
  la copia automática.
- `.chbackup` (`data/backup/BackupModels.kt`, `BackupService.kt`): solo filas de Room y preferencias
  de DataStore; ningún archivo.
- El `FileProvider` de informes de error solo expone `cache/error-reports/`.
- Límite de 50 MiB por uso reciente (la fecha de modificación conserva el orden tras reiniciar),
  presupuesto de reservas en curso, ningún archivo individual mayor de 1/8 del límite, y caché
  omitida si quedan menos de 32 MiB libres en el volumen.

## Evidencia

### Verificado por CI

| Ejecución | SHA | Resultado |
|---|---|---|
| 50214037371 | `2221721` | **Verde**: compila app y pruebas, 15 clases de `ci/pruebas.txt` (88 pruebas, 0 fallos), APK debug |

| Clase | Pruebas | Fallos |
|---|---:|---:|
| NarrationAudioIdentityTest | 7 | 0 |
| NarrationFormulaCatalogTest | 6 | 0 |
| NarrationAudioCacheTest | 16 | 0 |
| NarrationAudioCacheRosaryTest | 2 | 0 |
| PiperSynthesisProfileTest | 2 | 0 |
| Existentes de F4a (NarrationBaselineTest, RosaryFormulaBaselineTest, PiperVoiceSelectionTest, PiperRecoveryTest, NarrationPlaybackTest, RosaryNarrationTest, RosaryNarrationHolderTest, NarrationAvailabilityTest, VoiceSettingsUiTest, NovenaNarrationTest) | 55 | 0 |

### Caso cuantitativo (productor ficticio; recuentos, no latencias)

Rosario de cinco misterios con las tres avemarías iniciales, pasada completa sin saltos, diálogo
Piper en ambos papeles (locutores de `choosePiperSpeakers`), misma velocidad. Comprobado para ES, EN
y PT y los cuatro juegos de misterios (12 combinaciones):

| Caso | Peticiones | Claves | Síntesis | Reutilizaciones | `CACHE_MISSES` / `CACHE_HITS` |
|---|---:|---:|---:|---:|---|
| Caché vacía | 130 | 6 | **6** | **124** | 6 / 124 |
| Segunda pasada, misma instancia | 130 | 6 | **0** | 130 | — |
| Tras reiniciar (instancia nueva, mismo directorio) | 130 | 6 | **0** | 130 | — |
| Coronilla de la Divina Misericordia, caché vacía (ES/EN/PT) | 120 | 10 | 10 | 110 | — |
| Coronilla, segunda pasada | 120 | 10 | 0 | 120 | — |

Peticiones teóricas actuales (base F4a) para el mismo subconjunto: 130 síntesis por pasada. Cada
mitad cabe en el límite de 260 caracteres (máximo 182). En inglés, «Por su dolorosa Pasión» y
«Santo Dios» comparten respuesta; el id de fórmula las separa (dos archivos con el mismo texto,
sin efecto en lo que suena). No se extrapola al resto del Rosario ni se promete una reducción de
tiempo: el acierto evita síntesis y conexión, pero sigue existiendo la preparación del reproductor.

### Pruebas de la ficha y dónde están

| Escenario de la ficha | Prueba |
|---|---|
| Claves distintas por locutor, idioma, variante, puntuación, tildes, espacios, velocidad (incluso 1 ulp), papel, fórmula, escalas, voz eSpeak, frecuencia y toma | `NarrationAudioIdentityTest.everyInputThatChangesTheSoundChangesTheKey` |
| Descripción versionada sin ambigüedad | `theDescriptionIsVersionedAndCannotBeReadTwoWays` |
| Actualización del motor o de la síntesis | `recordedSynthesisConstantsMatchTheSpeechProcess` (falla si cambian `silenceScale`, fonemizador o Sherpa sin subir la versión) |
| Una preparación por clave | `NarrationAudioCacheTest.onlyOnePreparationPerKeyForConcurrentRequests` (8 peticiones simultáneas, 1 síntesis) |
| Lecturas simultáneas durante borrado | `readersKeepTheirFileWhileItIsCleared`, `concurrentRequestsLoansAndClearingStayConsistent` (6 hilos, 360 operaciones con borrados intercalados; índice y disco coinciden al final) |
| WAV truncado | `aTruncatedWavIsProducedOnceMoreAndNeverServed`, `aCorruptStoredFileIsDiscardedAndRegenerated` |
| Almacenamiento lleno | `withLittleFreeSpaceTheCacheIsSkipped` (efímero, nada guardado) |
| Cancelación al publicar | `cancellingRightAtPublishingClosesTheLoan`, `cancellingWhileProducingLeavesNothing` |
| Proceso muerto | `aProducerThatDiesLeavesNothingAndTheNextRequestWorks` |
| Reinstalación, retirada y borrado durante una preparación | `invalidationDuringPreparationDoesNotRepopulate` (`invalidate`, `clear`, `forget`), `forgettingAPackDeletesOnlyItsAudio` |
| Expulsión y reinicio con huérfanos | `evictsTheLeastRecentlyUsedAndSurvivesARestartWithLeftovers` (temporales, efímeros, desconocidos, cortos, marcados `.del`, duplicados) |
| Texto privado ficticio nunca persiste | `privateOrEditedTextNeverCreatesAPersistentFile` (composición con un nombre, intención, texto editado, mitad equivocada y lectura general; ni archivos ni texto en disco) |
| Desactivación | `turnedOffEverythingIsEphemeral` |
| Catálogo exacto contra la fuente | `NarrationFormulaCatalogTest` (texto de `commonPrayerText`, 53/6/6 en los 12 rosarios, 1/1/5/50/3 en la Coronilla, nada más reconocido) |
| Perfil del paquete | `PiperSynthesisProfileTest` (solo con marcador de verificación y configuración fijada) |

### Medidas físicas

| Caso | Estado | Motivo y procedimiento |
|---|---|---|
| Acierto en caché: petición a primer sonido | pendiente | Sin teléfono. Tras F1C, `tools/perf/captura.sh` con `c1.voice.cache` y `c1.player.prepare`; comparar con la base de F4a (V01, V02) |
| Tamaño real por juego de voces | pendiente | Estimación por lectura: unos 50 s de audio para las 6 mitades en ES a velocidad 1, unos 2,2 MB a 22 050 Hz; caben unos 20 juegos (voz, idioma, velocidad) en 50 MiB. Medir con `usage()` en el teléfono |
| Espacio, memoria y E/S | pendiente | Sin teléfono |

## Escucha y comportamiento

| Idioma, caso y salida | Voz V/R y velocidad | Claridad y pronunciación A/B | Ritmo y naturalidad A/B | Defecto | Veredicto |
|---|---|---|---|---|---|
| ES | pendiente | pendiente | pendiente | pendiente | pendiente: la caché aún no suena (sin conectar) y no hay oyente ni teléfono |
| EN | pendiente | pendiente | pendiente | pendiente | pendiente |
| PT | pendiente | pendiente | pendiente | pendiente | pendiente |

**Naturalidad de diez repeticiones de la misma toma: pendiente de escucha.** Hoy cada avemaría se
sintetiza de nuevo, y VITS añade ruido estocástico (`noise_scale` 0,667, `noise_w` 0,8), así que es
probable que cada repetición suene ligeramente distinta; con la caché, las diez de una decena serán
idénticas. Procedimiento: tras F1C, una decena seguida en ES/EN/PT con la hoja
`escucha/plantilla-escucha.md`, A/B con la base, anotando si la repetición resulta mecánica.

**Variantes de toma (documentadas, no implementadas).** La identidad ya incluye `take` (siempre 0).
Si la escucha detecta monotonía nueva, F1C/F1D podrían guardar N tomas naturales de la misma voz
(`take` = 0…N−1) y elegir por número de cuenta, sin alterar tono ni tempo. Coste: N síntesis más con
caché vacía (para N = 3, 18 en lugar de 6 en el caso cuantitativo), N veces el espacio y depender de
que Sherpa no fije la semilla (por comprobar escuchando). No se implementa porque requiere escucha y
cambia lo que suena.

- **Privacidad.** Nada de texto, claves, rutas ni voces en registros o trazas; `toString` sin texto.
  Datos de prueba ficticios.
- **Datos.** Ningún cambio en Room, preferencias, paquetes de voz, copias de seguridad ni versión.

## Riesgos abiertos

- La caché no se ha ejercitado con el motor real: depende de que F1C respete el contrato (texto de
  la mitad completa, sin trocear; mismo locutor y velocidad que la identidad).
- Android puede borrar archivos de `cacheDir` bajo presión de espacio. Un archivo desaparecido se
  detecta al validar y se regenera; si desaparece entre el préstamo y la apertura del reproductor,
  la reproducción falla y F1C usa la alternativa Android, como con cualquier error.
- Los archivos prestados que se borran quedan fuera del límite hasta que se liberan (como mucho uno
  o dos, mientras suenan).
- `ephemeral` valida la cabecera y regenera una vez si sale corrupta; hoy el camino actual no
  valida. Es un cambio de conducta solo cuando F1C lo conecte.
- Los temporales `piper-*.wav` del camino actual en la raíz de `cacheDir` no son de esta caché y no
  se limpian; desaparecen cuando F1C pase a `ephemeral`.
- El catálogo depende de la forma de `buildMercyGuide`; si cambia, la fórmula afectada deja de
  guardarse (no se rompe nada) y `NarrationFormulaCatalogTest` falla para avisar.
- Las pruebas de constantes leen el código fuente desde el directorio del módulo.

## Cómo desactivar o revertir

- Sin conexión todavía: nada que desactivar en la app.
- Tras F1C: `NarrationAudioCache.enabled = false` envía todo al camino efímero al instante, sin
  reinstalar ni borrar. El directorio puede borrarse en cualquier momento (`clear()` o el propio
  sistema) sin pérdida de datos.
- Revertir: los commits `4bcc74c`, `c8a1994` y `2221721` (solo archivos nuevos y la lista de CI).

## Requisitos para el siguiente agente

- **F1C**: conectar con el contrato de arriba; llamar a `NarrationAudioCache.get(context)` pronto
  (lanza la limpieza en IO); usar `ephemeral` para todo texto no reconocido; con origen `REUSED`, no
  conectar con `:piper`. Mantener `NarrationTrace.pause` y `c1.player.play`. Recomendable que
  `PiperNativeSynthesis` use `PiperSynthesisProfile.SILENCE_SCALE` para que el valor viva en un solo
  sitio (archivo de F1A).
- **F1A**: `invalidate()` al instalar, reparar o retirar; `forget(pack)` tras retirar.
- **F1D**: «Borrar audio generado» con `clear()` y el tamaño con `usage()`, distinto de eliminar voces.
- Dictamen independiente: pendiente (F4b).
