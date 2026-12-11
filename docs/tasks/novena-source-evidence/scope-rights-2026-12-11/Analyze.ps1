param([Parameter(Mandatory=$true)][string]$Repo,[Parameter(Mandatory=$true)][string]$Stage)
$ErrorActionPreference='Stop'
[Console]::OutputEncoding=[Text.Encoding]::UTF8
$OutputEncoding=[Text.Encoding]::UTF8
$utf8=New-Object System.Text.UTF8Encoding($false)
$sha=[Security.Cryptography.SHA256]::Create()
function Assert($ok,$msg){if(!$ok){throw $msg}}
function TextDigest($s){[BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes([string]$s))).Replace('-','').ToLowerInvariant()}
function HF($p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash.ToLowerInvariant()}
function Norm([string]$s){([regex]::Replace($s.Normalize([Text.NormalizationForm]::FormC),'\s+',' ')).Trim()}
function Blocks($s){@(([string]$s -split '\n\s*\n')|ForEach-Object{Norm $_}|Where-Object{$_})}
function J($v){ConvertTo-Json -InputObject $v -Depth 100 -Compress}
function GitBody($revision,$path){$out=git -C $Repo show ("${revision}:$path");Assert ($LASTEXITCODE -eq 0) "git show $revision $path";($out -join "`n")|ConvertFrom-Json}
function Count($s,$pattern){[regex]::Matches([string]$s,$pattern,'IgnoreCase').Count}
$matrixPath=Join-Path $Repo 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$matrixHash=HF $matrixPath
$m=@(Import-Csv -LiteralPath $matrixPath -Encoding UTF8)
Assert ($m.Count -eq 792 -and @($m|Group-Object archivo,idioma|Where-Object Count -ne 1).Count -eq 0) 'matrix dimensions'
$scope=@($m|Where-Object estado_trabajo -eq 'correccion_previa_revisar_alcance')
Assert ($scope.Count -eq 60) 'scope snapshot changed'
$fixture=Get-Content (Join-Path $Repo 'app/src/test/resources/novena-body-hashes.json') -Raw -Encoding UTF8|ConvertFrom-Json
$head=(git -C $Repo rev-parse HEAD).Trim()
$baseCommit=(git -C $Repo rev-parse '427316a9^').Trim()
$correction=(git -C $Repo rev-parse '427316a9').Trim()
$targets=@{'002'='es';'078'='en';'097'='pt';'098'='en';'128'='es';'173'='es';'189'='es';'212'='pt'}
$merged=@('255','264','265','266','270','272','273','274')
$refs=@{
 '002'=@('erratas D7 y Credo','Diario 1209–1229; testigo https://www.faustyna.eu/ES/Novena.html','Identificar edición y permiso de traducción; Marian Fathers política apps')
 '078'=@('traducción propia de párrafo de intercesión conservado en ES/PT','Tanda10 §078; corrección 427316a9','Crítica de traducción y derechos de compilación; no nueve propias demostradas')
 '097'=@('traducción propia de párrafo conservado ES/EN','Tanda11 §097; PG 95,417–419; https://liturgies.net/saints/johndamascene/readings.htm','Original antiguo; ICEL 1973–75 y 2010 traducciones modernas; identificar derechos ES/PT y colecta')
 '098'=@('traducción propia del paralelo ES/PT, condicional de voluntad de Dios','Tanda11 §098; https://columban.org/prayers/prayer-st-john-god','Autor y derechos no establecidos; verificar tres invocaciones sin añadir ciclos')
 '128'=@('edición histórica ES 1882, nueve propios','NOVENA-CORRECTION-P1-B.md §128; https://archive.org/details/b2930037x','PDM del facsímil documentada; mantener adaptación de acto, cruz e intención; EN/PT otras formas')
 '173'=@('traducción propia ES de súplica conservada EN/PT','Tanda18 §173; Lasance 1914 p1040 visualizada; https://archive.org/download/prayerbookreligi00lasauoft/page/n1051.jpg','Pasaje histórico atestiguado; no atribuir toda compilación a Lasance; verificar traducción y derechos')
 '189'=@('expansión de cuatro ciclos tradicionales ES','NOVENA-CORRECTION-REPORT.md; NOVENA-AUDIT-HANDOFF.md','Confirmar autor y edición de comunes; EN/PT variantes distintas, no transcripción')
 '212'=@('retirada de apéndice EN intruso PT','Tanda22 §212; 427316a9','Comparar edición PT completa e identificar traducción; EN otra variante con rúbricas')
 '224'=@('expansión de tres AM del Ángelus','Tanda23 §224; fórmula tradicional local','Introducción/compilación de autor pendiente; no certificación completa')
 '228'=@('expansión de 15 AM de la Milicia Angélica','Tanda23 §228; https://opeast.org/2012/02/angelic-warfare-fifteen-hail-marys-with-petitions-for-chastity/','Práctica diaria, adaptación novenal; derechos peticiones 2012, no inscripción o voto')
 '234'=@('expansión siete ciclos PN/AM/Gloria','Tanda24 §234; fórmulas locales tradicionales','Siete dolores/gozos diarios, edición y traducciones pendientes')
 '239'=@('reordenación de cinco decenas e intercalación de propios','Tanda25 §239; NOVENA-PHASE5-REPORT.md; Lacey 1924–26','Mantener 27+27 y seis formularios; exacta edición y traducciones pendientes; no nuevo cotejo integral de lote 5')
 '255'=@('integrar consideración, rúbrica y oración en cuerpo narrable','Tanda25 §255; provenance/new-b.json; https://iiif.wellcomecollection.org/presentation/b29296110','PDM documentada del impreso 1791, traducciones propias; revisión colonial/pastoral y orden ritual')
 '264'=@('integración de rúbrica contemplativa y oración final','Tanda25 §264; provenance/new-c.json; https://archive.org/details/historiadelceleb00ramo','Selección 1621, no íntegra; D4 referencia a escritura no reproducida; traducción propia y nota pastoral')
 '265'=@('orden de selección pastoral 2021','Tanda26 §265; NOVENA-EDITORIAL-DERECHOS-A.md §265','Vicaría de Pastoral; selección deliberada; permiso y referencias bíblicas pendientes')
 '266'=@('retirada de duplicaciones de meditación y guía, prayer intacto','Tanda26 §266; NOVENA-EDITORIAL-DERECHOS-A.md §266','Folleto 2012 dominicos; citas papales LEV y traducciones requieren alcance')
 '270'=@('orden de apertura y reflexión, cierre solo D9','Tanda26 §270; NOVENA-EDITORIAL-DERECHOS-A.md §270','Jubileo 2025, reserva CEH 2026; citas de Francisco y Biblia por separado')
 '272'=@('orden de Palabra/reflexión/propósito dentro de prayer','Tanda26 §272; NOVENA-EDITORIAL-DERECHOS-A.md §272','Reserva EWTN y derechos bíblicos, sin licencia por publicación')
 '273'=@('rúbrica de contrición antes de reflexión e integración de comunes','Tanda26 §273; NOVENA-EDITORIAL-DERECHOS-A.md §273','Permiso público parcial web/impreso no comercial; app/traducción/audio y Mujal pendientes')
 '274'=@('integración de nueve reflexiones y común','Tanda26 §274; NOVENA-EDITORIAL-DERECHOS-A.md §274','Reserva Biblioteca Católica; PT original y ES/EN traducciones, permiso no inspeccionado')
}
$scopeRows=@();$dayRows=@()
foreach($g in ($scope|Group-Object archivo)){
 $f=$g.Name;$id=$f.Substring(0,3);$rel='app/src/main/assets/novenas/'+$f;$path=Join-Path $Repo $rel
 $a=GitBody $baseCommit $rel;$b=GitBody $correction $rel;$c=Get-Content $path -Raw -Encoding UTF8|ConvertFrom-Json
 $h=HF $path
 Assert ($h -ceq ($fixture|Where-Object file -eq $f).sha256) "fixture $f"
 Assert ($a.days.Count -eq $b.days.Count -and $b.days.Count -eq $c.days.Count) "duration $f"
 foreach($r in $g.Group){
  $l=$r.idioma;Assert ($h -ceq $r.sha256_candidato -and [int]$r.jornadas -eq $c.days.Count) "matrix $f/$l"
  $affected=(!$targets.ContainsKey($id) -or $targets[$id] -eq $l)
  $per=@();$pcount=0;$mcount=0;$icount=0;$later=0;$missing=0;$formula=0;$parity=0;$blankMed=0;$blankGuide=0
  for($i=0;$i -lt $c.days.Count;$i++){
   $x=$a.days[$i];$y=$b.days[$i];$z=$c.days[$i];$n=$i+1
   Assert ($x.dayNumber -eq $n -and $y.dayNumber -eq $n -and $z.dayNumber -eq $n) "day $f"
   $p0=[string]$x.prayer.$l;$p1=[string]$y.prayer.$l;$p2=[string]$z.prayer.$l
   $m0=[string]$x.meditation.$l;$m1=[string]$y.meditation.$l;$m2=[string]$z.meditation.$l
   $i0=[string]$x.intentionGuidance.$l;$i1=[string]$y.intentionGuidance.$l;$i2=[string]$z.intentionGuidance.$l
   $pc=$p0 -cne $p1;$mc=$m0 -cne $m1;$ic=$i0 -cne $i1
   if($pc){$pcount++};if($mc){$mcount++};if($ic){$icount++}
   $laterChanged=($p1 -cne $p2 -or $m1 -cne $m2 -or $i1 -cne $i2)
   if($laterChanged){$later++}
   if($p2 -ceq $m2){$parity++};if(!$m2.Trim()){$blankMed++};if(!$i2.Trim()){$blankGuide++}
   Assert ($p2.Trim()) "empty prayer $id/$l/$n"
   if(!$affected){Assert (!$pc -and !$mc -and !$ic) "unaffected scope altered $id/$l/$n"}
   $old=Blocks $p0;$new=Blocks $p2;$missingBlocks=0;$extraBlocks=0
   foreach($v in $old){if($v -cnotin $new){$missingBlocks++}}
   foreach($v in $new){if($v -cnotin $old){$extraBlocks++}}
   $test='scope counts only'
   if($affected -and $id -in '078','097','098','173'){
    Assert ($missingBlocks -eq 0 -and $extraBlocks -eq 1 -and $new.Count -eq $old.Count+1) "insert scope $id/$l/$n"
    $inserted=@($new|Where-Object {$_ -cnotin $old})
    Assert ((J @($new|Where-Object {$_ -cne $inserted[0]})) -ceq (J $old)) "insert inverse $id/$n"
    $test='single block addition; original paragraphs/order exact after whitespace normalization'
   }
   if($affected -and $id -eq '212'){
    Assert ($new.Count -eq $old.Count-8 -and $extraBlocks -eq 0 -and (J $new) -ceq (J @($old[0..($old.Count-11)]+$old[($old.Count-2)..($old.Count-1)]))) "foreign appendix $id/$n"
    Assert ($old[$old.Count-10] -match '^Grant me the Spirit of Wisdom' -and $old[$old.Count-3] -match '^Mark me, dear Lord') 'appendix anchors'
    $test='eight English paragraphs removed before closing; Portuguese opening and closing identical'
   }
   if($affected -and $id -in '189','224','228','234'){
    $pat=@{es='Dios te salve, María, llena eres de gracia';en='Hail Mary, full of grace';pt='Ave Maria, cheia de graça'}[$l]
    $expected=@{'189'=4;'224'=3;'228'=15;'234'=7}[$id]
    Assert ((Count $p2 $pat) -eq $expected) "Ave formula count $id/$l/$n"
    $formula+=$expected;$test="expected $expected written Hail Mary incipits; other formula completeness per prior correction report"
   }
   if($id -in $merged){
    Assert (!$m2.Trim() -and !$i2.Trim()) "separate fields not cleared $id/$l/$n"
    $oldDistinct=@(@(Blocks $p0)+@(Blocks $m0)+@(Blocks $i0)|Sort-Object -Unique)
    $body=Norm $p2
    foreach($v in $oldDistinct){if(!$body.Contains($v)){$missing++}}
    $test='reader fields cleared; normalized old distinct block containment counted (not source fidelity)'
   }else{Assert ($p2 -ceq $m2) "prayer/meditation parity $id/$l/$n"}
   $per+=$z.prayer.$l
   $dayRows+=[pscustomobject]@{file=$f;language=$l;day=$n;affected_by_427316a9=$affected;before_prayer_sha256=TextDigest $p0;corrected_prayer_sha256=TextDigest $p1;current_prayer_sha256=TextDigest $p2;before_meditation_sha256=TextDigest $m0;current_meditation_sha256=TextDigest $m2;prayer_changed=$pc;meditation_changed=$mc;guidance_changed=$ic;later_text_changed=$laterChanged;old_prayer_blocks=$old.Count;current_prayer_blocks=$new.Count;old_prayer_blocks_missing=$missingBlocks;new_prayer_blocks=$extraBlocks;test=$test}
  }
  if($id -eq '239'){Assert ($c.days.Count -eq 54 -and @($per|Sort-Object -Unique).Count -eq 6) 'rosary forms'}
  if($id -eq '128' -and $l -eq 'es'){Assert (@($per|Sort-Object -Unique).Count -eq 9) 'Rafael distinct'}
  $proposal=if(!$affected){'sin_cambio_en_idioma_pendiente_cotejo'}elseif($id -eq '128' -or $id -eq '173'){'correccion_historica_alcance_documentado_pendiente_critica'}elseif($id -in $merged){'orden_lector_corregido_pendiente_cotejo_edicion'}else{'correccion_puntual_alcance_documentado_pendiente_critica'}
  $scopeRows+=[pscustomobject]@{file=$f;id=$r.id;language=$l;current_sha256=$h;prior_status=$r.estado_trabajo;proposal=$proposal;affected_by_427316a9=$affected;days=$c.days.Count;prayer_changed_days=$pcount;meditation_changed_days=$mcount;guidance_changed_days=$icount;later_text_changed_days=$later;distinct_prayer=@($per|Sort-Object -Unique).Count;parity_days=$parity;blank_meditation_days=$blankMed;blank_guidance_days=$blankGuide;merged_old_block_misses=$missing;written_ave_incipits=$formula;change_scope=$refs[$id][0];evidence=$refs[$id][1];remaining=$refs[$id][2];rights_matrix=$r.derechos_previo;permission_matrix=$r.permiso_documental_previo;integral_certified='no'}
 }
 Assert ((HF $path) -ceq $h) "asset changed $f"
}
Assert ($scopeRows.Count -eq 60 -and @($scopeRows|Where-Object affected_by_427316a9).Count -eq 44 -and $dayRows.Count -eq 675) 'coverage'
$rights=@()
# Public terms or historical editions documented in existing reports; not an individual license audit.
$routes=@{
 '002'='Marian Fathers; Diario editions and app permission';'050'='Pray More Novenas/Deddens; identify actual author';'067'='Pray More Novenas/Deddens; identify actual author';'054'='Columban; actual prayer author';'075'='Columban; actual prayer author';'098'='Columban; actual prayer author';'138'='Columban; actual prayer author';'086'='USCCB; distinguish NAB quotation rights';'175'='USCCB; distinguish NAB quotation rights';'241'='USCCB; distinguish NAB quotation rights';'096'='Salesian original and EWTN; rights in adopted edition';'097'='ICEL if exact modern liturgical translation; original PG distinct';'110'='Montfort Missionaries EN 1987 if exact translation';'113'='Pérez Hermida/Secretariado Palencia';'122'='Basilica of Santo Niño, Cebu';'126'='Servite original, permission per selected edition';'127'='Frassati association; Brazilian attribution notice is limited';'132'='Historical PT alternative Cartaya y Barco; ES/EN distinct';'140'='ICEL if exact translation';'146'='Sisters of Blessed Sacrament';'153'='ICS Publications, Edith Stein translation';'210'='Vilariño historical PT/ES nucleus; EN independent; earlier PT contact may be obsolete';'232'='Adorers of Precious Blood conditional noncommercial license; suspended';'238'='Cardinal Burke campaign editorial';'072'='San Expedito shrine and ELPDD Bible rightsholders';'265'='Vicaría de Pastoral, guide 2021';'266'='Dominicans/editor and LEV for papal quotations';'267'='Quem Reza Se Salva; historical nucleus separate; exclusion';'268'='IVE; 2021 adaptation, 1812 edition unverified; exclusion';'269'='EWTN; exclusion';'270'='CEH/Basilica and LEV';'271'='EWTN; exclusion';'272'='EWTN and Bible';'273'='Devocionario/Mujal; partial public terms';'274'='Biblioteca Católica';'275'='iPray; identify printed edition';'276'='publisher/archdiocese; exclusion';'277'='Lanús shrine; adaptation authorship';'278'='Lanús shrine; supplied text source';'128'='1882 edition PDM documented';'255'='1791 edition PDM documented';'264'='1621 historical selection; self translations documented';'173'='Lasance 1914 historical passage only'
}
foreach($r in $m){
 $id=$r.archivo.Substring(0,3);$l=$r.idioma
 $claim='no_individual_permission_inspected'
 $detail=if($routes.ContainsKey($id)){$routes[$id]}else{'identify original edition, author and translation; use matrix sources as leads'}
 if(($id -eq '128' -and $l -eq 'es') -or $id -eq '255'){$claim='public_domain_mark_documented_prior_report'}
 elseif($id -eq '264'){$claim='historical_1621_own_translation_documented'}
 elseif($id -eq '173'){$claim='historical_passage_not_whole_compilation'}
 elseif($id -eq '132' -and $l -eq 'pt'){$claim='historical_alternative_prior_review'}
 elseif($id -eq '210' -and $l -eq 'pt'){$claim='historical_alternative_prior_review'}
 elseif($id -eq '210' -and $l -eq 'es'){$claim='historical_parallel_partial_prior_review'}
 elseif($id -in '127','273','232'){$claim='public_terms_partial_scope_not_app_license'}
 $rights+=[pscustomobject]@{file=$r.archivo;id=$r.id;language=$l;rights_group=$r.derechos_previo;permission_state=$r.permiso_documental_previo;work_state=$r.estado_trabajo;evidence_class=$claim;rights_lead=$detail;recorded_origin=$r.origen_registrado;recorded_sources=$r.fuentes_registradas;report=$r.informe;excluded_from_reaudit=($id -in '012','262','263','267','268','269','271','276');sha256_candidate=$r.sha256_candidato;certified_permission='no'}
}
$rightsGroups=@($rights|Group-Object rights_group|ForEach-Object{[pscustomobject]@{rights_group=$_.Name;rows=$_.Count;ids=@($_.Group.file|Sort-Object -Unique).Count;permission_inspected=@($_.Group|Where-Object permission_state -ne 'no_inspeccionado').Count;scope_rows=@($_.Group|Where-Object work_state -eq 'correccion_previa_revisar_alcance').Count}})
Assert ((HF $matrixPath) -ceq $matrixHash) 'matrix changed concurrently; rerun snapshot'
$scopeRows|Export-Csv (Join-Path $Stage 'scope-60.csv') -Encoding UTF8 -NoTypeInformation
$dayRows|Export-Csv (Join-Path $Stage 'scope-day-evidence.csv') -Encoding UTF8 -NoTypeInformation
$rights|Export-Csv (Join-Path $Stage 'rights-792.csv') -Encoding UTF8 -NoTypeInformation
$rightsGroups|Export-Csv (Join-Path $Stage 'rights-groups.csv') -Encoding UTF8 -NoTypeInformation
[pscustomobject]@{head=$head;base_commit=$baseCommit;correction_commit=$correction;matrix_sha256=$matrixHash;rows=$m.Count;scope_rows=$scopeRows.Count;scope_days=$dayRows.Count;affected=44;untouched=16;later_changed_rows=@($scopeRows|Where-Object later_text_changed_days -gt 0).Count}|ConvertTo-Json|Set-Content (Join-Path $Stage 'snapshot.json') -Encoding UTF8
$scopeRows|Select-Object file,language,prayer_changed_days,meditation_changed_days,guidance_changed_days,later_text_changed_days,merged_old_block_misses|Format-Table -AutoSize
$rightsGroups|Format-Table -AutoSize
Write-Output 'PASS: 60 scope rows; 675 day/language checks; rights inventory 792; no repository writes.'
