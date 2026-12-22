# Auditoría visual y de márgenes · Catholic1 2.7.2

## Cómo se obtuvieron las capturas

| Fuente | Qué es | Dónde |
|---|---|---|
| Robolectric en GitHub Actions (`FullAppScreenshotTest`, `MassSourceGuideShotTest`) | La app compuesta como en `MainActivity`, a tamaños exactos en dp, con datos sintéticos y fecha fija del 25-oct-2026 | [screenshots/](screenshots/) |
| Emulador Android 14 (Pixel 6, 1080 × 2400, 411 × 914 dp) | La APK de depuración real, navegada con uiautomator: gestos, 3 botones, noche, letra 130 % y 200 % | [evidence/ci/run-51171494410/out-emulator/emulator/shots/](evidence/ci/run-51171494410/out-emulator/emulator/shots/) |

Matriz cubierta (15 tandas, 93 capturas únicas tras quitar duplicados; las cuatro identidades guardadas producen hoy píxeles
idénticos, comprobado por MD5, como pide AGENTS.md):

| Tanda | Tamaño | Idioma | Tema | Texto | Otros | Pantallas |
|---|---|---|---|---|---|---|
| es411 | 411 × 891 | ES | día y noche | 100 % | — | Inicio, Mi camino, Orar, Planes, Confesión |
| en360 | 360 × 800 | EN | día y noche | 100 % | — | Inicio, Mi camino, Planes, Santos |
| pt380 | 380 × 840 | PT-BR | día y noche | 100 % | — | Inicio, Mi camino, Doctrina, Santos |
| es320s130 | 320 × 640 | ES | día y noche | 130 % | — | Inicio, Mi camino, Planes, Confesión, 101 preguntas |
| es430s150 | 430 × 932 | ES | día y noche | 150 % | — | Inicio, Mi camino, Doctrina, Rosario |
| es360s200 | 360 × 800 | ES | día | **200 %** | — | Inicio, Mi camino, Planes, Orar |
| esland | 891 × 411 y 800 × 360 | ES | día y noche | 100 % | horizontal | Inicio, Mi camino, Planes, Doctrina |
| eslandnav | 891 × 411 y 800 × 360 | ES | noche | 100 % | barra de navegación a la izquierda, recorte a la derecha | Inicio, Mi camino |
| eslandime | 891 × 411 y 800 × 360 | ES | día | 100 % | teclado abierto | Buscar, Confesión |
| estab | 800 × 1280 | ES | día y noche | 100 % | tableta | Inicio, Mi camino, Biblia |
| massguide | 411 × 891 | ES, EN, PT | día y noche | 100 % | — | Misa: fuente, API, guía, selector, Palabra del Papa |
| emulador | 411 × 914 | EN | día y noche | 100, 130, 200 % | gestos y 3 botones | Inicio, Leer, Misa |

Limitaciones: la tanda PT de 380 dp falló en la identidad retirada «sanctuary» por un error del arnés de Robolectric
(`performMeasureAndLayout called during measure layout`), no de la app; las capturas de las demás identidades sí se
generaron. En el emulador la rotación a horizontal no se aplicó (las capturas «land_*» salen en vertical). Las pruebas de
captura específicas de Planes, Mi camino y Tableta escriben en otra carpeta y no aportaron imágenes. Animaciones reducidas:
solo por inspección (la escena lee `ANIMATOR_DURATION_SCALE`; Robolectric congela el movimiento).

## Hallazgos visuales nuevos de esta auditoría

### VIS-01 · P2 · El botón dorado «Cómo seguir la Misa» queda bajo la barra de lectura flotante
1. ID: VIS-01
2. Severidad: P2 (es la entrada principal de la guía de §7 y el encargo pide su «visibilidad»)
3. Pantalla: Leer → Misa
4. Ruta: Leer → Misa (primera vista, sin desplazar)
5. Pasos: abrir Misa en un teléfono de 411 × 914 dp, con navegación por gestos o por 3 botones.
6. Esperado: el botón dorado se ve entero en la primera pantalla, separado del selector de fuente y de la barra de lectura.
7. Observado (emulador): con gestos, el botón asoma a medias, cubierto por el degradado y la barra «1st reading ▸»; con
   3 botones queda casi oculto (solo una franja dorada). Con letra al 200 % ni siquiera aparece y la barra tapa la etiqueta
   «Advent». La primera pantalla no muestra ninguna lectura.
8. Evidencia: [nav_gesture_mass.png](evidence/ci/run-51171494410/out-emulator/emulator/shots/nav_gesture_mass.png),
   [nav_threebutton_mass.png](evidence/ci/run-51171494410/out-emulator/emulator/shots/nav_threebutton_mass.png),
   [font20_mass.png](evidence/ci/run-51171494410/out-emulator/emulator/shots/font20_mass.png); prueba de regresión
   `SuggestionGospelJumpTest.aRequestOpensTheGospelOnceAndANewRequestOpensItAgain` falla en 2.7.2 al no encontrar la primera
   lectura arriba (REGRESSION-TESTS.md).
9. Archivo: `ui/screens/BibleScreen.kt` (página de Misa y `AppReadingBar`), `MassBeginnerGuide.kt`
10. Causa probable: en 2.7.2 se añadieron el acceso a la guía y su separación del selector por encima de las lecturas, y la
    tarjeta del día con imagen ocupa casi media pantalla; la barra de lectura flotante se pinta encima del final visible.
11. Solución: reservar en el `LazyColumn` un espacio superior igual a la altura de la barra de lectura más el dock (en lugar
    de dejar que la barra tape contenido), y compactar la tarjeta del día en Misa (imagen de 120 dp o sin imagen cuando ya se
    está en la página de Misa). Alternativa: llevar «Cómo seguir la Misa» a la barra de lectura como acción secundaria.
12. Riesgo: bajo–medio (afecta al desplazamiento inicial y a los saltos de lectura).
13. Esfuerzo: S–M
14. Dependencias: UI-09 (helper de margen final).
15. Aceptación: en 360 × 640, 411 × 914 y 430 × 932 dp, con gestos y 3 botones, el botón dorado está entero por encima de la
    barra de lectura y la prueba `SuggestionGospelJumpTest` vuelve a pasar.

### VIS-02 · P3 · En tableta el banner no llega al borde izquierdo
1. ID: VIS-02 · 2. P3
3. Pantalla: Inicio (y todas las raíces) en tableta de 800 dp
4. Ruta: abrir la app en tableta
5. Pasos: ancho ≥ 600 dp, vertical.
6. Esperado: el banner de 176 dp ocupa todo el ancho, como en teléfono (AGENTS.md: «The Catholic1 banner is 176 dp… on every screen»).
7. Observado: queda una franja vacía de unos 80 dp a la izquierda del banner, sobre el carril de navegación, y el carril
   flota a media altura sin relación con el banner.
8. Evidencia: [estab/home_lumen_light_es_w800_h1280.png](screenshots/estab/home_lumen_light_es_w800_h1280.png)
9. Archivo: diseño de raíz con `NavigationRail` (`ui/MainApp.kt`, `AppKit.kt`)
10. Causa: el banner se dibuja dentro del área de contenido, a la derecha del carril.
11. Solución: dibujar el banner a sangre completa detrás del carril, o anclar el carril bajo el banner.
12. Riesgo: bajo. 13. Esfuerzo: S. 14. Dependencias: ninguna.
15. Aceptación: captura de tableta sin franja vacía.

### VIS-03 · P3 · Con letra al 200 % la barra de lectura de Misa cubre contenido y pierde el botón de audio a la derecha
1. ID: VIS-03 · 2. P3
3. Pantalla: Leer → Misa
5. Pasos: letra del sistema al 200 %.
7. Observado: la barra pasa a dos filas (selector y botón de reproducción centrado) y tapa la etiqueta del tiempo litúrgico.
   Funciona, pero ocupa unos 140 dp sobre el dock.
8. Evidencia: [font20_mass.png](evidence/ci/run-51171494410/out-emulator/emulator/shots/font20_mass.png)
9–15. Ligado a VIS-01: misma solución (reservar su altura) y misma prueba de aceptación con letra al 200 %.

## Márgenes inferiores y gestos (§8)

El análisis transversal de AppSheet, AppPageLayout, AppReadingBar, AppDockInset, diálogos, hojas y teclado está en
[notas/ui.md](notas/ui.md), con el cálculo de holguras en dp para gestos (barra de 16 dp) y 3 botones (48 dp):

- El dock ocupa 82 dp + barra del sistema: **98 dp con gestos y 130 dp con 3 botones**. Un velo opaco cubre los 24 dp sobre
  el dock.
- Las hojas `AppSheet` reservan 52 dp (gestos) o 68 dp (3 botones) sin teclado: correcto (PASS).
- **UI-09 (problema sistémico):** cada pantalla calcula su propio margen final (24, 32, 40 o 104 dp) con dos convenciones.
  Propuesta: un único helper `Modifier.appEndPadding()` y un `contentPadding` común para listas, en lugar de parches.
- **UI-01 y UI-02 (P2):** con el teclado abierto se suman dock y teclado en Confesión e Itinerarios, y las hojas en vertical no
  reservan sitio para el teclado (quedan tapados «Registrar victoria» y «Empezar» de las coronillas).
- **UI-14 (P3, HW):** los controles del Rosario y coronillas quedan a 5 dp de la barra, casi en el área de gestos.

Las coordenadas medidas en el emulador para cada nodo (texto, descripción y límites en píxeles, 2,625 px por dp) están en
los archivos `*_nodes.tsv` junto a cada captura. Medida que sostiene VIS-01, con 3 botones
([nav_threebutton_mass_nodes.tsv](evidence/ci/run-51171494410/out-emulator/emulator/nav_threebutton_mass_nodes.tsv)):
la etiqueta «How to follow Mass» ocupa y = 1864–1922 px y el selector «Jump to reading · 1st reading» de la barra flotante
empieza en y = 1881 px: **41 px (≈ 16 dp) de la etiqueta quedan debajo de la barra**. Las etiquetas del dock terminan en
y = 2218 px con 3 botones y 2281 px con gestos.

Observación en vivo del emulador el 22-dic-2026 (Vatican News real, inglés): la página de Misa mostró «Some readings may be
missing here. Check your parish missal or try the other source.» Coincide con la familia de fallos de clasificación de
encabezados (MISA-01 a MISA-03 y MISA-06; el 22-dic el salmo es el cántico de 1 Sm 2).

## Hallazgos de interfaz (márgenes, Mi camino, Mi oratorio y Planes)

| ID | Sev. | Hallazgo | Ficha |
|---|---|---|---|
| UI-01 | P2 | Dock + teclado sumados en Confesión e Itinerarios | [notas/ui.md](notas/ui.md) |
| UI-02 | P2 | Hojas en vertical sin espacio para el teclado | [notas/ui.md](notas/ui.md) |
| UI-03 | P2 | Guardar un ambiente sin nombre puede sobrescribir otro | [notas/ui.md](notas/ui.md) |
| UI-04 | P2 | Mi oratorio no gestiona el teclado (HW) | [notas/ui.md](notas/ui.md) |
| UI-05 a UI-15 | P3 | Ver la tabla completa en FUNCTIONAL-AUDIT.md | [notas/ui.md](notas/ui.md) |

## Crítica visual profesional (§20)

Valoración como producto católico internacional premium, con la evidencia de las capturas:

**Lo que está a la altura**
- Identidad coherente y serena: azul marino, oro y marfil; banner con la Virgen recortado por la onda, sin parches.
  Tipografía bien jerarquizada (Plus Jakarta Sans en títulos, Inter en interfaz) y superficies opacas legibles.
- El modo noche mantiene la jerarquía y el contraste sin brillos ([esland/my_path_lumen_dark…](screenshots/esland/my_path_lumen_dark_es_w800_h360.png)).
- La horizontal de Mi camino aprovecha el ancho con dos columnas bien proporcionadas.
- La hoja «Cómo seguir la Misa» es clara para un principiante: botón dorado con texto azul (cumple la regla del oro), párrafos
  cortos y una estructura de cinco partes. Dice expresamente que «los textos y las posturas pueden variar según el lugar», por
  lo que no se presenta como un misal oficial universal ([massguide/es_day_guide.png](screenshots/massguide/es_day_guide.png)).
- Con letra al 130 % en 320 dp, Mi camino sigue siendo legible y sin solapes ([es320s130](screenshots/es320s130/)).

**Lo que no está a la altura**
- **La página de Misa empieza con demasiado adorno antes de lo esencial** (VIS-01): una gran imagen de la Última Cena, la
  fecha, el tiempo litúrgico y el selector de fuente consumen la primera pantalla; la guía queda tapada y ninguna lectura se
  ve. Para quien quiere rezar con las lecturas, la jerarquía está invertida.
- La barra de lectura flotante, con su degradado, compite con el contenido en lugar de acompañarlo.
- Con letra al 200 % los títulos de raíz («Planes de lectura») ocupan media pantalla; es correcto como accesibilidad, pero
  convendría un tamaño de título máximo para las raíces.
- En tableta, el banner partido y el carril flotante (VIS-02) restan acabado.

Recomiendo correcciones puntuales (VIS-01, VIS-02, UI-09), no un rediseño.
