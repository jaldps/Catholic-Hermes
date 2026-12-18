# Guion de medición en teléfono · Catholic1 (F4b)

[Validación](../04-validacion.md) · [Matriz de evidencia](matriz.md) · [Hoja de escucha](../escucha/plantilla-escucha.md) · [Herramientas F4a](../../../../tools/perf/README.md)

Este guion es para hacerlo a mano, en tu propio teléfono, paso a paso. Cubre la matriz mínima de
`04-validacion.md` (V01–V10, U01–U03, O01, B01), la escucha y la tabla de metas. Nada de lo que
aquí se mide está hecho todavía: cada resultado se anota en la hoja del caso y en `matriz.md`.

## 0 · Reglas de seguridad (leer antes de cada sesión)

1. **Solo el paquete de laboratorio.** Todo se mide en una instalación aparte, con identificador
   propio y datos ficticios, que entrega F3. **Nunca** sobre la app personal
   `com.aistudio.sanctafides.qvmrpx.hermespreview`.
2. **Nunca** desinstales la app personal, nunca `pm clear` ni «Borrar datos» de la app personal,
   nunca restablezcas el teléfono. Si una instalación del laboratorio falla por firma, no se
   desinstala nada personal: se avisa a F3.
3. El APK de la comprobación `Perf check` de GitHub usa el identificador de producción **sin**
   sufijo (`com.aistudio.sanctafides.qvmrpx`) y una clave desechable distinta en cada ejecución. No
   es un paquete de laboratorio: no lo instales en este teléfono salvo decisión expresa.
4. Los scripts de `validacion/scripts/` solo leen. Rechazan la app personal, exigen `PKG` y exigen
   confirmación (`C1_CONFIRMO_LAB=<paquete>`) para identificadores que podrían ser personales.
   Antes de cualquier orden manual de este guion que actúe sobre el teléfono, comprueba el paquete
   así (si falla, no sigas):

   ```sh
   export PKG=<paquete de laboratorio de F3>
   lab() { ( . docs/projects/rendimiento/validacion/scripts/comun.sh; c1_validar_paquete "$PKG" ); }
   lab && echo "PKG de laboratorio: $PKG"
   ```

   En el resto del guion, las órdenes que actúan sobre el teléfono empiezan por `lab &&`. Ojo:
   `tools/perf/captura.sh` (de F4a) mide la app personal si `PKG` no está definido; aquí se usa
   siempre como `lab && PKG=$PKG tools/perf/captura.sh …`.
5. Datos ficticios: intenciones, nombres y diario de prueba inventados. Ninguna traza ni hoja
   lleva textos de oraciones personales, búsquedas, nombres ni ubicaciones. Las trazas se guardan
   fuera de Git; al repositorio solo van cifras.
6. Una captura de pantalla no es escucha. Un test con motor simulado no es latencia de teléfono.

## 1 · Preparación

### 1.1 Qué necesitas de F3

| Pieza | Para qué | Estado |
|---|---|---|
| Identificador de laboratorio (por ejemplo con sufijo propio) distinto de los cuatro conocidos | Instalar sin tocar la app personal | pendiente de F3 |
| APK de laboratorio de la **referencia** instrumentada (`f40dc4a6`, F4a sobre 2.6.15) | Lado A | pendiente de F3 |
| APK de laboratorio del **candidato** integrado (`caa8a820`, F1 + F2) y, si se quiere aislar, de los cortes intermedios (tabla 2.2) | Lado B | pendiente de F3 |
| Misma firma de laboratorio para A y B, o dos identificadores de laboratorio distintos | Alternar A/B sin desinstalar | pendiente de F3: con claves distintas y el mismo id, Android rechaza instalar B sobre A |
| Compilación depurable o no (candidatos A–E de F3) | Saber si sirven `run-as` y el depurador | pendiente de F3 |

### 1.2 Comprobar cada APK antes de instalarlo

```sh
aapt2 dump badging lab.apk | head -1          # package: name='…' debe ser el id de laboratorio
apksigner verify --print-certs lab.apk | grep SHA-256   # debe diferir de b634b6b8…83d9 (firma pública)
```

Si `name=` es `com.aistudio.sanctafides.qvmrpx.hermespreview`, **para**: no es de laboratorio.
Instalar (solo si el nombre es el de laboratorio): `adb install lab.apk`. Si responde
`INSTALL_FAILED_UPDATE_INCOMPATIBLE`, el problema es la firma del laboratorio: avisa a F3. Solo si
el paquete que ya está es **el de laboratorio** (`adb shell pm list packages <id>` lo muestra y no
es ninguno de los cuatro conocidos), puedes desinstalar **ese** paquete con `adb uninstall <id de
laboratorio>` y perder sus datos ficticios. Nunca con otro id.

### 1.3 Condiciones de cada sesión

- Ficha del teléfono: `lab && PKG=$PKG tools/perf/captura.sh dispositivo` (anota a mano salida de audio y
  volumen). Si puedes, añade un Android de memoria limitada y repite lo prioritario.
- Igual en A y B: volumen (pasos), ruta de audio (altavoz; auriculares con cable aparte; Bluetooth
  aparte), brillo, batería > 50 %, sin ahorro de energía, «No molestar», teléfono frío, mismo
  WebView y mismo motor Android. Mismo idioma, voces y velocidad.
- Alterna A y B en el mismo teléfono. Exploración: 3 pasadas rotuladas «preliminares». V02, V06 y
  U01: 20 repeticiones por condición; publica N, mediana, P95 por rango superior, máximo y errores.
  El primer uso se anota aparte. Con N pequeño, valores individuales y sin conclusión estadística.
- Latencia audible: solo con referencia externa sincronizada (segunda cámara o grabadora a 60 fps
  o más que vea el dedo y oiga el altavoz), con una oración pública y sin captar conversación. Sin
  ella, la cifra de traza (`c1.player.play`, `c1.n.android.start`) se rotula «aproximación».

### 1.4 Herramientas

| Orden | Qué hace |
|---|---|
| `validacion/scripts/traza.sh CASO SEG` | Traza Perfetto sin texto (`perfetto-c1.pbtx`) |
| `validacion/scripts/arranque-frio.sh N ETIQUETA` | N arranques en frío con `am start -W` (U01) |
| `validacion/scripts/fotogramas.sh reiniciar` / `recoger CASO` | `dumpsys gfxinfo` y framestats (U02, U03) |
| `validacion/scripts/memoria.sh CASO [CADA_S VECES]` | PSS, nativa, Dalvik y gráficos de la app y de `:piper` |
| `python3 tools/perf/resumen.py TRAZA` | N, P50, P95 y máximo por sección `c1.*` |
| `lab && PKG=$PKG tools/perf/captura.sh piper-frio` | Termina solo `:piper` del laboratorio (necesita compilación depurable; no es de solo lectura) |

Rutas relativas a `docs/projects/rendimiento/`. Todas con `PKG` exportado al paquete de laboratorio.
Nota: framestats solo guarda los últimos ~120 fotogramas; recoge justo al terminar cada recorrido.

## 2 · Cómo comparar cada optimización (A/B)

### 2.1 Los interruptores no se pueden cambiar en el teléfono

Comprobado en el código de `caa8a820`: todos los interruptores son variables en memoria
(`@Volatile var`) con su valor por defecto escrito en el código. **No hay** pantalla de
desarrollador, receptor, extra de intent, preferencia ni `BuildConfig` que los cambie, y no se
guardan. Las constantes de Mi oratorio (`RELEASE_AFTER`, `KEEP_PREVIOUS`) son constantes de
`assets/oratory/audio.js` que se leen al crear el mezclador.

| Interruptor (por defecto) | Dónde | Bloque |
|---|---|---|
| `LiturgicalTtsManager.idempotentLanguage` (true), `inventorySnapshot` (true) | `data/audio/LiturgicalTtsManager.kt`, `companion`, `internal` | F1A |
| `PiperNarrator.sharedConnection` (true), `prepareOnIntent` (**false**) | `data/audio/PiperNarrator.kt` | F1A |
| `NarrationAudioCache.enabled` (true) | `data/audio/NarrationAudioCache.kt` | F1B |
| `LiturgicalTtsManager.prepareAhead` (true), `audioCache` (true) | `LiturgicalTtsManager.kt`, `internal` | F1C |
| `NarrationReaderSwitches.rosaryUpcoming`, `readingUpcoming`, `preparingIndicator`, `generatedAudioControl`, `installedOncePerState` (true) | `ui/components/NarrationReaders.kt` | F1D |
| `AppWidgets.startupRefreshInBackground`, `ReminderScheduler.coalesceRequests` (true) | `widget/AppWidgets.kt`, `data/reminders/ReminderScheduler.kt` | F2A |
| `CrossReferenceTuning.asyncViews`, `lightFocus`, `reuseChapters`, `SearchTuning.latestOnly` (true) | `data/xref/CrossReferenceTuning.kt`, `data/search/GlobalSearch.kt` | F2B |
| `UiPerf.cacheAssetExistence`, `cacheImageCredits`, `narrowWriteStatusReads`, `shareDecodes`, `cachedOnRequestChange`, `prefetchNextArt` (true) | `ui/design/UiPerf.kt` | F2C |
| `RELEASE_AFTER` = 30 000, `KEEP_PREVIOUS` = 10 000 | `assets/oratory/audio.js` | F2D |

**Consecuencia.** La comparación A/B para medir se hace **con la compilación base**, no apagando
interruptores. Vía secundaria, solo para comprobar conducta (nunca para cifras de tiempo, porque el
depurador enlazado altera los tiempos): en una compilación de laboratorio **depurable**, Android
Studio → *Attach Debugger to Android Process* → el proceso del laboratorio → pausar en un punto
de ruptura → *Evaluate Expression* con, por ejemplo, `LiturgicalTtsManager.prepareAhead = false`
o `UiPerf.prefetchNextArt = false` (los de `LiturgicalTtsManager` son `internal`: si el evaluador
no los acepta, usa el accesor que él mismo propone). El cambio dura hasta que muere el proceso. Rotula esas pasadas «conducta, depurador».

### 2.2 Cortes de la integración para aislar bloques

Cada fila es un commit de `ext/perf-integracion`. Pide a F3 la compilación de laboratorio de los
que necesites (todas con la misma configuración de laboratorio).

| Corte | SHA | Contiene | Aísla frente al anterior |
|---|---|---|---|
| R · referencia | `f40dc4a6` | 2.6.15 + instrumentación F4a | — |
| C1 | `432f1e27` | + F1A (sin arreglo), F1B sin conectar, F2D | F1A pasos 1–3, F2D |
| C2 | `d9643f85` | + arreglo de conexión de F1A | arreglo F1A |
| C3 | `d29fbf5e` | + F1C y su arreglo de prueba | F1C (anticipación y caché conectada) |
| C4 | `074e526f` | + F1D | F1D (lectores, indicador, Ajustes) |
| C5 | `8d856a2e` | + arreglos de la crítica de F1C · **fase 1 cerrada** | arreglo F1C |
| C6 | `c29be10` | + F2A | F2A |
| C7 | `cb50cd4d` | + F2C | F2C |
| C8 | `caa8a820` | + F2B · **fase 1 + 2 completas** | F2B |

Comparación mínima: **R frente a C8**. Si algo empeora, bisecar con los cortes intermedios.

## 3 · Metas y cómo calcularlas

Las metas son de trabajo y aún no se han comprobado. Se informan P50 y P95 aunque se incumplan.
**Nunca** se acelera el rezo para cumplirlas.

| Medida | Objetivo inicial | Definición | Cómo medir aquí |
|---|---:|---|---|
| Respuesta de UI | < 50 ms | Entrada hasta primer fotograma con respuesta al gesto | Traza: evento `input` → primer `Choreographer#doFrame` que cambia la vista |
| Pestaña frecuente | < 100 ms | Toque hasta contenido utilizable, sin contar un marcador vacío | Traza o cámara; un «Cargando…» no cuenta como contenido |
| Repetición con audio listo | < 150 ms | Orden a primer sonido de voz, descontando solo la espera litúrgica programada que corresponda | V02, paso con fórmula ya en caché |
| Síntesis con modelo activo | < 500 ms | Misma frase corta sin WAV, modelo ya cargado | V01 paso 3 con «Borrar audio generado» antes |
| Modelo en frío | < 2 s | Misma frase, paquete instalado, sin proceso Piper activo ni WAV | V01 paso 4 |
| Continuidad | Sin cortes ni huecos añadidos perceptibles | Del final audible de una intervención al inicio de la siguiente, incluida la respiración | V02/V06 con cámara y escucha |
| Fluidez | Cumplir plazo del dispositivo | 16,67 ms a 60 Hz, 8,33 ms a 120 Hz; proporción fuera de plazo y P95, no FPS medios | `fotogramas.sh` |

**Tiempo bruto y adicional (anotar siempre los dos).**

- **Bruto** = toque (o fin audible anterior) → primer sonido de voz.
- **Adicional** = bruto − espera litúrgica **programada que existe en ese caso**:
  - Diálogo (Rosario, coronillas, `speakDialogue`): campanilla prescrita de 350 ms antes de V.
    Ejemplo: V a 480 ms con campanilla → 130 ms adicionales.
  - Lectura simple (`speakSingle`: Biblia, Misa, novena, muestra de voz): **no hay campanilla**, no
    se descuenta nada: adicional = bruto.
  - Entre V y R: respiración de 900 ms. Adicional = intervalo − 900.
  - Entre pasajes de lectura (`SpeechQueue`): 260 ms. Adicional = hueco − 260.
- **Nunca** descontar la campanilla cuando no sonó.
- **V/R nunca invade los 900 ms**: un intervalo fin audible de V → inicio audible de R menor de
  900 ms es un **defecto** aunque el adicional calculado sea 0 o negativo. Igual con 260 ms entre
  pasajes. Los silencios naturales dentro del WAV también cuentan: se confirma por escucha.

Hoja por caso: copia `escucha/plantilla-escucha.md` como `escucha/AAAA-MM-DD-CASO.md` para lo que
se oye; para cifras, una tabla con columnas `versión (R/C8…) · pasada · bruto ms · espera
programada ms · adicional ms · fuente (traza/cámara) · errores · nota`.

## 4 · Matriz mínima, caso por caso

Para todos: `export PKG=<laboratorio>`; comprobar el paquete (§0.4); A = R, B = C8 salvo que se
indique; mismas condiciones (§1.3). «Pasa» exige todo lo listado; cualquier defecto bloqueante
(§5.4) es «no pasa» aunque mejoren las cifras.

### V01 · Primera muestra sin red, repetición y reapertura

- **Bloques.** F1A (conexión, `prepareOnIntent` apagado), F1B/F1C (caché).
- **Precondiciones.** Laboratorio recién instalado (primer uso solo ocurre una vez por instalación);
  red para descargar la voz; luego modo avión.
- **Pasos.**
  1. Abrir el laboratorio, Ajustes → Voz de lectura → descargar Sharvard (ES) con red.
  2. Modo avión. `validacion/scripts/traza.sh V01-primera 40` y pulsar la muestra de Sharvard.
  3. `traza.sh V01-repetir 20` y repetir la muestra (modelo activo, WAV efímero: la muestra no se
     guarda en caché). Para «síntesis con modelo activo», repetir 3 veces más.
  4. `lab && PKG=$PKG tools/perf/captura.sh piper-frio`, luego `traza.sh V01-motor-frio 30` y la muestra.
  5. Botón Inicio, `lab && adb shell am kill $PKG`, abrir el laboratorio y `traza.sh V01-reabrir 30` con la
     muestra.
  6. `validacion/scripts/memoria.sh V01-tras 10 4`.
- **Anotar.** Por paso: `c1.piper.phonemedata` (solo largo en el 2), `c1.piper.model` (2 y 4; no en
  3: `c1.n.model.reuse`), `c1.piper.connect`, `c1.piper.inference`, `c1.player.prepare`, toque →
  `c1.player.play` (bruto = adicional: la muestra no tiene campanilla). Si hay cámara, primer sonido.
- **A/B.** Mismos pasos en R y C8 (otra instalación de laboratorio o reinstalación del laboratorio).
  `prepareOnIntent` está apagado en ambos: no hay que hacer nada; si se quisiera ensayar encendido,
  solo con depurador y solo como conducta.
- **Pasa si.** Funciona sin red en todos los pasos; se distinguen extracción (2), motor frío (4) y
  reutilización (3); ningún error; C8 no peor que R en motor frío (< 2 s objetivo) y activo
  (< 500 ms objetivo), informando la cifra aunque falle.

### V02 · Rosario ES, Sharvard 0 y 1, una decena y luego cinco misterios

- **Bloques.** F1A, F1B, F1C, F1D (todo F1).
- **Precondiciones.** Voz ES Sharvard instalada; Ajustes → Voz de lectura: guía Sharvard locutor 0,
  respuesta Sharvard locutor 1, diálogo, velocidad 1,0. Misterio anotado. Audio generado vacío
  («Borrar audio generado») para la primera pasada de C8.
- **Pasos.**
  1. Rosario en el anuncio del primer misterio, activar Escuchar.
  2. `traza.sh V02-decena 300`. Pulsar Siguiente solo al terminar la respuesta, hasta Fátima.
     Anotar cuentas, campanilla y vibración en cada paso.
  3. `memoria.sh V02-tras-decena 10 4` (inmediato y estabilización a los 30 s: `:piper` debe
     soltarse al acabar la sesión o por inactividad).
  4. Repetir la decena sin borrar el audio (caché caliente).
  5. Cinco misterios: una traza por decena (`V02-decena-2` … `-5`) y otra para la conclusión.
  6. Variante: pulsar Siguiente pasados más de 4 s (la pista se descarta; las fórmulas siguen en caché).
  7. Repetir con voz Android en ambos papeles.
- **Anotar.** Por paso: toque → `c1.player.play` de V (bruto) y adicional = bruto − 350; fin de V →
  inicio de R (≥ 900 siempre); `c1.voice.language`, `c1.voice.inventory` (C8: 0 por paso),
  `c1.piper.connect` (C8: 1 por sesión), `c1.piper.request`, `c1.n.cache.hit/miss`,
  `c1.voice.prepare`, `c1.voice.wait`, `c1.n.prepare.discard`, `c1.n.android.fallback`, errores.
  Pasada completa de cinco misterios: contrastar con el subconjunto F1B (130 peticiones de
  Avemaría/Padrenuestro/Gloria; C8 con caché vacía, 6 síntesis y 124 aciertos; segunda pasada, 0).
- **A/B.** R frente a C8; para aislar: C2 (solo F1A), C3 (F1C), C5 (fase 1). No hay interruptor
  accesible (§2.1).
- **Pasa si.** Orden V/R, campanilla, cuentas y háptica intactos; ningún intervalo V→R < 900 ms;
  sin voz que se adelante; 6/124/0 en el subconjunto; P50/P95 de adicional en V publicados (meta
  < 150 ms con audio listo); escucha sin defectos bloqueantes (§5).

### V03 · Voces Laura/Ald, invertidas; EN y PT con dos paquetes

- **Bloques.** F1A (inventario, conexión, motor por paquete), F1C (plan fijado al aceptar).
- **Precondiciones.** Paquetes ES con las voces Laura y Ald (dos paquetes distintos), EN y PT con
  dos paquetes locales cada uno.
- **Pasos.** ES guía Laura / respuesta Ald, una decena con `traza.sh V03-es-laura-ald 300` y
  `memoria.sh V03-es 10 4`; invertir (Ald/Laura) y repetir; EN y PT con dos paquetes, una decena
  cada uno.
- **Anotar.** Voz de cada papel en cada paso (a oído), `c1.n.model.release`/`reuse` en `:piper`
  (recargas al alternar paquetes), pausas V→R, PSS de app y `:piper` (nativa), errores.
- **A/B.** R frente a C8. Sin interruptor accesible.
- **Pasa si.** Cada papel conserva su voz en todos los pasos, sin intercambio; recargas y pausas
  informadas; memoria informada; V→R ≥ 900 ms.

### V04 · Solo Android, Android/Piper y Piper/Android; Automático y roles

- **Bloques.** F1A (selección, inventario), F1C (mezcla y alternativa Android).
- **Precondiciones.** Voz Android del sistema instalada para ES; Sharvard instalada.
- **Pasos.** Para cada modo (solo Android; guía Android + respuesta Piper; guía Piper + respuesta
  Android) y para Automático y cada rol individual: una decena corta (3 pasos) con
  `traza.sh V04-<modo> 120`. Cerrar y reabrir la app: comprobar que la selección se conserva. Ir a
  Ajustes del sistema, instalar o retirar una voz Android, volver con el Rosario abierto.
- **Anotar.** Voz por papel, selección tras reabrir, respiración exacta en mezclas, pronunciación,
  `c1.n.android.fallback`, voz nueva visible al volver.
- **A/B.** R frente a C8.
- **Pasa si.** Selección guardada; cada modo suena con su motor; mezcla con 900 ms exactos o más;
  pronunciación igual; recuperación tras volver de Ajustes intacta.

### V05 · Coronillas: saltar, cambiar misterio y rotar

- **Bloques.** F1D (pista del paso siguiente), F1C (descartes), F2C (preparación de la ilustración).
- **Precondiciones.** Diálogo Piper; Coronilla de la Divina Misericordia y otra coronilla.
- **Pasos.** Con `traza.sh V05-coronilla 240`: avanzar en orden, saltar adelante, atrás, cambiar
  de misterio, rotar el teléfono durante voz y durante preparación. Repetir en el Rosario con dos
  decenas para la miniatura del misterio siguiente.
- **Anotar.** Doble voz, paso fantasma (voz de un paso no pedido), cuenta omitida, progreso
  desplazado; `c1.n.prepare.discard` sube al saltar y nada del paso descartado suena; miniatura
  sin hueco.
- **A/B.** R frente a C4 (F1D) y C8. Pista de paso solo comparable por compilación.
- **Pasa si.** Cero doble voz, paso fantasma, cuenta omitida o progreso desplazado.

### V06 · Capítulo bíblico, Misa y novena larga

- **Bloques.** F1C, F1D (pasaje siguiente en `SpeechQueue`), F2B (lectura).
- **Precondiciones.** Edición bíblica habitual; un capítulo largo con nombres propios (Génesis 10 o
  Mateo 1); Misa del día; una novena larga con mucha puntuación.
- **Pasos.**
  1. `traza.sh V06-biblia 180`, Escuchar desde el primer versículo, 20 repeticiones del arranque
     del capítulo para la cifra de primer pasaje.
  2. `traza.sh V06-misa 240`, Escuchar las lecturas.
  3. `traza.sh V06-novena 240`; buscar pasos con varios `c1.voice.part` seguidos (fragmentos de
     unos 260 caracteres) y escuchar los cortes.
  4. A mitad de capítulo, cambiar de capítulo; en Misa, cambiar de día: la lectura para.
- **Anotar.** Primer sonido (bruto = adicional: sin campanilla); hueco entre pasajes (`c1.queue.gap`
  de 260 ms, sin `c1.voice.wait` en C8), adicional = hueco − 260; texto completo, títulos, orden,
  resaltado; palabras perdidas o repetidas en los cortes.
- **A/B.** R frente a C4 y C8.
- **Pasa si.** Versión bíblica, títulos, orden, pausas, navegación y texto completo respetados;
  ningún hueco entre pasajes por debajo de 260 ms; nada suena tras cambiar de capítulo o día. Los
  límites 259/260/261 se cubren con pruebas unitarias (no en teléfono).

### V07 · Velocidad, idioma, voz y edición, y vuelta al valor inicial

- **Bloques.** F1B (identidad de la clave), F1C (`AudioKey` y descarte).
- **Pasos.** Con `traza.sh V07 240`: una decena corta a 1,0; cambiar a cada velocidad real
  disponible y repetir un paso; cambiar idioma; cambiar voz; cambiar edición bíblica con un
  capítulo; volver a todos los valores iniciales y repetir el primer paso.
- **Anotar.** A oído, que cada cambio se oye al instante en el siguiente paso (sin audio obsoleto);
  `c1.n.cache.hit/miss` (al volver al valor inicial, aciertos), `c1.n.prepare.discard`.
- **A/B.** R frente a C8.
- **Pasa si.** Ningún audio con velocidad, idioma o voz anteriores; reutilización solo con la
  misma clave.

### V08 · Pausa con pantalla bloqueada, notificación, llamada, auriculares, foco y temporizador

- **Bloques.** F1C (cancelación por generación), F1D.
- **Pasos.** Durante una decena con `traza.sh V08 300`: bloquear pantalla; pausar desde la
  notificación; recibir una llamada (de otro teléfono de prueba); desconectar auriculares con cable;
  abrir otra app con audio (pérdida de foco); dejar vencer el temporizador de reposo. Tras cada uno,
  reanudar.
- **Anotar.** Parada efectiva (segundos hasta silencio), lugar de reanudación, ningún arranque
  tardío (voz que suena después de la parada), `c1.n.cancel`, `c1.n.discard`.
- **A/B.** R frente a C8.
- **Pasa si.** Para siempre; reanuda en el lugar actual; ningún sonido tardío.

### V09 · Fallo de motor, `:piper` caído, paquete retirado, WAV corrupto, poco almacenamiento

- **Bloques.** F1A y su arreglo (plazo de conexión), F1C y su arreglo (pista fallida), F1B (WAV).
- **Pasos** (solo laboratorio depurable; comprobar el paquete antes, §0.4):
  1. Matar `:piper` durante la campanilla y entre dos peticiones:
     `lab && PKG=$PKG tools/perf/captura.sh piper-frio`. Esperado: la siguiente suena con Piper (un
     `c1.piper.connect` más), sin `c1.n.android.fallback`.
  2. Retirar el paquete de voz desde Ajustes con una decena sonando.
  3. WAV corrupto (opcional, modifica solo la caché del **laboratorio**):
     `lab && adb shell run-as "$PKG" sh -c 'f=$(ls cache/narration-audio-v1/*.wav | head -1); [ -n "$f" ] && : > "$f"'`
     y repetir el paso cuya fórmula estaba guardada: debe regenerarse, nunca sonar cortado.
  4. Poco almacenamiento: **no** llenar el teléfono personal. Queda cubierto por la prueba unitaria
     `NarrationAudioCacheTest.withLittleFreeSpaceTheCacheIsSkipped`; en teléfono solo si hay un
     dispositivo de prueba aparte.
- **Anotar.** Cierre o bloqueo (ninguno), alternativa Android o mensaje recuperable, texto saltado
  (ninguno), segundos hasta la alternativa si `:piper` no vuelve.
- **A/B.** R frente a C2 (arreglo F1A) y C8.
- **Pasa si.** Sin cierre ni bloqueo; voz Android disponible o mensaje recuperable; nada de texto
  saltado; ningún audio parcial.

### V10 · Borrar audio generado durante la preparación y texto personalizado ficticio

- **Bloques.** F1B (admisión, borrado diferido), F1D (Ajustes).
- **Pasos.**
  1. Con una decena sonando, Ajustes → Voz de lectura → «Borrar audio generado». Debe seguir
     sonando; la siguiente decena vuelve a sintetizar (`c1.n.cache.miss`).
  2. Coronilla con intención inventada («Por Ficticio Pérez») narrada en diálogo.
  3. Comprobar (solo laboratorio depurable) que no hay archivo persistente de ese texto:
     `lab && adb shell run-as "$PKG" ls -la cache/narration-audio-v1/`
     (solo nombres de archivo: deben ser de las fórmulas; ningún archivo nuevo tras la intención) y
     que las voces siguen instaladas (Ajustes).
- **A/B.** R no tiene «Borrar audio generado» (es de F1D): solo C4/C8, comparando con la
  expectativa.
- **Pasa si.** Sin archivos persistentes personales ni parciales; nada en respaldo (`.chbackup`
  no incluye archivos, comprobado por lectura); paquetes de voz intactos.

### U01 · Inicio frío y retorno, con y sin red, widgets, tema y recordatorio

- **Bloques.** F2A.
- **Pasos.**
  1. `validacion/scripts/arranque-frio.sh 20 U01-con-red` y `… 20 U01-sin-red` (modo avión), en R y C8.
  2. Con 0 y con 3 widgets de la app en la pantalla de inicio: repetir 1.
  3. Detalle: Inicio, `lab && adb shell am kill $PKG`, `traza.sh U01-frio 15` y abrir desde el icono;
     leer `c1.start.*`, `c1.widget.refresh`, `c1.alarm.reschedule` y el primer fotograma tras
     `c1.start.ready`.
  4. Retorno en caliente: desde Recientes con `traza.sh U01-retorno 10`.
  5. Recordatorio ficticio a 1 minuto; tocar la notificación con la app cerrada y en segundo plano.
  6. Recordatorios → Ajustes del sistema (permiso) → volver: contar `c1.alarm.reschedule` (R: 2,
     C8: 1) y `adb shell dumpsys alarm | grep -c $PKG` igual en ambos.
  7. Día, noche y Sistema; idioma guardado igual y distinto del teléfono.
- **Anotar.** N, P50, P95, máximo de `TotalTime` COLD; destino, idioma, calendario y datos; doble
  navegación; destello de tema o idioma.
- **A/B.** R frente a C6 (F2A) y C8.
- **Pasa si.** Mismo destino, idioma, calendario y datos; sin doble navegación ni destello; mismas
  alarmas; cifras publicadas.

### U02 · Capítulo largo, concordancias, búsqueda rápida y cambio de edición

- **Bloques.** F2B.
- **Pasos.** Salmo 119/118 e Isaías 40 en ES, EN y PT. `fotogramas.sh reiniciar`;
  `traza.sh U02-capitulo 60`: tocar un versículo (hoja), desplazar, abrir el estudio apaisado sin
  versículo, diez cambios rápidos de versículo; `fotogramas.sh recoger U02-capitulo`. Búsqueda:
  primera búsqueda tras abrir, consulta local, búsqueda bíblica, escribir y borrar rápido con
  acentos, cambiar idioma y edición durante una consulta, «Jn 3,16». `memoria.sh U02 0 1` antes y
  tras abrir 10 capítulos con hoja y estudio.
- **Anotar.** Toque → versículo en la hoja (texto bíblico nunca espera; «Cargando contenido…»
  breve); fotogramas fuera de plazo y P95; filas de otro idioma o edición (0); referencia exacta en
  la primera respuesta.
- **A/B.** R frente a C8 (o C7 → C8 para aislar F2B).
- **Pasa si.** Lectura prioritaria, resultados correctos, sin trabajo pesado visible en el hilo de
  UI (traza), cero resultados ajenos.

### U03 · Desplazar listas, volver y rotar; día/noche y texto grande

- **Bloques.** F2C.
- **Pasos.** `fotogramas.sh reiniciar`; recorrer Inicio → Orar → Rosario → atrás → Leer → Más →
  Inicio cinco veces y desplazar Santos y Novenas 10 s cada una; `fotogramas.sh recoger U03`.
  `memoria.sh U03 30 2` antes, tras las cinco vueltas y 30 s después. Repetir en vertical y
  horizontal, día y noche, texto grande y TalkBack.
- **Anotar.** Fotogramas fuera de plazo (proporción) y P95 a la frecuencia real (60/120 Hz);
  posición conservada al volver; imágenes (cabecera vacía al volver: hallazgo de caché de 24 MiB);
  controles accesibles; textos completos.
- **A/B.** R frente a C7 (F2C) y C8.
- **Pasa si.** Posición, imágenes, controles accesibles, TalkBack y textos completos conservados;
  no peor que R en proporción fuera de plazo y P95.

### O01 · Oratorio con ambas capas, apagar vela, cambiar música, temporizador y salir

- **Bloques.** F2D.
- **Pasos** (procedimiento de F2D, con el laboratorio): Explorar; abrir Mi oratorio 5 s en silencio;
  vela + Sicut cervus 30 s; alternar diez veces Vidi aquam ↔ Sicut cervus (medir al terminar y a
  los 15 s); apagar música (2 s y 35 s); Inicio (pausa) 5 s; volver (silencio); salir (10 s).
  Memoria de app con `memoria.sh O01-<paso> 0 1` y del renderizador WebView con
  `adb shell dumpsys meminfo <pid del sandboxed_process de la app>`. Tiempo hasta oír Sicut tras más
  de 30 s apagada y tras volver de pausa (cronómetro o cámara). Temporizador con final silencioso.
- **Escucha.** Dos empalmes por canto (Vidi 1:53,8 y 3:47,7; Sicut 3:56,7 y 7:53,4), con y sin
  vela, altavoz y auriculares: clic, hueco, salto de reverberación, espacialidad.
- **A/B.** R frente a C1 (F2D entra en C1) o C8. `RELEASE_AFTER`/`KEEP_PREVIOUS` solo cambian por
  compilación.
- **Pasa si.** Canal adecuado, bucles naturales, silencio al salir, memoria estable (no crece con
  los cambios); la espera al volver a encender, informada y aceptada por el propietario.

### B01 · Candidato optimizado en perfil de laboratorio

- **Bloques.** F3 (candidatos A–E).
- **Pasos.** Por cada candidato de F3: comprobar el APK (§1.2 y la inspección de `03-compilacion.md`);
  instalar como laboratorio; abrir; crear datos ficticios (favoritos, diario, progreso de Rosario,
  oraciones, voz descargada, selección V/R, widget, permisos, ajustes); actualizar con la siguiente
  compilación de laboratorio compatible (misma firma de laboratorio y código superior) y comprobar
  que todo sigue; reproducir una muestra Piper (JNI, `:piper`) y una decena; Mi oratorio.
- **Anotar.** Instalación, apertura, datos tras actualizar, voz Piper funcionando, `:piper` vivo,
  tamaño del APK y ABI.
- **Pasa si.** Instala, abre, conserva datos, JNI y voces. La identidad real (firma pública,
  paquete Hermes Preview, actualización sobre la app personal) queda **pendiente** hasta un ensayo
  autorizado por el responsable de publicación: no se hace en este guion.

## 5 · Protocolo de escucha

Hoja: `escucha/plantilla-escucha.md` (una por versión o par A/B, sin datos del oyente).

1. **Mismo pasaje real en ambas versiones**: señal de la cruz, diálogo completo de una decena,
   anuncio de misterio con reflexión, jaculatoria, una coronilla y lectura bíblica con nombres
   propios (Génesis 10 o Mateo 1).
2. **A/B con orden oculto** si hay otro revisor (que prepare el orden y lo anote al final). Mismo
   dispositivo, volumen y velocidad. Escuchar por **altavoz y por auriculares**. ES, EN y PT.
3. Rezar respondiendo en voz alta. Puntuar 1–5: claridad, pronunciación, naturalidad, respiración,
   equilibrio entre voces, comodidad al responder. Anotar momentos concretos y si la toma repetida
   suena mecánica (con la caché, las diez avemarías de una decena son la misma toma: atención
   especial). Pregunta de control: «¿pude responder con calma sin que la voz se me adelantara?».
4. **Atender a**: comienzos y finales, especialmente «Amén»; sibilantes; nombres; cambio de papel
   V → R (unos 0,9 s, nunca menos); campanilla antes de la primera palabra; vuelta tras una
   interrupción; que no se acortó la oración ni se suprimieron silencios propios de la voz; que el
   indicador «Preparando voz…» no parpadea en silencios.
5. Si empeora una dimensión, **repetir el par** y aislar el cambio con los cortes (§2.2) antes de
   aceptar.

### 5.4 Defectos bloqueantes

Bloquean la aceptación aunque las cifras mejoren: regresión audible reproducible, voz equivocada,
pérdida o duplicación de palabras, avance sin audio, cierre, fuga de texto privado, pérdida de
progreso, respuesta que invade los 900 ms.

## 6 · Qué entregar al terminar

- Una hoja de escucha por caso (`escucha/AAAA-MM-DD-CASO.md`).
- La tabla de cifras por caso (bruto, espera programada, adicional, N, P50, P95, máximo, errores),
  rotulando «aproximación» lo que no tenga referencia externa.
- La ficha del teléfono y la lista de compilaciones (corte y SHA) usadas.
- Actualizar `matriz.md` (columnas de escucha, dispositivo y actualización) con fecha y SHA.
  Sin trazas ni capturas con datos personales en el repositorio.
