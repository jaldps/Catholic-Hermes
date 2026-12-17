# Catholic1 · Proyecto de interfaz adaptativa

**Estado** · Propuesta visual para aprobación. Base auditada `40e39231` de
`CatholicGPT`. Los renders son maquetas del diseño y usan ilustraciones,
marca y fuentes del repositorio. Se inspeccionaron los diseños de Compose y
la evidencia disponible en Git. No se ejecutó una APK para este diagnóstico.

## Alcance confirmado por el dueño

**Solo horizontal.** Para Chaty, Coordinador y Codex, conservar exactamente
la interfaz vertical actual, su navegación y su comportamiento. Las mitades
verticales de las cuatro primeras láminas son exploraciones descartadas.
Comparar con capturas verticales de la app antes de integrar cada lote.

## Biblia · Lectura horizontal

[Lectura](renders/biblia.png) · [Concordancias abiertas](renders/biblia-concordancias.png) · [Prototipo local](biblia.html)

En el [lector actual](https://github.com/jaldps/Catholic-Hermes/blob/40e39231/app/src/main/java/com/example/ui/screens/BibleScreen.kt#L1322-L1338)
el reparto es 46 % para lectura y 54 % para estudio. La propuesta elimina
el panel fijo a cualquier ancho horizontal, incluso a partir de 860 dp.
El texto ocupa una sola columna centrada. Las acciones se concentran arriba.

Tocar el versículo abre dos referencias bajo el texto. La lista se amplía
bajo demanda y se cierra con ×, Atrás o un segundo toque. Se conserva el
ancho, el tamaño de la letra y el punto de retorno. En Android, conservar
el estudio con arcos como acción opcional y el historial al seguir una cita.

La maqueta HTML usa Mt 5,3–12 y la primera pareja de citas de cada versículo
de la Biblia Platense incluida en la app. El resto se muestra como referencias.
Datos de `bible/bible_es.json` y `xref/xref_es.bin` en `40e39231`.
[OpenBible.info](https://www.openbible.info/labs/cross-references/) ·
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), con numeración adaptada.
El audio, la navegación de capítulos y el seguimiento de citas quedan ilustrados.
Para reproducir la comprobación de ancho y posición usar `python3 render_biblia.py`
con Playwright y Chromium. Se comprueba Mt 5,8 a 891×411, 800×360 y 640×360
con letra normal de día y 130 % de noche.

## Cuatro maquetas iniciales

| Pantalla | Solo se propone la mitad horizontal |
| --- | --- |
| Inicio | [Render](renders/inicio.png) |
| Novena | [Render](renders/novena.png) |
| Rosario | [Render](renders/rosario.png) |
| Coronilla | [Render](renders/coronilla.png) |

Para explorar localmente, abrir [index.html](index.html) y elegir una pantalla.
Las maquetas ilustran estados de ejemplo y los controles son visuales. El
Adviento, el precepto y el ritmo de oración mostrado ejemplifican la jerarquía
visual, sin simular servicios ni resolver el calendario litúrgico. La novena
muestra el comienzo de la jornada. Durante el rezo los demás bloques mantienen
su secuencia y se desplazan dentro del lector.

## Qué reveló la revisión

| Pantalla | Implementación que encontré | Decisión propuesta |
| --- | --- | --- |
| Inicio | `HomeScreen` coloca preceptos, prácticas, oración del momento y liturgia como ítems apilados. El orden puede alejar el punto de entrada a la oración según el estado del usuario. | El saludo unifica fecha, tiempo y condición del día. La oración del momento ocupa el primer bloque de acción visible. En horizontal, un riel de navegación y dos columnas permiten ver la liturgia junto a la oración. Mantener el acceso a Mis prácticas, Comienza aquí y Más para hoy. |
| Novena | `NovenaDayView` ofrece índice, aviso editorial, contenido y acciones. En horizontal, el encabezado usa `RemoteArtHeader` y las acciones cambian de posición. | Índice y contexto quedan en el panel izquierdo; el lector de ancho limitado comienza arriba a la derecha. Una barra al pie reúne escuchar, tamaño y confirmación. Los avisos que deben preceder al rezo conservan precedencia. |
| Rosario | `RosaryScreen` ya usa `AppSupportingPaneLayout` y un transporte persistente. El panel lateral ocupa 32 % con mínimo de 256 dp. En vertical, el encabezado y el paso comparten el mismo scroll que el texto. | Consolidar un encabezado breve de arte y título, curva de cuentas leve y numeración. Mantener la oración como viewport primario y acercar «Siguiente» a la mano derecha. En horizontal, usar la anchura extra para la columna de contexto, con el bloque de lectura acotado. |
| Coronilla | Comparte el lector guiado y soporta una ruta propia. Puede mostrar promesa o guía junto al rezo. | Usar el mismo sistema de columnas, con arte propio, decena y V./R. en la primera vista. Mostrar la guía o promesa con la jerarquía y alcance que ya tiene la edición; fuera del cuerpo de la fórmula principal cuando la vista sea corta. |

La especificación vigente pide un banner de **176 dp** y fuentes Plus Jakarta
Sans, Inter y EB Garamond. El banner compacto que muestran los renders es
la principal decisión **por aprobar**. Afectaría solo a la variante horizontal. En horizontal se muestra una banda de
58–64 dp incluida la barra de estado. La altura vertical se conserva sin cambios.
La regla de alturas y la excepción por contexto deben quedar juntas en
`CATHOLIC1.md` y `LANDSCAPE.md` si el dueño aprueba el cambio. Las tarjetas
conservan una superficie opaca. Oro para la acción, marfil para el rezo y
marino para estructura. El color litúrgico sigue reservado a los iconos
del dock cuando corresponda.

## Plan rápido de entrega

Los tiempos son ventanas de colaboración estimadas desde la aprobación de
estas maquetas. Tres frentes se pueden trabajar en paralelo tras congelar
el contrato. Cada quien entrega commits pequeños y usa su rama.

| Lote | Dueño y rama propuesta | Entrega y criterio de paso |
| --- | --- | --- |
| 0 · Contrato y referencia · 1–2 h | **Codex** · `ext/c1-adaptativa-nucleo` | Acordar alturas, riel, orden de foco y anclas a partir del plan. Tomar cuatro capturas base de Compose y aislar la medición. Cerrar el contrato en una sola revisión. |
| 1A · Inicio · 2–4 h | **Chaty** · `ext/c1-adaptativa-inicio` | Componer dos columnas manteniendo acceso y estado. Fecha, tiempo, precepto si aplica, acción actual y liturgia caben en la primera vista a 800×360 con texto al 100 %. Capturas ES más prueba focalizada de estados. |
| 1B · Novena · 2–4 h | **Coordinador** · `ext/c1-adaptativa-novena` | Panel de días, cuerpo y barra. Demostrar que día, contexto editorial, progreso y el enlace de una novena al Rosario sobreviven a rotación, vuelta y restauración. |
| 1C · Rosario y Coronilla · 2–4 h | **Codex** · `ext/c1-adaptativa-devociones` | Un único layout para ambas con sus parámetros propios. Cuentas curvas, V./R. a la vista, transporte con foco y ruta de audio intactos. Cubrir una plegaria corta y una larga. |
| 2 · Revisión e integración · 1–2 h | **Coordinador** integra, **Chaty** y **Codex** hacen revisión cruzada | Juntar capturas equivalentes y pasar crítica independiente de diseño según `AGENTS.md`. Integrar únicamente las correcciones que resuelvan hallazgos reproducibles. Una compilación con el bloqueo compartido, pruebas dirigidas por pantalla. |

No ejecutar una batería completa ni acoplar el trabajo a la siguiente APK.
La revisión del dueño decide si se aplica el cambio de cabecera y si se
mantiene el riel de Inicio. El corte del proyecto termina en esa aprobación
visual antes de comenzar la implementación.

## Contrato de aceptación de la implementación

- **Geometría.** 800×360 y 891×411 en horizontal; 320 dp y 390 dp de ancho
  en vertical. Panel de contexto de 220–280 dp según ancho útil, con texto
  de lectura de 38–65 caracteres por línea, salvo ventanas estrechas.
  Adelante y audio permanecen visibles sin recorrer el cuerpo.
- **Altura.** Al 100 %, Ave María y la respuesta corta de la Coronilla caben
  completas. Una oración larga o texto al 130 % conserva un único scroll de
  lectura cuando haga falta. Los avisos doctrinales obligatorios se leen
  antes del texto. Las dos vistas comparten el mismo orden de rezo.
- **Accesibilidad.** Mantener el presupuesto táctil de LANDSCAPE.md
  (44 dp general, 48 dp para avanzar, 56 dp en Siguiente del Rosario
  horizontal). El área visible puede ser más plana que su objetivo táctil.
  Verificar foco, lector de pantalla, etiquetas de V./R. y contraste, además
  de modo claro, oscuro y colores de iconos. Sin ellipsis en texto de rezo.
- **Regresión.** Mantener la única identidad Catholic1, alias heredados,
  ES/EN/PT, tags, estado, recitación, opciones y vibraciones. Cada pantalla
  conserva su posición al rotar. Verificar orientación con recorte, fecha
  con y sin precepto y botones con texto grande. Coordinar prueba física
  corta cuando haya dispositivo autorizado.
- **Capas.** El núcleo toca solo los wrappers compartidos. Las tres ramas
  funcionales no replican navegación, estado o data. Priorizar una captura
  comparativa de cada pantalla, una variante de texto grande y correcciones
  acotadas. Rendimiento y estabilidad se evalúan una vez con la compilación
  integrada.

Referencias auditadas en la base Git:
[`HomeScreen.kt`](https://github.com/jaldps/Catholic-Hermes/blob/40e39231/app/src/main/java/com/example/ui/screens/HomeScreen.kt),
[`PrayersAndNovenasScreen.kt`](https://github.com/jaldps/Catholic-Hermes/blob/40e39231/app/src/main/java/com/example/ui/screens/PrayersAndNovenasScreen.kt),
[`RosaryScreen.kt`](https://github.com/jaldps/Catholic-Hermes/blob/40e39231/app/src/main/java/com/example/ui/screens/RosaryScreen.kt),
[`CATHOLIC1.md`](https://github.com/jaldps/Catholic-Hermes/blob/40e39231/docs/design/CATHOLIC1.md) y
[`LANDSCAPE.md`](https://github.com/jaldps/Catholic-Hermes/blob/40e39231/docs/design/LANDSCAPE.md).

## Revisión visual y medida de la maqueta

La revisión independiente de las primeras láminas priorizó la distancia
entre el cuerpo y el transporte, el margen en la última línea de la novena
y la pista para desplazar el índice. Las láminas finales acercan la barra
al rezo breve, tienen una indicación de más días en vertical y reservan
48 dp para confirmar la jornada. El plan incluye hacer visible el día
seleccionado al reabrir y restaurar. El precepto en Inicio es informativo
en esta propuesta.

Medición en Chromium de la **maqueta HTML**, sin Android:

- A **891×411**, el ejemplo de la novena y las dos oraciones guiadas caben en
  sus áreas de lectura. A **800×360**, el Ave María y la fórmula breve de la
  Coronilla caben completas. En el ejemplo de novena quedan 39 px de
  recorrido en el lector y en Inicio hay 5 px al final de la pila. Los
  controles principales siguen a la vista.
- En **320 dp vertical** y **800×360 horizontal**, se escaló únicamente el
  cuerpo de lectura al **130 %**. El Ave María y la novena pasan a scroll
  interno. La respuesta corta de la Coronilla sigue cabiendo. Los botones
  primarios permanecen dentro de sus pantallas. La medición de fuentes de
  sistema, vistas nativas, foco real y recortes queda para la implementación.
- Para consultar la variante compacta, usar `?vista=novena&tam=compacto`
  al abrir la maqueta servida en el navegador. [Mediciones](measurements.txt).
  Desde esta carpeta, `python3 -m http.server` sirve la maqueta, y
  `python3 render.py` regenera las cuatro láminas con Playwright y Chromium.
  Opcionalmente ajustar `CHROMIUM_PATH`.

### Ilustraciones y tipografía de las láminas

Se reutilizan del repo la marca Catholic1, la imagen de María Desatanudos,
el Bautismo de Piero della Francesca, la Divina Misericordia de Eugeniusz
Kazimirowski y la Última Cena de Leonardo. Las procedencias están en los
manifiestos de recursos del corte base. Se adjuntan las licencias OFL de
Plus Jakarta Sans, EB Garamond e Inter junto a las fuentes.
