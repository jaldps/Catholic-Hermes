# F1 · Que la voz esté lista al rezar

[Plan y reparto](README.md) · [Método de prueba](04-validacion.md)

## Diagnóstico de la base

Rutas relativas a `app/src/main/java/com/example/`. Usar símbolos porque las líneas cambiarán.

| Punto | Comportamiento verificable en 2.6.15 | Señal para medir |
|---|---|---|
| [RosaryScreen.narrate](../../../app/src/main/java/com/example/ui/screens/RosaryScreen.kt#L1203) | Cada paso establece el idioma, que también se establece en un efecto por idioma | Consultas de idioma e inventario por decena |
| [LiturgicalTtsManager](../../../app/src/main/java/com/example/data/audio/LiturgicalTtsManager.kt#L418) | setLanguage vuelve a aplicar idioma, leer voces y ordenar opciones. La selección comprueba archivos | Tiempo en el hilo principal, llamadas Binder y accesos a disco |
| [queueMixed y playPiper](../../../app/src/main/java/com/example/data/audio/LiturgicalTtsManager.kt#L612) | Espera, sintetiza un WAV temporal, lo reproduce hasta el final y lo borra antes del siguiente | Tiempo por etapa y hueco real entre audios |
| [PiperNarrator](../../../app/src/main/java/com/example/data/audio/PiperNarrator.kt#L31) | Mutex, conexión por solicitud, descriptor, espera de hasta 30 s y desconexión. MediaPlayer nuevo por WAV | Conexiones, preparación, cancelaciones y errores |
| [PiperNativeSynthesis.engineFor](../../../app/src/main/java/com/example/data/audio/PiperNativeSynthesis.kt#L40) | Retiene el motor si coincide el paquete y sobrevive el proceso. Al cambiar de paquete libera el anterior | Cargas reales de ONNX y memoria de ambos procesos |
| [PiperPhonemes](../../../app/src/main/java/com/example/data/audio/PiperPhonemes.kt#L15) | Ejecuta el fonemizador por fragmento. La extracción de datos se reutiliza si está completa | Separar primer uso, arranque de proceso y conversión |
| [SpeechQueue](../../../app/src/main/java/com/example/ui/screens/BibleScreen.kt#L410) | El siguiente pasaje se solicita después del fin y una espera adicional | Latencia entre versículos y al saltar |

No hay evidencia de que vuelva a descargar la voz al pulsar Escuchar. Descargar, comprobar instalación, abrir el modelo, convertir fonemas, generar y comenzar a reproducir son operaciones distintas. Separarlas en las trazas.

## F1A

**Responsable del motor y ciclo de vida.** Coordinar `LiturgicalTtsManager.kt`, `PiperNarrator.kt`, `PiperTtsService.kt`, `PiperNativeSynthesis.kt`, `PiperVoiceStore.kt` y el punto de retorno desde Ajustes. Entregar en pasos independientes.

1. Hacer idempotente la selección de idioma cuando la configuración ya está aplicada y vigente. Diferenciar idioma solicitado, aplicado y estado del motor. Una solicitud anterior a onInit, un fallo o un cambio del motor Android deben poder reintentarse. Conservar la recuperación desde Ajustes al instalar voces fuera de la app.
2. Mantener una instantánea inmutable del inventario por idioma. Calcular en segundo plano comprobaciones de archivos y clasificación costosa. Publicar solo la generación vigente. Invalidar al completar instalación, retirada, reparación, cambio de idioma o motor. El progreso de descarga no debe reconsultar todas las voces en cada porcentaje. Mantener la validación efectiva dentro del servicio.
3. Medir conexión, primera carga y fonemización por separado. Si compensa, mantener una conexión perezosa por sesión Piper con tiempo de inactividad limitado. Unir solicitudes concurrentes de conexión. Liberar al cerrar o bajo presión de memoria, gestionar muerte del proceso, bind fallido, timeout, descriptor y respuestas tardías. Respetar el final de sesión actual y su margen de 4 s. No mantener un servicio permanente.
4. Preparar únicamente el modelo elegido al existir intención clara de narrar, aprovechando la campanilla o entrada explícita al modo de voz. Nunca reproducir una muestra oculta, tomar foco antes de la orden, despertar la app ni retrasar Inicio. Si hay audio en caché, evitar cargar ONNX solo para reproducirlo.
5. Conservar inicialmente un solo modelo. Sharvard tiene dos locutores en un paquete. Cambiar el identificador del locutor no requiere recargarlo. Para dos paquetes distintos medir primero el resultado de F1B/C. Solo ensayar un segundo motor si aún hay pausas, el dispositivo tiene margen real y el ensayo mejora el resultado. Limitar a dos, liberar el menos reciente sin uso, ofrecer retorno inmediato a uno ante presión. Medir memoria nativa y PSS. El tamaño del fichero no mide la RAM.
6. Mantener el aislamiento y la serialización nativa. No volver a usar callbacks JNI incompatibles con Sherpa. No sustituir el fonemizador por otra implementación ni reducir calidad, frecuencia de muestreo o velocidad para ganar tiempo. Comparar reproductor reutilizable únicamente si la preparación aparece en la traza.

**Salida.** Demostrar con contadores una decena sin inventarios repetidos por cuenta, reintento tras fallo y cambio de voz tras volver de ajustes. Probar una voz Android, dos Sharvard, dos paquetes, mezcla Android/Piper, desinstalación y desconexión durante generación. Mantener un camino seguro con la conexión por solicitud si la conexión persistente resulta inestable.

## F1B

**Responsable de almacenamiento de audio.** Hacer primero una clase aislable y pruebas con directorio temporal y reloj inyectable. Un único propietario en el proceso de la app. F1A conserva el control de la retirada de paquetes. Acordar con F1C una operación de obtener o preparar que entregue un recurso liberable, independiente de la reproducción.

- **Admisión explícita.** Empezar solo por las fórmulas públicas estáticas del Rosario y la Coronilla identificadas en origen. Señalar con identificador estable y verificar texto exacto de la fórmula en el idioma correspondiente. Por defecto, cualquier texto genérico queda fuera de la caché persistente. Excluir intenciones, nombres, diario, examen, confesión, texto editado, notas, oraciones personalizadas y cualquier composición que los incluya. Para lectura general usar temporales efímeros. No persistir voz Android ni grabar el micrófono.
- **Identidad.** Clave SHA-256 de una estructura versionada sin ambigüedades que incluya texto exacto, puntuación, idioma y variante, papel V/R, paquete, huellas del modelo y configuración ya verificadas al instalar, locutor, velocidad efectiva, parámetros de síntesis, fonemizador y versión del formato. No recalcular la huella del modelo completo al rezar. No eliminar tildes, espacios expresivos ni saltos. Nunca registrar texto, audio o clave en telemetría.
- **Archivos.** WAV PCM16 original sin recodificación en subdirectorio privado de cacheDir, excluido del respaldo y del traspaso .chbackup. Límite inicial de 50 MiB globales por uso reciente. No incluir archivos de otros subsistemas. Mantener presupuesto para reservas en curso. Si falta espacio, omitir la caché y conservar el comportamiento seguro de reproducción.
- **Concurrencia.** Una sola preparación por clave. Escribir a temporal único en el mismo volumen, cerrar el descriptor del productor, validar formato, tamaño PCM, frecuencia y longitud antes de publicar por renombrado atómico. Si falla o hay corrupción, descartar, regenerar una vez y permitir alternativa Android. No servir audio parcial. Limpiar huérfanos propios al reiniciar en IO. Evitar bloquear la interfaz.
- **Ciclo de vida.** Proteger archivos prestados durante reproducción. Liberar incluso ante cancelación. Retirada, limpieza y reinstalación invalidan trabajos anteriores mediante generación, evitando que una respuesta tardía repueble la caché. No mantener un bloqueo de almacenamiento durante síntesis, reproducción o espera Binder. Documentar el orden de bloqueos respecto a PiperNarrator.remove.
- **Control.** Exponer tamaño y operación de borrado para F1D. Eliminar solo los generados y comunicar cómo se tratan los que siguen en uso. Conservar paquetes, progreso, ajustes y demás archivos.

**Caso cuantitativo reproducible.** Rosario de cinco misterios, tres avemarías iniciales, diálogo dual Piper en ambos papeles, mismo idioma, velocidad y modelos. Contar exclusivamente las mitades de estas tres oraciones en una pasada completa sin saltos. Verificar que cada mitad cabe en el límite vigente de 260 caracteres.

| Fórmula | Repeticiones | Peticiones actuales teóricas | Claves distintas esperadas |
|---|---:|---:|---:|
| Avemaría | 53 | 106 | 2 |
| Padrenuestro | 6 | 12 | 2 |
| Gloria | 6 | 12 | 2 |
| Total | 65 | 130 | 6 |

Objetivo con caché vacía, sin expulsión ni fallos, 6 síntesis y 124 reutilizaciones. Segunda pasada con caché intacta, 0 síntesis para este subconjunto. No extrapolar al resto del Rosario ni prometer un 95 % menos de tiempo. Comparar la naturalidad de diez repeticiones con la base. Si se percibe monotonía nueva, evaluar variantes de tomas naturales bajo la misma voz y documentar el coste, sin alterar artificialmente tono o tempo.

**Pruebas nuevas.** Claves diferentes por locutor, idioma, puntuación, velocidad y actualización. Lecturas simultáneas durante borrado. WAV truncado, almacenamiento lleno, cancelación al publicar, proceso muerto, reinstalación, expulsión y reinicio. Confirmar que un texto privado de prueba nunca genera una entrada persistente.

## F1C

**Responsable único de la cola.** Separar preparar de reproducir manteniendo una sesión y el orden exacto de la guía. Una operación de síntesis a la vez y como máximo un fragmento futuro listo. No crear una cola por pantalla ni paralelizar inferencias.

1. Tomar una instantánea del plan de lectura con generación, identidad de contenido, índice, texto, papel, voz y velocidad. Respetar las divisiones, signos y respiraciones actuales. Mantener el límite de Piper y los límites propios de Android.
2. Iniciar la preparación durante la campanilla. Si el audio ya está listo, respetar los 350 ms previstos. Si tarda más, reproducir en cuanto esté listo. No sumar otros 350 ms. En las lecturas sin campanilla no introducirla.
3. Tras comenzar el fragmento actual preparar el siguiente. Las pausas se cuentan desde el final real del audio anterior. Para V/R conservar 900 ms y en SpeechQueue 260 ms entre segmentos. Aplicarlas una sola vez en su propietario original. Si el siguiente archivo tarda más, esperar solo lo necesario. No hacer fundidos de palabras ni solapar voces.
4. Los eventos de preparación no adelantan el resaltado, contador, vibración, posición, notificación ni temporizador. Distinguir petición aceptada, preparando, audible, en pausa y terminado. Conservar el contrato de isPlaying que consulta inmediatamente SpeechQueue después de speakSingle. No convertir la espera en una finalización falsa.
5. Cancelar e invalidar al saltar, cambiar idioma, voz, velocidad, intención, misterio o destino, perder foco, apagar desde notificación, interrumpir con auriculares, pausar o vencer el temporizador. Comprobar generación tras cada suspensión y antes de reproducir. Si la inferencia nativa no se puede cancelar, ignorar y limpiar su salida tardía. Una espera especulativa nunca debe desplazar la petición actual.
6. Si falla Piper, mantener la alternativa Android actual para el fragmento pendiente cuando esté disponible. Sin repetición de una parte ya oída ni salto de una respuesta. Si ambos fallan, conservar el lugar y explicar cómo recuperar la voz. Una preparación especulativa fallida no debe abortar el audio que ya suena.

**Pruebas deterministas con reloj virtual.** Simular preparación de 100 y 600 ms con campanilla. Esperar inicio a 350 y 600 ms respectivamente sin otros costes. Simular respuesta lista antes de terminar V y otra lista 1.200 ms después. Deben comenzar a +900 y +1.200 ms. Probar pausa a mitad de preparación, cinco saltos rápidos, fallo del segundo segmento, reproducción Android pura y mezcla en ambos órdenes. Afirmar secuencia exacta y cero eventos de una generación descartada.

## F1D

**Responsable de lectores e interfaz.** Cablear únicamente después de estabilizar el contrato de F1C.

- Rosario y coronillas en `ui/screens/RosaryScreen.kt` y `RosaryNarration.kt`. Aprovechar fórmulas repetidas. Preparar el siguiente paso previsible solo mientras esté activada la narración. Nunca avanzar por anticipado ni cambiar el comportamiento manual. Preservar reflexiones, anuncios, jaculatorias, vibraciones, rotación y contador.
- Biblia y Misa en `ui/screens/BibleScreen.kt`. Permitir anticipación entre versículos y pasajes además de dentro de un fragmento. Respetar resaltado, edición, idioma, título de notificación y orden de lecturas. Detener al cambiar de capítulo, fuente o día. Verificar los demás consumidores de speakSingle y speakDialogue, incluidas novenas, doctrina y muestras.
- Mostrar «Preparando voz…» / «Preparing voice…» / «Preparando voz…» solo ante espera perceptible, por ejemplo tras 250 ms de trabajo pendiente. Evitar destellos durante silencios intencionales. Ofrecer cancelación inmediata desde el mismo control, preservar tamaño, foco, TalkBack y movimiento reducido, sin tapar la oración.
- En Ajustes → Voz de lectura, dentro de `GuiCustomizerModal.kt` o su componente de voces, distinguir claramente «Borrar audio generado» de eliminar voces instaladas. Traducir, verificar con poco espacio, fuentes grandes y modo oscuro. No rediseñar Ajustes.

**Entrega de F1.** Pasar la batería focalizada de F4, documentar los escenarios pendientes de teléfono, entregar trazas por etapa y pedir comparación de escucha de una decena seguida y un capítulo. Retirar por separado anticipación, reutilización o persistencia si una causa regresiones.
