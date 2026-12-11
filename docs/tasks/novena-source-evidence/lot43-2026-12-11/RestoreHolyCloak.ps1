param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Json($o){$o|ConvertTo-Json -Depth 20 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw "Nonunique replacement: $a"};$s.Replace($a,$b)}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
$dir='docs/tasks/novena-source-evidence/lot43-2026-12-11'
$asset='app/src/main/assets/novenas/240.json';$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fixture='app/src/test/resources/novena-body-hashes.json';$prov='app/src/main/assets/novenas/provenance/p4.json'
$id='novena-del-santo-manto-de-san-jose'
$oldHash='b9b5eef0ae67f64d17d305859fa101dfec26f7162da7992f0a9ee135deDD41d2'.ToLowerInvariant()
$old=ReadText $asset;$m=ReadText $matrix;$f=ReadText $fixture;$p=ReadText $prov
$candidate=ReadText '../audit-staging/lot43-coordinator-1db6bef5/240-candidate.json'
if((Sha $old) -cne $oldHash -or (Sha $m) -cne '11ff8adc99d24bbb0c04aa8852bb298ddc3f58f6dcbbe05e29435215a6e0e88f' -or (Sha $candidate) -cne '56331bfff9cde9f16e900a24ae0257f566c21ebc0c78a02d6b2673966bb05303'){throw 'Input hashes'}
$source='https://divinemercyforamerica.org/wp-content/uploads/holy-cloak-novena-c.pdf'
$witness='https://archive.org/details/various-catholic-prayers'
$other='https://sttimothyto.archtoronto.org/siteassets/media/files/novena-prayers-of-the-holy-cloak-st.-joesph.pdf'
$origin=L 'Autor y fecha originales desconocidos. Sección IV y súplicas de los siete dolores y gozos restituidas según testigos modernos de la misma tradición, en la forma plural local. Las líneas nuevas en ES/PT son traducciones propias.' 'Original author and date unknown. Section IV and the petitions of the seven sorrows and joys restored from modern witnesses of the same tradition, retaining the local plural form. The new ES/PT lines are our own translations.' 'Autor e data originais desconhecidos. Seção IV e súplicas das sete dores e alegrias restituídas segundo testemunhos modernos da mesma tradição, mantendo a forma plural local. As novas linhas em ES/PT são traduções próprias.'
$note=L 'Se conservan las treinta jornadas y sus rúbricas. Restituimos la apertura de la sección IV y las dos súplicas por los siete dolores y gozos según Various Catholic Prayers, pp. 410–411, corroboradas por los folletos Divine Mercy for America (pp. 3 y 6) y St Timothy (p. 3). El primer folleto permite imprimir, copiar y compartir; ello no acredita una autorización individual de traducción ni la edición original. Las líneas nuevas ES/PT son traducciones propias de la forma plural. Los propósitos del devoto no son votos obligatorios ni garantizan resultados.' 'The thirty days and their rubrics are preserved. The opening of section IV and the two petitions for the seven sorrows and joys are restored according to Various Catholic Prayers, pp. 410–411, corroborated by the Divine Mercy for America (pp. 3 and 6) and St Timothy (p. 3) leaflets. The former permits printing, copying and sharing; this does not establish individual translation permission or the original edition. The new ES/PT lines are our own translations of the plural form. Devotional resolutions are not obligatory vows or guarantees of outcomes.' 'Conservam-se os trinta dias e suas rubricas. Restituímos a abertura da seção IV e as duas súplicas pelas sete dores e alegrias segundo Various Catholic Prayers, pp. 410–411, corroboradas pelos folhetos Divine Mercy for America (pp. 3 e 6) e St Timothy (p. 3). O primeiro permite imprimir, copiar e compartilhar; isso não comprova autorização individual de tradução nem a edição original. As novas linhas ES/PT são traduções próprias da forma plural. Os propósitos devocionais não são votos obrigatórios nem garantias de resultados.'
$a=$old|ConvertFrom-Json;$b=$candidate|ConvertFrom-Json;$out=$old|ConvertFrom-Json
if($a.days.Count -ne 30 -or $b.days.Count -ne 30){throw 'Days'}
$evidence=@()
foreach($i in 0..29){
 $x=$a.days[$i];$y=$b.days[$i];$d=$out.days[$i]
 if($x.dayNumber -ne ($i+1) -or $y.dayNumber -ne ($i+1)){throw 'Day sequence'}
 foreach($l in 'es','en','pt'){
  $before=$x.prayer.$l -split '\n\n';$after=$y.prayer.$l -split '\n\n'
  if($before.Count -ne 143 -or $after.Count -ne 145 -or $x.prayer.$l -cne $x.meditation.$l -or $y.prayer.$l -cne $y.meditation.$l){throw 'Body shape'}
  if($x.prayer.$l -cne ((@($after[0..33])+@($after[35..36])+@($after[38..144])) -join "`n`n")){throw 'Not exact insertion'}
  if($y.prayer.$l -cne $b.days[0].prayer.$l -or !$after[34].StartsWith('IV. ')){throw 'Not common form'}
  $r= switch($l){'es'{'Gloria al Padre (3 veces).'};'en'{'Glory Be x3'};'pt'{'Glória ao Pai (3 vezes)'}}
  if(@($before|Where-Object {$_ -ceq $r}).Count -ne 7 -or @($after|Where-Object {$_ -ceq $r}).Count -ne 7){throw 'Glory rubric'}
  $d.prayer.$l=$y.prayer.$l;$d.meditation.$l=$y.meditation.$l
  $evidence+=[pscustomobject][ordered]@{day=$i+1;lang=$l;old_body_sha256=Sha $x.prayer.$l;body_sha256=Sha $y.prayer.$l;insertions='34;37';later_glory_rubrics=7}
 }
 $rev=(Json $y)|ConvertFrom-Json;$rev.prayer=$x.prayer;$rev.meditation=$x.meditation
 if((Json $rev) -cne (Json $x)){throw 'Candidate metadata changed'}
 if($i -eq 0){$d.editorialNote=$note;$d.editorialSourceUrl=$source}
 $rev=(Json $d)|ConvertFrom-Json;$rev.prayer=$x.prayer;$rev.meditation=$x.meditation
 if($i -eq 0){$rev.editorialNote=$x.editorialNote;$rev.editorialSourceUrl=$x.editorialSourceUrl}
 if((Json $rev) -cne (Json $x)){throw 'Unexpected day metadata'}
}
$body=(Json $out)+"`n";$hash=Sha $body
$obj=[regex]::Match($p,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$obj.Success){throw 'Provenance missing'}
$o=$obj.Value|ConvertFrom-Json;$o.origin=$origin;$o.sources=@($o.sources)+@($witness,$source,$other)
$p2=Once $p $obj.Value ((($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_}) -join "`n")
if((Json @(($p|ConvertFrom-Json)|Where-Object id -ne $id)) -cne (Json @(($p2|ConvertFrom-Json)|Where-Object id -ne $id))){throw 'Other provenance changed'}
$rows=@($m|ConvertFrom-Csv);$m2=$m
foreach($r0 in @($rows|Where-Object archivo -eq '240.json')){
 $r=(Json $r0)|ConvertFrom-Json;$l=$r.idioma
 if($r.sha256_candidato -cne $oldHash -or $r.estado_trabajo -ne 'omision_documentada_pendiente_fuente_reutilizable'){throw 'Matrix state'}
 $r.estado_trabajo='omision_restaurada_local_pendiente_revision';$r.sha256_candidato=$hash;$r.origen_registrado=$origin.$l;$r.fuentes_registradas=$o.sources -join ' ; '
 $r.accion_siguiente+=' | Lote 43: 1db6bef5, seccion IV y suplicas de siete dolores/gozos restituidas. Permiso publico de compartir en folleto; autorizacion individual de traduccion y revision integral pendientes.'
 $match=[regex]::Match($m,'(?m)^"240\.json","'+[regex]::Escape($id)+'","'+$l+'",[^\r\n]*')
 if(!$match.Success){throw 'Missing matrix row'}
 $m2=Once $m2 $match.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv)
if($r2.Count -ne 792 -or @($r2|Where-Object {$_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado'}).Count){throw 'Matrix invariant'}
if((Json @($r2|Where-Object archivo -ne '240.json')) -cne (Json @($rows|Where-Object archivo -ne '240.json'))){throw 'Other matrix rows'}
$f2=Once $f $oldHash $hash
$q=Import-Csv 'docs/tasks/novena-source-evidence/lot41-2026-12-11/acciones-33.csv' -Encoding UTF8
$left=@($q|Where-Object archivo -ne '240.json')
if($q.Count -ne 33 -or $left.Count -ne 30){throw 'Queue count'}
foreach($r in $left){$x=@($r2|Where-Object {$_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma});if($x.Count -ne 1 -or $x[0].sha256_candidato -ne $r.sha256 -or $x[0].estado_trabajo -ne $r.estado){throw 'Queue stale'}}
$qout=($left|ConvertTo-Csv -NoTypeInformation) -join "`n";$qout+="`n"
$writes=@{};$writes[$asset]=$body;$writes[$matrix]=$m2;$writes[$fixture]=$f2;$writes[$prov]=$p2
$writes["$dir/acciones-30.csv"]=$qout
$writes["$dir/body-evidence-240.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n"
Write-Host "240 SHA=$hash; matrix SHA=$(Sha $m2); queue SHA=$(Sha $qout); $($evidence.Count) day-language pairs"
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $k),$writes[$k],$utf8)}}
