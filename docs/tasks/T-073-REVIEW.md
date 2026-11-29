# T-073 · Revisión 1 (crítico independiente y coordinador, 29-nov)

**Veredicto: APROBADO CON CAMBIOS.** Se integra en `CatholicGPT`. El detalle está en [`T-073-CRITICA-1.md`](T-073-CRITICA-1.md).

La arquitectura es buena:
- un solo controlador para la barra de estado;
- iconos registrados en contorno y relleno, sin la sustitución por reflexión;
- medallas fieles a los SVG aprobados;
- Licencias reutiliza los créditos existentes;
- el botón destructivo está bien contrastado;
- ningún `testTag` perdido.

## Lo que corrige el coordinador al integrar

Para no frenar T-071, estos los corrige el coordinador:

| Punto | Problema | Arreglo |
|---|---|---|
| **H1** | El banner reclamaba la barra de estado antes de medirse; un banner precargado fuera de pantalla hacía parpadear el velo y los iconos | El estado empieza sin medir; solo cuentan las reclamaciones ya medidas |
| **M1** | «Raíz sin flecha» decidía también el tamaño del título | Se separa «mostrar logo» del estilo del título |
| **M2** | La medalla de Día/Noche se cacheaba con la misma clave | Recursos `ill_x_night` explícitos, sin un contexto por ilustración |
| **M5** | Faltaban las licencias de Roboto y Cinzel | Se añaden: Apache 2.0 y OFL |
| **M6** | Rosario y otros reclamaban la barra por defecto | Por defecto, «no cubre» |
| **M8** | La etiqueta del dock cambiaba al seleccionarla | Se mide siempre con el peso de la activa |
| L1, L2, L5, L6 y L7 | Pulido | Se corrigen |

Al mismo tiempo entran las dos decisiones del dueño del 29-nov:
- **la Virgen completa**, bajo los botones del banner;
- **el logo Catholic1 pequeño en la barra compacta**.

## Para Chaty (pequeño, antes de seguir con T-071)

- **M3.** El icono `halo` de Santos se lee como unos auriculares. Rehazlo como un anillo cerrado sobre la cabeza, sin que baje por los lados.
- **M4.** En Leer, el libro inactivo trae la página derecha maciza y pesa más que los otros cuatro. Haz un libro propio de trazo 1,75 con su versión rellena. En Licencias usa el slot `BIBLE_VERSIONS`.
- **L12.** En las próximas entregas, sube tus capturas al 60 % a `docs/tasks/T-0NN-shots/`.

## Pendiente de decisión del dueño

- **M7.** De Noche, la tarjeta destacada lleva un baño marfil al 8 % que da `#283545`: tiene buen contraste, pero se ve fría. ¿Se acepta o se cambia por un tono cálido?

## Solo se puede confirmar en el teléfono (capturas de Hermes, T-069)

- el velo bajo la hora con la muesca;
- el desplazamiento lento en Inicio, Orar y el Vía Crucis;
- la franja bajo el dock, con gestos y con tres botones;
- el final de la hoja de Apariencia;
- el cambio de Día a Noche con una medalla a la vista;
- el dock al 130 %.
