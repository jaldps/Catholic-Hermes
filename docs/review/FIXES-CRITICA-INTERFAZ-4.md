# Crítica de interfaz 4: FIX-5d y primeros viernes y sábados (Chaty)

Crítico Opus independiente, solo lectura, 6 de diciembre de 2026.

## A) `ext/fix-5d` (`ae16fd1e`): aprobado con cambios

**Integrado en `CatholicGPT`:** `c1-style.css`, `CatechismWebViewer.kt`, `check_style.mjs` y el REPORT. Las capturas de vatican.va (`docs/tasks/FIX-5D-shots/`) **no** entran. El coordinador compiló y pasó `CatechismStyleResultTest`.

**Confirmado:**
- quitar `:is()` y las propiedades lógicas no cambia la especificidad ni el resultado en ES/EN/PT, y evita `SCRIPT_ERROR` en WebView antiguos;
- 2.500 ms conserva todas las garantías del respaldo (generación, cancelación, recarga única y JS apagado);
- el script no guarda texto de las páginas;
- el pie EN muestra el aviso de la Libreria Editrice Vaticana.

**Seguimiento (todo L, sin bloquear):**
- A1: el interlineado 1,6 solo se aplica a `p`. Medir el texto de lectura fuera de `p` (`li`, `dd`, `blockquote`, texto suelto en celdas). Si aparece, ampliar con el selector agrupado `body p, body li, body dd, body blockquote`.
- A2: `IMAGE_CELL_LINE_HEIGHT` se cumple por construcción. Medir el hueco real: alto de la celda menos el alto de la imagen ≤ 1 px, y huecos horizontales entre celdas de imagen.
- A3: la cabecera ES/PT sigue en piezas, por `table {width:100%}` + `td {width:auto}`. Probar `body table { width: auto }` con `max-width: 100%` y medirlo. Si no mejora, anotarlo como límite.
- A4: añadir `TIMEOUT` a `CatechismStyleFailure` y la constante `STYLE_EVAL_TIMEOUT_MS = 2_500L`.
- A5: hacer fallar el comprobador si el CSS vuelve a contener `:is(`, `:where(`, `:has(`, `margin-inline`, `margin-block`, `inset` o `@layer`.
- A6: no se cambia la regla `img`.

## B) `ext/first-fridays` (`b82f197a`): cambios

**Lo que está bien:**
- calendario y series de 9 y 5 meses;
- marcado idempotente y solo dentro del mes;
- formato estricto del valor guardado;
- operaciones atómicas en `PersonalDataCommands`;
- copias antiguas en MERGE y REPLACE;
- ningún dato de confesión.

**Hallazgos:**
- **B1 (H) · Empezar a mitad de mes rompe la serie sola.** Ejemplo: empiezas el 20 de enero sin haberlo hecho en enero. El 1 de febrero el mes pendiente es enero y la serie pasa a `BROKEN` antes de su primer viernes.
  - Arreglo: `start(today, doneThisMonth)`. El primer mes es el actual si su primer viernes o sábado aún no ha pasado, o si `doneThisMonth`; si no, el siguiente. Guárdalo en el valor.
  - Test: inicio el 20 de enero sin marcar; el 1 de febrero sigue `ACTIVE`; el 6 de febrero `canMark`.
- **B2 (M) · `nextDate` engaña.** Si la fecha pendiente ya pasó, salta al mes siguiente; en el último mes devuelve `null` con la serie `ACTIVE`.
  - Arreglo: devolver la fecha pendiente aunque haya pasado, y exponer `pendingMonth()` o `awaitingMark`.
- **B3 (M) · La combinación pierde series de dos teléfonos.** Ejemplo: A lleva 5 meses desde enero y B empezó en abril; al combinar se pierden los 5 meses de A.
  - Arreglo: al reiniciar, guardar el inicio que se sustituye (`prev=`). La serie posterior gana solo si su `prev` es el inicio de la otra; si no tienen relación, gana la no rota y luego la de más meses.
- **B4 (M) · Un valor inválido no tiene salida.** No se puede reiniciar (lanza `IOException`), MERGE falla con `STORAGE` y la exportación con `INVALID_FILE`.
  - Arreglo: `restart` escribe sin decodificar, y `merge` usa `decode(local) ?: return incoming`. Test con el valor guardado `"basura"`.
- **B5 (L, hazlo ya) · Versión del formato.**
  - Prefijar el valor con `1|` antes de publicar.
  - Una clave con el prefijo pero de práctica desconocida se trata como texto opaco, no como copia inválida.
- **B6 (L) · Validez por práctica:** una serie corrupta no debe marcar como no disponibles las dos.
- **B7 (L) · `retry` reutiliza el `today` capturado.** Un reinicio reintentado días después fija una fecha vieja: limítalo al mismo día. La UI debe observar `states["preferences:first_month_series_*"]`.
- **B8 (L) · Reloj atrasado.** Con `today < startedOn` sale `NOT_STARTED` con un «Empezar» que no hace nada. Hace falta un estado propio, o tratarlo como `ACTIVE`.
- **B9 (M) · Faltan tests:** inicio tardío, fecha pendiente pasada, último día del mes y día 1, valor inválido y reinicio, MERGE con valor local inválido, y combinación entre dos dispositivos.
  - `UserPreferencesStore`, `BackupPreferences`, `BackupValidation` y `BackupCoreTest` no se han compilado nunca. El coordinador los compila al integrar.

**Para aprobar:** B1, B3 y B4 con sus tests, B2, B5 y una compilación limpia.
