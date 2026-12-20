# Mejoras 4 y 5 · Mi oratorio

Rama `work/m45`. Mejora 4: vela que se mueve, responde al movimiento, se apaga soplando y deja humo.
Mejora 5: selector de fondos con desplegable, Favoritos y «Personalizar» con una foto propia.

## Qué se hizo

### 4 · La vela

- **Moverla.** Se arrastra con el dedo desde el cuerpo de la vela. Un toque sigue apagándola o encendiéndola;
  pasa a ser arrastre a partir de 10 px. La posición se guarda en las preferencias de la escena
  (`oratory2.pos`, centro e inferior como fracciones de la pantalla) y se ajusta cada vez a la pantalla
  actual para que la vela y su llama queden siempre enteras, en vertical y en horizontal. Con el teclado,
  las flechas la mueven cuando tiene el foco (Mayús para pasos largos), con una descripción accesible.
  «Más ajustes de la vela» → «Restablecer posición». Arrastrar desde fuera del cuerpo sigue soplando la
  llama como antes.
- **Movimiento del teléfono.** `devicemotion` (sin permiso en el WebView). La llama se inclina en sentido
  contrario al movimiento con un muelle amortiguado y vuelve al reposo; también se inclina un momento al
  arrastrar la vela. Opción «Responder al movimiento», encendida por defecto; queda desactivada con
  «Llama quieta» o con movimiento reducido. El sensor solo se escucha con la vela encendida (o mientras
  sale humo) y la escena visible.
- **Apagar soplando.** Opción apagada por defecto, con la nota «Usa el micrófono solo para detectar el
  soplido; no se graba nada.». Con la opción activa, la vela encendida y la escena visible, se abre el
  micrófono sin cancelación de eco, supresión de ruido ni control de ganancia y se analiza cada 50 ms en el
  propio teléfono (FFT de 4096 puntos): nivel RMS, planitud espectral por bandas ponderada por energía
  (150–500, 500–1500, 1500–4000 Hz) y proporción de energía bajo 1 kHz. Un soplido es ruido fuerte,
  de banda ancha y grave sostenido ≥ 250 ms (se tolera una sola caída breve). La voz y un tarareo son
  tonales; un «shh» casi no tiene graves; una habitación está en silencio. Mientras suena cualquier
  sonido de la escena hace falta un soplido 2,5 veces más fuerte, porque el altavoz llega al micrófono.
  Al detectarlo se apaga igual que con el botón. El micrófono se cierra al desactivar la opción, al
  apagarse la vela, al ocultarse la página, al pausar la actividad y al salir. Si se deniega el permiso,
  la opción se desmarca y aparece un aviso breve.
- **Humo.** Al apagarse por cualquier vía (toque, botón, soplido, fin del tiempo de silencio) salen dos
  hilos de humo gris que suben, se ondulan, se ensanchan y se desvanecen durante unos 5 s, con la brasa
  del pabilo apagándose el primer segundo; el humo deriva con la inclinación si hay movimiento. Después
  el bucle se detiene y el lienzo queda vacío. Con movimiento reducido, una bruma suave que se desvanece
  en 1,5 s sin desplazarse.

### 5 · Fondos

- La cinta horizontal de categorías se sustituye por una fila: desplegable de categorías («Todos» por
  defecto y solo las categorías con fondos), botón «★ Favoritos» (conmutador con `aria-pressed`; mientras
  está activo el desplegable se atenúa y elegir una categoría lo apaga) y botón «Personalizar». Cabe en una
  línea a 360 px; con texto grande pasa a dos.
- «Personalizar» navega a `oratory://pick-image`. `OratoryActivity` abre el selector de fotos de Android
  (`PickVisualMedia`, solo imágenes, sin permisos de almacenamiento), decodifica fuera del hilo principal
  (ImageDecoder en Android 9+, que respeta la orientación EXIF; en 7–8, BitmapFactory con submuestreo y la
  orientación de `android.media.ExifInterface`), reduce el lado largo a 2048 px, guarda un JPEG de calidad 88
  en `files/oratory/custom.jpg` de forma atómica (temporal + renombrado) y llama a `onCustomBackdrop(<ms>)`.
  La carpeta se sirve en `https://oratory.invalid/custom/` con `WebViewAssetLoader.InternalStoragePathHandler`;
  es el mismo origen, así que la CSP (`img-src 'self'`) no cambia.
- La escena muestra «Mi imagen» la primera en la cuadrícula, la elige al instante y admite todos los ajustes
  de encuadre, brillo, oscuridad y desenfoque. Su presencia y versión se guardan (`oratory2.custom`), así que
  sobrevive a los reinicios. «×» en su tarjeta (dos toques) la quita: la escena vuelve a negro si estaba
  elegida, los ambientes que la usaban pasan a negro y Android borra el archivo (`oratory://remove-image`).
  Si la imagen no se puede leer, se olvida del mismo modo. En Chromium sin Android, «Personalizar» solo avisa
  de que funciona en la app.

## Archivos

- `app/src/main/assets/oratory/model.js`: preferencias nuevas (`motion`, `blow`, `pos`, `custom`), caída a negro
  de «Mi imagen», y funciones puras: `isDrag`, `clampPos`, `screenAxes`, `springStep`, `blowStep`/`blown`,
  `audioFeatures`.
- `oratory.js`: arrastre, teclado, inclinación de la llama, humo, micrófono, textos ES/EN/PT.
- `backdrops.js`: fila de filtros, «Mi imagen», `onCustomBackdrop`.
- `index.html`: lienzo `#smoke`, ajustes nuevos, fila `#filters` (sin `#chips`), CSS.
- `app/src/main/java/com/example/ui/screens/OratoryActivity.kt`: `oratory://pick-image` y `remove-image`,
  selector de fotos, guardado, `/custom/`, `WebChromeClient` con el permiso del micrófono.
- `OratoryMedia.kt`: tamaño de destino, submuestreo y regla del micrófono, puras.
- `AndroidManifest.xml`: `RECORD_AUDIO` con comentario y `android.hardware.microphone` no obligatorio.
- Pruebas: `tools/check_oratory_model.js`, `tools/check_oratory_dom.js`, `tools/check_oratory.py`,
  `app/src/test/java/com/example/OratoryMediaTest.kt` (añadida a `ci/pruebas.txt`).

## Decisiones

- Solo se puede arrastrar desde el cuerpo visible de la vela; el resto de la caja de la vela sigue haciendo
  brisa, como antes. Durante el arrastre, la llama se queda atrás y vuelve, igual que con el movimiento.
- La posición se guarda como fracción de la pantalla y se recorta en cada giro o cambio de tamaño, en lugar de
  guardar una posición por orientación.
- Las opciones de movimiento y soplido no forman parte de «Mis ambientes» (que guardan aspecto y sonido).
- «Apagar soplando» se recuerda: si está activa, al abrir el oratorio con la vela encendida el micrófono se
  abre solo (Android muestra su indicador verde).
- La tarjeta de «Mi imagen» no lleva estrella; se puede marcar como favorita desde «Fondo» en Ajustes.

## Privacidad del micrófono

El permiso se pide solo al activar «Apagar soplando». `onPermissionRequest` concede únicamente
`RESOURCE_AUDIO_CAPTURE` y solo a `https://oratory.invalid`; cualquier otra petición se deniega. Si Android
no tiene aún el permiso, se pide con `RequestPermission` y la petición de la página se concede o deniega según
la respuesta. El audio no se graba, no se guarda y no sale del teléfono: la escena no tiene red
(`blockNetworkLoads`) ni puente JavaScript, y solo lee niveles cada 50 ms para decidir si hubo un soplido.

## Qué comprobar en el teléfono

- **Soplido:** sensibilidad a 10, 20 y 40 cm; que hablar, cantar, toser, reír, la música de fondo y la vela
  con sonido no la apaguen; viento o ventilador cerca. Ajustar `BLOW` en `model.js` si hace falta.
- **Permiso:** primera activación (diálogo de Android), denegación (la opción se desmarca con aviso), permiso
  retirado luego en Ajustes, indicador verde solo con la vela encendida y la escena en pantalla.
- **Movimiento:** que la llama se incline al mover el teléfono en vertical y en horizontal (las dos rotaciones)
  y vuelva al reposo; nada con «Llama quieta» ni con animaciones desactivadas.
- **Arrastre:** que el toque siga apagando, que el arrastre no la apague, que la vela no se salga al girar, y
  con tamaño 65 % y 118 %. TalkBack: descripción y flechas con teclado.
- **Humo:** aspecto real, que pare a los ~5 s y que no quede consumo después.
- **Galería:** fila en una línea a 360 px; «Personalizar» abre el selector; fotos muy grandes (50 MP, panorámicas),
  HEIC, fotos giradas por EXIF, PNG transparentes; reemplazar, quitar, reiniciar la app, girar el teléfono.
  En Android 7–8, la orientación por EXIF.

## No verificado aquí

No hay SDK de Android en este entorno: el Kotlin no se compiló. jsdom y Playwright no están instalados: las
pruebas de página y de Chromium se escribieron para el flujo de CI y no se ejecutaron aquí.
`node tools/check_oratory_model.js` pasa.
