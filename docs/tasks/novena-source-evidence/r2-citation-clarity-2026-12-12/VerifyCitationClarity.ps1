$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$dir='docs/tasks/novena-source-evidence/r2-citation-clarity-2026-12-12'
$base='01dfd3bf1e9123cb1f1136e9cf56c7df4c33e458'
function Read-Evidence($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Assert($ok,$why){if(!$ok){throw $why}}
& ([scriptblock]::Create((Read-Evidence "$dir/IntegrateCitations.ps1"))) -Verify
& ([scriptblock]::Create((Read-Evidence "$dir/IntegratePatronage.ps1"))) -Verify
Assert ((Hash "$dir/verify-prior.txt") -eq '74cd43d0f6134de2fd116fb4937921a4ae983f3e48ac15fb6b7670275b411d0f') 'prior chain'
$expected=@{
 'app/src/main/assets/novenas/270.json'='db19f4ada9c04043c4de6843acd18f74ff4ab5eb7c3f000e99c2397f56a40ae8'
 'app/src/main/assets/novenas/index.json'='fc3c2b758870f2a621e656d7165bd519a6743303c3738530142f02aaa84a920e'
 'app/src/main/assets/novenas/provenance/new-d.json'='911f8ba6f7943e37e1b49e1578e27d25ca72e115f4dbeaa5e41536a8b0457ed3'
 'app/src/test/resources/novena-body-hashes.json'='4fe7722b7fcfa7ca83d9017b32fa8cc71fbb78e34bfedeef18ffa8ac1aaa9189'
 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'='331f72027ce4dded7e3aea3de26d125026820fd41cfc4b1cd7afd76a20f077e8'
}
foreach($p in $expected.Keys){Assert ((Hash $p) -eq $expected[$p]) "expected $p"}
Assert ((Hash "$dir/evidence.csv") -eq '5c7888cb77367fcd38a318fac48830728b3c08f6a88f5a6e01048c55d5d47eae' -and (Hash "$dir/patronage-evidence.csv") -eq '3cd5586773555aa1abce8373cafb1cf3d5a799c35455a8f682f6c57ee3bb03b8') 'evidence'
$protected=@{'012'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
foreach($id in $protected.Keys){$p="app/src/main/assets/novenas/$id.json";Assert ((Hash $p) -eq $protected[$id] -and (git ls-files -v -- $p) -ceq "H $p") "protected $id"}
$allow=@($expected.Keys|Where-Object {$_ -like 'app/*'})+@($protected.Keys|ForEach-Object {"app/src/main/assets/novenas/$_.json"})+@('app/src/test/java/com/example/NovenaR2CitationClarityTest.kt','app/src/test/java/com/example/NovenaR2PatronageTest.kt')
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
$total=0
foreach($run in 'first','patronage'){
 $log=Read-Evidence "$dir/gradle-$run.txt";$results=@(Import-Csv "$dir/test-results-$run.csv" -Encoding UTF8)
 $classes=if($run -eq 'first'){@('NovenaR2CitationClarityTest','NovenaSuyapaEditionTest','NovenaAssetIntegrityTest','NovenaProvenanceTest')}else{@('NovenaR2PatronageTest')}
 Assert ($log.Contains('exit_code=0') -and $log.Contains(':app:assembleDebug') -and $log.Contains('--max-workers=1') -and $results.Count -eq $classes.Count -and @(Compare-Object ($results.class|Sort-Object) (@($classes|ForEach-Object {"com.example.$_"})|Sort-Object)).Count -eq 0) "test run $run"
 Assert (@(Get-ChildItem "$dir/xml-$run" -File -Filter '*.xml').Count -eq $results.Count) 'XML count'
 foreach($r in $results){$p="$dir/xml-$run/TEST-$($r.class).xml";$t=([xml](Read-Evidence $p)).testsuite;Assert ((Hash $p) -eq $r.xml_sha256 -and $t.name -eq $r.class -and $t.timestamp -eq $r.timestamp -and $t.tests -eq $r.tests -and [int]$r.tests -gt 0 -and $t.failures -eq '0' -and $t.errors -eq '0' -and $t.skipped -eq '0') "test $($r.class)";$total+=[int]$r.tests}
}
Assert ($total -eq 8) 'methods'
$mk=@(Import-Csv "$dir/markers-first.csv" -Encoding UTF8);$mp=@(Import-Csv "$dir/markers-patronage.csv" -Encoding UTF8)
Assert ($mk.Count -eq 3 -and ($mk|Measure-Object days -Sum).Sum -eq 9 -and $mp.Count -eq 1 -and $mp[0].marker -eq 'R2_PATRONAGE' -and $mp[0].days -eq '9') 'markers'
'R2 citation clarity and patronage verified: 9 prior-context clarifications, 9 metadata fields, 8 methods in 5 XML; 256 scoped assets, 264 historical fixture, 792 rows, 609/611 ritual pairs and 18+14 documentary reserves unchanged.'
