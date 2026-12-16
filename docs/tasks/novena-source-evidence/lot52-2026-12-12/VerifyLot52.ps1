param([switch]$Apply,[string[]]$Runs=@('first'))
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot52-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
& ([scriptblock]::Create((ReadText 'docs/tasks/novena-source-evidence/lot51-2026-12-12/VerifyLot51.ps1')))
$a=ReadText "$base/111.json"|ConvertFrom-Json
$e=Import-Csv "$dir/louis-body-evidence.csv" -Encoding UTF8
if($e.Count -ne 27 -or @($e|Group-Object file,day,lang|? Count -ne 1).Count){throw 'Louis rows'}
foreach($r in $e){
 $d=$a.days|? dayNumber -eq ([int]$r.day);$l=$r.lang
 if($r.file -ne '111.json' -or @($d).Count -ne 1 -or (Sha $d.prayer.$l) -ne $r.prayer_sha256 -or (Sha $d.meditation.$l) -ne $r.meditation_sha256 -or (Sha $d.intentionGuidance.$l) -ne $r.intention_sha256){throw 'Louis bodies'}
 if(!$d.editorialNoteBeforePrayer -or !$d.editorialNote.$l.Contains('Nostra aetate 3–5')){throw 'Louis context'}
}
$audit=Import-Csv "$dir/written-bodies.csv" -Encoding UTF8
if($audit.Count -ne 72 -or @($audit|Group-Object file,lang,day|? Count -ne 1).Count){throw 'written rows'}
foreach($g in ($audit|Group-Object file)){
 $raw=ReadText "$base/$($g.Name)";$a=$raw|ConvertFrom-Json
 foreach($r in $g.Group){
  $d=$a.days|? dayNumber -eq ([int]$r.day)
  $p=@($d.prayer.($r.lang) -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  $f=@($r.written -split ';'|%{$p[[int]$_]})
  if((Sha $raw) -ne $r.asset_sha256 -or $p.Count -ne [int]$r.paragraphs -or (Sha ($p -join ($nl+$nl))) -ne $r.body_sha256 -or (Sha ($f -join ($nl+$nl))) -ne $r.formula_sha256){throw 'written body'}
  if((($r.anchors -split ';'|%{([int]$_+1)..([int]$_+3)}) -join ';') -ne $r.written){throw 'written indices'}
 }
}
$final=@{};$xmlCount=0
foreach($run in $Runs){
 $t=Import-Csv "$dir/test-results-$run.csv" -Encoding UTF8
 foreach($r in $t){
  $p="$dir/xml-$run/TEST-$($r.class).xml"
  if((Hash $p) -ne $r.xml_sha256){throw 'xml hash'}
  $x=[xml](ReadText $p)
  foreach($k in 'tests','failures','errors','skipped'){if($x.testsuite.$k -ne $r.$k){throw 'xml totals'}}
  $final[$r.class]=@{row=$r;path=$p;run=$run};$xmlCount++
 }
}
$expected=@('NovenaReviewedWrittenBodiesTest','NovenaContextDialogCaptureTest','NovenaCalungsodRouteCaptureTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaNarrationTest','NovenaPrayerCountersTest','NovenaRestoredEditionsTest','NovenaPhase3Lot12Test','NovenaPhase2OmissionsTest','NovenaReviewedClosingCyclesTest','NovenaVariantCyclesTest')
if($final.Count -ne $expected.Count){throw 'class count'}
foreach($c in $expected){
 $r=$final["com.example.$c"].row
 if(!$r -or [int]$r.tests -lt 1 -or $r.failures -ne '0' -or $r.errors -ne '0' -or $r.skipped -ne '0'){throw "not passed $c"}
}
$entry=$final['com.example.NovenaReviewedWrittenBodiesTest']
$xml=$entry.path;$x=[xml](ReadText $xml)
$markers=@($x.testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|? {$_ -like 'WRITTEN_GUARD,*'})
$csvMarkers=@((ReadText "$dir/markers-$($entry.run).csv") -split '\r?\n'|? {$_ -like 'WRITTEN_GUARD,*'})
if($markers.Count -ne 8 -or ($markers -join $nl) -cne ($csvMarkers -join $nl)){throw 'markers XML mismatch'}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot51-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
if($old.Count -ne 424 -or @($old|? status -eq 'verified').Count -ne 422){throw 'old inventory'}
$add=@()
foreach($r in (Import-Csv "$dir/markers-$($entry.run).csv" -Encoding UTF8)){
 if($r.days -ne '9' -or $r.kind -ne 'written_guard' -or @($old|? {$_.file -eq $r.file -and $_.lang -eq $r.lang}).Count){throw 'duplicate or days'}
 $ar=@($audit|? {$_.file -eq $r.file -and $_.lang -eq $r.lang -and $_.id -eq $r.id -and $_.kind -eq $r.kind})
 if($ar.Count -ne 9){throw 'marker audit mismatch'}
 $add+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;days=$r.days;kind=$r.kind;status='verified';lot37='False';evidence="lot52 original XML WRITTEN_GUARD; SHA256 $(Hash $xml)"}
}
$all=$old+$add
if($all.Count -ne 432 -or @($all|? status -eq 'verified').Count -ne 430 -or @($all|Group-Object file,lang|? Count -ne 1).Count){throw 'new inventory'}
$out=(($all|Sort-Object file,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/runtime-coverage.csv"),$out,$u)}
if((ReadText "$dir/runtime-coverage.csv") -cne $out){throw 'inventory file'}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"Lot52 verified editorial=27 written=72 XML=$xmlCount unique passed methods=$total markers=8 coverage=430/432"
"Matrix $(Hash 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'); inventory $(Sha $out)"
