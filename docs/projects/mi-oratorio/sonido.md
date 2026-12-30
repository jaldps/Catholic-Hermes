# Mi Oratorio · Sonidos y música

Dos canales independientes: «Sonidos de vela» y «Música de fondo». Cada uno tiene su lista, «Ninguno», activación y volumen. Todo el audio se incluye en el APK y funciona sin conexión. Cada visita empieza en silencio.

El [amplificador de voz opcional](voz.md) permite escucharse en directo junto a las dos pistas. Se controla por separado y nunca se guarda en los ambientes.

## Pistas incluidas

| Canal | Pista | Archivo | Origen | Licencia |
|---|---|---|---|---|
| Vela | Vela encendida | sound/candle.mp3 | «Звук горячей свечи», 13-Lilianna, Pixabay 339825 (fases 1 y 2) | Licencia de contenido de Pixabay. Se conserva el bucle con fundido cruzado de 1 s. |
| Vela | Brasas suaves | sound/embers.mp3 | Pieza original de Catholic1 generada por `tools/render_oratory_music.py` | Propia del proyecto. Sin muestras ni grabaciones de terceros. |
| Música | Vidi aquam | sound/vidi.ogg | Mediae Aetatis Sodalicium, dir. Bruna Caruso · Dario D’Orazio (2019) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) |
| Música | Sicut cervus | sound/sicut.ogg | Mediae Aetatis Sodalicium, dir. Bruna Caruso · Dario D’Orazio (2019) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) |
| Música | Órgano sereno | sound/organ.mp3 | Original, 8 acordes en re dórico, ciclo de 64 s | Propia del proyecto. |
| Música | Bordón contemplativo | sound/drone.mp3 | Original, bordón de re y la, ciclo de 48 s | Propia del proyecto. |
| Música | Salmodia modal | sound/psalm.mp3 | Melodía modal original sobre bordón, ciclo de 37 s | Propia del proyecto. No cita ninguna melodía gregoriana existente. |
| Música | Incienso | sound/incense.ogg | Original: voces a boca cerrada que suben y se abren sobre un bordón, re menor, ciclo de 93 s | Propia del proyecto. |
| Música | El arpa del salmista | sound/harp.ogg | Original: arpa de tripa alrededor de una melodía, violas al fondo, la menor, ciclo de 86 s | Propia del proyecto. |
| Música | Claustro | sound/cloister.ogg | Original: ronda sin fin a cuatro voces, modo frigio de mi, ciclo de 117 s | Propia del proyecto. |
| Música | Campanas lejanas | sound/bells.ogg | Original: tres campanas en un valle, flauta y violas, fa lidio, ciclo de 104 s | Propia del proyecto. |
| Música | La lámpara del Sagrario | sound/lamp.ogg | Original: una viola que vela sobre el órgano más suave, sol menor, ciclo de 83 s | Propia del proyecto. |
| Dar gracias | Gracias, Señor | sound/thanks.ogg | Original: himno a cuatro voces, re mayor, ciclo de 84 s | Propia del proyecto. |
| Dar gracias | Alegría serena | sound/gladness.ogg | Original: arpa y flauta en tres tiempos, sol mayor, ciclo de 71 s | Propia del proyecto. |
| Dar gracias | Cántico de la mañana | sound/morning.ogg | Original: órgano, voces y campanas de fiesta, fa mayor, ciclo de 88 s | Propia del proyecto. |

Órgano, bordón, salmodia y brasas se sintetizan con numpy y se codifican con libmp3lame a 112 kbps. Cada archivo es un ciclo exacto con 2 s de margen periódico a cada lado, de modo que el bucle no depende del retardo del codificador. Comprobación del empalme sobre el MP3 decodificado: órgano y bordón 0,000, salmodia 0,001, brasas 0,084 (ruido).

Las ocho piezas en `.ogg` las compone y sintetiza `tools/oratory_scene/music.py`, sin muestras, grabaciones ni melodías citadas, y van en Opus a 88 kbps (unos 9 MB en total). Cada una es un círculo exacto: notas, reverberación y aire dan la vuelta por el final. Ninguna cierra: el último compás deja la casa y se apoya, a un paso, en la nota con la que empieza, sin frenarse y sin campana. El último medio segundo baja mientras sube el primero, que son las mismas notas (idea del dueño, aprobada por él en «Gracias, Señor» el 30-dic). `tools/check_oratory_music.py` lo mide en todos los bucles sobre el archivo ya decodificado: el salto en el empalme nunca supera un tercio del mayor salto que hay en el resto de la pieza, no hay silencios y el volumen es parejo. **Sin comprobar:** cómo suenan dentro de la app en un teléfono.

No se compraron ni se usan las tres pistas de Envato (TibaSFX y prosoundfx).

Las dos grabaciones proceden de [Mendeley Data V1](https://doi.org/10.17632/8pfr827r8d.1). Véanse los [créditos, cambios, fuentes históricas y preparación](fase-3.md#grabaciones-incorporadas-a-música-de-fondo).

## Otras candidatas pendientes de verificación

| Pieza | Intérprete o autor | Fuente | Licencia indicada | Estado |
|---|---|---|---|---|
| «Gaudeamus omnes» (canto gregoriano) | Usuario «christislord» | OpenGameArt, «Chant» | CC0 | Pendiente de verificar quién canta y de dónde procede la grabación antes de usarla. |
| Grabaciones del proyecto Musopen en Kickstarter | Varios | Musopen y la categoría «Musopen Kickstarter Project» de Wikimedia Commons | Dominio público según el proyecto | Repertorio sinfónico y de cámara; falta encontrar órgano o polifonía sacra y confirmar la licencia de cada archivo. |
| «Pater noster», «Ave Maria» (Schola Gregoriana) | Por confirmar | Wikimedia Commons | Por confirmar | No se pudo abrir la ficha para leer la licencia. |

Descartadas: las obras completas de órgano de Bach de James Kibbie (Universidad de Míchigan), porque su licencia CC BY-NC-ND 3.0 prohíbe el uso comercial y las obras derivadas, y un bucle editado lo es.

Para añadir una grabación verificada: copiarla en `assets/oratory/sound/`, crear el bucle con margen periódico, sumar su id a `MUSIC_TRACKS` en `model.js`, sus datos a `TRACKS` en `audio.js`, su nombre en los tres idiomas y su crédito en `oratory.js`.
