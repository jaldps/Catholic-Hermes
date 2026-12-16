# Lote 70 — encabezados residuales y destino de fuente 152 EN

Base 1e4fbc21da0508a959fd99db46d3de36510a6095; rama exclusiva ext/novena-restoration-r2.

## Cambios efectivos

- 261 encabezados literales en 135 jornadas-idioma, 15 pares: 009/010/011/096/204 ES, 059/070/182 ES/EN/PT y 118 PT. Se coteja la posición y texto exactos con el párrafo adyacente y se exige huella completa histórica del cuerpo. La rúbrica introductoria de 182 precede la letanía ya escrita. No se añade fórmula, cuenta, narración o exigencia; no se cambia ningún cuerpo ni orden. Reservas rituales/documentales de 010 y 096 intactas.
- 152 EN: nueve enlaces diarios corregidos de sección I a II del quinto mandamiento del Catecismo, donde consta 2288. [Referencia oficial](https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html). Las nueve notas, oraciones, meditaciones e intenciones permanecen intactas, igual que ES/PT. Procedencia p3 y tres filas de matriz actualizadas; se conserva la URL anterior como antecedente, sin acreditar permisos ni certificación. Fixture actualizado para el activo. CorrectReference.ps1 prueba reversión exacta del cambio y reconstruye referencia-evidence.
- Conciliación: 45 de 157 pares fuera del inventario tienen intervenciones específicas 68–70; de 123 lexical_scan_only históricos, 87 siguen sin esas intervenciones. No es declaración de examen manual exhaustivo.
- [Seguimiento documental](documentary-followup.md): nuevo testigo digital fechado de 161, y recotejo del folleto ya registrado de Knock para distinguir repeticiones escritas de rúbricas. No adopción de texto ni permiso nuevo.

## Verificación

Primera ejecución Gradle 97346: error de compilación por redeclaración de clase privada ReviewedHeadingRule en el mismo paquete; exit 1, cero XML, salida original conservada en compile-first.log.txt (SHA256 90dd1e567b9fcfc68d0f9459858b5cfd170abe63a2fff02e5f437bfac189c735). Se corrigió exclusivamente el nombre privado de clase del nuevo generador/código, Lot70ReviewedHeadingRule; el CSV permanece idéntico. Corrección de fuente: primera ejecución 60648 abortó sin escritura por forma anidada de colección de ConvertFrom-Json en PS5.1; corregida la asignación, 98645 exit 0, con las comprobaciones de reversión intactas.

Segundo intento 31363: assembleDebug y 29/29 métodos de 8 clases, 8 XML originales, 8 capturas y 16 marcadores; cero omitidos. Gradle exclusivamente Global\CatholicHermesGradle, --max-workers=1, pruebas explícitas. Se prueba guarda cerrada ante modificación de cualquier párrafo, otro ID/idioma, orden, narración literal, inexistencia de recitación añadida, destino EN y regresión PT del botón de fuente, ausencia de audio/completado por pulsarlo; encabezado 182 ES D1/PT D9 y siguiente párrafo no heading, audio por callback y regresión 69 horizontal. Las tres capturas nuevas fueron inspeccionadas: los encabezados se ven completos por encima del dock a 320dp/180%; el botón de Dimpna y el texto íntegro de su nota son visibles a 320dp/130%. No prueba audio audible, hardware o TalkBack real.

Desde raíz, PowerShell 5.1:

```powershell
$p='docs/tasks/novena-source-evidence/lot70-2026-12-12/VerifyLot70.ps1'
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path $p).Path,[Text.Encoding]::UTF8)))
```

Reconstruye referencia, encabezados y conciliación, conserva fallo inicial, compara XML, marcadores y capturas, encadena VerifyLot69 sin recompilar. Cobertura ritual sin cambio: 591/591 ordinarios (5319 jornadas), 18/20 especiales (1302; 550 reservadas), 609/611 (6621), 157 fuera (incluye 016 EN/PT contextual). Universo 768; 256 activos, 264 fixture, 792 matriz, 18+14 cola documental. Ocho protegidos y siete cambios ajenos preservados. No cierre de fases ni publicación.
