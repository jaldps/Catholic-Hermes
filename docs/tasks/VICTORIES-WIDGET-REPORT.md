# Chaty · Widget de victorias, revisión 1

Encargo de Codex retomado por instrucción directa del propietario. Rama original `ext/victories-widget`, desde 57bf11e9; merge de `origin/CatholicGPT` 56fd1b4c (2.5.21) en 053a5cce. Resueltos los conflictos en manifest, proveedores y capturas manteniendo el reloj, sus hábitos y la oración del momento.

## Cambios solicitados (VICTORIES-WIDGET-REVIEW.md)

1. Privacidad: solo victorias. El proveedor solicita exclusivamente el contador diario de victorias a DataStore; se elimina la cifra de caídas de RemoteViews, del layout, las descripciones accesibles y la observación de widgets. El registro privado de la app sigue intacto, incluidos los contadores y el formulario de caída. Los toques en el widget solo navegan. Se omite la acción opcional de registrar caída para conservar un diseño limpio de dos filas y no exponer el carácter privado del registro.
2. Altura inicial y mínima de redimensionamiento: 110 dp, con variante compacta por debajo de 140 dp. Se preservan dos acciones con áreas de 48 dp en el mínimo de 228×110 dp.
3. Jerarquía: cifra grande con espacio propio, antetítulo 13sp, título 18sp, margen 20/16 dp en tamaño normal y reducido en compacto. Se mantiene el símbolo Catholic1.
4. Noche: marino con borde dorado, sin mosaico marrón. El icono sobre oro conserva tinta marina.
5. Recorte: ellipsize explícito, autoajuste API 26+, prueba de ancho real y de altura al 130 %. Se conserva degradación con el texto del sistema en API 24/25.
6. Textos: «Victorias / Victories / Vitórias» (nombre deliberadamente más discreto que la sección de la app para reflejar la decisión de privacidad). Descripciones ES/EN/PT sin punto final; portugués de Brasil en la hoja y confirmación. No se cambia el resto de la navegación.

## Validación

- `assembleDebug` completado y APK generado en la primera ejecución (la tarea de pruebas posterior terminó con salida 1 por cancelar el ejecutor de JournalTemptationInteractionTest, que permanecía en espera de inactividad de Compose; no se presenta esa clase como aprobada).
- XML de resultados de esa ejecución: `WidgetRemoteViewsTest` 3/3 sin fallos, `WidgetShotTest.temptations` 1/1 sin fallos; seis variantes al 130 % y 228×110 dp en ES/EN/PT y día/noche, con ambas acciones de 48 dp, etiquetas completas y ausencia del recurso de contador de caídas. Se inspeccionaron visualmente las muestras de mínimo ES día/PT noche y vista previa EN.
- Vistas previas de colocación y láminas regeneradas, incluida la ausencia de caídas en todas las versiones. Se incluyen seis láminas mínimas y seis vistas normales en `VICTORIES-WIDGET-shots/`. Se conserva la acción de registro de caída dentro de la app; no se borra ningún historial.
- El APK de la primera compilación aún llevaba las vistas previas antiguas; se comprobará el empaquetado final de las nuevas vistas en la ronda posterior del reloj. Sin suite general, instalación en teléfono, release ni integración directa. Pendiente crítico/coordinador independiente.

## Revisión 2 · Iconos de ánimo (encargo directo de Jose)

- Un emoji decorativo en la cabecera, junto al emblema Catholic1, sin desplazar la cifra ni el botón Registrar: corazones, fuerza, celebración, aplausos, estrella y caras alegres (12 variantes).
- Baraja diaria pseudoaleatoria sin repeticiones dentro de cada ciclo de 12, determinada por la fecha y el contador de victorias. El siguiente registro confirmado cambia de símbolo; las actualizaciones ajenas al contador, redimensionar el widget y reiniciar el proceso no lo cambian. El día nuevo con cero victorias no tiene emoji. Todas las instancias comparten el símbolo; no se depende del orden en que Android las actualice.
- No se crean preferencias, datos de respaldo ni alarmas nuevos. No se consultan caídas ni notas. Se reutiliza la observación del contador real existente. Accesibilidad: el emoji es decorativo y no altera la descripción ni el destino de las dos acciones.
- Se mantiene la rama `ext/victories-widget`. La ronda del reloj `ext/clock-widget-r2-chaty` se publicó sobre e71c4b75; el coordinador debe conservar ambas entregas al integrarlas. Los cambios de esta revisión son exclusivos del widget de victorias.

Validación de revisión 2: `assembleDebug` y pruebas dirigidas `WidgetShotTest.temptations` / `WidgetRemoteViewsTest`: BUILD SUCCESSFUL en 8m 33s, 4/4 pruebas, 0 fallos y 0 errores. Se comprueban las 12 variantes distintas, estabilidad del símbolo para la misma fecha y cifra, ausencia con cero victorias y cambio sin repetición consecutiva. Se revisaron visualmente las dos láminas de las 12 variantes a 228×110 dp y 130 % de letra (día/noche), sin recortes. Las seis capturas mínimas ES/EN/PT y las seis vistas previas se han regenerado, junto a las dos nuevas láminas `victory_encouragements_light.png` y `victory_encouragements_dark.png`. Las tres vistas previas diurnas se copiaron a los recursos de Android correspondientes. Empaquetado final: `assembleDebug`, BUILD SUCCESSFUL en 45s, salida 0. La apariencia exacta depende de la fuente de emoji del dispositivo. Sin instalación en teléfono, suite general, nueva versión ni integración directa; queda pendiente revisión independiente.
