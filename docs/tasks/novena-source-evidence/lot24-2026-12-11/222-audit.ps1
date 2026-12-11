$ErrorActionPreference='Stop'
$repo=(Resolve-Path '../../repo').Path
. ([scriptblock]::Create((Get-Content '../intercede-expanded-worker9/Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$path=Join-Path $repo 'app/src/main/assets/novenas/222.json'
$baseHash=Hash-File $path
Assert ($baseHash -ceq 'ff2aac98c61ee0e3f18b35fed7d192388f39d07276c2e3468ae85021c3952a84') 'Base changed'
$b=Get-Content $path -Raw -Encoding UTF8|ConvertFrom-Json
$c=Get-Content $path -Raw -Encoding UTF8|ConvertFrom-Json
$langs=@('es','en','pt');$keys=@('common','proper','mary','joseph','joys','child')
$headers=@{es=@('Oración para todos los días','Consideración del día','Oración a la Santísima Virgen','Oración a san José','Gozos','Oración al Niño Jesús');en=@('Prayer for all days','Meditation for the day','Prayer to the Blessed Virgin','Prayer to Saint Joseph','Songs of Joy','Prayer to the Child Jesus');pt=@('Oração para todos os dias','Consideração do dia','Oração à Santíssima Virgem','Oração a São José','Alegrias','Oração ao Menino Jesus')}
$rubrics=@{es=@('(Se reza tres veces el Gloria Patri).','(Nueve veces el Avemaría).','(Padrenuestro, Avemaría y Gloria).');en=@('(Say the Glory Be three times.)','(Say the Hail Mary nine times.)','(Say the Our Father, Hail Mary and Glory Be.)');pt=@('(Rezar três vezes o Glória ao Pai.)','(Rezar nove vezes a Ave-Maria.)','(Rezar um Pai-Nosso, uma Ave-Maria e um Glória ao Pai.)')}
$refrain=@{es="¡Ven a nuestras almas!`n¡Ven, no tardes tanto!";en="Come into our souls!`nCome, delay no longer!";pt="Vinde às nossas almas!`nVinde, não tardeis tanto!"}
function Same($a,$b){(ConvertTo-Json -InputObject $a -Depth 20 -Compress) -ceq (ConvertTo-Json -InputObject $b -Depth 20 -Compress)}
function Split-Sections([string]$s,[string]$lang){
 $h=$headers[$lang];$pos=@();foreach($x in $h){$m=[regex]::Matches($s,[regex]::Escape($x)+"`n`n");Assert ($m.Count -eq 1) "Heading $lang/$x";$pos+=$m[0].Index};Assert ($pos[0] -eq 0 -and (($pos|Sort-Object) -join ',') -ceq ($pos -join ',')) 'Section order';$r=@{}
 for($i=0;$i -lt 6;$i++){$a=$pos[$i]+$h[$i].Length+2;$z=if($i -eq 5){$s.Length}else{$pos[$i+1]};$r[$keys[$i]]=$s.Substring($a,$z-$a).Trim()};return $r
}
function Count-Literal([string]$s,[string]$x){[regex]::Matches($s,[regex]::Escape($x)).Count}
$edits=@(
 [pscustomobject]@{lang='en';days=1..9;section='joys';old="The prudence that makes`nThe truly wise!";new="The prudence that makes`nPeople truly wise!";reason='ES La prudencia que hace verdaderos sabios; restore the missing object of makes'},
 [pscustomobject]@{lang='en';days=@(5);section='proper';old='She could contemplate it at will, asleep or awake, until she knew it by heart.';new='She could contemplate it at will, whether he slept or was awake, until she knew it by heart.';reason='ES durante su sueño o despierto: clarify Jesus, not Mary, is asleep or awake'},
 [pscustomobject]@{lang='pt';days=@(5);section='proper';old='contemplá-lo à vontade, dormindo ou acordado, até sabê-lo de cor.';new='contemplá-lo à vontade, enquanto ele dormia ou estava acordado, até sabê-lo de cor.';reason='Same subject ambiguity as EN D5'},
 [pscustomobject]@{lang='en';days=@(7);section='proper';old='Is it strange that humiliation,';new='Is it not strange that humiliation,';reason='ES rhetorical question explicitly negative'},
 [pscustomobject]@{lang='en';days=@(8);section='proper';old='Each harsh voice, each door closing before them, was sweet music to his ears.';new='Each harsh voice, the sound of each door closing before them, was sweet music to his ears.';reason='ES el ruido de cada puerta: restore explicit auditory image'},
 [pscustomobject]@{lang='pt';days=@(8);section='proper';old='Cada voz áspera, cada porta que se fechava diante deles, era doce melodia para seus ouvidos.';new='Cada voz áspera, o ruído de cada porta que se fechava diante deles, era doce melodia para seus ouvidos.';reason='Same auditory image as EN D8'},
 [pscustomobject]@{lang='en';days=@(9);section='proper';old='Rejected and finding themselves without shelter,';new='Rejected by others and finding themselves without shelter,';reason='ES Desechados por los hombres: restore explicit agent without changing register'},
 [pscustomobject]@{lang='pt';days=@(9);section='proper';old='Rejeitados e sem abrigo,';new='Rejeitados pelos homens e sem abrigo,';reason='Same explicit agent as EN D9'}
)
$changeRows=@();foreach($e in $edits){foreach($n in $e.days){$d=$c.days[$n-1];$l=$e.lang;$raw=$d.prayer.$l;$sec=Split-Sections $raw $l;Assert ((Count-Literal $raw $e.old) -eq 1 -and (Count-Literal $sec[$e.section] $e.old) -eq 1) "Edit anchor $l/$n/$($e.section)";$d.prayer.$l=$raw.Replace($e.old,$e.new);$changeRows+=[pscustomobject]@{day=$n;lang=$l;section=$e.section;old_sha256=Hash-Text $e.old;new_sha256=Hash-Text $e.new;reason=$e.reason}}}
# Keep intentionally empty meditation; the daily consideration is already inside prayer.
$reference=@(Import-Csv ../digital-close-worker9/comparison.csv|Where-Object id -eq '222')
Assert ($reference.Count -eq 54 -and @($reference|Where-Object {$_.base_sha256 -cne $baseHash -or $_.comparison -ne 'exacto_normalizado'}).Count -eq 0) 'Prior ES source evidence not applicable'
$rows=@();$ritual=@();$commonHash=@{};$properSets=@{es=@();en=@();pt=@()}
Assert (($b.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') 'Day numbering'
foreach($d in $b.days){$n=$d.dayNumber;$t=$c.days[$n-1];foreach($p in $d.PSObject.Properties){if($p.Name -ne 'prayer'){Assert (Same $p.Value $t.($p.Name)) "Metadata $n/$($p.Name)"}}
 foreach($l in $langs){$raw=$d.prayer.$l;$after=$t.prayer.$l;$s=Split-Sections $raw $l;$z=Split-Sections $after $l
  Assert ($d.meditation.$l -ceq '' -and $t.meditation.$l -ceq '') "Meditation not empty $l/$n"
  $rev=$after;foreach($e in @($edits|Where-Object {$_.lang -eq $l -and $n -in $_.days})){Assert ((Count-Literal $rev $e.new) -eq 1) 'Reverse anchor';$rev=$rev.Replace($e.new,$e.old)};Assert ($rev -ceq $raw) "Reversal $l/$n"
  if($l -eq 'es'){Assert ($raw -ceq $after) "ES changed D$n"}
  for($i=0;$i -lt 3;$i++){$r=$rubrics[$l][$i];$k=@('common','mary','joseph')[$i];Assert ((Count-Literal $raw $r) -eq 1 -and $s[$k].EndsWith($r) -and $z[$k].EndsWith($r)) "Rubric $l/$n/$i"}
  $ps=@([regex]::Split($after,'\n\s*\n')|ForEach-Object Trim|Where-Object {$_});$hits=@();foreach($r in $rubrics[$l]){$idx=[array]::IndexOf($ps,$r);$hits+=$idx};$expectedHeaders=@($headers[$l][1],$headers[$l][3],$headers[$l][4]);if($l -ne 'es'){for($i=0;$i -lt 3;$i++){Assert ($hits[$i] -ge 0 -and $ps[$hits[$i]+1] -ceq $expectedHeaders[$i]) "Counter anchor $l/$n/$i"}}else{Assert (($hits -join ',') -ceq '-1,-1,-1') 'ES expected embedded'}
  $parts=@([regex]::Split($s['joys'],[regex]::Escape($refrain[$l])));$afterParts=@([regex]::Split($z['joys'],[regex]::Escape($refrain[$l])));Assert ($parts.Count -eq 14 -and $afterParts.Count -eq 14 -and !$parts[13].Trim() -and !$afterParts[13].Trim()) "Refrains $l/$n"
  $counts=@($parts[0..12]|ForEach-Object {@($_.Trim().Split("`n")|Where-Object {$_.Trim()}).Count});Assert (($counts -join ',') -ceq '2,8,8,8,8,8,8,8,8,8,8,8,2') "Stanza line lengths $l/$n"
  $ritual+=[pscustomobject]@{day=$n;lang=$l;gloria_after_common=3;aves_after_mary=9;cycle_after_joseph='PN/AM/G';refrains=13;stanzas=12;counter_anchor_positions=$hits -join ',';current_counter_supported=($l -ne 'es');meditation_empty=$true}
  foreach($k in $keys){$h=Hash-Text (Norm $s[$k]);$ch=Hash-Text (Norm $z[$k]);if($k -eq 'proper'){$properSets[$l]+=$h}else{$ck="$l/$k";if($n -eq 1){$commonHash[$ck]=$h}else{Assert ($commonHash[$ck] -ceq $h) "Common changed across days $ck/$n"}}
   $w=if($l -eq 'es'){$reference|Where-Object {$_.day -eq "$n" -and $_.segment -eq $k}}else{$null};if($w){Assert ($w.local_sha256 -ceq $h -and $w.source_sha256 -ceq $h) "ES historical hash $n/$k"}
   $rows+=[pscustomobject]@{day=$n;lang=$l;section=$k;base_norm_sha256=$h;candidate_norm_sha256=$ch;es_source_norm_sha256=if($w){$w.source_sha256}else{''};changed=($h -cne $ch);semantic_review=if($l -eq 'es'){'previous witness exact'}else{'manual comparison to corresponding ES block; no missing section'}}
  }
 }
}
foreach($l in $langs){Assert (@($properSets[$l]|Sort-Object -Unique).Count -eq 9) "Distinct considerations $l"}
Assert ($rows.Count -eq 162 -and $ritual.Count -eq 27 -and $changeRows.Count -eq 16) 'Evidence counts'
$out=Join-Path (Get-Location).Path '222.json';[IO.File]::WriteAllText($out,(ConvertTo-Json -InputObject $c -Depth 20 -Compress),[Text.UTF8Encoding]::new($false));$rt=Get-Content $out -Raw -Encoding UTF8|ConvertFrom-Json;Assert (Same $rt $c) 'Candidate roundtrip';Assert ((Hash-File $path) -ceq $baseHash) 'Repo changed'
$rows|Export-Csv './sections.csv' -Encoding UTF8 -NoTypeInformation;$ritual|Export-Csv './ritual.csv' -Encoding UTF8 -NoTypeInformation;$changeRows|Export-Csv './changes.csv' -Encoding UTF8 -NoTypeInformation
[pscustomobject]@{base_sha256=$baseHash;candidate_sha256=Hash-File $out;sections=$rows.Count;ritual_rows=$ritual.Count;edits=$changeRows.Count;es_source_exact=54;meditations_preserved_empty=27;status='staging-only'}|ConvertTo-Json|Set-Content './run.json' -Encoding UTF8
Get-Content './run.json'
