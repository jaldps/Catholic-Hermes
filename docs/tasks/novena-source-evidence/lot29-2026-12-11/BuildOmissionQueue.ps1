param([switch]$Apply)
$ErrorActionPreference = 'Stop'
# Run from repository root, using UTF-8 when loading this script in PowerShell 5.1.
$matrixPath = 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$expectedHash = 'a6a746f4f275d9ecc6f32279fd9d7e766eee4b1bf1a5931f8cca58b69c610c89'
if ((Get-FileHash $matrixPath -Algorithm SHA256).Hash.ToLowerInvariant() -ne $expectedHash) { throw 'Unexpected matrix snapshot' }
$old = @(Import-Csv 'docs/tasks/novena-source-evidence/omissions-coordinator-2026-12-11/acciones-32.csv' -Encoding UTF8)
$matrix = @(Import-Csv $matrixPath -Encoding UTF8 | Where-Object estado_trabajo -eq 'omision_documentada_pendiente_fuente_reutilizable')
if ($old.Count -ne 32 -or $matrix.Count -ne 35) { throw 'Unexpected counts' }
$existing = @{}
foreach ($r in $old) {
    $key = $r.archivo + '/' + $r.idioma
    if ($existing.ContainsKey($key)) { throw "Duplicate old row: $key" }
    $existing[$key] = $r
}
$new = @{
    '096.json/es' = @(
        'https://www.ewtn.com/es/oracion/novena-a-san-juan-bosco ; https://www.salesianos.org.py/2017/01/iniciamos-la-novena-san-juan-bosco.html',
        'Salesianos Paraguay; EWTN (testigos)',
        'https://salesianos.org.py/presencias/casa-inspectorial/ ; https://www.sdb.org/en/Departments/Communication/Team ; https://www.ewtn.com/es/faqs',
        'Identificar edición y autoría de nueve propias ausentes, no confundir con forma corta EN/PT ni resolver la rúbrica ambigua. Acreditar permisos aplicables.'
    )
    '132.json/pt' = @(
        'https://www.paroquiasaosebastiao.org.br/site/novena-de-sao-sebastiao/',
        'Paróquia São Sebastião, Afonso Cláudio (editor/testigo)',
        'saosebastiao.ac@aves.org.br',
        'Identificar edición, autor y versión de lecturas; ocho jornadas particulares ausentes. No sustituir por Cartaya sin decisión de familia; acreditar permisos aplicables.'
    )
    '210.json/pt' = @(
        'https://padrepauloricardo.org/blog/novena-em-honra-ao-sagrado-coracao-de-jesus ; https://oremus.com.br/novena-ao-sagrado-coracao-de-jesus/',
        'Christo Nihil Praeponere; Oremus (testigos)',
        'https://padrepauloricardo.org/contato.html',
        'Identificar origen de serie CNP 2021, ocho meditaciones ausentes; no atribuir autoría automáticamente ni sustituir por Vilariño. Acreditar permisos aplicables.'
    )
}
$seen = @{}
$result = @(foreach ($m in $matrix) {
    $key = $m.archivo + '/' + $m.idioma
    if ($seen.ContainsKey($key) -or $m.permiso_documental_previo -ne 'no_inspeccionado' -or $m.verificado_integral -ne 'no_certificado') { throw "Invalid matrix row: $key" }
    $seen[$key] = $true
    if ($existing.ContainsKey($key)) {
        $r = $existing[$key]
        if ($r.sha256 -ne $m.sha256_candidato -or $r.estado -ne $m.estado_trabajo -or $r.permiso -ne $m.permiso_documental_previo) { throw "Stale old row: $key" }
        $r
    } elseif ($new.ContainsKey($key)) {
        $v = $new[$key]
        [pscustomobject][ordered]@{
            archivo = $m.archivo; idioma = $m.idioma; sha256 = $m.sha256_candidato; estado = $m.estado_trabajo; permiso = $m.permiso_documental_previo
            testigos = $v[0]; contacto_candidato_no_titular = $v[1]; via_contacto = $v[2]; accion = $v[3]; evidencia = 'lote 28 G1 / NOVENA-EDITORIAL-PERMISOS.md'
        }
    } else { throw "Unexpected new row: $key" }
})
if ($result.Count -ne 35 -or @($result | Group-Object archivo).Count -ne 16) { throw 'Unexpected result' }
foreach ($key in @($existing.Keys) + @($new.Keys)) { if (!$seen.ContainsKey($key)) { throw "Missing row: $key" } }
$csv = ($result | ConvertTo-Csv -NoTypeInformation) -join "`n"
$out = 'docs/tasks/novena-source-evidence/lot29-2026-12-11/acciones-35.csv'
if ($Apply) {
    if (Test-Path $out) { throw 'Output already exists; no overwrite' }
    [IO.File]::WriteAllText((Join-Path (Get-Location).Path $out), $csv + "`n", (New-Object Text.UTF8Encoding($false)))
    $written = @(Import-Csv $out -Encoding UTF8)
    if ($written.Count -ne 35 -or (($written | ConvertTo-Csv -NoTypeInformation) -join "`n") -cne $csv) { throw 'Roundtrip mismatch' }
    Get-FileHash $out -Algorithm SHA256
}
Write-Host '35 unique combinations / 16 IDs; 32 exact preserved rows + 3 newly documented combinations; no permission inspected.'
