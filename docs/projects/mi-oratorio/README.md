# Mi Oratorio

Sección independiente de Catholic1. Se abre solo desde la tarjeta «Mi oratorio» de Explorar. El estado de la fase 3 está en [fase-3.md](fase-3.md), las fuentes de sonido en [sonido.md](sonido.md) y el catálogo de fondos en [catalog-report.md](catalog-report.md). Lo que sigue es el informe histórico de las fases 1 y 2; sus accesos desde Orar y Novenas ya se retiraron.

## Velas, llamas y luz (diciembre de 2026)

- **Diez velas propias**, sin fotografías de terceros. `tools/oratory_scene/candles.py` las modela y las dibuja siguiendo el recorrido real de la luz (Blender Cycles): la cera deja pasar la luz por dentro, el vidrio la tiñe y la refleja, y el charco de cera brilla. `pack.py` las guarda en `assets/candles`.
- **Tres dibujos por vela:** apagada, encendida con la llama hacia la izquierda y hacia la derecha. La llama viva decide cuánto se ve de cada uno, y así la cera se ilumina con ella. El teléfono solo mezcla imágenes: no calcula luces.
- **Seis llamas** (`assets/oratory/flame.js` y `OratoryFlame.kt`, con las mismas cuentas): Natural, Recogida, Respiración pausada, Danzante, Viva y Chispeante. «Llama quieta» y la reducción de movimiento del sistema las detienen.
- **Luz en la escena:** halo, motas de polvo y la imagen de fondo iluminada desde donde esté la vela, con la caída natural de la luz. La vela no lleva piso: solo la sombra suave de su pie, que se mueve con ella.
- **Fuera del oratorio** se usan la misma vela y la misma llama. La luz mueve la imagen, nunca el texto.
- **Medir:** la página con `?stats=1` muestra fotogramas por segundo y tiempo de dibujo.

## Fase 1

Base de CatholicGPT en f1b0ef75 (2.6.14). Orar → Oraciones → Mi oratorio, debajo de Ayúdame a orar. La actividad privada abre una escena local con WebViewAssetLoader. Las preferencias visuales y el volumen se guardan en el dispositivo. Cada visita comienza en silencio.

Cinco velas, fondo negro o cuatro obras ya incluidas, llama interactiva, reducción de movimiento, luz, tamaño, brisa, oscuridad y desenfoque. El sonido de 13-Lilianna (Pixabay 339825) se repite con un segundo de fundido cruzado. Las fichas de autor y licencia de las fotos y del audio están en Ambiente → Arte y créditos. Quedan fuera los archivos de Envato sin licencia disponible y el selector de importación experimental del prototipo.

## Verificación

- Gradle con el bloqueo compartido, processDebugMainManifest y compileDebugKotlin correctos.
- python tools/check_oratory.py con Playwright y Chromium. Pasaron las pruebas de la escena en ES, EN y PT, cambio de vela y fondo, persistencia, sonido, pausa y movimiento reducido.
- Capturas de la escena en Chromium [vertical](pt.jpg), [horizontal](es-landscape.jpg) y [ajustes](en-settings.jpg). La revisión independiente detectó un selector truncado, una separación brusca del fondo horizontal y una transición bajo movimiento reducido. Se ampliaron los selectores y la fila de llama quieta, se suavizó la máscara y se desactivaron las transiciones en ese modo.
- Pendiente en Android físico comprobar navegación, rotación, audio al bloquear y volver, y consumo. Sin APK, integración ni cambio de versión.

## Fase 2 · Tiempo de silencio y novenas

En Ambiente, elegir 1, 3, 5, 10, 15, 20 o 30 minutos y pulsar Empezar. Sin iniciar el temporizador, el oratorio continúa libre. Al terminar se apagan la vela y el audio sin campana. La pausa conserva el tiempo en la sesión actual. Al salir de la actividad se descarta la sesión. El contador usa tiempo monotónico y Android recibe la petición de mantener la pantalla encendida solo mientras corre.

Las fichas de novenas con días disponibles ofrecen «Encender una vela». Hay 20 correspondencias explícitas con imágenes de santos y 6 con fondos de la fase 1 en novena.js. Se conserva la preferencia general si falta la ilustración. No se consulta la URL remota ni se marca progreso.

La crítica independiente detectó ambigüedad al pausar, un tiempo desactualizado y poca indicación de desplazamiento. Se corrigieron el estado del tiempo, el anuncio accesible de finalización y la señal de desplazamiento. [Ajustes](silencio.jpg) · [Santa Rita](rita.jpg) · [Entrega al Coordinador](../../tasks/ORATORIO-COORDINATOR-REQUEST-F3.md).
