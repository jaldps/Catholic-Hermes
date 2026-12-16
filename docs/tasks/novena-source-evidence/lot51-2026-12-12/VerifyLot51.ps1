param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot51-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
if((git branch --show-current) -ne 'ext/novena-restoration-r2'){throw 'branch'}
$s=ReadText 'docs/tasks/novena-source-evidence/lot49-2026-12-11/VerifyFinalAssets.ps1'
& ([scriptblock]::Create($s))
$e=Import-Csv "$dir/editorial-body-evidence.csv" -Encoding UTF8
if($e.Count -ne 54 -or @($e|Group-Object file,day,lang|? Count -ne 1).Count){throw 'editorial rows'}
foreach($g in ($e|Group-Object file)){
 $a=ReadText "$base/$($g.Name)"|ConvertFrom-Json
 foreach($r in $g.Group){
  $d=$a.days|? dayNumber -eq ([int]$r.day);$l=$r.lang
  if(@($d).Count -ne 1 -or (Sha $d.prayer.$l) -ne $r.new_prayer_sha256 -or (Sha $d.meditation.$l) -ne $r.new_meditation_sha256 -or (Sha $d.intentionGuidance.$l) -ne $r.intention_sha256){throw 'editorial current'}
  if($r.file -eq '200.json' -and $l -eq 'en'){
   if((Sha ($d.prayer.en.Replace('to live according','to living according'))) -ne $r.old_prayer_sha256 -or (Sha ($d.meditation.en.Replace('to live according','to living according'))) -ne $r.old_meditation_sha256){throw 'Becket reversal'}
  }elseif($r.old_prayer_sha256 -ne $r.new_prayer_sha256 -or $r.old_meditation_sha256 -ne $r.new_meditation_sha256){throw 'body changed'}
 }
}
$audit=Import-Csv "$dir/additional-rubrics.csv" -Encoding UTF8
if($audit.Count -ne 126 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'rubric rows'}
foreach($g in ($audit|Group-Object file)){
 $raw=ReadText "$base/$($g.Name)";$a=$raw|ConvertFrom-Json
 foreach($r in $g.Group){
  $d=$a.days|? dayNumber -eq ([int]$r.day)
  $p=@($d.prayer.($r.lang) -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  if((Sha $raw) -ne $r.asset_sha256 -or $p.Count -ne [int]$r.paragraphs -or (Sha ($p -join ($nl+$nl))) -ne $r.body_sha256){throw 'rubric body'}
 }
}
$t=Import-Csv "$dir/test-results-first.csv" -Encoding UTF8
if($t.Count -ne 11 -or ($t|Measure-Object tests -Sum).Sum -ne 41 -or @($t|? {$_.failures -ne '0' -or $_.errors -ne '0' -or $_.skipped -ne '0'}).Count){throw 'test results'}
foreach($r in $t){
 $p="$dir/xml-first/TEST-$($r.class).xml"
 if((Hash $p) -ne $r.xml_sha256){throw 'xml hash'}
 $x=[xml](ReadText $p)
 foreach($k in 'tests','failures','errors','skipped'){if($x.testsuite.$k -ne $r.$k){throw 'xml totals'}}
}
$xml="$dir/xml-first/TEST-com.example.NovenaAdditionalRubricsTest.xml"
$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|? {$_ -like 'ADDITIONAL_RUBRIC,*'})
$csvMarkers=@((ReadText "$dir/markers-first.csv") -split '\r?\n'|? {$_ -like 'ADDITIONAL_RUBRIC,*'})
if($markers.Count -ne 14 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers XML mismatch'}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot49-2026-12-11/runtime-coverage.csv' -Encoding UTF8)
if($old.Count -ne 410 -or @($old|? status -eq 'verified').Count -ne 408){throw 'old inventory'}
$add=@()
foreach($r in (Import-Csv "$dir/markers-first.csv" -Encoding UTF8)){
 if($r.days -ne '9' -or @($old|? {$_.file -eq $r.file -and $_.lang -eq $r.lang}).Count){throw 'duplicate or days'}
 $ar=@($audit|? {$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind})
 if($ar.Count -ne 9){throw 'marker audit mismatch'}
 $add+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot51 original XML ADDITIONAL_RUBRIC; SHA256 $(Hash $xml)"}
}
if(@($add|? kind -eq 'new_explicit').Count -ne 2 -or @($add|? kind -eq 'legacy_guard').Count -ne 12){throw 'categories'}
$all=$old+$add
if($all.Count -ne 424 -or @($all|? status -eq 'verified').Count -ne 422 -or @($all|Group-Object file,lang|? Count -ne 1).Count){throw 'new inventory'}
$out=(($all|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),$out,$u)}
if((ReadText "$dir/runtime-coverage.csv") -cne $out){throw 'inventory file'}
$q=Import-Csv "$dir/acciones-32.csv" -Encoding UTF8
if($q.Count -ne 32 -or @($q|? estado -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -ne 18 -or @($q|? estado -eq 'enlace_completo_texto_local_abreviado').Count -ne 14 -or @($q|? permiso -ne 'no_inspeccionado').Count){throw 'queue'}
foreach($r in $q){if((Hash "$base/$($r.archivo)") -ne $r.sha256){throw 'queue asset'}}
$protected=@('012','262','263','267','268','269','271','276')|%{"$base/$_.json"}
$flags=@(git ls-files -v -- $protected)
if($flags.Count -ne 8 -or @($flags|? {$_ -notlike 'H *'}).Count){throw 'protected flags'}
$dirty=@(git status --porcelain -- $protected)
if($dirty.Count -ne 7 -or @($dirty|? {$_ -notlike ' M *'}).Count){throw 'protected status'}
if(git diff HEAD --name-only -- "$base/index.json" "$base/232.json"){throw 'index/history'}
"Lot51 verified editorial=54 ritual=126 XML=11 tests=41 markers=14 coverage=422/424 queue=18+14 protected=8 dirty=7"
"Matrix $(Hash 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'); queue $(Hash "$dir/acciones-32.csv"); inventory $(Sha $out)"
