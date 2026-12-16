param([switch]$Apply,[string]$PassedXml='')
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot65-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
$historical='docs/tasks/novena-source-evidence/lot64-2026-12-12/runtime-coverage.csv'
$special='docs/tasks/novena-source-evidence/lot59-2026-12-12/special-duration-coverage.csv'
if((Hash $historical) -ne '68d9ba099dd7ca691b09be4f0f795c58f4d4997c43a68171652106b613d13c11' -or (Hash $special) -ne 'd5eecb4d62dac911cd4f8d71b5360697e0bd92a9e7ab98f6d644ef0b46bc142e'){throw 'historical inventories'}
$old=@(Import-Csv $historical -Encoding UTF8);$extended=@(Import-Csv $special -Encoding UTF8)
if($old.Count -ne 588 -or $extended.Count -ne 18){throw 'historical counts'}
$index=ReadText "$base/index.json"|ConvertFrom-Json
$protected=@('012.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json')
$matrix=@(Import-Csv 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv' -Encoding UTF8)
if($index.Count -ne 264 -or @($index|Group-Object id|? Count -ne 1).Count -or @($index|Group-Object bodyFile|? Count -ne 1).Count -or $matrix.Count -ne 792 -or @($matrix|Group-Object archivo,idioma|? Count -ne 1).Count){throw 'universe'}
$entries=@{};$durations=@{}
foreach($i in $index){
 $entries[$i.bodyFile]=$i
 $mr=@($matrix|? archivo -eq $i.bodyFile)
 if($mr.Count -ne 3 -or @($mr|?{$_.id -cne $i.id -or $_.idioma -notin @('es','en','pt') -or $_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw "matrix $($i.bodyFile)"}
 if($i.bodyFile -in $protected){continue}
 $a=ReadText "$base/$($i.bodyFile)"|ConvertFrom-Json
 $days=@($a.days)
 if(!$days.Count -or ($days.dayNumber -join ',') -cne ($i.dayNumbers -join ',')){throw "day identity $($i.bodyFile)"}
 $durations[$i.bodyFile]=$days.Count
}
if($durations.Count -ne 256 -or @($matrix|? archivo -in $protected).Count -ne 24){throw 'exclusions'}
$rows=@();$keys=@{}
foreach($source in @(@{name='lot64';data=$old},@{name='lot59-special';data=$extended})){
 foreach($r in $source.data){
  $k="$($r.file)|$($r.lang)"
  if($keys.ContainsKey($k) -or !$durations.ContainsKey($r.file) -or $entries[$r.file].id -cne $r.id -or $r.lang -notin @('es','en','pt') -or $r.status -notin @('verified','reserved')){throw "inventory key $k"}
  $keys[$k]=$true
  $actual=$durations[$r.file]
  if([int]$r.days -ne $actual -and $r.status -eq 'verified'){throw "verified duration $k"}
  $rows+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;recorded_days=$r.days;actual_days=$actual;duration=if($actual -eq 9){'ordinary'}else{'special'};status=$r.status;kind=$r.kind;source=$source.name;evidence=$r.evidence}
 }
}
$links=@()
if($PassedXml){
 $x=[xml](ReadText $PassedXml);$t=$x.testsuite
 if($t.name -cne 'com.example.NovenaLot65BodiesTest' -or $t.tests -ne '2' -or $t.failures -ne '0' -or $t.errors -ne '0' -or $t.skipped -ne '0'){throw 'lot65 not passed'}
 $marks=@($t.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'LOT65_*'})
 $expected=@('LOT65_SEQUENCE,015.json,novena-a-la-virgen-del-carmen,es,9,written_guard','LOT65_GUIDE,016.json,novena-a-la-virgen-del-rosario,en,9,contextual_rosary_link','LOT65_GUIDE,016.json,novena-a-la-virgen-del-rosario,pt,9,contextual_rosary_link')
 if((($marks|Sort-Object) -join $nl) -cne (($expected|Sort-Object) -join $nl)){throw 'lot65 markers'}
 foreach($mark in $marks){
  $v=$mark.Split(',');$k="$($v[1])|$($v[3])"
  if($keys.ContainsKey($k) -or $durations[$v[1]] -ne 9 -or $entries[$v[1]].id -cne $v[2]){throw "lot65 key $k"}
  $r=[pscustomobject][ordered]@{file=$v[1];id=$v[2];lang=$v[3];recorded_days=$v[4];actual_days=9;duration='ordinary';status='verified';kind=$v[5];source='lot65';evidence="original XML $($v[0]); SHA256 $(Hash $PassedXml)"}
  if($v[0] -eq 'LOT65_SEQUENCE'){$rows+=$r;$keys[$k]=$true}else{$links+=$r}
 }
}
$outside=@()
foreach($i in $index|? bodyFile -notin $protected){
 foreach($l in 'es','en','pt'){
  $k="$($i.bodyFile)|$l"
  if(!$keys.ContainsKey($k)){
   $outside+=[pscustomobject][ordered]@{file=$i.bodyFile;id=$i.id;lang=$l;actual_days=$durations[$i.bodyFile];status=if(@($links|?{$_.file -eq $i.bodyFile -and $_.lang -eq $l}).Count){'contextual_link_verified'}else{'outside_counter_inventory'}}
  }
 }
}
if($rows.Count+$outside.Count -ne 768){throw 'partition'}
$ordinary=@($rows|? duration -eq 'ordinary');$specialRows=@($rows|? duration -eq 'special')
$ov=@($ordinary|? status -eq 'verified');$sv=@($specialRows|? status -eq 'verified');$sr=@($specialRows|? status -eq 'reserved')
if($ordinary.Count -ne $(if($PassedXml){587}else{586}) -or $ov.Count -ne $ordinary.Count -or $specialRows.Count -ne 20 -or $sv.Count -ne 18 -or $sr.Count -ne 2 -or @($sr|?{$_.file -ne '238.json' -or $_.actual_days -ne 275}).Count){throw 'duration reconciliation'}
if(($sv|Measure-Object actual_days -Sum).Sum -ne 1302 -or ($sr|Measure-Object actual_days -Sum).Sum -ne 550){throw 'special days'}
if($PassedXml -and $links.Count -ne 2){throw 'links'}
if($Apply -and !$PassedXml){throw 'cannot publish inventory before evidence'}
if($PassedXml){
 foreach($pair in @(@{name='duration-coverage.csv';data=$rows},@{name='contextual-links.csv';data=$links},@{name='outside-counter-inventory.csv';data=$outside})){
  $p="$dir/$($pair.name)";$out=(($pair.data|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
  if($Apply -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
  if((ReadText $p) -cne $out){throw "reconciliation mismatch $p"}
 }
}
"ordinary=$($ov.Count)/$($ordinary.Count) special=$($sv.Count)/$($specialRows.Count) special days=1302 reserved days=550 outside=$($outside.Count) links=$($links.Count) universe=768 exclusions=24"
$rows|?{[int]$_.recorded_days -ne $_.actual_days}|Format-Table file,lang,recorded_days,actual_days,status
