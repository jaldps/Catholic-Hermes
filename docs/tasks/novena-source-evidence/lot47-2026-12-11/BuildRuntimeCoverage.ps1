$ErrorActionPreference='Stop'
$dir='docs/tasks/novena-source-evidence/lot47-2026-12-11'
$prior='docs/tasks/novena-source-evidence/lot45-2026-12-11/runtime-coverage.csv'
if((Get-FileHash $prior).Hash.ToLowerInvariant() -ne '49a1f63ce4987ef8a7666ee5d0c2480cffbca6e342e5b710e7863ee8013899ed'){throw 'prior coverage'}
$old=Import-Csv $prior
$new=Import-Csv "$dir/packed-cycles.csv"
$ex=Import-Csv "$dir/packed-executed.csv"
$test=Import-Csv "$dir/test-results-first.csv" | Where-Object class -eq 'com.example.NovenaPackedCyclesTest'
if($test.tests -ne '1' -or $test.failures -ne '0' -or $test.errors -ne '0' -or $test.skipped -ne '0'){throw 'packed execution failed'}
if($old.Count -ne 356 -or $new.Count -ne 324 -or $ex.Count -ne 36){throw 'counts'}
$rows=@($old)
foreach($g in @($new|Group-Object id,lang)){
 $r=$g.Group[0]
 $actual=@($ex|Where-Object {$_.id -eq $r.id -and $_.lang -eq $r.lang})
 if($g.Count -ne 9 -or $actual.Count -ne 1 -or $actual[0].days -ne '9' -or ($g.Group.day|ForEach-Object {[int]$_}|Sort-Object) -join ',' -ne '1,2,3,4,5,6,7,8,9'){throw ('unverified '+$g.Name)}
 if($rows|Where-Object {$_.id -eq $r.id -and $_.lang -eq $r.lang}){throw 'duplicate'}
 $rows+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days='9';kind='packed_literal';status='verified';lot37='False';evidence='93387 XML NovenaPackedCyclesTest: 9 days, counter, audio, identity, mutations'}
}
if($rows.Count -ne 392 -or @($rows|Where-Object status -eq 'verified').Count -ne 390){throw 'inventory total'}
[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),(($rows|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n",(New-Object Text.UTF8Encoding($false)))
$rows|Group-Object kind,status|Select-Object Count,Name
