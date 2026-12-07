# Remates de Codex · perfil, fechas de Santos y Adviento

Rama `ext/fix-remates-codex-4`, desde `CatholicGPT` en `37521ebe`. Responde a los hallazgos L1–L3 de la crítica 5 y a la observación del buzón sobre el color del dock en las capturas.

- **L1.** «Tu perfil» presenta el camino de fe y el tiempo disponible hoy con el mismo sentido en español, inglés y portugués brasileño. El texto inglés se acortó para la vista estrecha.
- **L2 y L3.** La lista de Santos y la búsqueda global usan el mismo formateador en `data/liturgy/SaintDateLabels.kt`. Los espacios duros mantienen la fecha junta para los santos del Calendario General y los del mundo. La búsqueda comprueba ambos tipos de resultado.
- **Capturas.** El arnés consulta el color litúrgico en el repositorio, como hace `MainActivity`. La fecha que recibe el repositorio mediante `shots.date` se usa para ese color. El modo de capturas `shots.details=remates` muestra la fila de perfil en Explorar y el resultado de Pedro Calungsod en Búsqueda. En Inicio se ve el color que resulta de la fecha fijada.

## Validación

- `git diff --check`: correcto.
- Compilación `:app:assembleDebug :app:compileDebugUnitTestKotlin` correcta. `GlobalSearchIndexTest` y `SaintsWorld*` completaron **23 pruebas, 0 fallos**.
- La lámina incluye 18 capturas de Inicio, Explorar y Búsqueda. Hay vistas ES y PT de día y de noche, y ES y EN a 360 × 780 dp con texto al 130 %. [Lámina de revisión](fix-remates-codex-4-shots/_contact.png).

- Al 130 %, el subtítulo inglés ocupa dos líneas y queda completamente visible. Los seis paneles de Inicio del 6 de diciembre de 2026 muestran el dock violeta. En la zona de los iconos inactivos se midieron entre 1.396 y 1.912 píxeles del violeta exacto del tema en cada captura (`#5B3A86` de día, `#B6A4D8` de noche).

Comandos de referencia con el entorno de Gradle configurado:

```sh
flock /tmp/gradle.lock gradle --no-daemon --max-workers=2 --no-configuration-cache :app:assembleDebug :app:compileDebugUnitTestKotlin

flock /tmp/gradle.lock gradle --no-daemon --max-workers=2 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.GlobalSearchIndexTest' --tests 'com.example.SaintsWorld*'

flock /tmp/gradle.lock gradle --no-daemon --max-workers=2 --no-configuration-cache :app:testDebugUnitTest \
  --tests 'com.example.screenshots.FullAppScreenshotTest.appleLight' \
  -Pshots.only=home,more,search -Pshots.details=remates -Pshots.date=2026-12-06 \
  -Pshots.lang=en -Pshots.width=360 -Pshots.height=780 -Pshots.scale=1.3
```

Para las demás columnas usé la misma fecha con `appleLight` o `appleDark` y el idioma correspondiente, y la escala y dimensiones predeterminadas en las columnas que no indican 130 %.
