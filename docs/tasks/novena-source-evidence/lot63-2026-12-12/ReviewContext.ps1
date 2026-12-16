param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/lot63-2026-12-12'
$base='16c0b6670b2e4430fe6667d2b1810d0366ede5ce'
$folder='app/src/main/assets/novenas'
$fixture='app/src/test/resources/novena-body-hashes.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Depth 40 -Compress}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw "nonunique replacement: $a"};$s.Replace($a,$b)}
function Blob($p){$r=@(git show "$($base):$p");if($LASTEXITCODE -ne 0){throw "baseline $p"};$v=$r -join $nl;if($p -in @("$folder/192.json","$folder/199.json")){return $v};$v+$nl}
if($Apply -and $Verify){throw 'choose Apply or Verify'}
if((git branch --show-current) -ne 'ext/novena-restoration-r2'){throw 'branch'}
if($Apply -and ((git rev-parse HEAD) -ne $base -or @(git diff --cached --name-only).Count)){throw 'base/staging'}
$spec=@(
 @{file='002';id='novena-a-la-divina-misericordia';prov='p1.json';hash='a77fdbf80f71fa6909c57fdddd518484d54018b622a878b57e2f0099f2d0abf4';revision=@{es=' Revisión interna 12-XII-2026: notas separadas antes de D1, D7, D8 y D9; locuciones, oraciones y variantes intactas.';en=' Internal review 12 December 2026: separate prior context on D1, D7, D8 and D9; locutions, prayers and variants unchanged.';pt=' Revisão interna 12-XII-2026: notas separadas antes dos dias 1, 7, 8 e 9; locuções, orações e variantes intactas.'}},
 @{file='199';id='novena-a-santo-domingo';prov='p4.json';hash='1ba3260b0ab8d660a76562ec1dabd6f86211e77f4faed8272849155b88cc141f';revision=@{es=' Revisión interna 12-XII-2026: dos correcciones gramaticales EN en los nueve días y nota previa trilingüe sobre Providencia y mal moral. La transcripción secundaria atribuida a 1913 corrobora una cláusula, no la identidad de toda la recensión.';en=' Internal review 12 December 2026: two grammatical corrections in all nine EN days and separate prior context on Providence and moral evil. A secondary transcription attributed to 1913 corroborates one clause, not the identity of the entire recension.';pt=' Revisão interna 12-XII-2026: duas correções gramaticais EN nos nove dias e nota prévia trilíngue sobre Providência e mal moral. Uma transcrição secundária atribuída a 1913 corrobora uma cláusula, não a identidade de toda a recensão.'}},
 @{file='192';id='novena-a-santa-teresa-de-avila';prov='p4.json';hash='24ecf2c38d7c82aca2c1dcc59da5b0b54ecd2ff2b47b4df8b96486f45afedb27';revision=@{es=' Revisión interna 12-XII-2026: concordancia D2 y tilde D9; notas previas ES D2 y D6. Se conserva la rúbrica de cuantificador compartido, sin extrapolar EN/PT.';en=' Internal review 12 December 2026: Spanish agreement D2 and accent D9, Spanish-only prior notes D2 and D6. No changes to the EN text or ritual.';pt=' Revisão interna 12-XII-2026: concordância ES D2 e acento D9, notas prévias apenas ES D2 e D6. Texto e rito PT intactos.'}}
)
$notes=ReadText "$dir/context.json"|ConvertFrom-Json
$edits=ReadText "$dir/edits.json"|ConvertFrom-Json
if($notes.Count -ne 7 -or $edits.Count -ne 4){throw 'spec counts'}
$w=@{};$evidence=@();$loci=@();$m0=Blob $matrix;$m2=$m0;$f0=Blob $fixture;$f2=$f0;$rows=@($m0|ConvertFrom-Csv)
if((Sha $m0) -ne 'a9ec76f053978912bba62a623d734c01d7f20d6e536c8794ba9e29871921e986' -or (Sha $f0) -ne '70dd176d21e3aa50c657ea706ffd05e1b43d8eb6c259c908928d6bd17eecdb80'){throw 'matrix/fixture baseline'}
foreach($s in $spec){
 $file=$s.file+'.json';$asset="$folder/$file";$raw=Blob $asset
 if((Sha $raw) -cne $s.hash){throw "asset baseline $file"}
 $a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 $ns=@($notes|? file -eq $s.file)
 if(@($ns|? id -ne $s.id).Count){throw 'note id'}
 foreach($d in $a.days){
  $n=$d.dayNumber;$b=$old.days[$n-1];$note=@($ns|? {$n -in $_.days})
  if($note.Count -gt 1){throw 'note overlap'}
  if($note.Count){
   foreach($k in 'editorialNote','editorialSourceUrl','editorialSourceUrls','editorialNoteBeforePrayer','editorialNoteBeforePrayerLanguages'){if($d.PSObject.Properties.Name -contains $k){throw "existing $k"}}
   $v=$note[0];$langs=@('es','en','pt'|? {$v.$_})
   $d|Add-Member NoteProperty editorialNote ([pscustomobject][ordered]@{es=$v.es;en=$v.en;pt=$v.pt})
   $d|Add-Member NoteProperty editorialSourceUrls $v.urls
   if($langs.Count -eq 3){$d|Add-Member NoteProperty editorialNoteBeforePrayer $true}
   else{$d|Add-Member NoteProperty editorialNoteBeforePrayerLanguages $langs}
  }
  foreach($lang in 'es','en','pt'){
   $p0=$b.prayer.$lang;$p=$p0
   $es=@($edits|? {$_.file -eq $s.file -and $_.lang -eq $lang -and $n -in $_.days})
   foreach($e in $es){
    $parts=@($p -split '\n\n')
    $before=$parts[$e.at];$parts[$e.at]=Once $before $e.from $e.to
    $p=Once $p $e.from $e.to
    if(($parts -join ($nl+$nl)) -cne $p){throw 'paragraph isolation'}
    $loci += [pscustomobject][ordered]@{file=$file;id=$s.id;day=$n;lang=$lang;paragraph=$e.at;from=$e.from;to=$e.to;old_paragraph_sha256=Sha $before;new_paragraph_sha256=Sha $parts[$e.at]}
   }
   if($es.Count){if($b.meditation.$lang -cne $p0){throw 'meditation not duplicated'};$d.prayer.$lang=$p;$d.meditation.$lang=$p}
   $evidence += [pscustomobject][ordered]@{file=$file;id=$s.id;day=$n;lang=$lang;edits=$es.Count;prior_context=[bool]($note.Count -and $note[0].$lang);old_prayer_sha256=Sha $p0;new_prayer_sha256=Sha $p;old_meditation_sha256=Sha $b.meditation.$lang;new_meditation_sha256=Sha $d.meditation.$lang;intention_sha256=Sha $d.intentionGuidance.$lang;note_sha256=Sha $d.editorialNote.$lang}
  }
 }
 $new=Json $a;if($raw.EndsWith($nl)){$new+=$nl};$rev=$new|ConvertFrom-Json
 foreach($d in $rev.days){$b=$old.days[$d.dayNumber-1];$d.prayer=$b.prayer;$d.meditation=$b.meditation;foreach($k in 'editorialNote','editorialSourceUrls','editorialNoteBeforePrayer','editorialNoteBeforePrayerLanguages'){$d.PSObject.Properties.Remove($k)}}
 if((Json $rev) -cne (Json $old)){throw 'semantic reversal'}
 $nh=Sha $new;$w[$asset]=$new;$f2=Once $f2 $s.hash $nh
 $pp="$folder/provenance/$($s.prov)"
 $pr=if($w.ContainsKey($pp)){$w[$pp]}else{Blob $pp}
 $hit=[regex]::Match($pr,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($s.id)+'",.*?^  \}(?=,?\r?$)')
 if(!$hit.Success){throw "provenance $($s.id)"}
 $o=$hit.Value|ConvertFrom-Json;$o0=$hit.Value|ConvertFrom-Json
 foreach($l in 'es','en','pt'){$o.history.$l+=$s.revision[$l]}
 $urls=@($ns|%{$v=$_;foreach($l in 'es','en','pt'){if($v.urls.$l){$v.urls.$l}}})
 if($s.file -eq '002'){$urls+=@('https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_one/article_1/iii_you_shall_have_no_other_gods_before_me.html','https://www.vatican.va/content/dam/wss/archive/catechism_sp/p2s2c2a4_sp.html','https://www.vatican.va/content/catechism/en/part_two/section_two/chapter_two/article_4/x_indulgences.index.html','https://www.vatican.va/archive/cathechism_po/index_new/p2s2cap1_1420-1532_po.html')}
 if($s.file -eq '199'){$urls+=@('https://manualistpress.com/prayers/novena-to-st-dominic-dominican-manual-1913/','https://ascensionpress.com/pages/novena-to-st-dominic')}
 if($s.file -eq '192'){$urls+='https://www.vatican.va/archive/catechism_sp/p3s1c3a2_sp.html'}
 $urls=@($urls|Select-Object -Unique|?{$_ -notin @($o.sources)})
 $o.sources=@($o.sources)+$urls
 $out=Once $pr $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
 if((Json @(($out|ConvertFrom-Json)|? id -ne $s.id)) -cne (Json @(($pr|ConvertFrom-Json)|? id -ne $s.id))){throw 'unrelated provenance'}
 $o.history=$o0.history;$o.sources=$o0.sources;if((Json $o) -cne (Json $o0)){throw 'provenance reversal'}
 $w[$pp]=$out
 foreach($r0 in @($rows|? archivo -eq $file)){
  $r=(Json $r0)|ConvertFrom-Json
  if($r.sha256_candidato -ne $s.hash -or $r.id -ne $s.id){throw 'matrix identity'}
  $r.sha256_candidato=$nh
  # Only the languages affected by notes or grammar acquire the new sources.
  if($s.file -ne '192' -or $r.idioma -eq 'es'){
   if($urls.Count){$r.fuentes_registradas+=' ; '+($urls -join ' ; ')}
   $r.accion_siguiente+=' | Lote 63: '+$s.revision.es.Trim()+' Corrección editorial interna, sin acreditar derechos o certificación integral.'
  }
  $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
  $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
  if(!$hit.Success){throw 'matrix row'}
  $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
 }
}
if($loci.Count -ne 20 -or $evidence.Count -ne 81 -or @($evidence|? prior_context -eq $true).Count -ne 41){throw 'counts'}
$rows2=@($m2|ConvertFrom-Csv)
if($rows2.Count -ne 792 -or @($rows2|? {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix states'}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if(!($rows[$i].archivo -in @('002.json','199.json','192.json') -and $k -in @('sha256_candidato','fuentes_registradas','accion_siguiente')) -and $rows[$i].$k -cne $rows2[$i].$k){throw 'unrelated matrix'}}}
$w[$fixture]=$f2;$w[$matrix]=$m2
$w["$dir/body-evidence.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$w["$dir/loci-evidence.csv"]=(($loci|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 "$k $(Sha $w[$k])"
 if($Verify -and (ReadText $k) -cne $w[$k]){
  $lot66=@{$fixture='1d752c1cbe3403a2ed28aca5d8be1cd1477952e6f796ca7700f7886049b201ad';$matrix='d0cfcede8934a0223bf1b00b40c3ab66278aee20903ac62e7e42809c6c740111';"$folder/provenance/p4.json"='f25a073e2ba8ae01285559db77bbbfbc548e4acaa743021fb6cea48df1143480'}
  $lot68=@{$fixture='43fc8316c90872b42ce140f1305e2d64715b82d2422796d8af38617ea4fb52d1';$matrix='fa0d3205942e60d794260da5fb1133deef0d48f9e30941f0f46dc7a0bd36d294';"$folder/provenance/p1.json"='dc47902b5d2455cb7288f40be48a64fbb4b9a528f5d5b75b5451acad95cdde27'}
  $lot69=@{$fixture='201be5677db98b5332d2ee0da9a76bfe10135accad534af163a7b2b5a1ada68b';$matrix='861d6324c86c2ed254c8c31cccedce2c33a24327dad730d0bfe473ecca1503a8';"$folder/provenance/p4.json"='fa85b6ce8a8f92242e0e75c29753648b8fe0c0cf13ea5658bbba39b04ee206d0'}
  $lot70=@{$fixture='e90f44d32a953c8b879d1c016479684dc77653f710d94e7a06099474148b3e40';$matrix='e5d15c8b70c5f3c86b19f5d9bf0682a1e16824bc6f7b381eaeabb5cf0ff1390d'}
  if((!$lot66.ContainsKey($k) -and !$lot68.ContainsKey($k) -and !$lot69.ContainsKey($k) -and !$lot70.ContainsKey($k)) -or (Sha (ReadText $k)) -notin @($lot66[$k],$lot68[$k],$lot69[$k],$lot70[$k])){throw "verification mismatch $k"}
  $historical=@(git show "9b4de3269625eec03ee9f0b8bd823d332031a908:$k")
  if($LASTEXITCODE -ne 0 -or (($historical -join $nl)+$nl) -cne $w[$k]){throw "historic verification mismatch $k"}
 }
 if($Apply -and !$k.StartsWith($dir) -and (ReadText $k) -cne (Blob $k)){throw "modified baseline $k"}
 if($Apply -and $k.StartsWith($dir) -and (Test-Path $k)){throw "evidence exists $k"}
}
if($Apply){foreach($k in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}}
"81 day-language bodies; 20 grammatical loci; 41 prior-context day-languages; 792 matrix rows; permissions/certification unchanged."
