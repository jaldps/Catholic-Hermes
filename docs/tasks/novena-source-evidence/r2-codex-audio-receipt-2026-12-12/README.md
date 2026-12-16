# Recepción e integración R2: callbacks de narración retirados

- Base R2: `1b629701988bb998b2e1352cdbf0ccad21d3cd93`.
- Candidato Codex: `f651485eb0d0d57f3a43efe5b2e74f2bf55d6129` (bloque C). Siete archivos coincidentes con sus blobs Git; integración selectiva, sin incorporar el resto de la rama del agente.
- Corrige callbacks tardíos de fragmentos retirados de la misma generación, que podían restaurar texto destacado antiguo o emitir errores fuera de contexto. El retiro durante pausa no debe finalizar indebidamente la cola mixta.
- Reproducción aislada antes/después: evidencia del agente en `docs/tasks/novena-codex-r2-final-work/C-base.txt`, `C-new.txt`, `C-speech-replay.kt` y `C.md`. No se atribuye esa ejecución aislada a Chaty.
- Validación independiente en R2: `assembleDebug`, `RosaryNarrationTest` (19/19) y `NarrationPlaybackTest` (10/10). Gradle exit 0; dos XML originales archivados; 29 métodos, cero fallos, errores u omisiones. Incluye los dos nuevos métodos de regresión del candidato.
- El verificador de recepción confirma los siete blobs, evidencia previa, 256 activos y matriz/fixture intactos, cobertura ritual 609/611 sin crédito nuevo, reservas documentales y ocho activos protegidos. No se modificaron los siete archivos preexistentes de trabajo ajeno.
- No se realizó prueba física de reproducción, firma ni publicación. Los candidatos posteriores del agente quedan fuera de esta recepción y requieren validación propia.

Reproducción: ejecutar `RunTargetedTests.ps1` con el mutex establecido para Gradle y `VerifyCodexAudioReceipt.ps1` desde la raíz del repositorio. Evidencias: `gradle-first.txt`, `test-results-first.csv`, `xml-first/`, `verify-prior.txt`.
