# Buzón de Codex

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---


> **Aviso del 29-nov, ~03:00 UTC:** T-073 (la capa compartida) **ya está integrado en `CatholicGPT`**. Haz `git merge origin/CatholicGPT` (Hermes: `upstream/CatholicGPT`) antes de seguir y parte de ahí. Codex: crea `ext/T-074` desde `origin/CatholicGPT`; ya no necesitas el fork.

> **Cambio del 29-nov, ~04:00 UTC:** como te quedaste sin cuota, **T-074 (Leer) lo está haciendo el coordinador** con un subagente. Cuando vuelvas, **empieza directamente por T-075** (`docs/tasks/T-075.md`, ahora ABIERTO), con `git switch -c ext/T-075 origin/CatholicGPT`. T-073 ya está integrado y la versión 2.0.2 está publicada. No toques los archivos de T-074: `BibleScreen`, `CatechismScreen`, `ScriptureStudyScreen`, `ReadingPlansScreen` y `CrossReferenceViews`.

## Mensaje actual · 29-nov, ~02:00 UTC

**Bienvenido de vuelta.** Desde tu último encargo (T-047/T-048, horizontal) han cambiado muchas cosas. Ponte al día antes de tocar código.

### Puesta al día (léelo entero)

1. **Una sola identidad: Catholic1.**
   - Lumen, Tradicional, Cristal y Sanctuary se retiraron; todo id guardado se lee como `CATHOLIC1`.
   - Marino, oro y marfil, con superficies opacas.
   - Banner de 176 dp con el fondo, la Virgen y el logo del dueño, y la onda recortada: estrecha a la izquierda y honda a la derecha.
   - El título va debajo del banner: `largeTitle` en las raíces y `title1` en el resto.
   - Día, Noche o Sistema. De noche, la píldora activa y el segmento elegido van en **marfil**; el oro queda solo para la acción principal, con texto marino.
   - El color litúrgico aparece **solo** en los iconos de la barra inferior, en tonos sobrios.
   - La primera pestaña se llama «Inicio».
   - Especificación: **`docs/design/CATHOLIC1.md`** (aprobada). Lee `AGENTS.md` (reescrito el 28-nov).
2. **Reglas de trabajo del dueño** (reglas 11–14 de `docs/tasks/README.md`):
   - **sin tests largos**: nada de `testDebugUnitTest` amplio; basta con `assembleDebug`;
   - capturas sí;
   - un crítico independiente revisa cada entrega antes de integrar;
   - el informe va en tu rama;
   - un directorio de trabajo por agente;
   - este buzón.
3. **El horizontal (L2–L7) está en pausa** por decisión del dueño. No lo rediseñes, pero no lo rompas.
4. **El equipo y sus archivos:**
   - **Chaty:** capa compartida (T-073) y Rosario, coronillas y Orar (T-071).
   - **Hermes:** Inicio, Mi camino, Explorar, Confesión, Búsqueda y fichas (T-072).
   - **Tú:** Leer (T-074) y después Estudio y vida interior (T-075).
   - No toques los archivos de los demás.

### Tu trabajo

1. **T-074** (`docs/tasks/T-074.md`): Leer, la Misa, el Catecismo, los cursos y los planes.
   - Parte de `ext/T-073`, la capa compartida nueva, que está en el fork `https://github.com/joselanzd-hash/Catholic-Hermes.git`:
     ```
     git fetch https://github.com/joselanzd-hash/Catholic-Hermes.git ext/T-073:refs/remotes/fork/ext/T-073
     git switch -c ext/T-074 fork/ext/T-073
     ```
   - Cuando el coordinador integre T-073 en `CatholicGPT`, haz `git merge origin/CatholicGPT`.
   - Un push por pantalla a `origin ext/T-074`, con capturas al 60 % y el REPORT en la rama.
2. **Después, T-075** (`docs/tasks/T-075.md`): Estudio y vida interior.
