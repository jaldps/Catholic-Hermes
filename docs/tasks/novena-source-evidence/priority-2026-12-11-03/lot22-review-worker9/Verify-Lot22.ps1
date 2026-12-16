$ErrorActionPreference='Stop'
$repo=(Resolve-Path '../../repo').Path
. ([scriptblock]::Create((Get-Content '../intercede-expanded-worker9/Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$formulas=Extract-Formulas
function Eq($a,$b){(ConvertTo-Json -InputObject $a -Compress -Depth 30) -ceq (ConvertTo-Json -InputObject $b -Compress -Depth 30)}
function Count([string]$text,[string]$literal){[regex]::Matches($text,[regex]::Escape($literal)).Count}
function Paragraphs([string]$s){@([regex]::Split($s,'\n\s*\n')|ForEach-Object Trim|Where-Object {$_})}
function ExactGroup($p,[int]$anchor,[string[]]$expected){Assert (($p[($anchor+1)..($anchor+$expected.Count)] -join "`n`n") -ceq ($expected -join "`n`n")) 'Exact written group'; Assert ($p[$anchor+$expected.Count+1] -notin $expected) 'extra adjacent formula'}
$targetBody=@('015/en','074/es','074/pt','210/es','213/en','213/pt');$targetNote=@('015/en','055/en','055/pt','074/es','074/pt','195/en','210/es','210/en','210/pt','213/en','213/pt')
$prior210=Get-Content ../worker10-210-213-202/210.json -Raw -Encoding UTF8|ConvertFrom-Json
$rows=@();$hashes=@();$notes=@()
foreach($id in @('015','055','074','195','210','213')){
 $basePath=Join-Path (Get-Location).Path "base-$id.json";$currentPath=Join-Path $repo "app/src/main/assets/novenas/$id.json";$bh=Hash-File $basePath;$ch=Hash-File $currentPath
 $b=Get-Content $basePath -Raw -Encoding UTF8|ConvertFrom-Json;$c=Get-Content $currentPath -Raw -Encoding UTF8|ConvertFrom-Json
 Assert (($b.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9' -and ($c.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') "Numbering $id"
 Assert (($b.PSObject.Properties.Name -join ',') -ceq ($c.PSObject.Properties.Name -join ',')) "Root shape $id"
 for($i=0;$i -lt 9;$i++){
  $x=$b.days[$i];$y=$c.days[$i];$n=$i+1
  Assert (($x.PSObject.Properties.Name -join ',') -ceq ($y.PSObject.Properties.Name -join ',')) "Day shape $id/$n"
  foreach($prop in $x.PSObject.Properties){if($prop.Name -notin @('prayer','meditation','editorialNote')){Assert (Eq $prop.Value $y.($prop.Name)) "Unexpected field change $id/$n/$($prop.Name)"}}
  foreach($lang in 'es','en','pt'){
   $key="$id/$lang";$old=$x.prayer.$lang;$raw=$y.prayer.$lang;$p=Paragraphs $raw;$rev=$raw;$groups='unchanged';$cycle=$formulas[$lang];$join=$cycle -join "`n`n"
   Assert ($raw -ceq $y.meditation.$lang) "Parity $key/$n"
   if($key -in $targetBody){
    switch($key){
     '015/en' {Assert ($p.Count -eq 16 -and $p[7] -ceq '(mention request here…)' -and $p[13] -ceq 'Our Lady of Mount Carmel, pray for us!') "015 anchors $n";ExactGroup $p 9 $cycle;$orig=(Paragraphs $old)[10];Assert ((Count $raw $join) -eq 1) '015 cycle uniqueness';$rev=$raw.Replace($join,$orig);$groups='10–12'}
     '074/es' {Assert ($p.Count -eq 13 -and $p[4] -ceq '(menciona tu petición aquí…)' -and $p[5] -ceq 'Oración Final' -and $p[7] -ceq 'Padre mío San Francisco, ruega y bendice a tus hijos y devotos. Amén.') '074 ES anchors';ExactGroup $p 7 $cycle;$rev=$raw.Replace($join,'Padrenuestro, Avemaría y Gloria');$groups='8–10'}
     '074/pt' {Assert ($p.Count -eq 39 -and $p[2].StartsWith('Absorvei, Senhor,') -and $p[17] -ceq 'Bênção de São Francisco' -and $p[27] -ceq '(mencione o pedido aqui…)') '074 PT anchors';$nine=@(foreach($f in $cycle){$f;$f;$f});ExactGroup $p 27 $nine;$rev=$raw.Replace(($nine -join "`n`n"),'Rezar 3 Pai-Nossos, 3 Ave-Marias, 3 Glórias ao Pai.').Replace('Absorvei, Senhor','Absolvei, Senhor').Replace('desafeiçoai-me','desfeiçoai-me');$groups='28–36 (3 PN,3 AM,3 Gloria)'}
     '210/es' {Assert ($raw -ceq $prior210.days[$i].prayer.es) "210 differs from independently verified candidate $n";Assert ($p.Count -eq 22 -and $p[15] -ceq '(menciona tu petición aquí…)' -and $p[14].StartsWith('¡Oh Padre Eterno!') -and $p[17].StartsWith('Antífona.')) '210 anchors';$six=@($p[8],$p[9],$p[8],$p[9],$p[8],$p[9]);ExactGroup $p 7 $six;Assert ((Count $raw $p[8]) -eq 3 -and (Count $raw $p[9]) -eq 3) '210 formula count';$rev=$raw.Replace(($p[7..13] -join "`n`n")+"`n`n",'').Replace(($p[17..19] -join "`n`n")+"`n`n",'');$groups='8–13 (3 pairs),17–19 closing'}
     '213/en' {Assert ($p.Count -eq 12 -and $p[4] -ceq '(mention request here…)' -and $p[6].StartsWith('Help all of us, Holy Mother,')) '213 EN anchors';ExactGroup $p 6 $cycle;$rev=$raw.Replace($join,"Our Father`n`nHail Mary`n`nGlory Be");$groups='7–9'}
     '213/pt' {Assert ($p.Count -eq 17 -and $p[3] -ceq '(mencione o pedido aqui…)' -and $p[6].StartsWith('Abri as vossas mãos generosas,') -and $p[10].EndsWith(' Amém.') -and $p[12].StartsWith('Oh! Imaculado Coração de Maria,')) "213 PT anchors $n";$ave=$cycle[1];ExactGroup $p 6 @($ave,$ave,$ave);ExactGroup $p 10 @($ave);Assert ((Count $raw $ave) -eq 4) '213 PT four';$rev=(@($p[0],$p[1],($p[2]+' (pede-se a graça).'))+@($p[4..6])+@('Três Ave-Marias.',$p[3],($p[10]+' Ave-Maria.'))+@($p[12..16])) -join "`n`n";$groups='7–9,11 (3+1)'}
    }
    Assert ($raw -cne $old) "Expected change $key/$n"
   }
   Assert ($rev -ceq $old) "Reversion differs $key/$n"
   $noteChanged=$x.editorialNote.$lang -cne $y.editorialNote.$lang
   if($key -notin $targetNote){Assert (!$noteChanged) "Unexpected note change $key/$n"}
   $rows+=[pscustomobject]@{id=$id;lang=$lang;day=$n;changed=($raw -cne $old);reversion_exact=$true;parity=$true;paragraph_count=$p.Count;written_positions=$groups;note_changed=$noteChanged;source_url=$y.editorialSourceUrl;note_before=$y.editorialNoteBeforePrayer;base_body_sha256=Hash-Text $old;current_body_sha256=Hash-Text $raw}
   if($noteChanged){$notes+=[pscustomobject]@{id=$id;lang=$lang;day=$n;shared_url=$y.editorialSourceUrl;note_before=$y.editorialNoteBeforePrayer;note_url_list=(@([regex]::Matches($y.editorialNote.$lang,'https://[^\s;)]+')|ForEach-Object Value) -join ' ; ');note_sha256=Hash-Text $y.editorialNote.$lang}}
  }
 }
 Assert ((Hash-File $currentPath) -ceq $ch) "Concurrent change $id"
 $hashes+=[pscustomobject]@{id=$id;head_sha256=$bh;current_sha256=$ch}
}
$rows|Export-Csv ./day-review.csv -NoTypeInformation -Encoding UTF8;$notes|Export-Csv ./note-review.csv -NoTypeInformation -Encoding UTF8;$hashes|Export-Csv ./hash-review.csv -NoTypeInformation -Encoding UTF8
Write-Output "PASS $($rows.Count) body pairs; $(@($rows|Where-Object changed).Count) changed and exactly reversible; $($notes.Count) note changes; all non-target fields preserved."
