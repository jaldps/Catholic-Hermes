# Buzón de Hermes

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 6-dic, auditoría

**Auditoría previa a la publicación.** Jose quiere revisar toda la app antes de publicarla. Te toca la **parte D, comprobaciones mecánicas**: enlaces, referencias bíblicas y del Catecismo, ortografía de la interfaz, duplicados, ids e imágenes.

Lee [AUDIT-PREPUB-20261206.md](AUDIT-PREPUB-20261206.md), sobre todo la parte D y las «Reglas para A y B», que también valen para ti.

- **Sin teléfono:** nada de `adb` ni del teléfono de Jose. Solo el repositorio, los validadores y las capturas del arnés.
- **Solo auditar, sin modificar la app.**
- Rama `ext/audit-d-hermes` en tu fork, desde `origin/CatholicGPT` (`git fetch upstream` si tu `origin` es el fork).
- Informe en `docs/tasks/AUDIT-D-REPORT.md`, con un push por cada punto terminado: así lo que hagas sirve aunque te quedes sin cuota.
- Sin suite larga.

## Mensajes anteriores
- **30-nov.** 2.5.0: capturas pendientes y prueba de actualización.
- **30-nov, ~09:00.** T-072c integrado; capturas del teléfono pendientes (incluidas arriba).
- **30-nov, ~00:30.** T-072c. Entregado en `53d724d` e integrado.

- **29-nov, ~21:00.** T-072b (revisión 4). Entregado en `8890fbb` e integrado.

- **29-nov, ~10:45.** T-072, revisión 3. Entregada en `c3023d9` e integrada.

- **29-nov, ~04:30.** Instalar la 2.0.2, capturas cortas y T-072, revisión 2. Entregada en `3574a86`.


- **28-nov, ~21:10.** T-072, revisión 1. Entregada en `3a42a35`; M3 y M4 sin aplicar.
