param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot67-2026-12-12';$old='docs/tasks/novena-source-evidence/lot66-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Csv($p,$rows){$v=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;if($Write -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$v,$u)};if((ReadText $p) -cne $v){throw "mismatch $p"}}
$decisions=@{
 '002.json|en'='Guía de Coronilla ya existente; p13/14 invocación y p18–20/19–21 cuentas y cinco decenas de una misma Coronilla. No duplicar la guía ni hacer obligatoria una fórmula facultativa.'
 '002.json|es'='PN/AM ya escritos p6/7; p11 conclusión de cinco decenas con tres invocaciones; Coronilla existente, no añadir ciclo aislado.'
 '002.json|pt'='Guía de Coronilla existente; p13/14 invocación y p18/19 repetición de pasos; no duplicar ni inferir obligación.'
 '003.json|es'='Avemaría íntegra única p6, p5 oración precedente y p7 signación. Candidato concreto de registro escrito, sin expansión; comprobar de modo independiente el precedente EN y las nueve jornadas.'
 '009.json|en'='p7 tres de cada PN/AM/Gloria sin orden explícito entre grupos. Mantener reserva de secuencia, no elegir FHG repetido por analogía.'
 '015.json|pt'='p4,7,9 versículo y respuesta escritos; p5 cuantificador compartido PN/AM/Gloria. No inferir orden; conservar reserva de recensión y fuente de propios.'
 '016.json|en'='p21–24 fórmulas del Rosario; p25 cinco decenas y p27 respuesta ya escrita. Enlace contextual acreditado 65, no cobertura ritual nueva.'
 '016.json|pt'='p21–24 fórmulas del Terço; p25 repetición y p27 respuesta escrita. Enlace contextual acreditado 65, no cobertura ritual nueva.'
 '055.json|pt'='p7 PN/AM/Gloria; reserva de identidad Nursia/Palermo. No activar regla por otra devoción.'
 '077.json|es'='p47/48 y p52/53 versículos y respuestas escritos completos; las tres invocaciones y letanía precedentes se conservan. Sin recitación omitida demostrada; estudiar legibilidad de siglas sin corregir el cuerpo.'
 '082.json|es'='p10 cuantificador compartido PN/AM; orden no fijado, conservar reserva.'
 '099.json|es'='p12 cuantificador compartido PN/AM en reverencia de tres favores; orden no fijado, conservar reserva.'
 '106.json|en'='p2 alabanza a Jesús de Guéranger, no Gloria Patri; falso positivo.'
 '121.json|en'='p7 versículo y respuesta íntegros dentro de un párrafo. Sin repetición omitida; legibilidad posible, no nuevo ciclo.'
 '121.json|es'='p7 versículo y respuesta íntegros dentro de un párrafo. Sin repetición omitida; legibilidad posible, no nuevo ciclo.'
 '121.json|pt'='p7 versículo y respuesta íntegros dentro de un párrafo. Sin repetición omitida; legibilidad posible, no nuevo ciclo.'
 '148.json|pt'='p6 versículo y p7 respuesta escrita seguida de colecta. No repetir colecta como respuesta; legibilidad delimitada, sin recitación adicional.'
 '185.json|en'='p24/25 versículo y respuesta restituidos y escritos; p11/12 y p13/14 ya escritos, resto de invocaciones con respuesta. No expandir ni duplicar letanía.'
 '185.json|es'='p24/25 versículo y respuesta restituidos y escritos; p11/12 y p13/14 ya escritos, resto de invocaciones con respuesta. No expandir ni duplicar letanía.'
 '185.json|pt'='p24/25 versículo y respuesta restituidos y escritos; p11/12 y p13/14 ya escritos, resto de invocaciones con respuesta. No expandir ni duplicar letanía.'
 '187.json|pt'='D5 p4 súplica en prosa por quienes se sienten indignos; falso positivo, no recitación numerada.'
 '193.json|pt'='D5 p8 narración de vida familiar y educación en oración; falso positivo, no rúbrica.'
 '223.json|en'='p21 colecta eucarística dirigida a Jesús, no fórmula común abreviada ni cuantificador.'
}
$prior=@(Import-Csv "$old/residual-pairs.csv" -Encoding UTF8)
$scan=@(Import-Csv "$dir/residual-scan-scope.csv" -Encoding UTF8)
$candidates=@(Import-Csv "$dir/residual-formula-candidates.csv" -Encoding UTF8)
$outside=@(Import-Csv "$dir/outside-counter-inventory.csv" -Encoding UTF8)
if($prior.Count -ne 163 -or $scan.Count -ne 146 -or $candidates.Count -ne 191 -or $outside.Count -ne 158){throw 'scope'}
$rows=@();$cache=@{}
foreach($r in $candidates){
 $k="$($r.file)|$($r.lang)";if(!$decisions.ContainsKey($k)){throw "unreviewed $k"}
 if(!$cache.ContainsKey($r.file)){$cache[$r.file]=ReadText "app/src/main/assets/novenas/$($r.file)"|ConvertFrom-Json}
 $d=@($cache[$r.file].days|? dayNumber -eq $r.day)
 if($d.Count -ne 1){throw 'day'}
 $p=@($d[0].prayer.($r.lang) -split '\n\s*\n'|%{$_.Trim()}|?{$_})
 if((Sha ($p -join ($nl+$nl))) -cne $r.body_sha256){throw 'candidate body'}
 $ix=@(($r.formula+','+$r.response+','+$r.rubric).Split(',')|?{$_ -ne ''}|%{[int]$_}|Sort-Object -Unique)
 if(!$ix.Count -or @($ix|?{$_ -lt 0 -or $_ -ge $p.Count}).Count){throw 'anchors'}
 $rows+=[pscustomobject][ordered]@{file=$r.file;lang=$r.lang;day=$r.day;body_sha256=$r.body_sha256;anchors=$ix -join ',';anchor_sha256=Sha ((@($ix|%{$p[$_]})) -join ($nl+$nl));decision=$decisions[$k]}
}
if(@($rows|Group-Object file,lang).Count -ne $decisions.Count -or @($rows|Group-Object file,lang,day|? Count -ne 1).Count){throw 'candidate review identity'}
$scope=@()
foreach($r in $prior){
 $k="$($r.file)|$($r.lang)"
 $sc=@($scan|?{$_.file -eq $r.file -and $_.lang -eq $r.lang})
 $o=@($outside|?{$_.file -eq $r.file -and $_.lang -eq $r.lang})
 $cr=@($rows|?{$_.file -eq $r.file -and $_.lang -eq $r.lang})
 $status=if($r.file -eq '024.json'){'manual_segments_verified'}elseif($r.file -eq '238.json' -and $r.lang -ne 'es'){'special_reserved'}elseif(!$sc.Count){'historical_reservation'}elseif($r.file -eq '016.json'){'contextual_link_verified'}elseif($cr.Count){if($k -eq '003.json|es'){'written_candidate_pending'}else{'candidate_context_reviewed'}}else{'lexical_scan_only'}
 $detail=if($decisions.ContainsKey($k)){$decisions[$k]}elseif($r.file -eq '024.json'){'Dos bloques manuales, p4 y p6, propios p5, acreditados en first; no duplicar Rosario.'}else{$r.decision}
 if($sc.Count -gt 1 -or [int]$sc[0].candidate_days -ne $cr.Count -or $o.Count -ne $(if($status -in 'manual_segments_verified','special_reserved'){0}else{1})){throw "partition $k"}
 $scope+=[pscustomobject][ordered]@{file=$r.file;lang=$r.lang;days=$r.actual_days;status=$status;scanned=[bool]$sc.Count;candidate_days=$cr.Count;decision=$detail}
}
Csv "$dir/residual-context-review.csv" $rows
Csv "$dir/residual-scope-reconciliation.csv" $scope
$scope|Group-Object status|Format-Table Name,Count -AutoSize
"191 contextual candidates; 163 historical pairs reconciled, not a declaration of exhaustive manual review"
