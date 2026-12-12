param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='b16ffb1739ecc264b2016691caf0db1c365a7cb9'
$codex='6d61a5c8f9d65321d072a74b59dbdd7d7de8fce4'
$root='app/src/main/assets/novenas';$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-codex-238-written-2026-12-12"
$old='d79bc66213c86c2220798344a7e7dceff907324190a1848783ad8b92c97983b6'
$new='8796f8ae1a58d19a02582e8af919db3b6f30f79f5b8de79731253630d00b2055'
function Assert($v,$m){if(!$v){throw $m}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Blob($rev,$p){
 $si=New-Object Diagnostics.ProcessStartInfo;$si.FileName='git';$si.Arguments='cat-file blob "'+$rev+':'+$p+'"';$si.UseShellExecute=$false;$si.RedirectStandardOutput=$true;$si.RedirectStandardError=$true;$si.CreateNoWindow=$true
 $pr=[Diagnostics.Process]::Start($si);$ms=New-Object IO.MemoryStream;try{$pr.StandardOutput.BaseStream.CopyTo($ms);$pr.WaitForExit();Assert ($pr.ExitCode -eq 0) "blob $p";$u.GetString($ms.ToArray())}finally{$ms.Dispose();$pr.Dispose()}
}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function One($s,$a,$b){Assert (([regex]::Matches($s,[regex]::Escape($a))).Count -eq 1) "not unique $a";$s.Replace($a,$b)}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2' -and (git rev-parse HEAD) -eq $base) 'branch/base'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
Assert (@(git diff --cached --name-only).Count -eq 0) 'staged'
$out=@{};$p="$root/238.json";$a=ReadText $p;$b=Blob $codex $p
Assert ((Sha $a) -eq $old -and (Sha $b) -eq $new) 'body hashes'
$prior=$a|ConvertFrom-Json;$next=$b|ConvertFrom-Json
Assert ($prior.days.Count -eq 275 -and ($prior.days.dayNumber -join ',') -ceq ($next.days.dayNumber -join ',')) 'days'
foreach($i in 0..274){foreach($l in 'es','en','pt'){
 $pa=@($prior.days[$i].prayer.$l -split '\n\n');$pb=@($next.days[$i].prayer.$l -split '\n\n')
 Assert ($pa.Count -eq 11 -and $pb.Count -eq 14 -and ($pa -join $nl) -ceq ((@($pb[0..6])+@($pb[10..13])) -join $nl)) "preserve original $i $l"
 Assert ($next.days[$i].prayer.$l -ceq $next.days[$i].meditation.$l) "meditation $i $l"
}}
$out[$p]=$b
$p='app/src/main/java/com/example/ui/screens/NovenaLot61Sequences.kt';$s=ReadText $p;$previous=Blob 'fee2bfd7' $p;$candidate=Blob $codex $p
foreach($l in 'pt','en','es'){
 $rx='(?m)^    "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe\|'+$l+'"[^\r\n]*'
 $x=[regex]::Match($previous,$rx);$y=[regex]::Match($candidate,$rx);Assert ($x.Success -and $y.Success) 'guard'
 $s=One $s $x.Value $y.Value
}
$out[$p]=$s
foreach($p in 'app/src/test/java/com/example/NovenaOptionalPrayerTest.kt','app/src/test/java/com/example/NovenaOptionalPrayerUiTest.kt'){
 Assert ((git hash-object $p) -eq (git rev-parse "fee2bfd7:$p")) "test base $p";$out[$p]=Blob $codex $p
}
$p='app/src/test/java/com/example/NovenaReviewedClosingCyclesTest.kt';$s=ReadText $p
$s=One $s 'guadalupeRequiredNamedPrayersRemainUnexpandedInAudio' 'guadalupeRequiredWrittenPrayersRemainLiteralInAudio'
$s=One $s 'assertTrue(blocks.single().writtenParagraphs.isEmpty())' 'assertEquals(listOf(7, 8, 9), blocks.single().writtenParagraphs)'
$out[$p]=$s
$p='app/src/test/resources/novena-body-hashes.json';$out[$p]=One (ReadText $p) $old $new
$p='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$m=@(Import-Csv $p -Encoding UTF8);$r=@($m|? archivo -eq '238.json');Assert ($r.Count -eq 3) 'matrix rows'
foreach($x in $r){
 Assert ($x.sha256_candidato -eq $old) 'matrix old hash';$x.sha256_candidato=$new
 $x.accion_siguiente='Tres fórmulas tradicionales escritas una vez y rezadas obligatoriamente por decisión editorial de Catholic1; controles por día y narración literal sin duplicación. Estampas oficiales solo contienen oración principal, preservada. Derechos de la oración moderna y traducciones por acreditar.'
 $x.informe='NOVENA-RESTORATION-R2-REPORT.md; novena-source-evidence/r2-codex-238-written-2026-12-12/README.md'
}
$out[$p]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$p="$root/provenance/p4.json";$s=ReadText $p;$id='novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe';$h=[regex]::Match($s,'(?ms)^  \{\r?\n[ \t]+"id":[ \t]+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
Assert $h.Success 'provenance';$v=$h.Value|ConvertFrom-Json
$v.history.es+=' Catholic1 añade las tres fórmulas tradicionales completas, como decisión editorial local, no como rúbrica del cardenal.'
$v.history.en+=' Catholic1 adds the three complete traditional prayers as a local editorial decision, not as a rubric of the cardinal.'
$v.history.pt+=' Catholic1 acrescenta as três fórmulas tradicionais completas como decisão editorial local, não como rubrica do cardeal.'
$out[$p]=One $s $h.Value (((ConvertTo-Json -InputObject $v -Depth 40)-split '\r?\n'|%{'  '+$_})-join $nl)
if($Apply){foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}}
"PASS Apply=$Apply; exact Codex body; 825 day-language inserts; $($out.Count) files"
