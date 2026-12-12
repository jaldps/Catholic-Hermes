$ErrorActionPreference='Stop'
$base='5eae56ef4961b83884107887fba56885b4c0e5a8'
$head=(git rev-parse HEAD).Trim(); if($head -ne $base){$diff=@(git diff --name-only $base $head);if(@($diff|Where-Object {$_ -notin @('docs/tasks/NOVENA-CODEX-REQUEST-R2-CLOSURE.md','docs/tasks/NOVENA-COORDINATOR-REQUEST-R2-CLOSURE.md')}).Count){throw 'HEAD changes audited inputs'}}
$out=Join-Path (Split-Path (Get-Location).Path -Parent) 'audit-staging/worker13-r2-documental'
$e='docs/tasks/novena-source-evidence'
$mPath='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$oldPath="$e/omissions-coordinator-2026-12-11/acciones-32.csv"
$qPath="$e/lot66-2026-12-12/documentary-reservations.csv"
$q56Path="$e/lot56-2026-12-12/acciones-32.csv"
function SHA256Of($p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash.ToLowerInvariant()}
function K($file,$lang){"$file|$lang"}
function Assert($ok,$why){if(!$ok){throw $why}}
$before=@(git status --porcelain)
$m=@(Import-Csv $mPath -Encoding UTF8)
$q=@(Import-Csv $qPath -Encoding UTF8)
$q56=@(Import-Csv $q56Path -Encoding UTF8)
$old=@(Import-Csv $oldPath -Encoding UTF8)
$mm=@{};$hh=@{};$qq=@{};$oo=@{};$q56m=@{}
$om='omision_documentada_pendiente_fuente_reutilizable';$link='enlace_completo_texto_local_abreviado'
foreach($r in $q56){$q56m[(K $r.archivo $r.idioma)]=$r}
foreach($r in $old){$k=K $r.archivo $r.idioma;Assert (!$oo.ContainsKey($k)) "duplicate original $k";$oo[$k]=$r}
foreach($r in $q){$k=K $r.file $r.lang;Assert (!$qq.ContainsKey($k)) "duplicate current $k";$qq[$k]=$r}
foreach($r in $m){$k=K $r.archivo $r.idioma;if(!$qq.ContainsKey($k) -and !$oo.ContainsKey($k)){continue};Assert (!$mm.ContainsKey($k)) "duplicate selected $k";$mm[$k]=$r;Assert ($r.verificado_integral -eq 'no_certificado' -and $r.permiso_documental_previo -eq 'no_inspeccionado') "unexpected documentary status $k";if(!$hh.ContainsKey($r.archivo)){$hh[$r.archivo]=SHA256Of "app/src/main/assets/novenas/$($r.archivo)"};Assert ($hh[$r.archivo] -eq $r.sha256_candidato) "hash mismatch $k"}
foreach($r in $q){$k=K $r.file $r.lang;Assert ($mm[$k].estado_trabajo -eq $r.status -and $q56m[$k].estado -eq $r.status -and $hh[$r.file] -eq $r.asset_sha256 -and $r.permission -eq 'no_inspeccionado' -and $r.certification -eq 'no_certificado') "current reserve mismatch $k"}
Assert ($old.Count -eq 32 -and $q.Count -eq 32 -and $q56m.Count -eq 32 -and @($q|Where-Object status -eq $om).Count -eq 18 -and @($q|Where-Object status -eq $link).Count -eq 14) 'documentary counts'
$lots=@{'030.json'='lot39: 1862 modernizada; EN';'071.json'='lot37: suplica omitida; decision propietario';'100.json'='lot36: suplica omitida SMC';'114.json'='lot36: ciclo, titulo, glosa y final SMC';'135.json'='lot37: suplica, invocacion y ciclo; decision propietario';'200.json'='lot41: tres parrafos; lot51 gramatica EN';'240.json'='lot43: dos parrafos, 30 dias/idioma; lot47 contexto'}
$cross=@(foreach($r in $old){$k=K $r.archivo $r.idioma;$cur=$mm[$k];if($qq.ContainsKey($k)){$decision='reserva_original_vigente';$ev='lot66 y seguimiento 67-71';Assert ($cur.estado_trabajo -eq $om) "unexpected retained $k"}else{$decision='restauracion_local_pendiente_revision';$ev=$lots[$r.archivo];Assert ($cur.estado_trabajo -eq 'omision_restaurada_local_pendiente_revision' -and $ev) "unmapped historical result $k"};[pscustomobject]@{file=$r.archivo;lang=$r.idioma;original_status=$r.estado;original_sha256=$r.sha256;current_status=$cur.estado_trabajo;current_sha256=$hh[$r.archivo];decision=$decision;evidence=$ev;original_requirement=$r.accion;permission=$cur.permiso_documental_previo;certification=$cur.verificado_integral;next_step=$(if($qq.ContainsKey($k)){$qq[$k].blocker_and_reconsideration}else{'Independent review of restored family and rights evidence or explicitly accepted reservation'})}})
Assert (@($cross|Where-Object decision -eq 'reserva_original_vigente').Count -eq 13) 'original retained count'
$now=@(foreach($r in $q){$k=K $r.file $r.lang;$origin=if($oo.ContainsKey($k)){'original_omission'}elseif($r.status -eq $link){'linked_abbreviated_form'}else{'later_documented_omission'};$later=switch($r.file){'033.json'{'See INVESTIGACION.md: new audio catalogues, no D4 facsimile'};'122.json'{'See INVESTIGACION.md: distinct D8 recension, no new target witness'};'195.json'{'See INVESTIGACION.md: further use witness, no permission'};'189.json'{'See INVESTIGACION.md: EN dated parallels; PT exact family remains unproved'};'161.json'{'Lot71 display only; see INVESTIGACION.md: new litany lead inaccessible'};'077.json'{'Lot68 display only for ES; no restoration'};default{'Lots67-71: no change in documentary state'}};[pscustomobject]@{file=$r.file;id=$r.id;lang=$r.lang;origin=$origin;status=$r.status;decision='keep_reserve_no_candidate';sha256=$hh[$r.file];permission=$r.permission;certification=$r.certification;witnesses=$r.witnesses;historical_evidence=$r.historical_evidence;exact_requirement=$r.blocker_and_reconsideration;followup=$r.followup;later_evidence=$later}})
Assert (@($now|Where-Object origin -eq 'later_documented_omission').Count -eq 5) 'later omissions count'
$cross|Export-Csv (Join-Path $out 'original-32-crosswalk.csv') -NoTypeInformation -Encoding UTF8
$now|Export-Csv (Join-Path $out 'current-32-decisions.csv') -NoTypeInformation -Encoding UTF8
$inputs=[ordered]@{};foreach($p in @($mPath,$oldPath,$qPath,$q56Path)){$inputs[$p]=SHA256Of $p}
$after=@(git status --porcelain);foreach($file in $hh.Keys){Assert ((SHA256Of "app/src/main/assets/novenas/$file") -eq $hh[$file]) "selected asset changed during audit $file"}
$summary=[ordered]@{audited_base=$base;head=$head;scope='historical documentary queues only; no general matrix or P2 review';selected_unique_keys=$mm.Count;selected_assets_hashed=$hh.Count;original_32_restored=19;original_32_retained=13;later_omissions=5;current_omissions=18;current_links=14;permissions_inspected_in_scope=0;integral_certifications_in_scope=0;working_tree_status_start=$before;working_tree_status_end=$after;head_end=(git rev-parse HEAD).Trim();inputs_sha256=$inputs}
$summary|ConvertTo-Json -Depth 6|Set-Content (Join-Path $out 'validation.json') -Encoding UTF8
$summary|ConvertTo-Json -Depth 6

