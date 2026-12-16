param([switch]$Apply,[string[]]$Runs=@('first','route'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot53-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
& ([scriptblock]::Create((ReadText 'docs/tasks/novena-source-evidence/lot52-2026-12-12/VerifyLot52.ps1'))) -Runs @('first','scroll')
$a=ReadText "$base/217.json"|ConvertFrom-Json
$e=Import-Csv "$dir/holy-face-body-evidence.csv" -Encoding UTF8
if($e.Count -ne 27 -or @($e|Group-Object file,day,lang|? Count -ne 1).Count){throw 'Holy Face rows'}
foreach($r in $e){
 $d=$a.days|? dayNumber -eq ([int]$r.day);$l=$r.lang
 if($r.file -ne '217.json' -or @($d).Count -ne 1 -or (Sha $d.prayer.$l) -ne $r.prayer_sha256 -or (Sha $d.meditation.$l) -ne $r.meditation_sha256 -or (Sha $d.intentionGuidance.$l) -ne $r.intention_sha256){throw 'Holy Face bodies'}
 if(!$d.editorialNoteBeforePrayer -or !$d.editorialNote.$l.Contains('2735–2741')){throw 'Holy Face context'}
}
$audit=Import-Csv "$dir/ritual-bodies.csv" -Encoding UTF8
if($audit.Count -ne 207 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'written rows'}
foreach($g in ($audit|Group-Object file)){
 $raw=ReadText "$base/$($g.Name)";$a=$raw|ConvertFrom-Json
 foreach($r in $g.Group){
  $d=$a.days|? dayNumber -eq ([int]$r.day)
  $p=@($d.prayer.($r.lang) -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  $f=@($r.written -split ';'|? {$_ -ne ''}|%{$p[[int]$_]})
  if((Sha $raw) -ne $r.asset_sha256 -or $p.Count -ne [int]$r.paragraphs -or (Sha ($p -join ($nl+$nl))) -ne $r.body_sha256 -or (Sha ($f -join ($nl+$nl))) -ne $r.formula_sha256){throw 'written body'}
  if($r.kind -eq 'written_guard'){
   $anchors=@($r.anchors -split ';');$groups=@($r.groups -split ';')
   $indices=@(for($j=0;$j -lt $anchors.Count;$j++){for($k=1;$k -le $groups[$j].Length;$k++){[int]$anchors[$j]+$k}})
   if(($indices -join ';') -ne $r.written){throw 'written indices'}
  }elseif($r.kind -eq 'mixed_guard'){if($r.written -ne '9;11'){throw 'mixed indices'}}
  elseif($r.written){throw 'unexpected written formula'}
  if($r.file -eq '217.json' -and $r.day -eq '9'){if($r.independent_written -ne '23'){throw 'independent Gloria'}}elseif($r.independent_written){throw 'unexpected independent formula'}
 }
}
$final=@{};$xmlCount=0
foreach($run in $Runs){
 $t=Import-Csv "$dir/test-results-$run.csv" -Encoding UTF8
 foreach($r in $t){
  $p="$dir/xml-$run/TEST-$($r.class).xml"
  if((Hash $p) -ne $r.xml_sha256){throw 'xml hash'}
  $x=[xml](ReadText $p)
  foreach($k in 'tests','failures','errors','skipped'){if($x.testsuite.$k -ne $r.$k){throw 'xml totals'}}
  $final[$r.class]=@{row=$r;path=$p;run=$run};$xmlCount++
 }
}
$expected=@('NovenaFurtherReviewedBodiesTest','NovenaChiquinquiraRouteCaptureTest','NovenaHolyFaceContextCaptureTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaNarrationTest','NovenaPrayerCountersTest','NovenaPhase5Lot05Test','NovenaPhase3Lot17Test','NovenaPhase3Lot18Test','NovenaPhase3Lot13Test','NovenaPhase2Lot04Test','NovenaFurtherRitualUiTest','NovenaRosaryGuideJourneyTest','NovenaProgressTest','BackupCoreTest','AppNavigationTest')
if($final.Count -ne $expected.Count){throw 'class count'}
foreach($c in $expected){
 $r=$final["com.example.$c"].row
 if(!$r -or [int]$r.tests -lt 1 -or $r.failures -ne '0' -or $r.errors -ne '0' -or $r.skipped -ne '0'){throw "not passed $c"}
}
$entry=$final['com.example.NovenaFurtherReviewedBodiesTest']
$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|? {$_ -like 'FURTHER_GUARD,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|? {$_ -like 'FURTHER_GUARD,*'})
if($markers.Count -ne 23 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers XML mismatch'}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot52-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
if($old.Count -ne 432 -or @($old|? status -eq 'verified').Count -ne 430){throw 'old inventory'}
$add=@()
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 if($r.days -ne '9' -or @($old|? {$_.file -eq $r.file -and $_.lang -eq $r.lang}).Count){throw 'duplicate or days'}
 $ar=@($audit|? {$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind})
 if($ar.Count -ne 9){throw 'marker audit mismatch'}
 $add+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot53 original XML FURTHER_GUARD; SHA256 $(Hash $xml)"}
}
if(@($add|? kind -eq 'written_guard').Count -ne 16 -or @($add|? kind -eq 'legacy_guard').Count -ne 4 -or @($add|? kind -eq 'mixed_guard').Count -ne 3){throw 'categories'}
$all=$old+$add
if($all.Count -ne 455 -or @($all|? status -eq 'verified').Count -ne 453 -or @($all|Group-Object file,lang|? Count -ne 1).Count){throw 'new inventory'}
$out=(($all|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),$out,$u)}
if((ReadText "$dir/runtime-coverage.csv") -cne $out){throw 'inventory file'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot53 verified editorial=27 ritual=207 XML=$xmlCount unique passed methods=$total markers=23 coverage=453/455"
"Matrix $(Hash 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'); inventory $(Sha $out)"

$q=Import-Csv "$dir/acciones-32.csv" -Encoding UTF8
$oldq=Import-Csv 'docs/tasks/novena-source-evidence/lot51-2026-12-12/acciones-32.csv' -Encoding UTF8
if($q.Count -ne 32 -or @($q|? estado -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -ne 18 -or @($q|? estado -eq 'enlace_completo_texto_local_abreviado').Count -ne 14 -or @($q|? permiso -ne 'no_inspeccionado').Count){throw 'queue'}
for($i=0;$i -lt $q.Count;$i++){foreach($k in $q[$i].PSObject.Properties.Name){if($k -notin @('testigos','accion','evidencia') -and $q[$i].$k -cne $oldq[$i].$k){throw 'queue field'}}}
foreach($r in $q){if((Hash "$base/$($r.archivo)") -ne $r.sha256){throw 'queue asset'}}
"Queue $(Hash "$dir/acciones-32.csv")"
