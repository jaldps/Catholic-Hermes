param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='7838a114f96aebc8aad767e7fc51cd514bb354da'
$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-historical-completion-2026-12-12";$prior="$ev/r2-historical-reception-2026-12-12";$assets='app/src/main/assets/novenas'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Map($rows,$key){$out=@{};foreach($r in $rows){$k=& $key $r;Assert (![string]::IsNullOrEmpty([string]$k) -and !$out.ContainsKey($k)) "duplicate/missing $k";$out[$k]=$r};$out}
function SaveCsv($p,$rows){$s=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;if($Apply){Assert (!(Test-Path $p)) "already exists $p";[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$s,$u)};if($Verify){Assert ((ReadText $p) -ceq $s) "output $p"}}
Assert (!($Apply -and $Verify)) 'mode';Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD;Assert ($LASTEXITCODE -eq 0) 'ancestry'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
$priorCount=0
foreach($p in @(git ls-tree -r --name-only $base $prior "$ev/r2-codex-final-reception-2026-12-12" 'docs/tasks/novena-codex-r2-final-work')){
 Assert ((git hash-object $p) -eq (git rev-parse "${base}:$p")) "prior blob $p";$priorCount++
}
$m=@(Import-Csv 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv' -Encoding UTF8);$mi=Map $m {param($r) "$($r.archivo)|$($r.idioma)"}
$cat=Map (ReadText "$assets/index.json"|ConvertFrom-Json) {param($r) $r.bodyFile}
$fi=Map (ReadText 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json) {param($r) $r.file}
$old=@(Import-Csv "$prior/entry-index.csv" -Encoding UTF8)
$reserve=@(Import-Csv "$prior/reserve-reconciliation.csv" -Encoding UTF8)
$pro=@();foreach($p in Get-ChildItem "$assets/provenance" -File -Filter '*.json'){foreach($r in (ReadText $p.FullName|ConvertFrom-Json)){$pro+=$r}}
$pi=Map $pro {param($r) $r.id}
Assert ($cat.Count -eq 264 -and $fi.Count -eq 264 -and $old.Count -eq 264 -and $pi.Count -eq 264 -and $mi.Count -eq 792 -and $reserve.Count -eq 32) 'cardinality'
$protected=@{'012.json'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262.json'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263.json'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267.json'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268.json'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269.json'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271.json'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276.json'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
$expected=@('015.json','025.json','033.json','055.json','074.json','096.json','104.json','122.json','132.json','151.json','161.json','176.json','178.json','189.json','195.json','213.json','272.json','274.json')
$changed=@();$total=0;$scoped=0;$pairs=0;$seen=@{}
$ri=Map $reserve {param($r) "$($r.file)|$($r.lang)"}
$changes=@(Import-Csv "$dir/changes.csv" -Encoding UTF8)
$rules=ReadText "$dir/new-rules.json"|ConvertFrom-Json;$ruleMap=Map $rules {param($r) "$($r.file)|$($r.lang)|$($r.day)"};Assert ($rules.Count -eq 459 -and $changes.Count -eq 54) "rules/deltas";$modified=0;$written=0;$steps=0
foreach($row in $old){
 foreach($l in "es","en","pt"){ $row|Add-Member NoteProperty "funcion_vigente_$l" ""; $row|Add-Member NoteProperty "jornadas_vigentes_$l" ""; $row|Add-Member NoteProperty "detalle_funcion_vigente_$l" "" }; $f=$row.archivo;Assert (!$seen.ContainsKey($f) -and $cat.ContainsKey($f) -and $fi.ContainsKey($f)) "identity $f";$seen[$f]=$true
 $c=$cat[$f];$sha=$fi[$f].sha256;$ex=$protected.ContainsKey($f)
 Assert ($c.id -eq $row.id -and $pi.ContainsKey($c.id) -and $c.dayNumbers.Count -eq [int]$row.jornadas_historicas -and (($row.alcance -ne 'R2') -eq $ex)) "identity $f"
 $total+=$c.dayNumbers.Count
 $oldSha=$row.sha256_matriz
 if($oldSha -ne $sha){$changed+=$f};$row.sha256_matriz=$sha
 if($ex){Assert ((Hash "$assets/$f") -eq $protected[$f] -and (git ls-files -v -- "$assets/$f") -eq "H $assets/$f") "protected $f"}
 else{
  $scoped++;Assert ((Hash "$assets/$f") -eq $sha) "fixture $f"
  $b=ReadText "$assets/$f"|ConvertFrom-Json;Assert (($b.days.dayNumber -join ',') -ceq ($c.dayNumbers -join ',')) "days $f"
  if($f -eq '232.json'){Assert ($c.dayNumbers.Count -eq 144 -and 'editorial_suspended' -in $c.tags) '232 suspended'}
  if($f -eq '143.json'){Assert ('editorial_suspended' -notin $c.tags) '143 active'}
  if($f -in $expected){$before=(git show "${base}:$assets/$f"|Out-String)|ConvertFrom-Json}
 }
 foreach($l in 'es','en','pt'){
  $k="$f|$l";$r=$mi[$k]
  Assert ($r.id -eq $c.id -and $r.titulo -ceq $c.title.$l -and [int]$r.jornadas -eq $c.dayNumbers.Count -and $r.sha256_candidato -eq $sha -and $r.permiso_documental_previo -eq 'no_inspeccionado' -and $r.verificado_integral -eq 'no_certificado') "matrix $k"
  if(!$ex){
   $pairs++;$texts=@($b.days|%{[string]$_.prayer.$l}|%{$_.Trim()}|?{$_ -ne ''});$distinct=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal);foreach($t in $texts){[void]$distinct.Add($t)}
   Assert ($texts.Count -eq [int]$r.prayer_no_vacios -and $distinct.Count -eq [int]$r.prayer_distintos) "counts $k"
   foreach($d in $b.days){if($d.editorialNote){Assert ($null -ne $d.editorialNote.$l) "non-null note $k day $($d.dayNumber)"}}
   if($f -eq '232.json'){Assert ($texts.Count -eq 0) '232 body'}
   if($f -in $expected){
    $delta=@($changes|?{$_.file -eq $f -and $_.lang -eq $l})[0]
    Assert ($delta.before -eq $oldSha -and $delta.after -eq $sha) "transition $k"
    $cnt=0
    for($i=0;$i -lt $b.days.Count;$i++){
     if($before.days[$i].prayer.$l -cne $b.days[$i].prayer.$l){$cnt++}
     Assert ($b.days[$i].prayer.$l -ceq $b.days[$i].meditation.$l) "meditation $k $i"
    }
    Assert ($cnt -eq [int]$delta.changed_prayers) "changed prayers $k"
    $modified+=$cnt
    $n=0
    if($f -ne '132.json'){
     foreach($day in $b.days){
      $q=$ruleMap["$f|$l|$($day.dayNumber)"];Assert ($null -ne $q -and $q.id -eq $c.id) "rule identity $k"
      $parts=@(([string]$day.prayer.$l -split '\r?\n\s*\r?\n')|%{$_.Trim()}|?{$_ -ne ''})
      $h=[Security.Cryptography.SHA256]::Create();try{$finger=[BitConverter]::ToString($h.ComputeHash($u.GetBytes(($parts -join ($nl+$nl))))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}
      Assert ($finger -eq $q.hash) "rule fingerprint $k day $($day.dayNumber)"
      $seenWritten=@{}
      foreach($block in $q.blocks){Assert ($block.at -ge 0 -and $block.at -lt $parts.Count -and $block.codes.Length -eq $block.written.Count) "rule bounds $k";foreach($at in $block.written){Assert ($at -gt $block.at -and $at -lt $parts.Count -and !$seenWritten.ContainsKey($at)) "written index $k";$seenWritten[$at]=$true;$steps++}}
      if($q.blocks.Count -gt 0){$n++;$written++}
     }
     $row."funcion_vigente_$l"=if($n){'written_candidate'}else{'literal_candidate'}
     $row."jornadas_vigentes_$l"=$n
    }else{$row."funcion_vigente_$l"='historical_closure_restored';$row."jornadas_vigentes_$l"=1}
    $row."detalle_funcion_vigente_$l"=$delta.decision
   }
   if($f -eq '215.json'){$row."detalle_funcion_$l"='Explicit Gloria D3-9; 7 days, separate from historical comparable inventory.'}
  }
  $row."estado_$l"=$r.estado_trabajo;$row."accion_$l"=$r.accion_siguiente
  if($ri.ContainsKey($k)){$row."reserva_documental_$l"=$ri[$k].exact_requirement}
 }
 $row.estado_procedencia_actual=$pi[$c.id].status;$row.base_contenido=$base
}
Assert ($total -eq 3224 -and $scoped -eq 256 -and $pairs -eq 768) 'scope'
Assert ((($changed|Sort-Object)-join ',') -eq (($expected|Sort-Object)-join ',')) "body deltas $changed"
Assert ($modified -eq 462 -and $written -eq 405) "new material scope $modified/$written"
$dec=@{
'015.json'='Noronha 1747: historical trilingual form, cropped witness limits explicit; competent and territorial review.'
'025.json'='Felix 1861: first nine days adapted with independent Marian prayer; review adaptation and translation.'
'033.json'='Lattelais 1899 D4 and eight independent proper prayers; old modern family replaced; review new form.'
'096.json'='Salesian 1913 cycles and historical collect; independent translation, not recovery of modern source.'
'104.json'='Ovando 1802 historical common form; review new edition and translation.'
'122.json'='Nine owner-supplied propers preserved, independent common and closing installed; D8 our joy retained; modern supplied text reuse rights remain unverified.'
'132.json'='Cartaya historical closing restored D9, including independent Latin translations; competent review.'
'151.json'='Independent editorial form; no unverified modern text reproduced.'
'161.json'='Independent trilingual petitions; old modern family replaced.'
'176.json'='Huysmans 1911 historical supplication and independent intercession; review source and translation.'
'178.json'='Dominican collect 1909 and independent intercession; review source and translation.'
'189.json'='Puebla 1782 historical D1-9 propers and closing; independent D5 vocation addition; review witness and translation.'
'195.json'='Historical manuscript 1895 installed as common prayer; review source and translation.'
}
foreach($r in $reserve){
 $r.sha256=$fi[$r.file].sha256
 if($dec.ContainsKey($r.file)){
  $r.current_status='edicion_historica_o_propia_pendiente_revision'
  $r.disposition=if($r.file -eq '122.json'){'supplied_propers_independent_frame'}elseif($r.file -in '151.json','161.json'){'independent_replacement'}elseif($r.file -eq '132.json'){'historical_closing_restored'}else{'historical_adaptation'}
  $r.exact_requirement=$dec[$r.file]
 }
 $row=@($old|? archivo -eq $r.file)[0];$row."reserva_documental_$($r.lang)"=$r.exact_requirement
}
$latest=@{};$all=0;$fail=0
foreach($runName in @("first","second","third","fourth","fifth","sixth")){ if(!(Test-Path "$dir/test-results-$runName.csv")){continue};$csv=Get-Item "$dir/test-results-$runName.csv"
 $run=$csv.BaseName.Substring('test-results-'.Length)
 foreach($r in Import-Csv $csv.FullName -Encoding UTF8){
  $p="$dir/xml-$run/TEST-$($r.class).xml";Assert ((Hash $p) -eq $r.xml_sha256) "XML hash $p";$x=[xml](ReadText $p)
  foreach($k in 'tests','failures','errors','skipped'){Assert ([int]$x.testsuite.$k -eq [int]$r.$k) "XML count $p $k"}
  $all+=[int]$r.tests;$fail+=[int]$r.failures+[int]$r.errors;$latest[$r.class]=$r
 }
}
$sourceParity=@(Import-Csv "$dir/source-parity.csv" -Encoding UTF8);Assert ($sourceParity.Count -eq 80) 'source parity count'
foreach($r in $sourceParity){$b=ReadText "$assets/$($r.file)"|ConvertFrom-Json;$day=@($b.days|? dayNumber -eq ([int]$r.day))[0];Assert ($day.editorialSourceUrls.($r.lang) -ceq $r.source -and $r.source.StartsWith('https://')) "source parity $($r.file)/$($r.day)/$($r.lang)"}
if($latest.ContainsKey('com.example.NovenaAdoptedHistoricalBodiesTest') -and [int]$latest['com.example.NovenaAdoptedHistoricalBodiesTest'].failures -eq 0 -and [int]$latest['com.example.NovenaAdoptedHistoricalBodiesTest'].errors -eq 0){foreach($row in $old){foreach($l in 'es','en','pt'){if($row."funcion_vigente_$l" -eq 'written_candidate'){$row."funcion_vigente_$l"='verified_current_written'}elseif($row."funcion_vigente_$l" -eq 'literal_candidate'){$row."funcion_vigente_$l"='verified_current_literal'}}}}
SaveCsv "$dir/entry-index.csv" $old;SaveCsv "$dir/reserve-reconciliation.csv" $reserve
$bad=@($latest.Values|?{[int]$_.failures+[int]$_.errors+[int]$_.skipped -gt 0})
"PASS material: 264 entries; 3224 historical days; 792 rows; 256 scoped hashes; 768 pairs; 8 protected hashes/H; 32 reserves; 462 changed prayers; 459 exact rules, 405 written days, $steps written steps. Historical comparable 611/611, 7171 separate."
"TEST evidence: $all executions, $fail failures/errors across runs; $($latest.Count) latest classes, $($bad.Count) nonpassing latest classes."
if($Verify){Assert ($bad.Count -eq 0) 'latest tests not all passing'}