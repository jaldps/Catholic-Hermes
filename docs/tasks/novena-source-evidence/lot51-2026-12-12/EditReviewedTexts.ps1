param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot51-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x|ConvertTo-Json -Compress -Depth 30}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne '0de6cf4be65287ac5957fe9f5cca848fc90ade34' -or (git diff --cached --name-only)){throw 'checkout baseline'}
$writes=@{}
$oldHashes=@{'009.json'='8f10c46fef2e1e2091dd7b3b36d5d82c64a2b60a35a8a96be96fb30794276e64';'200.json'='065a9c68b562b64a9a2052a7642eafab13f314b8c285cb091a46728d74ffd13d'}
$notes=[ordered]@{
 es='El mensaje de Fátima es una revelación privada reconocida que orienta hacia Cristo, no una nueva obligación de fe. María intercede; Dios concede la gracia. La oración no garantiza favores, curación ni protección temporal, ni sustituye los cuidados médicos. La penitencia y la mortificación se entienden como conversión y renuncia prudente, nunca como búsqueda de daño o aceptación de abusos. Véanse CEC 67, 1508 y 2735–2741.'
 en='The recognised private revelation of Fatima points to Christ; it does not impose a new obligation of faith. Mary intercedes; God grants grace. Prayer does not guarantee favours, healing or temporal protection, or replace medical care. Penance and mortification mean conversion and prudent self-denial, never seeking harm or accepting abuse. See CCC 67, 1508 and 2735–2741.'
 pt='A revelação privada reconhecida de Fátima orienta para Cristo, sem impor uma nova obrigação de fé. Maria intercede; Deus concede a graça. A oração não garante favores, cura ou proteção temporal, nem substitui os cuidados médicos. A penitência e a mortificação significam conversão e renúncia prudente, nunca a procura de dano ou a aceitação de abusos. Cf. CIC 67, 1508 e 2735–2741.'
}
$urls=[ordered]@{es='https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_con_cfaith_doc_20000626_message-fatima_sp.html';en='https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_con_cfaith_doc_20000626_message-fatima_en.html';pt='https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_con_cfaith_doc_20000626_message-fatima_po.html'}
$delta=' The English grammar has been corrected editorially (to live according); the 2025 witness reads to living according.'
$newHashes=@{};$evidence=@()
foreach($file in '009.json','200.json'){
 $path="$base/$file";$raw=ReadText $path
 if((Sha $raw) -ne $oldHashes[$file]){throw "asset baseline $file"}
 $a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 foreach($d in $a.days){
  if($file -eq '009.json'){
   foreach($name in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer'){
    if($d.PSObject.Properties.Name -contains $name){throw "existing $name"}
   }
   $d|Add-Member NoteProperty editorialNote ([pscustomobject]$notes)
   $d|Add-Member NoteProperty editorialSourceUrls ([pscustomobject]$urls)
   $d|Add-Member NoteProperty editorialNoteBeforePrayer $true
  }else{
   foreach($field in 'prayer','meditation'){$d.$field.en=Once $d.$field.en 'to living according' 'to live according'}
   $d.editorialNote.en+=$delta
  }
 }
 $rev=(Json $a)|ConvertFrom-Json
 foreach($d in $rev.days){
  $before=$old.days[$d.dayNumber-1]
  if($file -eq '009.json'){foreach($name in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer'){$d.PSObject.Properties.Remove($name)}}
  else{foreach($field in 'prayer','meditation'){$d.$field.en=Once $d.$field.en 'to live according' 'to living according'};$d.editorialNote.en=Once $d.editorialNote.en $delta ''}
 }
 if((Json $rev) -cne (Json $old)){throw "unexpected semantic delta $file"}
 foreach($d in $a.days){$before=$old.days[$d.dayNumber-1];foreach($l in 'es','en','pt'){
  $evidence+=[pscustomobject][ordered]@{file=$file;day=$d.dayNumber;lang=$l;old_prayer_sha256=Sha $before.prayer.$l;new_prayer_sha256=Sha $d.prayer.$l;old_meditation_sha256=Sha $before.meditation.$l;new_meditation_sha256=Sha $d.meditation.$l;intention_sha256=Sha $d.intentionGuidance.$l}
 }}
 $out=(Json $a)+$nl;$writes[$path]=$out;$newHashes[$file]=Sha $out
 if($file -eq '200.json'){
  $h=@($a.days|%{Sha ((@($_.prayer.en -split '\n\s*\n'|%{$_.Trim()}|?{$_})) -join ($nl+$nl))}|Sort-Object -Unique)
  if($h.Count -ne 1){throw 'Becket fingerprints'}
  $k='app/src/main/java/com/example/ui/screens/NovenaReviewedClosingCycles.kt'
  $writes[$k]=Once (ReadText $k) '03ea0ded1373b740dde40c510598da29dec5b2b28276f69bcba2531ab958c200' $h[0]
 }
}
$originSuffix=' The local English grammar is corrected editorially; the 2025 leaflet retains the inherited grammatical error.'
$provData=@{}
foreach($s in @(@{file='p1.json';id='novena-a-la-virgen-de-fatima'},@{file='p4.json';id='novena-a-santo-tomas-becket'})){
 $p="$base/provenance/$($s.file)";$raw=ReadText $p
 $hit=[regex]::Match($raw,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($s.id)+'",.*?^  \}(?=,?\r?$)')
 if(!$hit.Success){throw "provenance $($s.id)"}
 $o=$hit.Value|ConvertFrom-Json
 if($s.file -eq 'p1.json'){
  foreach($l in 'es','en','pt'){if($o.pastoralNote.$l){throw 'prior pastoral note'};$o.pastoralNote.$l=$notes[$l]}
  $o.sources=@($o.sources)+@($urls.Values)+@('https://www.vatican.va/archive/cathechism_po/index_new/p2s2cap1_1420-1532_po.html','https://www.vatican.va/archive/cathechism_po/index_new/p4s1cap3_2697-2758_po.html')
 }else{$o.origin.en+=$originSuffix}
 $out=Once $raw $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
 if((Json @(($out|ConvertFrom-Json)|? id -ne $s.id)) -cne (Json @(($raw|ConvertFrom-Json)|? id -ne $s.id))){throw 'other provenance'}
 $writes[$p]=$out;$provData[$s.id]=$o
}
$f='app/src/test/resources/novena-body-hashes.json';$raw=ReadText $f
foreach($file in $oldHashes.Keys){$raw=Once $raw $oldHashes[$file] $newHashes[$file]}
$writes[$f]=$raw
$m='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$m0=ReadText $m
if((Sha $m0) -ne '75f8a8088bf2e775e33fb37a026d5660d1f69d7cf775b8b38a2635ea7905ce7f'){throw 'matrix baseline'}
$m2=$m0;$rows=@($m0|ConvertFrom-Csv)
foreach($r0 in @($rows|? archivo -in @('009.json','200.json'))){
 $r=(Json $r0)|ConvertFrom-Json
 if($r.sha256_candidato -ne $oldHashes[$r.archivo]){throw 'matrix asset'}
 $r.sha256_candidato=$newHashes[$r.archivo]
 if($r.archivo -eq '009.json'){
  $r.fuentes_registradas+=' ; '+$urls[$r.idioma]+' ; CEC 67, 1508, 2735–2741'
  $r.accion_siguiente+=' | Lote 51: contexto pastoral diario; cuerpo intacto, sin nueva atribución ni permiso.'
 }elseif($r.idioma -eq 'en'){
  $r.origen_registrado=$provData[$r.id].origin.en
  $r.accion_siguiente+=' | Lote 51: corrección gramatical editorial to living according / to live according; testigo 2025 p.1 inspeccionado visualmente; no nueva restitución.'
 }
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'matrix row'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$rows2=@($m2|ConvertFrom-Csv)
if($rows2.Count -ne 792 -or @($rows2|? {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariant'}
if((Json @($rows|? archivo -notin @('009.json','200.json'))) -cne (Json @($rows2|? archivo -notin @('009.json','200.json')))){throw 'other matrix rows'}
$writes[$m]=$m2
$writes["$dir/editorial-body-evidence.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($writes.Keys|Sort-Object)){"$k $(Sha $writes[$k])"}
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$writes[$k],$u)}}
