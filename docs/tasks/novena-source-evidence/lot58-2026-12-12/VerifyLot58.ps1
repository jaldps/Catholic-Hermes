param([switch]$Apply,[string[]]$Runs=@('first','retry','context-retry'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot58-2026-12-12'
$prev='docs/tasks/novena-source-evidence/lot57-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
& ([scriptblock]::Create((ReadText "$prev/VerifyLot57.ps1")))
& ([scriptblock]::Create((ReadText "$dir/GenerateResidualRituals.ps1")))
$specs=ReadText "$dir/reviewed-specs.json"|ConvertFrom-Json
$audit=@(Import-Csv "$dir/ritual-bodies.csv" -Encoding UTF8)
if($specs.Count -ne 9 -or $audit.Count -ne 81 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'audit count'}
$expected=@('NovenaResidualRitualsTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaAdditionalRubricsTest','NovenaAdditionalPackedCyclesTest','NovenaPhase3Lot14Test','NovenaPhase3Lot11Test','NovenaPhase3Lot26Test','NovenaExtendedReviewedBodiesTest')|%{"com.example.$_"}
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
$entry=$final['com.example.NovenaResidualRitualsTest'];$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'RESIDUAL_RITUAL,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|?{$_ -like 'RESIDUAL_RITUAL,*'})
if($markers.Count -ne 9 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers'}
$old=@(Import-Csv "$prev/runtime-coverage.csv" -Encoding UTF8)
$special=@(Import-Csv "$prev/special-duration-coverage.csv" -Encoding UTF8)
if($old.Count -ne 513 -or @($old|? status -eq 'verified').Count -ne 511 -or (Hash "$prev/runtime-coverage.csv") -ne '2380dd9635cf759f6e38ed5cee91cd67031d44a4dbd98086021164fb58d0b2d9'){throw 'old inventory'}
if($special.Count -ne 12 -or (Hash "$prev/special-duration-coverage.csv") -ne 'd2f140a0bc00287cd6fa4f94b1143c2b9d8dfdca7fbfecede24c66b791c3e1d8'){throw 'special inventory'}
$seen=@{};$add=@()
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 $key="$($r.file)|$($r.lang)"
 if($r.marker -ne 'RESIDUAL_RITUAL' -or $seen.ContainsKey($key) -or @(($old+$special)|?{$_.file -eq $r.file -and $_.lang -eq $r.lang}).Count){throw "duplicate or invalid marker $key"}
 $seen[$key]=$true
 $s=@($specs|?{$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind})
 $rows=@($audit|?{$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind -and $_.days -eq '9'})
 if($s.Count -ne 1 -or $r.days -ne '9' -or $rows.Count -ne 9 -or ($rows.day -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw "marker identity $key"}
 $add+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot58 original XML RESIDUAL_RITUAL; SHA256 $(Hash $xml)"}
}
$all=$old+$add
if($add.Count -ne 9 -or @($add|? kind -eq 'new_explicit').Count -ne 5 -or @($add|? kind -eq 'written_guard').Count -ne 4 -or $all.Count -ne 522 -or @($all|? status -eq 'verified').Count -ne 520 -or @(($all+$special)|Group-Object file,lang|? Count -ne 1).Count){throw 'inventory'}
$reserved=@($all|? status -ne 'verified'|Sort-Object file,lang)
if((($reserved|%{"$($_.file)|$($_.lang)"}) -join ',') -ne '238.json|en,238.json|pt'){throw 'reserves'}
$out=(($all|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$p="$dir/runtime-coverage.csv"
if($Apply -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
if((ReadText $p) -cne $out){throw 'inventory file'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot58 verified ordinary=81 new_explicit=5 written_guard=4 XML=$xmlCount final passed methods=$total markers=9 coverage=520/522 special=12/12"
"Inventory $(Hash $p)"
