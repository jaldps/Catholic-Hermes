# Auditoría funcional · Catholic1 2.7.2

Base: CatholicGPT `bb112e6e`. Cada fila enlaza a la ficha completa con los 15 campos (ID, severidad, pantalla, ruta, pasos,
esperado, observado, evidencia, archivo y líneas, causa, solución, riesgo, esfuerzo, dependencias y prueba de aceptación).
Las fichas están en `notas/`, escritas por especialistas independientes (subagentes de solo lectura) y revisadas por mí.
Comprobé en el código los hallazgos P1 antes de aceptarlos (por ejemplo `MassReadingSelection.kt:41-42` para MISA-01).

Método por fila: inspección estática del Kotlin, JS y datos; consultas a fuentes oficiales con la URL en la ficha; y, donde
se indica, prueba ejecutada en GitHub Actions o en emulador ([REGRESSION-TESTS.md](REGRESSION-TESTS.md)).

## Resumen por área

| Área (sección del encargo) | PASS | FAIL | PARTIAL | BLOCKED | HW | Notas |
|---|---|---|---|---|---|---|
| Misa: fuentes y contenido (§6), guía (§7), Evangelio (§13), Horas (§17) | 48 | 12 | 6 | 1 | 1 | [notas/misa.md](notas/misa.md) |
| Mi camino y Mi oratorio (§9), Planes (§10), márgenes (§8) | 39 | 13 | 7 | 2 | 3 | [notas/ui.md](notas/ui.md) |
| Divina Misericordia (§12), Santos (§14), Calendario e indulgencias (§16) | 47 | 6 | 4 | 1 | 2 | [notas/calendario.md](notas/calendario.md) |
| Itinerarios y Doctrina (§11) | incluido en la revisión teológica | | | | | [THEOLOGICAL-REVIEW.md](THEOLOGICAL-REVIEW.md) |
| Amplificador de voz (§5) | ver | | | | | [AUDIO-LATENCY.md](AUDIO-LATENCY.md) |

Los recuentos son las filas de la tabla «Comprobaciones» de cada nota (inspección estática y fuentes); las pruebas
ejecutadas se cuentan aparte en REGRESSION-TESTS.md.

## Hallazgos

| ID | Sev. | Área | Hallazgo | Ficha completa (15 campos) |
|---|---|---|---|---|
| MISA-01 | P1 | Misa, guía, Evangelio y Horas | El encabezado «segunda carta / Second Letter / Second Book / tercera carta» clasifica la 1.ª lectura como 2.ª o como variante | [ficha](notas/misa.md) |
| MISA-02 | P1 | Misa, guía, Evangelio y Horas | PT «Início da … Carta» (y ES «Comienzo de la …») no se reconoce como encabezado: en PT se pierde la 1.ª lectura entera | [ficha](notas/misa.md) |
| MISA-03 | P2 | Misa, guía, Evangelio y Horas | PT: «Leitura do Cântico dos Cânticos» se trata como salmo o cántico responsorial | [ficha](notas/misa.md) |
| MISA-04 | P2 | Misa, guía, Evangelio y Horas | Mixta: el salmo de la API se añade con una coincidencia parcial del Evangelio, sin comprobar celebración ni primera lectura | [ficha](notas/misa.md) |
| MISA-05 | P2 | Misa, guía, Evangelio y Horas | No se avisa de que la Misa vespertina del sábado (o de la víspera de una solemnidad, incluida la Vigilia de Navidad del 24-dic) usa las lecturas del d | [ficha](notas/misa.md) |
| MISA-06 | P3 | Misa, guía, Evangelio y Horas | PT API: el cántico del 22-dic llega como «Sl 1Sm 2» y se muestra como «Salmo responsorial» | [ficha](notas/misa.md) |
| MISA-07 | P3 | Misa, guía, Evangelio y Horas | La guía para principiantes no dice nada de posturas en la plegaria eucarística (arrodillarse en la consagración) ni de las respuestas del pueblo | [ficha](notas/misa.md) |
| MISA-08 | P3 | Misa, guía, Evangelio y Horas | El estado de la guía (paso, panel, oración abierta) usa `remember`, no `rememberSaveable` | [ficha](notas/misa.md) |
| MISA-09 | P3 | Misa, guía, Evangelio y Horas | El ítem de Vatican News del día no existe hasta la medianoche de Roma; al este de Roma no se reintenta solo | [ficha](notas/misa.md) |
| MISA-10 | P3 | Misa, guía, Evangelio y Horas | Sábado Santo: los textos que publica Vatican (Hb 4; Mt 27,62-66) se presentan con el formato de lecturas de Misa y el aviso de lecturas faltantes | [ficha](notas/misa.md) |
| MISA-11 | P3 | Misa, guía, Evangelio y Horas | La narración lee la cita en bruto («Sal 71, 1-2. 7-8 (R.: cf. 7)») y el carácter ℟ | [ficha](notas/misa.md) |
| MISA-12 | P3 | Misa, guía, Evangelio y Horas | La preferencia de fuente empieza en VATICAN hasta que DataStore emite: se lanza una carga inútil y la página parpadea | [ficha](notas/misa.md) |
| MISA-13 | P3 | Misa, guía, Evangelio y Horas | Orar con el Evangelio: a medianoche se sustituye el pasaje que se está rezando | [ficha](notas/misa.md) |
| UI-01 | P2 | Márgenes, Mi camino, Mi oratorio y planes | Con el teclado abierto se suman el dock y el teclado (doble margen) en Confesión y en la lección de Itinerarios | [ficha](notas/ui.md) |
| UI-02 | P2 | Márgenes, Mi camino, Mi oratorio y planes | Las hojas `AppSheet` en vertical no reservan sitio para el teclado: el campo o el botón final quedan tapados | [ficha](notas/ui.md) |
| UI-03 | P2 | Márgenes, Mi camino, Mi oratorio y planes | «Mis ambientes»: guardar sin nombre puede sobrescribir sin aviso un ambiente existente (pérdida de datos del usuario) | [ficha](notas/ui.md) |
| UI-04 | P2 | Márgenes, Mi camino, Mi oratorio y planes | HARDWARE REQUIRED · Mi oratorio no gestiona el teclado: el campo de nombre del ambiente puede quedar bajo el IME | [ficha](notas/ui.md) |
| UI-05 | P3 | Márgenes, Mi camino, Mi oratorio y planes | PARTIAL · El oratorio puede duplicar el margen inferior de los controles en navegación de 3 botones | [ficha](notas/ui.md) |
| UI-06 | P3 | Márgenes, Mi camino, Mi oratorio y planes | Planes: al elegir un día, «Hoy · Día N» queda bajo la barra de estado y la fila de volver | [ficha](notas/ui.md) |
| UI-07 | P3 | Márgenes, Mi camino, Mi oratorio y planes | Planes en horizontal: tras elegir un plan, el primer «Atrás» no hace nada visible | [ficha](notas/ui.md) |
| UI-08 | P3 | Márgenes, Mi camino, Mi oratorio y planes | Planes: en el arranque en frío se ve «Sin empezar / Empezar hoy» antes de que llegue el progreso guardado | [ficha](notas/ui.md) |
| UI-09 | P3 | Márgenes, Mi camino, Mi oratorio y planes | Sistémico: cada pantalla calcula su propio margen final (24/32/40/104 + 2 dp…) con dos convenciones distintas | [ficha](notas/ui.md) |
| UI-10 | P3 | Márgenes, Mi camino, Mi oratorio y planes | Mi camino en vertical compone el banner dos veces (el hueco de cabecera de AppPageLayout no se usa) | [ficha](notas/ui.md) |
| UI-11 | P3 | Márgenes, Mi camino, Mi oratorio y planes | La tarjeta de Mi oratorio cambia de alto al terminar de decodificar la imagen (arranque en frío, letra grande) | [ficha](notas/ui.md) |
| UI-12 | P3 | Márgenes, Mi camino, Mi oratorio y planes | Dos toques rápidos en «Mi oratorio» abren dos actividades | [ficha](notas/ui.md) |
| UI-13 | P3 | Márgenes, Mi camino, Mi oratorio y planes | «Mis ambientes» descarta en silencio el ambiente más antiguo al pasar de 24 | [ficha](notas/ui.md) |
| UI-14 | P3 | Márgenes, Mi camino, Mi oratorio y planes | HARDWARE REQUIRED · El transporte del Rosario y de las coronillas queda casi pegado al área de gestos | [ficha](notas/ui.md) |
| UI-15 | P3 | Márgenes, Mi camino, Mi oratorio y planes | BackupSheet con el teclado abierto: la barra de navegación cuenta dos veces | [ficha](notas/ui.md) |
| CAL-01 | P2 | Divina Misericordia, santos y calendario | Un recordatorio elegido para el Viernes Santo se pierde por un ciclo de la novena antiguo y sin terminar | [ficha](notas/calendario.md) |
| CAL-02 | P2 | Divina Misericordia, santos y calendario | La promesa de la Coronilla (Diario 811) se cita sin su cláusula «en la hora de la muerte», lo que la amplía más allá de lo que dice el texto | [ficha](notas/calendario.md) |
| CAL-03 | P2 | Divina Misericordia, santos y calendario | En PT, «Santo Tomás de Aquino» no encuentra a santo Tomás y sí a san Alberto Magno. Un tratamiento distinto anula la búsqueda | [ficha](notas/calendario.md) |
| CAL-04 | P3 | Divina Misericordia, santos y calendario | «Rezar ambas» reanuda un ciclo parcial de un año anterior en lugar de seguir el calendario | [ficha](notas/calendario.md) |
| CAL-05 | P3 | Divina Misericordia, santos y calendario | La evidencia visual A05C muestra la imagen de la Divina Misericordia sin rostro; el código posterior la corrige, pero la captura no se ha regenerado | [ficha](notas/calendario.md) |
| CAL-06 | P3 | Divina Misericordia, santos y calendario | Título litúrgico incompleto: «Domingo de la Divina Misericordia» omite «II Domingo de Pascua» | [ficha](notas/calendario.md) |
| CAL-07 | P3 | Divina Misericordia, santos y calendario | Coincidencias futuras entre solemnidades móviles y fijas sin regla de traslado (Corpus Thu = 24-VI-2038; Sagrado Corazón = 29-VI-2057/2068) | [ficha](notas/calendario.md) |
| CAL-08 | P3 | Divina Misericordia, santos y calendario | Copias editoriales de la novena que amplían promesas o tienen errores | [ficha](notas/calendario.md) |
| CAL-09 | P3 | Divina Misericordia, santos y calendario | La ficha de san Francisco de Sales afirma que es patrón de periodistas sin citar la fuente primaria | [ficha](notas/calendario.md) |
| CAL-10 | P3 | Divina Misericordia, santos y calendario | Santo Sepulcro presentado como basílica menor apoyándose solo en una fuente secundaria | [ficha](notas/calendario.md) |

## Lo más importante

1. **MISA-01 y MISA-02 (P1).** El clasificador de encabezados toma «segunda carta», «Second Book» o «tercera carta» como el
   número de la lectura, y en portugués no reconoce «Início da … Carta». Consecuencias comprobadas por código y con páginas
   reales de Vatican News: en Mixta falta el salmo, aparece el aviso de lecturas que faltan, el Evangelio para orar no se
   confirma y un domingo ordinario en inglés pierde «Seguir paso a paso». La prueba de reproducción `MassHeadingSlotTest`
   se ejecutó en CI (ver REGRESSION-TESTS.md).
2. **MISA-04 (P2).** La fuente Mixta añade el salmo de la API con un solapamiento parcial del Evangelio, sin comprobar la
   celebración ni la primera lectura. Incumple la regla del dueño («solo cuando existe concordancia verificable»).
3. **VIS-01 (P2, en VISUAL-AUDIT.md).** En un teléfono de 411 × 914 dp el botón dorado «Cómo seguir la Misa» queda medio
   tapado por la barra de lectura flotante, y la primera pantalla de Misa no muestra ninguna lectura. Lo confirma una prueba
   de regresión que falla (`SuggestionGospelJumpTest`).
4. **UI-03 (P2).** Guardar un ambiente sin nombre puede sobrescribir otro sin aviso.
5. **CAL-01 a CAL-03 (P2).** Un ciclo antiguo de la novena silencia el recordatorio del Viernes Santo; la promesa de la
   Coronilla omite «en la hora de la muerte»; y un tratamiento distinto («Santo», «São») anula la búsqueda de santos en PT.

Comprobado sin defectos (resumen; detalle en las notas): clave de fecha y zona horaria, protección frente a respuestas
tardías, caché y errores HTTP de Misa; numeración Platense de los salmos; Navidad, Ramos, Jueves y Viernes Santo y Ascensión;
rutas de duelo, enfermedad, familia, regreso a la fe y tentaciones; iBreviary con fecha (Vísperas del 22-dic con «O Rex
Gentium» en ES/EN/PT); orden y estado de Mi camino; controles de Mi oratorio y bucles de audio sin cortes; planes de lectura
(marcar, deshacer, reajustar, reiniciar con confirmación, persistencia y sin conexión); Pascua, Ceniza y Pentecostés 2027–2028,
traslados, preceptos y ayuno; ninguna fiesta local presentada como universal; concesión 33 del Enchiridion contrastada con el
texto latino; distinción entre los números 796 y 1209 del Diario.
