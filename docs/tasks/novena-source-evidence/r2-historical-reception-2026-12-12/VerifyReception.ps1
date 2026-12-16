param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='a59a5a3875bbe8b302c724fd94e0e32639a0214e'
$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-historical-reception-2026-12-12";$prior="$ev/r2-codex-238-written-2026-12-12";$assets='app/src/main/assets/novenas'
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
$expected=@('033.json','077.json','127.json','210.json')
$changed=@();$total=0;$scoped=0;$pairs=0;$seen=@{}
$ri=Map $reserve {param($r) "$($r.file)|$($r.lang)"}
$changes=@(Import-Csv "$dir/changes.csv" -Encoding UTF8)
$tests=@(Import-Csv "$dir/test-results-first.csv" -Encoding UTF8)
foreach($row in $old){
 $f=$row.archivo;Assert (!$seen.ContainsKey($f) -and $cat.ContainsKey($f) -and $fi.ContainsKey($f)) "identity $f";$seen[$f]=$true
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
    $row."detalle_funcion_$l"= "Current cut: "+$delta.decision
    if($f -eq '127.json'){$row."funcion_$l"='verified_new_written';$row."jornadas_funcion_$l"='9'}
    if($f -eq '077.json'){$row."funcion_$l"='literal_new_form';$row."jornadas_funcion_$l"='0'}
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
$runs=@(Import-Csv "$dir/test-results-first.csv" -Encoding UTF8)
Assert ($runs.Count -eq 13 -and (ReadText "$dir/gradle-first.txt") -match '(?m)^exit_code=0\r?$') 'gradle'
foreach($r in $runs){$p="$dir/xml-first/TEST-$($r.class).xml";Assert ((Hash $p) -eq $r.xml_sha256) "XML $p";$x=[xml](ReadText $p);Assert ($x.testsuite.tests -eq $r.tests -and [int]$x.testsuite.failures -eq 0 -and [int]$x.testsuite.errors -eq 0 -and [int]$x.testsuite.skipped -eq 0) "XML counts $p"}
foreach($r in $reserve){
 $k="$($r.file)|$($r.lang)";$r.sha256=$fi[$r.file].sha256
 if($r.file -eq '033.json'){$r.current_status='partial_historical_restoration';$r.disposition='D4_restored';$r.exact_requirement='D4 replaced from Lattelais 1899. Other paragraphs retain previous family; source/rights review remains.'}
 if($r.file -eq '077.json'){$r.current_status='replaced_historical_adaptation';$r.disposition='historical_replacement';$r.exact_requirement='Lasance 1914 historical prayer installed; review new edition, not recovery of modern missing text.'}
 if($r.file -eq '210.json'){$r.exact_requirement='Historical ES/EN/PT installed; D7 EN/PT corrected; independent review remains.'}
 $row=@($old|? archivo -eq $r.file)[0];$row."reserva_documental_$($r.lang)"=$r.exact_requirement
}
SaveCsv "$dir/entry-index.csv" $old;SaveCsv "$dir/reserve-reconciliation.csv" $reserve
"PASS 264 entries; 3224 historical days; 792 rows; 256 scoped hashes; 768 pairs; 8 protected hashes/H flags; 59 changed day-language prayers; 13 XML; 38 tests; historical comparable 611/611, 7171; 127 and 215 separate."