# Medición en teléfono · Catholic1

Herramientas locales del plan de rendimiento (encargo F4a). Funcionan con `adb` y Perfetto, que
ya trae Android 10 o superior. No desinstalan, no borran datos, no fuerzan la detención de la app
(eso cancelaría recordatorios) y no envían nada fuera del ordenador. Las trazas incluyen nombres
de procesos del teléfono: guárdalas fuera de Git y publica solo las cifras resumidas.

| Archivo | Para qué |
|---|---|
| `captura.sh` | Ficha del teléfono, traza Perfetto de un caso, arranques en frío, motor Piper en frío y memoria |
| `c1-etapas.sql`, `c1-contadores.sql` | Consultas de las secciones `c1.*` y los contadores `c1.n.*` |
| `resumen.py` | N, P50, P95 por rango superior y máximo de cada etapa (necesita `trace_processor_shell`) |

## Qué paquete se mide

- **La app personal** (`com.aistudio.sanctafides.qvmrpx.hermespreview`, 2.6.15) es la base tal como
  está instalada. Se puede trazar ya, sin instalar nada. No lleva las secciones `c1.*`: en su traza
  solo se ven el sistema (hilo principal, Binder, GC, audio, MediaPlayer, procesos y memoria).
- **La referencia instrumentada** (rama `ext/perf-base`) y cada candidato llevan las secciones
  `c1.*`. Se instalan solo como paquete de laboratorio con identificador propio y datos ficticios,
  que prepara F3. Nunca encima de la app personal. Si una instalación falla por firma, no se
  desinstala nada. El APK de la comprobación de GitHub usa el identificador de producción sin
  sufijo y una clave desechable: no instalarlo en el teléfono personal sin decisión expresa.
- `captura.sh` no tiene paquete por defecto: define antes `export PKG=<paquete de laboratorio>`,
  que usan también las órdenes `adb` de esta guía. `arranque` y `piper-frio` terminan procesos:
  rechazan siempre la app personal (`com.aistudio.sanctafides.qvmrpx.hermespreview`) y, con un
  identificador que puede ser una instalación personal, piden `C1_CONFIRMO_LAB` igual al paquete.
  `dispositivo`, `traza` y `memoria` solo leen.

## Antes de cada sesión

1. Conecta el teléfono, autoriza la depuración USB y ejecuta `tools/perf/captura.sh dispositivo`.
   Completa a mano la salida de audio (altavoz, auriculares o Bluetooth, que se compara aparte),
   el volumen y la velocidad de narración.
2. Mismas condiciones en base y candidato: volumen y ruta de audio, brillo, batería por encima
   del 50 %, sin ahorro de energía, «No molestar» activado y el teléfono frío (sin cargar ni jugar
   antes). Anota cualquier diferencia.
3. Alterna base y candidato en el mismo teléfono. Para exploración bastan tres pasadas rotuladas
   «preliminares». Para V02 y U01 haz 20 repeticiones por condición y publica N, mediana, P95,
   máximo y errores. El primer uso se registra aparte.
4. Tras cada traza: `python3 tools/perf/resumen.py perf-trazas/ARCHIVO.perfetto-trace`.

El inicio de MediaPlayer (`c1.player.play`) y `c1.n.android.start` son aproximaciones del primer
sonido. Para afirmar latencia audible hace falta una referencia externa sincronizada del toque y del
audio (una segunda cámara o grabadora a 60 fps o más que vea el dedo y oiga el altavoz), con una
oración pública y sin captar conversación. Sin ella, rotula la cifra como aproximación.

## V01 · Primera muestra sin red, repetición y reapertura

Solo en el paquete de laboratorio, porque la extracción inicial y la descarga no se repiten en la
app personal sin borrar sus datos.

1. Instala el paquete de laboratorio, ábrelo y descarga Sharvard en Ajustes → Voz de lectura (con red).
2. Activa el modo avión. `captura.sh traza V01-primera 40` y pulsa la muestra de la voz Sharvard.
   Esperado en la traza: `c1.piper.phonemedata` largo solo esta vez, `c1.piper.model` (carga real),
   `c1.piper.phonemes`, `c1.piper.inference`, `c1.piper.wav`, `c1.player.prepare`, `c1.player.play`.
3. `captura.sh traza V01-repetir 20` y repite la muestra: sin `c1.piper.model`, con
   `c1.n.model.reuse` en `:piper`.
4. `captura.sh piper-frio`, luego `captura.sh traza V01-motor-frio 30` y pulsa la muestra: modelo en
   frío con el paquete instalado y sin proceso `:piper`.
5. Vuelve al inicio del teléfono, `adb shell am kill $PKG`, abre la app y
   `captura.sh traza V01-reabrir 30` con la muestra. Comprueba que funciona sin red en todos los pasos.

## V02 · Rosario en español con Sharvard 0 y 1

1. Ajustes → Voz de lectura: español, guía Sharvard masculina (locutor 0), respuesta Sharvard
   femenina (locutor 1), diálogo, velocidad 1,0. Misterio del día cualquiera, anotado.
2. Abre el Rosario en el anuncio del primer misterio y activa Escuchar.
3. `captura.sh traza V02-decena 300`. Pulsa Siguiente solo cuando termine la respuesta de cada
   paso, hasta la oración de Fátima. Anota cuentas, campanilla y vibración: deben ser las de siempre.
4. Mide la memoria al terminar: `captura.sh memoria V02-tras-decena`.
5. Los cinco misterios: una traza por decena (`V02-decena-2` … `V02-decena-5`) y otra para la
   conclusión, para que cada archivo sea manejable. Para el motor frío, `captura.sh piper-frio`
   antes de la primera.
6. Qué leer: tiempo del toque (evento de entrada) a `c1.player.play` de V, que incluye los 350 ms de
   campanilla; hueco entre el final de `c1.player.play` de V y el comienzo del de R, que nunca puede
   bajar de 900 ms; recuento de `c1.piper.request`, `c1.piper.connect` y `c1.voice.language` por paso.
   En la base se esperan una conexión por petición, un `c1.voice.language` y un `c1.voice.inventory`
   por paso. Contrasta las 130 peticiones del subconjunto de F1B en la pasada completa.
7. Repite con voz Android sola en ambos papeles (mismo procedimiento) para comparar.

## V06 · Capítulo bíblico, Misa y novena larga

1. Biblia: un capítulo largo con nombres propios (por ejemplo Génesis 10 o Mateo 1) en la edición
   habitual. `captura.sh traza V06-biblia 180` y pulsa Escuchar desde el primer versículo.
   Qué leer: `c1.queue.gap` (260 ms entre pasajes) y el hueco real entre el final de un pasaje y el
   comienzo del siguiente; texto completo, resaltado y orden.
2. Misa del día: `captura.sh traza V06-misa 240` con Escuchar en las lecturas. Mismo análisis y
   orden de lecturas y títulos.
3. Novena larga con puntuación abundante: `captura.sh traza V06-novena 240`. Busca fragmentos
   cercanos a 260 caracteres (varios `c1.voice.part` seguidos en el mismo paso) y verifica a oído que
   no se pierde ni se repite ninguna palabra en los cortes.

## U01 · Inicio en frío y retorno

1. `captura.sh arranque 20` registra `LaunchState`, `TotalTime` y `WaitTime` de 20 arranques sin
   forzar la detención. Repite con y sin red.
2. Para ver el detalle de un arranque: `adb shell input keyevent KEYCODE_HOME; adb shell am kill $PKG`,
   luego `captura.sh traza U01-frio 15` y abre la app desde el icono durante la grabación.
3. Retorno en caliente: con la app en segundo plano, `captura.sh traza U01-retorno 10` y vuelve
   desde recientes. Comprueba destino, idioma, calendario y datos, y que no hay doble navegación.
4. Repite con un widget y desde un recordatorio si están configurados.

## Lo que no hace este procedimiento

No sustituye la escucha humana (hoja en `docs/projects/rendimiento/escucha/plantilla-escucha.md`),
no mide autonomía en sesiones breves y no valida actualizaciones sobre la app personal.
