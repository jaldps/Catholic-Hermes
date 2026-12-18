# Informe de [ID] · [título]

Copiar en `docs/projects/rendimiento/informes/ID.md` de la rama individual. Completar los campos aplicables. Escribir «pendiente» con motivo cuando falte evidencia. No sustituir valores desconocidos por ceros.

## Identidad

- Responsable, rama y fecha
- SHA de referencia, dependencias y SHA del código ensayado
- Hipótesis, señal que la confirma o descarta y alcance
- Archivos modificados y decisiones deliberadamente aplazadas
- Condiciones de prueba, perfil de compilación, dispositivo y versiones

## Evidencia

| Caso y condición | N | Antes P50 / P95 | Después P50 / P95 | Máximo y unidad | Errores | Evidencia |
|---|---:|---|---|---|---|---|
| Primer uso | | | | | | |
| Motor frío | | | | | | |
| Motor activo | | | | | | |
| Acierto en caché | | | | | | |
| Pausa entre voces | | | | | | |
| Recorrido de UI o memoria | | | | | | |

Añadir filas por idioma y dispositivo. Para voz, consignar tiempo bruto y adicional, inferencias, cargas, aciertos, cambios de motor y memoria. Para UI, fotogramas tardíos, PSS y tiempo a interacción. Para compilación, variante, ABI, tamaño y verificación de identidad. Adjuntar solo evidencia depurada de datos personales.

## Escucha y comportamiento

| Idioma, caso y salida | Voz V/R y velocidad | Claridad y pronunciación A/B | Ritmo y naturalidad A/B | Defecto, posición y reproducción | Veredicto |
|---|---|---|---|---|---|
| ES | | | | | |
| EN | | | | | |
| PT | | | | | |

- Pruebas y comandos exactos, aprobadas/fallidas/omitidas y motivo
- Capturas o trazas vinculadas al SHA y limitaciones
- Recuperación, privacidad, progreso, datos y opciones comprobadas
- Riesgos abiertos y cómo desactivar o revertir el cambio sin borrar datos
- Recomendación, requisitos para el siguiente agente y dictamen independiente

Al entregar, comunicar el SHA del commit del informe por separado del SHA medido. No incluir credenciales, textos privados, binarios de distribución ni volcados de memoria.
