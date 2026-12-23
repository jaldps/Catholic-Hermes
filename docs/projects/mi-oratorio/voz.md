# Mi oratorio · Amplificador de voz

Candidato de Codex en `ext/oratorio-amplificador`, desde CatholicGPT 29b52a74. Sin APK ni cambios de versión. Requiere una prueba de escucha en dispositivo antes de integrar.

## Uso

Enciende la vela, conecta auriculares con micrófono y baja el volumen de los auriculares antes de probarlo. En **Mi oratorio → Ambiente → Sonido → Amplificador de voz**, activa **Escuchar mi voz**. Tras conceder por primera vez el permiso de micrófono, toca de nuevo para empezar. La ganancia inicial es 2× y puede ajustarse entre 1× y 8×. Se comprimen los picos fuertes. Es una ganancia de señal, no una medida de volumen acústico ni una protección auditiva.

Se pueden mantener música y vela con sus propios volúmenes. Apagar solo la voz conserva los otros canales. El botón de silencio, apagar la vela, terminar la sesión y salir desactivan la voz. Los ambientes guardados nunca activan el amplificador. La detección de soplidos se suspende mientras se usa la voz y recupera la preferencia previa al terminar.

## Compatibilidad y límites

- Se da prioridad a los auriculares con micrófono por cable. USB requiere que Android los reconozca como auriculares USB (Android 8 o posterior). Bluetooth precisa Android 12 o posterior y un perfil de comunicación compatible. Los auriculares solo de reproducción no sirven. Se necesita WebView con WEB_MESSAGE_LISTENER.
- Con Bluetooth, Android puede cambiar el procesamiento y el volumen de llamada, reducir la calidad de la música o introducir eco y retraso. Para rezar a la vez que se escucha la propia voz conviene probar primero con cable. La app no modifica los volúmenes del sistema.
- OratoryVoice reproduce PCM mono en bloques de 10 ms. Ese tamaño no mide la latencia de extremo a extremo. Comprueba los identificadores reales de entrada y salida antes de pasar cada bloque, emite silencio al establecer la ruta y aborta si cambia. También escucha la retirada de dispositivos. Android controla el audio ya encolado. Hace falta comprobar la desconexión física con cada equipo antes de usarlo en un lugar donde importe la privacidad.
- La captura se procesa localmente en memoria y no se guarda ni se envía al WebView. El canal de control se limita al documento principal del origen local. Se reutiliza el permiso existente de micrófono. Sin servicio en segundo plano ni nueva dependencia.

## Evidencia

Código `bd84dae6fd0a953a8252da27bdde287d140d2492`. Gradle compiló la aplicación y ejecutó OratoryMediaTest (6 aprobadas, sin fallos ni omisiones). Incluye control de ganancia, simetría, monotonía, límite de picos y exclusión de altavoz y auriculares sin micrófono. En esta ejecución la integración del sonido con hardware queda fuera del alcance de JVM.

Pasaron también `tools/check_oratory_model.js`, `tools/check_oratory_dom.js` y `tools/check_oratory.py`. El DOM usa un puente de voz simulado para ensayar permiso, errores de ruta, silencio, ajustes independientes, soplido, apagado y pausa. Chromium comprobó la escena con las pistas reales en tres idiomas.

Capturas de Chromium con la conexión de voz simulada. Se comprobó que el panel no desborda horizontalmente.

[ES 380](voz/es380.png) · [EN 320](voz/en320.png) · [PT 360](voz/pt360.png) · [Horizontal 740](voz/es740.png)

## Comprobaciones pendientes del coordinador

1. En un teléfono, denegar y conceder permiso, probar sin auriculares y con cable, USB y Bluetooth. Confirmar qué micrófono usa Android, volumen suave, claridad del susurro, latencia y convivencia con música y vela.
2. A volumen bajo y con palabras de prueba, desconectar los auriculares, cambiar de salida, bloquear el teléfono y recibir una llamada. Verificar que nadie oye la voz en el altavoz, que se libera el micrófono y que no vuelve a activarse el amplificador al regresar.
3. Comprobar la restauración del perfil de audio, el temporizador, TalkBack, la detección de soplidos y la revisión visual independiente.

## Candidato del crítico sobre 2.7.4 (`ext/critico-274-oratorio-bt`)

Parte de CatholicGPT `bb112e6e` (2.7.2) más el commit de Codex `ac365b8` (rama `ext/oratorio-bt-latencia`), que reducía
los bloques de Bluetooth y ampliaba la cola si había interrupciones. El commit `54b8691` de esa rama (voces Supertonic 3)
no se incluye. Sin APK, sin cambio de versión y sin tocar CatholicGPT. Lo que cambia respecto a lo descrito arriba:

- **Cable y USB:** frecuencia nativa del dispositivo (44,1 o 48 kHz) y bloques de unos 5 ms en ráfagas enteras del HAL,
  en lugar de 10 ms fijos. La cola adaptativa de Codex se usa también aquí.
- **Bluetooth:** 16 kHz y bloques de 5 ms (80 muestras), como Codex; 32 kHz solo con LE Audio cuando entrada y salida
  declaran esa frecuencia. La espera de la ruta de comunicación pasa de 3 s a 10 s.
- **Paradas inmediatas** en un hilo propio: cambio de ruta de la pista o del micrófono, cambio de modo de audio (llamada u
  otra app), captura silenciada por Android, retirada del dispositivo y `BECOMING_NOISY`. Además se comprueba el modo cada
  250 ms en todas las versiones.
- **Captura:** `VOICE_PERFORMANCE` con cable en Android 10+ (si el dispositivo la rechaza, vuelve a `VOICE_RECOGNITION`) y
  captura marcada como sensible a la privacidad en Android 11+.
- **Ganancia:** lineal con un limitador de picos (liberación de 150 ms) y el mismo techo de −6 dBFS. «2×» es 2× de verdad
  hasta que actúa el limitador, y la distorsión con voz normal baja de varios por ciento a centésimas.

Pruebas (CI, simulación con Robolectric; no son mediciones en teléfono): `VoiceBufferTest`, `VoicePlanTest`,
`VoiceLimiterTest` y los 14 escenarios de `OratoryVoiceSimulationTest`. Resultados y evidencia en
`docs/review/catholic1-2.7.2/evidence/ci/` de esta rama y en el informe `AUDIO-LATENCY.md` de la rama
`ext/critico-catholic1-272`. No pide foco de audio, por decisión del propietario (22 de diciembre de 2026): la voz se mezcla
encima de la música y los efectos, «como llevarse la mano al oído», sin apagarlos. Una llamada sí lo detiene.

Antes de integrar: la prueba de 10 minutos en teléfono de las «Comprobaciones pendientes» de arriba, con cable, USB, SCO y
LE Audio si hay, y `adb shell dumpsys media.audio_flinger` con la voz activa para ver si la pista obtuvo la ruta rápida.

**Sobre 2.7.4.** Este candidato es el de `ext/critico-272-oratorio-bt` llevado encima de 2.7.4 (`4f5ad2e`). Conserva la
opción «Usar el micrófono del teléfono» de 2.7.4: micrófono del teléfono con auriculares sin micrófono, el aviso de retraso
con Bluetooth de música (A2DP) y el estado «phones» si se pierden los auriculares. A esa ruta le aplica también las paradas
inmediatas, `VOICE_PERFORMANCE`, la captura privada, los bloques de unos 5 ms y el limitador. Tres escenarios nuevos de
simulación la cubren: A2DP sin fugas al altavoz, llamada entrante y sin auriculares.
