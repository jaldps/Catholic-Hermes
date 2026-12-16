$ErrorActionPreference='Stop'
$dir='docs/tasks/novena-source-evidence/lot49-2026-12-11'
$prior='docs/tasks/novena-source-evidence/lot48-2026-12-11/runtime-coverage.csv'
$expected=@{
 $prior='0d31cc954aa09544a273fd4b5fd8f765083851a713de70b56dfea94db04054a5'
 "$dir/editorial-rituals.csv"='9a038872f44b55e19ff5f186c762156d191b9ab38ff202fbbf411463b6fb34c0'
 "$dir/counted-rubrics.csv"='9644ebf87858730833d8c59f059c872646d444c0a83b2efadcfe30df45ff3944'
 "$dir/test-results-final.csv"='8504f3a781e3bae781ed28cad003f0bc78394e748915d255a9f9193256d31723'
 "$dir/rituals-executed-final.csv"='0814fb41cd96752ec41aaeee12c27a76d241036e3c1d53f05b9c63d8bfbd5783'
}
foreach($path in $expected.Keys){if((Get-FileHash $path).Hash.ToLowerInvariant() -ne $expected[$path]){throw "hash $path"}}
$old=Import-Csv $prior
$results=Import-Csv "$dir/test-results-final.csv"
$ex=Import-Csv "$dir/rituals-executed-final.csv"
if($old.Count -ne 401 -or @($old|Where-Object status -eq 'verified').Count -ne 399 -or $results.Count -ne 11 -or @($results|Where-Object {$_.failures -ne '0' -or $_.errors -ne '0' -or $_.skipped -ne '0'}).Count -or $ex.Count -ne 12){throw 'baseline or results'}
$rows=@($old);$attr=@()
foreach($name in 'editorial-rituals.csv','counted-rubrics.csv'){
 $new=Import-Csv "$dir/$name" -Encoding UTF8
 if($new.Count -ne 54){throw 'rows'}
 foreach($g in ($new|Group-Object id,lang)){
  $r=$g.Group[0]
  $marker=if($r.file -eq '093.json'){'EDITORIAL_ATTRIBUTION'}elseif($r.file -eq '266.json'){'EXPLICIT_HAIL_RITUAL'}else{'COUNTED_RUBRIC'}
  $actual=@($ex|Where-Object {$_.id -eq $r.id -and $_.language -eq $r.lang -and $_.marker -eq $marker})
  if($g.Count -ne 9 -or $actual.Count -ne 1 -or $actual[0].days -ne '9' -or (($g.Group.day|ForEach-Object {[int]$_}|Sort-Object) -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw "not executed $($g.Name)"}
  if($marker -eq 'EDITORIAL_ATTRIBUTION'){
   if(@($rows|Where-Object {$_.id -eq $r.id -and $_.lang -eq $r.lang -and $_.status -eq 'verified'}).Count -ne 1){throw 'existing ritual expected'}
   $attr+=$actual[0]
   continue
  }
  if($rows|Where-Object {$_.id -eq $r.id -and $_.lang -eq $r.lang}){throw 'duplicate'}
  $kind=if($r.file -in '266.json','128.json'){'explicit_count_new'}else{'legacy_count_guarded'}
  $rows+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days='9';kind=$kind;status='verified';lot37='False';evidence='40920 XML: exact body, order, counter, identity, mutations'}
 }
}
if($rows.Count -ne 410 -or @($rows|Where-Object status -eq 'verified').Count -ne 408 -or $attr.Count -ne 3){throw 'coverage totals'}
$nl=[string][char]10
[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),(($rows|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl,(New-Object Text.UTF8Encoding($false)))
$rows|Group-Object kind,status|Select-Object Count,Name
