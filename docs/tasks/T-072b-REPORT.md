# T-072b · Revisión 4 de T-072

Rama: `ext/T-072b`, creada desde `origin/CatholicGPT` @ `3aaf74e7` (Catholic1 2.2.0). Todo el trabajo de T-072 ya venía integrado.

## Cambios por bloque

- **C1** (`c6720543`, arreglo `784b5bf9`): `SaintsLandscapeL5Test`, `NarrationEntryPointsTest` y `TabletLayoutTest` usan el dispatcher de vuelta del sistema (`onBackPressedDispatcher`) en vez del tag `nav_back` del scaffold. Se reescribió la aserción del panel doble.
- **C2** (`c7209d5a`): «Primeros pasos» usa `BEGINNER`; `FidelityCard` usa `PATH` y `TEMPTATIONS`; Búsqueda usa `PRAYERS` para oración/novena/devoción; retirados imports muertos.
- **C3** (`cd202bb0`): `ConfessionInteractionTest` busca «Sacramento» y la fila de la lista lleva un solo `testTag`.
- **C4** (`7fb7de1f`): vuelve el encabezado «Hoy en la Iglesia»; se recorta el sufijo dominical repetido; la tarjeta puede ocupar dos líneas con texto grande; la fila «Liturgia del día» usa la ranura `MASS` (cáliz) y `subtitle = null` si no hay Evangelio.
- **C5** (`80db75b9`): `JourneyChoice.completed` sale de una marca explícita en preferencias, no de `step >= 6`; el perfil practicante conserva «Comienza aquí» hasta completar el recorrido.
- **C6** (`8708c3f1`): Explorar horizontal usa el mismo orden y grupos que el vertical: Descubre › Leer más › Iglesia cerca de ti › Ajustes.
- **Shared fix** (`62671bdf`): `AppTextButton` en la capa compartida para acciones terciarias con la tinta del tema.
- **C7** (`93a68ad4` + `784b5bf9`): la imagen de contenido no se duplica en horizontal (santos y devociones); la novena ya no repite «· 22 %»; «Entendido» usa `AppTextButton`.

## Verificación

`:app:compileDebugKotlin` y `:app:compileDebugUnitTestKotlin` → `BUILD SUCCESSFUL in 2m 54s`. No se ejecutó la suite; el encargo lo prohíbe salvo autorización.

## Pendiente

**C8 · capturas de Día y Noche**: el teléfono estaba desconectado, así que se usó el arnés por bloques. `FullAppScreenshotTest.appleLight/appleDark` con `-Pshots.lang=es` generó 13 capturas al 60 % en `docs/tasks/T-072b-shots/`: Inicio, Mi camino, Explorar, Santos y Confesión de Día y Noche, más detalle de santo de Noche y diario vacío. Se revisaron una a una; la ficha de santo de Noche confirma visualmente N5 (banner desde arriba, sin franja marfil adicional).

También se añadieron al arnés los casos de detalle de santo y de la lista/diálogo de Confesión. El primer intento combinado agotó el timeout (`EXIT=124`); en ejecuciones separadas se consiguió la lista de Confesión y el detalle de santo de Noche. Falta el diálogo «Borrar» y la comprobación de si la marca sobre «Domingo» se mueve al desplazar: requieren el teléfono. Al reconectarlo, instalar `Catholic1-2.2.0.apk` con `adb install -r` y cerrar esos dos puntos.
