# Pruebas que necesitan un teléfono

Esta auditoría no usó el teléfono del propietario ni sus datos. Lo que sigue no puede hacerse desde un emulador o una JVM
porque depende de micrófonos, auriculares, radio Bluetooth, gestos del fabricante, TalkBack o del oído humano.
Para cada punto: por qué no se pudo, qué sí se comprobó y cómo hacerlo en el menor tiempo.

Recomendación: instalar una compilación de laboratorio del candidato `ext/critico-272-oratorio-bt` (paquete `.perflab`,
clave desechable, se instala junto a la app normal; flujo ya existente en `tools/perf-lab`) y hacer las pruebas 1–4 con ella
y con 2.7.2 para comparar. Tiempo total estimado: unos 40 minutos.

## 1. Amplificador: privacidad al desconectar (10 min) · PRIORITARIO

- **Por qué no se pudo:** el emulador no tiene auriculares; la simulación no puede reproducir el audio que Android ya tiene en cola.
- **Qué sí se comprobó:** en simulación, ningún bloque con voz se escribe con la ruta en el altavoz o el auricular del
  teléfono; la retirada del dispositivo, `BECOMING_NOISY` y 20 ciclos de activación liberan todo; sin auriculares nunca se
  abre el micrófono (también en el emulador).
- **Cómo:** volumen del teléfono bajo, otra persona a un metro. Con cada tipo (cable, USB-C, Bluetooth clásico y, si lo hay,
  LE Audio): activar, decir palabras en voz normal, desconectar en mitad de una palabra. Repetir 5 veces por tipo.
  **Criterio:** nadie oye la voz por el altavoz ni una sílaba; la escena muestra «Conecta auriculares…»; el indicador verde
  del micrófono se apaga en menos de 1 s.

## 2. Amplificador: llamada, bloqueo y regreso (5 min)

- **Qué sí se comprobó:** arrancar durante una llamada se rechaza (simulación); en 2.7.2 una llamada que entra mientras se
  escucha **no** detiene el amplificador (simulación, VOZA-01); en el candidato sí.
- **Cómo:** escuchando, recibir una llamada y contestar desde la notificación; colgar; bloquear y desbloquear; salir y volver.
  **Criterio:** el micrófono se libera al entrar la llamada; el amplificador no vuelve a activarse solo.

## 3. Amplificador: latencia (15 min)

- **Por qué no se pudo:** la latencia física exige un micrófono y un altavoz reales. El emulador no concede la ruta rápida.
- **Qué sí se comprobó:** parámetros y duraciones teóricas (AUDIO-LATENCY.md §1); coste del procesado, 1,4 µs por bloque.
- **Cómo (rápido):** instalar OboeTester (Google, GitHub google/oboe) y medir «Round Trip Latency» con unos auriculares de
  cable y adaptador de bucle si se tiene; si no, «Tap to Tone» para la salida Bluetooth. Con la app: durante la escucha,
  ejecutar `adb shell dumpsys media.audio_flinger` y comprobar que la pista del amplificador tiene la marca «F» (rápida).
- **Cómo (sin herramientas):** con auriculares de cable, dar palmadas suaves cerca del micrófono: si se oye un eco claro
  separado de la palmada, la latencia supera unos 30–40 ms. Comparar 2.7.2 con el candidato en el mismo teléfono.
- **Criterio:** el candidato no suena peor (sin cortes ni chasquidos) y tiene menos retardo que 2.7.2 con cable.

## 4. Amplificador: calidad del susurro y convivencia con la música (5 min)

- **Qué sí se comprobó:** la curva de 2.7.2 añade distorsión (6,8 % de THD a −30 dBFS con 8×); el limitador del candidato es
  lineal por debajo del techo (`VoiceLimiterTest`).
- **Cómo:** rezar susurrando con 2×, 4× y 8×, con música y vela encendidas. **Criterio:** voz natural, sin aspereza; la música
  y la vela mantienen sus volúmenes; con Bluetooth, anotar si la música baja de calidad (esperado con SCO).

## 5. Gestos y márgenes del fabricante (5 min)

- **Qué sí se comprobó:** capturas con gestos y 3 botones en el emulador y medición de coordenadas (VIS-01).
- **Cómo:** con gestos y con 3 botones, abrir Misa, Planes (marcar un día), Rosario y una hoja inferior con teclado
  (Registrar victoria). **Criterio:** ningún botón queda bajo el dock, la barra o el teclado.

## 6. TalkBack (5 min)

- **Cómo:** activar TalkBack y recorrer Inicio → Leer → Misa → Cómo seguir la Misa → Seguir paso a paso, y Mi oratorio →
  Amplificador. **Criterio:** cada control anuncia su función; el orden sigue la vista; no hay controles sin nombre.

## 7. Otros

- Widget del reloj a medianoche y cambio de zona horaria.
- Enlaces brasileños de Liturgia de las Horas abiertos en el navegador del teléfono.
- Escucha de las voces propuestas (VOICES.md), en especial nombres bíblicos: «Nabucodonosor, Melquisedec, Zorobabel».
- Arranque en frío y fluidez en el teléfono real: las cifras del emulador usan renderizado por software y no son representativas.
