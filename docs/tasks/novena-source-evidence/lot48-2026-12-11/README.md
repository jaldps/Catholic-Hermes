# Lote 48 — recuperación de acceso, rúbricas adicionales, navegación y contexto editorial

Base R2 f044dac9194741649c0e368971811b507465177f, lotes 44–47 ya confirmados. Sesión 57740: local/remoto iguales, índice vacío, siete modificaciones ajenas preservadas; 68196: lote 47, 13/13 en XML. Sin encargos nuevos.

## Funcionalidad

Se añade una tabla separada de huellas completas normalizadas y posición única, sin generalizar por coincidencias parciales ni modificar las reglas anteriores. 010 EN/PT, 189 PT, 244 ES/EN/PT y 274 ES/EN/PT: 81 jornadas/idioma y 81 huellas. En 274 el texto local prescribe explícitamente una oración de cada clase; no se adopta la variante histórica pendiente. El generador inicialmente rechazó la meditación vacía de 274 (88032); se constató que es intencional y el lector usa prayer, y se limitó la excepción a ese activo. Generación 73961 exit 0. Los SHA de activo en additional-packed-cycles.csv corresponden a la base anterior a las notas de 010; los cuerpos y sus huellas permanecen idénticos.

Se verifica expansión única PN/AM/Gloria, orden y párrafos vecinos, conservación de invocaciones, identidad por día/idioma y restauración acotada; mutaciones y otros IDs rechazados. No se amplía 055 PT por identidad histórica conflictiva, ni 010 ES por orden ambiguo, ni se infieren orden o cantidades en otros candidatos (009 EN, 103, 192 ES, 266 D9, 272). 238 EN/PT continúa reservado por opcionalidad.

AppNavigationTest accedía al filtro del canon después de desplazar una lista perezosa a Génesis; se corrige la búsqueda mediante scrollToNode del contenedor y se exige visibilidad y acción del filtro. El regreso a Génesis usa el mismo mecanismo. Sin cambios de navegación de producción ni eliminación de aserciones.

43511 exit 0, assembleDebug y 35/35 métodos de nueve clases en 3m40s, extracción XML 64602 y nueve marcadores de ejecución (81 jornadas). BuildRuntimeCoverage.ps1 agrega solamente los pares no duplicados: 399/401 (346 exactos, 8 variantes, 45 agrupados), no cobertura exhaustiva. Cola lot37 sigue 283/285. Inventario SHA 0d31cc954aa09544a273fd4b5fd8f765083851a713de70b56dfea94db04054a5.

## Editorial y fuentes

010: contexto previo diario en ES/EN/PT, intercesión mariana subordinada a Cristo, libertad y responsabilidad, sin garantía de curación, compatible con cuidados y protección. CEC 970, 2288, 2735–2741, enlaces oficiales por lengua registrados en procedencia. Sin alterar las oraciones ni su orden; ES no recibe regla nueva.

195 EN: [Center for Carmelite Studies](https://carmelitestudies.catholic.edu/uncategorized/feast-day-novena-prayer/) confirma dos líneas iniciales ausentes de la segunda oración y una intención silenciosa interna; la página presenta reserva de derechos. [Política institucional](https://www.catholic.edu/copyright-trademark) no acredita permiso de incorporación comercial. Se documenta como testigo, no como original ni licencia. No se restituye texto ni se altera ES/PT.

127: recotejo editorial de los nueve días ES/EN con el [testigo PT](https://www.piergiorgio.com.br/?p=167). D1–D9 conservan estructura, invocaciones y sentido; D1 formulación bíblica según testigo, D2 corrección declarada cumulada y explicitación interpretativa de salir del dolor, D3 expresión literal lenta a la ira, D4 abandono en sentido de entrega, D5 alternancia de tratamiento del testigo, D7 repetición presente en la fuente, D8 silencio y D9 sufrimiento ya contextualizados. No se introducen correcciones especulativas. [Quiénes somos](https://www.piergiorgio.com.br/?p=423) solicita citar la fuente; no se infiere autorización de traducción, reproducción o redistribución. El aviso técnico de protección de copia tampoco constituye por sí mismo una determinación jurídica. Se precisa origin en procedencia y matriz, no se modifica cuerpo. Es revisión propia, no cotejo independiente certificado ni acreditación de citas originales de Frassati.

RefineGuadalupeAndSources.ps1: dry 77858 y aplicación 9900 exit 0; reversión exacta de cada día fuera de campos editoriales; 54 jornadas/idioma con hashes de oración, meditación e intención conservados. Solo registros de procedencia 010, 127, 195 y nueve filas de matriz correspondientes; restantes semánticamente intactos. Cola 18 omisiones +14 enlaces. Matriz SHA e07ad2270993346cd132438c3b6594199e156bcfcb3bcd05fb8461cd37197d2f. Estática 8275 exit 0: 256 activos no excluidos, 264 fixture, 792 filas, ninguna certificación integral ni permiso individual inspeccionado.

Los dos scripts de transformación se reproducen sobre la base f044dac9; el inventario se reproduce a partir de los CSV de ejecución. Sin cambios en los ocho activos excluidos, historia, versión ni rama oficial. Las seis fases permanecen abiertas; derechos, crítica independiente, resto de rúbricas, prueba física e integración oficial pendientes.

## Regresión final y capturas

97952 exit 1, argumento PowerShell -Pshots.ime partido antes de ejecutar tareas; se citan como una unidad las propiedades. 54005 exit 1, 1m36s, assembleDebug completo, 16/17 métodos de ocho clases: los 16 de novenas (incluyendo nueva prueba UI de Guadalupe a escala 1.3, contexto antes del audio, restauración 2/3, límite 3/3, cambio de día sin completar progreso), procedencia e integridad aprobados. Único fallo: RosaryLandscapeScreenshotTest buscaba la antigua pestaña Coronilla inexistente en el lector actual. XML 98004, test-results-editorial.csv. Se corrige exclusivamente la ruta del test: Oraciones -> open_chaplet_row visible -> rosary_screen -> comprobación positiva Devotion.MERCY, sin cambiar producción ni omitir captura. 20091 exit 1 por importación JUnit ausente, corregida. 12758 exit 0, 1/1, 1m9s, XML 9837. Primera extracción 41743 rechazó el escalar PowerShell por conteo, segunda extracción usa arreglo sin repetir Gradle.

Se inspeccionaron ambas capturas nuevas de opciones ES Catholic1 891x411 dp, las tres filas de voces visibles, títulos y diagramas diferenciados; no prueba física ni auditoría integral de todos los tamaños. Las capturas locales de Guadalupe muestran 2/3 restaurado y 3/3 a escala 130%; el borde inferior del contador queda parcialmente fuera del área visible en la captura, y el dibujo de la ventana de actividad no incluye el diálogo. La prueba de contexto se acredita por aserciones semánticas y de audio, no por esos píxeles.

Capturas locales (no incluidas en APK ni commit):

- app/build/screenshots/l1/l1_rosary_catholic1_claro_891x411_options.png — SHA 7a8b2a34ec4d81bd00c16c4c5973e783c79a711f78a7d66962380be8d10381d7.
- app/build/screenshots/l1/l1_chaplet_catholic1_claro_891x411_options.png — SHA b29039cb4388b377a276920f7d0ecc012e67ff031883c0b881c76a3ecfdf2327.
- app/build/screenshots/novena-r2/guadalupe-counter-pt-130.png — SHA 547424452364779e039978b2c2ae1d887fb254a140b993bb8af663eb9b4afd6c.
- app/build/screenshots/novena-r2/guadalupe-context-pt-130.png — SHA e40ffafa28f590dbf684ed347d40776e1444e04bd1b929cf54e8c54cbd9ee824 (solo actividad, no diálogo).

Todos los Gradle bajo mutex global. VerifyFinalAssets.ps1 y BuildRuntimeCoverage.ps1 reejecutados en 80659 exit 0: 256 activos, 792 filas, 264 fixture, 54 filas editoriales preservadas, 399/401 inventario. No se repite suite completa. No hay certificación externa, permisos individuales inspeccionados, dispositivo físico ni publicación oficial.
