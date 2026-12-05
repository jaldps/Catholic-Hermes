# Chaty · Reloj y caritas de hábitos (5-dic-2026)

Petición directa del propietario: reloj algo mayor, oración adecuada al momento y un pequeño icono emocional que evolucione con los hábitos hasta celebrar el cumplimiento. Rama `ext/widgets-clock-habits-20261205` desde `origin/CatholicGPT` 90947a2d (Catholic1 2.5.20). Se conserva la fecha, ciudad, configuración de clima y transparencia ya integradas. No se reabre el encargo de estampas ni se interviene en el widget de victorias y caídas o las otras mejoras asignadas a Codex.

## Reloj

- Tamaño de colocación inicial 4×3 celdas (antes 4×2), altura mínima inicial 168 dp (antes 110), hora con máximo automático de 60 sp (antes 54). El lanzador decide el tamaño real. Se conserva el tamaño compacto anterior: por debajo de 148 dp de alto se omite la fila de oración para no comprimir ni cortar la fecha, hora y controles. No se cambia automáticamente la cuadrícula de widgets ya colocados.
- Nueva fila «Ahora / Now / Agora» con el título de la oración actual. Reutiliza `homePrayerMoment` y `homePrayerTitle` de Inicio (04:00 ritual de la mañana; 06:00 y 12:00 Ángelus o Regina Caeli según el calendario; 15:00 Coronilla; 18:00 Ángelus/Regina Caeli; 20:00 ritual nocturno hasta las 04:00). El toque utiliza los destinos de recordatorio existentes y abre la oración correspondiente; sin duplicar el motor ni modificar la navegación principal.
- Se mantiene la actualización horaria de clima y se añade una alarma RTC no exacta, sin despertar el dispositivo, para el próximo cambio de oración. Se programa solo con reloj colocado y se cancela al retirar el último. Se preservan los refrescos de medianoche, zona horaria, idioma y cambios de datos. Android puede aplazar las alarmas inexactas, especialmente en reposo.

## Hábitos

Se conserva la cifra y la barra/anillo, con una carita decorativa de tamaño pequeño: 😔 0 %, 🙂 más de 0 y menos de 50 %, 😊 50–74 %, 🥰 75–99 %, 🥳 100 %. Los cortes son una decisión de esta implementación y se comparten en `WidgetContent.habitFace`. No se calcula un juicio espiritual ni se guarda información nueva. Se mantiene el texto de ánimo y la descripción accesible del contador; con total no disponible/no positivo se omite la carita. Aparece en el reloj, «Mis prácticas» y el resumen de hábitos de «Mi camino». Se mantienen los destinos de toque y la privacidad existente.

## Verificación

- `git diff --check` correcto antes de la compilación.
- Primera ejecución: APK de depuración ensamblado; 3/4 pruebas de captura correctas. Falló la altura mínima de Mi camino a 180×60 dp con letra al 130 %: la carita aumentaba la altura de la cabecera. Se corrigió con un marco fijo de 18×16 dp y tamaño de texto adaptable.
- Segunda ejecución dirigida: `assembleDebug :app:testDebugUnitTest --tests com.example.screenshots.WidgetShotTest`, BUILD SUCCESSFUL en 1m 29s, salida 0; 4 pruebas, 0 fallos, 0 errores. Reloj alto 320×184 dp, alto estrecho 230×148 dp y compacto 230×110 dp con texto al 130 %, tres idiomas y día/noche. Se comprobaron la oración larga, el contador de hábitos y los cinco estados en las capturas. Se inspeccionaron también las variantes mínimas día/noche tras corregir Mi camino; sus contadores caben completos. Los nombres de ciudad largos siguen abreviándose como antes.
- 20 láminas sintéticas en [WIDGETS-CLOCK-HABITS-20261205-shots](WIDGETS-CLOCK-HABITS-20261205-shots/). Se regeneraron las nueve imágenes del selector (reloj, prácticas y camino, ES/EN/PT). Empaquetado final con vistas previas nuevas: `assembleDebug`, BUILD SUCCESSFUL en 26s, salida 0, 39 tareas (8 ejecutadas, 31 actualizadas).
- No se ejecuta la suite general, no se instala en el teléfono, no se modifica versión, firma ni datos religiosos. Revisión visual independiente por el coordinador antes de integrar.
