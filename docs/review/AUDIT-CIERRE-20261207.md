# Cierre de la auditoría previa a la publicación · 7-dic-2026

Base: Catholic1 2.6.1 (`CatholicGPT` @ `1c38bfeb`). Tres auditores Opus independientes, de solo lectura, comprobaron punto por punto el [informe consolidado del 6-dic](AUDIT-PREPUB-20261206-CONSOLIDADO.md) contra el código y los assets actuales, sin fiarse de los informes de cierre. También revisaron lo que entró en la 2.6.1 sin crítico: Primeros viernes y sábados, y el texto final del Niño de Atocha. La disposición horizontal queda fuera de alcance.

No se ejecutaron Gradle ni capturas: lo visual está comprobado en el código y en las láminas existentes.

## Resultado

- **Decisiones D1–D7:** todas aplicadas salvo **D5**, que está parcial.
- **Bloqueantes 1–16:** los 16 resueltos.
- **«Conviene antes de publicar»:**
  - resueltos: plan bíblico (descripción), preguntas B-Q, guías de tentación, B-CON02/03/06/11, *Praedicate Evangelium*, O.Carm., la promesa de privacidad, Vedruna y Aparecida;
  - no aplican, por D1: notas del Catecismo, Escuchar en el Catecismo y PT del Catecismo;
  - el resto sigue abierto (ver abajo).
- **Primeros viernes y sábados:** aprobado con cambios (M1, M2, L1–L5).
- **Niño de Atocha:** aprobado con cambios. EN y PT son correctos; quedan erratas de transcripción en el ES y retoques L.

## Abiertos · interfaz (Codex)

1. **D5.** El recordatorio `night_prayer` se llama «Oración de la noche» / «Night prayer» / «Oração da noite» y abre el Ritual. Debe ser «Ritual de la noche» / «Night ritual» / «Ritual da noite», con el cuerpo a juego (`ReminderModels.kt:113-115`). «Morning Ritual» / «Ritual da Manhã» van con mayúscula solo inicial (`HomePrayerSchedule.kt:69`, `NightPrayersScreen.kt:349`).
2. **Interruptor** (`LumenExtras.kt:473-497`). Encendido en verde `success`, fuera de la paleta. Apagado de día, pista #DDE1E5 sobre blanco: 1,31:1. De noche, encendido: 1,95:1. La pista encendida pasa a navy u oro, y la pista o el borde apagado a 3:1 como mínimo (WCAG 1.4.11).
3. **Horas de 12 h y 24 h mezcladas.** `TextFormat.kt:17-24` fija la convención por idioma, mientras Recordatorios sigue al sistema (`RemindersScreen.kt:158,1165`). Hay horas escritas en textos: `ReminderModels.kt:103` «(3 pm)» frente a «(15h)», `HabitsAndVirtuesScreen.kt:210` y `PrayerAndNovenaData.kt:302` «3:00 PM». Arreglo: un solo formateador con `is24HourFormat` y ninguna hora escrita a mano.
4. **`largeTitle` en pantallas hijas:** Hábitos (`HabitsAndVirtuesScreen.kt:705`), Diario y Prácticas (`SpiritualLifeScreen.kt:536-543`). El Quiz usa `AppLargeTitleHeader`, sin banner (`SpiritualLifeScreen.kt:1113`). Todas pasan a `AppDetailHeader` con `title1`.
5. **La Misa sin `AppReadingBar`** (`BibleScreen.kt:2378-2394`): Escuchar y el salto entre lecturas van a la barra, como en la Biblia y en Orar.
6. **Santos sin imagen de espera** (`SaintsScreen.kt:586`): añadir `placeholder` o un fondo `sunken`.
7. **Recordatorios vacíos** (`RemindersScreen.kt:480-501`): «Aún no tienes recordatorios» y «Activar el Ángelus» aparecen encima de la lista que ya muestra el Ángelus. Quita el estado vacío o el botón.
8. **Hábitos dice «N activos»** sin comprobar el permiso (`HabitsAndVirtuesScreen.kt:789-794`). Usa la misma lógica que Recordatorios.
9. **Opus Dei en la pestaña Órdenes:** la fila no muestra el tipo (`DoctrineOrders.kt:80,99-108`). Muestra «Prelatura personal» en la fila.
10. **Confesión** (`ConfessionScreen.kt:115-131,141,216-221`): añade una línea que diga para qué sirve el perfil, y reduce el aviso de privacidad a una frase.
11. **Textos de interfaz:**
    - «Según el estilo» / «Identity default» / «Padrão do estilo» → «Predeterminada» / «Default» / «Padrão» (`FontChoice.kt:10-14`);
    - «quiz da fé» → «Perguntas de fé» (`MyPathScreen.kt:268`, `SpiritualLifeScreen.kt:463,1100`);
    - contador de hábitos con una sola forma, «N de 12» (`HabitsAndVirtuesScreen.kt:830,1098`, `WidgetContent.kt:117,120`).
12. **Plan bíblico** (`ReadingPlansCatalog.kt:68-78`). `PlanBibleTarget` descarta `endChapter`, así que los días 233 y 296 abren medio salmo. Lo mismo pasa con B-PLAN03 (días 17, 19, 229 y 230) y con el Sal 119 en rangos (días 238 y 240). Abre el rango completo o anuncia «continúa en el capítulo siguiente».
13. **Primeros viernes** (crítica de cierre C):
    - **M2:** un fallo de lectura de la serie no debe impedir reprogramar los demás avisos (`NoticeScheduler.kt:110`; arreglo con `runCatching` en el informe de cierre);
    - **L1:** `CLOCK_BEFORE_START` sin salida; añade «Empezar de nuevo»;
    - **L2:** el subtítulo de Avisos parte la hora; usa «Víspera, 19:00»;
    - **L4:** fuentes centradas; quita `fillMaxWidth()` del `TextButton`.
14. **EN, pregunta 24** (`CatholicQuestionsData.kt:602`): «seem to ignore some things» → «seem not to know some things».
15. **Sección 4, después de lo anterior:**
    - `IosShare` → icono de compartir de Android;
    - comillas rectas en EN (`DoctrineQuestions.kt:229,956`);
    - Santos se abre en el día de hoy;
    - widgets con fondo opaco y fuente Inter.

## Abiertos · contenido PT y mecánico (Hermes)

1. **Niño de Atocha, erratas de transcripción del ES** (`215.json`, los 18 campos `meditation`/`prayer` ES):
   - «conñado» → «confiado»;
   - «dul ces» → «dulces»;
   - «tod los» → «todos los»;
   - «Celebtre» → «Celebre»;
   - «necesdades» → «necesidades»;
   - «miestra» → «nuestra»;
   - «estás sentada» → «estás sentado»;
   - «Angeles» → «Ángeles»;
   - «Animas» → «Ánimas»;
   - «engrandezca :» → «engrandezca:»;
   - «amorosísimo niño» → «amorosísimo Niño»;
   - «Avemarias» → «avemarías».

   Son erratas de digitalización, no del original: se corrigen y se anota en `origin.es` de `p4.json` («se corrigen erratas evidentes de transcripción»). Recalcula el hash.

   Además, L1–L6 del cierre C:
   - L1: PT «(menciona aqui tua petição…)» → «(mencione o pedido aqui…)»;
   - L2: «Vinde, compatriotas,» y «Vinde, estrangeiros.»;
   - L3: «Confio em que serás minha intercessora»;
   - L4: EN «Most Holy Child of Atocha», sin «Jesus»;
   - L5: en `p4.json` `history`, «niños sin padres» / «children deprived of their parents» / «crianças privadas de seus pais»;
   - L6: en `p4.json`, «call on Him» / «quem O invoca».
2. **Descripciones PT de las novenas** (`novenas/index.json`). 211 de 262 dicen «Santo padroeiro de …», a menudo sin contraer («de os», «de a»), y no corresponden a la descripción ES/EN. Ejemplos: Chiara Badano, «Santo padroeiro de os jovens…»; Guadalupe, «Santo padroeiro de a Cidade do México…». Traduce cada una fielmente desde la descripción ES, en PT-BR y sin llamar «Santo padroeiro» a la Virgen.
3. **Avisos en PT europeo** (`notices/notices.json`):
   - `:143` «Começa… te acompanhe»;
   - `:621` «Benzeimos» → «Benzemos» y «David» → «Davi»;
   - `:832` «Corpo de Deus» → «Corpus Christi»;
   - `:864` «Olha»;
   - `:972` «chama-Lhe… Fecha-se»;
   - `:1485` «até ao… Sê… estás»;
   - `:1647`;
   - `:1879`;
   - `:1957` «uma guia» → «um guia».

   Todo en PT-BR con «você».
4. **Guía de Confesión en PT-BR** (`confession/guide.json` y `examen.json`): «chama-lhe» (`:211`), «Pode obter-se» (`:234`), «partilho», y la pregunta `forgotten` «se me esqueço» → «se eu esquecer».
5. **Nombre PT de las coronillas.** La Coronilla de la Misericordia aparece como «Coronilha» (`ReminderModels.kt:102-103`, `RemindersScreen.kt:1185`, `HabitsAndVirtuesScreen.kt:210-211,804`), «Coroa da Misericórdia» (`HomePrayerSchedule.kt:72`, `PrayerAndNovenaData.kt:985,998,1024,1193`) y «Terço da Divina Misericórdia» (Orar). Unifícala en «Terço da Divina Misericórdia». Para las otras coronillas de `assets/chaplets/*.json`, usa el nombre habitual en PT-BR con fuente; si no hay uso establecido, deja «Coroa». Los cambios en Kotlin son solo de cadenas.

## Abiertos · doctrina (Chaty)

1. **Aviso de Jueves Santo** (`notices.json:646-648`). Dice «Jesús se hace pan y vino» / «Jesus becomes bread and wine» / «Jesus faz-se pão e vinho». Cámbialo por: Cristo se hace presente bajo las especies del pan y del vino (CEC 1373-1377).
2. **Lector y acólito** (`ReligiousOrdersData.kt`, `office_lector`). Dice «tras el Acólito», cuando el orden es el inverso; `office_acolito` dice «tras ser lector».
3. **Sexto mandamiento** (`DoctrineAndSpiritualData.kt:88`, `sinsForbidden`). ES enumera 6 pecados, EN 5 distintos y PT 3. Iguala las tres listas, con CEC 2351-2356 y 2380-2391.
4. **Perfil «Consagrados»** (`confession/examen.json`): `c4[3]`, `c5[1-2]`, `c7[0]` y `c8[0]` dan por hecho comunidad y superiores. Redáctalos también para vírgenes consagradas y ermitaños, o rotula el perfil «Religiosos».
5. **Primeros viernes:**
   - **M1:** la cautela del Directorio. Para los viernes cita el n.º 171 (vana credulidad, primacía del domingo) y el 174; en los sábados, «El Directorio 174». Textos ES/EN/PT exactos en el informe de cierre C.
   - **L3:** la ficha de devoción dice «Seguimiento mensual» y lleva icono.
   - **L5:** textos. EN sin «(EN)»; «Todavía no has empezado.»; «puedes empezar otra serie» / «start another series»; el aviso de cambio de día dice «Ha cambiado el día; las fechas se han actualizado.».

## Para después (no bloquea)

- Órdenes: 66 de 97 sin `approval`. Por regla, se rellena solo con fuente; queda como trabajo de contenido opcional.
- 215 santos sin `quote`: solo citas verificadas, por lotes, si Jose lo pide.

## Decisiones de Jose

1. **«Prácticas» con dos significados.** Hoy son los 12 hábitos de Inicio («Mis prácticas») y también Vía Crucis, quiz y canto en Mi camino. Recomendación: los 12 se llaman **«Mis hábitos»** en todas partes, y «Prácticas» queda para Mi camino.
2. **Credo en inglés:** traducción propia, texto de dominio público o licencia ICEL. Sigue pendiente.
