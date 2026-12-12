# Proyecto de Excelencia de las Novenas · restauración material y protección final

Codex para Chaty · 12 de diciembre de 2026. Base de trabajo
`fee2bfd7cbe6ce079650f4557c3fed9ae70d52f0`; encargo `d25b3fea`.
Entrega aislada `ext/novena-codex-r2-historical-completion`.

## RESULT

Se entregan seis candidatos trilingües de nueve días, guardas y pruebas
para Guadalupe y Atocha, y la disposición literal de Esquipulas. Los seis
JSON de propuestas preservan la identidad y las jornadas de catálogo y
quedan fuera de los activos de producción hasta que Chaty seleccione su
adopción. Lings es una novena histórica con oración y alabanza comunes.
Las demás propuestas son formularios editoriales a partir de exposiciones,
colectas u oraciones documentadas. El expediente distingue sus alcances.

## CHANGES

| Frente | Material | Candidato o referencia |
| --- | --- | --- |
| 077, 104, 176, 178, 195, 213 | Seis candidatos de cuerpo Android, ES/EN/PT, fuentes y folios, notas, títulos propuestos y reproducción byte a byte. La edición truncada de Ovando se documenta por imagen. | [Ediciones y transición](EDICIONES.md) · [Candidatos](candidatos/) · [Ovando](104-OVANDO.md). Primer lote `db40b03e7a1514f9deb89f4c3229609e2f9f9dd1`; 104 en la entrega final. |
| 238 | Padre Nuestro, Avemaría y Gloria completos en el lector y el audio, con controles por fórmula escrita. Se conserva la distinción entre la disposición ordenada por Catholic1 y la estampa de 2024. | `3a74f651f5acc98613548e1049ac22ccf12cc528` y corrección del arnés en `6d61a5c8f9d65321d072a74b59dbdd7d7de8fce4`. [Cuerpo, huellas y transición](238.md) |
| 215 | El Gloria de D3–9 se desarrolla en audio con un contador de una fórmula y huella exacta. D1–2, oración escrita, ofrecimiento y rúbricas restantes permanecen literales. | `2973006445430294f95e657c2ef8985f74e22104`. [Atocha y Esquipulas](215-255.md) |
| 255 | D1 especifica cantidades pero no el orden interno. D2–9 conservan las abreviaturas de sus rúbricas. Se verificó narración literal y ausencia de expansión en los tres idiomas. | [Atocha y Esquipulas](215-255.md) |

## VALIDATION

- Guadalupe 238: el [replay Kotlin](238-kotlin.txt) falla en la base
  donde falta el texto escrito. El candidato pasa **825 jornadas-idioma**,
  con tres fórmulas exactas y literales, mutaciones rechazadas, ID
  equivocado y restauración con identidad única. Primer fallo de arnés
  separado del fallo del producto. El progreso persistente usa los mismos
  IDs y días. El cambio de huella invalida únicamente el contador
  transitorio anterior.
- Atocha 215: el [replay Kotlin](215-kotlin.txt) falla en ES D3 con la base y
  pasa después, incluyendo 21 casos con Gloria y seis sin él. Con la misma
  ejecución se verificaron los **162 cuerpos** históricos candidatos y las
  **27 jornadas-idioma** de 255. Los fallos esperados por las mutaciones se
  comprueban dentro del replay, conservando la narración literal.
- [Reproducción de huellas de las seis propuestas](historical-hashes.txt)
  ejecutada. Los cuerpos de propuestas tienen `prayer == meditation`,
  notas previas y fuentes por lengua, con jornadas e intención preservadas.
  No se cambia el motor de voz, la base de datos o el alias.
- Las pruebas ejecutadas son comprobaciones puras aisladas. Chaty conserva
  la ejecución central de Gradle, XML y capturas. Clases dirigidas
  `com.example.NovenaOptionalPrayerTest`,
  `com.example.NovenaOptionalPrayerUiTest` y
  `com.example.NovenaOwnerDecisionsTest`. Para los formularios que se
  adopten, seguir [ediciones y transición](EDICIONES.md).

El corte histórico sigue en **609/611 y 6.621**. Tras validar el candidato de
238, los **550** cuerpos EN/PT antes reservados permiten un corte
comparable de **611/611 y 7.171**, sin sumar los 275 ES a ese denominador.
La eventual selección de nuevas familias requiere su propia conciliación
del inventario. 215 solo desarrolla una fórmula acreditada y 255 no altera
el inventario.

## BLOCKERS

- **104 completo:** el cuerpo devocional ofrecido usa una oración diaria
  íntegra; recuperar todos los propios de la edición de 1802 requiere un
  ejemplar que cubra el salto comprobado en D9. No se mezcló con otra
  recensión.
- **Formularios 077/104/176/178/195:** Chaty decide su adopción como
  formularios editoriales. Para 195, la portada del impreso brasileño
  registra reserva de traducción y la segunda oración de la forma
  abreviada queda como cuestión documental independiente. La variante
  de Lings para 213 requiere decisión sobre el cambio de recensión.
- **238 y 215:** validación central y crítica de interfaz y audio.
  No se infiere licencia, aprobación eclesial ni resultado físico. La
  rama conserva las excepciones protegidas y la historia de 143/232.

Ad maiorem Dei gloriam.

## Compatibilidad con la R2 recibida durante el trabajo

Al finalizar, `b16ffb1739ecc264b2016691caf0db1c365a7cb9` ya contenía Cartaya
y Vilariño. Se comprobó la aplicación conjunta de los cinco archivos
operativos en un índice aislado. La aplicación directa del diff detecta
el contexto cambiado de `NovenaLot61Sequences.kt`; la aplicación de tres
vías termina limpia y conserva ambos frentes. La fusión verificada de
ese archivo tiene blob Git `dc2b3e096a6983fdd1c324eae043698ddb25ca3f`.
Desde la rama de integración, Chaty puede usar el diferencial acotado
`git diff fee2bfd7 ext/novena-codex-r2-historical-completion -- app/src | git apply --index --3way`
después de traer las referencias y comprobar el árbol limpio. El árbol
compartido y R2 quedaron fuera de esta prueba.
