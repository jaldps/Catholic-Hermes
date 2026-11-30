# T-072 · Revisión 1 (crítico independiente y coordinador, 28-nov)

**Veredicto: CAMBIOS.** No se integra todavía.

Revisado: `ext/T-072` @ `de79ca5`, 6 commits sobre `7f4b78c`, con las 40 capturas y el REPORT.

El trabajo va en buena dirección: el orden de Inicio, la Búsqueda con pozos de icono y Confesión con diálogo de confirmación. Pero hay cinco defectos que bloquean.

## 0. Urgente: capturas con datos personales

`docs/tasks/T-072-shots/details/orden/orden-detalle-dia.png` y `orden-detalle-dia-2.png` muestran el **escritorio y el cajón de apps del teléfono del dueño** (apps bancarias, mensajería).

1. **Reescribe el commit `de79ca5`** sin esos dos PNG: `git rebase -i` o `git commit --amend` en el último commit, y después `git push --force-with-lease` a tu rama `ext/T-072`. Así no quedan en el historial del fork.
2. Antes de cada captura, comprueba que la app está en primer plano en la pantalla correcta. Si aparece una burbuja de otra app, ciérrala.

## Bloqueos (H)

### H1. Explorar en vertical deja destinos sin acceso

`MoreScreen.kt:251-285` ya no pinta `churchToday`, `innerLife` ni `leftovers`, aunque los sigue calculando.

| Destino | Estado |
|---|---|
| Parroquias (`nav_parishes`) | Solo desde un paso de Primeros pasos |
| Noticias de la Iglesia (`nav_churches_news`) | **Sin acceso** |
| Catálogo de Planes de lectura (`nav_plans`) | Sin acceso, salvo un plan ya empezado |
| `preferences_recovery_settings` | No está en `SettingsTags` |
| Calendario y santuarios (`nav_pilgrimage`) | Escondido |

La regla de AGENTS.md: se puede quitar lo redundante, pero **ningún destino puede quedar sin acceso**.

**Arreglo:**
1. Después de «Descubre», un grupo de filas **«Iglesia cerca de ti»** con Parroquias, Calendario y santuarios, y Noticias.
2. Un grupo **«Leer más»** con Planes de lectura y Cursos bíblicos (`nav_plans`, `nav_scripture_study`).
3. `preferences_recovery_settings` en `SettingsTags`.
4. Corregir el KDoc («nothing is ever dropped»).

### H2. La semana litúrgica de Inicio está mal

`HomeScreen.kt:470-472` busca el número con una regex y escribe siempre «Tiempo Ordinario» / «Tempo Comum».

- **Desde el lunes 30-nov (Adviento)**, en portugués saldrá «Semana 1 do Tempo Comum». Lo mismo pasará en Cuaresma y Pascua.
- Cuando la regex encaja, **se pierde la regla de ayuno**, como la abstinencia de los viernes de Cuaresma.
- **En español e inglés** el formato no encaja nunca, así que el brief no se cumple.
- La tarjeta repite el tiempo: «Tempo Comum» y debajo «Semana 34 do Tempo Comum».

**Arreglo:** construir el texto **con los datos del calendario**, sin regex:
- en los días feriales, «Semana XXXIV» / «Week 34» / «34.ª Semana»;
- en las fiestas, el título de la celebración;
- en los dos casos, « · » más la regla de ayuno si la hay.

### H3. Se perdieron etiquetas de test estables (AGENTS.md: se conservan)

- **Desaparecen:**
  - `home_gate_*`;
  - `nav_plans`, `nav_saints`, `nav_scripture_study`, `nav_parishes` y `nav_churches_news`; los `nav_*` vuelven con H1;
  - `my_path_today` en vertical.
- **Cambian de nombre:** `saint_image_credit`, `devotion_image_credit` y `order_emblem_credit`. Vuelve a ponerles su nombre antiguo, en el nodo nuevo.
- **Cambia de destino:** `home_open_temptations` ahora abre Hábitos. O vuelve a abrir Tentaciones, o se quita junto con su fila; nunca un tag con otro destino.
- **Mal colocado:** `home_fidelity_open_habits` está en un `Box` que no se puede pulsar. Ponlo en la propia fila.

Antes de entregar, haz `git diff 7f4b78c -- app | grep -E '^-.*testTag|^-.*tag = '` y justifica cada línea que quede.

### H4. Capturas que no muestran lo que dicen

- Las dos de `orden-detalle-dia*` están en el punto 0.
- `devocion-detalle-dia.png` y `-dia-2.png` son el mismo archivo y muestran Explorar › Ajustes.
- Las del santo de día no enseñan la imagen 4:5.
- **Falta** la secuencia de Confesión: lista › «Terminar y borrar» › diálogo.

Vuelve a capturar y míralas antes de subirlas.

### H5. La tarjeta «Hoy en mi camino» va de borde a borde

`MyPathScreen.kt:204`: le falta `.padding(horizontal = design.spacing.gutter)`.

## Antes de publicar (M)

- **M1. «Comienza aquí»** sale dos veces, en Inicio y en Explorar, y nunca desaparece.
  - Quítalo de Explorar.
  - En Inicio, ocúltalo cuando se completen los pasos. Si `BeginnerJourneyStore` no tiene el dato de completado, pídelo en el REPORT.
  - Un solo texto: «Comienza aquí».
- **M2.** «Elige tu ritmo» y «Ahora no» usan `TextButton` de Material directamente (`HomeScreen.kt:460-461`). Usa el botón de texto del kit.
  - La parte compartida, que `colorScheme.primary` salía verde litúrgico, ya la corrige el coordinador.
- **M5. Mi camino:**
  - «Hábitos» aparece dos veces: haz clicable la tarjeta entera, sin la fila repetida;
  - el plural sale mal («1 días seguidos»);
  - el hueco antes de «Secciones» está duplicado (:234 + :257);
  - se perdieron los planes en curso y el «· N %» de las novenas: vuelven todos los planes y dos novenas con su porcentaje.
- **M6. Iconos fuera de §6 (uno por concepto):**
  - Descubre: 5 mosaicos con el mismo icono `HistoryEdu`;
  - Inicio: Novenas lleva el libro de Leer, y Confesión y «Abrir Mi camino» comparten `Spa`;
  - Mi camino: Hábitos y Tentaciones comparten el escudo, y Diario lleva el libro de Leer;
  - Confesión tiene un icono distinto en Inicio y en Mi camino;
  - Búsqueda (`SearchScreen.kt:272-278`): el Catecismo lleva el icono de la Biblia y los Planes el del Catecismo.
  - Aplica la tabla de §6.
- **M7. Fichas de santo, devoción y orden:**
  - en la orden, el emblema sale dos veces (placa pequeña y 200 dp en una tarjeta 4:5 casi vacía): en las órdenes, sin tarjeta 4:5;
  - un solo modo de presentar la imagen de contenido, alineada arriba (la cabeza de la Guadalupe toca el borde);
  - **el crédito vuelve a ser clicable**, porque CC BY exige el enlace;
  - «Public domain» se traduce: «Dominio público» / «Domínio público».
- **M8. Ficha de santo:**
  - hay dos «volver»: quita «Todos los santos» si repite la flecha del banner;
  - de noche hay una franja opaca de unos 165 px sobre el banner (`santo-detalle-noche.png`): comprueba que no haya una cabecera doble.
- **M9. Confesión:**
  - el selector de secciones se corta al 130 % («O sacramer»);
  - «Entendido» y «Elegir perfil» son dos botones de contorno iguales seguidos: el primero pasa a botón de texto;
  - el aviso de privacidad debe usar los wrappers.

## Decisiones del dueño (28-nov)

- **M3.**
  - «Oración del momento» se queda como la hiciste: **la oración de la hora y la siguiente**.
  - Lo que sí cambia es el orden de §7: la «Liturgia del día» pasa a ser una **fila dentro de «Hoy en la Iglesia»**, no una tarjeta grande después de «Mis prácticas».
- **M4.** La búsqueda va **solo con la lupa del banner**. Quita la fila `home_search_row` y, si algún test la usa, apúntalo a la lupa.

## Para la capa compartida (no es tuyo)

Lo resuelven el coordinador o Chaty en T-073:
- el velo bajo la barra de estado (M10);
- el banner de detalle igual en todas partes (M12);
- el botón destructivo;
- `AppCard(featured = true)`.

## Pulido (L)

- **REPORT:**
  - quita el token «默认值»;
  - describe lo que hay de verdad en el código, por ejemplo que la fila dice «Hábitos»;
  - no pongas «sin defectos» sin el crítico.
- **Explorar:**
  - los valores de Apariencia, «Día / Noche / Sistema»;
  - las filas en SemiBold, como en Inicio;
  - quita `height = 232.dp`.
- **Confesión:** el diálogo de borrado añade «No se puede deshacer.».
- **Ficha de santo:** TalkBack lee dos veces el nombre del santo.
- **Mi camino:** el anillo, 72 dp con la cifra en `title1` (§5.9).
- **Inicio:** quita los parámetros sin usar de `FidelityCard` y los imports muertos (:33-45).

## Entrega

En la misma rama `ext/T-072`:
1. primero, el punto 0 (push forzado);
2. después, un commit por bloque: H1+H3, H2, H5+M5, M1+M2, M6, M7+M8, M9.

Capturas nuevas al 60 % y REPORT actualizado. El crítico revisa otra vez **solo** estos puntos.

---

# Revisión 2 (crítico y coordinador, 28-nov · `ext/T-072` @ `3a42a35`)

**Veredicto: CAMBIOS, acotados.** El detalle está en [`T-072-CRITICA-2.md`](T-072-CRITICA-2.md).

**Bien resuelto:** H1, H2, H5, M1, M5 y la limpieza de H4. Las capturas personales ya no están en ninguna versión de la rama. El merge sobre `CatholicGPT` compila.

**Para integrar** (un commit por punto):
1. **N1 · Accesos rápidos de Inicio rotos** (regresión de `f8f953a`).
   - Cada mosaico debe llenar su celda: quita el `Box` o pásale el modifier `m` a `AppCategoryTile`.
   - Quita los tags inventados `home_gate_saints`, `home_gate_novenas` y `home_gate_confession`; solo `home_gate_catechism` existía.
2. **N2 · Primeros pasos queda sin acceso.**
   - Cuando Inicio ya no muestra «Comienza aquí» (paso ≥ 6 o el perfil practicante), Explorar muestra una **fila** «Primeros pasos», sin oro, con el tag `nav_beginner`. Es §7, Explorar 3.
   - El contenedor conserva `explore_start_here`.
3. **M3 (decidido desde la revisión 1):** la Liturgia del día pasa a **fila dentro de «Hoy en la Iglesia»**. `daily_mass_card` deja de ser una tarjeta grande después de «Mis prácticas».
4. **M4 (decidido):** quita la fila `home_search_row`. La búsqueda queda **solo en la lupa del banner**.
5. **N3 · Tags.**
   - `my_path_today_habits` va en la tarjeta: un solo `testTag` por nodo; usa `AppCard(onClick)` en vez de `clickable`.
   - `saint_detail_back`: la flecha del banner vuelve a la lista de santos, y el tag va ahí.
   - Anota en el REPORT que se retiran `home_gate_spiritual` y `home_gate_trivia`.
6. **N5 · Cabecera doble en la ficha de santo** (franja marfil de unos 200 px y banner aplastado, también de Día), en `SaintsScreen`.
7. **Capturas que faltan:**
   - la secuencia de Confesión: Mi lista › Terminar y borrar › diálogo;
   - la parte alta de Explorar de Noche.

**En el mismo ciclo, antes de publicar:**
- **N4 · Iconos**, con la tabla de §6 en la mano:
  - Santos ≠ Historia;
  - Confesión sin la vela de Orar;
  - Cursos y Planes, cada uno con su icono;
  - Parroquias con `location_on` y Calendario con `calendar_month`;
  - el mismo icono para el Catecismo en Inicio y en Explorar;
  - «María y Jesús» en contorno.
  - Además, Santos y Confesión no encajan en «Leer más»: muévelos a un grupo que tenga sentido o quítalos si ya están en Inicio y en Mi camino.
- **N6.** Una sola forma de mostrar la imagen en las fichas: a sangre y alineada arriba, como en la devoción.
- **N7.** Confesión: «Terminar y borrar» con `AppSecondaryButton`, nunca `material3.Button` con `Color.White`. El diálogo ya marca en rojo; el botón destructivo del kit llegará con T-073. Alinea «Entendido» con el texto.
- **L:**
  - la semana en inglés: «fifteenth» con espacio y «thirtieth»;
  - el domingo en español repite el tiempo;
  - `seasonDetail` sin uso;
  - «Mis prácticas» al 130 %;
  - el REPORT: quita «默认值» y corrige lo de «Catecismo/escudo».

**No es tuyo:** el cursor verde de Búsqueda. El coordinador ya lo corrigió en `CatholicGPT` (`colorScheme.primary` de Catholic1). Haz `git merge origin/CatholicGPT` antes de capturar y desaparece.

---

# Revisión 3 (crítico, 29-nov · `ext/T-072` @ `3574a86`, sobre la base con T-073)

**Veredicto: CAMBIOS, acotados.** El detalle está en [`T-072-CRITICA-3.md`](T-072-CRITICA-3.md).

**Bien resuelto:**
- N1: los mosaicos y los tags;
- N2: «Primeros pasos» en Explorar;
- M3: la Liturgia como fila;
- M4: solo la lupa;
- T-073 respetado en casi todo (tarjeta destacada, cabeceras y Ajustes con Licencias).

**Falta (en este orden):**
1. **A1 (H).** En la ficha de santo, el crédito se pinta **encima** de la imagen, porque está dentro del `Box`. Sácalo del `Box`, como en la devoción.
2. **A2.** Tus iconos sueltos pisan los de T-073: borra los `when` y `copy(icon = …)` y usa `AppIcons.pair(slot)` en Inicio, Explorar y Búsqueda. Cada concepto lleva su ranura:
   - el Catecismo, la del Catecismo, no la de Leer;
   - Santos, el halo;
   - Doctrina y Cursos, cada uno la suya;
   - Planes y Calendario, cada uno la suya;
   - Primeros pasos, sin el rosario.
3. **A3.** En Inicio volvió a faltar el **día litúrgico**: la tarjeta del tiempo con el punto de color y el acceso al calendario. Vuelve a poner la tarjeta del tiempo y, debajo, la fila de la Liturgia con la cita del Evangelio. Borra la descarga de Vatican News que ya no se usa y las variables muertas.
4. **A4.** El orden de Explorar: Descubre › **Leer más** › Iglesia cerca de ti › Ajustes. El coordinador funde los dos grupos «Ajustes».
5. **A5.** Mi camino tiene clics anidados. Vuelve a la estructura de T-073, con `my_path_today_habits` en la fila de Hábitos.
6. **A6.** `saint_detail_back` va **en la flecha** de volver, no en el marco de la cabecera.
7. **A7.** En inglés, la semana 30 sale «Week 21»: corrige el índice de «thirtieth».
8. **A8.** «Terminar y borrar» con `destructive = true`.
9. **N5.** La cabecera doble del santo sigue sin atender.
10. **A9.** Capturas, cuando tengas el teléfono:
    - Confesión: Mi lista › Terminar y borrar › diálogo;
    - Explorar de Noche;
    - Inicio, Mi camino y el santo.
11. **REPORT:**
    - quita «默认值»;
    - lista los tests que habrá que actualizar: `nav_saints`, `nav_confession`, `read_mass_full_button`, `daily_missal_error`, `liturgical_calendar_widget`, `daily_mass_card` y `saint_detail_back`.

---

# Revisión 4 (crítico, 29-nov · `ext/T-072` @ `c3023d9`)

**APROBADO CON CAMBIOS. INTEGRADO en `CatholicGPT`** (Catholic1 2.2.0).

- **Resueltos:** A1, A3, A4 en vertical, A5, A7, A8 y el REPORT. No revierte nada de T-073 ni de T-074.
- **Pendiente:** el visto bueno visual. Faltan las capturas de esta ronda.

**Para Hermes:**
1. **C1 (tests):** quitaste `saint_detail_back`. `SaintsLandscapeL5Test` y `NarrationEntryPointsTest` componen `SaintsScreen` sin scaffold, y ahí no hay `nav_back`. `TabletLayoutTest` también falla.
   - Arregla esos tests: el «atrás» del sistema con `pressBack` o el dispatcher, y reescribe la aserción del panel doble.
   - Ponlos en la lista del REPORT.
   - No ejecutes la suite, solo esas clases si el dueño lo permite.
2. **C2, ranuras de iconos:**
   - «Primeros pasos» con la ranura `BEGINNER`; hoy sale sin icono en vertical;
   - en `FidelityCard`, `PATH` y `TEMPTATIONS` en lugar de `Route` y `Shield`;
   - en Búsqueda, `PRAYERS` para oración, novena y devoción;
   - quita los imports muertos.
3. **C3:** `ConfessionInteractionTest:140` busca «El sacramento», pero ahora es «Sacramento». Además, `AppCheckRow` lleva dos `testTag` en el mismo nodo: vuelve a como estaba.
4. **C4, Inicio:**
   - devuelve el encabezado **«Hoy en la Iglesia»** (§7, punto 5);
   - en domingo no repitas «Domingo: día de la Eucaristía» tras el nombre del domingo;
   - deja que la tarjeta use dos líneas;
   - la fila «Liturgia del día» con la ranura **`MASS`** (el cáliz) y `subtitle = null` si no hay Evangelio.
5. **C5:** «Comienza aquí» se oculta solo con una **marca explícita de completado**, no con `step >= 6`. El perfil practicante no debe perderlo sin haber empezado.
6. **C6:** Explorar en horizontal con el mismo orden y los mismos grupos que en vertical.
7. **C7:**
   - la imagen doble del santo y de la devoción en horizontal;
   - quita el « · 22 %» redundante de la novena;
   - «Entendido» con el botón de texto del kit.
8. **C8, capturas** de Día y de Noche, cuando tengas el teléfono:
   - Inicio arriba;
   - Mi camino;
   - la ficha de santo (para N5);
   - Confesión: Mi lista › Terminar y borrar › diálogo;
   - Explorar de Noche.
   
   Si no tienes el teléfono, usa el arnés.

**Glifo sobre «Domingo»** (captura del dueño): en el código no hay nada que dibuje sobre ese texto, y los datos y las fuentes están limpios. Al hacer la captura C8, comprueba si la marca se mueve con el texto al desplazar. Si no se mueve, no es de la app.

---

# Revisión 5 (crítico, 30-nov · `ext/T-072b` @ `8890fbb`)

**APROBADO CON CAMBIOS. INTEGRADO en `CatholicGPT`** (Catholic1 2.3.1). Las capturas C8 las sacó el coordinador con el arnés: Inicio, Mi camino, Explorar y Búsqueda, de Día y de Noche.

- **C1, C3, C5, C6 y C7: resueltos.** C2, las ranuras, también; el REPORT dice que se retiraron los imports muertos, pero no es cierto (ver abajo).
- **Lo corrigió el coordinador al integrar:**
  - **C4a:** en Inicio, la regla dominical («Domingo: día de la Eucaristía») ya no se une al nombre del domingo. Solo se añaden reglas de ayuno o abstinencia. Ahora dice «Domingo I de Adviento».
  - **C4b:** «Liturgia del día» y la fila «Primeros pasos» de Explorar tenían doble margen (el grupo ya aplica el margen lateral). Se quitó el margen extra.

**Para Hermes (no urgente):**
- Imports muertos que siguen:
  - 12 iconos y `heading` en `MoreScreen`;
  - 4 en `SearchScreen`;
  - 8 en `HomeScreen`;
  - en `MyPathScreen`: `clickable`, `heading`, `AppProgressRing`, `LocalAppTextStyles` y `AppCard` duplicado.
- Corrige el REPORT.
- `TabletLayoutTest`: vuelve a poner `saints_screen.assertDoesNotExist()` antes del atrás.
- **C5:** marcar también como completado al tocar el chip del último paso.
- **C8 en el teléfono**, cuando se reconecte:
  - la ficha de santo (N5);
  - Confesión › diálogo;
  - Búsqueda con resultados;
  - si la marca sobre «Domingo» se mueve con el texto.
