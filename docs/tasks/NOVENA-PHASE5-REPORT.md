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
