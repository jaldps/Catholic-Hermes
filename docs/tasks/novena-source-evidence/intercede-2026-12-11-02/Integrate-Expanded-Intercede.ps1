$ErrorActionPreference='Stop'
$stage='../audit-staging/intercede-expanded-worker9'
$matrixPath='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$dest='docs/tasks/novena-source-evidence/intercede-2026-12-11-02'
. ([scriptblock]::Create((Get-Content "$stage/Compare-Helpers.ps1" -Raw -Encoding UTF8)))
$matrix=@(Import-Csv $matrixPath)
$selected=@(Import-Csv "$stage/matrix-selection.csv")
$pages=@(Import-Csv "$stage/all-pages.csv")
$days=@(Import-Csv "$stage/all-days.csv")
$validation=@(Import-Csv "$stage/validation.csv")
Assert ($matrix.Count -eq 792 -and $selected.Count -eq 408 -and $pages.Count -eq 408 -and $days.Count -eq 5688) 'Counts'
Assert ($validation.Count -eq 139 -and @($validation|Where-Object {$_.status -ne 'complete' -or $_.base_unchanged -ne 'True' -or $_.matrix_rows_unchanged -ne 'True'}).Count -eq 0) 'Worker validation'
Assert (@($selected|Group-Object id,lang|Where-Object Count -ne 1).Count -eq 0) 'Duplicate selected rows'
$excluded=@('012','262','263','267','268','269','271','276','055','074','015','195','210','213','202','033','215','005')
$cache=@{};$changed=0;$exact=0;$manual=0;$unresolved=0;$emptyMeditation=0;$nonemptyDifferent=0
foreach($s in $selected){
 $id=$s.id;$lang=$s.lang
 Assert ($id -notin $excluded) "Excluded $id"
 $m=@($matrix|Where-Object {$_.archivo -eq "$id.json" -and $_.idioma -eq $lang})
 Assert ($m.Count -eq 1 -and $m[0].estado_trabajo -eq 'pendiente_cotejo_fuente' -and $m[0].verificado_integral -eq 'no_certificado') "Matrix state $id/$lang"
 $row=$m[0];Assert ((Hash-Text (ConvertTo-Json -InputObject $row -Compress)) -ceq $s.matrix_row_sha256) "Matrix changed $id/$lang"
 $p=@($pages|Where-Object {$_.id -eq $id -and $_.lang -eq $lang})
 Assert ($p.Count -eq 1 -and $p[0].matrix_row_sha256 -ceq $s.matrix_row_sha256) "Page $id/$lang"
 $p=$p[0];$path="app/src/main/assets/novenas/$id.json"
 if(!$cache.ContainsKey($id)){$cache[$id]=@{hash=Hash-File $path;body=Get-Content $path -Raw -Encoding UTF8|ConvertFrom-Json}}
 $c=$cache[$id];$n=[int]$s.days
 Assert ($c.hash -ceq $p.asset_sha256 -and $c.hash -ceq $row.sha256_candidato -and $c.body.days.Count -eq $n) "Asset $id/$lang"
 $records=@($days|Where-Object {$_.id -eq $id -and $_.lang -eq $lang}|Sort-Object {[int]$_.day})
 Assert ($records.Count -eq $n -and ($records.day -join ',') -ceq ((1..$n)-join ',')) "Sequence $id/$lang"
 foreach($r in $records){
  $day=$c.body.days[[int]$r.day-1]
  Assert ($day.dayNumber -eq [int]$r.day -and $r.asset_sha256 -ceq $c.hash -and $r.url -ceq $p.url) "Day reference $id/$lang/$($r.day)"
  Assert ((Hash-Text (Norm $day.prayer.$lang)) -ceq $r.local_norm_sha256 -and (Hash-Text (Norm $day.meditation.$lang)) -ceq $r.meditation_norm_sha256 -and ($day.prayer.$lang -ceq $day.meditation.$lang).ToString() -ceq $r.prayer_meditation_exact) "Hash or parity $id/$lang/$($r.day)"
  if($r.prayer_meditation_exact -ne 'True'){if([string]::IsNullOrWhiteSpace($day.meditation.$lang)){$emptyMeditation++}else{$nonemptyDifferent++}}
  if($r.result -eq 'exacto_normalizado'){Assert ($r.local_norm_sha256 -ceq $r.source_norm_sha256) "Exact source $id/$lang/$($r.day)"}
 }
 if($p.status -ne 'pagina_verificada'){
  Assert (@($records|Where-Object {$_.result -ne 'fuente_no_verificada' -or $_.source_norm_sha256}).Count -eq 0) "Unverified records $id/$lang"
  $row.accion_siguiente += " | Cotejo ampliado II: fuente no verificada ($($p.reason)); ver evidencia $dest."
  $unresolved++;continue
 }
 Assert ($p.title_token_match -eq 'True' -and $p.source_language_verified -eq 'True' -and [int]$p.source_days -eq $n -and $p.url -match '^https://catholicnovenaapp\.com/') "Identity $id/$lang"
 Assert (@($records|Where-Object {$_.source_norm_sha256 -cnotmatch '^[a-f0-9]{64}$' -or $_.prayer_meditation_exact -ne 'True'}).Count -eq 0) "Verified records $id/$lang"
 $findings=@($records|Group-Object result|ForEach-Object {$_.Name+':'+$_.Count}) -join '; '
 if(@($records|Where-Object result -ne 'exacto_normalizado').Count -eq 0){
  $row.estado_trabajo='cotejo_exacto_testigo_moderno_pendiente_derechos';$exact++
  $row.accion_siguiente += " | Cotejo ampliado II: $n/$n exactos (NFC y espacios) frente al testigo digital identificado, sin acreditar origen histórico, titular, derechos o calidad integral."
 }else{
  $row.estado_trabajo='cotejo_testigo_moderno_discrepancias_pendiente_revision';$manual++
  $row.accion_siguiente += " | Cotejo ampliado II: $findings. Revisar REVIEW.md y manual-groups.csv; no atribuir huecos al importador ni copiar faltantes de edición moderna."
 }
 if($row.fuentes_registradas -notlike "*$($p.url)*"){$row.fuentes_registradas=(@($row.fuentes_registradas,$p.url)|Where-Object {$_}) -join ' ; '}
 $changed++
}
Assert ($changed -eq 400 -and $unresolved -eq 8 -and ($exact+$manual) -eq 400) 'Final counts'
Assert (($emptyMeditation+$nonemptyDifferent) -eq 65) 'Parity evidence count'
Write-Host "Verified=$changed; exact=$exact; manual=$manual; unresolved=$unresolved; emptyMeditation=$emptyMeditation; nonemptyDifferent=$nonemptyDifferent"
if($env:NOVENA_EXPANDED_APPLY -ne 'YES'){Write-Host 'Dry run OK';exit 0}
Assert (!(Test-Path $dest)) 'Evidence destination exists'
New-Item -ItemType Directory -Path $dest | Out-Null
foreach($f in @('all-days.csv','all-pages.csv','all-summary.csv','Audit-Block.ps1','Compare-Helpers.ps1','Finalize-Expanded.ps1','manifest-run.json','manifest.csv','manual-groups.csv','matrix-selection.csv','Prepare-Manifest.ps1','REPORT.md','REVIEW.md','totals.json','validation.csv','sitemap-urls.txt')){
 Copy-Item -LiteralPath "$stage/$f" -Destination "$dest/$f"
 Assert ((Hash-File "$stage/$f") -ceq (Hash-File "$dest/$f")) "Copy $f"
}
Copy-Item ../audit-staging/Integrate-Expanded-Intercede.ps1 "$dest/Integrate-Expanded-Intercede.ps1"
$u=New-Object Text.UTF8Encoding($false)
[IO.File]::WriteAllText((Resolve-Path $matrixPath),($matrix|ConvertTo-Csv -NoTypeInformation)-join "`n",$u)
$matrix|Group-Object estado_trabajo|Sort-Object Count -Descending|Select-Object Count,Name
Write-Host 'Integrated. Do not rerun.'
