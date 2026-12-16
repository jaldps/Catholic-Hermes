param([Parameter(Mandatory=$true)][string]$Stage)
$ErrorActionPreference='Stop'
function Assert($ok,$msg){if(!$ok){throw $msg}}
$days=@(Import-Csv (Join-Path $Stage 'day-evidence.csv') -Encoding UTF8)
$comb=@(Import-Csv (Join-Path $Stage 'combinations.csv') -Encoding UTF8)
Assert ($days.Count -eq 72 -and $comb.Count -eq 8) 'coverage'
$historical=@{
 '002'='Diario 1209–1229; Marian Fathers EN y portal brasileño PT corroboran tradición; traducciones/compilación no certificadas'
 '078'='Tanda10; primera plegaria atestiguada por devocionario digital de 2008; no impreso exacto ni licencia'
 '097'='Tanda11; Juan Damasceno PG 95,417–419; traducciones litúrgicas modernas y colecta'
 '098'='Tanda11; Columban y Saint Michael Center corroboran primera plegaria; no edición histórica exacta ni licencia'
}
$rows=@()
foreach($d in $days){
 Assert ($d.parity -eq 'True') 'parity'
 $decision=if($d.id -eq '002'){
  Assert ($d.core_result -eq 'exacto_normalizado' -and $d.core_local_sha256 -ceq $d.core_source_sha256) 'mercy core'
  if($d.lang -eq 'en'){Assert ($d.local_delta_tokens -eq '23' -and $d.source_delta_tokens -eq '21') 'EN rubric delta';'encabezado local y verbo de rúbrica opcional; sin faltante'}
  else{Assert ($d.local_delta_tokens -eq '4' -and $d.source_delta_tokens -eq '0') 'PT rubric delta';'encabezado local de coronilla; sin faltante'}
 }else{Assert ($d.result -eq 'exacto_normalizado' -and $d.local_norm_sha256 -ceq $d.source_norm_sha256) 'exact match';'cotejo exacto normalizado'}
 $d|Add-Member -NotePropertyName assessment -NotePropertyValue $decision
 $d|Add-Member -NotePropertyName source_scope -NotePropertyValue $historical[$d.id]
 $d|Add-Member -NotePropertyName candidate -NotePropertyValue 'none; preserve asset'
 $rows+=$d
}
foreach($c in $comb){
 $group=@($rows|Where-Object {$_.id -eq $c.id -and $_.lang -eq $c.lang})
 Assert ($group.Count -eq 9 -and ($group.day -join ',') -eq '1,2,3,4,5,6,7,8,9') 'combination coverage'
 $c|Add-Member -NotePropertyName proposal -NotePropertyValue $(if($c.id -eq '002'){'variante_rubrica_documentada_pendiente_derechos'}else{'cotejo_exacto_testigo_moderno_pendiente_derechos'})
 $c|Add-Member -NotePropertyName source_scope -NotePropertyValue $historical[$c.id]
 $c|Add-Member -NotePropertyName candidate -NotePropertyValue 'none; preserve asset'
 $c|Add-Member -NotePropertyName integral_certified -NotePropertyValue 'no'
}
$rows|Export-Csv (Join-Path $Stage 'assessment-days.csv') -Encoding UTF8 -NoTypeInformation
$comb|Export-Csv (Join-Path $Stage 'assessment-combinations.csv') -Encoding UTF8 -NoTypeInformation
Write-Output 'PASS 72 assessed days, eight proposals, no candidate text.'
