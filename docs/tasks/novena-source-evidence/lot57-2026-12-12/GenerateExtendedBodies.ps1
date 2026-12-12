param([switch]$Write,[string]$Base)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot57-2026-12-12'
$assets='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaExtendedReviewedBodies.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or $Base -notmatch '^[a-f0-9]{40}$' -or (git rev-parse HEAD) -ne $Base -or @(git diff --cached --name-only).Count){throw 'base'}
 if((Test-Path $target) -or (Test-Path "$dir/ritual-bodies.csv")){throw 'refuse overwrite'}
}
$specs=@(Import-Csv "$dir/reviewed-specs.csv" -Encoding UTF8)
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot56-2026-12-12/runtime-coverage.csv' -Encoding UTF8)
$index=ReadText "$assets/index.json"|ConvertFrom-Json
$rows=@();$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Generated from individually reviewed local bodies; special durations are not nine-day novenas.','private val extendedReviewedBodies = mapOf(')
$formulaPattern='(?i)padre nuestro.{0,4}que est[aá]s|dios te salve.{0,4}mar[ií]a.{0,4}llena|gloria al padre.{0,4}(y |al hijo)|our father.{0,4}who art|hail mary.{0,4}full of grace|glory be to the father|pai nosso.{0,4}que estais|ave maria.{0,4}cheia de gra[cç]a|gl[oó]ria ao pai.{0,4}(e |ao filho)'
foreach($s in $specs){
 if(@($old|? {$_.file -eq $s.file -and $_.lang -eq $s.lang}).Count){throw 'duplicate coverage'}
 $entry=@($index|? id -eq $s.id)
 if($entry.Count -ne 1 -or $entry[0].bodyFile -ne $s.file){throw 'index'}
 $path="$assets/$($s.file)"
 if(@(git diff --name-only -- $path).Count){throw 'modified asset'}
 $raw=ReadText $path;$a=$raw|ConvertFrom-Json;$l=$s.lang;$hashes=@()
 if(($a.days.dayNumber -join ',') -ne ((1..([int]$s.days)) -join ',')){throw 'days'}
 foreach($d in $a.days){
  $key="$($s.file) $l D$($d.dayNumber)"
  $pr=$d.prayer.$l;$med=$d.meditation.$l
  if(($s.med -eq 'equal' -and $pr -cne $med) -or ($s.med -eq 'empty' -and $med -cne '')){throw "meditation $key"}
  $p=@($pr -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  $sizes=@($s.sizes -split ',');$size=[int]$sizes[0];if($sizes.Count -gt 1){$size=[int]$sizes[$d.dayNumber-1]}
  if($p.Count -ne $size){throw "size $key"}
  $at=@($s.anchors -split ','|%{if($_ -like 'end-*'){$size-[int]$_.Substring(4)}else{[int]$_}})
  $steps=@($s.steps -split ';');$labels=@($s.labels -split '\|'|%{$_ -replace '\\n',$nl})
  if($steps.Count -ne $at.Count){throw "groups $key"}
  $formulaHits=@(0..($p.Count-1)|?{$p[$_] -match $formulaPattern})
  $writtenHash=''
  switch($s.form){
   'written' {
    $w=@($s.written -split ','|%{[int]$_})
    if($p[$at[0]] -cne $labels[0] -or ($formulaHits -join ',') -ne ($w -join ',')){throw "written $key"}
    $f=$p[$w[0]];$h=$p[$w[1]]
    if(($p[$w] -join $nl) -cne ((@($f,$h)*3) -join $nl)){throw "written order $key"}
    $writtenHash=Sha ($p[$w] -join ($nl+$nl))
   }
   'rosary' {
    if(($formulaHits -join ',') -ne '9,10,11'){throw "initial rosary $key"}
    $initial=@($p[$at[0]] -split '\n'|%{$_.Trim()})
    if($initial[0] -cne $labels[0]){throw "initial rubric $key"}
    $decade=@($p[$at[1]] -split '\n'|%{$_.Trim()})
    if($decade.Count -ne 5 -or ($decade[0..3] -join '|') -cne ($labels[1..4] -join '|')){throw "decade $key"}
    foreach($i in $at[1..5]){if((($p[$i] -split '\n'|%{$_.Trim()}) -join $nl) -cne ($decade -join $nl)){throw "decade variation $key"}}
    $writtenHash=Sha (($p[9..11]+$decade[4]) -join ($nl+$nl))
   }
   'angels' {
    if($p[$at[0]] -cne $labels[0] -or ($p[($at[1]-4)..$at[1]] -join '|') -cne ($labels[1..5] -join '|')){throw "angels $key"}
   }
   'suffix' {
    for($j=0;$j -lt $at.Count;$j++){if(!$p[$at[$j]].EndsWith($nl+$labels[$j]) -or @($p|?{$_.Contains($labels[$j])}).Count -ne 1){throw "suffix $key"}}
   }
   'purpose' {
    if($p[$at[0]] -cne $labels[0] -or @($p|?{$_ -ceq $labels[1]}).Count -ne 7){throw "purpose $key"}
    foreach($i in $at[1..7]){if($p[$i] -cne $labels[1]){throw "purpose position $key"}}
   }
   default {
    for($j=0;$j -lt $at.Count;$j++){
     $label=if($labels.Count -eq 1){$labels[0]}else{$labels[$j]}
     $actual=$p[$at[$j]]
     if($s.form -eq 'packed'){$actual=($actual -split '\n'|%{$_.Trim()}) -join $nl}
     if($actual -cne $label){throw "label $key"}
    }
   }
  }
  if($s.form -notin @('written','rosary') -and $formulaHits.Count){throw "unexpected formula $key"}
  $digest=Sha ($p -join ($nl+$nl));$hashes+=$digest
  $kind=if($s.form -eq 'written'){'written_guard'}else{'legacy_guard'}
  $rows+=[pscustomobject][ordered]@{file=$s.file;id=$s.id;lang=$l;day=$d.dayNumber;days=$s.days;kind=$kind;paragraphs=$size;anchors=($at -join ',');steps=$s.steps;written=$s.written;meditation=$s.med;asset_sha256=(Sha $raw);body_sha256=$digest;written_sha256=$writtenHash}
 }
 $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'}) -join ', '
 $lines+='    "'+$s.id+'|'+$l+'" to setOf('+$hs+'),'
}
$lines+=@(')','','internal fun acceptsExtendedReviewedBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =','    extendedReviewedBodies[id + "|" + language.code]','        ?.contains(reviewedBodyFingerprint(paragraphs)) ?: true')
if($specs.Count -ne 21 -or @($specs|? days -eq '9').Count -ne 9 -or $rows.Count -ne 549 -or @($rows|? days -eq '9').Count -ne 81 -or @($specs|Group-Object file,lang|? Count -ne 1).Count){throw 'count'}
$source=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Write){[IO.File]::WriteAllText((Join-Path (Get-Location) $target),$source,$u);[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/ritual-bodies.csv"),$csv,$u)}
else{if((ReadText $target) -cne $source -or (ReadText "$dir/ritual-bodies.csv") -cne $csv){throw 'generated evidence mismatch'}}
"9 nine-day pairs (81 days); 12 special-duration pairs (468 days); source $(Sha $source); CSV $(Sha $csv)"
