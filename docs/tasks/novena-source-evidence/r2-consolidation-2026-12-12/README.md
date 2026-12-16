# Consolidación R2 — trabajo interno posterior al lote 71 (12-XII-2026)

Base funcional acreditada 5eae56ef4961b83884107887fba56885b4c0e5a8; base de esta transición 376a53c8479bf85f1172293a3a60d498f6bdd520 (solo dos encargos GitHub). No se modifica la rama oficial.

## Intervenciones propias: 034 La Salette y 157 Filomena

- 034 ES/EN/PT D1,2,3,6,7,8,9 (21 notas): petición no transaccional; mérito como cooperación con la gracia; lenguaje punitivo no justifica daño ni atribuye desgracias concretas a pecado; intercesión de María subordinada a Cristo. D4 y D5 no contienen en los loci examinados una técnica lesiva ni una nueva garantía: no se añadió una advertencia por mera mención de mortificación, ayuno o arrepentimiento.
- 157 ES/EN/PT D1–9 (27 notas): certeza de obtener exactamente lo pedido contextualizada antes de orar o escuchar; distinción entre tradición devocional e historia comprobada y preservación de la nota general existente. D2/D7: no exigir soportar maltrato/peligro; D8: cuidado de la salud compatible con la oración. No se cambia el estatuto litúrgico, la atribución ni la recensión. El contexto histórico de 1961 se conserva del expediente de procedencia existente, no es nueva certificación de ese expediente.

Fundamentos oficiales inspeccionados 12-XII-2026, con enlaces por idioma en pastoral-context.json: CEC 2735–2741 (petición y confianza filial), 2007–2011 (mérito), 311–314 (providencia y mal), 2288 (cuidado de la vida y salud), 1508–1509 (enfermos y curación), 67 (revelaciones privadas), 970 y Dicasterio para la Doctrina de la Fe, *Mater Populi fidelis* 4-XI-2025, nn. 24–29 y 45–47 (intercesión subordinada y gracia). No se reescriben oraciones para hacerlas doctrinalmente más fáciles. No se pretende aprobación eclesial.

48 notas en 16 jornadas por tres idiomas, 57 loci exactos. ReviewPastoral.ps1 reconstruye desde Git la transición exacta de dos activos, dos entradas de procedencia (p1/p3), dos hashes fixture y seis filas de matriz, verifica reversión semántica de todos los campos y conserva permisos y certificación. pastoral-evidence.csv contiene SHA por oración, meditación, intención y nota; pastoral-loci.csv contiene los loci literales y hashes de párrafo. No cambio del código de producción ni nuevo cómputo ritual.

## Evidencias auxiliares y reparto real

Los agentes reales Codex y Coordinador reciben sus encargos a través de GitHub, commit 376a53c8. Las dos revisiones auxiliares iniciadas durante la identificación anterior no sustituyen sus entregas ni una crítica independiente.

- [Documental auxiliar](documentary-auxiliary/INVESTIGACION.md): cinco vías diferenciales, cero nuevas restituciones. Reconciliación original de 32 omisiones: 19 restituidas localmente pendientes de revisión y 13 retenidas; se añadieron después cinco omisiones y 14 enlaces, 32 reservas actuales. Los CSV conservan evidencia y requisito por caso. El verificador original auxiliar se conserva byte a byte; su destino y guardas corresponden a su entorno de staging histórico. VerifyConsolidation.ps1 revalida sus resultados seleccionados contra la matriz y activos vigentes. No se toma una pista no inspeccionada como testigo.
- [Funcional auxiliar](functional-auxiliary-report.md): cribado de 157 pares/2285 jornadas-idioma, propuestas 002 EN/PT (apertura narrada) y 255 D1 ES/EN/PT (dos registros independientes), con riesgos, reservas y pruebas propuestas. No se integra el diff ni se acredita su comportamiento hasta recepción, revisión y pruebas; Codex real debe aprovechar esta investigación y no duplicarla. Los 24 días restantes de 255 tienen remisión abreviada no resuelta. El informe también propone comprobar recorridos de duración 218/219/237. No sustituye una auditoría funcional exhaustiva.
- El Coordinador real continúa LOT43 P2 con siete investigaciones, mantiene Rosario horizontal P3.13, y debe atender las vías documentales pendientes. Chaty integra los resultados justificados y centraliza Gradle.

## Reproducción

En la raíz de la rama de trabajo, Windows PowerShell 5.1, sin ejecutar Gradle en paralelo:

1. VerifyLot71.ps1 fue ejecutado con exit 0 en sesión 84294 **antes** de cambiar hashes (base 376a53c8). El transcript original, verify-lot71-baseline.txt, conserva el encadenamiento hasta las pruebas históricas. SHA-256 afb1d6b39dd734700cb01c17d0cdbffbfe245a62dc2234c2ed642758ba2ab696. Se puede reproducir directamente en una copia aislada de esa base con las exclusiones históricas preservadas. No repetir compilaciones antiguas.
2. ReviewPastoral.ps1 -Verify reconstruye exactamente la transición y comprueba los archivos efectivos. VerifyConsolidation.ps1 -StaticOnly verifica además la identidad del transcript, invariantes, conservación de evidencia histórica, reservas y cobertura. Los dos primeros intentos del nuevo verificador estático (51466 y 1707) fallaron por una expectativa errónea sobre la ubicación del marcador final y por la envoltura de arrays de ConvertFrom-Json en PowerShell 5.1; corregidos sin relajar ninguna cardinalidad. Sesión 88970 exit 0.
3. RunTargetedTests.ps1 ejecuta solo las clases indicadas bajo Global\CatholicHermesGradle con --max-workers=1; conserva intentos XML, marcadores, capturas y logs. No sobrescribir un intento. VerifyConsolidation.ps1 concilia los XML efectivos y los hashes de capturas, sin ejecutar Gradle. La prueba de audio es callback literal; UI/semántica son simuladas, no prueba física ni escucha real.

## Estado verificable

591/591 pares ordinarios (5319 jornadas), 18/20 especiales (1302 acreditadas), 609/611 rituales, 6621 jornadas. 550 reservadas 238 EN/PT; 157 fuera del inventario, incluidas 016 EN/PT solo navegación. Se conserva el inventario histórico de 264 entradas, 256 activos no excluidos, 792 filas, 768 pares no excluidos y 24 excluidos. Las notas no acreditan recitación.

Este expediente es sucesor y **no una conclusión de las seis fases**. Ver [estado y condiciones de salida](review-handoff.md).


## Validación dirigida acreditada

Validación ejecutada: sesión 16991 exit 0, assembleDebug y 19/19 métodos en 8 clases, 8 XML, 6 marcadores, 3 capturas inspeccionadas (320dp, 130%, claro y oscuro con alto contraste). La captura de Filomena EN requiere desplazamiento para el resto de la nota; no se acredita visibilidad simultánea de todo el texto. La excepción secundaria AWT/KSP no impidió compilación ni pruebas. Verificador sucesor 55973 exit 0. No dispositivo físico ni audio audible.

Los originales auxiliares INVESTIGACION.md y Verify-Documentary.ps1 terminan con una línea vacía; se conservan sus bytes y hashes mediante una excepción de whitespace exclusivamente blank-at-eof para esos dos archivos, sin relajar el control del resto de la entrega.
