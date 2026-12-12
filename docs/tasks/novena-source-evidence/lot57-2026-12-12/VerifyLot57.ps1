param([switch]$Apply,[string[]]$Runs=@('first'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot57-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
& ([scriptblock]::Create((ReadText 'docs/tasks/novena-source-evidence/lot56-2026-12-12/VerifyLot56.ps1')))
& ([scriptblock]::Create((ReadText "$dir/GenerateExtendedBodies.ps1")))
$specs=@(Import-Csv "$dir/reviewed-specs.csv" -Encoding UTF8)
$audit=@(Import-Csv "$dir/ritual-bodies.csv" -Encoding UTF8)
if($audit.Count -ne 549 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'audit count'}
$final=@{};$xmlCount=0
foreach($run in $Runs){
 foreach($r in (Import-Csv "$dir/test-results-$run.csv" -Encoding UTF8)){
  $p="$dir/xml-$run/TEST-$($r.class).xml"
  if((Hash $p) -ne $r.xml_sha256){throw 'XML hash'}
  $x=[xml](ReadText $p)
  foreach($k in 'tests','failures','errors','skipped'){if($x.testsuite.$k -ne $r.$k){throw 'XML totals'}}
  $final[$r.class]=@{row=$r;path=$p;run=$run};$xmlCount++
 }
}
$expected=@('NovenaExtendedReviewedBodiesTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaPhase3Lot27Test','NovenaPhase5Lot05Test','NovenaHolyCloakRestorationTest','NovenaPhase3Lot23Test','NovenaPhase3Lot25Test')
if($final.Count -ne $expected.Count){throw 'classes'}
foreach($c in $expected){
 $r=$final["com.example.$c"].row
 if(!$r -or [int]$r.tests -lt 1 -or $r.failures -ne '0' -or $r.errors -ne '0' -or $r.skipped -ne '0'){throw "not passed $c"}
}
$entry=$final['com.example.NovenaExtendedReviewedBodiesTest'];$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'EXTENDED_GUARD,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|?{$_ -like 'EXTENDED_GUARD,*'})
if($markers.Count -ne 21 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers'}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot56-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
if($old.Count -ne 504 -or @($old|? status -eq 'verified').Count -ne 502){throw 'old inventory'}
$add=@();$special=@();$seen=@{}
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 $key="$($r.file)|$($r.lang)"
 if($seen.ContainsKey($key) -or @($old|? {$_.file -eq $r.file -and $_.lang -eq $r.lang}).Count){throw 'duplicate coverage'}
 $seen[$key]=$true
 $s=@($specs|? {$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.days -eq $r.days})
 $rows=@($audit|? {$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.days -eq $r.days -and $_.kind -eq $r.kind})
 if($s.Count -ne 1 -or $rows.Count -ne [int]$r.days -or ($rows.day -join ',') -ne ((1..([int]$r.days)) -join ',')){throw "marker identity $key"}
 $row=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot57 original XML EXTENDED_GUARD; SHA256 $(Hash $xml)"}
 if($r.days -eq '9'){$add+=$row}else{$special+=$row}
}
$all=$old+$add
if($add.Count -ne 9 -or @($add|? kind -eq 'written_guard').Count -ne 1 -or $all.Count -ne 513 -or @($all|? status -eq 'verified').Count -ne 511 -or @($all|Group-Object file,lang|? Count -ne 1).Count){throw 'ordinary inventory'}
if($special.Count -ne 12 -or ($special|%{[int]$_.days}|Measure-Object -Sum).Sum -ne 468 -or @($special|? {$_.days -notin @('26','30','46','54')}).Count){throw 'special inventory'}
foreach($output in @(@{name='runtime-coverage.csv';rows=$all},@{name='special-duration-coverage.csv';rows=$special})){
 $out=(($output.rows|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
 $p="$dir/$($output.name)"
 if($Apply){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
 if((ReadText $p) -cne $out){throw "inventory $p"}
 "Inventory $p $(Hash $p)"
}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot57 verified ordinary=81 special=468 XML=$xmlCount unique passed methods=$total markers=21 coverage=511/513 special=12/12"
