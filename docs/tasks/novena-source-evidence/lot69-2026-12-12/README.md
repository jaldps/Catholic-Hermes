# Lote 69 — contexto sanitario y encabezados escritos (12-XII-2026)

Base b2d5dd1a2e9e361e8bf72fca6475e043841e9687, rama ext/novena-restoration-r2. No se modifica ningún cuerpo de oración, meditación o intención ni se concede permiso o certificación.

## Cambios efectivos

- 152 ES/EN/PT, nueve días: nota previa sobre petición de paciencia y curación, dignidad, atención médica/psicológica y ayuda de emergencia. 242 ES/EN/PT, nueve días: nota previa sobre deseo de concebir sin garantía, dignidad, ausencia de culpa y asistencia legítima. Se conservan notas generales y cuerpos. 54 notas, 81 loci exactos; reversión semántica de activos, procedencia y matriz. 6 filas de matriz y dos hashes de fixture actualizados.
- 018,091,161,193,242,255 ES/EN/PT y 243 ES: 459 encabezados escritos en 171 jornadas-idioma (19 pares), con guarda de ID, idioma y huella de cuerpo completo; peso seminegrita y semántica Heading. No inserta ni repite texto, no crea recitaciones, no altera orden, narración ni cuentas. Variantes diarias 193/255 y familia 243 EN/PT preservadas.
- [Conciliación residual](residual-followup.csv): 157 pares fuera; 30 con evidencia específica de 68/69, 102 de los 123 lexical_scan_only sin esas intervenciones posteriores. No equivale a revisión manual exhaustiva. [Seguimiento documental](documentary-followup.md): nuevas reproducciones dependientes del proveedor de 025/151/176/178; cero restituciones y permisos nuevos.
- Revisión de enlaces oficiales: páginas ES/PT de salud y ES/EN/PT de fecundidad accesibles y correspondientes a los artículos citados; las páginas de unción contienen 1508–1509. Detectado que el enlace EN de 152 dirige a la sección I (2259–2283), no a 2288, que se encuentra en [la sección II](https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html). Es una desviación de destino documental, no de cuerpo o nota; se conserva esta evidencia del primer estado y se requiere corrección explícita sucesora. El texto y las demás referencias se conservan.

## Pruebas

Primera batería: assembleDebug y 41/41 métodos en 15 clases, 25 marcadores. Sesión de continuación 53877: regresión landscape, 3/3 métodos de NovenaLot69UiTest, dos repetidos y uno nuevo; 42 métodos distintos, 16 XML originales, 25 capturas acumuladas por intento, sin fallos/omitidos. Todas las ejecuciones Gradle bajo Global\CatholicHermesGradle y --max-workers=1, sin suite general. La prueba horizontal confirma métricas de ventana, semántica literal de First Song. D1 EN y Nono Canto. D9 PT, cambio día/idioma, sigla R/ preservada sin heading y sin completar día.

Inspección visual: lot69-fertility-pt-heading.png contiene encabezado completo a 320dp/180%, por encima del dock; lot69-dymphna-en-context.png contiene el texto íntegro de nota (botón fuente parcialmente fuera del área visible); lot69-fertility-pt-context.png muestra comienzo de nota, no su totalidad, por longitud y escala. Ambas capturas horizontales contienen el encabezado esperado a 640×400dp/130%. Los callbacks no prueban reproducción audible y la semántica simulada no prueba TalkBack o hardware. No se modifican dock ni arte compartido.

## Reproducción

Desde la raíz, PowerShell 5.1, UTF-8:

```powershell
$p='docs/tasks/novena-source-evidence/lot69-2026-12-12/VerifyLot69.ps1'
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path $p).Path,[Text.Encoding]::UTF8)))
```

El verificador reconstruye las notas, encabezados y conciliación, examina XML/capturas originales y marcadores, exige la prueba horizontal y encadena VerifyLot68.ps1 sin recompilar. Las transiciones históricas están acotadas a huellas exactas y blobs originales (152/242 sin LF final). Conservar CSV y XML históricos. Para nueva ejecución dirigida usar nombre de intento distinto en RunTargetedTests.ps1.

## Invariantes

591/591 ordinarios (5319 jornadas), 18/20 especiales (1302; 550 reservadas), 609/611 pares rituales (6621 jornadas), 157 fuera del inventario, incluido 016 EN/PT. Universo 768 +24 excluidos, 256 activos, fixture 264, matriz 792. Cola 18+14 sin cambio. Ninguna nueva cobertura ritual por encabezados o notas. Las seis fases siguen abiertas; crítica, decisiones, validación física, integración y publicación pendientes.
