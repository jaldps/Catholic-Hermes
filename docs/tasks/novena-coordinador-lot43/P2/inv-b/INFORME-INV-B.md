# Inventario LOT43 ítem 10, tramo B: novenas con archivo 088-175

Base: R2 (`r2/app/src/main/assets/novenas/NNN.json` e `index.json`). Solo lectura. No se concede aprobación eclesial; no se elimina ni suaviza nada. Todo lo de abajo es señalamiento y propuesta.

Entrega: `INVENTARIO-088-175.csv` (88 filas, una por ID; columnas pedidas más `otros_hallazgos` para los puntos secundarios del mismo ID). Scripts en `scripts/`.

## Método y qué se ejecutó de verdad

Ejecutado (`python3 -I`):
1. `scripts/scan.py`: búsqueda de patrones ES/EN/PT sobre todos los campos de los 9 días (meditation, prayer, scripture, editorialNote, etc.), deduplicada por párrafo: 1488 hits (555 ES, 511 EN, 422 PT), clasificados en salud, sufrimiento, coerción, antijudaísmo, superstición, garantía, atribución y doctrina. Los campos `intentionGuidance` están vacíos en los 88 IDs.
2. Lectura manual de los 275 párrafos ES con hits relevantes, de las 88 `editorialNote` vigentes, y del texto completo ES de los 22 IDs sin hits, más los hits EN/PT cuya categoría no aparecía en ES.
3. Segunda búsqueda dirigida (indulgencia, imprimatur, «prometo», «nunca falla», quince oraciones, etc.) en los tres idiomas; y búsqueda sobre `description`/`patron`/`tags` del índice para esos 88 IDs (no pedida, pero aporta hallazgos de salud).
4. `scripts/build.py`: genera el CSV y comprueba que cada cita (≤25 palabras) es subcadena literal del campo indicado; 0 fallos. La columna `evidencia` y `dia` se calculan de esa coincidencia.

No ejecutado / citado de memoria (marcado en el CSV donde aplica): estado de Filomena (1961), documento de 2015 sobre judíos, CEC y documentos conciliares citados como referencia. No se consultó ninguna fuente externa ni se verificaron ediciones originales.

Limitación: el regex es solo candidatos; la clasificación es mía, pero cubrí ES a fondo y EN/PT solo por diferencia de categorías respecto a ES (los cuerpos son traducciones paralelas, salvo excepciones señaladas).

## Resumen

- Riesgo: 11 alto, 32 medio, 45 bajo. Temas primarios: pastoral 33, doctrina 27, atribución 14, promesa 12, indulgencia 2.
- Requieren revisión competente (9 sí en la columna): 98, 110, 126, 152, 153, 157, 160, 162, 164.
- Alto sin marcar revisión: 131, 138, 141 (nota separada) y 143 (ya decidido: nota separada con Nostra aetate 4 y CEC 597-598; solo registro).

### Lo más relevante

1. **143 Brígida de Suecia (antijudaísmo)**: «los judíos clavaron tus sagradas manos y pies» y «insultado y ultrajado por los judíos»; ya decidido, nota vigente D1-D9. Solo registrado. El cuerpo no contiene promesas ni indulgencias (las «promesas» populares de las quince oraciones no aparecen); la atribución a la santa es tradicional.
2. **Salud sin nota vigente**: 90, 98, 128, 131, 138, 141, 150, 174. El resto de novenas de salud (100, 111, 126, 132, 135, 152, 161, 164) ya traen nota. En el índice: 131 («contra el coronavirus para que Dios lo detenga»), 160 («sanación del dolor de espalda y de cabeza»), 145 («contra... los abortos espontáneos»), 174.
3. **Sufrimiento como expiación o víctima**: 98, 126 (poca fe como causa de enfermedad), 160 (víctima por el pecado), 162 (santificar el sufrimiento de niños maltratados; la nota solo está en D1 aunque el cuerpo es común los 9 días).
4. **Coerción/conversión**: 104, 107 (incrédulos), 113 D4 y 111 (ya anotados), 115 (lenguaje de «Antigua Alianza», posible lectura sustitucionista; criterio como 143). **153**: patronazgo y descripción del índice «por los judíos conversos»; se señala para revisión competente (solo índice, no el cuerpo).
5. **Promesas/garantías de lenguaje**: 91 (Memorare a José), 141, 157 («obtendré lo que te pido»), 111 («auxilio infalible»), 104 («socorrer visible y prontamente»), 88/104/114/92-PT (votos del orante). Indulgencias: 94 y 167 las declaran históricas en nota; no hay indulgencias vigentes afirmadas.
6. **Atribución**: 103 (citas papales no comprobadas; notas vigentes), 127, 97, 93, 136 (identidad y culto de «Santa Abigail»), 157 (Filomena: estatus del culto), 163 (oración atribuida a Gertrudis; descripción del índice habla de «poderosas oraciones para liberar a las almas»).
7. **Pastoral sensible sin nota**: 129 (hallar cónyuge), 138/165 (violencia sexual y «pureza»), 170 (infertilidad), 171 (perdón y esclavitud), 109 (pureza/escrúpulos), 172 (lenguaje militar).
8. **Cobertura de notas**: 104 y 162 muestran nota solo en un día aunque el cuerpo es común los 9 días. Revisar si la UI muestra las notas de D1 en todos.

## Tabla de casos con revisión competente

| ID | Motivo breve |
|---|---|
| 98 | Sufrimiento como medio de expiar pecados; petición de salud; atribución «espinas/rosas» |
| 110 | «ya estaría condenado de no ser por María»; «santa esclavitud» |
| 126 | Enfermedad vinculada a poca fe; penitencias corporales; cáncer/sida |
| 152 | Salud mental, «conformidad» con la voluntad divina; validar nota |
| 153 | «Judíos conversos» en patronazgo/descripción del índice |
| 157 | Culto/historicidad de Filomena y «obtendré lo que te pido» |
| 160 | Víctima por el pecado, estigmas, sanación de dolores |
| 162 | Sufrimiento de niños maltratados «santificado»; nota solo D1 |
| 164 | Nota con posición moral-médica sobre embarazo |

## Tabla de riesgo alto

98, 126, 131, 138, 141, 143, 152, 153, 157, 160, 162.

## Notas de proceso

- Las citas «Memorare», «obras milagros», «patrón de...» en categorías de bajo riesgo se registran solo en `otros_hallazgos`, no se cuentan como alto/medio.
- El campo `evidencia` indica `days.meditation+prayer`: ambos campos contienen el mismo texto en estos IDs.
- Los IDs 88-175 coinciden con el índice sin huecos (88 de 88).
