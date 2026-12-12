param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/lot69-2026-12-12'
$base='b2d5dd1a2e9e361e8bf72fca6475e043841e9687'
$folder='app/src/main/assets/novenas'
$fixture='app/src/test/resources/novena-body-hashes.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Depth 40 -Compress}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw "nonunique replacement: $a"};$s.Replace($a,$b)}
function Blob($p){$r=@(git show "$($base):$p");if($LASTEXITCODE -ne 0){throw "baseline $p"};$s=$r -join $nl;if($p -in @("$folder/152.json","$folder/242.json")){return $s};$s+$nl}
if($Apply -and $Verify){throw 'choose Apply or Verify'}
if((git branch --show-current) -ne 'ext/novena-restoration-r2'){throw 'branch'}
if($Apply -and ((git rev-parse HEAD) -ne $base -or @(git diff --cached --name-only).Count)){throw 'base or staging'}
$spec=ReadText "$dir/context.json"|ConvertFrom-Json
if($spec.Count -ne 2 -or ($spec.file -join ',') -ne '152.json,242.json'){throw 'scope'}
$w=@{};$ev=@();$loci=@();$m0=Blob $matrix;$m2=$m0;$f0=Blob $fixture;$f2=$f0;$rows=@($m0|ConvertFrom-Csv)
if((Sha $m0) -ne 'fa0d3205942e60d794260da5fb1133deef0d48f9e30941f0f46dc7a0bd36d294' -or (Sha $f0) -ne '43fc8316c90872b42ce140f1305e2d64715b82d2422796d8af38617ea4fb52d1'){throw 'matrix/fixture baseline'}
foreach($s in $spec){
 $asset="$folder/$($s.file)";$raw=Blob $asset
 if((Sha $raw) -cne $s.base){throw "asset baseline $asset"}
 $a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 $wanted='1,2,3,4,5,6,7,8,9'
 if((@($s.rules|%{$_.days}) -join ',') -ne $wanted){throw 'rule days'}
 foreach($rule in $s.rules){foreach($n in $rule.days){
  $d=$a.days[$n-1];$b=$old.days[$n-1];$note=[ordered]@{};$urls=[ordered]@{}
  foreach($k in 'editorialSourceUrl','editorialSourceUrls','editorialNoteBeforePrayerLanguages'){if($d.PSObject.Properties.Name -contains $k){throw "existing $k"}}
  if($s.mode -eq 'append'){
   if(!$d.editorialNoteBeforePrayer -or !$d.editorialNote){throw 'prior note absent'}
  }elseif($s.mode -eq 'add'){
   if(($d.PSObject.Properties.Name -contains 'editorialNote') -or ($d.PSObject.Properties.Name -contains 'editorialNoteBeforePrayer')){throw 'existing note'}
  }else{throw 'mode'}
  foreach($l in 'es','en','pt'){
   $p=@($b.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
   foreach($anchor in $rule.anchors){
    if([regex]::Matches($p[$anchor.at],[regex]::Escape($anchor.$l)).Count -ne 1){throw "anchor $($s.file) $n $l"}
    $loci+=[pscustomobject][ordered]@{file=$s.file;day=$n;lang=$l;at=$anchor.at;literal=$anchor.$l;paragraph_sha256=Sha $p[$anchor.at]}
   }
   if(!$rule.note.$l -or !$rule.sources.$l){throw 'empty context'}
   $note[$l]=if($s.mode -eq 'append'){$b.editorialNote.$l+' '+$rule.note.$l}else{$rule.note.$l}
   $urls[$l]=$rule.sources.$l
   $ev+=[pscustomobject][ordered]@{file=$s.file;id=$s.id;day=$n;lang=$l;prayer_sha256=Sha $b.prayer.$l;meditation_sha256=Sha $b.meditation.$l;intention_sha256=Sha $b.intentionGuidance.$l;old_note_sha256=Sha $b.editorialNote.$l;note_sha256=Sha $note[$l];source=$urls[$l]}
  }
  if($s.mode -eq 'append'){$d.editorialNote=[pscustomobject]$note}else{$d|Add-Member NoteProperty editorialNote ([pscustomobject]$note);$d|Add-Member NoteProperty editorialNoteBeforePrayer $true}
  $d|Add-Member NoteProperty editorialSourceUrls ([pscustomobject]$urls)
 }}
 $new=Json $a;$rev=$new|ConvertFrom-Json
 foreach($rule in $s.rules){foreach($n in $rule.days){
  $d=$rev.days[$n-1];$d.PSObject.Properties.Remove('editorialSourceUrls')
  if($s.mode -eq 'append'){$d.editorialNote=$old.days[$n-1].editorialNote}else{foreach($k in 'editorialNote','editorialNoteBeforePrayer'){$d.PSObject.Properties.Remove($k)}}
 }}
 if((Json $rev) -cne (Json $old)){throw 'semantic reversal'}
 $nh=Sha $new;$w[$asset]=$new;$f2=Once $f2 $s.base $nh
 $pp="$folder/provenance/$($s.prov)";$pr=Blob $pp
 $hit=[regex]::Match($pr,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($s.id)+'",.*?^  \}(?=,?\r?$)')
 if(!$hit.Success){throw 'provenance'}
 $o=$hit.Value|ConvertFrom-Json;$o0=$hit.Value|ConvertFrom-Json
 foreach($l in 'es','en','pt'){$o.history.$l+=$s.history.$l}
 $o.sources=@($o.sources)+@($s.refs|?{$_ -notin @($o.sources)})
 $out=Once $pr $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
 if((Json @(($out|ConvertFrom-Json)|? id -ne $s.id)) -cne (Json @(($pr|ConvertFrom-Json)|? id -ne $s.id))){throw 'unrelated provenance'}
 $o.history=$o0.history;$o.sources=$o0.sources;if((Json $o) -cne (Json $o0)){throw 'provenance reversal'}
 $w[$pp]=$out
 foreach($r0 in @($rows|? archivo -eq $s.file)){
  $r=(Json $r0)|ConvertFrom-Json
  if($r.sha256_candidato -ne $s.base -or $r.id -ne $s.id){throw 'matrix identity'}
  $r.sha256_candidato=$nh;$r.fuentes_registradas+=' ; '+($s.refs -join ' ; ');$r.accion_siguiente+=' | '+$s.history.es.Trim()
  $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
  $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
  if(!$hit.Success){throw 'matrix row'}
  $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
 }
}
$rows2=@($m2|ConvertFrom-Csv)
if($ev.Count -ne 54 -or $loci.Count -ne 81 -or @($ev|Group-Object file,lang,day|? Count -ne 1).Count -or $rows2.Count -ne 792){throw 'counts'}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if(!($rows[$i].archivo -in @('152.json','242.json') -and $k -in @('sha256_candidato','fuentes_registradas','accion_siguiente')) -and $rows[$i].$k -cne $rows2[$i].$k){throw 'unrelated matrix'}}}
$w[$fixture]=$f2;$w[$matrix]=$m2
$w["$dir/pastoral-evidence.csv"]=(($ev|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$w["$dir/pastoral-loci.csv"]=(($loci|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 "$k $(Sha $w[$k])"
 if($Verify -and (ReadText $k) -cne $w[$k]){
  $lot70=@{$fixture='e90f44d32a953c8b879d1c016479684dc77653f710d94e7a06099474148b3e40';$matrix='e5d15c8b70c5f3c86b19f5d9bf0682a1e16824bc6f7b381eaeabb5cf0ff1390d';"$folder/provenance/p3.json"='c673fe14ff6bdd8a0dd7ee6eeeedbcd7aa31b962854bf41dfdbef02899222a9a';"$folder/152.json"='22920ff796f4c6b94c4b955432ce0bfd7596ef1163f736342b6356e3822eeebd'}
  if(!$lot70.ContainsKey($k) -or (Sha (ReadText $k)) -cne $lot70[$k]){throw "verification mismatch $k"}
  $historical=@(git show "1e4fbc21da0508a959fd99db46d3de36510a6095:$k")
  if($LASTEXITCODE -ne 0){throw "historic blob $k"}
  $hist=$historical -join $nl
  if($k -ne "$folder/152.json"){$hist+=$nl}
  if($hist -cne $w[$k]){throw "historic verification mismatch $k"}
 }
 if(!$Verify -and !$k.StartsWith($dir) -and (ReadText $k) -cne (Blob $k)){throw "modified baseline $k"}
 if($Apply -and $k.StartsWith($dir) -and (Test-Path $k)){throw "evidence exists $k"}
}
if($Apply){foreach($k in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}}
"54 day-language notes, 81 exact loci; semantic reversal verified; prayer, meditation and intention unchanged."
