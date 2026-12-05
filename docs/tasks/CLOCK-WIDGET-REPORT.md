# Reloj y hábitos en Catholic1 2.5.19

- El reloj usa un velo marino translúcido por defecto, también en el selector de widgets. El contraste calculado de la hora sobre blanco es 4,96:1. El radio exterior de 17 dp sigue el rediseño pedido por el dueño. «Fondo transparente» se puede guardar por widget desde el acceso al clima.
- El reloj nativo conserva el formato horario del sistema. El clima se solicita como máximo una vez por hora por widget y caduca a las tres horas. Cambiar solo el fondo conserva la ciudad y el dato meteorológico guardado.
- Día litúrgico usa la abreviatura del libro en el formato compacto, con la referencia completa en la descripción accesible. El logo pequeño sigue visible y los tamaños disponibles siguen siendo los mismos.
- Las tarjetas de Día litúrgico, Mi camino y Mis prácticas usan el acabado translúcido aprobado. «Misa hoy» conserva su cápsula opaca y abre las lecturas de la Misa del domingo.

## Verificación

Compilación correcta. Seis pruebas dirigidas pasaron con cero fallos, incluidas dos de RemoteViews y cuatro de capturas. Se revisaron español, inglés y portugués en claro y oscuro, y las variantes compactas con texto al 130 %. En Día litúrgico, «Mt 25, 31-46» cabe completo a 180 dp de ancho con el logo. Queda pendiente la comprobación en un teléfono físico.

La revisión visual independiente aprobó las capturas finales. Con la opción transparente activada, la legibilidad de la hora depende del fondo que elija la persona.
