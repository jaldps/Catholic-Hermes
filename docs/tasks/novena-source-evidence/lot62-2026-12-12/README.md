# Lote 62 — fórmulas fragmentadas y cláusula facultativa (2026-12-12)

Base exacta 0c00276c525202d7fc5c7c29512bcd1f20917a58. No se modifica ningún activo devocional ni procedencia.

## Alcance

13 combinaciones ordinarias nuevas, 117 jornadas. F=Padrenuestro, H=Avemaría, G=Gloria; índices base cero. Se conserva la redacción de cada idioma, incluso variantes de las fórmulas comunes.

| Archivo | Lenguas | Regla |
| --- | --- | --- |
| 013 | ES | FHG fragmentadas p22–42, extremos 31,39,42; ancla 21. |
| 041 | ES/EN/PT | Cuatro H independientes en p4,7,11,13, más FHG desde p16; extremos ES 25,33,36 y EN/PT 16,17,18. |
| 063 | ES | FHG escrito con desplazamiento por día: extremos size-6..size-4. |
| 072 | ES | F, H, G escritos e independientes en p24,26,34; conclusión p27–32 intacta. |
| 078 | ES | FHG fragmentadas p9–29, extremos 18,26,29. |
| 088 | ES | FHG escrito p7–9, ancla 6. |
| 103 | ES/EN/PT | Tres oraciones abreviadas en p8; se conserva íntegra la última línea facultativa de la Coronilla, sin convertirla en cuarto paso ni expandirla. |
| 125 | ES | FHG fragmentadas p6–26, extremos 15,23,26. |
| 133 | ES | FHG fragmentadas p7–27, extremos 16,24,27. |

Diez guardas de fórmulas escritas, tres expansiones de abreviaturas inequívocas; SHA-256 íntegro de párrafos normalizados, ID e idioma. Los controles de fórmulas escritas aparecen al final, no en cada verso; narración intacta salvo tres abreviaturas de 103. Meditaciones, jornadas, intenciones y estados de permisos intactos. No se hace equivaler un control de lectura a restitución documental.

## Evidencia reproducible

- GenerateLot62.ps1 reconstruye CSV, spans y fuente exacta; sin -Write solo verifica. Fuente SHA-256 0581a8f66cd6ff197b6bcdf842b293794626115d94c56dbdd3c36a1876aebb6e; CSV 8e0d190fa2a412c8b411fde080cf3267dab4970682df7fe5d510ef1780fcfb7e; spans 78e4cbf170539560e3ffe9c7c98c64cb4eab660f47eb84173dd15455947c6bed.
- Primera ejecución 78800 bajo Global\CatholicHermesGradle: assembleDebug ejecutado; 61/63 métodos aprobados, 13 XML. Dos fallos de expectativas: el Padrenuestro local fragmentado dice «en tentación» (no «en la tentación»); prueba histórica de Expedito ES esperaba vacío, ahora tiene tres controles escritos independientes. Se corrigen solo expectativas, manteniendo aserciones de texto completo, orden, guardas, restauración y rechazo de alteraciones. XML de fallo preservados.
- Reintento 87127 focalizado: exit 0, 10/10 métodos, dos XML, 13 marcadores. Consolidado 63/63 métodos distintos de 13 clases, 15 XML, sin fallos finales ni omisiones.
- Capturas 320dp/130%, inspeccionadas: Remedio ES control tras Amén de H, 2/3, dock sin solapamiento (98200 bytes, a5252bb31d9a3d37a3d65530089e03ea9e0adb6049ab279f50b1409551ae1aa2); Juan Pablo II EN texto facultativo visible y contador completo 3/3 (111803 bytes, cfafa7b483bfdf1fdeb7a457d293d8bae7f1b7ea9803212315bf88e12cfa49f0). No es validación física.
- VerifyLot62.ps1 -Apply -Runs first,retry, sesión 72706 exit 0: verifica cadena acumulada, 580/582 ordinarias, 18/18 especiales (1302 jornadas), sin pares duplicados; 256 activos no excluidos, 264 fixture, 792 matriz, cola 18+14, ocho protegidos y siete cambios ajenos. Inventario SHA-256 8e614d539db72d67891544870ea84da6baa66115515e1d8e5cc0f4440a78b81e.

Los denominadores son inventarios acotados de rúbricas, no la certificación del catálogo ni el cierre de las fases. Se conservan las reservas anteriores, la revisión independiente, la validación física y las autorizaciones de publicación pendientes.
