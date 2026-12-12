$ErrorActionPreference='Stop'
$dir='docs/tasks/novena-source-evidence/lot48-2026-12-11'
$prior='docs/tasks/novena-source-evidence/lot47-2026-12-11/runtime-coverage.csv'
if((Get-FileHash $prior).Hash.ToLowerInvariant() -ne '6acef19b75bc6a8b124c805a3b6498d7b153e50f6da21cab1d93138a9c419b39'){throw 'prior coverage'}
if((Get-FileHash "$dir/additional-packed-cycles.csv").Hash.ToLowerInvariant() -ne '90e3853c144b9b06c235d03a6a33028cb63d42459a5a1c8368fb4ec101798438'){throw 'reviewed fingerprints'}
if((Get-FileHash "$dir/additional-packed-executed.csv").Hash.ToLowerInvariant() -ne '16fa89d063d3efa185e3941a63c0cc360ec7d63182ee1f839b2ef49e30a9e424'){throw 'executed markers'}
if((Get-FileHash "$dir/test-results-first.csv").Hash.ToLowerInvariant() -ne 'a9e85fd63fc4001791980258aa942ff998547051eca87f50463cf9ace9592abd'){throw 'test results'}
$old=Import-Csv $prior
$new=Import-Csv "$dir/additional-packed-cycles.csv"
$ex=Import-Csv "$dir/additional-packed-executed.csv"
$test=Import-Csv "$dir/test-results-first.csv" | Where-Object class -eq 'com.example.NovenaAdditionalPackedCyclesTest'
if($test.tests -ne '1' -or $test.failures -ne '0' -or $test.errors -ne '0' -or $test.skipped -ne '0'){throw 'packed execution failed'}
if($old.Count -ne 392 -or @($old|Where-Object status -eq 'verified').Count -ne 390 -or $new.Count -ne 81 -or $ex.Count -ne 9){throw 'counts'}
$rows=@($old)
foreach($g in @($new|Group-Object id,lang)){
 $r=$g.Group[0]
 $actual=@($ex|Where-Object {$_.id -eq $r.id -and $_.language -eq $r.lang -and $_.marker -eq 'ADDITIONAL_PACKED_CYCLE'})
 if($g.Count -ne 9 -or $actual.Count -ne 1 -or $actual[0].days -ne '9' -or (($g.Group.day|ForEach-Object {[int]$_}|Sort-Object) -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw ('unverified '+$g.Name)}
 if($rows|Where-Object {$_.id -eq $r.id -and $_.lang -eq $r.lang}){throw 'duplicate'}
 $rows+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days='9';kind='packed_literal';status='verified';lot37='False';evidence='43511 XML NovenaAdditionalPackedCyclesTest: 9 days, counter, audio, identity, mutations'}
}
if($rows.Count -ne 401 -or @($rows|Where-Object status -eq 'verified').Count -ne 399){throw 'inventory total'}
[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),(($rows|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n",(New-Object Text.UTF8Encoding($false)))
$rows|Group-Object kind,status|Select-Object Count,Name
