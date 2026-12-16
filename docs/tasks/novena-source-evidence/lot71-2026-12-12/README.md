# Lote 71 — respuestas escritas

Base cfd198c62f0a60b70660cfbc862b1dc84a451f18; rama ext/novena-restoration-r2.

## Implementación y alcance
029 Knock, 161 Genoveva, 182 Goretti y 223 Corpus Christi, ES/EN/PT: 108 jornadas-idioma, 3159 fragmentos de respuesta. Guarda por ID, idioma, huella completa del cuerpo y rangos exactos. Los rangos se aplican solamente si el texto mostrado coincide literalmente, sin alterar caracteres ni crear recitaciones. En 182 EN se mantienen dos respuestas dentro de un párrafo y los agrupamientos originales. Ningún activo, procedencia, fixture, matriz, contador, narración, intención o estado de progreso cambia.

## Validación
Primer intento 35033: assembleDebug, 35/36 métodos, 11 XML originales; un fallo UI horizontal de Corpus Christi: la prueba buscaba el botón de escucha de la cabecera desplazable como si fuese dock fijo. Se conserva el XML original SHA256 d445f036fd8d6d82bd2219fc0c782e1654433e89b4dcecc25311a8df4ea7dfe9. Se corrige exclusivamente la prueba, comprobando métricas horizontales, visibilidad dentro del lector y desplazamiento real hasta el botón. Segundo intento 64090: assembleDebug actualizado y 3/3 métodos de la clase UI, exit 0. 36 métodos distintos aprobados, 11 clases, 12 XML, 14 capturas, 12 marcadores. Gradle bajo Global\CatholicHermesGradle y --max-workers=1, sin suite general.

Capturas inspeccionadas de ambos intentos: Knock EN/PT 320dp/180% oscuro, Goretti EN 320dp/130% claro y Corpus Christi ES horizontal 640x400dp/130% oscuro. La respuesta y el versículo permanecen distintos, y las respuestas de Goretti no se separan artificialmente. Los callbacks y la semántica simulada no prueban audio audible, TalkBack real ni hardware.

## Reproducción
Desde la raíz, PowerShell 5.1:
```powershell
$p='docs/tasks/novena-source-evidence/lot71-2026-12-12/VerifyLot71.ps1'
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path $p).Path,[Text.Encoding]::UTF8)))
```
El verificador reconstruye rangos, huellas históricas, conciliación y evidencia original, incluidas identidades del fallo y de las pruebas; encadena VerifyLot70 sin recompilar. Para repetir una prueba justificada usar RunTargetedTests.ps1 con nuevo nombre de intento.

## Cobertura
591/591 pares ordinarios (5319 jornadas), 18/20 especiales (1302 acreditadas, 550 reservadas), 609/611 rituales (6621 jornadas), 157 fuera (incluye 016 EN/PT contextual), universo 768. 51 de los 157 pares con seguimiento específico posterior; 82 de los 123 lexical_scan_only sin esas intervenciones. No equivale a auditoría exhaustiva. 256 activos, 264 fixture, 792 matriz; 18+14 reservas documentales intactas. Véase [seguimiento documental](documentary-followup.md). Ninguna nueva autorización, certificación o publicación.
