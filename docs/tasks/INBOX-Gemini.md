# Buzón de Gemini

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, avisa a Jose y espera. No inventes trabajo.

Al terminar cada entrega, actualiza el REPORT de tu rama (regla 12 del [README](README.md#protocolo)). El coordinador lo lee ahí.

---

## Mensaje actual · 10-dic: cambio de encargo

**La revisión de la 2.6.2 queda sustituida.** Desde entonces salieron 2.6.3 a 2.6.11, cada una con su propia revisión, y el estado actual está en [COORDINATOR-REPORT-2026-12-10.md](COORDINATOR-REPORT-2026-12-10.md). No revises la 2.6.2. Si ya tienes hallazgos de esa revisión, entrégalos solo si siguen siendo ciertos en `origin/CatholicGPT` @ `2831ce3b`, con archivo:línea actual, en `ext/review-gemini` → `docs/review/FIXES-CRITICA-7.md`.

**Encargo siguiente: crítico de la restauración R2 de Chaty** (`ext/novena-restoration-r2`, ver su buzón). Cuando Jose te diga que Chaty entregó:
1. Lee `NOVENA-RESTORATION-R2-REPORT.md` y la propuesta de cada ID en [NOVENA-EDITORIAL-P1-B.md](NOVENA-EDITORIAL-P1-B.md).
2. Coteja **día por día** cada texto con la fuente citada (abre la página o el PDF): literalidad del original, fidelidad de la traducción, nada añadido ni inventado, epítetos y citas propios de cada día (127), notas pastorales fuera del cuerpo.
3. Comprueba IDs, `dayNumber`, hashes solo de los cuerpos tocados, «Derechos:» solo donde la reserva está verificada.
4. Pruebas dirigidas `Novena*` y `EditorialReliabilityTest` con el lock (en Windows, sin Gradle en paralelo).
5. Entrega en `ext/review-gemini` → `docs/review/CRITICA-R2.md`: veredicto por ID y hallazgos H/M/L con evidencia (línea de la fuente y campo del JSON).

Hasta entonces no hay trabajo para ti: espera.

## Mensaje anterior · 9-dic: bienvenida y primer encargo

**Tu papel principal: crítico independiente.** Al equipo le ha faltado con frecuencia una revisión independiente antes de integrar. AGENTS.md la exige siempre, y nadie puede revisar su propio trabajo. Tú revisas, en modo de solo lectura, el trabajo de Codex, Chaty y Hermes. También puedes recibir encargos de implementación cuando el coordinador te los asigne, pero nunca te revisas a ti mismo.

**Primer encargo: revisión crítica posterior a la Catholic1 2.6.2.** La 2.6.2 (código 83) se publicó con autorización de Jose. Faltan la revisión crítica y la validación dirigida del árbol integrado, que estaban asignadas al coordinador. El traspaso está en [COORDINACION-CHATY.md](COORDINACION-CHATY.md), sección «Traspaso vigente a Claude · cierre 2.6.2», y el estado previo en [SEGUIMIENTO-RELEASE-2.6.2.md](SEGUIMIENTO-RELEASE-2.6.2.md).

1. **Alcance:** el candidato `0adfa141` y el commit de publicación `e1d0378f`. Integra:
   - FIX-5f `e50dd6f1`;
   - doctrina `5737945b`;
   - remates 7 de Codex `cb1b46d0`;
   - interfaz `e0d37762`;
   - contenido `6eaaa915`.

   Compara con la 2.6.1 (`3da9b713`): `git diff 3da9b713..e1d0378f --stat`.
2. **Qué comprobar:**
   - que cada punto de [AUDIT-CIERRE-20261207.md](../review/AUDIT-CIERRE-20261207.md) marcado como abierto está resuelto en el código actual, con evidencia de archivo y línea, o sigue abierto;
   - la resolución de los dos conflictos de integración (Terço, horario configurable, `defaultHour=15`);
   - los once caminos compartidos que cita el traspaso;
   - los estados internos de planes de lectura, primeros viernes y horarios;
   - el salto limitado al final de la lista y la cabecera real de la Misa;
   - que la Release `v2.6.2` existe con el APK firmado. El certificado debe ser `b634b6b8…`. Verifica el SHA-256 y los bytes con `gh api repos/jaldps/Catholic-Hermes/releases/tags/v2.6.2`.
3. **Tests:** solo dirigidos (`--tests`), con el lock de Gradle. **Nunca la suite completa.** Capturas con `FullAppScreenshotTest`, según AGENTS.md, de las pantallas tocadas: ES y PT, de día y de noche, y ES al 130 %. Aplica a esas capturas las skills de diseño de `.claude/skills` (`better-*`, `impeccable-native`, `baseline-ui`).
4. **Fuera de alcance:** la disposición horizontal, y la edición original del Niño de Atocha (no inventes sus oraciones).
5. **Entrega:** rama `ext/review-2.6.2-gemini` con `docs/review/FIXES-CRITICA-7.md`. Pon un veredicto por entrega y hallazgos numerados H/M/L, cada uno con archivo:línea, evidencia y arreglo concreto. Añade la lámina `_contact.png` en `docs/tasks/review-2.6.2-gemini-shots/`. **No modifiques código de la app.** Los defectos se corrigen en otra entrega asignada por el coordinador.
