# 2 · Acompañar la Misa con las lecturas que ya tiene Catholic1

[Reparto](README.md) · [Autoridades y evidencia](evidencia.md) · [Entrega](05-verificacion.md)

**Decisión para el Coordinador.** Es viable una guía interactiva del orden habitual de la Misa del rito romano. La Instrucción General del Misal Romano (IGMR 27–28) distingue dos partes principales, Liturgia de la Palabra y Liturgia eucarística, y los ritos de entrada y conclusión. Esto permite explicar cuatro momentos con lenguaje catequético. La competencia para traducciones, adaptaciones y libros aprobados está regulada por los cánones 838 y 846. No intentar reproducir todos los misales ni atribuir a una edición carácter universal. El proyecto puede avanzar sin negociar docenas de ediciones.

[MassBeginnerGuide.kt](../../../app/src/main/java/com/example/ui/screens/MassBeginnerGuide.kt) **ya** contiene preparación, pista sobre la hojita parroquial, las cuatro partes, comunión y enlaces. [BibleScreen.kt](../../../app/src/main/java/com/example/ui/screens/BibleScreen.kt) ya la abre en una hoja, permite elegir fuente, escuchar y seleccionar lectura en horizontal. Mantener la ruta y el acceso rápido de quien ya sabe seguir la Misa.

## M01

**Responsable de datos · P0 · después de C01.**

**Riesgo comprobable en código.** `vaticanCalendarMatches` en [CatholicDataRepository.kt](../../../app/src/main/java/com/example/data/repository/CatholicDataRepository.kt) compara dos claves **internas**, la calculada con ajustes y la predeterminada. No inspecciona la celebración devuelta por un proveedor. [selectMassReadings](../../../app/src/main/java/com/example/data/news/MassReadingSelection.kt) ya protege la combinación de fuentes, pero devuelve la API preferida antes de comprobar `calendarMatches`. La advertencia en pantalla depende de `usesVatican`. Esto justifica probar conflictos, sin afirmar que todos los proveedores se estén equivocando.

1. Crear casos controlados con los inyectores de lecturas que ya existen. Separar compatibilidad de reglas, identidad de la celebración, coincidencia de citas, idioma de la respuesta y fecha real. [MassReadingsApi.kt](../../../app/src/main/java/com/example/data/news/MassReadingsApi.kt) usa Lecturas del Día, AVE y Liturgia Diária según idioma. El idioma determina el proveedor, nunca el calendario del usuario.
2. Acordar con C01 una clave de selección con fecha civil, celebración, variante si consta, ciclo cuando corresponda e idioma. Distinguir coincidencia, incompatibilidad y falta de evidencia. Una diferencia en el número del salmo, una forma breve o una alternativa legítima requieren resolución específica. No descartar el conjunto basándose únicamente en texto traducido o cantidad de lecturas.
3. Aplicar la política a Vaticano, API directa, complementos y datos en caché. Conservar fuente preferida y mostrar por qué se ha usado otra. Invalidar la **selección** al cambiar reglas, fecha, idioma o edición. No sobrescribir una respuesta nueva con una descarga tardía. Respetar la clave y vigencia de caché de cada proveedor.

| Situación | Resultado esperado |
|---|---|
| Coincide y hay texto | Respetar orden, variante y procedencia. Conservar el audio y la fuente elegida. |
| Coincide y falta una sección ordinaria | Usar el mecanismo actual solo con al menos dos referencias comunes exactas, sin contradicción ni duplicados, cuando el formulario lo permita. Jamás insertar un salmo por semejanza de título. |
| Fecha o celebración incompatible | Mostrar la selección general verificada en la app y explicar la diferencia. No importar la fiesta particular ni sugerirla como celebración del día. Permitir consultar la fuente externa identificada. |
| Sin identidad suficiente | Mantener las referencias disponibles y distinguir el contenido de consulta de la selección confirmada. No mezclar ni inventar. Si se usa la Biblia incluida, distinguir su traducción de la proclamación litúrgica y de la respuesta del salmo. |
| Sin conexión o error parcial | Cargar enseguida lo local disponible, indicar caché o cita sin texto y ofrecer reintento. Nunca presentar una página externa como única solución cuando se pueda abrir el pasaje incluido. |
| Vigilia, misa con formulario propio o varias opciones | Preservar un conjunto coherente con su rótulo. Si falta, remitir a la celebración concreta. Sin montar secuencias híbridas. |

4. Mantener **Palabra del Papa** independiente del selector. Mostrar la pieza de Vatican News disponible para esa fecha, atribución y procedencia. Si el Evangelio difiere, distinguirla como comentario de la fuente de ese día. No vincularla falsamente al Evangelio visible, reciclar otro día ni generar texto de sustitución.
5. Entregar a A03 un acceso al Evangelio ya resuelto con fecha, cita, texto disponible, variante y origen. Reutilizar repositorio o estado compartido, sin pasar un composable a datos ni provocar una segunda descarga.

**Pruebas** · `MassReadingSelectionTest`, `MassVaticanSourceTest`, `MassReadingsApiTest` y `MassBundledReadingsTest`. Añadir conflictos explícitos en ambas preferencias, una API sola que no coincide, incompleta con citas compatibles, dos variantes de Evangelio, numeración del salmo, cambio de idioma en plena petición, día trasladado, caché antigua, cero red y Triduo. Si se usan respuestas de prueba, minimizar a datos permitidos y referencias, sin copiar textos editoriales protegidos.

## M02

**Responsable de la navegación del lector · P1 · se puede empezar ya.**

En vertical hay dos elementos de encabezado (`BibleHeaderItems = 2`), el consejo litúrgico condicional, `mass_card` y `mass_card_extras` antes de `lesson_0`. `lessonsStart` suma al encabezado solo uno y el consejo. La aritmética sugiere un desfase de un elemento. Falta reproducirlo visualmente. La selección por panel en horizontal usa otro camino.

1. Caracterizar en vertical la primera lectura, salmo, lectura intermedia y Evangelio, con y sin consejo litúrgico. Comprobar la clave **y el rectángulo visible de la lectura**, no solo el chip marcado. Repetir con lectura final muy corta que no pueda alinearse arriba.
2. Si se reproduce, derivar la posición y la selección del mismo orden de elementos que pinta la lista. Evitar otro número fijo disperso. Conservar la selección cuando el desplazamiento se limite al final y liberarla cuando se salga de la lectura. La barra de voz y el dock no deben tapar el texto.
3. Mantener la lectura por su identidad al abrir/cerrar la guía o girar. Si cambia la selección de fuente y ya no existe el pasaje, volver al primer elemento válido. Cancelar audio obsoleto. Comprobar movimiento reducido, texto ampliado, TalkBack, lectura con audio y los dos paneles existentes.
4. Entregar prueba Compose dirigida y dos capturas del mismo caso antes y después. Usar como referencia `screenshots.MassSourceGuideShotTest` y `screenshots.MassPopeWordsShotTest`. Si no se reproduce, entregar la prueba de caracterización y explicar el recuento real.

## M03

**Responsable de guía y revisión litúrgica · P1 · después de M01 y M02.**

**Entrada** · Leer → Misa → Cómo seguir la Misa. Mantener el resumen disponible. Una sola acción opcional «Seguir paso a paso» dentro de la hoja abre el modo guiado. Navegación manual, índice de cuatro momentos y salida inmediata. No duplicar las lecturas en la hoja. Nada empieza a sonar, vibra o enciende el micrófono al entrar.

| Momento | Qué ayuda a reconocerlo | Acción opcional |
|---|---|---|
| Antes de empezar | Hoja parroquial si la hay, silencio y accesibilidad. Los textos y posturas pueden variar. | Prepararme con la oración existente `ambrose_before_mass` o ir al índice si ya empezó. |
| Ritos iniciales · IGMR 46–54 | Entrada, saludo, preparación y colecta. Explicar para qué se reúne la asamblea. | Mostrar una idea breve para disponerse. Evitar anunciar siempre el Gloria. |
| Palabra · IGMR 55–71 | Lecturas, salmo, Evangelio, homilía, profesión de fe cuando corresponda y oración universal. | Abrir exactamente el pasaje disponible. Volver al mismo paso. Priorizar la escucha de la proclamación. |
| Eucaristía · IGMR 72–89 | Preparación de los dones, plegaria eucarística y rito de comunión. | Orientación desplegable para quien no va a comulgar. Opción de recogimiento con una oración existente, sin registrar recepción ni sustituir la comunión sacramental. |
| Conclusión · IGMR 90 | Bendición y envío en el orden habitual. | Cerrar. Ofrecer después, sin abrir automáticamente, una acción de gracias del catálogo. |

- Comprobar en los tres idiomas los destinos `act_of_spiritual_communion`, `thomas_after_communion` y `anima_christi`. Enlazar uno adecuado a la elección de la persona. No componer ni duplicar textos. Para la orientación eucarística revisar cc. 916 y 919, con excepciones. El ayuno eucarístico se refiere a la recepción de la Comunión, no al comienzo de la Misa. Evitar dictaminar si una persona concreta puede comulgar.
- Un paso muestra un título, una señal reconocible y una explicación breve. Anterior, Siguiente, índice y Cerrar accesibles sin competir con la barra de reproducción. Permitir saltar a cualquier momento y volver de las lecturas. Guardar solo posición de sesión con identidad de celebración. Reiniciar al cambiar de día o formulario. Ningún control cronometra al celebrante o exige marcar pasos.
- Mantener la indicación de seguir a la comunidad y al ministro según las posibilidades personales (IGMR 42–43). Sin rúbricas locales absolutas, transcripciones de plegarias presidenciales, respuestas oficiales sin derechos, afirmaciones de equivalencia con participar presencialmente ni inferencias sobre asistencia.
- [Parroquias](../../../app/src/main/java/com/example/ui/screens/ParishFinderScreen.kt) ya ofrece búsqueda, fuentes, horarios especiales, confirmación y salida externa. Solo comprobar la ruta si se ofrece desde la preparación y el regreso sin pérdida de estado. No incorporar otros mapas ni utilizar ubicación para inferir un leccionario.

### Cuándo suspender la secuencia habitual

| Caso controlado | En lugar de forzar cuatro pasos |
|---|---|
| Jueves Santo, 2-IV-2026 | Conservar [la orientación actual](../../../app/src/main/java/com/example/data/liturgy/LiturgicalServiceGuidance.kt) sobre Crismal y Cena del Señor. No deducir el formulario por la hora del móvil. |
| Viernes Santo, 3-IV-2026 | Presentar la Celebración de la Pasión del Señor. No hay Misa. Revisar cabecera, audio, botón de guía y acceso desde Inicio. Ofrecer las lecturas correspondientes, sin el asistente de la Misa ordinaria. |
| Sábado Santo, 4-IV-2026 | Mantener la advertencia diurna. Identificar la Vigilia Pascual como celebración nocturna propia y conservar su orden particular. |
| Domingo de Ramos, vigilia o varias Misas de Navidad | Mostrar el formulario acreditado y sus alternativas reales si se dispone de ellas. Ante incertidumbre, ofrecer el resumen y la indicación parroquial. |

**Cierre** · Un principiante puede pasar de la guía al salmo y volver, salir en un toque y leer sin audio en modo avión. Quien ya conoce el orden mantiene el mismo número de acciones para leer. Validar un domingo con segunda lectura, una feria, los tres casos del Triduo y una fecha trasladada. Revisión litúrgica de los tres idiomas antes de integrar.
