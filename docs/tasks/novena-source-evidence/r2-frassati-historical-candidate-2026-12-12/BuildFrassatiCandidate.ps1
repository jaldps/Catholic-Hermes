$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$d='docs/tasks/novena-source-evidence/r2-frassati-historical-candidate-2026-12-12'
$p='app/src/main/assets/novenas/127.json'
if((Get-FileHash $p).Hash.ToLowerInvariant() -ne 'ad68e59d9704bd30b68b570f527d4752534a0b1b0d3939b9426c33aa900bf8d8'){throw '127 base'}
$s=Get-Content -Raw -Encoding UTF8 "$d/source-and-reflections.json"|ConvertFrom-Json
$b=Get-Content -Raw -Encoding UTF8 $p|ConvertFrom-Json
$g=Get-Content -Raw -Encoding UTF8 app/src/main/assets/novenas/238.json|ConvertFrom-Json
if((Get-FileHash app/src/main/assets/novenas/238.json).Hash.ToLowerInvariant() -ne '8796f8ae1a58d19a02582e8af919db3b6f30f79f5b8de79731253630d00b2055'){throw '238 formula base'}
$r=@{es='En agradecimiento a la Santísima Trinidad por las gracias concedidas a san Pier Giorgio, reza tres padrenuestros, tres avemarías y tres glorias.';en='In thanksgiving to the Most Holy Trinity for the graces granted to Saint Pier Giorgio, pray three Our Fathers, three Hail Marys and three Glory Bes.';pt='Em ação de graças à Santíssima Trindade pelas graças concedidas a são Pier Giorgio, reza três pais-nossos, três ave-marias e três glórias.'}
$t=@{es='Presenta ahora tu intención a Dios.';en='Now present your intention to God.';pt='Apresenta agora a tua intenção a Deus.'}
$n=@{es='Formulario editorial propio de Catholic1: método general de José Mach (1897, pp. 183–185), oración al santo patrono de The Family Prayer-Book (1839, pp. 157–158), reflexiones originales sobre las bienaventuranzas. Las tres series alternadas son disposición local. No es una novena histórica dedicada a Frassati ni reproduce el texto moderno de Deeter. La intercesión no garantiza un resultado concreto.';en='Original Catholic1 editorial form: general method of José Mach (1897, pp. 183–185), patron-saint prayer from The Family Prayer-Book (1839, pp. 157–158), original reflections on the Beatitudes. The three alternating sets are a local arrangement. This is not a historical novena specifically dedicated to Frassati and does not reproduce the modern text by Deeter. Intercession does not guarantee a particular outcome.';pt='Formulário editorial próprio de Catholic1: método geral de José Mach (1897, pp. 183–185), oração ao santo padroeiro de The Family Prayer-Book (1839, pp. 157–158), reflexões originais sobre as bem-aventuranças. As três séries alternadas são disposição local. Não é uma novena histórica dedicada a Frassati nem reproduz o texto moderno de Deeter. A intercessão não garante um resultado concreto.'}
$nl=[string][char]10
if($b.days.Count -ne 9 -or $s.days.Count -ne 9){throw 'days'}
foreach($i in 0..8){$x=$b.days[$i];if($x.dayNumber -ne ($i+1)){throw 'day identity'}
$x.scripture=$s.days[$i].ref
$x|Add-Member -NotePropertyName editorialNote -NotePropertyValue ([pscustomobject]@{es="";en="";pt=""}) -Force
$x|Add-Member -NotePropertyName intentionGuidance -NotePropertyValue ([pscustomobject]@{es="";en="";pt=""}) -Force
$x|Add-Member -NotePropertyName editorialSourceUrl -NotePropertyValue $s.source.prayerUrl -Force
foreach($l in 'es','en','pt'){
$f=@($g.days[0].prayer.$l -split '\n\n')[7..9]
$parts=@($s.days[$i].$l,$r[$l])+@($f+$f+$f)+@($s.common.$l,$t[$l])
if($parts.Count -ne 13 -or @($parts|?{[string]::IsNullOrWhiteSpace($_)}).Count){throw 'parts'}
$x.prayer.$l=$parts -join ($nl+$nl)
$x.meditation.$l=$x.prayer.$l
$x.editorialNote.$l=$n[$l]
$x.intentionGuidance.$l=''
}}
foreach($l in 'es','en','pt'){if(@($b.days|%{$_.prayer.$l}|Sort-Object -Unique).Count -ne 9){throw 'distinct'}}
[IO.File]::WriteAllText((Join-Path (Get-Location) "$d/127-candidate.json"),($b|ConvertTo-Json -Depth 40 -Compress)+$nl,$u)
Get-FileHash "$d/127-candidate.json"