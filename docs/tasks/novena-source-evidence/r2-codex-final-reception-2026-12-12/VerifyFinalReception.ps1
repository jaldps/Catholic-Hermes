$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$d='docs/tasks/novena-source-evidence/r2-codex-final-reception-2026-12-12'
function Assert($ok,$why){if(!$ok){throw $why}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path "$d/IntegrateCatalog.ps1").Path,$u))) -Verify
& ([scriptblock]::Create([IO.File]::ReadAllText((Resolve-Path "$d/BuildReceptionIndex.ps1").Path,$u))) -Verify
$c='6bb1b99de878ffd82f996cf47dfe4942977fe1ca'
foreach($p in 'app/src/main/java/com/example/ui/design/LumenExtras.kt','app/src/main/java/com/example/ui/screens/RosaryScreen.kt','app/src/test/java/com/example/RosaryLandscapeSheetTest.kt','app/src/test/java/com/example/NovenaMemorareLastDayTest.kt'){Assert ((git hash-object $p) -eq (git rev-parse "${c}:$p")) "candidate $p"}
$expected=@{
'baseline|com.example.RosaryLandscapeSheetTest'='5|2|0c126aebe02331cfdc3d167bcfc6e6e7b336afc27c0c78ba2e144ca6622c60b0'
'baseline|com.example.NovenaMemorareLastDayTest'='1|0|0ff8b45136cba8a88807c413051a4ec4da216285edafa6362c87e1146b63786b'
'candidate|com.example.RosaryLandscapeSheetTest'='5|0|1cae3fa6c4888f9447ed984fcadaa80099b99eb7e76488a9e2559d580a33cb03'
'candidate|com.example.RosaryInsetsMainAppTest'='2|0|edfd2b62463f3bed02accdf74802105003e814f555aae2ffa2b67d8aad983cfd'
'candidate|com.example.LandscapeModalTest'='12|0|6e4826f196c41d421aa85d2c72d4fde0f1a26f238a7ed0abe37c37cb4386c291'
'catalog|com.example.NovenaR2FinalCatalogTest'='1|0|1b889d8b9c36163e93b3bf5c7521bea84cbe3383d261c8d5c9aed9d2acf08254'
'catalog|com.example.NovenaR2PatronageTest'='1|0|13cc40a988341d8ff445febb8b4e115dc4966b386597787d5075a150343aed9e'
'catalog|com.example.NovenaAssetIntegrityTest'='1|0|6cc33dfb801f9f16ea8bb79422bb8358f762b40b5e19bc7c69eb24a746c3d47a'
}
$n=0
foreach($run in 'baseline','candidate','catalog'){
 $rows=@(Import-Csv "$d/test-results-$run.csv" -Encoding UTF8);$log=Get-Content "$d/gradle-$run.txt" -Raw
 $exit=if($run -eq 'baseline'){1}else{0}
 Assert ($log -match "(?m)^exit_code=$exit\s*$" -and $log.Contains('--max-workers=1') -and $log.Contains('--tests com.example.') -and ($run -eq 'baseline' -or $log.Contains(':app:assembleDebug'))) "gradle $run"
 Assert ($rows.Count -eq @(Get-ChildItem "$d/xml-$run" -File -Filter '*.xml').Count) "xml count $run"
 foreach($r in $rows){
  $k="$run|$($r.class)";$p="$d/xml-$run/TEST-$($r.class).xml";$sha=Hash $p
  Assert ($expected[$k] -eq "$($r.tests)|$($r.failures)|$sha" -and $r.xml_sha256 -eq $sha -and $r.errors -eq '0' -and $r.skipped -eq '0') "manifest $k"
  $x=[xml][IO.File]::ReadAllText((Resolve-Path $p).Path,$u);$s=$x.testsuite
  Assert ($s.name -eq $r.class -and $s.tests -eq $r.tests -and $s.failures -eq $r.failures -and $s.errors -eq '0' -and $s.skipped -eq '0' -and $s.timestamp -eq $r.timestamp) "original XML $k"
  if($r.failures -eq '2'){$failed=@($s.testcase|Where-Object failure);Assert ($failed.Count -eq 2 -and @($failed|Where-Object {$_.name -like 'optionsViewportAt*' -and $_.failure.message.Contains("Expected '2' nodes but found '3'")}).Count -eq 2) 'baseline cause'}
  $expected.Remove($k);$n++
 }
}
Assert ($n -eq 8 -and $expected.Count -eq 0) 'eight original XML'
$captures=@(Import-Csv "$d/captures-candidate/captures.csv" -Encoding UTF8)
Assert ($captures.Count -eq 4) 'capture count'
foreach($r in $captures){$p="$d/captures-candidate/$($r.file)";Assert ((Hash $p) -eq $r.sha256 -and (Get-Item $p).Length -eq [int]$r.bytes) "capture $p"}
foreach($f in 'rosary_options_800x360_s1.3.csv','rosary_options_891x411_s1.0.csv'){$g=@{};foreach($r in (Import-Csv "$d/captures-candidate/$f" -Encoding UTF8)){$g[$r.element]=$r};$v=$g.viewport;$p=$g.panel;$k=$g.picker;Assert ($g.Count -eq 3 -and [double]$k.top_dp -ge [double]$v.top_dp -and [double]$k.bottom_dp -le [double]$v.bottom_dp -and [double]$k.left_dp -ge [double]$v.left_dp -and [double]$k.right_dp -le [double]$v.right_dp -and [double]$v.bottom_dp -le [double]$p.bottom_dp) "geometry $f"}
$m=@(Import-Csv "$d/markers-catalog.csv" -Encoding UTF8);Assert ($m.Count -eq 1 -and $m[0].marker -eq 'R2_RECEIPT' -and $m[0].id -eq '146-150-234' -and $m[0].kind -eq 'metadata_only') 'catalog marker'
'Final receipt: 4 exact candidate code/test blobs, 8 original XML; baseline 6 methods/2 reproduced failures, candidate 19/19, Memorare 1/1 at baseline, catalog 3/3. Two screenshots and two geometry CSV verified. No new ritual credit, rights or formal publication.'
