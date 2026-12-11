$ErrorActionPreference='Stop'
Invoke-Expression ((Get-Content ../audit-staging/Phase3-Lot08.ps1 -Encoding UTF8 -TotalCount 47) -join "`n")
$spec=@(
 @{n='015';hash='defe18b9f51330fac7e3cde10131df8cbbd9e3139cfb857d939246e37c04b6b8';es='https://www.ewtn.com/es/oracion/novena-a-la-virgen-del-carmen';en='https://catholicnovenaapp.com/novenas/our-lady-of-mt-carmel-novena/';pt='https://bibliotecacatolica.com.br/blog/novenas/novena-a-nossa-senhora-do-carmo/';daily='pt'},
 @{n='055';hash='95ebc410e5b7739c135cc12231ff1e4649382c01dce0da4d0b55815ba5ddce2c';es='https://www.ewtn.com/es/oracion/novena-a-san-benito-2022';en='https://catholicnovenaapp.com/novenas/st-benedict-novena/';pt='https://catholicnovenaapp.com/pt/novenas/novena-a-sao-benedito/';daily=''},
 @{n='074';hash='212fa9875f840101164de44419aa84f875ff3191b7c9db9a1cd26fae9f3cad6d';es='https://catholicnovenaapp.com/es/novenas/novena-a-san-francisco-de-asis/';en='https://archive.org/download/prayerbookreligi00lasauoft/page/n1043.jpg';pt='https://catholicnovenaapp.com/pt/novenas/novena-a-sao-francisco-de-assis/';daily=''},
 @{n='195';hash='c6a36c10321e49b9d961827aae1f399c3d498bb9f6ed0e66d505404e655dcbc8';es='https://es.catholic.net/plugins/convertpdf/docs/articulos.php?id=63359';en='https://catholicnovenaapp.com/novenas/st-therese-of-lisieux-novena/';pt='';daily=''},
 @{n='210';hash='99c1fb5e81062434abf52678586a02ff280cb54f02ba76e911ba802e79a50948';es='https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up';en='https://www.padrepio.org/pray/efficacious-novena/';pt='https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up';daily=''},
 @{n='213';hash='97270fcc3487fae061bc1e688d9dc56798f2ae2209f60486ea8d4f9df0c39187';es='https://www.ewtn.com/es/oracion/novena-al-inmaculado-corazon-de-maria';en='https://catholicnovenaapp.com/novenas/immaculate-heart-of-mary-novena/';pt='https://catholicnovenaapp.com/pt/novenas/novena-ao-imaculado-coracao-de-maria/';daily='es'}
)
foreach($q in $spec){
 $n=$q.n;$path="$root/$n.json";Check ((Get-FileHash $path).Hash.ToLowerInvariant() -ceq $q.hash) "base $n"
 $a=(ReadText $path)|ConvertFrom-Json;$b=(ReadText $path)|ConvertFrom-Json
 foreach($d in $b.days){
  $v=[ordered]@{}
  foreach($l in 'es','en','pt'){$v[$l]=if($d.dayNumber -eq 1 -or $q.daily -eq $l){$q[$l]}else{''}}
  $d|Add-Member -NotePropertyName editorialSourceUrls -NotePropertyValue ([pscustomobject]$v)
  if($n -eq '055'){$d|Add-Member -NotePropertyName editorialNoteBeforePrayerLanguages -NotePropertyValue @('pt')}
  $old=$a.days[$d.dayNumber-1]
  foreach($p in $old.PSObject.Properties){Check ((ConvertTo-Json -InputObject $p.Value -Depth 40 -Compress) -ceq (ConvertTo-Json -InputObject $d.($p.Name) -Depth 40 -Compress)) "preserve $n $($d.dayNumber) $($p.Name)"}
 }
 $row=$matrix|Where-Object archivo -eq "$n.json"|Select-Object -First 1
 # This revision adds only language-aware UI metadata; no source-matrix dispositions or citations change.
 $sources=$row.fuentes_registradas -split ' ; '
 Prepare $n $b @{} $sources @{}
}
Check ($prepared.Count -eq 6) '6 assets'
if($env:APPLY -ne '1'){Write-Host 'Dry run: six localized link overlays; no writes';return}
foreach($p in $prepared.Keys){WriteText $p $prepared[$p]}
WriteText $hp $state.hashes
$csv=($matrix|ConvertTo-Csv -NoTypeInformation) -join $nl
WriteText $mp ($csv+$nl)
Write-Host 'Applied six localized link overlays and PT prior-context guard'
