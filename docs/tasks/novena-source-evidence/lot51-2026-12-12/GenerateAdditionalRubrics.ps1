param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot51-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
# Positions are zero-based and deliberately specified for the reviewed editions.
$spec=@(
 @{f='009';l='pt';h='bc07f2812afae2763e7c69c82f4a738e1803e865290f75284466a14ddde9ab78';id='novena-a-la-virgen-de-fatima';a=@('(Reza-se uma dezena de Ave-Marias em saudação a Nossa Senhora de Fátima)');p=@(6);size=14;k='new_explicit'},
 @{f='208';l='en';h='6c355bb05c2575b6a4c4b0bdc74bb944ec433b40710ba8ffbfeff4587e084aec';id='novena-al-beato-miguel-pro';a=@('(Pray the Glory Be here.)','(Pray the Our Father here.)','(Pray the Hail Mary here.)');p=@(6,9,11);size=55;k='new_explicit'},
 @{f='037';l='es';h='2261afbd25077fe699fc8a5a29e0aa8b7e396210773a5deea060030996230a41';id='novena-a-nuestra-senora-de-lourdes';a=@('Tres Avemarías y un Gloria. Pedir la gracia que se desea obtener con esta novena.');p=@(5);size=14;k='legacy_guard'},
 @{f='037';l='pt';h='2261afbd25077fe699fc8a5a29e0aa8b7e396210773a5deea060030996230a41';id='novena-a-nuestra-senora-de-lourdes';a=@('Três Ave-Marias e um Glória. Pedir a graça que se deseja obter com esta novena.');p=@(5);size=14;k='legacy_guard'},
 @{f='042';l='es';h='046cbccc06c32366cd3e981472c3724fe0d47dc81afdf383430d7859b415a255';id='novena-a-nuestra-senora-del-buen-suceso';a=@('Reza un Padre nuestro, un Dios te salve, María y un Gloria al Padre');p=@(4,8,12);size=22;k='legacy_guard';after=@('San Miguel, ruega por nosotros.','San Gabriel, ruega por nosotros.','San Rafael, ruega por nosotros.')},
 @{f='042';l='en';h='046cbccc06c32366cd3e981472c3724fe0d47dc81afdf383430d7859b415a255';id='novena-a-nuestra-senora-del-buen-suceso';a=@('Pray one Our Father, one Hail Mary, and one Glory Be');p=@(4,8,12);size=22;k='legacy_guard';after=@('Saint Michael, pray for us.','Saint Gabriel, pray for us.','Saint Raphael, pray for us.')},
 @{f='042';l='pt';h='046cbccc06c32366cd3e981472c3724fe0d47dc81afdf383430d7859b415a255';id='novena-a-nuestra-senora-del-buen-suceso';a=@('Reze um Pai-Nosso, uma Ave-Maria e um Glória ao Pai');p=@(4,8,12);size=22;k='legacy_guard';after=@('São Miguel, rogai por nós.','São Gabriel, rogai por nós.','São Rafael, rogai por nós.')},
 @{f='072';l='en';h='a56b73d9968c255fa17d8927a9a068b97a1ed97460f60d01b0cb1510c797265b';id='novena-a-san-expedito';a=@('(Now pray three Our Fathers in honor of the Most Holy Trinity.)');p=@(8);size=11;k='legacy_guard'},
 @{f='072';l='pt';h='a56b73d9968c255fa17d8927a9a068b97a1ed97460f60d01b0cb1510c797265b';id='novena-a-san-expedito';a=@('(Agora reze três Pai-Nossos em honra da Santíssima Trindade.)');p=@(10);size=13;k='legacy_guard'},
 @{f='118';l='es';h='467957b4fd9097869423314bdabcc1c70f1a2574074baF72b904f6200bd45580';id='novena-a-san-miguel-arcangel';a=@('Rezar un Padrenuestro, tres Avemarías y Gloria.');p=@(9);size=14;k='legacy_guard'},
 @{f='213';l='es';h='2dd847e2192da57c658f339b2f80708e5729f2bfcf9b806f964074897b320ecb';id='novena-al-inmaculado-corazon-de-maria';a=@('Para alcanzarlas, rezar cinco Avemarías al Inmaculado Corazón de María.');p=@(7);size=21;k='legacy_guard'},
 @{f='214';l='pt';h='1e7adb4eef8ec75f754f230ec0520b409457c1724c3af27f2bac83bd551bfba7';id='novena-al-nino-jesus-de-praga';a=@('Em união com Jesus, rezar um pai-nosso a Deus e, em seguida, três ave-marias pedindo a intercessão de Nossa Senhora junto a Seu Filho, o Menino Jesus.');p=@(7);size=20;k='legacy_guard'},
 @{f='222';l='en';h='133d72dffad5c09677bcc35a2e4cf9e29f2622afD41878b999d8119f9ac6fd81';id='novena-de-alguinaldos';a=@('(Say the Glory Be three times.)','(Say the Hail Mary nine times.)','(Say the Our Father, Hail Mary and Glory Be.)');p=@(2,10,13);size=43;k='legacy_guard';after=@('Meditation for the day','Prayer to Saint Joseph','Songs of Joy')},
 @{f='222';l='pt';h='133d72dffad5c09677bcc35a2e4cf9e29f2622afD41878b999d8119f9ac6fd81';id='novena-de-alguinaldos';a=@('(Rezar três vezes o Glória ao Pai.)','(Rezar nove vezes a Ave-Maria.)','(Rezar um Pai-Nosso, uma Ave-Maria e um Glória ao Pai.)');p=@(2,10,13);size=43;k='legacy_guard';after=@('Consideração do dia','Oração a São José','Alegrias')}
)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$old=Import-Csv 'docs/tasks/novena-source-evidence/lot49-2026-12-11/runtime-coverage.csv' -Encoding UTF8
$rows=@();$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Reviewed complete bodies; the existing rubric and invocation guards remain in force.','private val additionalRubricBodies = mapOf(')
foreach($s in $spec){
 $file=$s.f+'.json';$l=$s.l
 if(@($old|? {$_.file -eq $file -and $_.lang -eq $l}).Count){throw 'duplicate inventory'}
 if(@($index|? {$_.bodyFile -eq $file -and $_.id -eq $s.id}).Count -ne 1){throw 'index identity'}
 $raw=ReadText "$base/$file";if((Sha $raw) -ne $s.h){throw "baseline $file"}
 $a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw "days $file"}
 $hashes=@()
 foreach($d in $a.days){
  $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  $pos=@($s.p);$size=$s.size
  if($s.f -eq '072' -and $l -eq 'pt' -and $d.dayNumber -eq 7){$pos=@(9);$size=12}
  if($s.f -eq '222'){
   if($d.dayNumber -eq 1){$pos=@(2,9,12);$size=42}
   if($d.dayNumber -eq 5){$pos=@(2,11,14);$size=44}
  }
  if($p.Count -ne $size -or (($d.prayer.$l -ceq $d.meditation.$l) -ne ($s.f -ne '222'))){throw "shape $file $l D$($d.dayNumber)"}
  $hits=@()
  for($i=0;$i -lt $p.Count;$i++){if($p[$i] -cin $s.a){$hits+=$i}}
  if(($hits -join ',') -ne ($pos -join ',')){throw "rubric positions $file $l"}
  for($i=0;$i -lt $pos.Count;$i++){
   $anchor=$s.a[($i % $s.a.Count)]
   if($p[$pos[$i]] -cne $anchor){throw 'anchor'}
   if($s.after -and $p[$pos[$i]+1] -cne $s.after[$i]){throw 'following invocation or heading'}
  }
  # Audit the obvious fully written common formulas, not mere mentions of them.
  foreach($paragraph in $p){
   if($paragraph -match '(?i)(?:padre nuestro[, ]+que est[aá]s en el cielo|dios te salve[, ]+mar[ií]a[, ]+llena|gloria al padre[, ]+y al hijo|our father[, ]+(?:who|which) art in heaven|hail mary[, ]+full of grace|glory be to the father[, ]+and to the son|pai[- ]nosso[, ]+que estais|ave[- ]maria[, ]+cheia de gra[çc]a|gl[oó]ria ao pai[, ]+e ao filho)'){throw "written formula $file $l D$($d.dayNumber)"}
  }
  $hash=Sha ($p -join ($nl+$nl));$hashes+=$hash
  $rows+=[pscustomobject][ordered]@{file=$file;id=$s.id;lang=$l;day=$d.dayNumber;kind=$s.k;paragraphs=$size;positions=($pos -join ';');asset_sha256=Sha $raw;body_sha256=$hash}
 }
 $lines+=('    "'+$s.id+'|'+$l+'" to setOf(')
 foreach($h in ($hashes|Select-Object -Unique)){$lines+=('        "'+$h+'",')}
 $lines+='    ),'
}
$lines+=@(')','','internal fun acceptsAdditionalRubricBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =','    additionalRubricBodies[id + "|" + language.code]?.contains(reviewedBodyFingerprint(paragraphs)) ?: true')
if($rows.Count -ne 126){throw 'coverage rows'}
$kt=($lines -join $nl)+$nl
$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
"Kotlin $(Sha $kt) CSV $(Sha $csv) days=$($rows.Count) pairs=$($spec.Count)"
if($Apply){
 $dest='app/src/main/java/com/example/ui/screens/NovenaReviewedAdditionalRubricBodies.kt'
 if(Test-Path $dest){throw 'destination exists'}
 [IO.File]::WriteAllText((Join-Path (Get-Location) $dest),$kt,$u)
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/additional-rubrics.csv"),$csv,$u)
}
