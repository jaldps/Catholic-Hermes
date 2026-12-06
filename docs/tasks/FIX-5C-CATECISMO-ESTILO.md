# FIX-5c · Visor del Catecismo con el formato de Catholic1 (Chaty)

Pedido de Jose, 6-dic-2026. Amplía el visor de FIX-5 y FIX-5b (`CatechismWebViewer.kt`). Las páginas de vatican.va se leen con el aspecto de Catholic1 cuando su estructura es la esperada. Si la estructura no es la esperada, se leen tal cual con un ajuste básico.

**Rama:** `ext/fix-5c` en tu fork. Parte de `origin/CatholicGPT` si ya trae FIX-5b integrado; si no, de tu `ext/fix-5b`.

## 1 · Capa base, siempre activa

- **Tamaño de letra:** `textZoom` según la escala de lectura de la app. Ya existe (`fontScale * 100`, mínimo 100); compruébalo al 100 % y al 130 %.
- **Noche:** oscurecimiento automático del WebView.
  - Con API 33 o superior, `WebSettingsCompat.setAlgorithmicDarkening(settings, true)` si `WebViewFeature.ALGORITHMIC_DARKENING` está disponible.
  - Con API inferior a 33, `FORCE_DARK` si está disponible. Si no lo está, mantén el aviso actual de C4.
  - Si hace falta, añade `androidx.webkit:webkit` con versión fija y anótalo en el REPORT.
  - De día, el oscurecimiento queda apagado.

## 2 · Capa CSS de Catholic1 (la principal)

**Archivos nuevos:**
- `app/src/main/assets/catechism/c1-style.js`: la comprobación y la inyección;
- `app/src/main/assets/catechism/c1-style.css`: el estilo.

La app los lee del asset. La prueba con navegador (§5) ejecuta **el mismo archivo**, así que no hay dos versiones del script.

**Flujo, en `onPageFinished`, dentro de la misma ventana en la que ya se activa JavaScript para llevar al párrafo:**

1. Se ejecuta `c1-style.js` con `evaluateJavascript`. Recibe como parámetros el idioma (`es`, `en` o `pt`), el CSS y los colores del tema.
2. **Comprobación**, con selectores propios de cada idioma, porque el HTML de ES, EN y PT es distinto:
   - existen los bloques de texto con los números de párrafo, y hay al menos uno del rango de la página;
   - cada selector que usa el CSS encuentra al menos un elemento;
   - el texto visible no queda vacío ni oculto: se mide `innerText` y `getComputedStyle` de los bloques de párrafo antes y después de inyectar.
3. **Si pasa:** el script inyecta un `<style id="c1-style">`. La app, al recibir el resultado en el callback, apaga el oscurecimiento automático, para que no se mezclen dos modos noche.
4. **Si falla, en cualquier punto** (también si después de inyectar algo queda oculto): el script retira `#c1-style`, si llegó a ponerlo, y devuelve el motivo. Queda solo la capa base.
5. El script devuelve un JSON pequeño por el callback de `evaluateJavascript`: `{"ok":true}` o `{"ok":false,"reason":"NO_PARAGRAPHS|SELECTOR_EMPTY|TEXT_HIDDEN|SCRIPT_ERROR"}`. Después, JavaScript se vuelve a apagar, como hoy.

**Límites, obligatorios:**
- **No hay interfaz entre la página y la app:** nada de `addJavascriptInterface`, `postWebMessage` ni `WebMessagePort`. Solo `evaluateJavascript` y su callback.
- **El CSS solo cambia la apariencia:** fondo, color del texto y de los enlaces, márgenes, ancho máximo de línea, interlineado y familia tipográfica.
  - Prohibido: `display:none`, `visibility`, `opacity: 0`, `content:`, `order`, `position` para ocultar, `font-size: 0` y `height: 0`.
  - No se añade, quita ni reordena texto.
  - No se ocultan los avisos legales, la atribución ni la marca o cabecera de vatican.va.
- **Sin fuentes remotas ni assets de la app dentro de la página.** La tipografía de lectura usa una pila serif del sistema (`"Noto Serif", Georgia, serif`), y se declara así.
- **Colores:** salen de los tokens de Catholic1 de Día y de Noche (`DesignSystem.kt`): el lienzo marfil y el texto navy de día, y a la inversa de noche.
  - Se pasan al script como parámetros; no se duplican los hex en el CSS.
  - Contraste del texto y de los enlaces ≥ 4,5:1, medido y anotado en el REPORT.
- **La interfaz de la app no cambia:** siguen visibles la atribución «Texto: Libreria Editrice Vaticana · vatican.va», «Abrir en el navegador» y la barra «Página anterior / Página siguiente».
- Se mantienen la política de origen (`CatechismWebPolicy`), los tags existentes y el ciclo de vida de C4.

## 3 · Registro de fallos (AppLog)

- Nuevo `LogEvent.CATECHISM_VIEWER_STYLE` (`"Catechism"`, `"Official page did not match the expected layout"`), con nivel `WARN`.
- Cada fallo de la comprobación se registra con el **motivo** y la **URL de la página**.
- El registro no admite texto libre. Añade un campo de detalle con lista blanca en `SafeLogFormat`:
  - solo una URL que pase `CatechismWebPolicy.isOfficial`, reducida a esquema, host y ruta (sin query ni fragmento);
  - más el código del motivo del enum.
  - Cualquier otra cosa se escribe como `redacted`.
- **Test:** la URL oficial se escribe completa; una URL ajena o con query no.
- **Nada de datos personales:** ni el párrafo buscado ni marcadores.

## 4 · Fuera de alcance

- No se toca el contenido de la app. **Decisión de Jose:** las citas del Catecismo se mantienen tal cual en toda la app (cursos, preguntas, planes, tentaciones y novenas), con su referencia según el idioma (ES «CEC», EN «CCC», PT «CIC») y el enlace a vatican.va cuando exista. No recortes ninguna.
- La novena 012, día 8, ya la restauró el coordinador; no la toques.

## 5 · Pruebas

- **Muestra real, al menos 5 páginas por idioma**, con la capa aplicada. Usa estas, que incluyen las páginas largas de PT:
  - **ES:** `prologue_sp.html`, `p122a3p3_sp.html`, `p2s2_sp.html`, `p3s2_sp.html`, `p4s1c3_sp.html`, `p2s2c1a3_sp.html`
  - **EN:** `__P2.HTM`, `__P1L.HTM`, `__P3E.HTM`, `__P78.HTM`, `__P9J.HTM`, `__P2A.HTM`
  - **PT:** `prologo%201-25_po.html`, `p1s2cap2_422-682_po.html`, `p2s2cap1_1210-1419_po.html`, `p3s2-intr_2052-2082_po.html`, `p4s1cap3_2697-2758_po.html`, `p1s2cap3_683-1065_po.html`

  Las URLs completas están en `app/src/main/assets/catechism/source-pages.json`.
- **Herramienta:** un script de navegador sin interfaz (`tools/catechism/check_style.mjs`, con Playwright y Chromium) que carga cada página, ejecuta `c1-style.js` con los mismos parámetros y anota el resultado. Capturas a 411 × 900, de Día y de Noche, y al 130 % (mismo `textZoom`, o `zoom` equivalente).
- **Caso simulado de fallo:** el mismo script, sobre un HTML mínimo escrito a mano y **sin texto del Catecismo**, al que le faltan los números de párrafo. Debe devolver `ok:false`, no dejar `#c1-style` y quedar con la base. Añade además un test JVM de la parte Kotlin: con un resultado `ok:false`, el oscurecimiento sigue activo y se registra el fallo.
- **Capturas del arnés de la app** (`FullAppScreenshotTest`, `-Pshots.only=catechism -Pshots.details=true`), al 100 % y al 130 %, para el marco del visor.
- `assembleDebug` aquí o en tu PC. Sin la suite larga.
- Las capturas de páginas de vatican.va quedan en tu rama, en `docs/tasks/FIX-5C-shots/`, como evidencia. **El coordinador no las integra en `CatholicGPT`**, porque llevan texto del Catecismo.

## 6 · REPORT

En `docs/tasks/FIX-5C-REPORT.md`:
- los selectores de cada idioma y por qué;
- la tabla de las 18 páginas: resultado y motivo;
- los contrastes medidos;
- el caso de fallo;
- las capturas;
- cualquier página en la que la capa no aplique.

Después pasa por el crítico Opus antes de integrarse.
