param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot62-2026-12-12'
$base='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaLot62Sequences.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Parts($s){$s -split '\n\s*\n'|%{$_.Trim()}|?{$_}}
function Block([int]$at,[string]$codes,[int[]]$written=@()){[pscustomobject]@{at=$at;codes=$codes;written=$written}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne '0c00276c525202d7fc5c7c29512bcd1f20917a58' -or @(git diff --cached --name-only).Count){throw 'base'}
 foreach($p in $target,"$dir/ritual-bodies.csv","$dir/reviewed-spans.json"){if(Test-Path $p){throw "refuse overwrite $p"}}
}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot61-2026-12-12/runtime-coverage.csv' -Encoding UTF8)+@(Import-Csv 'docs/tasks/novena-source-evidence/lot59-2026-12-12/special-duration-coverage.csv' -Encoding UTF8)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$rows=@();$spans=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 62: exact local written formula endpoints and the optional chaplet rubric.','private val lot62Sequences = mapOf(')
$split=@('Padre nuestro, que estás en el cielo,','santificado sea tu nombre;','venga a nosotros tu reino;','hágase tu voluntad en la tierra como en el cielo.','Danos hoy nuestro pan de cada día;','perdona nuestras ofensas,','como también nosotros perdonamos a los que nos ofenden;','no nos dejes caer en tentación,','y líbranos del mal.','Amén.','Dios te salve, María, llena eres de gracia,','el Señor es contigo.','Bendita tú eres entre todas las mujeres,','y bendito es el fruto de tu vientre, Jesús.','Santa María, Madre de Dios,','ruega por nosotros, pecadores,','ahora y en la hora de nuestra muerte.','Amén.','Gloria al Padre, al Hijo y al Espíritu Santo.','Como era en el principio, ahora y siempre, por los siglos de los siglos.','Amén.')
foreach($file in '013','041','063','072','078','088','103','125','133'){
 $f="$file.json";$entry=@($index|? bodyFile -eq $f);if($entry.Count -ne 1){throw 'index'}
 $id=$entry[0].id;$path="$base/$f";if(@(git diff --name-only HEAD -- $path).Count){throw "modified asset $f"}
 $raw=ReadText $path;$a=$raw|ConvertFrom-Json
 $langs=if($file -in '041','103'){@('es','en','pt')}else{@('es')}
 foreach($l in $langs){
  if(@($old|?{$_.file -eq $f -and $_.lang -eq $l}).Count){throw "duplicate $f $l"}
  $p0=@(Parts $a.days[0].prayer.$l);$size=$p0.Count;$kind='written_guard';$med='equal';$blocks=@();$fixed=@();$relative=0;$start=-1;$packed=$null
  switch($file){
   '013'{if($size -ne 46){throw '013 shape'};$start=22;$fixed=22..42}
   '041'{
    if($size -ne $(if($l -eq 'es'){40}else{22})){throw '041 shape'}
    foreach($i in 4,7,11,13){$blocks+=Block ($i-1) 'H' @($i);if($p0[$i] -cne $p0[4]){throw '041 H'}}
    if($l -eq 'es'){$start=16;$fixed=@(4,7,11,13,14,15)+@(16..36)}
    else{$blocks+=Block 15 'FHG' @(16,17,18);$fixed=@(4,7,11,13,14,15,16,17,18);if($p0[17] -cne $p0[4]){throw '041 last H'}}
   }
   '063'{if($size -ne 18){throw '063 D1 shape'};$relative=$size;$blocks=@(Block 11 'FHG' @(12,13,14));$fixed=12..17}
   '072'{if($size -ne 35){throw '072 shape'};$med='empty';$blocks=@((Block 23 'F' @(24)),(Block 25 'H' @(26)),(Block 33 'G' @(34)));$fixed=23..34;if($p0[23] -cne 'Padre Nuestro' -or $p0[25] -cne 'Ave María' -or $p0[27] -cne 'Oración de conclusión' -or $p0[33] -cne 'Gloria'){throw '072 labels'}}
   '078'{if($size -ne 32){throw '078 shape'};$start=9;$fixed=9..29}
   '088'{if($size -ne 13){throw '088 shape'};$blocks=@(Block 6 'FHG' @(7,8,9));$fixed=7..9}
   '103'{
    if($size -ne 11){throw '103 shape'};$kind='new_explicit';$blocks=@(Block 8 'FHG');$fixed=@(8,9,10)
    $packed=switch($l){'es'{'Padre nuestro.\n Dios te salve, María.\n Gloria al Padre.\n (Opcional) Coronilla de la Divina Misericordia'}'en'{'Our Father\n Hail Mary\n Glory Be\n (Optional) Divine Mercy Chaplet'}'pt'{'Pai-Nosso.\n Ave-Maria.\n Glória ao Pai.\n (Opcional) Terço da Divina Misericórdia'}}
    # JSON text contains actual LF within this paragraph, not a second prayer.
    $packed=$packed.Replace('\n',$nl)
    if($p0[8] -cne $packed){throw "103 literal $l"}
   }
   '125'{if($size -ne 32){throw '125 shape'};$start=6;$fixed=6..29}
   '133'{if($size -ne 30){throw '133 shape'};$start=7;$fixed=7..27}
  }
  if($start -ge 0){
   if(($p0[$start..($start+20)] -join $nl) -cne ($split -join $nl)){throw "split formulas $f"}
   $blocks+=Block ($start-1) 'FHG' @(($start+9),($start+17),($start+20))
  }
  if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw "days $f"}
  $spans+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;days=9;kind=$kind;meditation=$med;blocks=$blocks;relative=$relative;packed=$packed;literalSpans=@($fixed|%{[pscustomobject]@{at=$_;text=$p0[$_]}})}
  $hashes=@()
  foreach($d in $a.days){
   $key="$f $l D$($d.dayNumber)";$pr=$d.prayer.$l;$p=@(Parts $pr);$shift=0
   if($file -eq '063'){
    $expected=@(18,17,18,18,17,18,18,18,18)[$d.dayNumber-1]
    if($p.Count -ne $expected){throw "063 body $key"}
    $shift=$expected-$size
   }
   if($p.Count -ne ($size+$shift) -or ($med -eq 'equal' -and $pr -cne $d.meditation.$l) -or ($med -eq 'empty' -and ![string]::IsNullOrWhiteSpace($d.meditation.$l))){throw "body $key"}
   foreach($i in $fixed){if($p[$i+$shift] -cne $p0[$i]){throw "span $key p$i"}}
   foreach($block in $blocks){foreach($w in $block.written){$v=$p[$w+$shift];if(!$v -or $v -notmatch 'Am[eéê]n?m?\.$'){throw "written endpoint $key p$w"}}}
   $hash=Sha ($p -join ($nl+$nl));$hashes+=$hash
   $rows+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;day=$d.dayNumber;days=9;kind=$kind;paragraphs=$p.Count;anchors=(@($blocks|%{$_.at+$shift}) -join ',');steps=($blocks.codes -join ';');written=(@($blocks|%{(@($_.written|%{$_+$shift}) -join ',')})-join ';');asset_sha256=(Sha $raw);body_sha256=$hash;meditation=$med}
  }
  $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'})-join ', '
  $bs=@($blocks|%{'SequenceBlock('+ ($_.at-$relative) + ', "'+$_.codes+'", listOf('+(@($_.written|%{$_-$relative}) -join ', ')+'))'})-join ', '
  $es=if($packed){'SequenceEdit(8, "FHG")'}else{''}
  $lines+='    "'+$id+'|'+$l+'" to ReviewedSequence(setOf('+$hs+'), listOf('+$bs+'), listOf('+$es+'), emptyList()),'
 }
}
$lines+=@(')','','internal fun hasLot62Sequence(id: String, language: AppLanguage): Boolean =','    lot62Sequences.containsKey(id + "|" + language.code)','','internal fun lot62Sequence(id: String, language: AppLanguage, paragraphs: List<String>): ReviewedSequence? {','    val rule = lot62Sequences[id + "|" + language.code]?.takeIf { reviewedBodyFingerprint(paragraphs) in it.hashes } ?: return null','    fun resolve(i: Int) = if (i < 0) paragraphs.size + i else i','    return rule.copy(blocks = rule.blocks.map { it.copy(at = resolve(it.at), written = it.written.map(::resolve)) })','}')
$source=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;$json=($spans|ConvertTo-Json -Depth 12 -Compress)+$nl
if($spans.Count -ne 13 -or $rows.Count -ne 117 -or @($rows|Group-Object file,lang,day|? Count -ne 1).Count){throw "count $($spans.Count) $($rows.Count)"}
if($Write){foreach($pair in @(@($target,$source),@("$dir/ritual-bodies.csv",$csv),@("$dir/reviewed-spans.json",$json))){[IO.File]::WriteAllText((Join-Path (Get-Location) $pair[0]),$pair[1],$u)}}
else{if((ReadText $target) -cne $source -or (ReadText "$dir/ritual-bodies.csv") -cne $csv -or (ReadText "$dir/reviewed-spans.json") -cne $json){throw 'generated evidence mismatch'}}
"$($spans.Count) pairs; $($rows.Count) days; source $(Sha $source); CSV $(Sha $csv); spans $(Sha $json)"
