param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot49-2026-12-11'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$spec=@(
 @{file='003';id='novena-a-la-inmaculada-concepcion';lang='pt';at=14;size=20;anchor='Rezar três Ave-Marias.';steps='hail';sha='3acbe9fee921031b107fc2e5182adc1d219b67dfbbc5369e992e1aa68e616b43'},
 @{file='014';id='novena-a-la-virgen-de-los-dolores';lang='es';at=12;size=19;anchor='Rezar tres avemarías.';steps='hail';sha='918e32996ee217b0fbe1a2c382522234144d2f88c6117e7b388348fcc23638a4'},
 @{file='035';id='novena-a-nuestra-senora-de-las-gracias';lang='pt';at=7;size=12;anchor='Rezar três Ave-Marias.';steps='hail';sha='063376339cdb2ed72f2453380259fa4684529e88f278765ea1a7f07c825a60a1'},
 @{file='128';id='novena-a-san-rafael-arcangel';lang='es';at=8;size=21;anchor='Aquí se rezan tres Padre nuestros y tres Ave Marías.';steps='fatherHail';sha='1f691c756ecc4e1aec3b89fcf019a0b01e398074880a45b4c2ca372783badb59'},
 @{file='192';id='novena-a-santa-teresa-de-avila';lang='en';at=4;size=12;anchor='Say one Our Father, Hail Mary and Glory be.';steps='cycle';sha='24ecf2c38d7c82aca2c1dcc59da5b0b54ecd2ff2b47b4df8b96486f45afedb27'},
 @{file='192';id='novena-a-santa-teresa-de-avila';lang='pt';at=4;size=12;anchor='Reze um Pai-Nosso, uma Ave-Maria e um Glória ao Pai.';steps='cycle';sha='24ecf2c38d7c82aca2c1dcc59da5b0b54ecd2ff2b47b4df8b96486f45afedb27'}
)
$prior=Import-Csv docs/tasks/novena-source-evidence/lot48-2026-12-11/runtime-coverage.csv
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Exact body and position, including legacy single rubrics.','private data class CountedRubric(val at: Int, val anchor: String, val kind: String, val hashes: Set<String>)','','private val countedRubrics = mapOf(')
$rows=@()
foreach($s in $spec){
 $f=$s.file+'.json';$l=$s.lang;$raw=ReadText "$base/$f"
 # Lot 63 changes only Spanish wording/context of 192. Reproduce historical
 # evidence from the exact original blob and verify the live EN/PT bodies.
 if($f -eq '192.json' -and (Sha $raw) -ceq '0701327fa04539c31e200af88eed961a5b4a93593ad8fb28b48976b7cea4e777'){
  $live=$raw|ConvertFrom-Json
  $historic=@(git show "16c0b6670b2e4430fe6667d2b1810d0366ede5ce:$base/$f")
  if($LASTEXITCODE -ne 0){throw 'historical 192'}
  $raw=$historic -join $nl
  $old=$raw|ConvertFrom-Json
  foreach($d in $old.days){$now=$live.days[$d.dayNumber-1];if($now.dayNumber -ne $d.dayNumber -or $now.prayer.$l -cne $d.prayer.$l -or $now.meditation.$l -cne $d.meditation.$l -or $now.intentionGuidance.$l -cne $d.intentionGuidance.$l){throw '192 live language changed'}}
 }
 if((Sha $raw) -cne $s.sha){throw "baseline $f"}
 if($prior|Where-Object {$_.file -eq $f -and $_.lang -eq $l}){throw "duplicate $f $l"}
 $a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 $lines+='    "'+$s.id+'|'+$l+'" to CountedRubric('+$s.at+', "'+$s.anchor+'", "'+$s.steps+'", setOf('
 $seen=@{}
 foreach($d in $a.days){
  $p=@($d.prayer.$l -split '\n\s*\n'|ForEach-Object {$_.Trim()}|Where-Object {$_})
  if($p.Count -ne $s.size -or $p[$s.at] -cne $s.anchor -or @($p|Where-Object {$_ -ceq $s.anchor}).Count -ne 1 -or $d.prayer.$l -cne $d.meditation.$l){throw "structure $f $l D$($d.dayNumber)"}
  if(@($p|Where-Object {$_ -match '(?im)^\s*(?:padre nuestro[, ]+que|our father[, ]+(?:who|which)|pai nosso[, ]+que|dios te salve[, ]+maría[, ]+llena|hail[, ]+mary[, ]+full|ave[- ]maria[, ]+cheia|gloria al padre[, ]+y al hijo|glory be to the father[, ]+and|glória ao pai[, ]+ao filho)'}).Count){throw "written prayer $f $l"}
  $h=Sha ($p -join ($nl+$nl))
  if(!$seen.ContainsKey($h)){$lines+='        "'+$h+'",';$seen[$h]=$true}
  $rows += [pscustomobject][ordered]@{file=$f;id=$s.id;lang=$l;day=$d.dayNumber;paragraph=$s.at;kind=$s.steps;anchor=$s.anchor;body_sha256=$h;asset_sha256=$s.sha;previous_sha256=(Sha $p[$s.at-1]);following_sha256=(Sha $p[$s.at+1])}
 }
 $lines+='    )),'
}
$lines+=@(')','','internal fun reviewedCountedRubric(id: String, language: AppLanguage, paragraphs: List<String>, pn: String, am: String, gl: String): List<NovenaCountBlock> {','    val rule = countedRubrics[id + "|" + language.code] ?: return emptyList()','    if (reviewedBodyFingerprint(paragraphs) !in rule.hashes || paragraphs.getOrNull(rule.at) != rule.anchor || paragraphs.count { it == rule.anchor } != 1) return emptyList()','    val steps = when (rule.kind) {','        "hail" -> List(3) { am }','        "fatherHail" -> List(3) { pn } + List(3) { am }','        "cycle" -> listOf(pn, am, gl)','        else -> return emptyList()','    }','    return listOf(NovenaCountBlock(rule.at, steps))','}')
if($rows.Count -ne 54){throw 'coverage'}
$kt=($lines -join $nl)+$nl
$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
"54 day-language rows, 6 pairs, $(@($rows.body_sha256|Sort-Object -Unique).Count) hashes; Kotlin $(Sha $kt); CSV $(Sha $csv)"
if($Apply){$target='app/src/main/java/com/example/ui/screens/NovenaReviewedCountedRubrics.kt';if(Test-Path $target){throw 'exists'};[IO.File]::WriteAllText((Join-Path (Get-Location) $target),$kt,$u);[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/counted-rubrics.csv"),$csv,$u)}
