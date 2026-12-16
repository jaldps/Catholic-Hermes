# Lote 68 — fórmula escrita, legibilidad y contexto pastoral (12-XII-2026)

Base e608dbed6fe4f245a02a85bb22b338acda7da8e4; rama ext/novena-restoration-r2. No se modifican los cuerpos de oración, meditaciones, intenciones ni orden ritual. No se cambia ningún permiso o certificación.

## Implementación

- 003 ES, nueve jornadas: Avemaría completa ya escrita en p6, después de p5. Registro voluntario de una fórmula escrita; guarda de cuerpo completo por ID/idioma, restauración por identidad, deshacer y navegación independientes de la finalización del día. Narración literal sin duplicar fórmula; EN/PT sin cambios.
- 024 ES/EN/PT D3/D7: seis notas previas específicas de perdón y liberación, conservando literalmente como prefijo el contexto anterior. No obligar al contacto con agresores ni interpretar sufrimiento como señal demoníaca.
- 255 ES/EN/PT: 27 notas previas sobre lenguaje penitencial de 1791, salud, curación y dignidad sin distinción de color. La edición histórica, los versos, las abreviaturas y las atribuciones permanecen intactos. La serialización JSON de 255 pasa a compacta; se comprueba reversión semántica íntegra de ambos activos. Procedencias, seis filas de matriz y dos hashes de fixture actualizados, solo por las notas. 33 notas, 87 loci exactos.
- 077 ES, 121 y 185 ES/EN/PT, 148 PT, 255 ES/EN/PT: se destaca tipográficamente V., R. o R/ escrito, sin insertar etiquetas, repeticiones ni cambiar la narración, el texto compartido o el orden. Guardas completas y 162 párrafos en 99 jornadas-idioma. No se suman a la cobertura ritual.

## Pruebas y evidencia

Primera batería 16146: assembleDebug y 24/24 métodos, ocho clases, 18 marcadores. Regresión 26618: 37/37 métodos en 14 clases adicionales, sin repetir assembleDebug. Repetición visual 74551: 3/3 métodos ya incluidos, 61 métodos distintos, 23 XML y 28 capturas. Todos los Gradle bajo Global\CatholicHermesGradle. La primera captura de respuesta 255 no muestra el párrafo objetivo aunque el test comprobó sus atributos semánticos: no usarla como prueba visual de la respuesta. La prueba reforzada exige desplazamiento, visibilidad y límites por encima del dock; la captura separada captures-visual/lot68-esquipulas-en-response.png se inspeccionó y muestra R/ y la respuesta completa a 180% en alto contraste. No equivale a validación física, TalkBack o audio audible.

## Cotejo complementario

[Examen contextual](contextual-followup.md): 243 EN/PT conserva las siete invocaciones y seis respuestas de su testigo de 1907; otras recensiones tienen siete respuestas. No se añade una respuesta ni se altera la familia ES. 046 ES/PT: [candidato editorial no aplicado](046-editorial-candidate.csv), 18 jornadas-idioma, 36 sustituciones simuladas en prayer/meditation, reversibles. SHA256 del candidato compacto 649dbcf32d5a06c5087c6eb16cc27e1f9b893a3dca55f73aa9a06f6d380cf6ee; el activo mantiene su huella. Requiere decisión editorial sobre adaptación y tratamiento de derechos. No se atribuye al testigo corregido. Se identifican contextos previos de 152/242 y encabezados literales como trabajo adicional. No se cierra la revisión residual por cribado.

## Reproducción

Desde la raíz, PowerShell 5.1, UTF-8:

```powershell
$p='docs/tasks/novena-source-evidence/lot68-2026-12-12/VerifyLot68.ps1'
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path $p).Path,[Text.Encoding]::UTF8)))
```

Reconstruye notas, roles, candidato no aplicado, inventarios, evidencia XML y capturas y encadena los verificadores anteriores. Los verificadores históricos aceptan únicamente las transiciones de huella exacta documentadas, reconstruyendo la evidencia del estado original. No se reemplazan CSV históricos ni resultados de pruebas. Para pruebas nuevas, RunTargetedTests.ps1 exige nombre de intento distinto y clases dirigidas.

## Inventario

591/591 ordinarios (5319 jornadas), 18/20 especiales (1302; 550 reservadas 238 EN/PT), 609/611 pares rituales (6621 jornadas), 157 fuera del inventario de contadores (incluye 016 EN/PT, solo navegación). Universo 768 no excluidos +24 filas excluidas, 256 activos no excluidos, 264 hashes fixture, 792 matriz. Cola 18+14 sin cambio. Las notas y la legibilidad no aumentan el recuento ritual.

- duration-coverage.csv: 091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707.
- outside-counter-inventory.csv: fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176.
- 046-editorial-candidate.csv: 404a4813dd4bc0120376681b40e5863332859a4158d5b1f1441c2a98860d9d9f.

Las seis fases continúan abiertas. No hay crítica independiente, integración ni publicación.
