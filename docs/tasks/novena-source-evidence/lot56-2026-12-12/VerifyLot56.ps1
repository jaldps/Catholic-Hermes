param([switch]$Apply,[string[]]$Runs=@('first'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot56-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
& ([scriptblock]::Create((ReadText 'docs/tasks/novena-source-evidence/lot55-2026-12-12/VerifyLot55.ps1')))
$asset='app/src/main/assets/novenas/164.json'
$hashes=@{
 $asset='475ebdee799fa0798e2a25bb4e8254c52cb23011d1a2a46c20d540d1a46745b8'
 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'='4532921c64a1906567507d1685eba4cdba92e381fe31114d78f43c410deb96bf'
 "$dir/acciones-32.csv"='2805a86be24aabcf1ae754129fc1ec36899eb2c98c80aa2e78b9c6b3c890bff0'
 "$dir/gianna-body-evidence.csv"='9d53f13083d0da63fbf0d848f796d3e09b87368872e8cbfbd136e3a802d32df6'
}
# Lot 60 proves the exact matrix transition from the lot 58 Git blob with Repair272 -Verify.
# Historical lot 56 remains reproducible; no other successor hash is accepted.
foreach($k in $hashes.Keys){
 $accepted=@($hashes[$k])
 if($k -eq 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'){$accepted+=@('a9ec76f053978912bba62a623d734c01d7f20d6e536c8794ba9e29871921e986','39c73fb561d90bd03320c8d3fa7e8452e0b13129ad95bff15d1e5144057b4e33','d0cfcede8934a0223bf1b00b40c3ab66278aee20903ac62e7e42809c6c740111','fa0d3205942e60d794260da5fb1133deef0d48f9e30941f0f46dc7a0bd36d294')}
 if($k -eq 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'){$accepted+='861d6324c86c2ed254c8c31cccedce2c33a24327dad730d0bfe473ecca1503a8'}
 if($k -eq 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'){$accepted+='e5d15c8b70c5f3c86b19f5d9bf0682a1e16824bc6f7b381eaeabb5cf0ff1390d'}
 if((Hash $k) -notin $accepted){throw "hash $k"}
}
$a=ReadText $asset|ConvertFrom-Json
$audit=@(Import-Csv "$dir/gianna-body-evidence.csv" -Encoding UTF8)
if($audit.Count -ne 27 -or @($audit|Group-Object day,lang|? Count -ne 1).Count){throw 'body audit'}
foreach($r in $audit){
 $d=$a.days[[int]$r.day-1];$l=$r.lang
 if($d.dayNumber -ne [int]$r.day -or $l -notin @('es','en','pt') -or !$d.editorialNoteBeforePrayer -or !$d.editorialNote.$l -or !$d.editorialSourceUrls.$l){throw 'day context'}
 foreach($f in 'prayer','meditation','intention'){ $field=if($f -eq 'intention'){'intentionGuidance'}else{$f};if((Sha $d.$field.$l) -ne $r.("${f}_sha256")){throw "body $f"}}
}
$q=@(Import-Csv "$dir/acciones-32.csv" -Encoding UTF8)
if($q.Count -ne 32 -or @($q|? estado -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -ne 18 -or @($q|? estado -eq 'enlace_completo_texto_local_abreviado').Count -ne 14 -or @($q|? permiso -ne 'no_inspeccionado').Count){throw 'queue'}
$final=@{};$xmlCount=0
foreach($run in $Runs){
 foreach($r in (Import-Csv "$dir/test-results-$run.csv" -Encoding UTF8)){
  $p="$dir/xml-$run/TEST-$($r.class).xml"
  if((Hash $p) -ne $r.xml_sha256){throw 'XML hash'}
  $x=[xml](ReadText $p)
  foreach($k in 'tests','failures','errors','skipped'){if($x.testsuite.$k -ne $r.$k){throw 'XML totals'}}
  $final[$r.class]=@{row=$r;path=$p;run=$run};$xmlCount++
 }
}
$expected=@('NovenaGiannaRitualTest','NovenaGiannaRitualUiTest','NovenaPrayerCountersTest','NovenaNarrationTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaRemainingReviewedBodiesTest','NovenaFivePrayerCyclesTest')
if($final.Count -ne $expected.Count){throw 'classes'}
foreach($c in $expected){
 $r=$final["com.example.$c"].row
 if(!$r -or [int]$r.tests -lt 1 -or $r.failures -ne '0' -or $r.errors -ne '0' -or $r.skipped -ne '0'){throw "not passed $c"}
}
$entry=$final['com.example.NovenaGiannaRitualTest'];$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'GIANNA_RITUAL,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|?{$_ -like 'GIANNA_RITUAL,*'})
if($markers.Count -ne 3 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers'}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot55-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
if($old.Count -ne 501 -or @($old|? status -eq 'verified').Count -ne 499){throw 'old inventory'}
$add=@()
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 if($r.file -ne '164.json' -or $r.id -ne 'novena-a-santa-gianna-beretta-molla' -or $r.days -ne '9' -or $r.kind -ne 'expanded_legacy_cycle' -or @($audit|? lang -eq $r.lang).Count -ne 9){throw 'marker identity'}
 $add+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot56 original XML GIANNA_RITUAL; SHA256 $(Hash $xml)"}
}
$all=$old+$add
if($all.Count -ne 504 -or @($all|? status -eq 'verified').Count -ne 502 -or @($all|Group-Object file,lang|? Count -ne 1).Count){throw 'inventory'}
$out=(($all|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),$out,$u)}
if((ReadText "$dir/runtime-coverage.csv") -cne $out){throw 'inventory file'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot56 verified context=27 ritual=27 XML=$xmlCount unique passed methods=$total markers=3 coverage=502/504"
"Inventory $(Hash "$dir/runtime-coverage.csv")"
