# Vida católica · encargos de cierre

[Tablero del coordinador](https://github.com/jaldps/Catholic-Hermes/blob/ext/vida-v00/docs/projects/vida-catolica/seguimiento.md) · [Lotes 1 a 6](informes/V01.md) · [Contrato](05-verificacion.md)

## Cómo encargar una tarea

> Trabaja en la tarea X de docs/projects/vida-catolica/CIERRE.md en origin/ext/vida-plan-cierre. Lee la ficha y el informe anterior. Comprueba primero los avances remotos y respeta la base, dependencias y límites de tu fila. Entrega cambios, pruebas dirigidas e informe en tu rama. No integres ni publiques.

Sustituir X por un ID de la tabla. Cada fila tiene un único responsable. La rama de documentación solo contiene el plan. Para el código partir de la base indicada y usar la rama de entrega de la tabla. Si existe, continuar allí después de revisar su historial. Antes de empezar y de entregar, consultar el tablero y comparar con la última integración.

```bash
git fetch origin '+refs/heads/ext/vida*:refs/remotes/origin/ext/vida*'
git show origin/ext/vida-v00:docs/projects/vida-catolica/seguimiento.md
git log --oneline 11621c93..origin/ext/vida-catolica
```

Si el coordinador ya cubrió una parte, comprobarla y enlazar su SHA en el informe. Si tocó el mismo código, incorporar primero la base aceptada y resolver solo la diferencia. Si todo está cubierto, informar del SHA sin duplicar el cambio. Nadie edita el tablero salvo el coordinador.

## Distribución

La base B es el lote 6 de `ext/vida-catolica`, `11621c93153da41d0b7e6f1ec14933f75c83f7ac`. M03 es la [entrega de la guía](https://github.com/jaldps/Catholic-Hermes/blob/4ba234d5/docs/projects/vida-catolica/informes/M03.md) sobre B. La base inicial de las tareas de Codex es M03 para conservar los cambios del lector. Para integrar, aceptar M03 primero o trasladar exclusivamente los commits posteriores a `4ba234d5` a la base que contenga la guía revisada.

| ID | Responsable | Inicio | Rama |
|---|---|---|---|
| G01 · M01 y A03 | Codex | M03 entregado | ext/vida-evangelio |
| S01 · F03 | Codex | Después de G01, por orden del dueño. Rama independiente desde M03 | ext/vida-santos-rezar |
| C04V · Contraste real de 2027 | Codex | Entregada desde B | ext/vida-contraste |
| F02T · Revisión de 15 lecciones | Codex | Entregada desde B | ext/vida-lecciones |
| A05C · Coronilla | Codex | Entregada desde B | ext/vida-coronilla |
| F04V · Evidencia visual | Codex | Entregada desde B | ext/vida-capturas |
| V02 · Cierre | Coordinador | Puede revisar M03 y cada entrega desde ahora. Validación conjunta tras integrarlas | ext/vida-catolica |

## Fichas y límites

### G01 · Evangelio desde Orar

Partir de [M01](informes/M01.md) y [A03](informes/A03.md). Reservar la selección de fuentes en data/news, el lector BibleScreen, la sección del Evangelio de PrayerGuides y sus pruebas. Consultar solo al entrar en esa oración, compartir la resolución con Misa y respetar clave completa, caché y preferencia. Sin entrada ferial, contrastar fecha, idioma y citas inequívocas de ambas fuentes. Identificar el acuerdo como tal, sin darle autoridad sobre el calendario general. Con discrepancias, traslado, variantes, origen insuficiente o fallo conservar la prudencia y Jn 15,9–12. No cambiar el pasaje que ya se está rezando. Probar arranque en frío, regreso, cambio de clave, respuesta tardía, idiomas, sin red, domingos y Triduo. Conservar Palabra del Papa, saltos y navegación de M03.

### S01 · Rezar desde Santos

Completar solo el paso 4 de [F03](informes/F03.md). Reservar Santos y la conexión de navegación a la oración existente. Usar las correspondencias acreditadas de C02 por ID. Sin buscar por nombre, sin crear oraciones ni asociar por patronazgo. Mostrar la acción solo si el destino abre contenido real. Comprobar santa Rita, san Judas, una ficha sin vínculo, volver a la misma ficha, segunda apertura, giro, ES/EN/PT y accesibilidad. Conservar filtros, búsqueda, favoritos y progreso.

### C04V · Contraste real

Leer [C04](informes/C04.md). Reservar tools/litcal-contrast y el informe. Usar los dos comandos del apartado Uso con 2027 y el calendario general. Contrastar la configuración predeterminada y aislar los traslados. Registrar URL, versión, fecha, configuración, estado HTTP, decisiones sobre correspondencias y discrepancias con fuentes primarias. Revisar en particular María Magdalena. Verificar las propuestas de mapa una a una. Nada de JSON de terceros en el repo, llamadas desde la app, calendarios locales ni ediciones automáticas del motor. Si el acceso falla entregar el diagnóstico reproducible y dejar el contraste abierto. Un caso simulado no verifica LitCal.

### F02T · Lecciones

Leer [F02](informes/F02.md) y el lote 2 de V01. Reservar solo ScriptureStudyData.kt, sus pruebas específicas y el informe. Matriz de 15 filas por tres idiomas con fuente, párrafo, cita literal o paráfrasis, referencia bíblica, destino y corrección. Contrastar en particular CIC 733 frente a 1820, cizaña, 1 Co 13 y «presbyters». Unificar abreviaturas conforme a las reglas editoriales vigentes, sin convertir paráfrasis en citas. Mantener IDs y progreso. Verificar que cada vínculo sigue abriendo el pasaje correcto. Dejar las dudas y la lectura humana de teología y PT-BR para revisión explícita. No reorganizar el repositorio ni el buscador.

### A05C · Preparación de la Coronilla

Leer [A05](informes/A05.md) y el lote 6 de V01. Reservar la tarjeta y los tests de la invitación de la Misericordia. Verificar en fuente de las hermanas y en edición identificada del Diario los números 796 y 1209 antes de proponer la distinción en ES/EN/PT. Separar novena de la Coronilla y textos de la novena a la Misericordia. No generalizar una promesa personal. Jose aprobó la mención y pidió además «Rezar ambas». Se incluye la conexión del lector con la guía en MainApp. Sin recordatorios duplicados, sin activar nada por defecto ni modificar permisos, planificador o ajustes de privacidad. Probar Viernes Santo y límites del período en dos años. Entregar capturas de la tarjeta final de A05 y las pruebas MercyNovenaInvitationTest y MercyNovenaInvitationUiTest.

### F04V · Comprobación visual independiente

Leer [F04](informes/F04.md). Solo pruebas nuevas de captura e informe, sin tocar PrayerGuides ni ReadingPlansScreen. Capturar las líneas de Horas y de planes en ambos estados de lectura, destino disponible y sin red. Revisar vuelta, tipografía ampliada, modo noche, ancho estrecho y horizontal. Incluir ES, EN y PT-BR. Repetir el caso intermitente de ReadingPlansUiTest y distinguir reproducción de sospecha. Documentar anomalías con medidas, sin subir tiempos de espera para esconder fallos. A05C entrega sus propias capturas.

## Entrega e integración

- Cada agente deja `docs/projects/vida-catolica/informes/<ID>.md` y, si corresponde, imágenes en carpeta del ID y una lista nueva `ci/pruebas/<id>.txt`. Indicar base, SHA de código, fuentes, rutas, pasos, pruebas ejecutadas, límites y reversión. Seguir AGENTS.md, pruebas acotadas con el bloqueo compartido y sin tocar versión, firma, dist o publicación. No atribuir una revisión humana o una prueba en teléfono a una simulación.
- V02 comprueba en GitHub las ejecuciones por SHA, revisa con crítico independiente y acepta cada rama por separado. Orden recomendado para los archivos comunes M03 → G01 → S01. C04V, F02T, A05C y F04V pueden incorporarse en cualquier orden al aprobarse. Si C04V documenta un defecto real, abrir corrección específica del motor con prueba y repetir G01 para esas fechas.
- En la unión verificar Inicio → Evangelio, Orar en frío, Misa → guía → salmo → guía, Santos → Rezar → Atrás, recordatorios y enlaces de formación. Revisar capturas, TalkBack y prueba de Jose en teléfono. Registrar decisiones editoriales y pendientes sin ocultar pruebas intermitentes. Publicación únicamente cuando el propietario lo indique.

## Entregas de Codex y orden de revisión

M03 pasó [Vida check](https://github.com/jaldps/Catholic-Hermes/actions/runs/50812602745). G01 y S01 están entregadas para revisión. Evitar asignarlas a un segundo autor. Si ya se aceptó M03, revisar estas dos comparaciones que excluyen sus cambios.

| ID | Diferencia desde M03 | Informe | Validación remota |
|---|---|---|---|
| G01 | [Cambios](https://github.com/jaldps/Catholic-Hermes/compare/4ba234d5...26b72dec) | [Evangelio · 63 pruebas locales](https://github.com/jaldps/Catholic-Hermes/blob/26b72dec/docs/projects/vida-catolica/informes/G01.md) | [Vida check](https://github.com/jaldps/Catholic-Hermes/actions/runs/50817064960) |
| S01 | [Cambios](https://github.com/jaldps/Catholic-Hermes/compare/4ba234d5...6c87f4f9) | [Santos · 19 pruebas locales](https://github.com/jaldps/Catholic-Hermes/blob/6c87f4f9/docs/projects/vida-catolica/informes/S01.md) | [Vida check](https://github.com/jaldps/Catholic-Hermes/actions/workflows/vida-check.yml?query=branch%3Aext%2Fvida-santos-rezar) |

Las dos entregas comparten la base y no cambian los mismos archivos. S01 utiliza la pila de navegación ya existente, sin cambios en PrayerGuides ni en el lector de Misa.

## Segundo corte de Codex

- [C04V · calendario 2027](https://github.com/jaldps/Catholic-Hermes/blob/aba54350/docs/projects/vida-catolica/informes/C04V.md). Herramienta y dos contrastes reales, 21 pruebas. No activar las parejas candidatas sin revisión humana. Conservar el grado de fiesta de María Magdalena.
- [F04V · Horas y planes](https://github.com/jaldps/Catholic-Hermes/blob/be6fd8c8/docs/projects/vida-catolica/informes/F04V.md). 17 pruebas locales, cinco repetidas, diez capturas. V02 debe revisar la visibilidad inicial de «Marcar como leído» y los enlaces brasileños en dispositivo.
- G01 y S01 pasaron las validaciones de GitHub indicadas en la tabla. El coordinador conserva la revisión e integración de las cuatro entregas. No reasignar C04V ni F04V.

## Tercer corte de Codex

Ambos candidatos parten de 11621c93 y se revisan por separado. No reasignar. Quedan pendientes la comprobación de CI por SHA y las decisiones de V02.

- [F02T · matriz y fuentes](https://github.com/jaldps/Catholic-Hermes/blob/45dedfb8/docs/projects/vida-catolica/informes/F02T.md) · código f40d5a7b · 32 pruebas locales · [Vida check](https://github.com/jaldps/Catholic-Hermes/actions/runs/50907958457). Solicitar segunda lectura teológica y PT-BR.
- [A05C · fuentes y capturas](https://github.com/jaldps/Catholic-Hermes/blob/5764bfc0/docs/projects/vida-catolica/informes/A05C.md) · código 6367ad04 y 1a7699dc · 22 pruebas locales · [Vida check](https://github.com/jaldps/Catholic-Hermes/actions/runs/50915931156). Jose aprobó ambas opciones. La ampliación «Rezar ambas» conserva la jornada al volver de la Coronilla. Mantener las conexiones de G01 y S01 al integrar MainApp. Revisar visualmente y comprobar el retorno de ambas guías en dispositivo.
