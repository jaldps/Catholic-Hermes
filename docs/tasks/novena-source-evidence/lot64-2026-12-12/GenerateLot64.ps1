param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot64-2026-12-12'
$base='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaLot64Sequences.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Parts($s){$s -split '\n\s*\n'|%{$_.Trim()}|?{$_}}
function Block([int]$at,[string]$codes,[int[]]$written=@()){[pscustomobject]@{at=$at;codes=$codes;written=$written}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne '9b4de3269625eec03ee9f0b8bd823d332031a908' -or @(git diff --cached --name-only).Count){throw 'base'}
 foreach($p in $target,"$dir/ritual-bodies.csv","$dir/reviewed-spans.json"){if(Test-Path $p){throw "refuse overwrite $p"}}
}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot62-2026-12-12/runtime-coverage.csv' -Encoding UTF8)+@(Import-Csv 'docs/tasks/novena-source-evidence/lot59-2026-12-12/special-duration-coverage.csv' -Encoding UTF8)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$rows=@();$spans=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 64: complete written prayers and three local Trinity suffrages.','private val lot64Sequences = mapOf(')
foreach($file in '003','015','139','273'){
 $f="$file.json";$entry=@($index|? bodyFile -eq $f);if($entry.Count -ne 1){throw 'index'}
 $id=$entry[0].id;$path="$base/$f";if(@(git diff --name-only HEAD -- $path).Count){throw "modified asset $f"}
 $raw=ReadText $path;$a=$raw|ConvertFrom-Json
 $langs=switch($file){'273'{@('es','en','pt')};'139'{'es'};default{'en'}}
 foreach($l in $langs){
  if(@($old|?{$_.file -eq $f -and $_.lang -eq $l}).Count){throw "duplicate $f $l"}
  $p0=@(Parts $a.days[0].prayer.$l);$size=$p0.Count;$kind='written_guard';$med='equal';$blocks=@();$fixed=@();$relative=0;$packed=$null
  switch($file){
   '003'{if($size -ne 9){throw '003 shape'};$blocks=@(Block 5 'H' @(6));$fixed=6..8;if($p0[6] -notmatch '^Hail Mary, full of grace,.*amen\.$'){throw '003 H'}}
   '015'{if($size -ne 16){throw '015 shape'};$blocks=@(Block 9 'FHG' @(10,11,12));$fixed=10..15;if($p0[10] -notmatch '^Our Father,' -or $p0[11] -notmatch '^Hail Mary,' -or $p0[12] -notmatch '^Glory be to the Father,'){throw '015 formulas'}}
   '139'{if($size -ne 24){throw '139 shape'};$relative=$size;$blocks=@(Block 15 'FH' @(16,17));$fixed=@(16,17,21,22,23);if($p0[16] -notmatch '^Padre nuestro,' -or $p0[17] -notmatch '^Dios te salve, María,'){throw '139 formulas'}}
   '273'{
    if($size -ne 8){throw '273 shape'};$kind='new_explicit';$med='empty';$blocks=@((Block 4 'FHG'),(Block 5 'FHG'),(Block 6 'FHG'));$fixed=@(0,2,3,4,5,6,7)
    $packed=switch($l){'es'{' Padrenuestro, Avemaría, Gloria.'};'en'{' Our Father, Hail Mary, Glory Be.'};'pt'{' Pai-Nosso, Ave-Maria, Glória.'}}
    $prefixes=@(4..6|%{if(!$p0[$_].EndsWith($packed)){throw "273 suffix $l p$_"};$p0[$_].Substring(0,$p0[$_].Length-$packed.Length)})
    if(@($prefixes|Sort-Object -Unique).Count -ne 3 -or @($prefixes|?{!$_.EndsWith('.')}).Count){throw '273 invocations'}
   }
  }
  if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw "days $f"}
  $spans+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;days=9;kind=$kind;meditation=$med;blocks=$blocks;relative=$relative;packed=$packed;literalSpans=@($fixed|%{[pscustomobject]@{at=$_;text=$p0[$_]}})}
  $hashes=@()
  foreach($d in $a.days){
   $key="$f $l D$($d.dayNumber)";$pr=$d.prayer.$l;$p=@(Parts $pr);$shift=0
   if($file -eq '139'){$expected=@(24,24,23,21,23,24,22,22,23)[$d.dayNumber-1];if($p.Count -ne $expected){throw "139 body $key"};$shift=$expected-$size}
   if($p.Count -ne ($size+$shift) -or ($med -eq 'equal' -and $pr -cne $d.meditation.$l) -or ($med -eq 'empty' -and ![string]::IsNullOrWhiteSpace($d.meditation.$l))){throw "body $key"}
   foreach($i in $fixed){if($p[$i+$shift] -cne $p0[$i]){throw "span $key p$i"}}
   foreach($block in $blocks){foreach($w in $block.written){$v=$p[$w+$shift];if(!$v -or $v -notmatch 'Am[eéê]n?m?\.$'){throw "written endpoint $key p$w"}}}
   $hash=Sha ($p -join ($nl+$nl));$hashes+=$hash
   $rows+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;day=$d.dayNumber;days=9;kind=$kind;paragraphs=$p.Count;anchors=(@($blocks|%{$_.at+$shift}) -join ',');steps=($blocks.codes -join ';');written=(@($blocks|%{(@($_.written|%{$_+$shift}) -join ',')})-join ';');asset_sha256=(Sha $raw);body_sha256=$hash;meditation=$med}
  }
  $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'})-join ', '
  $bs=@($blocks|%{'SequenceBlock('+ ($_.at-$relative) + ', "'+$_.codes+'", listOf('+(@($_.written|%{$_-$relative}) -join ', ')+'))'})-join ', '
  $es=if($packed){'SequenceEdit(4, "FHG"), SequenceEdit(5, "FHG"), SequenceEdit(6, "FHG")'}else{''}
  $lines+='    "'+$id+'|'+$l+'" to ReviewedSequence(setOf('+$hs+'), listOf('+$bs+'), listOf('+$es+'), emptyList()),'
 }
}
$lines+=@(')','','internal fun hasLot64Sequence(id: String, language: AppLanguage): Boolean =','    lot64Sequences.containsKey(id + "|" + language.code)','','internal fun lot64Sequence(id: String, language: AppLanguage, paragraphs: List<String>): ReviewedSequence? {','    val rule = lot64Sequences[id + "|" + language.code]?.takeIf { reviewedBodyFingerprint(paragraphs) in it.hashes } ?: return null','    fun resolve(i: Int) = if (i < 0) paragraphs.size + i else i','    return rule.copy(blocks = rule.blocks.map { it.copy(at = resolve(it.at), written = it.written.map(::resolve)) })','}')
$source=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;$json=($spans|ConvertTo-Json -Depth 12 -Compress)+$nl
if($spans.Count -ne 6 -or $rows.Count -ne 54 -or @($rows|Group-Object file,lang,day|? Count -ne 1).Count){throw "count $($spans.Count) $($rows.Count)"}
if($Write){foreach($pair in @(@($target,$source),@("$dir/ritual-bodies.csv",$csv),@("$dir/reviewed-spans.json",$json))){[IO.File]::WriteAllText((Join-Path (Get-Location) $pair[0]),$pair[1],$u)}}
else{if((ReadText $target) -cne $source -or (ReadText "$dir/ritual-bodies.csv") -cne $csv -or (ReadText "$dir/reviewed-spans.json") -cne $json){throw 'generated evidence mismatch'}}
"$($spans.Count) pairs; $($rows.Count) days; source $(Sha $source); CSV $(Sha $csv); spans $(Sha $json)"
