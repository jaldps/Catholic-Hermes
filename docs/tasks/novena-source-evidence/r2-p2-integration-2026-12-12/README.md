# Integración material R2 — Coordinador P2 y Codex (12-XII-2026)

Base de trabajo: `39714318f689d1cf216d779a2d88f71efdf33414`. Encargos publicados en `376a53c8`. Recepciones reales por GitHub: [Coordinador LOT43 P2, 85d3ddd](https://github.com/jaldps/Catholic-Hermes/tree/85d3ddd190571361b318363620efbe4c69bb6f5e/docs/tasks/novena-coordinador-lot43/P2), [Codex, ff130845](https://github.com/jaldps/Catholic-Hermes/tree/ff130845d4015eb076a33b59c9a711039e906c5b/docs/tasks/novena-codex-r2-closure). No se confunden con los informes auxiliares anteriores ni con crítica independiente final.

## Intervención editorial

| Activo | Acción | Jornadas-idioma |
| --- | --- | ---: |
| 063 | D5 cuidado integral, D7 no sacrificio injusto de personas ni penitencia lesiva | 6 |
| 098 | D1–9 sufrimiento, asistencia médica, gracia y curación no garantizada | 27 |
| 162 | D1–9 protección infantil; conservar nota y fuente D1, urgencia ante peligro | 27 |
| 143 | D1–9 añadir CEC 1037 al contexto anterior; no desesperación ni predestinación a condenación; conservar nota antijudía y fuente histórica D1 | 27 |
| 127 | D1 relación no demostrada con Deeter; D2 crux PT y divergencia de traducción sin conjetura; D9 comillas en testigo consultado | 9 |

87 contextos previos y 9 notas documentales no recitadas. Los 135 pares de oración/meditación de los cinco activos, intenciones, secuencia, permisos y estados se preservan; la transición de datos se reconstruye y revierte semánticamente campo por campo. 127 no importa íntegramente el candidato del Coordinador. 005 y 189 no reciben duplicación de notas previas; ES de 189 no se equipara sin más a EN/PT. Las fuentes exactas, anclas, hashes y notas están en decisions.json y evidence.csv. Junto con 034/157 del checkpoint anterior: 135 contextos previos y 9 notas documentales, siete novenas, sin modificación de cuerpos.

## Matriz de fase II

15 filas con hashes/procedencia/acción actualizados por los cinco activos; otras 24 filas documentales reciben aclaración en accion_siguiente: 13 D05 (incluye cuatro D17), 5 D16, 4 D08, 2 D20. Se preserva estado_trabajo como clasificación histórica y no se computa como certificación actual; las aclaraciones distinguen explícitamente la igualdad no acreditada, anterior o parcial. D08 no revoca variantes o identidad pendiente. D20 no implica restauración íntegra de 055/195 ES: nueve propias continúan ausentes. No se amplía o reduce por duplicación la cola histórica de 18 omisiones + 14 enlaces. D09 y D18: [informe matricial del Coordinador](https://github.com/jaldps/Catholic-Hermes/blob/85d3ddd190571361b318363620efbe4c69bb6f5e/docs/tasks/novena-coordinador-lot43/P2/matrix/INFORME-MATRIZ-LOT43-12.md) distingue condición pública, reserva e inspección individual. No inferir permiso a partir de coincidencias o pie de página; no tratar toda atribución de Intercede como inspeccionada individualmente. D04 conserva la columna histórica. 792 filas, 768 dentro del alcance, 24 excluidas, 264 hashes, 256 activos no excluidos coincidentes.

## Integración funcional

Código candidato Codex `ddc700aedbb6b030c0f9cd06de5f9eb45359a382`: audio opcional de 238 ES para 275 días, huella exacta, selección explícita del cuerpo completo o sin las fórmulas finales facultativas; sin mutar oración, progreso o derecho y sin extender a EN/PT. Evidencias originales en [directorio Codex](../../novena-codex-r2-closure/REPORT.md). Chaty revisó el diff y añadió pruebas de cierre sin acción, detener audio y cambio de idioma en 320dp, fuente 130%, contraste alto. Codex ejecutó revisión pura sobre 157 pares/2285 jornadas (1853 con cuerpo, 432 suspensión histórica de 232), 82 pares lexical-only; comprobaciones de 024 y 016 no son nuevas acreditaciones. Las disposiciones resuelven el cribado residual, no sustituyen decisiones editoriales. 002 EN/PT: una Coronilla, no duplicar la guía ni convertir fórmulas facultativas en obligación; propuesta auxiliar de PN/AM no aplicada porque no se acredita fallo separado de esa guía. 255 D1: se conservan tres PN y tres AM escritos en rúbrica; no crear grupos cuya secuencia no está atestiguada ni generalizar a D2–9. Reserva de orden, no contador inventado.

Cobertura ritual se mantiene 609/611: 591/591 ordinarios, 18/20 especiales, 6621 jornadas acreditadas; 550 EN/PT de 238 reservadas. 157 pares fuera del inventario no son todos errores. 024 dos segmentos, 016 navegación sin recitación nueva. 238 ES mejora de audio no incrementa cobertura.

## Reproducción

Desde raíz R2 en PowerShell: `& ([scriptblock]::Create([IO.File]::ReadAllText((Join-Path (Get-Location) 'docs/tasks/novena-source-evidence/r2-p2-integration-2026-12-12/VerifyIntegratedR2.ps1'),(New-Object Text.UTF8Encoding($false))))`. El verificador sucesor comprueba la transición exacta, precedencia histórica inalterada, matriz/fixture/assets, reservas, partición y XML archivados. Primer fallo de prueba conservado: 143 D2–9 no lleva enlace histórico (solo D1); se corrigió expectativa nullable, no activo. No ejecutar Gradle histórico para reverificarlo. El replay original de Codex tiene sus propias instrucciones y alcance.

[Condiciones de salida y restantes](review-handoff.md).


## Validación ejecutada

Primera batería 54035: 30/31 métodos, fallo único en expectativa de fuente 143. Segunda batería 23236: assembleDebug y 21/21 métodos en nueve clases, exit 0; total final sin duplicar clase repetida: 50 métodos en 16 clases, 17 XML y 15 marcadores que cubren 96 jornadas-idioma. El verificador 7565 terminó con exit 0. Captura r2-optional-238-es-choice.png inspeccionada: decorView de la actividad muestra el lector de fondo, no la ventana del diálogo. La apertura, cancelación, selección y detención están probadas por interacción semántica Robolectric; no se declara evidencia visual completa del diálogo ni audio audible o dispositivo físico. No se repiten baterías históricas. La matriz final SHA-256 8de7c2b07954fc2b207e76e1af83912a92b353bd99cd6eeeadc1ea5e9a5492aa.
