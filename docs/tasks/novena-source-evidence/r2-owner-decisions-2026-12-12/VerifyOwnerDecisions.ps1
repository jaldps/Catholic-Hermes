param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='86ce7ff5b5938a9b013b7a873b3022ff7f94229c'
$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-owner-decisions-2026-12-12";$prior="$ev/r2-codex-final-reception-2026-12-12";$assets='app/src/main/assets/novenas'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Map($rows,$key){$out=@{};foreach($r in $rows){$k=& $key $r;Assert (![string]::IsNullOrEmpty([string]$k) -and !$out.ContainsKey($k)) "duplicate/missing $k";$out[$k]=$r};$out}
function SaveCsv($p,$rows){$s=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;if($Apply){Assert (!(Test-Path $p)) "already exists $p";[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$s,$u)};if($Verify){Assert ((ReadText $p) -ceq $s) "output $p"}}
Assert (!($Apply -and $Verify)) 'mode';Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD;Assert ($LASTEXITCODE -eq 0) 'ancestry'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
# Chain to the already verified reception, not its obsolete working-tree hashes.
foreach($p in @(git ls-tree -r --name-only $base $prior 'docs/tasks/novena-codex-r2-final-work' "$ev/lot68-2026-12-12" "$ev/r2-consolidation-2026-12-12/documentary-auxiliary")){
 Assert ((git hash-object $p) -eq (git rev-parse "${base}:$p")) "prior blob $p"
}
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fixture='app/src/test/resources/novena-body-hashes.json'
$m=@(Import-Csv $matrix -Encoding UTF8);$mi=Map $m {param($r) "$($r.archivo)|$($r.idioma)"}
$cat=Map (ReadText "$assets/index.json"|ConvertFrom-Json) {param($r) $r.bodyFile}
$fi=Map (ReadText $fixture|ConvertFrom-Json) {param($r) $r.file}
$old=@(Import-Csv "$prior/entry-index.csv" -Encoding UTF8)
$q=@(Import-Csv "$ev/r2-consolidation-2026-12-12/documentary-auxiliary/current-32-decisions.csv" -Encoding UTF8)
$qi=Map $q {param($r) "$($r.file)|$($r.lang)"}
$pro=@();foreach($p in Get-ChildItem "$assets/provenance" -File -Filter '*.json'){foreach($r in (ReadText $p.FullName|ConvertFrom-Json)){$pro+=$r}}
$pi=Map $pro {param($r) $r.id}
Assert ($cat.Count -eq 264 -and $fi.Count -eq 264 -and $old.Count -eq 264 -and $pi.Count -eq 264 -and $mi.Count -eq 792 -and $qi.Count -eq 32) 'cardinality'
$protected=@{'012.json'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262.json'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263.json'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267.json'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268.json'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269.json'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271.json'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276.json'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
$expected=@('046.json','055.json','096.json','104.json','122.json','132.json','161.json','210.json','212.json','215.json','222.json','238.json','265.json')
$changed=@();$total=0;$seen=@{};$scoped=0;$pairs=0
$reserve=@();foreach($r in $q){
 $k="$($r.file)|$($r.lang)";$mr=$mi[$k]
 $disp='retained';$req=$r.exact_requirement
 switch($r.file){
  '132.json'{$disp='historical_replacement';$req='Cartaya historical alternative installed in PT by owner decision; independent linguistic/pastoral review. The earlier parish edition remains a separate witness.'}
  '210.json'{$disp='historical_replacement';$req='Vilarino historical alternative installed in PT by owner decision; independent linguistic/pastoral review. No new text from restricted CNP series.'}
  '161.json'{$disp='clause_restored';$req='Parish-attested clause restored in ES/EN/PT; source authorship/reuse scope and independent translation review remain unverified.'}
  '122.json'{$disp='partial_nine_petitions';$req='Nine owner-supplied petitions installed EN and own ES/PT translations; D8 our joy retained, punctuation regularized. Remaining opening continuation and full closing require reusable source or permission; review of third-party rights and translations.'}
  '096.json'{$req='Owner-selected Caballeros de la Virgen 2025 full alternative differs from installed Salesian family. Establish reuse and translation permission; original nine missing and ambiguous rubric not fabricated.'}
  '104.json'{$req='New ES/EN references sanjudastadeo.org. Nine Spanish propers require verified reuse; English complete form is distinct. PT translation of full ES remains contingent.'}
 }
 $reserve+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$r.lang;origin=$r.origin;previous_status=$r.status;current_status=$mr.estado_trabajo;disposition=$disp;sha256=$mr.sha256_candidato;permission=$mr.permiso_documental_previo;certification=$mr.verificado_integral;witnesses=$mr.fuentes_registradas;exact_requirement=$req;previous_requirement=$r.exact_requirement}
}
$ri=Map $reserve {param($r) "$($r.file)|$($r.lang)"}
foreach($row in $old){
 $f=$row.archivo;Assert (!$seen.ContainsKey($f) -and $cat.ContainsKey($f) -and $fi.ContainsKey($f)) "identity $f";$seen[$f]=$true
 $c=$cat[$f];$sha=$fi[$f].sha256;$ex=$protected.ContainsKey($f)
 Assert ($c.id -eq $row.id -and $pi.ContainsKey($c.id) -and $c.dayNumbers.Count -eq [int]$row.jornadas_historicas -and (($row.alcance -ne 'R2') -eq $ex)) "identity $f"
 $total+=$c.dayNumbers.Count
 if($row.sha256_matriz -ne $sha){$changed+=$f};$row.sha256_matriz=$sha
 if($ex){Assert ((Hash "$assets/$f") -eq $protected[$f] -and (git ls-files -v -- "$assets/$f") -eq "H $assets/$f") "protected $f"}
 else{
  $scoped++;Assert ((Hash "$assets/$f") -eq $sha) "fixture $f"
  $b=ReadText "$assets/$f"|ConvertFrom-Json;Assert (($b.days.dayNumber -join ',') -ceq ($c.dayNumbers -join ',')) "days $f"
  if($f -eq '232.json'){Assert ($c.dayNumbers.Count -eq 144 -and 'editorial_suspended' -in $c.tags) '232 suspended'}
  if($f -eq '143.json'){Assert ('editorial_suspended' -notin $c.tags) '143 active'}
 }
 foreach($l in 'es','en','pt'){
  $k="$f|$l";$r=$mi[$k]
  Assert ($r.id -eq $c.id -and $r.titulo -ceq $c.title.$l -and [int]$r.jornadas -eq $c.dayNumbers.Count -and $r.sha256_candidato -eq $sha -and $r.permiso_documental_previo -eq 'no_inspeccionado' -and $r.verificado_integral -eq 'no_certificado') "matrix $k"
  if(!$ex){
   $pairs++;$texts=@($b.days|%{[string]$_.prayer.$l}|%{$_.Trim()}|?{$_ -ne ''});$distinct=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal);foreach($t in $texts){[void]$distinct.Add($t)}
   Assert ($texts.Count -eq [int]$r.prayer_no_vacios -and $distinct.Count -eq [int]$r.prayer_distintos) "counts $k"
   foreach($d in $b.days){if($d.editorialNote){Assert ($null -ne $d.editorialNote.$l) "non-null note $k day $($d.dayNumber)"}}
   if($f -eq '232.json'){Assert ($texts.Count -eq 0) '232 body'}
  }
  $row."estado_$l"=$r.estado_trabajo;$row."accion_$l"=$r.accion_siguiente
  if($ri.ContainsKey($k)){$row."reserva_documental_$l"=$ri[$k].exact_requirement}
  if($f -eq '238.json'){$row."detalle_funcion_$l"='Owner-directed three named prayers, manual counter, named-only narration; separate from historical credited inventory.'}
  if($f -eq '055.json' -and $l -eq 'pt'){$row."detalle_funcion_$l"='Four Hail Marys, one Our Father and one Glory Be written; new manual controls; separate from historical inventory.'}
 }
 $row.estado_procedencia_actual=$pi[$c.id].status;$row.base_contenido=$base
}
Assert ($total -eq 3224 -and $scoped -eq 256 -and $pairs -eq 768) 'scope'
Assert ((($changed|Sort-Object)-join ',') -eq (($expected|Sort-Object)-join ',')) "body deltas $changed"
Assert (@($reserve|? disposition -eq 'historical_replacement').Count -eq 2 -and @($reserve|? disposition -eq 'clause_restored').Count -eq 3 -and @($reserve|? disposition -eq 'partial_nine_petitions').Count -eq 3) 'reserve transitions'
SaveCsv "$dir/entry-index.csv" $old;SaveCsv "$dir/reserve-reconciliation.csv" $reserve
# Each fresh run's original XML must match its recorded digest, even failures.
 $latest=@{};$runs=0;$attempts=0;$failures=0
 foreach($tag in 'first','repair','final'){
  $rows=@(Import-Csv "$dir/test-results-$tag.csv" -Encoding UTF8)
  foreach($r in $rows){$p="$dir/xml-$tag/TEST-$($r.class).xml";Assert ((Hash $p) -eq $r.xml_sha256) "XML $p";$x=[xml](ReadText $p);Assert ($x.testsuite.tests -eq $r.tests -and $x.testsuite.failures -eq $r.failures -and $x.testsuite.errors -eq $r.errors -and $x.testsuite.skipped -eq $r.skipped) "XML counts $p";$latest[$r.class]=$r;$runs++;$attempts+=[int]$r.tests;$failures+=[int]$r.failures}
 }
 Assert ($runs -eq 42 -and $attempts -eq 116 -and $failures -eq 11 -and $latest.Count -eq 28 -and (($latest.Values|Measure-Object tests -Sum).Sum -eq 76)) 'test totals'
 foreach($r in $latest.Values){Assert ([int]$r.failures -eq 0 -and [int]$r.errors -eq 0 -and [int]$r.skipped -eq 0) "latest $($r.class)"}
 $markers=@(Import-Csv "$dir/markers-final.csv" -Encoding UTF8)
 Assert ($markers.Count -eq 3) '238 markers'
 foreach($l in 'es','en','pt'){Assert (@($markers|? {$_.marker -eq 'R2_OWNER' -and $_.id -eq '238' -and $_.lang -eq $l -and $_.days -eq '275' -and $_.kind -eq 'required_named_manual_only'}).Count -eq 1) "238 $l"}
 $captures=0
 foreach($tag in 'first','repair'){foreach($r in @(Import-Csv "$dir/captures-$tag/captures.csv" -Encoding UTF8)){$p="$dir/captures-$tag/$($r.file)";Assert ((Hash $p) -eq $r.sha256 -and (Get-Item $p).Length -eq [long]$r.bytes) "capture $p";$captures++}}
 Assert ($captures -eq 9) 'capture count'
 'Tests: 76 latest methods in 28 classes passed; 116 executions, 11 historical failures preserved; 42 XML; 9 captures; 825 named-only day-language controls verified.'
'Owner decisions: 264 entries, 3224 historical days, 792 rows, 256 scoped hashes, 768 pairs, 13 body asset deltas, 8 protected hashes/H flags, 32 historical reserve decisions reconciled. Historical ritual credit unchanged; new functional controls separately evidenced.'
