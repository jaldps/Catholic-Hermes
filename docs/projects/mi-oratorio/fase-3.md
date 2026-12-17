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

### Pruebas
- `node tools/check_oratory_model.js`: catálogo, migración, datos dañados, Santa Rita, búsqueda, favoritos, ambientes, encuadre, bucle idéntico al de la fase 2 y mezclador con las cuatro combinaciones. Pasa.
- `NODE_PATH=… node tools/check_oratory_dom.js` (jsdom): la página completa en ES, EN y PT, orden de Atrás, galería, ajustes, cuatro combinaciones de audio e independencia de canales, guardar y recuperar ambientes, pantalla encendida, silencio al pausar y al volver, movimiento reducido. Pasa.
- El flujo `Oratory check` de GitHub ejecuta estas pruebas, `tools/check_oratory.py` en Chromium con capturas y una compilación de depuración con clave desechable en cada cambio de la integración.
- `tools/check_oratory.py` se reescribió para elegir del catálogo, probar ambos canales y capturar ES, EN y PT en vertical y horizontal.

## Pendiente

- Compilar con Gradle. En este entorno no se pudo descargar el SDK de Android, así que los cambios en Kotlin (`MoreScreen.kt`, `OratoryActivity.kt`) no están compilados.
- Ejecutar `tools/check_oratory.py` y las capturas en Chromium: no se pudo instalar un navegador aquí. Sin capturas no hubo crítica visual independiente; la revisión fue solo de código.
- Refinar los bordes de la llama: necesita ver la escena renderizada.
- Pruebas en Android físico: sesión de un minuto, rotación, TalkBack, texto grande, movimiento reducido, bloqueo, consumo, `oratory://awake`, audio, llamadas y auriculares.
- Grabaciones de terceros libres de derechos y descargas opcionales de música: candidatas en [sonido.md](sonido.md), sin descargar.
- Pérdida del foco de audio y desconexión de auriculares: Android no avisa a la escena, así que el sonido no se detiene solo en esos casos. Hay que probarlo en un teléfono y, si hace falta, atenderlo en `OratoryActivity`.
- La galería carga las obras completas como miniaturas, con carga diferida. Conviene medir memoria y desplazamiento en un teléfono modesto y, si va lento, generar miniaturas pequeñas.
- Al abrir, la escena muestra negro un instante hasta leer el catálogo.
- Versión publicable con la firma y el paquete actuales, SHA y enlace al APK.
