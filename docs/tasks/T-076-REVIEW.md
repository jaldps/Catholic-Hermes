# T-076 · Revisión 1 (crítico, 29-nov · `ext/T-076` @ `0ba2567`)

**APROBADO CON CAMBIOS. INTEGRADO en `CatholicGPT`** (Catholic1 2.3.0). El detalle está en [`T-076-CRITICA-1.md`](T-076-CRITICA-1.md).

**Bien:**
- **Datos seguros:** DataStore, sin tocar Room, referencias estables, `decode` tolerante y sin riesgo de cierre.
- **Copia de seguridad compatible en los dos sentidos.**
- **Capa compartida aditiva.**
- **Un solo oro.**
- **«Mis marcadores»:** banner de detalle, quitar accesible y estado vacío con medalla.
- Las ediciones en los archivos de Hermes y Chaty son mínimas.

**Para Codex en `ext/T-076b`, desde `origin/CatholicGPT`:**
1. **M1:** a 360 dp con la letra al 100 %, la barra de la Biblia se parte en dos filas.
   - El botón a 48 dp, no 52.
   - El umbral a unos 320–330 dp, con la abreviatura del libro.
   - Capturas a 360 dp al 100 % y a 320 dp al 130 %.
2. **M2:** al importar, valida solo la forma: `kind` no vacío y 4 KB como máximo. **Ignora los tipos desconocidos**, para que una copia hecha con una versión futura no se rechace entera.
3. **M3:** compón el título de cada marcador al mostrarlo, en el idioma actual: el libro según su `bookId`, «§n · sección» y el título del catálogo.
4. **M4:**
   - un aviso «Marcador quitado · Deshacer», que conserve la fecha;
   - un aviso «Marcado · Ver» al guardar.
5. **M5:**
   - un nombre estable que incluya el objetivo («Marcar San Juan 1,3», «Marcar §27»);
   - `Role.Switch` con `toggleableState`, y «Marcado» o «Sin marcar» como estado.
6. **M6:** el estado vacío con un botón «Abrir la Biblia», y el texto «Toca el icono de marcador al leer…».
7. **M7:**
   - la fila de Mi camino, al **final** de «Secciones»;
   - sube el arnés de capturas;
   - recaptura por el camino Leer → Mis marcadores, con el dock en Leer.
8. **L, los baratos:**
   - el versículo y el título calculados al tocar;
   - las novenas con `ROSARY`;
   - al combinar, gana el más reciente;
   - los marcadores en el texto de la copia;
   - un aviso si falla el guardado;
   - un test rápido del códec (una sola clase).

---

# Revisión 2 (crítico, 30-nov · `ext/T-076b` @ `9753fda`)

**APROBADO CON CAMBIOS. INTEGRADO en `CatholicGPT`** (Catholic1 2.4.0). Los siete puntos medios de la ronda 1 están resueltos y los datos siguen seguros. El detalle está en [`T-076-CRITICA-2.md`](T-076-CRITICA-2.md).

- **M8 (regresión):** tocar la pestaña del dock no volvía a la raíz después de abrir un marcador. **Lo corrigió el coordinador al integrar:** la clave del lector se renueva al tocar una pestaña desde «Mis marcadores».

**Para Codex (no urgente, en `ext/T-076c`):**
- **L10:** el aviso «Marcado · Ver» casi no se ve de día sobre la hoja blanca. Añade un filete `line` de 1 dp o usa la superficie `brand`.
- **L11:** quita el aviso «Marcador restaurado», porque la fila ya reaparece sola.
- **L12:** subtítulo para la fila de Mi camino: «Lecturas guardadas de la Biblia, el Catecismo y la oración».
- **L14:** los avisos de marcador también en los lectores de oración y de novena, que ya tienen «Marcar». Añade PRAYERS a esa condición en `MainApp`.
