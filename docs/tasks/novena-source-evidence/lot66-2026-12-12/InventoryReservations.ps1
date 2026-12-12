param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$root='docs/tasks/novena-source-evidence';$dir="$root/lot66-2026-12-12";$prev="$root/lot65-2026-12-12";$assets='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Csv($p,$rows){$v=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;if($Write -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$v,$u)};if((ReadText $p) -cne $v){throw "inventory mismatch $p"};"$p $(Hash $p)"}
$qpath="$root/lot56-2026-12-12/acciones-32.csv"
if((Hash $qpath) -ne '2805a86be24aabcf1ae754129fc1ec36899eb2c98c80aa2e78b9c6b3c890bff0'){throw 'historic queue'}
$q=@(Import-Csv $qpath -Encoding UTF8)
if($q.Count -ne 32 -or @($q|Group-Object archivo,idioma|? Count -ne 1).Count -or @($q|? estado -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -ne 18 -or @($q|? estado -eq 'enlace_completo_texto_local_abreviado').Count -ne 14){throw 'queue'}
function HistoricalText($path){
 $current=ReadText $path
 $transitions=@{
  'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'=@('fa0d3205942e60d794260da5fb1133deef0d48f9e30941f0f46dc7a0bd36d294','d0cfcede8934a0223bf1b00b40c3ab66278aee20903ac62e7e42809c6c740111')
  'app/src/main/assets/novenas/024.json'=@('846e35bd701ff6cf43d54805c5705b3faad01b74ac144728d07eb4f7c83d062e','720fc57cd180a73b08acb2f1b148c77eff4523fbb64f60c2b4cb4039461023c5')
  'app/src/main/assets/novenas/255.json'=@('4e8100a5bcdb37271127a68cfdf1cb8982783acf635319de34baff0043dba1e2','1c7c01b96c345035f1680767822c0baecf2446f957fde299d6fb6d583d5a8d24')
  'app/src/main/assets/novenas/152.json'=@('4c61ffa26fb108721463a5977e50fefa9dd33381d21d9ae690c850d1d0516204','ed98d2161bd4386daf9fc3a5033459dc796fd3448e9939afdf346f962fe2eed0')
  'app/src/main/assets/novenas/242.json'=@('d8cace3604433843fe288c95b935fee03dbf980f2d5f0120769ec8b1d2bfdcb4','fa693a60032362e9de9f9a849001e32f12f4cdf94efb44c04af64eb61d60c65a')
 }
 $accepted=@()
 if($transitions.ContainsKey($path)){$accepted+= $transitions[$path][0]}
 if($path -eq 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'){$accepted+='861d6324c86c2ed254c8c31cccedce2c33a24327dad730d0bfe473ecca1503a8'}
 if($path -eq 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'){$accepted+='e5d15c8b70c5f3c86b19f5d9bf0682a1e16824bc6f7b381eaeabb5cf0ff1390d'}
 if($path -eq 'app/src/main/assets/novenas/152.json'){$accepted+='22920ff796f4c6b94c4b955432ce0bfd7596ef1163f736342b6356e3822eeebd'}
 if($transitions.ContainsKey($path) -and (Sha $current) -cin $accepted){
  [Console]::OutputEncoding=$u;$OutputEncoding=$u
  $old=@(git show "e608dbed6fe4f245a02a85bb22b338acda7da8e4:$path")
  if($LASTEXITCODE -ne 0){throw "historic blob $path"}
  $text=($old -join $nl)+$nl
  if($path -in @('app/src/main/assets/novenas/152.json','app/src/main/assets/novenas/242.json')){$text=$old -join $nl}
  if((Sha $text) -cne $transitions[$path][1]){throw "historic hash $path"}
  return $text
 }
 $current
}
$matrix=@((HistoricalText 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv')|ConvertFrom-Csv)
$excluded=@('012.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json')
$doc=@()
foreach($r in $q|Sort-Object archivo,idioma){
 if($r.archivo -in $excluded -or (Hash "$assets/$($r.archivo)") -ne $r.sha256 -or $r.permiso -ne 'no_inspeccionado'){throw 'queue asset'}
 $mr=@($matrix|?{$_.archivo -eq $r.archivo -and $_.idioma -eq $r.idioma})
 if($mr.Count -ne 1 -or $mr[0].permiso_documental_previo -ne 'no_inspeccionado' -or $mr[0].verificado_integral -ne 'no_certificado'){throw 'matrix state'}
 $extra=switch($r.archivo){
 '033.json'{'Folleto parroquial 2021 p.2: D4 distinto de D5; adaptación atribuida a Larkin, sin edición original ni licencia. Ver documentary-followup.md.'}
 '122.json'{'D8: no folio suficiente de la misma edición; variantes de pronombre/puntuación. Lotes 49–61; no reabrir sin nuevo folio y derechos.'}
 '195.json'{'La segunda oración de fiesta no se identifica con la novena histórica Quinn 1925. Lotes 49–61; exigir edición y permiso de esa fórmula.'}
 '189.json'{if($r.idioma -eq 'en'){'D4/D8/D9: particulares modernos, falta edición y permiso, D9 requiere examen pastoral.'}else{'D5: súplica vocacional, variantes 1/3/10 AM. Falta testigo íntegro concordante y reutilizable.'}}
 '161.json'{'El facsímil Lallemant 1859 pertenece a otra familia. Exigir testigo íntegro de la súplica moderna y su permiso.'}
 default{'Sin nuevo testigo suficiente en este lote; conservar requisito individual histórico.'}
 }
 $doc+=[pscustomobject][ordered]@{file=$r.archivo;id=$mr[0].id;lang=$r.idioma;status=$r.estado;asset_sha256=$r.sha256;permission=$r.permiso;certification=$mr[0].verificado_integral;witnesses=$r.testigos;historical_evidence=$r.evidencia;blocker_and_reconsideration=$r.accion;followup=$extra}
}
Csv "$dir/documentary-reservations.csv" $doc

if((Hash "$prev/outside-counter-inventory.csv") -ne '69f22476781bcb06617c6d74f624547266a19033181ebfa91bfd8c509ad0e213' -or (Hash "$prev/duration-coverage.csv") -ne '31d2e8db029ed6d80059ad6facf7bc501d06c6fe8b29f49815d8628995fd610d'){throw 'lot65 inventories'}
$outside=@(Import-Csv "$prev/outside-counter-inventory.csv" -Encoding UTF8)
$reserved=@(Import-Csv "$prev/duration-coverage.csv" -Encoding UTF8|? status -eq 'reserved')
$pairs=$outside+$reserved
if($pairs.Count -ne 163 -or @($pairs|Group-Object file,lang|? Count -ne 1).Count){throw 'partition'}
$rules=@{
 '002.json'='Coronilla integrada y guía existente; EN/PT opciones/variantes; no duplicar ni convertir opción en obligación.'
 '009.json|en'='Tres de cada, orden no demostrado; lote 48. Requiere secuencia explícita de esta recensión.'
 '009.json|es'='Conservar fórmulas y distinción entre propia, invocaciones y Rosario; no trasladar la estructura EN.'
 '010.json|es'='Rúbrica mixta y cuatro AM previas; lote 48. Exigir distribución escrita/omitida y secuencia de cada grupo.'
 '015.json|pt'='Rúbrica de tres y particulares de otra familia; falta orden y edición reutilizable. No trasladar 015 ES/EN.'
 '016.json'='Enlace contextual exacto acreditado en lote 65; no añadir otro contador Rosario.'
 '024.json'='ES/PT decenas separadas alrededor de la meditación; EN familia distinta. No expandir ni duplicar el Rosario sin diseño y prueba específica.'
 '055.json|pt'='Identidad Nursia/Palermo; no inferir estructura de otra devoción.'
 '082.json|es'='Cuantificador compartido de PN/AM; orden no fijado.'
 '096.json|es'='Rúbrica Avemaría/Dios te Salve y propios salesianos pendientes; no duplicar ni inventar cardinalidad.'
 '099.json|es'='Cuantificador compartido de PN/AM; orden no fijado.'
 '127.json'='Variante BR aportada y revisada; conservar edición instalada, verificar alcance de derechos y decisión de familia Deeter.'
 '182.json'='Contextualización separada de protección pastoral lote 66; no es cobertura ritual.'
 '192.json|es'='Cuantificador compartido; gramática y contexto lote 63 no resuelven orden.'
 '198.json'='Contextualización separada de cuidado de la vida lote 66; no es cobertura ritual.'
 '212.json|es'='Gloria inicial sin cardinalidad y siete súplicas con Gloria; candidato gramatical condicional separado. No importar los siete Glorias EN ni añadir un ciclo parcial que sugiera completitud.'
 '215.json'='Rúbrica inicial tres PN/tres AM con Gloria; orden y cantidad de Gloria no demostrados; oración de ofrecimiento de nueve AM no determina ubicación de la recitación. Candidato Vanegas Arroyo no activado por decisión rectora: requiere decisión de familia y orden, notas y revisión. No alterar el activo.'
 '232.json'='Suspensión histórica estable: 144 jornadas, ID y progreso intactos; no activar ni contabilizar como cobertura.'
 '238.json'='275 jornadas; opciones no obligatorias; EN/PT reserva inventariada, ES fuera. Requiere estructura y alcance explícitos por idioma y edición.'
 '255.json'='Rúbrica D1 de tres PN y tres AM; orden no fijado, no generalizar a D2–9.'
 '265.json'='Magnificat cantado y conclusión PN/AM; no presumir que se ha rezado la parte cantada ni transformarla en obligación. Revisar diseño y recensión específica.'
}
# Cribado lexical, deliberadamente no certificación de ausencia: conserva huella
# íntegra por día y anclas candidatas, no extrae conclusiones rituales de prosa.
$rx='(?i)(?:\b(?:rez[aáe]|rezar|reze|reza-se|recite|say|pray|repeat|repetir|recitar|rezam|rezan|diga|dizer|se canta|canta-se)\b.{0,70}\b(?:padre\s?nuestro|pai[- ]nosso|our father|hail mary|hail marys|ave[- ]?mar[ií]a[s]?|gloria|glória|glory be|ros[aá]ri[oy]|rosário|chaplet|coronilla|coroinha|magnificat|veces|vezes|times)\b|\b(?:one|three|seven|nine|ten|once|twice|[12379]|un[ao]?|tres|siete|nueve|uma|três|sete|nove|diez|dez)\s+(?:padre\s?nuestro|pai[- ]nosso|our father|hail mary|hail marys|ave[- ]?mar[ií]a[s]?|gloria|glória|glory be)\b|\b(?:gloria|glória|glory be|hail mary|our father|ave[- ]?mar[ií]a|padre\s?nuestro|pai[- ]nosso)\b.{0,35}\b(?:once|twice|times|vezes|veces|vez)\b)'
$out=@();$dayEvidence=@()
foreach($g in $pairs|Group-Object file|Sort-Object Name){
 if($g.Name -in $excluded){throw 'excluded'}
 $raw=HistoricalText "$assets/$($g.Name)";$a=$raw|ConvertFrom-Json
 foreach($r in $g.Group|Sort-Object lang){
  $k="$($r.file)|$($r.lang)";$l=$r.lang
  $m=@($matrix|?{$_.archivo -eq $r.file -and $_.idioma -eq $l})
  if($m.Count -ne 1 -or $m[0].id -cne $r.id -or $a.days.Count -ne [int]$r.actual_days -or $m[0].sha256_candidato -ne (Sha $raw)){throw "identity $k"}
  $hits=0
  foreach($d in $a.days){
   $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
   $anchors=@(for($j=0;$j -lt $p.Count;$j++){if($p[$j] -match $rx){$j}})
   $hits+=$anchors.Count
   $dayEvidence+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$l;day=$d.dayNumber;paragraphs=$p.Count;body_sha256=Sha ($p -join ($nl+$nl));candidate_anchors=$anchors -join ';'}
  }
  $decision=if($rules.ContainsKey($k)){$rules[$k]}elseif($rules.ContainsKey($r.file)){$rules[$r.file]}elseif($hits){'Coincidencia lexical que requiere inspección de todo el cuerpo: no es prueba de rúbrica ni de secuencia.'}else{'Sin coincidencia en este cribado lexical acotado. No presupone ausencia de otras rúbricas, ni defecto, ni certificación; requiere cotejo específico si aparece evidencia nueva.'}
  $out+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$l;actual_days=$r.actual_days;inventory_status=$r.status;candidate_hits=$hits;asset_sha256=Sha $raw;matrix_status=$m[0].estado_trabajo;permission=$m[0].permiso_documental_previo;certification=$m[0].verificado_integral;decision=$decision;matrix_next=$m[0].accion_siguiente}
 }
}
if($out.Count -ne 163 -or @($dayEvidence|Group-Object file,lang,day|? Count -ne 1).Count -or $dayEvidence.Count -ne ($out|Measure-Object actual_days -Sum).Sum){throw 'residual counts'}
Csv "$dir/residual-pairs.csv" $out
Csv "$dir/residual-day-hashes.csv" $dayEvidence
"Documentary 18+14; outside=161, reserved=2, day-language scan=$($dayEvidence.Count), no new ritual accreditation."
