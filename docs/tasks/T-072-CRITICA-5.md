# Crítico · T-072, ronda 5 (`fork/ext/T-072b` @ 8890fbb; la punta 8660b73 solo añade capturas y arnés)

## Veredicto: **APROBADO CON CAMBIOS**
Quedan dos arreglos de una línea cada uno: (a) y (b), más el mismo fallo de (b) en Explorar. Lo demás de C1–C7 está bien.

## Lo que señalaste
**(a) Confirmado: C4 no recortó nada.**
- `HomeScreen.kt:427-428` aplica `.substringBefore(" · Domingo:")` a `core`, que es la celebración («Domingo I de Adviento»). Pero « · Domingo: día de la Eucaristía» está en `rule` (`:426`), así que el recorte no hace nada.
- Esa regla solo se genera en domingo (`CatholicDataRepository.kt:775`, `isHolyDayOfObligation = date.isSunday`). Es la única regla que no es de ayuno ni de abstinencia.
- Arreglo exacto en `:426-428`:
  ```kotlin
  val rule = liturgicalDay.fastingRule?.get(currentLanguage)?.trim()
      ?.takeIf { it.isNotBlank() && liturgicalDay.isFastOrAbstinence }
  val core = if (ferial && weekLabel != null) weekLabel else celebration
  ```
- Así queda «Domingo I de Adviento» y cabe en una línea.
- La línea truncada a 100 % viene de `AppSeasonCard`, con `maxLines = appMaxLines(1)` (`LumenComponents.kt:853`). Es un archivo compartido y Hermes no lo tocó: «dos líneas» solo ocurre con texto grande. Con el arreglo, el truncado solo queda en días de ayuno largos. Si se quiere `appMaxLines(2)`, lo decide el coordinador porque es una pieza compartida.

**(b) Confirmado: hay doble margen.**
- `HomeScreen.kt:439` hace `AppListGroup(Modifier.padding(horizontal = gutter)…)`, pero `LumenKit.ListGroup` ya aplica `padding(horizontal = gutter)` (`LumenKit.kt:910`). La fila queda 16 dp más adentro por cada lado que la tarjeta del tiempo (`:436`, `AppSeasonCard` no se pone margen propio).
- Arreglo: `AppListGroup(Modifier.testTag("daily_mass_card"))`.
- **El mismo fallo** está en `MoreScreen.kt:294`: `Box(Modifier.padding(horizontal = design.spacing.gutter)…)` alrededor de `AppListGroup` en «Primeros pasos». No se ve en tu captura porque solo aparece con el recorrido completado. Arreglo: quitar ese `padding` del `Box`.

## C1–C8
| | Estado |
|---|---|
| C1 tests de Santos | ✅ El atrás del sistema va por `onBackPressedDispatcher` y `SaintsLandscapeL5Test` pasa a `createAndroidComposeRule`. Detalle: `TabletLayoutTest` perdió `saints_screen.assertDoesNotExist()` *antes* del atrás; conviene conservarlo. |
| C2 ranuras | ✅ BEGINNER, PATH, TEMPTATIONS, PRAYERS y MASS. ⚠️ El REPORT dice «retirados imports muertos» y **no es así**: quedan 12 iconos y `heading` en `MoreScreen`, 4 en `SearchScreen`, 8 en `HomeScreen` y en `MyPathScreen` `clickable`, `heading`, `AppProgressRing`, `LocalAppTextStyles` y `AppCard` duplicado. Es menor, pero el REPORT tiene que decir la verdad. |
| C3 | ✅ «Sacramento» en el test y un solo tag en la fila. |
| C4 | ❌ (a) y (b). Lo demás bien: el encabezado «Hoy en la Iglesia» y el cáliz se ven en la captura, y el `subtitle` es `null` cuando no hay Evangelio. |
| C5 | ✅ Marca `completed` explícita, que se pone al llegar al último paso con «Paso siguiente». Sigue sin marcarse si alguien toca directamente el chip del último paso. Es menor. |
| C6 | ✅ El horizontal tiene el mismo orden y los mismos grupos. |
| C7 | ✅ Sin imagen duplicada en horizontal y panel doble, la novena sin «%» y `AppTextButton`. Es una pieza compartida nueva, pequeña y razonable; que el coordinador la apruebe como cambio compartido. |
| C8 capturas | 🟡 Parcial. Inicio, Mi camino, Explorar y Búsqueda en Día y Noche están limpias, salvo (a) y (b): banner, «¡Bienvenido!», cuatro accesos que llenan su celda, oro con texto navy y opacidad. Búsqueda solo muestra el estado vacío, así que los iconos por tipo no se pueden verificar. Faltan la ficha de santo (N5), Confesión › diálogo y la prueba del glifo sobre «Domingo» en el teléfono. |

## Notas (no bloquean)
- **Mi camino › Secciones:** «Mis marcadores» (T-076) va **la primera** y es la única fila sin subtítulo, en Día y en Noche. Codex debe moverla al final en T-076b.
- **Explorar de Noche:** la fila «Buscar» no muestra el pozo del icono, aunque en Día sí y en Mi camino de Noche también. Fuera de alcance; anotarlo para la capa compartida.
