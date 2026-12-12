param([string]$Run='first',[string[]]$Classes=@('NovenaReviewedSequencesTest','NovenaReviewedSequencesUiTest','NovenaResidualRitualsTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaPhase3Lot07Test','NovenaPhase3Lot09Test','NovenaPhase2Lot04Test','NovenaPhase3Lot13Test','NovenaEditorialCorrectionTest','NovenaProgressTest','NovenaRosaryGuideJourneyTest','BackupCoreTest','ReminderIntentTest'),[switch]$TestsOnly)
$ErrorActionPreference='Stop'
$dir='docs/tasks/novena-source-evidence/lot59-2026-12-12'
$dest="$dir/xml-$Run"
if(Test-Path $dest){throw 'Evidence directory already exists'}
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$mutex=New-Object System.Threading.Mutex($false,'Global\CatholicHermesGradle')
$locked=$false
try{
 try{$locked=$mutex.WaitOne()}catch [System.Threading.AbandonedMutexException]{$locked=$true}
 if(!$locked){throw 'No Gradle lock'}
 $start=[DateTime]::UtcNow
 $arguments=@()
 if(!$TestsOnly){$arguments+=':app:assembleDebug'}
 $arguments+=':app:testDebugUnitTest'
 foreach($c in $Classes){$arguments+=@('--tests',"com.example.$c")}
 $arguments+=@('--no-configuration-cache','--max-workers=1','--console=plain')
 & .\gradlew.bat @arguments
 $code=$LASTEXITCODE
 $rows=@();$markers=@()
 New-Item -ItemType Directory -Path $dest|Out-Null
 foreach($c in $Classes){
  $f="app/build/test-results/testDebugUnitTest/TEST-com.example.$c.xml"
  if(!(Test-Path $f)){continue}
  if((Get-Item $f).LastWriteTimeUtc -lt $start){continue}
  $target=Join-Path $dest (Split-Path $f -Leaf)
  Copy-Item -LiteralPath $f -Destination $target
  $x=[xml][IO.File]::ReadAllText((Resolve-Path $target).Path,$u)
  $t=$x.testsuite
  $rows+=[pscustomobject][ordered]@{class=$t.name;tests=$t.tests;failures=$t.failures;errors=$t.errors;skipped=$t.skipped;timestamp=$t.timestamp;xml_sha256=(Get-FileHash $target).Hash.ToLowerInvariant()}
  $node=$t.SelectSingleNode('system-out')
  if($node){$markers+=@($node.InnerText -split '\r?\n'|?{$_ -like 'REVIEWED_SEQUENCE,*'})}
 }
 if($rows.Count){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/test-results-$Run.csv"),(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl,$u)}
 if($markers.Count){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/markers-$Run.csv"),('marker,file,id,lang,days,kind'+$nl+($markers -join $nl)+$nl),$u)}
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/gradle-$Run.txt"),("start_utc="+$start.ToString('o')+$nl+"end_utc="+[DateTime]::UtcNow.ToString('o')+$nl+"exit_code=$code"+$nl+"command=gradlew.bat "+($arguments -join ' ')+$nl+"xml_count="+$rows.Count+$nl),$u)
 $rows|Format-Table -AutoSize
 "Gradle exit=$code XML=$($rows.Count) markers=$($markers.Count)"
 if($code -eq 0 -and $rows.Count -ne $Classes.Count){throw 'Missing fresh XML despite Gradle success'}
}finally{if($locked){$mutex.ReleaseMutex()};$mutex.Dispose()}
exit $code
