param([switch]$Apply,[string]$Base)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot56-2026-12-12';$assets='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x|ConvertTo-Json -Depth 30 -Compress}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or $Base -notmatch '^[a-f0-9]{40}$' -or (git rev-parse HEAD) -ne $Base -or @(git diff --cached --name-only).Count){throw 'base'}
$oldHash='a5d0a05eb9aa23ab1eb681837b2a50e2c5499a77a8c50c3928638282ed3e4794'
$note=[ordered]@{
 es='La decisión personal de santa Gianna durante su embarazo no impone a todas las madres el deber de renunciar a su vida o a la atención médica. Su biografía recuerda que se sometió a una operación y que se intentó salvar a madre e hija. La vida y la salud de ambas merecen cuidado. Ante una urgencia, busca atención sanitaria sin demora. La oración acompaña, no sustituye, la atención médica ni el discernimiento moral de cada caso. Cf. CEC 2274–2275, 2288.'
 en='Saint Gianna''s personal decision during her pregnancy does not impose on all mothers a duty to give up their lives or medical care. Her biography recalls that she underwent surgery and that efforts were made to save both mother and daughter. The life and health of both deserve care. In a medical emergency, seek medical attention without delay. Prayer accompanies, rather than replaces, medical care and moral discernment in each case. Cf. CCC 2274–2275, 2288.'
 pt='A decisão pessoal de santa Gianna durante a gravidez não impõe a todas as mães o dever de renunciar à própria vida ou aos cuidados médicos. Sua biografia recorda que ela foi submetida a uma cirurgia e que se tentou salvar mãe e filha. A vida e a saúde de ambas merecem cuidado. Em caso de urgência, procure atendimento médico sem demora. A oração acompanha, não substitui, os cuidados médicos nem o discernimento moral de cada caso. Cf. CIC 2274–2275, 2288.'
}
$urls=[ordered]@{
 es='https://www.vatican.va/archive/catechism_sp/p3s2c2a5_sp.html'
 en='https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html'
 pt='https://www.vatican.va/archive/cathechism_po/index_new/p3s2cap2_2196-2557_po.html'
}
$bio='https://www.vatican.va/news_services/liturgy/saints/ns_lit_doc_20040516_beretta-molla_en.html'
$embryo='https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/i_respect_for_human_life.index.html'
$shrine='https://www.santuariosantagianna.it/wp-content/uploads/2014/01/inglese.pdf#page=3'
$york='https://www.stgiannashrine.org/connect-support/st-gianna-prayers'
$w=@{};$p="$assets/164.json";$raw=ReadText $p
if((Sha $raw) -ne $oldHash){throw 'asset baseline'}
$a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
$ev=@()
foreach($d in $a.days){
 foreach($k in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer','editorialSourceUrl'){if($d.PSObject.Properties.Name -contains $k){throw "existing field $k"}}
 $d|Add-Member NoteProperty editorialNote ([pscustomobject]$note)
 $d|Add-Member NoteProperty editorialSourceUrls ([pscustomobject]$urls)
 $d|Add-Member NoteProperty editorialNoteBeforePrayer $true
 foreach($l in 'es','en','pt'){
  $prev=$old.days[$d.dayNumber-1]
  if($d.prayer.$l -cne $prev.prayer.$l -or $d.meditation.$l -cne $prev.meditation.$l -or $d.intentionGuidance.$l -cne $prev.intentionGuidance.$l){throw 'body'}
  $ev+=[pscustomobject][ordered]@{file='164.json';day=$d.dayNumber;lang=$l;prayer_sha256=Sha $d.prayer.$l;meditation_sha256=Sha $d.meditation.$l;intention_sha256=Sha $d.intentionGuidance.$l}
 }
}
$new=(Json $a)+$nl;$rev=$new|ConvertFrom-Json
foreach($d in $rev.days){foreach($k in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer'){$d.PSObject.Properties.Remove($k)}}
if((Json $rev) -cne (Json $old)){throw 'semantic reversal'}
$nh=Sha $new;$w[$p]=$new
$p="$assets/provenance/p3.json";$raw=ReadText $p;$id='novena-a-santa-gianna-beretta-molla'
$hit=[regex]::Match($raw,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$hit.Success){throw 'provenance'}
$o=$hit.Value|ConvertFrom-Json;$o0=$hit.Value|ConvertFrom-Json
foreach($l in 'es','en','pt'){if($o.pastoralNote.$l){throw 'prior pastoral note'};$o.pastoralNote.$l=$note[$l]}
$o.sources=@($o.sources)+@($urls.Values)+@($bio,$embryo,$shrine,$york)
$out=Once $raw $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
if((Json @(($out|ConvertFrom-Json)|? id -ne $id)) -cne (Json @(($raw|ConvertFrom-Json)|? id -ne $id))){throw 'other provenance'}
$o.pastoralNote=$o0.pastoralNote;$o.sources=$o0.sources
if((Json $o) -cne (Json $o0)){throw 'provenance reversal'}
$w[$p]=$out
$p='app/src/test/resources/novena-body-hashes.json';$w[$p]=Once (ReadText $p) $oldHash $nh
$m='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$m0=ReadText $m
if((Sha $m0) -ne '713440fb840bd599a2d2b2d7c0ccff3d87af30bc15c00dcc9111b73e8a9759d7'){throw 'matrix baseline'}
$q0=ReadText 'docs/tasks/novena-source-evidence/lot53-2026-12-12/acciones-32.csv'
if((Sha $q0) -ne 'ba1f6236c7763d5f5f71ae1699f4c3eb9175fa09835c0102699be67c1f167de8'){throw 'queue baseline'}
$rows=@($m0|ConvertFrom-Csv);$q=@($q0|ConvertFrom-Csv);$m2=$m0
$books='https://theologicalstudies.net/wp-content/uploads/2022/11/17.4.reviews-notices.pdf#page=46 ; https://www.nationalenthronementcenter.com/copy-of-catalogue'
$disposition='Lote 56: Theological Studies 17 (1956), p. 628, facsímil inspeccionado, registra edición St. Paul, Catechetical Guild Educational Society, 384 pp.; catálogo institucional actual NEC ofrece edición de bolsillo 275 pp., código ESH. Son pistas bibliográficas distintas, sin página D4 inspeccionada, correspondencia exacta ni autorización. No se adopta texto.'
$extra=@(
 @{file='195.json';lang='en';urls='https://files.ecatholic.com/35346/documents/2025/8/StThereseNovenas.pdf?t=1754587342000#page=1 ; https://catholicsstrivingforholiness.org/prayers-to-st-therese-of-the-child-jesus-st-therese-of-lisieux/';note='Lote 56: folleto parroquial de St Therese Catholic Church, Sioux Falls, p. 1 inspeccionada visualmente; distingue las dos oraciones y corrobora la apertura ausente y la intención silenciosa en la segunda; gardens en primera y garden en segunda. Publicación de 29-IX-2019 reproduce ambas y acredita Little Flower como fuente. Testigos de uso, no de autoría ni permiso; no se adopta.'},
 @{file='189.json';lang='pt';urls='https://pspedrogpuava.blogspot.com/2012/05/ ; https://santaritalondrina.com.br/p/novena';note='Lote 56: PASCOM São Pedro e São Paulo, 18-V-2012, D5 acredita súplica vocacional y cierre común concordante, pero prescribe diez AM en vez de una y otra disposición ritual. El santuario de Londrina conserva la súplica vocacional con cierre diferente. No identifican autor ni permiso de la redacción exacta. No mezclar recensiones ni adoptar texto.'}
)
foreach($r0 in @($rows|? {$_.archivo -in @('033.json','164.json') -or ($_.archivo -eq '195.json' -and $_.idioma -eq 'en') -or ($_.archivo -eq '189.json' -and $_.idioma -eq 'pt')})){
 $r=(Json $r0)|ConvertFrom-Json
 if($r.archivo -eq '164.json'){
  if($r.sha256_candidato -ne $oldHash){throw 'matrix asset'}
  $r.sha256_candidato=$nh
  $r.fuentes_registradas+=' ; '+$urls[$r.idioma]+' ; '+$bio+' ; '+$embryo+' ; '+$shrine+' ; '+$york
  $r.accion_siguiente+=' | Lote 56: contexto pastoral previo en nueve días; testigo del santuario p. 3 corrobora tres Glorias en su lugar, con variantes locales de redacción y cierre mariano. Aprobación declarada sólo para el impreso, no para la app; autoría y reutilización pendientes.'
 }else{
  $urlsForRow=$books;$noteForRow=$disposition
  if($r.archivo -ne '033.json'){
   $x=@($extra|? {$_.file -eq $r.archivo -and $_.lang -eq $r.idioma})
   if($x.Count -ne 1){throw 'extra evidence identity'}
   $urlsForRow=$x[0].urls;$noteForRow=$x[0].note
  }
  $r.fuentes_registradas+=' ; '+$urlsForRow;$r.accion_siguiente+=' | '+$noteForRow
  $qr=@($q|? {$_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma})
  if($qr.Count -ne 1){throw 'queue identity'}
  $qr[0].testigos+=' ; '+$urlsForRow;$qr[0].accion+=' | '+$noteForRow;$qr[0].evidencia+=' ; lote 56, consulta 12-12-2026'
 }
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'row'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$rows2=@($m2|ConvertFrom-Csv);$before=@($q0|ConvertFrom-Csv)
if($rows2.Count -ne 792 -or @($rows2|? {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariant'}
if(@($rows2|? archivo -eq '164.json').Count -ne 3 -or @($rows2|? archivo -eq '033.json').Count -ne 3){throw 'rows'}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){
 $inScope=$rows[$i].archivo -in @('033.json','164.json') -or ($rows[$i].archivo -eq '195.json' -and $rows[$i].idioma -eq 'en') -or ($rows[$i].archivo -eq '189.json' -and $rows[$i].idioma -eq 'pt')
 $allow=($inScope -and $k -in @('fuentes_registradas','accion_siguiente')) -or ($rows[$i].archivo -eq '164.json' -and $k -eq 'sha256_candidato')
 if(!$allow -and $rows[$i].$k -cne $rows2[$i].$k){throw 'unrelated matrix field'}
}}
for($i=0;$i -lt $q.Count;$i++){foreach($k in $q[$i].PSObject.Properties.Name){
 $inScope=$q[$i].archivo -eq '033.json' -or ($q[$i].archivo -eq '195.json' -and $q[$i].idioma -eq 'en') -or ($q[$i].archivo -eq '189.json' -and $q[$i].idioma -eq 'pt')
 if(!($inScope -and $k -in @('testigos','accion','evidencia')) -and $q[$i].$k -cne $before[$i].$k){throw 'unrelated queue field'}
}}
if(@($q|? estado -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -ne 18 -or @($q|? estado -eq 'enlace_completo_texto_local_abreviado').Count -ne 14){throw 'queue count'}
$w[$m]=$m2;$w["$dir/acciones-32.csv"]=(($q|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$w["$dir/gianna-body-evidence.csv"]=(($ev|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){"$k $(Sha $w[$k])"}
if($Apply){foreach($k in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}}
