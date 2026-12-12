param([switch]$Apply,[switch]$Verify,[switch]$ApplyMatrixClarifications)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/r2-p2-integration-2026-12-12'
$folder='app/src/main/assets/novenas'
$fixture='app/src/test/resources/novena-body-hashes.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Depth 40 -Compress}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw "nonunique replacement: $a"};$s.Replace($a,$b)}
$c=ReadText "$dir/decisions.json"|ConvertFrom-Json
$base=$c.base
$source0=(ReadText 'docs/tasks/novena-source-evidence/r2-consolidation-2026-12-12/pastoral-context.json'|ConvertFrom-Json).sources
function Source($key,$l){if($c.sources.PSObject.Properties.Name -contains $key){return $c.sources.$key.$l};return $source0.$key.$l}
function Blob($p){$r=@(git show "$($base):$p");if($LASTEXITCODE -ne 0){throw "baseline $p"};$s=$r -join $nl;if($p -match '/novenas/\d{3}\.json$'){$spec=@($c.spec|?{$p.EndsWith('/'+$_.file)})[0];if((Sha $s) -eq $spec.base){return $s};if((Sha ($s+$nl)) -eq $spec.base){return ($s+$nl)};throw "unmatched asset bytes $p"};$s+$nl}
function SetProp($o,$k,$v){if($o.PSObject.Properties.Name -contains $k){$o.$k=$v}else{$o|Add-Member NoteProperty $k $v}}
if(@($Apply,$Verify,$ApplyMatrixClarifications|?{$_}).Count -gt 1){throw 'choose one mode'}
if((git branch --show-current) -ne 'ext/novena-restoration-r2'){throw 'branch'}
if($Apply -and ((git rev-parse HEAD) -ne $base -or @(git diff --cached --name-only).Count)){throw 'base/staging'}
if(($c.spec.file -join ',') -ne '063.json,098.json,162.json,143.json,127.json'){throw 'scope'}
$w=@{};$ev=@();$m0=Blob $matrix;$m2=$m0;$f0=Blob $fixture;$f2=$f0;$rows=@($m0|ConvertFrom-Csv)
if((Sha $m0) -ne 'a1138d2caafb38ede8f7d45e5d253d5b29482a34a5980c475a73762ab345b470' -or (Sha $f0) -ne '2f5980f7e0fc96b82319f90053c711903f898251800445f328d1d4bb29d6deac'){throw 'baseline matrix/fixture'}
foreach($s in $c.spec){
 $asset="$folder/$($s.file)";$raw=Blob $asset
 if((Sha $raw) -ne $s.base){throw "baseline $asset"}
 $a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'day count'}
 $changed=@()
 foreach($rule in @($s.rules|?{$_})){
  foreach($n in $rule.days){
   if($n -in $changed){throw 'duplicate day'};$changed+=$n
   $d=$a.days[$n-1];$b=$old.days[$n-1]
   $notes=[ordered]@{};$urls=[ordered]@{}
   foreach($l in 'es','en','pt'){
    if([regex]::Matches($b.prayer.$l,[regex]::Escape($rule.anchor.$l)).Count -ne 1){throw "anchor $($s.file) D$n $l"}
    $prior=$b.editorialNote.$l
    if($rule.mode -eq 'append'){
     if(!$prior -or !$b.editorialNoteBeforePrayer){throw 'missing prior context'}
     $notes[$l]=$prior+' '+$rule.note.$l
    }elseif($rule.mode -eq 'child' -and $n -eq 1){
     if(!$prior){throw 'missing D1 child protection'}
     $notes[$l]=$prior+$(switch($l){es{' Si hay peligro inmediato, se necesita ayuda urgente (Amoris laetitia 45, 197, 241).'}en{' Immediate danger requires urgent help (Amoris laetitia 45, 197, 241).'}pt{' Em perigo imediato, é necessária ajuda urgente (Amoris laetitia 45, 197, 241).'}})
    }else{
     if($prior -or ($b.PSObject.Properties.Name -contains 'editorialNote')){throw 'unexpected prior note'}
     $notes[$l]=$rule.note.$l
    }
    $urls[$l]=Source $rule.source $l
    $ev+=[pscustomobject][ordered]@{file=$s.file;id=$s.id;day=$n;lang=$l;mode=$rule.mode;anchor=$rule.anchor.$l;prayer_sha256=Sha $b.prayer.$l;meditation_sha256=Sha $b.meditation.$l;intention_sha256=Sha $b.intentionGuidance.$l;note_before_sha256=Sha ([string]$prior);note_after_sha256=Sha $notes[$l];source=$urls[$l]}
   }
   SetProp $d editorialNote ([pscustomobject]$notes)
   SetProp $d editorialNoteBeforePrayer $true
   if($rule.mode -ne 'append' -and !($rule.mode -eq 'child' -and $n -eq 1)){SetProp $d editorialSourceUrls ([pscustomobject]$urls)}
  }
 }
 foreach($r in @($s.noteReplace|?{$_})){
  $n=$r.day;if($n -in $changed){throw 'duplicate day'};$changed+=$n
  $d=$a.days[$n-1];$b=$old.days[$n-1]
  foreach($l in 'es','en','pt'){
   $prior=$b.editorialNote.$l
   if($r.replacements){$pair=$r.replacements.$l;$d.editorialNote.$l=Once $prior $pair[0] $pair[1]}else{
    if(!$r.append.$l){throw 'missing append'}
    $d.editorialNote.$l=$prior+$r.append.$l
   }
   $ev+=[pscustomobject][ordered]@{file=$s.file;id=$s.id;day=$n;lang=$l;mode='documentary';anchor='';prayer_sha256=Sha $b.prayer.$l;meditation_sha256=Sha $b.meditation.$l;intention_sha256=Sha $b.intentionGuidance.$l;note_before_sha256=Sha $prior;note_after_sha256=Sha $d.editorialNote.$l;source=Source 'frassati' $l}
  }
 }
 $new=Json $a;if($raw.EndsWith($nl)){$new+=$nl};$rev=$new|ConvertFrom-Json
 foreach($n in $changed){$d=$rev.days[$n-1];$b=$old.days[$n-1];foreach($k in 'editorialNote','editorialNoteBeforePrayer','editorialSourceUrls'){if($b.PSObject.Properties.Name -contains $k){SetProp $d $k $b.$k}else{$d.PSObject.Properties.Remove($k)}}}
 if((Json $rev) -cne (Json $old)){throw "semantic reversal $asset"}
 $nh=Sha $new;$w[$asset]=$new;$f2=Once $f2 $s.base $nh
 $pp="$folder/provenance/$($s.prov)";$pr=if($w.ContainsKey($pp)){$w[$pp]}else{Blob $pp}
 $hit=[regex]::Match($pr,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($s.id)+'",.*?^  \}(?=,?\r?$)')
 if(!$hit.Success){throw "provenance $($s.id)"}
 $o=$hit.Value|ConvertFrom-Json;$o0=$hit.Value|ConvertFrom-Json
 $refs=@(foreach($key in $s.refs){foreach($l in 'es','en','pt'){Source $key $l}})|Select-Object -Unique
 if($s.originReplace){foreach($l in 'es','en','pt'){$pair=$s.originReplace.$l;$o.origin.$l=Once $o.origin.$l $pair[0] $pair[1]}}
 $origin=$o.origin
 $o.sources=@($o.sources)+@($refs|?{$_ -notin @($o.sources)})
 $out=Once $pr $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
 if((Json @(($out|ConvertFrom-Json)|? id -ne $s.id)) -cne (Json @(($pr|ConvertFrom-Json)|? id -ne $s.id))){throw 'unrelated provenance'}
 $o.origin=$o0.origin;$o.sources=$o0.sources;if((Json $o) -cne (Json $o0)){throw 'provenance reversal'}
 $w[$pp]=$out
 foreach($r0 in @($rows|? archivo -eq $s.file)){
  $r=(Json $r0)|ConvertFrom-Json
  if($r.sha256_candidato -ne $s.base -or $r.id -ne $s.id){throw 'matrix identity'}
  $r.sha256_candidato=$nh
  if($s.originReplace){$lang=$r.idioma;if($r.origen_registrado -cne $o0.origin.$lang){throw 'origin matrix baseline'};$r.origen_registrado=$origin.$lang}
  $added=@($refs|?{!$r.fuentes_registradas.Contains($_)})
  if($added.Count){$r.fuentes_registradas+=' ; '+($added -join ' ; ')}
  $r.accion_siguiente+=' | '+$s.action
  $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
  $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
  if(!$hit.Success){throw 'matrix row'}
  $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
 }
}
$rows2=@($m2|ConvertFrom-Csv)
if($ev.Count -ne 96 -or @($ev|Group-Object file,lang,day|? Count -ne 1).Count -or $rows2.Count -ne 792){throw "counts $($ev.Count)"}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if(!($rows[$i].archivo -in @($c.spec.file) -and $k -in @('sha256_candidato','fuentes_registradas','accion_siguiente','origen_registrado')) -and $rows[$i].$k -cne $rows2[$i].$k){throw "unrelated matrix $i $k"}}}
# Preserve the historical status vocabulary and queue; qualify the current claim in the action column.
$intermediate=$m2
if((Sha $intermediate) -ne '7b168d5aaf69f7946164ddf321a1293ced7b13fa34cf4071be5109896c002e66'){throw 'intermediate matrix'}
$rules=@(Import-Csv "$dir/matrix-clarifications.csv" -Encoding UTF8)
if($rules.Count -ne 24 -or @($rules|Group-Object archivo,idioma|? Count -ne 1).Count){throw 'clarification scope'}
foreach($rule in $rules){
 $found=@($rows2|?{$_.archivo -eq $rule.archivo -and $_.idioma -eq $rule.idioma});if($found.Count -ne 1){throw 'clarification key'}
 $r=(Json $found[0])|ConvertFrom-Json
 if($r.estado_trabajo -ne $rule.estado_previo){throw 'clarification status'}
 $r.accion_siguiente+=' | LOT43 P2 (85d3ddd): '+$rule.aclaracion
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'clarification row'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$finalRows=@($m2|ConvertFrom-Csv)
if($finalRows.Count -ne 792){throw 'clarification count'}
for($i=0;$i -lt $rows2.Count;$i++){foreach($k in $rows2[$i].PSObject.Properties.Name){if($rows2[$i].$k -cne $finalRows[$i].$k){if($k -ne 'accion_siguiente' -or @($rules|?{$_.archivo -eq $rows2[$i].archivo -and $_.idioma -eq $rows2[$i].idioma}).Count -ne 1){throw 'unrelated clarification field'}}}}
$w[$fixture]=$f2;$w[$matrix]=$m2
$w["$dir/evidence.csv"]=(($ev|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 "$k $(Sha $w[$k])"
 if($Verify -and (ReadText $k) -cne $w[$k]){throw "verification mismatch $k"}
 if($ApplyMatrixClarifications){if($k -eq $matrix){if((ReadText $k) -cne $intermediate){throw 'matrix clarification base'}}elseif((ReadText $k) -cne $w[$k]){throw "unexpected prior integration mismatch $k"}}
 if(!$Verify -and !$ApplyMatrixClarifications -and !$k.StartsWith($dir) -and (ReadText $k) -cne (Blob $k)){throw "modified baseline $k"}
 if($Apply -and $k.StartsWith($dir) -and (Test-Path $k)){throw "evidence exists $k"}
}
if($Apply){foreach($k in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}}
if($ApplyMatrixClarifications){[IO.File]::WriteAllText((Join-Path (Get-Location) $matrix),$w[$matrix],$u)}
'96 day-language decisions (87 prior-context, 9 documentary notes); exact semantic reversal; 15 asset-linked + 24 documentary matrix rows; all prayer/meditation/intentions and rights unchanged.'
