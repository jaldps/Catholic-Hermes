# Crítica T-071 (entrega parcial) · `fork/ext/T-071` @ a472385

**No pude guardar el informe en `/tmp/claude-0/-home-user-catholic-hermes/0a2ceb61-34d3-5c52-ab6a-712dd2b52688/scratchpad/critic-t071.md`.** La sesión estaba en modo plan, que solo permite escribir en el archivo de plan. Dejé allí un resumen breve (`/root/.claude/plans/lexical-stargazing-stardust-agent-ab74a267dbc472ea8.md`) y la crítica completa va a continuación.

**Cómo revisé:** leí todo el diff de `app`, el REPORT, el brief, CATHOLIC1.md §1, §2, §5, §6 y §7, y T-073-REVIEW. Miré las 28 capturas, una por una. No compilé ni ejecuté nada.

**Veredicto global: CAMBIOS en Rosario y Coronilla.** Los iconos (con M7), el Shared fix y el catálogo se pueden integrar ya.

## Lo que está bien

- **Contenido religioso intacto.** Las oraciones, los textos V./R., la leyenda de la guía, los datos y `assets/` no cambian. La leyenda «V. dice quien guía…» es idéntica a la anterior.
- **testTags:** no se pierde ninguno. Las únicas líneas eliminadas (`prayer_leader_text`, `prayer_text_art`) se vuelven a añadir, y cada tag del camino vertical anterior sigue vivo en el nuevo:
  - `other_chaplets_segment`, `rosary_mystery_picker`, `page_dots`, el contador y la tira de cuentas;
  - `rosary_hero_photo`, `mystery_hero_photo` y `chaplet_image_credit`;
  - `prayer_instructions_toggle`, `rosary_options_button` y los botones anterior, siguiente y escuchar.
- **Se conservan:**
  - el arrastre de 24 dp por cuenta;
  - las acciones de TalkBack de la tira de cuentas;
  - las voces V/R con el resaltado al hablar;
  - la guía y la sesión guardada.
- **Horizontal:** el código no cambia, salvo el grosor del libro (ver L10).
- **Colores:** ninguno suelto. Solo hay fundidos alfa de tokens.
- **Transporte:**
  - «Siguiente» es un círculo dorado de 64 dp con el glifo marino;
  - Anterior y Escuchar llevan contorno;
  - las etiquetas van en una línea y en la misma línea base;
  - ya no está el hueco de unos 130 dp.
- **Tarjeta de oración:** opaca y en serif. V./R. van en negrita y en `accent`, que de día es #8A5E14, con 5,5:1. La rúbrica va en footnote.
- **Tira de cuentas:** es plana, con un desvanecido suave en los bordes, la cuenta actual con halo y las medallas en rombo según el código.
- **Shared fix:** es mínimo y compatible hacia atrás, en un commit aparte. `optionTags` es `emptyList()` por defecto en el wrapper y hay un solo implementador de AppKit.
- **Catálogo:**
  - en AppSheet con AppListGroup, miniaturas de 48 dp, título SemiBold, «cuándo» en subhead y grupos en title3;
  - «Para hoy» se oculta si está vacío;
  - los créditos se leen enteros.

## H · Alto

**H1. Ni la oración ni la tira de cuentas se ven al entrar, y vuelven a desaparecer en cada década.**
- **Evidencia:**
  - En `rosario_cabecera_dia_100` y en las capturas de coronilla y siete dolores, la pantalla inicial solo muestra el banner, el título, el selector, el selector de misterio, la pintura y «Paso 11 de 85». No hay ni oración ni tira.
  - El código hace `scrollTo(0)` cuando cambia `step.section`, es decir, en cada década. El lector vuelve arriba y tiene que bajar otra vez.
  - Esto choca con §1.5 «Lectura primero». El propio REPORT lo reconoce.
- **Arreglo:**
  - poner la tarjeta 16:9 después de la tarjeta de oración siempre, como ya se hace en la apertura y el cierre, y dejar «Ver el misterio» como enlace bajo el título;
  - convertir el selector de misterio en un enlace «Misterios Gozosos ›» en la línea del antetítulo (ahorra unos 62 dp);
  - con esos dos cambios, el título, el contador, la tira y el principio de la oración caben en la primera vista.
- **Decisión del dueño:** el §7 coloca la imagen «debajo». Mi recomendación es cambiarlo.

**H2. La barra compacta se queda visible sobre el banner, con el scroll en 0.**
- **Evidencia:** en `coronilla_cabecera_*` (las cuatro), la barra «Catholic1 Rosario» tapa los primeros 52 dp del banner aunque la página está arriba del todo.
- **Causa (capa compartida, `LumenKit.kt:149-159`):**
  - el andamio calcula `scrolled` sumando los deltas de nested scroll, guardado con `remember(title)`;
  - un `scrollTo()` programático no envía nested scroll, así que el valor no se reinicia.
- **Dónde se dispara:** el `scrollTo(0)` nuevo del Rosario al cambiar de pestaña y en cada década.
- **Arreglo, en la capa compartida (coordinador):**
  - derivar la visibilidad de la barra de la posición real del banner: Catholic1Banner informa su borde inferior con `onGloballyPositioned` y la barra aparece cuando ese borde baja de `statusTop + BarRow`;
  - como mínimo, exponer `chrome.resetScrollEdge()` y llamarlo junto a cada `scrollTo(0)`.
- **Es real:** en uso normal pasa 5 veces por rosario.

## M · Medio

**M1. Al conservar el scroll, la tarjeta queda bajo la barra compacta.**
- `prayerStartPx` lleva el borde de la tarjeta a la parte superior del viewport, que es la y = 0 de la pantalla (borde a borde).
- Si el lector ya había bajado dentro de la tarjeta, al pulsar Siguiente el título «Ave María 2 de 10» y la guía quedan bajo la barra de estado más la barra compacta (unos 76 dp).
- **Arreglo:** usar `scrollTo(prayerStartPx - (statusBarHeight() + 52.dp + 8.dp).toPx())`. Comprobarlo en el teléfono.

**M2. El título de la barra compacta dice «Rosario» en Coronilla y en otras coronillas.**
- Sí es un bug, pero se arregla en la pantalla, no en la capa compartida: ya existe `AppInlineTitle()` (LumenExtras.kt:207).
- **Arreglo:** en la rama vertical, `AppInlineTitle(when { chaplet != null -> chaplet.title.get(lang); selectedTab == 1 -> "Coronilla"; else -> "Rosario" })`.

**M3. «Avance» y la fila «Paso N de M ›» abren la misma hoja de opciones.**
- Las dos llevan a `RosarySheet.OPTIONS`, y la regla es que cada destino aparezca una vez por pantalla.
- Además, «Avance» abre el mapa y las voces, así que la etiqueta no describe lo que hace.
- **Arreglo:**
  - quitar el `lumenPress` de la fila «Paso» y dejar su semántica de progreso;
  - renombrar «Avance» a «Opciones», con un icono.
- **Decisión del dueño:** no hay «Marcar», que sí pedía el brief. La justificación del REPORT es razonable: la sesión ya se guarda sola.

**M4. Accesibilidad (WCAG 2.5.3, «etiqueta en el nombre»).**
- La etiqueta visible no coincide con el nombre que lee TalkBack:

  | Visible | Nombre accesible |
  |---|---|
  | «Guía» | «Instrucciones» |
  | «Avance» | «Opciones del rosario» |
  | «Aa» | «Texto» |

- «Otras ▾» se lee con el triángulo. Antes tenía `contentDescription` «Otras».
- **Arreglo:**
  - que `contentDescription` contenga la etiqueta visible, por ejemplo «Guía, instrucciones» y «Aa, tamaño y fuente del texto»;
  - añadir `optionDescriptions` al Shared fix, o quitar el «▾» del texto con semántica.
- El estado de «Guía» solo se marca con el peso de la letra. Usar `Role.Switch` con `toggleableState`.

**M5. Jerarquía del pie de pantalla.**
- «Guía · Aa · Avance» va en subhead de 15 sp y color de marca. Eso es más fuerte que las etiquetas del transporte, en caption de 12 sp.
- El conjunto ocupa unos 135 dp más el inset; al 130 % es todavía más.
- **Arreglo:**
  - poner la barra de lectura en caption con un icono de 20 dp (libro, `TextFields`, `Tune`), en `textSecondary` y con 44 dp de alto;
  - mostrar la guía activa con el icono relleno, no con negrita.

**M6. De noche hay cuatro oros por vista (brief, punto 7).**
- Lo comprobé en `*_noche_*`: la cuenta actual, «V.», «R.» y «Siguiente».
- El §7 solo exige que el relleno sea único, y el brief pide un solo oro.
- **Decisión del dueño.** Mi propuesta: V./R. en `accent` (son texto) y la cuenta actual en `brand` marfil con anillo dorado, sin relleno.

**M7. Iconos M3 y M4 sin evidencia visual.**
- No hay capturas a 24 dp, y el REPORT lo admite.
- **Riesgos medidos en el vector:**
  - **Halo:** queda a unos 0,8 de la cabeza en el contorno y su hueco interior mide 1,35, así que puede leerse como un gorro. Su borde superior llega a y ≈ 0,98, fuera del margen de 2 dp.
  - **Libro (M4):** el relleno mide unas 16,8 × 12,8 unidades y el contorno 18,6 × 15,3. El icono encoge un 10 % al activarse en el dock.
- **Arreglo:**
  - en el libro relleno, usar el mismo trazado que el contorno con `fill` y trazo de 1,75;
  - en el halo, ry 1,8 y centro en y = 3,6, con la cabeza en y = 11;
  - capturar Leer (activo e inactivo) y Santos, de Día y de Noche.

## L · Bajo

- **L1.** El texto tras V. y tras R. no arranca a la misma altura (unos 3 dp), porque `HungVoice` (versión plana) usa el ancho propio de la marca. Dar a la marca un ancho fijo medido con «R.».
- **L2.** `measure.measure(measureSample…)` en PrayerBody se recalcula en cada recomposición, incluida la animación de color de las voces. Envolverlo en `remember(reading, density)`.
- **L3.** El crédito va en caption de 12 sp; el §7 pide footnote. «Ver el misterio» y «Sobre esta coronilla» van en `brand` sin ›, y de noche se leen como texto normal. Usar el estilo `link` con ›.
- **L4.** El selector de misterio lleva el chevron a la izquierda; debe ir a la derecha.
- **L5.** Las cuentas pendientes tienen un contraste de 1,2:1 de día y 1,6:1 de noche. Es lo que dice la especificación, pero no llega a 3:1 para objetos gráficos. Lo anoto para el dueño.
- **L6.** En Coronilla la tarjeta se titula «5 de 10» en title2, mientras el Rosario lleva el nombre de la oración y la cuenta a la derecha. Ya era así antes, pero ahora destaca más.
- **L7.** Catálogo:
  - título en `body` + SemiBold → usar el token `headline`;
  - filete manual de 0,5 dp dentro de AppListGroup;
  - «El Rosario del Espíritu Santo» aparece dos veces («Para hoy» y su grupo). Decisión del dueño.
- **L8.** El chevron de la fila «Paso» va en `brand`; el §5.3 pide `textSecondary`.
- **L9.** Hay una sangría rota en `LaunchedEffect(prayerKey)`. Además, `traversalIndex = 1f` hace que TalkBack lea la tira de cuentas la última, después del transporte.
- **L10.** El libro de 1,75 también cambia el botón de guía en horizontal, que está en pausa. Además, ese glifo es igual al de Leer, y el §6 pide un icono por concepto.
- **L11.** El recorte 16:9 de Siete Dolores corta la parte alta de la imagen. Para fuentes verticales, alinear el recorte arriba.
- **L12.** Faltan capturas de:
  - la apertura y el cierre (para ver la medalla en rombo);
  - el último paso, con Siguiente desactivado;
  - la guía apagada y la voz en reproducción;
  - 320 dp al 130 %;
  - PT/EN y los iconos.

## Veredicto por parte

| Parte | Veredicto |
|---|---|
| T-073 iconos | APROBADO CON CAMBIOS (M7) |
| Shared fix | APROBADO |
| Rosario y Coronilla (vertical) | **CAMBIOS**: H1, H2, M1–M5; M6 la decide el dueño |
| Otras coronillas | Catálogo APROBADO CON CAMBIOS (L7). El rezo hereda H1, H2, M1 y M2 |

**Lista corta antes de integrar Rosario:** H1 (con la decisión del dueño), H2 (arreglo compartido), M1, M2, M3 y M4. M5 y M7 en el mismo lote si es posible.