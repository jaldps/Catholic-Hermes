# Mi Oratorio · Fase 3

Encargo: [ORATORIO-COORDINATOR-REQUEST-F3](../../tasks/ORATORIO-COORDINATOR-REQUEST-F3.md). Base: CatholicGPT en f1b0ef75.

## Hecho

### Acceso
- Tarjeta «Mi oratorio» en Explorar (`MoreScreen.kt`), en vertical antes de «Descubre» y en horizontal en la columna izquierda. Abre `OratoryActivity` en el idioma de la app. Ilustración: `heroes/lumen/night.jpg`, ya acreditada en el manifiesto de Lumen.
- Se retiraron solo los accesos `nav_oratory` y `novena_oratory` de `PrayersAndNovenasScreen.kt`, que queda igual que en CatholicGPT.
- Atrás cierra primero el panel abierto (galería, luego ajustes) y después vuelve a Explorar, que conserva su posición porque la actividad se superpone.
- El texto de la escena sigue la escala de fuente del sistema (85 % a 200 %).

### Fondos
- `tools/build_oratory_catalog.py` genera `assets/oratory/catalog.json`: 261 fondos con id estable, categoría, foco del rostro y crédito. Categorías: negro OLED 1, Trinidad 4, Jesús 55, María 55, José 2, santos de las novenas 19, santoral 110, contemplativos 15. Las 26 correspondencias de `novena.js` pasan al catálogo, sin duplicados; se excluyeron 93 imágenes genéricas o dudosas. Detalle en [catalog-report.md](catalog-report.md). Las imágenes se reutilizan en su sitio, sin copias.
- `novena.js`, el parámetro de novena y la excepción de guardado desaparecen. Santa Rita (y cualquier santo de novena) se elige y se guarda como cualquier fondo.
- Las preferencias antiguas (`oratory1`, fondo por posición) migran a `oratory2` con ids estables.
- Galería con miniaturas de carga diferida, categorías, búsqueda, favoritos y contador. Ajustes de oscuridad, desenfoque, brillo y encuadre horizontal y vertical, con «Proteger rostros» que mantiene el foco de cada obra dentro de un margen seguro en vertical y horizontal.
- «Mis ambientes» guarda vela, fondo, luz, ajustes y los dos canales de sonido por separado. Activar uno restaura la mezcla; nunca suena al abrir. Es distinto de favoritos.

### Experiencia
- Se mantienen las cinco velas y el dibujo de la llama de la fase 2.
- Modo libre y tiempo de silencio con pausa, reanudación y final silencioso. Nueva opción «Mantener la pantalla encendida» en modo libre. La pantalla solo se mantiene encendida con la vela encendida y la página visible, y se libera al pausar, terminar o salir. No hay progreso de oración.
- Textos en ES, EN y PT.

### Sonido
- Dos canales independientes, «Sonidos de vela» y «Música de fondo», cada uno con lista, «Ninguno», activación y volumen propios. Cambiar pista o volumen en uno no interrumpe el otro. Apagar la vela silencia solo los sonidos de vela; la música sigue hasta que se apague, se pause o termine el tiempo. Ver [sonido.md](sonido.md) para pistas, fuentes y licencias.

### Grabaciones incorporadas a «Música de fondo»

Las dos primeras opciones musicales son cantos gregorianos tradicionales en latín, sin acompañamiento. Las obras anónimas son de dominio público por antigüedad. Los enlaces al *Graduale Romanum* documentan el repertorio anterior a estas interpretaciones. No se incorporó una edición moderna de las partituras. La licencia de audio procede de la ficha de las grabaciones, que identifica expresamente las dos piezas y las tres configuraciones de micrófono.

| Obra y fuente histórica | Intérpretes | Fuente de la toma y licencia | Archivo incluido | Duración | Pico verdadero |
|---|---|---|---|---|---|
| **Vidi aquam**, antífona, Ez 47,1 · [Graduale Romanum, 1908, p. 2*](https://gregobase.selapa.net/chant/3744) | Mediae Aetatis Sodalicium, dir. Bruna Caruso, solista Francesca Provezza | [Mendeley Data V1, Ezekiel_sphere.wav](https://data.mendeley.com/datasets/8pfr827r8d/1) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | vidi.ogg · 1 333 345 bytes | 1 min 53,82 s | −5,0 dBTP |
| **Sicut cervus**, cántico, Sal 41,2–4 según la numeración de la fuente · [Graduale Romanum, 1908, p. 195](https://gregobase.selapa.net/chant/1395) | Mediae Aetatis Sodalicium, dir. Bruna Caruso, solista Carla Cesari | [Mendeley Data V1, Psalm41_sphere.wav](https://data.mendeley.com/datasets/8pfr827r8d/1) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | sicut.ogg · 2 712 532 bytes | 3 min 56,68 s | −5,6 dBTP |

**Crédito de las dos grabaciones.** Dario D’Orazio (2019), [*Anechoic recordings of Gregorian Choir*, Mendeley Data, V1](https://doi.org/10.17632/8pfr827r8d.1), publicado el 27 de mayo de 2019, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Coro Mediae Aetatis Sodalicium integrado por Anna Pia Capurso, Bruna Caruso (dirección), Carla Cesari, Dina Cucchiaro y Francesca Provezza. Reducción de ruido original de Matteo Cingolani. Al redistribuir, conservar título, responsables, fuente, licencia enlazada e indicación de cambios. La app incluye la atribución en Ambiente → Arte y créditos. *Sicut cervus* es aquí la melodía litúrgica gregoriana, distinta del motete de Palestrina.

**Adaptación de Catholic1.** Tomas estéreo Schoeps KFM6 de 24 bits y 44,1 kHz. Recorte de extremos, filtro de graves, reverberación estéreo generada sin muestras de terceros, ganancia constante hasta −21,5 LUFS integrados en ambas pistas y codificación Ogg Opus estéreo a 48 kHz. Se mantuvieron las respiraciones. El último segundo de la reverberación se superpone al inicio y el empalme cae antes del primer ataque. El reproductor repite directamente el resultado. Se evita copiar el PCM y se retira de caché el canto anterior al cambiar de música. El archivo largo ocupa hasta unos 87 MiB decodificado a 48 kHz. Las cargas de música se serializan para evitar decodificaciones simultáneas. Al cambiar de canto pueden coexistir brevemente ambos búferes (unos 128 MiB). Comprobar en teléfonos de memoria limitada.

**Reproducción del proceso.** Descargar y extraer el [ZIP original](https://data.mendeley.com/public-api/zip/8pfr827r8d/download/1). Ejecutar `python tools/prepare_oratory_chants.py DIRECTORIO_DE_WAV` con NumPy, SciPy y FFmpeg con libopus. El script comprueba los SHA-256 de los WAV obtenidos del [manifiesto de la versión 1](https://data.mendeley.com/public-api/datasets/8pfr827r8d/files?folder_id=root&version=1). Medir los Ogg decodificados con `ffmpeg -i ARCHIVO.ogg -af ebur128=peak=true -f null -`.

### Pruebas
- `node tools/check_oratory_model.js`: catálogo, migración, datos dañados, Santa Rita, búsqueda, favoritos, ambientes, encuadre, bucle idéntico al de la fase 2 y mezclador con las cuatro combinaciones y selección rápida de cantos. Pasa.
- `NODE_PATH=… node tools/check_oratory_dom.js` (jsdom): la página completa en ES, EN y PT, orden de Atrás, galería, ajustes, cuatro combinaciones de audio e independencia de canales, guardar y recuperar ambientes, pantalla encendida, silencio al pausar y al volver, movimiento reducido. Pasa.
- El flujo `Oratory check` de GitHub ejecuta estas pruebas, `tools/check_oratory.py` en Chromium con capturas y una compilación de depuración con clave desechable en cada cambio de la integración.
- `tools/check_oratory.py` en Chromium: reproducción de ambos cantos en estéreo, continuidad del empalme, retirada del canto anterior de la caché, independencia de la vela, enlace de atribución y capturas en ES, EN y PT. Pasa.

## Pendiente

- Revisar a ojo las capturas de ES, EN y PT en vertical y horizontal que deja `Oratory check` como artefacto «oratory-screenshots». La compilación de depuración y `tools/check_oratory.py` en Chromium pasan en ese flujo, pero la crítica independiente fue solo de código.
- Refinar los bordes de la llama: necesita ver la escena renderizada.
- Pruebas en Android físico: sesión de un minuto, rotación, TalkBack, texto grande, movimiento reducido, bloqueo, consumo, `oratory://awake`, audio, llamadas y auriculares.
- Descargas opcionales y ampliación a órgano o polifonía grabados con licencias verificadas. Los dos cantos ya están disponibles sin conexión.
- Pérdida del foco de audio y desconexión de auriculares: Android no avisa a la escena, así que el sonido no se detiene solo en esos casos. Hay que probarlo en un teléfono y, si hace falta, atenderlo en `OratoryActivity`.
- La galería carga las obras completas como miniaturas, con carga diferida. Conviene medir memoria y desplazamiento en un teléfono modesto y, si va lento, generar miniaturas pequeñas.
- Al abrir, la escena muestra negro un instante hasta leer el catálogo.
- Versión publicable con la firma y el paquete actuales, SHA y enlace al APK.
