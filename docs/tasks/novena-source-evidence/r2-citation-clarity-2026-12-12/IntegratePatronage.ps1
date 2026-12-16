param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='01dfd3bf1e9123cb1f1136e9cf56c7df4c33e458'
$dir='docs/tasks/novena-source-evidence/r2-citation-clarity-2026-12-12'
$index='app/src/main/assets/novenas/index.json'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Compress -Depth 40}
function Once($s,$a,$b){Assert ([regex]::Matches($s,[regex]::Escape($a)).Count -eq 1) 'nonunique';$s.Replace($a,$b)}
Assert (!($Apply -and $Verify)) 'mode'
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD
Assert ($LASTEXITCODE -eq 0) 'ancestry'
if($Apply){Assert ((git rev-parse HEAD) -eq $base -and @(git diff --cached --name-only).Count -eq 0) 'base/staging'}
$raw=@(git show "$($base):$index");Assert ($LASTEXITCODE -eq 0) 'git blob'
$s=$raw -join $nl;$hash='a3754b11ae678f74333bf9ae228a366748b145d2382f99f7918411688c2548a9'
if((Sha $s) -ne $hash){$s+=$nl}
Assert ((Sha $s) -eq $hash) 'index base'
$a=$s|ConvertFrom-Json;$b=$s|ConvertFrom-Json
Assert ($a.Count -eq 264 -and @($a|Group-Object id|Where-Object Count -ne 1).Count -eq 0) 'index cardinality'
$spec=ReadText "$dir/patronage-decisions.json"|ConvertFrom-Json
Assert ($spec.Count -eq 3 -and ($spec.file -join ',') -eq '005.json,122.json,143.json') 'spec'
$result=$s;$evidence=@()
foreach($v in $spec){
 $r=@($a|Where-Object id -eq $v.id)
 Assert ($r.Count -eq 1 -and $r[0].bodyFile -eq $v.file -and (Json $r[0].patron) -ceq (Json $v.before)) "entry $($v.id)"
 $prefix='{"id":'+(Json $v.id)+',"title":'+(Json $r[0].title)+',"patron":'
 $result=Once $result ($prefix+(Json $v.before)) ($prefix+(Json $v.after))
 foreach($l in 'es','en','pt'){$evidence += [pscustomobject][ordered]@{file=$v.file;id=$v.id;lang=$l;before=$v.before.$l;after=$v.after.$l;source=$v.source;reason=$v.reason}}
 $r[0].patron=$v.after
}
$after=$result|ConvertFrom-Json
Assert ((Json $after) -ceq (Json $a)) 'metadata-only parity'
foreach($v in $spec){($after|Where-Object id -eq $v.id).patron=$v.before}
Assert ((Json $after) -ceq (Json $b)) 'index reversal'
$csv=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){Assert ((ReadText $index) -ceq $s -and !(Test-Path "$dir/patronage-evidence.csv")) 'dirty';[IO.File]::WriteAllText((Resolve-Path $index).Path,$result,$u);[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/patronage-evidence.csv"),$csv,$u)}
if($Verify){Assert ((ReadText $index) -ceq $result -and (ReadText "$dir/patronage-evidence.csv") -ceq $csv) 'verify'}
"$index $(Sha $result)"
"$dir/patronage-evidence.csv $(Sha $csv)"
'9 patronage metadata fields in three entries; exact reversal; all 264 identities and other index fields unchanged.'
