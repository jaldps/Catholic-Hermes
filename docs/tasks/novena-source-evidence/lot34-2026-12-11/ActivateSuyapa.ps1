param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$asset='app/src/main/assets/novenas/270.json'
$candidate='docs/tasks/novena-restoration-r2-candidates/270-suyapa-2026-with-2025-preparatory.json'
$index='app/src/main/assets/novenas/index.json'
$prov='app/src/main/assets/novenas/provenance/new-d.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fixture='app/src/test/resources/novena-body-hashes.json'
$oldHash='fdfc39b06e81fd6fda8080297532151a826ded0cfea4ebc7f01f7f899e2c6594'
$candidateHash='a2e511f051825d6c09f2455e9f6e8fa9c5c49f5ec9f4d1a1b8e15e72c97b6c31'
$id='novena-a-nuestra-senora-de-suyapa'
function ReadText($path){[IO.File]::ReadAllText((Resolve-Path $path).Path,$utf8)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x | ConvertTo-Json -Depth 20 -Compress}
function L($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
function Once([string]$s,[string]$old,[string]$new){if([regex]::Matches($s,[regex]::Escape($old)).Count -ne 1){throw "Unexpected replacement $($old.Substring(0,[Math]::Min(80,$old.Length)))"};$s.Replace($old,$new)}
if((Get-FileHash $asset).Hash.ToLowerInvariant() -ne $oldHash -or (Get-FileHash $candidate).Hash.ToLowerInvariant() -ne $candidateHash -or (Get-FileHash $matrix).Hash.ToLowerInvariant() -ne '6842523995fdb5294c49ef6ad0c16cdc1c813be087f6c623179f3956525ab586'){throw 'Input hash mismatch'}
$n=(ReadText $candidate)|ConvertFrom-Json
$before=(ReadText $asset)|ConvertFrom-Json
if($n.days.Count -ne 9 -or $before.days.Count -ne 9){throw 'Day count'}
$a=(Json $n)|ConvertFrom-Json
$longNote=L 'Edición compuesta: oración preparatoria extensa atestiguada en 2025 y jornadas del folleto de Suyapa Medios de 2026. Las traducciones EN/PT son propias; las lecturas bíblicas ES no identifican versión. Las oraciones marianas finales se ofrecen cada día. La nota doctrinal Mater Populi fidelis (4-11-2025) es del Dicasterio para la Doctrina de la Fe, aprobada por León XIV; se conserva su selección impresa, no una transcripción del documento íntegro. Morenita es una advocación afectuosa; catracha significa hondureña y trigueña alude a su tez morena. La intercesión de María depende de Cristo y no garantiza resultados.' 'Composite edition: the longer preparatory prayer attested in 2025 and the daily texts of the 2026 Suyapa Medios booklet. English and Portuguese are our own translations; the Spanish Bible version is unidentified. The closing Marian prayers are supplied each day. Mater Populi fidelis (4 November 2025) is a doctrinal note of the Dicastery for the Doctrine of the Faith, approved by Leo XIV; the printed selection is retained, not a transcription of the full document. Morenita is an affectionate title; catracha means Honduran and trigueña refers to her brown complexion. Mary’’s intercession depends on Christ and does not guarantee outcomes.' 'Edição composta: oração preparatória extensa atestada em 2025 e jornadas do folheto Suyapa Medios de 2026. EN/PT são traduções próprias; a versão bíblica ES não está identificada. As orações marianas finais são oferecidas diariamente. Mater Populi fidelis (4-11-2025) é nota doutrinal do Dicastério para a Doutrina da Fé, aprovada por Leão XIV; conserva-se a seleção impressa, não uma transcrição do documento integral. Morenita é uma invocação afetuosa; catracha significa hondurenha e trigueña refere-se à sua tez morena. A intercessão de Maria depende de Cristo e não garante resultados.'
$short=L 'La intercesión de María depende de Cristo y no garantiza resultados.' 'Mary’’s intercession depends on Christ and does not guarantee outcomes.' 'A intercessão de Maria depende de Cristo e não garante resultados.'
$special=@{7=(L 'La reflexión y las peticiones se asignan a este día por su correspondencia con la lectura, aunque las páginas 16 y 17 del folleto original aparecen invertidas.' 'The reflection and petitions belong to this day by their correspondence with the reading, although pages 16 and 17 of the original booklet appear in reverse order.' 'A reflexão e as preces pertencem a este dia por corresponderem à leitura, embora as páginas 16 e 17 do folheto original apareçam invertidas.');8=(L 'Las personas que viven con una adicción merecen dignidad, acompañamiento y atención profesional; la oración no reemplaza el tratamiento.' 'People living with addiction deserve dignity, support and professional care; prayer does not replace treatment.' 'Pessoas que vivem com dependência merecem dignidade, acompanhamento e atenção profissional; a oração não substitui tratamento.')}
for($i=0;$i -lt 9;$i++){
  $d=$i+1;$day=$a.days[$i]
  if($day.dayNumber -ne $d -or $before.days[$i].dayNumber -ne $d){throw 'Day sequence'}
  foreach($lang in 'es','en','pt'){
    $day.editorialNote.$lang=if($d -eq 1){$longNote.$lang}else{$short.$lang}
    if($special.ContainsKey($d)){$day.editorialNote.$lang+=' '+$special[$d].$lang}
    if($day.prayer.$lang -cne $n.days[$i].prayer.$lang){throw 'Body changed'}
  }
  if($d -eq 1){$day.editorialSourceUrl='https://www.yumpu.com/es/document/view/70905429/novena-suyapa-2026'}
  if(!$day.editorialNoteBeforePrayer){throw 'Context disabled'}
  $reverse=(Json $day)|ConvertFrom-Json;$reverse.editorialNote=$n.days[$i].editorialNote
  if((Json $reverse) -cne (Json $n.days[$i])){throw 'Unexpected day metadata change'}
}
$body=((($a|ConvertTo-Json -Depth 20) -replace '\r\n',"`n").TrimEnd()+"`n")
$newHash=Sha $body
$desc=L 'Nueve días por la paz y la reconciliación de Honduras, según el folleto de Suyapa de 2026, con la oración preparatoria extensa de 2025.' 'Nine days for peace and reconciliation in Honduras, following the 2026 Suyapa booklet with the longer preparatory prayer from 2025.' 'Nove dias pela paz e reconciliação de Honduras, conforme o folheto de Suyapa de 2026, com a oração preparatória extensa de 2025.'
$idx=ReadText $index;$idx0=$idx|ConvertFrom-Json;$entry=@($idx0|Where-Object id -eq $id)
if($entry.Count -ne 1 -or $entry[0].bodyFile -ne '270.json'){throw 'Index identity'}
$idx2=$idx
foreach($lang in 'es','en','pt'){$idx2=Once $idx2 ($entry[0].description.$lang | ConvertTo-Json -Compress) ($desc.$lang|ConvertTo-Json -Compress)}
$idx1=$idx2|ConvertFrom-Json;$e=@($idx1|Where-Object id -eq $id)[0];$e.description=$entry[0].description
if((Json $idx1) -cne (Json $idx0)){throw 'Index other changes'}
$pr=ReadText $prov;$pr0=$pr|ConvertFrom-Json
$matches=[regex]::Matches($pr,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if($matches.Count -ne 1){throw 'Provenance block not unique'}
$prOld=$matches[0].Value;$p=$prOld|ConvertFrom-Json
$p.origin=L 'Edición compuesta ratificada el 11-12-2026: jornadas de Novena a la Virgen de Suyapa, Suyapa Medios, 2026, 279.º aniversario, con preparatoria extensa atestiguada en la edición de 2025. ES: transcripción del expediente; EN/PT: traducciones propias, no oficiales. Los cierres marianos se repiten los nueve días. No se atribuye la forma compuesta al folleto 2026. Permisos declarados por el propietario del proyecto; documentación individual no inspeccionada.' 'Composite edition ratified 11 December 2026: daily texts from Novena a la Virgen de Suyapa, Suyapa Medios, 2026, 279th anniversary, with the longer preparatory prayer attested in 2025. Spanish transcription from the dossier; English and Portuguese are our own translations, not official versions. Marian closing prayers recur all nine days. The composite form is not attributed to the 2026 booklet. Permissions declared by the project owner; individual documents not inspected.' 'Edição composta ratificada em 11-12-2026: jornadas da Novena a la Virgen de Suyapa, Suyapa Medios, 2026, 279.º aniversário, com preparatória extensa atestada em 2025. ES: transcrição do expediente; EN/PT: traduções próprias, não oficiais. As orações marianas finais repetem-se nos nove dias. A forma composta não é atribuída ao folheto de 2026. Autorizações declaradas pelo titular do projeto; documentos individuais não inspecionados.'
foreach($lang in 'es','en','pt'){$p.history.$lang=$p.history.$lang -replace ' (?:Revisión|Review|Revisão) 2026-12-09:.*$',''}
$p.pastoralNote=L 'Mater Populi fidelis es una nota del Dicasterio para la Doctrina de la Fe aprobada por León XIV; el folleto conserva extractos. María intercede subordinada a Cristo (CEC 970). El relato del hallazgo pertenece a la tradición piadosa; no se garantiza un resultado.' 'Mater Populi fidelis is a note of the Dicastery for the Doctrine of the Faith approved by Leo XIV; the booklet contains extracts. Mary intercedes in dependence on Christ (CCC 970). The finding account belongs to pious tradition; no outcome is guaranteed.' 'Mater Populi fidelis é nota do Dicastério para a Doutrina da Fé aprovada por Leão XIV; o folheto contém trechos. Maria intercede subordinada a Cristo (CIC 970). O relato do achado pertence à tradição piedosa; não se garante resultado.'
$p.sources=@('Suyapa Medios, Novena a la Virgen de Suyapa 2026, folleto del 279 aniversario. https://www.yumpu.com/es/document/view/70905429/novena-suyapa-2026','Suyapa Medios, publicación de la novena 2025. https://www.suyapamedios.hn/blog/actualidad-4/novena-a-la-virgen-de-suyapa-2025-7534','Novena a la Virgen de Suyapa 2025, testigo textual de la oración preparatoria. https://www.studocu.com/latam/document/universidad-pedagogica-nacional-francisco-morazan/lectoescritura/novena-a-la-virgen-de-suyapa-2025-oraciones-y-reflexiones-diarias/129988115','Dicasterio para la Doctrina de la Fe, Mater Populi fidelis, 4-11-2025. https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_ddf_doc_20251104_mater-populi-fidelis_sp.html','Catecismo de la Iglesia Católica, 970. https://www.vatican.va/archive/catechism_sp/p123a9p6_sp.html')
$nl=if($pr.Contains("`r`n")){"`r`n"}else{"`n"}
$prNew=(($p|ConvertTo-Json -Depth 20) -split '\r?\n' | ForEach-Object {'  '+$_}) -join $nl
$pr2=Once $pr $prOld $prNew
$pr1=$pr2|ConvertFrom-Json
if((Json @($pr1|Where-Object id -ne $id)) -cne (Json @($pr0|Where-Object id -ne $id))){throw 'Other provenance changed'}
$m=ReadText $matrix;$rows=@($m|ConvertFrom-Csv);$m2=$m
foreach($r in @($rows|Where-Object archivo -eq '270.json')){
  $lang=$r.idioma;$match=[regex]::Match($m,'(?m)^"270\.json","'+$id+'","'+$lang+'",[^\r\n]*')
  if(!$match.Success -or $r.sha256_candidato -ne $oldHash){throw 'Matrix row mismatch'}
  $r.estado_trabajo='edicion_compuesta_ratificada_pendiente_validacion_integral'
  $r.origen_registrado=$p.origin.$lang;$r.fuentes_registradas=$p.sources -join ' ; '
  $r.accion_siguiente+=' | Lote 34: edición compuesta ratificada 2025/2026, preparada en lote 32 e incorporada a R2. Cotejo integral y permisos individuales pendientes; véase lote 34.'
  $r.sha256_candidato=$newHash
  $m2=Once $m2 $match.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv)
if($r2.Count -ne 792 -or @($r2|Where-Object { $_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado'}).Count){throw 'Matrix invariant'}
if((Json @($r2|Where-Object archivo -ne '270.json')) -cne (Json @($rows|Where-Object archivo -ne '270.json'))){throw 'Other matrix rows changed'}
$f=ReadText $fixture;$f2=Once $f $oldHash $newHash
$result=$body|ConvertFrom-Json
for($i=0;$i -lt 9;$i++){foreach($l in 'es','en','pt'){if($result.days[$i].prayer.$l -cne $n.days[$i].prayer.$l){throw 'Serialization changed text'}}}
Write-Host "270 SHA=$newHash; matrix SHA=$(Sha $m2); 27 exact prayer bodies, one description, one provenance, three matrix rows and one fixture; other objects preserved."
if($Apply){foreach($pair in @(@($asset,$body),@($index,$idx2),@($prov,$pr2),@($matrix,$m2),@($fixture,$f2))){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $pair[0]),$pair[1],$utf8)}}
