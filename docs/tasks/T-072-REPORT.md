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

## Pendiente

Mi camino, Explorar/Ajustes, Confesión, Búsqueda y fichas (secciones 2–6 del encargo).
