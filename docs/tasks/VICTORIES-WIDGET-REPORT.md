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
