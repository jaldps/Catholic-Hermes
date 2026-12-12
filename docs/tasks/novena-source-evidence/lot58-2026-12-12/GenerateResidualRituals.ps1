param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot58-2026-12-12'
$assets='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaResidualRituals.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne '689cd95ed4ce5fd46815aa9abe24ddba91eaf342' -or @(git diff --cached --name-only).Count){throw 'base'}
 if((Test-Path $target) -or (Test-Path "$dir/ritual-bodies.csv")){throw 'refuse overwrite'}
}
$specs=ReadText "$dir/reviewed-specs.json"|ConvertFrom-Json
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot57-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
$index=ReadText "$assets/index.json"|ConvertFrom-Json
$rows=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Exact, individually reviewed local rubrics. Written formulas retain their original audio.','internal data class ResidualBlock(val at: Int, val steps: String, val written: List<Int>)','internal data class ResidualRitual(val hashes: Set<String>, val blocks: List<ResidualBlock>)','','private val residualRituals = mapOf(')
foreach($s in $specs){
 if(@($old|? {$_.file -eq $s.file -and $_.lang -eq $s.lang}).Count){throw 'duplicate coverage'}
 $entry=@($index|? id -eq $s.id)
 if($entry.Count -ne 1 -or $entry[0].bodyFile -ne $s.file){throw 'index'}
 $path="$assets/$($s.file)"
 if(@(git diff --name-only -- $path).Count){throw 'modified asset'}
 $raw=ReadText $path;$a=$raw|ConvertFrom-Json;$l=$s.lang;$hashes=@()
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 foreach($d in $a.days){
  $key="$($s.file) $l D$($d.dayNumber)"
  $pr=$d.prayer.$l
  if($pr -cne $d.meditation.$l){throw "meditation $key"}
  $p=@($pr -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  if($p.Count -ne $s.size){throw "size $key"}
  $formulas=@()
  foreach($b in $s.blocks){
   $at=[int]$b.at
   if($p[$at] -cne $b.label -or @($p|?{$_ -ceq $b.label}).Count -ne 1){throw "anchor $key"}
   if($s.kind -eq 'written_guard'){
    $f=@($b.formula)
    if(($p[($at+1)..($at+$f.Count)] -join $nl) -cne ($f -join $nl)){throw "written formula $key"}
    if(@($b.written).Count -ne $b.steps.Length -or $b.written[-1] -ne $at+$f.Count){throw "written endpoint $key"}
    $formulas+=@($f)
   }elseif(@($b.written).Count -or $b.steps.Length -ne 1){throw "explicit shape $key"}
  }
  if($s.kind -eq 'written_guard'){
   $starts=@($s.blocks|%{$_.at+1})
   $first=$s.blocks[0].formula[0]
   if((@(0..($p.Count-1)|?{$p[$_] -ceq $first}) -join ',') -ne ($starts -join ',')){throw "extra written cycle $key"}
  }else{
   $pattern='(?i)padre nuestro.{0,4}que est[aá]s|dios te salve.{0,4}mar[ií]a.{0,4}llena|our father.{0,4}who art|hail mary.{0,4}full of grace|pai nosso.{0,4}que estais|ave maria.{0,4}cheia de gra[cç]a'
   if(@($p|?{$_ -match $pattern}).Count){throw "unexpected developed formula $key"}
  }
  $digest=Sha ($p -join ($nl+$nl));$hashes+=$digest
  $rows+=[pscustomobject][ordered]@{file=$s.file;id=$s.id;lang=$l;day=$d.dayNumber;days=9;kind=$s.kind;paragraphs=$p.Count;anchors=($s.blocks.at -join ',');steps=($s.blocks.steps -join ';');written=(@($s.blocks|%{$_.written -join ','}) -join ';');asset_sha256=(Sha $raw);body_sha256=$digest;written_sha256=(Sha ($formulas -join ($nl+$nl)))}
 }
 $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'}) -join ', '
 $bs=@($s.blocks|%{'ResidualBlock('+ $_.at + ', "' + $_.steps + '", listOf(' + ($_.written -join ', ') + '))'}) -join ', '
 $lines+='    "'+$s.id+'|'+$l+'" to ResidualRitual(setOf('+$hs+'), listOf('+$bs+')),'
}
if($specs.Count -ne 9 -or @($specs|? kind -eq 'new_explicit').Count -ne 5 -or $rows.Count -ne 81 -or @($specs|Group-Object file,lang|? Count -ne 1).Count){throw 'count'}
$lines+=@(')','','internal fun hasReviewedResidualRitual(id: String, language: AppLanguage): Boolean =','    residualRituals.containsKey(id + "|" + language.code)','','internal fun reviewedResidualRitual(id: String, language: AppLanguage, paragraphs: List<String>): ResidualRitual? =','    residualRituals[id + "|" + language.code]?.takeIf { reviewedBodyFingerprint(paragraphs) in it.hashes }')
$source=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Write){[IO.File]::WriteAllText((Join-Path (Get-Location) $target),$source,$u);[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/ritual-bodies.csv"),$csv,$u)}
else{if((ReadText $target) -cne $source -or (ReadText "$dir/ritual-bodies.csv") -cne $csv){throw 'generated evidence mismatch'}}
"9 pairs; 81 days; source $(Sha $source); CSV $(Sha $csv)"
