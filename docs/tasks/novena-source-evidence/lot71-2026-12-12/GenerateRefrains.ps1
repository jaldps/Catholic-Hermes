param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot71-2026-12-12'
$folder='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaLot71Refrains.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$oldPath='docs/tasks/novena-source-evidence/lot66-2026-12-12/residual-day-hashes.csv'
if((Get-FileHash $oldPath).Hash.ToLowerInvariant() -cne 'ec63fc732ddee6e573c9407e1b6891ea58527c0019e41ad56568a2d02c927bdb'){throw 'historical scan changed'}
$old=@(Import-Csv $oldPath -Encoding UTF8);$index=ReadText "$folder/index.json"|ConvertFrom-Json
$rules=ReadText "$dir/refrains.json"|ConvertFrom-Json
if($rules.Count -ne 12 -or @($rules|Group-Object file,lang|? Count -ne 1).Count){throw 'scope'}
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 71: literal response spans, guarded by the complete reviewed body.','private data class Lot71RefrainRule(val bodies: Set<String>, val spans: Map<Int, List<IntRange>>)','private val lot71Refrains = mapOf(');$rows=@()
foreach($r in $rules){
 $a=ReadText "$folder/$($r.file)"|ConvertFrom-Json;$idx=@($index|? bodyFile -eq $r.file)
 if($idx.Count -ne 1 -or $idx[0].id -cne $r.id -or ($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'identity'}
 $l=$r.lang;$at=@($r.items.PSObject.Properties|%{[int]$_.Name}|Sort-Object);$hashes=@();$priorMap=''
 foreach($d in $a.days){
  $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_});$h=Sha ($p -join ($nl+$nl));$hashes+=$h
  $prior=@($old|?{$_.file -eq $r.file -and $_.lang -eq $l -and $_.day -eq $d.dayNumber})
  if($prior.Count -ne 1 -or $prior[0].id -cne $r.id -or $prior[0].body_sha256 -cne $h -or [int]$prior[0].paragraphs -ne $p.Count){throw "historical body $($r.file) $l D$($d.dayNumber)"}
  $map=@()
  foreach($i in $at){
   $t=$p[$i];$from=0;$spans=@()
   foreach($literal in @($r.items.([string]$i))){
    $start=$t.IndexOf($literal,$from,[StringComparison]::Ordinal);if($start -lt 0){throw "literal $($r.file) $l D$($d.dayNumber) p$i"}
    $end=$start+$literal.Length
    if($start -gt 0 -and $t[$start-1] -ne ' ' -and $t[$start-1] -ne [char]10){throw 'start boundary'}
    if($end -lt $t.Length -and $t[$end] -ne [char]10 -and $t[$end] -ne [char]13){throw 'end boundary'}
    $spans+="$start until $end";$from=$end
    $rows+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$l;day=$d.dayNumber;at=$i;start=$start;end=$end;literal=$literal;body_sha256=$h;paragraph_sha256=Sha $t;kind='written_refrain'}
   }
   $map+="$i to listOf("+($spans -join ', ')+")"
  }
  $mapText=$map -join ', '
  if($d.dayNumber -eq 1){$priorMap=$mapText}elseif($priorMap -cne $mapText){throw 'daily spans differ'}
 }
 $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'})-join ', '
 $lines+='    "'+$r.id+'|'+$l+'" to Lot71RefrainRule(setOf('+$hs+'), mapOf('+$priorMap+')),'
}
$lines+=@(')','','internal fun reviewedWrittenRefrainRanges(id: String, language: AppLanguage, paragraphs: List<String>): Map<Int, List<IntRange>> {','    val rule = lot71Refrains["$id|"+language.code] ?: return emptyMap()','    if (reviewedBodyFingerprint(paragraphs) !in rule.bodies) return emptyMap()','    return rule.spans','}')
if($rows.Count -ne 3159 -or @($rows|Group-Object file,lang,day).Count -ne 108 -or @($rows|Group-Object file,lang,day,at,start|? Count -ne 1).Count){throw 'scope counts'}
$w=@{};$w[$target]=($lines -join $nl)+$nl;$w["$dir/refrain-evidence.csv"]=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 if($Write){if(Test-Path $k){throw "exists $k"};[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}
 if((ReadText $k) -cne $w[$k]){throw "generated mismatch $k"}
 "$k $(Sha $w[$k])"
}
'108 day-languages, 3159 literal response spans; no ritual accreditation.'
