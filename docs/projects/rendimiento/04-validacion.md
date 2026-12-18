# F4 · Referencia, escucha y dictamen

[Plan](README.md) · [Plantilla para cada entrega](plantilla-informe.md)

**Responsable independiente de validación.** F4a comienza antes del primer cambio y F4b compara cada corte con su base. La verificación funcional y la escucha son obligatorias para afirmar que se conserva la calidad. Si no hay teléfono o revisor, separar evidencia automática de validación pendiente. No inventar un resultado.

## F4a · Qué registrar

1. Congelar el SHA original, la configuración de compilación y la lista de dispositivos disponibles. Priorizar el teléfono del propietario y, si se dispone, un Android de memoria limitada. Usar perfil de laboratorio con datos ficticios. Anotar API, procesador, RAM, frecuencia de pantalla, versión de WebView y motor Android, paquete Piper, locutor, idioma, velocidad, salida, batería, ahorro de energía y estado térmico. Mantener volumen y rutas de audio iguales. Bluetooth se compara aparte.
2. Acordar con F1A una instrumentación local y optativa idéntica para referencia y candidato. Usar reloj monotónico en ambos procesos, por ejemplo SystemClock.elapsedRealtimeNanos, e identificador efímero de sesión y fragmento. Distinguir entrada del usuario, petición aceptada, consulta de caché, conexión, modelo listo, fonemización, inferencia, WAV cerrado, preparación del reproductor, orden de inicio, primer sonido de voz, fin, cancelación y error. Contar cargas, aciertos, síntesis, descartes y alternativas Android.
3. Mantener trazas sin texto de oraciones, búsquedas, nombres, ubicaciones, diario, archivos de voz o identificadores personales. Usar Perfetto o trazas Android para hilo principal, Binder, GC, E/S y planificación. El callback de inicio y MediaPlayer.start son aproximaciones. Para afirmar latencia audible usar referencia externa sincronizada del toque y audio de una oración pública, con permiso y sin captar conversación. Etiquetar como aproximación cuando solo haya eventos.
4. Separar instalación y extracción inicial, proceso frío con voz ya instalada y caché vacía, modelo preparado sin WAV, audio reutilizable tras reiniciar la app, acierto en sesión y cambio entre paquetes. Usar la limpieza específica del audio generado o un entorno aislado. No borrar almacenamiento completo ni desinstalar la app personal.
5. Alternar base y candidato en el mismo dispositivo. Para exploración bastan tres pasadas rotuladas como preliminares. Para los recorridos prioritarios proponer 20 repeticiones por condición y publicar mediana, P95 por rango superior, máximo, errores y N. Registrar por separado el primer uso. Con muestras insuficientes informar valores individuales y evitar conclusiones estadísticas. Incluir fallos y tiempos de espera en el informe.
6. Medir memoria de app, :piper y renderizador cuando corresponda. Observar PSS, nativa, GC, máximo, estabilización tras salir y ciclos repetidos. Comparar consumo durante un recorrido de duración fija con brillo y condiciones equivalentes. No concluir autonomía a partir de una sesión breve.

## Metas de trabajo, aún sin comprobar

Comparar por dispositivo. Informar P50 y P95 incluso si se incumple una meta. Las metas de voz se aplican al trabajo adicional perceptible, separado de las pausas de oración. Nunca acelerar el rezo para cumplirlas.

| Medida | Objetivo inicial | Definición |
|---|---:|---|
| Respuesta de UI | < 50 ms | Entrada hasta primer fotograma con respuesta al gesto |
| Pestaña frecuente | < 100 ms | Toque hasta contenido utilizable, sin contar un marcador vacío |
| Repetición con audio listo | < 150 ms | Orden a primer sonido de voz, descontando solo la espera litúrgica programada que corresponda |
| Síntesis con modelo activo | < 500 ms | Misma frase corta sin WAV, modelo ya cargado |
| Modelo en frío | < 2 s | Misma frase, paquete instalado, sin proceso Piper activo ni WAV |
| Continuidad | Sin cortes ni huecos añadidos perceptibles | Medir del final audible de una intervención al inicio de la siguiente, incluyendo respiración propia |
| Fluidez | Cumplir plazo del dispositivo | A 60 Hz hay 16,67 ms por fotograma y a 120 Hz 8,33 ms. Informar proporción fuera de plazo y P95, no solo FPS medios |

Publicar siempre el tiempo bruto y el adicional. Ejemplo hipotético, si V empieza 480 ms tras tocar y hay 350 ms de campanilla prescrita, quedan 130 ms adicionales. No descontar la campanilla cuando no existe. Para V/R comprobar también que la respuesta nunca invade los 900 ms. Un intervalo demasiado corto es un defecto aunque el cálculo de latencia adicional sea cero. Comparar con escucha humana porque los silencios naturales dentro de un WAV también cuentan.

## Matriz mínima por riesgo

| Caso | Ejecución | Resultado exigido |
|---|---|---|
| V01 | Primera muestra offline tras instalar, repetir y volver a abrir | Funciona sin red. Distinguir extracción, motor frío y reutilización |
| V02 | Rosario ES, Sharvard 0 y 1, una decena y luego cinco misterios | Orden V/R, campanilla, cuentas y háptica intactos. Contrastar las 130 peticiones del subconjunto F1B |
| V03 | ES Laura/Ald, después invertirlas. EN y PT con dos paquetes locales | Cada papel conserva su voz. Informar recargas, pausas y memoria, sin intercambio accidental |
| V04 | Solo Android, Android/Piper y Piper/Android. Automático y roles individuales | Selección guardada, comportamiento de cada modo, pronunciación y recuperación intactos |
| V05 | Coronilla de la Divina Misericordia y otra coronilla. Saltar adelante, atrás, cambiar misterio y rotar | Cero doble voz, paso fantasma, cuenta omitida o progreso desplazado |
| V06 | Capítulo bíblico, Misa y novena larga con puntuación y fragmentos cercanos a 260 caracteres | Respetar versión bíblica, títulos, orden, pausas, navegación y texto completo. Revisar también límites 259/260/261 con pruebas unitarias |
| V07 | Cambiar velocidad entre opciones reales, idioma, voz, edición y regresar al valor inicial | Sin audio obsoleto. Invalidación o reutilización correcta según clave |
| V08 | Pausa con pantalla bloqueada, notificación, llamada, auriculares, pérdida de foco y temporizador | Parada efectiva, recuperación en el lugar actual, ningún arranque tardío |
| V09 | Fallo de motor, desconexión de :piper, paquete retirado, WAV corrupto, poco almacenamiento | Sin cierre ni bloqueo. Alternativa Android disponible o mensaje recuperable. Nada de saltarse texto |
| V10 | Borrar caché mientras hay preparación y ensayar texto personalizado ficticio | Sin archivos persistentes personales o parciales ni inclusión en respaldo. Paquetes intactos |
| U01 | Inicio frío y retorno, con y sin red, widgets, tema y recordatorio | Mismo destino, idioma, calendario y datos. No doble navegación |
| U02 | Capítulo largo, concordancias, búsqueda rápida y cambio de edición | Lectura prioritaria, resultados correctos, sin trabajo pesado visible en el hilo de UI |
| U03 | Desplazar listas, volver y rotar. Día/noche y texto grande | Mantener posición, imágenes, controles accesibles, TalkBack y textos completos |
| O01 | Oratorio con ambas capas, apagar vela, cambiar música, temporizador y salir | Canal adecuado, bucles naturales, silencio al salir y memoria estable |
| B01 | Candidato optimizado en perfil de laboratorio | Instala, abre, conserva datos, JNI y voces. Identidad real pendiente hasta ensayo autorizado |

Ejecutar V01, V02 o su equivalente, V06 y escucha en ES/EN/PT. Cubrir el resto donde aplique según riesgo. Ensayar una sesión continua de al menos una decena y un recorrido prolongado de lectura en la validación final, sin imponer una suite global por commit.

## Protocolo de escucha

- Seleccionar el mismo pasaje real en ambas versiones. Incluir señal de la cruz, diálogo completo de una decena, anuncio de misterio con reflexión, jaculatoria, una coronilla y lectura bíblica con nombres propios. Alternar A/B con orden oculto si hay otro revisor. Igual dispositivo, volumen y velocidad. Escuchar por altavoz y auriculares.
- Puntuar del 1 al 5 claridad, pronunciación, naturalidad, respiración, equilibrio entre voces y comodidad al responder en voz alta. Anotar momentos concretos y si la toma repetida suena mecánica. Preguntar «¿pude responder con calma sin que la voz se me adelantara?». Registrar idioma y condición, sin datos del oyente.
- Escuchar comienzos y finales, especialmente «Amén», sibilantes, nombres, cambio de papel y vuelta tras interrupción. Verificar que no se acortó la oración ni se suprimieron silencios propios de la voz. Si empeora una dimensión, repetir el par y aislar el cambio antes de aceptar.
- Bloquean la aceptación una regresión audible reproducible, voz equivocada, pérdida o duplicación de palabras, avance sin audio, cierre, fuga de texto privado o pérdida de progreso. Una mejora numérica no compensa esos defectos.

## Verificación dirigida para agentes

Desde la raíz del repositorio en el entorno preparado. Usar Java 21 y el bloqueo compartido. Elegir solo las clases del bloque modificado y añadir las nuevas. No lanzar testDebugUnitTest sin filtros ni la suite completa. No usar firmas reales.

```sh
source /workspace/.cloud-setup/env.sh
flock /tmp/gradle.lock gradle --no-daemon --max-workers=4 --no-configuration-cache :app:compileDebugKotlin
flock /tmp/gradle.lock gradle --no-daemon --max-workers=4 --no-configuration-cache :app:testDebugUnitTest \
  --tests com.example.PiperVoiceSelectionTest \
  --tests com.example.PiperRecoveryTest \
  --tests com.example.NarrationPlaybackTest \
  --tests com.example.RosaryNarrationTest
```

Según el cambio, ampliar con VoiceSelectorTest, VoiceSettingsUiTest, NarrationAvailabilityTest, NarrationEntryPointsTest, RosaryNarrationHolderTest, RosaryBeadHapticsTest, NovenaNarrationTest o BibleReadingJourneyTest. Para F2 seguir su ficha. Si se modifica Oratorio, usar `node tools/check_oratory_model.js`, `node tools/check_oratory_dom.js` y `python tools/check_oratory.py` con las dependencias del [flujo de comprobación](../../../.github/workflows/oratory-check.yml). Verificar el candidato Android con assembleDebug bajo el mismo bloqueo y clave local de prueba cuando esté configurada. No subir APK ni secretos.

## F4b · Dictamen

Comparar cada candidato con la referencia y con el cambio anterior. Elegir por bloque «aceptable», «requiere cambios» o «pendiente de evidencia», indicando SHA y razón. Separar automatización, escucha, dispositivos y actualización. Si falla una meta numérica, informar la cifra y decidir con el propietario si el beneficio parcial es suficiente. Dejar explícito lo que se desactiva o revierte y repetir el escenario fallido. El coordinador recibe la matriz y el revisor independiente emite dictamen. Sin publicación automática.
