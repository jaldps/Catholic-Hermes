$ErrorActionPreference='Stop'
$dir='docs/tasks/novena-source-evidence/lot48-2026-12-11'
$base='app/src/main/assets/novenas'
$excluded=@('012.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json')
$utf8=New-Object Text.UTF8Encoding($false)
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$utf8)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$f=ReadText 'app/src/test/resources/novena-body-hashes.json'|ConvertFrom-Json
$m=Import-Csv 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv' -Encoding UTF8
if($f.Count -ne 264 -or $m.Count -ne 792){throw 'fixture/matrix counts'}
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
$e=Import-Csv "$dir/editorial-body-evidence.csv" -Encoding UTF8
if($e.Count -ne 54){throw 'editorial rows'}
foreach($g in ($e|Group-Object file)){
 if($g.Name -notin @('010.json','195.json') -or $g.Count -ne 27){throw 'editorial file'}
 $a=ReadText "$base/$($g.Name)"|ConvertFrom-Json
 foreach($r in $g.Group){
  $day=$a.days|Where-Object dayNumber -eq ([int]$r.day)
  if(@($day).Count -ne 1){throw 'day'}
  $l=$r.lang
  if((Sha $day.prayer.$l) -ne $r.prayer_sha256 -or (Sha $day.meditation.$l) -ne $r.meditation_sha256 -or (Sha $day.intentionGuidance.$l) -ne $r.intention_sha256){throw "editorial body $($r.file) $l $($r.day)"}
 }
}
"Verified assets=$n matrix=$($m.Count) fixture=$($f.Count) preserved editorial day-language rows=$($e.Count)"
