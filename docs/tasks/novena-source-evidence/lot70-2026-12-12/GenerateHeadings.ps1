param([switch]$Write,[switch]$Preview)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot70-2026-12-12'
$folder='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaLot70Headings.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$oldPath='docs/tasks/novena-source-evidence/lot66-2026-12-12/residual-day-hashes.csv'
if((Get-FileHash $oldPath).Hash.ToLowerInvariant() -cne 'ec63fc732ddee6e573c9407e1b6891ea58527c0019e41ad56568a2d02c927bdb'){throw 'historical scan changed'}
$old=@(Import-Csv $oldPath -Encoding UTF8);$index=ReadText "$folder/index.json"|ConvertFrom-Json
$rules=ReadText "$dir/headings.json"|ConvertFrom-Json
if(($rules.file -join ',') -cne '009.json,010.json,011.json,059.json,070.json,096.json,118.json,182.json,204.json'){throw 'scope'}
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 70: explicit written headings only, not new instructions or counts.','private data class Lot70ReviewedHeadingRule(val at: Set<Int>, val bodies: Set<String>)','private val reviewedHeadings = mapOf(');$rows=@()
foreach($r in $rules){
 $a=ReadText "$folder/$($r.file)"|ConvertFrom-Json;$idx=@($index|? bodyFile -eq $r.file)
 if($idx.Count -ne 1 -or $idx[0].id -cne $r.id -or ($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'identity'}
 foreach($language in $r.langs.PSObject.Properties){
  $l=$language.Name;$at=@($language.Value.PSObject.Properties|%{[int]$_.Name}|Sort-Object);$hashes=@()
  foreach($d in $a.days){
   $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_});$h=Sha ($p -join ($nl+$nl));$hashes+=$h
   $prior=@($old|?{$_.file -eq $r.file -and $_.lang -eq $l -and $_.day -eq $d.dayNumber})
   if($prior.Count -ne 1 -or $prior[0].id -cne $r.id -or $prior[0].body_sha256 -cne $h -or [int]$prior[0].paragraphs -ne $p.Count){throw "historical body $($r.file) $l D$($d.dayNumber)"}
   foreach($i in $at){
    $v=$language.Value.([string]$i);$expected=if($v -is [array]){if($v.Count -ne 9){throw 'daily heading list'};$v[$d.dayNumber-1]}else{$v}
    if($p[$i] -cne $expected -or !$expected -or $i -ge ($p.Count-1)){throw "heading $($r.file) $l D$($d.dayNumber) p$i"}
    $rows+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$l;day=$d.dayNumber;at=$i;literal=$expected;body_sha256=$h;paragraph_sha256=Sha $expected;kind='written_heading'}
   }
  }
  $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'})-join ', '
  $lines+='    "'+$r.id+'|'+$l+'" to Lot70ReviewedHeadingRule(setOf('+($at -join ', ')+'), setOf('+$hs+')),'
 }
}
$lines+=@(')','','internal fun reviewedLot70HeadingParagraphs(id: String, language: AppLanguage, paragraphs: List<String>): Set<Int> {','    val rule = reviewedHeadings["$id|"+language.code] ?: return emptySet()','    if (reviewedBodyFingerprint(paragraphs) !in rule.bodies) return emptySet()','    return rule.at','}')
if($rows.Count -ne 261 -or @($rows|Group-Object file,lang,day).Count -ne 135 -or @($rows|Group-Object file,lang,day,at|? Count -ne 1).Count){throw 'scope counts'}
$w=@{};$w[$target]=($lines -join $nl)+$nl;$w["$dir/heading-evidence.csv"]=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 if($Write){if(Test-Path $k){throw "exists $k"};[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}
 if(!$Preview -and (ReadText $k) -cne $w[$k]){throw "generated mismatch $k"}
 "$k $(Sha $w[$k])"
}
'135 day-languages, 261 literal headings; no ritual accreditation.'
