param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot60-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$asset='app/src/main/assets/novenas/272.json'
if((Sha (ReadText $asset)) -ne '5a63074afb695a3015408b3d90039fe2ef3a368869860683dae1fef5864b190c'){throw 'asset hash'}
$a=ReadText $asset|ConvertFrom-Json
$id='novena-al-divino-nino-jesus-del-20-de-julio'
if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
$rubrics=@{es="Padrenuestro, Avemaría y Gloria.`nAmén.";en="Our Father, Hail Mary and Glory Be.`nAmen.";pt="Pai Nosso, Ave-Maria e Glória.`nAmém."}
$audit=@();$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Generated from the corrected local witness; exact body and terminal rubric only.','internal const val divineChildRitualId = "novena-al-divino-nino-jesus-del-20-de-julio"','private val divineChildHashes = mapOf(')
foreach($l in 'es','en','pt'){
 $hashes=@()
 foreach($d in $a.days){
  $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  if($p.Count -ne $(if($d.dayNumber -eq 8){22}else{21}) -or $p[-1] -cne $rubrics[$l] -or @($p|?{$_ -ceq $rubrics[$l]}).Count -ne 1 -or $d.meditation.$l -or $d.intentionGuidance.$l){throw "rubric $l D$($d.dayNumber)"}
  $h=Sha ($p -join ($nl+$nl));$hashes+=$h
  $audit+=[pscustomobject][ordered]@{file='272.json';id=$id;lang=$l;day=$d.dayNumber;paragraphs=$p.Count;anchor=$p.Count-1;body_sha256=$h}
 }
 if(@($hashes|Sort-Object -Unique).Count -ne 9){throw 'distinct days'}
 $lines+='    "'+$l+'" to setOf('+ (($hashes|Sort-Object|%{'"'+$_+'"'}) -join ', ')+'),'
}
$lines+=@(')','','internal fun reviewedDivineChildCycle(id: String, language: AppLanguage, paragraphs: List<String>): Int? {','    if (id != divineChildRitualId || reviewedBodyFingerprint(paragraphs) !in (divineChildHashes[language.code] ?: emptySet())) return null','    val rubric = when (language.code) {','        "es" -> "Padrenuestro, Avemaría y Gloria.\nAmén."','        "en" -> "Our Father, Hail Mary and Glory Be.\nAmen."','        "pt" -> "Pai Nosso, Ave-Maria e Glória.\nAmém."','        else -> return null','    }','    return paragraphs.lastIndex.takeIf { paragraphs.lastOrNull() == rubric && paragraphs.count { p -> p == rubric } == 1 }','}')
$outputs=@{'app/src/main/java/com/example/ui/screens/NovenaDivineChildRitual.kt'=($lines -join $nl)+$nl;"$dir/ritual-bodies.csv"=(($audit|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl}
foreach($k in $outputs.Keys){
 if($Write){if(Test-Path $k){throw "refusing overwrite $k"};[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$outputs[$k],$u)}
 if((ReadText $k) -cne $outputs[$k]){throw "mismatch $k"}
 "$k $(Sha $outputs[$k])"
}
"272 ritual: $($audit.Count) exact day-language bodies"
