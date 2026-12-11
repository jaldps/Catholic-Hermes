param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$root='app/src/main/assets/novenas'
$outDir='docs/tasks/novena-source-evidence/lot38-2026-12-11'
$queue='docs/tasks/novena-source-evidence/lot37-2026-12-11/ritual-queue.csv'
$protected=@('012.json','232.json','262.json','263.json','267.json','268.json','269.json','271.json','276.json')
$labels=@{es=@('Padre nuestro.','Dios te salve, María.','Gloria al Padre.');en=@('Our Father','Hail Mary','Glory Be');pt=@('Pai-Nosso.','Ave-Maria.','Glória ao Pai.')}
$sign=@{es='En el nombre del Padre, y del Hijo, y del Espíritu Santo.';en='In the Name of the Father, and of the Son, and of the Holy Spirit.';pt='Em nome do Pai, do Filho e do Espírito Santo.'}
$amen=@{es='Amén.';en='Amen.';pt='Amém.'}
$intention=@{es='(menciona tu petición aquí…)';en='(mention request here…)';pt='(mencione o pedido aqui…)'}
$rows=@(Import-Csv $queue)
$selected=@($rows|Where-Object status -eq 'stable_closing_candidate')
if($selected.Count -ne 170 -or @($selected|Group-Object id).Count -ne 59){throw 'Unexpected reviewed scope'}
if((Get-FileHash $queue).Hash.ToLowerInvariant() -cne '2dedefdd9dec79b04d2eb6fc5f41796071f922fd9b84645fa3d333178a0641b6'){throw 'Changed queue'}
$index=Get-Content "$root/index.json" -Raw -Encoding UTF8|ConvertFrom-Json
$code=[IO.File]::ReadAllText((Resolve-Path 'app/src/main/java/com/example/ui/screens/NovenaPrayerCounters.kt').Path,$utf8)
$evidence=@()
$entries=@()
foreach($r in $selected){
 if($r.file -in $protected -or $code.Contains('"' + $r.id + '"')){throw "Excluded or existing ID $($r.id)"}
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
  if($p[$i-1] -cne $intention[$l] -and !$p[$i-1].EndsWith($a,[StringComparison]::Ordinal)){throw "Previous $path $l"}
  $t=@($p[($i+3)..($p.Count-1)])
  if($t.Count -notin 2,3 -or $t.Count -ne [int]$r.tail_count){throw "Tail $path $l"}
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

import com.example.data.models.AppLanguage
import java.security.MessageDigest

/**
 * Explicitly reviewed local closing cycles, lot 38. Each fingerprint is for
 * the entire normalized paragraph body shared by the nine days of that
 * language. A new edition must be reviewed before its audio is expanded.
 * Evidence and generator: docs/tasks/novena-source-evidence/lot38-2026-12-11.
 */
private data class ReviewedClosingCycle(val start: Int, val bodySha256: String)

private val reviewedClosingCycles = mapOf(
'@
$source+="`n"+($entries -join "`n")+"`n"+@'
)

internal fun hasReviewedClosingCycle(id: String, language: AppLanguage): Boolean =
    reviewedClosingCycles.containsKey("$id|${language.code}")

internal fun reviewedClosingCycleStart(id: String, language: AppLanguage, paragraphs: List<String>): Int? {
    val rule = reviewedClosingCycles["$id|${language.code}"] ?: return null
    val labels = when (language) {
        AppLanguage.ES -> listOf("Padre nuestro.", "Dios te salve, María.", "Gloria al Padre.")
        AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be")
        AppLanguage.PT -> listOf("Pai-Nosso.", "Ave-Maria.", "Glória ao Pai.")
    }
    if (paragraphs.drop(rule.start).take(3) != labels ||
        labels.any { label -> paragraphs.count { it == label } != 1 }) return null
    val sha = MessageDigest.getInstance("SHA-256")
        .digest(paragraphs.joinToString("\n\n").toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }
    return rule.start.takeIf { sha == rule.bodySha256 }
}
'@+"`n"
$remaining=@($rows|Where-Object status -ne 'stable_closing_candidate')
if($remaining.Count -ne 115){throw 'Unexpected residual queue'}
if($Apply){
 $files=@{
  'app/src/main/java/com/example/ui/screens/NovenaReviewedClosingCycles.kt'=$source
  "$outDir/reviewed-closings.csv"=(($evidence|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n"
  "$outDir/ritual-queue-residual.csv"=(($remaining|ConvertTo-Csv -NoTypeInformation)-join "`n")+"`n"
 }
 foreach($dest in $files.Keys){if(Test-Path $dest){throw "Already exists: $dest"}}
 foreach($dest in $files.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $dest),$files[$dest],$utf8)}
}
Write-Host "170 reviewed pairs, 59 IDs, 1530 day-language records; 115 residual rows. Apply=$Apply"
