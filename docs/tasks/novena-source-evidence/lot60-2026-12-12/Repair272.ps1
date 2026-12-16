param([switch]$Apply,[switch]$Verify,[string]$Base)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/lot60-2026-12-12'
$asset='app/src/main/assets/novenas/272.json'
$prov='app/src/main/assets/novenas/provenance/new-d.json'
$fixture='app/src/test/resources/novena-body-hashes.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$id='novena-al-divino-nino-jesus-del-20-de-julio'
$oldHash='1f6f7708ba02965428b31333a212a743f8e7426d8e7e6b90a006e4245ea1409e'
$baseline='a3f75662260410afb2c19e488c7a41b876b01950'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x|ConvertTo-Json -Depth 30 -Compress}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
function OldText($p){
 if(!$Verify){return (ReadText $p)}
 $r=@(git show "$($baseline):$p");if($LASTEXITCODE -ne 0){throw "baseline blob $p"}
 return (($r -join $nl)+$nl)
}
if($Apply -and $Verify){throw 'choose apply or verify'}
if((git branch --show-current) -ne 'ext/novena-restoration-r2'){throw 'branch'}
if($Apply -and ($Base -notmatch '^[a-f0-9]{40}$' -or (git rev-parse HEAD) -ne $Base -or @(git diff --cached --name-only).Count)){throw 'base or staging'}
$t=ReadText "$dir/translations-272.json"|ConvertFrom-Json
$c=ReadText "$dir/context-272.json"|ConvertFrom-Json
if($t.Count -ne 9 -or ($t.day -join ',') -ne '1,2,3,4,5,6,7,8,9' -or ($c.day -join ',') -ne '4,5,8,9'){throw 'data identity'}
$raw=OldText $asset
if((Sha $raw) -ne $oldHash){throw 'asset baseline'}
$a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
$ev=@();$loci=@();$w=@{}
foreach($d in $a.days){
 $n=$d.dayNumber;$row=$t[$n-1];$before=$old.days[$n-1]
 $es=@($before.prayer.es -split '\n\n')
 $size=if($n -eq 8){22}else{21}
 if($es.Count -ne $size -or $es[7] -cne 'Reflexión' -or $es[$size-10] -cne 'Oración Comunitaria' -or $es[$size-3] -cne 'Oración Final:'){throw "Spanish structure D$n"}
 foreach($lang in 'es','en','pt'){
  $v=$before.prayer.$lang;$p=@($v -split '\n\n')
  if($d.meditation.$lang -or $d.intentionGuidance.$lang -or $d.scripture){throw 'unexpected separated fields'}
  $changes=@()
  if($lang -eq 'es'){
   if($n -eq 3){$p[$size-9]=Once $p[$size-9] 'aDios' 'a Dios';$changes+='spacing'}
   if($n -eq 6){$p[$size-2]=Once $p[$size-2] 'Te lo pedimos por Cristo Nuestro.' 'Te lo pedimos por Cristo Nuestro Señor. Amén.';$changes+='final_completion'}
   if($n -eq 7){$p[6]=Once $p[6] '(Mt. 18, 14)' '(Mt. 18, 1-4)';$changes+='scripture_reference'}
  }else{
   if($p.Count -ne 21 -or $p[7] -cne $(if($lang -eq 'en'){'Reflection'}else{'Reflexão'}) -or $p[11] -cne $(if($lang -eq 'en'){'Community prayer'}else{'Oração Comunitária'}) -or $p[18] -cne $(if($lang -eq 'en'){'Final prayer:'}else{'Oração Final:'})){throw "target structure D$n $lang"}
   if($p[12] -cne $es[$size-9] -or $p[19] -cne $es[$size-2]){throw "not the documented Spanish leakage D$n $lang"}
   $tr=$row.$lang
   foreach($field in 'community','final'){
    $at=if($field -eq 'community'){12}else{19}
    $new=$tr.$field
    if($n -eq 6 -and $field -eq 'final'){$new+=' '+$(if($lang -eq 'en'){'Amen.'}else{'Amém.'})}
    if(!$new -or $new -ceq $p[$at]){throw 'untranslated field'}
    $loci+=[pscustomobject][ordered]@{day=$n;lang=$lang;field=$field;source_sha256=Sha $p[$at];old_sha256=Sha $p[$at];new_sha256=Sha $new}
    $p[$at]=$new;$changes+=$field
   }
   if($n -ge 3){
    if(!$tr.reflection -or $tr.reflection -ceq $p[8]){throw 'reflection'}
    $loci+=[pscustomobject][ordered]@{day=$n;lang=$lang;field='reflection';source_sha256=Sha ($es[8..($size-13)]-join ($nl+$nl));old_sha256=Sha $p[8];new_sha256=Sha $tr.reflection}
    $p[8]=$tr.reflection;$changes+='reflection'
   }elseif($tr.PSObject.Properties.Name -contains 'reflection'){throw 'unrequested reflection'}
   if($n -eq 6 -and $lang -eq 'pt'){
    $p[6]=Once $p[6] 'os discípulos as repreendeu' 'os discípulos as repreenderam'
    $p[10]=Once $p[10] 'santo Evangelio' 'Santo Evangelho'
    $changes+='pt_grammar';$changes+='pt_spelling'
   }
   if($n -eq 7){$oldRef=if($lang -eq 'en'){'(Mt 18:14)'}else{'(Mt 18,14)'};$newRef=if($lang -eq 'en'){'(Mt 18:1-4)'}else{'(Mt 18,1-4)'};$p[6]=Once $p[6] $oldRef $newRef;$changes+='scripture_reference'}
  }
  $d.prayer.$lang=$p -join ($nl+$nl)
  $actual=@($d.prayer.$lang -split '\n\n')
  if($actual.Count -ne $(if($lang -eq 'es' -or $n -eq 8){$size}else{21})){throw "new structure D$n $lang"}
  $ev+=[pscustomobject][ordered]@{file='272.json';day=$n;lang=$lang;changes=$changes -join ';';old_prayer_sha256=Sha $v;new_prayer_sha256=Sha $d.prayer.$lang;meditation_sha256=Sha $d.meditation.$lang;intention_sha256=Sha $d.intentionGuidance.$lang}
 }
 $note=@($c|? day -eq $n)
 if($note.Count){
  foreach($k in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer','editorialSourceUrl'){if($d.PSObject.Properties.Name -contains $k){throw "existing field $k"}}
  $d|Add-Member NoteProperty editorialNote ([pscustomobject][ordered]@{es=$note[0].es;en=$note[0].en;pt=$note[0].pt})
  $d|Add-Member NoteProperty editorialSourceUrls $note[0].urls
  $d|Add-Member NoteProperty editorialNoteBeforePrayer $true
 }
}
if($loci.Count -ne 50 -or @($loci|? field -eq 'reflection').Count -ne 14 -or @($loci|? field -eq 'community').Count -ne 18 -or @($loci|? field -eq 'final').Count -ne 18 -or $ev.Count -ne 27){throw 'loci'}
$new=(Json $a)+$nl;$rev=$new|ConvertFrom-Json
foreach($d in $rev.days){$d.prayer=$old.days[$d.dayNumber-1].prayer;foreach($k in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer'){$d.PSObject.Properties.Remove($k)}}
if((Json $rev) -cne (Json $old)){throw 'semantic reversal'}
$nh=Sha $new;$w[$asset]=$new
$raw=OldText $prov
$hit=[regex]::Match($raw,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$hit.Success){throw 'provenance'}
$o=$hit.Value|ConvertFrom-Json;$o0=$hit.Value|ConvertFrom-Json
$revision=[ordered]@{
 es=' Revisión interna 12-XII-2026: se corrigen 36 bloques no traducidos y 14 reflexiones desplazadas EN/PT a partir del español local; D3 espaciado, D6 cierre corroborado por otra página de la misma editorial, D7 Mt 18,1-4; dos erratas PT D6. Notas pastorales previas en D4, D5, D8 y D9. No se cambia de recensión ni se acredita autorización de publicación.'
 en=' Internal review 12 December 2026: 36 untranslated blocks and 14 displaced EN/PT reflections corrected from the local Spanish text; D3 spacing, D6 ending corroborated by another page of the same publisher, D7 Mt 18:1-4; two PT errors in D6. Separate prior pastoral notes on D4, D5, D8 and D9. No change of recension or evidence of permission to publish.'
 pt=' Revisão interna 12-XII-2026: corrigidos 36 blocos não traduzidos e 14 reflexões deslocadas EN/PT a partir do espanhol local; D3 espaçamento, D6 conclusão corroborada por outra página da mesma editora, D7 Mt 18,1-4; duas erratas PT D6. Notas pastorais prévias em D4, D5, D8 e D9. Não se muda de recensão nem se comprova autorização de publicação.'
}
$o.origin.es=$o.origin.es.Replace('ES: transcripción fiel; EN/PT: traducción fiel.','ES: transcripción revisada; EN/PT: traducciones parcialmente cotejadas.')+$revision.es
$o.origin.en=$o.origin.en.Replace('ES: faithful transcription; EN/PT: faithful translation.','ES: reviewed transcription; EN/PT: partially checked translations.')+$revision.en
$o.origin.pt=$o.origin.pt.Replace('ES: transcrição fiel; EN/PT: tradução fiel.','ES: transcrição revista; EN/PT: traduções parcialmente cotejadas.')+$revision.pt
$sources=@('https://www.ewtn.com/es/catolicismo/devociones/divino-nino-jesus-15220','https://bible.usccb.org/bible/matthew/18','https://www.vatican.va/archive/catechism_sp/p3s1c1a8_sp.html')
foreach($note in $c){foreach($l in 'es','en','pt'){$sources+=@($note.urls.$l)}}
$o.sources=@($o.sources)+@($sources|Select-Object -Unique)
$out=Once $raw $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
if((Json @(($out|ConvertFrom-Json)|? id -ne $id)) -cne (Json @(($raw|ConvertFrom-Json)|? id -ne $id))){throw 'unrelated provenance'}
$o.origin=$o0.origin;$o.sources=$o0.sources
if((Json $o) -cne (Json $o0)){throw 'provenance reversal'}
$w[$prov]=$out
$w[$fixture]=Once (OldText $fixture) $oldHash $nh
$m0=OldText $matrix
if((Sha $m0) -ne '4532921c64a1906567507d1685eba4cdba92e381fe31114d78f43c410deb96bf'){throw 'matrix baseline'}
$rows=@($m0|ConvertFrom-Csv);$m2=$m0
$origin=@(($out|ConvertFrom-Json)|? id -eq $id)[0].origin
foreach($r0 in @($rows|? archivo -eq '272.json')){
 $r=(Json $r0)|ConvertFrom-Json
 if($r.sha256_candidato -ne $oldHash -or $r.id -ne $id){throw 'matrix identity'}
 $r.sha256_candidato=$nh;$r.origen_registrado=$origin.($r.idioma)
 $r.fuentes_registradas+=' ; '+(($sources|Select-Object -Unique)-join ' ; ')
 $r.accion_siguiente+=' | Lote 60: corrección interna de 50 bloques EN/PT, dos erratas PT D6, cierre D6 y cita D7; notas previas D4/5/8/9. Cotejo parcial de la misma recensión, derechos EWTN y bíblicos pendientes; no certificación integral.'
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'matrix row'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$rows2=@($m2|ConvertFrom-Csv)
if($rows2.Count -ne 792 -or @($rows2|? archivo -eq '272.json').Count -ne 3 -or @($rows2|? {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariants'}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if(!($rows[$i].archivo -eq '272.json' -and $k -in @('sha256_candidato','origen_registrado','fuentes_registradas','accion_siguiente')) -and $rows[$i].$k -cne $rows2[$i].$k){throw 'unrelated matrix'}}}
$w[$matrix]=$m2
$w["$dir/body-evidence.csv"]=(($ev|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$w["$dir/loci-evidence.csv"]=(($loci|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 "$k $(Sha $w[$k])"
 if($Verify -and (ReadText $k) -cne $w[$k]){
  # The lot 63 verifier reconstructs these two exact successors from lot 62.
  # Preserve the historical result by additionally matching the lot 60 blob.
  $successor=@{$fixture='667f7875a41da770ca3d7784f327e8ce67350cc0f06742df863aff9e85dc0fdc';$matrix='39c73fb561d90bd03320c8d3fa7e8452e0b13129ad95bff15d1e5144057b4e33'}
  # Lot 66 reconstructs its successor from the committed lot 64 base.
  $lot66=@{$fixture='1d752c1cbe3403a2ed28aca5d8be1cd1477952e6f796ca7700f7886049b201ad';$matrix='d0cfcede8934a0223bf1b00b40c3ab66278aee20903ac62e7e42809c6c740111'}
  $lot68=@{$fixture='43fc8316c90872b42ce140f1305e2d64715b82d2422796d8af38617ea4fb52d1';$matrix='fa0d3205942e60d794260da5fb1133deef0d48f9e30941f0f46dc7a0bd36d294'}
  $lot69=@{$fixture='201be5677db98b5332d2ee0da9a76bfe10135accad534af163a7b2b5a1ada68b';$matrix='861d6324c86c2ed254c8c31cccedce2c33a24327dad730d0bfe473ecca1503a8'}
  $lot70=@{$fixture='e90f44d32a953c8b879d1c016479684dc77653f710d94e7a06099474148b3e40';$matrix='e5d15c8b70c5f3c86b19f5d9bf0682a1e16824bc6f7b381eaeabb5cf0ff1390d'}
  if(!$successor.ContainsKey($k) -or (Sha (ReadText $k)) -notin @($successor[$k],$lot66[$k],$lot68[$k],$lot69[$k],$lot70[$k])){throw "verification mismatch $k"}
  $historic=@(git show "0101343998679f48cc6eb316333cd130db5c90c0:$k")
  if($LASTEXITCODE -ne 0 -or (($historic -join $nl)+$nl) -cne $w[$k]){throw "historic verification mismatch $k"}
 }
}
if($Apply){foreach($k in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}}
"272: 50 translated/reassigned loci; 27 body evidence rows; 4 prior pastoral notes; 792 matrix rows; permission and integral certification unchanged."
