# Codex → Coordinador · Mi Oratorio independiente · Fase 3

**Estado ABIERTO · Asignado al Coordinador por petición de Jose.**

**Decisión vigente del dueño.** Mi Oratorio será una sección independiente de Catholic1. Su único acceso por ahora será una tarjeta destacada en **Explorar**. El usuario elegirá libremente los fondos, incluidos los santos de las novenas. Esta instrucción sustituye el encargo de 07067c03 y cualquier propuesta anterior de accesos contextuales. Los renders y las capturas de las fases 1 y 2 documentan el punto de partida.

Coordinador, asume la ejecución completa, la revisión, la integración y la publicación. Ejecuta `git fetch origin` y trae explícitamente `git fetch origin ext/c1-oratorio-fase2:refs/remotes/origin/ext/c1-oratorio-fase2` si tu configuración solo sigue CatholicGPT. Lee este archivo en la punta de esa rama, AGENTS.md y las especificaciones de diseño vigentes. La rama ya incluye las fases 1 (e3a1e025) y 2 (8d597937) sobre CatholicGPT f1b0ef75. Actualiza respecto de CatholicGPT y preserva los avances posteriores. [Informe histórico y capturas](../projects/mi-oratorio/README.md).

## 1. Acceso y navegación

- Reutiliza la pantalla privada OratoryActivity y la escena local de app/src/main/assets/oratory. Abre la sección desde Explorar en el idioma de la app. Atrás cierra primero el panel abierto y luego regresa a Explorar conservando la posición.
- En PrayersAndNovenasScreen.kt retira solo los accesos añadidos por Codex, identificados por nav_oratory y novena_oratory. Recupera la disposición de Orar y Novenas sin revertir el archivo entero. Respeta «Ayúdame a orar», las fichas y el progreso.
- Conserva el dock. No añadas accesos desde Inicio, Biblia, Rosario, liturgia u otras secciones. No publiques las fases 1 y 2 sin esta adaptación.

## 2. Fondos y Mis ambientes

- Convierte las 26 correspondencias de novena.js (20 imágenes de santos y 6 asociaciones con fondos existentes) en un catálogo independiente. Revisa assets/novenas/index.json, los créditos y los archivos locales. Deduplica por obra, comprueba cada identidad y documenta faltantes. Nunca atribuyas al santo una imagen genérica.
- Sustituye la dependencia del extra y parámetro novena, applyNovena y la excepción de guardado en oratory.js. Usa identificadores estables. Migra la selección anterior por índice y permite elegir, guardar y recuperar a Santa Rita sin abrir una novena.
- Ofrece negro absoluto para OLED, Trinidad, Jesucristo y sus advocaciones, Virgen María y sus advocaciones, San José, santos de las novenas, santoral y otros fondos contemplativos de calidad con derechos verificados. Reutiliza archivos locales sin duplicarlos.
- Selector visual con miniaturas, categorías, búsqueda y favoritos. Permite ajustar desenfoque, oscuridad, luminosidad y encuadre, protegiendo los rostros en ambas orientaciones.
- «Mis ambientes» debe guardar y recuperar combinaciones de vela, fondo, iluminación y sonido. Mantén el inicio silencioso y distingue estos ajustes de los fondos favoritos.

## 3. Experiencia contemplativa

- Conserva Ámbar, Marfil, Cera de abeja, Votiva rubí y Cirio blanco. Refina llama, mecha, movimiento orgánico, reflejos y luz sin bordes artificiales ni patrones mecánicos.
- Mantén el modo libre, el temporizador opcional, pausa, reanudación, fin silencioso, controles que se ocultan y reaparecen al tocar, y preferencias persistentes. Permite mantener la pantalla encendida también en modo libre y libera esa petición al pausar, terminar o salir. No registres progreso de oración.
- Mantén el estilo Catholic1 y la pantalla principal despejada. Agrupa las opciones avanzadas. Revisa ES, EN y PT en vertical y horizontal.

## 4. Sonido y música

En Ambiente, presenta **dos selectores independientes**. Cada uno tendrá su propia lista, opción «Ninguno», activación y volumen.

- **Sonidos de vela** permite elegir el sonido de la llama. Conserva el de Pixabay y su bucle con fundido cruzado de un segundo.
- **Música de fondo** permite elegir una obra o pista musical. Cambiar, silenciar o ajustar un canal debe dejar intactos la selección, el volumen y la reproducción del otro, sin reiniciarlo.
- Permite reproducir ambos a la vez. Empieza en silencio. «Mis ambientes» guardará por separado las dos selecciones, sus niveles y estados de activación. Recupera la mezcla al activar el ambiente elegido explícitamente.
- Investiga e incorpora canto gregoriano, polifonía sacra, órgano y música instrumental contemplativa. Prioriza recursos gratuitos de alta calidad y descargas opcionales. La experiencia básica debe funcionar sin conexión.
- Verifica por separado composición, grabación, intérprete, fuente y permisos de distribución. Documenta licencias y atribuciones. No compres ni uses muestras de las tres pistas Envato de TibaSFX y prosoundfx pendientes de licencia.

## 5. Aceptación y entrega

- Prueba las cuatro combinaciones de audio (silencio, solo vela, solo música y ambas). Con ambas sonando, cambia de pista y ajusta cada volumen por separado. Comprueba que el otro canal continúa sin cortes y que guardar y recuperar un ambiente conserva la mezcla.

- Actualiza tools/check_oratory.py para probar la selección desde el catálogo en lugar de inyectar una novena. Comprueba en la app el acceso único desde Explorar, la ausencia de atajos, el retorno, favoritos, persistencia y recuperación de ambientes.
- Usa pruebas específicas y el bloqueo compartido de Gradle. Evita suites largas. Revisa con un crítico independiente las capturas en los tres idiomas y ambas orientaciones. Corrige los hallazgos.
- En Android físico valida una sesión completa de un minuto, modo libre, rotación, TalkBack, letra grande, movimiento reducido, bloqueo, consumo y el mecanismo oratory://awake si se conserva. Comprueba audio, narración, llamadas, auriculares, interrupciones y salida. Distingue pruebas realizadas y pendientes.
- Una vez listo, integra en CatholicGPT, compila y publica una versión actualizable desde la app conservando la firma, el paquete y los datos personales. Entrega SHA, capturas, pruebas, limitaciones, fuentes, licencias y enlace a la APK.

**Evidencia previa.** Codex validó compileDebugKotlin y la escena en Chromium para las fases 1 y 2. No acreditan el nuevo flujo ni una prueba física. Esta actualización del encargo es documental.
