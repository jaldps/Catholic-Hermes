# Mi oratorio · Fase 1

Base de CatholicGPT en f1b0ef75 (2.6.14). Orar → Oraciones → Mi oratorio, debajo de Ayúdame a orar. La actividad privada abre una escena local con WebViewAssetLoader. Las preferencias visuales y el volumen se guardan en el dispositivo. Cada visita comienza en silencio.

Cinco velas, fondo negro o cuatro obras ya incluidas, llama interactiva, reducción de movimiento, luz, tamaño, brisa, oscuridad y desenfoque. El sonido de 13-Lilianna (Pixabay 339825) se repite con un segundo de fundido cruzado. Las fichas de autor y licencia de las fotos y del audio están en Ambiente → Arte y créditos. Quedan fuera los archivos de Envato sin licencia disponible y el selector de importación experimental del prototipo.

## Verificación

- Gradle con el bloqueo compartido, processDebugMainManifest y compileDebugKotlin correctos.
- python tools/check_oratory.py con Playwright y Chromium. Pasaron las pruebas de la escena en ES, EN y PT, cambio de vela y fondo, persistencia, sonido, pausa y movimiento reducido.
- Capturas de la escena en Chromium [vertical](pt.jpg), [horizontal](es-landscape.jpg) y [ajustes](en-settings.jpg). La revisión independiente detectó un selector truncado, una separación brusca del fondo horizontal y una transición bajo movimiento reducido. Se ampliaron los selectores y la fila de llama quieta, se suavizó la máscara y se desactivaron las transiciones en ese modo.
- Pendiente en Android físico comprobar navegación, rotación, audio al bloquear y volver, y consumo. Sin APK, integración ni cambio de versión.
