# Chaty · Reloj, ronda corta de Codex (5-dic-2026)

Encargo retomado por petición directa del propietario, según INBOX-Codex de 56fd1b4c. Rama `ext/clock-widget-r2-chaty`, dependiente de la entrega de victorias `e71c4b75` (integrar primero esta última). No se publica una versión de la app ni se modifica la rama principal.

## Obligatorios

- «Misa hoy»: domingos y días de precepto elegidos en los avisos del usuario. Se reutiliza `ObligationDays.on` con `CalendarRules` y las opciones de NoticeStore; el reloj no presupone la ley particular de ningún país. Cambios de selección refrescan los widgets en la observación existente. Se mantiene el destino a lecturas de la Misa y la oración del momento. Prueba dirigida para el martes 8-XII-2026 con y sin precepto seleccionado, miércoles normal y domingo.
- Licencias → Otros créditos: Open-Meteo y GeoNames, descripción ES/EN/PT de los datos y su adaptación visual (temperatura redondeada, códigos representados como símbolos). Enlaces al [crédito y condiciones del proveedor](https://open-meteo.com/en/license) y [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/); fuente de geocodificación [GeoNames](https://open-meteo.com/en/docs/geocoding-api). No se cambia el origen ni la política de ubicación.

## Recomendables

- Se redondean también las coordenadas del centro de ciudad buscada manualmente a dos decimales al enviar la consulta meteorológica. La búsqueda y elección explícita de ciudad se mantienen.
- Textos del selector y error de clima según revisión, y descripción del widget en los tres idiomas.
- Prueba dirigida de datos inválidos y caducidad de clima. AM/PM separado, iconos vectoriales, cambios mayores de configuración y demás tests opcionales quedan fuera de esta ronda para preservar el reloj integrado de 2.5.21.

## Verificación

- Primera ejecución: APK generado; 20 de 21 pruebas sin fallo. La captura falló por el texto ES «Clima no disponible» a 230×110 dp y 130 %. Se permitió una segunda línea en el control de clima sin alterar su tamaño ni los contadores.
- Repetición final: `assembleDebug :app:testDebugUnitTest` con filtros específicos, BUILD SUCCESSFUL en 1m 43s, salida 0; 49 tareas (11 ejecutadas, 38 actualizadas). 21/21 pruebas, cero fallos y errores: ClockWidgetReviewTest 2, WidgetShotTest.clock 1, MassReadingsApiTest 5, MassReadingSelectionTest 4, VaticanGospelTest 9. El APK final incluye también las nuevas vistas previas privadas de victorias.
- Seis láminas de reloj ES/EN/PT, día/noche en `CLOCK-WIDGET-R2-CHATY-shots/`, con inspección visual de ES día y PT noche. Se conserva la abreviación de ciudades largas; la etiqueta de clima ausente cabe. Las pruebas de precepto son funcionales con fechas fijas. Sin instalación en teléfono, suite general ni nueva versión. Revisión del coordinador/crítico pendiente.

## Encargo posterior: API de lecturas y palabras de los Papas

La funcionalidad descrita en T-077-REVIEW.md ya se encuentra en `origin/CatholicGPT`: 8b15f34a (2.5.4) añadió MassReadingsApi, MassReadingSelection, la preferencia persistente y el selector Vaticano/API. En ES usa Lecturas del Día, EN Ave y PT Liturgia Diária. El flujo de Vatican News sigue cargándose independientemente de la preferencia; DailyMissalView presenta las palabras/comentario tras el Evangelio con su fuente y aviso cuando no están disponibles. MassSourceGuideShotTest contiene casos ES/EN/PT que eligen API, comprueban el texto de la lectura y la atribución pontificia; se inspeccionó su código pero no se volvió a ejecutar esa prueba de Compose en esta ronda. Las 18 pruebas de datos, selección y comentarios indicadas arriba pasaron. No se duplica ni sustituye el sistema. Se solicita al coordinador cerrar el encargo ya implementado; no se ha verificado disponibilidad en vivo de las API ni se presupone que todos los calendarios regionales coincidan.
