# Remates de Codex · accesibilidad de Inicio y fecha de capturas

Rama `ext/fix-remates-codex-7`, desde `CatholicGPT` en `1c38bfeb`.

- «Mis prácticas» usa una columna al 200 %. El anillo queda arriba y centrado, con 18 dp antes del texto a ancho completo. El bloque sigue siendo un único acceso a Hábitos.
- «Tentaciones y victorias» y «Obra de misericordia de la semana» reservan más ancho para el título y el subtítulo al 200 % al retirar los iconos decorativos de esas filas. Al 100 % conservan los iconos y la disposición anterior.
- El Rosario obtiene los misterios de la fecha del repositorio. Hábitos, el mes visible, el estado «Hoy» de sus calendarios y la pregunta de Doctrina usan la fecha del arnés. El día real sigue disponible fuera del arnés. Actualicé `AGENTS.md`.
- La ficha genérica del santoral usa «Del Martirologio Romano», «From the Roman Martyrology» y «Do Martirológio Romano». La fecha se presenta en su línea y la cabecera de la sección sigue diciendo «Santo del día».
- El informe de la sexta ronda ya identifica como `Spacer` el espacio que se redujo de 18 a 8 dp.

## Validación

- `git diff --check`: correcto.
- `:app:assembleDebug :app:compileDebugUnitTestKotlin` correcto. **56 pruebas dirigidas, 0 fallos** en Inicio, Hábitos, Doctrina y Rosario.
- Inicio al 100 % en 411 × 891 dp y al 200 % en 360 × 1120 dp, en ES y PT, modo día y noche. La vista alta a 200 % permite comprobar toda la tarjeta de prácticas en una sola imagen. [Lámina de revisión](fix-remates-codex-7-shots/_contact.png).
- Tras ver que la fila de misericordia aún partía una palabra, apliqué el mismo ajuste que a Tentaciones. Recompilé la APK y repetí las cuatro capturas al 200 %. El anillo, los mensajes y las dos filas quedaron legibles y sin palabras partidas en esas vistas.
- Con `shots.date=2026-12-06`, comprobé los misterios gloriosos del domingo, el día 6 seleccionado en el calendario de Fidelidad y el dock violeta en Orar y Hábitos. La lámina incluye la pregunta de Doctrina de esa fecha.

Comandos de referencia con el entorno Android configurado:

```sh
flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:assembleDebug :app:compileDebugUnitTestKotlin

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.HomePrayerPrioritiesTest' --tests 'com.example.HabitsLogicTest' \
  --tests 'com.example.DoctrineFormatTest' --tests 'com.example.RosarySessionTest'

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.screenshots.FullAppScreenshotTest.appleLight' \
  -Pshots.only=home -Pshots.details=remates -Pshots.lang=es \
  -Pshots.scale=2.0 -Pshots.width=360 -Pshots.height=1120

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.screenshots.FullAppScreenshotTest.appleLight' \
  -Pshots.only=prayers,rosary,habits_virtues,questions -Pshots.details=remates \
  -Pshots.lang=es -Pshots.date=2026-12-06
```

Para el resto de Inicio, usé `appleLight` o `appleDark` y el idioma correspondiente. Para el 100 %, dejé las dimensiones predeterminadas.
