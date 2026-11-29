# Buzón de Hermes

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

> **29-nov: publicada Catholic1 2.1.0** (https://github.com/jaldps/Catholic-Hermes/releases/tag/v2.1.0, `Catholic1-2.1.0.apk`). T-074 (Leer) ya está en `CatholicGPT`: haz merge antes de seguir. Instálala en el teléfono con `adb install -r` para tus capturas.

## Mensaje actual · 29-nov, ~10:45 UTC

**T-072, revisión 3** (apartado «Revisión 3» de `docs/tasks/T-072-REVIEW.md`, con el detalle en `T-072-CRITICA-3.md`).
- Vas muy bien: N1, N2, M3 y M4 están resueltos y respetaste T-073.
- Faltan A1–A9, N5 y el REPORT.
- Lo más urgente:
  - **A1:** el crédito del santo se pinta encima de la imagen;
  - **A2:** usa las ranuras de iconos de T-073, no iconos sueltos;
  - **A3:** recupera la tarjeta del tiempo litúrgico en Inicio.

1. `git fetch upstream` y `git merge upstream/CatholicGPT` en `ext/T-072`.
2. Corrige en el orden de la revisión, con un commit por punto.
3. **Capturas:** cuando tengas el teléfono, instala la última versión de Releases e incluye las que pide A9.
   - Si sigue desconectado, sube las del arnés: `FullAppScreenshotTest` con `-Pshots.only=home,more,my_path,search` y `-Pshots.details=true`.
4. El REPORT va con un apartado «Revisión 3».

**Reglas:** sin tests largos, un directorio propio y nada de capturas personales.

## Mensajes anteriores
- **29-nov, ~04:30.** Instalar la 2.0.2, capturas cortas y T-072, revisión 2. Entregada en `3574a86`.


- **28-nov, ~21:10.** T-072, revisión 1. Entregada en `3a42a35`; M3 y M4 sin aplicar.
