param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Json($o){$o|ConvertTo-Json -Depth 20 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw "Nonunique replacement: $a"};$s.Replace($a,$b)}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
$dir='docs/tasks/novena-source-evidence/lot41-2026-12-11'
$staging='../audit-staging/lot41-coordinator-8a418f97'
$asset='app/src/main/assets/novenas/200.json';$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fixture='app/src/test/resources/novena-body-hashes.json';$prov='app/src/main/assets/novenas/provenance/p4.json';$id='novena-a-santo-tomas-becket'
$table='app/src/main/java/com/example/ui/screens/NovenaReviewedClosingCycles.kt'
$oldHash='6eca178fed81df3651914c57605ce6383b2f8735fc9b7837817a73768da66537'
$old=ReadText $asset;$m=ReadText $matrix;$f=ReadText $fixture;$p=ReadText $prov;$code=ReadText $table
$candidate=ReadText "$staging/200-candidate.json"
if((Sha $old) -cne $oldHash -or (Sha $m) -cne 'a94979ee4747fe770f6bf76eab3b4faf027473b043c3029d6411e547fdcde6dd' -or (Sha $candidate) -cne 'c3ef4bf653f5ab02555428566c6ae079e35f707cb5ed33573940966f920200b3'){throw 'Input hashes'}
$source='https://saintmichaelusa.org/wp-content/uploads/2025/11/1229-St-Thomas-Becket-2p-LETTER-20251128.pdf'
$context=L 'La intercesión se pide conforme a la voluntad de Dios. La oración por la salud no garantiza curaciones ni sustituye la atención médica; la fidelidad a Cristo no exige buscar daño ni permanecer en peligro.' "Intercession is sought according to God’s will. Prayer for health does not guarantee healing or replace medical care; fidelity to Christ does not require seeking harm or remaining in danger." 'A intercessão é pedida conforme a vontade de Deus. A oração pela saúde não garante a cura nem substitui os cuidados médicos; a fidelidade a Cristo não exige buscar dano nem permanecer em perigo.'
$origin=L 'Oración devocional moderna atribuida por el folleto Saint Michael Center (2025, p. 1) a una religiosa clarisa de clausura no identificada; fecha original desconocida. Solo la súplica restituida en ES/PT es traducción propia, no oficial.' 'Modern devotional prayer attributed by the Saint Michael Center leaflet (2025, p. 1) to an unnamed cloistered Poor Clare nun; original date unknown. Only the restored petition in ES/PT is our own unofficial translation.' 'Oração devocional moderna atribuída pelo folheto Saint Michael Center (2025, p. 1) a uma religiosa clarissa de clausura não identificada; data original desconhecida. Apenas a súplica restituída em ES/PT é tradução própria, não oficial.'
$a=$old|ConvertFrom-Json;$b=$candidate|ConvertFrom-Json;$out=$old|ConvertFrom-Json
if($a.days.Count -ne 9 -or $b.days.Count -ne 9){throw 'Days'}
foreach($i in 0..8){
 $x=$a.days[$i];$y=$b.days[$i];$d=$out.days[$i]
 if($x.dayNumber -ne ($i+1) -or $y.dayNumber -ne ($i+1)){throw 'Day sequence'}
 foreach($l in 'es','en','pt'){
  $before=$x.prayer.$l -split '\n\n';$after=$y.prayer.$l -split '\n\n'
  if($before.Count -ne 15 -or $after.Count -ne 18 -or $x.prayer.$l -cne $x.meditation.$l -or $y.prayer.$l -cne $y.meditation.$l){throw 'Body shape'}
  if($x.prayer.$l -cne ((@($after[0..6])+@($after[10..17])) -join "`n`n")){throw 'Not exact insertion'}
  if($y.prayer.$l -cne $b.days[0].prayer.$l){throw 'Not common form'}
  $d.prayer.$l=$y.prayer.$l;$d.meditation.$l=$y.meditation.$l
 }
 $note=L $context.es $context.en $context.pt
 if($i -eq 0){
  foreach($l in 'es','en','pt'){$note.$l=$y.editorialNote.$l+' '+$context.$l}
  $d.editorialNote=$note;$d.editorialSourceUrl=$source
 }else{$d|Add-Member -NotePropertyName editorialNote -NotePropertyValue $note}
 $d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
 $rev=(Json $d)|ConvertFrom-Json;$rev.prayer=$x.prayer;$rev.meditation=$x.meditation
 foreach($k in 'editorialNote','editorialSourceUrl','editorialNoteBeforePrayer'){if($x.PSObject.Properties[$k]){$rev.$k=$x.$k}else{$rev.PSObject.Properties.Remove($k)}}
 if((Json $rev) -cne (Json $x)){throw 'Unexpected day metadata'}
}
$body=((($out|ConvertTo-Json -Depth 20) -replace '\r\n',"`n").TrimEnd()+"`n");$hash=Sha $body
$obj=[regex]::Match($p,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$obj.Success){throw 'Provenance missing'}
$o=$obj.Value|ConvertFrom-Json;$o.origin=$origin;$o.pastoralNote=$context;$o.sources=@($o.sources)+@($source)
$p2=Once $p $obj.Value ((($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_}) -join "`n")
if((Json @(($p|ConvertFrom-Json)|Where-Object id -ne $id)) -cne (Json @(($p2|ConvertFrom-Json)|Where-Object id -ne $id))){throw 'Other provenance changed'}
$rows=@($m|ConvertFrom-Csv);$m2=$m
foreach($r0 in @($rows|Where-Object archivo -eq '200.json')){
 $r=(Json $r0)|ConvertFrom-Json;$l=$r.idioma
 if($r.sha256_candidato -cne $oldHash -or $r.estado_trabajo -ne 'omision_documentada_pendiente_fuente_reutilizable'){throw 'Matrix state'}
 $r.estado_trabajo='omision_restaurada_local_pendiente_revision';$r.sha256_candidato=$hash;$r.origen_registrado=$origin.$l;$r.fuentes_registradas=$o.sources -join ' ; '
 $r.accion_siguiente+=' | Lote 41: 8a418f97, suplica por vivos y difuntos restituida; se aplica criterio de Jose sobre pie generico SMC. Revision integral y permiso individual pendientes.'
 $match=[regex]::Match($m,'(?m)^"200\.json","'+[regex]::Escape($id)+'","'+$l+'",[^\r\n]*')
 if(!$match.Success){throw 'Missing matrix row'}
 $m2=Once $m2 $match.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv)
if($r2.Count -ne 792 -or @($r2|Where-Object {$_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado'}).Count){throw 'Matrix invariant'}
if((Json @($r2|Where-Object archivo -ne '200.json')) -cne (Json @($rows|Where-Object archivo -ne '200.json'))){throw 'Other matrix rows'}
$f2=Once $f $oldHash $hash
$q=Import-Csv 'docs/tasks/novena-source-evidence/lot39-2026-12-11/acciones-36.csv' -Encoding UTF8
$left=@($q|Where-Object archivo -ne '200.json')
if($q.Count -ne 36 -or $left.Count -ne 33){throw 'Queue count'}
foreach($r in $left){$x=@($r2|Where-Object {$_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma});if($x.Count -ne 1 -or $x[0].sha256_candidato -ne $r.sha256 -or $x[0].estado_trabajo -ne $r.estado){throw 'Queue stale'}}
$qout=($left|ConvertTo-Csv -NoTypeInformation) -join "`n";$qout+="`n"
$evidence=@()
foreach($l in 'es','en','pt'){
 $h0=Sha $a.days[0].prayer.$l;$h1=Sha $out.days[0].prayer.$l
 $line='"'+$id+'|'+$l+'" to ReviewedClosingCycle(9, "'+$h0+'"),'
 $code=Once $code $line ('"'+$id+'|'+$l+'" to ReviewedClosingCycle(12, "'+$h1+'"),')
 $evidence+=[pscustomobject][ordered]@{file='200.json';id=$id;lang=$l;old_start=9;start=12;old_body_sha256=$h0;body_sha256=$h1;asset_sha256=$hash;days=9}
}
$c176=ReadText "$staging/176-candidate.json";$a176=ReadText 'app/src/main/assets/novenas/176.json'
if((Sha $c176) -cne 'c0258b9bf837d457e89b13565cfcae41bba4486a2fe6f563548cff78640daa4b' -or (Sha $a176) -cne 'ae15156e7c0dd996b755acdfb3fc9252e5c03b08c92ef951367978993b923a45'){throw '176 input hashes'}
$v=$c176|ConvertFrom-Json;$v0=$a176|ConvertFrom-Json
foreach($i in 0..8){
 foreach($l in 'es','en','pt'){
  $z=$v.days[$i].prayer.$l -split '\n\n'
  if($z.Count -ne 15 -or ((@($z[0..2])+@($z[4..14])) -join "`n`n") -cne $v0.days[$i].prayer.$l -or $v.days[$i].prayer.$l -cne $v.days[$i].meditation.$l){throw '176 variant mismatch'}
 }
}
$writes=@{};$writes[$asset]=$body;$writes[$matrix]=$m2;$writes[$fixture]=$f2;$writes[$prov]=$p2;$writes[$table]=$code
$writes["$dir/acciones-33.csv"]=$qout
$writes["$dir/reviewed-cycle-updates.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n"
$writes['docs/tasks/novena-restoration-r2-candidates/176-2015-variant-coordinator.json']=$c176
Write-Host "200 SHA=$hash; matrix SHA=$(Sha $m2); queue SHA=$(Sha $qout)"
$evidence|Format-Table -Wrap
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $k),$writes[$k],$utf8)}}
