# Matriz de evidencia por encargo · F4b

[Validación](../04-validacion.md) · [Guion de teléfono](guion-telefono.md) · [Estado](../ESTADO.md)

Fecha de corte: 19 de diciembre de 2026, sobre `ext/perf-integracion` en `3722016d` (fases 1, 2 y 3
integradas, con los arreglos de la crítica de fase 2; Perf check 50426179683 verde). Primera versión
del 18 de diciembre sobre `caa8a820`. Referencia: 2.6.15 código 96 `c7983e84`, instrumentada en `939334db` (F4a).

**Regla de lectura.** `04-validacion.md` exige separar automatización, escucha, dispositivos y
actualización, y no permite afirmar que la calidad se conserva sin verificación funcional en
teléfono y escucha humana. Hoy no hay ninguna medida de teléfono ni ninguna hoja de escucha: toda
cifra de los informes es de Robolectric con motor simulado y reloj virtual (cuentas y estructura de
esperas), o de Chromium de escritorio (F2D). Por eso ningún bloque puede ser «aceptable» en
conjunto todavía. Nada de esta matriz es un resultado inventado: cada celda cita su fuente o dice
«pendiente».

Veredictos: «aceptable», «requiere cambios», «pendiente de evidencia».

## Resumen

| Bloque | SHA código · informe | Automatización (CI) | Crítica independiente | Escucha | Dispositivo | Actualización | Veredicto preliminar |
|---|---|---|---|---|---|---|---|
| F4a · referencia | `939334db` · `8946a2fe` | aceptable: 50208931163, 50210280226 | aceptado por el coordinador | control de la base pendiente | pendiente | no aplica | referencia válida para comparar; cifras físicas pendientes |
| F1A · voces e inicio (+ arreglo) | `d13e474b` + `d98c889a` · `2189968d`, `d9643f85` | aceptable: 50214945436, 50220281397 | hecha; 2 arreglos integrados | pendiente | pendiente | pendiente | **pendiente de evidencia** |
| F1B · caché | `22217212` · `324f46b8` (conectada por F1C) | aceptable: 50214037371 (y conectada en 50224854255) | hecha: aceptable | pendiente (repetición de la misma toma) | pendiente | pendiente | **pendiente de evidencia** |
| F1C · reproducción (+ arreglo) | `eead88da` + `9cd0bce6` · `2d41b1c0`, `f0e6935e` | aceptable: 50224854255, 50314183205 | hecha; arreglos integrados | pendiente | pendiente | pendiente | **pendiente de evidencia** |
| F1D · lectores y experiencia | `4f623b7a` · `f94c80dc` | aceptable: 50266359662; arreglo 50413749847 | hecha: 1 importante (aviso a TalkBack en cada paso) y 1 menor, arreglados en `7b6eb36`; capturas pendientes | pendiente | pendiente | pendiente | **pendiente de evidencia** |
| F2A · inicio | `f4296407` · `8bb94edc` | aceptable: 50324131061, 50326531608; prueba añadida 50413749847 | hecha: aceptable | no aplica (sin audio) | pendiente | pendiente | **pendiente de evidencia** |
| F2B · lectura | `2e8b2a99` (app igual desde `054737d5`) · `9e13787f` | aceptable con nota: verde en 50387153437, 50390237045 y arreglo 50418669967 (dos veces); el intermitente de 1 de 11 no reapareció en 74 recorridos, causa sin hallar | hecha: 2 importantes (interruptor apagado ≠ 2.6.15; búsqueda con respuesta anterior) arreglados en `a9c9e1d` | no aplica (sin audio) | pendiente | pendiente | **pendiente de evidencia** |
| F2C · interfaz | `4e026fea` · `27b72d30` | aceptable con nota: 50327342288 y 50329472708 con 249/250 (fallo previo demostrado en 2.6.15); integración verde sin esa clase | hecha: aceptable; prioridad de la imagen en primer plano arreglada en `7b6eb36`; capturas pendientes | no aplica | pendiente | pendiente | **pendiente de evidencia** |
| F2D · oratorio | `78a74ba0` · `02692021` | aceptable: 50215579247, Perf oratory 50215579366 | hecha: correcto | pendiente (empalmes) | pendiente (memoria WebView, espera al reencender) | pendiente | **pendiente de evidencia** |
| F3 · compilación | `397aa58e` · `d97dc6a2` | aceptable: Perf check 50402414752, Perf build lab 50402414713; compilación normal idéntica byte a byte | revisada por el coordinador | no aplica | humo en emulador de A/B/C; teléfono pendiente; D/E solo plan | B01 pendiente | **pendiente de evidencia** (medidas A/B/C en teléfono, síntesis Piper con C) |
| Integración F1 + F2 + F3 | `3722016d` | aceptable: Perf check 50426179683 verde | crítica de fase 2 hecha y arreglos integrados | pendiente | pendiente | pendiente | **pendiente de evidencia** |

Ningún bloque merece hoy «requiere cambios» por lo que muestran el código y la CI: no hay una
regresión demostrada. Eso puede cambiar con teléfono, escucha o la crítica pendiente.

## Detalle por bloque

### F4a · referencia instrumentada

- **Automatización.** Verde en `939334db` (50208931163) y en el commit del informe (50210280226).
  Fija invariantes (orden V → R, texto completo, 350/900 ms, troceo ≤ 260) y cotas «no peor que la
  base» en `NarrationBaselineTest` y `RosaryFormulaBaselineTest`, que siguen verdes en todos los
  bloques posteriores.
- **Pendiente.** Escucha de control de la base (app personal 2.6.15, solo escuchar: no se instala
  nada), tabla base en teléfono (V01, V02, V06, U01, memoria), validación de `resumen.py` con una
  traza real.

### F1A · idioma idempotente, inventario, conexión compartida, preparación en la campanilla

- **Automatización: aceptable.** 50214945436 (15 clases, 94 pruebas) y arreglo 50220281397 (20
  clases, 133 pruebas). Por decena: idioma, inventario, reconstrucciones y comprobaciones de 15/15/15/87
  a 0/0/0/0; conexiones de 27 a 1 por sesión; tiempos simulados sin cambio (790/1 340 ms).
- **Crítica.** Hecha (solo lectura): exigía plazo de conexión y no liberar con peticiones en curso;
  corregido en `d98c889a` con pruebas.
- **Escucha: pendiente.** Por diseño no cambia texto, orden, pausas ni motor; eso no sustituye la escucha.
- **Dispositivo: pendiente.** V02 (contadores reales por paso), V01 motor frío, memoria y vida de
  `:piper` enlazado hasta 30 s, estabilidad con pantalla apagada (V08), `:piper` matado (V09),
  vuelta de Ajustes (V04).
- **Actualización: pendiente** (B01).
- **Veredicto: pendiente de evidencia.** Razón: sin teléfono no se sabe la latencia ni la memoria
  del enlace persistente. `prepareOnIntent` sigue apagado y no debe encenderse sin la medida de V01.

### F1B · caché de audio generado

- **Automatización: aceptable.** 50214037371 (88 pruebas); caso cuantitativo 130 → 6 síntesis y 124
  aciertos, segunda pasada 0, en ES/EN/PT y cuatro misterios (productor ficticio). Conectada a la
  reproducción en F1C (50224854255), con la identidad por compilación instalada.
- **Crítica.** Hecha: aceptable.
- **Escucha: pendiente, riesgo específico.** Con la caché, las diez avemarías de una decena son la
  misma toma (VITS añade ruido estocástico y hoy cada una suena algo distinta). Puede sonar
  mecánico: es exactamente lo que la escucha debe decidir (guion §5, punto 3). Si se percibe
  monotonía nueva, el informe describe variantes de toma, no implementadas.
- **Dispositivo: pendiente.** Tamaño real por juego de voces, acierto en caché (petición → primer
  sonido), V07 (sin audio obsoleto), V10 (borrado y texto ficticio).
- **Actualización: pendiente.** Esperado por diseño: una actualización retira el audio guardado
  (clave con `versionCode`/`lastUpdateTime`) y conserva voces y ajustes. No probado.
- **Veredicto: pendiente de evidencia.** Razón: la naturalidad de la repetición solo se juzga
  escuchando.

### F1C · preparar antes de reproducir y caché conectada

- **Automatización: aceptable.** 50224854255 (147 pruebas) y arreglo 50314183205 (228 pruebas).
  Con motor simulado F4a: V de 790 a 440 ms, V → R de 1 340 a 940 ms (respiración de 900 intacta),
  huecos de anuncio de 440 a 40 ms; con los dos interruptores apagados, idéntico a 2.6.15. La
  integración con el arreglo de F1A falló una vez por una prueba con hilos reales y reloj virtual
  (50227560548 en `3a89b717`), corregida en la prueba (`d29fbf5e`, 50262708238); sin cambio de app.
- **Crítica.** Hecha: un fallo importante (pista fallida → voz Android) y menores; corregidos en
  `9cd0bce6`.
- **Escucha: pendiente.** Decena seguida y capítulo: que R nunca se adelante y que el «Amén» no se
  corte.
- **Dispositivo: pendiente.** Latencia real de síntesis y `MediaPlayer.prepare`, memoria del
  fragmento preparado, V02, V05, V08, V09.
- **Actualización: pendiente.**
- **Veredicto: pendiente de evidencia.** Razón: el beneficio y la ausencia de regresión audible
  solo se demuestran en teléfono y con escucha.

### F1D · lectores, «Preparando voz…» y Ajustes

- **Automatización: aceptable.** 50266359662 (219 pruebas; tres clases fallaron al descargar su
  entorno y pasaron en el reintento previsto). Rosario: V del paso siguiente de 600 a 350 ms
  simulados; capítulo: pasajes 2 y 3 a 0 ms de espera simulada; indicador nunca visible por debajo
  de 250 ms ni en campanilla o respiración.
- **Crítica: pendiente.** ESTADO.md registra la crítica de F1D como en curso; además falta la
  crítica de interfaz con capturas que exige AGENTS.md (indicador y Ajustes en ES/EN/PT, día/noche,
  texto grande, apaisado). Riesgo señalado por el propio informe: «Preparando voz…» puede cortarse
  con puntos suspensivos en anchos justos.
- **Escucha: pendiente.** Decena y capítulo (A = `d29fbf5e`, B = `074e526f` o posterior).
- **Dispositivo: pendiente.** V02, V05, V06, V10, frecuencia y duración del indicador, coste de la
  pista que se prepara aunque no se pulse Siguiente.
- **Actualización: pendiente.**
- **Veredicto: pendiente de evidencia.** Razón: crítica independiente, capturas, teléfono y escucha.

### F2A · arranque y avisos

- **Automatización: aceptable.** 50324131061 y 50326531608. Redibujo de widgets fuera del hilo
  principal con las mismas difusiones y alarma; volver de Ajustes: de 2 a 1 pasada de avisos con las
  mismas alarmas. Puntos 3 y 4 de la ficha sin cambio, justificado.
- **Crítica: pendiente** (ESTADO.md).
- **Escucha: no aplica.**
- **Dispositivo: pendiente.** U01 completo (frío, caliente, desde recordatorio, vuelta de Ajustes,
  0 y varios widgets, idioma guardado distinto).
- **Actualización: pendiente** (alarmas y widgets tras actualizar, B01).
- **Veredicto: pendiente de evidencia.** Razón: la ganancia en milisegundos y la ausencia de
  destello o doble navegación solo se ven en teléfono; falta la crítica.

### F2B · concordancias y búsqueda

- **Automatización: pendiente de evidencia.** Verde en 50387153437, 50390237045 y 50373011178
  (376 pruebas). Pero `CrossReferencesUiTest.planDayReadingOpens…` venció una espera de 40 s una vez
  en 11 recorridos (50375873190) con el mismo código de app, causa no identificada. El informe
  sostiene que ese recorrido no usa la lectura asíncrona de F2B; falta demostrarlo repitiendo el
  mismo recorrido sobre la base (`cb50cd4d`) con N comparable. Dos intermitentes más vistos
  (`AppNavigationTest` con dos nodos «Inter», `ReadingPlansUiTest` fuera de la lista).
- **Crítica: pendiente.**
- **Escucha: no aplica.**
- **Dispositivo: pendiente.** U02 (primer toque, desplazamiento, estudio, diez cambios, búsqueda por
  partes, memoria tras diez capítulos).
- **Actualización: pendiente.**
- **Veredicto: pendiente de evidencia.** Razón: intermitente sin causa, crítica y teléfono.

### F2C · armazón, imágenes y memoria

- **Automatización: aceptable con nota.** 50327342288 (código) y 50329472708 (informe) terminan en
  fallo por `RetainedNavigationTest.ordinaryPrayerReaderHidesDockAndRestoresItOnBack`, que falla igual
  en 2.6.15 sin cambios (50332463780 sobre `c7983e84`, 50332476240 sobre `d29fbf5e`); 249/250 y
  ninguna clase nueva falla. La integración posterior (50365068330 en `cb50cd4d`) es verde con esa
  clase fuera de la lista. Contadores: comprobaciones de existencia y `manifest.json` a 0 en vueltas
  con memoria; 0 composiciones del armazón por guardado; 1 decodificación compartida en vez de 2.
- **Crítica: pendiente** (con capturas, AGENTS.md).
- **Hallazgo sin cambio.** Cuatro imágenes se redecodifican en cada vuelta (caché de 24 MiB
  insuficiente para los héroes del recorrido): cabecera vacía un instante al volver. Es previo; la
  decisión (más memoria o decodificar al ancho pedido) requiere la medida de U03.
- **Dispositivo: pendiente.** U03 (fotogramas fuera de plazo y P95 a 60/120 Hz, memoria tras cinco
  vueltas), preparación de la miniatura del Rosario frente a la voz (V05).
- **Actualización: pendiente.**
- **Veredicto: pendiente de evidencia.** Razón: crítica, fotogramas y memoria reales.

### F2D · Mi oratorio

- **Automatización: aceptable.** Perf check 50215579247 y Perf oratory 50215579366 (modelo, página,
  Chromium, recorrido de memoria). En Chromium de escritorio: pico durante diez cambios de unos
  956 a 320 MiB, −105 MiB tras apagar la música y −102 MiB tras salir. No son cifras de Android.
- **Crítica.** Hecha: correcto, pendiente de medir en teléfono.
- **Escucha: pendiente.** Dos empalmes reales por canto, con y sin vela, altavoz y auriculares.
- **Dispositivo: pendiente.** PSS de la app y del renderizador WebView (O01), y la espera nueva al
  volver a encender tras más de 30 s o tras pausa (antes inmediata): debe aceptarla el propietario.
- **Actualización: pendiente** (ambientes guardados en `oratory2` tras actualizar).
- **Veredicto: pendiente de evidencia.** Razón: escucha de empalmes y medida en Android.

### F3 · compilación (marcador)

Sin entrega a la fecha de corte (en curso en `ext/perf-build`). Al recibirla: matriz A–E, inspección
de cada APK (`03-compilacion.md`), B01 en laboratorio, comparación de V02/U01 frente al candidato A,
y verificación de que la firma desechable difiere de la pública. La identidad real queda pendiente
de un ensayo autorizado.

## Qué decide el veredicto final

1. Entrega de F3 con el paquete de laboratorio y compilaciones de R y C8 (y cortes para aislar).
2. Crítica independiente de la fase 2 (F2A, F2B, F2C) y de F1D, con capturas para F1D y F2C.
3. Teléfono: casos del [guion](guion-telefono.md), como mínimo V01, V02, V06 y U01 con N = 20 donde
   corresponde, más V05, V08, V09, V10, U02, U03, O01 y B01.
4. Escucha A/B en ES, EN y PT (decena, coronilla, capítulo, empalmes del oratorio), con la hoja.
5. Para F2B, repetir sobre la base el recorrido intermitente con N comparable.
6. Ensayo de actualización entre dos compilaciones de laboratorio compatibles (B01).

Con eso, cada fila pasa a «aceptable» o «requiere cambios» por separado en automatización,
escucha, dispositivo y actualización, con SHA y razón, y el revisor independiente emite el dictamen.

## Nota al pie: integración

`caa8a820` (F2B integrada): Perf check 50393269718, verde. Integraciones anteriores: `d29fbf5e` 50262708238, `074e526f`
50270365207, `8d856a2e` 50318553807, `cb50cd4d` 50365068330, todas verdes.

## Dictamen al 19 de diciembre de 2026

- **Automatización y crítica independiente: aceptables** para F1A, F1B, F1C, F1D, F2A, F2B, F2C, F2D
  y F3 en `3722016d`. Todos los bloqueos e importantes de las tres críticas están corregidos con
  pruebas; cada conducta nueva se apaga en memoria y vuelve a la de 2.6.15.
- **Calidad de la oración (escucha), teléfono y actualización: pendientes de evidencia** en todos los
  bloques. Sin ellas no se puede afirmar que la experiencia se conserva, solo que nada en el código ni
  en la CI muestra una regresión.
- **Ningún bloque requiere cambios** con la evidencia actual. Vigilar el intermitente de
  `CrossReferencesUiTest.planDayReadingOpens…` y el de `AppNavigationTest[SANCTUARY]`.
- **No se publica nada.** Ni subida de versión ni APK: requiere el sí explícito del propietario y,
  antes, al menos V01, V02, V06, U01 en teléfono con el paquete de laboratorio y la escucha A/B.
