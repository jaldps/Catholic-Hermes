param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot47-2026-12-11'
$base='app/src/main/assets/novenas'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fixture='app/src/test/resources/novena-body-hashes.json'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($o){$o|ConvertTo-Json -Compress -Depth 20}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
$beforeHashes=@{'077.json'='68067e71cde8348e3645ba5f7cdb5c2140a335cee4fe20e95d76cbb869a63363';'240.json'='8fb9eac1434e29f8b309753d2c0980a7ff45ce9f994c0c02b227676ae12b2f5f'}
$ids=@{'077.json'='novena-a-san-gabriel-arcangel';'240.json'='novena-del-santo-manto-de-san-jose'}
$origin077=L "Composición moderna de diversas oraciones. Según el expediente P1, solo la pieza titulada «Oración a San Gabriel Arcángel» de la forma española se atribuye a Mons. Osvaldo D. Santagada (boletín Guía y Consejo 526, 1-6-2003, imprimatur de A. Quarracino 8.VIII.1993); no se acredita esa autoría o aprobación para la compilación ni para las otras oraciones. EN/PT pertenecen a otra forma de autor desconocido, con una súplica común ausente." "Modern compilation of prayers. The P1 dossier identifies Mons. Osvaldo D. Santagada only as author of the Spanish prayer headed ‘Prayer to St Gabriel the Archangel’ (Guía y Consejo 526, 1 June 2003; A. Quarracino imprimatur, 8 August 1993). This attribution and approval do not extend to the compilation or the other prayers. EN/PT follow a distinct form of unknown authorship, with one common petition absent." "Compilação moderna de orações. Segundo o dossiê P1, somente a oração intitulada «Oração a São Gabriel Arcanjo» da forma espanhola é atribuída a Mons. Osvaldo D. Santagada (Guía y Consejo 526, 1/6/2003, imprimatur de A. Quarracino, 8/8/1993); a autoria e a aprovação não se estendem à compilação nem às outras orações. EN/PT seguem outra forma, de autor desconhecido, com uma súplica comum ausente."
$gabBrief=L "Forma común abreviada: falta el segundo párrafo de la oración titulada «Oración a San Gabriel Arcángel». El expediente P1 atribuye únicamente esa oración a Mons. Santagada, no el conjunto. No se incorpora el párrafo sin autorización verificable. La intercesión angélica es servicio de Dios, no poder independiente." "This recurring form lacks a petition after the personal request in the linked witness; it has not been restored because the rights and original edition remain unverified. Gabriel is named in Daniel and Luke 1; Scripture does not name the angel of Gethsemane or the angel in Joseph’s dreams. These identifications belong to devotional tradition. Strength and grace come from God; the angel serves him and intercedes." "Nesta forma repetida falta uma súplica após o pedido pessoal no testemunho indicado; não foi restituída, pois a edição de origem e os direitos não foram comprovados. Gabriel é nomeado em Daniel e Lucas 1; a Escritura não identifica pelo nome o anjo do Getsêmani nem o dos sonhos de José. Essas identificações pertencem à tradição devocional. A força e a graça vêm de Deus; o anjo o serve e intercede."
$gabD1=L ($gabBrief.es+" El expediente identifica también una forma parroquial más extensa con lecturas y prácticas; no se incorpora como si fuera el mismo formulario. El boletín n.º 526 (1-6-2003) registra el imprimatur de 8.VIII.1993 solo para la oración identificada; no se ha vuelto a acceder al PDF en esta consulta.") ($gabBrief.en+" A parallel form appears in The Catholic Crusade; its wording differs in the missing petition and does not establish permission for the original. The Spanish attribution to Santagada does not apply to this form.") ($gabBrief.pt+" Uma forma paralela em inglês consta de The Catholic Crusade; a redação difere na súplica ausente e não comprova autorização do original. A atribuição espanhola a Santagada não se aplica a esta forma.")
$urls=L 'https://catholicnovenaapp.com/es/novenas/novena-a-san-gabriel-arcangel/' 'https://catholicnovenaapp.com/novenas/st-gabriel-archangel-novena/' 'https://catholicnovenaapp.com/pt/novenas/novena-a-sao-gabriel-arcanjo/'
$cloak=L "La afirmación atribuida a Santa Teresa resume libremente su experiencia personal (Libro de la Vida, cap. 6), no es una promesa universal ni una cita literal. San José intercede ante Dios; las súplicas de ayuda exclusiva no excluyen la ayuda humana, médica o psicológica. Dios responde según su sabiduría y voluntad; no se garantiza una curación, favor temporal o salvación por completar esta devoción (CEC 2683, 2735–2741). Los propósitos devocionales no son votos obligatorios." "The statement attributed to St Teresa freely summarizes her personal experience (Book of Her Life, ch. 6); it is neither a universal promise nor a verbatim quotation. St Joseph intercedes before God; appeals for his sole help do not exclude human, medical or psychological assistance. God answers according to his wisdom and will; completing this devotion does not guarantee healing, a temporal favor or salvation (CCC 2683, 2735–2741). Devotional resolutions are not obligatory vows." "A afirmação atribuída a Santa Teresa resume livremente sua experiência pessoal (Livro da Vida, cap. 6); não é promessa universal nem citação literal. São José intercede junto de Deus; as súplicas de ajuda exclusiva não excluem a ajuda humana, médica ou psicológica. Deus responde segundo sua sabedoria e vontade; completar esta devoção não garante cura, favor temporal ou salvação (CIC 2683, 2735–2741). Os propósitos devocionais não são votos obrigatórios."
$m=ReadText $matrix
if((Sha $m) -cne 'f4e73ccd540bfa7f95e0574a2810d5d142bee0d5c70c6a2aa01725394d52522f'){throw 'matrix baseline'}
$f=ReadText $fixture
$writes=@{};$newHashes=@{};$evidence=@()
foreach($file in '077.json','240.json'){
 $path="$base/$file";$raw=ReadText $path
 if((Sha $raw) -cne $beforeHashes[$file]){throw "Baseline $file"}
 $old=$raw|ConvertFrom-Json;$a=$raw|ConvertFrom-Json
 $expected=if($file -eq '077.json'){9}else{30}
 if($a.days.Count -ne $expected){throw 'day count'}
 for($i=0;$i -lt $expected;$i++){
  $d=$a.days[$i];$before=$old.days[$i]
  if($d.dayNumber -ne ($i+1)){throw 'day order'}
  if($file -eq '077.json'){
   $d.editorialNote=if($i -eq 0){$gabD1}else{$gabBrief}
   $d|Add-Member -NotePropertyName editorialSourceUrls -NotePropertyValue $urls
  }else{
   $note=L $cloak.es $cloak.en $cloak.pt
   if($i -eq 0){foreach($l in 'es','en','pt'){$note.$l=$before.editorialNote.$l+" "+$cloak.$l};$d.editorialNote=$note}
   else{$d|Add-Member -NotePropertyName editorialNote -NotePropertyValue $note}
   $d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
  }
  $rev=(Json $d)|ConvertFrom-Json
  foreach($field in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer'){
   if($before.PSObject.Properties.Name -contains $field){$rev.$field=$before.$field}else{$rev.PSObject.Properties.Remove($field)}
  }
  if((Json $rev) -cne (Json $before)){throw "Unexpected day change $file D$($i+1)"}
  foreach($l in 'es','en','pt'){
   if($d.prayer.$l -cne $before.prayer.$l -or $d.meditation.$l -cne $before.meditation.$l){throw 'Body changed'}
   $evidence += [pscustomobject][ordered]@{file=$file;id=$ids[$file];lang=$l;day=$i+1;prayer_sha256=(Sha $d.prayer.$l);meditation_sha256=(Sha $d.meditation.$l);intention_sha256=(Sha $d.intentionGuidance.$l);change='editorial_only'}
  }
 }
 $new=(Json $a)+$nl;$newHashes[$file]=Sha $new;$writes[$path]=$new;$f=Once $f $beforeHashes[$file] $newHashes[$file]
}
$indexPath="$base/index.json";$ix=ReadText $indexPath
if((Sha $ix) -cne 'c969944a7751a93312d7cc75dd749633b3dd4d85a3d9df836764db4df51640eb'){throw 'index baseline'}
$ix2=Once $ix '"pt":"Novena a São Pier Giorgio Frassati"},"category"' '"pt":"Santo padroeiro dos estudantes, dos jovens católicos, dos montanhistas, dos grupos de jovens, da Ação Católica, dos terceiros dominicanos e da Jornada Mundial da Juventude"},"category"'
$io=$ix|ConvertFrom-Json;$in=$ix2|ConvertFrom-Json
$fr=$in|Where-Object bodyFile -eq '127.json';$frOld=$io|Where-Object bodyFile -eq '127.json'
if($fr.patron.pt -ceq $frOld.patron.pt){throw 'patron'}
$fr.patron.pt=$frOld.patron.pt
if((Json $io) -cne (Json $in)){throw 'Other index fields changed'}
$writes[$indexPath]=$ix2
$provNotes=@{}
foreach($file in '077.json','240.json'){
 $path=if($file -eq '077.json'){"$base/provenance/p2.json"}else{"$base/provenance/p4.json"}
 $raw=ReadText $path;$id=$ids[$file]
 $match=[regex]::Match($raw,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
 if(!$match.Success){throw "provenance $file"}
 $o=$match.Value|ConvertFrom-Json
 if($file -eq '077.json'){
  $o.origin=$origin077
  $o.sources=@($o.sources)+@('https://sangabrielarcangel.com/boletines/2003/526(1%20Junio%202003).pdf','https://www.parroquiasanmartin.com/novenaasangabrielarcangel.html',$urls.en,$urls.pt,'https://thecatholiccrusade.com/prayer-to-st-gabriel-the-archangel/')
 }else{
  foreach($l in 'es','en','pt'){$o.pastoralNote.$l=$o.pastoralNote.$l+" "+$cloak.$l}
  $o.sources=@($o.sources)+@('Santa Teresa de Jesús, Libro de la Vida, cap. 6 (testimonio personal; no autoría de la novena)','https://www.cervantesvirtual.com/obra-visor/obras-de-santa-teresa-de-jesus-tomo-i--0/html/ff0f3114-82b1-11df-acc7-002185ce6064_2.htm','https://www.vatican.va/archive/catechism_sp/p4s1c2a3_sp.html','https://www.vatican.va/archive/catechism_sp/p4s1c3a2_sp.html')
 }
 $next=Once $raw $match.Value ((($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_})-join $nl)
 if((Json @(($raw|ConvertFrom-Json)|Where-Object id -ne $id)) -cne (Json @(($next|ConvertFrom-Json)|Where-Object id -ne $id))){throw 'other provenance'}
 $writes[$path]=$next;$provNotes[$file]=$o
}
$rows=@($m|ConvertFrom-Csv);$m2=$m
# CSV rows in this matrix may contain quoted newlines. Replace by the exact
# row record selected from the parsed data rather than reserializing the corpus.
foreach($r0 in @($rows|Where-Object archivo -in '077.json','127.json','240.json')){
 $r=(Json $r0)|ConvertFrom-Json;$file=$r.archivo;$l=$r.idioma
 if($file -eq '127.json'){
  $r.hallazgo_auditoria='Histórico: D1 repetido en nueve días. Situación R2: nueve cuerpos distintos por lengua de la familia brasileña 2010; traducciones ES/EN propias, cotejo integral y derechos pendientes.'
  $r.accion_siguiente+=' | Lote 47: patron PT traducido del metadato ES/EN existente; no nuevos patronazgos ni certificacion.'
 }else{
  if($r.sha256_candidato -cne $beforeHashes[$file]){throw 'matrix asset'}
  $r.sha256_candidato=$newHashes[$file]
  if($file -eq '077.json'){
   $r.origen_registrado=$origin077.$l
   $r.fuentes_registradas=$provNotes[$file].sources -join ' ; '
   if($l -ne 'es'){$r.estado_trabajo='omision_documentada_pendiente_fuente_reutilizable'}
   $r.hallazgo_auditoria=if($l -eq 'es'){'Forma ES abreviada; segundo párrafo de la oración a Gabriel ausente.'}else{'Súplica común ausente tras petición personal (nueve días); forma EN/PT distinta de ES.'}
   $r.accion_siguiente+=' | Lote 47: atribucion ES limitada a la oracion identificada en expediente P1; EN/PT omision confirmada, enlace localizado por lengua; no adopcion ni permiso nuevo.'
  }else{
   $r.fuentes_registradas=$provNotes[$file].sources -join ' ; '
   $r.accion_siguiente+=' | Lote 47: notas previas diarias sobre Vida cap.6, intercesion y confianza filial; cuerpo y ritual intactos.'
  }
 }
 $prefix='"'+$file+'","'+$r.id+'","'+$l+'",'
 $re='(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+'
 # The exact matrix uses quoted records; match from key through all 20 fields.
 $hit=[regex]::Match($m2,$re)
 if(!$hit.Success){throw "row $file $l"}
 $parsed=@((($m -split '\r?\n')[0]+$nl+$hit.Value)|ConvertFrom-Csv)
 if($parsed.Count -ne 1 -or (Json $parsed[0]) -cne (Json $r0)){throw "row parsing $file $l"}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv)
if($r2.Count -ne 792 -or @($r2|Where-Object {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariant'}
if((Json @($r2|Where-Object archivo -notin '077.json','127.json','240.json')) -cne (Json @($rows|Where-Object archivo -notin '077.json','127.json','240.json'))){throw 'other rows'}
$writes[$matrix]=$m2;$writes[$fixture]=$f
$qpath='docs/tasks/novena-source-evidence/lot43-2026-12-11/acciones-30.csv'
$q=@(Import-Csv $qpath)
if($q.Count -ne 30){throw 'queue size'}
$orig=$q|Where-Object archivo -eq '077.json'
$orig.sha256=$newHashes['077.json'];$orig.accion='Mantener forma ES abreviada: segundo párrafo ausente; expediente P1 identifica solo la oración a Gabriel (boletín 526, imprimatur 1993) y una forma extensa con lecturas/prácticas. Sin permiso acreditado.'
$orig.testigos+=' ; https://sangabrielarcangel.com/boletines/2003/526(1%20Junio%202003).pdf ; https://www.parroquiasanmartin.com/novenaasangabrielarcangel.html'
$orig.evidencia+=' ; P1 58ffb453, lot47 (PDF no reabierto)'
foreach($l in 'en','pt'){
 $r=(Json $orig)|ConvertFrom-Json
 $r.idioma=$l;$r.estado='omision_documentada_pendiente_fuente_reutilizable';$r.testigos=$urls.$l+' ; https://thecatholiccrusade.com/prayer-to-st-gabriel-the-archangel/'
 $r.contacto_candidato_no_titular='Intercede / Devoted Coders; autor y editor originales desconocidos'
 $r.accion='Súplica común ausente después de la petición personal, en nueve jornadas. La variante Crusade no acredita permiso ni identidad literal. Mantener enlace por idioma sin incorporar.'
 $r.evidencia='P1 58ffb453; lot47 cotejo de testigos web EN/PT y Crusade'
 $q+=$r
}
if($q.Count -ne 32 -or @($q|Group-Object archivo,idioma|Where-Object Count -ne 1).Count){throw 'queue keys'}
$writes["$dir/acciones-32.csv"]=(($q|Sort-Object archivo,idioma|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$writes["$dir/editorial-body-evidence.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($evidence.Count -ne 117){throw 'evidence count'}
foreach($k in ($writes.Keys|Sort-Object)){"$k SHA256=$(Sha $writes[$k])"}
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$writes[$k],$utf8)}}
