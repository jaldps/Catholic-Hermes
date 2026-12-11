$ErrorActionPreference='Stop'
Invoke-Expression ((Get-Content ../audit-staging/Phase3-Lot08.ps1 -Encoding UTF8 -TotalCount 47) -join "`n")
$stage='../audit-staging/worker10-ordinary-II'
$spec=Import-Csv "$stage/hashes.csv" -Encoding UTF8
$aas='https://press.vatican.va/archive/aas/documents/AAS-24-1932-ocr.pdf#page=160'
$g='https://archive.org/download/liturgicalyear04gura/page/n311.jpg'
$g2='https://archive.org/download/liturgicalyear04gura/page/n312.jpg'
$cl='https://www.vatican.va/content/benedict-xvi/es/audiences/2010/documents/hf_ben-xvi_aud_20100915.html'
$ge='https://dioceseparis.fr/sainte-genevieve-vers-423-vers-510.html'
$changes=0
foreach($r in $spec){
 $n=$r.id;$p="$root/$n.json";Check ((Get-FileHash $p).Hash.ToLowerInvariant() -ceq $r.base_sha256) "base $n"
 $a=(ReadText $p)|ConvertFrom-Json;$b=(ReadText $p)|ConvertFrom-Json
 $c=$null
 if($n -in @('130','133','148','161')){
  $cp="$stage/$n-review.json";Check ((Get-FileHash $cp).Hash.ToLowerInvariant() -ceq $r.candidate_sha256) "candidate $n"
  $c=(ReadText $cp)|ConvertFrom-Json
 }
 $stateByLang=@{};$next=@{};$urls=@()
 $es='';$en='';$pt=''
 switch($n){
 '071'{
  $urls=@('https://columban.org/prayers/prayer-st-stephen','https://ssparish.org/about-us','https://saintmichaelusa.org/1226-st-stephen/')
  $es='Forma común repetida. El testigo moderno y los Misioneros de San Columbano documentan una súplica adicional de intercesión perseverante y de vida eterna. No se incorpora sin una fuente reutilizable o permiso; no se ha demostrado la pérdida de nueve propias. La intercesión se pide conforme a la voluntad de Dios y la salvación es don de su gracia.'
  $en='Repeated common prayer. The modern witness and the Columban Missionaries document an additional plea for persevering intercession and eternal life. It is not inserted without a reusable source or permission; nine missing daily prayers have not been established. Intercession is sought according to the will of God, and salvation is a gift of his grace.'
  $pt='Oração comum repetida. O testemunho moderno e os Missionários de São Columbano documentam uma súplica adicional de intercessão perseverante e vida eterna. Não se incorpora sem fonte reutilizável ou autorização; não se demonstrou a falta de nove orações próprias. A intercessão é pedida conforme a vontade de Deus, e a salvação é dom de sua graça.'
  foreach($l in 'es','en','pt'){$stateByLang[$l]='omision_documentada_pendiente_fuente_reutilizable';$next[$l]='Columban, Baltimore y SMC corroboran hueco común; no propia faltante demostrada ni licencia. Mantener cuerpo.'}
 }
 '130'{
  $urls=@($aas,'https://www.catholicculture.org/culture/liturgicalyear/prayers/view.cfm?id=1329')
  $pt='Reposição delimitada da antífona do Magnificat do ofício histórico de São Roberto Belarmino, Acta Apostolicae Sedis XXIV (1932), p. 160, tradução própria do latim. A expressão final que introduz a intenção adapta a antífona à forma novenal local, tal como nas outras línguas; o Aleluia final do impresso não se acrescenta. Não é reprodução integral do ofício. O dia 13 de maio pertence ao calendário histórico; a memória geral atual é 17 de setembro. A defesa da fé e a unidade cristã respeitam a liberdade de consciência e a caridade (CIC 2106, 817–822). Direitos da compilação e ratificação da adaptação pendentes.'
  $stateByLang.pt='omision_restaurada_local_pendiente_revision';$next.pt='Antífona atestiguada en AAS XXIV (1932) p.160 por dos lectores visuales. Traducción propia/adaptación explícita de enlace a intención; resto intacto. Ratificación/derechos pendientes.'
 }
 '133'{
  $urls=@($g,$g2,'https://church.mt/prayer-to-st-valentine-patron-of-engaged-couples-and-happy-marriages/','https://liturgialatina.org/lityear/septuagesima/feb14.htm')
  $es='Restitución parcial de la súplica de Prosper Guéranger, El año litúrgico, Septuagésima, traducción inglesa de Laurence Shepherd (Dublín, 1870), p. 298, aquí en traducción propia al español. La colecta local tiene antecedente en p. 299; no se incorpora la antífona intermedia del oficio ni se atribuye toda la compilación al autor. La fiesta del impreso refleja el calendario histórico. La intercesión no garantiza encontrar pareja ni obtener un resultado; la salvación procede de Cristo, no de un mérito independiente del santo. Derechos de la compilación y ratificación pendientes.'
  $en='Partial restoration of the supplication by Prosper Guéranger, The Liturgical Year, Septuagesima, translated by Laurence Shepherd (Dublin, 1870), p. 298, from the historical English print. The local collect has its antecedent on p. 299; the intervening office antiphon is not inserted, and the whole compilation is not attributed to Guéranger. The printed feast reflects the historical calendar. Intercession does not guarantee a partner or an outcome; salvation comes from Christ, not from an independent merit of the saint. Rights in the compilation and ratification remain pending.'
  $pt='Reposição parcial da súplica de Prosper Guéranger, O ano litúrgico, Septuagésima, tradução inglesa de Laurence Shepherd (Dublin, 1870), p. 298, aqui em tradução própria para o português. A coleta local tem antecedente na p. 299; não se acrescenta a antífona intermediária do ofício nem se atribui toda a compilação ao autor. A festa do impresso corresponde ao calendário histórico. A intercessão não garante encontrar um par nem obter um resultado; a salvação vem de Cristo, não de um mérito independente do santo. Direitos da compilação e ratificação pendentes.'
  foreach($l in 'es','en','pt'){$stateByLang[$l]='omision_restaurada_local_pendiente_revision';$next[$l]='Guéranger/Shepherd 1870 pp298–299, dos lectores visuales; EN transcripción antigua y ES/PT traducción propia del pasaje, no reconstrucción de oficio. Resto y orden intactos; derechos/revisión pendientes.'}
 }
 '135'{
  $urls=@('https://columban.org/prayers/prayer-st-vincent-ferrer-0','https://saintmichaelusa.org/0405-st-vincent-ferrer/','https://archive.org/download/theraccoltaorcol00unknuoft/page/n343.jpg')
  $es='El testigo moderno de los Misioneros de San Columbano incluye una súplica común adicional relativa a la intercesión y al bien eterno. No se ha identificado una edición reutilizable de esa redacción. La Raccolta de 1910, n. 364, p. 324, ofrece otra oración histórica; no se mezclan ambas formas. La salud y otros favores se piden sin garantía de resultado.'
  $en='The modern Columban Missionaries witness includes an additional common plea concerning intercession and eternal welfare. No reusable edition of that wording has been identified. The 1910 Raccolta, no. 364, p. 324, offers a distinct historical prayer; the forms are not merged. Health and other favors are sought without guarantee of an outcome.'
  $pt='O testemunho moderno dos Missionários de São Columbano inclui uma súplica comum adicional relativa à intercessão e ao bem eterno. Não se identificou edição reutilizável dessa redação. A Raccolta de 1910, n. 364, p. 324, oferece outra oração histórica; não se misturam as formas. A saúde e outros favores são pedidos sem garantia de resultado.'
  foreach($l in 'es','en','pt'){$stateByLang[$l]='omision_documentada_pendiente_fuente_reutilizable';$next[$l]='Hueco común corroborado por Columban; Raccolta 1910 distinta, no mezclar. Falta fuente/permiso reutilizable.'}
 }
 '148'{
  $urls=@($cl,'https://www.fisheaters.com/novenas.html')
  foreach($l in 'es','en','pt'){$stateByLang[$l]='variante_y_erratas_documentadas_pendiente_critica';$next[$l]='D3 variante Italia frente a episodio local Asís/San Damián; no omisión. EN/PT D1–3 normalizan segunda rúbrica preexistente, sin añadir petición. Decisión geográfica y derechos pendientes.'}
 }
 '161'{
  $urls=@($ge,'https://dioceseoflucena.org/readmore.cfm?pasaID=3184','https://stgen.info/wp/prayer-to-saint-genevieve/','https://lacatholics.org/saints-intercession-amidst-wildfires/')
  $es='La forma común local y los testigos parroquiales presentan una diferencia en la súplica inicial por la patria y los fieles. No se repone sin fuente reutilizable. Los relatos de la vida de Genoveva pertenecen a la tradición hagiográfica: san Germán de Auxerre alentó su consagración, sin que ello demuestre quién realizó el rito posterior. La intercesión no garantiza protección física o curación, ni sustituye los cuidados.'
  $en='The local common prayer differs from parish witnesses in the initial supplication for the homeland and the faithful. It is not restored without a reusable source. The English litany identifies St. Germanus of Auxerre instead of Germane; the hagiographical accounts say he encouraged the consecration of Genevieve, not that the later rite is thereby established. Intercession does not guarantee physical protection or healing, or replace care.'
  $pt='A oração comum local e os testemunhos paroquiais diferem na súplica inicial pela pátria e pelos fiéis. Não se repõe sem fonte reutilizável. Os relatos da vida de Genoveva pertencem à tradição hagiográfica: São Germano de Auxerre incentivou sua consagração, sem que isso comprove quem realizou o rito posterior. A intercessão não garante proteção física ou cura, nem substitui os cuidados.'
  foreach($l in 'es','en','pt'){$stateByLang[$l]='omision_documentada_pendiente_fuente_reutilizable';$next[$l]='Hueco común por patria/fieles corroborado por parroquia, no importado sin permiso; en EN se corrige Germane→Germanus of Auxerre, no resuelve hueco.'}
 }
 }
 for($i=0;$i -lt $a.days.Count;$i++){
  $x=$a.days[$i];$y=$b.days[$i]
  Check ($x.dayNumber -eq $i+1) "sequence $n"
  if($c){
   $z=$c.days[$i]
   Check ($z.dayNumber -eq $x.dayNumber) "candidate day $n"
   foreach($l in 'es','en','pt'){
    $old=$x.prayer.$l;$new=$z.prayer.$l
    Check ($x.meditation.$l -ceq $old -and $z.meditation.$l -ceq $new) "pairs $n $l $i"
    $expected=$old
    if($n -eq '130' -and $l -eq 'pt'){
     $anchor='(mencione o pedido aqui…)'
     $insert='Ó Doutor insigne, luz da santa Igreja, bem-aventurado Roberto, amante da lei divina, intercedei por nós junto do Filho de Deus, especialmente por'
     Check ([regex]::Matches($old,[regex]::Escape($anchor)).Count -eq 1) '130 unique marker'
     $expected=$old.Replace($anchor,$insert+$sep+$anchor)
    }elseif($n -eq '133'){
     $insert=($z.prayer.$l -split '\n\s*\n')[3]
     $np=@($z.prayer.$l -split '\n\s*\n')
     $op=@($old -split '\n\s*\n')
     Check ($np.Count -eq ($op.Count+1) -and (($np[0..2]+$np[4..($np.Count-1)]) -join $sep) -ceq $old) '133 insertion only'
     $expected=$new
    }elseif($n -eq '148' -and $i -lt 3 -and $l -in @('en','pt')){
     if($l -eq 'en'){$expected=$old.Replace('mention your intentions here','(mention request here…)')}
     else{$expected=$old.Replace('mencione suas intenções aqui','(mencione o pedido aqui…)')}
     Check ($expected -cne $old) '148 marker'
    }elseif($n -eq '161' -and $l -eq 'en'){
     $expected=$old.Replace('St. Germane, pray for us.','St. Germanus of Auxerre, pray for us.')
     Check ($expected -cne $old) '161 name'
    }
    Check ($expected -ceq $new) "exact scope $n $l $i"
    if($new -cne $old){$changes++;$y.prayer.$l=$new;$y.meditation.$l=$new}
   }
  }
  if($n -eq '148'){
   if($i -eq 2){
    Note $y 'La referencia a Italia conserva la variante local. Benedicto XVI (15-09-2010) recuerda los episodios concretos de Asís y San Damián; no se presenta como liberación de toda Italia ni como juicio sobre pueblos o religiones.' 'The reference to Italy preserves the local variant. Benedict XVI (15 September 2010) recalls the specific events of Assisi and San Damiano; this is not a claim about the deliverance of all Italy or a judgment on peoples or religions.' 'A referência à Itália conserva a variante local. Bento XVI (15-09-2010) recorda os episódios concretos de Assis e São Damião; não se apresenta como libertação de toda a Itália nem como juízo sobre povos ou religiões.' $cl
    $y|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
   }
  }else{
   Note $y $es $en $pt $(if($i -eq 0){$urls[0]})
   if($n -in @('130','133','161')){$y|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true}
  }
  foreach($f in $x.PSObject.Properties){if($f.Name -notin @('prayer','meditation')){Check ((ConvertTo-Json -InputObject $f.Value -Depth 40 -Compress) -ceq (ConvertTo-Json -InputObject $y.($f.Name) -Depth 40 -Compress)) "metadata $n $i $($f.Name)"}}
 }
 $id=($matrix|Where-Object archivo -eq "$n.json"|Select-Object -First 1).id
 $pf=@(Get-ChildItem "$root/provenance/p*.json"|Where-Object {(ReadText $_.FullName).Contains('"id": "'+$id+'"')})
 Check ($pf.Count -eq 1) "provenance $n"
 $src=UpdateSources $pf[0].Name $id $urls
 Prepare $n $b $stateByLang $src $next
}
Check ($changes -eq 51 -and $prepared.Count -eq 6 -and $matrix.Count -eq 792) "51 changes and six assets, actual $changes"
if($env:APPLY -ne '1'){Write-Host 'Dry run lot 24 OK';return}
foreach($p in $prepared.Keys){WriteText $p $prepared[$p]}
foreach($p in $provs.Keys){WriteText $p $provs[$p]}
WriteText $hp $state.hashes
WriteText $mp ((($matrix|ConvertTo-Csv -NoTypeInformation) -join $nl)+$nl)
Write-Host 'Applied lot 24'
