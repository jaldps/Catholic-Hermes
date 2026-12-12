param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot52-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$spec=@(
 @{f='045';id='novena-a-padre-pio';h='02f2e5a3e3e1a277e4ed87d103764dcc98c9976a053047dcd333a83b556c983d';langs=@('es','en','pt');anchors=@{es='Amén. Reza el Gloria tres veces.';en='Amen. Pray the Glory Be three times.';pt='Pai-nosso, Ave-Maria e Glória.'}},
 @{f='126';id='novena-a-san-peregrino';h='f9ec170cb5faaa81591028645f7070aa2676735a651b5032edf105da4f85c31b';langs=@('es','en','pt');anchors=@{es='Ahora se rezarán tres Avemarías en memoria de las lágrimas que vertió esta soberana Reina, y después se dirá:';en='Now pray three Hail Marys in memory of the tears shed by this sovereign Queen, and then say:';pt='Agora rezem-se três Ave-Marias em memória das lágrimas derramadas por esta soberana Rainha, e depois diga-se:'}},
 @{f='275';id='novena-a-sao-benedito';h='99a1cb13008240afab9b9a4b62a25fa650561b866a59db6d3e37e47d6a4e694a';langs=@('es','en');anchors=@{es='Ofrecemos tres Padres Nuestros a la Santísima Trinidad para alcanzar por medio de San Benito la gracia especial que pedimos en esta Novena.';en='We offer three Our Fathers to the Most Holy Trinity to obtain, through Saint Benedict, the special grace we ask in this Novena.'}}
)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$old=Import-Csv 'docs/tasks/novena-source-evidence/lot51-2026-12-12/runtime-coverage.csv' -Encoding UTF8
$rows=@();$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Reviewed editions with fully written prayers: no additional narration is generated.','private val reviewedWrittenBodies = mapOf(')
foreach($s in $spec){
 $file=$s.f+'.json'
 $raw=ReadText "$base/$file";if((Sha $raw) -ne $s.h){throw "asset $file"}
 if(@($index|? {$_.bodyFile -eq $file -and $_.id -eq $s.id}).Count -ne 1){throw 'index'}
 $a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 foreach($l in $s.langs){
  if(@($old|? {$_.file -eq $file -and $_.lang -eq $l}).Count){throw 'already inventoried'}
  $hashes=@();$reference=$null
  foreach($d in $a.days){
   $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
   if(($d.prayer.$l -ceq $d.meditation.$l) -ne ($s.f -ne '275')){throw 'meditation'}
   $pos=@();$size=0
   if($s.f -eq '045'){if($l -eq 'pt'){$pos=@(6,13,20);$size=30}else{$pos=@(8);$size=15}}
   elseif($s.f -eq '126'){if($d.dayNumber -eq 1){$pos=@(19);$size=36}else{$pos=@(14);$size=31}}
   else{$pos=@(@(10,9,10,13,10,9,9,10,9)[$d.dayNumber-1]);$size=$pos[0]+13}
   if($p.Count -ne $size){throw "size $file $l"}
   $hits=@(0..($p.Count-1)|? {$p[$_] -ceq $s.anchors[$l]})
   if(($hits -join ',') -ne ($pos -join ',')){throw "anchors $file $l"}
   $formulaIndices=@($pos|%{($_+1)..($_+3)})
   $formula=@($formulaIndices|%{$p[$_]})
   if($d.dayNumber -eq 1){$reference=$formula}
   if(($formula -join ($nl+$nl)) -cne ($reference -join ($nl+$nl))){throw 'written formula variant'}
   if($s.f -eq '045' -and $l -eq 'pt'){
    if(@($formula|Select-Object -Unique).Count -ne 3 -or ($formula[0..2] -join $nl) -cne ($formula[3..5] -join $nl) -or ($formula[0..2] -join $nl) -cne ($formula[6..8] -join $nl)){throw 'three distinct written cycles'}
   }elseif(@($formula|Select-Object -Unique).Count -ne 1){throw 'three equal written formulas'}
   $actualFormulaIndices=@(0..($p.Count-1)|? {$p[$_] -cin $reference})
   if(($actualFormulaIndices -join ',') -ne ($formulaIndices -join ',')){throw 'extra written formula'}
   $h=Sha ($p -join ($nl+$nl));$hashes+=$h
   $rows+=[pscustomobject][ordered]@{file=$file;id=$s.id;lang=$l;day=$d.dayNumber;kind='written_guard';paragraphs=$p.Count;anchors=($pos -join ';');written=($formulaIndices -join ';');asset_sha256=Sha $raw;body_sha256=$h;formula_sha256=Sha ($formula -join ($nl+$nl))}
  }
  $lines+=('    "'+$s.id+'|'+$l+'" to setOf(')
  foreach($h in ($hashes|Select-Object -Unique)){$lines+=('        "'+$h+'",')}
  $lines+='    ),'
 }
}
$lines+=@(')','','internal fun acceptsReviewedWrittenBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =','    reviewedWrittenBodies[id + "|" + language.code]?.contains(reviewedBodyFingerprint(paragraphs)) ?: true')
if($rows.Count -ne 72){throw 'rows'}
$kt=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
"Kotlin $(Sha $kt) CSV $(Sha $csv); 72 reviewed days, 8 pairs"
if($Apply){
 $dest='app/src/main/java/com/example/ui/screens/NovenaReviewedWrittenBodies.kt'
 if(Test-Path $dest){throw 'exists'}
 [IO.File]::WriteAllText((Join-Path (Get-Location) $dest),$kt,$u)
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/written-bodies.csv"),$csv,$u)
}
