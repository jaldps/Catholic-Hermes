param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$root='app/src/main/assets/novenas';$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-owner-historical-translations-2026-12-12";$base='d25b3fea31bbfb2919e5e79a167ee7bb215dbc67'
$mp='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fp='app/src/test/resources/novena-body-hashes.json'
function Assert($ok,$msg){if(!$ok){throw $msg}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Json($x){ConvertTo-Json -InputObject $x -Depth 60 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function One($s,$a,$b){Assert (([regex]::Matches($s,[regex]::Escape($a))).Count -eq 1) "not unique: $a";$s.Replace($a,$b)}
function Put($o,$k,$v){$o|Add-Member NoteProperty $k $v -Force}
function LT($es,$en,$pt){[pscustomobject][ordered]@{es=[string]$es;en=[string]$en;pt=[string]$pt}}
function Parts($s){@($s -split '\n\s*\n'|%{$_.Trim()}|?{$_})}
function Finger($s){Sha ((Parts $s)-join ($nl+$nl))}
function Prior($p){$s=(git show "${base}:$p"|Out-String);Assert ($LASTEXITCODE -eq 0) "prior $p";$s|ConvertFrom-Json}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2' -and (git rev-parse HEAD) -eq $base) 'branch/base'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
Assert (@(git diff --cached --name-only).Count -eq 0) 'stage'
$m=@(Import-Csv $mp -Encoding UTF8);$fi=ReadText $fp;$ix=ReadText "$root/index.json";$cat=$ix|ConvertFrom-Json;$out=@{};$changes=New-Object 'System.Collections.Generic.List[object]';$a=@{}
function Current($p){if($out.ContainsKey($p)){$out[$p]}else{ReadText $p}}
function Source($d,$l,$url){
 if(!$d.PSObject.Properties['editorialSourceUrls'] -or !$d.editorialSourceUrls){$s=[string]$d.editorialSourceUrl;Put $d editorialSourceUrls (LT $s $s $s)}
 $d.editorialSourceUrls.$l=[string]$url;Put $d editorialSourceUrl $null
}
function Note($d,$l,$s){
 if(!$d.PSObject.Properties['editorialNote'] -or !$d.editorialNote){Put $d editorialNote (LT '' '' '')}
 $d.editorialNote.$l=[string]$s
}
function Prov($id,$l,$origin,$history,$urls){
 foreach($f in Get-ChildItem "$root/provenance" -Filter '*.json'){
  $p="$root/provenance/$($f.Name)";$s=Current $p
  $h=[regex]::Match($s,'(?ms)^  \{\r?\n[ \t]+"id":[ \t]+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
  if(!$h.Success){continue}
  $v=$h.Value|ConvertFrom-Json
  if($origin){$v.origin.$l=$origin}
  if($history){$v.history.$l=$history}
  foreach($url in @($urls)){if($url -and $url -notin $v.sources){$v.sources=@($v.sources)+@($url)}}
  $out[$p]=One $s $h.Value (((ConvertTo-Json -InputObject $v -Depth 40)-split '\r?\n'|%{'  '+$_})-join $nl)
  return
 }
 throw "provenance $id"
}
function Action($n,$l,$state,$decision,$origin,$urls,$desc){
 $a["$n|$l"]=[pscustomobject]@{state=$state;decision=$decision;origin=$origin;urls=@($urls);desc=$desc}
}
function Finish($n,$old,$b){
 $p="$root/$n.json";$before=Hash $p
 $raw=if((Json $old) -ceq (Json $b)){ReadText $p}else{(Json $b)+$nl}
 $after=Sha $raw
 Assert (($old.days.dayNumber -join ',') -ceq ($b.days.dayNumber -join ',')) "identity $n"
 $out[$p]=$raw
 $entry=@($cat|? bodyFile -eq "$n.json")[0];$idx=Current "$root/index.json"
 $h=[regex]::Match($idx,'\{"id":"'+[regex]::Escape($entry.id)+'",.*?"dayNumbers":\[[0-9,]+\]\}')
 Assert $h.Success "catalog $n"
 $v=$h.Value|ConvertFrom-Json
 foreach($l in 'es','en','pt'){
  $r=@($m|?{$_.archivo -eq "$n.json" -and $_.idioma -eq $l})[0];Assert ($r.sha256_candidato -eq $before) "matrix $n"
  $r.sha256_candidato=$after
  $x=$a["$n|$l"];$cnt=0
  for($i=0;$i -lt $b.days.Count;$i++){if($old.days[$i].prayer.$l -cne $b.days[$i].prayer.$l){$cnt++}}
  if($x){
   $r.estado_trabajo=$x.state;$r.accion_siguiente=$x.decision
   if($x.origin){$r.origen_registrado=$x.origin}
   foreach($url in $x.urls){if($url -and !$r.fuentes_registradas.Contains($url)){$r.fuentes_registradas+=' ; '+$url}}
   if($x.desc){$v.description.$l=$x.desc}
   $r.informe='NOVENA-RESTORATION-R2-REPORT.md; novena-source-evidence/r2-owner-historical-translations-2026-12-12/README.md'
   $texts=@($b.days|%{$_.prayer.$l}|?{$_ -and $_.Trim()});$set=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal)
   foreach($t in $texts){[void]$set.Add($t.Trim())}
   $r.prayer_no_vacios=[string]$texts.Count;$r.prayer_distintos=[string]$set.Count
  }else{Assert ($cnt -eq 0) "unapproved body $n $l"}
  $changes.Add([pscustomobject]@{file="$n.json";lang=$l;days=$b.days.Count;changed_prayers=$cnt;before=$before;after=$after;decision=if($x){$x.decision}else{'Preserved'}})
 }
 if($before -ne $after){$out[$fp]=One (Current $fp) $before $after}
 $out["$root/index.json"]=One $idx $h.Value (Json $v)
}

$lot='app/src/main/java/com/example/ui/screens/NovenaLot61Sequences.kt'
$ext='app/src/main/java/com/example/ui/screens/NovenaExtendedReviewedBodies.kt'
$seq=Current $lot
$ex=Current $ext
$reference=ReadText "$root/132.json"|ConvertFrom-Json
foreach($n in '132','210'){
 $p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
 $f=if($n -eq '132'){'132-cartaya-es-en.json'}else{'210-vilarino-es-en.json'}
 $src=ReadText "$dir/$f"|ConvertFrom-Json
 $id=(@($cat|? bodyFile -eq "$n.json")[0]).id
 foreach($l in 'es','en'){
  $s=$src.$l;Assert ($s.days.Count -eq 9) "nine $n $l"
  $form=Parts $reference.days[0].prayer.$l
  $father=$form[6];$hail=$form[7]
  if($n -eq '210' -and $l -eq 'es'){$form=Parts $old.days[0].prayer.es;$father=$form[8];$hail=$form[9]}
  $count=if($n -eq '132'){5}else{3};$cycle=@();for($i=0;$i -lt $count;$i++){$cycle+=@($father,$hail)}
  $es=$l -eq 'es'
  $intent=if($es){'(menciona tu petición aquí…)'}else{'(mention request here…)'}
  $act=if($es){'Acto de contrición'}else{'Act of contrition'}
  $daily=if($es){'Oración particular del día'}else{'Prayer for the day'}
  for($i=0;$i -lt 9;$i++){
   $d=$b.days[$i]
   if($n -eq '132'){
    $h1=if($es){'Acto de contrición para todos los días'}else{'Act of contrition for every day'}
    $h2=if($es){'Oración para todos los días'}else{'Prayer for every day'}
    $h3=if($es){'Oración con que se han de concluir todos los días'}else{'Closing prayer for every day'}
    $parts=@($h1,$s.contrition,$h2)+@($s.common)+@($intent,$s.rubric)+$cycle+@($daily)+@(Parts $s.days[$i])+@($h3,$s.closing)
    Assert ($parts.Count -eq $(if($i -eq 6){22}else{21})) "132 structure $l $i"
    $context=if($es){'El lenguaje penitencial histórico no atribuye la enfermedad a culpa personal. La oración no garantiza la curación ni sustituye la atención médica (Jn 9,1–3; CEC 1505, 1508, 2288). Los relatos del martirio pertenecen a la tradición hagiográfica; no exigen exponerse al daño ni tolerar violencia.'}else{'Historical penitential language does not attribute illness to personal guilt. Prayer neither guarantees healing nor replaces medical care (Jn 9:1–3; CCC 1505, 1508, 2288). The martyrdom accounts belong to hagiographic tradition; they do not require exposure to harm or tolerance of violence.'}
   }else{
    $h1=if($es){'Oración para empezar todos los días'}else{'Opening prayer for every day'}
    $h2=if($es){'Oración de todos los días al Padre eterno'}else{'Daily prayer to the Eternal Father'}
    $h3=if($es){'Oración final para todos los días'}else{'Closing prayer for every day'}
    $parts=@($s.cross,$act,$s.contrition,$h1,$s.opening,$daily,$s.days[$i],$s.rubric)+$cycle+@($h2)+@($s.father)+@($intent,$h3,$s.final,$s.ant,$s.vr,$s.collect)
    Assert ($parts.Count -eq 23) "210 structure $l $i"
    $context=if($es){'La adoración al Corazón de Jesús se dirige a la persona divina del Verbo encarnado (CEC 478). La súplica queda subordinada a la voluntad de Dios; no garantiza resultados temporales. N. N. designa las personas encomendadas.'}else{'Adoration of the Heart of Jesus is directed to the divine person of the incarnate Word (CCC 478). Petitions are subject to the will of God; no temporal outcome is guaranteed. N. N. stands for the persons entrusted to prayer.'}
   }
   $d.prayer.$l=$parts -join ($nl+$nl);$d.meditation.$l=$d.prayer.$l
   $intro=if($es){'Edición histórica: transcripción propia del impreso, con ortografía y puntuación normalizadas. Las oraciones tradicionales se desarrollan por pares como disposición editorial local; la rúbrica indica las cantidades, no un orden alternado obligatorio.'}else{'Historical edition: our own translation from the Spanish print. Traditional prayers are written out in pairs as a local editorial arrangement; the rubric specifies quantities, not a mandatory alternating order.'}
   Note $d $l $(if($i -eq 0){$intro+' '+$src.source+' '+$context}else{$context})
   Source $d $l $src.url
   if($d.PSObject.Properties['editorialNoteBeforePrayerLanguages']){Put $d editorialNoteBeforePrayerLanguages @('en','es','pt')}else{Put $d editorialNoteBeforePrayer $true}
  }
  $hashes=@($b.days|%{Finger $_.prayer.$l}|Sort-Object -Unique);Assert ($hashes.Count -eq 9) "distinct $n $l"
  $at=if($n -eq '132'){6}else{7}
  $codes='FH'*$count;$indices=(($at+1)..($at+2*$count)) -join ', '
  $quoted=($hashes|%{'"'+$_+'"'}) -join ', '
  $line='    "'+$id+'|'+$l+'" to ReviewedSequence(setOf('+$quoted+'), listOf(SequenceBlock('+$at+', "'+$codes+'", listOf('+$indices+'))), emptyList(), emptyList()),'
  $rx='(?m)^    "'+[regex]::Escape("$id|$l")+'" to ReviewedSequence\([^\r\n]*'
  if($n -eq '132'){$hit=[regex]::Match($seq,$rx);Assert $hit.Success '132 guard';$seq=One $seq $hit.Value $line}
  else{
   Assert (![regex]::IsMatch($seq,$rx)) '210 guard exists'
   $seq=One $seq 'private val lot61Sequences = mapOf(' ('private val lot61Sequences = mapOf('+$nl+$line)
   $rx2='(?m)^    "'+[regex]::Escape("$id|$l")+'" to setOf\([^\r\n]*\r?\n'
   $hit=[regex]::Match($ex,$rx2);Assert $hit.Success '210 old guard';$ex=One $ex $hit.Value ''
  }
 }
 foreach($d in $b.days){
  if($n -eq '132'){$d.editorialNote.pt=$d.editorialNote.pt.Replace('ES/EN conservam suas formas anteriores.','ES e EN seguem agora a mesma edição histórica.')}
  else{$d.editorialNote.pt=$d.editorialNote.pt.Replace('A forma já presente em espanhol pertence a esta família, mas ES e EN permanecem inalterados.','ES e EN seguem agora a mesma edição histórica.')}
  Assert ($d.prayer.pt -ceq $old.days[$d.dayNumber-1].prayer.pt) 'PT unchanged'
 }
 foreach($l in 'es','en','pt'){
  $origin=if($l -eq 'es'){'Transcripción propia del impreso histórico: '+$src.source}elseif($l -eq 'en'){'Own translation from the historical Spanish print: '+$src.source}else{'Tradução própria do impresso histórico: '+$src.source}
  $desc=if($l -eq 'es'){'Edición histórica con nueve oraciones propias y oraciones comunes completas.'}elseif($l -eq 'en'){'Historical edition with nine distinct daily prayers and complete common prayers.'}else{'Edição histórica com nove orações próprias e orações comuns completas.'}
  Action $n $l 'edicion_historica_pendiente_revision' 'Edición histórica común ES/EN/PT; nueve propias; cotejo independiente pendiente; no se declara permiso ni aprobación eclesiástica.' $origin @($src.url) $desc
  Prov $id $l $origin $origin @($src.url)
 }
 Finish $n $old $b
}
$out[$lot]=$seq;$out[$ext]=$ex
$out[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$out["$dir/translation-integration.csv"]=(($changes.ToArray()|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
Assert ($m.Count -eq 792 -and ((Current $fp)|ConvertFrom-Json).Count -eq 264 -and ((Current "$root/index.json")|ConvertFrom-Json).Count -eq 264) 'cardinality'
if($Apply){foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}}
"PASS Apply=$Apply; $($out.Count) outputs; $($changes.Count) rows"
