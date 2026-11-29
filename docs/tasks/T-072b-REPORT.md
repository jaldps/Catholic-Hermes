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

**C8 · capturas de Día y Noche**: Inicio arriba, Mi camino, ficha de santo (N5), Confesión (Mi lista › Terminar y borrar › diálogo) y Explorar de Noche. El teléfono estaba desconectado. Se intentó el arnés con `FullAppScreenshotTest.appleLight/appleDark`, `-Pshots.only=home,my_path,saints,confession,more -Pshots.details=true -Pshots.lang=es`; terminó por timeout (`EXIT=124`) después de 25 min sin escribir capturas. Al reconectar el móvil: instalar `Catholic1-2.2.0.apk` con `adb install -r` y capturar; comprobar además si la marca sobre «Domingo» se mueve con el texto al desplazar.
