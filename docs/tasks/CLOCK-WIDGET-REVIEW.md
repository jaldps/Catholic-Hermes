# Revisión · widget de reloj (`ext/clock-widget`)

## Revisión 1 · 5-dic (coordinador + crítico Opus) · **CAMBIOS**

Entregado en `c1f0c4d` (Codex), sin REPORT. El coordinador pasó `WidgetRemoteViewsTest` (2/2) y `WidgetShotTest` (4/4) en un worktree temporal.

**Bien hecho:**
- **Red y privacidad:** solo se envían la ciudad escrita y las coordenadas del centro de la ciudad, por HTTPS, sin clave ni permiso de ubicación. Hay timeout de 4 s, tope de 32 KB, espera de 30 min entre intentos, y los datos se borran al quitar el widget.
- **`TextClock`:** no usa alarmas por minuto y sigue el formato 12/24 h y la zona del sistema.
- **«Hábitos N/12»:** sale del mismo origen que el widget de prácticas.
- **Configuración:** devuelve `RESULT_CANCELED` por defecto y es reconfigurable.
- No se pierde ningún id ni descripción de accesibilidad.

### Obligatorio

Las rutas son relativas a `app/src/main/`.
1. **La hora no se lee sobre fondos claros.** El contraste medido es 1,39:1 sobre azul claro y 1,1:1 sobre blanco; el mínimo para texto grande es 3:1. Añade un velo marino redondeado (radio 28dp, alrededor del 60 %, que da unos 4:1 sobre blanco) detrás de la hora y las píldoras (`layout/widget_clock.xml:32-35`).
   - La transparencia total queda como opción «Fondo: Velado / Transparente» en la configuración, con Velado por defecto. Si Jose decide otra cosa, el coordinador lo dirá aquí.
2. **La vista previa del selector sale casi invisible:** fondo transparente en `widget_clock_preview*.png` y en el `previewLayout` (`xml/widget_clock_info.xml:11`). Usa el velo marino en las dos.
3. **Batería:** `updatePeriodMillis="1800000"` despierta el teléfono 48 veces al día. Súbelo a 1-2 h (la lectura caduca a las 3 h), o usa WorkManager con condición de red (`xml/widget_clock_info.xml:15`).
4. **El widget «Día litúrgico» compacto corta la referencia del Evangelio** («San Mateo 25, 3…»), porque la marca nueva de 16dp le quita ancho (`layout/widget_liturgical_day.xml:57-66`). Quita la marca en el tamaño compacto. Quita también la exención de este widget en el control de corte de `WidgetShotTest` (~l.215), para que falle si vuelve a pasar.

### Muy recomendable
- **Configuración** (`AndroidManifest.xml:134-140`):
  - añade `android:taskAffinity=""` y `excludeFromRecents="true"`, para volver a la pantalla de inicio y no a la app;
  - aplica Día/Noche, la fuente, la escala de texto y el alto contraste del usuario, no solo `designLanguage` (`ClockWidgetSetupActivity.kt:66-67`);
  - lee el idioma antes del primer fotograma;
  - pon el banner bajo la barra de estado con el marco de pantalla, sin `safeDrawingPadding()` alrededor de `AppDetailHeader` (`:95-96`);
  - usa los componentes de `AppComponents` en lugar de `Text` sueltos (`:98-99`, `:136`);
  - añade capturas ES/EN/PT de día y de noche.
- **«Misa hoy»:** debe contar también los días de precepto con `ObligationDays.on(date, rules, obligationDays)` (`data/notices/NoticeSelector.kt:113`), no solo los domingos (`ClockWidget.kt:79`). Ejemplo: el 8 de diciembre de 2026 cae en martes. El destino del toque lo decide Jose; mientras tanto, el mismo que los avisos de domingo (Inicio).
- **Atribución de Open-Meteo** (CC BY 4.0): añádela en Licencias → «Otros créditos» (`ui/screens/LicensesScreen.kt:128-141`).
- **12 h:** `format12Hour="h:mm"` y un `TextClock` pequeño aparte para AM/PM, porque «10:08 AM» encoge la hora (`widget_clock.xml:19-36`).
- **Iconos del clima:** usa vectores teñidos en lugar de emoji y símbolos («≋», «·», ⛅, ⛪ a 9sp) (`ClockWidget.kt:117-125`, `widget_clock.xml:81-82`).
- **Píldoras:** dales tamaño fijo común. «Configurar clima» pasa a «Añadir clima» / «Add weather» / «Adicionar clima».
- **Colores:** pasa los valores fijos (`widget_clock.xml:32,35,94,125,146`, `drawable/widget_clock_pill.xml`) a `values/widget_colors.xml`.
- **Fahrenheit:** usa `LocalePreferences.getTemperatureUnit()` (androidx.core) en lugar de comprobar si el país es US (`ClockWidget.kt:87`).
- **Coordenadas:** redondéalas a 2 decimales antes de enviarlas (`ClockWeather.kt:91-92`).
- **Marca de 16dp:** a ese tamaño se ve como una mancha (`widget_my_path.xml:42-51`, `widget_practices.xml:57-64`). Usa 20dp o quítala en esos tamaños.
- **«Mis prácticas»:** vuelve a centrar el título; ahora va al inicio mientras el anillo sigue centrado (`widget_practices.xml:20-49`).
- **Textos:**
  - ES: «Clima no disponible», «Tormenta», «Clima del reloj», y minúscula tras los dos puntos.
  - PT: «clima atual».
- **Tests:**
  - lectura de `ClockCity` y `ClockConditions`, con coordenadas fuera de rango y JSON malformado;
  - `isRecent`;
  - conversión de códigos del tiempo a iconos;
  - espera de 30 min entre intentos;
  - borrado al eliminar el widget;
  - resultado de la pantalla de configuración.

### Conflictos con `ext/victories-widget`
Son triviales: `AndroidManifest.xml`, la lista de proveedores en `AppWidgets.kt` (deben entrar los dos) y el import en `WidgetShotTest`. Lo más sencillo es que `ext/clock-widget` haga merge de `ext/victories-widget` cuando esa rama esté corregida, y se integren juntas.

Entrega en la misma rama, con capturas regeneradas y un REPORT breve.

## Estado · 5-dic, 16:25 UTC (coordinador)

Codex integró la rama directamente en `CatholicGPT` y publicó **Catholic1 2.5.19** (`a0d810d`). No hubo segunda ronda del crítico del coordinador; su REPORT cita una revisión visual propia.

**Comprobado por el coordinador en la 2.5.19:** los 4 obligatorios están resueltos.
- Velo marino por defecto (4,96:1 sobre blanco), con opción transparente.
- Vista previa con velo.
- `updatePeriodMillis` a 1 h.
- Referencia abreviada en «Día litúrgico» compacto.
- También: la pantalla de configuración ya no trae la app al frente (`taskAffinity`).

**Pendientes para una próxima ronda de Codex:**
- «Misa hoy» sigue contando solo los domingos. Usa `ObligationDays.on(...)` para incluir los días de precepto.
- Falta la atribución de Open-Meteo (CC BY 4.0) en Licencias → «Otros créditos».
- Quedan los demás recomendables de la revisión 1: 12 h con AM/PM aparte, iconos vectoriales del clima, textos y tests de lectura y de la pantalla de configuración.

## Estado · 5-dic, 17:25 UTC (coordinador)

Codex publicó **Catholic1 2.5.20** directamente (`08deebd`): fecha bajo la hora, ciudad en el clima y «Usar mi ubicación».

Comprobado por el coordinador:
- «Usar mi ubicación» solo actúa cuando la persona lo pulsa y pide la ubicación aproximada, un permiso que la app ya declaraba.
- Redondea las coordenadas a 2 decimales y resuelve la ciudad con el `Geocoder` del teléfono.
- La persona confirma la ciudad antes de guardarla. A Open-Meteo solo van esas coordenadas redondeadas.
- Para la privacidad es correcto.

Siguen pendientes los puntos del estado anterior: «Misa hoy» en días de precepto, atribución de Open-Meteo y recomendables.

## Revisión 2 · 6-dic (coordinador + crítico Opus) · **APROBADO CON CAMBIOS menores**

Ronda corta de Chaty en el fork (`1a8923d7`), retomada por encargo directo de Jose.

**Resuelto:**
- «Misa hoy» usa `ObligationDays.on(fecha, CalendarRules, NoticeStore.obligationDays)` sin suponer la ley de ningún país, cuenta los domingos y se refresca al cambiar la selección.
- Atribución de Open-Meteo y GeoNames en Licencias.
- Coordenadas de ciudad redondeadas a 2 decimales.
- Encargo de las API de lecturas y palabras de los Papas: ya estaba hecho en la 2.5.4 (`8b15f34a`). **Cerrado.**

**Remates (ronda corta):**
1. **(M) Botón de clima:** en ES al 130 %, «Añadir / clima» ocupa dos líneas grandes y pesa más que la temperatura; «Clima no disponible / Madrid» queda apretado en tres. Vuelve a `maxLines=1` con autoajuste hasta unos 11 sp, o un texto más corto (`widget_clock.xml:177`).
2. **Licencias:** una sola fila «Open-Meteo · GeoNames», con subtítulo «Datos del clima y de ciudades · CC BY 4.0 · Adaptados», sin punto final, con icono (`Icons.Outlined.Cloud`) como las filas vecinas y enlace a `open-meteo.com/en/license`. En EN, «License».
3. Igualar los textos del clima: EN «Weather unavailable» y PT «Clima indisponível», como sus descripciones.
4. Leer `obligationDays` con su propio `runCatching` y `emptySet()` como respaldo, para no perder idioma y reglas si falla NoticeStore (`AppWidgets.kt:344-349`).
5. Añadir a las capturas un fotograma del martes 8 de diciembre con «Misa hoy» por precepto.
