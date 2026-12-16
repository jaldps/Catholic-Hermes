$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$dir='docs/tasks/novena-source-evidence/r2-receipt-reconciliation-2026-12-12'
$base='e596b90b5bb882b32b9ed50cb9a6f27332abe7a4'
function Read-Evidence($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Assert($ok,$why){if(!$ok){throw $why}}
& ([scriptblock]::Create((Read-Evidence "$dir/Reconcile210.ps1"))) -Verify
Assert ((Hash "$dir/verify-prior.txt") -eq '5c1f9eaa73e8fb2b3128193051d50a2da6c6d6b0e3656f458c79bf7b9972b017') 'prior chain'
$expected=@{
 'app/src/main/assets/novenas/210.json'='69250b0545b9d013bfdca9d67f76e580a1eed65c1f1080d6f6773039bb3665b5'
 'app/src/main/assets/novenas/provenance/p4.json'='37c8b08aabce2b61d2300539ae7760d1788d9e1323e15e015f030bf9061364a5'
 'app/src/test/resources/novena-body-hashes.json'='42edc71f8c757b4023fe59e4901179f037325f2924b70bd6ade8216f59dac6a6'
 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'='dffaaf4bfad8a63941ddd2edfaf126d991f54e8bf347ce6e7d0d0b9f8182a452'
}
foreach($p in $expected.Keys){Assert ((Hash $p) -eq $expected[$p]) "expected $p"}
Assert ((Hash "$dir/210-body-evidence.csv") -eq '262a97aef58f4abe78e52fa9d28c14b977eb452831ce58eabb6235e63b6d5f93') 'body evidence'
$protected=@{'012'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
foreach($id in $protected.Keys){$p="app/src/main/assets/novenas/$id.json";Assert ((Hash $p) -eq $protected[$id] -and (git ls-files -v -- $p) -ceq "H $p") "protected $id"}
$allow=@($expected.Keys|Where-Object {$_ -like 'app/*'})+@($protected.Keys|ForEach-Object {"app/src/main/assets/novenas/$_.json"})+@('app/src/test/java/com/example/NovenaR2ReceiptReconciliationTest.kt')
Assert (@(git diff --name-only $base -- app|Where-Object {$_ -notin $allow}).Count -eq 0) 'scope'
$prior='docs/tasks/novena-source-evidence'
Assert (@(git diff --name-only $base -- $prior|Where-Object {!$_.StartsWith("$dir/")}).Count -eq 0) 'historical evidence changed'
$fx=Read-Evidence 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json
$m=@(Read-Evidence 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'|ConvertFrom-Csv)
Assert ($fx.Count -eq 264 -and $m.Count -eq 792 -and @($fx|Group-Object file|Where-Object Count -ne 1).Count -eq 0 -and @($m|Group-Object archivo,idioma|Where-Object Count -ne 1).Count -eq 0) 'cardinalities'
$map=@{};foreach($f in $fx){$map[$f.file]=$f.sha256}
$rows=@($m|Where-Object {[IO.Path]::GetFileNameWithoutExtension($_.archivo) -notin $protected.Keys})
Assert ($rows.Count -eq 768 -and @($rows|Group-Object archivo).Count -eq 256) 'scope count'
foreach($g in ($rows|Group-Object archivo)){$h=Hash "app/src/main/assets/novenas/$($g.Name)";Assert ($g.Count -eq 3 -and $map[$g.Name] -eq $h -and @($g.Group|Where-Object sha256_candidato -ne $h).Count -eq 0) "asset $($g.Name)"}
Assert (@($m|Where-Object {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count -eq 0) 'no permission change'
$inventory="$prior/lot68-2026-12-12/duration-coverage.csv";$outside="$prior/lot68-2026-12-12/outside-counter-inventory.csv"
Assert ((Hash $inventory) -eq '091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707' -and (Hash $outside) -eq 'fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176') 'coverage'
$c=@(Import-Csv $inventory -Encoding UTF8);$x=@(Import-Csv $outside -Encoding UTF8)
$o=@($c|Where-Object duration -eq 'ordinary');$sv=@($c|Where-Object {$_.duration -eq 'special' -and $_.status -eq 'verified'});$sr=@($c|Where-Object status -eq 'reserved')
Assert ($o.Count -eq 591 -and @($o|Where-Object status -ne 'verified').Count -eq 0 -and ($o|Measure-Object actual_days -Sum).Sum -eq 5319 -and $sv.Count -eq 18 -and ($sv|Measure-Object actual_days -Sum).Sum -eq 1302 -and $sr.Count -eq 2 -and ($sr|Measure-Object actual_days -Sum).Sum -eq 550 -and @($sr|Where-Object {$_.file -ne '238.json' -or $_.lang -notin @('en','pt')}).Count -eq 0) 'ritual partition'
Assert ($x.Count -eq 157 -and @($c+$x|Group-Object file,lang|Where-Object Count -ne 1).Count -eq 0) 'outside'
$q=@(Import-Csv "$prior/r2-consolidation-2026-12-12/documentary-auxiliary/current-32-decisions.csv" -Encoding UTF8)
Assert ($q.Count -eq 32 -and @($q|Where-Object status -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -eq 18 -and @($q|Where-Object status -eq 'enlace_completo_texto_local_abreviado').Count -eq 14) 'documentary queue'
foreach($i in $q){$r=@($rows|Where-Object {$_.archivo -eq $i.file -and $_.idioma -eq $i.lang});Assert ($r.Count -eq 1 -and $r[0].estado_trabajo -eq $i.status -and $r[0].permiso_documental_previo -eq $i.permission -and $r[0].verificado_integral -eq $i.certification) "reserve $($i.file) $($i.lang)"}
$results=@(Import-Csv "$dir/test-results-first.csv" -Encoding UTF8)
$log=Read-Evidence "$dir/gradle-first.txt"
$classes=@('com.example.NovenaR2ReceiptReconciliationTest','com.example.NovenaAssetIntegrityTest','com.example.NovenaProvenanceTest')
Assert ($log.Contains('exit_code=0') -and $log.Contains(':app:assembleDebug') -and $log.Contains('--max-workers=1') -and $results.Count -eq 3 -and @(Compare-Object ($results.class|Sort-Object) ($classes|Sort-Object)).Count -eq 0) 'test run'
Assert (@(Get-ChildItem "$dir/xml-first" -File -Filter '*.xml').Count -eq 3) 'XML count'
$total=0
foreach($r in $results){$p="$dir/xml-first/TEST-$($r.class).xml";$t=([xml](Read-Evidence $p)).testsuite;Assert ((Hash $p) -eq $r.xml_sha256 -and $t.name -eq $r.class -and $t.timestamp -eq $r.timestamp -and $t.tests -eq $r.tests -and [int]$r.tests -gt 0 -and $t.failures -eq '0' -and $t.errors -eq '0' -and $t.skipped -eq '0') "test $($r.class)";$total+=[int]$r.tests}
Assert ($total -eq 5) 'methods'
$mk=@(Import-Csv "$dir/markers-first.csv" -Encoding UTF8)
Assert ($mk.Count -eq 1 -and $mk[0].marker -eq 'R2_RECEIPT' -and $mk[0].id -eq '210' -and $mk[0].lang -eq 'pt' -and $mk[0].days -eq '9') 'marker'
'R2 receipt reconciliation verified: 210 PT D1 and provenance clarified, 27 prayer/meditation pairs unchanged, five methods in three XML; 256 assets, 264 historical fixture, 792 rows, 609/611 ritual pairs, 18+14 documentary reserves preserved.'
