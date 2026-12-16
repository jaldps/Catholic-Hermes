$peace=LT 'María, Reina de la Paz, ruega por nosotros.' 'Mary, Queen of Peace, pray for us.' 'Maria, Rainha da Paz, rogai por nós.'
$peaceRubric=LT 'Reza tres padrenuestros y tres avemarías.' 'Pray three Our Fathers and three Hail Marys.' 'Reza três pais-nossos e três ave-marias.'
$ritaRubrics=@((LT 'Tres avemarías.' 'Three Hail Marys.' 'Três ave-marias.'),(LT 'Cuatro avemarías.' 'Four Hail Marys.' 'Quatro ave-marias.'),(LT 'Quince avemarías.' 'Fifteen Hail Marys.' 'Quinze ave-marias.'))
$sourceReview=LT 'La edición histórica y sus traducciones requieren revisión competente y territorial antes de publicación.' 'The historical edition and its translations require competent and territorial review before publication.' 'A edição histórica e suas traduções requerem revisão competente e territorial antes da publicação.'
$assetCandidates='docs/tasks/novena-restoration-r2-candidates'
function Candidate($n,$old){
 if($n -in $codex){return FromRef 'c2c6de1955daf5b5bd8684b4534c976e3d0f8d99' "docs/tasks/novena-codex-r2-historical-completion/candidatos/$n.json"}
 if($n -in $coord){return FromRef 'd99bab98cfe1a0dcbf34247766601aefae5932fe' "docs/tasks/novena-coordinador-lot43/HIST/$n/$n-candidate.json"}
 if($n -eq '096'){return ReadText "$dir/096-historic-candidate.json"|ConvertFrom-Json}
 if($n -eq '189'){return ReadText "$dir/189-puebla-common-candidate.json"|ConvertFrom-Json}
 if($n -eq '074'){return ReadText "$assetCandidates/074-es-lasance-alternative.json"|ConvertFrom-Json}
 if($n -eq '274'){return ReadText "$assetCandidates/274-paredes-1869-annotated.json"|ConvertFrom-Json}
 return Json $old|ConvertFrom-Json
}
function InsertBlock($p,$at,$codes,$l){
 $before=@();$after=@()
 if($at -ge 0){$before=@($p[0..$at])}
 if($at+1 -lt $p.Count){$after=@($p[($at+1)..($p.Count-1)])}
 return @($before)+@(Formula $l $codes)+@($after)
}
$meta=@{
'015'=(LT 'Novena histórica del Carmen (Noronha, 1747).' 'Historical Our Lady of Mount Carmel novena (Noronha, 1747).' 'Novena histórica do Carmo (Noronha, 1747).')
'025'=(LT 'Preparación histórica de Pentecostés con invocación propia a María Reina de los Apóstoles.' 'Historical Pentecost preparation with an original invocation to Mary Queen of the Apostles.' 'Preparação histórica de Pentecostes com invocação própria a Maria Rainha dos Apóstolos.')
'033'=(LT 'Novena a Nuestra Señora de la Paz: súplicas propias y oración histórica de Picpus (1899).' 'Our Lady of Peace novena: original petitions and a historical prayer from Picpus (1899).' 'Novena a Nossa Senhora da Paz: súplicas próprias e oração histórica de Picpus (1899).')
'055'=(LT 'Novena histórica de san Benito de Nursia (1842/1850).' 'Historical Saint Benedict of Nursia novena (1842/1850).' 'Novena histórica de São Bento de Núrsia (1842/1850).')
'074'=(LT 'Tres invocaciones históricas a san Francisco de Asís (Lasance, 1914).' 'Three historical invocations to Saint Francis of Assisi (Lasance, 1914).' 'Três invocações históricas a São Francisco de Assis (Lasance, 1914).')
'096'=(LT 'Formulario salesiano histórico con tres ciclos y colecta de san Juan Bosco.' 'Historical Salesian form with three cycles and the collect of Saint John Bosco.' 'Formulário salesiano histórico com três ciclos e coleta de São João Bosco.')
'104'=(LT 'Oración diaria histórica a san Judas Tadeo (Ovando, 1802).' 'Historical daily prayer to Saint Jude (Ovando, 1802).' 'Oração diária histórica a São Judas Tadeu (Ovando, 1802).')
'122'=(LT 'Nueve peticiones a san Pedro Calungsod con oraciones comunes propias.' 'Nine petitions to Saint Pedro Calungsod with original common prayers.' 'Nove súplicas a São Pedro Calungsod com orações comuns próprias.')
'151'=(LT 'Nueve súplicas por misericordia y los difuntos con santa Cristina la Admirable.' 'Nine petitions for mercy and the departed with Saint Christina the Astonishing.' 'Nove súplicas por misericórdia e pelos falecidos com Santa Cristina, a Admirável.')
'161'=(LT 'Nueve súplicas con santa Genoveva por la caridad y la paz.' 'Nine petitions with Saint Genevieve for charity and peace.' 'Nove súplicas com Santa Genoveva pela caridade e pela paz.')
'176'=(LT 'Oración histórica atribuida a santa Liduvina y súplica de intercesión propia.' 'Historical prayer attributed to Saint Lidwina and an original intercession.' 'Oração histórica atribuída a Santa Liduvina e súplica de intercessão própria.')
'178'=(LT 'Colecta dominicana histórica de santa Margarita de Castello con intercesión propia.' 'Historical Dominican collect of Saint Margaret of Castello with original intercession.' 'Coleta dominicana histórica de Santa Margarida de Castello com intercessão própria.')
'189'=(LT 'Formulario histórico común de Santa Rita (Puebla, 1782), con súplica vocacional propia el día 5.' 'Historical common form of Saint Rita (Puebla, 1782), with an original vocational petition on day 5.' 'Formulário histórico comum de Santa Rita (Puebla, 1782), com súplica vocacional própria no dia 5.')
'195'=(LT 'Oración histórica de santa Teresita (1895) con intercesión propia.' 'Historical prayer of Saint Thérèse (1895) with original intercession.' 'Oração histórica de Santa Teresinha (1895) com intercessão própria.')
'213'=(LT 'Novena histórica al Inmaculado Corazón de María (Lings, 1897).' 'Historical novena to the Immaculate Heart of Mary (Lings, 1897).' 'Novena histórica ao Imaculado Coração de Maria (Lings, 1897).')
'272'=(LT 'Nueve súplicas bíblicas propias al Divino Niño Jesús.' 'Nine original Scripture-inspired petitions to the Divine Child Jesus.' 'Nove súplicas bíblicas próprias ao Divino Menino Jesus.')
'274'=(LT 'Novena histórica de santa Eduviges (Paredes, 1869); laguna del impreso señalada.' 'Historical Saint Hedwig novena (Paredes, 1869); gap in the print identified.' 'Novena histórica de Santa Edwiges (Paredes, 1869); lacuna do impresso assinalada.')
}
foreach($n in $ids){
 $old=ReadText "$root/$n.json"|ConvertFrom-Json
 $b=Candidate $n $old
 $id=@($cat|? bodyFile -eq "$n.json")[0].id
 Assert ($b.days.Count -eq $old.days.Count) "days $n"
 foreach($l in 'es','en','pt'){
  $urls=@();$li=@('es','en','pt').IndexOf($l)
  for($i=0;$i -lt $b.days.Count;$i++){
   $d=$b.days[$i];$od=$old.days[$i];$p=@(Parts $d.prayer.$l);$blocks=@()
   $oldRules.Add([pscustomobject]@{id=$id;lang=$l;hash=(Finger $od.prayer.$l)})
   if($n -eq '132'){
    if($i -eq 8){
     $h0=Finger $od.prayer.$l;$p+=@($sebClose.$l,$sebVR.$l,$sebCollect.$l)
     $d.prayer.$l=JoinParts $p;$d.meditation.$l=$d.prayer.$l
     $h1=Finger $d.prayer.$l;$seq=One $seq ('"'+$h0+'"') ('"'+$h0+'", "'+$h1+'"')
     AddNote $d $l ((LT 'Cierre latino de la p. 14 de Cartaya: antífona, versículo y colecta, en traducción propia.' 'Latin ending on Cartaya p. 14: antiphon, versicle and collect, in an original translation.' 'Fecho latino da p. 14 de Cartaya: antífona, versículo e coleta, em tradução própria.').$l)
    }
    continue
   }
   $source=if($d.editorialSourceUrls -and $d.editorialSourceUrls.$l){$d.editorialSourceUrls.$l}else{[string]$d.editorialSourceUrl}
   switch($n){
    '015' {
     $at=@(0..($p.Count-1)|?{$p[$_] -match '^(Tres avemarías|Three Hail Marys|Três Ave-Marias)'})
     Assert ($at.Count -eq 1) "015 anchor $l $i"
     $p=InsertBlock $p $at[0] 'HHHS' $l
     $blocks=@(Block $at[0] 'HHHS' (($at[0]+1)..($at[0]+4)))
     $p+=@($intents[$l]);AddNote $d $l $editorial.$l
    }
    '025' {
     $p=@($p[0..2])+@($p[4..($p.Count-6)])+@($inter[$n].$l,$three.$l)+@(Formula $l 'FHG')+@($p[($p.Count-2)..($p.Count-1)])
     $at=$p.Count-6;$blocks=@(Block $at 'FHG' (($at+1)..($at+3)))
     AddNote $d $l $editorial.$l
    }
    '033' {
     $q=if($i -eq 3){@(Parts $od.prayer.$l)[3]}else{$petitions.$n[$i][$li]}
     $p=@($opening[$l])+@($intents[$l],$q,$closing.$l,$peaceRubric.$l)+@(Formula $l 'FFFHHH')+@($peace.$l,$peace.$l,$peace.$l)+@($opening[$l])
     $blocks=@((Block 5 'FFFHHH' (6..11)))
     Note $d $l ($independent.$l+' '+((LT 'Día 4: oración del testimonio de Picpus de 1899; no se atribuyen las otras súplicas al impreso.' 'Day 4: prayer from the 1899 Picpus witness; the other petitions are not attributed to the print.' 'Dia 4: oração do testemunho de Picpus de 1899; as demais súplicas não são atribuídas ao impresso.').$l))
     $source=if($i -eq 3){$picpus}else{$mach}
    }
    '055' {
     $at=if($i -eq 0){22}else{11}
     Assert ($p.Count -gt ($at+5)) "055 $l $i"
     $p=@($p[0..$at])+@(Formula $l 'FFF')+@($p[$at+2])+@(Formula $l 'HHH')+@($p[$at+4])+@(Formula $l 'G')+@($p[($at+6)..($p.Count-1)])
     $blocks=@((Block $at 'FFF' (($at+1)..($at+3))),(Block ($at+4) 'HHH' (($at+5)..($at+7))),(Block ($at+8) 'G' @($at+9)))
     $p=@($p|?{$_ -notmatch '^(Humiliavit semetipsum|Oratio\. Respice|Beatam me dicent|Oratio\. Concede|Hodie sanctus Benedictus|Oratio\. Omnipotens|Antiphona\. Sanctissime|Oremus\. Omnipotens)'})
     $source='https://books.google.es/books?id=Cv484Qbr79AC';$urls+=@('https://patrimoniodigital.castillalamancha.es/bidicam/es/consulta/registro.do?id=11259')
     AddNote $d $l ($editorial.$l+' '+$care.$l)
    }
    '074' {
     $q=if($l -eq 'es'){@($p[3],$p[5],$p[7])}elseif($l -eq 'en'){@($p[9],$p[11],$p[13])}else{$francisPT}
     $p=@($opening[$l])+@($intents[$l],$q[0],$prayers[$l].G,$q[1],$prayers[$l].G,$q[2],$prayers[$l].G)+@($opening[$l])
     $blocks=@((Block 3 'G' @(4)),(Block 5 'G' @(6)),(Block 7 'G' @(8)))
     Note $d $l ($meta[$n].$l+' '+$editorial.$l+' '+$care.$l)
     $source='https://archive.org/download/prayerbookreligi00lasauoft/page/n1043.jpg'
    }
    '096' {
     Assert ($p.Count -eq 13) "096 $l $i"
     $p=@($p[0],$p[1],$inter[$n].$l,$nine.$l)+@(Formula $l 'FHGFHGFHG')+@($p[11],$p[12])
     $blocks=@(Block 3 'FHGFHGFHG' (4..12))
     AddNote $d $l ($editorial.$l+' '+$care.$l)
    }
    '122' {
     $at=$p.Count-7;Assert ($at -in 11,12) "122 $l $i"
     $q=@($p[9..($at-1)])
     $p=@($opening[$l])+@($calOpen.$l,$intents[$l],$calCommon.$l)+$q+@($three.$l)+@(Formula $l 'FHG')+@($p[$at+3],$calClose.$l,$p[$at+4])+@($opening[$l])
     $anchor=5+$q.Count;$blocks=@(Block $anchor 'FHG' (($anchor+1)..($anchor+3)))
     $source='https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/'
     $s=(LT 'Las nueve peticiones aportadas por Jose se conservan con sus traducciones; el marco común y cierre son composiciones propias independientes, no transcripción del cierre de Cebú o Manila.' 'The nine petitions supplied by Jose and their translations are preserved; the common frame and closing are independent original compositions, not a transcription of Cebu or Manila.' 'As nove súplicas fornecidas por Jose e suas traduções são preservadas; a moldura comum e o fecho são composições próprias independentes, não transcrição de Cebu ou Manila.').$l
     if($i -in 4,7,8){$s+=' '+[string]$od.editorialNote.$l}
     Note $d $l ($s+' '+$care.$l)
    }
    {$_ -in '151','161','272'} {
     $q=$petitions.$n[$i][$li];$p=@($opening[$l])+@($intents[$l],$q)
     if($inter.ContainsKey($n)){$p+=@($inter[$n].$l)}
     $p+=@($closing.$l,$three.$l);$at=$p.Count-1;$p+=@(Formula $l 'FHG')+@($opening[$l])
     $blocks=@(Block $at 'FHG' (($at+1)..($at+3)))
     $s=$independent.$l+' '+$care.$l
     if($n -eq '151'){$s+=' '+((LT 'La oración por los difuntos no garantiza liberaciones; los relatos hagiográficos no son diagnóstico médico. CEC 1030–1032, 2288–2289.' 'Prayer for the departed does not guarantee release; hagiographic accounts are not medical diagnoses. CCC 1030–1032, 2288–2289.' 'A oração pelos falecidos não garante libertações; relatos hagiográficos não são diagnóstico médico. CIC 1030–1032, 2288–2289.').$l)}
     Note $d $l $s;$source=$mach
     Put $d scripture $petitions.$n[$i][3]
    }
    {$_ -in '176','178','195'} {
     $at=$p.Count-2;$p=@($p[0..($at-1)])+@($inter[$n].$l,$three.$l)+@(Formula $l 'FHG')+@($p[$at..($p.Count-1)])
     $blocks=@(Block ($at+1) 'FHG' (($at+2)..($at+4)));AddNote $d $l ($editorial.$l+' '+$care.$l)
    }
    '189' {
     Assert ($p.Count -eq 31) "189 $l $i"
     $q=@($p[0..3]);if($i -eq 4){$q+=@($ritaD5.$l)}
     $at=$q.Count
     for($j=0;$j -lt 3;$j++){
      $codes='H'*(@(3,4,15)[$j]);$a0=$q.Count;$q+=@($ritaRubrics[$j].$l)+@(Formula $l $codes)
      $blocks+=@(Block $a0 $codes (($a0+1)..($a0+$codes.Length)))
     }
     $p=$q+@($p[26..30]);AddNote $d $l ($editorial.$l+' '+$care.$l+' '+((LT 'El día 5 añade una súplica vocacional propia, no la propia histórica ni moderna. La oración por una buena muerte se refiere al fin natural de la vida; no exige tolerar violencia.' 'Day 5 adds an original vocational petition, not the historical or modern proper. Prayer for a good death refers to the natural end of life; it does not require tolerating abuse.' 'O dia 5 acrescenta uma súplica vocacional própria, não a própria histórica ou moderna. A oração pela boa morte refere-se ao fim natural da vida; não exige tolerar violência.').$l))
    }
    '274' {
     $at=@(0..($p.Count-1)|?{$p[$_] -match '^(Tres Padrenuestros|Three Our Fathers|Três Pais-nossos)'})
     Assert ($at.Count -eq 1) "274 $l $i"
     $p=InsertBlock $p $at[0] 'FFFHHH' $l
     $blocks=@(Block $at[0] 'FFFHHH' (($at[0]+1)..($at[0]+6)))
     AddNote $d $l ($editorial.$l+' '+((LT 'El número de glorias no está determinado por la rúbrica; no se inventa.' 'The rubric does not determine the number of Glory Bes; none is invented.' 'A rubrica não determina o número de glórias; não se inventa.').$l))
    }
   }
   $d.prayer.$l=JoinParts $p;$d.meditation.$l=$d.prayer.$l
   Put $d editorialNoteBeforePrayer $true
   Put $d editorialNoteBeforePrayerLanguages (LT 'true' 'true' 'true')
   # The global boolean applies to all languages; avoid a conflicting per-language override.
   if($d.PSObject.Properties['editorialNoteBeforePrayerLanguages']){$d.PSObject.Properties.Remove('editorialNoteBeforePrayerLanguages')}
   if($source){Source $d $l $source;$urls+=@($source)}
   AddNote $d $l $sourceReview.$l
   Rule $id $n $l $d $blocks
  }
  if($n -eq '132'){
   Action $n $l 'edicion_historica_pendiente_revision' 'Restored Cartaya p.14 D9 closing from existing independent critique; historical counters preserved.' $null @() $null
  }else{
   $origin=$meta[$n].$l+' '+[string]$b.days[0].editorialNote.$l
   $urls=@($urls|Sort-Object -Unique)
   Prov $id $l $origin $null $urls
   Action $n $l 'edicion_historica_pendiente_revision' 'Current historical or independent editorial form installed; independent competent and territorial review required. Previous witness preserved in Git.' $origin $urls $meta[$n].$l
  }
 }
 if($n -in $original -or $n -in '074','096','104','176','178','189','195','213'){
  for($i=0;$i -lt $b.days.Count;$i++){Put $b.days[$i] theme (LT "Día $($i+1)" "Day $($i+1)" "Dia $($i+1)")}
 }
 Finish $n $old $b
 if($n -eq '122'){
  $p="$root/index.json";$s=Current $p;$h=[regex]::Match($s,'\{"id":"'+[regex]::Escape($id)+'",.*?"dayNumbers":\[[0-9,]+\]\}')
  $v=$h.Value|ConvertFrom-Json;$v.tags=@($v.tags|?{$_ -ne 'external_complete_edition_en'});$out[$p]=One $s $h.Value (Json $v)
 }
}
$out[$lot]=$seq
$kt='app/src/main/java/com/example/ui/screens/NovenaAdoptedHistoricalBodies.kt'
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','import com.example.data.models.LocalizedText','','// Exact reviewed current forms; legacy fingerprints retain their original rules.','private data class HistoricalBlock(val at: Int, val codes: String, val written: List<Int>)','private val adoptedHistoricalBodies = mapOf(')
foreach($g in $rules|Group-Object id,lang,hash){
 $r=$g.Group[0];$bs=@($r.blocks|%{'HistoricalBlock('+ $_.at+', "'+$_.codes+'", listOf('+($_.written -join ', ')+'))'})
 $lines+='    "'+$r.id+'|'+$r.lang+'|'+$r.hash+'" to listOf<HistoricalBlock>('+($bs -join ', ')+'),'
}
$lines+=@(')','private val adoptedHistoricalPrevious = mapOf(')
foreach($g in $oldRules|?{$_.id -ne 'novena-a-san-sebastian'}|Group-Object id,lang){
 $r=$g.Group[0];if($r.id -notin $rules.id){continue}
 $hs=@($g.Group.hash|Sort-Object -Unique|%{'"'+$_+'"'})
 $lines+='    "'+$r.id+'|'+$r.lang+'" to setOf('+($hs -join ', ')+'),'
}
$lines+=@(')','internal fun adoptedHistoricalBlocks(id: String, language: AppLanguage, paragraphs: List<String>): List<NovenaCountBlock>? {','    val key = id + "|" + language.code','    val previous = adoptedHistoricalPrevious[key] ?: return null','    val hash = reviewedBodyFingerprint(paragraphs)','    val blocks = adoptedHistoricalBodies[key + "|" + hash] ?: return if (hash in previous) null else emptyList()','    fun label(c: Char): String = when (c) {',"        'F' -> LocalizedText("+ '"Padre nuestro", "Our Father", "Pai-Nosso").get(language)',"        'H' -> LocalizedText("+ '"Avemaría", "Hail Mary", "Ave-Maria").get(language)',"        'G' -> LocalizedText("+ '"Gloria", "Glory Be", "Glória").get(language)',"        'S' -> LocalizedText("+ '"Salve Reina", "Hail, Holy Queen", "Salve Rainha").get(language)','        else -> error("Unknown historical step")','    }','    return blocks.map { NovenaCountBlock(it.at, it.codes.map(::label), it.written) }','}')
$out[$kt]=($lines -join $nl)+$nl
$p='app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt';$anchor='internal fun novenaCountBlocks(id: String, language: AppLanguage, paragraphs: List<String>): List<NovenaCountBlock> {'
$out[$p]=One (Current $p) $anchor ($anchor+$nl+'    adoptedHistoricalBlocks(id, language, paragraphs)?.let { return it }')
$p='app/src/main/java/com/example/ui/screens/NovenaNarration.kt';$anchor='    val blocks = novenaCountBlocks(id, language, paragraphs)'
$out[$p]=One (Current $p) $anchor ('    if (adoptedHistoricalBlocks(id, language, paragraphs) != null) return text'+$nl+$anchor)
$out[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
Assert ($m.Count -eq 792 -and $cat.Count -eq 264) 'inventory'
if($Apply){
 foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
 foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/changes.csv"),(($changes|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl,$u)
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/new-rules.json"),(Json @($rules.ToArray()))+$nl,$u)
}
$changes|Format-Table -AutoSize
"Rules: $($rules.Count); changed prayers: $(($changes|Measure-Object changed_prayers -Sum).Sum)"
