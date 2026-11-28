# T-072 · Catholic1 lote B — informe progresivo

## 1. Inicio (`HomeScreen.kt`)

### Qué cambió

- El encabezado saluda ahora con `largeTitle` «¡Bienvenido!» y el subtítulo «Tu día con Dios»; la fecha queda solo en el antetítulo.
- Se añadieron, en este orden y antes de la tarjeta litúrgica: buscador (`home_search_row`) y cuatro accesos rápidos (`home_quick_catechism`, `home_quick_saints`, `home_quick_novenas`, `home_quick_confession`) con `AppGrid` + `AppCategoryTile`. Santos y Confesión abren ahora sus destinos reales mediante dos callbacks nuevos con默认值 compatibles (valores por defecto).
- «Comienza aquí» subió justo después de los accesos y es la **única** acción dorada de la vista; la acción de la Misa se degradó a secundaria.
- «Hoy en la Iglesia» muestra ahora solo `Semana 34 do Tempo Comum`, sin repetir la fecha del antetítulo.
- «Mis prácticas» conserva el anillo y pasa a **una sola** fila «Abrir Mi camino»; se eliminaron el botón «Ver mis prácticas» y la fila «Tentaciones y victorias» duplicadas.
- Se eliminó la rejilla «Explorar la fe», que repetía Catecismo/Santos/Explorar del dock y de los accesos rápidos.
- Se conservaron las etiquetas de test existentes de las piezas que siguen en pantalla.

### Crítica (autocrítica con evidencia, no sub-agente)

La cuota del modelo libre impidió lanzar un crítico independiente; se revisó con `vision_analyze` sobre las capturas reales del teléfono a 130 % y con lectura de código (`file:line`). Hallazgos corregidos antes de entregar:

1. El icono de Santos era de iglesia, no de persona: se cambió a `Icons.Outlined.Person` (evidencia: captura `home-dia.png`, segunda fila de accesos).
2. Los accesos rápidos de Santos y Confesión abrían hubs genéricos: se cablearon a `AppDestination.SAINTS` y `AppDestination.CONFESSION`.
3. El botón dorado de la Misa competía con «Comienza aquí»: se degradó a secundario; queda `AppPrimaryCapsule(` una sola vez en el fichero.

Sin defectos abiertos en los ejes revisados: un solo oro, sin fecha duplicada, jerarquía clara, filas ≥52 dp y texto legible a 130 %.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/home/antes/` y `docs/tasks/T-072-shots/home/despues/`, Día y Noche (más una segunda captura tras desplazar).
- Teléfono: motorola edge 60, Android 17, 1220×2712, fuente A++ (130 %).
- Compilación: `BUILD SUCCESSFUL in 3m 37s` con el overlay Hermes Preview. **Tests no ejecutados**, según la regla 11.
- Commit base compilado: `7f4b78c0`.

### Peticiones para la capa compartida

Ninguna. Todos los cambios caben en `HomeScreen.kt` y en el cableado de `MainApp.kt`.

## 2. Mi camino (`MyPathScreen.kt`)

### Qué cambió

- La tarjeta de «Hoy en mi camino» es ahora una tarjeta destacada con anillo de progreso, título «Hábitos» y una sola fila «Abrir Mi camino»; conserva el tag `my_path_today_habits` y `my_path_today_habits_card`.
- El grupo de secciones (Diario, Tentaciones y victorias, Prácticas) y la entrada independiente de Confesión quedan intactos, con sus tags.
- Solo rama vertical; el panel `AppPageLayout` de `LandscapePhone` no se tocó.

### Crítica

Hallazgo corregido: la primera versión de la tarjeta repetía el encabezado «Hoje no meu caminho» dentro de la tarjeta, justo debajo del encabezado de sección. Se sustituyó por «Hábitos», que es el contenido de la tarjeta. Evidencia: dump de UI a 130 % mostró dos nodos con el mismo texto antes del arreglo y uno después.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/mypath/antes/` y `docs/tasks/T-072-shots/mypath/despues/`, Día y Noche.
- Compilación: `BUILD SUCCESSFUL in 4m 03s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

Ninguna.

## 3. Explorar y Ajustes (`MoreScreen.kt`)

### Qué cambió

- El contenido vertical pasa a: búsqueda, CTA «Empieza aquí», **Descubre** con rejilla 2×3 de seis destinos de estudio y un único grupo **Ajustes**.
- Se eliminaron el grupo duplicado de ajustes al principio, las tarjetas grandes de estudio y los grupos «Misa y comunidad», «Vida interior» y «Estudio» que repetían destinos del dock o de la rejilla.
- El grupo final de Ajustes incluye ahora los créditos de imágenes, con el mismo estilo de fila y pozo de icono.
- El CTA dorado de «Empieza aquí» sigue siendo el único de la vista; el horizontal no se tocó.

### Crítica

Revisión con capturas del teléfono a 130 % y dump de UI: la primera compilación no había incorporado el cambio (la APK instalada seguía mostrando «Missa e comunidade»). Se fuerza el reinicio de la app y se verifica que el árbol contiene `Descubra` con seis entradas y un solo `Ajustes`. Sin defectos abiertos.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/more/antes/` y `docs/tasks/T-072-shots/more/despues/`, Día y Noche.
- Compilación: `BUILD SUCCESSFUL in 4m 34s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

Ninguna.

## 4. Confesión (`ui/confession/ConfessionScreen.kt`)

### Qué cambió

- El aviso de privacidad vertical es ahora una tarjeta `surface.sunken` con título `headline`, cuerpo `body` y botón «Entendido»; conserva el tag `confession_privacy_notice`.
- «Terminar y borrar» pasó de botón principal dorado a secundario y abre un `AppConfirmDialog(destructive = true)` antes de borrar. El borrado sigue siendo el mismo `draft.clear()`: la lista y las notas continúan sin escribirse en disco.
- La rama horizontal y la persistencia no se tocaron.

### Crítica

Se revisaron las capturas del teléfono a 130 % y el código. Hallazgo: el botón destructivo no tiene un token propio en la capa compartida (solo `AppConfirmDialog` lo tiñe de rojo). La acción queda claramente marcada por el diálogo, pero se solicita un botón destructivo al wrapper. Sin otros defectos.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/confession/`, Día y Noche.
- Compilación: `BUILD SUCCESSFUL in 3m 19s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

- `AppDestructiveButton` (o parámetro `destructive` en `AppSecondaryButton`) con el rojo de iglesia del §5.6, para no depender del diálogo como única señal visual.

## 5. Búsqueda (`SearchScreen.kt`)

### Qué cambió

- Las filas de resultados llevan ahora `leadingIcon` según el tipo (Biblia/Catecismo/Referencia, oración/novena/devoción, santo, curso/plan, otros), de modo que cada resultado usa el pozo de icono compartido.
- El campo sigue siendo el `AppSearchBar` común y se conservan todos los tags de resultado y de grupo.

### Crítica

Sin defectos en las capturas a 130 %: campo en lo alto, grupos con título y filas con pozo visible, sin duplicados. No se encontró ninguna fila sin icono en los resultados visibles (`Deus`, 55 resultados).

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/search/`, Día y Noche.
- Compilación: `BUILD SUCCESSFUL in 2m 37s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

Ninguna.

## 6. Fichas (`SaintsScreen.kt`, `DevotionsExplorerScreen.kt`, `DoctrineOrders.kt`)

### Qué cambió

- Las tres fichas muestran ahora una imagen de contenido en tarjeta 4:5 con el crédito debajo en `footnote`.
- Se eliminaron los créditos duplicados que quedaban junto al banner o al final de la ficha; cada imagen tiene un solo crédito, bajo su tarjeta.
- El banner sigue siendo el común (`AppDetailHeader` / `ReaderPage`), y las secciones siguen en tarjetas con sus tags.

### Crítica

El primer render mostró dos veces «Imagem: Public domain · Wikimedia Commons» en la ficha de devoción. Se rastreó al crédito antiguo junto al banner y al nuevo crédito bajo la tarjeta; se eliminó el antiguo en las tres fichas. El segundo render muestra un solo crédito por imagen.

### Evidencia

- Capturas al 60 %: `docs/tasks/T-072-shots/details/{santo,devocion,orden}/`, Día y Noche (con segunda captura tras desplazar).
- Compilación: `BUILD SUCCESSFUL in 2m 40s` con el overlay Hermes Preview. Tests no ejecutados (regla 11).

### Peticiones para la capa compartida

Ninguna nueva además del botón destructivo de la sección 4.

## Cierre

Las 6 pantallas del lote B están entregadas con un push por pantalla. No se tocaron los archivos de T-071 (`RosaryScreen`, `ChapletUi`, `PrayersAndNovenasScreen`, `BibleScreen`, lector de `CatechismScreen`), `ui/design`, `ui/theme`, contenido religioso, `assets/`, `data/`, versiones, firma ni Room.
