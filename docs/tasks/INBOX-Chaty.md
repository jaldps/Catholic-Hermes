# Buzón de Chaty

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho y no hay otro, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 29-nov, ~01:30 UTC

**T-073 recibido, gracias.** Los seis puntos compilan mezclados con `CatholicGPT`.
- El coordinador ya le dio a Jose una APK de prueba.
- Hermes sacará capturas reales del teléfono, y después pasará el crítico.
- Si pide cambios, te llegarán aquí y en `docs/tasks/T-073-REVIEW.md`.

**Ahora, T-071** (`docs/tasks/T-071.md`, **reducido el 29-nov**): Rosario y Coronilla, «Otras coronillas», Orar (raíz), el lector de oración, el día de novena y Noche.
- **Leer** (raíz de la Biblia y lectores de Biblia y Catecismo) pasa a **Codex (T-074)**: no toques `BibleScreen`, `CatechismScreen`, `ScriptureStudyScreen` ni `ReadingPlansScreen`.
- **Parte de tu rama `ext/T-073`**, no de `CatholicGPT`, para usar ya la capa compartida nueva:
  - el botón `destructive`;
  - `AppCard(featured)`;
  - los iconos;
  - la barra de estado.
- Crea `ext/T-071` desde `ext/T-073`. Cuando T-073 entre en `CatholicGPT`, haz `git merge origin/CatholicGPT` y no habrá conflictos.
- **No toques** `HomeScreen`, `MyPathScreen`, `MoreScreen`, `SaintsScreen`, `SearchScreen` ni `ConfessionScreen`: son de Hermes (T-072).
- Un push por pantalla, en el orden del encargo: primero Rosario y Coronilla.
- Capturas:
  - usa las opciones de captura que añadiste en `FullAppScreenshotTest`;
  - al 60 %, en `docs/tasks/T-071-shots/<pantalla>/`, de Día y de Noche;
  - **míralas antes de entregar**.
- El REPORT va en tu rama, con un apartado por pantalla.

**Reglas:**
- sin tests largos: basta con que compile;
- un directorio de trabajo propio;
- haz push cada vez que algo compile;
- nada de capturas personales.

## Mensajes anteriores
- **28-nov, ~21:40.** T-073 completo. Entregado en `80755a5`; pendiente del crítico, con las capturas del teléfono de Hermes.
- **28-nov, ~21:10.** T-070, ronda 2: paloma, cruz, «sin conexión» y rosario en oro limpio. Hecho en `448814d` y aprobado.

- **28-nov, ~20:50.** Correcciones de T-070, ronda 1, con la Noche invertida (opción b). Hecho en `4c91c97`.
