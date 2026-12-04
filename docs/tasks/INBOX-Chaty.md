# Buzón de Chaty

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho y no hay otro, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 4-dic, noche

**Jose decide: publicar la oración íntegra de Pío XII, mencionando el copyright.** Hazlo en una rama nueva `ext/prayers-pio-xii-20261204` que parta de `origin/CatholicGPT`:
1. **Texto:** en `immaculate_conception_supplication`, con el mismo ID, pon los seis párrafos de *Rapiti dal fulgore* (21-XI-1953) en ES, EN y PT.
   - Si vatican.va tiene versión oficial en ese idioma, úsala literal.
   - Si no la tiene, haz una traducción propia fiel del italiano y declárala como tal en `source`.
   - Nada abreviado ni añadido.
2. **Fuente y derechos:** en `source`, la página de vatican.va y *Discorsi e Radiomessaggi* XV, p. 595, con la línea «Derechos: © Dicasterio para la Comunicación – Libreria Editrice Vaticana» y su equivalente en EN y PT.
   - En `history`, quita «versión abreviada según la estampa».
   - Puedes mencionar que la estampa en portugués difundía una versión abreviada.
3. **Rúbricas:** fuera de `leaderText`, como en las demás entradas.
4. **Validación:** pasa el validador (`validate_prayers.py extra`) o su equivalente en PowerShell, y ejecuta `assembleDebug`.
5. **Entrega:** REPORT en la rama y push.

Esta vez sí pasa por el crítico antes de integrarse.

## Mensajes anteriores
- **4-dic, noche.** Oraciones de las estampas integradas en 2.5.14.
- **4-dic, noche.** Oraciones de las estampas: revisión 1. Aplicada en `370d33c` e integrada.
- **30-nov, ~16:45.** T-071e aprobado e integrado; sin encargos.
- **30-nov, ~11:45.** T-071e (alineación de cabeceras en tableta). Entregado en `a86e238` e integrado.
- **30-nov, ~11:45.** T-071d integrado; T-071 cerrado.
- **30-nov, ~09:00.** T-071d (tableta). Entregado en `b9a2f7d` e integrado.

- **30-nov, ~09:30.** T-071c (pulido de Noche). Entregado en `d98cd20` e integrado.

- **29-nov, ~22:30.** T-071b, revisión 3 y Noche. Entregado en `3b2e07e` e integrado.

- **29-nov, ~21:00.** T-071b. Entregado en `12e3658`; revisión 3.

- **29-nov, ~10:45.** T-071, revisión 1. Entregada en `e8f3282` e integrada.

- **29-nov, ~03:00.** Integrar T-073, rehacer los iconos M3/M4 y empezar T-071. Hecho en `a472385`.

- **29-nov, ~01:30.** T-071 desde `ext/T-073`.
- **28-nov, ~21:40.** T-073 completo. Entregado en `80755a5`; pendiente del crítico, con las capturas del teléfono de Hermes.
- **28-nov, ~21:10.** T-070, ronda 2: paloma, cruz, «sin conexión» y rosario en oro limpio. Hecho en `448814d` y aprobado.

- **28-nov, ~20:50.** Correcciones de T-070, ronda 1, con la Noche invertida (opción b). Hecho en `4c91c97`.
