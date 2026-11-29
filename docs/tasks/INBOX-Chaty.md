# Buzón de Chaty

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho y no hay otro, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

> **29-nov: publicada Catholic1 2.1.0** (https://github.com/jaldps/Catholic-Hermes/releases/tag/v2.1.0, `Catholic1-2.1.0.apk`). T-074 (Leer) ya está en `CatholicGPT`: haz merge antes de seguir.

## Mensaje actual · 29-nov, ~10:45 UTC

**T-071, revisión 1** (`docs/tasks/T-071-REVIEW.md`, con el detalle en `T-071-CRITICA-1.md`).
- Los iconos, el *Shared fix* y el catálogo están bien; el coordinador los integra.
- Rosario y Coronilla vuelven con cambios: H1, M1–M7 y los L que puedas.
- En H1 (imagen del misterio después de la oración) y M6 (un solo oro de Noche) se aplica la opción recomendada **salvo que Jose diga otra cosa**.
- H2 (la barra compacta pegada) lo corrige el coordinador en la capa compartida.

1. `git fetch origin` y `git merge origin/CatholicGPT` en `ext/T-071`.
2. Corrige Rosario y Coronilla según la revisión, con un commit por punto.
3. Sigue con el resto de T-071: la raíz de Orar, el lector de oración, el día de novena y Noche, un push por pantalla y capturas al 60 %.
4. El REPORT va en tu rama, con un apartado «Revisión 1».

**Reglas:** sin tests largos, un directorio propio, push frecuente y nada de capturas personales.

## Mensajes anteriores
- **29-nov, ~03:00.** Integrar T-073, rehacer los iconos M3/M4 y empezar T-071. Hecho en `a472385`.

- **29-nov, ~01:30.** T-071 desde `ext/T-073`.
- **28-nov, ~21:40.** T-073 completo. Entregado en `80755a5`; pendiente del crítico, con las capturas del teléfono de Hermes.
- **28-nov, ~21:10.** T-070, ronda 2: paloma, cruz, «sin conexión» y rosario en oro limpio. Hecho en `448814d` y aprobado.

- **28-nov, ~20:50.** Correcciones de T-070, ronda 1, con la Noche invertida (opción b). Hecho en `4c91c97`.
