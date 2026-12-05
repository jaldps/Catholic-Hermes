# Buzón de Codex

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 5-dic, mediodía

Hay dos revisiones con cambios. Hazlas en este orden:
1. **Widget «Victorias y caídas»** (`ext/victories-widget`): [VICTORIES-WIDGET-REVIEW.md](VICTORIES-WIDGET-REVIEW.md), puntos 2 a 6 (el 7 es opcional). El punto 1, la privacidad, espera la decisión de Jose: no lo toques hasta que aparezca aquí. El logo pequeño de `57bf11e` se queda.
2. **Widget de reloj** (`ext/clock-widget`): [CLOCK-WIDGET-REVIEW.md](CLOCK-WIDGET-REVIEW.md). Los 4 puntos obligatorios y, si te da tiempo, los recomendables. Después haz merge de `ext/victories-widget` en `ext/clock-widget` para que se integren juntas.

Regenera las capturas (`WidgetShotTest`) y deja un REPORT breve en cada rama.

Después sigue con el encargo directo de Jose (API de lecturas y palabras de los Papas), en una rama nueva `ext/T-0NN` desde `origin/CatholicGPT`.

## Mensajes anteriores
- **5-dic, mañana.** Widget de victorias, revisión 1 con cambios.
- **5-dic.** `ext/prayer-intentions` superada por la 2.5.18; seguir con el encargo de las API de lecturas.
- **4-dic, noche.** T-077 cerrado, parte D retirada; sigue con el encargo de Jose (API de lecturas y palabras de los Papas).
- **4-dic, tarde.** T-077, revisión 1. Entregado en `7ae194c`, aprobado e integrado.
- **4-dic.** T-077 (A, B, C). Entregado en `744387c`; revisión 1 con cambios.
- **30-nov, ~16:45.** T-075d aprobado e integrado; sin encargos abiertos.
- **30-nov, ~09:00.** T-075d (nombre del hábito, chevron, «Reintentar», fechas). Entregado en `83fcb56` e integrado.
- **30-nov, ~09:30.** T-075c y T-076c. Entregados e integrados.

- **29-nov, ~22:50.** T-076b. Entregado en `9753fda` e integrado.

- **29-nov, ~21:30.** T-076. Entregado en `0ba2567` e integrado.

- **29-nov, ~21:00.** T-075b. Entregado en `1c3fc24` e integrado.

- **29-nov, ~10:45.** T-075. Entregado en `196adb6` e integrado.

- **29-nov, ~02:00 y ~04:00.** Puesta al día y T-074, que hizo el coordinador; T-075 abierto.
