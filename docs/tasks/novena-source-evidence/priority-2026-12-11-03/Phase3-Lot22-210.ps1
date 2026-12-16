$ErrorActionPreference='Stop'
Invoke-Expression ((Get-Content ../audit-staging/Phase3-Lot08.ps1 -Encoding UTF8 -TotalCount 47) -join "`n")
$n='210';$path="$root/$n.json";$cp='../audit-staging/worker10-210-213-202/210.json'
Check ((Get-FileHash $path).Hash -ceq 'F0FABBBF62A1C3670949671731C9344919B04CC1FB1275499D9A2B27C45ED3A5') '210 base'
Check ((Get-FileHash $cp).Hash -ceq '82BF87C82737CC72C07237E3A26EDD195F85A991530652399DFAC1E7134D79D2') '210 candidate'
$a=(ReadText $path)|ConvertFrom-Json;$b=(ReadText $path)|ConvertFrom-Json;$c=(ReadText $cp)|ConvertFrom-Json
function Same($a,$b){(ConvertTo-Json -InputObject $a -Depth 40 -Compress) -ceq (ConvertTo-Json -InputObject $b -Depth 40 -Compress)}
function Paras($x){@($x -split '\n\s*\n')}
$url='https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up'
$enUrls=@('https://www.padrepio.org/pray/efficacious-novena/','https://www.sacredhc.ca/sacred-heart-novena')
$ref=Paras $c.days[0].prayer.es
Check ($a.days.Count -eq 9 -and $c.days.Count -eq 9) 'nine days'
for($i=0;$i -lt 9;$i++){
 $x=$a.days[$i];$y=$b.days[$i];$z=$c.days[$i];$p=Paras $x.prayer.es;$q=Paras $z.prayer.es
 Check ($x.dayNumber -eq $i+1 -and $z.dayNumber -eq $x.dayNumber) 'day'
 Check ($p.Count -eq 12 -and $q.Count -eq 22) "size $i"
 Check (Same $p ($q[0..6]+$q[14..16]+$q[20..21])) "reverse preservation $i"
 Check ((Same $q[7..13] $ref[7..13]) -and (Same $q[17..19] $ref[17..19])) "common inserts $i"
 Check ($z.prayer.es -ceq $z.meditation.es -and $x.prayer.es -ceq $x.meditation.es) "parity $i"
 Check ($q[15] -ceq '(menciona tu petición aquí…)') "intent $i"
 $y.prayer.es=$z.prayer.es;$y.meditation.es=$z.meditation.es
 $note=$z.editorialNote.es
 if($i -gt 0){$note=$note.Replace(" (facsímil: $url)",'')}
 if(!$y.PSObject.Properties['editorialNote']){$y|Add-Member -NotePropertyName editorialNote -NotePropertyValue ([pscustomobject]@{es='';en='';pt=''})}
 Check ([string]::IsNullOrWhiteSpace($x.editorialNote.es) -and [string]::IsNullOrWhiteSpace($x.editorialNote.en)) 'prior notes absent'
 $y.editorialNote.es=$note
 $y.editorialNote.en='This repeated form of the Efficacious Novena is attested by the National Centre for Padre Pio and Sacred Heart Parish, Strathmore. The three Gospel petitions each retain their own intention, traditional prayer cycle and invocation, followed by the common prayer, Hail Holy Queen and invocation to St Joseph. Padre Pio is a witness to its use, not an established author of this wording. Other editions add invocations or an optional litany; those are not imported here. Author, exact translation and reuse rights remain unverified. Petitions are subject to the will of God, not a guarantee of the requested result.'
 if($i -eq 0){$y.editorialNote.en+=' Witnesses: '+($enUrls -join ' ; ')}
 foreach($l in 'en','pt'){Check ($x.prayer.$l -ceq $y.prayer.$l -and $x.meditation.$l -ceq $y.meditation.$l) "protected body $l $i"}
 if($i -eq 0){
   $before='A forma já presente em espanhol pertence a esta família, mas ES e EN permanecem inalterados.'
   Check ($y.editorialNote.pt.Contains($before)) 'outdated PT cross-language note'
   $y.editorialNote.pt=$y.editorialNote.pt.Replace($before,'A forma em espanhol pertence a esta família e recebeu uma restituição parcial dos blocos comuns; a forma inglesa mantém a sua edição distinta.')
 }else{Check ($x.editorialNote.pt -ceq $y.editorialNote.pt) "protected PT note $i"}
 foreach($f in $x.PSObject.Properties){if($f.Name -notin @('prayer','meditation','editorialNote')){Check (Same $f.Value $y.($f.Name)) "metadata $i $($f.Name)"}}
}
$key=($matrix|Where-Object archivo -eq '210.json'|Select-Object -First 1).id
$pf=@(Get-ChildItem "$root/provenance/p*.json"|Where-Object {(ReadText $_.FullName).Contains('"id": "'+$key+'"')})
Check ($pf.Count -eq 1) '210 provenance'
$src=UpdateSources $pf[0].Name $key (@($url,'https://edicionescatolicas.org/devocionario/novena-al-sagrado-corazon/')+$enUrls)
Prepare '210' $b @{es='omision_restaurada_local_pendiente_revision';en='variante_documentada_pendiente_cotejo_integral'} $src @{es='9/9: restitucion parcial Vilariño 1923 pp349-354; dos bloques corroborados por segundo lector visual, margen p353 recortado; no edicion literal. Derechos territoriales, ratificacion y pruebas pendientes.';en='Forma diaria de tres peticiones atestiguada por National Centre for Padre Pio y parroquia Sacred Heart; cuerpo intacto y tres intenciones legitimas. Autor/edicion exacta y derechos pendientes.'}
Check ($matrix.Count -eq 792) 'matrix'
foreach($p in $provs.Keys){$null=$provs[$p]|ConvertFrom-Json}
if($env:NOVENA_LOT22_210_APPLY -ne 'YES'){Write-Host 'Dry run OK';exit 0}
foreach($p in $prepared.Keys){WriteText $p $prepared[$p]}
foreach($p in $provs.Keys){WriteText $p $provs[$p]}
WriteText $hp $state.hashes
WriteText $mp (($matrix|ConvertTo-Csv -NoTypeInformation)-join $nl)
Write-Host '210 applied; do not rerun.'
