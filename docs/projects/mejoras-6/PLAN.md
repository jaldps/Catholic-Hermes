# Seis mejoras para la próxima actualización de Catholic1

Pedido del propietario (20 dic 2026). Base: `CatholicGPT` en `b64cfdf0` (2.6.16, código 97).
Rama de trabajo: `ext/mejoras-6`. Nada se fusiona, se versiona ni se publica sin el sí explícito del propietario.

| # | Mejora | Quién | Tamaño | Riesgo |
|---|---|---|---|---|
| 1 | Avisos discretos o intrusivos para rezar | Claude | Grande | Alto (permisos de Android) |
| 2 | Reloj: abstinencia, precepto y novena del día | Claude | Medio | Bajo |
| 3 | Botón «Terminar novena» | **Codex** | Pequeño | Bajo |
| 4 | Vela movible, que responde al movimiento y se apaga soplando, con humo | Claude | Medio-grande | Medio (micrófono) |
| 5 | Selector de fondos: desplegable, Favoritos y Personalizar | Claude | Medio | Medio (galería) |
| 6 | Orar → Novenas: «A quién», «Intención» y «Origen» en una línea | **Codex** | Pequeño | Bajo |

Las dos para Codex son la 3 y la 6: cada una vive en un solo archivo de interfaz (`PrayersAndNovenasScreen.kt`),
reutiliza piezas que ya existen (`resetNovenaDays`, `AppMenuChip`), no pide permisos ni toca Android nativo,
y se comprueba con pruebas de Compose sencillas. Sus encargos están en [codex/](codex/).
Las cuatro restantes se construyen en `ext/mejoras-6`; la 3 y la 6 no tocan los mismos archivos que ellas,
salvo `PrayersAndNovenasScreen.kt`, que las otras cuatro no modifican.

Orden de construcción: 2 (base para comprobar CI) → 5 → 4 → 1. La 1 va al final porque es la que más se
prueba en el teléfono. Las cuatro se hacen en paralelo en copias separadas y se integran tras una crítica
independiente de solo lectura, como en el trabajo de rendimiento.

---

## 1 · Avisos discretos o intrusivos

**Qué pide:** cada recordatorio puede ser *discreto* (la notificación de siempre) o *intrusivo* (una ventana a
pantalla completa, con un fondo bonito, que tapa todo hasta que se cierra). Ejemplos: «Ángelus · 6:00» con una
frase; «Coronilla de la Misericordia · 15:00» con la promesa. Dos botones: Cerrar e Ir a la oración (abre la app
directamente en esa oración). Se puede elegir cualquier devoción (novena, Rosario, oración de la noche…) y todo es
configurable.

**Cómo:**
- `ReminderStore`: nueva preferencia por recordatorio `rem_style_<id>` = `discreet` | `intrusive` (por defecto
  `discreet`, así nadie ve cambios sin pedirlo). Lo mismo para los avisos de seguimiento que ya existen y son
  devociones: novena del día (`NOVENA_DAY`), Rosario de la tarde (`ROSARY_EVENING`), examen (`EXAMEN_NIGHT`) y plan
  de lectura (`PLAN_DAY`), con la clave `notice_style_<tipo>`.
- `ReminderCatalog`: se añade «Santo Rosario» (20:00, apagado por defecto) como recordatorio propio; la novena y el
  examen siguen siendo avisos de seguimiento (solo suenan si hay una novena o un plan en curso).
- Nuevo `PrayerAlertActivity` (Compose, `showWhenLocked`, `turnScreenOn`, `excludeFromRecents`, `taskAffinity=""`,
  sin historial): fondo de las obras ya incluidas en la app, título, hora, una línea de apoyo y los dos botones.
  «Ir a la oración» reutiliza la misma ruta que la notificación (`ACTION_OPEN_REMINDER` → `MainApp`).
- Presentación al sonar la alarma (`ReminderReceiver` y `NoticeScheduler.onFire`):
  1. Si el usuario concedió **«Mostrar sobre otras apps»** (`SYSTEM_ALERT_WINDOW`), se abre la ventana al momento,
     aunque esté usando otra app: ese permiso exime a la app de la restricción de abrir actividades en segundo plano.
  2. Si no, notificación de prioridad alta con *full-screen intent* (`USE_FULL_SCREEN_INTENT`): con la pantalla
     bloqueada o apagada abre la ventana; con el teléfono en uso queda como aviso emergente que la abre al tocarlo.
  3. Siempre queda la notificación normal como respaldo, para no perder el recordatorio.
- Canal nuevo «Recordatorios intrusivos» con importancia alta; el canal actual no cambia.
- Recordatorios → cada fila: «Estilo: Discreto / Intrusivo». Al elegir Intrusivo sin permiso, una hoja explica
  por qué hace falta «Mostrar sobre otras apps» y lleva a Ajustes. Botón «Probar aviso intrusivo».
- **Textos de la ventana:** solo contenido que ya está en la app y tiene fuente registrada (promesas de las
  coronillas, notas de las oraciones, versículos de la Biblia incluida con su cita). No se inventa ninguna frase.
  La promesa de la Coronilla se toma del texto que la app ya muestra.

**Riesgos:**
- Android 14+ limita `USE_FULL_SCREEN_INTENT` a apps de llamadas y alarmas cuando se instalan desde Play; en una
  instalación directa puede venir denegado y hay que enviar al usuario a Ajustes. Por eso el camino principal es
  «Mostrar sobre otras apps».
- `SYSTEM_ALERT_WINDOW` en Play exige justificarlo; Catholic1 se distribuye fuera de Play, pero hay que tenerlo en
  cuenta si algún día se publica allí.
- Fabricantes con ahorro de batería agresivo (Xiaomi, Samsung) pueden retrasar alarmas; ya se usan alarmas exactas
  cuando el sistema lo permite. Sin cambios de batería.
- No sonar con el modo No molestar salvo lo que el sistema permita. La ventana no reproduce sonido propio.

**Pruebas:** estilo guardado y leído; con estilo discreto todo sigue igual; el presentador elige ventana,
full-screen o notificación según permisos (Robolectric); la ventana muestra título, hora, línea y los dos botones
en ES/EN/PT; «Ir a la oración» lleva el id correcto.

## 2 · Reloj con abstinencia, precepto y novena

**Qué pide:** el widget de reloj debe avisar de los días sin carne, la Misa de precepto, etc., y mostrar «Novena a
… · día X de Y».

**Cómo:** el motor ya existe (`todayObservances`, que usa el widget «Reloj con avisos»). El reloj normal lo usará
también, y ambos añaden la línea de la novena en curso (`NoticeProgress.load`, con la misma regla de privacidad que
los avisos: el nombre solo aparece si la novena es del catálogo). Prioridad cuando falta sitio: precepto y
abstinencia primero, luego novena, luego la oración del momento. Se redibuja al marcar días (ya lo observa
`AppWidgets.observe`).

**Riesgos:** la abstinencia de los viernes fuera de Cuaresma depende del ajuste «Penitencia del viernes» y el
precepto de los días configurados en Recordatorios; sin configurar, el reloj solo avisa de Miércoles de Ceniza,
Viernes Santo, viernes de Cuaresma y domingos. Hay poco espacio en el tamaño pequeño.

**Pruebas:** `ClockWidget.views` con viernes de Cuaresma, domingo, día de precepto y novena en curso, en los tres
tamaños e idiomas.

## 3 · Terminar la novena (Codex)

Hoy, para quitar una novena de «En curso» hay que desmarcar sus días o buscar «Reiniciar novena» al final de la
página. Se añade «Terminar novena» junto al progreso. Encargo: [codex/03-terminar-novena.md](codex/03-terminar-novena.md).

## 4 · Vela en Mi oratorio

**Qué pide:** mover la vela de sitio, que responda al movimiento del teléfono, y apagarla soplando, con humo unos
5 segundos.

**Cómo (todo en la escena web de `assets/oratory`, sin puente JavaScript):**
- Arrastrar la vela con el dedo (un toque sigue apagándola/encendiéndola; arrastre a partir de ~10 px). La posición
  se guarda; «Restablecer posición» en Ajustes de la vela.
- Movimiento: `devicemotion` (no necesita permiso en el WebView de Android) inclina la llama con un muelle
  amortiguado. Opción «Responder al movimiento», encendida; se desactiva con «Llama quieta» o movimiento reducido.
- Soplar: opción «Apagar soplando», apagada por defecto. Al activarla se pide el micrófono
  (`RECORD_AUDIO`, concedido solo al origen de la escena en `onPermissionRequest`). Se analiza el nivel y el ruido
  de banda ancha en el propio teléfono; nada se graba ni se guarda. El micrófono solo está abierto con la vela
  encendida, la opción activa y la escena visible.
- Humo: al apagarse, por toque o soplido, partículas que suben y se disipan durante ~5 s (más breve y suave con
  movimiento reducido).

**Riesgos:** permiso nuevo de micrófono (se pide solo al activar la opción); falsos positivos por viento o ruido
(umbral y duración mínima); consumo del analizador (solo activo cuando hace falta).

**Pruebas:** modelo (arrastre vs. toque, límites de posición, detector de soplido con señales sintéticas) en
`tools/check_oratory_model.js`; escena en Chromium con `tools/check_oratory.py`.

## 5 · Selector de fondos

**Qué pide:** cambiar la cinta horizontal de categorías por: un desplegable «Todos ▾» con las categorías, al lado
«Favoritos» y al lado «Personalizar», que usa una imagen de la galería.

**Cómo:** `#chips` pasa a una fila de tres controles: `<select>` de categorías (Todos por defecto), botón Favoritos
(conmutador) y botón Personalizar. Personalizar navega a `oratory://pick-image`; `OratoryActivity` abre el selector
de fotos de Android (sin permisos de almacenamiento), reduce la imagen a 2048 px como máximo, la guarda en los
archivos privados de la app y la sirve en `https://oratory.invalid/custom/` con `WebViewAssetLoader`. La escena la
añade como fondo «Mi imagen», con los mismos ajustes de encuadre, brillo y oscuridad. Se puede reemplazar o quitar.

**Riesgos:** fotos muy grandes (se reducen antes de guardarlas); la CSP de la escena se amplía solo a esa ruta del
mismo origen; nada sale del teléfono.

**Pruebas:** la fila nueva y los filtros en jsdom y Chromium; la ruta `custom/` y la reducción de tamaño con
Robolectric.

## 6 · Filtros de novenas en una línea (Codex)

Encargo: [codex/06-filtros-una-linea.md](codex/06-filtros-una-linea.md).

---

## Comprobación y entrega

- Flujo nuevo `.github/workflows/mejoras-check.yml`, solo en ramas `ext/mejoras-**`: compila, ejecuta las clases de
  prueba listadas en [ci/pruebas.txt](ci/pruebas.txt), las pruebas de la escena del oratorio y genera un APK
  **Catholic1 Lab** (paquete `.perflab`, clave desechable) que se instala al lado de la app normal.
- Crítica independiente de solo lectura antes de integrar cada mejora.
- Pendiente del propietario: probar en el teléfono (sobre todo la 1 con pantalla bloqueada y desbloqueada, y la 4
  con micrófono). Solo con su sí: fusionar en `CatholicGPT`, subir a 2.6.17 (código 98) en
  `tools/hermes-preview.gradle` y dejar que `release-hermes-apk.yml` publique.
