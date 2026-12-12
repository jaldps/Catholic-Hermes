param([switch]$Apply)
$ErrorActionPreference='Stop'
$dir='docs/tasks/novena-source-evidence/r2-historical-completion-2026-12-12'
$u=New-Object Text.UTF8Encoding($false)
$prefix=[IO.File]::ReadAllText((Resolve-Path "$dir/Integrate.ps1").Path,$u).Split([string[]]@(". ([scriptblock]::Create((ReadText"),[StringSplitOptions]::None)[0]
# Load the unchanged transition helpers, not the original integration.
$prefix=$prefix -replace '^param\(\[switch\]\$Apply\)\r?\n',''
. ([scriptblock]::Create($prefix))
$initial=@(Import-Csv "$dir/changes.csv" -Encoding UTF8)
$rules=ReadText "$dir/new-rules.json"|ConvertFrom-Json
$propers=ReadText "$dir/189-puebla-propers.json"|ConvertFrom-Json
$kt='app/src/main/java/com/example/ui/screens/NovenaAdoptedHistoricalBodies.kt'
$code=ReadText $kt
$pr=ReadText "$root/127.json"|ConvertFrom-Json
$creed=LT 'Creo en Dios, Padre Todopoderoso, Creador del cielo y de la tierra. Creo en Jesucristo, su único Hijo, Nuestro Señor, que fue concebido por obra y gracia del Espíritu Santo, nació de Santa María Virgen, padeció bajo el poder de Poncio Pilato, fue crucificado, muerto y sepultado, descendió a los infiernos, al tercer día resucitó de entre los muertos, subió a los cielos y está sentado a la derecha de Dios, Padre Todopoderoso. Desde allí ha de venir a juzgar a vivos y muertos. Creo en el Espíritu Santo, la santa Iglesia católica, la comunión de los santos, el perdón de los pecados, la resurrección de la carne y la vida eterna. Amén.' 'I believe in God, the Father Almighty, Creator of heaven and earth, and in Jesus Christ, His only Son, Our Lord, who was conceived by the Holy Spirit, born of the Virgin Mary, suffered under Pontius Pilate, was crucified, died and was buried; He descended into hell; on the third day He rose again from the dead; He ascended into heaven, and is seated at the right hand of God the Father Almighty; from there He will come to judge the living and the dead. I believe in the Holy Spirit, the holy Catholic Church, the communion of saints, the forgiveness of sins, the resurrection of the body, and life everlasting. Amen.' 'Creio em Deus Pai Todo-Poderoso, Criador do céu e da terra. E em Jesus Cristo, seu único Filho, nosso Senhor, que foi concebido pelo poder do Espírito Santo, nasceu da Virgem Maria, padeceu sob Pôncio Pilatos, foi crucificado, morto e sepultado; desceu à mansão dos mortos; ressuscitou ao terceiro dia; subiu aos céus, está sentado à direita de Deus Pai Todo-Poderoso, donde há de vir a julgar os vivos e os mortos. Creio no Espírito Santo, na santa Igreja Católica, na comunhão dos santos, na remissão dos pecados, na ressurreição da carne e na vida eterna. Amém.'
$ritaTitle=LT 'Novena histórica de Santa Rita de Casia (Puebla, 1782), nueve días propios y cierre.' 'Historical novena of Saint Rita of Cascia (Puebla, 1782), nine distinct days and conclusion.' 'Novena histórica de Santa Rita de Cássia (Puebla, 1782), nove dias próprios e conclusão.'
$ritaNote=LT 'Adaptación de Puebla, 1782 (Wellcome b29295981, PDM): oraciones comunes del primer día, propios D2–9 cotejados en imágenes IIIF 25–37 y conclusión de imagen 38. ES modernizado, EN/PT traducciones propias. Se conserva la estructura «Todo como el primero, y esta oración». Se escriben 22 avemarías cada día; el noveno añade Credo por la conversión y padrenuestro y avemaría por los difuntos. No es edición diplomática: se omiten rúbricas de mortificación, duplicación latina y noticias históricas de indulgencias. D5 conserva una súplica vocacional editorial adicional, distinta del propio sobre concordia. D4 tiene transición sintáctica abrupta en el ejemplar, conservada sin conjetura. Los coros angélicos se nombran según el impreso; las imágenes de Rita como ángel y los relatos extraordinarios son lenguaje hagiográfico, no cambio de naturaleza humana. Mérito e intercesión dependen de la gracia de Dios. No hay garantía de resultados ni exigencia de daño, aislamiento, ayuno peligroso, tolerancia de violencia o renuncia a cuidados. La reconciliación no sustituye protección y justicia. La buena muerte es el fin natural de la vida. «Beata» refleja la época. Revisión independiente competente y territorial pendiente.' 'Adaptation of Puebla, 1782 (Wellcome b29295981, PDM): first-day common prayers, D2–9 propers checked in IIIF images 25–37, and conclusion in image 38. Modernized Spanish and original EN/PT translations. The structure “Everything as on the first day, and this prayer” is retained. Each day contains 22 written Hail Marys; day nine adds a Creed for conversion and an Our Father and Hail Mary for the departed. Not a diplomatic edition: mortification rubrics, duplicated Latin and historical indulgence notices are omitted. D5 includes an additional original vocational petition distinct from the proper on concord. The abrupt syntactic transition in D4 is retained without conjecture. Angelic choirs follow the print; imagery of Rita as an angel and extraordinary accounts are hagiographic, not a change in human nature. Merit and intercession depend on Godʼs grace. No outcome is guaranteed, nor is self-harm, isolation, dangerous fasting, tolerating abuse or foregoing care required. Reconciliation does not replace protection and justice. A good death means the natural end of life. “Blessed” reflects the period. Independent competent and territorial review remains.' 'Adaptação de Puebla, 1782 (Wellcome b29295981, PDM): orações comuns do primeiro dia, próprias D2–9 cotejadas nas imagens IIIF 25–37 e conclusão da imagem 38. ES modernizado, EN/PT traduções próprias. Conserva-se a estrutura «Tudo como no primeiro, e esta oração». Escrevem-se 22 ave-marias por dia; no nono acrescentam-se Credo pela conversão e pai-nosso e ave-maria pelos falecidos. Não é edição diplomática: omitem-se rubricas de mortificação, duplicação latina e notícias históricas de indulgências. D5 inclui súplica vocacional editorial adicional, distinta da própria sobre concórdia. A transição sintática abrupta de D4 conserva-se sem conjectura. Os coros angélicos seguem o impresso; imagens de Rita como anjo e relatos extraordinários são linguagem hagiográfica, não mudança de natureza humana. Mérito e intercessão dependem da graça de Deus. Não há garantia de resultados nem exigência de ferir-se, isolamento, jejum perigoso, tolerância à violência ou abandono dos cuidados. Reconciliação não substitui proteção e justiça. A boa morte refere-se ao fim natural da vida. «Beata» reflete a época. Revisão independente competente e territorial pendente.'
$ritaNote.en=$ritaNote.en.Replace([char]0x2019,[char]0x02BC)
$past=LT 'El consejo espiritual respeta la conciencia, libertad y confidencialidad; ninguna persona puede exigir sumisión indiscriminada. La enfermedad no prueba culpa moral ni permite juzgar la salvación de otros.' 'Spiritual counsel respects conscience, freedom and confidentiality; no one may demand indiscriminate submission. Illness is not evidence of moral guilt and cannot determine another personʼs salvation.' 'O aconselhamento espiritual respeita consciência, liberdade e confidencialidade; ninguém pode exigir submissão indiscriminada. A doença não prova culpa moral nem permite julgar a salvação alheia.'
$past.en=$past.en.Replace([char]0x2019,[char]0x02BC)
$review=LT 'La forma y sus traducciones requieren revisión independiente competente y territorial antes de publicación.' 'The form and its translations require independent competent and territorial review before publication.' 'A forma e suas traduções requerem revisão independente competente e territorial antes da publicação.'
$history=LT 'Revisión 2026-12-12: la forma vigente se describe en Origen. Las descripciones y fuentes anteriores se conservan como historia documental, no como procedencia o licencia de esta forma.' 'Review 2026-12-12: the current form is described under Origin. Earlier descriptions and sources remain as documentary history, not as provenance or license of this form.' 'Revisão 2026-12-12: a forma vigente é descrita em Origem. As descrições e fontes anteriores permanecem como história documental, não como procedência ou licença desta forma.'
$approval=LT 'La información histórica no certifica aprobación eclesiástica de esta adaptación.' 'Historical information does not certify ecclesiastical approval of this adaptation.' 'A informação histórica não certifica aprovação eclesiástica desta adaptação.'
$pastoral=LT 'Consultar el contexto previo de cada jornada. La oración confía en la gracia y libertad de Dios; no garantiza resultados ni sustituye protección, atención médica o decisiones prudentes.' 'Consult the prior context for each day. Prayer trusts in Godʼs grace and freedom; it guarantees no outcomes and does not replace protection, medical care or prudent decisions.' 'Consultar o contexto prévio de cada dia. A oração confia na graça e liberdade de Deus; não garante resultados nem substitui proteção, cuidados médicos ou decisões prudentes.'
$pastoral.en=$pastoral.en.Replace([char]0x2019,[char]0x02BC)
# Replace only the three current rule families / notes, preserving exact base fallbacks.
function Block($a,$s,$w){[pscustomobject]@{at=$a;codes=$s;written=@($w)}}
foreach($n in @($initial.file|Sort-Object -Unique)){
 $path="$root/$n";$old=ReadText $path|ConvertFrom-Json;$b=ReadText $path|ConvertFrom-Json
 $first=@($initial|? file -eq $n)[0];Assert ((Hash $path) -eq $first.after) "initial hash $n"
 $id=@($cat|? bodyFile -eq $n)[0].id
 foreach($l in 'es','en','pt'){
  for($i=0;$i -lt $b.days.Count;$i++){
   $d=$b.days[$i];$p=@(Parts $d.prayer.$l);$rule=@($rules|?{$_.file -eq $n -and $_.lang -eq $l -and $_.day -eq $i+1})
   if($n -eq '132.json'){continue}
   if($n -eq '033.json'){
    $rubF=LT 'Reza tres padrenuestros.' 'Pray three Our Fathers.' 'Reza três pais-nossos.'
    $rubH=LT 'Reza tres avemarías.' 'Pray three Hail Marys.' 'Reza três ave-marias.'
    Assert ($rule.Count -eq 1 -and $rule[0].blocks[0].codes -eq 'FFFHHH') 'peace prior'
    $p=@($p[0..4])+@($rubF.$l)+@($p[6..8])+@($rubH.$l)+@($p[9..($p.Count-1)])
    $rule[0].blocks=@((Block 5 'FFF' (6..8)),(Block 9 'HHH' (10..12)))
   }
   if($n -eq '189.json'){
    Assert ($rule.Count -eq 1) 'rita rule'
    $voc=$null;if($i -eq 4){$voc=$p[4];$p=@($p[0..3])+@($p[5..($p.Count-1)])}
    $rule[0].blocks=@((Block 4 'HHH' (5..7)),(Block 8 'HHHH' (9..12)),(Block 13 ('H'*15) (14..28)))
    $tail=$p[-1];$p=@($p[0..($p.Count-2)])
    if($i -gt 0){$q=@($propers|? day -eq ($i+1));Assert ($q.Count -eq 1) 'rita proper';$p+=@($q[0].$l)}
    if($voc){$label=LT 'Súplica vocacional editorial' 'Editorial vocational petition' 'Súplica vocacional editorial';$p+=@($label.$l,$voc)}
    if($i -eq 8){
     $r1=LT 'Un Credo por quienes están en pecado mortal, pidiendo a Dios nuestro Señor que los saque de la culpa.' 'One Creed for those in mortal sin, asking God our Lord to deliver them from guilt.' 'Um Credo pelos que estão em pecado mortal, pedindo a Deus Nosso Senhor que os livre da culpa.'
     $r2=LT 'Un padrenuestro y un avemaría por las benditas almas del purgatorio.' 'One Our Father and one Hail Mary for the blessed souls in purgatory.' 'Um pai-nosso e uma ave-maria pelas benditas almas do purgatório.'
     $endAnchor=$p.Count;$f=Parts $pr.days[0].prayer.$l
     $p+=@($r1.$l,$creed.$l,$r2.$l,$f[2],$f[3])
     $rule[0].blocks+=@((Block $endAnchor 'C' @($endAnchor+1)),(Block ($endAnchor+2) 'FH' (($endAnchor+3)..($endAnchor+4))))
    }
    $p+=@($tail);Note $d $l $ritaNote.$l
   }else{
    $oldReview=LT 'La edición histórica y sus traducciones requieren revisión competente y territorial antes de publicación.' 'The historical edition and its translations require competent and territorial review before publication.' 'A edição histórica e suas traduções requerem revisão competente e territorial antes da publicação.'
    Note $d $l ($d.editorialNote.$l.Replace($oldReview.$l,$review.$l))
    if($n -eq '025.json'){Note $d $l ($d.editorialNote.$l+' '+$past.$l)}
   }
   $d.prayer.$l=$p -join ($nl+$nl);$d.meditation.$l=$d.prayer.$l
   if($rule.Count -eq 1){$rule[0].hash=Finger $d.prayer.$l}
  }
  $desc=if($n -eq '189.json'){$ritaTitle.$l}else{$null}
  $origin=if($n -eq '189.json'){$ritaTitle.$l+' '+$b.days[0].editorialNote.$l}else{$b.days[0].editorialNote.$l}
  if($n -eq '132.json'){$origin=$null}
  $urls=if($n -eq '189.json'){@('https://wellcomecollection.org/works/qdvcbqym','https://iiif.wellcomecollection.org/presentation/b29295981')}elseif($n -eq '096.json'){@('https://donbosco.press/wp-content/bs_archive/1913.10_Bollettino%20Salesiano_SDB_anno%20037_no.10_IT_web.pdf','https://m.vatican.va/archive/aas/documents/AAS-28-1936-ocr.pdf#page=170','https://www.sdb.org/it/RM_Risorse/ACG_Lettere/Don_Rinaldi/Filippo_Rinaldi_Don_Giovanni_Bosco_Beato_1929')}else{@()}
  $decision=if($n -eq '189.json'){'Nine historical daily propers including D5, D9 conclusion and original separate vocational petition installed; independent review remains.'}else{(@($initial|?{$_.file -eq $n -and $_.lang -eq $l})[0]).decision}
  Action ($n.Substring(0,3)) $l 'edicion_historica_pendiente_revision' $decision $origin $urls $desc
  if($n -ne '132.json'){Prov $id $l $origin $null $urls}
 }
 Finish ($n.Substring(0,3)) $old $b
}
# Clear current promise cards without erasing historical source records; append explicit scope.
foreach($f in Get-ChildItem "$root/provenance" -Filter '*.json'){
 $path="$root/provenance/$($f.Name)";$s=Current $path
 foreach($id in @($rules.id|Sort-Object -Unique)){
  $h=[regex]::Match($s,'(?ms)^  \{\r?\n[ \t]+"id":[ \t]+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
  if(!$h.Success){continue};$v=$h.Value|ConvertFrom-Json
  $v.status='pastoral_review';$v.promise.kind='NONE'
  foreach($l in 'es','en','pt'){
   $v.history.$l=($v.history.$l+' '+$history.$l).Trim()
   $v.approval.$l=($v.approval.$l+' '+$approval.$l).Trim()
   $v.pastoralNote.$l=($v.pastoralNote.$l+' '+$pastoral.$l).Trim()
   foreach($k in 'text','attribution','source','conditions'){$v.promise.$k.$l=''}
  }
  $s=One $s $h.Value (((ConvertTo-Json -InputObject $v -Depth 40)-split '\r?\n'|%{'  '+$_})-join $nl)
 }
 if($s -cne (Current $path)){$out[$path]=$s}
}
$lines=@()
foreach($g in $rules|Group-Object id,lang,hash){
 $r=$g.Group[0];$bs=@($r.blocks|%{'HistoricalBlock('+ $_.at+', "'+$_.codes+'", listOf('+($_.written -join ', ')+'))'})
 $lines+='    "'+$r.id+'|'+$r.lang+'|'+$r.hash+'" to listOf<HistoricalBlock>('+($bs -join ', ')+'),'
}
$start=$code.IndexOf('private val adoptedHistoricalBodies = mapOf(')
$end=$code.IndexOf('private val adoptedHistoricalPrevious = mapOf(')
Assert ($start -ge 0 -and $end -gt $start) 'code map'
$code=$code.Substring(0,$start)+'private val adoptedHistoricalBodies = mapOf('+$nl+($lines -join $nl)+$nl+')'+$nl+$code.Substring($end)
$code=$code.Replace('        else -> error("Unknown historical step")',('        '+[char]39+'C'+[char]39+' -> LocalizedText("Credo", "Creed", "Credo").get(language)'+$nl+'        else -> error("Unknown historical step")'))
$out[$kt]=$code
$out[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($r in $initial){$x=@($changes|?{$_.file -eq $r.file -and $_.lang -eq $r.lang})[0];Assert ($r.after -eq $x.before) 'chain';$r.after=$x.after;$r.decision=$x.decision}
if($Apply){
 foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
 Assert (!(Test-Path "$dir/changes-initial.csv")) 'already refined'
 Copy-Item "$dir/changes.csv" "$dir/changes-initial.csv"
 Copy-Item "$dir/new-rules.json" "$dir/new-rules-initial.json"
 foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/changes.csv"),(($initial|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl,$u)
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/new-rules.json"),(Json @($rules))+$nl,$u)
}
"Refinement: $($out.Count) files; $($rules.Count) rule records; 462 changed prayers against base."
