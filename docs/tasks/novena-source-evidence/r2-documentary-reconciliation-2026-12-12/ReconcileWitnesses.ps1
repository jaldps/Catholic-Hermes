param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/r2-documentary-reconciliation-2026-12-12'
$ev='docs/tasks/novena-source-evidence'
$base='9e235bdc453480dcb474db6827caacd25f64a0da'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function NormHash([string]$s,[bool]$nfc){if($nfc){$s=$s.Normalize([Text.NormalizationForm]::FormC)};Sha (([regex]::Replace($s,'\s+',' ')).Trim())}
function Blob($rev,$p){$v=@(git show "$($rev):$p");Assert ($LASTEXITCODE -eq 0) "git blob $rev $p";$v -join $nl}
function Asset($rev,$id){(Blob $rev "app/src/main/assets/novenas/$id.json")|ConvertFrom-Json}
function Once($s,$a,$b){Assert ([regex]::Matches($s,[regex]::Escape($a)).Count -eq 1) "nonunique anchor $a";$s.Replace($a,$b)}
Assert (!($Apply -and $Verify)) 'choose one mode'
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD
Assert ($LASTEXITCODE -eq 0) 'base ancestry'
if($Apply){Assert ((git rev-parse HEAD) -eq $base -and @(git diff --cached --name-only).Count -eq 0) 'base/staging'}
$fixed=@{
 'verify-prior.txt'='e31a2e6181ef396ba7cdc8526b044b291d7e22ff59438abd44b4f20687fb4e49'
 'worker6-003-096-132-Compare.ps1'='daa896c5708b0f34bf93953f1d353b54e5054c90c2208df53213e81103dee139'
 'worker6-003-096-132.csv'='fec122eb97a4e54eb305a1309d1b2bdd55c529c39984d3a02cc3f1b7d80fa29f'
 'worker6-037-047-054-154-Compare.ps1'='4a8e93520e5f346cf851b0ddfde4ce314e06807d46a312cd85cb41830fbae06d'
 'worker6-037-047-054-154.csv'='82f46276ab606e1b4724827a17c0137749feef0c1bc2512ae482aee6a0305b67'
 '213-live-observation.txt'='026401f1ace95a18a992389c07d7bc2503983893dc45d32a8ff8df5a66f6fc04'
}
foreach($p in $fixed.Keys){Assert ((Hash "$dir/$p") -eq $fixed[$p]) "archived input $p"}
$m0=Blob $base $matrix
if((Sha $m0) -ne '756afd575d07f8927f836082d0795729cce9678b8a86eeaabcf5fba2f96e8969'){$m0+=$nl}
Assert ((Sha $m0) -eq '756afd575d07f8927f836082d0795729cce9678b8a86eeaabcf5fba2f96e8969') 'matrix base bytes'
$rows=@($m0|ConvertFrom-Csv);$m2=$m0
$input=@()
foreach($p in 'worker6-003-096-132.csv','worker6-037-047-054-154.csv'){
 foreach($r in (Import-Csv "$dir/$p" -Encoding UTF8)){
  Assert ($r.Equal -eq 'True' -and $r.LocalNormalizedSHA -eq $r.WitnessNormalizedSHA) "original record $($r.ID)"
  $input += [pscustomobject]@{id=$r.ID;lang=$r.Language;day=[int]$r.Day;url=$r.URL;source_hash=$r.WitnessNormalizedSHA.ToLowerInvariant();record="$dir/$p";nfc=$false;pre='3e5fcf88^';post='3e5fcf88';code=if($r.ID -in @('037','047','154')){'D05/D17'}else{'D05'}}
 }
}
$src='intercede-2026-12-11-02/all-days.csv'
foreach($r in (Import-Csv "$ev/$src" -Encoding UTF8|Where-Object {($_.id -eq '060' -or ($_.id -eq '192' -and $_.lang -eq 'es') -or ($_.id -eq '199' -and $_.lang -eq 'en')) -and $_.result -eq 'exacto_normalizado'})){
 Assert ($r.local_norm_sha256 -eq $r.source_norm_sha256) 'D16 original equality'
 $rev=if($r.id -eq '060'){'381d128a'}else{'9b4de326'}
 $input += [pscustomobject]@{id=$r.id;lang=$r.lang;day=[int]$r.day;url=$r.url;source_hash=$r.source_norm_sha256;record="$ev/$src";nfc=$true;pre="$rev^";post=$rev;code='D16'}
}
foreach($i in 1..9){
 $input += [pscustomobject]@{id='213';lang='en';day=$i;url='https://catholicnovenaapp.com/novenas/immaculate-heart-of-mary-novena/';source_hash='eec13f4b78bc64d7f25f3ee2d07aa695e5259989203bf4cedb6f9f518ae83b84';record="$dir/213-live-observation.txt";nfc=$true;pre='fcdac0f9^';post='fcdac0f9';code='D05'}
}
Assert ($input.Count -eq 162 -and @($input|Group-Object id,lang,day|Where-Object Count -ne 1).Count -eq 0) 'input coverage'
$labels=@{es=@('Padre nuestro.','Dios te salve, María.','Gloria al Padre.');en=@('Our Father','Hail Mary','Glory Be');pt=@('Pai-Nosso.','Ave-Maria.','Glória ao Pai.')}
$forms=@{
 es=@('Padre nuestro, que estás en el cielo, santificado sea tu Nombre; venga a nosotros tu Reino; hágase tu voluntad en la tierra como en el cielo. Danos hoy nuestro pan de cada día; perdona nuestras ofensas, como también nosotros perdonamos a los que nos ofenden; no nos dejes caer en la tentación, y líbranos del mal. Amén.','Dios te salve, María, llena eres de gracia; el Señor es contigo. Bendita tú eres entre todas las mujeres, y bendito es el fruto de tu vientre, Jesús. Santa María, Madre de Dios, ruega por nosotros, pecadores, ahora y en la hora de nuestra muerte. Amén.','Gloria al Padre, y al Hijo, y al Espíritu Santo. Como era en el principio, ahora y siempre, por los siglos de los siglos. Amén.')
 en=@('Our Father, who art in heaven, hallowed be thy name; thy kingdom come; thy will be done on earth as it is in heaven. Give us this day our daily bread; and forgive us our trespasses, as we forgive those who trespass against us; and lead us not into temptation, but deliver us from evil. Amen.','Hail Mary, full of grace, the Lord is with thee. Blessed art thou among women, and blessed is the fruit of thy womb, Jesus. Holy Mary, Mother of God, pray for us sinners, now and at the hour of our death. Amen.','Glory be to the Father, and to the Son, and to the Holy Spirit. As it was in the beginning, is now, and ever shall be, world without end. Amen.')
 pt=@('Pai nosso, que estais nos céus, santificado seja o vosso nome; venha a nós o vosso reino; seja feita a vossa vontade assim na terra como no céu. O pão nosso de cada dia nos dai hoje; perdoai-nos as nossas ofensas assim como nós perdoamos a quem nos tem ofendido; e não nos deixeis cair em tentação, mas livrai-nos do mal. Amém.','Ave Maria, cheia de graça, o Senhor é convosco. Bendita sois vós entre as mulheres, e bendito é o fruto do vosso ventre, Jesus. Santa Maria, Mãe de Deus, rogai por nós, pecadores, agora e na hora de nossa morte. Amém.','Glória ao Pai, ao Filho e ao Espírito Santo. Como era no princípio, agora e sempre, pelos séculos dos séculos. Amém.')
}
$brendan=@(Import-Csv "$ev/lot45-2026-12-11/body-evidence-060.csv" -Encoding UTF8)
$edits=ReadText "$ev/lot63-2026-12-12/edits.json"|ConvertFrom-Json
$evidence=@()
foreach($g in ($input|Group-Object id,lang)){
 $r=$g.Group[0];$id=$r.id;$l=$r.lang;$p="app/src/main/assets/novenas/$id.json"
 Assert ($g.Count -eq 9 -and (($g.Group|Sort-Object day|ForEach-Object day)-join ',') -eq '1,2,3,4,5,6,7,8,9') "nine days $id/$l"
 $old=Asset $r.pre $id;$post=Asset $r.post $id;$current=ReadText $p|ConvertFrom-Json
 $mx=@($rows|Where-Object {$_.archivo -eq "$id.json" -and $_.idioma -eq $l})
 Assert ($mx.Count -eq 1 -and (Hash $p) -eq $mx[0].sha256_candidato) "current asset hash $id"
 foreach($d in ($g.Group|Sort-Object day)){
  $i=$d.day-1;$o=$old.days[$i].prayer.$l;$c=$current.days[$i].prayer.$l;$z=$post.days[$i].prayer.$l
  Assert ($current.days[$i].dayNumber -eq $d.day -and $old.days[$i].dayNumber -eq $d.day -and $post.days[$i].dayNumber -eq $d.day) 'day identity'
  Assert ((NormHash $o $d.nfc) -eq $d.source_hash) "historical witness $id/$l/$($d.day)"
  Assert ($c -ceq $z) "post unchanged $id/$l/$($d.day)"
  $rev=$c;$change='ninguno'
  if($id -eq '060'){
   $b=@($brendan|Where-Object {$_.lang -eq $l -and [int]$_.day -eq $d.day})
   Assert ($b.Count -eq 1 -and (Sha $c) -eq $b[0].body_sha256 -and (Sha $o) -eq $b[0].old_body_sha256) 'Brendan evidence'
   $parts=@($c -split '\n\n')
   Assert ($parts.Count -eq 16 -and $current.days[$i].editorialNote.$l.Contains($b[0].attribution)) 'Brendan note/shape'
   $rev=(@($parts[0..9])+@($b[0].attribution)+@($parts[10..15])) -join ($nl+$nl)
   $change='atribucion literal en nota separada (lote 45)'
  }elseif($id -in @('192','199')){
   $ee=@($edits|Where-Object {$_.file -eq $id -and $_.lang -eq $l -and $d.day -in $_.days})
   foreach($e in $ee){$rev=Once $rev $e.to $e.from}
   if($ee.Count){$change="correccion gramatical/ortografica ($($ee.Count) loci; lote 63)"}
  }elseif($id -eq '037' -and $d.day -eq 4){
   $rev=Once $rev 'in our needs' 'in in our needs'
   $change='errata duplicada in in corregida'
  }elseif($id -in @('096','132','047','054','154','213')){
   $rev=Once $rev ($forms[$l] -join ($nl+$nl)) ($labels[$l] -join ($nl+$nl))
   $change='desarrollo literal de las tres formulas comunes atestiguadas'
  }
  Assert ($rev -ceq $o) "exact reversal $id/$l/$($d.day)"
  if($current.days[$i].meditation.$l -ne $c){throw "meditation parity $id/$l"}
  $evidence += [pscustomobject][ordered]@{archivo="$id.json";idioma=$l;jornada=$d.day;codigo=$d.code;testigo=$d.url;registro=$d.record;normalizacion=if($d.nfc){'NFC y espacios'}else{'espacios (registro original)'};revision_anterior=$d.pre;revision_cambio=$d.post;testigo_sha256=$d.source_hash;anterior_norm_sha256=NormHash $o $d.nfc;actual_norm_sha256=NormHash $c $d.nfc;actual_raw_sha256=Sha $c;actual_exacto=((NormHash $c $d.nfc) -eq $d.source_hash);reversion_raw_exacta=$true;diferencia=$change}
 }
}
Assert (@($evidence|Where-Object actual_exacto).Count -eq 33) 'current exact count'
Assert (@($evidence|Where-Object {!$_.actual_exacto}).Count -eq 129) 'documented differences'
$summary=@()
foreach($g in ($evidence|Group-Object archivo,idioma)){
 $x=$g.Group[0];$r=@($rows|Where-Object {$_.archivo -eq $x.archivo -and $_.idioma -eq $x.idioma})[0]
 Assert ($r.estado_trabajo -eq 'cotejo_exacto_testigo_moderno_pendiente_derechos') 'old classification'
 $copy=($r|ConvertTo-Json -Compress)|ConvertFrom-Json
 $n=@($g.Group|Where-Object actual_exacto).Count
 $changes=(@($g.Group|Where-Object {!$_.actual_exacto}|Select-Object -ExpandProperty diferencia -Unique)-join '; ')
 if($n -lt 9){$copy.estado_trabajo='cotejo_testigo_moderno_diferencias_locales_documentadas_pendiente_derechos'}
 $copy.accion_siguiente+=" | Recotejo R2: $n/9 actuales exactos; 9/9 anteriores coinciden con hash de testigo, reversion exacta de diferencias autorizadas ($($g.Count-$n)/9)."
 if($changes){$copy.accion_siguiente+=" $changes."}
 $copy.accion_siguiente+=" Evidencia diaria: $dir/day-reconciliation.csv. No implica edicion original, derechos ni critica integral."
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 Assert $hit.Success 'matrix row'
 $m2=Once $m2 $hit.Value (@($copy|ConvertTo-Csv -NoTypeInformation)[1])
 $summary += [pscustomobject][ordered]@{archivo=$r.archivo;idioma=$r.idioma;codigo=$x.codigo;dias=9;exactos_actuales=$n;exactos_anteriores=9;diferencias_reversibles=9-$n;estado_anterior=$r.estado_trabajo;estado_actual=$copy.estado_trabajo}
}
Assert ($summary.Count -eq 18) '18 pairs'
$final=@($m2|ConvertFrom-Csv)
Assert ($final.Count -eq 792 -and @($final|Group-Object archivo,idioma|Where-Object Count -ne 1).Count -eq 0) 'matrix scope'
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){
 if($rows[$i].$k -cne $final[$i].$k){Assert ($k -in @('estado_trabajo','accion_siguiente') -and @($summary|Where-Object {$_.archivo -eq $rows[$i].archivo -and $_.idioma -eq $rows[$i].idioma}).Count -eq 1) "unrelated matrix change $i $k"}
}}
$w=@{};$w[$matrix]=$m2;$w["$dir/day-reconciliation.csv"]=(($evidence|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;$w["$dir/pair-summary.csv"]=(($summary|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
Assert ((Sha $w[$matrix]) -eq '171afb3ed5b712c2fe56e55f4d1684fa23c0ec669f2215c330c2b82258eaaab2') 'expected matrix transition'
Assert ((Sha $w["$dir/day-reconciliation.csv"]) -eq 'bc57ffb02fd6b23b2826975d91f3dafcf4a4433189225c3880a7db610c9a05ad') 'expected daily register'
Assert ((Sha $w["$dir/pair-summary.csv"]) -eq 'b36a82049e3537224b48a75924ac9eb9df44628b2402ec70c4415d30a8e50683') 'expected pair summary'
if($Apply){Assert ((ReadText $matrix) -ceq $m0) 'dirty matrix';foreach($p in $w.Keys){if($p -ne $matrix){Assert (!(Test-Path $p)) "existing evidence $p"}};foreach($p in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$w[$p],$u)}}
if($Verify){foreach($p in $w.Keys){Assert ((ReadText $p) -ceq $w[$p]) "output mismatch $p"}}
foreach($p in ($w.Keys|Sort-Object)){"$p $(Sha $w[$p])"}
'162 day-language comparisons, 33 current exact, 129 exact reversals, 18 pairs; no content or permission changes.'
