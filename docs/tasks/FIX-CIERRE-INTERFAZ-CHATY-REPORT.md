# Cierre de interfaz · Chaty en sustitución temporal de Codex

Estado: implementación de los puntos 1–15; **entrega parcial, Santos, widgets y 72 vistas de entrada comprobadas, pendientes estados internos y crítico independiente**. Base oficial `354ad73d` (Catholic1 2.6.1). Rama propia `ext/fix-cierre-interfaz-chaty`; no se integra ni se publica versión por cuenta propia. No modifica la rama entregada de remates 7 de Codex ni las ramas doctrinales de Chaty. Fuente del alcance: [AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md), [FIX-B-REPORT.md](FIX-B-REPORT.md), especificación [CATHOLIC1.md](../design/CATHOLIC1.md).

## Implementación (pendiente de crítico independiente)

| Punto | Cambio |
|---|---|
| 1 · D5 | `ReminderModels`, `HomePrayerSchedule`, `NightPrayersScreen`: Ritual de la noche, Night ritual, Ritual da noite; cuerpo y mayúsculas de Morning ritual/Ritual da manhã. |
| 2 | `LumenExtras.AppSwitch`: pista navy de día y oro de noche, borde apagado textSecondary, pulgar según contraste. Mantiene estado y semántica. |
| 3 | `TextFormat`, `ClockPreference` y consumidores: preferencia 12/24 h del sistema, localización según idioma, actualización al volver de ajustes; retirar horas escritas a mano de las etiquetas auditadas. |
| 4 | Hábitos, Diario, Prácticas y Preguntas de fe: cabecera compartida `AppDetailHeader`/title1; raíz general conserva su jerarquía. |
| 5 | `DailyMissalView`: `AppReadingBar` con escucha/pausa y salto de lectura; mantiene tags, reserva espacio para barra y dock. |
| 6 | `SaintsScreen`: fondo sunken detrás de la imagen de espera. |
| 7 | `RemindersScreen`: elimina botón duplicado de Ángelus; la fila existente permite activarlo. |
| 8 | Hábitos y Recordatorios comparten comprobación de permiso/notificaciones/canal y etiqueta programados/activos; actualización al volver a la app. |
| 9 | Órdenes: tipo Prelatura personal en la fila de Opus Dei. |
| 10 | Confesión: finalidad del perfil y aviso de privacidad en una frase; persistencia sin cambios. |
| 11 | Predeterminada/Default/Padrão, Perguntas de fé, contador «N de 12» (en inglés N of 12) en las ubicaciones auditadas. |
| 12 | `PlanBibleTarget`: conserva capítulo final y rango; indica continuación, abre el comienzo de la porción correcta para Salmos 9/10, 114/115, 116/147 y 119. Mantiene los 365 días y los assets. |
| 13 | M2: un fallo de lectura de la serie no impide reprogramar otros avisos, conserva cancelación de coroutine; L1: reinicio explícito y confirmado desde CLOCK_BEFORE_START; L2: Víspera, hora con preferencia del sistema; L4: enlaces de fuentes alineados sin fillMaxWidth. |
| 14 | Pregunta 24 EN: seem not to know some things. |
| 15 | Ocho usos de `IosShare` sustituidos por `Icons.Outlined.Share`; las dos cadenas EN de DoctrineQuestions ya tenían comillas rectas (229 y 956 en la base); Santos abre en la fecha actual en vertical; fuentes Inter en widgets. |

### Decisión de Jose · 7-dic

Jose solicita expresamente que los widgets tengan fondo blur o transparente, no opaco. Se conserva el degradado translúcido Catholic1 existente: marfil de día, navy de noche y bordes del kit; el reloj conserva su opción individual de fondo completamente transparente y los controles mantienen sus superficies de contraste. No se solicita acceso al wallpaper ni se simula blur real: RemoteViews lo dibuja el launcher y no ofrece un desenfoque portable del fondo subyacente. API 26+ usa Inter regular/medium/semibold/bold en los estilos y el reloj; en APIs anteriores se conserva sans-serif de sistema. Los previews versionados anteriores no se sustituyen sin evidencia de las nuevas capturas.

Referencias técnicas: [RemoteViews](https://developer.android.com/reference/android/widget/RemoteViews), [Window](https://developer.android.com/reference/android/view/Window.html) (blur de ventana, no del widget alojado por el launcher). Revisión de las skills `dxe-android-native-ui`, `better-typography` y `better-accessibility`. Cálculo WCAG de los extremos del degradado sobre negro/blanco: mínimo 4,67:1 día y 5,24:1 noche para `widget_ink` y `widget_ink_secondary`. No es una medición de launcher real ni aplica al modo totalmente transparente.

Santos: se mantiene el mes y orden cronológico; en entrada normal vertical el índice inicial apunta a la celebración de hoy, o la siguiente del mismo mes si hoy no tiene entrada; al final del mes se conserva la última. Las fechas anteriores y filtros siguen accesibles desplazando hacia arriba. Se preservan los enlaces a fichas concretas y la disposición horizontal queda fuera del alcance de la auditoría.

Plan bíblico: comprobados los assets de las cuatro ediciones con numeración Vulgata (bundled ES/EN/PT y en.drbcr). En el Salmo 9 combinado, Sal 10 empieza en 22 excepto bundled-en, que omite la superscripción y comienza en 21. Sal 115 comienza en 9 del Salmo 113. Sal 119:1–88 y 89–176 conservan sus límites (118 en Vulgata). Las referencias a dos capítulos muestran aviso de continuación; no se afirma que el lector haya pasado a vista de rango multicapítulo ni que bloquee la lectura fuera del rango.

## Validación de puntos 1–14 (commit `3299dc69`)

Primera compilación de `1a504e7e`: falló por el parámetro bibleContinues no transmitido a PlanDetail en la ruta horizontal. Corregido y ampliadas las regresiones sobre los ocho días auditados. Segunda ejecución (sesión 90975): `BUILD SUCCESSFUL`, assembleDebug correcto, **34/34 pruebas, 0 fallos, 0 errores, 0 omitidas**. XML frescos del 7-dic, copiados a `%TEMP%/chaty-cierre-interfaz-verified-tests-3299dc69`.

| Clase | Pruebas |
|---|---:|
| ParishScheduleTextTest | 4 |
| ReadingPlansLogicTest | 12 |
| FirstFridaysScreenTest | 6 |
| NoticeSchedulingTest | 7 |
| WidgetRemoteViewsTest | 4 |
| EmptyStatesTest.remindersEmptyUsesOnlyTheAngelusRowToTurnAReminderOn | 1 |

Comando: `:app:assembleDebug :app:testDebugUnitTest` con `--tests com.example.<clase o método>` para los seis filtros de la tabla. Mutex `Global\CatholicHermesGradle`, registro de daemon separado, `--no-daemon --max-workers=1 --no-configuration-cache --console=plain`. Nunca la suite completa.

## Validación del punto 15 (commit `73466051`)

Ocho usos de iconos sustituidos, no queda `IosShare` en producción; dos comillas rectas comprobadas por lectura de la fuente. `git diff --check` correcto. Se añadieron `SaintsTodayTest` (fecha fija, alternativa cuando no hay santo ese día, acceso a filtros) y `WidgetStyleTest` (recursos Inter y contraste de superficies translúcidas sobre blanco/negro). Filtros: SaintsTodayTest, WidgetStyleTest, WidgetRemoteViewsTest, ClockWidgetReviewTest, screenshots.WidgetShotTest.

- Sesión 5005, commit `73466051`: assembleDebug correcto, 14/15 pruebas, único fallo `WidgetShotTest.clock`: «Clima no disponible» truncado en 230×110 dp, fuente 130%. El resto (SaintsToday 2, WidgetStyle 2, WidgetRemoteViews 4, ClockWidgetReview 2, cuatro métodos de WidgetShot) pasó.
- Commit `7933227e`: etiquetas visibles Sin datos / No data / Sem dados; descripción accesible completa de clima no disponible y ciudad sin cambiar. Sesión 19557: assembleDebug correcto, 14/15, el reloj supera ES y falla por altura de «10:08 AM» en la prueba de tamaño mínimo. Capturas no-clock frescas para los tres idiomas y ambos modos; no se usan las capturas de reloj antiguas.
- Commits `aade0521` y `39bfb752`: el reloj usa Inter medium, autoSize de 14sp mínimo, fecha de 16dp para ceder 2dp a la hora, conserva área de acciones de 48dp. La prueba dirigida de `aade0521` (19106) detectó truncado de la hora con singleLine; se retiró esa propiedad sin cambiar ninguna aserción. Retry `39bfb752` (38766): assembleDebug correcto y `WidgetShotTest.clock` 1/1, capturas nuevas ES/EN/PT día/noche.
- `de3c3cf0`: 15 previews del selector regenerados a partir de RemoteViews reales de los tests. Se verificó fecha de generación, tamaño y alfa interior de 170 (reloj) o 229 (otros widgets), sin wallpaper personal. Sesión 17929, primera ejecución ES: assembleDebug correcto, **15/15 pruebas del punto 15 y 2/2 capturas iniciales de Santos**, sin fallos. El posterior comando PT no llegó a ejecutar tests por un error de argumentos de PowerShell (`Task '-' not found`); se sustituyó por argumentos explícitos.
- La revisión visual de la captura ES de Santos mostró que el botón flotante de retroceso tapaba parte de San Ambrosio. En `33510f0d` se reserva la altura de las barras seguras más 64dp antes de la celebración anclada (sin reordenar ni eliminar fechas); se añade una aserción de separación de 8dp entre el botón y la fila de la celebración en el arnés real de capturas. Sesión 67493: **assembleDebug correcto, SaintsTodayTest 2/2 y FullAppScreenshotTest 6/6** (ES/PT día/noche y ES 130% a 360×1600dp, fecha 2026-12-07), 0 fallos, errores u omitidas. XML confirmados en `%TEMP%/chaty-cierre-interfaz-saints-final`. Capturas nuevas `saints_lumen_{light,dark}_{es,pt}.png` y `saints_lumen_{light,dark}_es_scale_130_w360_h1600.png`, generadas entre 15:14 y 15:16 UTC−3. Inspección de las seis: San Ambrosio queda íntegro y separado del botón; el fragmento de San Nicolás anterior permanece parcialmente oculto por el botón flotante y recuperable al desplazar hacia arriba. No se afirma que toda fila durante el scroll quede libre del botón. La captura ES anterior se descarta.

Los XML de cada ronda quedan archivados en TEMP. [Lámina de evidencia](FIX-CIERRE-INTERFAZ-CHATY-shots/_contact.png): **102 paneles**: 24 reales de WidgetShotTest en ES/EN/PT día/noche, incluidos reloj compacto y transparente, y victorias al 130%, más seis vistas de Santos y 72 vistas de entrada de la app. Se verificaron las fechas de generación de las rondas correctas y se inspeccionaron la lámina de widgets reducida, muestras originales, las seis capturas de Santos y las 72 vistas de entrada en láminas reducidas. Los nombres largos de ciudades y celebraciones mantienen la elipsis prevista por su diseño; la hora, el estado meteorológico y los contadores superan las aserciones de ajuste. Los estados internos enumerados abajo siguen pendientes.

## Límites y revisión

### Crítico independiente · 7-dic, segunda revisión

El subagente worker-9 revisó `1ba8df05` de solo lectura, sin ejecutar Gradle ni modificar archivos. Veredicto: no aprobada todavía para publicación. Hallazgo M: `currentLesson` calculaba `firstVisibleItemIndex+1`, por lo que saltar a una lectura podía señalar la siguiente. En `dc980388` se usa el índice real del primer ítem visible; si un salto se limita por el final de la lista se conserva la selección explícita mientras permanezca su posición visible, y se retira al desplazar. Se añaden dos pruebas de selección de las cuatro lecturas y regreso al inicio al 130% y 200%, con fuente API simulada y Vaticano no disponible. Pendientes de ejecución. No se afirma TTS real. El crítico también solicita evidencia interna de los recorridos ya documentados, horarios parroquiales con fixture y plan bíblico. Jose ha aplazado expresamente la prueba en teléfono físico, no las verificaciones de software.

### Seguimiento de la evidencia restante · 7-dic

- Primer recorrido dirigido `shots.details=closure-interface` (sesión 86156): compiló los tests; Inicio nocturno mostró el contador «0 de 12» y el horario localizado. El desplazamiento hacia «Más para hoy» quedó bloqueado dentro de `performScrollToNode` (confirmado mediante volcado de hilos de la JVM de tests). Se canceló esa ejecución propia sin afectar otros agentes; el mutex quedó libre. No se cuentan esas dos PNG duplicadas ni esta sesión cancelada como una ronda aprobada.
- Segundo intento (28707): compilación de tests correcta; 0/2 métodos ES, ambos fallan en `today_more_toggle` por seleccionar el nodo unmerged que no posee OnClick. El bloqueo anterior no se reproduce. Es un fallo del recorrido de prueba, no prueba de una regresión de producción. XML en `%TEMP%/chaty-cierre-interfaz-closure-es-path`. No se integra el arnés experimental fallido.
- Sesión 49676: recorrido normal de entrada de FullAppScreenshotTest, sin `shots.details` ni activar el modo experimental. **6/6 métodos correctos**, 0 fallos, errores u omitidas. Tres ejecuciones: ES 411×891dp y PT 411×891dp al 100%, ES 360×780dp al 130%; día y noche en cada caso, `shots.date=2026-12-07`. `shots.only=home,habits_virtues,spiritual_life,reminders,confession,first_fridays,my_path,study_orders,parishes,more,plans,bible`. Filtros `--tests com.example.screenshots.FullAppScreenshotTest.appleLight` y `--tests com.example.screenshots.FullAppScreenshotTest.appleDark`, con el mismo mutex y opciones de Gradle de arriba. XML en `%TEMP%/chaty-cierre-interfaz-roots-{es,pt,es130}`. Las 72 PNG se generaron entre 15:42:43 y 15:49:43 UTC−3; comprobada su frescura por variante. Lámina única de 1560×14470 px. Se retiró únicamente el cambio experimental local de FullAppScreenshotTest al terminar, manteniendo la aserción de Santos versionada anteriormente. No hubo cambios de producción en esta ronda.
- Inspección de las vistas de entrada: contador «0 de 12», horario localizado, cabeceras Hábitos y Diario, tipo de Opus Dei, explicación del perfil y privacidad de Confesión, «2 programados»/«2 agendados» con permisos desactivados, interruptores apagados y encendidos visibles al 100% (PT, ambos modos), y «perguntas de fé» en la descripción de Prácticas PT. A 130%, algunos controles están debajo del área visible y requieren scroll; el placeholder de búsqueda de Parroquias tiene elipsis. La evidencia de entrada no demuestra el comportamiento de interacciones internas ni horarios de parroquia cargados.

- Sin teléfono físico; ninguna captura de vatican.va ni datos personales. Sin APK, credenciales ni cambios de firma/versionCode.
- El fondo del reloj completamente transparente depende del wallpaper para el contraste; no se garantiza legibilidad en todos los fondos. El modo translúcido sigue siendo el predeterminado.
- Falta evidencia visual específica de las cabeceras de Prácticas y Preguntas de fe, resumen de permisos de Hábitos, estado vacío de Recordatorios y Ritual de la noche (incluidos interruptores al 130%), barra y salto de lectura de Misa, opciones de fuente, rangos/continuación de los días auditados del plan, estado futuro/reinicio/aviso/fuentes de Primeros viernes, icono compartir y fondo durante carga de imagen de santo. Las parroquias de la captura no tienen horarios cargados. La pregunta EN 24 y las comillas se comprobaron en fuente; no se afirma captura específica. No se hicieron las pruebas adicionales propuestas de contraste de switch, navegación de Misa ni UI del plan, ni reproducción TTS real. Santos, widgets y vistas de entrada ya tienen evidencia inspeccionada por el autor, no por un crítico independiente. Revisar la rama de forma independiente antes de integrar; no confundir este checkpoint con una entrega aprobada.
- No se asume revisión independiente de FIX-5f, cierre doctrinal ni remates 7 por haber asumido el trabajo de interfaz de Codex.
