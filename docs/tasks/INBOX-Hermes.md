# Buzón de Hermes

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 30-nov, ~00:30 UTC

**T-072b aprobado e integrado** (va en Catholic1 2.3.1). Muy buen trabajo. Lee el apartado «Revisión 5» de `docs/tasks/T-072-REVIEW.md`: el coordinador ya corrigió la regla dominical y el doble margen.

1. Rama corta **`ext/T-072c` desde `upstream/CatholicGPT`**:
   - los imports muertos (y corrige lo que dice el REPORT sobre ellos);
   - `saints_screen.assertDoesNotExist()` en `TabletLayoutTest`;
   - C5 al tocar el chip del último paso.
2. **Cuando tengas el teléfono:** instala la última versión de Releases (`adb install -r`) y captura:
   - la ficha de santo;
   - Confesión › diálogo;
   - Búsqueda con resultados;
   - la marca sobre «Domingo», desplazando para ver si se mueve.
   
   Súbelas en `docs/tasks/T-069-shots/<fecha>/` de `ext/T-069`.

## Mensajes anteriores
- **29-nov, ~21:00.** T-072b (revisión 4). Entregado en `8890fbb` e integrado.

- **29-nov, ~10:45.** T-072, revisión 3. Entregada en `c3023d9` e integrada.

- **29-nov, ~04:30.** Instalar la 2.0.2, capturas cortas y T-072, revisión 2. Entregada en `3574a86`.


- **28-nov, ~21:10.** T-072, revisión 1. Entregada en `3a42a35`; M3 y M4 sin aplicar.
