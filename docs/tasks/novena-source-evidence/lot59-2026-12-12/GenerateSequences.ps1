param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot59-2026-12-12'
$base='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaReviewedSequences.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Parts($s){$s -split '\n\s*\n'|%{$_.Trim()}|?{$_}}
function K($s){'"'+$s.Replace('\','\\').Replace('"','\"').Replace('$','\$').Replace([string][char]10,'\n').Replace([string][char]13,'\r')+'"'}
function Block([int]$at,[string]$codes,[int[]]$written=@()){[pscustomobject]@{at=$at;codes=$codes;written=$written}}
function Edit([int]$at,[string]$codes){[pscustomobject]@{at=$at;codes=$codes}}
function ResponseSpan([int]$first,[int]$last,[int]$anchor,[string]$suffix,[string]$response,[bool]$alreadyWritten){[pscustomobject]@{first=$first;last=$last;anchor=$anchor;suffix=$suffix;response=$response;alreadyWritten=$alreadyWritten}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne 'a3f75662260410afb2c19e488c7a41b876b01950' -or @(git diff --cached --name-only).Count){throw 'base'}
 foreach($p in $target,"$dir/ritual-bodies.csv","$dir/reviewed-spans.json"){if(Test-Path $p){throw 'refuse overwrite'}}
}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot58-2026-12-12/runtime-coverage.csv' -Encoding UTF8)+@(Import-Csv 'docs/tasks/novena-source-evidence/lot57-2026-12-12/special-duration-coverage.csv' -Encoding UTF8)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$rows=@();$spans=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Generated from individually delimited local sequences; never infer a rubric from prose.','internal data class SequenceBlock(val at: Int, val codes: String, val written: List<Int> = emptyList())','internal data class SequenceEdit(val at: Int, val codes: String)','internal data class ResponseGroup(val first: Int, val last: Int, val anchor: Int, val suffix: String, val response: String, val alreadyWritten: Boolean)','internal data class ReviewedSequence(val hashes: Set<String>, val blocks: List<SequenceBlock>, val edits: List<SequenceEdit>, val responses: List<ResponseGroup>)','','private val reviewedSequences = mapOf(')
foreach($file in '026','035','104','053','113','224','228','220','277','278','147','216'){
 $f="$file.json";$entry=@($index|? bodyFile -eq $f);if($entry.Count -ne 1){throw 'index'}
 $id=$entry[0].id;$path="$base/$f";if(@(git diff --name-only -- $path).Count){throw 'modified asset'}
 $raw=ReadText $path;$a=$raw|ConvertFrom-Json
 foreach($l in 'es','en','pt'){
  if(($file -eq '035' -and $l -eq 'pt') -or ($file -eq '104' -and $l -ne 'pt') -or ($file -eq '147' -and $l -eq 'es')){continue}
  if(@($old|?{$_.file -eq $f -and $_.lang -eq $l}).Count){throw "duplicate $f $l"}
  $days=9;$size=0;$kind='written_guard';$med='equal';$blocks=@();$edits=@();$groups=@();$labels=@{};$fixed=@();$formulaSets=@()
  $p0=@(Parts $a.days[0].prayer.$l)
  $hail=switch($l){es{'Dios te salve, María…'}en{'Hail Mary…'}pt{'Ave-Maria…'}}
  switch($file){
   '026'{
    $size=48;$kind='new_explicit'
    $labels[3]=switch($l){es{'Gloria al Padre…'}en{'Glory to the Father…'}pt{'Glória ao Pai…'}}
    foreach($i in 5,7,9){$labels[$i]=$hail};if($l -eq 'en'){$labels[7]='Hail Mary….'}
    $blocks=@((Block 3 'G'),(Block 5 'H'),(Block 7 'H'),(Block 9 'H'));$edits=@((Edit 3 'G'),(Edit 5 'H'),(Edit 7 'H'),(Edit 9 'H'))
   }
   '035'{
    $size=23;$kind='new_explicit'
    foreach($i in 3,5,7){$labels[$i]=if($l -eq 'es'){'Dios te salve, María.'}else{'Hail Mary'};$blocks+=Block $i 'H';$edits+=Edit $i 'H'}
   }
   '104'{$size=17;$kind='new_explicit';$labels[14]='(Pai-Nosso, Ave-Maria)';$blocks=@(Block 14 'FH');$edits=@(Edit 14 'FH')}
   '053'{
    $size=if($l -eq 'pt'){95}else{29};$blocks=@(Block 5 'FHG' @(6,7,8));$fixed=6..8
    # The short responsory doxology is intentionally NOT developed.
    $fixed+=if($l -eq 'pt'){@(36)}else{@(18)}
    $formulaSets+=,@(6,7,8)
   }
   '113'{$size=15;$blocks=@(Block 7 'FHHHG' @(8,9,10,11,12));$fixed=8..12;$formulaSets+=,@(8,9,10,11,12)}
   '224'{
    $size=45;foreach($i in 14,23,32){$blocks+=Block $i 'H' @($i+7);$fixed+=@(($i-1)..($i+7));$formulaSets+=,@(($i+1)..($i+7))}
   }
   '228'{
    $size=45;foreach($i in 13..41|?{$_%2 -eq 1}){$blocks+=Block $i 'H' @($i+1);$fixed+=@($i,$i+1);$formulaSets+=,@($i+1)}
   }
   '220'{$days=275;$size=42;$kind='new_explicit';$labels[38]=$hail;$blocks=@(Block 38 'H');$edits=@(Edit 38 'H');$fixed=2..37}
   '277'{$days=3;$size=7;$med='empty';$blocks=@(Block 0 'FHG' @(2,4,6));$fixed=1..6;$formulaSets+=,@(2,4,6)}
   '278'{$size=8;$med='empty';$blocks=@(Block 1 'FHG' @(3,5,7));$fixed=0..7;$formulaSets+=,@(3,5,7)}
   '147'{
    $size=33;$kind='responses'
    $suffix=if($l -eq 'en'){' (repeat “pray for us” after each line)'}else{' (repita “rogai por nós” depois de cada invocação)'}
    $response=if($l -eq 'en'){'Pray for us.'}else{'rogai por nós.'}
    $labels[9]=$response+$suffix
    $groups=@(ResponseSpan 10 24 9 $suffix $response $true)
    $blocks=@(Block 9 ('R'*15));$fixed=8..29
   }
   '216'{
    $size=101;$kind='responses'
    $s1=switch($l){es{' (después de cada invocación se responde: ten piedad de nosotros).'}en{' (repeat, have mercy on us after each line).'}pt{' (repita “tende piedade de nós” após cada linha).'}}
    $s2=switch($l){es{' (después de cada invocación se responde: líbranos, Jesús).'}en{' (repeat deliver us, O Jesus, after each line)'}pt{' (repita “livrai-nos, Jesus” após cada linha).'}}
    $a1=switch($l){es{'Jesús, candor de la luz eterna'}en{'Jesus, brightness of eternal light'}pt{'Jesus, pureza da luz eterna'}}
    $a2=switch($l){es{'De tu ira'}en{'From Your wrath,'}pt{'Da Vossa ira'}}
    $r1=switch($l){es{'Ten piedad de nosotros.'}en{'Have mercy on us.'}pt{'Tende piedade de nós.'}}
    $r2=switch($l){es{'Líbranos, Jesús.'}en{'Deliver us, O Jesus.'}pt{'Livrai-nos, Jesus.'}}
    $labels[27]=$a1+$s1;$labels[67]=$a2+$s2
    $groups=@((ResponseSpan 27 62 27 $s1 $r1 $false),(ResponseSpan 67 85 67 $s2 $r2 $false))
    $blocks=@((Block 27 ('R'*36)),(Block 67 ('R'*19)));$fixed=12..93
   }
  }
  if($a.days.Count -ne $days -or ($a.days.dayNumber -join ',') -ne ((1..$days)-join ',') -or $p0.Count -ne $size){throw "shape $f $l"}
  # Exact local written formulas: compare every day to the individually reviewed first day.
  # Distinct recitations are checked separately; a full-body SHA guards all other material.
  $fixed=@($fixed|Sort-Object -Unique)
  foreach($i in $labels.Keys){if($p0[$i] -cne $labels[$i]){throw "label $f $l p$i"}}
  if($file -eq '113' -and !($p0[9] -ceq $p0[10] -and $p0[10] -ceq $p0[11])){throw 'three Ave'}
  if($file -in '224','228'){
   $first=($formulaSets[0]|%{$p0[$_]})-join $nl
   foreach($set in $formulaSets){if((($set|%{$p0[$_]})-join $nl) -cne $first){throw "written repetitions $f $l"}}
  }
  foreach($set in $formulaSets){foreach($i in $set){if([string]::IsNullOrWhiteSpace($p0[$i])){throw 'empty written formula'}}}
  $spans+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;days=$days;size=$size;kind=$kind;meditation=$med;blocks=$blocks;edits=$edits;responses=$groups;literalSpans=@(@($fixed)+@($labels.Keys)|Sort-Object -Unique|%{[pscustomobject]@{at=$_;text=$p0[$_]}})}
  $hashes=@()
  foreach($d in $a.days){
   $key="$f $l D$($d.dayNumber)";$pr=$d.prayer.$l;$p=@(Parts $pr)
   $shift=if($file -eq '113' -and $d.dayNumber -in 2,6){2}else{0}
   if($p.Count -ne ($size+$shift) -or ($med -eq 'equal' -and $pr -cne $d.meditation.$l) -or ($med -eq 'empty' -and ![string]::IsNullOrWhiteSpace($d.meditation.$l))){throw "body $key"}
   foreach($i in $fixed){if($p[$i+$shift] -cne $p0[$i]){throw "span $key p$i"}}
   foreach($i in $labels.Keys){if($p[$i] -cne $labels[$i]){throw "label $key p$i"}}
   foreach($g in $groups){
    if(!$p[$g.anchor].EndsWith($g.suffix) -or $g.last -lt $g.first){throw "response boundary $key"}
    foreach($i in $g.first..$g.last){if($p[$i].Contains($g.response.TrimEnd('.')) -or $p[$i].StartsWith('V. ') -or $p[$i].StartsWith('R. ')){throw "already written response $key p$i"}}
   }
   $hash=Sha ($p -join ($nl+$nl));$hashes+=$hash
   $rows+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;day=$d.dayNumber;days=$days;kind=$kind;paragraphs=$p.Count;anchors=(@($blocks|%{$_.at+$shift}) -join ',');steps=($blocks.codes -join ';');written=(@($blocks|%{(@($_.written|%{$_+$shift}) -join ',')})-join ';');asset_sha256=(Sha $raw);body_sha256=$hash;meditation=$med}
  }
  $hs=($hashes|Sort-Object -Unique|%{K $_})-join ', '
  $relative=if($file -eq '113'){$size}else{0}
  $bs=@($blocks|%{'SequenceBlock('+ ($_.at-$relative) + ', '+(K $_.codes)+', listOf('+(@($_.written|%{$_-$relative}) -join ', ')+'))'})-join ', '
  $es=@($edits|%{'SequenceEdit('+ $_.at + ', '+(K $_.codes)+')'})-join ', '
  $gs=@($groups|%{'ResponseGroup('+ $_.first+', '+$_.last+', '+$_.anchor+', '+(K $_.suffix)+', '+(K $_.response)+', '+$_.alreadyWritten.ToString().ToLowerInvariant()+')'})-join ', '
  $lines+='    '+(K "$id|$l")+' to ReviewedSequence(setOf('+$hs+'), listOf('+$bs+'), listOf('+$es+'), listOf('+$gs+')),'
 }
}
$lines+=@(')','','internal fun hasReviewedSequence(id: String, language: AppLanguage): Boolean =','    reviewedSequences.containsKey(id + "|" + language.code)','','internal fun reviewedSequence(id: String, language: AppLanguage, paragraphs: List<String>): ReviewedSequence? {','    val rule = reviewedSequences[id + "|" + language.code]?.takeIf { reviewedBodyFingerprint(paragraphs) in it.hashes } ?: return null','    fun resolve(i: Int) = if (i < 0) paragraphs.size + i else i','    return rule.copy(blocks = rule.blocks.map { it.copy(at = resolve(it.at), written = it.written.map(::resolve)) })','}')
$source=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;$json=($spans|ConvertTo-Json -Depth 12 -Compress)+$nl
if($spans.Count -ne 32 -or $rows.Count -ne 1068 -or @($rows|Group-Object file,lang,day|? Count -ne 1).Count){throw "count $($spans.Count) $($rows.Count)"}
if($Write){foreach($pair in @(@($target,$source),@("$dir/ritual-bodies.csv",$csv),@("$dir/reviewed-spans.json",$json))){[IO.File]::WriteAllText((Join-Path (Get-Location) $pair[0]),$pair[1],$u)}}
else{if((ReadText $target) -cne $source -or (ReadText "$dir/ritual-bodies.csv") -cne $csv -or (ReadText "$dir/reviewed-spans.json") -cne $json){throw 'generated evidence mismatch'}}
"$($spans.Count) pairs; $($rows.Count) days; source $(Sha $source); CSV $(Sha $csv); spans $(Sha $json)"
