# Cierre de interfaz · Chaty en sustitución temporal de Codex

Estado: implementación de los puntos 1–15; **entrega parcial, pendiente de validar el último commit y completar capturas**. Base oficial `354ad73d` (Catholic1 2.6.1). Rama propia `ext/fix-cierre-interfaz-chaty`; no se integra ni se publica versión por cuenta propia. No modifica la rama entregada de remates 7 de Codex ni las ramas doctrinales de Chaty. Fuente del alcance: [AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md), [FIX-B-REPORT.md](FIX-B-REPORT.md), especificación [CATHOLIC1.md](../design/CATHOLIC1.md).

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

Ocho usos de iconos sustituidos, no queda `IosShare` en producción; dos comillas rectas comprobadas por lectura de la fuente. `git diff --check` correcto. Se añadieron `SaintsTodayTest` (fecha fija, alternativa cuando no hay santo ese día, acceso a filtros) y `WidgetStyleTest` (recursos Inter y contraste de superficies translúcidas sobre blanco/negro). Compilación y pruebas dirigidas iniciadas en sesión 5005: **resultado aún no confirmado**. Filtros: SaintsTodayTest, WidgetStyleTest, WidgetRemoteViewsTest, ClockWidgetReviewTest, screenshots.WidgetShotTest. Las capturas de la app ES/PT día/noche y ES 130% a 360 dp siguen pendientes; no se sustituye la lámina ni se presenta una entrega final hasta disponer de evidencia fresca.

## Límites y revisión

- Sin teléfono físico; ninguna captura de vatican.va ni datos personales. Sin APK, credenciales ni cambios de firma/versionCode.
- El fondo del reloj completamente transparente depende del wallpaper para el contraste; no se garantiza legibilidad en todos los fondos. El modo translúcido sigue siendo el predeterminado.
- Falta validar visualmente las pantallas modificadas (en especial barra de Misa, interruptores, navegación de Santos al día actual, tamaños de letra y widgets). Revisar la nueva rama de forma independiente antes de integrar; no confundir el checkpoint de código con una entrega aprobada.
- No se asume revisión independiente de FIX-5f, cierre doctrinal ni remates 7 por haber asumido el trabajo de interfaz de Codex.
