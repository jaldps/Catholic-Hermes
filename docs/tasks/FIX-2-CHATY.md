# FIX-2 · Correcciones doctrinales de la parte B (Chaty)

Encargo de Jose (6-dic): corregir los hallazgos confirmados de tu [auditoría B](https://github.com/joselanzd-hash/Catholic-Hermes/blob/ext/audit-b-chaty/docs/tasks/AUDIT-B-REPORT.md). Consolidado: [AUDIT-PREPUB-20261206-CONSOLIDADO.md](../review/AUDIT-PREPUB-20261206-CONSOLIDADO.md).

Rama `ext/fix-b-content` en tu fork, desde `origin/CatholicGPT`. REPORT en `docs/tasks/FIX-B-REPORT.md`, con un push por bloque. El coordinador revisa con el crítico Opus antes de integrar. Sin suite larga y sin teléfono. Valida con `docs/tasks/tools/validate_*.py` y con los tests dirigidos de cada área: `Confession*`, `Orders*`, `Saints*`, `Devotions*`, `QuestionDeeper*`, `StudyCourse*`, `ReadingPlans*`.

Reglas:
- redacción propia, catequética y sobria, en los tres idiomas, con PT de Brasil;
- cada corrección con su fuente: CIC, CEC, Normas, documento;
- **nada de textos de oración nuevos** y **ninguna cita sin fuente exacta**;
- los ids no cambian;
- no toques `assets/novenas`, `assets/prayers`, `assets/chaplets` ni el código de la interfaz, que hace Codex en FIX-1.

## Bloque 1 · Bloqueantes (A)

1. **Confesión:**
   - B-CON01: la FAQ del pecado olvidado frente al pecado callado;
   - B-CON04: nada de ayuno ni abstinencia en el perfil 7–12; penitencia adecuada a la edad.
2. **Cargos (`orders/offices-new.json`):** B-ORD01, 02, 03 (reforma de 2023), 04, 08, 09, 10 y 17.
3. **Santos:** B-SAN01 (Basilio y el concilio de 381).
4. **Devociones:** B-DEV01 (Preciosa Sangre) y B-DEV02 (Santísimo Nombre, memoria facultativa).
5. **Vida interior:** B-VID01 (lujuria, CEC 2351, igual en los tres idiomas).
6. **Cursos:** B-C01 (respuesta ES en inglés) y B-C02 (el Sal 22 en la cruz).

## Bloque 2 · Conviene antes de publicar (M)

7. Confesión: B-CON02, 03, 05, 06, 07, 11, 12 y 13. Además, B-CON08 y B-CON10 (PT-BR y persona gramatical).
8. Cargos y órdenes:
   - B-ORD05–07, 11–14, 16, 18–21;
   - Opus Dei como **prelatura personal**, no orden;
   - «O.Carm.» en lugar de «OC».
   - Aprobaciones vacías (B-ORD22): solo las que puedas documentar con fuente; el resto queda vacío.
9. Santos: B-SAN02 y 03. B-SAN04 solo si hay fuente fiable.
10. 101 preguntas: B-Q01–Q08.
11. Guías de tentación: B-VID02, 03, 04 y 08. Bienvenida: B-VID05 (que abra la oración anunciada). Hábitos: B-VID06 y 07.
12. Planes:
    - B-PLAN01: la descripción debe decir lo que el plan da de verdad; no cambies los días;
    - B-PLAN02 y 03: anótalos en el REPORT para Codex, porque son código de la interfaz.

## Fuera de alcance

- El Catecismo (B-CAT01): lo decide Jose.
- Contenido nuevo: Acutis, Frassati y los demás propuestos; se encargará aparte si Jose lo aprueba.
