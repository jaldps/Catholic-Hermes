# Remates de Codex · reloj de capturas y Mis prácticas

Rama `ext/fix-remates-codex-6`, desde `CatholicGPT` en `579ddef6`.

- El reloj de captura se inyecta en la composición y fija las 08:00 en la zona horaria del arnés. Inicio, calendario y dock reciben la misma fecha. La sesión normal sigue actualizando el reloj al volver a la app y al cambiar el minuto. La fecha predeterminada es el 25 de octubre de 2026 y `shots.date` permite elegir otra.
- El arnés reutiliza `detailsMode` y captura el contador de prácticas, la referencia de la Misa y la ficha del santo. `AGENTS.md` documenta la fecha y hora de referencia.
- La prueba de búsqueda confirma que «21 de enero» encuentra a santa Inés por el subtítulo con espacios duros. Conservé la puntuación actual. Una fecha exacta suele pertenecer a varios santos el mismo día y el criterio actual ya incluye esas entradas en el grupo de Santos.

## Validación

- `git diff --check`: correcto.
- Compilación `:app:assembleDebug :app:compileDebugUnitTestKotlin` correcta. Pasaron **37 pruebas dirigidas** de búsqueda global, Inicio y calendario litúrgico.
- La captura del 25 de octubre muestra el domingo XXX y la referencia de Mateo 22,34–40. El santo general muestra la ficha genérica del día en el arnés. «También hoy» muestra a Frei Galvão con la etiqueta Brasil, según el catálogo local. [Evangelio del día](https://www.vaticannews.va/en/word-of-the-day/2026/10/25.html).
- Con la fecha del 6 de diciembre, Inicio muestra el día correcto, la oración de la mañana y el dock violeta. Se comprobó también el verde con la fecha predeterminada.

Comandos de referencia con el entorno Android configurado:

```sh
flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:assembleDebug :app:compileDebugUnitTestKotlin

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.GlobalSearchIndexTest' \
  --tests 'com.example.HomePrayerPrioritiesTest' \
  --tests 'com.example.LiturgicalCalendarTest'

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.screenshots.FullAppScreenshotTest.appleLight' \
  -Pshots.only=home -Pshots.details=remates -Pshots.lang=es \
  -Pshots.width=360 -Pshots.height=780 -Pshots.scale=2.0
```

Las capturas normales se generaron en ES y PT con `appleLight` y `appleDark`. También se comprobó ES al 130 % y el 6 de diciembre en ES con `-Pshots.date=2026-12-06`.

- En el primer panel a 360 × 780 dp y 200 %, el total rozaba el trazo. A esa escala el contador usa `title2` y el margen lateral de la tarjeta se redujo para dar más ancho al texto contiguo. La segunda compilación y captura confirmaron que «0 de 12» queda dentro del anillo. En esa vista estrecha, el texto contiguo todavía parte palabras largas. [Lámina de revisión](fix-remates-codex-6-shots/_contact.png).
