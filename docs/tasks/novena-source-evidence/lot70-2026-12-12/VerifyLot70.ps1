param([string[]]$Runs=@('first','corrected'),[string]$PassedRun='corrected')
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot70-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
$expected=@('NovenaLot70Test','NovenaLot70UiTest','NovenaLot69Test','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaLot69UiTest')|%{"com.example.$_"}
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
$assembled=@($Runs|?{(ReadText "$dir/gradle-$_.txt") -match '(?m)^command=.*:app:assembleDebug ' -and (ReadText "$dir/gradle-$_.txt") -match '(?m)^exit_code=0\r?$'})
if(!$assembled.Count -or (ReadText "$dir/gradle-$($Runs[-1]).txt") -notmatch '(?m)^exit_code=0\r?$'){throw 'successful assembly / last run'}
$model=([xml](ReadText "$dir/xml-$PassedRun/TEST-com.example.NovenaLot70Test.xml")).testsuite
$marks=@($model.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'LOT70_*,*'})
$csv=@((ReadText "$dir/markers-$PassedRun.csv") -split '\r?\n'|?{$_ -like 'LOT70_*,*'})
if($marks.Count -ne 16 -or ($marks -join $nl) -cne ($csv -join $nl)){throw 'markers'}
$want=@()
foreach($spec in @(@{file='heading-evidence.csv';marker='LOT70_HEADING';kind='written_heading'},@{file='reference-evidence.csv';marker='LOT70_REFERENCE';kind='source_destination'})){
 $rows=@(Import-Csv "$dir/$($spec.file)" -Encoding UTF8)
 foreach($g in ($rows|Group-Object file,id,lang)){
  $r=$g.Group[0];$days=@($g.Group.day|Sort-Object -Unique).Count
  $want+="$( $spec.marker),$($r.file),$($r.id),$($r.lang),$days,$($spec.kind)"
 }
}
if((($want|Sort-Object) -join $nl) -cne (($marks|Sort-Object) -join $nl)){throw 'marker reconciliation'}
if((ReadText "$dir/gradle-first.txt") -notmatch '(?m)^exit_code=1\r?$' -or (ReadText "$dir/gradle-first.txt") -notmatch '(?m)^xml_count=0\r?$' -or (Hash "$dir/compile-first.log.txt") -ne '90dd1e567b9fcfc68d0f9459858b5cfd170abe63a2fff02e5f437bfac189c735' -or (ReadText "$dir/compile-first.log.txt") -notmatch 'Redeclaration:'){throw 'first compile evidence'}
foreach($n in 'lot70-goretti-es-litany-heading','lot70-goretti-pt-litany-heading','lot70-dymphna-en-source'){if(!(Test-Path "$dir/captures-$PassedRun/$n.png")){throw "missing capture $n"}}
if([int]$final['com.example.NovenaLot70UiTest'].row.tests -ne 2 -or [int]$final['com.example.NovenaLot69UiTest'].row.tests -ne 3){throw 'UI regression'}
& ([scriptblock]::Create((ReadText "$dir/CorrectReference.ps1"))) -Verify
& ([scriptblock]::Create((ReadText "$dir/GenerateHeadings.ps1")))
& ([scriptblock]::Create((ReadText "$dir/ReconcileResidual.ps1")))
& ([scriptblock]::Create((ReadText "docs/tasks/novena-source-evidence/lot69-2026-12-12/VerifyLot69.ps1")))
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot70 verified: 135 heading, 9 corrected source day-languages; XML=$xmlCount final methods=$total classes=$($final.Count) captures=$captureCount; markers=16"
