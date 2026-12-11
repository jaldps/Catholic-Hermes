# Fase 5 — lector, rúbricas y progreso

## Lote 01 · 10-12-2026

Implementación en `ext/novena-restoration-r2`, sobre `ea4f468cad3f8240c834ab159ee56986c099dab9`. El buzón oficial permanece en `origin/CatholicGPT` @ `8f116b712867bb95a05a71bad284e2ebfcb2d1f2`. No se cambia ningún cuerpo ni el manifiesto; no se integra ni publica APK.

### Comportamiento

- Contadores voluntarios asociados a párrafos comprobados por ID e idioma: 051 Avellino (tres ciclos), 037 Lourdes ES/PT (3 AM + Gloria), 035 Gracias PT (3 AM), 132 Sebastián PT (5 pares completos), 210 Sagrado Corazón PT (3 pares) y EN (3 ciclos), 104 Judas ES (dos invocaciones triples), Cuaresma de Miguel (3 invocaciones + 4 PN), Navidad de Andrés (15) y Rosario de 54 días (3 AM iniciales y cinco decenas, 13 pasos por decena).
- El lector admite avanzar y deshacer, bloquea el exceso de pasos, anuncia el valor a accesibilidad y mantiene el estado guardable en la jornada actual. Cambiar día, idioma o texto reinicia la cuenta; no marca una jornada por alcanzar el total. No se deduce una rúbrica de cualquier número del cuerpo.
- Se ofrece antes del cuerpo el aviso de edición abreviada y el enlace del testigo completo de 122 Calungsod (EN), 025 Reina de los Apóstoles (EN) y 104 Judas (ES, únicamente en la edición ES). Requiere la referencia y nota del D1; no califica cualquier enlace como edición completa. No resuelve las omisiones locales.
- Se preservan los callbacks de narración con el texto exacto, la separación de la nota editorial y el progreso existente. Los contadores todavía no desarrollan el texto de las oraciones comunes para narración ni se persisten en base de datos.

### Pruebas y evidencia

Sesión Gradle 92848, lock global `Global\CatholicHermesGradle`, `:app:testDebugUnitTest`, ocho clases dirigidas, salida 0, BUILD SUCCESSFUL en 7m49s. XML finales 10-12-2026 19:50:06 local: 21 pruebas, 0 fallos, 0 errores. Clases: NovenaAssetIntegrityTest (1), NovenaCalungsodSourceTest (1), NovenaCalungsodSourceUiTest (1), NovenaPhase3Lot11Test (6), NovenaPrayerCountersTest (5), NovenaPrayerCounterUiTest (1), NovenaProgressTest (4), NovenaR2ReaderCaptureTest (2).

La lámina `NOVENA-PHASE5-shots/_contact.png` procede de esas capturas Robolectric, no de un dispositivo. Lourdes PT al 130 %: registro y deshacer visibles, 3/4 parcialmente recortado arriba por la posición de desplazamiento; el usuario puede desplazar la hoja. Frassati y Cartaya PT, 320x640 dp al 130 %: fuente, finalización y dock visibles, fondo correcto. La tarjeta de arte de Frassati aparece vacía: causa todavía no establecida. No se afirma aprobación visual completa. Se verifican por aserciones la finalización reversible, el reinicio de contador al cambiar día y el texto exacto del callback, no la salida sonora física.

### Pendientes

Inventario provisional externo `../audit-staging/phase5-rubric-inventory.csv`: 207 párrafos candidatos de 47 archivos, incluidas coincidencias falsas y ya atendidas. Revisar por edición, orden y cardinalidad antes de activar otras reglas. Quedan audio completo, persistencia y accesibilidad en hardware, calendario, demás rúbricas, pruebas del lector en otras configuraciones y crítica independiente. La matriz editorial tiene 598 filas `pendiente_cotejo_fuente` de 792; todas siguen sin certificación integral. Ninguna fase se cierra por este lote.

## Lote 02 · ampliación de rúbricas explícitas

Se añaden 24 IDs con anclas de texto local comprobadas: 003, 004, 014, 031, 033, 043, 072, 073, 079, 098, 110, 117, 118, 126, 131, 141, 164, 172, 213, 214, 221, 240, 241 y 275. Total 33 devociones con algún contador. No se certifica integridad de las respectivas familias. Se verifica cardinalidad exacta; 004 requiere los dos pares V/R, 033 exige orden PN antes de AM, 118 conserva PN/3 AM/Gloria, 214 PT PN/3 AM. 213 ES cinco AM y PT tres. 240 (30 jornadas) tiene un Gloria triple inicial y siete grupos posteriores, también en EN con la rúbrica «Glory Be x3» que no detectó el inventario. Se conservan ocho contadores separados por día, no un único total de 24. No se amplía la rúbrica mixta 266 hasta resolver el rosario completo.

Sesión 60215, Gradle lock global, BUILD SUCCESSFUL 5m45s, exit 0. XML 10-12-2026 22:26:32 local: las mismas ocho clases, 23 pruebas (dos nuevas en NovenaPrayerCountersTest), cero fallos y errores. Verifica todos los días y las tres lenguas de los 24 IDs, los recuentos y el orden, y los casos negativos de pareja V/R rota, cardinalidad duplicada y orden invertido.

Crítica independiente recibida (worker-7, solo lectura): cotejo favorable de las anclas de este lote en los cuerpos actuales, no GO integral. Pendientes concretos: estado guardado sin identidad robusta al restaurar, ubicación de contador antes de las oraciones completas de 132/210 PT, anclas parciales de 132/210/239 y duplicación/inversión de 226/104, semántica de ordinal/progreso y duplicación del enlace de fuente en día con edición extensa. Detectó además rúbricas EN x3 en 031/079/117/172, EN/ES en 043 e invocaciones EN en 098/110/141 aún no cubiertas; se registran para la siguiente ronda. Los tests de este lote fijan alcance parcial, no son prueba de ausencia de otras rúbricas. No se publica ni integra.

## Lote 03 — correcciones de crítica funcional

Se añade identidad SHA-256 de ID, día, idioma, cuerpo y estructura de rúbricas a la restauración de contadores; se rechaza estado incompatible o fuera de límites. Controles junto a cada oración ya escrita en 126/132/210/275, sin nuevas recitaciones. Se comprueban las fórmulas completas y su número exacto. Nuevas anclas EN de 031/079/098/110/117/141/172, ES/EN de 043 y PN inicial PT de 043; sigue habiendo 33 IDs. Se refuerzan orden y cardinalidad de 104/226/239, etiquetas accesibles y enlace de edición extensa sin duplicarlo en la nota final. Narración todavía sin expansión; estado guardable de jornada, no persistencia en base de datos.

Sesión 88260: BUILD SUCCESSFUL 5m39s, salida 0; XML 10-12-2026 22:40:48: 12 pruebas en cuatro clases (9 contadores, 1 UI contador, 1 UI Calungsod, 1 integridad); cero fallos/errores. Incluye restauración simulada de estado Compose, límites, rechazo de oración escrita truncada o añadida, catálogo íntegro. No es prueba física. Los dos intentos de reactivar críticos no fueron recogidos por el navegador; segunda lectura de los cambios pendiente. Sin modificaciones a cuerpos ni publicación.

## Lote 04 — desarrollo de rúbricas para narración

El lector usa `novenaNarrationText` exclusivamente para el callback de audio, tanto en orientación horizontal como vertical. Comparte PN/AM/Gloria con las fórmulas existentes del Rosario. No altera prayer/meditation, texto visible, compartir, estado del contador ni finalización. Desarrolla anclas explícitas del catálogo revisado; no interpreta números de prosa. Conserva intacto el cuerpo si no reconoce la estructura o si ya contiene las oraciones escritas. 033 repite su fórmula local tres veces en total, no cuatro; 004 repite ambos pares V/R; 221 desarrolla diez invocaciones; 239 conserva las 53 AM, cinco oraciones de Fátima y seis PN/seis Glorias contando los iniciales locales; 226 conserva cuatro ángeles y su PN respectivo. 235 desarrolla exclusivamente los quince cuerpos completos y conserva la variante PT sin cruz final añadida. Los textos de 126/132/210 PT/275 ya desarrollados no se multiplican. Se comprueban inicios de fórmulas contiguas a la rúbrica para evitar una segunda expansión ante restauraciones futuras; la comprobación no es una prueba de equivalencia semántica de cualquier variante.

Crítica independiente de solo lectura: 72/72 combinaciones de fórmulas escritas de 126/132/210/275; 90/90 de las nuevas anclas de lote 03; 27/27 de 033 y 162/162 AM iniciales de 239. El crítico exigió proteger contra expansión doble, validar cuerpo completo de 235 y verificar PN/Gloria iniciales de 239: se aplican esas correcciones y regresiones. Quedan revisión de todas las demás rúbricas, pruebas de audio físico, controles escritos en accesibilidad real, persistencia más allá de la jornada, calendario y capturas.

Validación: sesión 84021, 105/106 pruebas amplias; cinco de narración aprobadas y un fallo de aserción antigua de semántica del decreto de Divina Misericordia. Se actualiza esa prueba para exigir el ContentDescription exacto y la acción clickable real, sin cambiar la interfaz. Sesión 33979, 108/109; la prueba de accesibilidad pasa, único fallo en 045 PT por diferencia literal entre la expansión añadida y la fórmula de Ave-Maria del Rosario. Se unifica esa fórmula en lote textual 12. Sesión 22696, BUILD SUCCESSFUL 3m21s, exit 0: 19/19 (7 NovenaNarrationTest, 9 NovenaPrayerCountersTest, 2 NovenaPhase3Lot12Test, 1 NovenaAssetIntegrityTest), cero fallos/errores/omitidas. Es una repetición focalizada de las clases afectadas, no una nueva ejecución de las 109 pruebas ni prueba TTS física. El resultado conjunto incluye la actualización de 015/045 del siguiente commit. Sin publicación oficial.


## Lote 05 — dos ciclos adicionales

000 Cristo Rey y 001 Chiara Badano: PN/AM/Gloria, exactamente un ciclo por jornada en ES/EN/PT, con ancla explícita en tres párrafos consecutivos (000) o un bloque multilínea (001). En 001 se comprueba que el ciclo narrado queda entre la propia y el común. No se desarrolla si ya hay fórmula contigua. 37 devociones con algún contador; no cobertura ritual total. Sesión 71082 BUILD SUCCESSFUL 3m11s, 25/25 dirigidas (incluye cuatro pruebas Lot13, siete narración, nueve contadores), cero fallos/errores/omitidas. Sin prueba TTS física, persistencia más allá de la jornada, calendario ni nueva captura.
