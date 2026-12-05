# Reloj y hábitos en Catholic1 2.5.19

- El reloj usa un velo marino translúcido por defecto, también en el selector de widgets. El contraste calculado de la hora sobre blanco es 4,96:1. El radio exterior de 17 dp sigue el rediseño pedido por el dueño. «Fondo transparente» se puede guardar por widget desde el acceso al clima.
- El reloj nativo conserva el formato horario del sistema. El clima se solicita como máximo una vez por hora por widget y caduca a las tres horas. Cambiar solo el fondo conserva la ciudad y el dato meteorológico guardado.
- Día litúrgico usa la abreviatura del libro en el formato compacto, con la referencia completa en la descripción accesible. El logo pequeño sigue visible y los tamaños disponibles siguen siendo los mismos.
- Las tarjetas de Día litúrgico, Mi camino y Mis prácticas usan el acabado translúcido aprobado. «Misa hoy» conserva su cápsula opaca y abre las lecturas de la Misa del domingo.

## Verificación

Compilación correcta. Seis pruebas dirigidas pasaron con cero fallos, incluidas dos de RemoteViews y cuatro de capturas. Se revisaron español, inglés y portugués en claro y oscuro, y las variantes compactas con texto al 130 %. En Día litúrgico, «Mt 25, 31-46» cabe completo a 180 dp de ancho con el logo. Queda pendiente la comprobación en un teléfono físico.

La revisión visual independiente aprobó las capturas finales. Con la opción transparente activada, la legibilidad de la hora depende del fondo que elija la persona.

## Fecha y ciudad en Catholic1 2.5.20

El reloj muestra una fecha corta en el idioma de la app. La fecha completa queda disponible para el lector de pantalla. La zona del clima muestra la ciudad guardada, incluso cuando falta la temperatura, y abre los ajustes al tocarla.

«Usar mi ubicación» solicita solamente el permiso de ubicación aproximada cuando la persona toca el botón. El geocodificador de Android propone una ciudad que se guarda al confirmarla. El widget consulta el clima de esa ciudad y la búsqueda manual sigue disponible si la detección falla. El teléfono no se consulta periódicamente para obtener la ubicación.

La compilación y la prueba dirigida del reloj pasaron. Las capturas cubren ES, EN y PT en claro y oscuro, con domingo en formato de 12 h, ciudad larga, clima sin datos y widget sin ciudad. A 230 × 110 dp y texto al 130 %, fecha y controles caben. Los nombres de ciudad muy largos pueden verse abreviados y se anuncian completos. La detección de ubicación en un teléfono físico queda pendiente.

La revisión visual independiente aprobó las capturas en los tres idiomas. Confirmó que la hora, la fecha y los controles conservan su jerarquía y separación también en compacto.
