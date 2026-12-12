$ErrorActionPreference='Stop'
$base='docs/tasks/novena-source-evidence'
$dest="$base/lot45-2026-12-11"
$utf8=New-Object Text.UTF8Encoding($false)
function Write-Lf($path,$value){[IO.File]::WriteAllText((Join-Path (Get-Location) $path),($value -replace "`r`n","`n"),$utf8)}
$queue=@(Import-Csv "$base/lot37-2026-12-11/ritual-queue.csv")
$keys=@{}
foreach($q in $queue){$keys["$($q.file)|$($q.lang)"]=$true}
$inventory=@()
foreach($lot in 38,40){
 $name=if($lot -eq 38){'reviewed-closings.csv'}else{'reviewed-contexts.csv'}
 foreach($r in Import-Csv "$base/lot$lot-2026-12-11/$name"){
  $inventory += [pscustomobject]@{file=$r.file;id=$r.id;lang=$r.lang;days=[int]$r.days;kind='exact_table';status='verified';lot37=$keys.ContainsKey("$($r.file)|$($r.lang)");evidence="lot$lot/$name; current NovenaReviewedClosingCyclesTest"}
 }
}
$v=@(Import-Csv "$base/lot44-2026-12-11/variant-cycles.csv")
if($v.Count -ne 72 -or @($v.body_sha256|Sort-Object -Unique).Count -ne 24){throw 'variant rows or hashes'}
foreach($group in $v|Group-Object file,lang){
 $r=$group.Group[0]
 if($group.Count -ne 9){throw 'variant days'}
 $inventory += [pscustomobject]@{file=$r.file;id=$r.id;lang=$r.lang;days=9;kind='literal_variant';status='verified';lot37=$keys.ContainsKey("$($r.file)|$($r.lang)");evidence='lot44/variant-cycles.csv; current NovenaVariantCyclesTest'}
}
$b=@(Import-Csv "$dest/body-evidence-060.csv")
if($b.Count -ne 27){throw 'Brendan rows'}
foreach($group in $b|Group-Object file,lang){
 $r=$group.Group[0]
 if($r.file -ne '060.json' -or $group.Count -ne 9 -or @($group.Group.day|Sort-Object -Unique).Count -ne 9){throw 'Brendan identity'}
 $inventory += [pscustomobject]@{file=$r.file;id=$r.id;lang=$r.lang;days=9;kind='exact_table';status='verified';lot37=$keys.ContainsKey("$($r.file)|$($r.lang)");evidence='lot45/body-evidence-060.csv; current NovenaBrendanAttributionTest and NovenaReviewedClosingCyclesTest'}
}
$xmlDir='app/build/test-results/testDebugUnitTest'
$classes=@('NovenaAssetIntegrityTest','NovenaExactCycleCoverageTest','NovenaNarrationTest','NovenaBrendanAttributionTest','NovenaEditorialLanguageTest','NovenaPrayerCountersTest','NovenaProvenanceTest','NovenaReviewedClosingCyclesTest','NovenaVariantCyclesTest')
$tests=@()
foreach($c in $classes){
 $path="$xmlDir/TEST-com.example.$c.xml";$x=[xml](Get-Content $path -Raw);$s=$x.testsuite
 if([int]$s.failures+[int]$s.errors+[int]$s.skipped -ne 0){throw "failed $c"}
 $tests += [pscustomobject]@{class=$s.name;tests=[int]$s.tests;failures=[int]$s.failures;errors=[int]$s.errors;skipped=[int]$s.skipped;timestamp=$s.timestamp;xml_sha256=(Get-FileHash $path).Hash.ToLowerInvariant()}
}
if(($tests|Measure-Object tests -Sum).Sum -ne 30){throw 'test count'}
$x=[xml](Get-Content "$xmlDir/TEST-com.example.NovenaExactCycleCoverageTest.xml" -Raw)
$exact=@($x.testsuite.'system-out'.InnerText -split "`n" | Where-Object {$_ -like 'EXACT_CYCLE,*'})
if($exact.Count -ne 68){throw 'outside table count'}
foreach($line in $exact){
 $a=$line.Trim() -split ','
 $status=if($a[5] -eq $a[6] -and $a[4] -eq $a[7]){'verified'}else{'reserved'}
 $inventory += [pscustomobject]@{file=$a[1];id=$a[2];lang=$a[3];days=[int]$a[4];kind='exact_outside_table';status=$status;lot37=$keys.ContainsKey("$($a[1])|$($a[3])");evidence="current XML: cycles=$($a[5]); counted=$($a[6]); narratedDays=$($a[7])"}
}
if($inventory.Count -ne 356 -or @($inventory|Group-Object file,lang|Where-Object Count -ne 1).Count){throw 'inventory keys'}
if(@($inventory|Where-Object status -eq verified).Count -ne 354){throw 'coverage'}
if(@($inventory|Where-Object {$_.lot37 -and $_.status -eq 'verified'}).Count -ne 283 -or @($inventory|Where-Object lot37).Count -ne 285){throw 'queue mismatch'}
Write-Lf "$dest/runtime-coverage.csv" ((($inventory|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n")
Write-Lf "$dest/test-results.csv" ((($tests|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n")
$inventory|Group-Object kind,status|Select-Object Name,Count
$inventory|Where-Object status -eq reserved|Format-Table file,lang,days
Get-FileHash "$dest/runtime-coverage.csv","$dest/test-results.csv"|Format-List
