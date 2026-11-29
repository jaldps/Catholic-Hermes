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
| **M5** | Faltaban las licencias de Roboto y Cinzel | Se añaden; **las dos son OFL**: la tabla de nombres de los TTF de Roboto lo confirma |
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

## Decisiones del dueño (29-nov)

- **M7.** De Noche, la tarjeta destacada lleva un **tono cálido** (`#2A333B`). El contraste del texto es de 10,3:1 y 6,1:1.
- **Virgen grande**, de unos 140 dp, bajo la fila de botones y cortada por la onda a la altura de los hombros.
- **Barra compacta** con el símbolo (24 dp) y el logotipo marino con el «1» dorado (`logo_wordmark_navy.png`, sin tinte), a 14 dp del título.

## Ronda 2 del crítico ([`T-073-CRITICA-2.md`](T-073-CRITICA-2.md))

**APROBADO CON CAMBIOS.** Los cambios ya están aplicados:
- B1, la Virgen grande;
- B2, el símbolo a 24 dp, el logotipo marino y la separación de 14 dp;
- R1: con reclamaciones sin medir, se conserva el estado aplicado y no hay parpadeo al entrar.

Quedan para pulir R2 (el icono de la tarjeta destacada, 2 dp a la derecha) y el pozo del icono de esa tarjeta, que de Noche sigue frío. **T-073 queda CERRADO** salvo los iconos M3 y M4, que Chaty hace antes de T-071.

## Solo se puede confirmar en el teléfono (capturas de Hermes, T-069)

- el velo bajo la hora con la muesca;
- el desplazamiento lento en Inicio, Orar y el Vía Crucis;
- la franja bajo el dock, con gestos y con tres botones;
- el final de la hoja de Apariencia;
- el cambio de Día a Noche con una medalla a la vista;
- el dock al 130 %.
