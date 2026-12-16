param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot68-2026-12-12'
$p='app/src/main/assets/novenas/046.json'
if((Get-FileHash $p).Hash.ToLowerInvariant() -cne '1671dc3caf5de091387ef4079f928c68e901078ca12b772779af7ca9cd8f2f1d'){throw '046 baseline'}
function ReadText($f){[IO.File]::ReadAllText((Resolve-Path $f).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Depth 40 -Compress}
$original=ReadText $p;$old=$original|ConvertFrom-Json;$candidate=$original|ConvertFrom-Json
$spec=@{es=@('Y te presento para que los sanes a las personas, las situaciones, las ofensas y las heridas del pasado.','Y te presento las personas, las situaciones, las ofensas y las heridas del pasado para que las sanes.');pt=@('E trago-Vos, para que os cureis, as pessoas e as situações, as injustiças e as feridas do passado.','E trago-Vos as pessoas e as situações, as injustiças e as feridas do passado para que as cureis.')}
$ev=@()
if(($old.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
foreach($d in $candidate.days){
 $b=$old.days[$d.dayNumber-1]
 foreach($l in 'es','pt'){
  $a,$z=$spec[$l];$text=$b.prayer.$l
  if($text -cne $b.meditation.$l -or ($text -split '\n\s*\n')[5].Trim() -cne $a -or [regex]::Matches($text,[regex]::Escape($a)).Count -ne 1){throw '046 locus'}
  $v=$text.Replace($a,$z);$d.prayer.$l=$v;$d.meditation.$l=$v
  $ev+=[pscustomobject][ordered]@{file='046.json';day=$d.dayNumber;lang=$l;paragraph=5;old_text=$a;candidate_text=$z;old_sha256=Sha $text;candidate_sha256=Sha $v;status='proposal_not_applied'}
 }
}
$json=Json $candidate;$rev=$json|ConvertFrom-Json
foreach($d in $rev.days){foreach($l in 'es','pt'){$a,$z=$spec[$l];foreach($k in 'prayer','meditation'){if([regex]::Matches($d.$k.$l,[regex]::Escape($z)).Count -ne 1){throw 'reverse locus'};$d.$k.$l=$d.$k.$l.Replace($z,$a)}}}
if((Json $rev) -cne (Json $old) -or $ev.Count -ne 18){throw '046 reversal'}
$csv=(($ev|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$dest="$dir/046-editorial-candidate.csv"
if($Write){if(Test-Path $dest){throw 'exists'};[IO.File]::WriteAllText((Join-Path (Get-Location) $dest),$csv,$u)}
if((ReadText $dest) -cne $csv){throw 'candidate evidence'}
"046: 18 day-language proposals, 36 field replacements in memory, reversible; active asset unchanged. Candidate compact JSON SHA256=$(Sha $json); CSV SHA256=$(Sha $csv)"
