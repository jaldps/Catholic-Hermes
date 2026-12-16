param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot53-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x|ConvertTo-Json -Depth 30 -Compress}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne 'bf9353cbf92c4af0a7e7bcda0e3c080a7891c210' -or (git diff --cached --name-only)){throw 'base'}
$oldHash='0402c7de2af5f3f4aa439d80de57b85d168e1ec8e1de689f9b3ff6806726d021'
$note=[ordered]@{
 es='La cita inicial se atribuye a la beata María Pierina De Micheli. Es un testimonio de revelación privada, no una nueva obligación de fe ni una garantía de que se conceda el favor pedido. La reparación es una respuesta libre de amor a Cristo; no exige buscar dolor, dañar el cuerpo, aceptar abusos ni abandonar cuidados necesarios. La gracia procede de Dios. Cf. CEC 67, 2735–2741.'
 en='The opening quotation is attributed to Blessed Maria Pierina De Micheli. It is a reported private revelation, not a new obligation of faith or a guarantee that a particular request will be granted. Reparation is a free response of love to Christ; it does not require seeking pain, bodily harm, accepting abuse or abandoning necessary care. Grace comes from God. Cf. CCC 67, 2735–2741.'
 pt='A citação inicial é atribuída à beata Maria Pierina De Micheli. Trata-se de um testemunho de revelação privada, não de uma nova obrigação de fé nem de garantia de que o pedido concreto será concedido. A reparação é uma resposta livre de amor a Cristo; não exige procurar dor, causar dano corporal, aceitar abusos nem abandonar cuidados necessários. A graça vem de Deus. Cf. CIC 67, 2735–2741.'
}
$urls=[ordered]@{
 es='https://www.vatican.va/archive/catechism_sp/p4s1c3a2_sp.html'
 en='https://www.vatican.va/content/catechism/en/part_four/section_one/chapter_three/article_2/iii_filial_trust.index.html'
 pt='https://www.vatican.va/archive/cathechism_po/index_new/p4s1cap3_2697-2758_po.html'
}
$writes=@{};$p="$base/217.json";$raw=ReadText $p
if((Sha $raw) -ne $oldHash){throw 'asset baseline'}
$a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
$ev=@()
foreach($d in $a.days){
 $prev=$old.days[$d.dayNumber-1]
 if($d.PSObject.Properties.Name -contains 'editorialNoteBeforePrayer' -or $d.PSObject.Properties.Name -contains 'editorialSourceUrls'){throw 'unexpected existing field'}
 if($d.dayNumber -in 1,9){
  foreach($l in 'es','en','pt'){if(!$d.editorialNote.$l){throw 'prior context missing'};$d.editorialNote.$l+=' '+$note[$l]}
 }else{
  if($d.PSObject.Properties.Name -contains 'editorialNote'){throw 'unexpected note'}
  $d|Add-Member NoteProperty editorialNote ([pscustomobject]$note)
 }
 if($d.dayNumber -eq 1){if($d.editorialSourceUrl -ne 'https://holyface.org.uk/holy-face-devotion/holy-face-novena/'){throw 'source'}}
 else{$d|Add-Member NoteProperty editorialSourceUrls ([pscustomobject]$urls)}
 $d|Add-Member NoteProperty editorialNoteBeforePrayer $true
 foreach($l in 'es','en','pt'){
  if($d.prayer.$l -cne $prev.prayer.$l -or $d.meditation.$l -cne $prev.meditation.$l -or $d.intentionGuidance.$l -cne $prev.intentionGuidance.$l){throw 'body'}
  $ev+=[pscustomobject][ordered]@{file='217.json';day=$d.dayNumber;lang=$l;prayer_sha256=Sha $d.prayer.$l;meditation_sha256=Sha $d.meditation.$l;intention_sha256=Sha $d.intentionGuidance.$l}
 }
}
$new=(Json $a)+$nl;$rev=$new|ConvertFrom-Json
foreach($d in $rev.days){
 $d.PSObject.Properties.Remove('editorialNoteBeforePrayer');$d.PSObject.Properties.Remove('editorialSourceUrls')
 if($d.dayNumber -in 1,9){foreach($l in 'es','en','pt'){$d.editorialNote.$l=Once $d.editorialNote.$l (' '+$note[$l]) ''}}
 else{$d.PSObject.Properties.Remove('editorialNote')}
}
if((Json $rev) -cne (Json $old)){throw 'semantic reversal'}
$nh=Sha $new;$writes[$p]=$new
$p="$base/provenance/p4.json";$raw=ReadText $p;$id='novena-al-santo-rostro-de-jesus'
$hit=[regex]::Match($raw,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$hit.Success){throw 'provenance'}
$o=$hit.Value|ConvertFrom-Json
foreach($l in 'es','en','pt'){if($o.pastoralNote.$l){throw 'prior pastoral note'};$o.pastoralNote.$l=$note[$l]}
$o.sources=@($o.sources)+@($urls.Values)+@('https://www.vatican.va/content/catechism/en/part_one/section_one/chapter_two/article_1/iii_christ_jesus_mediator_and_fullness_of_all_revelation.index.html')
$out=Once $raw $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
if((Json @(($out|ConvertFrom-Json)|? id -ne $id)) -cne (Json @(($raw|ConvertFrom-Json)|? id -ne $id))){throw 'other provenance'}
$writes[$p]=$out
$p='app/src/test/resources/novena-body-hashes.json';$writes[$p]=Once (ReadText $p) $oldHash $nh
$m='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$m0=ReadText $m
if((Sha $m0) -ne '408e4f06f44ec33021b4519176c4780ed8e9c41a2a3e1b54aa3f6814e2d8592e'){throw 'matrix baseline'}
$q0=ReadText 'docs/tasks/novena-source-evidence/lot51-2026-12-12/acciones-32.csv'
if((Sha $q0) -ne '4e3921593be88a9dcd7b8bfc7cd617120fe91696ed174f415bfe78f660e8a31d'){throw 'queue baseline'}
$rows=@($m0|ConvertFrom-Csv);$q=@($q0|ConvertFrom-Csv);$m2=$m0
$spec=@(
 @{file='033.json';langs=@('es','en','pt');urls='https://www.sing-prayer.org/devotions-for-the-sacred-heart-of-jesus/prayers-and-devotions-in-honor-of-the-sacred-heart-of-jesus-and-the-immaculate-heart-of-mary-fr-francis-larkin ; https://www.jmjsite.com/a/33/33wpo.pdf';note='Transcripción de la sección 59 atribuida a la edición Larkin: D4 distinto de D5, unidad de la Iglesia y paz interior; las propias de los otros ocho días corresponden temáticamente, con variantes de redacción y comunes. No facsímil ni permiso. PDF JMJ p.1 inspeccionado: catálogo de audio con imprimatur 1955 declarado, audio no inspeccionado. No certifica autoría del formulario ni derechos.'},
 @{file='122.json';langs=@('es','en','pt');urls='https://fs2.mapua.edu.ph/MapuaLibrary/NewTitles/Book/January-March_2018.pdf#page=10 ; https://openaccesslearningph.com/wp-content/uploads/2018/12/NEW-BOOK-ACQUISITIONS_2017_January-to-June.pdf#page=4';note='Dos registros de biblioteca del álbum de canonización de 2012, inspeccionados visualmente: Mapua acceso 88866, Fil BR1608.P6 B535 2012; Cebu Normal University FILGREF 235.24 B535. No se inspeccionó el texto D8 del álbum ni se acredita permiso.'},
 @{file='195.json';langs=@('en');urls='https://rosemarie-spiritsinging.blogspot.com/2010/09/novena-prayer-to-st_27.html?m=0';note='Variante de súplica personal publicada en blog el 27-IX-2010; corrobora invocación inicial y motivo del jardín antes de 2018, pero primera persona y petición distinta. No establece edición original, autoría ni reutilización.'}
)
foreach($s in $spec){foreach($l in $s.langs){
 $r0=@($rows|? {$_.archivo -eq $s.file -and $_.idioma -eq $l});$qr=@($q|? {$_.archivo -eq $s.file -and $_.idioma -eq $l})
 if($r0.Count -ne 1 -or $qr.Count -ne 1){throw 'identity'}
 $r=(Json $r0[0])|ConvertFrom-Json;$r.fuentes_registradas+=' ; '+$s.urls;$r.accion_siguiente+=' | Lote 53: '+$s.note
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'row'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
 $qr[0].testigos+=' ; '+$s.urls;$qr[0].accion+=' | Lote 53: '+$s.note;$qr[0].evidencia+=' ; lote 53, consulta 12-12-2026'
}}
foreach($r0 in @($rows|? archivo -eq '217.json')){
 $r=(Json $r0)|ConvertFrom-Json;if($r.sha256_candidato -ne $oldHash){throw 'matrix asset'}
 $r.sha256_candidato=$nh;$r.fuentes_registradas+=' ; '+$urls[$r.idioma]+' ; CEC 67, 2735–2741'
 $r.accion_siguiente+=' | Lote 53: contexto de revelación privada y reparación en nueve días; cuerpos y atribuciones intactos.'
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'row 217'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$rows2=@($m2|ConvertFrom-Csv);$before=@($q0|ConvertFrom-Csv)
if($rows2.Count -ne 792 -or @($rows2|? {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariant'}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if($k -notin @('fuentes_registradas','accion_siguiente') -and !($k -eq 'sha256_candidato' -and $rows[$i].archivo -eq '217.json') -and $rows[$i].$k -cne $rows2[$i].$k){throw 'unrelated matrix field'}}}
for($i=0;$i -lt $q.Count;$i++){foreach($k in $q[$i].PSObject.Properties.Name){if($k -notin @('testigos','accion','evidencia') -and $q[$i].$k -cne $before[$i].$k){throw 'unrelated queue field'}}}
if(@($q|? estado -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -ne 18 -or @($q|? estado -eq 'enlace_completo_texto_local_abreviado').Count -ne 14){throw 'queue count'}
$writes[$m]=$m2;$writes["$dir/acciones-32.csv"]=(($q|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$writes["$dir/holy-face-body-evidence.csv"]=(($ev|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($writes.Keys|Sort-Object)){"$k $(Sha $writes[$k])"}
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$writes[$k],$u)}}
