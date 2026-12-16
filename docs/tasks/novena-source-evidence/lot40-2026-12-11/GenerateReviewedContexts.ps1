param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$root='app/src/main/assets/novenas'
$outDir='docs/tasks/novena-source-evidence/lot40-2026-12-11'
$queue='docs/tasks/novena-source-evidence/lot39-2026-12-11/ritual-queue-residual.csv'
$protected=@('012.json','232.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json')
$labels=@{es=@('Padre nuestro.','Dios te salve, María.','Gloria al Padre.');en=@('Our Father','Hail Mary','Glory Be');pt=@('Pai-Nosso.','Ave-Maria.','Glória ao Pai.')}
$sign=@{es='En el nombre del Padre, y del Hijo, y del Espíritu Santo.';en='In the Name of the Father, and of the Son, and of the Holy Spirit.';pt='Em nome do Pai, do Filho e do Espírito Santo.'}
$amen=@{es='Amén.';en='Amen.';pt='Amém.'}
$rows=@(Import-Csv $queue -Encoding UTF8)
# Reviewed separately: 060 has an attribution inside its prayer body;
# 238 expressly marks the prayers optional and is not a nine-day form.
$selected=@($rows|Where-Object {$_.status -eq 'other_context' -and $_.file -ne '060.json'})
if($selected.Count -ne 107 -or @($selected|Group-Object id).Count -ne 41){throw 'Unexpected reviewed scope'}
if((Get-FileHash $queue).Hash.ToLowerInvariant() -cne 'bb2a4a14cf49c6203856bc5ab48a772a1cd9bd44bfb0ed96ba6779276167f846'){throw 'Changed queue'}
$index=Get-Content "$root/index.json" -Raw -Encoding UTF8|ConvertFrom-Json
$code=[IO.File]::ReadAllText((Resolve-Path 'app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt').Path,$utf8)
$old=Import-Csv 'docs/tasks/novena-source-evidence/lot38-2026-12-11/reviewed-closings.csv' -Encoding UTF8
$evidence=@();$entries=@()
foreach($r in $selected){
 if($r.file -in $protected -or $code.Contains('"'+$r.id+'"') -or @($old|Where-Object {$_.id -ceq $r.id -and $_.lang -ceq $r.lang}).Count){throw "Excluded or existing pair $($r.id)"}
 $e=@($index|Where-Object {$_.id -ceq $r.id -and $_.bodyFile -ceq $r.file})
 if($e.Count -ne 1){throw "Index mismatch $($r.file)"}
 $path="$root/$($r.file)"
 if((Get-FileHash $path).Hash.ToLowerInvariant() -cne $r.sha256){throw "Changed asset $path"}
 $n=Get-Content $path -Raw -Encoding UTF8|ConvertFrom-Json
 if(($n.days.dayNumber -join ',') -cne '1,2,3,4,5,6,7,8,9'){throw "Invalid day numbers $path"}
 $l=$r.lang;$i=[int]$r.start;$seq=$labels[$l];$s=$sign[$l];$a=$amen[$l]
 $body=$null;$previous=$null;$tail=$null
 foreach($d in $n.days){
  $p=@([regex]::Split($d.prayer.$l,'\n\s*\n')|ForEach-Object {$_.Trim()}|Where-Object {$_})
  if($p.Count -ne [int]$r.size -or $i -lt 3 -or $p[0] -cne $s -or $p[1] -cne $a -or $p[-2] -cne $s -or $p[-1] -cne $a){throw "Shape $path $l"}
  if(($p[$i..($i+2)] -join '|') -cne ($seq -join '|') -or @($p|Where-Object {$_ -cin $seq}).Count -ne 3){throw "Labels $path $l"}
  $t=@($p[($i+3)..($p.Count-1)])
  if($t.Count -ne [int]$r.tail_count -or $t.Count -lt 2){throw "Tail $path $l"}
  # A scan is not a substitute for review: all exact predecessor/tail
  # contexts are recorded in the evidence CSV, and the entire body is pinned.
  for($j=0;$j -lt $p.Count;$j++){
   if($j -ge $i -and $j -lt $i+3){continue}
   if($p[$j] -match '(?i)padre\s*nuestro|ave\s*mar[ií]a|dios te salve|gloria al padre|\bour father\b|hail mary|glory be|pai[- ]nosso|ave[- ]maria|gl[oó]ria ao pai|rezar|recitar|recite|repeat|repetir|say (the|three|one|nine)|\b\d+\s*(vezes|veces|times)\b|optional|opcional'){
    throw "Additional ritual language requires review: $path $l paragraph $j"
   }
  }
  $canonical=$p -join "`n`n"
  if($null -eq $body){$body=$canonical;$previous=$p[$i-1];$tail=$t -join ' | '}
  elseif($canonical -cne $body){throw "Nonidentical daily body $path $l"}
 }
 $sha=[Security.Cryptography.SHA256]::Create()
 try{$digest=([BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes($body)))).Replace('-','').ToLowerInvariant()}finally{$sha.Dispose()}
 $evidence+=[pscustomobject][ordered]@{file=$r.file;id=$r.id;lang=$l;start=$i;size=$r.size;previous=$previous;tail=$tail;body_sha256=$digest;asset_sha256=$r.sha256;days=9}
 $entries+='    "'+$r.id+'|'+$l+'" to ReviewedClosingCycle('+ $i + ', "'+$digest+'"),'
}
$source=@'
package com.example.ui.screens

/**
 * Lot 40: exact local bodies with explicit single cycles in other contexts.
 * Keep written invocations, litanies and subsequent prayers intact.
 * Evidence and generator: docs/tasks/novena-source-evidence/lot40-2026-12-11.
 */
internal val reviewedContextCycles = mapOf(
'@
$source+="`n"+($entries -join "`n")+"`n)`n"
$remaining=@($rows|Where-Object {$_.file -eq '060.json' -or $_.status -ne 'other_context'})
if($remaining.Count -ne 5){throw 'Unexpected residual queue'}
if($Apply){
 $files=@{
  'app/src/main/java/com/example/ui/screens/NovenaReviewedContextCycles.kt'=$source
  "$outDir/reviewed-contexts.csv"=(($evidence|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n"
  "$outDir/ritual-queue-residual.csv"=(($remaining|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n"
 }
 foreach($dest in $files.Keys){if(Test-Path $dest){throw "Already exists: $dest"}}
 foreach($dest in $files.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $dest),$files[$dest],$utf8)}
}
Write-Host "107 reviewed pairs, 41 IDs, 963 day-language records; five residual rows. Apply=$Apply"
