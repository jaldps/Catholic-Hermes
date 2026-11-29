# T-073 · Informe de avance

Base: CatholicGPT `464ab265` + actualización `b3e70cb9`. Trabajo aislado en `t073`, rama `ext/T-073`.

Compilación conjunta de los seis puntos: `:app:assembleDebug` **BUILD SUCCESSFUL in 6m**, salida 0. Se corrigieron dos atributos vacíos de unión del trazo del libro (Día y Noche) usando el valor SVG predeterminado `miter`, sin cambiar la geometría. Los seis puntos están publicados por separado; capturas y revisión visual pendientes de finalizar.

## Punto 1 · Barra de estado (y velo del punto 6.1)

- El banner mide su posición en coordenadas de ventana mediante onGloballyPositioned, considerando la altura de la barra y el borde izquierdo de la onda.
- El controlador común conserva las solicitudes de los encabezados compuestos y restaura el estado anterior al desaparecer. Día cambia a glifos oscuros cuando se descubre el lienzo; Noche conserva los claros.
- El scaffold dibuja una franja opaca del lienzo cuando el banner ya no cubre la barra de estado. La barra compacta se sitúa debajo de esa franja.
- Archivos: LumenComponents.kt, LumenExtras.kt, LumenKit.kt y Theme.kt.
- Validación: :app:assembleDebug completó correctamente (6m48s, código de salida 0). No se ejecutaron suites largas. Se generó una clave de depuración local ignorada por Git, sin modificar firma de producción.
- Pendiente: capturas sintéticas al 60 % de Inicio y Orar, arriba y desplazadas, Día y Noche; revisión visual independiente. No se ha instalado nada en el teléfono del dueño.

## Punto 2 · Iconos

- AppIconSet reúne las parejas contorno/relleno de la identidad Catholic1. Las cinco pestañas usan directamente la pareja registrada; se elimina la sustitución por reflexión.
- Nuevos ImageVector folded_hands y halo, de 24 dp y contorno de 1,75 dp. Se reutiliza el rosario existente. Hábitos usa check_circle; Tentaciones, shield; Catecismo, school; Leer, menu_book; Parroquias, location_on; Confesión, church; Calendario, calendar_month; Diario, edit_note. Los destinos de estudio y búsqueda tienen glifos diferenciados.
- Se elimina el reemplazo de glifos en Explorar y se actualizan las filas de Mi camino. Los tags y etiquetas se conservan.
- Validación: :app:compileDebugKotlin correcto (4m13s, salida 0). Pendientes las capturas de ambos temas y tintes y la lámina de los glifos; se han preparado opciones de captura acotada (desplazamiento y tinte), aún no ejecutadas. Sin tests largos ni teléfono.

## Punto 3 · Licencias

- Fila Licencias/Licenses/Licenças al final de información en Explorar → Ajustes, también en horizontal. Tags settings_licenses, licenses_screen, license_reader y license_text.
- Pantalla con AppDetailHeader y filas comunes; cada OFL abre un lector seleccionable local. Se reutilizan ImageCreditsSheet y el catálogo de versiones de Biblia, mediante un destino contextual que conserva el estado del tab Leer.
- Plus Jakarta Sans: copia exacta de docs/licenses/OFL-PlusJakartaSans.txt (commit c1eaf5957127410b314bfc2983b3aacfb8f3ce19).
- Inter: https://github.com/google/fonts/blob/5026800714d07231937d92eb4cceabf06e05d74e/ofl/inter/OFL.txt
- EB Garamond: https://github.com/google/fonts/blob/5026800714d07231937d92eb4cceabf06e05d74e/ofl/ebgaramond/OFL.txt
- Los tres textos OFL se conservan íntegros, incluido un espacio final del original que git diff --check señala. Diff Kotlin limpio.
- Validación: :app:compileDebugKotlin correcto (5m07s, salida 0). Pendientes capturas del listado, lector y navegación de créditos; no se ha ejecutado la suite.

## Punto 4 · Dock al 130 %

- Margen lateral 12 dp. Se mide el texto con su fuente y peso efectivos frente al ancho de la ranura. Solo cuando no cabe se aplica la etiqueta breve existente (Ruta/Path/Rota, Más/More/Mais); el lector de pantalla conserva el nombre completo. No se reduce navLabel ni se impone elipsis.
- Preparado un generador acotado de capturas del dock a 360/411 dp, 100/130 %, ES/EN/PT, ambos temas/tintes, y de los glifos reales a 24/48 dp.
- Compilación conjunta correcta. Pendiente revisión de las imágenes al 60 %.

## Punto 5 · Medallas

- 18 VectorDrawable (9 por apariencia), en res/drawable y res/drawable-night. Se preservan los grupos, orden de pintado, geometría, colores y filetes de los SVG aprobados (148 paths contrastados estructuralmente).
- AppEmptyState recibe illustration opcional. AppStateIllustration presenta el recurso a 96 dp, recortado y decorativo (contentDescription null). La resolución de recursos fuerza la configuración Día/Noche efectiva de la app, aunque difiera de la del teléfono.
- Integración en búsquedas vacías de la app, Biblia, Catecismo, compendio, santos, devociones, oraciones/novenas y preguntas; diario vacío (con sus acciones) y fallo de conexión de Noticias. Se conservan textos y tags.
- No existe una pantalla o estado vacío de favoritos en esta base; se incluye ill_empty_heart, sin inventar un destino. Se conserva la barra de desconexión aprobada sin el pulido opcional.
- Diff limpio y compilación conjunta correcta. Pendientes capturas (en especial Noche forzada con sistema Día).

## Punto 6 · Capa compartida

- 6.1: velo de la barra de estado, publicado con el punto 1.
- 6.2: un encabezado de raíz con logo solo cuando no hay una navegación de vuelta activa; los detalles con flecha no pintan el logo ni el título de raíz.
- 6.3: AppSecondaryButton/AppSecondaryCapsule aceptan destructive = true; contorno y texto #9B2C2C Día, #E59A8E Noche (para mantener legibilidad). Hermes ya tiene una implementación local en Confesión; el coordinador puede sustituirla por AppSecondaryButton(..., destructive = true) conservando su confirmación de borrado. No se modifica su pantalla.
- 6.4: AppCard(featured = true) en «Hoy en mi camino», vertical y horizontal, mismo radio. Baño ivory.100 al 60 % Día; 8 % Noche para conservar la superficie oscura y el contraste con los textos marfil. Decisión de contraste a revisar por el crítico.
- 6.5: AppSheet reserva los insets de navegación también cuando tiene footer fijo; si no tiene footer ya reservaba el margen en el contenido.
- 6.6: franja opaca del lienzo bajo el dock, incluyendo el hueco de 10 dp y el inset inferior.
- Compilación conjunta correcta; capturas pendientes. Sin cambios en contenido religioso, datos, versiones, Room o firma de producción.

## Revisión 1 · M3 y M4 (en ext/T-071)

- Se incorporó CatholicGPT 1e768e84 mediante fast-forward desde la entrega 80755a5f, con las correcciones de integración del coordinador.
- M3: halo cerrado elíptico, separado de la cabeza; ya no hay extremos descendentes. Contorno de 1,75 dp y figura rellena en el estado activo.
- M4: BIBLE usa las dos páginas simétricas del libro propio, con contorno de 1,75 dp y versión rellena. Se reutilizó el vector del libro de la guía, ajustando su grosor en el estado inactivo. En Licencias se usa BIBLE_VERSIONS (LibraryBooks).
- Archivos: DevotionalGlyphs.kt, AppIconSet.kt y LicensesScreen.kt. Sin modificaciones a los contenidos, ni a pantallas de Hermes/Codex.
- Validación: :app:assembleDebug, BUILD SUCCESSFUL in 8m 49s, 39 tareas (23 ejecutadas, 16 desde caché), salida 0. git diff --check limpio. Sin suite de tests ni teléfono; revisión visual independiente de los dos glifos pendiente.
