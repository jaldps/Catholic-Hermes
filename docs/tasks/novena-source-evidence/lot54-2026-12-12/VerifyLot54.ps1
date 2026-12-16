param([switch]$Apply,[string[]]$Runs=@('first','ui'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot54-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
& ([scriptblock]::Create((ReadText 'docs/tasks/novena-source-evidence/lot53-2026-12-12/VerifyLot53.ps1')))
& ([scriptblock]::Create((ReadText "$dir/GenerateFivePrayerCycles.ps1")))
$audit=Import-Csv "$dir/five-prayer-bodies.csv" -Encoding UTF8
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
$expected=@('NovenaFivePrayerCyclesTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaFivePrayerCycleUiTest')
if($final.Count -ne $expected.Count){throw 'class count'}
foreach($c in $expected){
 $r=$final["com.example.$c"].row
 if(!$r -or [int]$r.tests -lt 1 -or $r.failures -ne '0' -or $r.errors -ne '0' -or $r.skipped -ne '0'){throw "not passed $c"}
}
$entry=$final['com.example.NovenaFivePrayerCyclesTest']
$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|? {$_ -like 'FIVE_PRAYER_CYCLE,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|? {$_ -like 'FIVE_PRAYER_CYCLE,*'})
if($markers.Count -ne 9 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers XML mismatch'}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot53-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
if($old.Count -ne 455 -or @($old|? status -eq 'verified').Count -ne 453){throw 'old inventory'}
$add=@()
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 if($r.days -ne '9' -or $r.kind -ne 'expanded_legacy_cycle' -or @($old|? {$_.file -eq $r.file -and $_.lang -eq $r.lang}).Count){throw 'duplicate or days'}
 $ar=@($audit|? {$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind})
 if($ar.Count -ne 9){throw 'marker audit mismatch'}
 $add+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot54 original XML FIVE_PRAYER_CYCLE; SHA256 $(Hash $xml)"}
}
$all=$old+$add
if($all.Count -ne 464 -or @($all|? status -eq 'verified').Count -ne 462 -or @($all|Group-Object file,lang|? Count -ne 1).Count){throw 'new inventory'}
$out=(($all|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),$out,$u)}
if((ReadText "$dir/runtime-coverage.csv") -cne $out){throw 'inventory file'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot54 verified ritual=81 XML=$xmlCount unique passed methods=$total markers=9 coverage=462/464"
"Matrix $(Hash 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'); inventory $(Hash "$dir/runtime-coverage.csv")"
