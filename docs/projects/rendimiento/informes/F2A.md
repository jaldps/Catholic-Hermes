# Informe de F2A · Inicio y trabajo de fondo

## Identidad

- **Responsable, rama y fecha.** F2A, `ext/perf-inicio`, 2026-12-18.
- **SHA.** Rama creada desde `074e526f` y fusionada con `ext/perf-integracion` en `8d856a2e` (merge `6feace3b`). Código ensayado: `f4296407` (CI 50324131061, verde). El SHA del informe se comunica aparte.
- **Hipótesis por punto de la ficha.**
  1. Sin trazas no se puede separar el coste del arranque. Se añade instrumentación local.
  2. `finishStartup` hacía trabajo prescindible en el hilo principal justo antes del primer fotograma con contenido.
  3. Con un idioma guardado distinto del del teléfono, la carga diaria provisional se desperdicia.
  4. El catálogo de novenas compite por E/S al arranque.
  5. Las llamadas directas a `refreshAll` se duplican con la observación de widgets o bloquean el hilo principal.
  6. Al volver de Ajustes la reconciliación de avisos se repite.
- **Archivos.** Código: `MainActivity.kt`, `data/reminders/ReminderScheduler.kt`, `widget/AppWidgets.kt`, `data/repository/CatholicDataRepository.kt` (solo trazas en `init`/`reloadNovenas`/`refreshSaintOfTheDay`, sin tocar referencias ni búsqueda) y el nuevo `data/diagnostics/StartupTrace.kt`. Pruebas: tres nuevas (`DailyStartupRequestTest`, `ReminderRescheduleCoalescingTest`, `WidgetStartupRefreshTest`). En `HomePrayerMomentNavigationTest` solo se añade `useInlineAudio(...)` al gestor de voz que crea; sus aserciones no cambian. Además, `ci/pruebas.txt`.
- **Compartidos.** Ninguno fuera de la ficha. `LiturgicalTtsManager.kt`, `setLanguage` antes de `appReady` y `refreshAvailability` en `onResume` quedan intactos.
- **Condiciones.** Sin SDK ni teléfono en la sesión. Compilación y pruebas Robolectric en GitHub Actions (`Perf check`), APK de depuración con clave desechable.

## Qué cambió y por qué (una causa a la vez)

| Punto | Demostración determinista (antes) | Decisión | Interruptor en memoria |
|---|---|---|---|
| 1 Trazas | — | `StartupTrace`: tramos `c1.start.create/repository/voice/database/backupservice/recovery/preferences/ready/content`, `c1.day.load`, `c1.catalog.novenas`, `c1.widget.refresh`, `c1.alarm.reschedule` y contadores `c1.n.*`. Secciones asíncronas para Perfetto (API 29+), contadores en memoria y línea temporal opcional (apagada). Sin texto, nombres, idiomas, fechas ni disco o logcat. | `StartupTrace.timelineEnabled` (apagado). Sin efecto en la conducta. |
| 2 / 5 Widgets en el arranque | `WidgetStartupRefreshTest`: con el redibujo en línea, `c1.n.widget.main = 1`. `refreshAll` corría en el hilo principal dentro de la continuación de `finishStartup`, después de `appReady = true` y antes del fotograma que lo compone. Son 6 consultas `getAppWidgetIds` por Binder, las difusiones y la alarma de medianoche. | `AppWidgets.refreshAtStartup` hace el mismo `refreshAll` en un ámbito propio de E/S. Con cuatro widgets de tres proveedores salen las mismas difusiones (ids por proveedor) y la misma alarma de medianoche. Sin widgets no hay difusiones y la alarma se cancela. El trabajo no depende de la actividad, así que una rotación rápida no lo pierde. | `AppWidgets.startupRefreshInBackground = false` vuelve al redibujo en línea. |
| 5 Duplicación con la observación | La misma prueba con BD en memoria: insertar las semillas de arranque y redibujar no provoca un segundo redibujo observado (`c1.n.widget.observed = 0`, 1 pasada en total). Un hábito cumplido redibuja exactamente una vez. | No hay duplicado: no se consolida nada. Las llamadas desde `ReminderBootReceiver` (reloj, zona, idioma del sistema) y desde la medianoche siguen siendo directas e inmediatas. | — |
| 6 Avisos al volver de Ajustes | `ReminderRescheduleCoalescingTest`: una reanudación llama dos veces a `rescheduleAll` en el mismo mensaje del hilo principal (`MainActivity.onResume` y el observador ON_RESUME de Recordatorios). Antes eran **2 pasadas completas** (recordatorios y avisos: almacenes, catálogo y una llamada a AlarmManager por elemento). | Las peticiones del mismo mensaje, o hechas mientras corre una pasada, comparten la siguiente: **1 pasada**, 1 agrupada y las mismas alarmas y extras de idioma. Cada petición sigue seguida de una pasada que empieza después de ella, en el último idioma. En el hilo principal la pasada arranca al terminar el mensaje en curso (se publica en el `Handler` principal); desde otros hilos arranca enseguida. Una petición posterior a una pasada iniciada obtiene la suya. No se quita ninguna defensa: tiempo límite de 15 s, error visible y bloqueo `reconciliation`. | `ReminderScheduler.coalesceRequests = false` restaura una pasada por petición, lanzada al instante (código original). |
| 3 Carga diaria provisional | `DailyStartupRequestTest`: con el idioma del teléfono igual al guardado, 1 carga y 1 consulta del santo. Con uno distinto (teléfono PT, guardado ES), **2 cargas y 2 consultas**: una en PT que la persona no llega a ver. | **Sin cambio.** El resultado provisional nunca se muestra: el repositorio y `MainApp`/`BibleScreen` comparan fecha, idioma y reglas, y el santo solo se publica si coinciden idioma y fecha. Retrasar la carga hasta conocer el idioma guardado quitaría la ventaja del caso común, en que la carga avanza en paralelo con la barrera de recuperación. El coste aparece solo cuando los idiomas difieren y corre en E/S, fuera del camino del primer fotograma. Se mantienen la primera carga sin red, el cambio de día (sondeo de 30 s), la zona y el reintento. | — |
| 4 Catálogo de novenas | Solo traza (`c1.catalog.novenas`). Ya corre en una corrutina de E/S y los cuerpos se cargan bajo demanda. | **Sin cambio.** Sin medida en teléfono no se demuestra competencia. Diferirlo trasladaría la espera al primer toque de Novenas o a la búsqueda global. | — |

**Barreras.** El orden de `finishStartup` no cambia. Primero va la recuperación de un respaldo pendiente (si falla, la hoja de recuperación y ningún dato). Después vienen las semillas, las preferencias, las reglas, el idioma guardado, `setLanguage` del motor y `appReady`. Solo entonces se reconcilian los avisos, empieza la observación y se redibujan los widgets. No se escribe nada nuevo antes de la barrera. El idioma y el tema siguen esperando `appReady` y las preferencias, sin destello. La navegación desde un recordatorio (`pendingReminderId`) no se toca.

## Evidencia

| Caso y condición | N | Antes | Después | Unidad | Errores | Evidencia |
|---|---:|---|---|---|---|---|
| Redibujo inicial con 4 widgets (3 proveedores) | 1 | 1 en el hilo principal; 3 difusiones; 1 alarma de medianoche | 0 en el hilo principal; mismas 3 difusiones e ids; 1 alarma | llamadas | 0 | CI 50324131061 · `WidgetStartupRefreshTest` |
| Redibujo inicial sin widgets | 1 | 0 difusiones, alarma cancelada | idéntico, fuera del hilo principal | — | 0 | ídem |
| Semillas + redibujo inicial, luego un hábito | 1 | — | 1 redibujo inicial + 0 observados; el hábito da 1 observado | redibujos | 0 | ídem |
| Volver de Ajustes a Recordatorios | 1 | 2 pasadas | 1 pasada, mismas alarmas | pasadas | 0 | CI · `ReminderRescheduleCoalescingTest` |
| 2 peticiones durante una pasada en curso | 1 | 2 pasadas | 1 pasada en el último idioma | pasadas | 0 | ídem |
| Petición después de una pasada iniciada | 1 | 2 | 2 (sin agrupar) | pasadas | 0 | ídem |
| Arranque con idioma guardado = teléfono | 1 | 1 carga, 1 consulta del santo | sin cambio | — | 0 | CI · `DailyStartupRequestTest` |
| Arranque con idioma guardado ≠ teléfono | 1 | 2 cargas, 2 consultas (1 descartada) | sin cambio, documentado | — | 0 | ídem |
| Arranque frío, caliente, desde recordatorio y vuelta de Ajustes (ms) | — | pendiente | pendiente | ms | — | requiere teléfono (abajo) |

Todas son pruebas Robolectric con reloj real y un solo dispositivo simulado. Cuentan trabajo y no son latencias de teléfono.

## Pruebas

- **CI 50324131061 sobre `f4296407`: verde.** Compilación de app y pruebas, clases de `ci/pruebas.txt` y APK de depuración. F2A: `DailyStartupRequestTest` 2/2, `ReminderRescheduleCoalescingTest` 4/4, `WidgetStartupRefreshTest` 3/3, `ReminderSchedulingTest` 2/2, `ReminderReliabilityRegressionTest` 4/4, `NoticeSchedulingTest` 8/8, `WidgetRemoteViewsTest` 4/4, `BackupCoreTest` 28/28 y `HomePrayerMomentNavigationTest` 4/4. Las clases de F1 de la lista siguen en verde.
- **CI 50321412814 sobre `6feace3b`: fallida.** Dos pruebas nuevas de widgets fallaron porque Robolectric no deja colocar widgets sin `setAllowedToBindAppWidgets(true)`. Se corrigió la preparación de la prueba (`f4296407`). No hubo cambio de app ni de aserciones.

## Pendiente de teléfono (procedimiento exacto)

Perfil de laboratorio con datos ficticios y el mismo APK de depuración, base (`8d856a2e`) y candidato (`f4296407`), alternados en el mismo dispositivo. Al menos 3 pasadas preliminares por condición, 20 para conclusiones. Publicar mediana, P95, máximo y N.

1. **Traza.** `adb shell perfetto -o /data/misc/perfetto-traces/f2a.pftrace -t 20s sched freq am wm gfx view binder_driver dalvik --app <paquete de depuración>`. Para las secciones asíncronas de la app hace falta `atrace` con la categoría de app activada. Medir los tramos `c1.start.*`, `c1.widget.refresh` y `c1.alarm.reschedule`, el `Choreographer#doFrame` del primer fotograma con contenido y los contadores `c1.n.*`.
2. **Arranque frío.** `adb shell am force-stop <paquete>`, luego `adb shell am start -W -n <paquete>/com.example.MainActivity`. Anotar `TotalTime` y, en la traza, `c1.start.content` y el primer fotograma tras `c1.start.ready`. Repetir con 0 y con 3 widgets en la pantalla de inicio, y con idioma guardado igual y distinto del teléfono.
3. **Arranque caliente.** Botón Inicio y volver desde Recientes, o `am start -W` sin `force-stop`. Mismo registro. `c1.n.alarm.reschedule` sube en 1 y `c1.n.alarm.coalesced` no.
4. **Desde recordatorio.** Activar un recordatorio ficticio a 1 minuto y tocar la notificación con la app cerrada y con la app en segundo plano. Comprobar un solo destino (sin doble navegación) y el idioma correcto. Medir `TotalTime` y el primer fotograma.
5. **Vuelta de Ajustes.** En Recordatorios, abrir Ajustes del sistema (notificaciones o alarmas exactas), cambiar el permiso y volver. Contar las secciones `c1.alarm.reschedule`: base 2, candidato 1. Comprobar con `adb shell dumpsys alarm | grep -A3 <paquete>` que quedan las mismas alarmas y que la tarjeta de permisos se actualiza.
6. **Widgets.** Con 0, 1 y varios widgets: cambio manual (hábito, novena), medianoche (adelantar el reloj), misa y preceptos, cambio de zona horaria o reloj, clima, idioma y hábitos. Cada widget debe mostrar el dato nuevo sin retraso perceptible.

## Riesgos, desactivación y recomendación

- **Riesgos.** El redibujo inicial ya no está ordenado respecto del primer fotograma: un widget puede actualizarse unos milisegundos después de abrirse la app. La agrupación de avisos arranca la pasada al final del mensaje principal en curso, un retraso de microsegundos a un fotograma. Las alarmas urgentes (disparo, arranque del sistema, cambio de reloj) no pasan por `rescheduleAll`.
- **Desactivar o revertir sin borrar datos.** `AppWidgets.startupRefreshInBackground = false`, `ReminderScheduler.coalesceRequests = false` y `StartupTrace.timelineEnabled = false` (por defecto). También se puede revertir `5d84088` y `f4296407`.
- **Para otros encargos.** `RemindersScreen` (no es de F2A) ejecuta además `scheduleEnabled` directamente en un `LaunchedEffect(languageCode)` al entrar. Es otra reconciliación de recordatorios que no pasa por la agrupación, y se deja tal cual.
- **Recomendación.** Aceptable por código y CI. Ganancia en milisegundos pendiente de teléfono.
