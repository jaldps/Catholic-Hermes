# D · Hoja horizontal del Rosario, P3.13

No apareció otra rama de entrega P3 en las referencias accesibles. Sí están integrados `c217be9a` (insets del marco) y `12e743da` (cinco expectativas antiguas recalibradas para Catholic1 más el orden de las voces). El lote 46 publica 21/21 en las tres clases, con la ejecución inicial preservada. Los cinco casos siguen activos en `LandscapeFoundationsTest` y `LandscapeModalTest`, con identidad única, alias y ambas medidas. El contrato de alias adicional está en `Catholic1IdentityContractTest`. Esta entrega conserva esas aserciones.

### Defecto reproducible mediante restricciones de layout

`AppSheet` acota el cuerpo a la altura de la ventana menos los insets y un encabezado de 56 dp, pero crea un scroll padre incluso cuando el contenido administra dos scrolls hijos. La fila de Rosario calcula sus columnas con otra fórmula fija (ventana menos 116 dp), y el padre añade 16 dp al final. Con los insets simulados T-048 de 24 dp arriba y 16 dp abajo, resulta:

| Ventana | Cuerpo disponible | Columna base | Rango extra del padre | Columna candidata |
| --- | ---: | ---: | ---: | ---: |
| 891 × 411 | 299 dp | 295 dp | 12 dp | 299 dp |
| 800 × 360 | 248 dp | 244 dp | 12 dp | 248 dp |

Son cifras calculadas desde las restricciones y el arnés, sin medir rectángulos en ejecución. Con 24 dp de navegación inferior, la columna base supera 4 dp el viewport incluso antes de incluir el spacer. El rango del scroll padre puede mover verticalmente ambas columnas. Los dos scrolls independientes ya resuelven el alcance de su propio contenido.

La corrección permite que las hojas horizontales de opciones y misterio administren sus columnas con la altura disponible suministrada por el propio modal. Conserva la hoja vertical, el orden de voces, disposición e interacción, y la navegación, sesión, arte y audio del Rosario.

### Arnés preparado

`RosaryLandscapeSheetTest` comprueba dos nodos de scroll reales, rectángulos de panel/viewport/picker, tres filas accionables, selección, desplazamiento de ajustes, cierre y retorno al mismo paso. Prueba 891×411 y 800×360 con texto 1,3 y alias Sanctuary, más continuidad vertical. Las capturas usan el arnés existente que dibuja raíz y ventana del diálogo. CSV y PNG se escriben en `app/build/screenshots/novena-r2-final` bajo el directorio de trabajo habitual de los tests. La aserción del número de scrolls va antes de buscar el nuevo tag para poder reproducir la regresión original con el test adaptado a la base.

Pendiente de Chaty bajo mutex: `com.example.RosaryLandscapeSheetTest`, `com.example.RosaryInsetsMainAppTest` y `com.example.LandscapeModalTest`. Conservar primer fallo, medidas efectivas, PNG, XML y hashes. La validación de accesibilidad física permanece separada.
