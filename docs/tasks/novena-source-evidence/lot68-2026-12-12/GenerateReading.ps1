param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot68-2026-12-12'
$folder='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaLot68Reading.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Parts($s){$s -split '\n\s*\n'|%{$_.Trim()}|?{$_}}
$oldPath='docs/tasks/novena-source-evidence/lot66-2026-12-12/residual-day-hashes.csv'
if((Get-FileHash $oldPath).Hash.ToLowerInvariant() -cne 'ec63fc732ddee6e573c9407e1b6891ea58527c0019e41ad56568a2d02c927bdb'){throw 'historical scan changed'}
$old=@(Import-Csv $oldPath -Encoding UTF8)
$index=ReadText "$folder/index.json"|ConvertFrom-Json
$rules=@(
 @{file='077.json';langs=@('es');at=@(47,48,52,53);roles=@('V.','R.','V.','R.')},
 @{file='121.json';langs=@('es','en','pt');at=@(7);roles=@('V.,R.')},
 @{file='148.json';langs=@('pt');at=@(6,7);roles=@('V.','R.')},
 @{file='185.json';langs=@('es','en','pt');at=@(24,25);roles=@('V.','R.')},
 @{file='255.json';langs=@('es','en','pt');at=@(10);roles=@('R/')}
)
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 68: explicitly written versicles/responses. Reading emphasis only, never repetition.','private data class WrittenResponseReading(val at: Set<Int>, val bodies: Set<String>)','private val writtenResponseReading = mapOf(')
$rows=@();$written=@()
foreach($r in $rules){
 $file=$r.file;$a=ReadText "$folder/$file"|ConvertFrom-Json
 $idx=@($index|? bodyFile -eq $file);if($idx.Count -ne 1){throw 'index'}
 $id=$idx[0].id
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 foreach($l in $r.langs){
  $hashes=@()
  foreach($d in $a.days){
   $p=@(Parts $d.prayer.$l);$h=Sha ($p -join ($nl+$nl));$hashes+=$h
   $prior=@($old|?{$_.file -eq $file -and $_.lang -eq $l -and $_.day -eq $d.dayNumber})
   if($prior.Count -ne 1 -or $prior[0].body_sha256 -cne $h -or $prior[0].id -ne $id -or [int]$prior[0].paragraphs -ne $p.Count){throw "historical body $file $l"}
   $found=@(for($j=0;$j -lt $p.Count;$j++){if($p[$j] -cmatch '(?m)^[ \t]*[VR](?:\.|/)(?=\s|$)'){$j}})
   if(($found -join ',') -cne ($r.at -join ',')){throw "role anchors $file $l"}
   for($i=0;$i -lt $r.at.Count;$i++){
    $at=$r.at[$i];$roles=@([regex]::Matches($p[$at],'(?m)^[ \t]*([VR](?:\.|/))(?=\s|$)')|%{$_.Groups[1].Value}) -join ','
    if($roles -cne $r.roles[$i]){throw "role identity $file $l"}
    $rows+=[pscustomobject][ordered]@{file=$file;id=$id;lang=$l;day=$d.dayNumber;at=$at;roles=$roles;body_sha256=$h;paragraph_sha256=Sha $p[$at]}
   }
  }
  $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'})-join ', '
  $lines+='    "'+$id+'|'+$l+'" to WrittenResponseReading(setOf('+($r.at -join ', ')+'), setOf('+$hs+')),'
 }
}
$lines+=@(')','','internal fun reviewedWrittenResponseParagraphs(id: String, language: AppLanguage, paragraphs: List<String>): Set<Int> {','    val rule = writtenResponseReading["$id|"+language.code] ?: return emptySet()','    if (reviewedBodyFingerprint(paragraphs) !in rule.bodies) return emptySet()','    return rule.at','}')
$asset="$folder/003.json";$assetHash=(Get-FileHash $asset).Hash.ToLowerInvariant()
if($assetHash -cne '3acbe9fee921031b107fc2e5182adc1d219b67dfbbc5369e992e1aa68e616b43'){throw '003 changed'}
$a=ReadText $asset|ConvertFrom-Json
foreach($d in $a.days){
 $p=@(Parts $d.prayer.es);$h=Sha ($p -join ($nl+$nl))
 $prior=@($old|?{$_.file -eq '003.json' -and $_.lang -eq 'es' -and $_.day -eq $d.dayNumber})
 if($p.Count -ne 9 -or $h -cne 'af7c0183a8435db293b4d6becdf2a6939f6267e1c872aa2f33c26871f131c184' -or $prior.Count -ne 1 -or $prior[0].body_sha256 -cne $h -or $d.prayer.es -cne $d.meditation.es){throw '003 body'}
 if($p[6] -cne 'Dios te salve, María, llena eres de gracia, el Señor es contigo. Bendita tú eres entre todas las mujeres, y bendito es el fruto de tu vientre, Jesús. Santa María, Madre de Dios, ruega por nosotros, pecadores, ahora y en la hora de nuestra muerte. Amén.'){throw '003 formula'}
 $written+=[pscustomobject][ordered]@{file='003.json';id='novena-a-la-inmaculada-concepcion';lang='es';day=$d.dayNumber;days=9;kind='written_guard';anchor=5;steps='H';written=6;body_sha256=$h;formula_sha256=Sha $p[6];asset_sha256=$assetHash}
}
if($rows.Count -ne 162 -or @($rows|Group-Object file,lang,day).Count -ne 99 -or $written.Count -ne 9){throw 'scope counts'}
$w=@{}
$w[$target]=($lines -join $nl)+$nl
$w["$dir/reading-evidence.csv"]=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$w["$dir/body-evidence.csv"]=(($written|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 if($Write){if(Test-Path $k){throw "exists $k"};[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}
 if((ReadText $k) -cne $w[$k]){throw "generated mismatch $k"}
 "$k $(Sha $w[$k])"
}
'99 day-languages / 162 written response paragraphs; 9 written Hail Mary day-languages.'
