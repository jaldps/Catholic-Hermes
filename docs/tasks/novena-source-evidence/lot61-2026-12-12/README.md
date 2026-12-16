# Lote 61 — guardas de secuencias escritas y abreviadas

Base 0101343998679f48cc6eb316333cd130db5c90c0 (lote 60), rama ext/novena-restoration-r2. Sesión anterior 85156 recuperada; staging vacío al inicio, remoto concordante, ocho activos protegidos, siete modificaciones ajenas conservadas. No se cambian activos, procedencia, matriz, fixture, fechas, IDs, intenciones ni historial.

## Alcance material

18 pares ordinarios, 162 jornadas; ninguno estaba en los inventarios de lotes 60 y 59 especial. Índices de párrafo base cero; F=Padrenuestro, H=Avemaría, G=Gloria. Las guardas requieren SHA-256 de todos los párrafos normalizados y par ID/idioma exacto.

| Archivo | Lenguas | Bloques y decisión |
| --- | --- | --- |
| 082 | EN/PT | p2 F abreviado explícito, expansión de la etiqueta sola; ES no se amplía por cuantificador ambiguo. |
| 096 | EN/PT | FHG p6–8, ancla p5; ES sigue en reserva. |
| 132 | ES/EN/PT | ES/EN FHG p6–8, ancla p5; PT FHG abreviado p11, sin añadir particulares. |
| 176,178 | ES/EN/PT | FHG escrito p8–10, ancla p7; omisiones de oración propia no restituidas. |
| 210 | PT | FHG abreviado p7; no se tocan ES/EN ni se reemplaza la recensión. |
| 234 | ES/EN/PT | Siete ciclos FHG independientes, escritos; anclas ES/PT 4,9,14,19,24,29,34; EN 4,9,14,19,25,30,35, instrucción p23 intacta. |
| 275 | PT | Tres F escritos, ancla size-13, extremos size-12..size-10; desplazamiento según lectura propia, meditación vacía. |

Dos nuevas expansiones inequívocas, dos guardas de abreviaturas previas y catorce secuencias escritas (once previas y tres nuevas de 234). Las fórmulas escritas no se desarrollan en audio. Se respeta la rama de narración que distingue fórmulas escritas y ediciones explícitas; no se alteran las reglas de lotes anteriores. No se adopta el 055 PT por la identidad de otro santo; 099 ES, 082 ES, 096 ES y las dos reservas 238 permanecen sin expansión especulativa. El inventario ordinario es limitado, no el denominador del catálogo integral.

## Reproducción y primera ejecución

- GenerateLot61.ps1, sin -Write: compara fuente, CSV y JSON generados contra los archivos de trabajo; -Write solo en la base inicial y sin sobreescribir.
- Fuente NovenaLot61Sequences.kt SHA-256 fb8b7285ae0fc134e5a29b583a444fe92a3deac6e9f6653b6d5f48889d163d0d.
- ritual-bodies.csv SHA-256 e6c2cea35429a62c3ad358810895a0582cb2345c60316e4825abf0958c7aca00; reviewed-spans.json SHA-256 dd0fdd010cb220b62b3572408c839c98dbac988d86f018124f878b80d630ef82.
- 36642 exit 0: verificador acumulado del lote 60 (256 activos no excluidos, 264 fixture, 792 matriz, cola 18+14, 549/551 ordinarias, 18/18 especiales) y generador del 61 reproducido.
- 97173: assembleDebug completado; 81 métodos, 80 aprobados, uno falló en expectativa antigua de Pazzi. 17 XML originales, 18 marcadores, captura original 113611 bytes, SHA-256 e90e2bb5d90ce8aad9eda2d4b2ce4011ae961820485423b8c6479c4afd8b8c8a; preservados bajo mutex. Se inspeccionó la captura: a 320dp/130%, control EN completo y legible sobre el dock; no es validación física. La excepción de hilo AWT de KSP no impidió compilar Kotlin ni ensamblar el APK debug.
- El fallo de NovenaPhase3Lot19Test era una aserción negativa anterior al lote 40: esperaba vacío, pero el cuerpo 184 contiene las tres etiquetas p15–17 con regla exacta ya acreditada. Se sustituyó solo dicha aserción por ancla 17, tres pasos, ausencia de párrafos escritos, narración exacta y rechazo de alteración, manteniendo contexto y meditación. No se modificó producción de Pazzi.
- Reintento focalizado 10914 exit 0: 3/3 métodos de NovenaPhase3Lot19Test; XML original preservado. Resultado consolidado: 81/81 métodos de 17 clases, 18 XML y 18 marcadores. La excepción auxiliar KSP/AWT tampoco impidió esta compilación.
- Verificación 80557 exit 0: VerifyLot61.ps1 -Apply -Runs first,retry; 162 jornadas, 567/569 ordinarias, 18/18 especiales (1302 jornadas), sin duplicidades, 256 activos, 264 fixture, 792 filas y cola 18+14. Inventario SHA-256 b655602be087e5d7949c58abd44435b5b1bc529b5164ce2fe3c302abca39cb42. El intento directo 52064 fue rechazado por la política de ejecución PowerShell; se usó el procedimiento reproducible de lectura UTF-8, sin alterar dicha política.

## Documentación y revisión

Véanse [seguimiento documental](documentary-followup.md) y [guía de revisión R2](review-handoff.md). No se alteran estados de permisos o certificación, ni se reclama nueva restitución documental. Todas las fases permanecen abiertas. No se contactaron titulares ni se reabrieron reservas de Calungsod/Chiquinquirá. No se inició hardware, integración, versión, firma oficial ni publicación.
