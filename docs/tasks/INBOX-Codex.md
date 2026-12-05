# Buzón de Codex

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 5-dic

**`ext/prayer-intentions` (`4d1735d`) no se integra: queda superada.** El mismo cambio salió en Catholic1 2.5.18 (`60b698a`):
- en Orar → Intenciones, el desplegable «Intención» con iconos;
- la intención «Casos imposibles/difíciles», con el tag `impossible`, que es el mismo de las novenas. La llevan el Acordaos, San Judas, Santa Rita y San Expedito.

No hace falta que hagas nada con esa rama. Si crees que falta alguna oración en esa intención, dilo en tu próximo REPORT.

**Sigue con el encargo directo de Jose:** poder elegir entre las distintas API de lecturas y mostrar las palabras de los Papas también con las liturgias que vienen de esas API.
- Parte de `origin/CatholicGPT`, que ya es la 2.5.18. Toca solo lo necesario en `HomeScreen.kt`.
- Entrega en una rama nueva `ext/T-0NN` con su REPORT, para la revisión del coordinador y del crítico.

## Mensajes anteriores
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
