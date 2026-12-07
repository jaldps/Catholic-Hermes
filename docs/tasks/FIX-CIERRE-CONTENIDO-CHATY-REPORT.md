# Cierre de contenido PT y mecánico · Chaty en sustitución de Hermes

Jose autorizó completar los pendientes y aplicar las recomendaciones del crítico independiente para preparar Catholic1 2.6.2. Rama de trabajo `ext/fix-cierre-contenido-chaty`, base `8ca67b2d`. No es una entrega aprobada todavía. La prueba en teléfono queda a cargo de Jose después de publicar.

## Checkpoint

- Atocha: erratas auditadas de transcripción en los 18 campos ES; ajustes EN/PT L1–L4; nota de procedencia y L5–L6; hash de cuerpo regenerado con los bytes LF del repositorio. Se conservan IDs, número de días y estructura. No se añaden oraciones inventadas.
- Avisos: nueve cadenas PT-BR auditadas, sin cambiar el calendario ni las acciones.
- Confesión: cuatro correcciones idiomáticas PT-BR (partilho en dos ubicaciones), sin alterar doctrina ni IDs.
- Terço da Divina Misericórdia: unificación de las cadenas de recordatorios, Hábitos, Inicio y catálogo de oraciones. Al combinar con cierre interfaz se conservará la preferencia de 12/24h y los textos sin horas rígidas.
- Pendientes: revisión de nombres de las demás coronillas, 211 descripciones PT del índice, comprobación y entrega de fuente de Atocha, pruebas dirigidas y crítico independiente de esta rama.

## Investigación de fuente de Atocha

Búsquedas realizadas: «hermosísimo Niño de Atocha» + «Jaculatoria» + Plateros; «Calixto Aguirre» + novena + biblioteca digital/libros/archivo. La transcripción [Miles Christi, marzo de 2022](https://wwwmileschristi.blogspot.com/2022/03/novena-al-santo-nino-de-atocha.html) reproduce el comienzo del acto de contrición y la rúbrica de la versión actual; presenta jaculatorias y oraciones distintas por día y atribuye la composición a Calixto Aguirre en 1841. La coincidencia de erratas como «conñado» y «miestra» sugiere una misma familia textual. Hay otra [transcripción digital de enero de 2024](https://laverdadcatolica9.wordpress.com/2024/01/11/novena-al-santo-nino-de-atocha/) que también atribuye la novena a Aguirre y contiene oraciones diarias. Esas páginas son fuentes secundarias, no prueba de la edición impresa exacta.

Se encontró asimismo el facsímil [Interesante novena, Biblioteca de El Colegio de San Luis](https://biblio.colsan.edu.mx/coleccion_VAyP/col_vayp/z_lib_fc/i_novena.pdf), con variantes en las jaculatorias y oraciones (por ejemplo, el comienzo de la oración del segundo día es distinto). El visor textual permitió leer parte del facsímil, pero no se pudo recuperar la imagen de las páginas. No se ha cotejado una edición impresa idéntica ni elegido entre las variantes. No se incorpora texto de estas páginas ni se inventan las partes ausentes; se mantiene la nota de la fuente disponible en la app. Falta resolver la fuente de las partes diarias antes de afirmar que la novena está completa.

## Validación

Pendiente de ejecución de los tests de contenido y compilación. `git diff --check` y lectura de JSON mediante PowerShell; no se afirma prueba de Android ni validación por los scripts Python en esta ronda (Python no instalado en el host).
