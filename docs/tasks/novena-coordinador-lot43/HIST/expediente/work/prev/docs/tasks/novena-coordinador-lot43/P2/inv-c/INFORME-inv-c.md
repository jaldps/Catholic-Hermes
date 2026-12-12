# Inventario C — novenas con archivo 176–275 (R2 5eae56ef)

Alcance: promesas/indulgencias, atribuciones y pasajes doctrinales o pastorales materiales. Solo se señala: no se eliminó ni suavizó nada y esto no es aprobación eclesial.

## Entregables
- `inv-c-inventario.csv`: una fila por ID (85 IDs), con el hallazgo de mayor riesgo de cada uno.
- `inv-c-hallazgos.csv`: los 113 hallazgos, con columna `nota`. Cada ID tiene una o más filas.
- La columna `tema` usa solo promesa, indulgencia, atribución, doctrina o pastoral. La columna final `subtema` conserva la prioridad original (salud, sufrimiento, antijudaismo, superstición).
- Scripts reproducibles, que se corren con `python3 -I`: `scan.py`, `para.py`, `cand.py`, `cand2.py`, `show.py`, `findings.py`, `build.py`. `build.py` comprueba que cada cita sea una subcadena literal del JSON.

## Cobertura
- Existen 85 archivos con número 176–275 y los 85 tienen entrada en `index.json`. Faltan 246–254 y 256–261.
- Campos revisados: `meditation`, `prayer`, `intentionGuidance`, `editorialNote` y `scripture` de todos los días, más `description`, `promises` y `miraculousHistory` del índice.
- `promises` y `miraculousHistory` están vacíos en los 85.
- Idiomas:
  - ES se leyó por hits. Eran unos 1700 hits en bruto, y 904 tras corregir los límites de palabra.
  - EN/PT se revisaron con los mismos patrones, más un barrido de hits que no tuvieran contraparte ES en el mismo día. Ese barrido no encontró nada nuevo material salvo 189 EN d7 y las descripciones EN/PT de 205 y 215.
- Resultado por ID: alto 20, medio 37, bajo 28; 30 IDs marcados `requiere_revision_competente = sí`.

## Pruebas ejecutadas y citadas
- Ejecutadas:
  - Búsqueda de patrones multilingües.
  - Lectura de los hits y de todas las `editorialNote` de ES (30 IDs).
  - Extracción literal de citas.
- Citadas, no verificadas:
  - Normas y documentos que aparecen en las notas del repositorio o que menciono como referencia: Nostra aetate 4, CEC 597, CEC 405, Mater Populi fidelis nn. 67–68, fechas de canonización.
  - Autorías, aprobaciones y estados canónicos: Dolindo Ruotolo, Gertrudis, Mechtilde, Bernardo, estado de Sheen.
- No hay ninguna consulta web, así que no se confirmó ninguna fuente externa.

## Límites
- No se leyó íntegramente cada novena. Las más largas (220, 226, 238, 239, 240, 218, 219) repiten bloques por día.
- Los IDs 180, 183, 191, 194, 197, 202, 209, 211, 224, 225 y 233 se marcaron «bajo / sin acción» tras barrido por patrones y hits. Esa lectura es parcial.
- Los patrones no detectan afirmaciones narrativas sin palabras clave. Por ejemplo, los relatos de milagros solo se hallaron donde aparecían términos como «milagro», «curó» o «sana».

## Casos pedidos
- **271 d9** («los Judíos deicidas»; EN «deicidal Jews»; PT «judeus deicidas»): registrada, riesgo alto, se mantiene verbatim por decisión de Jose. Disposición: sin acción, solo registro. Requiere revisión competente: sí.
  - Hallazgos adicionales de 271: d5 «segurísima de que todo cuanto pidas… se te concederá» (garantía) y d1–d2 («tremendas desgracias que nuestros pecados reclaman», sufrimiento ligado al pecado).
- **232**: suspendida, registrada, riesgo alto (maldiciones heredadas). No se reabre. Su descripción del índice ya remite al CEC 405. Se señala `requiere_revision_competente = sí` solo para que el ítem 11 la tenga en cuenta.
- **262 d9**: el cuerpo R2 no contiene en el día 9 una práctica penitencial (`intentionGuidance` d9 vacío). Las prácticas penitenciales («obsequios» de mortificación de los sentidos) están en d5–d8. Verificar contra la restauración si el encargo se refería a d9.

## Prioridad alta (20 IDs con riesgo máximo alto)
- **Garantías o promesas de curación**
  - 205: «devuélveme la salud» y «sanación milagrosa», sin nota.
  - 215: «no ha habido uno… desamparado»; EN/PT del índice: «hear our prayer in the instant».
  - 221: «Hago milagros en proporción a tu pleno abandono»; «Te prometo por Mi amor… te liberaré»; metáfora que desalienta el tratamiento; locuciones atribuidas a Jesús.
  - 255: «dando salud á todos los enfermos»; nota existente.
  - 240: «Todo lo que pidas a San José, lo recibirás»; nota existente.
  - 242: fertilidad; nota existente, pero la descripción del índice no la lleva.
  - 271 d5.
  - 275 d8–d9: cifras de milagros y reliquias.
- **Sufrimiento, coerción y mortificación**
  - 190: cilicio, corona de espinas y ayuno, sin nota.
  - 182, 184, 198, 217: notas existentes; conviene validar que sean suficientes.
  - 189: matrimonio abusivo y «causas imposibles», sin nota.
  - 219 y 244: novenas políticas, sin nota de neutralidad.
- **Antijudaísmo y lenguaje sobre otros pueblos**
  - 271 d9.
  - 263 («victoria contra los Infieles», «extirpación de las heregías»).
  - 255 d9 («Indios… Idolatría»).
  - 227: «infieles»; riesgo medio.
  - 222 d7: «raza judía… predilección inexplicable»; riesgo medio.
- **Mediación mariana universal**
  - 268 d1, d6, d8.
  - 269 d1, d2, d7.
  - Las notas de 213 y 270 citan Mater Populi fidelis; 268 y 269 no llevan nota.
- **Racial**
  - 275 d1 y d3 (nota solo en d1).
  - 255: «negro, afeado» (nota existente).

## Atribuciones a verificar
- 201: textos atribuidos a Aquino que son de Agustín o de fuente no establecida.
- 206: el título dice «Beato» Sheen; estado canónico no verificado por mí.
- 210 d7: dicho atribuido al Padre eterno.
- 217: atribuciones a María Pierina y a sor María de San Pedro.
- 231: Mechtilde y las Tres Avemarías.
- 237: Memorare atribuido a Bernardo.
- 243: oración atribuida a santa Gertrudis.
- 238: autoría de la consagración del Cardenal Burke.
- 268: origen institucional de las intenciones.
- 222: indulgencia de la novena pública.
- 216: indulgencias de la Raccolta, ya señaladas como no trasladadas.

## Observaciones
- Muchos hits críticos ya llevan `editorialNote` que los mitiga. La disposición «sin acción» en esos casos significa que hay nota presente. No significa que se haya validado su suficiencia, que es lo que se pide a la revisión competente.
- Faltan notas en 177, 179, 181, 188, 190, 196, 205, 215, 221, 226, 227, 228 (a nivel de cuerpo), 230, 234, 235, 244, 245, 263, 264, 266, 268, 269, 271, 273, 274.
- En 275 la nota cubre solo d1.
- Las disposiciones son propuestas. Ninguna cambia archivos.
