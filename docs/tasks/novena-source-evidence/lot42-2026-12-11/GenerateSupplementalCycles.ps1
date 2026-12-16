param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$dir='docs/tasks/novena-source-evidence/lot42-2026-12-11'
$file="$dir/reviewed-supplement-candidates.csv"
$root='app/src/main/assets/novenas'
$labels=@{es=@('Padre nuestro.','Dios te salve, María.','Gloria al Padre.');en=@('Our Father','Hail Mary','Glory Be');pt=@('Pai-Nosso.','Ave-Maria.','Glória ao Pai.')}
if((Get-FileHash $file).Hash.ToLowerInvariant() -cne '210ee569bf4e5d280a07e2acf507be8a81e737ee4b15bb3a2e3594d025145a9f'){throw 'Candidate inventory changed'}
$rows=@(Import-Csv $file -Encoding UTF8)
if($rows.Count -ne 14 -or @($rows|Group-Object id).Count -ne 7){throw 'Unexpected scope'}
$idx=Get-Content "$root/index.json" -Raw -Encoding UTF8|ConvertFrom-Json
$entries=@()
foreach($r in $rows){
 $path="$root/$($r.file)"
 if((Get-FileHash $path).Hash.ToLowerInvariant() -cne $r.asset_sha256 -or @($idx|Where-Object {$_.id -ceq $r.id -and $_.bodyFile -ceq $r.file}).Count -ne 1){throw 'Asset or index changed'}
 $n=Get-Content $path -Raw -Encoding UTF8|ConvertFrom-Json
 if(($n.days.dayNumber -join ',') -cne '1,2,3,4,5,6,7,8,9'){throw 'Day sequence'}
 $i=[int]$r.start;$j=[int]$r.legacy_invocation;$l=$r.lang;$seq=$labels[$l]
 foreach($d in $n.days){
  $p=@([regex]::Split($d.prayer.$l,'\n\s*\n')|ForEach-Object {$_.Trim()}|Where-Object {$_})
  if($p.Count -ne [int]$r.size -or ($p[$i..($i+2)] -join '|') -cne ($seq -join '|') -or @($p|Where-Object {$_ -cin $seq}).Count -ne 3 -or $p[$i-1] -cne $r.previous -or ($p[($i+3)..($p.Count-1)] -join ' | ') -cne $r.tail){throw 'Shape changed'}
  $sha=[Security.Cryptography.SHA256]::Create()
  try{$digest=([BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes(($p -join "`n`n"))))).Replace('-','').ToLowerInvariant()}finally{$sha.Dispose()}
  if($digest -cne $r.body_sha256){throw 'Body changed'}
  if($j -ge 0 -and ($j -in $i..($i+2) -or $p[$j] -notmatch '(3 veces|3 vezes|repeat 3 times|repeat this three times|x3)\)$')){throw 'Unexpected invocation'}
 }
 $entries+='    "'+$r.id+'|'+$l+'" to SupplementalCycle(ReviewedClosingCycle('+$i+', "'+$r.body_sha256+'"), '+$j+'),'
}
$source=@'
package com.example.ui.screens

import com.example.data.models.AppLanguage

/** Lot 42: exact cycles in IDs with other previously implemented rules. */
internal data class SupplementalCycle(val rule: ReviewedClosingCycle, val invocationParagraph: Int)

private val supplementalCycles = mapOf(
'@
$source+="`n"+($entries -join "`n")+"`n"+@'
)

internal fun reviewedSupplementalCycle(id: String, language: AppLanguage, paragraphs: List<String>): SupplementalCycle? {
    val cycle = supplementalCycles["$id|${language.code}"] ?: return null
    return cycle.takeIf { validatedClosingCycleStart(it.rule, language, paragraphs) != null }
}
'@+"`n"
if($Apply){
 $dest='app/src/main/java/com/example/ui/screens/NovenaReviewedSupplementalCycles.kt'
 if(Test-Path $dest){throw 'Already exists'}
 [IO.File]::WriteAllText((Join-Path (Get-Location).Path $dest),$source,$utf8)
}
Write-Host "14 pairs, 126 days, 9 with prior invocation. Apply=$Apply"
