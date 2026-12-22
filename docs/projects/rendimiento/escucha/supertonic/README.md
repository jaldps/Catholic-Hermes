# Supertonic 3 en Catholic1

En **Ajustes → Voz de lectura → Voces sin conexión**, abre el selector de paquete, elige **Supertonic 3** y pulsa **Descargar**. Lee y acepta la licencia del modelo para iniciar la transferencia. Al terminar elige **Voz que lee y guía** y **Voz que responde**. Cada selector tiene un botón de muestra. Si la guía es F3 y la respuesta está en automático, responde M3 y viceversa. Puedes elegir otra pareja o usar Android.

Una sola descarga de 145 295 768 bytes instala los mismos diez timbres para español, inglés y portugués. La preferencia se guarda por idioma y por función. Eliminarla desde cualquier idioma elimina el paquete compartido y retira su audio generado de la caché. Las voces anteriores siguen disponibles.

## Comparar los timbres

[Español](es.mp3) · [English](en.mp3) · [Português](pt.mp3)

Cada archivo reproduce diez veces el inicio del Ave María de PrayerAndNovenaData.kt. Primero F1 a F5, luego M1 a M5 tras una pausa mayor. Son muestras sintéticas del modelo, generadas en Linux con sherpa-onnx 2.0.3, CPU, dos hilos, cinco pasos, velocidad 1 y el idioma explícito. El audio original es mono a 44,1 kHz. Los MP3 de escucha quedan fuera del APK. La inferencia admite variación entre tomas. El acento y la prosodia se deben valorar también en lecturas largas y con nombres bíblicos.

| Voz | Español (s) | English (s) | Português (s) |
|---|---:|---:|---:|
| F1 | 0.0 | 0.0 | 0.0 |
| F2 | 6.09 | 4.48 | 4.83 |
| F3 | 11.84 | 8.72 | 9.4 |
| F4 | 18.1 | 13.32 | 14.37 |
| F5 | 23.42 | 17.29 | 18.66 |
| M1 | 29.83 | 22.13 | 23.84 |
| M2 | 35.92 | 26.62 | 28.67 |
| M3 | 41.89 | 31.01 | 33.41 |
| M4 | 47.08 | 34.9 | 37.62 |
| M5 | 52.82 | 39.12 | 42.18 |

## Procedencia y condiciones

- [Modelo original de Supertone](https://huggingface.co/Supertone/supertonic-3/tree/3cadd1ee6394adea1bd021217a0e650ede09a323) y [licencia BigScience Open RAIL-M](https://huggingface.co/Supertone/supertonic-3/blob/3cadd1ee6394adea1bd021217a0e650ede09a323/LICENSE). Permite el uso sin regalías sujeto a la sección 5 y al anexo A. Se incluye una copia íntegra en la app. La licencia MIT del código de ejemplo no se aplica a los pesos.
- [Conversión INT8 para sherpa-onnx](https://huggingface.co/csukuangfj2/sherpa-onnx-supertonic-3-tts-int8-2026-05-11/tree/cca5a0e6c96e1d2c720986bf7e75fcc81dee3ae4). La app descarga directamente siete archivos de esta revisión, sin modificarlos. Verifica longitud y SHA-256 antes de publicar la instalación. Los diez pares de vectores de estilo de voice.bin coinciden en float32 con los diez JSON originales. La cuantización puede influir en el resultado sonoro.
- El texto se sintetiza en el dispositivo con el motor ya incluido en la app. El modelo recibe el texto y el código de idioma directamente. La síntesis de Piper conserva su ruta por fonemas. Las claves de caché distinguen motor, paquete, locutor e idioma.

## Prueba en Android pendiente

Comprobar primera descarga, cancelar la licencia, volver a abrirla y aceptar. Probar muestras sin red tras reiniciar. Cambiar de idioma y confirmar que no pide otra descarga. Alternar guía y respuesta en una decena, comprobar pausas y evaluar el tiempo hasta la primera frase con el teléfono frío. Borrar la descarga desde otro idioma y verificar que siguen funcionando Android y Piper.
