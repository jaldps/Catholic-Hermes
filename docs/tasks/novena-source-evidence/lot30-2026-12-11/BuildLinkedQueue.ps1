param([switch]$Apply)
$ErrorActionPreference = 'Stop'
$folder = 'docs/tasks/novena-source-evidence/lot30-2026-12-11'
$matrixPath = 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
if ((Get-FileHash $matrixPath).Hash.ToLowerInvariant() -ne '6842523995fdb5294c49ef6ad0c16cdc1c813be087f6c623179f3956525ab586') { throw 'Unexpected matrix' }
$m = @(Import-Csv $matrixPath -Encoding UTF8)
$previous = @(Import-Csv "$folder/acciones-35.csv" -Encoding UTF8)
$linked = @($m | Where-Object estado_trabajo -eq 'enlace_completo_texto_local_abreviado')
if ($m.Count -ne 792 -or $previous.Count -ne 35 -or $linked.Count -ne 14) { throw 'Unexpected counts' }
$intercede = 'https://catholicnovenaapp.com/tos/ ; https://catholicnovenaapp.com/faqs/ (via de consulta, no permiso)'
$details = @{
    '025.json' = @('https://catholicnovenaapp.com/novenas/mary-queen-of-the-apostles-novena/','Intercede / Devoted Coders; identificación de autor original pendiente',$intercede,'Aclarar procedencia de los dos párrafos comunes ausentes; verificar identidad y cobertura de la edición por idioma. No atribuir la composición a los palotinos por su mera relación devocional.','Matriz; lote 18; términos y FAQ consultados 11-12-2026')
    '033.json' = @('https://www.sing-prayer.org/devotions-for-the-sacred-heart-of-jesus/prayers-and-devotions-in-honor-of-the-sacred-heart-of-jesus-and-the-immaculate-heart-of-mary-fr-francis-larkin ; https://www.sing-prayer.org/devotions-for-the-sacred-heart-of-jesus','National Enthronement Center (SS.CC.); CMJ Marian Publishers; editor de la compilación y derechos de traducción pendientes','necenter@sscc.org ; https://www.nationalenthronementcenter.com/contact ; https://www.cmjbooks.com/pages/contact-us','D4 distinto confirmado en el testigo Larkin. Solicitar identificación del impreso anterior, facsímil y alcance de derechos. No presentar otra recensión como edición completa del cuerpo local.','Matriz; testigo web sección 59; catálogos y contactos consultados 11-12-2026')
    '077.json' = @('https://catholicnovenaapp.com/es/novenas/novena-a-san-gabriel-arcangel/ ; https://diosnosemuda.com/texto-de-la-primera-oracion-a-san-gabriel-arcangel/','Intercede / Devoted Coders; sitio de Mons. Santagada (editor original por confirmar)',$intercede,'Identificar autorización para el segundo párrafo de la oración atribuido en el informe previo a Santagada. Lecturas de la edición extensa todavía no identificadas; no sustituir por Lasance.','NOVENA-PHASE2-REPORT.md; página de Santagada localizada pero no accesible al abrir en esta consulta')
    '104.json' = @('https://www.ewtn.com/es/oracion/novena-a-san-judas-tadeo','EWTN (testigo y vía de consulta), autor y edición original pendientes','viewer@ewtn.com ; https://www.ewtn.com/faqs','Verificar autorización y procedencia de nueve propias ES de esta familia. No sustituir por Ovando 1802 sin decisión editorial de familia.','Matriz y NOVENA-EDITORIAL-PERMISOS.md; FAQ EWTN consultada 11-12-2026')
    '122.json' = @('https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/','Basílica Minore del Santo Niño de Cebú (editor/testigo institucional)','bmsn.decebu@gmail.com ; bmsnmediacenter@gmail.com ; https://santoninodecebubasilica.org/contact-us/','Acreditar procedencia y permiso de nueve peticiones, continuación inicial y cierre omitidos. Confirmar reproducción EN y traducciones ES/PT, audio y offline; no confundir las traducciones importadas con futuras propias.','Matriz; G1 H4; contacto rector y medios confirmado 11-12-2026')
    '151.json' = @('https://catholicnovenaapp.com/es/novenas/novena-a-santa-cristina-la-admirable/','Intercede / Devoted Coders; autor de la súplica moderna pendiente',$intercede,'Acreditar origen y permiso de súplica ausente; no atribuirla al autor de la Vita medieval. Conservar contexto previo y distinguir el enlace ES de las traducciones instaladas.','Matriz; lote 18; términos y FAQ consultados 11-12-2026')
}
$added = @(foreach ($r in $linked) {
    if (!$details.ContainsKey($r.archivo)) { throw 'Unexpected linked row' }
    $d = $details[$r.archivo]
    [pscustomobject][ordered]@{archivo=$r.archivo;idioma=$r.idioma;sha256=$r.sha256_candidato;estado=$r.estado_trabajo;permiso=$r.permiso_documental_previo;testigos=$d[0];contacto_candidato_no_titular=$d[1];via_contacto=$d[2];accion=$d[3];evidencia=$d[4]}
})
$rows = @($previous + $added | Sort-Object archivo,idioma)
$seen = @{}
foreach ($r in $rows) {
    $key = $r.archivo + '/' + $r.idioma
    if ($seen.ContainsKey($key)) { throw "Duplicate $key" }; $seen[$key]=$true
    $mrow = @($m | Where-Object { $_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma })
    if ($mrow.Count -ne 1 -or $mrow[0].sha256_candidato -ne $r.sha256 -or $mrow[0].estado_trabajo -ne $r.estado -or $mrow[0].permiso_documental_previo -ne 'no_inspeccionado' -or $r.permiso -ne 'no_inspeccionado' -or $mrow[0].verificado_integral -ne 'no_certificado') { throw "Mismatch $key" }
}
if ($rows.Count -ne 49 -or @($rows | Group-Object archivo).Count -ne 22) { throw 'Unexpected combined count' }
foreach ($r in $previous) {
    $match = @($rows | Where-Object {$_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma})
    if ($match.Count -ne 1 -or ($r | ConvertTo-Json -Compress) -cne ($match[0] | ConvertTo-Json -Compress)) { throw 'Previous row not preserved' }
}
if ($Apply) {
    $out = "$folder/acciones-49.csv"
    if (Test-Path $out) { throw 'No overwrite' }
    $csv = ($rows | ConvertTo-Csv -NoTypeInformation) -join "`n"
    [IO.File]::WriteAllText((Join-Path (Get-Location).Path $out),$csv+"`n",(New-Object Text.UTF8Encoding($false)))
    $check = @(Import-Csv $out -Encoding UTF8)
    if ($check.Count -ne 49 -or (($check | ConvertTo-Csv -NoTypeInformation) -join "`n") -cne $csv) { throw 'Roundtrip mismatch' }
    Get-FileHash $out -Algorithm SHA256
}
Write-Host '35 prior rows preserved, 14 linked/abridged rows added, 49 unique combinations in 22 IDs. No permission or certification changed.'
