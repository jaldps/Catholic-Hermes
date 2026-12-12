param([string[]]$Runs=@('first','combined'),[switch]$StaticOnly)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$dir='docs/tasks/novena-source-evidence/r2-p2-integration-2026-12-12'
$e='docs/tasks/novena-source-evidence'
$base='39714318f689d1cf216d779a2d88f71efdf33414'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Assert($ok,$why){if(!$ok){throw $why}}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD
Assert ($LASTEXITCODE -eq 0) 'baseline ancestry'
$changed=@(git diff --name-only $base -- "$e")
Assert (@($changed|?{!$_.StartsWith("$dir/")}).Count -eq 0) 'historical evidence changed'
& ([scriptblock]::Create((ReadText "$dir/IntegrateP2.ps1"))) -Verify
$old='docs/tasks/novena-source-evidence/r2-consolidation-2026-12-12'
Assert ((Hash "$old/verify-lot71-baseline.txt") -eq 'afb1d6b39dd734700cb01c17d0cdbffbfe245a62dc2234c2ed642758ba2ab696') 'lot71 baseline evidence'
$protected=@{'012'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
foreach($id in $protected.Keys){$p="app/src/main/assets/novenas/$id.json";Assert ((Hash $p) -eq $protected[$id] -and (git ls-files -v -- $p) -ceq "H $p") "protected $id"}
$fixture=ReadText 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json
$matrix=@(ReadText 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'|ConvertFrom-Csv)
Assert ($fixture.Count -eq 264 -and $matrix.Count -eq 792 -and @($fixture|Group-Object file|? Count -ne 1).Count -eq 0 -and @($matrix|Group-Object archivo,idioma|? Count -ne 1).Count -eq 0) 'fixture/matrix'
$map=@{};foreach($f in $fixture){$map[$f.file]=$f.sha256}
$rows=@($matrix|?{[IO.Path]::GetFileNameWithoutExtension($_.archivo) -notin $protected.Keys})
Assert ($rows.Count -eq 768 -and @($rows|Group-Object archivo).Count -eq 256) 'scope'
foreach($g in $rows|Group-Object archivo){$h=Hash "app/src/main/assets/novenas/$($g.Name)";Assert ($g.Count -eq 3 -and $map[$g.Name] -eq $h -and @($g.Group|? sha256_candidato -ne $h).Count -eq 0) "asset/matrix/fixture $($g.Name)"}
$inventory="$e/lot68-2026-12-12/duration-coverage.csv";$outside="$e/lot68-2026-12-12/outside-counter-inventory.csv";$follow="$e/lot71-2026-12-12/residual-followup.csv"
Assert ((Hash $inventory) -eq '091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707' -and (Hash $outside) -eq 'fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176' -and (Hash $follow) -eq '3fe342e1740f5759bd24e499c69c1ce3900518232b1b0528275c5b36854904ae') 'coverage history'
$c=@(Import-Csv $inventory -Encoding UTF8);$x=@(Import-Csv $outside -Encoding UTF8)
$o=@($c|? duration -eq 'ordinary');$s=@($c|? duration -eq 'special');$sv=@($s|? status -eq 'verified');$sr=@($s|? status -eq 'reserved')
Assert ($o.Count -eq 591 -and @($o|? status -ne 'verified').Count -eq 0 -and ($o|Measure-Object actual_days -Sum).Sum -eq 5319 -and $sv.Count -eq 18 -and ($sv|Measure-Object actual_days -Sum).Sum -eq 1302 -and $sr.Count -eq 2 -and ($sr|Measure-Object actual_days -Sum).Sum -eq 550 -and @($sr|?{$_.file -ne '238.json' -or $_.lang -notin @('en','pt')}).Count -eq 0) 'coverage'
Assert ($x.Count -eq 157 -and @($c+$x|Group-Object file,lang|? Count -ne 1).Count -eq 0) 'partition'
$codex=@(Import-Csv 'docs/tasks/novena-codex-r2-closure/disposiciones.csv' -Encoding UTF8)
Assert ($codex.Count -eq 157 -and @($codex|Group-Object archivo,idioma|? Count -ne 1).Count -eq 0 -and ($codex|Measure-Object jornadas -Sum).Sum -eq 2285 -and @($codex|? subgrupo_82 -eq '1').Count -eq 82) 'Codex dispositions'
foreach($p in $x){Assert (@($codex|?{$_.archivo -eq $p.file -and $_.idioma -eq $p.lang}).Count -eq 1) "Codex coverage $($p.file) $($p.lang)"}
$q=@(Import-Csv "$old/documentary-auxiliary/current-32-decisions.csv" -Encoding UTF8)
Assert ($q.Count -eq 32 -and @($q|? status -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -eq 18 -and @($q|? status -eq 'enlace_completo_texto_local_abreviado').Count -eq 14) 'documentary queue'
foreach($i in $q){$m=@($rows|?{$_.archivo -eq $i.file -and $_.idioma -eq $i.lang});Assert ($m.Count -eq 1 -and $m[0].estado_trabajo -eq $i.status -and $m[0].permiso_documental_previo -eq $i.permission -and $m[0].verificado_integral -eq $i.certification) "reserve $($i.file) $($i.lang)"}
'Static: 256 assets, 264 fixture, 792 matrix, 768 in scope, 157 Codex pairs; 6621 verified days, 550 reserved, no new ritual accreditation; 18+14 documentary queue.'
if($StaticOnly){return}
$final=@{};$xmlCount=0;$capCount=0
foreach($run in $Runs){
 Assert ($run -match '^[a-zA-Z0-9_-]+$') 'run name'
 $log=ReadText "$dir/gradle-$run.txt"
 $exit=[regex]::Match($log,'(?m)^exit_code=(\d+)\r?$');$count=[regex]::Match($log,'(?m)^xml_count=(\d+)\r?$')
 Assert ($exit.Success -and $count.Success -and $log.Contains('--max-workers=1')) 'run log'
 $files=@(Get-ChildItem "$dir/xml-$run" -File -Filter '*.xml')
 Assert ($files.Count -eq [int]$count.Groups[1].Value) 'XML count'
 if(!$files.Count){Assert ($exit.Groups[1].Value -ne '0') 'empty success';continue}
 $rs=@(Import-Csv "$dir/test-results-$run.csv" -Encoding UTF8)
 Assert ($rs.Count -eq $files.Count -and @($rs|Group-Object class|? Count -ne 1).Count -eq 0) 'XML inventory'
 foreach($i in $rs){$p="$dir/xml-$run/TEST-$($i.class).xml";Assert ((Hash $p) -eq $i.xml_sha256) "XML hash $p";$t=([xml](ReadText $p)).testsuite;Assert ($t.name -ceq $i.class -and $t.timestamp -ceq $i.timestamp) 'XML identity';foreach($k in 'tests','failures','errors','skipped'){Assert ($t.$k -eq $i.$k) "XML totals $p"};$final[$i.class]=$i;$xmlCount++}
 $capdir="$dir/captures-$run"
 if(Test-Path $capdir){foreach($i in @(Import-Csv "$capdir/captures.csv" -Encoding UTF8)){$p="$capdir/$($i.file)";Assert ((Hash $p) -eq $i.sha256 -and (Get-Item $p).Length -eq [long]$i.bytes) 'capture';$capCount++}}
}
$expected=@('NovenaR2P2ContextTest','NovenaAssetIntegrityTest','NovenaProvenanceTest','NovenaPhase3Lot11Test','NovenaPhase3Lot27Test','NovenaR2AlternativeTest','PastoralSuspensionTest','NovenaPrayerCountersTest','NovenaOptionalPrayerTest','NovenaOptionalPrayerUiTest','NovenaNarrationTest','NovenaLot67SegmentsTest','NovenaLot67SegmentsUiTest','NovenaRosaryGuideJourneyTest','NovenaReaderDockRegressionTest','NovenaExactCycleCoverageTest')|%{"com.example.$_"}
Assert ($final.Count -eq $expected.Count) 'final classes'
foreach($k in $expected){$i=$final[$k];Assert ($i -and [int]$i.tests -gt 0 -and [int]$i.failures -eq 0 -and [int]$i.errors -eq 0 -and [int]$i.skipped -eq 0) "final class $k"}
$initial=@(Import-Csv "$dir/test-results-first.csv" -Encoding UTF8|?{[int]$_.failures -gt 0 -or [int]$_.errors -gt 0})
Assert ($initial.Count -eq 1 -and $initial[0].class -eq 'com.example.NovenaR2P2ContextTest' -and [int]$initial[0].failures -eq 1) 'original failure preserved'
$last=$Runs[-1]
$marks=@(Import-Csv "$dir/markers-$last.csv" -Encoding UTF8)
Assert ($marks.Count -eq 15 -and ($marks|Measure-Object days -Sum).Sum -eq 96) '96 markers'
Assert (Test-Path "$dir/captures-$last/r2-optional-238-es-choice.png") 'option capture'
Assert (@($Runs|?{(ReadText "$dir/gradle-$_.txt") -match '(?m)^command=.*:app:assembleDebug ' -and (ReadText "$dir/gradle-$_.txt") -match '(?m)^exit_code=0\r?$'}).Count -gt 0) 'assembly'
$total=($final.Values|%{[int]$_.tests}|Measure-Object -Sum).Sum
"Integrated R2 verified: final methods=$total classes=$($final.Count) archived XML=$xmlCount captures=$capCount; 96 decisions, 39 matrix rows; no new ritual coverage."
