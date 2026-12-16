param([switch]$Apply)
$ErrorActionPreference = 'Stop'
$utf8 = New-Object Text.UTF8Encoding($false)
function ReadText($path) { [IO.File]::ReadAllText((Resolve-Path $path).Path, $utf8) }
function HashText([string]$s) { $sha = [Security.Cryptography.SHA256]::Create(); try { ([BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes($s)))).Replace('-', '').ToLowerInvariant() } finally { $sha.Dispose() } }
function ReplaceExact([string]$s,[string]$old,[string]$new,[int]$count) {
    if (!$old -or $old -ceq $new -or [regex]::Matches($s,[regex]::Escape($old)).Count -ne $count) { throw 'Replacement count mismatch' }
    $s.Replace($old,$new)
}
$asset = 'app/src/main/assets/novenas/096.json'
$matrix = 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fixture = 'app/src/test/resources/novena-body-hashes.json'
$oldQueue = 'docs/tasks/novena-source-evidence/lot29-2026-12-11/acciones-35.csv'
$newQueue = 'docs/tasks/novena-source-evidence/lot30-2026-12-11/acciones-35.csv'
$oldHash = '298f25a720fa1b852b868bb07632433b2fce7e8d5d2af75668f6e238cb800e95'
$before = ReadText $asset
if ((HashText $before) -ne $oldHash -or (Get-FileHash $asset).Hash.ToLowerInvariant() -ne $oldHash) { throw 'Unexpected asset' }
$m = ReadText $matrix
if ((HashText $m) -ne 'a6a746f4f275d9ecc6f32279fd9d7e766eee4b1bf1a5931f8cca58b69c610c89') { throw 'Unexpected matrix' }
$f = ReadText $fixture
$q = ReadText $oldQueue
# The committed queue can be checked out with CRLF. Compare parsed rows instead of assuming LF bytes.
$n = $before | ConvertFrom-Json
if ($n.days.Count -ne 9) { throw 'Unexpected days' }
$edits = @(
    @{ lang='en'; start=0; count=1; old=$n.days[0].editorialNote.en; new=$n.days[0].editorialNote.en.Replace('distinct from section 2.', 'distinct from section 2 with nine invocations.') },
    @{ lang='pt'; start=0; count=1; old=$n.days[0].editorialNote.pt; new=$n.days[0].editorialNote.pt.Replace('A EWTN atesta', 'A EWTN, em inglês, atesta').Replace('distinta da seção 2.', 'distinta da seção 2 com nove invocações.') },
    @{ lang='en'; start=1; count=8; old=$n.days[1].editorialNote.en; new="Entrust your request to God through Saint John Bosco’s intercession. Trust in God’s will does not guarantee a particular outcome or require accepting abuse or refusing appropriate help." },
    @{ lang='pt'; start=1; count=8; old=$n.days[1].editorialNote.pt; new='Confie seu pedido a Deus pela intercessão de São João Bosco. Confiar na vontade de Deus não garante um resultado determinado nem exige aceitar abusos ou recusar ajuda adequada.' }
)
$after = $before
foreach ($e in $edits) {
    for ($i=$e.start; $i -lt ($e.start+$e.count); $i++) { if ($n.days[$i].editorialNote.($e.lang) -cne $e.old) { throw 'Old note mismatch' } }
    $after = ReplaceExact $after $e.old $e.new $e.count
}
$restored = $after
foreach ($e in $edits) { $restored = ReplaceExact $restored $e.new $e.old $e.count }
if ($restored -cne $before) { throw 'Byte-level reversal failed' }
$a = $after | ConvertFrom-Json
for ($i=0;$i -lt 9;$i++) {
    if ($a.days[$i].dayNumber -ne ($i+1)) { throw 'Day number' }
    foreach ($lang in 'es','en','pt') {
        if ($a.days[$i].prayer.$lang -cne $n.days[$i].prayer.$lang -or $a.days[$i].meditation.$lang -cne $n.days[$i].meditation.$lang -or $a.days[$i].prayer.$lang -cne $a.days[$i].meditation.$lang) { throw 'Body mismatch' }
    }
    if ($a.days[$i].editorialNote.es -cne $n.days[$i].editorialNote.es) { throw 'Spanish note changed' }
}
$newHash = HashText $after
$m2 = ReplaceExact $m $oldHash $newHash 3
# The existing phrase occurs elsewhere in the matrix? Restrict the change to 096 EN/PT lines.
$lines = [regex]::Split($m2,'(?<=\n)')
$changed = 0
for ($i=0;$i -lt $lines.Count;$i++) {
    if ($lines[$i] -match '^"096\.json","novena-a-san-juan-bosco","(en|pt)"') {
        $lines[$i] = ReplaceExact $lines[$i] 'G1: cuerpo preservado; enlace D1 por idioma revisado.' 'G1: cuerpo preservado; enlace D1 por idioma revisado; M3 notas D2-D9 depuradas en lote 30.' 1
        $changed++
    }
}
if ($changed -ne 2) { throw 'Matrix row mismatch' }
$m2 = $lines -join ''
$f2 = ReplaceExact $f $oldHash $newHash 1
$q2 = ReplaceExact $q $oldHash $newHash 1
$mr = @($m2 | ConvertFrom-Csv)
$qr = @($q2 | ConvertFrom-Csv)
if ($mr.Count -ne 792 -or $qr.Count -ne 35 -or @($mr | Where-Object { $_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado' }).Count) { throw 'Matrix/queue invariants' }
foreach ($r in $qr) { $match = @($mr | Where-Object { $_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma }); if ($match.Count -ne 1 -or $match[0].sha256_candidato -ne $r.sha256 -or $match[0].estado_trabajo -ne $r.estado) { throw 'Queue mismatch' } }
Write-Host "096 old=$oldHash new=$newHash; matrix=$(HashText $m2); queue=$(HashText $q2)"
foreach ($lang in 'es','en','pt') { Write-Host "$lang prayer SHA=$(HashText $a.days[0].prayer.$lang)" }
Write-Host '18 notes revised; 27 prayer/meditation pairs unchanged; raw reversal exact; 3 matrix rows, 1 fixture hash, 1 queue hash.'
if ($Apply) {
    if (Test-Path $newQueue) { throw 'Queue already exists' }
    foreach ($entry in @(@($asset,$after),@($matrix,$m2),@($fixture,$f2),@($newQueue,$q2))) { [IO.File]::WriteAllText((Join-Path (Get-Location).Path $entry[0]),$entry[1],$utf8) }
}
