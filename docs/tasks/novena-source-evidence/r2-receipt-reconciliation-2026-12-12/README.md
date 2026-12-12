# R2 — conciliación de entregas y precisión de 210 PT

Base `e596b90b5bb882b32b9ed50cb9a6f27332abe7a4`, 12-XII-2026. Revisión de las entregas reales en GitHub: Coordinador LOT43 P1 (`58ffb453`), P2 (`85d3ddd190571361b318363620efbe4c69bb6f5e`) y Codex (`ff130845d4015eb076a33b59c9a711039e906c5b`). No es un nuevo dictamen independiente ni significa adopción de todos los candidatos.

| Entrega/hallazgo | Implementación comprobada o disposición |
| --- | --- |
| P1, 077 y 240 | [Lote 47](../lot47-2026-12-11/README.md): atribución limitada, omisión y enlaces de 077; 90 contextos de 240; 117 jornadas-idioma preservadas en conjunto. |
| P1, 122 | Lotes 49–50: testigo complementario y notas documentales; no restauración conjetural de la recensión abreviada ni permiso inferido. |
| P1, 210 PT | Candidato íntegro no adoptado (lotes 43 y 47). Se incorpora ahora la precisión de derechos descrita abajo, no las ocho meditaciones. |
| Otros candidatos documentales P1 | 033, 096, 132, 151, 161, 176, 178, 189, 195 y demás casos: contrastes y reservas individuales en matriz/expedientes; no declarar sustituidos por un testigo de otra familia ni completos por el mero enlace. |
| P2, protección y precisiones | [Integración](../r2-p2-integration-2026-12-12/README.md) y [cierre pastoral](../r2-p2-pastoral-closure-2026-12-12/README.md): 267 decisiones de contexto previo acumuladas desde el lote 71 (incluye 12 avisos promovidos), nueve notas documentales de 127; 143 conserva su reactivación ratificada y 232 su suspensión. 005/189 conservan protecciones existentes sin duplicar. |
| P2, cotejo y precisión de metadatos | [Recotejo](../r2-documentary-reconciliation-2026-12-12/README.md): 162 jornadas de 18 pares, 33 exactas actuales y 129 diferencias locales reversibles. [Citas y patronazgos](../r2-citation-clarity-2026-12-12/README.md): 9 contextos de 270 y nueve campos de 005/122/143. 127 no recibe una corrección conjetural; 215 y demás reservas no levantadas. |
| Codex, cierre funcional | `27c8e4a4`: candidato 238 ES de audio opcional, mismo código NovenaOptionalPrayer.kt que `ff130845`, pruebas de integración ampliadas por Chaty. 157 pares examinados; 50 métodos finales en 16 clases, no 157 errores ni incremento de cobertura. Las propuestas no sustentadas de 002 y 255 no se aplican. |

## Nueva corrección 210 PT

Consulta directa de https://padrepauloricardo.org/termos-de-uso (§§ 5.5 y 5.9) y https://oremus.com.br/novena-ao-sagrado-coracao-de-jesus/ el 12-XII-2026. CNP tiene reserva expresa de reproducción; Oremus es testigo corroborante, no prueba de autorización. La atribución y edición histórica siguen sin determinarse. Se precisa la nota D1 y la procedencia PT; se conserva el enlace de lectura elegido, las ocho meditaciones ausentes y las reservas. No se contacta al titular ni se importa su texto. Los 27 pares de oración y meditación, incluidos los nueve cuerpos PT repetidos, permanecen idénticos.

Reconcile210.ps1 reconstruye la transición de cuatro archivos y 210-body-evidence.csv desde la base fija, con reversión semántica y comprobación de cambios acotados en matriz. verify-prior.txt conserva el verificador previo ejecutado antes de la aplicación. RunTargetedTests.ps1 ejecuta assembleDebug y tres clases bajo el mutex común. La ejecución 20298 terminó exit 0: cinco métodos, tres XML originales, un marcador de nueve días.

Las seis fases siguen abiertas: no se certifican permisos ni revisión integral, no se modifica ninguna de las 18+14 reservas, los 609/611 pares rituales y 6621 jornadas acreditadas se conservan, 550 jornadas reservadas, ocho activos excluidos y siete cambios ajenos intactos. La validación física y la publicación siguen pendientes.
