$ErrorActionPreference='Stop'
$repo=(Resolve-Path '../../repo').Path
$cand=(Resolve-Path '../worker10-210-213-202').Path
function Assert($condition,[string]$message){if(!$condition){throw $message}}
function Hash([string]$p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash.ToLowerInvariant()}
function HashText([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash([Text.Encoding]::UTF8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Same($a,$b){(ConvertTo-Json -InputObject $a -Compress -Depth 30) -ceq (ConvertTo-Json -InputObject $b -Compress -Depth 30)}
function CountLiteral([string]$s,[string]$x){[regex]::Matches($s,[regex]::Escape($x)).Count}
# Independent reading from Vilariño p349 and p351, modern paragraph labels expanded.
$rubric='Tres Padrenuestros y tres Avemarías, en reverencia de las tres insignias de la Pasión con que se mostró el divino Corazón a Santa Margarita de Alacoque.'
$closing=@('Antífona. Mi corazón sufre improperios y miserias; he estado esperando alguno que se contriste conmigo, y no hay ninguno; uno que me consuele, y no viene nadie.',"V. Aprended de mí, que soy manso y humilde de corazón.`nR. Y hallaréis paz para vuestras almas.",'Oración. Señor nuestro Jesucristo, que, por un beneficio singular de tu amor, te has dignado revelar a la Iglesia, tu esposa, las inefables riquezas de tu Corazón: concédenos propicio que nuestros corazones merezcan enriquecerse con las gracias celestiales que manan de esa dulcísima fuente. Señor que vives y reinas, Dios, por todos los siglos de los siglos. Amén.') -join "`n`n"
$kt=Get-Content -LiteralPath (Join-Path $repo 'app/src/main/java/com/example/ui/screens/NovenaNarration.kt') -Raw -Encoding UTF8
$pn=[regex]::Match($kt,'"(Padre nuestro, que estás en el cielo, santificado sea tu Nombre;[^"\r\n]+)"').Groups[1].Value
$am=[regex]::Match($kt,'"(Dios te salve, María, llena eres de gracia, el Señor es contigo\.[^"\r\n]+)"').Groups[1].Value
Assert ($pn -and $am) 'Local formulas not found'
$first=(@($rubric)+@($pn,$am,$pn,$am,$pn,$am)) -join "`n`n"
$marker='(mencione o pedido aqui…)';$oldHint=' (pede-se a graça).'
$rows=@();$hashes=@();$manifest=Import-Csv -LiteralPath (Join-Path $cand 'hashes.csv')
foreach($id in @('210','213')){
  $bp=if($id -eq '213'){(Resolve-Path './213-base-head.json').Path}else{Join-Path $repo "app/src/main/assets/novenas/$id.json"};$cp=Join-Path $cand "$id.json"
  $bh=Hash $bp;$ch=Hash $cp;$m=$manifest|Where-Object id -eq $id
  Assert ($bh -ceq $m.base_sha256 -and $ch -ceq $m.candidate_sha256) "Hash mismatch $id"
  $b=Get-Content -LiteralPath $bp -Raw -Encoding UTF8|ConvertFrom-Json;$c=Get-Content -LiteralPath $cp -Raw -Encoding UTF8|ConvertFrom-Json
  $lang=if($id -eq '210'){'es'}else{'pt'}
  Assert (($b.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9' -and ($c.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') "Day sequence $id"
  Assert (($b.PSObject.Properties.Name -join ',') -ceq ($c.PSObject.Properties.Name -join ',')) "Root shape $id"
  foreach($p in $b.PSObject.Properties){if($p.Name -ne 'days'){Assert (Same $p.Value $c.($p.Name)) "Root changed $id/$($p.Name)"}}
  for($i=0;$i -lt 9;$i++){
    $x=$b.days[$i];$y=$c.days[$i];$n=$i+1
    Assert (($x.PSObject.Properties.Name -join ',') -ceq ($y.PSObject.Properties.Name -join ',')) "Day shape $id/$n"
    foreach($p in $x.PSObject.Properties){$k=$p.Name;if($k -in @('prayer','meditation','editorialNote')){foreach($l in @('es','en','pt')){if($l -ne $lang){Assert (Same $x.$k.$l $y.$k.$l) "Other language changed $id/$n/$k/$l"}}}else{Assert (Same $p.Value $y.$k) "Metadata changed $id/$n/$k"}}
    foreach($l in @('es','en','pt')){Assert ($y.prayer.$l -ceq $y.meditation.$l) "Parity $id/$n/$l"}
    $base=$x.prayer.$lang;$actual=$y.prayer.$lang
    if($id -eq '210'){
      $anchor='¡Oh Padre Eterno!';$cross='En el nombre del Padre, y del Hijo, y del Espíritu Santo.'
      Assert ((CountLiteral $base $anchor) -eq 1 -and (CountLiteral $base $cross) -eq 2) "210 anchors $n"
      $expected=$base.Insert($base.LastIndexOf($cross,[StringComparison]::Ordinal),$closing+"`n`n")
      $expected=$expected.Insert($expected.IndexOf($anchor,[StringComparison]::Ordinal),$first+"`n`n")
      Assert ($actual -ceq $expected) "210 inserts differ $n"
      Assert ((CountLiteral $actual $pn) -eq 3 -and (CountLiteral $actual $am) -eq 3 -and (CountLiteral $actual $rubric) -eq 1 -and (CountLiteral $actual $closing) -eq 1) "210 count $n"
      $check='two exact insertions; 3 PN + 3 AM, Spanish closing';$loc=@('349','351','351–352','352','352','352–353','353','353','354')[$i];$source="Vilariño 1923 proper p$loc; common pp349–351"
    }else{
      Assert ((CountLiteral $base $oldHint) -eq 1 -and (CountLiteral $base $marker) -eq 1) "213 old anchors $n"
      $expected=$base.Replace("`n`n"+$marker,'').Replace($oldHint,"`n`n"+$marker)
      Assert ($actual -ceq $expected) "213 marker-only diff $n"
      $p=$actual.IndexOf($marker,[StringComparison]::Ordinal);$a=$actual.IndexOf('Três Ave-Marias.',[StringComparison]::Ordinal);$q=$actual.IndexOf('Bendigo e venero',[StringComparison]::Ordinal);$z=$actual.IndexOf('Amém. Ave-Maria.',[StringComparison]::Ordinal)
      Assert ($p -ge 0 -and $p -lt $a -and $a -lt $q -and $q -lt $z -and (CountLiteral $actual 'Três Ave-Marias.') -eq 1 -and (CountLiteral $actual 'Amém. Ave-Maria.') -eq 1 -and (CountLiteral $actual $marker) -eq 1) "213 rubric order $n"
      $check='marker-only change; 3+1 retained, 9 distinct propers';$source='Intercede PT and PocketTerço D'+$n
    }
    $rows+=[pscustomobject]@{id=$id;lang=$lang;day=$n;source=$source;check=$check;body_base_sha256=HashText $base;body_candidate_sha256=HashText $actual;other_languages_unchanged=$true;parity_all_languages=$true;note_changed=($x.editorialNote.$lang -cne $y.editorialNote.$lang)}
  }
  Assert (@($c.days|ForEach-Object {$_.prayer.$lang}|Sort-Object -Unique).Count -eq 9) "Distinct daily bodies $id"
  Assert ((Hash $bp) -ceq $bh -and (Hash $cp) -ceq $ch) "File changed $id"
  $hashes+=[pscustomobject]@{id=$id;base_sha256=$bh;candidate_sha256=$ch;verified=$true}
}
$rows|Export-Csv './day-review.csv' -NoTypeInformation -Encoding UTF8
$hashes|Export-Csv './hash-review.csv' -NoTypeInformation -Encoding UTF8
Write-Output 'PASS: 18 target days, exact expected changes, 54 prayer/meditation pairs, non-target languages and other metadata preserved, hashes unchanged.'
