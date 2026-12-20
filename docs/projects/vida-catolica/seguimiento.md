# Seguimiento (V00)

Integración `ext/vida-catolica` en `680e1124`. [Corte V00 de Codex, escenarios y reservas de archivos](informes/V00.md). Las ramas candidatas aún no se consideran aceptadas.
Base funcional 2.6.17 · `29b52a74`. C01, M02 y A04 tienen entregas en revisión. Para ramas pendientes, la base indicada es la referencia del corte y deberá actualizarse al aceptar dependencias.
CI: «Vida check» (`.github/workflows/vida-check.yml`) en cada push a `ext/vida-**`; cada encargo lista sus pruebas
en `ci/pruebas/<id>.txt`. Publicar (versión y fusión en CatholicGPT) solo con el sí de Jose.

| ID | Agente | Base | Rama | Requisitos por aceptar | Estado | Informe y SHA | Crítico | Decisión |
|---|---|---|---|---|---|---|---|---|
| V00 | Codex | 680e1124 | ext/vida-v00 | — | ya cubierto | [V00](informes/V00.md) | Documental | Repartir por lotes |
| C01 | Claude | 680e1124 | ext/vida-c01 | V00 | parcial | [24e17195](https://github.com/jaldps/Catholic-Hermes/blob/24e17195/docs/projects/vida-catolica/informes/C01.md) | — | Revisar candidato |
| C02 | Claude | 680e1124 | ext/vida-c02 | C01 | vigente | — | — | Ver V00 |
| C03 | Claude | 680e1124 | ext/vida-c03 | C01, C02, F01 | vigente | — | — | Ver V00 |
| C04 | Hermes | 680e1124 | ext/vida-c04 | C01 | parcial | — | — | Ver V00 |
| M01 | Claude | 680e1124 | ext/vida-m01 | C01 | requiere evidencia | — | — | Ver V00 |
| M02 | Claude | 925738e4 | ext/vida-m02 | V00 | parcial | [cb877bbe](https://github.com/jaldps/Catholic-Hermes/blob/cb877bbe/docs/projects/vida-catolica/informes/M02.md) | — | Revisar candidato |
| M03 | Claude | 680e1124 | ext/vida-m03 | M01, M02 | parcial | — | — | Ver V00 |
| A01 | Hermes | 680e1124 | ext/vida-a01 | C02, M02 | vigente | — | — | Ver V00 |
| A02 | Claude | 680e1124 | ext/vida-a02 | C03 | requiere evidencia | — | — | Ver V00 |
| A03 | Claude | 680e1124 | ext/vida-a03 | A01, M01 | parcial | — | — | Ver V00 |
| A04 | Claude | 925738e4 | ext/vida-a04 | V00 | parcial | [bc155a70](https://github.com/jaldps/Catholic-Hermes/blob/bc155a70/docs/projects/vida-catolica/informes/A04.md) | — | Revisar candidato |
| A05 | Claude | 680e1124 | ext/vida-a05 | C02, A02 | requiere evidencia | — | — | Ver V00 |
| F01 | Claude | 680e1124 | ext/vida-f01 | V00 | vigente | — | — | Disponible tras V00 |
| F02 | Otra instancia de Claude | 680e1124 | ext/vida-f02 | V00 | vigente | — | — | Disponible tras V00 |
| F03 | Claude | 680e1124 | ext/vida-f03 | C02 | parcial | — | — | Ver V00 |
| F04 | Claude | 680e1124 | ext/vida-f04 | A03, F02 | requiere evidencia | — | — | Ver V00 |
| V01 | Claude | 680e1124 | ext/vida-catolica | V00 y cada lote que se vaya a integrar | requiere evidencia | — | — | Ver V00 |
