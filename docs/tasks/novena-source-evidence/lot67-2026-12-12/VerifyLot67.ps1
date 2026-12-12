param([string[]]$Runs=@('first','regression'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot67-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
$expected=@('NovenaLot67SegmentsTest','NovenaLot67SegmentsUiTest','NovenaLot67ArtTest','NovenaPhase3Lot23Test','NovenaLot66ProtectionTest','NovenaLot66ProtectionUiTest','NovenaReaderDockRegressionTest','NovenaLot63ContextUiTest','NovenaG2CalendarUiTest','NovenaIndexJourneyTest','NovenaRosaryGuideJourneyTest','NovenaLot65BodiesTest','NovenaLot64SequencesUiTest','NovenaPrayerCounterUiTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaProgressTest','BackupCoreTest','ReminderIntentTest','NovenaRestoredEditionsTest','NovenaCommonRestorationTest','NovenaPhase2OmissionsTest','RosarySessionSaverTest','RosaryPersistenceTest','RetainedNavigationTest')|%{"com.example.$_"}
$final=@{};$seen=@{};$xmlCount=0;$captureCount=0
foreach($run in $Runs){
 if($run -notmatch '^[a-zA-Z0-9_-]+$' -or $seen.ContainsKey($run)){throw 'run identity'}
 $seen[$run]=$true
 $log=ReadText "$dir/gradle-$run.txt"
 $start=[DateTime]::Parse(([regex]::Match($log,'(?m)^start_utc=(.+)\r?$')).Groups[1].Value).ToUniversalTime()
 $end=[DateTime]::Parse(([regex]::Match($log,'(?m)^end_utc=(.+)\r?$')).Groups[1].Value).ToUniversalTime()
 $exit=[regex]::Match($log,'(?m)^exit_code=(\d+)\r?$');$count=[regex]::Match($log,'(?m)^xml_count=(\d+)\r?$')
 if(!$exit.Success -or !$count.Success){throw 'run log'}
 $files=@(if(Test-Path "$dir/xml-$run"){Get-ChildItem "$dir/xml-$run" -File -Filter '*.xml'})
 if($files.Count -ne [int]$count.Groups[1].Value){throw 'XML count'}
 $capdir="$dir/captures-$run"
 if(Test-Path $capdir){
  $cap=@(Import-Csv "$capdir/captures.csv" -Encoding UTF8)
  if($cap.Count -ne @(Get-ChildItem $capdir -File -Filter '*.png').Count -or @($cap|Group-Object file|? Count -ne 1).Count){throw 'capture inventory'}
  foreach($i in $cap){
   $p="$capdir/$($i.file)";$date=[DateTime]::Parse($i.last_write_utc).ToUniversalTime()
   if($i.file -notmatch '^[a-zA-Z0-9_-]+\.png$' -or (Hash $p) -ne $i.sha256 -or (Get-Item $p).Length -ne [long]$i.bytes -or $date -lt $start -or $date -gt $end){throw "capture $p"}
   $captureCount++
  }
 }
 if(!$files.Count){if($exit.Groups[1].Value -eq '0'){throw 'empty success'};continue}
 $rows=@(Import-Csv "$dir/test-results-$run.csv" -Encoding UTF8)
 if($rows.Count -ne $files.Count -or @($rows|Group-Object class|? Count -ne 1).Count){throw 'result inventory'}
 foreach($r in $rows){
  if($r.class -notin $expected){throw "unexpected class $($r.class)"}
  $p="$dir/xml-$run/TEST-$($r.class).xml"
  if((Hash $p) -ne $r.xml_sha256){throw "XML hash $p"}
  $t=([xml](ReadText $p)).testsuite
  if($t.name -cne $r.class -or $t.timestamp -cne $r.timestamp){throw 'XML identity'}
  foreach($k in 'tests','failures','errors','skipped'){if($t.$k -ne $r.$k){throw 'XML totals'}}
  $final[$r.class]=@{row=$r;path=$p;run=$run};$xmlCount++
 }
}
if($final.Count -ne $expected.Count){throw 'classes'}
foreach($c in $expected){$r=$final[$c].row;if(!$r -or [int]$r.tests -lt 1 -or $r.failures -ne '0' -or $r.errors -ne '0' -or $r.skipped -ne '0'){throw "not passed $c"}}
if((ReadText "$dir/gradle-first.txt") -notmatch '(?m)^command=.*:app:assembleDebug ' -or (ReadText "$dir/gradle-first.txt") -notmatch '(?m)^exit_code=0\r?$' -or (ReadText "$dir/gradle-$($Runs[-1]).txt") -notmatch '(?m)^exit_code=0\r?$'){throw 'successful assembly / last run'}
$model=([xml](ReadText "$dir/xml-first/TEST-com.example.NovenaLot67SegmentsTest.xml")).testsuite
$marks=@($model.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'LOT67_SEGMENTS,*'})
$csv=@((ReadText "$dir/markers-first.csv") -split '\r?\n'|?{$_ -like 'LOT67_SEGMENTS,*'})
if($marks.Count -ne 3 -or ($marks -join $nl) -cne ($csv -join $nl)){throw 'markers'}
$art=([xml](ReadText "$dir/xml-first/TEST-com.example.NovenaLot67ArtTest.xml")).testsuite.SelectSingleNode('system-out').InnerText
if($art -notmatch 'LOT67_ART initial_colors=1 settled_colors=160'){throw 'original art observation'}
foreach($n in 'lot67-art-initial','lot67-art-settled','lot67-knots-es-proper','lot67-knots-es-second','lot67-knots-pt-180'){if(!(Test-Path "$dir/captures-first/$n.png")){throw "missing capture $n"}}
& ([scriptblock]::Create((ReadText "$dir/GenerateLot67.ps1")))
& ([scriptblock]::Create((ReadText "$dir/ScanResidualFormulas.ps1")))
& ([scriptblock]::Create((ReadText "$dir/ReconcileSegments.ps1"))) -PassedRun first
& ([scriptblock]::Create((ReadText "$dir/ReviewResidualContext.ps1")))
& ([scriptblock]::Create((ReadText "docs/tasks/novena-source-evidence/lot66-2026-12-12/VerifyLot66.ps1")))
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot67 verified: 27 manual segment day-languages; XML=$xmlCount final methods=$total classes=$($final.Count) captures=$captureCount; markers=3"
