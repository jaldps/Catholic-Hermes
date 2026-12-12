# Proyecto de Excelencia de las Novenas · entrega final de trabajo Codex R2

## RESULT

Entrega para revisión de Chaty desde `2ba6984a1f96955e15a72806312a1fffe583db70`, con mandato `e596b90b5bb882b32b9ed50cb9a6f27332abe7a4`. La rama es `ext/novena-codex-r2-final-work`. Incluye una corrección de narración reproducida con Kotlin, una corrección acotada de geometría horizontal basada en las restricciones de Compose, una regresión nueva para el décimo día del Acordaos, propuestas editoriales separadas y regeneración del índice. La integración anterior del audio opcional de 238 ES se reutiliza. El cierre formal requiere validación central e independiente.

## CHANGES

| Bloque y fase | Resultado | Candidato independiente |
| --- | --- | --- |
| [A · rúbricas](A.md), II y V | Contrastes por ID, lengua y día. La rúbrica de 255 D1 se verificó en el impreso. Los testigos nuevos de 082 y 192 precisan la familia y las diferencias de posición. Sigue sin atestiguarse el orden interno requerido. | `431b528871f1ea0a24012f4824ccba6291633552` |
| [B · lengua y metadatos](B.md), III | 56 IDs estructurales y 29 señales numéricas recuperadas. Propuestas verificables para Aguinaldos 222 y el patronazgo/intención de 146, 150 y 234. Activos sin cambios. | `431b528871f1ea0a24012f4824ccba6291633552` |
| [C · función](C.md), V | Retira fragmentos terminales del seguimiento de TTS para que los callbacks tardíos no cambien el fragmento activo. Prueba de restauración D10 y regreso a D1 de 237. | `f651485eb0d0d57f3a43efe5b2e74f2bf55d6129`, `0418c34e45c19f449fad0c6828ac9c32331f2165` |
| [D · Rosario horizontal](D.md), V | Dos scrolls propios con viewport limitado por las medidas del modal. Conserva el orden y los controles del lote 46 en horizontal y el comportamiento vertical. Arnés de geometría, toque, alias y capturas. | `bb8226628ca8c2b509f0aad993736f73c0ea13a8` |
| [E · cierre técnico](E.md), VI | Recepción de entregas anteriores, verificación de concordancia, generador de índice y manifiesto de aceptación. | Commit de este informe |

El diff de cada commit se aplica respecto a su padre. Los toques de C y D ocurren en archivos distintos y se pueden seleccionar desde R2 por SHA. El commit de A/B solo contiene evidencias y propuestas. El generador E es de solo lectura. Ningún cambio de esta entrega incrementa la cobertura ritual.

## VALIDATION

- [C · base y candidato](C.md) con el mismo programa y compilador Kotlin 2.2.21. Base exit 1 por callback del fragmento anterior. Candidato exit 0 con fragmento activo intacto y final correcto. Chaty integró esta corrección en `ca64b9eb` y registró `assembleDebug` y 29/29 métodos en `RosaryNarrationTest` y `NarrationPlaybackTest`. El test Compose de 237 sigue pendiente.
- [B · comprobador editorial](B-validation.txt). Tres anclas de reemplazo en 222, más nueve en el índice, todas presentes y reversibles en memoria. No ratifica decisiones editoriales.
- [D · restricciones y arnés](D.md). Los tamaños publicados son calculados. Los rectángulos, interacciones, foco y capturas de Android quedan por ejecutar y conservar con el mutex de Chaty.
- [E · regeneración](E-validation.txt). 264 cuerpos/fixture/procedencias, 3.224 jornadas y 792 filas en los dos cortes. El salto de 01dfd3bf a la base renueva solo el hash de 270. Se conservan 609/611, 6.621 jornadas, 550 reservadas y 18 omisiones más 14 enlaces. Se verificó `git diff --check` en los commits candidatos. Sobre la nueva R2 `ca64b9eb`, el índice incorpora los deltas 210/270 y las anclas B siguen vigentes. Los diffs de app de D y de la prueba nueva de 237 son aplicables en esa revisión.

## BLOCKERS

- **A:** edición y orden interno atestiguados. Mantener 055 PT y 096 ES en el expediente de Chaty. 010 ES sigue esperando identificación de la oración diaria con la rúbrica local de cuatro Avemarías.
- **B:** Chaty decide si incorpora y documenta las propuestas. Conservar los testigos reservados, el historial y la separación de intenciones y patronazgos. La variante 221 D9 y los demás casos reservados siguen en su alcance original.
- **C/D/E:** Chaty ejecuta las clases dirigidas bajo el mutex indicado, coordina la crítica y la comprobación física, y revisa e integra los commits seleccionados. Se preservan R2, CatholicGPT, el árbol compartido y las decisiones de publicación.

Ad maiorem Dei gloriam.
