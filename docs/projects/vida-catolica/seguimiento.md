# Vida católica · reparto aprobado y seguimiento

Integración `ext/vida-catolica` en `680e1124`. [Corte V00 de Codex, escenarios y reservas de archivos](informes/V00.md). Las ramas candidatas aún no se consideran aceptadas.
Base funcional 2.6.17 · `29b52a74`. C01, M02 y A04 tienen entregas en revisión. Para ramas pendientes, la base indicada es la referencia del corte y deberá actualizarse al aceptar dependencias.
La CI «Vida check» se activa (`.github/workflows/vida-check.yml`) en cada push de implementación a `ext/vida-**`. Cada encargo lista sus pruebas
en `ci/pruebas/<id>.txt`. Publicar (versión y fusión en CatholicGPT) solo con el sí de Jose.

**Regla de Jose (20-XII-2026):** no se hacen pruebas en teléfono durante este trabajo; Jose las hará al final. Un encargo al que solo le falte la prueba en dispositivo o sus capturas se marca como terminado.

## Cuatro tandas de trabajo paralelo

Las tandas indican cuándo comenzar. La columna de requisitos del tablero determina cuándo integrar. Cada agente puede avanzar en investigación y pruebas aisladas mientras espera. Una asignación no implica que la sesión del agente esté en ejecución.

| Tanda | Coordinador y autores actuales | Codex | Hermes | Claude secundario | Crítico independiente |
|---|---|---|---|---|---|
| T1 · ahora | Cerrar C01. Los autores actuales completan M02 y A04 en sus ramas. | M01 · reproducir conflictos con respuestas controladas | F01 · santuarios e indulgencias | F02a · referencias y formato | Revisar candidatos y solicitar evidencia que falte |
| T2 · tras C01 | C02 · fechas y destacados | Cerrar M01. Empezar M03 al aceptar también M02. | C04 · contraste de calendario | F02b–d · series heredadas | Revisar primer lote |
| T3 · por dependencias | C03 después de C02 y F01 | A03 después de A01 y M01 | A01 primero para desbloquear A03, después F03 | Validar lecciones y fuentes | Revisar recorridos integrados |
| T4 · cierre | V01 y decisión de integración por lote | A02 tras C03, después A05 | F04 tras A03 y F02 | Segunda lectura de contenido ajeno | Dictamen final |

**Arranque.** Leer [el encargo por ID](README.md#reparto-por-fases), [la evidencia inicial](informes/V00.md) y [el contrato de entrega](05-verificacion.md). Consultar primero la rama remota del ID. Si no existe, partir del último SHA acordado de `ext/vida-catolica`. Mantener los cambios independientes de toda dependencia aún sin aprobar. Antes de integrar, actualizar desde la base aceptada y entregar informe, SHA y pruebas dirigidas. El Coordinador registra las aceptaciones.

**Archivos compartidos.** M02 entrega BibleScreen a M03. C02 entrega MainApp a A01 y Santos a F03. F01 entrega PilgrimageAndHabitsScreen a C03. C03 entrega avisos y reloj a A02. C01 fija el contrato antes de que M01, C02 y C04 lo consuman. A03 utiliza el resultado de M01 sin tocar el lector de M03.

**Revisión cruzada.** Claude secundario revisa las afirmaciones de los demás autores. El Coordinador revisa F02. Opus revisa cada lote en solo lectura, con capturas reales cuando haya cambios visibles. V01 queda a cargo del Coordinador. Ninguna aprobación se deduce del reparto.

**CI de referencia.** [Integración 680e1124](https://github.com/jaldps/Catholic-Hermes/actions/runs/50688888978) terminó con 21 de 22 pruebas satisfactorias. Verificar el ajuste de CalendarRulesJourneyTest en C01 antes de repetir los lotes afectados.

## Tablero por encargo

| ID | Agente | Base | Rama | Requisitos por aceptar | Estado | Informe y SHA | Crítico | Decisión |
|---|---|---|---|---|---|---|---|---|
| V00 | Codex | 680e1124 | ext/vida-v00 | — | ya cubierto | [V00](informes/V00.md) | Documental | Corte entregado |
| C01 | Coordinador (Claude) | 680e1124 | ext/vida-c01 | V00 | terminado | [74b5be8](https://github.com/jaldps/Catholic-Hermes/blob/74b5be8/docs/projects/vida-catolica/informes/C01.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50691421881) | Opus · lote 1 revisado | Terminado. Inventario de decretos hecho. Prueba en teléfono al final (Jose) |
| C02 | Coordinador (Claude) | ext/vida-c01 | ext/vida-c02 | C01 | terminado | [e0110ef](https://github.com/jaldps/Catholic-Hermes/blob/e0110ef/docs/projects/vida-catolica/informes/C02.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50697390319) | Opus · lote 1 revisado | Terminado. Ocasiones por identidad, santo del día sin sustituto ajeno, «También hoy» solo con correspondencia acreditada. Prueba en teléfono al final (Jose) |
| C03 | Coordinador (Claude) | ext/vida-c02 | ext/vida-c03 | C01, C02, F01 | terminado | [589c680](https://github.com/jaldps/Catholic-Hermes/blob/589c680/docs/projects/vida-catolica/informes/C03.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50698696567) | Opus · lote 3 revisado | Integrado en ext/vida-catolica (lote 3, 91e2094) con los cánones 1249 y 1252 corregidos. Prueba en teléfono al final (Jose) |
| C04 | Coordinador (Claude), antes Hermes | 680e1124 | ext/vida-c04 | C01 | terminado | [fd3d19f](https://github.com/jaldps/Catholic-Hermes/blob/fd3d19f/docs/projects/vida-catolica/informes/C04.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50728557906) | Opus · pendiente | Terminado. Contraste con LitCal sin verificar: la red de este entorno no llega a LitCal. Entra en el lote 5 |
| M01 | Codex | 680e1124 | ext/vida-m01 | C01 | terminado | [8d2c3ed](https://github.com/jaldps/Catholic-Hermes/blob/8d2c3ed/docs/projects/vida-catolica/informes/M01.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50721402069) | Opus · lote 4 revisado | Integrado en ext/vida-catolica (lote 4, 5e2984c). Decisión abierta: «sin confirmar» casi todos los días feriales. Prueba en teléfono al final (Jose) |
| M02 | Claude original | 925738e4 | ext/vida-m02 | V00 | terminado | [cb877bbe](https://github.com/jaldps/Catholic-Hermes/blob/cb877bbe/docs/projects/vida-catolica/informes/M02.md) | Opus · lote 1 revisado | Terminado. Solo faltaba evidencia en dispositivo: prueba en teléfono al final (Jose) |
| M03 | Codex | 680e1124 | ext/vida-m03 | M01, M02 | parcial | — | Opus · pendiente | T2 · Tras M01 y M02 |
| A01 | Coordinador (Claude), antes Hermes | 680e1124 | ext/vida-a01 | C02, M02 | terminado | [35c5c21](https://github.com/jaldps/Catholic-Hermes/blob/35c5c21/docs/projects/vida-catolica/informes/A01.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50724572132) | Opus · lote 4 revisado | Integrado (lote 4). Hermes no dejó entrega; Jose pidió al coordinador seguir el 21-XII-2026. Prueba en teléfono al final (Jose) |
| A02 | Coordinador (Claude) | ext/vida-c03 | ext/vida-a02 | C03 | terminado | [a5006fe](https://github.com/jaldps/Catholic-Hermes/blob/a5006fe/docs/projects/vida-catolica/informes/A02.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50712310096) | Opus · lote 3 revisado | Integrado en ext/vida-catolica (lote 3). Pasado de Codex al coordinador el 21-XII-2026. Ventana intrusiva sobre el bloqueo: Jose decidió dejarla como está (21-XII-2026). Prueba en teléfono al final (Jose) |
| A03 | Codex | 680e1124 | ext/vida-a03 | A01, M01 | parcial | — | Opus · pendiente | T3 · Preparar casos mientras llega A01 |
| A04 | Coordinador (Claude) | 680e1124 | ext/vida-a04 | V00 | terminado | [334d714](https://github.com/jaldps/Catholic-Hermes/blob/334d714/docs/projects/vida-catolica/informes/A04.md) · [CI](https://github.com/jaldps/Catholic-Hermes/actions/runs/50694489716): 65 de 66, el fallo es CalendarRulesJourneyTest de la base, corregido en C01 | Opus · lote 1 revisado | Terminado. Pasos 1–4 (4a y 4b en commits separados). Prueba en teléfono al final (Jose) |
| A05 | Codex | 680e1124 | ext/vida-a05 | C02, A02 | requiere evidencia | — | Opus · pendiente | T4 · Validar fuente antes de activar |
| F01 | Hermes; corregido por el coordinador | 680e1124 | ext/vida-f01 | V00 | terminado | [6014b21](https://github.com/jaldps/Catholic-Hermes/blob/6014b21/docs/projects/vida-catolica/informes/F01.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50719715449) | Opus · lote 3 revisado | Integrado (lote 3). Jose pidió que la corrigiera el coordinador el 21-XII-2026. Cinco santuarios con la concesión 33 del Enchiridion (1999). Prueba en teléfono al final (Jose) |
| F02 | Claude secundario | 680e1124 | ext/vida-f02 | V00 | terminado | — | Opus · lote 2 revisado | Integrado en ext/vida-catolica (lote 2, 44eb6d4) con tres correcciones de V01. Falta la revisión humana, teológica y de idioma (Jose) |
| F03 | Hermes | 680e1124 | ext/vida-f03 | C02 | parcial | — | Opus · pendiente | T3 · Tras dependencias |
| F04 | Hermes | 680e1124 | ext/vida-f04 | A03, F02 | requiere evidencia | — | Opus · pendiente | T4 · Tras dependencias |
| Juan 6 | Coordinador (Claude) | ext/vida-catolica | ext/vida-juan6 | — | terminado | [501dee8](https://github.com/jaldps/Catholic-Hermes/blob/501dee8/docs/projects/vida-catolica/informes/Juan6.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50714357983) | Opus · lote 3 revisado | Integrado en ext/vida-catolica (lote 3). Fuera del plan, pedido por Jose el 21-XII-2026. Prueba en teléfono al final (Jose) |
| V01 | Coordinador (Claude) | 680e1124 | ext/vida-catolica | V00 y cada lote que se vaya a integrar | lotes 1 a 4 integrados | [5e2984c](https://github.com/jaldps/Catholic-Hermes/blob/5e2984c/docs/projects/vida-catolica/informes/V01.md) · [CI verde](https://github.com/jaldps/Catholic-Hermes/actions/runs/50727582820) | Opus · lote 1 revisado | Integrados: C01, C02, C03, A01, A02, A04, M01, M02, F01, F02 y Juan 6 |
