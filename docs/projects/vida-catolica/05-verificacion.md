# 5 · Contrato de entrega y validación por incremento

[Reparto y dependencias](README.md) · [Evidencia de partida](evidencia.md)

## V00

**Coordinador · antes de asignar una rama.**

1. Ejecutar `git fetch origin`. Comparar la base revisada `29b52a74275c428477543f776ff89f6338a6978d` con el SHA que se va a integrar, incluyendo trabajo abierto y cambios del dueño. Acordar los ficheros compartidos. No reabrir un encargo integrado solo porque aparezca en este plan.
2. Para cada ID, registrar **vigente**, **parcial**, **ya cubierto** o **requiere evidencia**. Anotar ruta y símbolo, reproducción mínima en la versión vigente, comportamiento esperado y cómo distinguirlo. Los riesgos descritos en M01, M02 y A04 necesitan caracterización antes de cambiar código.
3. Congelar como ejemplo el mismo día, idioma, tamaño y preferencias para cada comparación. Usar una cuenta local de prueba sin datos personales. Para un cambio de datos basta comparar entradas y salida del consumidor. Para interfaz hacen falta capturas reales de la compilación de prueba.
4. Definir un responsable por rama y un segundo lector para afirmaciones litúrgicas o de contenido. Reservar un crítico visual independiente para V01. Sin modificar ramas ajenas, versión, firma, `dist/`, canal de actualizaciones o estructura de navegación. Entregar a integración mediante commits acotados.

| Estado inicial sugerido | IDs | Primera evidencia solicitada |
|---|---|---|
| Diferencia directa entre datos y consumo | C01, C02, C03, A01, F01, F02 | Registro de entrada, salida antigua y expectativa con fuente |
| Riesgo de flujo o datos | M01, M02, A02, A04, F03 | Caso dirigido que revele el problema, incluidos controles donde funciona |
| Mejora sobre funciones disponibles | M03, A03 | Recorrido actual, pasos y punto donde la persona se pierde |
| Mantenimiento y pilotos | C04, A05, F04 | Fuente y resultado útil que no cubre hoy la app |

**Plantilla de seguimiento** · Una fila por ID en la rama del Coordinador.

| ID | Agente | Base | Rama | Dependencias aceptadas | Estado | Informe y SHA | Crítico | Decisión |
|---|---|---|---|---|---|---|---|---|
| V00 | Coordinación | por fijar | integración | — | pendiente | — | — | — |

## V01

**Aplicar a cada lote que se quiera integrar.** La siguiente matriz es una selección por riesgo. No obliga a compilar toda la aplicación repetidamente ni a ejecutar toda la batería.

| Recorrido | Prueba mínima observable | Qué bloquea la entrega |
|---|---|---|
| Hoy → agenda → detalle → Orar → reloj | Fecha desplazada y viernes ordinario/penitencial con reglas iguales. Sin conexión. | Fiesta local promovida, fecha distinta, precepto absoluto incorrecto o aviso desactualizado tras refrescar. |
| Misa → guía → salmo → guía → atrás | Una feria, domingo y Viernes Santo. Cambiar proveedor durante la petición. | Mezcla de lecturas incompatibles, salto oculto, formulario indebido o audio anterior. |
| Bienvenida → Padre Nuestro → volver | Entrar con perfil inicial y de retorno. Cambiar idioma. | Llega a una lista genérica, pierde el destino o vuelve a abrirlo solo. |
| Día de novena → reloj → mañana | Dos en curso, una rezada, otra terminada, otra prueba con respaldo antiguo. | Marca automática, aviso duplicado, pérdida de datos o texto privado visible. |
| Diario y examen | Giro, cierre, reinicio, recientes y copia elegida. | Borrador serializado, contenido privado en evidencia o alteración del flujo protegido de Confesión. |
| Estudio → pasaje → fuente → retorno | Dos pasajes, referencia discontinua y edición con otra numeración de salmos. | Cita incorrecta, traducción no acreditada, cambio de ID o progreso perdido. |
| Santos y santuarios | Mismo término en ambas búsquedas y lectura solo de subtítulos e iconos. | Atribución sin respaldo o promesa de concesión. |
| Sonido y naturalidad | En los cambios que afecten lectura, comprobar arranque, pausa, reanudación, V./R., segunda lectura y salida. | Palabras truncadas, voz duplicada, audio tras salir, cambio inesperado de hablante o calentamiento sin consentimiento. |

### Interfaz y acceso

- Cumplir [AGENTS.md](../../../AGENTS.md) y [CATHOLIC1.md](../../design/CATHOLIC1.md). Inicio, Orar, Leer, Mi camino y Explorar mantienen el orden actual y sus etiquetas localizadas de una línea. Una entrada por destino. Preservar personalización y compatibilidad de valores antiguos.
- Un encabezado del sistema actual, banner de 176 dp con estado incluido, superficies opacas, marino, oro y marfil. Texto marino en acción dorada. Mantener Plus Jakarta Sans, Inter y EB Garamond o la elección del lector. Color litúrgico únicamente donde lo prevé el diseño, sin teñir pantallas nuevas. Usar `AppComponents.kt` y `AppKit.kt`. No reducir letra ni objetivos táctiles para encajar más opciones.
- Comparar al menos una pantalla estrecha vertical y una horizontal compacta, día y noche, con los textos más largos de ES, EN y PT-BR. Revisar letra ampliada, foco visible, TalkBack, alto contraste, reducir movimiento, lectura bajo barras y orientación guardada. Incluir estados de espera, vacío y error relevantes. No exigir las mismas capturas a un cambio interno sin efecto visual.
- Enviar capturas de prueba al crítico de solo lectura previsto en AGENTS, señalar también defectos menores y repetir únicamente el caso que haya cambiado. No representar como captura real una maqueta ni usar datos del usuario. Las capturas sirven de evidencia técnica y no se convierten en recursos de la app.

### Datos, fidelidad y derechos

1. Registrar por afirmación nueva la obra, autor o autoridad, URL estable, apartado o pasaje, edición, idioma, fecha de consulta, alcance, vigencia, derecho de uso y responsable de la revisión. Anotar si es texto literal, explicación catequética, tradición, norma vigente o preferencia del usuario. Comprobar que un enlace funciona **y** que sustenta esa frase.
2. Seguir las [reglas editoriales](../../content/EDITORIAL-RULES-1.8.md). No componer plegarias, traducciones oficiales, promesas o citas de santos. Verificar obra y traducción concreta. Un original antiguo no libera una edición moderna. No redistribuir el texto de un sitio solo porque su consulta sea gratuita. Si falta una fuente, conservar la referencia comprobable u omitir la ampliación.
3. **Mapas e imágenes**. Este plan no necesita recursos nuevos. Si se propone alguno en el futuro, solo dominio público demostrado o CC0 verificable por archivo y por procedencia. No generar, recrear ni completar imágenes o mapas. Registrar URL original, titular, prueba de licencia, territorio, versión, cambios permitidos, atribución y uso offline. Si hay duda, excluirlo. No confundir los datos de OpenStreetMap bajo ODbL con una licencia libre de restricciones de las teselas de un proveedor. No importar mapas, capturas o fotografías del buscador. Mantener los enlaces externos y las fotos privadas del usuario en su ámbito.
4. No incluir texto de confesión, intención, ubicación, salud o diario en telemetría, notificaciones públicas, informes, cachés de voz compartidas o capturas. Mantener compatibles los respaldos y verificar restauración en un entorno de prueba antes de proponer cambios de persistencia.

### Comandos para los agentes que implementen

En el entorno Android preparado, seguir la versión vigente de AGENTS. Ejemplo para una tarea que toque el calendario, sustituyendo las clases por las de su ficha.

```sh
source /workspace/.cloud-setup/env.sh
flock /tmp/gradle.lock gradle --no-daemon --max-workers=4 --no-configuration-cache :app:compileDebugKotlin
flock /tmp/gradle.lock gradle --no-daemon --max-workers=4 --no-configuration-cache :app:testDebugUnitTest --tests com.example.LiturgicalCalendarTest --tests com.example.CalendarRulesJourneyTest
git diff --check
```

Nunca invocar la batería amplia. Capturar únicamente pantallas afectadas con el sistema del repositorio. El resultado de una compilación no acredita un dispositivo físico ni una escucha humana. Las pruebas de red ordinarias deben usar respuestas locales autorizadas. Separar verificaciones en vivo y anotar fecha, idioma y proveedor.

### Fluidez y oración

Reutilizar [la validación previa de rendimiento](../rendimiento/ESTADO.md). Si se toca una ruta de audio o carga, comparar en el mismo teléfono, edición, idioma, voz y pasaje antes y después. Registrar primera reproducción en frío, segunda reproducción, tiempo hasta primera palabra, transición entre fragmentos, consumo si está disponible y pausas percibidas. Separar voz Android y Piper descargada. Comprobar que abrir Inicio o Calendario no dispara descargas, generación de audio ni carga de todos los pasajes.

En una prueba de convivencia, iniciar Mi oratorio, modificar de forma independiente música y sonido de vela, salir y escuchar una oración. Verificar parada y retorno sin solapamientos. Usar `OratoryMediaTest`, `PreparingVoiceQuietTest` o `VoiceEngineLifecycleTest` solo si corresponde. Si no hay dispositivo o escucha, consignar «pendiente» sin estimar cifras. Nunca canjear naturalidad por rapidez de generación.

### Informe y reversión

Cada responsable entrega `docs/projects/vida-catolica/informes/<ID>.md` en su rama, con este esquema.

```text
ID, responsable, base, rama y SHA del código
Hallazgo vigente y reproducción antes del cambio
Rutas y decisiones, qué se conserva y qué se descarta
Fuentes exactas, derechos, idiomas y cuestiones pendientes
Pruebas ejecutadas, resultados, omitidas y motivo
Capturas comparables y dictamen independiente si corresponde
Impacto en offline, accesibilidad, datos, voz y navegación
Reversión, dependencias y riesgo residual para el Coordinador
```

Mantener datos, UI y pruebas en cambios revisables. Ante una regresión, retirar primero el consumidor nuevo, conservar los datos y volver a la ruta probada. No borrar preferencias o progreso para solucionar una incompatibilidad. El Coordinador decide la integración de cada lote y registra las limitaciones que sobrevivan. Ninguna tarea de este plan autoriza publicar una APK.
