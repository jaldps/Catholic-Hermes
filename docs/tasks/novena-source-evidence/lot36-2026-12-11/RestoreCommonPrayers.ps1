param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Json($o){$o|ConvertTo-Json -Depth 20 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'Nonunique replacement'};$s.Replace($a,$b)}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
$dir='../audit-staging/lot36-coordinator-2588fdaf'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fixture='app/src/test/resources/novena-body-hashes.json';$prov='app/src/main/assets/novenas/provenance/p2.json'
$m=ReadText $matrix;$m2=$m;$rows=@($m|ConvertFrom-Csv);$f=ReadText $fixture;$f2=$f;$p=ReadText $prov;$p2=$p;$writes=@{}
if((Sha $m) -ne '3c272fab63858c79af562a4ae7453dabca4d2e56ca75c6c72e2942d8b87cc93f'){throw 'Unexpected matrix'}
$cases=@(
 @{n='100';id='novena-a-san-juan-diego';old='d1939a8577e01a138c03826967ac639d419e316af7b54ca33ecaf4e1113c2792';candidate='c4134ace7e24737f1a156c63941f426ed8328f61edf87cde5c99cf2127f0970b';source='https://catholiccompany.com/prayer-to-st-juan-diego-our-lady-guadalupe-prayer-card-i20742';
 origin=(L 'Forma común de Intercede, con la súplica omitida restituida del folleto Saint Michael Center (2024, p. 1), atestiguada también en una tarjeta devocional anónima. Autor y fecha original desconocidos; ES/PT del pasaje restituido son traducciones propias.' 'Repeated Intercede form with the missing petition restored from the Saint Michael Center leaflet (2024, p. 1), also attested in an anonymous devotional prayer card. Original author and date unknown; the restored passage in Spanish and Portuguese is our own translation.' 'Forma comum da Intercede, com a súplica omitida restituída do folheto Saint Michael Center (2024, p. 1), também atestada em cartão devocional anônimo. Autor e data original desconhecidos; as versões ES/PT do trecho restituído são traduções próprias.');
 short=(L 'La intercesión de María y de san Juan Diego conduce a Cristo. No garantiza curación ni reemplaza la atención médica.' 'The intercession of Mary and Saint Juan Diego leads to Christ. It does not guarantee healing or replace medical care.' 'A intercessão de Maria e de São Juan Diego conduz a Cristo. Não garante cura nem substitui cuidados médicos.')},
 @{n='114';id='novena-a-san-martin-de-tours';old='0cb936fbb8b1197e7f7912852a5ec2a88a4adbd2c3aa3be61fb4f768299174eb';candidate='331bc425213e1696bc00895369d5d198f1c4d018b8f272069b5baae767d585b7';source='https://www.ewtn.com/es/oracion/oracion-a-san-martin-de-tours';
 origin=(L 'Forma común de Intercede, con un ciclo de tres oraciones y la súplica final restituida del folleto Saint Michael Center (2024, p. 1). Se conserva la redacción vigente y se declara la restitución; hay variantes de una oración española anónima atestiguada por EWTN. ES/PT de la súplica nueva son traducciones propias.' 'Repeated Intercede form with one cycle of three prayers and the final petition restored from the Saint Michael Center leaflet (2024, p. 1). The existing wording is retained and the restoration identified; EWTN attests a variant of an anonymous Spanish prayer. Spanish and Portuguese of the new petition are our own translations.' 'Forma comum da Intercede, com um ciclo de três orações e a súplica final restituída do folheto Saint Michael Center (2024, p. 1). Conserva-se a redação vigente e declara-se a restituição; a EWTN atesta variante de oração espanhola anônima. ES/PT da nova súplica são traduções próprias.');
 short=(L 'Pedimos sustento, trabajo y protección por intercesión del santo, sin garantía de prosperidad material. La caridad es una respuesta libre a Dios, no un intercambio por favores.' 'We ask for sustenance, work and protection through the saint’’s intercession, without a guarantee of material prosperity. Charity is a free response to God, not a bargain for favors.' 'Pedimos sustento, trabalho e proteção pela intercessão do santo, sem garantia de prosperidade material. A caridade é resposta livre a Deus, não troca por favores.')}
)
foreach($c in $cases){
 $n=$c.n;$id=$c.id;$asset="app/src/main/assets/novenas/$n.json";$cand="$dir/$n-candidate.json";$old=ReadText $asset;$cr=ReadText $cand
 if((Sha $old) -ne $c.old -or (Sha $cr) -ne $c.candidate){throw "Input hash $n"}
 $a=$old|ConvertFrom-Json;$b=$cr|ConvertFrom-Json;$out=$old|ConvertFrom-Json
 if($a.days.Count -ne 9 -or $b.days.Count -ne 9){throw 'Days'}
 foreach($i in 0..8){
  $d=$out.days[$i];$x=$a.days[$i];$y=$b.days[$i]
  if($x.dayNumber -ne ($i+1) -or $y.dayNumber -ne ($i+1)){throw 'Day sequence'}
  foreach($l in 'es','en','pt'){
   $before=$x.prayer.$l -split '\n\n';$after=$y.prayer.$l -split '\n\n'
   if($x.prayer.$l -cne $x.meditation.$l -or $y.prayer.$l -cne $y.meditation.$l){throw 'Prayer/meditation mismatch'}
   if($n -eq '100'){
    if($before.Count -ne 15 -or $after.Count -ne 16 -or ($before -join "`n`n") -cne ((@($after[0..5])+@($after[7..15])) -join "`n`n")){throw '100 not exact insertion'}
    $raw=$y.prayer.$l
   }else{
    if($before.Count -ne 18 -or $after.Count -ne 23){throw '114 paragraph count'}
    $business=@{es=' (negocio)';en=' (business)';pt=' (negócio)'}[$l]
    if(!$after[16].Contains($business)){throw 'Missing business gloss'}
    $reversed=(@($after[0..10])+@($after[15],$after[16].Replace($business,''),$after[17],$after[18])+@($after[20..22])) -join "`n`n"
    if($reversed -cne $x.prayer.$l){throw '114 original not preserved'}
    $raw=$y.prayer.$l
    # Documented grammar correction, not a new petition.
    if($l -eq 'en'){$raw=Once $raw 'all my loved ones and I from' 'all my loved ones and me from'}
   }
   $d.prayer.$l=$raw;$d.meditation.$l=$raw
   $d.editorialNote.$l=if($i -eq 0){$c.origin.$l+' '+$c.short.$l}else{$c.short.$l}
  }
  $d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
  $rev=(Json $d)|ConvertFrom-Json
  $rev.prayer=$x.prayer;$rev.meditation=$x.meditation;$rev.editorialNote=$x.editorialNote;$rev.PSObject.Properties.Remove('editorialNoteBeforePrayer')
  if((Json $rev) -cne (Json $x)){throw 'Other day metadata changed'}
 }
 $body=((($out|ConvertTo-Json -Depth 20) -replace '\r\n',"`n").TrimEnd()+"`n");$hash=Sha $body
 $obj=[regex]::Match($p,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
 if(!$obj.Success){throw 'Provenance missing'};$o=$obj.Value|ConvertFrom-Json;$o.origin=$c.origin;$o.sources=@($o.sources)+@($c.source)
 $newProv=(($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_}) -join "`n"
 $p2=Once $p2 $obj.Value $newProv
 foreach($r0 in @($rows|Where-Object archivo -eq "$n.json")){
  $r=(Json $r0)|ConvertFrom-Json;$l=$r.idioma
  if($r.sha256_candidato -ne $c.old -or $r.estado_trabajo -ne 'omision_documentada_pendiente_fuente_reutilizable'){throw 'Matrix state'}
  $match=[regex]::Match($m,'(?m)^"'+$n+'\.json","'+[regex]::Escape($id)+'","'+$l+'",[^\r\n]*')
  if(!$match.Success){throw 'Matrix row'}
  $r.estado_trabajo='omision_restaurada_local_pendiente_revision';$r.sha256_candidato=$hash;$r.origen_registrado=$o.origin.$l;$r.fuentes_registradas=$o.sources -join ' ; '
  $r.accion_siguiente+=' | Lote 36: restitución puntual según expediente del coordinador f9f508db, preservación comprobada; sin certificación integral ni permiso documental inspeccionado. Revisión independiente y validación final pendientes.'
  $m2=Once $m2 $match.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
 }
 $f2=Once $f2 $c.old $hash;$writes[$asset]=$body
 Write-Host "$n SHA=$hash; 27 pairs restored, original paragraphs recoverable exactly"
 foreach($l in 'es','en','pt'){Write-Host "$n $l prayerSHA=$(Sha $out.days[0].prayer.$l)"}
}
$r2=@($m2|ConvertFrom-Csv);if($r2.Count -ne 792 -or @($r2|Where-Object {$_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado'}).Count){throw 'Matrix invariant'}
if((Json @($r2|Where-Object archivo -notin '100.json','114.json')) -cne (Json @($rows|Where-Object archivo -notin '100.json','114.json'))){throw 'Other matrix rows'}
$a0=$p|ConvertFrom-Json;$a1=$p2|ConvertFrom-Json;$ids=@($cases|ForEach-Object id)
if((Json @($a0|Where-Object id -notin $ids)) -cne (Json @($a1|Where-Object id -notin $ids))){throw 'Other provenance changed'}
$writes[$matrix]=$m2;$writes[$fixture]=$f2;$writes[$prov]=$p2
$queue='docs/tasks/novena-source-evidence/lot30-2026-12-11/acciones-49.csv';$q=Import-Csv $queue -Encoding UTF8;$left=@($q|Where-Object archivo -notin '100.json','114.json')
if($q.Count -ne 49 -or $left.Count -ne 43){throw 'Queue count'}
foreach($r in $left){$x=@($r2|Where-Object {$_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma});if($x.Count -ne 1 -or $x[0].sha256_candidato -ne $r.sha256 -or $x[0].estado_trabajo -ne $r.estado){throw 'Queue stale'}}
$qout=($left|ConvertTo-Csv -NoTypeInformation) -join "`n";$qout+="`n";$writes['docs/tasks/novena-source-evidence/lot36-2026-12-11/acciones-43.csv']=$qout
Write-Host "Matrix SHA=$(Sha $m2); 29 omission rows +14 linked; six resolved in R2; queue SHA=$(Sha $qout)"
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $k),$writes[$k],$utf8)}}
