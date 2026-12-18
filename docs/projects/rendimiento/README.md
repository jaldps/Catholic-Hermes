# Catholic1 · Rendimiento y naturalidad del rezo

**Entrega de planificación · 4 fases · encargos por asignar.** Base inspeccionada [CatholicGPT 2.6.15, código 96](https://github.com/jaldps/Catholic-Hermes/tree/c7983e842e4d6275e7c2b05b4d6d68a4bd323ff7). La rama `ext/c1-rendimiento-plan` contiene instrucciones. El código de producto sigue intacto. Las cifras de tiempo son metas propuestas, sin mediciones en teléfono todavía.

**Resultado buscado.** Al pulsar Escuchar, responder enseguida. Al repetir un avemaría, aprovechar el audio ya preparado. Durante la lectura, dar tiempo a respirar entre guía y respuesta y mantener la posición exacta. Conservar el texto completo, la intención, la voz y el ritmo elegidos. Una mejora que recorta palabras, altera la oración o vuelve mecánica la respuesta se rechaza.

## Cómo repartirlo

Si hay cuatro agentes, asignar una fase a cada uno. El responsable de F4 empieza ahora con la referencia inicial. Si hay más manos, repartir los bloques de la tabla. Cada fila tiene un único responsable de escritura. Los nombres son propuestas de ramas nuevas. Los códigos son locales a este proyecto y no sustituyen el sistema de encargos de otros equipos.

| Encargo | Rama sugerida | Trabajo y entrega comprobable | Cuándo empezar |
|---|---|---|---|
| [F4a · Medición inicial](04-validacion.md) | ext/perf-base | Casos repetibles, trazas mínimas y tabla base, escucha de control | Primero. Congelar el SHA y coordinar los puntos de medida con F1 |
| [F1A · Voces e inicio](01-voces.md#f1a) | ext/perf-voces | Inventario, idioma, conexión y preparación del motor | Con la referencia fijada |
| [F1B · Caché](01-voces.md#f1b) | ext/perf-cache | Almacén, invalidación, privacidad y pruebas unitarias | En paralelo con F1A, en archivos nuevos. Conectar después de F1A |
| [F1C · Reproducción](01-voces.md#f1c) | ext/perf-cola | Preparar un fragmento por adelantado y conservar los silencios | Sobre F1A + F1B aceptados |
| [F1D · Lectores y experiencia](01-voces.md#f1d) | ext/perf-lectores | Rosario, Biblia, Misa, ajustes y estado de preparación | Sobre F1C. Revisar con F4 antes de cerrar F1 |
| [F2A · Inicio](02-fluidez.md#f2a) | ext/perf-inicio | Arranque, agenda, widgets y catálogos | Tras referencia. Coordinar MainActivity con F1A |
| [F2B · Lectura](02-fluidez.md#f2b) | ext/perf-lectura | Concordancias y búsqueda | En paralelo con F2A. Reservar BibleScreen a F1D hasta su entrega |
| [F2C · Interfaz](02-fluidez.md#f2c) | ext/perf-ui | Navegación, imágenes y listas | Con F2A. Rosario solo tras F1D |
| [F2D · Oratorio](02-fluidez.md#f2d) | ext/perf-oratorio | Memoria de música, bucle y vela independiente | Aislable desde la referencia |
| [F3 · Compilación](03-compilacion.md) | ext/perf-build | Variante local comparable, R8 y perfiles por etapas | Diseñar pronto. Medir sobre F1 y F2 aceptadas |
| [F4b · Dictamen](04-validacion.md) | ext/perf-validacion | Comparativa final, riesgos y recomendación | En cada corte y al finalizar F3 |

**Orden de integración propuesto** por el coordinador en una rama de trabajo separada. Referencia → F1A → F1B → F1C → F1D → F2 por bloques → F3 por experimentos → F4b. Revisar cada delta antes de acumular cambios. Si escasea la cuota, terminar primero F1 y repetir la escucha. No bloquear esa entrega por experimentos de F2 o F3. Un bloque puede concluir sin cambios de producto si las trazas descartan su hipótesis.

## Prompt para copiar a cada agente

> Te asigno **[ID]** de Catholic1 en **[rama individual]**, desde **[SHA acordado con dependencias]**. Ejecuta git fetch origin. Lee AGENTS.md, docs/projects/rendimiento/README.md, tu ficha y 04-validacion.md en origin/ext/c1-rendimiento-plan. Contrasta con el código actual y respeta trabajos posteriores. Ejecuta únicamente tu bloque. Declara primero qué archivos compartidos necesitas. Conserva el ritmo de oración, textos, voces, progreso y comportamiento sin conexión. Aporta cambios pequeños y reversibles, prueba dirigida, comparación reproducible y el informe de la plantilla. Si falta teléfono, entrega las pruebas posibles y marca cada medida física pendiente. Sube solo tu rama, informa SHA y rutas, sin fusionar, publicar, cambiar versión ni usar secretos de distribución.

## Instrucciones de entrega

1. Partir del SHA de integración acordado. Si la documentación aún está solo en la rama del plan, leerla con `git show origin/ext/c1-rendimiento-plan:docs/projects/rendimiento/01-voces.md` o equivalente. Usar la copia existente del repo, nunca cambiar la rama de otro agente activo. Si se comparte un mismo directorio, turnarse. Verificar árbol limpio y que la rama no exista antes de crearla.
2. Anotar versión, SHA, hipótesis y prueba que podría refutarla. Confirmar que los defectos siguen presentes. No mezclar refactorizaciones generales. Cada cambio de conducta debe poder desactivarse o revertirse sin reinstalar ni borrar datos.
3. Compilar cambios Android, ejecutar pruebas acotadas según F4 y documentar fallos previos por separado. Guardar `docs/projects/rendimiento/informes/ID.md` en la rama individual usando [esta plantilla](plantilla-informe.md). Identificar el SHA del código medido antes del commit de informe. Responder con SHA final y enlaces.
4. El coordinador revisa diferencias y evidencias, solicita crítica independiente según AGENTS.md para interfaz y candidatos, y registra qué SHA pasa a ser la base siguiente. No presentar una captura como prueba de audio ni un test con motor simulado como latencia de un teléfono.

## Límites comunes

- Ningún cambio editorial, de pronunciación, voces disponibles, selección automática, velocidad, temporizador, avisos, vibración, arte ni colocación de controles para ganar tiempo. Mantener ES, EN, PT, día/noche, ambos sentidos de pantalla y accesibilidad.
- Conservar el proceso aislado `:piper`, el motor Android alternativo y el funcionamiento sin conexión. Sin telemetría remota, audio personal persistente, textos de usuario en logs o nuevas descargas automáticas.
- Datos de prueba ficticios. No tocar la base personal, esquema Room, versión, certificados, distribución ni `dist/`. No disparar el flujo de publicación. Los encargos terminan en candidatos revisables.
- Ante una regresión de datos, privacidad, estabilidad o calidad audible, detener ese bloque, guardar la reproducción mínima y volver al último candidato seguro. No compensar una regresión con promedios mejores en otra pantalla.
