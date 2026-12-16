param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Json($o){$o|ConvertTo-Json -Depth 20 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'Nonunique replacement'};$s.Replace($a,$b)}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
$dir='../audit-staging/lot37-coordinator-8c119250'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fixture='app/src/test/resources/novena-body-hashes.json'
$m=ReadText $matrix;$m2=$m;$rows=@($m|ConvertFrom-Csv);$f=ReadText $fixture;$f2=$f;$writes=@{}
if((Sha $m) -ne '22991b869e2fa057314ac801a087e5f80c7003913d4026b1461b4b89ede88461'){throw 'Unexpected matrix'}
$cases=@(
 @{n='071';id='novena-a-san-esteban';prov='p2.json';old='0c518628dd0ce36a3b4a26121c3c029277976541b058e3072bfcaa4f2d26e516';candidate='844633d09fa794531eadca6eb5eda99eb442f411f320c545161d97906cfcd979';source='https://saintmichaelusa.org/wp-content/uploads/2025/11/1226-St-Stephen-2p-LETTER-20251127.pdf';
 origin=(L 'Forma común de autor desconocido, con la súplica de perseverancia y vida eterna restituida según el folleto Saint Michael Center (2025, p. 1). ES/PT del pasaje nuevo son traducciones propias.' 'Repeated form of unknown authorship with the petition for perseverance and eternal life restored from the Saint Michael Center leaflet (2025, p. 1). Spanish and Portuguese of the restored passage are our own translations.' 'Forma comum de autoria desconhecida, com a súplica de perseverança e vida eterna restituída do folheto Saint Michael Center (2025, p. 1). ES/PT do trecho novo são traduções próprias.');
 short=(L 'La intercesión se pide conforme a la voluntad de Dios, sin garantía de obtener un favor. La salvación es don de su gracia, no premio automático; la fe no exige buscar daño ni aceptar violencia.' 'Intercession is sought according to God’’s will, without a guaranteed favor. Salvation is a gift of grace, not an automatic reward; faith does not require seeking harm or accepting violence.' 'A intercessão é pedida conforme a vontade de Deus, sem garantia de obter um favor. A salvação é dom da graça, não recompensa automática; a fé não exige buscar dano nem aceitar violência.')},
 @{n='135';id='novena-a-san-vicente-ferrer';prov='p3.json';old='493a1f315c561120fa1115045f0b144b43b000bfa657828f3cdc60e5acaabcdb';candidate='8a93a23a8368cce4b3139619795ebe1debe401c239303b482806827544ad6c12';source='https://saintmichaelusa.org/wp-content/uploads/2021/04/0405-St.-Vincent-Ferrer-2p-LETTER-R1R-20260107.pdf';
 origin=(L 'Forma común de autor desconocido, con súplica de intercesión, invocación y un Padrenuestro, Avemaría y Gloria restituidos del folleto Saint Michael Center (2026, p. 1). ES/PT de la súplica son traducciones propias. La Raccolta de 1910, n. 364, contiene otra oración y no se mezcla.' 'Repeated form of unknown authorship with the petition, invocation and one Our Father, Hail Mary and Glory Be restored from the Saint Michael Center leaflet (2026, p. 1). Spanish and Portuguese of the petition are our own translations. The 1910 Raccolta, no. 364, contains a distinct prayer and is not merged.' 'Forma comum de autoria desconhecida, com súplica, invocação e um Pai-Nosso, Ave-Maria e Glória restituídos do folheto Saint Michael Center (2026, p. 1). ES/PT da súplica são traduções próprias. A Raccolta de 1910, n. 364, contém outra oração e não se mistura.');
 short=(L 'La paciencia ante las pruebas no obliga a permanecer en peligro ni a rechazar ayuda. La intercesión no garantiza curación o favores; la salvación es don de Dios.' 'Patience amid trials does not require remaining in danger or refusing help. Intercession does not guarantee healing or favors; salvation is God’’s gift.' 'A paciência nas provações não exige permanecer em perigo nem rejeitar ajuda. A intercessão não garante cura ou favores; a salvação é dom de Deus.')}
)
$added=L @('San Vicente Ferrer, ruega por nosotros.','Padre nuestro.','Dios te salve, María.','Gloria al Padre.') @('St. Vincent Ferrer, pray for us.','Our Father','Hail Mary','Glory Be') @('São Vicente Ferrer, rogai por nós.','Pai-Nosso.','Ave-Maria.','Glória ao Pai.')
foreach($c in $cases){
 $n=$c.n;$id=$c.id;$asset="app/src/main/assets/novenas/$n.json";$old=ReadText $asset;$cr=ReadText "$dir/$n-candidate.json"
 if((Sha $old) -ne $c.old -or (Sha $cr) -ne $c.candidate){throw "Input hash $n"}
 $a=$old|ConvertFrom-Json;$b=$cr|ConvertFrom-Json;$out=$old|ConvertFrom-Json
 if($a.days.Count -ne 9 -or $b.days.Count -ne 9){throw 'Days'}
 foreach($i in 0..8){
  $d=$out.days[$i];$x=$a.days[$i];$y=$b.days[$i]
  if($x.dayNumber -ne ($i+1) -or $y.dayNumber -ne ($i+1)){throw 'Day sequence'}
  foreach($l in 'es','en','pt'){
   $before=$x.prayer.$l -split '\n\n';$after=$y.prayer.$l -split '\n\n'
   if($x.prayer.$l -cne $x.meditation.$l -or $y.prayer.$l -cne $y.meditation.$l){throw 'Prayer/meditation mismatch'}
   if($n -eq '071'){
    if($before.Count -ne 14 -or $after.Count -ne 15 -or $x.prayer.$l -cne ((@($after[0..4])+@($after[6..14])) -join "`n`n")){throw '071 not exact insertion'}
    $raw=$y.prayer.$l
   }else{
    if($before.Count -ne 11 -or $after.Count -ne 11 -or !$after[5].StartsWith($before[5]+' ') -or ($after[5].Length -le $before[5].Length)){throw '135 insertion'}
    $reverse=@($after);$reverse[5]=$before[5];if(($reverse -join "`n`n") -cne $x.prayer.$l){throw '135 original changed'}
    $raw=(@($after[0..8])+@($added.$l)+@($after[9..10])) -join "`n`n"
   }
   $d.prayer.$l=$raw;$d.meditation.$l=$raw;$d.editorialNote.$l=if($i -eq 0){$c.origin.$l+' '+$c.short.$l}else{$c.short.$l}
  }
  if($i -eq 0){$d.editorialSourceUrl=$c.source}
  $d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
  $rev=(Json $d)|ConvertFrom-Json;$rev.prayer=$x.prayer;$rev.meditation=$x.meditation;$rev.editorialNote=$x.editorialNote;if($i -eq 0){$rev.editorialSourceUrl=$x.editorialSourceUrl};$rev.PSObject.Properties.Remove('editorialNoteBeforePrayer')
  if((Json $rev) -cne (Json $x)){throw 'Other day metadata changed'}
 }
 $body=((($out|ConvertTo-Json -Depth 20) -replace '\r\n',"`n").TrimEnd()+"`n");$hash=Sha $body
 $prov="app/src/main/assets/novenas/provenance/$($c.prov)";$p=ReadText $prov
 $obj=[regex]::Match($p,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
 if(!$obj.Success){throw 'Provenance missing'};$o=$obj.Value|ConvertFrom-Json;$o.origin=$c.origin;$o.sources=@($o.sources)+@($c.source)
 $newProv=(($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_}) -join "`n";$p2=Once $p $obj.Value $newProv
 if((Json @(($p|ConvertFrom-Json)|Where-Object id -ne $id)) -cne (Json @(($p2|ConvertFrom-Json)|Where-Object id -ne $id))){throw 'Other provenance changed'}
 $writes[$prov]=$p2
 foreach($r0 in @($rows|Where-Object archivo -eq "$n.json")){
  $r=(Json $r0)|ConvertFrom-Json;$l=$r.idioma
  if($r.sha256_candidato -ne $c.old -or $r.estado_trabajo -ne 'omision_documentada_pendiente_fuente_reutilizable'){throw 'Matrix state'}
  $match=[regex]::Match($m,'(?m)^"'+$n+'\.json","'+[regex]::Escape($id)+'","'+$l+'",[^\r\n]*');if(!$match.Success){throw 'Matrix row'}
  $r.estado_trabajo='omision_restaurada_local_pendiente_revision';$r.sha256_candidato=$hash;$r.origen_registrado=$o.origin.$l;$r.fuentes_registradas=$o.sources -join ' ; '
  $r.accion_siguiente+=' | Lote 37: restitución conforme a decisión de Jose registrada en 8c119250; cotejo y preservación documentados. Permiso individual no inspeccionado, revisión integral pendiente.'
  $m2=Once $m2 $match.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
 }
 $f2=Once $f2 $c.old $hash;$writes[$asset]=$body
 Write-Host "$n SHA=$hash; 27 pairs restored, original recoverable exactly"
 foreach($l in 'es','en','pt'){Write-Host "$n $l prayerSHA=$(Sha $out.days[0].prayer.$l)"}
}
$r2=@($m2|ConvertFrom-Csv);if($r2.Count -ne 792 -or @($r2|Where-Object {$_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado'}).Count){throw 'Matrix invariant'}
if((Json @($r2|Where-Object archivo -notin '071.json','135.json')) -cne (Json @($rows|Where-Object archivo -notin '071.json','135.json'))){throw 'Other matrix rows'}
$writes[$matrix]=$m2;$writes[$fixture]=$f2
$q=Import-Csv 'docs/tasks/novena-source-evidence/lot36-2026-12-11/acciones-43.csv' -Encoding UTF8;$left=@($q|Where-Object archivo -notin '071.json','135.json')
if($q.Count -ne 43 -or $left.Count -ne 37){throw 'Queue count'}
foreach($r in $left){$x=@($r2|Where-Object {$_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma});if($x.Count -ne 1 -or $x[0].sha256_candidato -ne $r.sha256 -or $x[0].estado_trabajo -ne $r.estado){throw 'Queue stale'}}
$qout=($left|ConvertTo-Csv -NoTypeInformation) -join "`n";$qout+="`n";$writes['docs/tasks/novena-source-evidence/lot37-2026-12-11/acciones-37.csv']=$qout
$c161=ReadText "$dir/161-candidate.json";if((Sha $c161) -ne '6e0b087261667cb6f1ce321323c9ba334c5494f156b5aa3ac1ea773412996451'){throw '161 source changed'}
$a161=(ReadText 'app/src/main/assets/novenas/161.json')|ConvertFrom-Json;$b161=$c161|ConvertFrom-Json
foreach($i in 0..8){foreach($l in 'es','en','pt'){$parts=$b161.days[$i].prayer.$l -split '\n\n';if(((@($parts[0..2])+@($parts[4..($parts.Count-1)])) -join "`n`n") -cne $a161.days[$i].prayer.$l -or $b161.days[$i].prayer.$l -cne $b161.days[$i].meditation.$l){throw '161 original changed'}}}
$dest='docs/tasks/novena-restoration-r2-candidates/161-french-petition-coordinator.json';if(Test-Path $dest){throw '161 candidate exists'};$writes[$dest]=$c161
Write-Host "Matrix SHA=$(Sha $m2); 23 omission rows +14 linked; queue SHA=$(Sha $qout); 161 candidate preserved, inactive"
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $k),$writes[$k],$utf8)}}
