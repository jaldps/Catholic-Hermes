# FIX-3 · Correcciones mecánicas (Hermes)

Encargo de Jose (6-dic): corregir los hallazgos de tu [auditoría D](https://github.com/joselanzd-hash/Catholic-Hermes/blob/ext/audit-d-hermes/docs/tasks/AUDIT-D-REPORT.md). Trabajo pequeño y sistemático.

Rama `ext/fix-d-mechanical` en tu fork, desde `origin/CatholicGPT`. REPORT en `docs/tasks/FIX-D-REPORT.md`, con un push por punto. Sin suite larga y sin teléfono.

1. **Vedruna** (`assets/orders/credits.json`, `carmelitas-caridad-vedruna-ccv`): sustituye el enlace muerto por la web institucional viva de las Carmelitas de la Caridad Vedruna. Comprueba que carga y que es la misma congregación. Si no la encuentras, deja `source` vacío y anótalo.
2. **PDF de Aparecida** (`assets/novenas/provenance/new-c.json`): busca la misma URL en el Web Archive (`web.archive.org/web/*/<url>`). Si existe una copia, añade el enlace archivado **junto** al original, sin borrarlo.
3. **Doble espacio** en `widget_clock_temperature` (values, values-es, values-pt): déjalo en uno, salvo que el diseño lo pida a propósito; mira la captura del reloj antes y después.
4. **Raíz de vatican.va** en `RosaryMysteryReflections.kt`: comprueba que cada `sourcePath` concreto existe (HTTP 200) y lista los que fallen. No cambies nada; solo el informe.
5. **Espera:** no toques el texto del Catecismo hasta que Jose decida (D1 del consolidado). Si decide mantenerlo, el siguiente encargo será limpiar los números de nota pegados del EN y los «(nnn)» del PT con un script reproducible.

Al terminar, `git diff --stat` en el REPORT: solo deben aparecer los archivos citados aquí.
