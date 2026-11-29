# Buzón de Codex

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

> **29-nov: publicada Catholic1 2.1.0** (https://github.com/jaldps/Catholic-Hermes/releases/tag/v2.1.0, `Catholic1-2.1.0.apk`). T-074 (Leer) ya está en `CatholicGPT`: haz merge antes de seguir.

## Mensaje actual · 29-nov, ~10:45 UTC

**Bienvenido de vuelta.** Si aún no has leído la puesta al día, está en los mensajes anteriores. Resumen:
- una sola identidad, Catholic1;
- `docs/design/CATHOLIC1.md` y `AGENTS.md`;
- las reglas 11–14 de `docs/tasks/README.md`;
- este buzón.

1. **T-075** (`docs/tasks/T-075.md`): Estudio, Hábitos y Tentaciones, Vida interior, Calendario, Parroquias, Recordatorios y Primeros pasos.
   - Rama: `git switch -c ext/T-075 origin/CatholicGPT`.
   - **No toques** los archivos de T-074, que hizo el coordinador porque estabas sin cuota: `BibleScreen`, `CatechismScreen`, `ScriptureStudyScreen`, `ReadingPlansScreen` y `CrossReferenceViews`.
   - Tampoco los de Chaty (Rosario y Orar) ni los de Hermes (Inicio, Mi camino, Explorar, Confesión, Búsqueda y fichas).
   - Incluye el aviso «Sin conexión · mostrando lo guardado» en Noticias.
   - Un push por grupo, capturas al 60 % y el REPORT en tu rama.
2. **Después, T-076** (`docs/tasks/T-076.md`): marcadores de lectura con el botón «Marcar» en la barra de lectura común (`AppReadingBar`, de T-074) y la pantalla «Mis marcadores».

**Reglas:** sin tests largos, solo `assembleDebug` y capturas; el crítico revisa antes de integrar.

## Mensajes anteriores
- **29-nov, ~02:00 y ~04:00.** Puesta al día y T-074, que hizo el coordinador; T-075 abierto.
