# Propuesta editorial/funcional — NO aplicada

Estos ajustes son necesarios si se ratifica la integración de los tres candidatos estrictos. No forman parte de ellos: el encargo protege metadatos y demás lenguas. No cambiar globalmente el scalar `editorialSourceUrl`, ni ejecutar un checkout de los activos, ni alterar archivos ajenos.

## Enlaces y rótulos

| ID | Campo | Propuesta de valor / tratamiento |
|---|---|---|
| 096 | D1 editorialSourceUrls | ES `https://www.ewtn.com/es/oracion/novena-a-san-juan-bosco`; EN/PT conservar URL inglesa EWTN que tenían como fuente común (testigo de familia, no permiso PT). D2–9 conservar ausencia de CTA. |
| 132 | D1 editorialSourceUrls | PT `https://www.paroquiasaosebastiao.org.br/site/novena-de-sao-sebastiao/`; ES `https://catholicnovenaapp.com/es/novenas/novena-a-san-sebastian/`; EN `https://catholicnovenaapp.com/novenas/st-sebastian-novena/` (ambas documentadas por lote20/21; la URL común Cartaya actual es ajena también a ES/EN). D2–9 sin CTA. Ajustar EN/ES únicamente con autorización, preservando sus cuerpos/notas. |
| 210 | D1 editorialSourceUrls.pt | `https://padrepauloricardo.org/blog/novena-em-honra-ao-sagrado-coracao-de-jesus`; Oremus queda en nota; ES y EN exactos actuales. D2–9 conservar overlays vacíos. |
| 096 | index.title.es | `Novena a San Juan Bosco (forma salesiana abreviada)` o título oficial `Novena a San Juan Bosco`; no «forma breve» que identifica otra familia. |
| 132 | index.title.pt | Restaurar título oficial `Novena a São Sebastião - Fortaleza e Proteção`. |
| 210 | index.title.pt | Restaurar título oficial `Novena ao Sagrado Coração de Jesus - Amor Divino`. |
| 096 | index.description.es | `Forma salesiana abreviada: conserva las oraciones comunes y repite el mismo texto durante nueve jornadas; faltan las oraciones propias de cada día.` |
| 132 | index.description.pt | `Forma paroquial brasileira abreviada: o exemplo e a oração do primeiro dia repetem-se nas nove jornadas; as demais reflexões, orações próprias e leituras aguardam fonte reutilizável.` |
| 210 | index.description.pt | `Série meditativa portuguesa abreviada: conserva as orações comuns e repete a meditação do primeiro dia; as demais oito meditações aguardam fonte reutilizável.` |

## Provenance y notas cruzadas

Preservar las fuentes históricas existentes identificándolas como alternativas, no fuentes del cuerpo activo. Actualizar solo `origin.es` 096, `origin.pt` 132/210 para describir familia oficial abreviada, derechos pendientes y no atribuir traducción a santos/publicadores. Añadir a fuentes 096 EWTN ES y Salesianos Paraguay; 210 CNP 2021 y Oremus. 132 ya contiene fuente Afonso Cláudio. Corregir `history.pt` 210 final que afirma nueve propias históricas activas, y `pastoralNote.pt` 210 para conservar CIC 478 sin referencia al dicho de D7 de Vilariño como si siguiera en el activo. Mantener las demás reservas pastorales, en particular 132 salud y penitencia, y todo el historial no afectado. En 096 EN/PT D1 eliminar únicamente afirmación de que ES es traducción del breve; aclarar diferencias de familia y que signo de cruz/jaculatoria son elementos de la compilación local ya presentes. No introducir permiso implícito ni llamar completas las tres abreviaciones. Registrar la corrección de familia en matriz e informe R2; no marcar como omisiones restauradas. No realizar cambios de identidad, progreso o calendario.

## Implementación propuesta (solo diseño)

132 PT: si `paragraphs.size == 15`, `paragraphs[6]` es `(mencione o pedido aqui…)`, `paragraphs[9] == "fazer o pedido"`, `paragraphs[10] == ". Por Cristo nosso Senhor. Amém."`, `paragraphs[12] == "São Sebastião, confessor da fé, rogai por nós."`, usar `abbreviated(exact("Pai Nosso, Ave Maria e Glória ao Pai.", listOf(pn, am, gl)))` y exigir único bloque en 11. Añadir ID a rama TTS de `commonSteps`; los grupos escritos ES/EN retornan antes, sin duplicar. No remover el segundo lugar de petición ni añadir un marcador sin decisión editorial.

210 PT: si `paragraphs.size == 14`, marcador en 4, V/R 8 y cierre 11 coinciden literalmente con base, usar `abbreviated(exact("Pai-nosso, Ave-Maria e Glória.", listOf(pn, am, gl)))` y exigir único bloque en 7. La rama TTS existente ya expande. Verificar fórmula duplicada antes/después de la rúbrica, tamaño/orden alterado, índice equivocado, cuerpo de oración preservado y recuento anterior invalidado por cambio de identidad. 096 ES no activar contador hasta resolver «Dios te Salve» con edición autorizada; 096 EN/PT no cambiar.

No se implementó ni compiló ninguna propuesta. La integración debe incorporar en un solo cambio coherente cuerpos, metadatos aprobados, contador/audio y tests, o mantener recitación manual y pruebas explícitas de fail-closed. No aplicar estos ajustes fuera del alcance autorizado.
