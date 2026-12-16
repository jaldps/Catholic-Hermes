param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot66-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$audit=@(Import-Csv "$dir/body-evidence.csv" -Encoding UTF8)
$themes=@('Castidad y dignidad de la víctima','Límites de la obediencia filial','Abnegación y salud; gracia','Privación y cuidados','Amistad y búsqueda de apoyo','Testimonio y denuncia responsable','Imagen eucarística, no daño corporal','Perdón y justicia','Esperanza del cielo y cuidado de la vida')
$refs=@('2263–2265; 2356; 2473','2217; 2222–2223','1996; 2001–2002; 2288','2269; 2288','1931; 2288','2269; 2288; 2473','2288','2263–2265; 2356','2280–2283; 2288')
$anchors=@(
 @('valoraste tu pureza','valued your purity','estimastes a vossa pureza'),
 @('obediencia a los padres','obedience to parents','obediência aos pais'),
 @('abnegación diaria','daily and heroic','abnegação'),
 @('pantanos','marshes','pântanos'),
 @('ayuda de mis amigos','help of my friends','ajuda dos meus amigos'),
 @('dispuesto a morir','ready to die','pronto a morrer'),
 @('Eucaristía','Eucharist','Eucaristia'),
 @('perdonaste a tu asesino','forgave your murderer','perdoastes o vosso assassino'),
 @('Paraíso','Paradise','Paraíso')
)
$result=@()
foreach($file in '182.json','198.json'){
 $a=ReadText "$base/$file"|ConvertFrom-Json
 foreach($d in $a.days){
  $n=$d.dayNumber
  for($i=0;$i -lt 3;$i++){
   $l=@('es','en','pt')[$i]
   $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
   $e=@($audit|?{$_.file -eq $file -and $_.day -eq "$n" -and $_.lang -eq $l})
   if($e.Count -ne 1 -or (Sha $d.prayer.$l) -ne $e[0].prayer_sha256 -or (Sha $d.editorialNote.$l) -ne $e[0].note_sha256){throw 'note/body identity'}
   $indices=if($file -eq '182.json'){@(2,8)}else{@(4,8,13)}
   if($file -eq '182.json'){
    if($p.Count -notin @(70,71) -or $p[8] -notlike ('*'+$anchors[$n-1][$i]+'*')){throw "proper anchor $file $l D$n"}
    $theme='Martirio y dignidad; '+$themes[$n-1];$ref='2263–2265; 2356; 2473; '+$refs[$n-1]
   }else{
    if($p.Count -ne 16 -or $p[4] -notmatch '(?i)lloviera|rain|chuva' -or $p[8] -notmatch '(?i)morir mil|die a thousand|morrer mil'){throw "Savio anchor $l D$n"}
    $theme='Fragilidad y frío; lenguaje devocional sobre la muerte; penitencia y salud';$ref='2269; 2280–2283; 2288; 2222–2223'
   }
   $result+=[pscustomobject][ordered]@{file=$file;id=$e[0].id;lang=$l;day=$n;paragraph_indices_zero_based=$indices -join ';';paragraph_sha256=(@($indices|%{Sha $p[$_]}) -join ';');note_sha256=$e[0].note_sha256;topic=$theme;catechism=$ref}
  }
 }
}
if($result.Count -ne 54 -or @($result|Group-Object file,lang,day|? Count -ne 1).Count){throw 'loci'}
$out=(($result|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$path="$dir/pastoral-loci.csv"
if($Write -and !(Test-Path $path)){[IO.File]::WriteAllText((Join-Path (Get-Location) $path),$out,$u)}
if((ReadText $path) -cne $out){throw 'loci mismatch'}
"54 note-to-passage correspondences $(Sha $out)"
