param([string[]]$Runs=@('first','retry'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot66-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}

& ([scriptblock]::Create((ReadText "docs/tasks/novena-source-evidence/lot65-2026-12-12/VerifyLot65.ps1"))) -Runs @('first')
& ([scriptblock]::Create((ReadText "$dir/ReviewProtection.ps1"))) -Verify
& ([scriptblock]::Create((ReadText "$dir/VerifyProtectionLoci.ps1")))
& ([scriptblock]::Create((ReadText "$dir/InventoryReservations.ps1")))
$audit=@(Import-Csv "$dir/body-evidence.csv" -Encoding UTF8)
if($audit.Count -ne 54 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'audit count'}
$expected=@('NovenaLot66ProtectionTest','NovenaLot66ProtectionUiTest','NovenaReaderDockRegressionTest','NovenaLot63ContextUiTest','NovenaG2CalendarUiTest','NovenaIndexJourneyTest','NovenaRosaryGuideJourneyTest','NovenaLot65BodiesTest','NovenaLot64SequencesUiTest','NovenaPrayerCounterUiTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaProgressTest','BackupCoreTest','ReminderIntentTest')|%{"com.example.$_"}
$final=@{};$xmlCount=0;$runSeen=@{}
foreach($run in $Runs){
 if($run -notmatch '^[a-zA-Z0-9_-]+$' -or $runSeen.ContainsKey($run)){throw 'invalid or duplicate run'}
 $runSeen[$run]=$true
 $log=ReadText "$dir/gradle-$run.txt"
 $capdir="$dir/captures-$run"
 if(Test-Path $capdir){
  $cap=@(Import-Csv "$capdir/captures.csv" -Encoding UTF8)
  $start=[DateTime]::Parse(([regex]::Match($log,'(?m)^start_utc=(.+)\r?$')).Groups[1].Value).ToUniversalTime()
  $end=[DateTime]::Parse(([regex]::Match($log,'(?m)^end_utc=(.+)\r?$')).Groups[1].Value).ToUniversalTime()
  if($cap.Count -ne @(Get-ChildItem $capdir -File -Filter '*.png').Count -or @($cap|Group-Object file|? Count -ne 1).Count){throw 'capture inventory'}
  foreach($img in $cap){
   $p="$capdir/$($img.file)"
   $date=[DateTime]::Parse($img.last_write_utc).ToUniversalTime()
   if($img.file -notmatch '^[a-zA-Z0-9_-]+\.png$' -or (Hash $p) -ne $img.sha256 -or (Get-Item $p).Length -ne [long]$img.bytes -or $date -lt $start -or $date -gt $end){throw "capture $p"}
  }
 }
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
$entry=$final['com.example.NovenaLot66ProtectionTest']
$xml=$entry.path
$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'LOT66_CONTEXT,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|?{$_ -like 'LOT66_CONTEXT,*'})
if($markers.Count -ne 6 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers'}
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 $a=@($audit|?{$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id})
 if($r.kind -ne 'prior_protection' -or $r.days -ne '9' -or $a.Count -ne 9 -or ($a.day -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'audit marker'}
}
if((ReadText "$dir/gradle-$($Runs[-1]).txt") -notmatch '(?m)^exit_code=0\r?$'){throw 'last run did not pass'}
if(!(@($Runs|%{ReadText "$dir/gradle-$_.txt"}) -match '(?m)^command=.*:app:assembleDebug ')){throw 'assembly evidence'}
if(@($audit | Group-Object file,lang | ? Count -ne 9).Count -or @($audit | Group-Object file,lang).Count -ne 6){throw 'context inventory'}; if(@(Import-Csv "$dir/markers-$($entry.run).csv" | Group-Object file,lang | ? Count -ne 1).Count){throw 'duplicate context marker'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot66 verified: 54 prior-context day-languages; ritual inventory unchanged; XML=$xmlCount final passed methods=$total markers=6"
