param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='0f534f56cce43bbe7b059c5293310fc1366eb15b'
$dir='docs/tasks/novena-source-evidence/r2-closeout-index-2026-12-12'
$ev='docs/tasks/novena-source-evidence'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Key($f,$l){"$f|$l"}
function Index($rows,$file,$lang){
 $map=@{}
 foreach($r in $rows){$k=Key $r.$file $r.$lang;Assert (!$map.ContainsKey($k)) "duplicate $k";$map[$k]=$r}
 $map
}
function SaveCsv($p,$rows){
 $out=($rows|ConvertTo-Csv -NoTypeInformation) -join $nl
 $out+=$nl
 if($Apply){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
 if($Verify){Assert ((ReadText $p) -ceq $out) "output $p"}
}
Assert (!($Apply -and $Verify)) 'choose apply or verify'
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD
Assert ($LASTEXITCODE -eq 0) 'ancestry'
if($Apply){Assert ((git rev-parse HEAD) -eq $base -and @(git diff --cached --name-only).Count -eq 0) 'base and stage'}
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$duration="$ev/lot68-2026-12-12/duration-coverage.csv"
$outside="$ev/lot68-2026-12-12/outside-counter-inventory.csv"
$codex='docs/tasks/novena-codex-r2-closure/disposiciones.csv'
$reserve="$ev/r2-consolidation-2026-12-12/documentary-auxiliary/current-32-decisions.csv"
$inputs=@{}
$inputs[$matrix]='171afb3ed5b712c2fe56e55f4d1684fa23c0ec669f2215c330c2b82258eaaab2'
$inputs[$duration]='091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707'
$inputs[$outside]='fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176'
$inputs[$codex]='4ccc84a0d29fe9b603e4fc6b0df499532dd6b56e309d0c45e54e790b1b96c323'
$inputs[$reserve]='a94dfae5c17eac0f81d4e41951afde27cbcea786262b2a1d524b70b178a1d502'
foreach($p in $inputs.Keys){Assert ((Hash $p) -eq $inputs[$p]) "input $p"}
$m=@(Import-Csv $matrix -Encoding UTF8)
$d=@(Import-Csv $duration -Encoding UTF8)
$o=@(Import-Csv $outside -Encoding UTF8)
$c=@(Import-Csv $codex -Encoding UTF8)
$q=@(Import-Csv $reserve -Encoding UTF8)
$mi=Index $m 'archivo' 'idioma';$di=Index ($d+$o) 'file' 'lang'
$ci=Index $c 'archivo' 'idioma';$qi=Index $q 'file' 'lang'
$protected=@('012.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json')
Assert ($mi.Count -eq 792 -and $di.Count -eq 768 -and $ci.Count -eq 157 -and $qi.Count -eq 32) 'input counts'
foreach($k in $ci.Keys){Assert ($di.ContainsKey($k) -and $di[$k].status -in @('outside_counter_inventory','contextual_link_verified')) "Codex key $k"}
Assert (@($o|Where-Object status -eq 'contextual_link_verified').Count -eq 2 -and @($o|Where-Object {$_.status -eq 'contextual_link_verified' -and ($_.file -ne '016.json' -or $_.lang -notin @('en','pt'))}).Count -eq 0) 'contextual links not ritual'
foreach($k in $qi.Keys){Assert ($mi.ContainsKey($k) -and $mi[$k].estado_trabajo -eq $qi[$k].status) "reserve key $k"}
$source=ReadText "$dir/source-decisions.md"
Assert ($source.Contains($base)) 'source decision base'
$observations=@()
foreach($file in @('010','099','126','221','255')){
 $a=ReadText "app/src/main/assets/novenas/$file.json"|ConvertFrom-Json
 $id="$file.json";$langs=if($file -in @('010','099')){@('es')}elseif($file -eq '126'){@('pt')}else{@('es','en','pt')}
 $days=if($file -eq '126' -or $file -eq '255'){@(1)}elseif($file -eq '221'){@(9)}else{1..9}
 foreach($l in $langs){
  Assert ((Hash "app/src/main/assets/novenas/$id") -eq $mi[(Key $id $l)].sha256_candidato) "body $id"
  foreach($n in $days){
   $day=$a.days[$n-1];Assert ($day.dayNumber -eq $n) 'day'
   $p=@($day.prayer.$l -split '\n\n');$anchor='';$pos=0;$position=''
   switch($file){
    '010' {$anchor='Rece cuatro Ave Marías en memoria de las cuatro apariciones y luego rece la oración de cada día.';Assert ($p.Count -eq 12 -and $p[8] -ceq 'Oración Final' -and $p[9] -ceq $anchor) '010 position';$pos=10;$position='propia P8; encabezado P9; rubrica P10'}
    '099' {$anchor='Rezar tres Padrenuestros y Avemarías, en reverencia de los tres singulares favores que Jesucristo y su Santísima Madre le dispensaron.';Assert ($p.Count -eq 15 -and $p[10] -ceq 'Oración final para todos los días' -and $p[12] -ceq $anchor) '099 position';$pos=13;$position='encabezado P11; colecta P12; rubrica P13'}
    '126' {$anchor='na primeira aos Coríntios, capítulo 12';$pos=4;Assert ($p[3].Contains($anchor)) '126 citation';$position='1 Cor 12 explicitada'}
    '221' {$anchor=@{es='del arrepentimiento';en='of repentance';pt='da reparação'}[$l];$pos=5;Assert ($p[4].Contains($anchor)) '221 reading';$position='D9 P5'}
    '255' {$anchor=@{es='tres Padre nuestro y tres Ave Marías';en='three Our Fathers and three Hail Marys';pt='três Pai-Nossos e três Ave-Marias'}[$l];$pos=8;Assert ($p[7].Contains($anchor)) '255 rubric';$position='D1 P8 instruccion, no seis formulas desarrolladas'}
   }
   $observations += [pscustomobject][ordered]@{archivo=$id;idioma=$l;jornada=$n;parrafo=$pos;ancla=$anchor;posicion=$position;sha256_activo=$mi[(Key $id $l)].sha256_candidato}
  }
 }
}
Assert ($observations.Count -eq 25) 'local observations'
$decisions=@()
foreach($g in ($m|Group-Object archivo|Sort-Object Name)){
 $f=$g.Name;$r=$mi[(Key $f 'es')];$excluded=$f -in $protected
 Assert ($g.Count -eq 3 -and @($g.Group|Where-Object {$_.id -ne $r.id -or $_.jornadas -ne $r.jornadas}).Count -eq 0) "entry $f"
 $record=[ordered]@{archivo=$f;id=$r.id;titulo_es=$r.titulo;jornadas_historicas=$r.jornadas;alcance=if($excluded){'excluido_coordinacion'}else{'R2'};estado_catalogo=if($f -eq '232.json'){'suspendida'}else{'activo'};sha256_matriz=$r.sha256_candidato;nota_rectora=switch($f){'143.json'{'reactivada por decision; preservar'};'212.json'{'20 propuestas pendientes; no activar'};'215.json'{'candidato historico no aplicado; familia y orden pendientes'};'232.json'{'preservar suspension e historial'};'046.json'{'candidato ES/PT no aplicado'};'238.json'{'ES audio opcional integrado; EN/PT reserva'};'265.json'{'cierre cantado, no automatizar sin decision'};default{''}}}
 foreach($l in @('es','en','pt')){
  $k=Key $f $l;$x=$mi[$k]
  Assert ($x.sha256_candidato -eq $r.sha256_candidato -and $x.permiso_documental_previo -eq 'no_inspeccionado' -and $x.verificado_integral -eq 'no_certificado') "matrix identity $k"
  Assert ($di.ContainsKey($k) -ne $excluded) "scope $k"
  $record["estado_$l"]=$x.estado_trabajo
  $record["accion_$l"]=$x.accion_siguiente
  $record["funcion_$l"]=if($excluded){'fuera_alcance_R2'}else{$di[$k].status}
  $record["jornadas_funcion_$l"]=if($excluded){''}else{$di[$k].actual_days}
  $record["detalle_funcion_$l"]=if($excluded){'No evaluado en R2'}elseif($ci.ContainsKey($k)){$ci[$k].disposicion+' — '+$ci[$k].fundamento}else{$di[$k].kind+'; '+$di[$k].source+'; '+$di[$k].evidence}
  if($f -eq '238.json' -and $l -eq 'es'){$record["detalle_funcion_$l"]+=' | Candidato aplicado y probado en 27c8e4a4; sin nueva cobertura ritual.'}
  $record["reserva_documental_$l"]=if($qi.ContainsKey($k)){$qi[$k].exact_requirement}else{''}
  $record["contraste_adicional_$l"]=if(($f -in @('010.json','099.json') -and $l -eq 'es') -or $f -in @('221.json','255.json') -or ($f -eq '126.json' -and $l -eq 'pt')){'source-decisions.md; local-observations.csv'}else{''}
 }
 $decisions += [pscustomobject]$record
}
Assert ($decisions.Count -eq 264 -and ($decisions|Measure-Object jornadas_historicas -Sum).Sum -eq 3224 -and @($decisions|Where-Object alcance -eq 'R2').Count -eq 256 -and @($decisions|Where-Object estado_catalogo -eq 'suspendida').Count -eq 1) 'entry totals'
SaveCsv "$dir/entry-index.csv" $decisions
SaveCsv "$dir/local-observations.csv" $observations
'Index verified: 264 entries, 3224 historical days, 792 matrix records, 768 scoped functional records, 157 Codex dispositions, 32 documentary reserves, 25 specific local observations. No new certification, rights, body change or ritual coverage.'
