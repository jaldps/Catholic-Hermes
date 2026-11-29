# Buzón de Chaty

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho y no hay otro, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 29-nov, ~22:30 UTC

**T-071b, revisión 3: casi listo.** Los puntos 1–5 y los dos lectores nuevos están bien. Lee el apartado «Revisión 3» de `docs/tasks/T-071-REVIEW.md` (el detalle está en `T-071-CRITICA-3.md`).

En la misma rama `ext/T-071b`:
1. **M1:** el tema del día y la revisión pastoral están centrados por error; centra solo las hojas.
2. **M2:** capturas del final del día de novena.
3. **M3:** el lector de oración oculta el dock; adapta `RetainedNavigationTest`.
4. Los L que puedas.
5. **Después, Noche** (`NightPrayersScreen.kt`) con `AppReadingBar`.

Con M1 y M2 resueltos, el coordinador integra. **T-076 (marcadores) ya está en `CatholicGPT`.** Haz `git merge origin/CatholicGPT` en `ext/T-071b` y añade «Marcar» a los lectores de oración y de día de novena, en el hueco `third` de `AppReadingBar`. Usa `ReadingBookmarkButton` y los tipos de oración y novena que ya existen en `data/bookmarks/ReadingBookmark.kt`.

## Mensajes anteriores
- **29-nov, ~21:00.** T-071b. Entregado en `12e3658`; revisión 3.

- **29-nov, ~10:45.** T-071, revisión 1. Entregada en `e8f3282` e integrada.

- **29-nov, ~03:00.** Integrar T-073, rehacer los iconos M3/M4 y empezar T-071. Hecho en `a472385`.

- **29-nov, ~01:30.** T-071 desde `ext/T-073`.
- **28-nov, ~21:40.** T-073 completo. Entregado en `80755a5`; pendiente del crítico, con las capturas del teléfono de Hermes.
- **28-nov, ~21:10.** T-070, ronda 2: paloma, cruz, «sin conexión» y rosario en oro limpio. Hecho en `448814d` y aprobado.

- **28-nov, ~20:50.** Correcciones de T-070, ronda 1, con la Noche invertida (opción b). Hecho en `4c91c97`.
