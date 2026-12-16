param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$root='app/src/main/assets/novenas';$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-owner-decisions-2026-12-12";$base='86ce7ff5b5938a9b013b7a873b3022ff7f94229c'
$mp='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fp='app/src/test/resources/novena-body-hashes.json'
function Assert($ok,$msg){if(!$ok){throw $msg}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Json($x){ConvertTo-Json -InputObject $x -Depth 60 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function One($s,$a,$b){Assert (([regex]::Matches($s,[regex]::Escape($a))).Count -eq 1) "not unique: $a";$s.Replace($a,$b)}
function Put($o,$k,$v){$o|Add-Member NoteProperty $k $v -Force}
function LT($es,$en,$pt){[pscustomobject][ordered]@{es=[string]$es;en=[string]$en;pt=[string]$pt}}
function Parts($s){@($s -split '\n\s*\n'|%{$_.Trim()}|?{$_})}
function Finger($s){Sha ((Parts $s)-join ($nl+$nl))}
function Prior($p){$s=(git show "${base}:$p"|Out-String);Assert ($LASTEXITCODE -eq 0) "prior $p";$s|ConvertFrom-Json}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2' -and (git rev-parse HEAD) -eq $base) 'branch/base'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
Assert (@(git diff --cached --name-only).Count -eq 0) 'stage'
$m=@(Import-Csv $mp -Encoding UTF8);$fi=ReadText $fp;$ix=ReadText "$root/index.json";$cat=$ix|ConvertFrom-Json;$out=@{};$changes=New-Object 'System.Collections.Generic.List[object]';$a=@{}
function Current($p){if($out.ContainsKey($p)){$out[$p]}else{ReadText $p}}
function Source($d,$l,$url){
 if(!$d.PSObject.Properties['editorialSourceUrls'] -or !$d.editorialSourceUrls){$s=[string]$d.editorialSourceUrl;Put $d editorialSourceUrls (LT $s $s $s)}
 $d.editorialSourceUrls.$l=[string]$url;Put $d editorialSourceUrl $null
}
function Note($d,$l,$s){
 if(!$d.PSObject.Properties['editorialNote'] -or !$d.editorialNote){Put $d editorialNote (LT '' '' '')}
 $d.editorialNote.$l=[string]$s
}
function Prov($id,$l,$origin,$history,$urls){
 foreach($f in Get-ChildItem "$root/provenance" -Filter '*.json'){
  $p="$root/provenance/$($f.Name)";$s=Current $p
  $h=[regex]::Match($s,'(?ms)^  \{\r?\n[ \t]+"id":[ \t]+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
  if(!$h.Success){continue}
  $v=$h.Value|ConvertFrom-Json
  if($origin){$v.origin.$l=$origin}
  if($history){$v.history.$l=$history}
  foreach($url in @($urls)){if($url -and $url -notin $v.sources){$v.sources=@($v.sources)+@($url)}}
  $out[$p]=One $s $h.Value (((ConvertTo-Json -InputObject $v -Depth 40)-split '\r?\n'|%{'  '+$_})-join $nl)
  return
 }
 throw "provenance $id"
}
function Action($n,$l,$state,$decision,$origin,$urls,$desc){
 $a["$n|$l"]=[pscustomobject]@{state=$state;decision=$decision;origin=$origin;urls=@($urls);desc=$desc}
}
function Finish($n,$old,$b){
 $p="$root/$n.json";$before=Hash $p
 $raw=if((Json $old) -ceq (Json $b)){ReadText $p}else{(Json $b)+$nl}
 $after=Sha $raw
 Assert (($old.days.dayNumber -join ',') -ceq ($b.days.dayNumber -join ',')) "identity $n"
 $out[$p]=$raw
 $entry=@($cat|? bodyFile -eq "$n.json")[0];$idx=Current "$root/index.json"
 $h=[regex]::Match($idx,'\{"id":"'+[regex]::Escape($entry.id)+'",.*?"dayNumbers":\[[0-9,]+\]\}')
 Assert $h.Success "catalog $n"
 $v=$h.Value|ConvertFrom-Json
 foreach($l in 'es','en','pt'){
  $r=@($m|?{$_.archivo -eq "$n.json" -and $_.idioma -eq $l})[0];Assert ($r.sha256_candidato -eq $before) "matrix $n"
  $r.sha256_candidato=$after
  $x=$a["$n|$l"];$cnt=0
  for($i=0;$i -lt $b.days.Count;$i++){if($old.days[$i].prayer.$l -cne $b.days[$i].prayer.$l){$cnt++}}
  if($x){
   $r.estado_trabajo=$x.state;$r.accion_siguiente=$x.decision
   if($x.origin){$r.origen_registrado=$x.origin}
   foreach($url in $x.urls){if($url -and !$r.fuentes_registradas.Contains($url)){$r.fuentes_registradas+=' ; '+$url}}
   if($x.desc){$v.description.$l=$x.desc}
   $r.informe='NOVENA-RESTORATION-R2-REPORT.md; novena-source-evidence/r2-owner-decisions-2026-12-12/README.md'
   $texts=@($b.days|%{$_.prayer.$l}|?{$_ -and $_.Trim()});$set=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal)
   foreach($t in $texts){[void]$set.Add($t.Trim())}
   $r.prayer_no_vacios=[string]$texts.Count;$r.prayer_distintos=[string]$set.Count
  }else{Assert ($cnt -eq 0) "unapproved body $n $l"}
  $changes.Add([pscustomobject]@{file="$n.json";lang=$l;days=$b.days.Count;changed_prayers=$cnt;before=$before;after=$after;decision=if($x){$x.decision}else{'Preserved'}})
 }
 if($before -ne $after){$out[$fp]=One (Current $fp) $before $after}
 $out["$root/index.json"]=One $idx $h.Value (Json $v)
}
# Repair non-null note contract and preserve daily medical/doctrinal context.
foreach($n in '132','210'){
 $p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
 $context=if($n -eq '132'){'A linguagem penitencial histórica não atribui a doença a culpa pessoal. A oração não garante cura nem substitui cuidados de saúde (Jo 9,1–3; CIC 1505, 1508, 2288). Os relatos do martírio pertencem à tradição hagiográfica.'}else{'A adoração ao Coração de Jesus dirige-se à pessoa divina do Verbo encarnado (CIC 478). A súplica está subordinada à vontade de Deus, sem garantia de resultado temporal.'}
 foreach($d in $b.days){
  if(!$d.editorialNote.pt){Note $d pt $context}
  $langs=@($d.editorialNoteBeforePrayerLanguages)
  if($d.PSObject.Properties['editorialNoteBeforePrayerLanguages'] -and $null -ne $d.editorialNoteBeforePrayerLanguages){Put $d editorialNoteBeforePrayerLanguages @($langs+@('pt')|Sort-Object -Unique)}
  elseif(!$d.editorialNoteBeforePrayer){Put $d editorialNoteBeforePrayerLanguages @('pt')}
 }
 if($n -eq '210'){
  $p0=(Prior "$root/provenance/p4.json")|? id -eq 'novena-al-corazon-sagrado-de-jesus'
  $history=$p0.history.pt.Replace('A forma portuguesa abreviada repete a primeira meditação sobre o Coração de Jesus e a Trindade.','A edição histórica portuguesa contém nove orações particulares e três pares de Pai-Nosso e Ave-Maria, com antífona, versículo e oração final.')
  Prov 'novena-al-corazon-sagrado-de-jesus' pt '' $history @()
 }
 Finish $n $old $b
}
# Repair PowerShell smart apostrophe truncation of English/Portuguese notes.
$n='238';$p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$note=LT 'El formulario digital anterior presentaba las tres oraciones como facultativas. Por decisión editorial de Jose, en Catholic1 se deben rezar, por sus nombres; no se atribuye esta disposición al cardenal.' 'The previous digital form presented the three prayers as optional. By the editorial decision of Jose, Catholic1 directs that they be prayed, by name; this arrangement is not attributed to the Cardinal.' 'O formulário digital anterior apresentava as três orações como facultativas. Por decisão editorial de Jose, em Catholic1 devem ser rezadas, pelos nomes; não se atribui esta disposição ao cardeal.'
$extra=LT 'La estampa oficial de 2024 contiene la oración principal, no el ciclo añadido. Se conserva el texto local; no se afirma licencia nueva ni identidad literal con la estampa.' 'The official 2024 prayer card contains the principal prayer, not the additional cycle. The local text is retained; no new licence or literal identity with the card is claimed.' 'O cartão oficial de 2024 contém a oração principal, não o ciclo acrescentado. Conserva-se o texto local; não se afirma nova licença nem identidade literal com o cartão.'
foreach($d in $b.days){foreach($l in 'es','en','pt'){Note $d $l ($note.$l+$(if($d.dayNumber -eq 1){' '+$extra.$l}else{''}))}}
Finish $n $old $b
# 122: source text supplied verbatim by Jose, with own faithful translations.
# The public page reserves rights; do not import its additional common prayers.
$n='122';$p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$pet=ReadText "$dir/122-owner-petitions.json"|ConvertFrom-Json;Assert ($pet.Count -eq 9) 'nine supplied days'
$url='https://santoninodecebubasilica.org/pray/9-days-novena-to-st-pedro-calungsod/'
$med=LT 'Dedica unos minutos a la oración meditativa.' 'Spend a few minutes in meditative prayer' 'Dedica alguns minutos à oração meditativa.'
$note=LT 'Las nueve peticiones proceden del texto inglés aportado por Jose, cotejado con la Basílica del Santo Niño de Cebú; ES/PT son traducciones propias de esas peticiones. Se conserva la forma común local, con un Padrenuestro, Avemaría y Gloria y pausa meditativa. La continuación de la primera oración y la oración final completas de la página no se han incorporado: quedan en el enlace. No se acredita licencia de terceros ni edición íntegra.' 'The nine petitions are from the English text supplied by Jose, compared with the Santo Niño Basilica of Cebu; ES/PT are own translations of these petitions. The installed common form is retained, with one Our Father, Hail Mary and Glory Be and a meditative pause. The full continuation of the opening prayer and the closing prayer on the website have not been imported; follow the link. No third-party licence or complete edition is claimed.' 'As nove súplicas provêm do texto inglês fornecido por Jose, cotejado com a Basílica do Santo Niño de Cebu; ES/PT são traduções próprias dessas súplicas. Conserva-se a forma comum local, com um Pai-Nosso, Ave-Maria e Glória ao Pai e pausa meditativa. A continuação completa da oração inicial e a oração final da página não foram incorporadas; consultar o link. Não se afirma licença de terceiros nem edição integral.'
$d8=LT 'D8: el testigo de Cebú y el texto aportado dicen «our joy» y terminan la súplica con coma; el folleto de Manila 2012 dice «your joy» y termina con punto. Se conserva el pronombre del testigo aportado y se regulariza únicamente el punto final, sin inventar una continuación. La culpa moral no explica toda ansiedad o tristeza; la atención psicológica y médica es compatible con la fe (Jn 9,1–3; CEC 1500–1501, 2288).' 'D8: the Cebu witness and supplied text read “our joy” and end the petition with a comma; the 2012 Manila booklet reads “your joy” and ends with a full stop. The supplied pronoun is retained and only the final punctuation regularized, without inventing a continuation. Moral guilt does not explain every anxiety or sadness; psychological and medical care are compatible with faith (Jn 9:1–3; CCC 1500–1501, 2288).' 'D8: o testemunho de Cebu e o texto fornecido dizem “our joy” e terminam a súplica com vírgula; o folheto de Manila de 2012 diz “your joy” e termina com ponto. Conserva-se o pronome do testemunho fornecido e regulariza-se apenas o ponto final, sem inventar continuação. A culpa moral não explica toda ansiedade ou tristeza; cuidados psicológicos e médicos são compatíveis com a fé (Jo 9,1–3; CIC 1500–1501, 2288).'
$d5=LT 'El relato de piedad recuerda el testimonio de paz del mártir; no exige exponerse a violencia ni renunciar a protección legítima.' 'This devotional account recalls the witness of the martyr to peace; it does not require exposure to violence or foregoing legitimate protection.' 'O relato devocional recorda o testemunho de paz do mártir; não exige expor-se à violência nem renunciar à proteção legítima.'
$d9=LT 'El martirio es testimonio de fidelidad, no una invitación a buscar la muerte. El temor humano ante la muerte no niega la fe ni la gracia de la Eucaristía.' 'Martyrdom is a witness of fidelity, not an invitation to seek death. Human fear of death does not deny faith or Eucharistic grace.' 'O martírio é testemunho de fidelidade, não convite a procurar a morte. O temor humano diante da morte não nega a fé nem a graça eucarística.'
$desc=LT 'Forma ampliada con nueve peticiones de Cebú aportadas por el responsable editorial; conserva las comunes locales. La edición íntegra inglesa se consulta en el enlace.' 'Expanded form with nine Cebu petitions supplied by the editorial owner; retains the installed common prayers. The full English witness is linked.' 'Forma ampliada com nove súplicas de Cebu fornecidas pelo responsável editorial; conserva as comuns locais. A edição integral inglesa está no link.'
$srcRoot='app/src/main/java/com/example/ui/screens';$closing="$srcRoot/NovenaReviewedClosingCycles.kt";$s=ReadText $closing
$lot="$srcRoot/NovenaLot61Sequences.kt";$variant="$srcRoot/NovenaReviewedVariantCycles.kt";$seq=ReadText $variant
foreach($l in 'es','en','pt'){
 $hashes=@()
 for($i=0;$i -lt 9;$i++){
  $d=$b.days[$i];$q=Parts $d.prayer.$l;Assert ($q.Count -eq 15 -and $pet[$i].day -eq $d.dayNumber) "122 structure $l $i"
  $p2=Parts $pet[$i].$l;Assert ($p2.Count -ge 2) "122 supplied petition $i"
  # Keep all installed common paragraphs and place the daily petition before the exact triple.
  $d.prayer.$l=($q[0..8]+@($p2)+$q[9..11]+@($med.$l)+$q[12..14])-join ($nl+$nl)
  $d.meditation.$l=$d.prayer.$l
  $short=if($i -eq 0){$note.$l}elseif($i -eq 4){$d5.$l}elseif($i -eq 7){$d8.$l}elseif($i -eq 8){$d9.$l}else{[string]$d.editorialNote.$l}
  # Old day notes may contain textual variants; replace obsolete omission assertions.
  if($i -notin 0,4,7,8){$short=''}
  Note $d $l $short
  if($i -in 0,4,7,8){Put $d editorialNoteBeforePrayer $true;Put $d editorialNoteBeforePrayerLanguages @('es','en','pt')}
  $hashes+=Finger $d.prayer.$l
 }
 Assert (@($hashes|Sort-Object -Unique).Count -eq 9) "122 distinct $l"
 $oldrule=[regex]::Match($s,'(?m)^    "novena-a-san-pedro-calungsod\|'+$l+'" to ReviewedClosingCycle[^\r\n]+\r?\n')
 Assert $oldrule.Success '122 old closing guard'
 $s=One $s $oldrule.Value ''
 # Each body's daily petition length is explicit: 2 paragraphs on D1–8, 3 on D9.
 # Use a negative position relative to the invariant closing, not lexical scanning.
 $hashList=($hashes|Sort-Object|%{'"'+$_+'"'})-join ', '
 $labels=($q[9..11]|%{'"'+$_+'"'})-join ', '
 $line='    "novena-a-san-pedro-calungsod|'+$l+'" to VariantCycle(-7, listOf('+$labels+'), setOf('+$hashList+')),'
 # Existing closing-cycle counter and narration path, with a guarded relative anchor.
 $seq=One $seq 'private val reviewedVariantCycles = mapOf(' ('private val reviewedVariantCycles = mapOf('+$nl+$line)
 Action $n $l 'enlace_completo_texto_local_ampliado' 'Nueve peticiones aportadas por Jose e integradas con traducciones propias; D8 our joy, punto editorial, variantes documentadas. Faltan continuación inicial y cierre íntegro de la fuente web; derechos de terceros pendientes. Enlace conservado.' $note.$l @($url) $desc.$l
 Prov 'novena-a-san-pedro-calungsod' $l $note.$l '' @($url)
}
$out[$closing]=$s
$seq=One $seq '    if (!hasExactUniqueCycleLabels(rule.start, rule.labels, paragraphs)) return null' ('    val start = if (rule.start < 0) paragraphs.size + rule.start else rule.start'+$nl+'    if (start < 0 || !hasExactUniqueCycleLabels(start, rule.labels, paragraphs)) return null')
$seq=One $seq '    return rule.start.takeIf { reviewedBodyFingerprint(paragraphs) in rule.bodySha256s }' '    return start.takeIf { reviewedBodyFingerprint(paragraphs) in rule.bodySha256s }'
$out[$variant]=$seq
Finish $n $old $b
# 104: the ES source is the same long family; the EN source is a distinct
# complete form. Link precisely, without claiming the modern text was licensed.
$n='104';$p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$es='https://www.sanjudastadeo.org/';$en='https://www.sanjudastadeo.org/st-jude-novena.html'
Source $b.days[0] es $es;Source $b.days[0] en $en
$b.days[0].editorialNote.es+=' El nuevo testigo sanjudastadeo.org conserva los comunes y la letanía de esta familia y ofrece las nueve propias; se actualiza la remisión. No se incorpora la redacción moderna ausente sin fundamento de reutilización.'
$b.days[0].editorialNote.en+=' The owner-selected sanjudastadeo.org English page contains a distinct complete form with a modern act of contrition and nine particular prayers; it is a reference, not the installed short form. Reuse rights are unverified.'
foreach($l in 'es','en'){
 $r=@($m|?{$_.archivo -eq '104.json' -and $_.idioma -eq $l})[0];$url=if($l -eq 'es'){$es}else{$en}
 Action $n $l $r.estado_trabajo ($r.accion_siguiente+' | Jose: nuevos testigos ES/EN identificados; remisión actualizada; no se atribuye licencia.') '' @($url) ''
 Prov 'novena-a-san-judas-tadeo' $l '' '' @($url)
}
Finish $n $old $b
# 096: the owner-selected 2025 edition is a genuinely different full cycle.
# Keep the exact local abbreviated family and provide its alternative link.
$n='096';$p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$url='https://caballerosdelavirgen.org/wp-content/uploads/2025/01/NOVENA-A-SAN-JUAN-BOSCO.pdf'
Source $b.days[0] es $url
$b.days[0].editorialNote.es+=' Nueva edición alternativa autorizada editorialmente por Jose: Caballeros de la Virgen, enero de 2025 (pp. 2–13: común inicial, nueve reflexiones/oraciones, común final y consagración). No es la misma recensión salesiana; el testigo digital moderno no acredita permiso de reproducción. El enlace es a esa alternativa, no al texto íntegro de la forma local.'
$r=@($m|?{$_.archivo -eq '096.json' -and $_.idioma -eq 'es'})[0]
Action $n es $r.estado_trabajo 'Nueva alternativa moderna Caballeros de la Virgen autorizada editorialmente; requiere autorización de reutilización para copiar o traducir íntegramente. Enlace a variante, no relleno del formulario salesiano anterior.' '' @($url) ''
Prov 'novena-a-san-juan-bosco' es '' '' @($url)
Finish $n $old $b
# 055: correct the wrong-saint Portuguese text using a translation of the
# already installed Spanish common prayers; the nine modern propers remain absent.
$n='055';$p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$url='https://sercatolico.es/devocionario/devociones-varias/estampas-de-santos-y-santas/san-benito-abad/novena-san-benito-abad/novena-19/'
$opening='Saudamo-vos com afeto filial, ó glorioso Pai São Bento, operador de maravilhas, cooperador de Cristo na obra da salvação das almas. Ó Patriarca dos monges! Olhai do céu a vinha que vossa mão plantou. Multiplicai o número de vossos filhos e santificai-os. Protegei de modo especial todos os que nos colocamos com carinho filial sob vosso amparo e proteção de pai. Rogai pelos enfermos, pelos tentados, pelos aflitos, pelos pobres e por nós, que somos vossos devotos. Alcançai-nos a todos uma morte tranquila e santa como a vossa. Afastai de nós naquela hora suprema as ciladas do inimigo e alentai-nos com vossa doce presença. Alcançai-nos agora a graça especial que vos pedimos nesta novena'
$end='Ó glorioso São Bento, que do céu sois pai piedoso para nós, vossos devotos! Vosso grande poder diante de Deus se reconhece hoje, mais do que nunca, graças à medalha honrada com vosso nome, pela multidão de prodígios e favores que por seu meio Deus nos oferece. Rogai por todos os que recorremos a vós. Alcançai-nos do Senhor todas as graças que nos são necessárias durante esta vida e especialmente a graça pela qual fazemos esta novena. São Bento, rogai por nós.'
# Use already reviewed local traditional formulas, not a newly invented translation.
$trad=ReadText "$root/176.json"|ConvertFrom-Json;$tp=Parts $trad.days[0].prayer.pt
Assert ($tp.Count -eq 14) 'traditional prayer source'
$father=$tp[8];$hail=$tp[9];$glory=$tp[10]
Assert ($father.StartsWith('Pai') -and $hail.StartsWith('Ave') -and $glory.StartsWith('Glória')) 'traditional formulas'
foreach($d in $b.days){
 $s=Parts $d.prayer.es;Assert ($s.Count -eq 16 -and $s[3].StartsWith('Te saludamos con filial afecto')) '055 Spanish witness'
 $q=@('Em nome do Pai, do Filho e do Espírito Santo.','Amém.','Oração preparatória para todos os dias',$opening,'(mencione o pedido aqui…)','São Bento, rogai por nós.',$hail,$hail,$hail,'Oração final para todos os dias',$end,$father,$hail,$glory,'Em nome do Pai, do Filho e do Espírito Santo.','Amém.')
 $d.prayer.pt=$q-join ($nl+$nl);$d.meditation.pt=$d.prayer.pt
 Note $d pt 'São Bento de Núrsia, não São Benedito de Palermo. Tradução própria das orações comuns espanholas já instaladas, corroboradas pelo formulário espanhol indicado. A forma permanece abreviada: faltam as nove próprias. A medalha é um sacramental, não um talismã nem garantia de favores. Não se afirma nova licença.'
 if($d.dayNumber -eq 1){Source $d pt $url}
}
$id='novena-a-san-benito-de-nursia';$seq=Current $lot;$h=Finger $b.days[0].prayer.pt
$line='    "'+$id+'|pt" to ReviewedSequence(setOf("'+$h+'"), listOf(SequenceBlock(5, "HHH", listOf(6, 7, 8)), SequenceBlock(10, "FHG", listOf(11, 12, 13))), emptyList(), emptyList()),'
$out[$lot]=One $seq 'private val lot61Sequences = mapOf(' ('private val lot61Sequences = mapOf('+$nl+$line)
$origin='São Bento de Núrsia: tradução própria das comuns da forma espanhola já instalada, corroborada por Sercatolico; nove próprias ausentes. A forma anterior portuguesa apresentava identidade conflitante com São Benedito de Palermo e permanece no histórico Git.'
Action $n pt 'correccion_identidad_parcial_pendiente_revision' 'Jose ratificó identidad Núrsia. Sustituida la oración PT de identidad dudosa por traducción de las comunes ES preexistentes; 9 días; cuatro AM, un PN y un Gloria escritos; no se inventan las nueve propias.' $origin @($url,'https://monasteriodelsocorro.com/2024/07/01/novena-a-san-benito-abad-introduccion/') 'São Bento de Núrsia: forma comum abreviada, traduzida do espanhol, com as orações tradicionais escritas; faltam as nove próprias.'
Prov $id pt $origin '' @($url,'https://monasteriodelsocorro.com/2024/07/01/novena-a-san-benito-abad-introduccion/')
Finish $n $old $b
$out[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$out["$dir/repair-extend-evidence.csv"]=(($changes.ToArray()|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
Assert ($m.Count -eq 792 -and ((Current $fp)|ConvertFrom-Json).Count -eq 264 -and ((Current "$root/index.json")|ConvertFrom-Json).Count -eq 264) 'cardinality'
if($Apply){foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}}
"PASS Apply=$Apply; $($out.Count) outputs; $($changes.Count) rows"
