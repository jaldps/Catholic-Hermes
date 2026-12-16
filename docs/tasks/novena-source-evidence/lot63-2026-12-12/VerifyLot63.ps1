param([string[]]$Runs=@('first','retry'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot63-2026-12-12'
$prev='docs/tasks/novena-source-evidence/lot62-2026-12-12'
$specialDir='docs/tasks/novena-source-evidence/lot59-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}

& ([scriptblock]::Create((ReadText "$prev/VerifyLot62.ps1"))) -Runs @('first','retry')
& ([scriptblock]::Create((ReadText "$dir/ReviewContext.ps1"))) -Verify
$audit=@(Import-Csv "$dir/body-evidence.csv" -Encoding UTF8)
if($audit.Count -ne 81 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'audit count'}
$expected=@('NovenaLot63ContextTest','NovenaLot63ContextUiTest','NovenaCountedRubricsTest','NovenaEditorialLanguageTest','NovenaDivineChildRepairTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaEditorialCorrectionTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaProgressTest','NovenaProvenanceUiTest')|%{"com.example.$_"}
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
$entry=$final['com.example.NovenaLot63ContextTest'];$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'LOT63_CONTEXT,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|?{$_ -like 'LOT63_CONTEXT,*'})
if($markers.Count -ne 9 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers'}
$markerRows=@(Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)
if(@($markerRows|Group-Object file,lang|? Count -ne 1).Count -ne 0){throw 'duplicate markers'}
foreach($r in $markerRows){
 $rows=@($audit|?{$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id})
 if($r.marker -ne 'LOT63_CONTEXT' -or $r.days -ne '9' -or $rows.Count -ne 9 -or ($rows.day -join ',') -ne '1,2,3,4,5,6,7,8,9' -or [int]$r.contexts -ne @($rows|? prior_context -eq 'True').Count -or [int]$r.loci -ne ($rows|%{[int]$_.edits}|Measure-Object -Sum).Sum){throw 'marker identity'}
}
if(($markerRows|%{[int]$_.contexts}|Measure-Object -Sum).Sum -ne 41 -or ($markerRows|%{[int]$_.loci}|Measure-Object -Sum).Sum -ne 20){throw 'totals'}
$old=@(Import-Csv "$prev/runtime-coverage.csv" -Encoding UTF8)
$special=@(Import-Csv "$specialDir/special-duration-coverage.csv" -Encoding UTF8)
if($old.Count -ne 582 -or @($old|? status -eq 'verified').Count -ne 580 -or (Hash "$prev/runtime-coverage.csv") -ne '8e614d539db72d67891544870ea84da6baa66115515e1d8e5cc0f4440a78b81e'){throw 'ordinary inventory'}
if($special.Count -ne 18 -or (Hash "$specialDir/special-duration-coverage.csv") -ne 'd5eecb4d62dac911cd4f8d71b5360697e0bd92a9e7ab98f6d644ef0b46bc142e' -or @(($old+$special)|Group-Object file,lang|? Count -ne 1).Count){throw 'special inventory'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot63 verified 81 day-language bodies, 41 contexts, 20 loci, XML=$xmlCount final passed methods=$total markers=9; ritual inventory unchanged 580/582, special=18/18"
