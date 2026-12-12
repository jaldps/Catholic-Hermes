param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot48-2026-12-11'
$base='app/src/main/assets/novenas'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fixture='app/src/test/resources/novena-body-hashes.json'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($o){$o|ConvertTo-Json -Compress -Depth 20}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
$beforeHashes=@{'010.json'='2b91da437776ca3d0b9111ccfce611d0a1610e62620631e7e1d3c3851578d464';'195.json'='2888a1e2bdfd2d26bab77b08dd6aec8b9343c742f2b67cea0bd8848f041135f5'}
$ids=@{'010.json'='novena-a-la-virgen-de-guadalupe';'195.json'='novena-a-santa-teresita-del-nino-jesus';'127.json'='novena-a-san-pier-giorgio-frassati'}
$marian=L 'https://www.vatican.va/archive/catechism_sp/p123a9p6_sp.html' 'https://www.vatican.va/content/catechism/en/part_one/section_two/chapter_three/article_9/paragraph_6_mary_-_mother_of_christ%2C_mother_of_the_church.index.html' 'https://www.vatican.va/archive/cathechism_po/index_new/p1s2cap3_683-1065_po.html'
$prayer=L 'https://www.vatican.va/archive/catechism_sp/p4s1c3a2_sp.html' 'https://www.vatican.va/content/catechism/en/part_four/section_one/chapter_three/article_2/iii_filial_trust.html' 'https://www.vatican.va/archive/cathechism_po/index_new/p4s1cap3_2697-2758_po.html'
$health=L 'https://press.vatican.va/archive/catechism_sp/p3s2c2a5_sp.html' 'https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html' 'https://www.vatican.va/archive/cathechism_po/index_new/p3s2cap2_2196-2557_po.html'
$note=L "La entrega devocional a María expresa confianza en su intercesión, siempre dependiente de la única mediación de Cristo. No implica renunciar a la libertad, a la responsabilidad personal ni al cuidado de la salud. Dios acoge nuestras peticiones según su voluntad: la devoción no garantiza curación, ausencia de sufrimiento ni un favor concreto. Buscar atención médica, psicológica o protección ante el peligro es compatible con esta oración (CEC 970, 2288, 2735–2741)." "Mary's maternal protection is an expression of trust in her intercession, entirely dependent on Christ's unique mediation. It does not promise immunity from illness or misfortune or make human action unnecessary. God receives our petitions according to his will; this devotion does not guarantee healing or a particular favor. Seeking medical or psychological care and protection from danger remains compatible with prayer (CCC 970, 2288, 2735–2741)." "A proteção maternal de Maria exprime confiança na sua intercessão, inteiramente dependente da mediação única de Cristo. Não promete imunidade contra doença ou desgraça nem torna desnecessária a ação humana. Deus acolhe as nossas súplicas segundo a sua vontade; esta devoção não garante cura nem um favor concreto. Procurar cuidados médicos ou psicológicos e proteção diante do perigo é compatível com a oração (CIC 970, 2288, 2735–2741)."
$car='https://carmelitestudies.catholic.edu/uncategorized/feast-day-novena-prayer/'
$policy='https://www.catholic.edu/copyright-trademark'
$m=ReadText $matrix
if((Sha $m) -cne 'cd6c65cabeef8b05f466ec16147cf2a88632673a644956103fe49d486951f16a'){throw 'matrix baseline'}
$f=ReadText $fixture
$writes=@{};$newHashes=@{};$evidence=@()
foreach($file in '010.json','195.json'){
 $path="$base/$file";$raw=ReadText $path
 if((Sha $raw) -cne $beforeHashes[$file]){throw "Baseline $file"}
 $old=$raw|ConvertFrom-Json;$a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'day order'}
 for($i=0;$i -lt 9;$i++){
  $d=$a.days[$i];$before=$old.days[$i]
  if($file -eq '010.json'){
   $d|Add-Member -NotePropertyName editorialNote -NotePropertyValue (L $note.es $note.en $note.pt)
   $d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
   $d|Add-Member -NotePropertyName editorialSourceUrls -NotePropertyValue (L $marian.es $marian.en $marian.pt)
  }else{
   $d.editorialNote.en=$d.editorialNote.en.Replace('The opening invocation of the second prayer is absent after the rose prayer in all nine days compared with Intercede.','The first two lines of the second prayer are absent after the rose prayer in all nine days compared with the linked modern witnesses.')
   if($d.editorialNote.en -ceq $before.editorialNote.en){throw 'Therese note baseline'}
   if($i -eq 0){$d.editorialNote.en+=" The Center for Carmelite Studies identifies the second prayer as a Feast Day Novena Prayer used by Carmelites; it corroborates the opening and includes a silent intention within the prayer. The website reserves rights; use as a witness only: $car"}
   if($d.editorialNote.es -cne $before.editorialNote.es -or $d.editorialNote.pt -cne $before.editorialNote.pt){throw 'Other languages'}
  }
  $rev=(Json $d)|ConvertFrom-Json
  foreach($field in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer'){
   if($before.PSObject.Properties.Name -contains $field){$rev.$field=$before.$field}else{$rev.PSObject.Properties.Remove($field)}
  }
  if((Json $rev) -cne (Json $before)){throw "Unexpected day change $file D$($i+1)"}
  foreach($l in 'es','en','pt'){
   $evidence += [pscustomobject][ordered]@{file=$file;id=$ids[$file];lang=$l;day=$i+1;prayer_sha256=(Sha $d.prayer.$l);meditation_sha256=(Sha $d.meditation.$l);intention_sha256=(Sha $d.intentionGuidance.$l);change=if($file -eq '010.json' -or $l -eq 'en'){'editorial_only'}else{'unchanged'}}
  }
 }
 $new=(Json $a)+$nl;$newHashes[$file]=Sha $new;$writes[$path]=$new;$f=Once $f $beforeHashes[$file] $newHashes[$file]
}
$provNotes=@{}
foreach($file in '010.json','127.json','195.json'){
 $p=switch($file){'010.json'{'p1'};'127.json'{'p3'};'195.json'{'p4'}}
 $path="$base/provenance/$p.json";$raw=ReadText $path;$id=$ids[$file]
 $match=[regex]::Match($raw,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
 if(!$match.Success){throw "provenance $file"}
 $o=$match.Value|ConvertFrom-Json
 switch($file){
  '010.json'{
   $o.pastoralNote=$note
   $o.sources=@($o.sources)+@($marian.es,$marian.en,$marian.pt,$prayer.es,$prayer.en,$prayer.pt,$health.es,$health.en,$health.pt)
  }
  '127.json'{
   $o.origin.es=$o.origin.es.Replace('El sitio permite utilizar su material con indicación de fuente.','El sitio solicita citar la fuente al utilizar su material; no explicita el alcance de reproducción, traducción o redistribución y muestra un aviso técnico de protección de copia.')
   $o.origin.en=$o.origin.en.Replace('The site permits use of its material with attribution.','The site asks users to credit its material; it does not specify the scope of reproduction, translation or redistribution and displays a technical copy-protection notice.')
   $o.origin.pt=$o.origin.pt.Replace('O site permite utilizar seu material com indicação da fonte.','O site solicita a indicação da fonte ao usar seu material; não explicita o alcance de reprodução, tradução ou redistribuição e exibe um aviso técnico de proteção contra cópia.')
  }
  '195.json'{$o.sources=@($o.sources)+@($car,$policy)}
 }
 $next=Once $raw $match.Value ((($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_})-join $nl)
 if((Json @(($raw|ConvertFrom-Json)|Where-Object id -ne $id)) -cne (Json @(($next|ConvertFrom-Json)|Where-Object id -ne $id))){throw 'other provenance'}
 $writes[$path]=$next;$provNotes[$file]=$o
}
$rows=@($m|ConvertFrom-Csv);$m2=$m
foreach($r0 in @($rows|Where-Object archivo -in '010.json','127.json','195.json')){
 $r=(Json $r0)|ConvertFrom-Json;$file=$r.archivo;$l=$r.idioma
 if($file -ne '127.json'){
  if($r.sha256_candidato -cne $beforeHashes[$file]){throw 'matrix asset'}
  $r.sha256_candidato=$newHashes[$file]
 }
 switch($file){
  '010.json'{
   $r.fuentes_registradas+=' ; '+(($provNotes[$file].sources|Where-Object {$_ -like 'https://*'}) -join ' ; ')
   $r.accion_siguiente+=' | Lote 48: contexto previo diario CEC 970, 2288 y 2735–2741; cuerpos intactos. Rúbrica EN/PT revisada; ES conserva orden ambiguo.'
  }
  '127.json'{
   $r.origen_registrado=$provNotes[$file].origin.$l
   $r.accion_siguiente+=' | Lote 48: recotejo editorial ES/EN de nueve días con testigo PT; no certificación independiente. Solicitud de crédito y aviso técnico de copia no acreditan alcance de derechos.'
  }
  '195.json'{
   if($l -eq 'en'){
    $r.fuentes_registradas+=' ; '+$car+' ; '+$policy
    $r.accion_siguiente+=' | Lote 48: testigo institucional carmelita corrobora las dos líneas iniciales; distingue petición silenciosa; reserva de derechos, no se adopta.'
   }
  }
 }
 $prefix='"'+$file+'","'+$r.id+'","'+$l+'",'
 $re='(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+'
 $hit=[regex]::Match($m2,$re)
 if(!$hit.Success){throw "row $file $l"}
 $parsed=@((($m -split '\r?\n')[0]+$nl+$hit.Value)|ConvertFrom-Csv)
 if($parsed.Count -ne 1 -or (Json $parsed[0]) -cne (Json $r0)){throw "row parsing $file $l"}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv)
if($r2.Count -ne 792 -or @($r2|Where-Object {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariant'}
if((Json @($r2|Where-Object archivo -notin '010.json','127.json','195.json')) -cne (Json @($rows|Where-Object archivo -notin '010.json','127.json','195.json'))){throw 'other rows'}
$writes[$matrix]=$m2;$writes[$fixture]=$f
$qpath='docs/tasks/novena-source-evidence/lot47-2026-12-11/acciones-32.csv'
if((Sha (ReadText $qpath)) -cne '1ffb0668685246c44ccb42fa196f88203f36c8210616755bc75a987c181a9cb6'){throw 'queue baseline'}
$q=@(Import-Csv $qpath)
$r=$q|Where-Object {$_.archivo -eq '195.json' -and $_.idioma -eq 'en'}
if($q.Count -ne 32 -or $r.sha256 -cne $beforeHashes['195.json']){throw 'queue'}
$r.sha256=$newHashes['195.json'];$r.testigos+=' ; '+$car+' ; '+$policy
$r.accion+=' | Testigo institucional de uso carmelita corrobora dos líneas iniciales; petición silenciosa diferenciada; reserva explícita del sitio. No adopción.'
$r.evidencia+=' ; Lote 48, consulta directa CCS y política CUA'
$writes["$dir/acciones-32.csv"]=(($q|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$writes["$dir/editorial-body-evidence.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($evidence.Count -ne 54){throw 'evidence count'}
foreach($k in ($writes.Keys|Sort-Object)){"$k SHA256=$(Sha $writes[$k])"}
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$writes[$k],$utf8)}}
