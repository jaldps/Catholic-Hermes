param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='d25b3fea31bbfb2919e5e79a167ee7bb215dbc67'
$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-owner-historical-translations-2026-12-12";$prior="$ev/r2-owner-decisions-2026-12-12";$assets='app/src/main/assets/novenas'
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
$expected=@('132.json','210.json')
$changed=@();$total=0;$scoped=0;$pairs=0;$seen=@{}
$tr=@(Import-Csv "$dir/translation-integration.csv" -Encoding UTF8);$ti=Map $tr {param($r) "$($r.file)|$($r.lang)"}
Assert ($tr.Count -eq 6 -and ($tr|Measure-Object changed_prayers -Sum).Sum -eq 36) 'translation count'
foreach($r in $reserve){
 if($r.file -in $expected){$mr=$mi["$($r.file)|$($r.lang)"];$r.current_status=$mr.estado_trabajo;$r.sha256=$mr.sha256_candidato;$r.witnesses=$mr.fuentes_registradas;$r.exact_requirement='Historical replacement now installed in ES/EN/PT; independent linguistic and pastoral review, applicable territorial rights review; the modern family is a separate witness.'}
}
$ri=Map $reserve {param($r) "$($r.file)|$($r.lang)"}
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
    $t=$ti[$k];$count=0
    for($i=0;$i -lt 9;$i++){if($before.days[$i].prayer.$l -cne $b.days[$i].prayer.$l){$count++};Assert ($b.days[$i].prayer.$l -ceq $b.days[$i].meditation.$l) "meditation $k $i"}
    Assert ($t.before -eq $oldSha -and $t.after -eq $sha -and $count -eq [int]$t.changed_prayers -and $distinct.Count -eq 9) "translation $k"
    $class=if($f -eq '210.json' -and $l -ne 'pt'){'com.example.NovenaExtendedReviewedBodiesTest'}else{'com.example.NovenaLot61SequencesTest'}
    $digest=(@($tests|? class -eq $class)[0]).xml_sha256
    $row."detalle_funcion_$l"="written_guard; nine days; historical edition; $class; SHA256 $digest"
   }
  }
  $row."estado_$l"=$r.estado_trabajo;$row."accion_$l"=$r.accion_siguiente
  if($ri.ContainsKey($k)){$row."reserva_documental_$l"=$ri[$k].exact_requirement}
 }
 $row.estado_procedencia_actual=$pi[$c.id].status;$row.base_contenido=$base
}
Assert ($total -eq 3224 -and $scoped -eq 256 -and $pairs -eq 768) 'scope'
Assert ((($changed|Sort-Object)-join ',') -eq (($expected|Sort-Object)-join ',')) "body deltas $changed"
$past=@(Import-Csv "$dir/pastoral-additions.csv" -Encoding UTF8);Assert ($past.Count -eq 16) 'pastoral additions'
foreach($r in $past){$b=ReadText "$assets/$($r.file)"|ConvertFrom-Json;Assert ($b.days[[int]$r.day-1].editorialNote.($r.lang).Contains($r.addition)) 'pastoral parity'}
$runs=0;$attempts=0;$latest=@{}
foreach($tag in 'first','pastoral'){
 $rows=@(Import-Csv "$dir/test-results-$tag.csv" -Encoding UTF8)
 foreach($r in $rows){$p="$dir/xml-$tag/TEST-$($r.class).xml";Assert ((Hash $p) -eq $r.xml_sha256) "XML $p";$x=[xml](ReadText $p);Assert ($x.testsuite.tests -eq $r.tests -and $x.testsuite.failures -eq $r.failures -and $x.testsuite.errors -eq $r.errors -and $x.testsuite.skipped -eq $r.skipped -and [int]$r.failures -eq 0 -and [int]$r.errors -eq 0 -and [int]$r.skipped -eq 0) "XML counts $p";$latest[$r.class]=$r;$runs++;$attempts+=[int]$r.tests}
 Assert ((ReadText "$dir/gradle-$tag.txt") -match '(?m)^exit_code=0$') "gradle $tag"
}
Assert ($runs -eq 15 -and $attempts -eq 44 -and $latest.Count -eq 12 -and ($latest.Values|Measure-Object tests -Sum).Sum -eq 39) 'test totals'
SaveCsv "$dir/entry-index.csv" $old;SaveCsv "$dir/reserve-reconciliation.csv" $reserve
"PASS: $priorCount prior evidence blobs; 264 entries; 3224 days; 792 rows; 256 scoped hashes; 768 pairs; 8 protected hashes and H flags; 36 translated day-language bodies; 16 pastoral additions; 15 XML/44 executions/39 latest methods; 32 historical reserves reconciled; ritual credit unchanged."
