param([string[]]$Runs=@('first'),[switch]$StaticOnly)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/r2-consolidation-2026-12-12'
$e='docs/tasks/novena-source-evidence'
$base='376a53c8479bf85f1172293a3a60d498f6bdd520'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Assert($ok,$why){if(!$ok){throw $why}}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD
Assert ($LASTEXITCODE -eq 0) 'baseline not ancestor'
# VerifyLot71 ran on the unchanged input tree before the intentional hash
# transition. Historical verifiers pin their then-current matrix, fixture and
# provenance, so preserve that invocation, its exact output, and inputs.
$log="$dir/verify-lot71-baseline.txt"
Assert ((Hash $log) -eq 'afb1d6b39dd734700cb01c17d0cdbffbfe245a62dc2234c2ed642758ba2ab696') 'baseline log'
$baseline=[IO.File]::ReadAllText((Resolve-Path $log).Path)
Assert ($baseline.Contains('Lot71 verified: 108 refrain day-languages, 3159 literal response spans; XML=12 final methods=36 classes=11 captures=14; markers=12')) 'baseline completion'
$changed=@(git diff --name-only $base -- "$e")
Assert (@($changed|?{!$_.StartsWith("$dir/")}).Count -eq 0) 'historical evidence changed'
& ([scriptblock]::Create((ReadText "$dir/ReviewPastoral.ps1"))) -Verify
$protected=@{'012'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
foreach($id in $protected.Keys){$p="app/src/main/assets/novenas/$id.json";Assert ((Hash $p) -eq $protected[$id] -and (git ls-files -v -- $p) -ceq "H $p") "protected $id"}
$fixture=ReadText 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json
$matrix=@(ReadText 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'|ConvertFrom-Csv)
Assert ($fixture.Count -eq 264 -and $matrix.Count -eq 792 -and @($fixture|Group-Object file|? Count -ne 1).Count -eq 0 -and @($matrix|Group-Object archivo,idioma|? Count -ne 1).Count -eq 0) 'fixture/matrix counts'
$map=@{};foreach($f in $fixture){$map[$f.file]=$f.sha256}
$rows=@($matrix|?{[IO.Path]::GetFileNameWithoutExtension($_.archivo) -notin $protected.Keys})
Assert ($rows.Count -eq 768) 'matrix exclusions'
foreach($g in $rows|Group-Object archivo){
 $file=$g.Name;$h=Hash "app/src/main/assets/novenas/$file"
 Assert ($g.Count -eq 3 -and $map[$file] -eq $h -and @($g.Group|? sha256_candidato -ne $h).Count -eq 0) "asset/matrix/fixture $file"
}
Assert (@($rows|Group-Object archivo).Count -eq 256) 'nonexcluded assets'
$inventory="$e/lot68-2026-12-12/duration-coverage.csv";$outside="$e/lot68-2026-12-12/outside-counter-inventory.csv";$follow="$e/lot71-2026-12-12/residual-followup.csv"
Assert ((Hash $inventory) -eq '091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707' -and (Hash $outside) -eq 'fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176' -and (Hash $follow) -eq '3fe342e1740f5759bd24e499c69c1ce3900518232b1b0528275c5b36854904ae') 'historical coverage hashes'
$c=@(Import-Csv $inventory -Encoding UTF8);$x=@(Import-Csv $outside -Encoding UTF8);$r=@(Import-Csv $follow -Encoding UTF8)
$o=@($c|? duration -eq 'ordinary');$s=@($c|? duration -eq 'special');$sv=@($s|? status -eq 'verified');$sr=@($s|? status -eq 'reserved')
Assert ($o.Count -eq 591 -and @($o|? status -ne 'verified').Count -eq 0 -and ($o|Measure-Object actual_days -Sum).Sum -eq 5319 -and $sv.Count -eq 18 -and ($sv|Measure-Object actual_days -Sum).Sum -eq 1302 -and $sr.Count -eq 2 -and ($sr|Measure-Object actual_days -Sum).Sum -eq 550 -and @($sr|?{$_.file -ne '238.json' -or $_.lang -notin @('en','pt')}).Count -eq 0) 'coverage'
Assert ($x.Count -eq 157 -and $r.Count -eq 157 -and @($c+$x|Group-Object file,lang|? Count -ne 1).Count -eq 0 -and @($x|? status -eq 'contextual_link_verified').Count -eq 2) 'partition'
$aux="$dir/documentary-auxiliary"
$hashes=@{'INVESTIGACION.md'='45549b7e01ade1fdffa035da3c35199162955b3ee0a4e3167bd397dd58551e3c';'current-32-decisions.csv'='a94dfae5c17eac0f81d4e41951afde27cbcea786262b2a1d524b70b178a1d502';'original-32-crosswalk.csv'='92b773d08366700b7284f81ed68266a18463d09d84fb50528b5093ac7e4360e7';'Verify-Documentary.ps1'='c365d5c71c84abe65ea3b038147d64bbf9471eac3498740e019a39efd5a525ca';'validation.json'='78d53a7071924859ee14147434cbf125eef493dcf88379e04a3bc0ad88d8567e'}
foreach($f in $hashes.Keys){Assert ((Hash "$aux/$f") -eq $hashes[$f]) "aux hash $f"}
Assert ((Hash "$dir/functional-auxiliary-report.md") -eq 'bd6b3e9fae95c2f88d1f7747fbb72b7bac1efa0b78573c5dcbf6a37e392128f2') 'functional auxiliary report'
$q=@(Import-Csv "$aux/current-32-decisions.csv" -Encoding UTF8);$old=@(Import-Csv "$aux/original-32-crosswalk.csv" -Encoding UTF8)
Assert ($q.Count -eq 32 -and $old.Count -eq 32 -and @($q|? status -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -eq 18 -and @($q|? status -eq 'enlace_completo_texto_local_abreviado').Count -eq 14 -and @($old|? decision -eq 'restauracion_local_pendiente_revision').Count -eq 19 -and @($old|? decision -eq 'reserva_original_vigente').Count -eq 13) 'documentary reconciliation'
foreach($i in $q){$m=@($rows|?{$_.archivo -eq $i.file -and $_.idioma -eq $i.lang});Assert ($m.Count -eq 1 -and $m[0].estado_trabajo -eq $i.status -and $m[0].sha256_candidato -eq $i.sha256 -and $m[0].permiso_documental_previo -eq $i.permission -and $m[0].verificado_integral -eq $i.certification) "reserve $($i.file) $($i.lang)"}
foreach($i in $old){$m=@($rows|?{$_.archivo -eq $i.file -and $_.idioma -eq $i.lang});Assert ($m.Count -eq 1 -and $m[0].estado_trabajo -eq $i.current_status -and $m[0].sha256_candidato -eq $i.current_sha256 -and $m[0].permiso_documental_previo -eq $i.permission -and $m[0].verificado_integral -eq $i.certification) "historical reserve $($i.file) $($i.lang)"}
'Static: 256/264/792/768; 591/591 ordinary, 18/20 special, 609/611 ritual, 6621 verified days, 550 reserved, 157 outside; 18+14 documentary; no new ritual accreditation.'
if($StaticOnly){return}
$expected=@('NovenaR2PastoralContextTest','NovenaR2PastoralContextUiTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaReaderDockRegressionTest','NovenaNarrationTest','NovenaLot69Test','NovenaLot66ProtectionTest')|%{"com.example.$_"}
$final=@{};$seen=@{};$xmlCount=0;$captureCount=0;$marks=@()
foreach($run in $Runs){
 Assert ($run -match '^[a-zA-Z0-9_-]+$' -and !$seen.ContainsKey($run)) 'run identity';$seen[$run]=$true
 $log=ReadText "$dir/gradle-$run.txt"
 $start=[DateTime]::Parse(([regex]::Match($log,'(?m)^start_utc=(.+)\r?$')).Groups[1].Value).ToUniversalTime()
 $end=[DateTime]::Parse(([regex]::Match($log,'(?m)^end_utc=(.+)\r?$')).Groups[1].Value).ToUniversalTime()
 $exit=[regex]::Match($log,'(?m)^exit_code=(\d+)\r?$');$count=[regex]::Match($log,'(?m)^xml_count=(\d+)\r?$')
 Assert ($exit.Success -and $count.Success -and $log.Contains('--max-workers=1')) 'run log'
 $files=@(Get-ChildItem "$dir/xml-$run" -File -Filter '*.xml')
 Assert ($files.Count -eq [int]$count.Groups[1].Value) 'XML count'
 $capdir="$dir/captures-$run"
 if(Test-Path $capdir){
  $caps=@(Import-Csv "$capdir/captures.csv" -Encoding UTF8)
  Assert ($caps.Count -eq @(Get-ChildItem $capdir -File -Filter '*.png').Count) 'capture inventory'
  foreach($i in $caps){$p="$capdir/$($i.file)";$date=[DateTime]::Parse($i.last_write_utc).ToUniversalTime();Assert ((Hash $p) -eq $i.sha256 -and (Get-Item $p).Length -eq [long]$i.bytes -and $date -ge $start -and $date -le $end) "capture $p";$captureCount++}
 }
 if(!$files.Count){Assert ($exit.Groups[1].Value -ne '0') 'empty success';continue}
 $rs=@(Import-Csv "$dir/test-results-$run.csv" -Encoding UTF8)
 Assert ($rs.Count -eq $files.Count -and @($rs|Group-Object class|? Count -ne 1).Count -eq 0) 'result inventory'
 foreach($i in $rs){
  Assert ($i.class -in $expected) "unexpected class $($i.class)"
  $p="$dir/xml-$run/TEST-$($i.class).xml";Assert ((Hash $p) -eq $i.xml_sha256) "XML hash $p"
  $t=([xml](ReadText $p)).testsuite
  Assert ($t.name -ceq $i.class -and $t.timestamp -ceq $i.timestamp) 'XML identity'
  foreach($k in 'tests','failures','errors','skipped'){Assert ($t.$k -eq $i.$k) "XML totals $p"}
  $final[$i.class]=@{row=$i;path=$p;run=$run};$xmlCount++
 }
}
Assert ($final.Count -eq $expected.Count) 'missing classes'
foreach($c in $expected){$i=$final[$c].row;Assert ($i -and [int]$i.tests -ge 1 -and $i.failures -eq '0' -and $i.errors -eq '0' -and $i.skipped -eq '0') "not passed $c"}
Assert (@($Runs|?{(ReadText "$dir/gradle-$_.txt") -match '(?m)^command=.*:app:assembleDebug ' -and (ReadText "$dir/gradle-$_.txt") -match '(?m)^exit_code=0\r?$'}).Count -gt 0) 'assembly'
$model=$final['com.example.NovenaR2PastoralContextTest'];$ui=$final['com.example.NovenaR2PastoralContextUiTest']
$marks=@(([xml](ReadText $model.path)).testsuite.SelectSingleNode('system-out').InnerText -split '\r?\n'|?{$_ -like 'R2_CONTEXT,*,*'})
$csv=@((ReadText "$dir/markers-$($model.run).csv") -split '\r?\n'|?{$_ -like 'R2_CONTEXT,*,*'})
$want=@(Import-Csv "$dir/pastoral-evidence.csv" -Encoding UTF8|Group-Object file,id,lang|%{$r=$_.Group[0];"R2_CONTEXT,$($r.file),$($r.id),$($r.lang),$($_.Count),prior_protection"})
Assert ($marks.Count -eq 6 -and ($marks -join $nl) -ceq ($csv -join $nl) -and (($marks|Sort-Object)-join $nl) -ceq (($want|Sort-Object)-join $nl)) 'markers'
Assert ([int]$ui.row.tests -eq 2) 'UI methods'
foreach($n in 'r2-pastoral-salette-es-d3','r2-pastoral-salette-pt-d8','r2-pastoral-philomena-en-d2'){Assert (Test-Path "$dir/captures-$($ui.run)/$n.png") "missing capture $n"}
$total=($final.Values|%{[int]$_.row.tests}|Measure-Object -Sum).Sum
"R2 pastoral verified: 48 day-language notes, 57 exact loci; XML=$xmlCount final methods=$total classes=$($final.Count) captures=$captureCount; markers=6. Historical chain preserved at baseline and exact transition verified; no new ritual coverage."
