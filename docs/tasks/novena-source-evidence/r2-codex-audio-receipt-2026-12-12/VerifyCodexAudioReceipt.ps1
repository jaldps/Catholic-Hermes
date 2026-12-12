$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$dir='docs/tasks/novena-source-evidence/r2-codex-audio-receipt-2026-12-12'
$base='1b629701988bb998b2e1352cdbf0ccad21d3cd93'
$candidate='f651485eb0d0d57f3a43efe5b2e74f2bf55d6129'
function Read-Evidence($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Assert($ok,$why){if(!$ok){throw $why}}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD
Assert ($LASTEXITCODE -eq 0) 'ancestry'
Assert ((Hash "$dir/verify-prior.txt") -eq '24daa2d97c648754485c566b6405fd4f21bf092cd2944760a5f4847ef40d2a66') 'prior chain'
$paths=@('app/src/main/java/com/example/data/audio/LiturgicalTtsManager.kt','app/src/main/java/com/example/data/audio/SpeechTracker.kt','app/src/test/java/com/example/RosaryNarrationTest.kt','docs/tasks/novena-codex-r2-final-work/C-base.txt','docs/tasks/novena-codex-r2-final-work/C-new.txt','docs/tasks/novena-codex-r2-final-work/C-speech-replay.kt','docs/tasks/novena-codex-r2-final-work/C.md')
foreach($p in $paths){
 $actual=git hash-object --path=$p -- $p
 $expected=git rev-parse "$($candidate):$p"
 Assert ($actual -eq $expected) "candidate $p"
}
$protected=@{'012'='ee39a8258806f6122b8617db0824fe95649825349958d116e6f7e3ad793e8b56';'262'='8fd142a22c4189a6fbd34fe6f6da5f57a50d0cff20320df26144bb544c111645';'263'='12fd2aeb86040b5beaf45a80ed7e7f5366c777a32624ca33cd6b418127083ac5';'267'='0d221de822489c5c6f4ef732539d2331bb8e08c4a5ff9fd4a4a7774d5eeeb979';'268'='167371662fba74cf4001658f3c53fd5f6351b06c7ed80b1ec0442d733ad551ef';'269'='275671eea155b6dd04055ded05881921faa219ca4b58c8fc0e02deb71086a060';'271'='9231488e5155a084772be5272e5b6788717970baf2c6b45250dd0847ecbffe6c';'276'='01beb812babda9f95cace424e5d25f708df6a5d2702de57ef134d652adc5a3b3'}
foreach($id in $protected.Keys){$p="app/src/main/assets/novenas/$id.json";Assert ((Hash $p) -eq $protected[$id] -and (git ls-files -v -- $p) -ceq "H $p") "protected $id"}
$allow=@($paths)+@($protected.Keys|ForEach-Object {"app/src/main/assets/novenas/$_.json"})
Assert (@(git diff --name-only $base -- |Where-Object {$_ -notin $allow -and !$_.StartsWith("$dir/")}).Count -eq 0) 'scope'
$fx=Read-Evidence 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json
$m=@(Read-Evidence 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'|ConvertFrom-Csv)
Assert ((Hash 'app/src/test/resources/novena-body-hashes.json') -eq '42edc71f8c757b4023fe59e4901179f037325f2924b70bd6ade8216f59dac6a6' -and (Hash 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv') -eq 'dffaaf4bfad8a63941ddd2edfaf126d991f54e8bf347ce6e7d0d0b9f8182a452') 'fixture/matrix unchanged'
$map=@{};foreach($f in $fx){$map[$f.file]=$f.sha256}
$rows=@($m|Where-Object {[IO.Path]::GetFileNameWithoutExtension($_.archivo) -notin $protected.Keys})
Assert ($fx.Count -eq 264 -and $m.Count -eq 792 -and $rows.Count -eq 768 -and @($rows|Group-Object archivo).Count -eq 256) 'scope count'
foreach($g in ($rows|Group-Object archivo)){$h=Hash "app/src/main/assets/novenas/$($g.Name)";Assert ($g.Count -eq 3 -and $map[$g.Name] -eq $h -and @($g.Group|Where-Object sha256_candidato -ne $h).Count -eq 0) "asset $($g.Name)"}
$results=@(Import-Csv "$dir/test-results-first.csv" -Encoding UTF8)
$log=Read-Evidence "$dir/gradle-first.txt"
$classes=@('com.example.RosaryNarrationTest','com.example.NarrationPlaybackTest')
Assert ($log.Contains('exit_code=0') -and $log.Contains(':app:assembleDebug') -and $log.Contains('--max-workers=1') -and $results.Count -eq 2 -and @(Compare-Object ($results.class|Sort-Object) ($classes|Sort-Object)).Count -eq 0) 'test run'
Assert (@(Get-ChildItem "$dir/xml-first" -File -Filter '*.xml').Count -eq 2) 'XML count'
$total=0
foreach($r in $results){$p="$dir/xml-first/TEST-$($r.class).xml";$t=([xml](Read-Evidence $p)).testsuite;Assert ((Hash $p) -eq $r.xml_sha256 -and $t.name -eq $r.class -and $t.timestamp -eq $r.timestamp -and $t.tests -eq $r.tests -and [int]$r.tests -gt 0 -and $t.failures -eq '0' -and $t.errors -eq '0' -and $t.skipped -eq '0') "test $($r.class)";$total+=[int]$r.tests}
$t=([xml](Read-Evidence "$dir/xml-first/TEST-com.example.RosaryNarrationTest.xml")).testsuite
Assert (@($t.testcase|Where-Object name -eq 'terminatedChunksCannotReplaceTheCurrentHighlightOrReportAnotherFailure').Count -eq 1 -and @($t.testcase|Where-Object name -eq 'retiredMixedPartCannotStopTheQueueDuringTheBreath').Count -eq 1) 'new regression methods'
"Codex audio candidate verified: 7 exact candidate files, $total methods in two XML, 256 assets and prior 609/611 coverage and documentary reserves unchanged."
