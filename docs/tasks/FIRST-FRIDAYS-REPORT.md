# Primeros viernes y sábados · Chaty

## Revisión 2 · FIXES-CRITICA-INTERFAZ-5

Base oficial `e787556f` (2.6.0), merge `bb60a53a`. La función no se publicó en 2.6.0. Esta revisión sustituye las decisiones de interfaz y las fuentes provisionales de la entrega 4.

### Respuesta a los puntos de la crítica

- **1–4:** una vista segmentada Viernes | Sábados, una sola tarjeta de seguimiento y un solo botón primario como máximo. Encabezados, grupos y segmentado aplican su propio margen, sin volver a envolverlos en el gutter. Fuentes solo de la práctica seleccionada.
- **5, 12, 14:** acciones calculadas según estado y fecha civil, verbo Registrar, inicio programado sin fingir serie en curso, próximo día sin botón inactivo, nueva serie con opciones dentro del diálogo. Contador con unidad accesible, viñetas sangradas y etiquetas estables. Al cambiar de día se actualiza la fecha y no se ejecuta una acción obsoleta.
- **6:** enlaces externos identificados con OpenInNew y descripción accesible, no navegación interna.
- **7–9:** atribución documental de la Gran Promesa, precisión de la aprobación y de las condiciones de Pontevedra. Ambos textos distinguen el seguimiento personal de la práctica religiosa y de una supuesta garantía automática. Cautela sobre el signo temporal y primacía de la Eucaristía dominical.
- **10, 13, 17:** estado de los avisos optativos y entrada enfocada en su ajuste; subtítulo Seguimiento mensual e icono en Prácticas. Título discreto del aviso, paridad ES/EN/PT y ortografía estadounidense en EN.
- **11:** se elige el error explícito por práctica, no una exportación parcial. Una serie local ilegible impide crear una copia incompleta; el mensaje identifica viernes o sábados y ofrece reiniciar o restaurar una copia válida. No se altera el error INVALID_FILE de un archivo importado. Restaurar y reemplazar sigue siendo posible.
- **15–16:** reloj fijo para combinación entre teléfonos; pruebas de recuperación y exportación de registros dañados. Si la lectura temporal de seguimiento falla, la programación lanza IOException antes de cancelar alarmas; el receptor ya protege su trabajo asíncrono frente a excepciones. Test de pantalla nuevo con DataStore temporal y fecha fija; pruebas de navegación a avisos. Arneses de capturas con registros ficticios, no datos del propietario.

### Fuentes verificadas en esta revisión

- [Directorio ES, 171 y 174](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20020513_vers-direttorio_sp.html) y [EN](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20020513_vers-direttorio_en.html). El n.º 171 identifica el origen de la práctica en la Gran Promesa y previene contra la credulidad; el 174 extiende la cautela sobre el signo temporal a los primeros sábados.
- Marguerite-Marie Alacoque, *Vie et œuvres de la bienheureuse Marguerite-Marie Alacoque*, 3.ª edición, Mgr Gauthey, París, 1915, tomo II, carta LXXXVII, pp. 397–398 (carta desde p. 395). [Ejemplar de la Universidad de Toronto](https://archive.org/details/vieetoeuvre02alac); [texto digitalizado](https://archive.org/stream/vieetoeuvre02alac/vieetoeuvre02alac_djvu.txt). Comprobados portada, destinataria, datación editorial [Mai] 1688 y pasaje repartido entre pp. 397 y 398. Se parafrasea, no se copia la traducción de una web parroquial; esa web se retira de la app.
- [Santuario de Fátima, Devoção dos Cinco Primeiros Sábados (13-03-2007)](https://www.fatima.pt/pt/news/devocao-cinco-primeiros-sabados): aprobación diocesana del 13-09-1939. [Relato de las apariciones (EN)](https://www.fatima.pt/en/pages/narrative-of-the-apparitions-): Pontevedra, 10-12-1925, carta de sor Lucía del 17-12-1927, y relato del 15-02-1926 sobre la confesión en otro día y la comunión en gracia.
- Las dos encíclicas y los seis enlaces oficiales del Catecismo 67/1385 abren las páginas esperadas. Las encíclicas están en EN y el Directorio en ES/EN, tal como indican los rótulos cuando el idioma de destino es distinto.

### Validación de la revisión 2

- `git diff --check`: limpio antes de la compilación.
- `validate_notices.py app/src/main/assets/notices/notices.json`: **0 errores, 0 avisos**.
- Regla 11 vigente: compilación, tests dirigidos y capturas son responsabilidad del agente. Los resultados de las entregas anteriores no cuentan como validación de esta revisión.
- Punto de control de código `6cb65ad9`, **no apto aún para integración**: `:app:assembleDebug --no-daemon --max-workers=4 --no-configuration-cache` bajo el bloqueo compartido: BUILD SUCCESSFUL, 39 tareas (9 ejecutadas, 30 al día). Se inició la compilación antes del último ajuste del margen segmentado; la ejecución dirigida posterior debe validar la revisión exacta. Pendientes resultados de tests y capturas antes de solicitar al crítico.
- Ejecución dirigida iniciada bajo el mismo bloqueo: `:app:testDebugUnitTest --tests com.example.FirstFridaysProgressTest --tests com.example.BackupCoreTest --tests 'com.example.Notice*' --tests com.example.FirstFridaysScreenTest --tests com.example.MyPathUiTest --tests com.example.DevotionsScreenTest`. Sesión de terminal 83486; sin resultado final al cerrar este punto de control. No se ha lanzado la suite completa.
- Recuperación de la ejecución 83486: compiló también los tests, pero recibió una orden de parada del daemon durante su ejecución; ningún XML nuevo. Para evitar repetir el incidente, se usa `-Dorg.gradle.daemon.registry.base=<TEMP>/chaty-gradle-daemon-registry` y `--max-workers=1`, manteniendo la caché habitual y el bloqueo compartido. Comprobado en el log que el registro es independiente. No se detienen procesos de otros checkouts.
- Ejecución 5475 (mismos filtros, con `:app:assembleDebug`): compilación/empaquetado exactos al día. XML nuevos: **BackupCoreTest 20/20, FirstFridaysProgressTest 10/10, NoticeBackupTest 1/1, NoticeSchedulingTest 6/6, NoticeSelectorTest 13/13**, 50/50. El test de progreso también pasó 10/10 en JUnit directo sobre las clases compiladas. Total de la ejecución: 60 casos registrados, 55 aprobados, 2 fallos de aserción y 3 omitidos al interrumpir workers propios atascados en Compose (Guadalupe, acceso antiguo a diario/cuestionario y días de precepto). No se declara éxito de las clases antiguas incompletas. Los fallos nuevos son consultas de semántica: texto en descendiente fusionado de la cápsula y acción en hijo de AppListRow. Se corrigen las consultas, no se altera el componente común. El acceso Mi camino > Prácticas pasó. Se repiten `FirstFridaysScreenTest` y los métodos `NoticeUiTest.monthlyDevotion*` (incluida la comprobación de estado desactivado). Resultados XML de 5475 conservados en el directorio temporal chaty-firstfridays-r2-run5475; sin subir datos de los fixtures.
- Para las capturas de revisión: `:app:testDebugUnitTest --tests com.example.screenshots.FullAppScreenshotTest.appleLight --tests com.example.screenshots.FullAppScreenshotTest.appleDark -Pshots.only=first_fridays -Pshots.details=true -Pshots.date=2026-12-06 -Pshots.lang=es`; repetir con `pt`, y con `es -Pshots.scale=1.3 -Pshots.width=360 -Pshots.height=1600`. El arnés incluye los dos segmentos, estados, fuentes y diálogo. Falta ejecutarlo y crear/inspeccionar la lámina `_contact.png`.
- Repetición 10018: `:app:testDebugUnitTest --tests com.example.FirstFridaysScreenTest --tests 'com.example.NoticeUiTest.monthlyDevotion*'`, registro separado, bloqueo compartido y un trabajador. **BUILD SUCCESSFUL**, 32 tareas (3 ejecutadas, 29 al día), **5/5** FirstFridaysScreenTest y **3/3** métodos de NoticeUiTest, cero fallos y cero omitidos. Las pruebas de datos/avisos de 5475 no cambiaron: total **58 pruebas específicas aprobadas** (sin contar dos veces la repetición o JUnit directo). Los tres bloqueos de pruebas antiguas de navegación/avisos siguen abiertos, no se presentan como pruebas aprobadas. XML de 10018 conservados en el directorio temporal chaty-firstfridays-r2-run10018. La entrega aún requiere evidencia visual.

### Cierre de evidencia visual

- Capturas dirigidas ES, PT y ES 130%: tres ejecuciones BUILD SUCCESSFUL (11885 y 79839); XML de appleLight/appleDark: 2/2 por variante, **6/6**, sin errores ni omitidos. Fecha ficticia 2026-12-06. En PowerShell se entrecomilla cada argumento `-Pshots.*`; a ES 130% se agrega `-Pshots.scale=1.3`, `-Pshots.width=360`, `-Pshots.height=1600`.
- Se sustituyeron las búsquedas con desplazamiento semántico del arnés por índices estables y comprobación semántica del destino, al bloquearse el desplazamiento hasta fuentes en una ejecución anterior. No se cambia la pantalla de producción por este ajuste.
- 84 capturas de detalle verificadas por nombre y dimensiones (822x1782, o 720x3200 al 130%): dos prácticas, siete estados/vistas (sin iniciar, activa, rota, completa, dañada, diálogo, fuentes), seis variantes. Se excluyen las imágenes base sin fixture específico. [Lámina general](FIRST-FRIDAYS-shots/_contact.png) y seis láminas `lumen_*` en el mismo directorio.
- Inspección de muestras ES/PT, día/noche y ES al 130%: segmentado, fechas, contador, acción principal única, recuperación, confirmación y fuentes legibles; textos largos ajustan líneas. La fila inferior y el botón flotante de retroceso conservan el comportamiento compartido al desplazar. Las fuentes mantienen la alineación del componente de enlaces externo. No se afirma inspección individual de los 84 PNG.
- La revisión conserva el merge oficial e787556f ya validado; no se incorporan los cambios posteriores de Codex durante esta recuperación para no alterar los binarios probados. El dock verde de Adviento de las capturas corresponde al arnés anterior, corregido separadamente en la rama oficial. No es evidencia de un fallo del color litúrgico de producción.
- Entrega lista para revisión del crítico/coordinador: 58 pruebas específicas aprobadas, 6 de capturas y compilación exacta al día. Los tres bloqueos de pruebas antiguas descritos arriba no se dan por resueltos. No se ha ejecutado la suite completa ni se declara integración oficial.

## Entrega 4 · Pantalla, fuentes y avisos

Sobre la revisión B1–B9 (f62edb2a): pantalla única `FIRST_FRIDAYS` para ambas prácticas, accesible desde Mi camino > Prácticas, Sagrado Corazón de Jesús, Fátima (cuya ficha contiene la devoción al Inmaculado Corazón) y el aviso. No se añade otra pestaña principal. Se muestran el progreso, la fecha pendiente, el estado, la posibilidad de comenzar contando el mes ya practicado, el reinicio con confirmación y los estados de lectura/escritura dañada o fallida. Los comandos se vuelven a validar en el almacenamiento; no hay recuperación automática de meses anteriores ni registro de confesiones.

Los avisos `FIRST_FRIDAY_SATURDAY` son opt-in, desactivados por defecto, a las 19:00 locales de la víspera (hora modificable en los ajustes existentes). Una sola alarma por tipo; selección y ejecución consultan la serie vigente y la fecha pendiente. Una serie rota, completa, inexistente o ilegible no genera aviso. Se reconcilia al cambiar el progreso, incluida una restauración, y se conserva la infraestructura de permisos, reinicio y programación existente. El texto genérico no expone datos sacramentales en la notificación.

### Fuentes doctrinales y límites

- [Directorio sobre la piedad popular y la liturgia, 171–174 (ES)](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20020513_vers-direttorio_sp.html) y [EN](https://www.vatican.va/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20020513_vers-direttorio_en.html): comunión reparadora, primacía del domingo, cinco primeros sábados. En PT el enlace al Directorio indica que está en inglés.
- Pío XI, [Miserentissimus Redemptor](https://www.vatican.va/content/pius-xi/en/encyclicals/documents/hf_p-xi_enc_19280508_miserentissimus-redemptor.html), y Pío XII, [Haurietis Aquas](https://www.vatican.va/content/pius-xii/en/encyclicals/documents/hf_p-xii_enc_15051956_haurietis-aquas.html): sentido de la reparación y del culto al Sagrado Corazón.
- [Fuente parroquial sobre los nueve primeros viernes](https://www.holycrossvt.org/nine-first-fridays-devotion-of-reparation-to-the-sacred-heart-of-our-lord), junto a la atribución documentada en `docs/quality/release-1.8.1/SOURCES.md`: resumen de la Gran Promesa atribuida a la carta de mayo de 1688, no cita literal. No se impone una confesión mensual como condición específica del viernes.
- Catecismo 67 (revelación privada) y 1385 (preparación para comulgar), enlazados a sus páginas oficiales en las tres lenguas. No se presenta la promesa como garantía automática, obligación litúrgica ni sustitución de los sacramentos.
- Santuario de Fátima: [primeros sábados ES](https://www.fatima.pt/es/pages/primeros-sabados), [EN](https://www.fatima.pt/en/pages/first-saturdays), [PT](https://www.fatima.pt/pt/pages/primeiros-sabados) y [relato de las apariciones](https://www.fatima.pt/en/pages/narrative-of-the-apparitions-). Confesión, comunión en gracia, cinco decenas, quince minutos adicionales de meditación e intención reparadora; la confesión puede realizarse otro día. Se distingue el relato de Pontevedra (1925) del reconocimiento diocesano de las apariciones de Fátima de 1917. No se incorpora oración nueva ni se atribuye aprobación específica no documentada.

### Validación y entrega al coordinador

- `:app:assembleDebug` final con pantalla y avisos: BUILD SUCCESSFUL, 39 tareas (9 ejecutadas, 30 al día), sin errores de compilación ni empaquetado. Advertencias de API obsoleta existentes. No equivale a ejecución de pruebas.
- Validador de avisos actualizado para la octava clave y el nuevo destino: 0 errores, 0 avisos. `git diff --check` correcto. Casos nuevos en `NoticeSelectorTest`, `NoticeSchedulingTest` y `NoticeUiTest`: vísperas consecutivas, serie rota, siguiente mes, hora/alarma única, acceso y destino de notificación. Pruebas escritas, no ejecutadas (regla 11).
- El arnés de capturas existente enumera `AppDestination`, incluido `FIRST_FRIDAYS`. Para revisión: `-Pshots.only=first_fridays`, `-Pshots.lang=es|en|pt`, `-Pshots.mode=light|dark`, `-Pshots.scale=1.3`. No se ha ejecutado el arnés porque es una prueba, y ADB no muestra dispositivos conectados. Las capturas y la revisión visual en tamaños de letra grandes quedan pendientes del coordinador; no se presentan como realizadas.


## Entrega parcial 3 · Revisión B1–B9

Base oficial 7262405b, merge sin conflictos de contenido. Sustituye la política de inicio y combinación de la entrega 2:

- B1: inicio tardío sin práctica confirmada comienza el mes siguiente; si ya se realizó, la confirmación registra el mes actual. El inicio civil y el primer mes se guardan por separado.
- B2: la fecha pendiente permanece visible hasta el cierre del mes, incluso después del día de la práctica; se expone pendingMonth.
- B3: la combinación no une series distintas. Una sustitución explícita identificada por prev= tiene prioridad; para series independientes se prefiere una no rota y después el mayor progreso. Empates deterministas.
- B4/B6: reinicio explícito permite recuperar un valor dañado, incluso con tipo incorrecto; una copia válida puede sustituirlo. La disponibilidad se expresa por práctica. Una exportación con una serie todavía dañada no se presenta como copia válida.
- B5: formato 1|fechaInicio|primerMes|meses|prev=fechaAnterior; las claves futuras desconocidas son opacas. No hubo publicación de la función con el formato provisional anterior.
- B7/B8: un comando personal reintentado después del día de su solicitud no se ejecuta con fecha obsoleta; se distingue un reloj anterior al inicio. La interfaz debe mostrar esos estados y permitir una nueva acción explícita.
- B9: casos añadidos para inicio 20 de enero, 1 y 6 de febrero, fecha vencida dentro del último mes, rotura al cambiar de mes, prefijo y fechas inválidas, recuperación, restauración y combinación de dos teléfonos.

Validación: compilación aislada del calendario, códec y fuente de pruebas Kotlin correcta; compilación Android completa :app:assembleDebug correcta (BUILD SUCCESSFUL, 39 tareas, 16 ejecutadas, 23 al día). No se ejecutaron tests por regla 11; las nuevas pruebas de BackupCoreTest no se han ejecutado. El coordinador había validado la entrega anterior, no esta revisión. Pendientes UI, fuentes, avisos y capturas. Límite: prev identifica una sustitución directa por fecha civil; no es un historial completo de reinicios ni distingue dos reinicios en el mismo día.

## Entrega parcial 2 · Persistencia y copia de seguridad

Base oficial sincronizada con `origin/CatholicGPT` en `47364223` sin conflictos. Se retoma la rama `ext/first-fridays` tras entregar FIX-5d en su rama independiente.

### Cambios

- `FirstMonthSeriesCodec.kt`: un registro independiente para viernes y otro para sábados, con fecha de inicio ISO y prefijo consecutivo de meses cumplidos. Las claves estables son `first_month_series_fridays` y `first_month_series_saturdays`. No se guardan datos de confesión, intenciones, notas ni información sacramental.
- `UserPreferencesStore.kt`: lectura reactiva desde el DataStore existente y operaciones de inicio, marcado y reinicio mediante `PersonalDataCommands`, atómicas y serializadas con las demás operaciones personales. La lectura distingue un fallo de almacenamiento o un valor inválido de una serie sin iniciar; no sobrescribe un registro inválido silenciosamente. El marcado se valida dentro de la escritura, no solo en la futura UI.
- Las copias existentes incluyen automáticamente ambas claves en el grupo `settings`; no cambia la versión de formato ni la base Room. `BackupValidation.kt` rechaza tipos, claves, fechas y prefijos de meses inválidos. La restauración de reemplazo elimina las series ausentes de la copia; la combinación conserva las series locales cuando una copia antigua no las contiene.
- `BackupPreferences.merge`: para la misma fecha inicial se conserva el prefijo más largo; para fechas diferentes se conserva el inicio más reciente, sin unir series distintas. Esta decisión protege un reinicio posterior frente a una copia antigua. Con solo la fecha civil, dos reinicios hechos el mismo día no pueden distinguirse de dos copias de la misma serie; en ese caso gana el prefijo más largo. No se añade seguimiento temporal adicional.

### Validación

- Se amplían las pruebas de Kotlin puro para codificación reversible, claves conocidas, fechas imposibles, huecos, duplicados, límites y combinación de series. Se añaden dos pruebas en `BackupCoreTest`: exportación/restauración de las dos series, combinación idempotente sin mezclar inicios, rechazo de copia malformada y comportamiento de copias antiguas sin las nuevas claves.
- Compilación aislada satisfactoria de `FirstFridaysProgress.kt`, `FirstMonthSeriesCodec.kt` y `FirstFridaysProgressTest.kt` con Kotlin 2.2.10/JDK 21. No se ejecutaron las pruebas, de acuerdo con la regla 11.
- Pendiente compilación de la aplicación y ejecución de las pruebas de copia en el entorno del coordinador. No se lanzó Gradle porque el checkout t072e mantenía un wrapper activo. No se interrumpió ningún proceso ajeno.
- Pendientes pantalla y accesos, avisos opt-in, textos doctrinales y fuentes comprobadas, validación de UI y capturas. Todavía no se ofrece una función visible ni se considera una entrega final.

## Entrega parcial 1

Base oficial: `46371d9c`. Primer paso: lógica de calendario independiente de Android, dos prácticas de nueve y cinco meses consecutivos, estados sin iniciar/activa/rota/completa, marca idempotente solo dentro del mes que corresponde y reinicio explícito. Se permite iniciar después del primer viernes/sábado y anotar ese mes si la persona ya realizó la práctica; no se permite registrar meses anteriores ni recuperar una serie rota con marcas fuera de plazo. Es una decisión de registro, no un criterio sobre el cumplimiento espiritual de las condiciones. No se guarda información de confesión.

Se añaden pruebas de fechas para los 36 meses de 2026–2028 y ambas prácticas, plazo, meses omitidos, reinicio, cruces de año y finalización. No se ejecuta testDebugUnitTest por la regla 11. Todavía no se ha compilado Android ni se han tomado capturas.

Validación de esta entrega parcial: compilación aislada de los dos archivos Kotlin (lógica y fuente de pruebas) con el compilador 2.2.10 ya presente en la caché Gradle y JDK 21, sin invocar Gradle ni ejecutar pruebas; código de salida 0. No equivale a una compilación completa de la aplicación.

Pendiente: DataStore y copia de seguridad con validación; pantalla y accesos; aviso 19:00 local opt-in; textos trilingües y contraste de fuentes primarias del Directorio, encíclicas y documentación de Fátima y del Sagrado Corazón; pruebas de copia de seguridad y capturas. Esta entrega parcial no presenta ninguna promesa ni oración nueva ni habilita todavía una función visible.
