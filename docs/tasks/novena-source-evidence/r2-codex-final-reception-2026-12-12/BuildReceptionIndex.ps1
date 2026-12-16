param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='ca64b9eb4758bbe7709d53b31e96155f3a160c26'
$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-codex-final-reception-2026-12-12";$agent='docs/tasks/novena-codex-r2-final-work';$assets='app/src/main/assets/novenas'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Map($rows,$key){$out=@{};foreach($r in $rows){$k=& $key $r;Assert (![string]::IsNullOrEmpty([string]$k)) "missing key from $($r.GetType().FullName) for $key";Assert (!$out.ContainsKey($k)) "duplicate $k";$out[$k]=$r};$out}
function SaveCsv($p,$rows){$s=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;if($Apply){Assert (!(Test-Path $p)) "already exists $p";[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$s,$u)};if($Verify){Assert ((ReadText $p) -ceq $s) "output $p"}}
Assert (!($Apply -and $Verify)) 'mode';Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD;Assert ($LASTEXITCODE -eq 0) 'ancestry'
if($Apply){Assert ((git rev-parse HEAD) -eq $base -and @(git diff --cached --name-only).Count -eq 0) 'base/stage';foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}}
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fixture='app/src/test/resources/novena-body-hashes.json';$old="$ev/r2-closeout-index-2026-12-12/entry-index.csv"
$duration="$ev/lot68-2026-12-12/duration-coverage.csv";$outside="$ev/lot68-2026-12-12/outside-counter-inventory.csv";$reserve="$ev/r2-consolidation-2026-12-12/documentary-auxiliary/current-32-decisions.csv"
$inputs=@{};$inputs[$matrix]='dffaaf4bfad8a63941ddd2edfaf126d991f54e8bf347ce6e7d0d0b9f8182a452';$inputs[$fixture]='42edc71f8c757b4023fe59e4901179f037325f2924b70bd6ade8216f59dac6a6';$inputs[$old]='fb9549e8b68f8782349e66e9f0608f0c9428db4fd1c83f4099bde88e39942466';$inputs[$duration]='091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707';$inputs[$outside]='fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176';$inputs[$reserve]='a94dfae5c17eac0f81d4e41951afde27cbcea786262b2a1d524b70b178a1d502';$inputs["$assets/index.json"]='6cb2a990026f288b4ef1de69364ebd6808e4ead946ee4b24f202e3b6270442a3';$inputs["$dir/verify-prior.txt"]='409294c5228a99b43fcdf853556295fc5d7617fe99af0b8d273b42454b628dcc'
foreach($p in $inputs.Keys){Assert ((Hash $p) -eq $inputs[$p]) "input $p"}
$candidate='6bb1b99de878ffd82f996cf47dfe4942977fe1ca'
foreach($p in @(git ls-tree -r --name-only $candidate $agent)){Assert ((git hash-object --no-filters $p) -eq (git rev-parse "${candidate}:$p")) "agent blob $p"}
Assert ((git hash-object --no-filters "$dir/C-f651485e.md") -eq (git rev-parse "${base}:$agent/C.md")) 'old C'
$m=@(Import-Csv $matrix -Encoding UTF8);$mi=Map $m {param($r) "$($r.archivo)|$($r.idioma)"}
$cat=Map (ReadText "$assets/index.json"|ConvertFrom-Json) {param($r) $r.bodyFile};$fi=Map (ReadText $fixture|ConvertFrom-Json) {param($r) $r.file}
$d=@(Import-Csv $duration -Encoding UTF8);$o=@(Import-Csv $outside -Encoding UTF8);$di=Map ($d+$o) {param($r) "$($r.file)|$($r.lang)"}
$q=@(Import-Csv $reserve -Encoding UTF8);$qi=Map $q {param($r) "$($r.file)|$($r.lang)"};$snapshot=@(Import-Csv $old -Encoding UTF8)
$pro=@();foreach($p in @(Get-ChildItem "$assets/provenance" -File -Filter '*.json')){$rows=ReadText $p.FullName|ConvertFrom-Json;foreach($r in $rows){$pro+=$r}};$pi=Map $pro {param($r) $r.id}
Assert ($cat.Count -eq 264 -and $fi.Count -eq 264 -and $snapshot.Count -eq 264 -and $pi.Count -eq 264 -and $mi.Count -eq 792 -and $di.Count -eq 768 -and $qi.Count -eq 32) 'cardinality'
Assert (@($q|Where-Object origin -eq 'original_omission').Count -eq 13 -and @($q|Where-Object origin -eq 'later_documented_omission').Count -eq 5 -and @($q|Where-Object origin -eq 'linked_abbreviated_form').Count -eq 14) 'reserve partition'
foreach($k in $qi.Keys){Assert ($mi.ContainsKey($k) -and $mi[$k].estado_trabajo -eq $qi[$k].status -and $qi[$k].permission -eq 'no_inspeccionado' -and $qi[$k].certification -eq 'no_certificado') "reserve $k"}
$ordinary=@($d|Where-Object {$_.duration -eq 'ordinary' -and $_.status -eq 'verified'});$special=@($d|Where-Object {$_.duration -eq 'special' -and $_.status -eq 'verified'});$reserved=@($d|Where-Object status -eq 'reserved')
Assert ($ordinary.Count -eq 591 -and ($ordinary|Measure-Object actual_days -Sum).Sum -eq 5319 -and $special.Count -eq 18 -and ($special|Measure-Object actual_days -Sum).Sum -eq 1302 -and $reserved.Count -eq 2 -and ($reserved|Measure-Object actual_days -Sum).Sum -eq 550 -and @($reserved|Where-Object {$_.file -ne '238.json' -or $_.lang -notin 'en','pt'}).Count -eq 0 -and $o.Count -eq 157) 'coverage'
Assert (@($o|Where-Object status -eq 'contextual_link_verified').Count -eq 2 -and @($o|Where-Object {$_.status -eq 'contextual_link_verified' -and ($_.file -ne '016.json' -or $_.lang -notin 'en','pt')}).Count -eq 0) 'contextual only'
$protected=@{'012.json'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262.json'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263.json'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267.json'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268.json'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269.json'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271.json'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276.json'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
$struct=@(Import-Csv "$agent/B-structural.csv" -Encoding UTF8);$num=@(Import-Csv "$agent/B-numeric.csv" -Encoding UTF8);$si=Map $struct {param($r) $r.asset};$ni=Map $num {param($r) "$($r.asset)|$($r.lang)"}
Assert ($si.Count -eq 56 -and $ni.Count -eq 29) 'B counts'
$indications=@();foreach($type in 'structural','numeric'){
 $rows=if($type -eq 'structural'){$struct}else{$num}
 foreach($r in $rows){$f=$r.asset;$l=if($type -eq 'structural'){'es'}else{$r.lang};$k="$f|$l";Assert ($cat.ContainsKey($f) -and $mi.ContainsKey($k)) "B key $k";if($type -eq 'structural'){Assert ($r.id -eq $cat[$f].id -and [int]$r.days -eq $cat[$f].dayNumbers.Count) "B identity $f"}
  $sha=$fi[$f].sha256;$change=if($f -eq '210.json'){Assert ($r.sha256 -eq '0586be11d2b7832e8ab74d315b3bff05365e4c3db47e82753b280839c7e4b5d6' -and $sha -eq '69250b0545b9d013bfdca9d67f76e580a1eed65c1f1080d6f6773039bb3665b5') '210 delta';'1b629701: nota D1/procedencia; cuerpo intacto'}else{Assert ($r.sha256 -eq $sha) "B hash $k";'sin cambio de hash'}
  $disposition=if($protected.ContainsKey($f)){'excluido R2; referencia historica solamente'}elseif($f -eq '222.json'){'candidato separado; decision editorial pendiente'}elseif($f -in '146.json','150.json','234.json'){'metadato de intencion aplicado; cuerpo intacto'}elseif($f -in '009.json','010.json','015.json','082.json','096.json','099.json','192.json','255.json'){'contraste A; mantener orden y reserva de recensión'}else{'mantener disposición local documentada; no nuevo defecto demostrado'}
  $indications += [pscustomobject][ordered]@{tipo=$type;archivo=$f;idioma=if($type -eq 'structural'){'es/en/pt'}else{$l};indicio=if($type -eq 'structural'){$r.classification+'; '+$r.anchor_reviewed}else{$r.days_with_different_digit_tokens+'; '+$r.disposition};sha_codex=$r.sha256;sha_actual=$sha;transicion=$change;estado_matriz=$mi[$k].estado_trabajo;accion_matriz=$mi[$k].accion_siguiente;disposicion_recepcion=$disposition}
 }
}
Assert ($indications.Count -eq 85) 'B disposition records'
$changed=@();$total=0;$seen=@{};foreach($row in $snapshot){$f=$row.archivo;Assert (!$seen.ContainsKey($f) -and $cat.ContainsKey($f) -and $fi.ContainsKey($f)) "snapshot $f";$seen[$f]=$true;$c=$cat[$f];$ex=$protected.ContainsKey($f);$sha=$fi[$f].sha256
 Assert ($c.id -eq $row.id -and $pi.ContainsKey($c.id) -and $c.dayNumbers.Count -eq [int]$row.jornadas_historicas -and (($row.alcance -ne 'R2') -eq $ex)) "identity $f"
 $total+=$c.dayNumbers.Count
 if($row.sha256_matriz -ne $sha){$changed+=$f};$row.sha256_matriz=$sha
 if($ex){Assert ((Hash "$assets/$f") -eq $protected[$f] -and (git ls-files -v -- "$assets/$f") -eq "H $assets/$f") "protected $f"}else{
  Assert ((Hash "$assets/$f") -eq $sha) "fixture $f";$body=ReadText "$assets/$f"|ConvertFrom-Json;Assert (($body.days.dayNumber -join ',') -ceq ($c.dayNumbers -join ',')) "days $f"
  if($f -eq '232.json'){Assert ($c.dayNumbers.Count -eq 144 -and 'editorial_suspended' -in $c.tags) '232 suspended'};if($f -eq '143.json'){Assert ('editorial_suspended' -notin $c.tags) '143 active'}
 }
 foreach($l in 'es','en','pt'){$k="$f|$l";$r=$mi[$k];Assert ($r.id -eq $c.id -and $r.titulo -ceq $c.title.$l -and [int]$r.jornadas -eq $c.dayNumbers.Count -and $r.sha256_candidato -eq $sha -and $r.permiso_documental_previo -eq 'no_inspeccionado' -and $r.verificado_integral -eq 'no_certificado' -and ($di.ContainsKey($k) -ne $ex)) "matrix $k"
  if(!$ex){$texts=@($body.days|ForEach-Object {[string]$_.prayer.$l}|ForEach-Object {$_.Trim()}|Where-Object {$_ -ne ''});$distinct=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal);foreach($t in $texts){[void]$distinct.Add($t)};Assert ($texts.Count -eq [int]$r.prayer_no_vacios -and $distinct.Count -eq [int]$r.prayer_distintos) "prayer counts $k";Assert ([int]$di[$k].actual_days -eq $c.dayNumbers.Count -and $row."funcion_$l" -eq $di[$k].status) "functional row $k";if($f -eq '232.json'){Assert ($texts.Count -eq 0) '232 body'}}
  $row."estado_$l"=$r.estado_trabajo;$row."accion_$l"=$r.accion_siguiente
  if($qi.ContainsKey($k)){Assert ($row."reserva_documental_$l" -ceq $qi[$k].exact_requirement) "reserve snapshot $k"}
 }
 $row|Add-Member NoteProperty estado_procedencia_actual $pi[$c.id].status
 $row|Add-Member NoteProperty intencion_catalogo_es $c.patron.es
 $row|Add-Member NoteProperty intencion_catalogo_en $c.patron.en
 $row|Add-Member NoteProperty intencion_catalogo_pt $c.patron.pt
 $row|Add-Member NoteProperty recepcion_codex_B (@($indications|Where-Object archivo -eq $f|ForEach-Object {$_.tipo+': '+$_.disposicion_recepcion}) -join ' | ')
 $row|Add-Member NoteProperty base_contenido $base
}
Assert ($total -eq 3224 -and ($changed -join ',') -eq '210.json,270.json' -and @($snapshot|Where-Object alcance -eq 'R2').Count -eq 256) 'snapshot delta'
SaveCsv "$dir/entry-index.csv" $snapshot;SaveCsv "$dir/B-reconciliation.csv" $indications
'Reception index: 264 entries, 3224 historical days, 792 matrix rows, 256 scoped hashes, 768 functional rows, 85 Codex indications, 32 documentary reserves, 609/611 ritual pairs, 6621 credited days, 550 reserved. Historical index hash deltas: 210 and 270 only. Eight protected hashes and H flags unchanged.'
