# Encargo para Codex · Botón «Terminar novena» (mejora 3)

Repositorio `jaldps/Catholic-Hermes`. Crea una rama nueva desde `CatholicGPT` (por ejemplo `codex/terminar-novena`)
y abre un pull request en borrador hacia `CatholicGPT`. **No fusiones, no cambies la versión y no publiques nada.**
Lee antes `AGENTS.md`: no ejecutes la suite completa de pruebas, solo las clases indicadas abajo.

## Objetivo

En Orar → Novenas, una novena con días marcados aparece en «En curso» hasta que se desmarcan todos sus días uno a
uno, o hasta que se encuentra «Reiniciar novena» al final de la página, debajo de las promesas. El propietario
quiere un botón claro, **«Terminar novena»**, para cerrarla de una vez.

## Comportamiento

- En la vista de una novena (`NovenaOverviewView`, `app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt`),
  cuando hay al menos un día rezado, aparece un botón secundario **«Terminar novena» / «Finish novena» /
  «Encerrar novena»** justo debajo del texto de progreso («3 de 9 días rezados») y del botón principal
  (Comenzar / Continuar / Rezar de nuevo). Son las mismas palabras que ya usa la novena de texto libre de
  Recordatorios (`RemindersScreen.kt`, `ActiveNovena`).
- Al pulsarlo, diálogo de confirmación con `AppConfirmDialog`:
  - Título: «¿Terminar la novena?» / «Finish this novena?» / «Encerrar a novena?»
  - Mensaje: «Saldrá de En curso y se desmarcarán sus N días. Puedes empezarla otra vez cuando quieras.» /
    «It will leave In progress and its N days will be unmarked. You can begin it again any time.» /
    «Ela sairá de Em andamento e seus N dias serão desmarcados. Você pode começá-la de novo quando quiser.»
  - Confirmar: «Terminar» / «Finish» / «Encerrar»; Cancelar: «Cancelar» / «Cancel» / «Cancelar».
  - No es destructivo en rojo: usa `destructive = false`.
- Al confirmar se ejecuta la acción que ya existe, `resetNovena(novena)` → `SanctaFidesDao.resetNovenaDays(id)`, en
  una sola transacción. Así la novena sale de «En curso», deja de aparecer en el widget «Mi camino» y en el aviso
  diario de novena, sin cambiar la base de datos ni su esquema.
- Si **todos** los días estaban rezados (novena completa), antes de borrar suma 1 a
  `UserPrayerStatsEntity.novenasCompleted` (`getUserStats` / `saveUserStats` del mismo DAO). Si no estaba completa,
  no se suma nada. Haz las dos cosas dentro de una función `@Transaction` nueva en `SanctaFidesDao`,
  por ejemplo `finishNovena(id: String, completed: Boolean)`, y llama a esa función en lugar de `resetNovenaDays`.
- Quita la fila final «Reiniciar novena» (`item(key = "reset")`) y su diálogo, porque haría lo mismo que el botón
  nuevo. Conserva la etiqueta de prueba del botón nuevo como `finish_novena_button` y la del diálogo como
  `finish_novena_dialog`.
- Novenas con `editoriallySuspended()`: el botón no aparece (igual que hoy `resetNovena` no hace nada).
- Tras terminar, se ve otra vez el estado inicial de la novena (botón «Comenzar novena», sin barra de progreso) y
  un anuncio accesible «Novena terminada» / «Novena finished» / «Novena encerrada».

## Diseño

- Usa los componentes de `ui/design` (`AppSecondaryCapsule` para el botón). Nada de colores sueltos.
- Debe verse bien en vertical y en horizontal, y con texto grande (escala de fuente 1.3).
- ES, EN y PT siempre. Portugués de Brasil.

## Pruebas

- Nueva clase `app/src/test/java/com/example/NovenaFinishTest.kt` (Robolectric, mismo patrón que
  `NovenaOriginBadgeUiTest.kt` y `NovenaProgressTest.kt`):
  1. Marcar 3 días de una novena real, pulsar `finish_novena_button`, confirmar: la novena ya no está en «En curso»,
     `novenaDaysOnce(id)` queda vacío y `novenasCompleted` no cambia.
  2. Marcar todos los días, terminar: `novenasCompleted` sube en 1.
  3. Cancelar el diálogo no cambia nada.
  4. Sin días marcados el botón no existe.
- Actualiza las pruebas que buscaban `restart_novena_button` o `restart_novena_dialog`, si alguna lo hace.
- Ejecuta solo estas clases: `./gradlew :app:testDebugUnitTest --tests com.example.NovenaFinishTest --tests com.example.NovenaProgressTest --tests com.example.NovenaIndexJourneyTest`
  y compila con `:app:assembleDebug`.

## Criterios de aceptación

- [ ] Botón «Terminar novena» visible bajo el progreso cuando hay días rezados; oculto si no hay.
- [ ] Confirmación con el texto indicado en los tres idiomas.
- [ ] La novena sale de «En curso» sin desmarcar días uno a uno; los widgets y avisos dejan de mostrarla.
- [ ] `novenasCompleted` sube solo si la novena estaba completa.
- [ ] Ya no existe la fila «Reiniciar novena» al final.
- [ ] Pruebas nuevas en verde y la app compila.

Al terminar, responde con el enlace al pull request, las pruebas que ejecutaste y cualquier duda.
