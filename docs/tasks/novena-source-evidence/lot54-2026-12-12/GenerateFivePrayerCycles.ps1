param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot54-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$specs=@(
 @{file='117.json';id='novena-a-san-maximiliano-kolbe';start=9;enH='Hail Mary x3';enG='Glory Be';ptH='Ave-Maria (3 vezes).'},
 @{file='172.json';id='novena-a-santa-juana-de-arco';start=8;enH='Hail Mary x3';enG='Glory be';ptH='Ave-Maria. (3 vezes)'},
 @{file='241.json';id='novena-por-el-respeto-a-la-vida';start=7;enH='3 Hail Marys';enG='Glory Be';ptH='Ave-Maria. (3 vezes)'}
)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$old=Import-Csv 'docs/tasks/novena-source-evidence/lot53-2026-12-12/runtime-coverage.csv' -Encoding UTF8
$rows=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Generated from the 81 reviewed days by GenerateFivePrayerCycles.ps1.','private data class FivePrayerRule(val start: Int, val labels: List<String>, val hashes: Set<String>)','','private val fivePrayerRules = mapOf(')
foreach($s in $specs){
 $entry=@($index|? { $_.id -eq $s.id })
 if($entry.Count -ne 1 -or $entry[0].bodyFile -ne $s.file){throw "index $($s.file)"}
 $raw=ReadText "$base/$($s.file)";$a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 foreach($l in 'es','en','pt'){
  if(@($old|? {$_.file -eq $s.file -and $_.lang -eq $l}).Count){throw 'duplicate coverage'}
  $labels=switch($l){'es'{@('Padre nuestro.','Dios te salve, María. (3 veces)','Gloria al Padre.')} 'en'{@('Our Father',$s.enH,$s.enG)} 'pt'{@('Pai-Nosso.',$s.ptH,'Glória ao Pai.')}}
  $hashes=@()
  foreach($d in $a.days){
   if($d.prayer.$l -cne $d.meditation.$l){throw 'meditation mismatch'}
   $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
   $i=$s.start
   if($p.Count -ne ($i+5) -or ($p[$i..($i+2)] -join '|') -cne ($labels -join '|')){throw "anchor $($s.file) $l D$($d.dayNumber)"}
   foreach($label in $labels){if(@($p|?{$_ -ceq $label}).Count -ne 1){throw 'repeated label'}}
   $rest=($p[0..($i-1)]+$p[($i+3)..($p.Count-1)]) -join ($nl+$nl)
   if($rest -match '(?i)padre nuestro que est[aá]s|dios te salve mar[ií]a llena|gloria al padre y al hijo|our father who art|hail mary full of grace|glory be to the father|pai nosso que estais|ave maria cheia de gra[cç]a|gl[oó]ria ao pai e ao filho'){throw 'written formula'}
   $hash=Sha ($p -join ($nl+$nl));$hashes+=$hash
   $rows+=[pscustomobject][ordered]@{file=$s.file;id=$s.id;lang=$l;day=$d.dayNumber;start=$i;paragraphs=$p.Count;labels=($labels -join '|');steps='FHHHG';asset_sha256=(Sha $raw);body_sha256=$hash;kind='expanded_legacy_cycle'}
  }
  $quoted=($labels|%{'"'+$_+'"'}) -join ', '
  $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'}) -join ', '
  $lines+='    "'+$s.id+'|'+$l+'" to FivePrayerRule('+$s.start+', listOf('+$quoted+'), setOf('+$hs+')),'
 }
}
$lines+=@(')','','internal fun hasReviewedFivePrayerCycle(id: String): Boolean =','    fivePrayerRules.keys.any { it.substringBefore("|") == id }','','internal fun reviewedFivePrayerCycleStart(id: String, language: AppLanguage, paragraphs: List<String>): Int? {','    val rule = fivePrayerRules[id + "|" + language.code] ?: return null','    if (reviewedBodyFingerprint(paragraphs) !in rule.hashes) return null','    return rule.start.takeIf { paragraphs.drop(it).take(3) == rule.labels }','}')
if($rows.Count -ne 81){throw 'rows'}
$source=($lines -join $nl)+$nl
$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Write){
 [IO.File]::WriteAllText((Join-Path (Get-Location) 'app/src/main/java/com/example/ui/screens/NovenaReviewedFivePrayerCycles.kt'),$source,$u)
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/five-prayer-bodies.csv"),$csv,$u)
}else{
 if((ReadText 'app/src/main/java/com/example/ui/screens/NovenaReviewedFivePrayerCycles.kt') -cne $source -or (ReadText "$dir/five-prayer-bodies.csv") -cne $csv){throw 'generated evidence mismatch'}
}
"81 days; nine pairs; source SHA $(Sha $source); CSV SHA $(Sha $csv)"
