param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot55-2026-12-12'
$base='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaRemainingReviewedBodies.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne '9b77ff7c3eebd87e3b7bd054d294b485812bcecf' -or @(git diff --cached --name-only).Count){throw 'unexpected base or staging'}
 if((Test-Path $target) -or (Test-Path "$dir/ritual-bodies.csv")){throw 'refuse overwrite'}
}
$specs=@(Import-Csv "$dir/reviewed-specs.csv" -Encoding UTF8)
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot54-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$rows=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Generated from the audited local bodies by GenerateRemainingBodies.ps1.','private val remainingReviewedBodies = mapOf(')
foreach($s in $specs){
 if(@($old|? {$_.file -eq $s.file -and $_.lang -eq $s.lang}).Count){throw "duplicate coverage $($s.file) $($s.lang)"}
 $entry=@($index|? id -eq $s.id)
 if($entry.Count -ne 1 -or $entry[0].bodyFile -ne $s.file){throw 'index'}
 $path="$base/$($s.file)"
 if(@(git diff --name-only -- $path).Count){throw "modified asset $path"}
 $raw=ReadText $path;$a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 $l=$s.lang;$hashes=@()
 foreach($d in $a.days){
  $key="$($s.file) $l D$($d.dayNumber)"
  $pr=$d.prayer.$l;$med=$d.meditation.$l
  if(($s.med -eq 'equal' -and $pr -cne $med) -or ($s.med -eq 'empty' -and $med -cne '')){throw "meditation $key"}
  $p=@($pr -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  $sizes=@($s.sizes -split ',');$size=[int]$sizes[0];if($sizes.Count -eq 9){$size=[int]$sizes[$d.dayNumber-1]}
  if($p.Count -ne $size){throw "size $key"}
  $anchors=@($s.anchors -split ','|%{if($_ -like 'end-*'){$size-[int]$_.Substring(4)}else{[int]$_}})
  $steps=@($s.steps -split ';')
  if($steps.Count -ne $anchors.Count){throw 'groups'}
  $labels=@($s.labels -split '\|'|%{$_ -replace '\\n',$nl})
  if($s.form -eq 'triplet'){
   if(($p[($anchors[0]-2)..$anchors[0]] -join '|') -cne $s.labels){throw "triplet $key"}
  }elseif($s.form -ne 'written'){
   for($j=0;$j -lt $anchors.Count;$j++){
    $at=$anchors[$j];$label=$labels[0];if($labels.Count -gt 1){$label=$labels[$j]}
    $actual=$p[$at]
    if($s.form -eq 'packed'){$actual=($actual -split '\n'|%{$_.Trim()}) -join $nl}
    if($actual -cne $label){throw "label $key $at"}
    if($s.form -eq 'dialog' -and $p[$at-1] -cne $s.verse){throw "verse $key"}
    if($s.file -eq '270.json' -and $p[$at+1] -cne $s.verse){throw "closing $key"}
   }
   foreach($label in $labels|Sort-Object -Unique){
    $expected=if($s.form -eq 'dialog'){2}else{1}
    $hits=@($p|? {if($s.form -eq 'packed'){(($_ -split '\n'|%{$_.Trim()}) -join $nl) -ceq $label}else{$_ -ceq $label}})
    if($hits.Count -ne $expected){throw "duplicate label $key"}
   }
  }
  if($s.form -ne 'written'){
   if(($p -join $nl) -match '(?i)padre nuestro.{0,4}que est[aá]s|dios te salve.{0,4}mar[ií]a.{0,4}llena|gloria al padre.{0,4}(y |al hijo)|our father.{0,4}who art|hail mary.{0,4}full of grace|glory be to the father|pai nosso.{0,4}que estais|ave maria.{0,4}cheia de gra[cç]a|gl[oó]ria ao pai.{0,4}(e |ao filho)'){throw "written formula $key"}
  }
  $digest=Sha ($p -join ($nl+$nl));$hashes+=$digest
  $rows+=[pscustomobject][ordered]@{file=$s.file;id=$s.id;lang=$l;day=$d.dayNumber;kind=$s.kind;paragraphs=$size;anchors=($anchors -join ',');steps=$s.steps;written=$s.written;meditation=$s.med;asset_sha256=(Get-FileHash -LiteralPath $path).Hash.ToLowerInvariant();body_sha256=$digest}
 }
 $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'}) -join ', '
 $lines+='    "'+$s.id+'|'+$l+'" to setOf('+$hs+'),'
}
$lines+=@(')','','internal fun acceptsRemainingReviewedBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =','    remainingReviewedBodies[id + "|" + language.code]','        ?.contains(reviewedBodyFingerprint(paragraphs)) ?: true')
if($specs.Count -ne 37 -or $rows.Count -ne 333 -or @($specs|Group-Object file,lang|? Count -ne 1).Count){throw 'count'}
$source=($lines -join $nl)+$nl
$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Write){
 [IO.File]::WriteAllText((Join-Path (Get-Location) $target),$source,$u)
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/ritual-bodies.csv"),$csv,$u)
}else{
 if((ReadText $target) -cne $source -or (ReadText "$dir/ritual-bodies.csv") -cne $csv){throw 'generated evidence mismatch'}
}
"37 pairs; 333 days; source SHA $(Sha $source); CSV SHA $(Sha $csv)"
