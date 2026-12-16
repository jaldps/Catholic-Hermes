param([switch]$Apply,[Parameter(Mandatory=$true)][string]$PassedRun)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot67-2026-12-12'
$prev='docs/tasks/novena-source-evidence/lot65-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
if($PassedRun -notmatch '^[a-zA-Z0-9_-]+$'){throw 'invalid run'}
if((ReadText "$dir/gradle-$PassedRun.txt") -notmatch '(?m)^exit_code=0\r?$'){throw 'no successful run'}
if((Hash "$prev/duration-coverage.csv") -ne '31d2e8db029ed6d80059ad6facf7bc501d06c6fe8b29f49815d8628995fd610d' -or
 (Hash "$prev/outside-counter-inventory.csv") -ne '69f22476781bcb06617c6d74f624547266a19033181ebfa91bfd8c509ad0e213' -or
 (Hash "$prev/contextual-links.csv") -ne '306d722320b45b673a770d9f61a2c270b6b8d22099a27fb0566ace98abc220c5'){throw 'historic inventory'}
$model="$dir/xml-$PassedRun/TEST-com.example.NovenaLot67SegmentsTest.xml"
$ui="$dir/xml-$PassedRun/TEST-com.example.NovenaLot67SegmentsUiTest.xml"
foreach($p in $model,$ui){
 $x=[xml](ReadText $p);$t=$x.testsuite
 if([int]$t.tests -lt 1 -or $t.failures -ne '0' -or $t.errors -ne '0' -or $t.skipped -ne '0'){throw 'failed segment evidence'}
}
$marks=@(([xml](ReadText $model)).testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'LOT67_SEGMENTS,*'})
$expected=@('es','en','pt'|%{"LOT67_SEGMENTS,024.json,novena-a-maria-desatanudos,$_,9,manual_segmented_decades"})
if((($marks|Sort-Object)-join $nl) -cne (($expected|Sort-Object)-join $nl)){throw 'markers'}
$audit=@(Import-Csv "$dir/body-evidence.csv" -Encoding UTF8)
$rows=@(Import-Csv "$prev/duration-coverage.csv" -Encoding UTF8)
$outside=@(Import-Csv "$prev/outside-counter-inventory.csv" -Encoding UTF8)
if($rows.Count -ne 607 -or $outside.Count -ne 161){throw 'baseline counts'}
foreach($mark in $marks){
 $m=$mark.Split(',');$a=@($audit|?{$_.file -eq $m[1] -and $_.id -eq $m[2] -and $_.lang -eq $m[3]})
 if($a.Count -ne 9 -or ($a.day -join ',') -cne '1,2,3,4,5,6,7,8,9' -or @($a|?{$_.kind -ne $m[5] -or $_.anchors -ne '4,6' -or $_.steps -ne '1,2,3|4,5' -or $_.proper_at -ne '5' -or $_.written}).Count){throw 'audit'}
 if(@($rows|?{$_.file -eq $m[1] -and $_.lang -eq $m[3]}).Count){throw 'already included'}
 $r=@($outside|?{$_.file -eq $m[1] -and $_.id -eq $m[2] -and $_.lang -eq $m[3] -and $_.actual_days -eq '9' -and $_.status -eq 'outside_counter_inventory'})
 if($r.Count -ne 1){throw 'outside identity'}
 $outside=@($outside|?{!($_.file -eq $m[1] -and $_.lang -eq $m[3])})
 $rows+=[pscustomobject][ordered]@{file=$m[1];id=$m[2];lang=$m[3];recorded_days=9;actual_days=9;duration='ordinary';status='verified';kind=$m[5];source='lot67';evidence="original XML LOT67_SEGMENTS; model SHA256 $(Hash $model); UI SHA256 $(Hash $ui)"}
}
$ordinary=@($rows|? duration -eq 'ordinary');$special=@($rows|? duration -eq 'special')
$verified=@($rows|? status -eq 'verified');$reserved=@($rows|? status -eq 'reserved')
if($ordinary.Count -ne 590 -or @($ordinary|? status -ne 'verified').Count -or $special.Count -ne 20 -or $verified.Count -ne 608 -or $reserved.Count -ne 2 -or $outside.Count -ne 158 -or ($verified|Measure-Object actual_days -Sum).Sum -ne 6612 -or ($reserved|Measure-Object actual_days -Sum).Sum -ne 550 -or @($reserved|?{$_.file -ne '238.json' -or $_.lang -notin @('en','pt')}).Count){throw 'effective inventory'}
$all=$rows+$outside
if($all.Count -ne 768 -or @($all|Group-Object file,lang|? Count -ne 1).Count -or @($outside|? status -eq 'contextual_link_verified').Count -ne 2){throw 'partition'}
foreach($pair in @(@{name='duration-coverage.csv';data=$rows},@{name='outside-counter-inventory.csv';data=$outside})){
 $p="$dir/$($pair.name)";$out=(($pair.data|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
 if($Apply -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
 if((ReadText $p) -cne $out){throw "inventory mismatch $p"}
 "$p $(Hash $p)"
}
'Ordinary 590/590; special 18/20; 608/610 ritual pairs; 6612 verified days; 550 reserved; 158 outside including 2 contextual links; universe 768'
