param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$base='app/src/main/assets/novenas'
$old='docs/tasks/novena-source-evidence/lot66-2026-12-12'
$dir='docs/tasks/novena-source-evidence/lot67-2026-12-12'
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
if((Hash "$old/residual-pairs.csv") -ne '1c0299d34168241412a2dd4d27400e4dc1b8df3bdd61ee86361f9a1632704d95' -or (Hash "$old/residual-day-hashes.csv") -ne 'ec63fc732ddee6e573c9407e1b6891ea58527c0019e41ad56568a2d02c927bdb'){throw 'historical residual inventory'}
$pairs=@(Import-Csv "$old/residual-pairs.csv" -Encoding UTF8)
$prior=@{};foreach($r in (Import-Csv "$old/residual-day-hashes.csv" -Encoding UTF8)){$k="$($r.file)|$($r.lang)|$($r.day)";if($prior.ContainsKey($k)){throw 'duplicate historical body'};$prior[$k]=$r}
$cache=@{};$rows=@();$scanned=@();$skip=@('012.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json','232.json','238.json','212.json','215.json','265.json','024.json')
foreach($q in $pairs){
 if($q.file -in $skip){continue}
 if(!$cache.ContainsKey($q.file)){$cache[$q.file]=ReadText "$base/$($q.file)"|ConvertFrom-Json}
 $a=$cache[$q.file];$l=$q.lang;$n=0
 foreach($d in $a.days){
  $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
  $h=Sha ($p -join ($nl+$nl));$k="$($q.file)|$l|$($d.dayNumber)"
  if(!$prior.ContainsKey($k) -or $prior[$k].body_sha256 -ne $h -or [int]$prior[$k].paragraphs -ne $p.Count){throw "body changed $k"}
  $f=@();$response=@();$repeat=@()
  for($i=0;$i -lt $p.Count;$i++){
   if($p[$i] -match '(?im)^(?:\(?\s*(?:Padre\s*nuestro|Padrenuestro|Our Father|Pai[ -]nosso|Ave[- ]?Maria|Avemaría|Dios te salve, María|Hail Mary|Glory be|Gloria al Padre|Glória ao Pai|Glória ao Padre|Gloria Patri))\b'){$f+=$i}
   if($p[$i] -match '(?im)^\s*(?:V[.:]|R[.:]|℣|℟|Response:|Respuesta:|Resposta:|Todos:|All:)'){$response+=$i}
   if($p[$i] -match '(?im)\b(?:repeat|repita|repetir|repite|repetem|repetir-se|répét|rezar|pray|say|recite|recitar|rezem|rezemos|reze|reza|rezamos|diga|dizer|diremos|récitez)\b.{0,65}\b(?:times|veces|vezes|tres|três|three|threefold|nine|nueve|nove|once|uma vez|una vez|twice|dos|duas|two|decades|decenas|dezenas|mistérios|mysteries|following|siguiente|seguinte|resposta|response|respuesta)\b'){$repeat+=$i}
  }
  if($f.Count -or $response.Count -or $repeat.Count){$n++;$rows+=[pscustomobject][ordered]@{file=$q.file;lang=$l;day=$d.dayNumber;body_sha256=$h;formula=($f -join ',');response=($response -join ',');rubric=($repeat -join ',')}}
 }
 $scanned+=[pscustomobject][ordered]@{file=$q.file;lang=$l;days=@($a.days).Count;candidate_days=$n}
}
if($rows.Count -ne 191){throw "candidate count $($rows.Count)"}
foreach($v in @(@{name='residual-formula-candidates.csv';data=$rows},@{name='residual-scan-scope.csv';data=$scanned})){
 $p="$dir/$($v.name)";$out=(($v.data|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
 if($Write -and !(Test-Path $p)){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out,$u)}
 if((ReadText $p) -cne $out){throw "scan mismatch $p"}
}
"Scoped residual scan: pairs=$($scanned.Count) bodies=$(($scanned|Measure-Object days -Sum).Sum) candidates=$($rows.Count); lexical indicators, not ritual accreditation"
