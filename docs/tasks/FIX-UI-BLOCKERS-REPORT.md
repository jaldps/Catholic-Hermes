# FIX-1 · Bloqueantes de interfaz

Base: `origin/CatholicGPT` en `ba1e0f66`. Rama `ext/fix-ui-blockers`.

- **Explorar.** Santos aparece en Descubre. Las entradas que aporte el anfitrión y no estén en un grupo conocido se conservan en su sección original. Los cursos y planes aparecen una sola vez. Confesión se encuentra en Mi camino.
- **Versiones.** La pantalla usa el encabezado de detalle compartido, con la imagen de Biblia.
- **Orar.** Las referencias a las coronillas en portugués usan «terço». La tarjeta de la Divina Misericordia muestra el nombre completo en los tres idiomas. El barrido encontró 10 usos de «coroinha» como devoción y cuatro usos correctos que se refieren a monaguillos.
- **Primeros pasos.** Citas bíblicas y del Catecismo localizadas, y enlaces a las ediciones del Catecismo y del Código de Derecho Canónico en cada idioma. El primer paso conserva su acceso directo al pasaje.
- **Confesión.** La lista vacía prescinde de la acción de borrado. Se mantiene el nombre completo de la pestaña Sacramento con un ajuste de espacio. La prueba navega desde Mi camino, verifica la protección de ventana, abre el diálogo y confirma el borrado.
- **Recordatorios.** Cuando Android no permite notificaciones, la pantalla cuenta recordatorios programados y muestra cómo volver a activarlas.
- **Tentaciones.** La explicación de privacidad menciona la exportación de una copia de seguridad. El registro y sus hojas de captura activan la protección de sus ventanas.

La compilación Kotlin de la app pasó. Están en ejecución los tests dirigidos y las capturas comparativas. La matriz usa datos sintéticos del arnés, con el diálogo de borrado abierto sobre una lista de ejemplo.
