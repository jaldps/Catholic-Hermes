# T-074 · Crítica, ronda 2 (limitada)

Rama `origin/ext/T-074-coord` @ `6c479dd`, 11 commits sobre `7e1b6e5`. Solo lectura: revisé el diff de `app` (1 230 líneas) y las 44 capturas. No ejecuté Gradle ni tests.

## Veredicto: **APROBADO CON CAMBIOS (menores)**

Ya se puede integrar: no queda nada H ni M abierto. Lo que sigue son 6 retoques L. Conviene hacerlos antes de la versión y ninguno bloquea.

## M1–M9 de la ronda 1

| Punto | Estado | Evidencia |
|---|---|---|
| **M1** Salto a un versículo | **Cerrado** | `BibleScreen.kt` usa `top + 72.dp` y avisa al andamiaje (`dispatchPostScroll(-1e6)`) para que muestre la barra compacta. El Catecismo hace lo mismo. En la captura `lector-capitulo/{dia,noche}-salto-jn-1-14.png`, el versículo 14 queda entero bajo la barra compacta. |
| **M2** Citas del Catecismo | **Cerrado** | `appendCitation` y `LinkAnnotation` en los párrafos y en «Escritura clave». `MainApp` y Leer pasan `onOpenBible`. El texto no cambia: `m.value` es exactamente «(» + grupo + «)» y se vuelve a unir con «;». Los enlaces van en `accent` y subrayados, así que no dependen solo del color (`catecismo/dia-lector*.png`). |
| **M3** Navegación paralela | **Cerrado** | Las pestañas usan constantes con nombre (`LeerPlansTab`, `LeerCatechismTab`). Plan → Catecismo se queda en Leer, y Atrás vuelve al plan (`catechismFromPlans`). Una cita abierta desde el Catecismo de Leer vuelve al Catecismo (`returnToCatechism`). |
| **M4** Lección en horizontal | **Cerrado en el código** | `ScriptureStudyScreen.kt`: con `appIsLandscapePhone()`, el título va en línea y no hay banner. Falta captura (L4). |
| **M5** Destino de Misa duplicado | **Cerrado** (decisión del dueño) | La fila desaparece; el segmento es la única entrada (`leer/dia.png`). |
| **M6** Barra de lectura | **Cerrado** | `AppReadingBar` es común: Escuchar en oro solo donde hay narración, «Aa» y un hueco para Marcar (T-076). La usan la Biblia y el Catecismo. El velo del lienzo tapa el texto bajo la barra, lo que cierra también L14. |
| **M7** Capa compartida | **Cerrado**, con un resto (L3) | `AppSearchBar` acepta `clearLabel` y `clearTag`; el Catecismo usa `AppSearchBar` y conserva `search_clear_button`. Existe el slot `MASS` con un cáliz. |
| **M8** Capturas | **Casi cerrado** | Las preferencias se reinician en cada método: Día y Noche salen del mismo estado y `dia-plan` ya no es igual a `dia-plan-en-curso` (los md5 son distintos). Hay detalles nuevos: tras leer, salto, continuar, día leído y glifo. Faltan el horizontal, EN/PT/130 % y `VerseSheet` (L4). |
| **M9** Anillo del plan | **Cerrado** | Muestra «0 leídos» y «1 leído», o «read» en inglés (`planes/*-plan-en-curso.png`, `*-dia-leido.png`). |

## Capa compartida nueva

**`AppReadingBar`** (`AppComponents.kt`). Es correcta:
- un solo oro, `onAction` sobre `action`;
- objetivos táctiles de 48 dp, con rol de botón (`lumenPress`) y etiqueta;
- se apila con texto grande o por debajo de 320 dp;
- sombra P3 de día y ninguna de noche;
- el velo va antes del `modifier`, así que tapa también el margen inferior.

Detalle menor: `listenLabel` y `pauseLabel` valen `""` por defecto. Si alguien pasa `onListen` sin ellas, el botón queda mudo para TalkBack (L5).

**`AppSearchBar`.** Está bien en Biblia y Catecismo («Borrar», «Clear», «Limpar»). Pero el valor por defecto sigue siendo «Clear», y otras 6 llamadas no pasan `clearLabel`, así que en ES y PT siguen diciendo «Clear» (L3): `DevotionsExplorer`, `DoctrineQuestions`, `ParishFinder`, `PrayersAndNovenas` (×2) y `SearchScreen`.

**Slot `MASS`, el cáliz.** Lo juzgué en `glifos/caliz.png` y dentro de la tarjeta «Misa de hoy».
- Se lee como **copa o cáliz**, no como reloj de arena: el cuenco es curvo (en U) y el tallo lleva nudo.
- A 24 dp, en contorno, queda un **riesgo leve de reloj de arena o trofeo**. Borde plano arriba, base plana abajo, una cintura corta, y la base (10 de ancho) es *más estrecha* que la copa (13).
- **Arreglo propuesto (L1):**
  1. Base más ancha y baja: de x 5 a 19, una cúpula de unos 1,8 de alto, cerrada en y 20,5.
  2. Tallo algo más largo: copa hasta y ≈ 10,5 y base desde ≈ 18,7.
- Así la base supera a la copa y desaparece la simetría del reloj.

## `ccc_breadcrumb` duplicado

**No pueden existir dos nodos a la vez en el árbol semántico.**
- La ruta fijada solo se compone con `pinned = firstVisibleItemIndex > 0` (`CatechismScreen.kt:1905/1950`). Es decir, cuando el elemento 0, que lleva la ruta del encabezado, ya está fuera de la ventana y la lista lo ha desechado.
- Cuando el elemento 0 se precompone por anticipado (al desplazarse hacia arriba desde el 1), ni se coloca ni está activo, y Compose lo excluye de los buscadores y de TalkBack.
- El cambio de `pinned` y el del layout ocurren en el mismo fotograma.
- **Riesgo bajo.** Si el dueño lo permite, basta con ejecutar solo `CatechismIndexTest` (`--tests`), no la suite.

## Tags

Diff `origin/CatholicGPT..6c479dd`, comparando lo quitado con lo añadido. Solo cuatro aparecen como «perdidos»:
- `bible_reader_listen` y `bible_reader_text_button` siguen vivos como `listenTag` y `textTag` (`BibleScreen.kt:1744/1749`);
- `catechism_appearance_button` sigue como `textTag` (`CatechismScreen.kt:1980`);
- `search_clear_button` sigue como `clearTag` (`CatechismScreen.kt:1025`).

Los cuatro aplican `testTag` dentro de `AppReadingBar` o `AppSearchBar`.

No se pierde ningún literal respecto de la base. `bible_mass_entry`, nacido en la ronda 1, se va con la fila por decisión del dueño, y ningún test lo usa.

## Regresiones y retoques nuevos (todos L)

1. **Cáliz** algo ambiguo a 24 dp en contorno. El arreglo está arriba.
2. **Rango dentro de la hoja de la lección.** Arriba pone «14–17» (`rangeDash`), pero dentro de la hoja sigue «2 Timoteo 3, 14-17» (`cursos/dia-leccion.png`): dos grafías en la misma vista. Aplicar `rangeDash` también a la cita de la hoja.
3. **`AppSearchBar` en otras pantallas.** Dejar el valor por defecto sin idioma, o hacer `clearLabel` obligatorio, y pasarlo en las 6 llamadas restantes (lotes T-071 y T-072). Si no, el «Clear» en inglés sigue en ES y PT.
4. **Capturas.**
   - `catecismo/*-continuar.png` sale desplazada por programa: se ven el botón de volver flotando sobre la tarjeta y la barra compacta ausente. En uso real no pasa, pero la captura engaña; mejor llegar con un deslizamiento.
   - Faltan el horizontal de la lección (M4), `VerseSheet` y EN/PT/130 %.
   - La tarjeta destacada «Plan en curso» de la lista ya no aparece en ninguna captura: ahora ambas listas están sin empezar.
5. **`AppReadingBar` con etiquetas vacías por defecto.** Exigir `listenLabel` y `pauseLabel` cuando hay `onListen`, por ejemplo con un `require` o con parámetros sin valor por defecto.
6. **Pulido visual.**
   - **Día ya leído:** «Leído» aparece 6 veces (subtítulo del día, 4 filas y «Leído · Deshacer»). El ✓ más «Leído» en las filas bastaría si el subtítulo del día sale cuando todo está leído.
   - **Tarjeta «Misa de hoy»:** suma un pozo con el cáliz a la imagen de la Última Cena. Son dos marcas para lo mismo; si se quiere menos ruido, el cáliz puede quitarse de la tarjeta y reservarse para una futura entrada sin imagen.
   - **`SaveableStateProvider("bible_catechism:<§>")`:** crea una entrada nueva por cada párrafo abierto desde un plan y nunca la borra. Usar una clave fija o `removeState` al salir.

## Lista corta

Se integra ya. Antes de la versión: L1 (cáliz), L2 (guion), L3 (etiqueta de borrar en las demás pantallas, a coordinar con T-071 y T-072) y L4 (capturas).
