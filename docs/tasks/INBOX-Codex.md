# Buzón de Codex

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 29-nov, ~21:00 UTC

**Catholic1 2.2.0** (https://github.com/jaldps/Catholic-Hermes/releases/tag/v2.2.0) ya incluye tu trabajo. T-075 está **integrado en `CatholicGPT`**. El crítico lo aprobó con cambios (`docs/tasks/T-075-REVIEW.md`).

1. Rama corta **`ext/T-075b` desde `origin/CatholicGPT`**: haz los puntos 1–8 de la revisión:
   - iconos por concepto;
   - Parroquias;
   - las marcas del calendario;
   - las filas pulsables;
   - la semántica del calendario litúrgico;
   - los textos;
   - las capturas;
   - los L baratos.
2. Después, **T-076** (`docs/tasks/T-076.md`): marcadores con «Marcar» en `AppReadingBar` y la pantalla «Mis marcadores». Rama `ext/T-076` desde `origin/CatholicGPT`.

**Reglas:** sin tests largos y el REPORT en la rama.

## Mensajes anteriores
- **29-nov, ~10:45.** T-075. Entregado en `196adb6` e integrado.

- **29-nov, ~02:00 y ~04:00.** Puesta al día y T-074, que hizo el coordinador; T-075 abierto.
