# Mejora 1 · Avisos discretos o intrusivos

## Qué se construyó

Cada recordatorio diario puede llegar de dos maneras:

- **Discreto · notificación** (por defecto): la notificación de siempre, sin ningún cambio.
- **Intrusivo · pantalla completa**: una ventana que tapa todo hasta que se cierra, con una obra de la app de fondo
  bajo un velo oscuro, el nombre de la oración y la hora («Ángelus · 6:00»), el texto del recordatorio, una línea de
  apoyo con su fuente y dos botones: **Ir a la oración** (abre la app en esa oración, por la misma ruta que la
  notificación) y **Cerrar** (o Atrás). Cualquiera de los dos quita la notificación.

La elección está en la hoja de cada recordatorio (Recordatorios → tocar la fila → «Estilo del aviso») y también en
los cuatro avisos de seguimiento que son devociones: Día de la novena, Día del plan de lectura, Rosario de la tarde y
Examen de la noche. La fila muestra «Pantalla completa» cuando está en intrusivo. Con intrusivo elegido aparece
«Probar aviso intrusivo», que lanza el aviso al momento.

No se añadió un recordatorio de Rosario aparte: duplicaría el aviso «Rosario de la tarde», que ya existe a las 20:00 y ahora también admite el estilo intrusivo.

### Línea de apoyo (sin frases inventadas)

- Coronilla: la promesa tal como ya la muestra la pantalla del Rosario (Diario de Santa Faustina, 687 y 811).
- Ángelus: Lc 1,38. Rosario y Rosario de la tarde: Lc 1,28. Oración de la mañana: Mc 1,35. Ritual de la noche y
  Examen: Lc 24,29. Lectura diaria y plan: Lc 11,28. Novena: Hch 1,14.
- Los versículos están copiados letra por letra de las Biblias incluidas (Biblia Platense, Douay-Rheims-Challoner,
  Matos Soares) y se muestran con la cita y la edición. Una prueba comprueba que siguen siendo idénticos al archivo.
- Un aviso sin texto verificado no muestra línea.

## Cómo llega el aviso intrusivo

1. Con **«Mostrar sobre otras apps»** concedido, la ventana se abre al instante, aunque se esté usando otra app; al
   lado queda la notificación normal como respaldo.
2. Sin ese permiso, se publica una notificación del canal nuevo **«Recordatorios intrusivos»** (importancia alta)
   con *full-screen intent*: con el teléfono bloqueado o la pantalla apagada abre la ventana; con el teléfono en uso
   aparece como aviso emergente y, al tocarlo, abre la oración.
3. El estilo discreto sigue exactamente igual que antes.

Al elegir Intrusivo sin el permiso, una hoja explica por qué hace falta y lleva a Ajustes; en Android 14+ también
ofrece «Permitir pantalla completa» si el sistema lo tiene denegado. La elección se guarda igualmente.

## Archivos

- Nuevos: `ui/alerts/PrayerAlertActivity.kt` (ventana y `PrayerAlertScreen`), `ui/alerts/PrayerAlerts.kt`
  (presentador y canal), `ui/alerts/PrayerAlertContent.kt` (fondos y líneas), `ui/screens/AlertStyleControls.kt`
  (elección de estilo y hoja del permiso), prueba `PrayerAlertTest`.
- Cambiados: `ReminderModels.kt` (`ReminderStyle`), `ReminderStore.kt` (`rem_style_<id>`,
  `notice_style_<tipo>`), `ReminderScheduler.kt` (`openIntent`, `discreetNotification`, `deliver`; el receptor usa
  `deliver`), `NoticeScheduler.kt` y `NoticeSelector.kt` (`offersFullScreen`), `RemindersScreen.kt`,
  `NoticeSettings.kt`, `BackupValidation.kt` (tipos de las claves nuevas),
  `AndroidManifest.xml` (actividad y permisos `SYSTEM_ALERT_WINDOW`, `USE_FULL_SCREEN_INTENT`), `RemindersTest`.

## Decisiones

- Las claves de estilo viven en el DataStore de recordatorios, así que la copia de seguridad las lleva sin más.
- La ventana usa siempre la paleta nocturna de Catholic1 (el fondo es oscuro) y respeta tamaño de letra, fuente y
  contraste del usuario. La cita va sobre una tarjeta opaca, en la letra de lectura.
- No se pidió `noHistory`: la ventana se cierra sola con sus botones y no aparece en recientes.
- Un segundo aviso que llega con la ventana abierta la sustituye.

## Qué probar en un teléfono real

- Pantalla bloqueada (y apagada) con estilo intrusivo: la ventana se enciende sobre el bloqueo; «Ir a la oración»
  pide desbloquear y abre la oración correcta; «Cerrar» la quita y borra la notificación.
- Desbloqueado y dentro de otra app: con «Mostrar sobre otras apps» concedido, la ventana aparece encima; sin él,
  solo el aviso emergente del canal «Recordatorios intrusivos».
- Conceder y retirar «Mostrar sobre otras apps» desde la hoja; volver a la app y comprobar que la hoja se cierra al
  concederlo.
- Android 14 o superior: comprobar el permiso de notificaciones a pantalla completa (Ajustes → Apps → Catholic1);
  si está denegado, el aviso queda como emergente con la pantalla bloqueada.
- «Probar aviso intrusivo» en un recordatorio y en un aviso de novena; textos en ES, EN y PT; letra grande y
  horizontal (la ventana se desplaza).
- Estilo discreto: todo igual que en 2.6.16.
- Modo No molestar y fabricantes con ahorro de batería agresivo (Xiaomi, Samsung).

## Cambios tras la revisión independiente

- La notificación de prioridad alta con pantalla completa se publica siempre, también cuando la ventana se abrió
  directamente: algunos sistemas (MIUI) descartan sin aviso el inicio en segundo plano.
- «Ir a la oración» con el teléfono bloqueado espera la respuesta del desbloqueo antes de cerrar la ventana.
