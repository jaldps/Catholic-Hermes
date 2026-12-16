param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Json($o){$o|ConvertTo-Json -Depth 20 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'Nonunique replacement'};$s.Replace($a,$b)}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
$asset='app/src/main/assets/novenas/030.json';$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fixture='app/src/test/resources/novena-body-hashes.json';$prov='app/src/main/assets/novenas/provenance/p1.json';$id='novena-a-nuestra-senora-de-la-buena-salud'
$oldHash='39aaa23a7de2439e2f877b3cf52e2f814abb26b373fc4daa9948fc208e385e01'
$old=ReadText $asset;$m=ReadText $matrix;$f=ReadText $fixture;$p=ReadText $prov
if((Sha $old) -ne $oldHash -or (Sha $m) -ne '785c2ed908819afee2d45ec837be927257ca07ee09886cd5cd9df1a2ed7ddd8f'){throw 'Input hash'}
$source='https://upload.wikimedia.org/wikipedia/commons/c/c8/The_Daily_Companion_of_the_sisters_of_mercy_of_St._Joseph%27s_convent%2C_Brighton_%28IA_TheDailyCompanion%29.pdf#page=82'
$smc='https://saintmichaelusa.org/wp-content/uploads/2025/02/NOVENAS-FOR-THE-SICK-4p-A4-WEB-SMC-R1R-20250205.pdf#page=2'
$passage='Relying on the infinite mercies of your Divine Son, trusting in his promise that those who ask should receive, and filled with confidence in your powerful prayers, I most humbly entreat you to intercede for me.'
$context=L 'La intercesión se pide conforme a la voluntad de Dios; la confianza no garantiza una curación ni sustituye la atención médica.' 'Intercession is sought according to the will of God; trust does not guarantee healing or replace medical care.' 'A intercessão é pedida conforme a vontade de Deus; a confiança não garante a cura nem substitui o cuidado médico.'
$detail=L 'La oración común tiene un antecedente en The Daily Companion (1862, p. 77). Se recupera el pasaje omitido en inglés con una adaptación propia de ese impreso, corroborada por el folleto de Saint Michael Center de 2025 (p. 2). No se incorporan las nueve Avemarías de la variante histórica.' 'The common prayer has a historical witness in The Daily Companion (1862, p. 77). The missing English petition is restored in our own modernized rendering of that edition, corroborated by the Saint Michael Center leaflet (2025, p. 2). The nine Hail Marys of the historical variant are not imported.' 'A oração comum tem um testemunho histórico em The Daily Companion (1862, p. 77). O trecho omitido em inglês foi restituído com uma adaptação própria dessa edição, corroborada pelo folheto do Saint Michael Center de 2025 (p. 2). Não se acrescentam as nove Ave-Marias da variante histórica.'
$a=$old|ConvertFrom-Json;$out=$old|ConvertFrom-Json
if($a.days.Count -ne 9){throw 'Days'}
for($i=0;$i -lt 9;$i++){
 $d=$out.days[$i];$x=$a.days[$i]
 if($x.dayNumber -ne ($i+1)){throw 'Day sequence'}
 foreach($l in 'es','en','pt'){
  if($x.prayer.$l -cne $x.meditation.$l -or $x.prayer.$l -cne $a.days[0].prayer.$l){throw 'Unexpected common body'}
 }
 $before=$x.prayer.en -split '\n\n'
 if($before.Count -ne 22 -or !$before[6].EndsWith('ineffable joy.') -or !$before[7].StartsWith('I beg you to obtain for me') -or ($before[17..19] -join '|') -cne 'Our Father|Hail Mary|Glory Be'){throw 'Unexpected insertion anchors'}
 $new=(@($before[0..6])+@($passage)+@($before[7..21])) -join "`n`n"
 if($new.Replace($passage+"`n`n",'') -cne $x.prayer.en){throw 'Reversal failed'}
 $d.prayer.en=$new;$d.meditation.en=$new
 $note=L $context.es $context.en $context.pt
 if($i -eq 0){foreach($l in 'es','en','pt'){$note.$l=$detail.$l+' '+$context.$l}}
 if($i -eq 0){$d.editorialNote=$note;$d.editorialNoteBeforePrayer=$true;$d.editorialSourceUrl=$source}
 else{$d|Add-Member -NotePropertyName editorialNote -NotePropertyValue $note;$d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true}
 $rev=(Json $d)|ConvertFrom-Json;$rev.prayer.en=$x.prayer.en;$rev.meditation.en=$x.meditation.en
 if($i -eq 0){$rev.editorialNote=$x.editorialNote;$rev.editorialSourceUrl=$x.editorialSourceUrl;$rev.editorialNoteBeforePrayer=$x.editorialNoteBeforePrayer}
 else{$rev.PSObject.Properties.Remove('editorialNote');$rev.PSObject.Properties.Remove('editorialNoteBeforePrayer')}
 if((Json $rev) -cne (Json $x)){throw 'Unexpected day metadata'}
}
$body=((($out|ConvertTo-Json -Depth 20) -replace '\r\n',"`n").TrimEnd()+"`n");$hash=Sha $body
$obj=[regex]::Match($p,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$obj.Success){throw 'Provenance missing'}
$o=$obj.Value|ConvertFrom-Json
foreach($l in 'es','en','pt'){$o.origin.$l+=' '+$detail.$l}
$o.sources=@($o.sources)+@($source,$smc)
$newProv=(($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_}) -join "`n"
$p2=Once $p $obj.Value $newProv
if((Json @(($p|ConvertFrom-Json)|Where-Object id -ne $id)) -cne (Json @(($p2|ConvertFrom-Json)|Where-Object id -ne $id))){throw 'Other provenance changed'}
$rows=@($m|ConvertFrom-Csv);$m2=$m
foreach($r0 in @($rows|Where-Object archivo -eq '030.json')){
 $r=(Json $r0)|ConvertFrom-Json;$l=$r.idioma
 if($r.sha256_candidato -ne $oldHash){throw 'Matrix hash'}
 if($l -eq 'en'){if($r.estado_trabajo -ne 'omision_documentada_pendiente_fuente_reutilizable'){throw 'State'};$r.estado_trabajo='omision_restaurada_local_pendiente_revision'}
 $r.sha256_candidato=$hash;$r.origen_registrado=$o.origin.$l;$r.fuentes_registradas=$o.sources -join ' ; '
 $r.accion_siguiente+=' | Lote 39: antecedente 1862 p.77 y corroboracion SMC 2025 p.2; solo pasaje EN restituido, ES/PT preservados. Revision integral y permisos individuales pendientes.'
 $match=[regex]::Match($m,'(?m)^"030\.json","'+[regex]::Escape($id)+'","'+$l+'",[^\r\n]*')
 if(!$match.Success){throw 'Missing matrix row'}
 $m2=Once $m2 $match.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv)
if($r2.Count -ne 792 -or @($r2|Where-Object {$_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado'}).Count){throw 'Matrix invariant'}
if((Json @($r2|Where-Object archivo -ne '030.json')) -cne (Json @($rows|Where-Object archivo -ne '030.json'))){throw 'Other matrix rows'}
$f2=Once $f $oldHash $hash
$q=Import-Csv 'docs/tasks/novena-source-evidence/lot37-2026-12-11/acciones-37.csv' -Encoding UTF8
$left=@($q|Where-Object {!($_.archivo -eq '030.json' -and $_.idioma -eq 'en')})
if($q.Count -ne 37 -or $left.Count -ne 36){throw 'Queue count'}
foreach($r in $left){$x=@($r2|Where-Object {$_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma});if($x.Count -ne 1 -or $x[0].sha256_candidato -ne $r.sha256 -or $x[0].estado_trabajo -ne $r.estado){throw 'Queue stale'}}
$qout=($left|ConvertTo-Csv -NoTypeInformation) -join "`n";$qout+="`n"
$rq=Import-Csv 'docs/tasks/novena-source-evidence/lot38-2026-12-11/ritual-queue-residual.csv' -Encoding UTF8
$rl=@($rq|Where-Object file -ne '030.json')
if($rq.Count -ne 115 -or $rl.Count -ne 112){throw 'Ritual queue'}
$rout=($rl|ConvertTo-Csv -NoTypeInformation) -join "`n";$rout+="`n"
$writes=@{};$writes[$asset]=$body;$writes[$matrix]=$m2;$writes[$fixture]=$f2;$writes[$prov]=$p2
$dir='docs/tasks/novena-source-evidence/lot39-2026-12-11';$writes["$dir/acciones-36.csv"]=$qout;$writes["$dir/ritual-queue-residual.csv"]=$rout
Write-Host "030 SHA=$hash; matrix SHA=$(Sha $m2); queue SHA=$(Sha $qout); ritual SHA=$(Sha $rout)"
foreach($l in 'es','en','pt'){Write-Host "$l prayerSHA=$(Sha $out.days[0].prayer.$l)"}
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $k),$writes[$k],$utf8)}}
