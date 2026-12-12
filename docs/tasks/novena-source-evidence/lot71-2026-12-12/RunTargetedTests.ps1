param([string]$Run="first",[string[]]$Classes=@("NovenaLot71Test","NovenaLot71UiTest","NovenaLot70Test","NovenaLot70UiTest","NovenaLot68Test","NovenaLot68UiTest","NovenaReaderDockRegressionTest","NovenaPrayerCountersTest","NovenaNarrationTest","NovenaAssetIntegrityTest","NovenaProvenanceTest"),[switch]$TestsOnly)
$ErrorActionPreference='Stop'
$dir='docs/tasks/novena-source-evidence/lot71-2026-12-12'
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
  if($node){$markers+=@($node.InnerText -split '\r?\n'|?{$_ -like 'LOT71_*,*'})}
 }
 if($rows.Count){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/test-results-$Run.csv"),(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl,$u)}
 if($markers.Count){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/markers-$Run.csv"),('marker,file,id,lang,days,kind'+$nl+($markers -join $nl)+$nl),$u)}
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/gradle-$Run.txt"),("start_utc="+$start.ToString('o')+$nl+"end_utc="+[DateTime]::UtcNow.ToString('o')+$nl+"exit_code=$code"+$nl+"command=gradlew.bat "+($arguments -join ' ')+$nl+"xml_count="+$rows.Count+$nl),$u)
 foreach($capture in @(Get-ChildItem 'app/build/screenshots/novena-r2' -File -Filter '*.png'|?{$_.Name -like 'lot71-*' -or $_.Name -like 'lot70-*' -or $_.Name -like 'lot68-*'}|%{$_.FullName})){
 if((Test-Path $capture) -and (Get-Item $capture).LastWriteTimeUtc -ge $start){
  $capdir="$dir/captures-$Run";New-Item -ItemType Directory -Force -Path $capdir|Out-Null
  $target=Join-Path $capdir (Split-Path $capture -Leaf);Copy-Item -LiteralPath $capture -Destination $target
  [pscustomobject][ordered]@{file=(Split-Path $target -Leaf);bytes=(Get-Item $target).Length;sha256=(Get-FileHash $target).Hash.ToLowerInvariant();last_write_utc=(Get-Item $capture).LastWriteTimeUtc.ToString('o')}|Export-Csv "$capdir/captures.csv" -NoTypeInformation -Encoding UTF8 -Append
 }
 }
 $rows|Format-Table -AutoSize
 "Gradle exit=$code XML=$($rows.Count) markers=$($markers.Count)"
 if($code -eq 0 -and $rows.Count -ne $Classes.Count){throw 'Missing fresh XML despite Gradle success'}
}finally{if($locked){$mutex.ReleaseMutex()};$mutex.Dispose()}
exit $code
