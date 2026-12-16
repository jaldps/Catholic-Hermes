$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$dir='docs/tasks/novena-source-evidence/r2-documentary-reconciliation-2026-12-12'
$base='9e235bdc453480dcb474db6827caacd25f64a0da'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Assert($ok,$why){if(!$ok){throw $why}}
& ([scriptblock]::Create((ReadText "$dir/ReconcileWitnesses.ps1"))) -Verify
$prior='docs/tasks/novena-source-evidence'
Assert (@(git diff --name-only $base -- $prior|Where-Object {!$_.StartsWith("$dir/")}).Count -eq 0) 'historical evidence changed'
$protected=@{'012'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
foreach($id in $protected.Keys){$p="app/src/main/assets/novenas/$id.json";Assert ((Hash $p) -eq $protected[$id] -and (git ls-files -v -- $p) -ceq "H $p") "protected $id"}
$changed=@(git diff --name-only $base -- app)
Assert (@($changed|Where-Object {$_ -notin @($protected.Keys|ForEach-Object {"app/src/main/assets/novenas/$_.json"})}).Count -eq 0) 'app change not permitted'
$fx='app/src/test/resources/novena-body-hashes.json'
Assert ((Hash $fx) -eq 'c9498ccd0c44a97defd2ea0adccbc8319a3bafd8ced6c783c2ddcc9a112e164a') 'fixture hash'
$fixture=ReadText $fx|ConvertFrom-Json
$matrix=@(ReadText 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'|ConvertFrom-Csv)
Assert ($fixture.Count -eq 264 -and $matrix.Count -eq 792 -and @($fixture|Group-Object file|Where-Object Count -ne 1).Count -eq 0 -and @($matrix|Group-Object archivo,idioma|Where-Object Count -ne 1).Count -eq 0) 'fixture/matrix identity'
$map=@{};foreach($f in $fixture){$map[$f.file]=$f.sha256}
$rows=@($matrix|Where-Object {[IO.Path]::GetFileNameWithoutExtension($_.archivo) -notin $protected.Keys})
Assert ($rows.Count -eq 768 -and @($rows|Group-Object archivo).Count -eq 256) 'scope'
foreach($g in ($rows|Group-Object archivo)){$h=Hash "app/src/main/assets/novenas/$($g.Name)";Assert ($g.Count -eq 3 -and $map[$g.Name] -eq $h -and @($g.Group|Where-Object sha256_candidato -ne $h).Count -eq 0) "asset $($g.Name)"}
Assert (@($matrix|Where-Object {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count -eq 0) 'no permission/certification change'
$inventory="$prior/lot68-2026-12-12/duration-coverage.csv";$outside="$prior/lot68-2026-12-12/outside-counter-inventory.csv"
Assert ((Hash $inventory) -eq '091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707' -and (Hash $outside) -eq 'fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176') 'coverage input'
$c=@(Import-Csv $inventory -Encoding UTF8);$x=@(Import-Csv $outside -Encoding UTF8)
$o=@($c|Where-Object duration -eq 'ordinary');$s=@($c|Where-Object duration -eq 'special');$sv=@($s|Where-Object status -eq 'verified');$sr=@($s|Where-Object status -eq 'reserved')
Assert ($o.Count -eq 591 -and @($o|Where-Object status -ne 'verified').Count -eq 0 -and ($o|Measure-Object actual_days -Sum).Sum -eq 5319 -and $sv.Count -eq 18 -and ($sv|Measure-Object actual_days -Sum).Sum -eq 1302 -and $sr.Count -eq 2 -and ($sr|Measure-Object actual_days -Sum).Sum -eq 550 -and @($sr|Where-Object {$_.file -ne '238.json' -or $_.lang -notin @('en','pt')}).Count -eq 0) 'coverage'
Assert ($x.Count -eq 157 -and @($c+$x|Group-Object file,lang|Where-Object Count -ne 1).Count -eq 0) 'partition'
$q=@(Import-Csv "$prior/r2-consolidation-2026-12-12/documentary-auxiliary/current-32-decisions.csv" -Encoding UTF8)
Assert ($q.Count -eq 32 -and @($q|Where-Object status -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -eq 18 -and @($q|Where-Object status -eq 'enlace_completo_texto_local_abreviado').Count -eq 14) 'documentary queue'
foreach($i in $q){$m=@($rows|Where-Object {$_.archivo -eq $i.file -and $_.idioma -eq $i.lang});Assert ($m.Count -eq 1 -and $m[0].estado_trabajo -eq $i.status -and $m[0].permiso_documental_previo -eq $i.permission -and $m[0].verificado_integral -eq $i.certification) "reserve $($i.file) $($i.lang)"}
'R2 documentary transition verified: 256 scoped assets, 264 fixture, 792 matrix, 768 scoped pairs, 24 exclusions; 18+14 reserves; 609/611 ritual pairs, 6621 days unchanged. Previous Gradle evidence preserved; no Gradle run for matrix-only change.'
