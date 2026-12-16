param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$source='docs/tasks/novena-restoration-r2-candidates/274-paredes-1869-annotated.json'
$target='docs/tasks/novena-restoration-r2-candidates/274-paredes-1869-page-transition.json'
if((Get-FileHash $source).Hash -ne 'E221AC2831678E822A21BB592B329DBFB758E37709BD258A8D14D0101DE1000E'){throw 'Input changed'}
$raw=[IO.File]::ReadAllText((Resolve-Path $source).Path,$utf8)
$old=$raw|ConvertFrom-Json
$mark=@{es=' [… laguna del original …]';en=' [… gap in the original …]';pt=' [… lacuna do original …]'}
$noteOld=@{es='El impreso contiene una laguna entre pp. 16–17, señalada sin completarla.';en='The gap in the print between pp. 16–17 is marked, not supplied.';pt='A lacuna do impresso entre pp. 16–17 é assinalada sem preenchê-la.'}
$noteNew=@{es='La transición de pp. 16–17 se conserva sin interpolación: «pídote» rige «eficaces auxilios» y «la gracia». No se ha demostrado una pérdida de texto.';en='The transition between pp. 16–17 is retained without interpolation: the verb of asking governs both objects. No loss of text has been established.';pt='A transição entre pp. 16–17 é conservada sem interpolação: «peço-te» rege «eficazes auxílios» e «a graça». Não se demonstrou perda de texto.'}
$out=$raw
foreach($l in 'es','en','pt'){
 if([regex]::Matches($out,[regex]::Escape($mark[$l])).Count -ne 9){throw "Marker count $l"}
 if([regex]::Matches($out,[regex]::Escape($noteOld[$l])).Count -ne 1){throw "Note count $l"}
 $out=$out.Replace($mark[$l],'').Replace($noteOld[$l],$noteNew[$l])
}
$new=$out|ConvertFrom-Json
if($new.days.Count -ne 9){throw 'Day count'}
foreach($i in 0..8){
 $a=$old.days[$i];$b=$new.days[$i]
 if($a.dayNumber -ne ($i+1) -or $b.dayNumber -ne ($i+1)){throw 'Day order'}
 foreach($l in 'es','en','pt'){
   if($b.prayer.$l -cne $a.prayer.$l.Replace($mark[$l],'')){throw "Unexpected prayer delta $i $l"}
   if($b.editorialNote.$l -cne $a.editorialNote.$l.Replace($noteOld[$l],$noteNew[$l])){throw "Unexpected note delta $i $l"}
   $b.prayer.$l=$a.prayer.$l
   $b.editorialNote.$l=$a.editorialNote.$l
 }
}
if(($new|ConvertTo-Json -Depth 20 -Compress) -cne ($old|ConvertTo-Json -Depth 20 -Compress)){throw 'Other metadata change'}
$sha=[Security.Cryptography.SHA256]::Create()
try{$hash=([BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes($out)))).Replace('-','').ToLowerInvariant()}finally{$sha.Dispose()}
Write-Output "PASS: 27 prayers, marker-only removal; 3 source notes; all other content identical. SHA256 $hash"
if($Apply){
 if(Test-Path $target){throw 'Target exists'}
 [IO.File]::WriteAllText((Join-Path (Get-Location) $target),$out,$utf8)
 if((Get-FileHash $target).Hash.ToLowerInvariant() -ne $hash){throw 'Written hash mismatch'}
}
