# F2 · Inicio, navegación, lectura y oración

[Plan y reparto](README.md) · [Pruebas](04-validacion.md)

Cada responsable reproduce el recorrido con datos sintéticos, registra una traza antes de editar y cambia una causa a la vez. Priorizar tiempo hasta contenido útil, fluidez durante interacción y memoria sostenida. Las rutas Kotlin parten de `app/src/main/java/com/example/`. El estilo, el contenido y el comportamiento de la app permanecen estables.

## F2A

**Inicio y trabajo de fondo.** Propiedad de `MainActivity.kt`, inicialización de `data/repository/CatholicDataRepository.kt`, `widget/AppWidgets.kt` y `data/reminders/ReminderScheduler.kt`. Coordinar previamente el punto de refresco de voz con F1A.

1. Trazar desde onCreate hasta primer fotograma y primera interacción válida. Separar creación del repositorio, inicialización Android TTS y ToneGenerator, apertura de Room, recuperación de respaldo, preferencias, idioma, tema y tareas de inicio. Medir instalación limpia, datos existentes, arranque desde recordatorio y retorno desde Ajustes.
2. En finishStartup la pantalla espera appReady y preferencias. Mantener como barrera la recuperación segura de un respaldo pendiente. Evitar mostrar datos obsoletos, un idioma incorrecto o escribir antes de terminar la recuperación. Diferir trabajo prescindible y reutilizar resultados. Una pantalla vacía más rápida no mejora el tiempo a contenido.
3. Comprobar si se solicitan datos diarios provisionales antes de cargar idioma o calendario guardados. Descartar respuestas antiguas por fecha, idioma, edición y reglas. Conservar primera carga sin red, cambio de día, zona horaria y reintento después de fallo.
4. Medir competencia de IO al arranque. `reloadNovenas` usa una corrutina y el catálogo ya obtiene cuerpos bajo demanda. Verificar el coste real de metadatos y procedencia antes de diferirlos. No desplazar una espera mayor al primer toque de Novenas o a la búsqueda global.
5. Distinguir llamadas directas a refreshAll de la observación de widgets, que ya agrupa señales durante un segundo. Si hay duplicados, consolidarlos y sacar consultas de proveedores del hilo principal. Mantener exactos los cambios manuales, medianoche, misa, preceptos, reloj, clima, idioma y hábitos. No diferir alarmas urgentes. Comprobar sin widgets y con varios.
6. Comprobar que la reconciliación de avisos tras onResume sigue reparando permisos, cambios horarios y citas. Evitar trabajo idéntico repetido solo si la traza demuestra duplicación. No eliminar defensas de recuperación.

**Aceptación.** Sin destello de idioma o tema, doble navegación, pérdida de hábitos, cambios duplicados ni alarmas omitidas. Medir antes y después en arranque frío, caliente y vuelta de Ajustes. Añadir pruebas a partir de BackupCoreTest, HomePrayerMomentNavigationTest, ReminderSchedulingTest, NoticeSchedulingTest y WidgetRemoteViewsTest según los archivos afectados.

## F2B

**Biblia, concordancias y búsqueda.** Responsable de `ui/screens/CrossReferenceViews.kt`, `data/xref/CrossReferenceIndex.kt`, `data/search/` y métodos de referencias del repositorio. Coordinar `BibleScreen.kt` con F1D.

- En VerseSheet y CrossReferenceStudy hay consultas síncronas en remember. Al abrir un capítulo sin versículo elegido, el mapa reúne hasta tres referencias por versículo. El método crossReferences también resuelve etiquetas y texto. Comprobar cuántos capítulos se abren solo para dibujar destinos. Separar referencias ligeras de texto completo cuando sea útil.
- Seguir el patrón rememberIoContent ya usado en la lectura de capítulos y pasajes. Sacar IO y cálculo pesado de composición. Invalidar por edición, idioma, libro, capítulo, versículo y filtros. No aplicar resultados de una selección anterior. Conservar orden, numeración, límites, votos y destinos. Acotar memoria y revisar hilos de los índices compartidos.
- Mantener disponible el texto bíblico aunque las concordancias tarden. Conservar su apertura opcional y todo el ancho de lectura actual. No cargar el atlas global al abrir una lectura común. En un capítulo largo comparar primer toque de versículo, desplazamiento, mapa y diez cambios rápidos.
- `SearchIndex.kt` ya reutiliza el índice por idioma. Medir construcción, consulta local y búsqueda bíblica por separado. Evitar un segundo índice completo. Cancelar consultas obsoletas y comprobar la identidad de la última petición al publicar. Las referencias exactas deben seguir resolviéndose de inmediato. No cambiar normalización, ranking ni orden de resultados para ganar tiempo.
- Probar búsqueda rápida con acentos, borrado, cambio de idioma o edición durante consulta, ausencia de coincidencias, navegación al resultado y vuelta a posición anterior. Comparar IDs y resultados con la base.

**Aceptación.** La pulsación llega sin esperar textos que todavía no se muestran. Cero resultados de otra edición, cero omisiones o destinos incorrectos. Ejecutar según alcance CrossReferenceTest, CrossReferenceEditionTest, PassageCrossReferencesTest, CrossReferencesUiTest, BibleReadingJourneyTest y GlobalSearchIndexTest.

## F2C

**Interfaz, imágenes y memoria.** Responsable de `ui/MainApp.kt`, `ui/design/LumenFoundation.kt`, componentes de imagen y listas concretas que revele la traza.

1. Capturar el recorrido Inicio → Orar → Rosario → Leer → atrás y desplazamiento por santos y novenas. Distinguir composición, medida, dibujo, decodificación y GC. Identificar qué estado reejecuta trabajo sin cambiar el resultado visible. No lanzar una reescritura global de Compose.
2. Acercar lecturas de estado al componente que cambia, usar claves estables por elemento y memorizar cálculos con todas sus dependencias. No ocultar actualizaciones con anotaciones de estabilidad falsas. Verificar restauración de posición, gestos, barra inferior, botón Atrás y actualización al cambiar preferencias.
3. HeroCache ya tiene un límite de 24 MiB y decodifica fuera del hilo principal. Medir aperturas de manifest.json y comprobaciones de existencia en composición. Unificar decodificaciones concurrentes del mismo recurso y tamaño solo si son duplicadas. Cancelar un consumidor no debe cancelar al resto. Evitar imágenes de la selección previa incluso durante un fotograma.
4. En el Rosario considerar preparar solo la ilustración siguiente distinta, cuando la imagen actual ya esté disponible y sin competir con la voz. Cancelar al salir o cambiar misterio, limitar por memoria y detener anticipación bajo presión. Conservar resolución percibida, encuadre, créditos y accesibilidad.

**Aceptación.** Informar fotogramas fuera de plazo, P95 de duración, número de decodificaciones y memoria tras navegar y regresar. Mismas vistas en vertical y horizontal, sin saltos al cambiar de cuenta ni retraso háptico. Usar AppNavigationTest, RetainedNavigationTest, AssetImageReplacementTest y RosaryInteractionTest según el alcance.

## F2D

**Mi oratorio.** Responsable de [audio.js](../../../app/src/main/assets/oratory/audio.js), enlace Android si es imprescindible y pruebas de `tools/check_oratory*`. Respetar [fase 3](../mi-oratorio/fase-3.md) y [licencias y sonido](../mi-oratorio/sonido.md).

- Medir por separado memoria de la app y renderizador WebView antes de entrar, durante Sicut cervus, al alternar diez veces con Vidi aquam, después de apagar música y al salir. Un AudioBuffer estéreo a 48 kHz con 236,68 s en flotante ocupa unos 87 MiB teóricos. No confundir con incremento de PSS ni con tamaño del Ogg.
- Ya se serializan cargas y se expulsa el canto anterior. Comprobar primero liberación al apagar, referencias conservadas y fundidos en curso. Si persiste presión probar en una rama de experimento reproducción local progresiva o por bloques con anticipación. Validar compatibilidad de WebView, reproducción sin red y continuidad real en el límite de repetición. Conservar el reproductor previo si hay clics, huecos o pérdida de espacialidad.
- No recomprimir los cantos ni cambiar su reverberación, niveles, atribución o empalme. Mantener silencioso el arranque. Probar solo vela, solo música, ambos y ninguno, volumen por canal, cambio rápido, ambientes guardados y temporizador. Apagar la vela solo debe apagar su sonido. Pausa, salida y fin de sesión silencian ambos y anulan cargas tardías.
- Probar en Android y Chromium. En Android escuchar dos empalmes reales por canto, también con la vela activa. Una captura o un test de arrays no acredita escucha. Si cambia el motor, adaptar pruebas conservando aserciones audibles y de recursos equivalentes.

**Aceptación.** Sin doble reproducción, pérdida de opciones, sonido al salir ni recortes en la interfaz. Aportar comparativa de memoria y reproducción. No introducir un motor nuevo si el beneficio es marginal o compromete el bucle.
