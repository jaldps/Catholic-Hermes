# Crítica de interfaz 5: ronda 5

Crítico Opus independiente, de solo lectura. 7 de diciembre de 2026. Revisó la rama `integ/round5`.

## Remates 3 de Codex (`99ef8bf8`): aprobado con cambios, integrado en la 2.6.0

1. **L, «Tu perfil»** (`MainApp.kt`). Los tres idiomas dicen cosas distintas: EN y PT hablan del momento de fe y ES dice «Cómo vienes y tu tiempo para hoy». Además, el texto EN ocupa de 2 a 3 líneas al 130 %. Propuesta: ES «Tu momento de fe y tu tiempo para hoy», EN «Your faith journey and time for today», PT equivalente.
2. **L, fechas en la búsqueda** (`SearchSources.kt:61-62`). Los santos del Calendario General siguen usando `Month.getDisplayName`, sin espacio duro. Usa `saintDateLabel` también ahí.
3. **L, capas** (`SearchSources.kt:17`). La capa de datos importa `ui.screens.worldSaintSubtitle`. Mueve `worldSaintSubtitle`, `saintDateLabel` y los nombres de los meses a un formateador en `data/`.

## FIX-5e de Chaty (`fd494a15`): aprobado con cambios, integrado en la 2.6.0

A1, A4 y A5 están resueltos. A3 quedó medido y documentado como límite.
1. **L** (`CatechismStyleResult.kt:30`). La página puede devolver `reason:"TIMEOUT"` y hacerse pasar por un tiempo agotado real. Excluye `TIMEOUT` del mapeo desde el script y añade un caso de test.
2. **L, A2.** Los «máximos residuales» de 42 784 y 188 152 px mezclan celdas de maquetación. Mide solo las celdas con `rowSpan == 1` y `top` en los primeros ~400 px CSS, o escribe «A2: límite abierto».
3. **L, capturas** (`check_style.mjs:20-23`). Si no se define nada, las capturas de vatican.va se guardan dentro del repo. Haz que capturar sea opcional (`C1_SCREENSHOTS=1`) o guárdalas fuera del repo, en una ruta listada en `.gitignore`.
4. **L, regex de compatibilidad.** `\binset` da falsos positivos con `--c1-inset:`. Usa `(?<![\w-])`.

## Primeros viernes y sábados de Chaty (`1a52447c`): cambios, no integrado

**Datos.** Del modelo pedido, B1–B3 y B5–B9 están bien en datos; B4 queda a medias (falla la exportación, ver 11). Con la fecha del 6 de diciembre, «Inicio previsto: 1 de enero de 2027» es correcto. Los avisos son opcionales, vienen desactivados y tienen texto genérico.

**Para aprobar (1–8, 10 y 11):**
1. **M, doble margen** (`FirstFridaysScreen.kt:156-157, 210-214`). `AppSectionHeader` y `AppListGroup` ya traen `gutter`, así que los encabezados quedan a unos 40 dp y el cuerpo a 20 dp. Saca encabezados y grupos del `Column` que tiene padding. «Avisos opcionales» debe ir dentro de un `AppListGroup`.
2. **M, dos botones dorados en la misma vista.** CATHOLIC1 §2 pide uno por vista. Se resuelve con el punto 3.
3. **M, página demasiado larga.** La tarjeta de los sábados empieza por debajo de ~1900 dp. Pon un segmentado «Viernes | Sábados» y, en cada uno, primero la tarjeta y después «Cómo vivirla», «Promesa» y «Fuentes».
4. **M, destinos repetidos.** El CEC 67 y el Directorio aparecen en las dos secciones. Un solo bloque de fuentes por vista.
5. **M, botones según el estado.**
   - **Sin iniciar:**
     - botón dorado «Empezar en enero», con «Primer viernes: 1 de enero de 2027» debajo;
     - botón secundario «Ya comulgué el 4 de diciembre · Contar diciembre», con el mes y la fecha calculados.
   - **Activa:** si se puede, «Registrar el primer viernes de diciembre»; si todavía es pronto, «Próximo: …» sin botón desactivado.
   - **Rota o completa:** «Empezar otra serie», como acción secundaria y no destructiva.
   - «Reiniciar contando…» va como opción dentro del diálogo de reinicio.
   - Usa un solo verbo: «Registrar».
   - «Serie en curso» no puede aparecer antes de empezar.
6. **M, fuentes como enlaces externos** (línea 216). Usa el patrón de N2: `externalDestinationDescription`, icono `OpenInNew`, sin chevron y tag `first_month_source_<n>`.
7. **M, Gran Promesa.** Ancla la atribución en el Directorio 171, que ya nombra la «gran promesa hecha por Jesús a santa Margarita María» y advierte contra la «vana credulidad». Para la carta de mayo de 1688, cita una edición publicada de las cartas (Gauthey, *Vie et Œuvres*, 1915) en archive.org o Gallica, con tomo y página verificados. Quita de la app la etiqueta «Fuente parroquial»; esa web puede quedar solo en `SOURCES.md`.
8. **M, precisión sobre los sábados** (línea 76). Cambia «La Iglesia recomienda» por «La Iglesia la reconoce entre las expresiones de piedad popular (Directorio 174)». Añade en las dos prácticas la cautela del Directorio sobre el «signo temporal».
9. **L, Fátima.** «Hacer compañía a la Virgen quince minutos meditando los misterios del Rosario». Sobre la confesión: «en los días anteriores o posteriores, siempre que se comulgue en gracia».
10. **M, «Avisos opcionales».** Muestra el estado («Activado» / «Desactivado») y abre Avisos con este tipo a la vista.
11. **M, exportación con una serie dañada.** Hoy bloquea toda la copia con `INVALID_FILE` y un mensaje que no corresponde. Al exportar, omite esa clave y avisa «La serie de primeros viernes no se pudo incluir», o usa un error propio.
12. **L, accesibilidad.**
    - El contador «0 de 9» necesita un `contentDescription` con su unidad.
    - Las viñetas deben llevar sangría francesa.
    - Faltan tags en «Reiniciar contando…» y en las fuentes.
13. **L, Mi camino > Prácticas** (`SpiritualLifeScreen.kt:508, 559`). A la fila le falta el icono. El subtítulo debe ser «Seguimiento mensual».
14. **L, el día cambia con la pantalla abierta.** Si la fecha cambia, `update()` y `onConfirm` fallan en silencio: actualiza `today` y avísalo. El parámetro `restart` de `update()` no se usa.
15. **L, tests.**
    - `BackupCoreTest:233` depende del reloj: inyecta `today`.
    - Faltan tests de la pantalla: estados, diálogo y serie dañada.
    - Faltan capturas de los sábados, de los estados ACTIVE, BROKEN, COMPLETE y dañado, y del diálogo.
16. **L, alarma** (`NoticeScheduler.kt:41-44`). Si la lectura falla una vez, se cancela la alarma. Si `!storageAvailable`, lanza `IOException` para que la alarma se conserve.
17. **L, textos.**
    - La introducción tiene tres negaciones seguidas. Propuesta: «Lleva aquí tu propio registro. No guarda confesiones ni certifica nada; la Misa del domingo sigue siendo lo principal».
    - En EN, elige una sola ortografía, británica o estadounidense.
    - «Restart counting this month already completed» necesita otra redacción.
    - Título del aviso: «Mañana, tu devoción mensual».
    - El REPORT cita encíclicas que la app no enlaza: haz que coincidan.

## Fuera de alcance

El dock sale verde en las capturas del 6 de diciembre, que es Adviento. Se debe al arnés: `FullAppScreenshotTest` no pasa `liturgicalColorHex` a `SanctaFidesTheme`. La app sí lo pasa (`MainActivity.kt:74`), así que no es un fallo de la app.
