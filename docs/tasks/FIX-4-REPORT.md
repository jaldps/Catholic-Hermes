# FIX-4 · Decisiones de Jose y contenido nuevo

Base `7f38f124` de `origin/CatholicGPT`. Rama `ext/fix-4-codex`.

## Avance 1 · Nombres y ritual

- El dock usa el título canónico de cada destino. Orar, Leer, Mi camino y Explorar comparten título con su pantalla raíz. Inicio conserva «¡Bienvenido!», según la decisión D3. El dock admite dos líneas y ajusta el tamaño de las palabras que no caben en su ancho.
- Inicio, Mi camino y el widget usan «Tentaciones y victorias» y sus equivalentes EN/PT-BR. El widget conserva sus dimensiones y muestra el título en hasta dos líneas.
- Inicio y Orar usan el mismo título para «Ritual de la noche», «Night ritual» y «Ritual da noite».
- Compilación Kotlin y test `catholic1DockMatrix` aprobados. El arnés verifica los nombres y su visibilidad en 16 configuraciones, con 12 cruces de idioma, ancho y tamaño de texto. Los cuatro extras cubren la apariencia y el color del dock. [360 dp](fix-4-shots/dock-360.webp) · [411 dp](fix-4-shots/dock-411.webp).
- La referencia anterior generó los 16 PNG. La comprobación auxiliar de su ruta esperaba otra carpeta y devolvió error. Las láminas usan los PNG reales escritos en `app/build/screenshots/app`.
