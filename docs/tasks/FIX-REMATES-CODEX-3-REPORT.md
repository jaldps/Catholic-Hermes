# Remates de Codex · enlaces, perfil y santos

Rama `ext/fix-remates-codex-3`, desde `CatholicGPT` en `7262405b`. Sigue el mensaje del buzón sobre los remates ya integrados.

- **N2.** Una prueba abre el paso «Tu primera Misa» a 360 dp de ancho con texto al 130 % y comprueba que la descripción accesible de cada enlace incluye su título y el aviso «Se abre en el navegador».
- **N5.** La prueba de Confesión con texto al 130 % comprueba el estado sin preguntas ni notas y añade una nota. En ese estado espera «Aún no hay preguntas marcadas» y la acción de borrar.
- **N4.** El subtítulo de «Tu perfil» habla del momento de fe y el tiempo disponible hoy. Ajusté las versiones en inglés y portugués brasileño.
- **Santos del mundo.** La búsqueda comparte `worldSaintSubtitle` con Santos. La prueba de Pedro Calungsod espera el país y la fecha con sus espacios duros.
- El Credo en inglés queda como está en la rama base, pendiente de la decisión de Jose.

## Validación

- `git diff --check` y `:app:assembleDebug :app:compileDebugUnitTestKotlin` terminaron correctamente.
- Pruebas dirigidas en el arnés Android, **21 aprobadas, 0 fallos**. En el primer intento, Robolectric no pudo crear su bloqueo de descarga por usar un directorio de solo lectura. Configuré el directorio de usuario del entorno y repetí las cuatro clases.
- Lámina de Explorar → «Tu perfil» y Búsqueda → Pedro Calungsod en ES y PT de día y de noche, ES a 360 × 780 dp con texto al 130 %, e inglés de día para documentar el subtítulo. La fecha permanece junta aunque pase a la línea siguiente en la vista estrecha. Capturas del arnés Android. [Lámina de revisión](fix-remates-codex-3-shots/_contact.png).

Comandos de referencia con el entorno Android configurado y el bloqueo compartido de Gradle:

```sh
flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:assembleDebug :app:compileDebugUnitTestKotlin

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.BeginnerJourneyAccessibilityTest' \
  --tests 'com.example.ConfessionInteractionTest' \
  --tests 'com.example.GlobalSearchIndexTest' \
  --tests 'com.example.SaintsWorldCatalogTest'

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.screenshots.FullAppScreenshotTest.appleLight' \
  -Pshots.only=more,search -Pshots.details=remates -Pshots.lang=es \
  -Pshots.width=360 -Pshots.height=780 -Pshots.scale=1.3
```

Para los demás paneles usé `appleLight` o `appleDark` con la configuración predeterminada de tamaño, y `-Pshots.lang=es|pt|en` según la columna.
