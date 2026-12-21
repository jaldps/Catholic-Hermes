# Catholic1 · Plan de vida católica para el Coordinador

**Punto de partida** · [CatholicGPT 29b52a74](https://github.com/jaldps/Catholic-Hermes/tree/29b52a74275c428477543f776ff89f6338a6978d) · [versión 2.6.17](../../../dist/README.md). Entrega de planificación. Ningún cambio en Android, contenidos distribuidos, firma o APK.

## Qué debería notar una persona

- **Cuando abre Inicio**, sabe qué celebra la Iglesia en el calendario general, qué puede hacer hoy y cómo continuar lo que empezó. Si el día no exige una explicación especial, conserva la tranquilidad de la pantalla.
- **Al entrar en una iglesia por primera vez**, puede prepararse, reconocer en qué parte de la celebración se encuentra y seguir las lecturas disponibles. Puede guardar el teléfono en cualquier momento. La hoja y los ministros de su iglesia siguen siendo la referencia para la celebración concreta.
- **Al volver mañana**, el reloj, el aviso y Mi camino coinciden. La app recuerda un paso real, respeta la intimidad y no convierte la oración en una competición.

El primer incremento valioso es corregir fechas, enlaces y avisos contradictorios. El segundo es hacer útil la guía que ya existe. Solo después ampliaría el contenido que necesita investigación editorial.

## Qué ya está hecho

| Área revisada | Base que hay que conservar | Diferencia que justifica trabajo |
|---|---|---|
| Inicio, calendario y reloj | Motor anual local, precedencias, ciclos, traslados configurables, horario de oración, preceptos, ayuno y widget con novena | Distintas fuentes deciden qué es «hoy». Una fecha fija de devoción puede contradecir el traslado o introducir una fiesta local. |
| Leer → Misa y Parroquias | Guía del principiante, hoja parroquial, fuentes Vaticano/API/Biblia incluida, palabra del Papa, audio, navegación por lecturas, directorio y salida a mapas | Vincular mejor fecha y fuente, verificar los saltos y acompañar cada parte con una guía manual opcional. |
| Orar | 79 ocasiones, 25 de ellas por necesidad, 264 entradas en el índice de novenas, 55 archivos de coronillas, Rosario, guías, primeros viernes y sábados | Un índice incluye entradas que pueden estar suspendidas. Reutilizar las disponibles y corregir cómo se presentan fechas, pausas y progreso. |
| Mi oratorio y voz | Espacio independiente, fondos, vela, música y sonidos separados. Trabajo de rendimiento ya integrado | Conservar su independencia. Probar reanudación, convivencia de audio y privacidad. Evitar otra renovación visual o un motor de voz paralelo. |
| Mi camino y Confesión | Prácticas, victorias y caídas, diario, resumen, planes, acompañamiento de la confesión con perfiles, acto de contrición y preguntas frecuentes | Proteger borradores, acertar el próximo día y distinguir qué acciones tienen sentido para cada tipo de entrada. |
| Aprendizaje | 8 itinerarios de Estudio con 40 lecciones, planes anuales, 101 preguntas de Profundizar, Historia, Didaché, órdenes, Catecismo con índice local | Mejorar las 15 lecciones de tres series antiguas. El índice local del Catecismo no equivale a tener todo el texto sin conexión. |
| Santos y santuarios | 215 fichas en los cuatro archivos trimestrales y 56 en los dos catálogos del mundo, con fuentes | Separar catálogo y calendario, fundamentar patronazgos y dejar de presentar concesiones no acreditadas como verificadas. |

Los conteos son de la revisión de código y datos, no de elementos accesibles por idioma en un dispositivo. Ver [sondeo, alcance y fuentes](evidencia.md), [rendimiento](../rendimiento/ESTADO.md) y [mejoras 6](../mejoras-6/PLAN.md). Revalidar cada diferencia contra la rama de integración en el momento del reparto. Si ya se resolvió, entregar el SHA o prueba que la cubre y cerrar sin reimplementarla.

## Reparto por fases

Consultar el [tablero aprobado de responsables y tandas](seguimiento.md) para saber quién ejecuta cada ID. Los perfiles de esta tabla indican el alcance técnico.

Cada ID es una unidad delegable. Rama sugerida `ext/vida-<id en minúsculas>` desde el SHA que indique el Coordinador, un responsable de escritura por entrega. **P0** corrige exactitud o intimidad, **P1** completa el recorrido principal y **P2** requiere evidencia de utilidad o derechos. Las dependencias son de integración. Las pruebas de caracterización y la investigación se pueden adelantar.

| Orden | ID | Perfil y entrega | Depende de |
|---|---|---|---|
| 0 | [V00](05-verificacion.md#v00) | Coordinación · fijar base, reproducir y excluir duplicados | — |
| 1 | [C01](01-calendario.md#c01) | P0 · Liturgia y Kotlin · identidad y fecha celebrada | V00 |
| 1 | [C02](01-calendario.md#c02) | P0 · Datos y Orar · días destacados sin fiestas locales | C01 |
| 1 | [C03](01-calendario.md#c03) | P0 · Android · calendario, Inicio, avisos y reloj coherentes | C01, C02, F01 |
| 1 | [C04](01-calendario.md#c04) | P1 · QA litúrgica · contraste opcional y regresiones sin red | C01 |
| 2 | [M01](02-misa.md#m01) | P0 · Proveedores · identidad de celebración, variantes y caché | C01 |
| 2 | [M02](02-misa.md#m02) | P1 · Compose · anclas y estados de las lecturas | V00 |
| 2 | [M03](02-misa.md#m03) | P1 · Liturgia y UX · acompañamiento general de la Misa | M01, M02 |
| 3 | [A01](03-acompanamiento.md#a01) | P1 · Navegación · primera oración y retorno fiable | C02, M02 |
| 3 | [A02](03-acompanamiento.md#a02) | P0 · Android · novenas, días reales, avisos y privacidad | C03 |
| 3 | [A03](03-acompanamiento.md#a03) | P1 · Pastoral · acompañamiento por necesidad y oración con el Evangelio | A01, M01 |
| 3 | [A04](03-acompanamiento.md#a04) | P0 · Privacidad · diario y examen | V00 |
| 3 | [A05](03-acompanamiento.md#a05) | P2 · Devociones · preparación voluntaria de celebraciones | C02, A02 |
| 4 | [F01](04-formacion.md#f01) | P0 · Revisión documental · santuarios e indulgencias | V00 |
| 4 | [F02](04-formacion.md#f02) | P1 · Estudio · localización y profundidad de las 15 lecciones | V00 |
| 4 | [F03](04-formacion.md#f03) | P1 · Santos · consulta y patronazgos acreditados | C02 |
| 4 | [F04](04-formacion.md#f04) | P2 · Ediciones y enlaces · horas y lectura espiritual | A03, F02 |
| 5 | [V01](05-verificacion.md#v01) | Integración y crítico independiente · recorridos y regresiones | V00 y cada lote que se vaya a integrar |

### Cómo repartir sin pisarse

1. **Al abrir** ejecutar V00. Primera tanda independiente C01, M02, A04, F01 y diagnóstico de F02. No esperar al final para corregir P0. F01 entrega primero su ajuste de santuarios para que C03 parta de ese cambio en `PilgrimageAndHabitsScreen.kt`.
2. **Con el contrato de C01 aceptado** llevar C02, M01 y C04 en paralelo. C02 es propietario de usos de fechas en `MainApp.kt`, `CatholicDataRepository.kt` y `PrayersAndNovenasScreen.kt`. A01, C03 y F03 parten del resultado. Coordinar el punto de llegada de A01 con M02 antes de activar el salto al Evangelio. Si hay dos cambios en una misma pantalla, serializarlos.
3. **Con los datos fiables** M03 controla `BibleScreen.kt` después de M02. A03 consume el resultado de M01 sin editar ese lector. C03 precede a A02 en avisos y widgets. F02 separa infraestructura y lotes de lecciones. Un solo editor fusiona datos compartidos.
4. **Cierre por incremento** ejecutar V01 antes de cada integración. Primero exactitud e intimidad, luego navegación y acompañamiento, después profundidad editorial. A05 y F04 se aplazan si no hay fuentes suficientes. No bloquear correcciones con una ampliación opcional.

### Decisiones que no se reabren con este plan

- Mantener las cinco entradas actuales, la disposición de Orar y el espacio independiente de Mi oratorio. Respetar [Catholic1](../../design/CATHOLIC1.md), [AGENTS](../../../AGENTS.md) y [reglas editoriales](../../content/EDITORIAL-RULES-1.8.md). Sin sexta pestaña, carrusel nuevo, asistente generativo ni suscripciones necesarias.
- Alcance litúrgico del **Calendario Romano General**. Excluir festividades propias de lugares, diócesis y órdenes. Explicitar las variaciones que la Iglesia admite. No inferirlas del idioma, la ciudad, la SIM ni el GPS.
- **Biblia conectada** queda mencionada y aplazada, fuera del desarrollo y del reparto.
- Sin mapas, imágenes ni audios nuevos en estas fases. Sin generación de recursos visuales. El protocolo de derechos de V01 se aplica a cualquier ampliación posterior.
- Esta rama contiene instrucciones y evidencias. Las integraciones, versiones y publicaciones quedan en manos del Coordinador.

## Encargo copiable

> Trabaja en Catholic-Hermes desde el SHA de integración acordado. Lee AGENTS.md, docs/projects/vida-catolica/README.md, la ficha [ID] y 05-verificacion.md. Comprueba dependencias y qué continúa pendiente. Implementa solo [ID] en ext/vida-[id], conserva los identificadores y datos, adjunta evidencia antes/después en ES, EN y PT-BR según corresponda, fuentes y límites. No añadas calendarios locales ni recursos generados. Si la función ya existe, acredita su cumplimiento. Usa solo pruebas dirigidas. Entrega rama, SHA, informe y pendientes al Coordinador. No fusiones ni publiques la app.
