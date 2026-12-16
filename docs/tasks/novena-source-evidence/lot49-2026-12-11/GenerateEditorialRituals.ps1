param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot49-2026-12-11'
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function WriteText($p,$s){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$s,$u)}
$base='app/src/main/assets/novenas'
$refs=@{
 es=@('(Conversaciones con Mons. Escrivá de Balaguer, 55)','(Es Cristo que pasa, 48)','(Amigos de Dios, 39)','(Amigos de Dios, 55)','(Es Cristo que pasa, 47)','(Forja, 749)','(Camino, 826)','(Amigos de Dios, 120)','(Es Cristo que pasa, 49)')
 en=@('(Conversations with Monsignor Josemaría Escrivá, 55)','(Christ is Passing By, 48)','(Friends of God, 39)','(Friends of God, 55)','(Christ is Passing By, 47)','(The Forge, 749)','(The Way, 826)','(Friends of God, 120)','(Christ is Passing By, 49)')
 pt=@('(Entrevistas com Mons. Josemaria Escrivá, 55)','(É Cristo que passa, 48)','(Amigos de Deus, 39)','(Amigos de Deus, 55)','(É Cristo que passa, 47)','(Forja, 749)','(Caminho, 826)','(Amigos de Deus, 120)','(É Cristo que passa, 49)')
}
$col=@{es='De la Oración y Homilía del Beato Juan Pablo II, Chiquinquirá julio de 1986.';en='From the Prayer and Homily of Blessed John Paul II, Chiquinquirá, July 1986.';pt='Da Oração e Homilia do Beato João Paulo II, Chiquinquirá, julho de 1986.'}
$mex=@{es='Beato Juan Pablo II, México, 1979.';en='Blessed John Paul II, Mexico, 1979.';pt='Beato João Paulo II, México, 1979.'}
$rub=@{es='Finalizada la consideración del día se rezan tres Avemarías. Luego procede al rezo de los Misterios Gozos. Se concluye con la oración final.';en='After the day'+[char]0x2019+'s consideration, three Hail Marys are prayed. Then proceed to the recitation of the '+[char]0x201c+'Misterios Gozos.'+[char]0x201d+' Conclude with the final prayer.';pt='Terminada a consideração do dia, rezam-se três Ave-Marias. Em seguida, passa-se à recitação dos '+[char]0x201c+'Misterios Gozos'+[char]0x201d+'. Conclui-se com a oração final.'}
$positions=@(18,17,19,15,17,17,17,16,19)
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Exact catalog bodies; the displayed and shared text is never modified.','internal data class ReviewedEditorialRitual(val attribution: Int, val hailRubric: Int?)','','private val reviewedEditorialRituals = mapOf(')
$rows=@()
foreach($f in '093','266'){
 $id=if($f -eq '093'){'novena-a-san-josemaria-escriva'}else{'novena-a-nuestra-senora-de-chiquinquira'}
 $raw=ReadText "$base/$f.json"
 $expected=if($f -eq '093'){'9ea4b607946c12d994391b796c0d02fb357e33a29a9c65cd813f5387230170e8'}else{'a762ed5dfcdb5c2f630443f09d896af02a6a6e92676a3e504bdbbf2563448a4a'}
 if((Sha $raw) -cne $expected){throw "Baseline $f"}
 $a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 foreach($l in 'es','en','pt'){
  $lines+='    "'+$id+'|'+$l+'" to mapOf('
  foreach($d in $a.days){
   $day=[int]$d.dayNumber
   $p=@($d.prayer.$l -split '\n\s*\n'|ForEach-Object {$_.Trim()}|Where-Object {$_})
   $at=if($f -eq '093'){8}else{13}
   $ref=if($f -eq '093'){$refs[$l][$day-1]}elseif($day -eq 9){$mex[$l]}else{$col[$l]}
   if($p[$at] -cne $ref -or @($p|Where-Object {$_ -ceq $ref}).Count -ne 1){throw "Attribution $id $l $day"}
   $r='null'
   if($f -eq '266'){
    $r=$positions[$day-1]
    if($p[$r] -cne $rub[$l] -or @($p|Where-Object {$_ -ceq $rub[$l]}).Count -ne 1 -or $d.meditation.$l -ne '' -or $d.intentionGuidance.$l -ne ''){throw "Rubric $l $day"}
   }elseif($p.Count -ne 13 -or $d.prayer.$l -cne $d.meditation.$l){throw 'Escriva structure'}
   $h=Sha ($p -join ($nl+$nl))
   $lines+='        "'+$h+'" to ReviewedEditorialRitual('+$at+', '+$r+'),'
   $rows += [pscustomobject][ordered]@{file="$f.json";id=$id;lang=$l;day=$day;body_sha256=$h;attribution=$ref;attribution_index=$at;hail_rubric_index=$r;asset_sha256=$expected}
  }
  $lines+='    ),'
 }
}
$lines+=@(')','','internal fun reviewedEditorialRitual(id: String, language: AppLanguage, paragraphs: List<String>): ReviewedEditorialRitual? =','    reviewedEditorialRituals[id + "|" + language.code]?.get(reviewedBodyFingerprint(paragraphs))')
if($rows.Count -ne 54 -or @($rows.body_sha256|Sort-Object -Unique).Count -ne 54){throw 'coverage'}
$kt=($lines -join $nl)+$nl
$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
"54 exact bodies, 27 new ritual days, 54 attribution exclusions; Kotlin $(Sha $kt); CSV $(Sha $csv)"
if($Apply){$target='app/src/main/java/com/example/ui/screens/NovenaReviewedEditorialRituals.kt';if(Test-Path $target){throw 'exists'};WriteText $target $kt;WriteText "$dir/editorial-rituals.csv" $csv}
