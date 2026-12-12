param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='ca64b9eb4758bbe7709d53b31e96155f3a160c26'
$candidate='6bb1b99de878ffd82f996cf47dfe4942977fe1ca'
$dir='docs/tasks/novena-source-evidence/r2-codex-final-reception-2026-12-12'
$specPath='docs/tasks/novena-codex-r2-final-work/B-candidates.json'
$index='app/src/main/assets/novenas/index.json'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Compress -Depth 40}
Assert (!($Apply -and $Verify)) 'mode'
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD
Assert ($LASTEXITCODE -eq 0) 'ancestry'
if($Apply){Assert ((git rev-parse HEAD) -eq $base -and @(git diff --cached --name-only).Count -eq 0) 'base/staging';foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}}
Assert ((git hash-object --no-filters $specPath) -eq (git rev-parse "${candidate}:$specPath")) 'candidate blob'
$spec=ReadText $specPath|ConvertFrom-Json
$s=(@(git show "${base}:$index") -join $nl)
$hash='fc3c2b758870f2a621e656d7165bd519a6743303c3738530142f02aaa84a920e'
if((Sha $s) -ne $hash){$s+=$nl}
Assert ((Sha $s) -eq $hash -and $spec.files.'index.json'.sha256 -eq $hash) 'base hash'
$a=$s|ConvertFrom-Json;$b=$s|ConvertFrom-Json;$result=$s;$evidence=@()
Assert ($a.Count -eq 264 -and @($a|Group-Object id|Where-Object Count -ne 1).Count -eq 0) 'catalog'
$groups=@($spec.files.'index.json'.edits|Group-Object entry|Sort-Object Name)
Assert ($groups.Count -eq 3 -and ($groups.Name -join ',') -eq '146.json,150.json,234.json') 'scope'
foreach($g in $groups){
 $r=@($a|Where-Object bodyFile -eq $g.Name)
 Assert ($r.Count -eq 1 -and $g.Count -eq 3) "entry $($g.Name)"
 $old=Json $r[0].patron
 foreach($e in $g.Group){
  $l=$e.language;Assert ($l -in 'es','en','pt' -and ($e.fields -join ',') -eq 'patron' -and $r[0].patron.$l -ceq $e.before) "anchor $($g.Name) $l"
  $r[0].patron.$l=$e.after
  $evidence += [pscustomobject][ordered]@{file=$g.Name;id=$r[0].id;lang=$l;before=$e.before;after=$e.after;source=$e.source;reason=$e.reason}
 }
 $prefix='{"id":'+(Json $r[0].id)+',"title":'+(Json $r[0].title)+',"patron":'
 $anchor=$prefix+$old;Assert ([regex]::Matches($result,[regex]::Escape($anchor)).Count -eq 1) "unique $($g.Name)"
 $result=$result.Replace($anchor,$prefix+(Json $r[0].patron))
}
$after=$result|ConvertFrom-Json;Assert ((Json $after) -ceq (Json $a)) 'metadata-only parity'
foreach($g in $groups){($after|Where-Object bodyFile -eq $g.Name).patron=($b|Where-Object bodyFile -eq $g.Name).patron}
Assert ((Json $after) -ceq (Json $b) -and $evidence.Count -eq 9) 'semantic reversal'
$csv=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){Assert ((ReadText $index) -ceq $s -and !(Test-Path "$dir/catalog-evidence.csv")) 'dirty';[IO.File]::WriteAllText((Resolve-Path $index).Path,$result,$u);[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/catalog-evidence.csv"),$csv,$u)}
if($Verify){Assert ((ReadText $index) -ceq $result -and (ReadText "$dir/catalog-evidence.csv") -ceq $csv) 'verify'}
"$index $(Sha $result)"
"$dir/catalog-evidence.csv $(Sha $csv)"
'Nine metadata fields only; 264 identities and all other index fields unchanged; exact semantic reversal.'
