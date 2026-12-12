param([switch]$Apply,[string[]]$Runs=@('first'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot55-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
& ([scriptblock]::Create((ReadText 'docs/tasks/novena-source-evidence/lot54-2026-12-12/VerifyLot54.ps1')))
& ([scriptblock]::Create((ReadText "$dir/GenerateRemainingBodies.ps1")))
$audit=Import-Csv "$dir/ritual-bodies.csv" -Encoding UTF8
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
$expected=@('NovenaRemainingReviewedBodiesTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaPhase3Lot13Test','NovenaPhase3Lot17Test','NovenaPhase3Lot15And16Test','NovenaPhase3Lot22Test','NovenaSuyapaEditionTest','NovenaExactCycleCoverageTest')
if($final.Count -ne $expected.Count){throw 'class count'}
foreach($c in $expected){
 $r=$final["com.example.$c"].row
 if(!$r -or [int]$r.tests -lt 1 -or $r.failures -ne '0' -or $r.errors -ne '0' -or $r.skipped -ne '0'){throw "not passed $c"}
}
$entry=$final['com.example.NovenaRemainingReviewedBodiesTest']
$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|? {$_ -like 'REMAINING_GUARD,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|? {$_ -like 'REMAINING_GUARD,*'})
if($markers.Count -ne 37 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers XML mismatch'}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot54-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
if($old.Count -ne 464 -or @($old|? status -eq 'verified').Count -ne 462){throw 'old inventory'}
$add=@()
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 if($r.days -ne '9' -or $r.kind -notin @('legacy_guard','written_guard') -or @($old|? {$_.file -eq $r.file -and $_.lang -eq $r.lang}).Count){throw 'duplicate or days'}
 $ar=@($audit|? {$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind})
 if($ar.Count -ne 9){throw 'marker audit mismatch'}
 $add+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot55 original XML REMAINING_GUARD; SHA256 $(Hash $xml)"}
}
$all=$old+$add
if($all.Count -ne 501 -or @($all|? status -eq 'verified').Count -ne 499 -or @($all|Group-Object file,lang|? Count -ne 1).Count){throw 'new inventory'}
$out=(($all|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),$out,$u)}
if((ReadText "$dir/runtime-coverage.csv") -cne $out){throw 'inventory file'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot55 verified ritual=333 XML=$xmlCount unique passed methods=$total markers=37 coverage=499/501"
"Matrix $(Hash 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'); inventory $(Hash "$dir/runtime-coverage.csv")"
