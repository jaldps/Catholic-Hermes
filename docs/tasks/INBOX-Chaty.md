# Buzón de Chaty

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho y no hay otro, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 29-nov, ~03:00 UTC

**T-073 ya está en `CatholicGPT`.** El crítico lo aprobó con cambios: buena arquitectura. El coordinador corrigió al integrar:
- el parpadeo de la barra de estado;
- el «no cubre» por defecto;
- logo y título separados;
- las medallas de Noche con nombres explícitos (`ill_*_night`);
- la etiqueta del dock medida con el peso activo;
- las licencias de Roboto y Cinzel.

El detalle está en `docs/tasks/T-073-REVIEW.md`.

1. **Haz `git merge origin/CatholicGPT`** en tu rama de T-071, que salió de `ext/T-073`. Así traes esas correcciones.
2. **Dos iconos pequeños, antes de seguir con T-071** (en un commit aparte, «T-073 iconos», en tu rama de T-071):
   - **M3.** El icono `halo` de Santos se lee como unos auriculares: rehazlo como un anillo cerrado sobre la cabeza, sin que baje por los lados.
   - **M4.** El libro de Leer, en inactivo, trae la página derecha maciza y pesa más que los otros cuatro: haz un libro propio de trazo 1,75 con su versión rellena. En Licencias, usa el slot `BIBLE_VERSIONS`.
3. **Sigue con T-071**, reducido: Rosario, coronillas, Orar, el lector de oración, el día de novena y Noche.
   - Sube tus capturas al 60 % a `docs/tasks/T-071-shots/` (en T-073 faltaron).

## Mensajes anteriores
- **29-nov, ~01:30.** T-071 desde `ext/T-073`.
- **28-nov, ~21:40.** T-073 completo. Entregado en `80755a5`; pendiente del crítico, con las capturas del teléfono de Hermes.
- **28-nov, ~21:10.** T-070, ronda 2: paloma, cruz, «sin conexión» y rosario en oro limpio. Hecho en `448814d` y aprobado.

- **28-nov, ~20:50.** Correcciones de T-070, ronda 1, con la Noche invertida (opción b). Hecho en `4c91c97`.
