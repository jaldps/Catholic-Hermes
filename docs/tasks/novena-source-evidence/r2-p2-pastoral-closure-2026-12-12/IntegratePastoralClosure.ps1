param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/r2-p2-pastoral-closure-2026-12-12'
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
if(@($Apply,$Verify|?{$_}).Count -gt 1){throw 'choose one mode'}
if((git branch --show-current) -ne 'ext/novena-restoration-r2'){throw 'branch'}
if($Apply -and ((git rev-parse HEAD) -ne $base -or @(git diff --cached --name-only).Count)){throw 'base/staging'}
if(($c.spec.file -join ',') -ne '126.json,138.json,141.json,160.json,190.json,221.json,275.json'){throw 'scope'}
$w=@{};$ev=@();$m0=Blob $matrix;$m2=$m0;$f0=Blob $fixture;$f2=$f0;$rows=@($m0|ConvertFrom-Csv)
if((Sha $m0) -ne '8de7c2b07954fc2b207e76e1af83912a92b353bd99cd6eeeadc1ea5e9a5492aa' -or (Sha $f0) -ne '7797c26d06372f1ba2a1e80408e450ccb1141cadde8c282eec3bc72a0bf27a90'){throw 'baseline matrix/fixture'}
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
    if($rule.mode -eq 'gate'){
     if(!$prior -or $b.editorialNoteBeforePrayer){throw 'gate baseline'}
     $notes[$l]=$prior
    }else{
     if($prior -or ($b.PSObject.Properties.Name -contains 'editorialNote')){throw 'unexpected prior note'}
     $notes[$l]=$rule.note.$l
    }
    $urls[$l]=Source $rule.source $l
    $ev+=[pscustomobject][ordered]@{file=$s.file;id=$s.id;day=$n;lang=$l;mode=$rule.mode;anchor=$rule.anchor.$l;prayer_sha256=Sha $b.prayer.$l;meditation_sha256=Sha $b.meditation.$l;intention_sha256=Sha $b.intentionGuidance.$l;note_before_sha256=Sha ([string]$prior);note_after_sha256=Sha $notes[$l];source=$urls[$l]}
   }
   if($rule.mode -ne 'gate'){SetProp $d editorialNote ([pscustomobject]$notes)}
   SetProp $d editorialNoteBeforePrayer $true
   if($rule.mode -ne 'gate'){SetProp $d editorialSourceUrls ([pscustomobject]$urls)}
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
if($ev.Count -ne 132 -or @($ev|? mode -eq 'gate').Count -ne 12 -or @($ev|Group-Object file,lang,day|? Count -ne 1).Count -or $rows2.Count -ne 792){throw "counts $($ev.Count)"}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if(!($rows[$i].archivo -in @($c.spec.file) -and $k -in @('sha256_candidato','fuentes_registradas','accion_siguiente','origen_registrado')) -and $rows[$i].$k -cne $rows2[$i].$k){throw "unrelated matrix $i $k"}}}
$w[$fixture]=$f2;$w[$matrix]=$m2
$w["$dir/evidence.csv"]=(($ev|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 "$k $(Sha $w[$k])"
 if($Verify -and (ReadText $k) -cne $w[$k]){throw "verification mismatch $k"}

 if(!$Verify -and !$k.StartsWith($dir) -and (ReadText $k) -cne (Blob $k)){throw "modified baseline $k"}
 if($Apply -and $k.StartsWith($dir) -and (Test-Path $k)){throw "evidence exists $k"}
}
if($Apply){foreach($k in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}}

'132 day-language decisions (120 new context notes, 12 prior-display gates); exact semantic reversal; 21 matrix rows; all prayer/meditation/intentions and rights unchanged.'
