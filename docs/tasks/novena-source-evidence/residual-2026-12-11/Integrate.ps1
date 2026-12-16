param([switch]$Apply)
$ErrorActionPreference='Stop'
$repo=(Resolve-Path '.').Path
. ([scriptblock]::Create((Get-Content 'docs/tasks/novena-source-evidence/intercede-2026-12-11-02/Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$mp=(Resolve-Path 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv').Path
Assert ((Hash-File $mp) -ceq '014b79630fbf1bbe27aaf6f532219538aeee27c6c4fb5bf30751a423933204cc') 'Unexpected matrix base; do not replay'
$a=(Resolve-Path '../audit-staging/worker10-residual-A').Path
$b=(Resolve-Path '../audit-staging/worker9-residual-B').Path
$ad=@(Import-Csv (Join-Path $a 'assessment-days.csv') -Encoding UTF8)
$bd=@(Import-Csv (Join-Path $b 'days.csv') -Encoding UTF8)
$ac=@(Import-Csv (Join-Path $a 'assessment-combinations.csv') -Encoding UTF8)
$bc=@(Import-Csv (Join-Path $b 'pages.csv') -Encoding UTF8)
$matrix=@(Import-Csv $mp -Encoding UTF8)
$fixture=Get-Content 'app/src/test/resources/novena-body-hashes.json' -Raw -Encoding UTF8 | ConvertFrom-Json
Assert ($ad.Count -eq 72 -and $bd.Count -eq 72 -and $ac.Count -eq 8 -and $bc.Count -eq 8) 'Evidence counts'
Assert ($matrix.Count -eq 792 -and $fixture.Count -eq 264) 'Catalog counts'
Assert (@($matrix | Group-Object archivo,idioma | Where-Object Count -ne 1).Count -eq 0) 'Unique matrix'
$old=@($matrix | ForEach-Object { $_ | ConvertTo-Json -Compress })
$exact='cotejo_exacto_testigo_moderno_pendiente_derechos'
$variant='variante_documentada_pendiente_cotejo_integral'
$missing='omision_documentada_pendiente_fuente_reutilizable'
$spec=@{
 '002/en'=@($variant,'9/9 propios y cuerpo equivalente tras equiparar encabezado y verbo de rubrica opcional; Diario y traduccion/permiso pendientes');
 '002/pt'=@($variant,'9/9 propios y cuerpo equivalente salvo encabezado local de coronilla; traduccion/permiso pendientes');
 '078/es'=@($exact,'9/9 exactos; formulario comun legitimo'); '078/pt'=@($exact,'9/9 exactos; formulario comun legitimo');
 '097/es'=@($exact,'9/9 exactos; original antiguo y traduccion liturgica pendiente de identificar'); '097/en'=@($exact,'9/9 exactos; verificar traducciones liturgicas y permiso');
 '098/es'=@($exact,'9/9 exactos; tres invocaciones, no tres ciclos'); '098/pt'=@($exact,'9/9 exactos; tres invocaciones, no tres ciclos');
 '128/en'=@($variant,'9/9 singular victim frente a victims; singular atestiguado, no falta'); '128/pt'=@($exact,'9/9 exactos; forma breve distinta de ES');
 '173/en'=@($exact,'9/9 exactos; ciclo abreviado local, no importar otra forma'); '173/pt'=@($exact,'9/9 exactos; ciclo abreviado local, no importar otra forma');
 '189/en'=@($missing,'6/9 exactos; D4/D8/D9 faltan propias (43/33/59 tokens); fuente reutilizable pendiente, critica pastoral prioritaria');
 '189/pt'=@($missing,'8/9 exactos; D5 falta propia vocacional (54 tokens), corroborada en otra fuente; permiso pendiente');
 '212/es'=@($exact,'9/9 exactos; cardinalidad de Gloria ambigua, no desarrollar por analogia; erratas candidatas no aplicadas');
 '212/en'=@($exact,'9/9 exactos; 1 PN/AM + 7 Gloria; erratas candidatas no aplicadas')
}
$seen=@{}
foreach($c in @($ac+$bc)) {
 $key="$($c.id)/$($c.lang)"; Assert ($spec.ContainsKey($key) -and !$seen.ContainsKey($key)) "Unexpected/duplicate $key"; $seen[$key]=$true
 $file="$($c.id).json"; $lang=$c.lang
 $row=@($matrix | Where-Object {$_.archivo -eq $file -and $_.idioma -eq $lang}); Assert ($row.Count -eq 1) "Matrix $key"; $row=$row[0]
 Assert ($row.estado_trabajo -eq 'sin_cambio_en_idioma_pendiente_cotejo' -and $row.verificado_integral -eq 'no_certificado' -and $row.permiso_documental_previo -eq 'no_inspeccionado') "State $key"
 $path="app/src/main/assets/novenas/$file"; $sha=Hash-File $path
 $f=@($fixture | Where-Object file -eq $file); Assert ($f.Count -eq 1 -and $f[0].sha256 -ceq $sha -and $row.sha256_candidato -ceq $sha) "Hash $key"
 $e=if($c.asset_sha256){$c.asset_sha256}else{$c.base_sha256}; Assert ($e -ceq $sha) "Worker hash $key"
 $j=Get-Content $path -Raw -Encoding UTF8 | ConvertFrom-Json
 Assert (($j.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') "Days $key"
 $ds=@(($ad+$bd) | Where-Object {$_.id -eq $c.id -and $_.lang -eq $lang}); Assert (($ds.day -join ',') -ceq '1,2,3,4,5,6,7,8,9') "Evidence days $key"
 $nExact=0; $gaps=@()
 foreach($d in $ds) {
  $day=$j.days[[int]$d.day-1]; $raw=$day.prayer.$lang
  Assert ($raw -ceq $day.meditation.$lang -and $d.parity -eq 'True') "Parity $key/$($d.day)"
  Assert ((Hash-Text $raw) -ceq $d.local_raw_sha256 -and (Hash-Text (Norm $raw)) -ceq $d.local_norm_sha256) "Local digest $key/$($d.day)"
  Assert ($d.url -ceq $c.url) "URL $key"
  if($d.result -eq 'exacto_normalizado') { Assert ($d.local_norm_sha256 -ceq $d.source_norm_sha256) 'Exact digest mismatch'; $nExact++ }
  elseif($c.id -eq '002') { Assert ($d.core_result -eq 'exacto_normalizado' -and $d.core_local_sha256 -ceq $d.core_source_sha256) 'Mercy core'; Assert (($lang -eq 'en' -and $d.local_delta_tokens -eq '23' -and $d.source_delta_tokens -eq '21') -or ($lang -eq 'pt' -and $d.local_delta_tokens -eq '4' -and $d.source_delta_tokens -eq '0')) 'Mercy rubric' }
  elseif($key -eq '128/en') { Assert ($d.local_delta_tokens -eq '1' -and $d.source_delta_tokens -eq '1') 'Raphael variant' }
  elseif($c.id -eq '189') { Assert ($d.local_delta_tokens -eq '0') 'Rita omission'; $gaps+="$($d.day):$($d.source_delta_tokens)" }
  else { throw "Unexpected difference $key/$($d.day)" }
 }
 if($spec[$key][0] -eq $exact){Assert ($nExact -eq 9) "Exact count $key"}
 if($key -eq '189/en'){Assert ($nExact -eq 6 -and ($gaps -join ',') -ceq '4:43,8:33,9:59') 'Rita EN'}
 if($key -eq '189/pt'){Assert ($nExact -eq 8 -and ($gaps -join ',') -ceq '5:54') 'Rita PT'}
 $row.estado_trabajo=$spec[$key][0]
 $row.accion_siguiente += " | Residual 2026-12-11: $($spec[$key][1]). Testigo: $($c.url). Evidencia residual A/B; no certificacion integral."
}
Assert ($seen.Count -eq 16) 'Residual coverage'
foreach($id in @('273','274')){
 $r=@($matrix|Where-Object {$_.archivo -eq "$id.json" -and $_.idioma -eq 'es'}); Assert ($r.Count -eq 1 -and $r[0].estado_trabajo -eq 'orden_lector_corregido_pendiente_cotejo_edicion') 'Preservation row'
 $r[0].accion_siguiente += ' | Verificacion 273/274: 99 parrafos antiguos preservados en conjunto tras tres erratas exactas repetidas; 27 bloques explicados, no cotejo de edicion. Ver scope-rights-2026-12-11/273-274-paragraph-preservation.csv.'
}
$changed=0
for($i=0;$i -lt $matrix.Count;$i++){
 $before=$old[$i]|ConvertFrom-Json; $after=$matrix[$i]
 if(($after|ConvertTo-Json -Compress) -cne $old[$i]){ $changed++; foreach($p in $before.PSObject.Properties.Name){if($p -notin @('estado_trabajo','accion_siguiente')){Assert ($before.$p -ceq $after.$p) "Unexpected field $p"}} }
}
Assert ($changed -eq 18) 'Changed rows'
Assert (@($matrix|Where-Object verificado_integral -ne 'no_certificado').Count -eq 0) 'No certification'
Assert (@($matrix|Where-Object estado_trabajo -eq 'pendiente_cotejo_fuente').Count -eq 24) 'Exclusions'
Assert (@($matrix|Where-Object estado_trabajo -eq 'sin_cambio_en_idioma_pendiente_cotejo').Count -eq 0) 'Residual remaining'
Assert (@($matrix|Where-Object estado_trabajo -eq $missing).Count -eq 32) 'Omissions'
Assert (@($matrix|Where-Object estado_trabajo -eq $exact).Count -eq 476) 'Exact combinations'
if($Apply){[IO.File]::WriteAllText($mp,(($matrix|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n",(New-Object Text.UTF8Encoding($false)))}
Write-Output "PASS 144 local digests, 16 combinations, 18 changed rows, 476 exact, 32 omissions, 24 excluded, 792 noncertified. Apply=$Apply"
