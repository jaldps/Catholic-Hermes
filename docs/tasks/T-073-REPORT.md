# T-073 · Informe de avance

Base: CatholicGPT `464ab265`. Trabajo aislado en `t073`, rama `ext/T-073`.

## Punto 1 · Barra de estado (y velo del punto 6.1)

- El banner mide su posición en coordenadas de ventana mediante onGloballyPositioned, considerando la altura de la barra y el borde izquierdo de la onda.
- El controlador común conserva las solicitudes de los encabezados compuestos y restaura el estado anterior al desaparecer. Día cambia a glifos oscuros cuando se descubre el lienzo; Noche conserva los claros.
- El scaffold dibuja una franja opaca del lienzo cuando el banner ya no cubre la barra de estado. La barra compacta se sitúa debajo de esa franja.
- Archivos: LumenComponents.kt, LumenExtras.kt, LumenKit.kt y Theme.kt.
- Validación: :app:assembleDebug completó correctamente (6m48s, código de salida 0). No se ejecutaron suites largas. Se generó una clave de depuración local ignorada por Git, sin modificar firma de producción.
- Pendiente: capturas sintéticas al 60 % de Inicio y Orar, arriba y desplazadas, Día y Noche; revisión visual independiente. No se ha instalado nada en el teléfono del dueño.

## Puntos 2–6

Pendientes, salvo el velo descrito en el punto 1. T-070 está aprobado y el punto 5 desbloqueado. Este informe se actualizará con cada punto.
