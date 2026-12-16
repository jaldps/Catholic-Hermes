param([switch]$Apply,[string[]]$Runs=@('first'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot64-2026-12-12'
$prev='docs/tasks/novena-source-evidence/lot62-2026-12-12'
$specialDir='docs/tasks/novena-source-evidence/lot59-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}

& ([scriptblock]::Create((ReadText "docs/tasks/novena-source-evidence/lot63-2026-12-12/VerifyLot63.ps1"))) -Runs @('first','retry')
& ([scriptblock]::Create((ReadText "$dir/GenerateLot64.ps1")))
$audit=@(Import-Csv "$dir/ritual-bodies.csv" -Encoding UTF8)
if($audit.Count -ne 54 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'audit count'}
$expected=@('NovenaLot64SequencesTest','NovenaLot64SequencesUiTest','NovenaLot62SequencesTest','NovenaLot63ContextTest','NovenaPhase3Lot22Test','NovenaReviewedSequencesTest','NovenaDivineChildRepairTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaProgressTest','NovenaRosaryGuideJourneyTest','BackupCoreTest','ReminderIntentTest')|%{"com.example.$_"}
$final=@{};$xmlCount=0;$runSeen=@{}
foreach($run in $Runs){
 if($run -notmatch '^[a-zA-Z0-9_-]+$' -or $runSeen.ContainsKey($run)){throw 'invalid or duplicate run'}
 $runSeen[$run]=$true
 $log=ReadText "$dir/gradle-$run.txt"
 $exit=[regex]::Match($log,'(?m)^exit_code=(\d+)\r?$')
 $count=[regex]::Match($log,'(?m)^xml_count=(\d+)\r?$')
 if(!$exit.Success -or !$count.Success){throw "invalid log $run"}
 $files=@(if(Test-Path -LiteralPath "$dir/xml-$run"){Get-ChildItem -LiteralPath "$dir/xml-$run" -File -Filter '*.xml'})
 if($files.Count -ne [int]$count.Groups[1].Value){throw "XML count $run"}
 $results="$dir/test-results-$run.csv"
 if($files.Count -eq 0){
  if($exit.Groups[1].Value -eq '0' -or (Test-Path $results) -or (Test-Path "$dir/markers-$run.csv")){throw "empty run $run"}
  continue
 }
 $rows=@(Import-Csv $results -Encoding UTF8)
 if($rows.Count -ne $files.Count -or @($rows|Group-Object class|? Count -ne 1).Count){throw "results $run"}
 foreach($r in $rows){
  if($r.class -notin $expected){throw "unexpected class $($r.class)"}
  $p="$dir/xml-$run/TEST-$($r.class).xml"
  if((Hash $p) -ne $r.xml_sha256){throw "XML hash $p"}
  $x=[xml](ReadText $p)
  if($x.testsuite.name -cne $r.class -or $x.testsuite.timestamp -cne $r.timestamp){throw 'XML identity'}
  foreach($k in 'tests','failures','errors','skipped'){if($x.testsuite.$k -ne $r.$k){throw 'XML totals'}}
  $final[$r.class]=@{row=$r;path=$p;run=$run;exit=$exit.Groups[1].Value};$xmlCount++
 }
}
if($final.Count -ne $expected.Count){throw 'classes'}
foreach($c in $expected){
 $r=$final[$c].row
 if(!$r -or [int]$r.tests -lt 1 -or $r.failures -ne '0' -or $r.errors -ne '0' -or $r.skipped -ne '0'){throw "not passed $c"}
}
$entry=$final['com.example.NovenaLot64SequencesTest'];$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'LOT64_SEQUENCE,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|?{$_ -like 'LOT64_SEQUENCE,*'})
if($markers.Count -ne 6 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers'}
$old=@(Import-Csv "$prev/runtime-coverage.csv" -Encoding UTF8)
$special=@(Import-Csv "$specialDir/special-duration-coverage.csv" -Encoding UTF8)
if($old.Count -ne 582 -or @($old|? status -eq 'verified').Count -ne 580 -or (Hash "$prev/runtime-coverage.csv") -ne '8e614d539db72d67891544870ea84da6baa66115515e1d8e5cc0f4440a78b81e'){throw 'old inventory'}
if($special.Count -ne 18 -or (Hash "$specialDir/special-duration-coverage.csv") -ne 'd5eecb4d62dac911cd4f8d71b5360697e0bd92a9e7ab98f6d644ef0b46bc142e'){throw 'old special'}
$add=@()
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 if($r.marker -ne 'LOT64_SEQUENCE' -or $r.days -ne '9' -or $r.kind -notin @('new_explicit','legacy_guard','written_guard') -or $r.lang -notin @('es','en','pt')){throw 'marker identity'}
 $rows=@($audit|?{$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind})
 if($rows.Count -ne 9 -or ($rows.day -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'audit identity'}
 $add+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot64 original XML LOT64_SEQUENCE; SHA256 $(Hash $xml)"}
}
$all=$old+$add
if($add.Count -ne 6 -or $all.Count -ne 588 -or @($all|? status -eq 'verified').Count -ne 586 -or @(($all+$special)|Group-Object file,lang|? Count -ne 1).Count){throw 'inventory'}
$out=(($all|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$p="$dir/runtime-coverage.csv"
if($Apply -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
if((ReadText $p) -cne $out){throw 'inventory mismatch'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot64 verified 54 ritual days, XML=$xmlCount final passed methods=$total markers=6 coverage=586/588 special=18/18"
"Inventory $(Hash $p)"
