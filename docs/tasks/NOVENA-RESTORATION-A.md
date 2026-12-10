# Restauración urgente 053 y 113 — 09-12-2026

## Decisión y alcance
Se han generado 053.json y 113.json completos en esta carpeta, a partir de las variantes íntegras de nueve jornadas que ya estaban en el repositorio. José autorizó expresamente traducción propia de material íntegro local; no se importaron oraciones de páginas modernas, no se presupone licencia abierta ni se atribuye autoría nueva al editor de los testigos. No se ha recuperado la edición española exacta de ninguna de las dos. Las traducciones son nuevas versiones identificables, no restauraciones diplomáticas del ES antiguo. No se mezclaron familias. No se alteraron el repo, índice, tracker, progreso, código, git, Gradle ni APK.

## 053 — novena-a-san-antonio-de-padua

Fuente directa: app/src/main/assets/novenas/053.json, nueve cuerpos PT preexistentes. Testigo de la familia: Milícia da Imaculada, https://www.miliciadaimaculada.org.br/espiritualidade/formacao/novena-a-santo-antonio-de-padua-e-de-lisboa (2020 según índice de búsqueda, líneas 59–200, nueve días, responsorio y letanía, crédito Livro Trezena de Santo Antônio e Via Sacra). No se ha identificado autor original ni probado que esa web sea titular de la compilación. La versión parroquial ES descrita en NOVENA-EDITORIAL-P1-A.md, https://www.stanthonyparish.org/wp-content/uploads/2024/06/SPANISH-novena-to-st-anthony-of-padua.pdf, sigue otra secuencia de particulares (virtudes; D5 pureza). No se incorpora su contenido ni se combina con el PT. EN antigua de ocho cuerpos únicos tenía D3=D9 y pertenece a otra familia, corroborada por parroquia https://sfschurch.com/novenas.php; para resolver duplicado sin copiar texto moderno se reemplaza coherentemente por traducción de la familia PT completa. Variante propuesta: novena biográfica con responsorio y letanía, traducción de los cuerpos PT locales. No se debe atribuir el nuevo ES a Bombín ni al testigo parroquial.

Pista adicional facilitada por prime después de iniciar las traducciones: edición histórica española ca. 1748, Sevilla, Joseph Padrino, https://farodecristo.com/clasicos/novena-san-antonio-padua-1748; 1767 https://liburutegibiltegi.bizkaia.eus/handle/20.500.11938/73469. No he colacionado estos ejemplares; podrían ser alternativa histórica preferente si prime la verifica. La entrega actual es candidata de uso práctico, completa y coherente, no asevera prioridad histórica de esta forma ni reemplaza la revisión del impreso.

| Día | Particular traducido de PT |
|---|---|
| 1 | Educación cristiana |
| 2 | Juventud, vocación religiosa y libertad de los hijos de Dios |
| 3 | Evangelización y testimonio |
| 4 | Humildad y vida oculta |
| 5 | Predicación y apostolado |
| 6 | Sagrada Escritura |
| 7 | Caridad y consuelo |
| 8 | Oración, renuncia y dominio de sí |
| 9 | Reconciliación y paz |

Estructura común conservada de PT: cruz, oración inicial, un marcador de intención, final de inicial, particular, 1 PN / 1 AM / 1 Gloria, memorare de san Antonio, responsorio con cuatro repeticiones del estribillo e incluido su propio Gloria, letanía, V/R, colecta, cruz. Se explicitan las respuestas implícitas en la letanía ES/EN (36 invocaciones al santo y cuatro invocaciones divinas); no son nuevas peticiones ni se duplica el ciclo. En ES/EN los tres rezos iniciales quedan en líneas independientes. PT conserva su rúbrica original de lista conjunta, que anuncia también los textos que siguen; comprobar que no se dupliquen en UI/contador. Las traducciones del responsorio son de sentido, no versiones métricas oficiales.

Cambio editorial doctrinal puntual D9 PT y traducciones: el texto local atribuía a los pacíficos la visión de Dios, confundiendo Mt 5,8 (limpios de corazón) con Mt 5,9 (trabajan por la paz, llamados hijos de Dios). Se sustituye sólo esa conclusión por la promesa correspondiente a Mt 5,9. En las traducciones D3 "infiéis" se vierte respetuosamente como quienes no conocían la fe; D8 conserva relato histórico de penitencia sin instruir prácticas lesivas. El responsorio tradicional y memorare expresan confianza intercesora, no garantía de curación o éxito, ni fórmula mágica. Recomendación para provenance: explicitar carácter devocional y subordinación a voluntad de Dios; no afirmar aprobación eclesial de estas nuevas traducciones.

Campos modificados: days[0..8].prayer.es/en y meditation.es/en (36 valores); days[8].prayer.pt y meditation.pt (2 valores). D1–8 PT íntegros idénticos. 38 valores. Otros campos y numeración preservados. El cuerpo anterior ES/EN no se presenta como combinado o como traducción oficial.

## 113 — novena-a-san-martin-de-porres

Fuente directa: app/src/main/assets/novenas/113.json, nueve jornadas EN preexistentes, cotejo de temas con PT local completo. Antecedente identificable: Catholic Truth Society, Manila, Novena And Prayers To Saint Martin De Porres (1963 según ficha), https://www.pamphlets.info/Manila/ctsmpr063/; confirma familia de virtudes (la oración común y número de AM difieren: diez en el testigo de 1963, tres en la edición local). Testigo adicional https://servi.org/read/novena-to-st-martin-de-porres/ y https://catholicnovenaapp.com/novenas/st-martin-de-porres-novena/. No se importaron textos de estos sitios ni se presume dominio público del impreso de 1963. La redacción tras canonización se distingue de la variante ES atribuida a E. Pérez Hermida, https://smporres.archimadrid.es/?page_id=357. No se restaura Pérez Hermida porque no se recuperó copia local íntegra autorizada de esa edición; no se usa su D1 como común para las otras jornadas. No atribuirle la nueva versión. Traducción propia ES integral de la familia de virtudes EN, coherente con PT, conforme a autorización de José.

| Día | Particular y súplica |
|---|---|
| 1 | Humildad |
| 2 | Amor a Dios |
| 3 | Amor a los pobres |
| 4 | Fe |
| 5 | Confianza en Dios |
| 6 | Devoción a la oración |
| 7 | Espíritu de penitencia |
| 8 | Recompensa |
| 9 | Milagros e intercesión; colecta dirigida a Jesucristo |

Secuencia: cruz, oración común en dos párrafos, marcador único, encabezado del día, meditación, súplica propia, 1 PN/3 AM/1 Gloria, cruz. Preserva la versión local de tres AM y no importa los diez de 1963; EN/PT intactos. Se conserva distinción de relato y oración, incluidas preguntas D2 y cita de Mt 7,7 en D6. En D8 el erróneo exulted inglés se interpreta según el contexto como ensalzado. D9 se traduce la confianza como confianza, no promesa de resultado automático. No se atribuye al santo el poder divino independiente ni se garantizan curaciones. La formulación sobre circunstancias de vida en el común no debe interpretarse como legitimación de esclavitud o abuso; el D7 relata penitencia sin prescribir lesiones; el D4 es oración confesional de conversión, sin coerción. La nueva versión no reproduce la formulación racial/servidumbre de D1 de la anterior familia ES. Las afirmaciones históricas del testigo (p.ej. estudios de medicina, orfanato, prodigios) se conservan como relato devocional, no fueron auditadas biográficamente en esta ronda. Recomendación de provenance: contexto devocional, no promesa garantizada, sin aprobación oficial atribuida a traducción.

Campos modificados: days[0..8].prayer.es y meditation.es (18 valores). EN/PT íntegros iguales. Numeración y demás campos preservados.

## Pruebas estáticas ejecutadas
- Parseo original y candidato, raíz y esquema diario iguales, dayNumber 1..9 exactamente, un registro de índice por archivo con ID idéntico y numeración idéntica.
- Comparación de todos los campos: sólo cambios permitidos descritos arriba, 38 y 18 valores; igualdad prayer/meditation para cada lengua/día; ninguna cadena devocional vacía.
- En los 54 cuerpos (2 x 9 x 3): marcador de intención exactamente una vez; 053 responsorio y estribillo exactamente cuatro veces; 113 rúbrica de 3 AM exactamente una vez.
- Unicidad por comparación de cadenas sensible a mayúsculas: 053 antes 1/8/9, después 9/9/9; 113 antes 1/9/9, después 9/9/9.
- No se ejecutó Gradle, APK, TTS, tests UI ni contador; prueba dinámica pendiente. No se modificó la persistencia ni se reasignaron IDs; las nuevas versiones conservan número y posición de días, pero el contenido es otra variante y debe registrarse expresamente en provenance. El usuario que comenzó la antigua variante conservará su progreso, no se promete equivalencia temática de jornadas.

| Archivo | SHA256 original | SHA256 candidato |
|---|---|---|
| 053.json | 6AB54D5213FADCB73C590EE99D391F678068211700E6DE118202775F17E3BCA0 | 09DDB02C198CBBB8071B8A7A35219C51AA09047AB56886C97A6BA7341E4F66AD |
| 113.json | 47B10AEBB41290FDB743C729636BA9ACBC229114DF2C710A86A6E42618DAD9A4 | 78AC444786040F25DB9EDDD6CA88EF231FD13E7F9F323E3E88BAD6D8F3FB1DB0 |

UTF-8 sin BOM, JSON completo compacto, 053 258973 bytes, 113 80773 bytes. El auxiliar 053-translation-blocks.txt es material de generación, NO asset, no integrar.

## Revisión de UI
Se mantiene el veredicto GO estático anterior, sin bloqueador concreto: se releyeron las anclas actuales (PrayersAndNovenasScreen.kt 362, 373, 396, 1760–62, 1795, 2074, 2286, 2474–91, 2600 y MyPathSummary.kt 61), siguen los guards y aviso trilingüe con registro histórico. No se repitió git diff por la instrucción posterior de no git; no se revisó 128. Accesibilidad real con TalkBack, contraste y fuentes grandes, ruta restaurada 232/144 y progreso no cero siguen pendientes de comprobación dinámica por prime. No se certifica el APK.
