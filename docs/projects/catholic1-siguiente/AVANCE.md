# Avance

## Biblia en portugués · hecho

- **Causa.** Nuestro texto sale de la edición de Matos Soares de 1956. El escáner leyó comas gastadas como puntos.
- **Cotejo.** 146 puntos seguidos de minúscula, vistos uno a uno en el [escaneado de la página](https://archive.org/details/sagradasescriturasbibliasagradape.matossoares) y comparados con la [edición de 1927–1950](https://archive.org/details/biblia-vulgata-pe-matos-soares-4-volumes-compactos).
- **Resultado.** 140 correcciones: comas restauradas, 8 motas eliminadas y mayúscula inicial en los Salmos 13 y 85. Los otros 7 puntos son correctos: las letras hebreas de Lamentaciones y «i. e.» en Amós. En los mismos versículos se corrigieron «era pé» (Daniel 8,6) y «fazei mal» (Eclesiástico 19,19).
- **Dónde.** `tools/bibles/pt_misread_commas.tsv` y su script, que se puede repetir sin cambiar nada más.
- **Sin revisar.** Un punto mal leído delante de mayúscula no se detecta con este método. No equivale a una revisión completa de la Biblia. Mateo 5,37 dice «não não», sin coma, también en la página: se deja igual.

## Calendario de 2026 · primera pasada, parejas sin aprobar

- LitCal 5.7, año civil 2026, consultado el 23-XII-2026. [Tabla](calendario-2026.tsv): 429 de las 430 filas son nombres sin emparejar con la app y siguen pendientes de decisión.
- **Una sola diferencia de rango entre lo ya emparejado:** María Magdalena, 22 de julio. La app da fiesta, como el decreto de 2016.
- Si se aprueban las parejas propuestas en [C04V](../vida-catolica/informes/C04V.md), ningún santo cae en otra fecha. LitCal todavía no incluye a Newman el 9 de octubre.
- La app no ofrece la memoria libre de Santa María en sábado, que LitCal da 18 veces en 2026. Queda como mejora.
- Falta la segunda fuente independiente.

## Hoy en la Iglesia · antífona y martirologio hechos

- Del 17 al 23 de diciembre, la sección empieza con la antífona «Oh» del día. El texto se lee de la propia oración de Orar, sin copias. El latín sale de Divinum Officium (MIT), con su licencia en Licencias. Se añadieron dos comas donde la fuente marca la pausa con un asterisco, los días 19 y 21.
- **Martirologio romano tradicional**, edición de 1960: 3206 entradas, los 365 días, en español, inglés, portugués y latín. Se abre desde «Hoy en la Iglesia».

| Idioma | Texto | Procedencia |
|---|---|---|
| Latín | Divinum Officium | MIT, commit `5b0a9d04` |
| Español, por defecto | Traducción propia de todas las entradas, hecha del latín en diciembre de 2026 por Claude | De este proyecto |
| Español, alternativa | Divinum Officium, 3056 entradas. Las que faltan van en la traducción propia | Subido en 2020 sin indicar la fuente. Incluido por decisión del dueño (23-dic) |
| Portugués | Divinum Officium | MIT, traducido del latín en septiembre de 2026 |
| Inglés | Divinum Officium; 205 entradas que le faltan, traducidas aquí del latín | Importado en 2011 sin indicar la fuente |

- **Texto íntegro:** no se omite ninguna entrada (decisión del dueño, 23-dic).
- **Comprobado:** cada fecha romana del latín coincide con la fecha moderna de las dos traducciones propias; todos los días tienen texto en cada versión.
- **Inglés:** Divinum Officium anunciaba 54 fiestas la víspera. `build.py` las pasa a su propio día.
- **Crítico (23-dic):** 60 entradas en español y 25 en inglés contra el latín, sin sentidos cambiados ni datos perdidos. Sus correcciones están aplicadas; la versión corregida no ha pasado otra revisión.
- **Sin comprobar:** ninguna persona ha revisado las traducciones propias.
- **Falta:** los anuncios de las fiestas movibles (Pascua, Pentecostés y otras).
- Datos y script: `tools/martyrology/`.

## Explorar · hecho

Dos grupos, «Conocer la fe» y «Vida de la Iglesia», con los mismos ocho destinos y las mismas etiquetas de prueba.

## Seis piezas del plan · en la 2.7.6

Rama `claude/plan-piezas-nuevas`.

| Pieza | Dónde | Contenido |
|---|---|---|
| Latín al lado | Orar y Rosario | Texto latino junto al vernáculo. Solo las oraciones con latín en las fuentes; ninguna completada a mano |
| Temas de la Biblia | Leer → Estudio | 30 temas, 309 pasajes en la Biblia elegida |
| Mirar para rezar | Leer → Estudio | Las 20 pinturas de los misterios, con detalles para mirar |
| Atlas bíblico | Leer → Estudio | 1.113 lugares (194 conocidos, 421 probables, 350 discutidos, 148 regiones) y los cuatro viajes de Pablo |
| Ramillete espiritual | Mi camino | Ofrendas por una persona y tarjeta para enviar. Entra en la copia de seguridad |
| Canto con partitura | Mi camino → Prácticas | Doce cantos con notas cuadradas, melodía guía y traducción por estrofa |

- **Atlas.** Quince lugares de los libros deuterocanónicos no están en la fuente; su posición la pusimos nosotros. Lo mismo la certeza «probable» del Gólgota, que la fuente da como discutido. Datos y guiones: `tools/atlas/`.
- **Canto.** No lleva los signos rítmicos que añadió Solesmes: solo las notas de la edición vaticana. La melodía guía usa notas iguales. Datos y guiones: `tools/chant/`.
- **Salmos · corregido en la 2.7.6.** La Biblia inglesa incluida omite el título de 58 salmos y cuenta un versículo menos en cada uno: ahora la cita se ajusta, y la etiqueta muestra los dos números. El versículo del día y las citas de las respuestas de doctrina usaban el número moderno en Biblias que cuentan un salmo menos, y mostraban el salmo siguiente en los tres idiomas. También quedan bien los versículos de los salmos 10, 11, 115, 116 y 147, que la Vulgata une o divide. Prueba: `PsalmVersesTest`.
- **Crítico (25 dic).** Quince hallazgos (1 grave, 5 importantes, 9 menores): catorce corregidos y uno a medias: en el segundo viaje, con el mapa sin acercar, «Atenas» queda entre dos puntos y Éfeso sin nombre. El latín de «Alma Redemptoris» está corregido; el otro caso de ese hallazgo no era un fallo: «Ven, Espíritu Santo» no muestra ninguna respuesta sin latín, porque el texto que se ve es la secuencia entera.
- **Nombres del atlas.** «En la Biblia …» solo aparece si ese nombre está impreso en el versículo que se muestra: 565 de los 688 anteriores.
- **Sin comprobar en un teléfono:** sonido de la melodía guía, gestos del mapa, TalkBack y envío de la tarjeta.

## El sonido de Mi oratorio en toda la app · en la 2.7.7

Rama `claude/velita-ambiente`.

- **Qué hace.** Los dos sonidos siguen mientras se cambia de pantalla. Una velita de 12 dp, en el margen lateral, indica que hay sonido; al tocarla se pausa, se apaga o se abre Mi oratorio. Se mueve manteniéndola pulsada y se puede ocultar.
- **Cuándo calla.** La narración lo baja al 30 % y la melodía guía de los cantos lo silencia. Se pausa con una llamada, con música de otra app, al desconectar los auriculares y al salir de la app o apagarse la pantalla. La app siempre arranca en silencio.
- **Tiempo de silencio.** Si se sale de Mi oratorio con el tiempo en marcha, el sonido termina a su hora.
- **Cómo.** `OratoryAmbience` (estado, foco y pausas) y `AmbienceLoop` (reproduce el archivo sin cargarlo entero). La página solo elige. En un WebView antiguo sigue sonando la página, como antes.
- **Pruebas:** `OratoryAmbienceTest`, `tools/check_oratory_dom.js`, y empalmes medidos con los siete archivos reales. Capturas: `-Pshots.details=velita`.
- **Sin comprobar en un teléfono:** el sonido real, una llamada, auriculares y TalkBack.

## Correcciones de la auditoría · en la 2.7.8

Rama `claude/correcciones-278`. Doce puntos: VIS-01, MISA-05, PRIV-02, PRIV-04, PRIV-07, UI-01, UI-02, UI-03, CAL-01, CAL-02, CAL-03 y PERF-02.

- **Misa.** La guía va justo debajo de la ficha del día. La pintura se oculta en pantallas bajas, con letra grande y en días con aviso propio. En horizontal la guía sigue bajo la lista de lecturas.
- **Misa vespertina.** `anticipatedMass`: sábados, vísperas de la lista general de precepto (canon 1246) y Nochebuena. Entre semana el aviso es condicional («si es día de precepto en tu país»), porque cada conferencia episcopal decide. Se muestran las lecturas del día, no las propias de la vigilia, y se avisa.
- **Lectura al girar.** `AppSession` conserva la voz mientras Android recrea la pantalla. Vale también para el cambio de tema o de tamaño de letra.
- **Copia de seguridad.** La clave `oratory_prefs` va en el grupo de ajustes. Quien actualice desde la 2.7.7 debe abrir Mi oratorio una vez antes de crear la copia; el panel lo dice.
- **APK.** Sin `lib/x86` ni `lib/x86_64`: no se instala en emuladores x86 sin traducción ARM.
- **Crítico (25 dic).** Ningún hallazgo grave, nueve importantes y ocho menores. Corregidos todos menos uno menor, la posición de la guía en horizontal, que se deja como está.
- **Pruebas:** `Corrections278Test`, `MassTomorrowTest`, `tools/check_oratory_dom.js`. Capturas: `-Pshots.details=c278`.
- **Sin comprobar en un teléfono:** girar mientras lee, el teclado sobre los paneles, restaurar una copia y TalkBack.

## «Alma Redemptoris Mater» · en la 2.9.0

- El título y el texto que se ven ya eran los auténticos (`text-overrides.json`). La ficha de reserva guardaba el formulario antiguo «Alma Missionum», sin fuente: ahora es la misma antífona. El identificador se conserva por los favoritos guardados.
- La antífona ya no aparece en «Misiones» ni en «La Iglesia y el Papa»; sigue en las oraciones a María. El subtítulo de ese grupo ya no promete oraciones por las misiones.

## Velas realistas, llamas y música nueva del oratorio · en la 2.9.0

- **Diez velas propias**, dibujadas con luz real y sin fotografías de terceros: la cera se ilumina por dentro, el vidrio tiñe y refleja. Sustituyen a las cinco anteriores. Cada vela se guarda apagada y encendida desde dos lados; la llama viva mezcla los dibujos y el teléfono no calcula luces.
- **Seis llamas** a elegir (cinco nuevas), con la luz de la imagen y de la cera moviéndose a la vez.
- **Ocho músicas propias:** cinco para contemplar y tres en tono mayor en el grupo «Para dar gracias». Cada una se repite en un círculo exacto.
- **Fuera del oratorio**, la vela del encabezado y la de «A la luz de la vela» usan las mismas ceras y llamas. La luz mueve la imagen, nunca el texto.
- **Detalles, medidas y archivos:** [Mi oratorio](../mi-oratorio/README.md) y [sonido](../mi-oratorio/sonido.md). Programas: `tools/oratory_scene/`.
- **Crítico independiente (30 dic):** «apto con cambios», sin nada que bloquee; cinco hallazgos importantes y nueve menores. Corregido: la llama espera a que su vela esté cargada; su altura (también «Viva») queda por debajo del texto y de las cuentas; el vidrio azul y el cristal dejan ver lo que tienen detrás; la cera clara ya no tiene manchas de color; la lámpara de barro se toca y se mueve entera; las velas bajas se apoyan en la ola del encabezado; créditos de las novenas sin restos y con enlace a su fuente.
- **Novenas:** 66 imágenes propias con licencia libre comprobada. Se retiraron dos por derechos dudosos (McGivney y León Magno; León usa la que ya tenía el santoral). 26 novenas siguen sin imagen libre y muestran el arte de su clase.

## La vela en el encabezado y a la luz de la vela · en la 2.9.0

Rama `claude/eloquent-franklin-5ie2sj`. Las ideas 1 y 2 de las cinco propuestas al dueño, a elección de cada persona. Sustituyen a la velita del margen.

- **Vela en el encabezado.** La vela elegida en Mi oratorio, con la misma cera y la misma llama, arde en el banner mientras hay sonido. Al tocarla: pausa, volumen de vela y música, cambiar música, Mi oratorio, apagar y la elección.
- **A la luz de la vela.** Pantalla en penumbra con la imagen, el texto y la vela, en todas las oraciones de Orar. Con sonido y esta opción elegida se abre sola al entrar en una oración; sin sonido, desde las opciones del Rosario, «Aa» o el botón de Mañana y Noche.
- **Fondo del color de la imagen** (elección del dueño frente al marrón fijo): azul con la Virgen de Sassoferrato, violeta con la Divina Misericordia. Las imágenes en blanco y negro conservan el marrón de la vela.
- **Imágenes de novena propias.** Ninguna novena carga ya su imagen de `catholicnovenaapp.com`: usan una libre incluida en la app, con su crédito en la ficha, o el arte de su clase.
- **Figura centrada.** Cada imagen de Orar tiene marcada su figura y la vela la centra sobre el texto. Hoja de todas: `-Pshots.details=altar` con `AltarFrameTest`.
- **Dónde se elige.** En la tarjeta de la vela y en Mi oratorio → Ambiente → «Vela fuera del oratorio». Por defecto, el encabezado.
- **Cómo.** `OratoryFlame.kt` (la llama del oratorio, llevada a la app), `candles/*.webp` (las ceras), `OratoryCompanion.kt`, `Candlelight.kt` y `AppLayers.kt`.
- **En los rituales**, pasar de paso a la luz de la vela lo marca como hecho; el día de una novena solo se completa con su botón.
- **Pruebas:** `MiniCandleTest`, `OratoryAmbienceTest`, `tools/check_oratory_dom.js`. Capturas: `-Pshots.details=velita`.
- **Crítico independiente:** «apto con cambios», ya hechos. Al girar el teléfono la oración sigue en su párrafo; en horizontal los controles quedan junto al texto y no encima; los controles respetan el tiempo de accesibilidad de Android; la imagen desaparece del todo al avanzar; la píldora de la década no pisa la figura; la vela se retira con los controles abiertos; «Anterior» se atenúa en vez de dejar un hueco; la Divina Misericordia ya no sale sin cabeza en su tarjeta; la indicación «…mientras dices:» va antes de la oración y la cita lleva la fecha escrita.

## Ángelus a dos voces, voces predeterminadas y botones del tutorial · en la 2.8.1

- **Causa.** El Ángelus guarda sus V. y R. en un solo texto «de quien guía», y el lector lo daba entero a la primera voz, marcas incluidas.
- **Turnos.** `WrittenDialogue` parte en turnos cualquier texto con V./R. sin tocar lo que se ve. Lo que no lleva marca es de quien guía, salvo el «Amén» que cierra un «Oremos». «Dios te salve, María…» y «Gloria al Padre…» se dicen enteros con el mismo audio guardado del Rosario; un estribillo abreviado se repite completo.
- **Una sola voz.** Si en el Rosario se eligió oír solo a quien guía o solo la respuesta, la otra parte queda en silencio el tiempo de decirla.
- **Voces.** `choosePiperSpeakers`: F1 y M5 en español, F4 y M5 en inglés y portugués. No se descargan solas: piden aceptar su licencia.
- **Botones del tutorial.** La lección y el video toman los bordes de la pantalla además de los de su ventana (`appWindowEdges`), como ya hacían las hojas.
- **Pruebas:** `WrittenDialogueTest`, `NarrationPrepareAheadTest`, `PiperVoiceSelectionTest`, `TutorialAndChapletBackTest`.
- **Crítico independiente:** pidió dos correcciones, ya hechas: un «R.» al final de estrofa que se leía en inglés y la espera para tu primer versículo cuando guías tú. También se corrigieron el Avemaría abreviado como «Ave María.», las oraciones impresas enteras (ahora por mitades), la colecta en la misma línea que la respuesta y la pareja de voces cuando una se elige a mano.
- **Sin cambiar:** los estribillos «Líbranos, &c.» de la novena 255 se dicen abreviados; el editor del diario mantiene sus propios márgenes.
- **Sin comprobar en un teléfono:** cómo suena y el toque de los botones.

## Tutorial de toda la app y sección de coronillas · en la 2.8.0

Rama `claude/eloquent-franklin-5ie2sj`.

- **Coronillas.** Apartado propio en Orar, junto a Oraciones y Novenas. Tarjetas con imagen y número de oraciones, ficha con cuándo, cómo y para qué se reza, filtros y nueve intenciones. Una coronilla solo entra en una intención si su propio texto la pide (`ChapletPurposes.kt`); el resto se encuentra por «A quién» y por el buscador.
- **Tutorial.** Tres tarjetas en Explorar, encima de «Leer más»: en texto, interactivo y en video. 88 temas y 289 pasos en español, inglés y portugués. Cada tema dice qué hace, para qué sirve, cómo se usa y un ejemplo.
- **Una sola fuente.** `tools/tutorial/scenes.txt` (qué se toca) y `tools/tutorial/text/` (qué se dice). De ahí salen las imágenes, el texto, la práctica y el video.
- **Rehacerlo.** `TutorialShots*Test` con `-Pshots.only=tutorial -Pshots.lang=es|en|pt`, después `oratory.cjs`, `build.py` y `video.py`. `build.py` falla si un paso no tiene imagen o un texto falta en un idioma.
- **Voz del video.** Supertonic 3, sintética, con los mismos archivos que descarga la app, comprobados por SHA-256. El video lo dice al empezar.
- **Orar en pantallas estrechas.** Si los cinco apartados no caben en una línea, van en dos o más, con cada palabra entera.
- **Pruebas:** `TutorialTest`, `TutorialAndChapletBackTest`, `ChapletPurposesTest`, `ChapletFlowTest`.
- **Sin corregir:** los filtros de las coronillas recortan su texto con letra muy grande; 18 de las 55 coronillas no tienen intención propia.
- **Sin corregir, ya estaba en la 2.7.8:** en horizontal y con letra al 130 %, la tarjeta de la Divina Misericordia es más alta que la del Rosario (`CompactPrayerGuidesTest`).
- **Sin comprobar en un teléfono:** sonido y giro del video, TalkBack y la descarga completa.

## 2.10.0 (código 111)

- **Velas sin piso.** Al moverlas ya no arrastran un trozo de suelo; queda solo una sombra corta. La luz sobre la imagen es más natural.
- **«Luz de la vela».** En la penumbra, los rezos por pasos tienen «Anterior» y «Siguiente» a los lados de la vela, y «Al inicio» (que se puede deshacer) y «Escuchar» arriba. Ver `docs/design/CATHOLIC1.md` §5.10.
- **«Mi rosario».** Cuentas, crucifijo, medalla y cadena en 3D, a elegir en Opciones del Rosario y de las coronillas: seis rosarios hechos (uno de joyas) y cada parte por separado. Se ve en la página, en el mapa y a la luz de la vela. La cuenta en curso va en el centro y lo que cuelga se balancea un poco. Ver §5.11.
- **«Avisos a pantalla completa».** Una fila en Recordatorios abre la hoja que elige cuáles llegan como ventana: Coronilla (15:00), «Misa de hoy» (nuevo, 7:30; cada día o solo domingos y preceptos; calla el Viernes Santo y el Sábado Santo), novena en curso y Rosario. Apagar uno lo deja como estaba. La ventana de la Coronilla cita el Diario de Santa Faustina, 1320, a su hora; a otra, el 687 y el 811. La app dice qué pasa si falta el permiso.
- **Tutoriales.** Dos temas nuevos («Rezar a la luz de la vela» y «Avisos a pantalla completa») y los del Rosario, el oratorio y los recordatorios al día. Lo demás no se rehace: `build.py --only=…` y `video.py --splice …` tocan solo los temas que cambian.
- **Crítico independiente, dos rondas.** Dos fallos que impedían publicar: la «Misa de hoy» podía nombrar una memoria opcional como Misa del día, y al corregir el inglés el aviso de una novena sin nombre dejaba el marcador a la vista. Los dos están corregidos, y lo demás también salvo dos detalles: las pinturas de los avisos son de 960×640 y se ven suaves en pantallas grandes, y «Década 1 de 5» tapa un poco la mano de Cristo en la Resurrección.
- **Pruebas:** `NoticeSelectorTest`, `NoticeUiTest`, `PrayerAlertTest`, `PrayerAlertShotTest`, `RosaryLookTest`, `StrandMotionTest`, `StrandShotTest`, `RosaryReelInteractionTest`, `TutorialTest`. Capturas en vertical, horizontal y teléfono pequeño.
- **Videos.** Los tres se unieron por fotogramas: sin saltos, con silencio en cada unión, y los 78 temas que no cambiaron son idénticos a los de antes.
- **Pendiente:** faltan 26 imágenes de novenas.
- **Sin comprobar en un teléfono:** el movimiento del rosario, el tacto de los botones nuevos, los avisos con el teléfono bloqueado, TalkBack y la fluidez al arrastrar la vela.

## 2.10.1 (código 112)

- **«Siguiente» no avanzaba a la luz de la vela.** La capa se dibuja en otra composición y se quedaba con la primera página que recibió; ahora la lee como estado. Las pruebas anteriores usaban una página de juguete y no lo veían: `CandlelightStepsTest` usa la app entera, con animaciones y toques, en el Rosario, la Misericordia y otra coronilla.
- **El velo.** El color de la imagen llena la página y, en vertical, su figura sigue detrás del texto al avanzar. Ver `docs/design/CATHOLIC1.md` §5.10.
- **Crítico independiente.** Señaló que con cuadros claros el texto bajaba de contraste y que «Completar día» podía sufrir el mismo fallo que «Siguiente». Ahora el velo tiene un tope de brillo, y lo que cambia dentro de una página llega como estado, con prueba propia.
- **Sin comprobar en un teléfono:** el arreglo, el velo y su fluidez.

## 2.10.2 (código 113)

- **Gloria y Oración de Fátima en la cuenta grande** que sigue (en la última década, la medalla), con una sola vibración larga cada una; la señal propia del misterio suena al anunciarlo.
- **«Anterior» y «Siguiente»** van siempre a la otra oración a la luz de la vela; el texto se desplaza con el dedo.
- **Sin pruebas ni crítico**, por indicación del dueño: solo se comprobó que compila.
