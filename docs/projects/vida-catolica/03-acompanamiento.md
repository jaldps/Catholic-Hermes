# 3 · Entrar, rezar y volver sin perderse

[Reparto](README.md) · [Criterios de entrega](05-verificacion.md)

**Regla de producto** · La ayuda debe estar en el momento de necesidad, sin añadir otra portada. Conservar las tarjetas, los filtros de una línea y el orden de Orar. Mi oratorio sigue siendo un espacio independiente. No integrar su vela, sonido o música en las demás pantallas.

## A01

**Responsable de navegación · P1 · después de C02 y M02.**

**Problema verificable.** [profiles.json](../../../app/src/main/assets/onboarding/profiles.json) contiene tres perfiles. Las sugerencias `exploring_our_father` y `returning_our_father` dicen «Padre Nuestro». [ForYouToday.kt](../../../app/src/main/java/com/example/ui/screens/ForYouToday.kt) tiene la sugerencia, pero acaba enviando el destino general. [MainApp.openSuggestion](../../../app/src/main/java/com/example/ui/MainApp.kt) pone `prayersInitialPrayerId` a null. La navegación desde búsqueda ya sabe abrir una oración por ID.

1. Inventariar todas las sugerencias con texto mostrado, destino actual y punto de llegada prometido. Distinguir «Explorar oraciones» de una oración concreta y «Evangelio de hoy» de leer la Biblia en general. No cambiar las sugerencias que ya abren donde dicen.
2. Conservar el identificador de la sugerencia hasta la resolución del destino. Reutilizar objetivos tipados y la apertura de detalle ya disponible, respetando el origen para que Atrás vuelva a Inicio. Evitar decidir por palabras traducidas, dejar una intención anterior pendiente o abrir el mismo detalle de nuevo al rotar.
3. Enlazar `our_father` en ambos perfiles. Con M02 disponible, la recomendación de Evangelio salta a la lectura efectiva, con alternativa a la página del día si no hay pasaje. Ante ID no disponible mantener una ruta de salida y registrar el fallo en el validador de catálogo.
4. Validar alta, salto de bienvenida, cambio de perfil/minutos y usuario antiguo. Verificar que una práctica ya finalizada no se presente como pendiente por confundir recomendación y progreso.

**Cierre** · Matriz de todas las sugerencias con resultado de un toque y de Atrás. Comprobar Inicio, «Ver todas» y bienvenida donde la sugerencia sea interactiva. Extender `OnboardingCatalogTest` y `WelcomePersonalizationTest`. Sin otra pantalla de configuración.

## A02

**Responsable de progreso y recordatorios · P0 · después de C03.**

[MyPathSummaryMath](../../../app/src/main/java/com/example/ui/screens/MyPathSummary.kt) calcula el primer día faltante y devuelve su **posición**. [NoticeProgress.load](../../../app/src/main/java/com/example/data/notices/NoticeProgress.kt) toma la primera novena en curso. Los registros de [Entities.kt](../../../app/src/main/java/com/example/data/local/Entities.kt) ya incluyen `completedAt`, con cero para datos antiguos sin fecha. El resumen no distingue el siguiente paso del que corresponde recordar hoy. [MyPathScreen.kt](../../../app/src/main/java/com/example/ui/screens/MyPathScreen.kt) muestra dos novenas en ambas orientaciones.

**Implementar en dos cambios revisables.**

1. **Cálculo único**. Derivar para cada novena activa ID, números reales de los días, posición mostrada, total, primer pendiente y si hay un día válidamente completado hoy. Distinguir fecha desconocida de «hoy». Usar la fecha local del evento cuando sea posible. Documentar la política ante cambio de huso. Mantener las fuentes antiguas, días adicionales, ciclos, pausa, finalización y suspensión editorial. No suponer siempre nueve días consecutivos ni cambiar días ya guardados.
2. **Consumo compartido**. En Mi camino se puede continuar voluntariamente. Un aviso pendiente no debe reclamar otro día tras rezar uno hoy. En el widget mostrar que hoy se rezó o la siguiente novena pendiente si hay más. Si varias están activas, ordenar de forma estable y ofrecer «Ver todas» cuando se excedan las dos filas actuales. Abrir la ficha y el día real, sin marcarlo automáticamente. Conservar el recordatorio privado por texto libre de [ReminderModels.kt](../../../app/src/main/java/com/example/data/reminders/ReminderModels.kt) como calendario independiente. No revelar su texto, intención ni notas al bloquear el móvil.

| Caso dirigido | Se considera resuelto cuando… |
|---|---|
| Día 3 marcado hoy | Se reconoce el día rezado. Se puede continuar, pero no se exige el 4 hasta mañana. |
| Dos novenas, una rezada y otra pendiente | El aviso no queda monopolizado por la más reciente. Ambas aparecen en el detalle. |
| Tres activas y una suspendida | Las tres activas son alcanzables. La suspendida conserva progreso sin ser promocionada. |
| Días irregulares, hueco, fecha heredada `0L` | El enlace usa el número existente. El ordinal solo describe avance. No se inventa cuándo se rezó. |
| Desmarcar, terminar, reabrir, importar respaldo | Widget y avisos se recalculan. No se duplica el aviso, no se borra la intención por accidente. |
| Nuevo día, reinicio, viaje o permiso denegado | Progreso estable. Sin aviso doble ni requisito de pantalla completa. |

**Cierre** · `MyPathSummaryTest`, `MyPathUiTest`, `NovenaFinishTest`, `NoticeSelectorTest` y `NoticeBackupTest` según el cambio. Comprobar el reloj pequeño y el ampliado con precepto simultáneo. Conservar la acción «Terminar novena» de 2.6.17 y los filtros actuales.

## A03

**Responsable pastoral y Orar · P1 · después de A01 y M01.**

[PrayerGuides.kt](../../../app/src/main/java/com/example/ui/screens/PrayerGuides.kt) ya ofrece cinco minutos, agradecimiento, duelo y Evangelio. El último utiliza `joh 15:9-12`. Es una selección válida. La mejora es ofrecer además la lectura del día sin atribuir a una fecha un pasaje de muestra. [occasions.json](../../../app/src/main/assets/prayers/occasions.json) ya contiene necesidades, entre ellas `health`, `dead`, `family`, `meals`, `difficult` y `temptation`.

1. **Rezar con el Evangelio**. Ofrecer el pasaje del día confirmado por M01, con la cita y el origen. Conservar Jn 15,9–12 como pasaje estable identificado. Si falta el texto del día, mostrar el pasaje estable de forma inequívoca. No descargar otra colección ni inventar comentarios. Aprovechar los pasos existentes de lectura, meditación, oración y silencio. No abrir Oratorio automáticamente.
2. **Acompañar una necesidad**. Dentro de «¿Qué puedo rezar hoy?» probar un acceso secundario a las ocasiones existentes. Hacer un recorrido de dos decisiones como máximo hasta la oración desde esa hoja. Una opción principal y una alternativa por situación, con «Ver todas» en el catálogo. No duplicar las cuatro entradas actuales.
3. **Pilotos**. Inventariar IDs y disponibilidad en los tres idiomas antes de escribir. Priorizar los casos de la tabla. Si falta una oración auténtica, enlazar solo lo verificado y documentar la carencia. Conservar las fórmulas y su autoría, usar únicamente orientación editorial diferenciada.

| Situación | Qué debe poder hacer la persona | Cuidado pastoral |
|---|---|---|
| Acompaño a un enfermo o está al final de su vida | Encontrar una oración para alguien vivo y saber cuándo solicitar un sacerdote a la parroquia | Distinguir Unción, Viático y oración por difuntos. No esperar necesariamente al último instante ni ofrecer un sacramento digital. Ver cc. 998–1007 y 921–922. |
| Ha fallecido alguien | Llegar al descanso eterno y a las oraciones por los difuntos | Sin cambiar a la oración del enfermo ni prometer resultados. |
| Oramos en familia | Rezar antes de la comida o al terminar el día, con el ritual existente si se desea | Sin cuentas para menores, perfiles familiares o alertas obligatorias. |
| Vuelvo a la fe o me cuesta una tentación | Llegar a la preparación de Confesión o la guía del vicio correspondiente | Respetar los perfiles de examen, las guías y el registro de victorias. No equiparar tentación con consentimiento ni imponer una confesión por algoritmo. |
| Una causa difícil | Ir a las oraciones ya clasificadas por intención | No prometer concesiones, plazos o milagros. No guardar un relato sensible en la navegación. |

**Cierre** · `CompactPrayerGuidesTest`, `PrayerDetailsUiTest`, `PrayerOccasionsCatalogTest` y una prueba de idioma cambiado con el pasaje abierto. Medir pasos en un teléfono estrecho. Asegurar que un error de red deja una oración local utilizable. Mantener audio voluntario y la V./R. original.

## A04

**Responsable de intimidad · P0 · independiente.**

[SpiritualLifeScreen.kt](../../../app/src/main/java/com/example/ui/screens/SpiritualLifeScreen.kt) recoge `getAllJournalEntries` antes de escoger el contenido, guarda título y cuerpo del borrador con `rememberSaveable` y pinta `GrantedToggle` en cada tarjeta. El riesgo de persistencia de un borrador en el estado de Android requiere una prueba específica. No se ha demostrado una filtración.

1. Limitar la observación del texto completo a vistas que lo necesitan. Donde solo haya un contador, usar una consulta agregada o carga diferida compatible con la estructura actual. Comprobar con una traza sin texto que entrar solo a prácticas no carga el diario completo.
2. Mantener el borrador en memoria de la sesión durante un giro, fuera de estado serializable, preferencias, registros, informes y respaldos. Conservar el comportamiento de cerrar la hoja sin perder inmediatamente el trabajo. Al abandonar la sesión con cambios ofrecer guardar o descartar. Definir y explicar el efecto de la muerte del proceso. No activar persistencia automática.
3. Revisar la protección de ventana utilizada en Confesión y su alcance en la vista de recientes. Proteger Diario y su editor sin dejar otras pantallas bloqueadas al salir. No debilitar Confesión. Solo datos ficticios de prueba en evidencias. No vincular exámenes de conciencia ni pecados a un historial.
4. Reservar «Concedida» para intenciones. Adaptar filtros y contadores, preservar las marcas históricas sin reinterpretarlas ni borrarlas. En un cambio separado, permitir corregir una entrada propia usando el ID y fecha existentes, con cancelación y fallo de escritura visibles. No cambiar el esquema ni el formato de copia para este alcance.

**Cierre** · Probar rotación, cancelación, segundo plano, salida, muerte del proceso, error al guardar, borrado e importación de copia voluntaria. Comparar entradas guardadas antes/después, incluida una categoría antigua. Extender `JournalTemptationInteractionTest`, `ConfessionInteractionTest` y `BackupCoreTest`. El respaldo elegido por el usuario conserva las entradas guardadas y excluye borradores.

## A05

**Responsable de devociones · P2 · piloto, tras C02 y A02.**

- Una fecha de preparación es una invitación privada. No se añade como fiesta ni precepto. La sugerencia aparece en la ficha o detalle de una celebración general, sin disparar un aviso. Solo la elección expresa de la persona habilita el recordatorio y puede cancelarlo.
- Empezar por `novena-a-la-divina-misericordia`. [La procedencia existente](../../../app/src/main/assets/novenas/provenance/p1.json) remite al Diario de santa Faustina, nn. 1209–1229. Verificar la edición y el texto efectivamente publicado antes de activar la invitación. En 2026 el ejemplo va del Viernes Santo 3-IV al sábado 11-IV, antes del domingo 12-IV. En Viernes Santo prevalece la orientación de la Pasión.
- Para cada candidata documentar ID, fuente y pasaje, relación con una celebración general, comienzo, último día, excepciones y posibilidad de rezar en otro momento. Una novena de nueve días que termina en la víspera empieza nueve días **antes** de la fiesta. Aplicar esa regla solo si la fuente la respalda. Una devoción con fecha tradicional fija puede no seguir el traslado litúrgico. No crear una regla genérica ni extenderla a ciclos de 54 días.
- Validar dos años con Pascua diferente, inicio voluntario tardío, progreso ya existente y cancelación. Reutilizar `NovenaR2FinalCatalogTest` y `NovenaFinishTest`. Si no hay correspondencia documentada, mantener la oración para uso libre sin fecha sugerida.
