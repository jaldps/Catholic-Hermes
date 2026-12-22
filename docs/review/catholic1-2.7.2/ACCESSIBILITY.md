# Accesibilidad · Catholic1 2.7.2

Métodos: capturas con letra al 100, 130, 150 y 200 % (Robolectric y emulador), análisis automático de los nodos de
accesibilidad volcados con uiautomator en el emulador, e inspección estática. **TalkBack no se pudo escuchar**: queda en
[HARDWARE-PENDING.md](HARDWARE-PENDING.md).

## Comprobaciones

| Comprobación | Método | Resultado | Evidencia |
|---|---|---|---|
| Áreas táctiles visibles ≥ 48 dp en Inicio, Leer y Misa (gestos, 3 botones, noche, 130 % y 200 %) | volcado uiautomator, 18 pantallas, 2,625 px/dp | **PASS**: todos los nodos pulsables enteros miden ≥ 48 dp; los de menos altura (7–40 dp) son tarjetas recortadas por el borde del desplazamiento o el dock | `evidence/ci/run-51171494410/out-emulator/emulator/*_nodes.tsv` |
| Letra al 130 % en 320 × 640 | captura | PASS: sin textos cortados ni solapes en Inicio, Mi camino, Planes, Confesión y 101 preguntas | [screenshots/es320s130](screenshots/es320s130/) |
| Letra al 150 % en 430 × 932 | captura | PASS | [screenshots/es430s150](screenshots/es430s150/) |
| Letra al 200 % en recorridos críticos | captura | PARTIAL: legible y desplazable; en Misa la barra de lectura pasa a dos filas y tapa contenido (VIS-03); títulos de raíz muy grandes | [screenshots/es360s200](screenshots/es360s200/), `font20_mass.png` |
| Mi oratorio sigue el tamaño de letra del sistema | estática | PASS: `textZoom` = escala del sistema, de 85 a 200 % | `OratoryActivity.kt:124` |
| Animaciones reducidas | estática | PASS: la escena recibe `still` si `ANIMATOR_DURATION_SCALE = 0` | `OratoryActivity.kt:108` |
| Control de ganancia del amplificador con valor accesible | estática | PASS: `aria-valuetext` «N×» | `oratory.js:506` |
| Contraste del sistema de diseño | pruebas existentes `DesignContrastTest` (1) y `CompactBandContrastTest` (6), ejecutadas: 7 PASS | [run-51183077026](evidence/ci/run-51183077026/RUN.md) | — |
| Orden de lectura y etiquetas con TalkBack | — | **HARDWARE REQUIRED** | — |
| Navegación con teclado físico o mando | — | no evaluado | — |

## Hallazgos relacionados

- **VIS-01 (P2):** en Misa, la barra de lectura flotante tapa el botón de la guía; un usuario con lupa o letra grande lo encuentra peor todavía.
- **UI-01, UI-02 (P2):** con el teclado abierto, campos o botones quedan tapados en Confesión, Itinerarios y hojas inferiores.
- **UI-14 (P3, HW):** controles del Rosario a 5 dp de la barra del sistema, casi dentro del área de gestos.
- **VOZA-08 (P3):** el amplificador dice «Permite el micrófono en Ajustes» sin ofrecer el enlace.
- **TEO-04 (P2):** en Itinerarios, «Atrás» cierra el itinerario completo en lugar de volver al tema: desorienta especialmente con lector de pantalla.

Fichas completas en FUNCTIONAL-AUDIT.md, VISUAL-AUDIT.md, AUDIO-LATENCY.md y THEOLOGICAL-REVIEW.md.
