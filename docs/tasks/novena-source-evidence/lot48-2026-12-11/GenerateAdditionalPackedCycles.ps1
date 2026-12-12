param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$base='app/src/main/assets/novenas'
$dir='docs/tasks/novena-source-evidence/lot48-2026-12-11'
$target='app/src/main/java/com/example/ui/screens/NovenaReviewedAdditionalPackedCycles.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function WriteText($p,$s){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$s,$utf8)}
$nl=[string][char]10
$idx=ReadText "$base/index.json"|ConvertFrom-Json
$fixture=ReadText 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json
$prior=Import-Csv docs/tasks/novena-source-evidence/lot47-2026-12-11/runtime-coverage.csv
if((Sha (ReadText 'docs/tasks/novena-source-evidence/lot47-2026-12-11/runtime-coverage.csv')) -cne '6acef19b75bc6a8b124c805a3b6498d7b153e50f6da21cab1d93138a9c419b39'){throw 'Prior inventory changed'}
$pairs=[ordered]@{'010'='en,pt';'189'='pt';'244'='es,en,pt';'274'='es,en,pt'}
$positions=@{'010'=@(11);'189'=@(6,7);'244'=@(4);'274'=@(3,4,5)}
$multi=@{es="Padre nuestro.$nl Dios te salve, María.$nl Gloria al Padre.";en="Our Father$nl Hail Mary$nl Glory Be";pt="Pai-Nosso.$nl Ave-Maria.$nl Glória ao Pai."}
$hedwig=@{es='Se reza: 1 Padre Nuestro; 1 Avemaría y 1 Gloria al Padre.';en='One Our Father, one Hail Mary and one Glory Be are said.';pt='Reza-se: 1 Pai Nosso; 1 Ave-Maria e 1 Glória ao Pai.'}
$invocation=@{es='¡Santa Eduviges, ruega por nosotros!';en='Saint Hedwig, pray for us!';pt='Santa Edwiges, rogai por nós!'}
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 48: exact local rubrics, independent of the historical candidate editions.','private data class AdditionalPackedCycle(val anchor: String, val positions: Map<String, Int>)','','private val additionalPackedCycles = mapOf(')
$evidence=@()
foreach($f in $pairs.Keys){
 $file="$f.json";$e=$idx|Where-Object bodyFile -eq $file;$raw=ReadText "$base/$file";$sha=Sha $raw
 if($sha -cne ($fixture|Where-Object file -eq $file).sha256){throw "Asset hash $file"}
 $a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw "Days $file"}
 foreach($l in $pairs[$f].Split(',')){
  if($prior|Where-Object {$_.file -eq $file -and $_.lang -eq $l}){throw "Already covered $file $l"}
  $anchor=switch($f){'189'{'Reza-se 1 Pai Nosso; 1 Ave-Maria e 1 Glória ao Pai.'};'274'{$hedwig[$l]};default{$multi[$l]}}
  $key="$($e.id)|$l";$kanchor=$anchor.Replace($nl,'\n')
  $lines+='    "'+$key+'" to AdditionalPackedCycle("'+$kanchor+'", mapOf('
  $seen=@{}
  foreach($d in $a.days){
   $text=$d.prayer.$l
   if($f -eq '274'){
    if($d.meditation.$l -cne ''){throw "Hedwig meditation $key"}
   }elseif($text -cne $d.meditation.$l){throw "Prayer/meditation $key"}
   $p=@($text -split '\n\s*\n'|ForEach-Object {$_.Trim()}|Where-Object {$_})
   $hits=@(0..($p.Count-1)|Where-Object {$p[$_] -ceq $anchor})
   if($hits.Count -ne 1 -or $hits[0] -notin $positions[$f]){throw "Anchor $key D$($d.dayNumber)"}
   $i=$hits[0]
   $other=@($p|Where-Object {$_ -cne $anchor -and $_ -match '(?im)^\s*(?:padre nuestro[, ]+que|our father[, ]+(?:who|which)|pai nosso[, ]+que|dios te salve[, ]+maría[, ]+llena|hail[, ]+mary[, ]+full|ave[- ]maria[, ]+cheia|gloria al padre[, ]+y al hijo|glory be to the father[, ]+and|glória ao pai[, ]+ao filho)'})
   if($other.Count){throw "Written formula $key D$($d.dayNumber)"}
   if($f -eq '274'){
    if($i -ne $p.Count-2 -or $p[-1] -cne $invocation[$l]){throw "Hedwig closing $key D$($d.dayNumber)"}
   }elseif($p[-2] -cne $p[0] -or $p[-1] -cne $p[1]){throw "Closing structure $key D$($d.dayNumber)"}
   $h=Sha ($p -join ($nl+$nl))
   if(!$seen.ContainsKey($h)){$lines+='        "'+$h+'" to '+$i+',';$seen[$h]=$i}
   elseif($seen[$h] -ne $i){throw 'Conflicting hash'}
   $evidence += [pscustomobject][ordered]@{file=$file;id=$e.id;lang=$l;day=$d.dayNumber;paragraph=$i;paragraphs=$p.Count;anchor=$kanchor;body_sha256=$h;asset_sha256=$sha;previous_sha256=(Sha $p[$i-1]);following_sha256=(Sha $p[$i+1])}
  }
  $lines+='    )),'
 }
}
$lines+=@(')','','internal fun reviewedAdditionalPackedCycleParagraph(id: String, language: AppLanguage, paragraphs: List<String>): Int? {','    val rule = additionalPackedCycles[id + "|" + language.code] ?: return null','    val at = rule.positions[reviewedBodyFingerprint(paragraphs)] ?: return null','    return at.takeIf { paragraphs.getOrNull(it) == rule.anchor && paragraphs.count { p -> p == rule.anchor } == 1 }','}')
if($evidence.Count -ne 81 -or @($evidence|Group-Object file,lang).Count -ne 9){throw 'Coverage'}
$csv=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$kt=($lines -join $nl)+$nl
"81 day-language rows; 9 pairs; $(@($evidence.body_sha256|Sort-Object -Unique).Count) hashes; CSV $(Sha $csv); Kotlin $(Sha $kt)"
if($Apply){if(Test-Path $target){throw 'Already generated'};WriteText "$dir/additional-packed-cycles.csv" $csv;WriteText $target $kt}
