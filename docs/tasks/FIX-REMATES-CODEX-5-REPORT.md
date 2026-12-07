# Remates de Codex · fechas de captura, búsqueda y Mis prácticas

Rama `ext/fix-remates-codex-5`, desde `CatholicGPT` en `70370b0b`.

- Las capturas usan el 18 de octubre de 2026, domingo del Tiempo Ordinario, por defecto. `shots.date` cambia la fecha que recibe el repositorio y el color litúrgico del dock. El uso queda documentado en `AGENTS.md`.
- El arnés lee el modo de detalle una vez, identifica con un nombre el margen para mostrar «Tu perfil» sobre el dock y elige un único flujo de detalles. Conservé los casos por destino porque algunas pantallas requieren varios pasos y capturas.
- La búsqueda trata los espacios duros U+00A0 y U+202F como espacios comunes al comparar frases. El texto mostrado conserva sus espacios y la normalización mantiene las posiciones de los caracteres. Las pruebas cubren ambas variantes y la fecha «January 21» del Calendario General.
- En «Mis prácticas», la cifra y el total se muestran juntos dentro del anillo. Con texto ampliado, la cifra usa el tamaño que ya tenía en ese modo y la tarjeta deja de mostrar el fragmento «de 12 hoy» encima del mensaje. Al 100 %, el contador conserva la composición anterior.

## Validación

- `git diff --check`: correcto.
- `:app:assembleDebug :app:compileDebugUnitTestKotlin` correcto. `GlobalSearchIndexTest`, `SaintsWorldCatalogTest` y `HomePrayerPrioritiesTest` completaron **27 pruebas, 0 fallos**.
- Siete ejecuciones del arnés de Inicio correctas. Revisé la cifra y el total a 360 × 780 dp y al 130 % en español e inglés, y el tamaño normal en español. La lámina incluye también portugués y el modo noche. [Lámina de Inicio](fix-remates-codex-5-shots/_contact.png).
- Medí 1.912 píxeles del color esperado en la zona de iconos del dock, tanto en la captura predeterminada (`#2C6B3E`, verde) como con `shots.date=2026-12-06` (`#5B3A86`, violeta). El saludo y la hora de oración de Inicio siguen el reloj del entorno, mientras el calendario litúrgico y el dock usan la fecha fijada.

Comandos de referencia con el entorno Android configurado:

```sh
flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:assembleDebug :app:compileDebugUnitTestKotlin

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.GlobalSearchIndexTest' --tests 'com.example.SaintsWorldCatalogTest' \
  --tests 'com.example.HomePrayerPrioritiesTest'

flock /tmp/gradle.lock gradle --no-daemon --max-workers=1 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.screenshots.FullAppScreenshotTest.appleLight' \
  -Pshots.only=home -Pshots.details=remates -Pshots.lang=es \
  -Pshots.width=360 -Pshots.height=780 -Pshots.scale=1.3
```

Repetí las capturas con `-Pshots.lang=en` para 130 %, con las dimensiones predeterminadas en ES/PT para 100 %, y con `appleDark` para las columnas nocturnas. Verifiqué el violeta con `-Pshots.date=2026-12-06` en ES al 100 %.
