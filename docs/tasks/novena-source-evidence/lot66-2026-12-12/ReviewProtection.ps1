param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/lot66-2026-12-12'
$base='a0e7c1ff228f79aadf19820ccfff5f92f8014acf'
$folder='app/src/main/assets/novenas'
$fixture='app/src/test/resources/novena-body-hashes.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Depth 40 -Compress}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw "nonunique replacement: $a"};$s.Replace($a,$b)}
function Blob($p){$r=@(git show "${base}:$p");if($LASTEXITCODE -ne 0){throw "baseline $p"};$v=$r -join $nl;if($p -in @("$folder/182.json","$folder/198.json")){return $v};$v+$nl}
if($Apply -and $Verify){throw 'choose Apply or Verify'}
if((git branch --show-current) -ne 'ext/novena-restoration-r2'){throw 'branch'}
if($Apply){
 if(@(git diff --cached --name-only).Count){throw 'staging'}
 $h=git rev-parse HEAD
 if((git rev-parse "$h^") -ne $base -or !(Test-Path 'docs/tasks/novena-source-evidence/lot65-2026-12-12/duration-coverage.csv')){throw 'lot65 must be accredited and committed'}
 if(((git ls-remote origin refs/heads/ext/novena-restoration-r2) -split '\s+')[0] -ne $h){throw 'lot65 remote'}
}
$spec=ReadText "$dir/context.json"|ConvertFrom-Json
if($spec.Count -ne 2 -or ($spec.file -join ',') -ne '182,198'){throw 'scope'}
$life=[ordered]@{
 es='https://www.vatican.va/archive/catechism_sp/p3s2c2a5_sp.html'
 en='https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/i_respect_for_human_life.html'
 pt='https://www.vatican.va/archive/cathechism_po/index_new/p3s2cap2_2196-2557_po.html'
}
$dignity=[ordered]@{
 es='https://www.vatican.va/archive/catechism_sp/p3s2c2a6_sp.html'
 en='https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_6/ii_the_vocation_to_chastity.html'
 pt=$life.pt
}
$refs=@($life.es,$life.en,$life.pt,$dignity.es,$dignity.en,
 'https://www.vatican.va/archive/catechism_sp/p3s2c2a4_sp.html',
 'https://www.vatican.va/archive/catechism_sp/p3s2c2a8_sp.html',
 'https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_4/iii_the_duties_of_family_members.index.html',
 'https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html',
 'https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_8/ii_to_bear_witness_to_the_truth.html',
 'https://www.vatican.va/content/catechism/en/part_three/section_one/chapter_two/article_3/i_respect_for_the_human_person.html',
 'https://www.vatican.va/archive/catechism_sp/p3s1c3a2_sp.html')
$w=@{};$evidence=@();$m0=Blob $matrix;$m2=$m0;$f0=Blob $fixture;$f2=$f0;$rows=@($m0|ConvertFrom-Csv)
if((Sha $m0) -ne '39c73fb561d90bd03320c8d3fa7e8452e0b13129ad95bff15d1e5144057b4e33' -or (Sha $f0) -ne '667f7875a41da770ca3d7784f327e8ce67350cc0f06742df863aff9e85dc0fdc'){throw 'matrix/fixture baseline'}
foreach($s in $spec){
 $urls=if($s.file -eq '182'){$dignity}else{$life}
 $file=$s.file+'.json';$asset="$folder/$file";$raw=Blob $asset
 if((Sha $raw) -cne $s.base){throw "asset baseline $file"}
 $a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9' -or ($s.days.day -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 foreach($d in $a.days){
  $n=$d.dayNumber;$b=$old.days[$n-1];$v=$s.days[$n-1]
  foreach($k in 'editorialNote','editorialSourceUrl','editorialSourceUrls','editorialNoteBeforePrayer','editorialNoteBeforePrayerLanguages'){if($d.PSObject.Properties.Name -contains $k){throw "existing $k"}}
  $note=[ordered]@{}
  foreach($l in 'es','en','pt'){
   if(!$s.common.$l -or ($s.file -eq '182' -and !$v.$l) -or $b.prayer.$l -cne $b.meditation.$l){throw 'body or note'}
   $note[$l]=($s.common.$l+' '+$v.$l).Trim()
   $evidence += [pscustomobject][ordered]@{file=$file;id=$s.id;day=$n;lang=$l;prayer_sha256=Sha $b.prayer.$l;meditation_sha256=Sha $b.meditation.$l;intention_sha256=Sha $b.intentionGuidance.$l;note_sha256=Sha $note[$l];source=$urls[$l]}
  }
  $d|Add-Member NoteProperty editorialNote ([pscustomobject]$note)
  $d|Add-Member NoteProperty editorialSourceUrls ([pscustomobject]$urls)
  $d|Add-Member NoteProperty editorialNoteBeforePrayer $true
 }
 $new=Json $a;$rev=$new|ConvertFrom-Json
 foreach($d in $rev.days){foreach($k in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer'){$d.PSObject.Properties.Remove($k)}}
 if((Json $rev) -cne (Json $old)){throw 'semantic reversal'}
 $nh=Sha $new;$w[$asset]=$new;$f2=Once $f2 $s.base $nh
 $pp="$folder/provenance/$($s.prov)";$pr=Blob $pp
 $hit=[regex]::Match($pr,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($s.id)+'",.*?^  \}(?=,?\r?$)')
 if(!$hit.Success){throw 'provenance'}
 $o=$hit.Value|ConvertFrom-Json;$o0=$hit.Value|ConvertFrom-Json
 $revision=@{es=' Revisión editorial interna: notas pastorales previas en las nueve jornadas ES/EN/PT; cuerpo, meditación, atribuciones y nota general intactos. No acredita aprobación ni derechos.';en=' Internal editorial review: prior pastoral notes on all nine days in ES/EN/PT; prayer, meditation, attribution and general note unchanged. No approval or rights established.';pt=' Revisão editorial interna: notas pastorais prévias nos nove dias ES/EN/PT; oração, meditação, atribuições e nota geral intactas. Não comprova aprovação nem direitos.'}
 foreach($l in 'es','en','pt'){$o.history.$l+=$revision[$l]}
 $o.sources=@($o.sources)+@($refs|?{$_ -notin @($o.sources)})
 $out=Once $pr $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
 if((Json @(($out|ConvertFrom-Json)|? id -ne $s.id)) -cne (Json @(($pr|ConvertFrom-Json)|? id -ne $s.id))){throw 'unrelated provenance'}
 $o.history=$o0.history;$o.sources=$o0.sources;if((Json $o) -cne (Json $o0)){throw 'provenance reversal'}
 $w[$pp]=$out
 foreach($r0 in @($rows|? archivo -eq $file)){
  $r=(Json $r0)|ConvertFrom-Json
  if($r.sha256_candidato -ne $s.base -or $r.id -ne $s.id){throw 'matrix identity'}
  $r.sha256_candidato=$nh
  $r.fuentes_registradas+=' ; '+($refs -join ' ; ')
  $r.accion_siguiente+=' | Lote 66: '+$revision.es.Trim()
  $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
  $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
  if(!$hit.Success){throw 'matrix row'}
  $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
 }
}
$rows2=@($m2|ConvertFrom-Csv)
if($evidence.Count -ne 54 -or @($evidence|Group-Object file,lang,day|? Count -ne 1).Count -or $rows2.Count -ne 792){throw 'counts'}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if(!($rows[$i].archivo -in @('182.json','198.json') -and $k -in @('sha256_candidato','fuentes_registradas','accion_siguiente')) -and $rows[$i].$k -cne $rows2[$i].$k){throw 'unrelated matrix'}}}
$w[$fixture]=$f2;$w[$matrix]=$m2
$w["$dir/body-evidence.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 "$k $(Sha $w[$k])"
 if($Verify -and (ReadText $k) -cne $w[$k]){
  $lot68=@{$fixture='43fc8316c90872b42ce140f1305e2d64715b82d2422796d8af38617ea4fb52d1';$matrix='fa0d3205942e60d794260da5fb1133deef0d48f9e30941f0f46dc7a0bd36d294'}
  $lot69=@{$fixture='201be5677db98b5332d2ee0da9a76bfe10135accad534af163a7b2b5a1ada68b';$matrix='861d6324c86c2ed254c8c31cccedce2c33a24327dad730d0bfe473ecca1503a8';"$folder/provenance/p3.json"='89486b9a3286a407082538ac8f1f56909c2635b8cdc23ce03edb8f2508e9431b';"$folder/provenance/p4.json"='fa85b6ce8a8f92242e0e75c29753648b8fe0c0cf13ea5658bbba39b04ee206d0'}
  $lot70=@{$fixture='e90f44d32a953c8b879d1c016479684dc77653f710d94e7a06099474148b3e40';$matrix='e5d15c8b70c5f3c86b19f5d9bf0682a1e16824bc6f7b381eaeabb5cf0ff1390d';"$folder/provenance/p3.json"='c673fe14ff6bdd8a0dd7ee6eeeedbcd7aa31b962854bf41dfdbef02899222a9a'}
  if((!$lot68.ContainsKey($k) -and !$lot69.ContainsKey($k) -and !$lot70.ContainsKey($k)) -or (Sha (ReadText $k)) -notin @($lot68[$k],$lot69[$k],$lot70[$k])){throw "verification mismatch $k"}
  $historical=@(git show "e608dbed6fe4f245a02a85bb22b338acda7da8e4:$k")
  if($LASTEXITCODE -ne 0 -or (($historical -join $nl)+$nl) -cne $w[$k]){throw "historic verification mismatch $k"}
 }
 if(!$Verify -and !$k.StartsWith($dir) -and (ReadText $k) -cne (Blob $k)){throw "modified baseline $k"}
 if($Apply -and $k.StartsWith($dir) -and (Test-Path $k)){throw "evidence exists $k"}
}
if($Apply){foreach($k in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}}
"54 day-language notes; every prayer, meditation and intention preserved; six matrix rows updated without changing permission or certification."
