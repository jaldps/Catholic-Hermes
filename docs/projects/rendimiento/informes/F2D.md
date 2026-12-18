# Informe de F2D · Mi oratorio: memoria de música, bucle y vela independiente

## Identidad

- **Responsable, rama y fecha.** Agente F2D, rama `ext/perf-oratorio`, 18 de diciembre de 2026.
- **SHA de referencia y dependencias.** `f40dc4a6` (= `ext/perf-integracion`: base 2.6.15 + plan +
  CI + F4a). Sin dependencias de otros encargos. **Código ensayado:** `78a74ba0` (ver CI).
- **Hipótesis.** Con el motor de búfer completo, la presión de memoria de la escena no viene solo
  de los 87 MiB de Sicut cervus mientras suena, sino de búferes decodificados que se conservan
  cuando ya no suenan (canal apagado, pausa, salida, pistas abandonadas, cargas tardías) y de la
  basura que dejan las decodificaciones repetidas al cambiar de canto. **Señal que la confirma:**
  la PSS del renderizador no baja al apagar la música ni al pausar, y crece con cada cambio de
  canto. **Señal que la descarta:** que la PSS vuelva a la línea base al apagar o pausar con el
  código previo. **Resultado:** confirmada en Chromium de escritorio (tabla de evidencia); en
  Android queda pendiente de teléfono.
- **Alcance.** Ciclo de vida de los búferes y nodos en `audio.js`. Sin tocar los Ogg, su
  reverberación, niveles, atribución ni empalme; sin tocar `loopify` (los bucles son idénticos);
  sin cambios en el puente Android, en `OratoryActivity` ni en el resto de la escena.
- **Archivos modificados.**
  - `app/src/main/assets/oratory/audio.js` (propio del encargo).
  - `tools/check_oratory_model.js`, `tools/check_oratory_dom.js`, `tools/check_oratory.py`
    (pruebas del oratorio, propias del encargo).
  - Nuevos: `tools/check_oratory_memory.py` (recorrido de memoria en Chromium) y
    `.github/workflows/perf-oratory.yml` (copia del trabajo `scene` de `oratory-check.yml` con
    disparador `push` a `ext/perf-oratorio`, más el recorrido de memoria base/rama; sin secretos,
    sin compilación, sin publicación). **Archivo compartido declarado:** este flujo nuevo. Se puede
    retirar al integrar si se prefiere el `oratory-check.yml` en pull request.
  - `docs/projects/rendimiento/ci/pruebas.txt` **sin cambios**: no existen pruebas Kotlin del
    Oratorio (`grep -ril oratory app/src/test app/src/androidTest` no devuelve nada).
- **Aplazado deliberadamente.** Reproducción progresiva o por bloques (punto 3 de la ficha): no se
  implementa; razones en «Experimento de reproducción por bloques». Tampoco se toca la pérdida de
  foco de audio ni la desconexión de auriculares (pendiente de `fase-3.md`, fuera de este bloque).
- **Condiciones de prueba.** Node 22 local (modelo y página con jsdom 24.1.3). GitHub Actions
  `ubuntu-24.04`, Playwright 1.55.0 con Chromium 140.0.7339.16 sin cabeza (comprobación de escena
  y recorrido de memoria). `Perf check` compila la app y genera el APK de depuración con clave
  desechable. Local: Playwright se instaló en un venv temporal, pero la descarga de Chromium está
  bloqueada en esta máquina, así que `check_oratory.py` y el recorrido de memoria solo corren en CI.
  Sin teléfono.

## 1 · Ciclo de vida previo (lectura de `audio.js` en `f40dc4a6`)

**Decodificación.** `buffer(track)` hace `fetch` del recurso (ArrayBuffer comprimido) y
`AudioContext.decodeAudioData`, que decodifica **el archivo entero** a un `AudioBuffer` en flotante
de 32 bits, planar, a la frecuencia del `AudioContext` (por defecto la de salida del dispositivo,
normalmente 48 kHz). Los cantos (`prepared:true`) se usan tal cual (sin segunda copia PCM); las
piezas MP3 pasan por `loopify`, que crea un segundo búfer con el ciclo y deja el decodificado como
basura. La promesa del búfer se guarda en `cache` (Map pista → Promise).

Duraciones reales (ffprobe) y tamaño decodificado (PCM flotante estéreo a 48 kHz medido con
`ffmpeg -f f32le -ac 2 -ar 48000 | wc -c`):

| Pista | Archivo | Duración | Decodificado | Búfer que se conserva |
|---|---|---:|---:|---:|
| Sicut cervus | sound/sicut.ogg (Opus 48 kHz, 2 c) | 236,6865 s | 86,7 MiB | 86,7 MiB (mismo búfer) |
| Vidi aquam | sound/vidi.ogg (Opus 48 kHz, 2 c) | 113,8265 s | 41,7 MiB | 41,7 MiB (mismo búfer) |
| Vela | candle.mp3 (44,1 kHz) | 45,17 s | 16,5 MiB | 16,1 MiB (ciclo) |
| Brasas | sound/embers.mp3 | 28,03 s | 10,3 MiB | 8,8 MiB |
| Órgano | sound/organ.mp3 | 68,05 s | 24,9 MiB | 23,4 MiB |
| Bordón | sound/drone.mp3 | 52,04 s | 19,0 MiB | 17,6 MiB |
| Salmodia | sound/psalm.mp3 | 41,01 s | 15,0 MiB | 13,5 MiB |

Confirma los 87 MiB teóricos de la ficha para Sicut cervus (236,68 s × 48 000 × 2 × 4 B).

**Serialización.** Por canal: `c.loading` hace que una carga espere a la anterior del mismo canal y,
si entretanto llegó otra selección (`rev` distinto), se descarta antes de asignar un búfer. La vela
nunca espera a la música. **Expulsión:** al pedir una pista de música se borraban del caché los
otros cantos `prepared`; nunca las MP3 de música ni de vela, y nunca al apagar.

**Al apagar** (interruptor, botón rápido, fin del temporizador, pausa de Android, `pagehide`, página
oculta): `fadeOut` programa rampa a 0 en 0,6 s (10 ms si es inmediato) y `stop` a 0,65 s (20 ms) y
suelta `c.src`. **Referencias que quedaban:** el caché seguía con el búfer (hasta 86,7 MiB de Sicut,
más cada MP3 usada) sin límite de tiempo, también en segundo plano tras la pausa; las fuentes y su
ganancia no se desconectaban (dependían de la recolección); el `AudioContext` seguía en `running`
procesando silencio.

**Fundidos en curso.** Un silencio inmediato (pausa) justo después de un apagado normal no cortaba
el fundido de 0,6 s ya en marcha, porque `fadeOut` solo actuaba sobre `c.src`, ya vacío: la cola
podía sonar hasta 0,65 s tras pausar.

**Cargas tardías.** El contador `rev` ya impedía que una carga terminada tras pausar o salir sonara
(la prueba nueva «a late load never sounds» pasa también en la base), pero el búfer decodificado
**se quedaba en caché**. Caso parecido: volver al canto que aún suena mientras otro se decodifica
dejaba el abandonado en caché indefinidamente.

**Cambio de canto.** El anterior sigue sonando mientras se decodifica el nuevo y luego hay fundido
cruzado de 0,65 s: coexisten ambos (41,7 + 86,7 ≈ 128 MiB) más los temporales del decodificador.
En Chromium, además, cada búfer expulsado sigue ocupando memoria hasta la siguiente recolección, que
no llegó en 15 s: diez cambios Vidi/Sicut subieron la PSS del renderizador de 277 a 882 MiB.

## 2 · Cambios (commits `ee23db3`, `6b58973`; flujo y recorrido en `836b43f`, `78a74ba`)

En `audio.js`, sin tocar la mezcla, los niveles, `loopify` ni la cadena de nodos:

1. **Una pista por canal, con breve retención de la anterior.** Al cambiar de pista, las otras del
   mismo canal (antes solo los cantos) caducan a los `KEEP_PREVIOUS` = 10 s. Ir y volver dentro de
   ese margen reutiliza el búfer en lugar de decodificar otra vez; después se retiran. Volver a la
   pista que sigue sonando también la marca como actual, así la abandonada caduca.
2. **Liberar al callar.** Un canal en silencio suelta sus búferes al instante en pausa, salida o
   página oculta (`immediate`) y a los `RELEASE_AFTER` = 30 s en los demás casos (interruptor,
   botón rápido, apagar la vela, fin del temporizador), para que encender de nuevo enseguida no
   espere. Si vuelve a sonar antes, se cancela. Una carga que termina después ya no queda en caché.
3. **Cortar fundidos en curso** en un silencio inmediato: se guarda cada fuente que se está
   apagando y la pausa la lleva a 0 y la detiene en 20 ms.
4. **Desconectar las fuentes terminadas** (`onended` → `disconnect` de la fuente y su ganancia), para
   que el grafo no retenga el búfer. `stop()` repetido va protegido.
5. **Suspender el `AudioContext`** cuando ningún canal suena ni quiere sonar, 0,7 s después de la
   liberación (pasado el fundido más largo, para que las fuentes terminen y se desconecten). El
   siguiente sonido ya llamaba a `resume()`.
6. Para las pruebas: `mixer.audioState()` y `OratoryAudio.RELEASE_AFTER/KEEP_PREVIOUS`.

**Invariantes conservadas** (pruebas de modelo, de página y de Chromium): arranque silencioso;
vela sola, música sola, ambas, ninguna; volumen por canal sin reiniciar el otro canal; cambio rápido
con una sola decodificación por pista; ambientes guardados y restaurados; temporizador con final
silencioso; apagar la vela solo apaga su sonido; pausa, salida y fin de sesión silencian ambos y
anulan cargas tardías; nunca dos fuentes vivas en un canal; bucles idénticos (las pruebas de
`loopify` y de continuidad de muestras de los cantos en Chromium siguen pasando sin cambios).

## Evidencia

### Verificado por CI

- `Perf oratory` (flujo nuevo, trabajo `scene`): modelo, página (jsdom), `check_oratory.py` en
  Chromium con capturas ES/EN/PT y recorrido de memoria. Ejecución **50215579366** sobre `78a74ba0`:
  **éxito**. Antes: 50214314093 sobre `6b589739` (éxito) y 50213125039 sobre `836b43f1` (éxito).
- `Perf check`: compila la app y las pruebas JVM de `pruebas.txt` (sin cambios) y genera el APK de
  depuración. Ejecución **50215579247** sobre `78a74ba0`: **éxito** (`assembleDebug` y
  `testDebugUnitTest` acotado a `pruebas.txt`, BUILD SUCCESSFUL). Antes: 50214314118 sobre `6b589739`
  (éxito); la de `836b43f1` se canceló al subir el siguiente commit.

### Memoria en Chromium de escritorio (no es un teléfono)

`tools/check_oratory_memory.py` sirve los mismos recursos cambiando solo `audio.js` (el de la base
o el de la rama), fuerza una recolección completa por el protocolo DevTools antes de cada lectura y
suma la PSS (`/proc/PID/smaps_rollup`) de los procesos renderizadores. Chromium 140 sin cabeza en
Linux: la frecuencia de muestreo, el asignador y la presión de memoria de Android WebView difieren,
así que estas cifras muestran la forma y la diferencia, no la PSS del teléfono. Ejecución
50215579366 sobre `78a74ba0`, dos rondas por versión, MiB (la ejecución 50214314093 sobre
`6b589739`, con el mismo `audio.js`, dio cifras equivalentes):

| Paso | Base r1 / r2 | Rama r1 / r2 | Diferencia aprox. |
|---|---:|---:|---:|
| 1 Entrada, en silencio | 128,4 / 128,1 | 127,7 / 123,3 | ≈ 0 |
| 2 Vela + Sicut cervus sonando | 235,7 / 234,4 | 234,3 / 234,7 | ≈ 0 (los 87 MiB son el mínimo de este motor) |
| 3a Diez cambios Vidi/Sicut, antes de recolectar | 881,9 / 882,4 | 280,2 / 279,9 | −602 |
| 3 Pico muestreado cada 100 ms durante los cambios | 960,8 / 952,1 | 325,7 / 315,2 | −636 |
| 3 Tras los cambios y recolección | 264,8 / 260,6 | 274,1 / 274,0 | +11 (Vidi retenido 10 s) |
| 4a Música apagada, 2 s | 263,4 / 262,4 | 275,8 / 275,9 | +13 (dentro del margen de 30 s) |
| 4b Música apagada, +32 s | 261,2 / 260,3 | 155,4 / 155,7 | −105 |
| 5 Pausa, 2 s | 258,8 / 257,8 | 154,6 / 154,5 | −104 (AudioContext suspendido) |
| 6 Salida (about:blank), 2 s | 240,1 / 239,6 | 138,0 / 138,3 | −102 |

PSS tras cada cambio, base: 277, 364, 405, 495, 538, 622, 664, 751, 794, 882 (cada decodificación
deja su búfer como basura); rama: 276 → 280. Los diez cambios tardaron 17,3 s en la base y 8,8 s en
la rama (dos decodificaciones en vez de diez). Con recolección forzada tras cada cambio el pico de
la base baja a 384,7 MiB y el de la rama queda en 308,8 MiB: la diferencia principal es basura de
decodificaciones repetidas que la recolección no alcanza a tiempo.

Búferes en caché que informa la escena en cada paso: base `candle sicut` desde el paso 2 hasta la
pausa incluida; rama `candle vidi sicut` durante los cambios, `candle` a los 32 s de apagar la
música y ninguno tras la pausa.

### Comprobado por pruebas locales (Node) y lectura de código

| Prueba | Comando | Resultado en la rama | Con el `audio.js` de la base |
|---|---|---|---|
| Modelo | `node tools/check_oratory_model.js` | pasa | 12 aserciones nuevas fallan: una pista por canal, reutilización al ir y volver, liberación al callar, al apagar la vela y con página oculta, corte del fundido en curso, nada retenido tras pausa, fuentes desconectadas, contexto suspendido, carga tardía retenida, pista abandonada retenida |
| Página | `NODE_PATH=/tmp/jsd/node_modules node tools/check_oratory_dom.js` | pasa | falla «no buffer kept after a pause» y `audioState` |
| Chromium | `python tools/check_oratory.py` | pasa en CI | (añade: tras la pausa no queda búfer y el contexto se suspende; el canto anterior sale del caché en ≤ 13 s) |
| Kotlin | `pruebas.txt` sin cambios | CI | no hay pruebas Kotlin del Oratorio |

Las fallas de la base se obtuvieron ejecutando las pruebas nuevas contra `audio.js` de `f40dc4a6`
con un `assert` que registra en lugar de detenerse.

| Caso y condición | N | Antes | Después | Unidad | Evidencia |
|---|---:|---|---|---|---|
| Recorrido de memoria (Chromium) | 2 | tabla anterior | tabla anterior | MiB PSS | CI 50215579366 |
| Primer uso, motor frío/activo, caché, pausa entre voces | | no aplica | no aplica | | El oratorio no narra |
| Memoria Android (app y renderizador WebView) | | pendiente | pendiente | MiB PSS | Sin teléfono; procedimiento abajo |
| Tiempo hasta oír Sicut tras apagar > 30 s o tras pausa | | pendiente | pendiente | s | Ahora decodifica de nuevo, como la primera vez |

## Escucha y comportamiento

| Caso y salida | Veredicto |
|---|---|
| Dos empalmes reales por canto, con y sin vela, altavoz y auriculares | **pendiente de teléfono** (escucha humana) |
| Continuidad de muestras en el límite de repetición (Chromium) | pasa: `check_oratory.py` compara primera y última muestra de cada canal de Vidi y Sicut decodificados (< 0,001), sin cambios respecto de la base; `loopify` y los archivos no cambian |
| Arranque silencioso, cuatro combinaciones, volumen por canal, cambio rápido, ambientes, temporizador, vela independiente, pausa y salida | pasa en modelo, página y Chromium |

- **Datos y opciones.** No cambia el almacenamiento (`oratory2`), ni las pistas, ni los volúmenes,
  ni los ambientes. Ningún texto visible cambia.
- **Privacidad.** Sin registros nuevos ni telemetría.

## Experimento de reproducción por bloques (punto 3): no se implementa

Tras los cambios, la memoria de audio mientras suena Sicut cervus es la del propio búfer (86,7 MiB)
más la vela; el resto de la presión medida (retenciones y basura de decodificaciones) desaparece.
Lo que quedaría por ganar y lo que costaría:

- **Elemento `<audio>` con `loop` o dos elementos alternados:** memoria mínima, pero Chromium vuelve
  a 0 buscando en el flujo y el empalme preparado (reverberación superpuesta, ataque tras el corte)
  depende de una repetición exacta de muestras: hueco o clic probables. Descartado.
- **Bloques en memoria compacta** (decodificar entero, guardar en 16 bits y programar trozos en
  flotante con `start(when)` exacto): ahorraría unos 43 MiB estables con Sicut, pero no el pico de
  `decodeAudioData`, recuantiza las muestras y añade un planificador sensible a temporizadores y a
  redondeos de inicio en los límites. Beneficio moderado, riesgo directo sobre el bucle.
- **WebCodecs con desmultiplexado Ogg propio** (única vía que reduce también el pico): un motor
  nuevo, compatibilidad desigual en WebView antiguos (minSdk 24) y mucho código.
- Partir o recodificar los Ogg está prohibido por la ficha.

Recomendación: no introducir otro motor sin cifras de teléfono. Criterio para reabrirlo: que en un
teléfono de 3–4 GB el renderizador o la app se cierren, o que la PSS del renderizador con vela y
Sicut supere lo tolerable para el propietario, con estos cambios ya aplicados.

## Pendiente de teléfono (procedimiento exacto)

Instalar el APK de depuración del `Perf check` de la base (`f40dc4a6`) y luego el de la rama
(`78a74ba0`); repetir N = 3 por versión, mismo teléfono, mismo volumen y salida, batería > 50 %, sin
ahorro de energía, WebView actualizado (anotar versión: `adb shell dumpsys webviewupdate | grep
"Current WebView"`).

```sh
PKG=com.aistudio.sanctafides.qvmrpx          # el APK de Perf check no lleva sufijo
adb shell am force-stop $PKG
# Proceso de la app
app() { adb shell dumpsys meminfo $PKG | grep -E "TOTAL PSS|TOTAL RSS|Native Heap" ; }
# Renderizador WebView: el sandboxed_process que aparece al abrir Mi oratorio
rend() { for p in $(adb shell "ps -A -o PID,NAME | grep -i sandboxed_process" | awk '{print $1}'); do
           echo "PID $p"; adb shell dumpsys meminfo $p | grep -E "TOTAL PSS|TOTAL RSS|Native Heap"; done; }
```

Cerrar antes otras apps con WebView. Listar los renderizadores antes de abrir el oratorio y
después; el nuevo es el de la app (comprobación alternativa:
`adb shell dumpsys activity services | grep -B2 -A6 SandboxedProcessService | grep -A6 $PKG`).
Pasos, con `app` y `rend` en cada uno:

1. App abierta en Explorar, oratorio sin abrir (solo `app`).
2. Abrir Mi oratorio, esperar 5 s, en silencio.
3. Ajustes → Sonidos de vela activado; Música de fondo → Sicut cervus. Esperar 30 s sonando.
4. Alternar diez veces Vidi aquam ↔ Sicut cervus, esperando cada vez a oír el canto (≈ 1 s); medir
   justo al terminar y otra vez a los 15 s.
5. Desactivar Música de fondo; medir a los 2 s y a los 35 s.
6. Botón de inicio (pausa); medir a los 5 s. Volver: comprobar silencio.
7. Atrás hasta salir del oratorio; medir a los 10 s.
8. Tiempo hasta oír Sicut: con la música apagada más de 30 s (y tras volver de una pausa), activarla
   y cronometrar desde el toque hasta el sonido; comparar con la base (que lo tenía en caché). Si la
   espera molesta, subir `RELEASE_AFTER`.

**Escucha** (humana, auriculares y altavoz): dejar sonar cada canto con la vela activada y luego
sin ella hasta oír dos empalmes (Vidi en 1:53,8 y 3:47,7; Sicut en 3:56,7 y 7:53,4). Anotar clic,
hueco, salto de reverberación o pérdida de espacialidad, y comparar con la base. Comprobar también:
apagar la vela con música sonando (la música sigue); pausar durante el fundido de apagado (silencio
inmediato); volver tras la pausa (silencio hasta que se elija sonido).

## Riesgos abiertos

- **Espera al volver a encender** tras 30 s de silencio o tras una pausa: Sicut se decodifica otra
  vez (en CI, del orden de un segundo; en un teléfono modesto puede ser de varios segundos). Es la
  misma espera de la primera vez y el fundido de entrada la suaviza, pero antes era inmediata.
  Medir en el paso 8.
- **Durante 10 s tras cambiar de canto** se conservan ambos (como ya ocurría por la recolección
  tardía, ahora de forma acotada).
- **Suspensión del `AudioContext`:** en WebView muy antiguos o con políticas de reproducción
  automática, `resume()` podría necesitar un gesto; el arranque ya ocurre siempre tras un toque. A
  comprobar en el teléfono que el sonido vuelve tras pausa y retorno.
- Las cifras de memoria son de Chromium de escritorio; las de Android quedan pendientes.

## Cómo desactivar o revertir

- Ajuste fino sin tocar la lógica: las constantes `RELEASE_AFTER` y `KEEP_PREVIOUS` de `audio.js`
  (o las opciones `releaseAfter`/`keepPrevious` de `createMixer`). `Infinity` en ambas conserva
  todos los búferes y deja el contexto despierto (comportamiento de retención sin límite);
  `keepPrevious: 0` retira la pista anterior al instante.
- Reversión completa: `git revert 6b58973 ee23db3` (solo `audio.js` y pruebas). No hay migración ni
  datos: las preferencias y ambientes guardados no cambian. El flujo `perf-oratory.yml` y
  `check_oratory_memory.py` se pueden retirar sin efecto en la app.

## Recomendación

Integrar `ee23db3` + `6b58973` (con las pruebas). Medir en el teléfono según el procedimiento antes
de cerrar F2D, en especial el paso 8 y la escucha de empalmes. No abrir el motor por bloques salvo
que esas cifras lo justifiquen.
