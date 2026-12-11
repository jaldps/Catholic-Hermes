# Cotejo automatizado Intercede — 30 pendientes ordinarios

11-12-2026; rama ext/novena-restoration-r2, HEAD inicial f176cfbbe774a713c621786c0810785bc9d4a218. Solo staging; no candidatos ni edición de activos o matriz.

**Selección:** 079, 080, 081, 082, 083, 084, 085, 086, 087, 088, 089, 090, 091, 093, 095, 099, 100, 101, 102, 105, 106, 107, 108, 109, 110, 112, 114, 115, 116, 117. Los 30 IDs tenían las tres filas `pendiente_cotejo_fuente` y prioridad `ordinaria` en la matriz al inicio; selección comunicada al coordinador. Se excluyen 012 y los siete IDs ajenos (262, 263, 267, 268, 269, 271, 276), así como los lotes previos identificados en staging. No consta conflicto de asignación comunicado al trabajador.

## Resultado

| Resultado por jornada/idioma | Cantidad | IDs |
|---|---:|---|
| Igualdad de cuerpo normalizado con Intercede | 729 | 27 IDs, todos ES/EN/PT y D1–9 |
| Hueco común respecto del testigo actual; revisión manual | 54 | 100 y 114, todos ES/EN/PT y D1–9 |
| Diferencia de redacción común; revisión manual | 27 | 106, todos ES/EN/PT y D1–9 |
| Total | 810 | 30 × 3 × 9 |

Las 90 páginas tienen título igual al de la matriz al comparar tokens, URL canónica y alternativos EN coherentes, idioma HTML correspondiente y secuencia fuente D1–D9 sin huecos; no hubo errores de extracción. Los 810 cuerpos locales tienen `prayer` = `meditation` de manera literal. En 70 pares ID/idioma exactos hay un formulario común repetido (la fuente también repite); en 11 pares exactos hay nueve cuerpos distintos (082 ES, 088 ES/EN/PT, 093 ES/EN/PT, 099 ES, 101 ES/EN/PT). Los nueve pares manuales repiten ambos un único cuerpo. No se deduce pérdida de jornadas de la mera repetición.

## Casos manuales

Las estadísticas muestran un único tramo entre prefijo y sufijo iguales por tokens. Se consultó el fragmento EN en memoria para identificar su función, sin persistirlo. La coincidencia de patrones en ES/PT se comprueba individualmente por todos los días; no se afirma identidad de traducción, ni origen de la divergencia.

| ID | Idioma | Tokens del tramo local | Tokens del tramo fuente | Prefijo / sufijo iguales |
|---|---|---:|---:|---|
| 100 | EN | 0 | 31 | 142 / 60 |
| 100 | ES | 0 | 31 | 140 / 65 |
| 100 | PT | 0 | 32 | 132 / 61 |
| 106 | EN | 43 | 36 | 442 / 166 |
| 106 | ES | 41 | 37 | 442 / 161 |
| 106 | PT | 37 | 33 | 428 / 165 |
| 114 | EN | 0 | 20 | 422 / 17 |
| 114 | ES | 0 | 21 | 393 / 14 |
| 114 | PT | 0 | 20 | 407 / 12 |

- **100 Juan Diego — hueco confirmado frente a Intercede actual.** [Testigo EN](https://catholicnovenaapp.com/novenas/st-juan-diego-novena/); URL ES/PT exactas en pages.csv. El texto actual del testigo contiene una súplica de intercesión e imitación de las virtudes del santo, situada después de la mención de la tilma e inmediatamente antes del marcador de intención. Falta el tramo en los nueve días de cada idioma. No son nueve propias, sino una sección del común. Tanda 12 documentaba la tradición del Nican Mopohua, que no acredita autoría de este formulario moderno. Sin permiso ni edición histórica exacta, no importar. No atribuir el hueco al importador sin testigo de la época de importación.
- **106 León Magno — variante de adaptación temporal, no pérdida neta de una propia.** [Testigo EN](https://catholicnovenaapp.com/novenas/pope-st-leo-the-great-novena/); URL ES/PT en pages.csv. Divergencia localizada en párrafo pascual; Intercede actual modifica la referencia a la Pascua presente y el bautismo para una oración utilizable fuera del tiempo pascual. El activo conserva la redacción temporal de la edición histórica de la oración de Guéranger, con errores gramaticales arcaicos. [Sensus Fidelium, The Liturgical Year, 11 abril](https://sensusfidelium.com/the-liturgical-year-dom-prosper-gueranger/april/april-11-pope-leo-the-great-pope-and-doctor-of-the-church/) consultado: se verificaron en memoria las referencias temporales y la flexión histórica correcta `gavest` (el activo usa `gave`). Concuerda con el hallazgo previo de Tanda 12. La modificación de Intercede puede ser editorialmente legítima; no justifica reemplazar automáticamente el testigo local, ni confirma licencia de adaptaciones/traducciones. La revisión histórica de edición y la decisión sobre contexto pascual, gramática y doble intención siguen pendientes. No hay base para marcar esta diferencia como faltante.
- **114 Martín de Tours — hueco confirmado frente a Intercede actual.** [Testigo EN](https://catholicnovenaapp.com/novenas/st-martin-of-tours-novena/); URL ES/PT en pages.csv. Petición final de intercesión y protección ante el mal para la persona y sus seres queridos, tras el compromiso de caridad y antes del Amén final. Falta el tramo en nueve días de cada idioma. No son propias distintas ni rúbricas PN/AM/Gloria. Tanda 13 ya documentaba que la Vida de Martín de Sulpicio Severo atestigua el relato del manto, no la autoría de esta oración moderna. No incorporar sin fuente reutilizable. Fecha y causa de la divergencia pendientes.

## Reproducción y evidencia

Desde el directorio `audit-staging/intercede-ordinary-worker9`:

```powershell
& ([scriptblock]::Create((Get-Content -LiteralPath './Audit-Intercede.ps1' -Raw -Encoding UTF8)))
```

El script selecciona los 30 IDs por lista fija y valida estado/prioridad de las 90 filas. Los enlaces EN se comprobaron contra el sitemap, identificados por slug/título; ES/PT se obtienen de los enlaces hreflang de cada EN y deben pertenecer al sitemap. Valida URL de respuesta sin redirección, HTTP 200, canonical, html lang, hreflang de vuelta a EN, títulos y encabezados de los nueve días; extrae párrafos de la zona devocional anterior al bloque social. Si aparecen listas, tablas o subtítulos no parseados, marca revisión manual. No guarda HTML, cuerpos, diferencias textuales ni nuevas oraciones. Las fuentes se consultan en memoria; al repetir en otra fecha pueden variar.

Normalización primaria: entidades HTML decodificadas, NFC y colapso de espacios; mantiene mayúsculas, acentos y puntuación. Clasificación secundaria por tokens permite detectar diferencias solo tipográficas, expansión exactamente reconocida de las fórmulas locales de RosaryScreen.kt, subsecuencia compatible con faltante o adición, o diferencia mixta. Es una detección de candidatos a revisión, no un algoritmo de autoría, derechos o juicio doctrinal. En esta ejecución no se necesitó la categoría expansión: las únicas divergencias fueron las tres anteriores.

| Archivo | Contenido |
|---|---|
| selection.csv | 90 filas: ID/idioma, estado, título, fuente matriz, URL descubrimiento, hash activo y hash matriz inicial |
| pages.csv | 90 filas: título, URL, controles idioma y días, hash sitemap |
| days.csv | 810 filas: SHA-256 normalizado local, meditación y fuente; paridad, resultado, cantidades y prefijo/sufijo |
| summary.csv | 90 filas: conteos de exactitud, distintivos, días manuales y errores de paridad |
| run.json | Huellas y estado del run |
| Audit-Intercede.ps1 / Finalize-Audit.ps1 | Generador en línea y verificación posterior offline |

Primera ejecución: obtuvo las 810 comparaciones y verificó los hashes base; terminó con salida 1 en el control de matriz global, modificada concurrentemente. No se perdió ningún CSV. Se verificó offline la evidencia completa mediante `Finalize-Audit.ps1`: las 90 filas seleccionadas conservan los cuatro campos capturados (título, fuente, estado, prioridad), los 30 hashes base coinciden y se recomputaron todos los hashes de oración/meditación locales. En los 729 resultados exactos el hash de la fuente coincide con el local. PASS finalizador. Se adaptó el generador para que próximas ejecuciones capturen también la huella de toda fila seleccionada y permitan detectar cambios de otros lotes; esa nueva ruta de huella de fila completa no se ejecutó en este run. No se afirma que la matriz global ni la totalidad de las columnas de las filas seleccionadas quedaran invariables en la primera ejecución. El hash de matriz inicial es `fef07ae7dc8750aeab8cc31c567f1d44bca59d99db83d772519c575eb98169a2`, el de verificación final `0158d9251a60ad2aba661efc3c56034022bc7a3eca08f3b4a06ca7eada260a13`. SHA sitemap decodificado UTF-8 `f2e74a2e09665415679726d098ec732b588578d32642b75c20a054669c9a5614`. Las demás huellas se conservan por fila.

Verificación offline independiente, sin repetir descargas:

```powershell
& ([scriptblock]::Create((Get-Content -LiteralPath './Finalize-Audit.ps1' -Raw -Encoding UTF8)))
```

## Límites

Las 729 coincidencias prueban fidelidad textual frente al testigo digital consultado, no que este constituya la edición histórica íntegra o que sus variantes, rúbricas, autoría, notas doctrinales y derechos hayan sido aprobados. Sigue siendo necesaria la auditoría de las otras fuentes registradas, de los posibles formularios extensos y de las licencias. Se respetan las asignaciones de los demás lotes y no se aplican candidatos. Sin Gradle, pruebas de interfaz, push o cambios en el repo.
