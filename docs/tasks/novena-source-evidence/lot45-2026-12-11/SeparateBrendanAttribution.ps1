param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Json($o){$o|ConvertTo-Json -Depth 20 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw "Nonunique replacement: $a"};$s.Replace($a,$b)}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot45-2026-12-11'
$asset='app/src/main/assets/novenas/060.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fixture='app/src/test/resources/novena-body-hashes.json'
$prov='app/src/main/assets/novenas/provenance/p1.json'
$id='novena-a-san-brandan'
$oldHash='79e72986d761fa211391db3e231c4d7cdeb48556b2c2b7d76d4e42e983e9065c'
$old=ReadText $asset;$m=ReadText $matrix;$f=ReadText $fixture;$p=ReadText $prov
if((Sha $old) -cne $oldHash -or (Sha $m) -cne '35376b485d2135932fb24438375b8d8205a67a2ce5c2b70761c196eb6a50c322'){throw 'Input hashes'}
$attribution=L "Tomado de St Anthony’s Treasury, 1916" "from St Anthony’s Treasury, 1916" "Do St Anthony’s Treasury, 1916"
$oldHashes=L '0ebff3d7cfd1ba608720daac6ae198a96a247ac7ac62fe5ef263646e9b52bae7' '671eca00d2cd8395ecd728ac19928a5204b5452886f62428bd561a31007c23e3' 'b8dc66850903f8504c6088d429d37f1d0818524328b6cf1ac04bd3caad19752e'
$newHashes=L '1432cd38bc6907bcac835d657e7168b592adb7f11ff2298f2280acd24ceccc6a' '64e110766ea99cc4a1742f78ccc0894f49914bd43a961a003096ff6f74579c50' '02d22ca0623cff00aa62521d5ee9dec88801b1b2f32d51b22e0e009bb277e8e7'
$labels=@{es=@('Padre nuestro.','Dios te salve, María.','Gloria al Padre.');en=@('Our Father','Hail Mary','Glory Be');pt=@('Pai-Nosso.','Ave-Maria.','Glória ao Pai.')}
$origin=L "El testigo digital atribuye esta oración de autor desconocido a St Anthony’s Treasury (1916); no se ha localizado ni cotejado el impreso original. La atribución literal se conserva en la nota diaria, no como oración." "The digital witness attributes this prayer of unknown authorship to St Anthony’s Treasury (1916); the original printed edition has not been located or collated. The literal attribution is retained in the daily note, not as a prayer." "O testemunho digital atribui esta oração de autor desconhecido a St Anthony’s Treasury (1916); o impresso original não foi localizado nem cotejado. A atribuição literal é conservada na nota diária, não como oração."
$pastoral=L "El lenguaje ascético de renuncia y lucha contra las malas inclinaciones se refiere a la conversión y al crecimiento en la caridad, no a hacerse daño, despreciar la propia dignidad, tolerar abusos ni rechazar atención médica o psicológica. Pedimos la intercesión del santo ante Dios; la perseverancia es un don, no una garantía automática." "The ascetic language of self-denial and struggle against wrongful inclinations refers to conversion and growth in charity, not to self-harm, contempt for one's dignity, enduring abuse or refusing medical or psychological care. We seek the saint’s intercession before God; perseverance is a gift, not an automatic guarantee." "A linguagem ascética da renúncia e da luta contra as más inclinações refere-se à conversão e ao crescimento na caridade, não a ferir-se, desprezar a própria dignidade, tolerar abusos ou recusar cuidados médicos ou psicológicos. Pedimos a intercessão do santo junto de Deus; a perseverança é um dom, não uma garantia automática."
$a=$old|ConvertFrom-Json;$out=$old|ConvertFrom-Json
if($a.days.Count -ne 9){throw 'Days'}
$evidence=@()
foreach($i in 0..8){
 $x=$a.days[$i];$d=$out.days[$i]
 if($x.dayNumber -ne ($i+1) -or $x.PSObject.Properties.Name -contains 'editorialNote'){throw 'Day metadata'}
 $note=L '' '' ''
 foreach($l in 'es','en','pt'){
  $before=@($x.prayer.$l -split '\n\n')
  if($before.Count -ne 17 -or $x.prayer.$l -cne $x.meditation.$l -or (Sha $x.prayer.$l) -cne $oldHashes.$l -or $before[10] -cne $attribution.$l){throw "Unreviewed body $i/$l"}
  if((Json @($before[11..13])) -cne (Json @($labels[$l]))){throw 'Rubric labels'}
  $after=(@($before[0..9])+@($before[11..16]))
  $body=$after -join ($nl+$nl)
  if((Sha $body) -cne $newHashes.$l -or ((@($after[0..9])+@($attribution.$l)+@($after[10..15])) -join ($nl+$nl)) -cne $x.prayer.$l){throw 'Reversal'}
  $d.prayer.$l=$body;$d.meditation.$l=$body
  $note.$l=$attribution.$l+". "+$origin.$l+" "+$pastoral.$l
  $evidence += [pscustomobject][ordered]@{file='060.json';id=$id;lang=$l;day=$i+1;old_start=11;start=10;old_body_sha256=$oldHashes.$l;body_sha256=$newHashes.$l;attribution=$attribution.$l}
 }
 $d|Add-Member -NotePropertyName editorialNote -NotePropertyValue $note
 $d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
 $rev=(Json $d)|ConvertFrom-Json
 $rev.prayer=$x.prayer;$rev.meditation=$x.meditation
 $rev.PSObject.Properties.Remove('editorialNote');$rev.PSObject.Properties.Remove('editorialNoteBeforePrayer')
 if((Json $rev) -cne (Json $x)){throw 'Unexpected metadata change'}
}
$body=(Json $out)+$nl;$hash=Sha $body
$obj=[regex]::Match($p,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$obj.Success){throw 'Provenance missing'}
$o=$obj.Value|ConvertFrom-Json
$previous=$o.origin
foreach($l in 'es','en','pt'){$o.origin.$l=$previous.$l+" "+$origin.$l}
$p2=Once $p $obj.Value ((($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_}) -join $nl)
if((Json @(($p|ConvertFrom-Json)|Where-Object id -ne $id)) -cne (Json @(($p2|ConvertFrom-Json)|Where-Object id -ne $id))){throw 'Other provenance changed'}
$rows=@($m|ConvertFrom-Csv);$m2=$m
foreach($r0 in @($rows|Where-Object archivo -eq '060.json')){
 $r=(Json $r0)|ConvertFrom-Json;$l=$r.idioma
 if($r.sha256_candidato -cne $oldHash -or $r.estado_trabajo -ne 'cotejo_exacto_testigo_moderno_pendiente_derechos'){throw 'Matrix state'}
 $r.sha256_candidato=$hash;$r.origen_registrado=$o.origin.$l
 $r.accion_siguiente+=' | Lote 45: atribucion literal trasladada del cuerpo a nota previa; oracion restante reversible sin cambios, contexto ascetico; fuente original y derechos siguen pendientes.'
 $match=[regex]::Match($m,'(?m)^"060\.json","'+[regex]::Escape($id)+'","'+$l+'",[^\r\n]*')
 if(!$match.Success){throw 'Missing matrix row'}
 $m2=Once $m2 $match.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv)
if($r2.Count -ne 792 -or @($r2|Where-Object {$_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado'}).Count){throw 'Matrix invariant'}
if((Json @($r2|Where-Object archivo -ne '060.json')) -cne (Json @($rows|Where-Object archivo -ne '060.json'))){throw 'Other matrix rows'}
$f2=Once $f $oldHash $hash
foreach($r in $evidence){$r|Add-Member -NotePropertyName asset_sha256 -NotePropertyValue $hash}
$csv=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
Write-Host "060 SHA=$hash; matrix SHA=$(Sha $m2); evidence SHA=$(Sha $csv); $($evidence.Count) day-language pairs"
if($Apply){
 $writes=@{};$writes[$asset]=$body;$writes[$matrix]=$m2;$writes[$fixture]=$f2;$writes[$prov]=$p2;$writes["$dir/body-evidence-060.csv"]=$csv
 foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $k),$writes[$k],$utf8)}
}
