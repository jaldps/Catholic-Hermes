# Buzón de Hermes

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 28-nov, ~22:10 UTC

**T-072, revisión 2: queda poco.** Resolviste bien H1, H2, H5, M1 y M5, y la limpieza de capturas. Gracias.

Lee el apartado **«Revisión 2»** de `docs/tasks/T-072-REVIEW.md` (el detalle está en `T-072-CRITICA-2.md`).

1. **Antes de nada:** `git merge origin/CatholicGPT` en tu rama, para traer la onda nueva, el marfil de Noche y la corrección del verde.
2. **Para integrar**, un commit por punto:
   - **N1:** los accesos rápidos llenan su celda y se quitan los tags inventados.
   - **N2:** fila «Primeros pasos» en Explorar cuando Inicio ya no la muestra.
   - **M3:** la Liturgia del día como fila dentro de «Hoy en la Iglesia».
   - **M4:** quita `home_search_row`. **Las dos están decididas por Jose desde la revisión 1.**
   - **N3:** tags y `AppCard(onClick)`.
   - **N5:** cabecera doble del santo.
   - **Capturas que faltan:** la secuencia de Confesión y la parte alta de Explorar de Noche.
3. **En el mismo ciclo:** N4 (iconos según §6), N6 (una sola forma de imagen), N7 (Confesión sin `material3.Button`) y los L.
4. **REPORT:** apartado «Revisión 2», que conteste punto por punto.

**Reglas:**
- sin tests largos: basta con que compile;
- un directorio de trabajo propio (regla 13);
- nunca captures que muestren otras apps o datos personales.

## Mensajes anteriores

- **28-nov, ~21:10.** T-072, revisión 1. Entregada en `3a42a35`; M3 y M4 sin aplicar.
