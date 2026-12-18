# Informe de F2C · Interfaz, imágenes y memoria

## Identidad

- **Responsable, rama y fecha.** Agente F2C, rama `ext/perf-ui`, 18 de diciembre de 2026.
- **SHA de referencia y dependencias.** Rama abierta sobre `074e526` (integración con F1D). Fusionada
  `origin/ext/perf-integracion` en `8d856a2` (merge `9c50a2d`): F1D (RosaryScreen, BibleScreen,
  AppComponents, AppPreparingRing) y el arreglo de F1C. **Código ensayado:** `4e026fe` (ver CI).
- **Hipótesis.** El armazón y las pantallas repiten en composición trabajo cuyo resultado no cambia
  (aperturas de archivos del APK, lectura de `manifest.json`, recomposición por estados que no se
  muestran) y algunas imágenes se dibujan vacías o se decodifican dos veces sin necesidad.
  **Señal que confirma cada causa:** un contador determinista (aperturas, decodificaciones,
  composiciones, fotogramas sin imagen) mayor que cero con el interruptor apagado. **Señal que la
  descarta:** el mismo contador a cero ya con el código previo. Toda causa sin prueba que la
  confirme queda sin cambiar.
- **Alcance.** `ui/MainApp.kt`, `ui/design/LumenFoundation.kt` (HeroCache, `rememberAssetBitmap`,
  `rememberFirstAsset`), `ui/components/ImageCredits.kt`, nuevo `ui/design/UiPerf.kt`. Sin reescritura
  de Compose, sin anotaciones de estabilidad, sin cambios en listas.
- **Archivos modificados.**
  - Propios: `ui/MainApp.kt`, `ui/design/LumenFoundation.kt`, `ui/design/UiPerf.kt` (nuevo),
    `ui/components/ImageCredits.kt` (componente de imagen: créditos).
  - **Compartido declarado:** `ui/screens/RosaryScreen.kt`, fuera de la parte de voz: una importación,
    la constante `ArtThumbWidthPx = 240` (el ancho que ya usaba `ArtThumb`, ahora con nombre y usado
    como su valor por omisión) y tres líneas tras `artPath` que llaman a `PrepareNextAssetBitmap`.
  - Pruebas nuevas: `UiJourneyMeasureTest`, `UiShellRecompositionTest`, `AssetDecodeSharingTest`,
    `AssetImageFirstFrameTest`, `RosaryArtPrefetchTest`. Lista de CI: `ci/pruebas.txt` (más
    `AppNavigationTest`, `RetainedNavigationTest`, `AssetImageReplacementTest`; `RosaryInteractionTest`
    ya estaba por F1D). No se quitó ninguna.
- **Aplazado deliberadamente.**
  - Tamaño de la caché de imágenes (24 MiB): la medición demuestra redecodificaciones en cada vuelta,
    pero corregirlo exige más memoria o menos resolución; decide el teléfono (ver «Hallazgo»).
  - Listas de santos y novenas: por lectura, las `LazyColumn` de `PrayersAndNovenasScreen` ya usan
    claves estables por elemento; no se midió desplazamiento (requiere teléfono). Sin cambios.
  - `ArtCredits` de `RosaryScreen` ya memoriza sus manifiestos por carpeta: sin cambios.
- **Condiciones de prueba.** GitHub Actions `Perf check` (Robolectric, SDK 34,
  `w411dp-h891dp-xhdpi`, gráficos nativos). Sin teléfono: ninguna cifra de tiempo ni de memoria
  física en este informe. La pausa de 20 ms antes de cada decodificación en `UiJourneyMeasureTest`
  solo sirve para que dos peticiones simultáneas se solapen; no se presenta como tiempo real.

## Revisión crítica del trabajo interrumpido

Del trabajo anterior (`1b1601a`…`d1a788c`) se conserva todo lo demostrado, con estas correcciones:

- `UiShellRecompositionTest` fallaba por diseño de la prueba: apagaba `narrowWriteStatusReads`
  después de la primera composición, cuando el armazón ya leía solo el valor derivado, así que la
  medida «antes» daba 0. Ahora se apaga antes de lanzar. Con eso la causa queda demostrada.
- `UiJourneyMeasureTest` afirmaba cero decodificaciones en vueltas posteriores: es falso (4 por
  vuelta, ver «Hallazgo»). Ahora registra qué imágenes se redecodifican y afirma que los interruptores
  no cambian ese conjunto. Corre con `shareDecodes` y `prefetchNextArt` apagados, medidos aparte.
- El comentario de `LandscapeListColumn` había quedado encima de la función nueva; repuesto.
- `UiPerf` declaraba interruptores del Rosario sin implementar; ahora están implementados y probados.
- La primera ejecución de CI (`50271495715`) no llegó a ejecutar pruebas: Maven Central devolvió 429.

## Causas, cambios e interruptores

Todos los interruptores están en `com.example.ui.design.UiPerf`, en memoria, encendidos por omisión.
Ponerlos a `false` devuelve la conducta previa en la siguiente composición o petición, sin reinstalar
ni borrar datos. Revertir el código: los commits de cada cambio son independientes.

| Interruptor | Causa demostrada | Cambio | Prueba |
|---|---|---|---|
| `cacheAssetExistence` | `rememberFirstAsset` abría en composición, en el hilo principal, cada candidato al volver a una pantalla | Se recuerda por proceso si un archivo del APK existe | `UiJourneyMeasureTest` |
| `cacheImageCredits` | Más leía y analizaba los tres `manifest.json` en composición en cada visita | Créditos leídos una vez por proceso | `UiJourneyMeasureTest` |
| `narrowWriteStatusReads` | El armazón leía el mapa completo de guardados: cada guardado corriente (guardando → guardado) recomponía `MainApp` | Lee un valor derivado (claves fallidas y revisión del último fallo); la hoja de recuperación aparece igual | `UiShellRecompositionTest` |
| `shareDecodes` | Dos peticiones simultáneas de la misma imagen y ancho (filas que comparten la ilustración de respaldo, la pintura preparada alcanzada mientras se decodifica) la decodificaban dos veces | Un cerrojo por imagen y ancho: la segunda espera y lee la caché. No hay trabajo compartido que cancelar: salir de un componente no detiene al otro | `AssetDecodeSharingTest` |
| `cachedOnRequestChange` | El estado de `rememberAssetBitmap` se conserva entre peticiones del mismo sitio; en el fotograma del cambio se ocultaba la imagen anterior y no se dibujaba nada aunque la nueva ya estuviera en caché | Ese fotograma lee la nueva de la caché. La anterior nunca se dibuja (sigue cubierto por `AssetImageReplacementTest`) | `AssetImageFirstFrameTest` |
| `prefetchNextArt`, `prefetchQuietMillis` (1 500 ms) | Al empezar una decena la miniatura del misterio se dibujaba vacía hasta decodificarse | Ver «Rosario» | `RosaryArtPrefetchTest` |

**Rosario.** `PrepareNextAssetBitmap` prepara solo la pintura del misterio siguiente distinto, al
ancho de la miniatura (240 px, unos 0,33 MiB). Espera 1,5 s desde el cambio de decena para que la voz
y la pintura actual vayan primero; empieza solo si la actual ya está decodificada, la siguiente existe
y no está en caché, y el sistema no informa de poca memoria (`MemoryInfo.lowMemory` o memoria
disponible por debajo del doble del umbral). Decodifica en el grupo compartido de dos hilos con
prioridad de fondo. Se cancela al salir del Rosario o cambiar de misterio o de serie (la clave del
efecto cambia); una decodificación ya empezada termina y solo llena la caché acotada. Nada se muestra
desde ella: la miniatura sigue pidiendo su propia petición. Coronillas y Divina Misericordia no
preparan nada (una sola pintura). Resolución, encuadre (`ArtThumb` sin cambios), créditos y
etiquetas de accesibilidad no cambian.

## Evidencia (CI, Robolectric; cuentas deterministas, sin tiempos)

Recorrido Inicio → Orar → Rosario → atrás → Leer → Más → Inicio, por vuelta (ejecución
`50323112204`, SHA `0644caa`, mensaje de diagnóstico; los commits posteriores no tocan estos caminos):

| Fase | Comprobaciones de existencia | `manifest.json` abiertos | Decodificaciones |
|---|---:|---:|---:|
| Arranque | 2 | 0 | 6 |
| Vuelta 1, sin memoria | 5 | 5 | 5 |
| Vuelta 2, sin memoria | 5 | 3 | 4 |
| Vuelta 1, con memoria (se llena) | 5 | 3 | 4 |
| Vuelta 2, con memoria | **0** | **0** | 4 |

| Caso | Antes | Después | Prueba |
|---|---|---|---|
| Composiciones del armazón por guardado corriente | ≥ 1 en cada uno de 3 guardados | 0, 0, 0 (y 0 del espacio de la pantalla) | `UiShellRecompositionTest` |
| Decodificaciones de una imagen pedida a la vez por dos componentes | 2 | 1 (mismo mapa de bits) | `AssetDecodeSharingTest` |
| Un componente sale durante la decodificación | — | el otro recibe su imagen, 1 decodificación | `AssetDecodeSharingTest` |
| Primer fotograma al pedir en el mismo sitio una imagen ya en caché | sin imagen | con la imagen nueva; ninguno con la anterior | `AssetImageFirstFrameTest` |
| Primer fotograma de la pintura del 2.º misterio | sin imagen | con imagen; 1 preparación | `RosaryArtPrefetchTest` |
| Preparaciones con poca memoria / tras salir del Rosario | — | 0 / 0 | `RosaryArtPrefetchTest` |

**Hallazgo sin cambio.** En cada vuelta se vuelven a decodificar las mismas cuatro imágenes
(`mary.jpg@720`, `sorrowful_1_agony.jpg@240`, `john.jpg@900`, `night.jpg@900`). Los héroes miden
1 000–1 080 px de ancho y, como `assetSampleSize` nunca baja del ancho pedido, se guardan casi a
tamaño completo (5–6 MiB cada uno); los del recorrido no caben juntos en los 24 MiB y el LRU expulsa
los más antiguos. En un teléfono de 1 080 px de ancho ocurrirá igual. Efecto: una decodificación
fuera del hilo principal y una cabecera vacía durante ella al volver a esas pantallas. Opciones (sin
aplicar): ampliar la caché (más memoria retenida) o decodificar exactamente al ancho pedido (ahorra
memoria solo en pantallas más estrechas que la imagen). Requiere medir en teléfono memoria frente a
fotogramas vacíos antes de decidir.

## Pruebas

- CI del código ensayado: `50327342288` (`Perf check`, SHA `4e026fe`): compila la app y las pruebas; 250 pruebas en 39 clases, 249 pasan. El único fallo es el previo de `RetainedNavigationTest` (abajo). Las cinco clases nuevas pasan: `UiJourneyMeasureTest` (1), `UiShellRecompositionTest` (1), `AssetDecodeSharingTest` (3), `AssetImageFirstFrameTest` (2), `RosaryArtPrefetchTest` (4). Por ese fallo previo la comprobación no queda en verde y no se genera el APK de depuración.
- **Fallo previo documentado aparte:** `RetainedNavigationTest.ordinaryPrayerReaderHidesDockAndRestoresItOnBack`
  falla en el paso `prayer_detail_our_father.assertIsDisplayed()` («The component is not displayed»).
  Falla igual en la integración sin F2C: rama de diagnóstico `ext/perf-ui-base-diag` (`7284d71` =
  `8d856a2` + solo esa clase en `pruebas.txt`), ejecución `50325190654`. En esta rama falló igual con
  todos los interruptores de F2C que existían entonces apagados (ejecución `50323112204`, copia temporal ya retirada). No se
  modificó la prueba. Las otras tres pruebas de la clase pasan. La rama de diagnóstico se puede borrar.
- Pasan, entre otras: `AppNavigationTest` (6), `AssetImageReplacementTest` (1), `RosaryInteractionTest`
  (12), `LandscapeRotationTest` (18), `NarrationBaselineTest`, `RosaryFormulaBaselineTest` y el resto de
  narración de F1.
- Las pruebas nuevas que crean un `LiturgicalTtsManager` usan `useInlineAudio(...)`.

## Comportamiento comprobado por pruebas o lectura

- Hoja de recuperación de preferencias: aparece al fallar un guardado con su botón de reintento
  (`UiShellRecompositionTest`). Con la hoja abierta, el indicador «guardando» sigue leyendo el mapa
  completo (como antes).
- Ninguna imagen de una petición anterior, ni un fotograma (`AssetImageReplacementTest`,
  `AssetImageFirstFrameTest`).
- Navegación, barra inferior y Atrás (`AppNavigationTest`, tres de cuatro de `RetainedNavigationTest`;
  el cuarto falla en la base). Rotación (`LandscapeRotationTest`). Rosario y coronilla
  (`RosaryInteractionTest`). Sin cambios en voz, textos, progreso ni hápticos.
- Contadores de `UiPerf`: solo números, en memoria, sin salida del dispositivo ni registros.

## Pendiente de teléfono (motivo: no hay dispositivo en este entorno)

Procedimiento con el APK de depuración de la ejecución final en el teléfono del propietario, perfil de
laboratorio, 60/120 Hz anotado, batería > 50 %, sin ahorro de energía, 20 repeticiones por condición:

1. **Fotogramas fuera de plazo y P95.** `adb shell dumpsys gfxinfo <paquete> reset`, recorrer
   Inicio → Orar → Rosario → atrás → Leer → Más → Inicio y desplazar Santos y Novenas 10 s cada una;
   `adb shell dumpsys gfxinfo <paquete>` → «Janky frames» y percentiles 50/90/95/99. Repetir con todos
   los interruptores de `UiPerf` a `false` (compilación de depuración con los valores cambiados o
   desde el depurador) y comparar. Para atribuir: traza Perfetto (`gfx`, `view`, `sched`, `dalvik`,
   `bitmap`) del mismo recorrido.
2. **Decodificaciones.** Contar `BitmapFactory` en la traza Perfetto, o leer `UiPerf.assetDecodes`
   con el depurador al final de cada vuelta. Esperado: igual número por vuelta con y sin cambios,
   salvo las preparaciones del Rosario (una por decena).
3. **Memoria tras navegar y regresar.** `adb shell dumpsys meminfo <paquete>` (PSS total, nativa,
   gráficos) antes del recorrido, tras 5 vueltas y 30 s después de volver a Inicio. Repetir con la
   caché de imágenes a 24 MiB (actual) y, como experimento, 40 MiB, para decidir el hallazgo.
4. **Rosario.** Rezar con voz dos decenas: confirmar que la miniatura del misterio siguiente aparece
   sin hueco, que el inicio de la voz de cada decena no se retrasa (traza `NarrationTrace` con y sin
   `prefetchNextArt`) y que con `adb shell am send-trim-memory <paquete> RUNNING_CRITICAL` no se
   prepara nada.
5. Vertical y horizontal, día y noche, texto grande y TalkBack en las mismas pantallas.

## Riesgos abiertos

- La preparación del Rosario usa la CPU 1,5 s después del cambio de decena, cuando F1C puede estar
  sintetizando el fragmento siguiente en `:piper`; es una decodificación de 240 px con prioridad de
  fondo, pero no se ha medido en teléfono.
- El cerrojo por imagen puede hacer esperar a un hilo del grupo de decodificación mientras otro
  decodifica la misma imagen; antes ese hilo la decodificaba también, así que la ocupación no crece.
- La memoria de existencia y de créditos dura lo que el proceso: correcto porque los archivos del APK
  no cambian sin reinstalar.

## Recomendación

Integrar los seis interruptores encendidos. Medir en teléfono los puntos anteriores, decidir el tamaño
de la caché con la cifra de memoria y revisar aparte el fallo previo de `RetainedNavigationTest`
(fuera de los archivos de F2C).
