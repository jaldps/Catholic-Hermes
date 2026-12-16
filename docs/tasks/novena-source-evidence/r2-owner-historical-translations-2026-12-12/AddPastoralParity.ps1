param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/r2-owner-historical-translations-2026-12-12'
$root='app/src/main/assets/novenas';$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fixture='app/src/test/resources/novena-body-hashes.json'
function Assert($v,$m){if(!$v){throw $m}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
$notes=@{
'132'=@{
'2'=@('La mansedumbre y la paciencia cristianas no exigen silenciar abusos ni soportar violencia sin buscar protección y ayuda.','Christian meekness and patience do not require concealing abuse or enduring violence without seeking protection and help.')
'3'=@('La asociación histórica entre vicios y enfermedades corporales no permite concluir que la persona enferma sea culpable de su enfermedad.','The historical association between vices and bodily illnesses does not imply that a sick person is to blame for their illness.')
'4'=@('El martirio es testimonio de fidelidad a Cristo, no búsqueda voluntaria del peligro.','Martyrdom witnesses to fidelity to Christ; it is not a deliberate pursuit of danger.')
'6'=@('Los relatos de curaciones pertenecen a la tradición hagiográfica. Dios es quien sana; los santos interceden. No se promete una curación automática (CEC 956, 1508).','Healing accounts belong to hagiographic tradition. God heals; the saints intercede. No automatic healing is promised (CCC 956, 1508).')
'7'=@('La mortificación cristiana se vive mediante la oración, la caridad y la renuncia prudente; no exige lesionar el cuerpo ni poner en riesgo la salud (CEC 1434, 2288).','Christian mortification is practiced through prayer, charity and prudent self-denial; it does not require bodily injury or endangering health (CCC 1434, 2288).')
'8'=@('La resignación en la persecución no obliga a aceptar abusos, exponerse a violencia ni dejar de buscar protección.','Resignation under persecution does not oblige anyone to accept abuse, expose themselves to violence or refrain from seeking protection.')
}
'210'=@{
'3'=@('El impreso termina esta oración particular con puntos suspensivos, remitiendo al final conocido de los otros días; se conserva esta forma abreviada.','The print ends this daily prayer with an ellipsis referring to the familiar ending on the other days; this abbreviated form is preserved.')
'7'=@('Las palabras atribuidas al Padre eterno en esta oración histórica no son una cita bíblica y no se ha identificado su fuente documental. No garantizan obtener lo pedido. La súplica está subordinada a la mayor gloria de Dios y al bien del alma; la revelación privada no obliga a la fe (CEC 67).','The words attributed to the Eternal Father in this historical prayer are not a biblical quotation, and their documentary source has not been identified. They do not guarantee the requested outcome. Petition is subject to the greater glory of God and the good of the soul; private revelation does not bind the faith (CCC 67).')
}}
$rows=@(Import-Csv "$dir/translation-integration.csv" -Encoding UTF8);$m=@(Import-Csv $matrix -Encoding UTF8);$f=ReadText $fixture;$out=@{};$log=@()
foreach($n in '132','210'){
$p="$root/$n.json";$raw=ReadText $p;$before=Sha $raw;$b=$raw|ConvertFrom-Json
$e=@($rows|? file -eq "$n.json");Assert ($e.Count -eq 3 -and @($e|? after -ne $before).Count -eq 0) "base hash $n"
foreach($k in ($notes[$n].Keys|Sort-Object)){
$d=$b.days[[int]$k-1];foreach($l in 'es','en'){$i=if($l -eq 'es'){0}else{1};$d.editorialNote.$l+=' '+$notes[$n][$k][$i];$log+=[pscustomobject]@{file="$n.json";day=$k;lang=$l;addition=$notes[$n][$k][$i]}}
}
$new=(ConvertTo-Json -InputObject $b -Depth 60 -Compress)+$nl;$after=Sha $new
Assert (([regex]::Matches($f,[regex]::Escape($before))).Count -eq 1) "fixture $n"
$f=$f.Replace($before,$after)
foreach($r in ($m|? archivo -eq "$n.json")){Assert ($r.sha256_candidato -eq $before) "matrix $n";$r.sha256_candidato=$after}
foreach($r in $e){$r.after=$after}
$out[$p]=$new
}
$out[$fixture]=$f;$out[$matrix]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$out["$dir/translation-integration.csv"]=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$out["$dir/pastoral-additions.csv"]=(($log|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}}
"PASS Apply=$Apply; $($log.Count) localized additions; prayer bodies unchanged"
