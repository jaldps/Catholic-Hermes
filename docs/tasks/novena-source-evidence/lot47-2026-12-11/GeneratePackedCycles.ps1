param([switch]$Apply,[switch]$RefreshEvidence)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$base='app/src/main/assets/novenas'
$dir='docs/tasks/novena-source-evidence/lot47-2026-12-11'
$target='app/src/main/java/com/example/ui/screens/NovenaReviewedPackedCycles.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function WriteText($p,$s){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$s,$utf8)}
$nl=[string][char]10
if((Sha (ReadText "$base/index.json")) -notin @('c969944a7751a93312d7cc75dd749633b3dd4d85a3d9df836764db4df51640eb','a3754b11ae678f74333bf9ae228a366748b145d2382f99f7918411688c2548a9')){throw 'Index baseline'}
if((Sha (ReadText 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv')) -notin @('f4e73ccd540bfa7f95e0574a2810d5d142bee0d5c70c6a2aa01725394d52522f','cd6c65cabeef8b05f466ec16147cf2a88632673a644956103fe49d486951f16a')){throw 'Matrix baseline'}
$idx=ReadText "$base/index.json"|ConvertFrom-Json
$fixture=ReadText 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json
$prior=Import-Csv docs/tasks/novena-source-evidence/lot45-2026-12-11/runtime-coverage.csv
$counter=ReadText 'app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt'
$pairs=[ordered]@{'050'='es,en,pt';'063'='en,pt';'064'='es,en,pt';'088'='en,pt';'092'='es';'093'='es,en,pt';'099'='en,pt';'101'='es,en,pt';'119'='es,en,pt';'146'='es,en,pt';'147'='es';'160'='es,en,pt';'171'='es,en,pt';'203'='es,en,pt';'227'='es'}
$positions=@{'050'=@(6);'063'=@(11,12);'064'=@(8,9,10,12);'088'=@(7);'092'=@(12);'093'=@(10);'099'=@(8);'101'=@(8);'119'=@(8);'146'=@(7,8);'147'=@(18);'160'=@(8);'171'=@(5);'203'=@(11);'227'=@(6)}
$multi=@{es="Padre nuestro.$nl Dios te salve, María.$nl Gloria al Padre.";en="Our Father$nl Hail Mary$nl Glory Be";pt="Pai-Nosso.$nl Ave-Maria.$nl Glória ao Pai."}
$comma=@{es='Padre nuestro, Dios te salve, María, Gloria al Padre.';en='Our Father, Hail Mary, Glory Be.';pt='Pai-Nosso, Ave-Maria, Glória ao Pai.'}
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 47: frozen, individually reviewed single-paragraph rubrics.','// A full-body digest binds the literal anchor and its exact paragraph position.','private data class PackedCycle(val anchor: String, val positions: Map<String, Int>)','','private val reviewedPackedCycles = mapOf(')
$evidence=@()
foreach($f in $pairs.Keys){
 $file="$f.json";$e=$idx|Where-Object bodyFile -eq $file;$raw=ReadText "$base/$file";$sha=Sha $raw
 if($sha -cne ($fixture|Where-Object file -eq $file).sha256){throw "Asset hash $file"}
 if($counter.Contains('"'+$e.id+'"')){throw "Legacy branch $file"}
 $a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw "Days $file"}
 foreach($l in $pairs[$f].Split(',')){
  if($prior|Where-Object {$_.file -eq $file -and $_.lang -eq $l}){throw "Already covered $file $l"}
  $anchor=switch($f){
   '092'{'Padrenuestro, Avemaría y Gloria.'}
   '093'{$comma[$l]}
   '119'{if($l -eq 'en'){'Our Father, Hail Mary, Glory be to the Father.'}else{$comma[$l]}}
   '147'{'Concluir con un Padrenuestro, Avemaría y Gloria.'}
   '227'{'Un Padrenuestro, Avemaría y Gloria.'}
   default{$multi[$l]}
  }
  $key="$($e.id)|$l";$kanchor=$anchor.Replace($nl,'\n')
  $lines+='    "'+$key+'" to PackedCycle("'+$kanchor+'", mapOf('
  $seen=@{}
  foreach($d in $a.days){
   $text=$d.prayer.$l
   if($text -cne $d.meditation.$l){throw "Prayer/meditation $key"}
   $p=@($text -split '\n\s*\n'|ForEach-Object {$_.Trim()}|Where-Object {$_})
   $hits=@(0..($p.Count-1)|Where-Object {$p[$_] -ceq $anchor})
   if($hits.Count -ne 1 -or $hits[0] -notin $positions[$f]){throw "Anchor $key D$($d.dayNumber)"}
   $i=$hits[0]
   $other=@($p|Where-Object {$_ -cne $anchor -and $_ -match '(?im)^\s*(?:padre nuestro[, ]+que|our father[, ]+who|pai nosso que|dios te salve[, ]+maría[, ]+llena|hail[, ]+mary[, ]+full|ave maria[, ]+cheia|gloria al padre[, ]+y al hijo|glory be to the father[, ]+and|glória ao pai[, ]+ao filho)'})
   if($other.Count){throw "Written formula $key D$($d.dayNumber)"}
   if($p[-2] -cne $p[0] -or $p[-1] -cne $p[1]){throw "Closing structure $key D$($d.dayNumber)"}
   $h=Sha ($p -join ($nl+$nl))
   if(!$seen.ContainsKey($h)){$lines+='        "'+$h+'" to '+$i+',';$seen[$h]=$i}
   elseif($seen[$h] -ne $i){throw 'Conflicting hash'}
   $evidence += [pscustomobject][ordered]@{file=$file;id=$e.id;lang=$l;day=$d.dayNumber;paragraph=$i;paragraphs=$p.Count;anchor=$anchor.Replace($nl,'\n');body_sha256=$h;asset_sha256=$sha;previous_sha256=(Sha $p[$i-1]);following_sha256=(Sha $p[$i+1])}
  }
  $lines+='    )),'
 }
}
$lines+=@(')','','internal fun reviewedPackedCycleParagraph(id: String, language: AppLanguage, paragraphs: List<String>): Int? {','    val rule = reviewedPackedCycles[id + "|" + language.code] ?: return null','    val at = rule.positions[reviewedBodyFingerprint(paragraphs)] ?: return null','    return at.takeIf { paragraphs.getOrNull(it) == rule.anchor && paragraphs.count { p -> p == rule.anchor } == 1 }','}')
if($evidence.Count -ne 324 -or @($evidence|Group-Object file,lang).Count -ne 36){throw 'Coverage'}
$csv=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$kt=($lines -join $nl)+$nl
"324 day-language rows; 36 pairs; $(@($evidence.body_sha256|Sort-Object -Unique).Count) hashes; CSV $(Sha $csv); Kotlin $(Sha $kt)"
if($Apply){if(Test-Path $target){throw 'Already generated'};WriteText "$dir/packed-cycles.csv" $csv;WriteText $target $kt}

if($RefreshEvidence){if((Sha (ReadText $target)) -cne (Sha $kt)){throw "Kotlin mismatch"};WriteText "$dir/packed-cycles.csv" $csv}
