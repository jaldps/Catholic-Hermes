param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false); $nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot61-2026-12-12'
$base='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaLot61Sequences.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Parts($s){$s -split '\n\s*\n'|%{$_.Trim()}|?{$_}}
function Block([int]$at,[string]$codes,[int[]]$written=@()){[pscustomobject]@{at=$at;codes=$codes;written=$written}}
function Edit([int]$at,[string]$codes){[pscustomobject]@{at=$at;codes=$codes}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne '0101343998679f48cc6eb316333cd130db5c90c0' -or @(git diff --cached --name-only).Count){throw 'base'}
 foreach($p in $target,"$dir/ritual-bodies.csv","$dir/reviewed-spans.json"){if(Test-Path $p){throw "refuse overwrite $p"}}
}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot60-2026-12-12/runtime-coverage.csv' -Encoding UTF8)+@(Import-Csv 'docs/tasks/novena-source-evidence/lot59-2026-12-12/special-duration-coverage.csv' -Encoding UTF8)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$rows=@();$spans=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 61: exact local bodies, including previously unguarded written cycles.','private val lot61Sequences = mapOf(')
foreach($file in '082','096','132','176','178','210','234','275'){
 $f="$file.json";$entry=@($index|? bodyFile -eq $f);if($entry.Count -ne 1){throw 'index'}
 $id=$entry[0].id;$path="$base/$f";if(@(git diff --name-only HEAD -- $path).Count){throw "modified asset $f"}
 $raw=ReadText $path;$a=$raw|ConvertFrom-Json
 foreach($l in 'es','en','pt'){
  if(($file -in '082','096' -and $l -eq 'es') -or ($file -in '210','275' -and $l -ne 'pt')){continue}
  if(@($old|?{$_.file -eq $f -and $_.lang -eq $l}).Count){throw "duplicate $f $l"}
  $p0=@(Parts $a.days[0].prayer.$l);$size=$p0.Count;$kind='written_guard';$med='equal';$blocks=@();$edits=@();$labels=@{};$fixed=@();$relative=0
  switch($file){
   '082'{
    if($size -ne 12){throw '082 shape'}
    $labels[2]=if($l -eq 'en'){'Our Father…'}else{'Pai-Nosso…'}
    $blocks=@(Block 2 'F');$edits=@(Edit 2 'F');$kind='new_explicit'
   }
   '096'{if($size -ne 11){throw '096 shape'};$blocks=@(Block 5 'FHG' @(6,7,8));$fixed=5..8}
   '132'{
    if($l -eq 'pt'){
     if($size -ne 15){throw '132 PT shape'}
     $labels[11]='Pai Nosso, Ave Maria e Glória ao Pai.'
     $blocks=@(Block 11 'FHG');$edits=@(Edit 11 'FHG');$kind='legacy_guard'
    }else{
     if($size -ne 12){throw '132 shape'}
     $blocks=@(Block 5 'FHG' @(6,7,8));$fixed=5..9
    }
   }
   '176'{if($size -ne 14){throw '176 shape'};$blocks=@(Block 7 'FHG' @(8,9,10));$fixed=7..11}
   '178'{if($size -ne 14){throw '178 shape'};$blocks=@(Block 7 'FHG' @(8,9,10));$fixed=7..11}
   '210'{
    if($size -ne 14){throw '210 shape'}
    $labels[7]='Pai-nosso, Ave-Maria e Glória.'
    $blocks=@(Block 7 'FHG');$edits=@(Edit 7 'FHG');$kind='legacy_guard'
   }
   '234'{
    if($size -ne $(if($l -eq 'en'){43}else{42})){throw '234 shape'}
    $anchors=if($l -eq 'en'){@(4,9,14,19,25,30,35)}else{@(4,9,14,19,24,29,34)}
    foreach($i in $anchors){
     $blocks+=Block $i 'FHG' @(($i+1)..($i+3))
     if(($p0[($i+1)..($i+3)] -join $nl) -cne ($p0[5..7] -join $nl)){throw "234 formulas $l p$i"}
    }
    if($l -eq 'en'){$labels[23]='Pray all seven sorrows and joys of St. Joseph.'}
    $fixed=3..($size-5)
   }
   '275'{
    if($size -ne 23){throw '275 D1 shape'}
    $med='empty';$relative=$size
    $labels[10]='Oferecemos três Pais-Nossos à Santíssima Trindade para alcançar, por meio de São Benedito, a graça especial que pedimos nesta Novena.'
    $blocks=@(Block 10 'FFF' @(11,12,13));$fixed=10..14
    if($p0[11] -cne $p0[12] -or $p0[12] -cne $p0[13]){throw '275 three fathers'}
   }
  }
  if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw "days $f"}
  foreach($i in $labels.Keys){if($p0[$i] -cne $labels[$i]){throw "label $f $l p$i"}}
  $fixed=@(@($fixed)+@($labels.Keys)|Sort-Object -Unique)
  # Full local formula spans and instructions must agree in all nine days;
  # the only permitted displacement is the measured 275 daily-reading length.
  $spans+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;days=9;kind=$kind;meditation=$med;blocks=$blocks;edits=$edits;relative=$relative;literalSpans=@($fixed|%{[pscustomobject]@{at=$_;text=$p0[$_]}})}
  $hashes=@()
  foreach($d in $a.days){
   $key="$f $l D$($d.dayNumber)";$pr=$d.prayer.$l;$p=@(Parts $pr);$shift=0
   if($file -eq '275'){
    $expected=@(23,22,23,26,23,22,22,23,22)[$d.dayNumber-1]
    if($p.Count -ne $expected){throw "275 body $key"}
    $shift=$expected-$size
   }
   if($p.Count -ne ($size+$shift) -or ($med -eq 'equal' -and $pr -cne $d.meditation.$l) -or ($med -eq 'empty' -and ![string]::IsNullOrWhiteSpace($d.meditation.$l))){throw "body $key"}
   foreach($i in $fixed){if($p[$i+$shift] -cne $p0[$i]){throw "span $key p$i"}}
   foreach($block in $blocks){
    foreach($w in $block.written){
     $v=$p[$w+$shift]
     if(!$v -or $v.Length -lt 60){throw "written formula $key p$w"}
    }
   }
   $hash=Sha ($p -join ($nl+$nl));$hashes+=$hash
   $rows+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;day=$d.dayNumber;days=9;kind=$kind;paragraphs=$p.Count;anchors=(@($blocks|%{$_.at+$shift}) -join ',');steps=($blocks.codes -join ';');written=(@($blocks|%{(@($_.written|%{$_+$shift}) -join ',')})-join ';');asset_sha256=(Sha $raw);body_sha256=$hash;meditation=$med}
  }
  $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'})-join ', '
  $bs=@($blocks|%{'SequenceBlock('+ ($_.at-$relative) + ', "'+$_.codes+'", listOf('+(@($_.written|%{$_-$relative}) -join ', ')+'))'})-join ', '
  $es=@($edits|%{'SequenceEdit('+ $_.at + ', "'+$_.codes+'")'})-join ', '
  $lines+='    "'+$id+'|'+$l+'" to ReviewedSequence(setOf('+$hs+'), listOf('+$bs+'), listOf('+$es+'), emptyList()),'
 }
}
$lines+=@(')','','internal fun hasLot61Sequence(id: String, language: AppLanguage): Boolean =','    lot61Sequences.containsKey(id + "|" + language.code)','','internal fun lot61Sequence(id: String, language: AppLanguage, paragraphs: List<String>): ReviewedSequence? {','    val rule = lot61Sequences[id + "|" + language.code]?.takeIf { reviewedBodyFingerprint(paragraphs) in it.hashes } ?: return null','    fun resolve(i: Int) = if (i < 0) paragraphs.size + i else i','    return rule.copy(blocks = rule.blocks.map { it.copy(at = resolve(it.at), written = it.written.map(::resolve)) })','}')
$source=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;$json=($spans|ConvertTo-Json -Depth 12 -Compress)+$nl
if($spans.Count -ne 18 -or $rows.Count -ne 162 -or @($rows|Group-Object file,lang,day|? Count -ne 1).Count){throw "count $($spans.Count) $($rows.Count)"}
if($Write){foreach($pair in @(@($target,$source),@("$dir/ritual-bodies.csv",$csv),@("$dir/reviewed-spans.json",$json))){[IO.File]::WriteAllText((Join-Path (Get-Location) $pair[0]),$pair[1],$u)}}
else{if((ReadText $target) -cne $source -or (ReadText "$dir/ritual-bodies.csv") -cne $csv -or (ReadText "$dir/reviewed-spans.json") -cne $json){throw 'generated evidence mismatch'}}
"$($spans.Count) pairs; $($rows.Count) days; source $(Sha $source); CSV $(Sha $csv); spans $(Sha $json)"
