# Chaty · Pulido de victorias y reloj

Encargo del buzón de Chaty (6-dic), base `0302827e` (Catholic1 2.5.22). Rama `ext/widgets-polish-chaty`. Se incorpora también el encargo directo de los 12 emojis de ánimo mediante cherry-pick `4abf2677` de `3382f10f`, aún no incluido en la base.

## Victorias · revisión 2, puntos 1–7

- Descripciones nominales exactas ES/EN/PT y recurso renombrado a `widget_temptations_record`. Separador entre cifra y acción, logo de 24 dp. Se preservan las dos acciones, el contador y el emoji de ánimo.
- Eliminado el chevron sin referencias, `totalsFor` anotado como VisibleForTesting. Prueba del árbol completo de RemoteViews (tres idiomas, dos tamaños, tres cifras) contra números ajenos al contador y términos de caída.
- Opcionales: se ignoran intents de historial de Recientes, y la pantalla de tentaciones consume la ruta inicial una vez inicializada su hoja, devolviendo el estado de MainApp a OVERVIEW sin cerrar la hoja. No se elimina historial privado ni se modifica el registro de victorias.

## Reloj · revisión 2, puntos 1–5

- Estado meteorológico (sin ciudad o sin datos) separado de la temperatura: una línea, autoajuste de 8 a 11 sp; temperatura conserva su jerarquía. Descripciones accesibles completas y ciudad preservada. EN Weather unavailable / PT Clima indisponível.
- Una fila de créditos Open-Meteo · GeoNames con icono Cloud y subtítulo abreviado localizado; enlace oficial de licencia. NoticeStore tiene respaldo independiente para no perder idioma/reglas si falla la selección de preceptos.
- Captura del martes 8-XII-2026 con precepto seleccionado, además de los tamaños/idiomas y modos anteriores.

## Validación

- Compilación y pruebas específicas: BUILD SUCCESSFUL en 9m 27s, salida 0; 8/8 pruebas (ClockWidgetReviewTest 2, WidgetShotTest 2, WidgetRemoteViewsTest 4), cero fallos y errores. Comprobación de privacidad de 18 combinaciones de idioma, tamaño y contador. Las pruebas de navegación de Compose y Recientes no se repiten en esta ronda.
- 23 capturas en `WIDGETS-POLISH-CHATY-shots/`. Se inspeccionaron el reloj ES día/PT noche y las dos láminas de 12 emojis. Se ve el martes 8 de diciembre con Misa hoy, el estado de clima en una línea a 130 %, el separador y el logo ampliado. Se conservan las variantes compactas sin oración y la abreviación de ciudades largas. Se actualizaron las seis vistas previas de colocación (dos widgets × tres idiomas).
- Empaquetado definitivo tras regenerar las vistas previas: `assembleDebug`, BUILD SUCCESSFUL en 47s, salida 0, 39 tareas (8 ejecutadas, 31 actualizadas). `git diff --check` correcto. No se ejecuta suite general, no se instala en teléfono ni se integra directamente. Pendiente revisión independiente del coordinador/crítico.
