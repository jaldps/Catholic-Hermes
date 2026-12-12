$ErrorActionPreference='Stop'
$dir='docs/tasks/novena-source-evidence/lot49-2026-12-11'
$base='app/src/main/assets/novenas'
$excluded=@('012.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json')
$u=New-Object Text.UTF8Encoding($false)
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$f=ReadText 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json
$m=Import-Csv 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv' -Encoding UTF8
if($f.Count -ne 264 -or $m.Count -ne 792){throw 'counts'}
$n=0
foreach($r in $f){
 if($r.file -in $excluded){continue}
 $hash=(Get-FileHash "$base/$($r.file)").Hash.ToLowerInvariant()
 if($hash -ne $r.sha256){throw "fixture $($r.file)"}
 $rows=@($m|Where-Object archivo -eq $r.file)
 if($rows.Count -ne 3 -or @($rows|Where-Object sha256_candidato -ne $hash).Count){throw "matrix $($r.file)"}
 if((($rows.idioma|Sort-Object)-join ',') -ne 'en,es,pt'){throw 'language rows'}
 $n++
}
if($n -ne 256 -or @($m|Where-Object {$_.verificado_integral -ne 'no_certificado' -or $_.permiso_documental_previo -ne 'no_inspeccionado'}).Count){throw 'invariants'}
$e=Import-Csv "$dir/anne-body-evidence.csv" -Encoding UTF8
if($e.Count -ne 27){throw 'anne count'}
$a=ReadText "$base/139.json"|ConvertFrom-Json
foreach($r in $e){
 $d=$a.days|Where-Object dayNumber -eq ([int]$r.day)
 if(@($d).Count -ne 1 -or $r.file -ne '139.json'){throw 'anne day'}
 $l=$r.lang
 if((Sha $d.prayer.$l) -ne $r.prayer_sha256 -or (Sha $d.meditation.$l) -ne $r.meditation_sha256 -or (Sha $d.intentionGuidance.$l) -ne $r.intention_sha256){throw "anne body $l"}
}
foreach($name in 'editorial-rituals.csv','counted-rubrics.csv'){
 $rows=Import-Csv "$dir/$name" -Encoding UTF8
 if($rows.Count -ne 54){throw 'reviewed rows'}
 foreach($g in ($rows|Group-Object file)){
  $raw=ReadText "$base/$($g.Name)"
  $body=$raw|ConvertFrom-Json
  $assetHash=Sha $raw
  if($g.Name -eq '192.json' -and $assetHash -eq '0701327fa04539c31e200af88eed961a5b4a93593ad8fb28b48976b7cea4e777'){
   # Lot63 changes ES only. Retain the original asset evidence and verify live EN/PT bodies below.
   if(@($g.Group|Where-Object lang -eq 'es').Count){throw '192 unexpected ES evidence'}
   $old=@(git show "16c0b6670b2e4430fe6667d2b1810d0366ede5ce:$base/192.json") -join ([string][char]10)
   if($LASTEXITCODE -ne 0){throw '192 baseline'}
   $assetHash=Sha $old
  }
  foreach($r in $g.Group){
   if($assetHash -ne $r.asset_sha256){throw 'reviewed asset'}
   $d=$body.days|Where-Object dayNumber -eq ([int]$r.day)
   $p=@($d.prayer.($r.lang) -split '\n\s*\n'|ForEach-Object {$_.Trim()}|Where-Object {$_})
   if((Sha ($p -join ([string][char]10+[char]10))) -ne $r.body_sha256){throw "reviewed body $($g.Name) $($r.lang) D$($r.day)"}
  }
 }
}
$q=Import-Csv "$dir/acciones-32.csv" -Encoding UTF8
if($q.Count -ne 32 -or @($q|Where-Object permiso -ne 'no_inspeccionado').Count){throw 'queue'}
"Verified assets=$n matrix=$($m.Count) fixture=$($f.Count) anne preserved=$($e.Count) reviewed rows=108 pending=$($q.Count)"
