param([switch]$Apply,[Parameter(Mandatory=$true)][string]$PassedRun)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot68-2026-12-12'
$prev='docs/tasks/novena-source-evidence/lot67-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
if($PassedRun -notmatch '^[a-zA-Z0-9_-]+$'){throw 'invalid run'}
if((ReadText "$dir/gradle-$PassedRun.txt") -notmatch '(?m)^exit_code=0\r?$'){throw 'no successful run'}
if((Hash "$prev/duration-coverage.csv") -ne 'd486ac68b71f5e93fdec57981b7c03602a63ec644a6cd9a6606c2868d0f96e03' -or (Hash "$prev/outside-counter-inventory.csv") -ne '9a268dd187b46bdbd56dc49f0396fb7a1ee86de1cc5c4c51c4b5ee5d50ec075c'){throw 'historic inventory'}
$model="$dir/xml-$PassedRun/TEST-com.example.NovenaLot68Test.xml";$ui="$dir/xml-$PassedRun/TEST-com.example.NovenaLot68UiTest.xml"
foreach($p in $model,$ui){$t=([xml](ReadText $p)).testsuite;if($t.tests -lt 3 -or $t.failures -ne '0' -or $t.errors -ne '0' -or $t.skipped -ne '0'){throw 'failed evidence'}}
$mark=@(([xml](ReadText $model)).testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'LOT68_WRITTEN,*'})
if($mark.Count -ne 1 -or $mark[0] -cne 'LOT68_WRITTEN,003.json,novena-a-la-inmaculada-concepcion,es,9,written_guard'){throw 'marker'}
$audit=@(Import-Csv "$dir/body-evidence.csv" -Encoding UTF8)
if($audit.Count -ne 9 -or ($audit.day -join ',') -ne '1,2,3,4,5,6,7,8,9' -or @($audit|?{$_.file -ne '003.json' -or $_.lang -ne 'es' -or $_.id -ne 'novena-a-la-inmaculada-concepcion' -or $_.kind -ne 'written_guard' -or $_.anchor -ne '5' -or $_.steps -ne 'H' -or $_.written -ne '6'}).Count){throw 'audit'}
$rows=@(Import-Csv "$prev/duration-coverage.csv" -Encoding UTF8)
$outside=@(Import-Csv "$prev/outside-counter-inventory.csv" -Encoding UTF8)
if($rows.Count -ne 610 -or $outside.Count -ne 158){throw 'baseline counts'}
if(@($rows|?{$_.file -eq '003.json' -and $_.lang -eq 'es'}).Count){throw 'already included'}
$r=@($outside|?{$_.file -eq '003.json' -and $_.id -eq 'novena-a-la-inmaculada-concepcion' -and $_.lang -eq 'es' -and $_.actual_days -eq '9' -and $_.status -eq 'outside_counter_inventory'})
if($r.Count -ne 1){throw 'outside identity'}
$outside=@($outside|?{!($_.file -eq '003.json' -and $_.lang -eq 'es')})
$rows+=[pscustomobject][ordered]@{file='003.json';id=$r[0].id;lang='es';recorded_days=9;actual_days=9;duration='ordinary';status='verified';kind='written_guard';source='lot68';evidence="original XML LOT68_WRITTEN; model SHA256 $(Hash $model); UI SHA256 $(Hash $ui)"}
$ordinary=@($rows|? duration -eq 'ordinary');$special=@($rows|? duration -eq 'special');$verified=@($rows|? status -eq 'verified');$reserved=@($rows|? status -eq 'reserved')
if($ordinary.Count -ne 591 -or @($ordinary|? status -ne 'verified').Count -or $special.Count -ne 20 -or $verified.Count -ne 609 -or $reserved.Count -ne 2 -or $outside.Count -ne 157 -or ($verified|Measure-Object actual_days -Sum).Sum -ne 6621 -or ($reserved|Measure-Object actual_days -Sum).Sum -ne 550 -or @($reserved|?{$_.file -ne '238.json' -or $_.lang -notin @('en','pt')}).Count){throw 'effective inventory'}
$all=$rows+$outside
if($all.Count -ne 768 -or @($all|Group-Object file,lang|? Count -ne 1).Count -or @($outside|? status -eq 'contextual_link_verified').Count -ne 2){throw 'partition'}
foreach($pair in @(@{name='duration-coverage.csv';data=$rows},@{name='outside-counter-inventory.csv';data=$outside})){
 $p="$dir/$($pair.name)";$out=(($pair.data|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
 if($Apply -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
 if((ReadText $p) -cne $out){throw "inventory mismatch $p"}
 "$p $(Hash $p)"
}
'Ordinary 591/591; special 18/20; 609/611 ritual pairs; 6621 verified days; 550 reserved; 157 outside including 2 contextual links; universe 768'
