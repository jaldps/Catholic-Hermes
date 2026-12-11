param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$root='app/src/main/assets/novenas'
$code=[IO.File]::ReadAllText((Resolve-Path 'app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt').Path,$utf8)
$existing=@{};foreach($hit in [regex]::Matches($code,'"((?:novena|triduo)-[^"\r\n]+)"')){$existing[$hit.Groups[1].Value]=$true}
$protected=@('012.json','232.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json')
$index=Get-Content "$root/index.json" -Raw -Encoding UTF8|ConvertFrom-Json
$labels=@{es=@('Padre nuestro.','Dios te salve, María.','Gloria al Padre.');en=@('Our Father','Hail Mary','Glory Be');pt=@('Pai-Nosso.','Ave-Maria.','Glória ao Pai.')}
$sign=@{es='En el nombre del Padre, y del Hijo, y del Espíritu Santo.';en='In the Name of the Father, and of the Son, and of the Holy Spirit.';pt='Em nome do Pai, do Filho e do Espírito Santo.'}
$amen=@{es='Amén.';en='Amen.';pt='Amém.'};$intention=@{es='(menciona tu petición aquí…)';en='(mention request here…)';pt='(mencione o pedido aqui…)'}
$formula=@{es='^(?:Padre nuestro[, ]+que estás|Dios te salve[, ]+María[, ]+llena|Gloria al Padre[, ]+y al Hijo)';en='^(?:Our Father[, ]+(?:Who art|who art)|Hail Mary[, ]+full of grace|Glory be to the Father)';pt='^(?:Pai nosso[, ]+que estais|Ave[- ]Maria[, ]+cheia de graça|Glória ao Pai[, ]+e ao Filho)'}
$out=@()
foreach($e in $index){
 if($existing.ContainsKey($e.id) -or $e.bodyFile -in $protected){continue}
 $path="$root/$($e.bodyFile)";$n=Get-Content $path -Raw -Encoding UTF8|ConvertFrom-Json;$hash=(Get-FileHash $path).Hash.ToLowerInvariant()
 foreach($l in 'es','en','pt'){
  $records=@();$seq=$labels[$l]
  foreach($d in $n.days){
   $p=@([regex]::Split($d.prayer.$l,'\n\s*\n')|ForEach-Object {$_.Trim()}|Where-Object {$_})
   $hits=@();for($i=0;$i -lt ($p.Count-2);$i++){if(($p[$i..($i+2)] -join '|') -ceq ($seq -join '|')){$hits+=$i}}
   if(!$hits.Count){continue}
   $start=$hits[0];$end=$start+3;$tail=@();if($end -lt $p.Count){$tail=@($p[$end..($p.Count-1)])}
   $prev=if($start -gt 0){$p[$start-1]}else{''};$prevKind=if($prev.EndsWith($amen[$l])){'amen'}elseif($prev -ceq $intention[$l]){'intention'}else{'other'}
   $records+=[pscustomobject]@{day=$d.dayNumber;hits=$hits.Count;start=$start;size=$p.Count;unique=(@($p|Where-Object {$_ -cin $seq}).Count -eq 3);sign=(($p.Count -ge 2) -and ($p[0] -ceq $sign[$l]) -and ($p[1] -ceq $amen[$l]) -and ($p[-2] -ceq $sign[$l]) -and ($p[-1] -ceq $amen[$l]));tail=($tail -join '|');tailCount=$tail.Count;prev=$prevKind;formula=(@($p|Where-Object {$_ -match $formula[$l]}).Count -gt 0)}
  }
  if(!$records.Count){continue}
  $shapes=@($records|Group-Object start,size,tail,prev)
  $status=if($records.Count -ne $n.days.Count -or $n.days.Count -ne 9){'partial_or_non_nine_days'}elseif(@($records|Where-Object {$_.hits -ne 1 -or !$_.unique -or $_.formula}).Count){'multiple_or_developed'}elseif($shapes.Count -ne 1){'variable_shape'}elseif(@($records|Where-Object {!$_.sign -or $_.tailCount -notin 2,3 -or $_.prev -eq 'other'}).Count){'other_context'}else{'stable_closing_candidate'}
  $out+=[pscustomobject][ordered]@{file=$e.bodyFile;id=$e.id;lang=$l;days=$n.days.Count;matched_days=$records.Count;cycles=($records|Measure-Object hits -Sum).Sum;start=(@($records.start|Sort-Object -Unique)-join ';');size=(@($records.size|Sort-Object -Unique)-join ';');tail_count=(@($records.tailCount|Sort-Object -Unique)-join ';');previous=(@($records.prev|Sort-Object -Unique)-join ';');status=$status;sha256=$hash}
 }
}
if(@($out|Group-Object id,lang|Where-Object Count -ne 1).Count){throw 'Duplicate rows'}
$csv=(($out|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n"
$dest='docs/tasks/novena-source-evidence/lot37-2026-12-11/ritual-queue.csv'
Write-Host "Candidates $($out.Count) combinations / $(@($out|Group-Object id).Count) IDs; exact ID mentions $($existing.Count)"
$out|Group-Object status|Sort-Object Name|Format-Table Count,Name -AutoSize
if($Apply){if(Test-Path $dest){throw 'Queue already exists'};[IO.File]::WriteAllText((Join-Path (Get-Location).Path $dest),$csv,$utf8);Get-FileHash $dest}
