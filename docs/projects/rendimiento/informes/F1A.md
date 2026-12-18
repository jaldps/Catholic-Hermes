# Informe de F1A · Voces e inicio

## Identidad

- **Responsable, rama y fecha.** Agente F1A, rama `ext/perf-voces`, 18 de diciembre de 2026.
- **SHA de referencia.** `f40dc4a6f80629581de02c6dfcec905a69b590ba` (integración con F4a: base 2.6.15
  instrumentada). Las cifras «antes» son las de `informes/F4a.md`.
- **SHA del código ensayado.** `d13e474b04f27a4c0ed09934b973a1c41c2f0715`. El commit de este informe
  solo añade este archivo.
- **Commits, uno por paso, revertibles por separado** (de arriba abajo, el orden para revertir es el
  inverso):

| Paso | Commit | Interruptor (valor por defecto) |
|---|---|---|
| 1 · Idioma idempotente | `accee42` | `LiturgicalTtsManager.idempotentLanguage` (`true`) |
| 2 · Instantánea del inventario | `1e7169e` | `LiturgicalTtsManager.inventorySnapshot` (`true`) |
| 3 · Conexión compartida con `:piper` | `ea0d9d7` | `PiperNarrator.sharedConnection` (`true`) |
| 4 · Preparar el modelo durante la campanilla | `d13e474` | `PiperNarrator.prepareOnIntent` (**`false`**) |

  Los cuatro son `@Volatile var` en el `companion`/objeto: poner el valor contrario devuelve la conducta
  de la base sin reinstalar ni borrar datos. El paso 4 depende del 3 (usa su conexión): revertir 4 antes
  que 3.

- **Hipótesis.** Cada paso de una decena repetía trabajo que no cambia entre pasos: aplicar el idioma,
  leer `getVoices`, reconstruir las opciones y recorrer dos veces los archivos de los tres paquetes
  españoles, y en Piper un `bindService` por petición. Se confirma si los contadores por paso bajan a cero
  (o a una conexión por sesión) sin alterar texto, orden, pausas ni tiempos simulados; se refutaría si
  alguna prueba de narración existente cambiara de resultado o si al volver de Ajustes no se viera una voz
  recién instalada o se eligiera una retirada.
- **Alcance.** Ciclo de vida del motor de voz y de la conexión con `:piper`. No toca reproducción ni
  cola (F1C), caché (F1B), fonemizador, calidad, frecuencia de muestreo, velocidad, `silenceScale` ni
  callbacks JNI.
- **Condiciones de prueba.** Robolectric 4.16.1 en la comprobación `Perf check` (variante debug sin
  `hermes-preview.gradle`). Sin teléfono: ninguna cifra de este informe es una latencia real.

### Archivos

| Archivo | Cambio |
|---|---|
| `data/audio/LiturgicalTtsManager.kt` | Pasos 1, 2 y 4: estado pedido/aplicado/motor, inventario inmutable por idioma y generación, aviso de fin de sesión, preparación en la campanilla |
| `data/audio/PiperNarrator.kt` | Paso 3: `PiperLink` (conexión perezosa compartida, ids de petición, cancelación, inactividad, presión de memoria) y `prepare`; camino antiguo intacto en `synthesizeAlone` |
| `data/audio/PiperTtsService.kt` | Responde con el id de la petición (`arg1`), `CANCEL = 4`, `PREPARE = 5` |
| `data/audio/PiperNativeSynthesis.kt` | `prepare(context, pack)`: carga el motor bajo el mismo cerrojo sin sintetizar |
| `data/audio/PiperVoiceStore.kt` | `publishForTest` (costura de pruebas, `internal`) |
| `data/audio/VoiceSelector.kt` | **Compartido, mínimo**: `choose` delega en el nuevo `chooseRanked` (misma conducta) para reutilizar la ordenación |
| `test/.../NarrationBaselineTest.kt` | **Compartido (F4a), endurecido**: 0/0/0/0 por paso y una conexión por decena |
| `test/.../PiperTestSupport.kt`, `VoiceEngineLifecycleTest.kt`, `VoiceInventoryTest.kt`, `PiperConnectionTest.kt` | Nuevos |
| `docs/projects/rendimiento/ci/pruebas.txt` | **Compartido**: añade mis tres clases, `VoiceSelectorTest` y `NarrationEntryPointsTest` |

No se tocaron `RosaryScreen.kt` ni `MainActivity.kt`: el retorno desde Ajustes ya llama a
`refreshAvailability()` y el gestor lo atiende. Ningún archivo nuevo bajo `data/audio` ni con nombre de
caché.

## Qué cambia y por qué

1. **Idioma idempotente.** `setLanguage` solo aplica cuando cambia el idioma, el motor no está listo, el
   `TextToSpeech` es otro (motor recreado) o el último intento falló. `onInit` y `refreshAvailability`
   siguen aplicando siempre, así que el retorno desde Ajustes reaplica de verdad y relee las voces. Antes
   de `onInit` solo se guarda el idioma pedido y se actualizan las opciones si hace falta.
2. **Inventario inmutable.** Las voces sin conexión de un idioma se leen una vez (`VoiceInventory` con
   idioma y generación). Se invalida al cambiar de idioma (lectura síncrona: hace falta ya) y, en
   segundo plano, cuando empieza una retirada, termina una operación con error o un paquete sale del mapa
   de operaciones; solo se publica la lectura de la generación vigente. El progreso de descarga ya no
   recalcula nada. Un paquete en retirada se filtra en el acto, así que nunca se elige; uno recién
   instalado entra cuando su operación termina. La validación de archivos sigue en el servicio. La
   ordenación de voces Android se reutiliza mientras no cambien los candidatos.
3. **Conexión compartida.** La primera petición de una sesión enlaza `:piper`; las concurrentes se unen
   a la misma espera. Cada petición lleva un id distinto de 0; una respuesta de un id desconocido (tardía
   o de una petición caducada) se descarta y cuenta en `c1.n.discard`. Se libera al terminar la sesión de
   narración, a los 30 s sin peticiones, con presión de memoria (`onTrimMemory` ≥ `RUNNING_LOW`, salvo
   `UI_HIDDEN`, o `onLowMemory`, y solo si no hay nada en curso), y ante muerte del proceso, desconexión,
   `onBindingDied`, `onNullBinding`, enlace rechazado o tiempo agotado (30 s, que además envía `CANCEL`).
   El descriptor del WAV se sigue pasando y cerrando por petición. `IDLE_GRACE_MS` (4 s) de `:piper` no
   cambia: mientras dura la conexión el servicio queda enlazado, pero nunca de forma permanente.
   `PiperNarrator.remove` sigue esperando la petición en curso (mismo mutex).
4. **Preparar durante la campanilla.** Con el interruptor encendido, al empezar los 350 ms de campanilla
   de un diálogo Piper se envía `PREPARE` del primer paquete: carga el modelo en `:piper` sin sintetizar,
   sin pedir foco de audio y sin retrasar nada (la espera de 350 ms es la misma). Queda **apagado** porque
   su beneficio solo se ve con motor frío en teléfono, y debe medirse junto con F1B/F1C (si la primera
   mitad sale de caché, preparar es trabajo inútil).
5. **Sharvard 0/1.** Confirmado por lectura: `engineFor` guarda el motor por paquete y el locutor va en
   `GenerationConfig.sid`, así que alternar 0 y 1 no recarga el modelo. Las pruebas con dos locutores ven
   una sola conexión. No se probó un segundo motor: se documentará con datos de teléfono tras F1B/F1C.
6. Sin cambios en fonemizador, calidad, frecuencia, velocidad, `silenceScale` ni callbacks JNI.

## Evidencia

### Verificado por CI

| Ejecución | SHA | Resultado |
|---|---|---|
| 50213992266 | `ea0d9d7` (pasos 1–3) | App y pruebas compilan; las 10 clases Robolectric fallan por entorno al descargar `android-all-instrumented:14` (caché vacía de rama nueva). No es un fallo del código |
| **50214945436** | **`d13e474`** (pasos 1–4) | **Verde**: 15 clases, 94 pruebas, 0 fallos, 0 omitidas; APK debug ensamblado |

Detalle de 50214945436: NarrationBaselineTest 3, RosaryFormulaBaselineTest 1, PiperVoiceSelectionTest 5,
PiperRecoveryTest 2, NarrationPlaybackTest 10, RosaryNarrationTest 19, RosaryNarrationHolderTest 2,
NarrationAvailabilityTest 3, VoiceSettingsUiTest 3, NovenaNarrationTest 7, VoiceEngineLifecycleTest 5,
VoiceSelectorTest 8, NarrationEntryPointsTest 6, VoiceInventoryTest 9, PiperConnectionTest 11.

### Contadores por decena (Robolectric, misterio en español, 14 pasos + apertura)

| Caso | Antes (F4a) | Después (F1A) | Evidencia |
|---|---|---|---|
| Voz Android: aplicaciones de idioma | 15 (1 por paso y apertura) | **0** | NarrationBaselineTest |
| Voz Android: lecturas de inventario `getVoices` | 15 | **0** | ídem |
| Voz Android: reconstrucciones de opciones | 15 | **0** | ídem |
| Voz Android: comprobaciones de archivos | 87 (3 + 6 por paso) | **0** | ídem |
| Piper simulado (Sharvard 0 y 1): peticiones | 27 | 27 (igual) | ídem |
| Piper simulado: conexiones `bindService` | 27 (una por petición) | **1** por sesión | ídem, PiperConnectionTest |
| Piper simulado: V tras la petición / R tras V | 790 ms / 1 340 ms | sin cambio (la prueba exige los mismos tiempos y pausas) | ídem |
| Progreso de descarga (101 publicaciones) | 1 reconstrucción y comprobaciones por publicación | 0 | VoiceInventoryTest |

El coste único de aplicar idioma y leer el inventario sigue existiendo al abrir la pantalla
(`setLanguage` con idioma nuevo u `onInit`), fuera de la decena medida. Con un interruptor apagado
vuelven las cifras de la base para ese paso (las pruebas de «interruptor apagado» lo comprueban).

| Caso y condición (teléfono) | N | Antes P50 / P95 | Después P50 / P95 | Máximo | Errores | Evidencia |
|---|---:|---|---|---|---|---|
| Primer uso | — | pendiente | pendiente | — | — | Sin teléfono |
| Motor frío | — | pendiente | pendiente | — | — | Sin teléfono |
| Motor activo | — | pendiente | pendiente | — | — | Sin teléfono |
| Acierto en caché | — | no aplica (F1B) | — | — | — | — |
| Pausa entre voces | — | pendiente | pendiente | — | — | Simulado sin cambio; real pendiente |
| Memoria y estabilidad del enlace | — | pendiente | pendiente | — | — | Sin teléfono |

### Pruebas nuevas (qué cubren)

- **VoiceEngineLifecycleTest**: idioma aplicado una vez en `onInit` y no por paso; idioma rechazado se
  reintenta hasta estar listo; motor fallido recreado y el nuevo recibe el idioma; volver de Ajustes
  reaplica y usa la voz nueva; interruptor apagado restaura la aplicación por petición.
- **VoiceInventoryTest**: el progreso no reconstruye nada y la voz instalada aparece; una voz en
  retirada o retirada nunca se elige; decena sin comprobaciones de archivos; interruptor apagado; una sola
  voz Android; dos locutores Sharvard; dos paquetes; mezcla Piper/Android en ambos sentidos; preparación
  apagada por defecto y, encendida, `PREPARE` antes de la primera síntesis sin adelantar la primera
  palabra (≥ 350 ms) y sin preparar en lectura simple.
- **PiperConnectionTest**: una conexión por sesión liberada al terminarla; cierre por inactividad a los
  30 s; espera compartida (también si se cancela durante la conexión); preparación y síntesis comparten
  conexión; muerte del proceso falla solo esa petición y la siguiente reenlaza; tiempo agotado libera y
  la respuesta tardía se descarta; cancelación envía `CANCEL`; enlace rechazado falla y desenlaza;
  `remove` espera la petición en curso; presión de memoria libera y `UI_HIDDEN` no; interruptor apagado
  enlaza por petición.

## Escucha y comportamiento

| Idioma, caso y salida | Voz V/R y velocidad | Claridad A/B | Ritmo A/B | Defecto | Veredicto |
|---|---|---|---|---|---|
| ES | — | pendiente | pendiente | — | Sin teléfono; el texto, el orden, las pausas y el motor no cambian por diseño |
| EN | — | pendiente | pendiente | — | ídem |
| PT | — | pendiente | pendiente | — | ídem |

## Riesgos abiertos

- La conexión se mantiene hasta el fin de la sesión o 30 s sin peticiones: `:piper` sigue enlazado
  (prioridad de proceso más alta) durante ese tiempo. Medir memoria y que el sistema no lo mate en
  segundo plano.
- `PREPARE`/`CANCEL` añaden mensajes Binder; con el interruptor del paso 4 apagado solo existe `CANCEL`
  ante cancelación o tiempo agotado.
- Ya no hay lectura del inventario al construir el gestor: la disponibilidad solo-Piper se conoce tras
  el primer `setLanguage` u `onInit` (como cualquier pantalla que narra, que siempre lo llama).
- Al reanudar, `MainActivity` y `RosaryScreen` llaman ambos a `refreshAvailability()`: dos
  reaplicaciones forzadas por reanudación (igual que la base; no se tocó para no editar archivos
  compartidos).
- Para F1D: `OfflineVoiceSettings` llama a `store.isInstalled` del paquete elegido en cada recomposición
  durante el progreso de descarga. No es mío; queda señalado.
- Para F1B/F1C: si la primera mitad sale de caché, el paso 4 no debe preparar (hoy apagado).
- Como en la base, el motor de un paquete retirado puede seguir cargado en `:piper` hasta que este se
  libere por inactividad.

## Cómo desactivar o revertir

Cambiar el interruptor del paso (tabla de Identidad) o `git revert` del commit, en orden inverso
(4, 3, 2, 1). Ningún paso escribe datos ni cambia formatos guardados: revertir no borra nada.

## Pendiente con teléfono (procedimiento en `tools/perf/README.md`)

En el paquete de laboratorio de F3, alternando base (`ext/perf-base`) y esta rama:

1. **V02 decena Sharvard 0/1**: contar por paso `c1.voice.language` (esperado 0), `c1.voice.inventory`
   (0), `c1.piper.connect` (1 por sesión, más uno tras cada cierre por inactividad) y `c1.piper.request`
   (igual que la base); hueco V→R nunca por debajo de 900 ms; toque a `c1.player.play` de V.
2. **V01 motor frío** con `prepareOnIntent = true` y `false`: mismo toque a `c1.player.play`; esperado
   que `c1.piper.model` empiece durante `c1.voice.chime`. Solo encenderlo si baja la latencia sin tocar
   foco ni audio.
3. **Memoria**: `captura.sh memoria` tras la decena y 30 s después (debe verse `:piper` liberado al
   terminar la sesión o por inactividad).
4. **Estabilidad del enlace**: decena con la pantalla apagada y con otra app en primer plano; anotar
   `c1.n.discard`, errores y reconexiones.
5. Volver de Ajustes tras instalar o retirar un paquete con la pantalla de Rosario abierta: la voz nueva
   debe aparecer y la retirada no debe elegirse.

## Recomendación

Integrar los pasos 1–3 encendidos y el 4 apagado. Antes de encender el 4 o declarar mejora audible,
hacer las mediciones de teléfono anteriores con N y P50/P95.
