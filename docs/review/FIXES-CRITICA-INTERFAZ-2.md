# Crítica de interfaz 2 · integ/fixes2 (FIX-5b + remates Codex)

Crítico Opus, solo lectura. Diff `origin/CatholicGPT...integ/fixes2` (HEAD `9a981ae9`). Sin Gradle.
Capturas: `fix-shots3/{es,en,es130}` (Robolectric; el WebView no pinta, solo el marco y el estado sin conexión).
Checklists: better-interface/layout/typography/writing/accessibility, impeccable-native, dxe-android-native-ui.

## 1 · FIX-5b de Chaty (5ca614ff) — APROBADO CON CAMBIOS

### Hallazgos previos (C1–C8)
- **C1 · CERRADO por decisión del dueño.** FIX-5C §4: las citas del Catecismo se mantienen. El coordinador restauró §2697 (`45c3fdc2`, `60e1c6f2`). Ya no aplica.
- **C2 · No verificado por mí.** El coordinador informa de que los tests dirigidos pasaron. No ejecuté Gradle.
- **C3 · RESUELTO.** `ViewerFailure { OFFLINE, PAGE }` (`CatechismWebViewer.kt:76`).
  - `missingNetwork()` (79-83) solo se usa para decidir el texto.
  - HTTP, TLS y redirección bloqueada dan PAGE (204-210, 245-251); `onReceivedError` consulta la red (243).
  - Error neutro «No se pudo cargar la página oficial» con «Abrir en el navegador» (161-177). Etiquetas separadas `catechism_viewer_offline` / `_error`.
- **C4 · RESUELTO EN PARTE.**
  - **Ciclo de vida, correcto:** `LifecycleCatechismWebView` pausa en el init si no está RESUMED, escucha ON_PAUSE/ON_RESUME, y `release()` quita el observador, para la carga, apaga JS y destruye (86-109, 285). No toca los temporizadores globales. `reveal` comprueba `released` (259-260).
  - **JS transitorio, correcto:** está apagado durante la carga (191, 238). Solo se enciende en `onPageFinished`, que se apaga en el callback o a los 1,5 s (269-274).
    - Mientras está encendido, la vista sigue INVISIBLE (189, 239), así que no llegan toques a los manejadores `on*` del HTML.
    - Los `<script>` de la página no se ejecutaron porque JS estaba apagado al analizarlos.
  - **Pendiente:** el brillo de noche en API <33. Solo se avisa en el texto de carga (288-291); la página aparece blanca al revelarse. Queda para FIX-5c §1.
- **C5 · RESUELTO.** `AppEmptyState` ya solo lleva título (160-164), sin repetir «Párrafo 1 · Prólogo». Lo confirma `es/catechism_*_viewer_offline.png`.
- **C6 · RESUELTO en ubicación, con un defecto NUEVO (ver N1).** La atribución pasa al pie (297-303) y el visor gana altura.
- **C7 · RESUELTO.** «Buscar en el índice» / «Search the index» / «Pesquisar no índice» (`CatechismScreen.kt:274`). Cabe entero al 130 % (`es130/catechism_sanctuary_light_es_scale_130_w360_h780.png`).
- **C8 · RESUELTO.** Las flechas «Página anterior» y «Página siguiente» van juntas en `start`, con descripción accesible, 48 dp y `enabled` según haya página vecina (306-318). Marcador y navegador quedan en `end`. «Anterior» sale deshabilitada en §1, lo cual es correcto.

### Seguridad
- **Correcta.**
  - `CatechismWebPolicy.isOfficial`: HTTPS, host exacto `www.vatican.va`, sin user-info y puerto 443 o ninguno.
  - No hay `addJavascriptInterface`.
  - `shouldInterceptRequest` vacía cualquier subrecurso ajeno.
  - Redirecciones sin gesto a destinos no mapeados: `fail()`. Con gesto: navegador externo, vía `isBrowserLink`.
  - `ACCESS_NETWORK_STATE` es un permiso normal.
  - Enlace en `PrayerReadingText`: solo para el regex de las tres rutas del archivo del Catecismo y además `isOfficial` (`PrayersAndNovenasScreen.kt:2882-2895`).
- **`LinkAnnotation.Url` hacia el navegador externo: aceptable en seguridad**, porque el origen está validado y solo es https.
  - En experiencia es peor que el visor propio: se sale de la app, no hay marcador ni vuelta a la novena, no hay estado sin conexión y no tendrá el estilo de FIX-5c.
  - **Recomendado (L):** `LinkAnnotation.Clickable` que abra `CatechismWebViewer` en el número de la referencia vecina («CEC/CCC/CIC 2697»).

### Nuevos
- **N1 · M · La atribución queda tapada por el velo de la barra, no por la barra.** Confirmado.
  - **Causa:** `AppReadingBar` pinta un degradado del lienzo 24 dp por encima de sus propios límites (`AppComponents.kt:973-981`, `drawBehind` con `Offset(0f, -fade)`). Como la barra se compone después del `Text` (`CatechismWebViewer.kt:298-304`), lo cubre.
  - **Al 100 %** la única línea ya sale desvaída (`es/catechism_lumen_light_es_viewer_offline.png`, `en/catechism_sanctuary_dark_viewer_offline.png`).
  - **Al 130 %** «vatican.va» queda casi borrado (`es130/catechism_{lumen_dark,sanctuary_light}_…_viewer_offline.png`).
  - **Arreglo propuesto:**
    - añadir `veil: Boolean = true` a `AppReadingBar` y pasar `veil = false` en el visor, donde nada se desplaza bajo la barra porque es un `Column`;
    - dar a la atribución `padding(top = 4.dp, bottom = 8.dp)`.
  - Alternativa sin tocar el componente: `padding(bottom = 24.dp)` en la atribución. Cuesta 24 dp al visor.
  - Tipografía: usar un espacio duro antes del punto medio («Vaticana · vatican.va») para que «·» no quede colgando al final de la línea 1.
- **N2 · M · La URL en bruto se ve y se lee en voz alta** (novena 012, día 8, ES/EN/PT).
  - El texto muestra «CEC 2697» y, en otra línea, `https://www.vatican.va/archive/…`. En un texto de oración, una URL es ruido (better-writing).
  - La narración usa el mismo texto: `onListen(prayerText, …)` (`PrayersAndNovenasScreen.kt:2632, 2791`) llega a `speakSingle` sin ningún filtro de URL (`LiturgicalTtsManager.kt:542`). El TTS deletreará la dirección.
  - **Arreglo, solo de presentación y sin tocar el JSON:**
    - si una línea es solo una URL oficial, ocultarla y convertir en enlace la referencia «CEC 2697» de la línea anterior;
    - quitar las URL del texto que se pasa a `speakSingle`/`speakDialogue`.
  - Coordinar con el dueño si quiere ver la URL.
- **N3 · L · Detalles de `PrayerReadingText`.**
  - El `Regex` y el `buildAnnotatedString` se recalculan en cada recomposición; conviene `remember(text, measured, p)`.
  - `[^\s]+` incluiría un «).» final si la URL algún día lleva puntuación detrás. Mejor `[^\s)»"]+` y recortar el punto final.
  - `TextLinkStyles` no tiene `pressedStyle` ni `focusedStyle`.
- **N4 · L · «Reintentar» sin conexión no da respuesta.** Se vuelve a calcular el mismo estado y no cambia nada visible ni se anuncia (`attempt++`, 169).
  - Mostrar «Cargando…» un instante o una `liveRegion` con «Sigues sin conexión».
- **N5 · L · Con el catálogo caído, el error es un callejón sin salida.** Si `page == null`, «Reintentar» nunca puede funcionar y no hay alternativa (139, 173). Ocultar «Reintentar» en ese caso.
- **N6 · L · `textZoom` sigue a la escala del sistema, no a la escala de lectura de la app** (199, 282). FIX-5C §1 pide la de la app.

## 2 · Remates de Codex — APROBADO (observaciones L opcionales)
- **RESUELTO B5 (crítica 1).**
  - «Intenciones de cada día» es un encabezado `headline` con `heading()` (`MercyPracticeGuide.kt:62-63`), con el mismo estilo que «Indulgencia».
  - «Leer el decreto (2002)» empieza por verbo y lleva `OpenInNew` con espejo automático (`MercyPracticeGuide.kt:111-115`). La etiqueta `mercy_indulgence_decree` se conserva.
- **L · `AppTextButton(trailingIcon)`** (`AppComponents.kt:190-208`).
  - Usar `ButtonDefaults.IconSize` (18 dp) y `IconSpacing` (8 dp) en lugar de 16 y 6, para alinearse con M3.
  - El icono es decorativo, así que TalkBack no avisa de que se sale de la app. Añadir «, se abre en el navegador» al `contentDescription` del botón cuando `trailingIcon == OpenInNew`, o un parámetro `external`.
- **L · Texto.** «Sobre la novena de coronillas del Viernes Santo al sábado anterior a la Fiesta, se lee:» (`MercyPracticeGuide.kt:89`) es largo.
  - **Propuesta:** «Para la novena de coronillas (del Viernes Santo al sábado antes de la Fiesta): «…» (Diario 796).»
  - La cita es una nota de pie, y está bien que no vaya en el cuerpo.

## 3 · Fuera de alcance (vistos en las capturas)
- **Dock al 130 %:** «Mi camino» encoge y «Explorar» activo toca los bordes (`es130/catechism_*`). Es el punto B1 de la crítica 1, sigue abierto.
- **Orar:** el título blanco «Coronilla de la Divina Misericordia» va sobre la túnica clara de la imagen (`es/prayers_lumen_light_es.png`). Hay poco contraste; conviene un scrim inferior más alto.

## Veredictos
- **FIX-5b (Chaty): APROBADO CON CAMBIOS.** Obligatorio: N1, el velo sobre la atribución. Recomendado antes de publicar: N2, la URL visible y narrada, a decidir con el coordinador o el dueño. Pueden esperar: N3–N6 y el brillo de C4 en API <33, que entra en FIX-5c.
- **Remates de Codex: APROBADO.** Las observaciones L son opcionales.

## Notas para FIX-5c
1. **Orden en una sola ventana JS:** primero el estilo, después la comprobación y por último `scrollIntoView`.
   - Los márgenes y el interlineado del CSS cambian las posiciones; si el desplazamiento va antes, cae en el párrafo equivocado.
   - Que sea un único `evaluateJavascript` con un único callback.
   - Revelar (`VISIBLE`) solo después de decidir el modo de noche, para evitar el destello.
2. **El `update` del `AndroidView` (280-284) reactiva el oscurecimiento en cada recomposición** y anularía el «apagar al aplicar el CSS».
   - Guardar `styled` en estado y usar `isAlgorithmicDarkeningAllowed = design.isDark && !styled`.
   - Si el CSS está activo con el oscurecimiento encendido, los colores se invierten dos veces.
3. **Respaldo de 1,5 s:** si llega antes que el resultado del estilo, debe revelar en modo base, con el oscurecimiento encendido de noche, y anotar `SCRIPT_ERROR`.
   - Las páginas largas de PT pueden tardar más; mídelo en Playwright y ajusta el tiempo, sin pasar de unos 3 s.
4. **Oscurecimiento:**
   - la API es `WebSettingsCompat.setAlgorithmicDarkeningAllowed` con `WebViewFeature.ALGORITHMIC_DARKENING`;
   - con targetSdk 36, `FORCE_DARK` se ignora, y `ALGORITHMIC_DARKENING` depende de la versión del WebView, no de la API. Verificarlo en un dispositivo con API <33;
   - solo actúa si el tema de la actividad tiene `isLightTheme=false`. Ahora es `Theme.DeviceDefault`; compruébalo con el modo Noche de la app y el sistema en claro.
5. **Script y CSS:**
   - pasar el CSS y los colores con `JSONObject.quote(...)`, nunca concatenados en crudo;
   - el resultado de `evaluateJavascript` llega como una cadena JSON entrecomillada, así que hay que hacer un doble parseo;
   - sin `MutationObserver`, temporizadores ni `requestAnimationFrame`: con JS apagado no se ejecutan. Mide de forma síncrona;
   - nada de `@import` ni `url()`: `shouldInterceptRequest` los bloquearía y dejaría una carga a medias.
6. **El HTML de vatican.va usa `bgcolor`, `<font color>` y tablas.**
   - Forzar `background-color` y `color` con `!important` en `body`, `table`, `td` y `font`.
   - Enlaces: el oro sobre marfil no llega a 4,5:1. De día van en navy subrayado; el oro solo de noche, sobre navy.
7. **Tamaño:** no declarar `font-size` en el CSS. El tamaño lo da solo `textZoom`; si no, se escala dos veces al 130 %.
8. **Al tocar el marco, arreglar N1** y mantener la atribución, «Abrir en el navegador» y las etiquetas. Actualizar o quitar el aviso «Puede tener fondo claro» según el resultado.
9. **Capturas:** Robolectric no pinta el WebView, así que el arnés solo prueba el marco. La evidencia del estilo sale de Playwright, en la rama de Chaty y sin integrarla.
