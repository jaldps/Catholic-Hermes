param([switch]$Apply,[string[]]$Runs=@('first'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot59-2026-12-12'
$prev='docs/tasks/novena-source-evidence/lot58-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
& ([scriptblock]::Create((ReadText "$prev/VerifyLot58.ps1")))
& ([scriptblock]::Create((ReadText "$dir/GenerateSequences.ps1")))
$specs=ReadText "$dir/reviewed-spans.json"|ConvertFrom-Json
$audit=@(Import-Csv "$dir/ritual-bodies.csv" -Encoding UTF8)
if($specs.Count -ne 32 -or $audit.Count -ne 1068 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'audit count'}
$expected=@('NovenaReviewedSequencesTest','NovenaReviewedSequencesUiTest','NovenaResidualRitualsTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaPhase3Lot07Test','NovenaPhase3Lot09Test','NovenaPhase2Lot04Test','NovenaPhase3Lot13Test','NovenaEditorialCorrectionTest','NovenaProgressTest','NovenaRosaryGuideJourneyTest','BackupCoreTest','ReminderIntentTest')|%{"com.example.$_"}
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
$entry=$final['com.example.NovenaReviewedSequencesTest'];$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'REVIEWED_SEQUENCE,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|?{$_ -like 'REVIEWED_SEQUENCE,*'})
if($markers.Count -ne 32 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers'}
$old=@(Import-Csv "$prev/runtime-coverage.csv" -Encoding UTF8)
$specialPrev='docs/tasks/novena-source-evidence/lot57-2026-12-12/special-duration-coverage.csv'
$special=@(Import-Csv $specialPrev -Encoding UTF8)
if($old.Count -ne 522 -or @($old|? status -eq 'verified').Count -ne 520 -or (Hash "$prev/runtime-coverage.csv") -ne '9e5c43630d0dacf385c8ebd70f7ec512a6b7e640068bad2a7e4a7706964f4090'){throw 'old inventory'}
if($special.Count -ne 12 -or (Hash $specialPrev) -ne 'd2f140a0bc00287cd6fa4f94b1143c2b9d8dfdca7fbfecede24c66b791c3e1d8'){throw 'old special'}
$seen=@{};$add=@();$extra=@()
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 $key="$($r.file)|$($r.lang)"
 if($r.marker -ne 'REVIEWED_SEQUENCE' -or $seen.ContainsKey($key) -or @(($old+$special)|?{$_.file -eq $r.file -and $_.lang -eq $r.lang}).Count){throw "duplicate or invalid marker $key"}
 $seen[$key]=$true
 $s=@($specs|?{$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind -and $_.days -eq [int]$r.days})
 $rows=@($audit|?{$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind -and $_.days -eq $r.days})
 if($s.Count -ne 1 -or $rows.Count -ne [int]$r.days -or ($rows.day -join ',') -ne ((1..([int]$r.days))-join ',')){throw "marker identity $key"}
 $item=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot59 original XML REVIEWED_SEQUENCE; SHA256 $(Hash $xml)"}
 if($r.days -eq '9'){$add+=$item}else{$extra+=$item}
}
$all=$old+$add;$extended=$special+$extra
if($add.Count -ne 26 -or @($add|? kind -eq 'new_explicit').Count -ne 6 -or @($add|? kind -eq 'written_guard').Count -ne 15 -or @($add|? kind -eq 'responses').Count -ne 5 -or $all.Count -ne 548 -or @($all|? status -eq 'verified').Count -ne 546){throw 'ordinary inventory'}
if($extra.Count -ne 6 -or @($extra|? days -eq '275').Count -ne 3 -or @($extra|? days -eq '3').Count -ne 3 -or $extended.Count -ne 18 -or ($extended|%{[int]$_.days}|Measure-Object -Sum).Sum -ne 1302 -or @(($all+$extended)|Group-Object file,lang|? Count -ne 1).Count){throw 'special inventory'}
$reserved=@($all|? status -ne 'verified'|Sort-Object file,lang)
if((($reserved|%{"$($_.file)|$($_.lang)"}) -join ',') -ne '238.json|en,238.json|pt'){throw 'reserves'}
foreach($i in @(@{name='runtime-coverage.csv';rows=$all},@{name='special-duration-coverage.csv';rows=$extended})){
 $out=(($i.rows|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
 $p="$dir/$($i.name)"
 if($Apply -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
 if((ReadText $p) -cne $out){throw "inventory $p"}
 "Inventory $p $(Hash $p)"
}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot59 verified ordinary=234 special=834 XML=$xmlCount final passed methods=$total markers=32 coverage=546/548 special=18/18 (1302 days)"
