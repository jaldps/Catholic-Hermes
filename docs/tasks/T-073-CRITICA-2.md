# Crítica T-073 · ronda 2 · commit local f581268 (sobre 5c065e0)

Revisión de solo lectura: el diff de f581268, las 24 capturas de `app/build/screenshots/app/` (Robolectric, 360 dp, sin barra de estado real) y el name table de los TTF.

**Veredicto: APROBADO CON CAMBIOS.** Todos los puntos de la ronda 1 que se pedían están resueltos. Quedan dos ajustes pequeños de marca en las decisiones nuevas (B1, B2) y un caso de entrada que solo el teléfono puede confirmar (R1).

## Puntos de la ronda 1

| Punto | Estado | Evidencia |
|---|---|---|
| **H1** | ✅ | `bannerUnderStatus: Boolean?` empieza en `null`, y una reclamación sin medir nunca cuenta (`apply()` usa `lastOrNull { it.measured }`). Además pasa a `null` fuera de pantalla: centro horizontal fuera de la ventana, lo que cubre la página vecina de un pager. `update` no hace nada si la reclamación no cambia, y `release` solo aplica si quitó algo. Al salir se restaura el valor anterior. |
| **M6** | ✅ | Por defecto `coversStatusBar = false`. Rosario solo reclama la barra cuando la lámina está medida bajo ella (`boundsInRoot`); `AppPanelHeader`, cuando está medido a todo el ancho y bajo la barra. Un panel lateral nunca la reclama. |
| **M1** | ✅ | `showLogo = root && sin Back`, y el tamaño del título sigue a `root`. «Buscar», con flecha, vuelve a `largeTitle` (`search_*_empty`); Licencias sigue en `title1`. |
| **M2** | ✅ | Hay 9 `ill_*_night` en `drawable/`, no queda ninguno en `drawable-night` y no se crea contexto. Todas las llamadas pasan por `AppStateIllustration`. |
| **M8** | ✅ | El ajuste se mide en SemiBold y se recuerda por etiqueta, estilo y ancho. |
| **M5** | ✅ | Name table: Roboto «Copyright 2011 The Roboto Project Authors (…roboto-classic)», licencia (nameID 14) `openfontlicense.org`. Cinzel «Copyright 2020 The Cinzel Project Authors», `scripts.sil.org/OFL`. Los TXT coinciden; las dos son OFL. |
| **L1** | ✅ | Los guiones se pintan como `AppDivider`, hay encabezados (PREAMBLE…) y los párrafos se unen. El lector se lee bien (`licenses_light_es_reader`). |
| **L2** | ✅ | `licenses_screen` va fijo fuera y `license_reader` dentro. |
| **L5, L6, L7** | ✅ | KDoc en su sitio, tag `nav_bible_versions`, imports limpios. |

## Decisiones nuevas del dueño

### B1 · Virgen completa bajo la fila de botones: CAMBIOS sugeridos (puerta del dueño)

- **Tamaño:** en la captura mide unos **64 × 77 dp** (x 655–800, y 150–325 px a 2,28) y el rostro unos 22 dp de ancho. Antes medía unos 100 × 150 dp visibles. Ahora ocupa más o menos un tercio del área: se lee como una pegatina en la esquina, no como la figura de marca de §5.1.
- **Depende de la barra de estado:** el alto lo fija `176 − (statusTop + 48) − 5,6`. Con una barra real de 40 a 48 dp, frente a unos 24 en la captura, en el teléfono quedará **unos 55–62 dp**.
- **Choque con la campana:** el borde superior del velo queda a unos 1 dp del círculo de la campana (Inicio).
- **El arranque:** el pie del busto termina en un corte difuminado que flota sobre el marino. La onda ya no lo recorta, y §5.1 dice «la onda la corta por abajo».
- **Opciones para el dueño:**
  - **a)** Aceptar el busto pequeño y fijarle un alto mínimo (por ejemplo 96 dp) que no dependa de `statusTop`.
  - **b)** Busto grande (unos 140 dp) arrancando bajo los botones y recortado por la onda solo en los hombros.
  - **c)** Bajar los botones del banner para que la Virgen ocupe la franja de la derecha desde arriba.
- **Recomendación del crítico:** b, o a con el alto mínimo.

### B2 · Símbolo y logotipo en la barra compacta: APROBADO CON CAMBIOS

- **Logotipo de 11 dp:** legible. En la captura «Catholic1» se lee a 2,28; en el teléfono (unos 3×) sale con 33 px de alto. Es aceptable como logo.
- **Símbolo de 20 dp:** el detalle de la Virgen y el libro se empasta en una mancha (`*_scroll300`, x 40–80). Hay que subirlo a 24 dp o quitarlo y dejar solo el logotipo.
- **De Día se pierde el «1» dorado:** `ColorFilter.tint(SrcIn)` tiñe todo el bitmap. Píxeles del «1» = `(12,40,72)`, marino. Contradice §5.1 y §3, que piden el «1» dorado. **Arreglo:** un asset `logo_wordmark_dark.png` en marino `#0D2E50` con el «1» dorado, sacado del SVG del dueño, sin tinte.
- **En los detalles:** el bloque aparece también tras la flecha (`LumenKit.kt:309-316`).
  - Contradice la regla 6.2 de la ronda 1: logo solo en las raíces.
  - Reduce el título de detalle de unos 216 a unos **140 dp**: 360 − 62 − 72 − 86. Los títulos largos («101 preguntas…») se cortarán.
  - **Recomendación:** mostrar el bloque solo sin Back, o confirmarlo con el dueño.
- **Separación:** «Catholic1 Inicio» se lee como una sola frase. Subir el espacio de 10 a 14–16 dp o poner un filete vertical de 1 × 16 dp en `line`.

### M7 · Tarjeta destacada de noche `#2A333B`: APROBADO

- **Color:** medido `(43,51,59)`, coincide.
- **Contraste:** texto 10,3:1, secundario 6,1:1. Frente al lienzo 1,36:1 (la superficie normal da 1,12), así que destaca más que las demás tarjetas, como debe una tarjeta destacada.
- **Matiz:** cálido y poco saturado, correcto. **L:** el pozo del icono sigue en marino `#1D2D44` (1,08:1 sobre la tarjeta) y queda como un cuadrado frío dentro de la tarjeta cálida. Mejor el pozo en `#33393D`, o mezclar un 10 % hacia el oro también en el pozo.
- **De Día:** el baño marfil está bien (`my_path_light`).

## Regresiones y riesgos nuevos

- **R1 (M, confirmar en el teléfono) · Posible parpadeo al entrar en una pantalla.** Con `null` inicial, en una navegación sin animación (o con reducir movimiento) queda un fotograma sin reclamación medida:
  - `apply()` cae al valor por defecto: iconos oscuros de Día y el velo se compone;
  - un fotograma después vuelve al banner.
  - Resultado posible: un parpadeo de unos 16 ms del velo marfil y de los iconos sobre la cabecera marina.
  - **Arreglo barato:** en `apply()`, si no hay ninguna reclamación medida pero sí alguna sin medir, conservar el último estado aplicado en vez de volver al valor por defecto.
- **R2 (L) · Desalineación en la tarjeta destacada.** El pozo del icono queda unos 2 dp a la derecha de los pozos del grupo «Secciones» (x 80 frente a 76 px).
- **R3 (L) · Documento desactualizado.** `T-073-REVIEW.md` dice «Apache 2.0 y OFL» para M5, pero las dos son OFL. También pone M7 como «pendiente», cuando ya está decidida (`#2A333B`).
- **R4 (L) · Captura que no enseña lo que dice.** `more_*_licenses_entry` sigue sin mostrar la fila «Licencias» (queda bajo el dock); falta desplazar más.

Pendiente de Chaty, como ya se sabe: M3 (`halo`) y M4 (Leer; Licencias aún usa `Icons.Outlined.MenuBook`).

## Solo el teléfono puede confirmar

- R1 al entrar en cada pestaña;
- el tamaño real de la Virgen con la barra de estado del teléfono (B1);
- la nitidez del símbolo de 20 dp (B2);
- la subida lenta en Inicio, Orar y el Vía Crucis (H1).
