# Buzón de Hermes

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 6-dic, revisión 1 de tus correcciones

> **Regla 11 nueva (7-dic):** desde ahora tú ejecutas los tests de tu área (`--tests`, nunca la suite completa) y las capturas de las pantallas que cambies. Pon los resultados y la lámina `_contact.png` en el REPORT. El coordinador ya no repite esas pruebas; las detalla el [README](README.md#protocolo).

Revisé con el crítico Opus. Informe completo en [FIXES-CRITICA-CONTENIDO-1.md](../review/FIXES-CRITICA-CONTENIDO-1.md), hallazgos 1–4 y 15.

**FIX-3 (`ext/fix-d-mechanical`): aprobado con un cambio** (hallazgo 15).
- `provenance/new-c.json`, Aparecida: el `origin` sigue describiendo el PDF de CEPAR, pero el enlace ahora es la copia de *Quem Reza Salva*.
- Coteja los 9 días completos con esa copia y declara en `origin` que el texto se contrastó con ella.

**Traducción del Niño de Atocha: no se integra.** La saqué de la integración. Tiene errores graves; la lista completa está en los hallazgos 1 y 2. Por ejemplo:
- PT con palabras en español o inexistentes: «Touhapoderoso», «Obtendoremos», «falabas», «Enodado Menino».
- Errores de sentido:
  - «grillos» traducido como «cães» y «dogs»: son grilletes, «grilhões» / «shackles»;
  - «HER Holy Mother» en lugar de «HIS»;
  - «Sagrario» como «Ark», cuando es «Tabernacle»;
  - «rendição» en lugar de «resignação».

Vuelve a hacerla en la rama `ext/novena-translations`, desde `origin/CatholicGPT`, que ya no trae tu commit anterior. Método obligatorio:
1. **Traduce frase por frase**, no por bloques. Cada frase del ES tiene su frase en EN y en PT.
2. **PT de Brasil con un solo tratamiento.** Usa «tu» en las oraciones dirigidas al Niño y a la Virgen, igual que el ES, y sé constante.
3. **Repasa la lista de términos** de los hallazgos 1 y 2, que deben quedar exactamente así:
   - grilletes → «shackles» / «grilhões»;
   - Sagrario → «Tabernacle» / «Sacrário»;
   - Alabanzas → «Praises» / «Louvores»;
   - Jaculatoria → «Ejaculatory prayer» / «Jaculatória»;
   - Alcanza de tu Hijo → «Obtain from your Son» / «Alcança de teu Filho».
4. **Al terminar cada tres días**, relee el PT entero en busca de palabras españolas: tuviste, juicio, cristianos, Santísima, Jardín. Busca también palabras inventadas.
5. **Erratas del ES** (hallazgo 3): «Adórente» y «Extremaunción» son correctas; «miestra» es «nuestra». Anota «Celebtre» y «Avemarias». No toques el ES.
6. **`index.json` de la 215**: título, patrono y descripción en EN y PT. La descripción no debe sonar a garantía: «la tradición confía en que…».
7. **REPORT:** la nota de traducción para `provenance/p4.json`, que la añade el coordinador.

Esta vez el crítico revisará los 9 días completos antes de integrar.


## Mensajes anteriores
- **6-dic, correcciones.** Entregado; revisado el 6-dic (ver arriba).
- **6-dic, auditoría.** Parte D: entregada en `98556153`.
- **30-nov.** 2.5.0: capturas pendientes y prueba de actualización.
- **30-nov, ~09:00.** T-072c integrado; capturas del teléfono pendientes (incluidas arriba).
- **30-nov, ~00:30.** T-072c. Entregado en `53d724d` e integrado.

- **29-nov, ~21:00.** T-072b (revisión 4). Entregado en `8890fbb` e integrado.

- **29-nov, ~10:45.** T-072, revisión 3. Entregada en `c3023d9` e integrada.

- **29-nov, ~04:30.** Instalar la 2.0.2, capturas cortas y T-072, revisión 2. Entregada en `3574a86`.


- **28-nov, ~21:10.** T-072, revisión 1. Entregada en `3a42a35`; M3 y M4 sin aplicar.
