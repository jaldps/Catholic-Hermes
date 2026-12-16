param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
[Console]::OutputEncoding=$u
$OutputEncoding=$u
$root='app/src/main/assets/novenas'
$ev='docs/tasks/novena-source-evidence'
$dir="$ev/r2-owner-decisions-2026-12-12"
$base='86ce7ff5b5938a9b013b7a873b3022ff7f94229c'
function Assert($ok,$msg){if(!$ok){throw $msg}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Json($x){ConvertTo-Json -InputObject $x -Depth 60 -Compress}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function One($s,$old,$new){Assert (([regex]::Matches($s,[regex]::Escape($old))).Count -eq 1) "expected one occurrence: $old";$s.Replace($old,$new)}
function Put($o,$k,$v){$o|Add-Member NoteProperty $k $v -Force}
function LText($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
function Parts([string]$s){@($s -split '\n\s*\n'|%{$_.Trim()}|?{$_})}
function Finger([string]$s){Sha ((Parts $s)-join ($nl+$nl))}
function AtGit($rev,$p){$s=(git show "${rev}:$p"|Out-String);Assert ($LASTEXITCODE -eq 0) "git source $p";$s|ConvertFrom-Json}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2' -and (git rev-parse HEAD) -eq $base) 'base branch'
Assert (@(git diff --cached --name-only).Count -eq 0) 'stage not empty'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
$protected=@{'012.json'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262.json'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263.json'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267.json'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268.json'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269.json'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271.json'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276.json'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
foreach($f in $protected.Keys){Assert ((Hash "$root/$f") -eq $protected[$f] -and (git ls-files -v -- "$root/$f") -eq "H $root/$f") "protected $f"}
$mp='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fp='app/src/test/resources/novena-body-hashes.json';$ip="$root/index.json"
$matrix=@(Import-Csv $mp -Encoding UTF8);$fixture=ReadText $fp;$index=ReadText $ip
$cat=$index|ConvertFrom-Json
$bodies=@{};$original=@{};$updates=@{};$actions=@{};$provenance=@{};$meta=@{};$rules=New-Object 'System.Collections.Generic.List[object]';$evidence=@()
function Body($n){
 if(!$bodies.ContainsKey($n)){
  $p="$root/$n.json";$raw=ReadText $p
  $bodies[$n]=$raw|ConvertFrom-Json;$original[$n]=$raw|ConvertFrom-Json
  $f=@($matrix|? archivo -eq "$n.json")
  Assert ($f.Count -eq 3 -and @($f|? sha256_candidato -ne (Hash $p)).Count -eq 0) "body base $n"
 }
 $bodies[$n]
}
function Mark($n,$l,$state,$action,$origin,$source,$desc){
 $actions["$n|$l"]=[pscustomobject]@{state=$state;action=$action;origin=$origin;source=$source;desc=$desc}
}
function UpdateOrigin($n,$l,$origin,$source){
 $key=($cat|? bodyFile -eq "$n.json").id
 foreach($file in Get-ChildItem "$root/provenance" -Filter '*.json'){
  $path="$root/provenance/$($file.Name)"
  $raw=if($updates.ContainsKey($path)){$updates[$path]}else{ReadText $path}
  $m=[regex]::Matches($raw,'(?ms)^  \{\r?\n[ \t]+"id":[ \t]+"'+[regex]::Escape($key)+'",.*?^  \}(?=,?\r?$)')
  if($m.Count -eq 1){
   $p=$m[0].Value|ConvertFrom-Json
   if($origin){$p.origin.$l=$origin}
   if($source -and $source -notin $p.sources){$p.sources=@($p.sources)+@($source)}
   $new=((ConvertTo-Json -InputObject $p -Depth 40) -split '\r?\n'|%{'  '+$_})-join $nl
   $updates[$path]=One $raw $m[0].Value $new
   return
  }
 }
 throw "missing provenance $n"
}
function SetSource($d,$l,$url){
 if(!$d.PSObject.Properties['editorialSourceUrls'] -or !$d.editorialSourceUrls){
  $old=$d.editorialSourceUrl
  Put $d editorialSourceUrls (LText $old $old $old)
 }
 $d.editorialSourceUrls.$l=$url
 Put $d editorialSourceUrl $null
}
function Note($d,$l,$s){
 if(!$d.PSObject.Properties['editorialNote'] -or !$d.editorialNote){Put $d editorialNote (LText '' '' '')}
 $d.editorialNote.$l=$s
}
function SetPrayer($d,$l,$s){$d.prayer.$l=$s;$d.meditation.$l=$s}
function AddRule($n,$l,$block,$codes,$written){
 $id=($cat|? bodyFile -eq "$n.json").id
 $hashes=@($bodies[$n].days|%{Finger $_.prayer.$l}|Sort-Object -Unique)
 $rules.Add([pscustomobject]@{n=$n;id=$id;lang=$l;hashes=$hashes;at=$block;codes=$codes;written=$written})
}
# Exact previously reviewed grammatical candidates.
$b=Body '046'
foreach($e in Import-Csv "$ev/lot68-2026-12-12/046-editorial-candidate.csv" -Encoding UTF8){
 $d=$b.days[[int]$e.day-1];$l=$e.lang
 foreach($field in 'prayer','meditation'){
  Assert ((Sha $d.$field.$l) -eq $e.old_sha256) '046 candidate body hash'
  $d.$field.$l=One $d.$field.$l $e.old_text $e.candidate_text
  Assert ((Sha $d.$field.$l) -eq $e.candidate_sha256) '046 corrected body hash'
 }
}
foreach($l in 'es','pt'){Mark '046' $l 'correccion_puntual_alcance_documentado_pendiente_critica' 'Jose ratificó la corrección gramatical 046, lote 68; no es transcripción literal del testigo. Revisión lingüística y derechos subyacentes según corresponda.' '' '' ''}
$b=Body '212'
foreach($e in Import-Csv "$ev/residual-2026-12-11/B/212-erratas.csv" -Encoding UTF8){
 $d=$b.days[[int]$e.day-1];$l=$e.lang
 foreach($field in 'prayer','meditation'){$d.$field.$l=One $d.$field.$l $e.old $e.new}
}
foreach($l in 'es','en'){Mark '212' $l 'correccion_puntual_alcance_documentado_pendiente_critica' 'Jose ratificó las veinte operaciones gramaticales; la cardinalidad del Gloria inicial ES no está determinada por el testigo; no se altera el orden ni se añaden fórmulas.' '' '' ''}
$b=Body '222'
$cand=ReadText 'docs/tasks/novena-codex-r2-final-work/B-candidates.json'|ConvertFrom-Json
foreach($e in $cand.files.'222.json'.edits){foreach($i in $e.days){foreach($f in $e.fields){$l=$e.language;$b.days[$i-1].$f.$l=One $b.days[$i-1].$f.$l $e.before $e.after}}}
foreach($l in 'en','pt'){Mark '222' $l 'traduccion_local_completa_pendiente_critica' 'Jose ratificó el contraste causal D1 y el símil EN propuesto por Codex; traducción propia; ES, 13 estribillos y 12 estrofas preservados.' '' '' ''}
# The Brazilian Frassati form is already active in all three languages.
$b=Body '127'
$origin=LText 'Formulario brasileño de las bienaventuranzas, Pier Giorgio Frassati – Brasil (12-X-2010, actualizado 8-I-2011); traducciones propias ES/EN. Jose ratificó esta base y la atribución; no se afirma filiación con Deeter ni licencia de terceros.' 'Brazilian Beatitudes form, Pier Giorgio Frassati – Brasil (12 Oct 2010, updated 8 Jan 2011); own ES/EN translations. Jose approved this source and attribution; no claim of descent from Deeter or third-party licence.' 'Formulário brasileiro das bem-aventuranças, Pier Giorgio Frassati – Brasil (12/10/2010, atualizado 08/01/2011); traduções próprias ES/EN. Jose ratificou esta base e a atribuição; não se afirma filiação a Deeter nem licença de terceiros.'
foreach($l in 'es','en','pt'){
 Assert (@($b.days|%{$_.prayer.$l}|Sort-Object -Unique).Count -eq 9) "127 $l"
 Mark '127' $l 'traduccion_local_completa_pendiente_critica' 'Base brasileña y traducciones propias ratificadas por Jose; se conservan las nueve particulares, variantes y notas. Revisión independiente pendiente; no se afirma nueva licencia de terceros.' $origin.$l 'https://www.piergiorgio.com.br/?p=167' ''
}
# Cartaya historical Portuguese candidate already collated with the print.
$b=Body '132'
$c=ReadText 'docs/tasks/novena-restoration-r2-candidates/132-cartaya-pt-alternative.json'|ConvertFrom-Json
$p=ReadText 'docs/tasks/novena-restoration-r2-candidates/132-cartaya-provenance.json'|ConvertFrom-Json
$url='https://idus.us.es/items/3bb179bd-e034-44d2-a160-d1f0d9cf1206'
for($i=0;$i -lt 9;$i++){
 $d=$b.days[$i];$v=$c.days[$i]
 SetPrayer $d pt $v.prayer.pt
 Note $d pt $v.editorialNote.pt
 if($i -eq 0){SetSource $d pt $url}
}
Mark '132' pt 'traduccion_historica_critica_documental_favorable' 'Jose autorizó el cambio de familia: Cartaya, siglo XVIII, pp. 3–13, traducción PT propia ya cotejada. La edición parroquial permanece testigo de la forma anterior, no se mezclan familias.' $p.origin.pt $url 'Novena histórica de Francisco de Paula Cartaya y Barco (séc. XVIII), traduzida do espanhol; nove orações próprias.'
# Recover the exact Vilariño candidate, without overwriting later ES/EN changes.
$b=Body '210';$c=AtGit 'cc6d8670' "$root/210.json";$p=(AtGit 'cc6d8670' "$root/provenance/p4.json")|? id -eq 'novena-al-corazon-sagrado-de-jesus'
$url='https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up'
for($i=0;$i -lt 9;$i++){
 $d=$b.days[$i];$v=$c.days[$i]
 SetPrayer $d pt $v.prayer.pt;Note $d pt $v.editorialNote.pt
 if($i -eq 0){SetSource $d pt $url}
}
Mark '210' pt 'traduccion_historica_critica_documental_favorable' 'Jose autorizó Vilariño 1923 pp.349–354 en lugar de serie CNP/Oremus; traducción PT propia del candidato cc6d8670. No se copia la serie moderna restringida. ES/EN preservados.' $p.origin.pt $url 'Novena histórica de Remigio Vilariño, S.J. (1923), tradução própria, com nove orações particulares.'
# Atocha: historical common prayers and nine particular blocks. Names of prayers
# preserve the rubric; ordering of the offerings is the owner's editorial choice.
$b=Body '215';$c=ReadText 'docs/tasks/novena-restoration-r2-candidates/215-vanegas-fragments-annotated.json'|ConvertFrom-Json
$head=LText 'Acto de contrición' 'Act of contrition' 'Ato de contrição'
$opening=LText 'Oración común inicial' 'Common opening prayer' 'Oração comum inicial'
$proper=LText 'Oración propia del día' 'Proper prayer for the day' 'Oração própria do dia'
$closing=LText 'Oración común final' 'Common closing prayer' 'Oração comum final'
$offering=LText 'Ofrecimiento mariano' 'Marian offering' 'Oferecimento mariano'
$gl=LText 'Gloria al Padre.' 'Glory Be.' 'Glória ao Pai.'
$order=LText 'Disposición editorial ratificada: oración común inicial, propias del día, oración común final y ofrecimiento mariano; no se atribuye este orden a una rúbrica inequívoca del impreso.' 'Approved editorial arrangement: common opening prayer, proper daily prayers, common closing prayer and Marian offering; this is not claimed to be an unambiguous rubric in the print.' 'Disposição editorial ratificada: oração comum inicial, próprias do dia, oração comum final e oferecimento mariano; não se atribui esta ordem a uma rubrica inequívoca do impresso.'
$url=$c.source.pdf
foreach($l in 'es','en','pt'){
 for($i=0;$i -lt 9;$i++){
  $d=$b.days[$i];$v=$c.days[$i]
  $blocks=@($head.$l,$c.common.contrition.$l,$opening.$l,$c.common.marianPrayer.$l,$c.common.marianPrayerRubrics.$l[1],$v.invocation.$l,$v.historicalNarrative.$l,$proper.$l,$v.properPrayer.$l)
  if($i -ge 2){$blocks+=@($gl.$l)}
  $blocks+=@($v.sourceRubric.$l,$closing.$l,$c.common.childPrayer.$l,$offering.$l,$c.common.marianOffering.$l)
  SetPrayer $d $l ($blocks -join ($nl+$nl))
  $note=$v.editorialNote.$l
  $note=$note.Replace('La disposición de los ofrecimientos y el Gloria requiere ratificación.','').Replace('The order of the offerings and the Glory Be requires ratification.','').Replace('A disposição dos oferecimentos e do Glória requer ratificação.','')
  Note $d $l ($note.Trim()+' '+$order.$l)
  Put $d editorialNoteBeforePrayer $true
  if($i -eq 0){SetSource $d $l $url}
 }
 $ori=LText 'Impreso Vanegas Arroyo, México, ca.1898–1908 (estimación); ES transcripción cotejada, nueve propias y comunes.' 'Vanegas Arroyo historical print, Mexico, ca.1898–1908 (estimated); reviewed own translation from Spanish.' 'Impresso histórico Vanegas Arroyo, México, c.1898–1908 (estimativa); tradução própria cotejada do espanhol.'
 $desc=LText 'Edición histórica mexicana de nueve jornadas, con jaculatorias, relatos y oraciones propias.' 'Historical Mexican nine-day edition, with invocations, accounts and proper prayers.' 'Edição histórica mexicana de nove dias, com jaculatórias, relatos e orações próprias.'
 Mark '215' $l 'transcripcion_historica_critica_documental_favorable' 'Jose ratificó familia y orden de comunes. Gloria D3 explícito, D4–9 mención singular; no añadido D1–2. Rúbricas por nombre, sin contador conjetural. Contexto diario separado.' $ori.$l $url $desc.$l
}
# Guadalupe: owner chose recitation by name, not optional. Retain the original
# optional rubric as source evidence outside the prayer, not as a false attribution.
$b=Body '238'
$labels=LText 'Rezar el Padrenuestro, el Avemaría y el Gloria al Padre.' 'Pray the Our Father, Hail Mary and Glory Be.' 'Rezar o Pai-Nosso, a Ave-Maria e o Glória ao Pai.'
$note=LText 'La fuente digital presenta estas tres oraciones como facultativas. Por decisión editorial de Jose, Catholic1 propone rezarlas en esta novena, por sus nombres, sin modificar la oración del cardenal ni atribuir esta disposición al original.' 'The digital witness presents these three prayers as optional. By Jose’s editorial decision, Catholic1 directs the faithful to pray them by name, without changing the Cardinal’s prayer or attributing this arrangement to the original.' 'O testemunho digital apresenta estas três orações como facultativas. Por decisão editorial de Jose, Catholic1 orienta rezá-las pelos nomes, sem alterar a oração do cardeal nem atribuir esta disposição ao original.'
$url='https://catholicnovenaapp.com/novenas/cardinal-burke-our-lady-of-guadalupe-novena/'
foreach($l in 'es','en','pt'){
 foreach($d in $b.days){
  $p=Parts $d.prayer.$l
  $end=if($l -eq 'es'){28}else{10}
  Assert ($p.Count -eq ($end+4) -and $p[6] -match 'opciona|optional') "238 original structure $l"
  SetPrayer $d $l (($p[0..5]+@($labels.$l)+$p[$end..($p.Count-1)])-join ($nl+$nl))
  Note $d $l $note.$l
  if($d.dayNumber -eq 1){SetSource $d $l $url}
 }
 AddRule '238' $l 6 'FHG' @()
 Mark '238' $l 'orden_lector_corregido_pendiente_cotejo_edicion' 'Jose ratificó rezar las tres fórmulas por nombre, sin opción de omisión ni expansión automática de audio. La indicación facultativa del testigo se documenta separadamente; texto principal intacto. Derechos de la oración moderna y traducciones por acreditar.' '' $url ''
}
# Magnificat: use the already installed traditional prayer text, not a recording.
$b=Body '265'
$src=ReadText 'app/src/main/java/com/example/data/repository/PrayerAndNovenaData.kt'
$section=$src.Substring($src.IndexOf('id = "magnificat"'));$s=[regex]::Match($section,'(?s)leaderText = LocalizedText\(\s*("(?:\\.|[^"\\])*"),\s*("(?:\\.|[^"\\])*"),\s*("(?:\\.|[^"\\])*")')
Assert $s.Success 'Magnificat text'
$mag=LText ($s.Groups[1].Value|ConvertFrom-Json) ($s.Groups[2].Value|ConvertFrom-Json) ($s.Groups[3].Value|ConvertFrom-Json)
$rub=LText 'Se canta el Magnificat concluyendo con el Padre nuestro y el ave María.' 'The Magnificat is sung, concluding with the Our Father and the Hail Mary.' 'Canta-se o Magnificat, concluindo com o Pai-Nosso e a Ave-Maria.'
$end=LText 'Padre nuestro. Ave María.' 'Our Father. Hail Mary.' 'Pai-Nosso. Ave-Maria.'
foreach($l in 'es','en','pt'){
 foreach($d in $b.days){SetPrayer $d $l (One $d.prayer.$l $rub.$l ($rub.$l+$nl+$nl+$mag.$l+$nl+$nl+$end.$l))}
 Mark '265' $l 'orden_lector_corregido_pendiente_cotejo_edicion' 'Jose ratificó ofrecer el Magníficat como texto para cantar (Lc 1,46–55, fórmula existente en el catálogo); sin música ni contador de canto. Se conserva la rúbrica.' '' '' ''
}
# Reconcile all modified assets and metadata, preserve the preceding snapshot.
foreach($n in ($bodies.Keys|Sort-Object)){
 $b=$bodies[$n];$o=$original[$n];$path="$root/$n.json";$before=Hash $path
 Assert (($b.days.dayNumber -join ',') -ceq ($o.days.dayNumber -join ',')) "days $n"
 $raw=if((Json $b) -ceq (Json $o)){ReadText $path}else{(Json $b)+$nl}
 $after=Sha $raw
 if($after -ne $before){$updates[$path]=$raw;$fixture=One $fixture $before $after}
 $entry=@($cat|? bodyFile -eq "$n.json")[0]
 $match=[regex]::Matches($index,'\{"id":"'+[regex]::Escape($entry.id)+'",.*?"dayNumbers":\[[0-9,]+\]\}')
 Assert ($match.Count -eq 1) "catalog $n"
 $item=$match[0].Value|ConvertFrom-Json
 foreach($l in 'es','en','pt'){
  $m=@($matrix|?{$_.archivo -eq "$n.json" -and $_.idioma -eq $l})[0]
  $m.sha256_candidato=$after
  $a=$actions["$n|$l"]
  $changes=0
  for($i=0;$i -lt $b.days.Count;$i++){if($b.days[$i].prayer.$l -cne $o.days[$i].prayer.$l){$changes++}}
  if($a){
   $m.estado_trabajo=$a.state;$m.accion_siguiente=$a.action;$m.informe="NOVENA-RESTORATION-R2-REPORT.md; novena-source-evidence/r2-owner-decisions-2026-12-12/README.md"
   if($a.origin){$m.origen_registrado=$a.origin}
   if($a.source -and !$m.fuentes_registradas.Contains($a.source)){$m.fuentes_registradas+=' ; '+$a.source}
   if($a.desc){$item.description.$l=$a.desc}
   if($a.origin -or $a.source){UpdateOrigin $n $l $a.origin $a.source}
   $texts=@($b.days|%{$_.prayer.$l}|?{$_ -and $_.Trim()})
   $distinct=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal)
   foreach($t in $texts){[void]$distinct.Add($t.Trim())}
   $m.prayer_no_vacios=[string]$texts.Count;$m.prayer_distintos=[string]$distinct.Count
  }else{Assert ($changes -eq 0) "unapproved $n $l"}
  $evidence+=[pscustomobject]@{file="$n.json";lang=$l;days=$b.days.Count;changed_prayers=$changes;before=$before;after=$after;decision=if($a){$a.action}else{'Preserved'}}
 }
 $index=One $index $match[0].Value (Json $item)
}
$updates[$ip]=$index;$updates[$fp]=$fixture;$updates[$mp]=(($matrix|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$updates["$dir/body-evidence.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$updates["$dir/new-rules.json"]=(Json $rules.ToArray())+$nl
Assert ($matrix.Count -eq 792 -and ($fixture|ConvertFrom-Json).Count -eq 264 -and ($index|ConvertFrom-Json).Count -eq 264) 'invariants'
# Existing fail-closed hashes must follow the exact authorized corrections.
$srcRoot='app/src/main/java/com/example/ui/screens'
foreach($x in @(@('212','en','NovenaFurtherReviewedBodies.kt'),@('222','en','NovenaReviewedAdditionalRubricBodies.kt'),@('222','pt','NovenaReviewedAdditionalRubricBodies.kt'))){
 $n=$x[0];$l=$x[1];$p="$srcRoot/$($x[2])"
 $raw=if($updates.ContainsKey($p)){$updates[$p]}else{ReadText $p}
 for($i=0;$i -lt 9;$i++){
  $old=Finger $original[$n].days[$i].prayer.$l;$new=Finger $bodies[$n].days[$i].prayer.$l
  if($old -ne $new){$raw=One $raw $old $new}
 }
 $updates[$p]=$raw
}
# Existing Portuguese cycles: the historical candidates contain written cycles.
foreach($n in '132','210'){
 $l='pt';$p=Parts $bodies[$n].days[0].prayer.pt
 $at=if($n -eq '132'){[array]::FindIndex([string[]]$p,[Predicate[string]]{param($s)$s.StartsWith('Rezar-se-ão cinco Pais-Nossos')})}else{[array]::FindIndex([string[]]$p,[Predicate[string]]{param($s)$s.StartsWith('Três Pais-Nossos e três Ave-Marias')})}
 $codes=if($n -eq '132'){'FHFHFHFHFH'}else{'FHFHFH'}
 Assert ($at -ge 0) "$n anchor"
 foreach($d in $bodies[$n].days){$q=Parts $d.prayer.pt;Assert ($q[$at] -ceq $p[$at]) "$n anchor D$($d.dayNumber)";for($i=1;$i -le $codes.Length;$i++){Assert ($q[$at+$i] -ceq $p[$at+$i]) "$n written D$($d.dayNumber)"}}
 AddRule $n $l $at $codes @(($at+1)..($at+$codes.Length))
}
$path="$srcRoot/NovenaLot61Sequences.kt";$raw=ReadText $path
foreach($r in $rules){
 $key=$r.id+'|'+$r.lang
 $hashes=($r.hashes|%{'"'+$_+'"'})-join ', '
 $written=$r.written -join ', '
 $line='    "'+$key+'" to ReviewedSequence(setOf('+$hashes+'), listOf(SequenceBlock('+$r.at+', "'+$r.codes+'", listOf('+$written+'))), emptyList(), emptyList()),'
 $match=[regex]::Match($raw,'(?m)^    "'+[regex]::Escape($key)+'" to ReviewedSequence\([^\r\n]+')
 if($match.Success){$raw=One $raw $match.Value $line}else{$raw=One $raw 'private val lot61Sequences = mapOf(' ('private val lot61Sequences = mapOf('+$nl+$line)}
}
$updates[$path]=$raw
$updates["$dir/new-rules.json"]=(Json $rules.ToArray())+$nl
if($Apply){foreach($p in $updates.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$updates[$p],$u)}}
$evidence|Format-Table file,lang,changed_prayers -AutoSize
"PASS Apply=$Apply, $($updates.Count) outputs, $($evidence.Count) language rows, $($rules.Count) guarded rules"
