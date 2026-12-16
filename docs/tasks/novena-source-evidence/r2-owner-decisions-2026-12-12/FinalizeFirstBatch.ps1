param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$root='app/src/main/assets/novenas';$dir='docs/tasks/novena-source-evidence/r2-owner-decisions-2026-12-12'
$mp='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fp='app/src/test/resources/novena-body-hashes.json'
function Assert($ok,$msg){if(!$ok){throw $msg}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Json($x){ConvertTo-Json -InputObject $x -Depth 60 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function One($s,$a,$b){Assert (([regex]::Matches($s,[regex]::Escape($a))).Count -eq 1) "not unique: $a";$s.Replace($a,$b)}
function Put($o,$k,$v){$o|Add-Member NoteProperty $k $v -Force}
function LText($es,$en,$pt){[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}}
function Parts($s){@($s -split '\n\s*\n'|%{$_.Trim()}|?{$_})}
function Finger($s){Sha ((Parts $s)-join ($nl+$nl))}
Assert ((git rev-parse HEAD) -eq '86ce7ff5b5938a9b013b7a873b3022ff7f94229c' -and (git branch --show-current) -eq 'ext/novena-restoration-r2') 'base'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
$m=@(Import-Csv $mp -Encoding UTF8);$fi=ReadText $fp;$ix=ReadText "$root/index.json";$cat=$ix|ConvertFrom-Json;$out=@{};$rows=@();$actions=@{}
function Source($d,$l,$url){
 if(!$d.PSObject.Properties['editorialSourceUrls'] -or !$d.editorialSourceUrls){$old=$d.editorialSourceUrl;Put $d editorialSourceUrls (LText $old $old $old)}
 $d.editorialSourceUrls.$l=$url;Put $d editorialSourceUrl $null
}
function EditProvenance($id,$l,$origin,$history,$extra){
 foreach($f in Get-ChildItem "$root/provenance" -Filter '*.json'){
  $p="$root/provenance/$($f.Name)";$s=if($out.ContainsKey($p)){$out[$p]}else{ReadText $p}
  $hit=[regex]::Match($s,'(?ms)^  \{\r?\n[ \t]+"id":[ \t]+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
  if(!$hit.Success){continue}
  $v=$hit.Value|ConvertFrom-Json
  if($origin){$v.origin.$l=$origin}
  if($history){$v.history.$l=$history}
  foreach($url in @($extra)){if($url -and $url -notin $v.sources){$v.sources=@($v.sources)+@($url)}}
  $out[$p]=One $s $hit.Value (((ConvertTo-Json -InputObject $v -Depth 40)-split '\r?\n'|%{'  '+$_})-join $nl)
  return
 }
 throw "provenance $id"
}
function Record($n,$l,$state,$decision,$origin,$sources,$desc){
 $actions["$n|$l"]=[pscustomobject]@{state=$state;decision=$decision;origin=$origin;sources=@($sources);desc=$desc}
}
function Finish($n,$old,$b){
 $p="$root/$n.json";$before=Hash $p;$after=Sha ((Json $b)+$nl)
 if((Json $old) -ceq (Json $b)){$after=$before}else{$out[$p]=(Json $b)+$nl}
 $entry=@($cat|? bodyFile -eq "$n.json")[0];$hit=[regex]::Match($ix,'\{"id":"'+[regex]::Escape($entry.id)+'",.*?"dayNumbers":\[[0-9,]+\]\}')
 Assert $hit.Success "$n catalog"
 $v=$hit.Value|ConvertFrom-Json
 foreach($l in 'es','en','pt'){
  $a=$actions["$n|$l"]
  $r=@($m|?{$_.archivo -eq "$n.json" -and $_.idioma -eq $l})[0];Assert ($r.sha256_candidato -eq $before) "$n matrix"
  $r.sha256_candidato=$after
  $changed=0;for($i=0;$i -lt $b.days.Count;$i++){if($old.days[$i].prayer.$l -cne $b.days[$i].prayer.$l){$changed++}}
  if($a){
   $r.estado_trabajo=$a.state;$r.accion_siguiente=$a.decision
   if($a.origin){$r.origen_registrado=$a.origin}
   foreach($url in $a.sources){if($url -and !$r.fuentes_registradas.Contains($url)){$r.fuentes_registradas+=' ; '+$url}}
   if($a.desc){$v.description.$l=$a.desc}
   $r.informe='NOVENA-RESTORATION-R2-REPORT.md; novena-source-evidence/r2-owner-decisions-2026-12-12/README.md'
   $texts=@($b.days|%{$_.prayer.$l}|?{$_ -and $_.Trim()})
   $s=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal);foreach($t in $texts){[void]$s.Add($t.Trim())}
   $r.prayer_no_vacios=[string]$texts.Count;$r.prayer_distintos=[string]$s.Count
  }else{Assert ($changed -eq 0) "$n $l unapproved"}
  $rowsLocal=[pscustomobject]@{file="$n.json";lang=$l;days=$b.days.Count;changed_prayers=$changed;before=$before;after=$after;decision=if($a){$a.decision}else{'Preserved'}}
  $script:extraRows.Add($rowsLocal)
 }
 if($after -ne $before){$out[$fp]=One $(if($out.ContainsKey($fp)){$out[$fp]}else{$fi}) $before $after}
 $out["$root/index.json"]=One $(if($out.ContainsKey("$root/index.json")){$out["$root/index.json"]}else{$ix}) $hit.Value (Json $v)
}
$script:extraRows=New-Object 'System.Collections.Generic.List[object]'
# General p.7 rubric applies to all days; do not create extra nine Hail Marys.
$n='215';$raw=ReadText "$root/$n.json";$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$c=ReadText 'docs/tasks/novena-restoration-r2-candidates/215-vanegas-fragments-annotated.json'|ConvertFrom-Json
$closing=LText 'Oración común final' 'Common closing prayer' 'Oração comum final'
$context=LText 'La indicación general de p. 7 rige las nueve jornadas; D2–6 reiteran la petición y D7–9 no la repiten expresamente. El Gloria se menciona en D3–9; no se añade en D1–2. El orden de las comunes es editorial, conforme a la ratificación.' 'The general rubric on p. 7 applies to the nine days; D2–6 repeat the petition instruction and D7–9 do not explicitly repeat it. The Glory Be is mentioned on D3–9, not added on D1–2. The order of common prayers is an approved editorial arrangement.' 'A rubrica geral da p. 7 aplica-se aos nove dias; D2–6 repetem a indicação do pedido e D7–9 não a reiteram expressamente. O Glória é mencionado em D3–9; não se acrescenta em D1–2. A ordem das comuns é editorial, conforme a ratificação.'
foreach($l in 'es','en','pt'){
 for($i=0;$i -lt 9;$i++){
  $d=$b.days[$i];$p=Parts $d.prayer.$l
  if($i -gt 0){
   $at=[array]::IndexOf([string[]]$p,$closing.$l);Assert ($at -ge 0) '215 close'
   $p=@($p[0..($at-1)])+@($c.days[0].sourceRubric.$l)+@($p[$at..($p.Count-1)])
   $d.prayer.$l=$p -join ($nl+$nl);$d.meditation.$l=$d.prayer.$l
  }
  $d.editorialNote.$l+=' '+$context.$l
 }
 $a=@($m|?{$_.archivo -eq '215.json' -and $_.idioma -eq $l})[0]
 Record $n $l $a.estado_trabajo ($a.accion_siguiente+' Rúbrica general de nueve Avemarías en las nueve jornadas, sin duplicar las de p.24.') $a.origen_registrado @($c.source.pdf) ''
 $history=LText 'Devoción mexicana. Se adopta la edición histórica Vanegas Arroyo, íntegra en sus nueve propios y comunes; los relatos son de piedad popular, no hechos evangélicos ni milagros certificados.' 'Mexican devotion. The historical Vanegas Arroyo edition is adopted, with nine proper and common prayers; accounts belong to popular piety, not verified miracles or Gospel narratives.' 'Devoção mexicana. Adota-se a edição histórica Vanegas Arroyo, com nove próprias e comuns; os relatos pertencem à piedade popular, não são milagres certificados nem narrativas evangélicas.'
 EditProvenance 'novena-al-santo-nino-de-atocha' $l $a.origen_registrado $history.$l @($c.source.pdf)
}
Finish $n $old $b
# Official Burke cards confirm principal text and contain no extra closing cycle.
$n='238';$raw=ReadText "$root/$n.json";$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$cards=LText 'https://guadalupeshrine.org/wp-content/uploads/2024/03/Spanish_Estampa-de-la-Novena-de-Nuestra-Senora-de-Guadalupe-2024.pdf' 'https://guadalupeshrine.org/wp-content/uploads/2024/03/English_Cardinal-Burke-Novena-Prayer-Card-2024.pdf' 'https://guadalupeshrine.org/wp-content/uploads/2024/03/Portuguese_Cartao-de-oracao-da-Novena-de-Nossa-Senhora-de-Guadalupe-2024.pdf'
$official='https://guadalupeshrine.org/post/multiple-novena-translations/'
$explain=LText 'La estampa oficial de 2024 contiene la oración del cardenal sin estas tres fórmulas añadidas. El cuerpo principal local se conserva; las traducciones locales no se presentan como texto literal de la estampa. No se acredita una licencia nueva.' 'The 2024 official prayer card contains the Cardinal''s prayer without these three additional formulas. The installed principal prayer is preserved; local translations are not claimed to be literal reproductions of the cards. No new licence is asserted.' 'O cartão oficial de 2024 contém a oração do cardeal sem estas três fórmulas adicionais. Conserva-se a oração principal local; as traduções locais não são apresentadas como reprodução literal dos cartões. Não se afirma nova licença.'
foreach($l in 'es','en','pt'){
 Source $b.days[0] $l $cards.$l
 $b.days[0].editorialNote.$l+=' '+$explain.$l
 $a=@($m|?{$_.archivo -eq '238.json' -and $_.idioma -eq $l})[0]
 Record $n $l $a.estado_trabajo ($a.accion_siguiente+' Estampas oficiales ES/EN/PT inspeccionadas visualmente: solo oración principal; la adición corresponde a Catholic1, no al cardenal.') '' @($official,$cards.$l) ''
 EditProvenance 'novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe' $l '' '' @($official,$cards.$l)
}
Finish $n $old $b
# 265: link an actual audio reference; no recording included or counted.
$n='265';$raw=ReadText "$root/$n.json";$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$url='https://accueil.ch/phonotheque/schola-antienne-magnificat/'
$note=LText 'Referencia para escuchar una melodía gregoriana en latín: Schola Gregoriana de Ołtarzew (enlace externo, CC BY-SA 3.0 según la ficha). No se prescribe esa melodía ni se acredita canto por escuchar o navegar.' 'Reference recording of a Latin Gregorian melody: Schola Gregoriana of Ołtarzew (external link, CC BY-SA 3.0 according to the listing). This melody is not prescribed, and listening or navigation is not credited as singing.' 'Referência para ouvir melodia gregoriana em latim: Schola Gregoriana de Ołtarzew (link externo, CC BY-SA 3.0 segundo a ficha). Não se prescreve esta melodia nem se credita o canto por ouvir ou navegar.'
Put $b.days[0] editorialNote $note
foreach($l in 'es','en','pt'){
 Source $b.days[0] $l $url
 $a=@($m|?{$_.archivo -eq '265.json' -and $_.idioma -eq $l})[0]
 Record $n $l $a.estado_trabajo ($a.accion_siguiente+' Enlace a Schola Gregoriana de Ołtarzew; grabación no incorporada.') '' @($url) ''
 EditProvenance 'novena-a-nuestra-senora-de-la-altagracia' $l '' '' @($url)
}
Finish $n $old $b
# 161: restore the short clause attested by the parish, as a continuation of
# the existing opening paragraph so all later litany indices stay invariant.
$n='161';$raw=ReadText "$root/$n.json";$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$url='https://stgen.info/wp/prayer-to-saint-genevieve/'
$clause=LText 'Intercede ante Dios por nosotros, por nuestra patria y por los corazones cristianos devotos.' 'Intercede near God for us, for our country, for the devoted Christian hearts.' 'Intercedei junto de Deus por nós, pela nossa pátria e pelos corações cristãos devotos.'
$notes=LText 'Restitución de la súplica inicial según St. Genevieve Catholic Church; traducción propia del testigo parroquial, no de una Vita medieval. El texto restante y la letanía se conservan. La protección y las curaciones narradas pertenecen a la tradición hagiográfica; no son garantías ni sustituyen cuidados.' 'The initial supplication is restored from St. Genevieve Catholic Church, not attributed to a medieval Vita. All remaining text and litany are preserved. The accounts of protection and healing belong to hagiographical tradition; they are not guarantees or substitutes for care.' 'Restitui-se a súplica inicial segundo St. Genevieve Catholic Church, em tradução própria, sem atribuição à Vita medieval. Preservam-se o restante texto e a ladainha. Os relatos de proteção e cura pertencem à tradição hagiográfica, não são garantias nem substituem cuidados.'
foreach($l in 'es','en','pt'){
 $oldHash=Finger $old.days[0].prayer.$l
 foreach($d in $b.days){
  $p=Parts $d.prayer.$l;Assert ($p.Count -gt 45) '161 structure'
  $p[2]+=' '+$clause.$l
  $d.prayer.$l=$p -join ($nl+$nl);$d.meditation.$l=$d.prayer.$l
  $d.editorialNote.$l=$notes.$l
  if($d.dayNumber -eq 1){Source $d $l $url}
 }
 $newHash=Finger $b.days[0].prayer.$l
 foreach($file in 'NovenaLot69Headings.kt','NovenaLot71Refrains.kt'){
  $path="app/src/main/java/com/example/ui/screens/$file";$s=if($out.ContainsKey($path)){$out[$path]}else{ReadText $path}
  $out[$path]=One $s $oldHash $newHash
 }
 Record $n $l 'omision_restaurada_local_pendiente_revision' 'Jose ratificó el testigo parroquial; restituida la súplica inicial (nueve jornadas), sin cambiar la letanía ni sus índices. Reutilización del formulario moderno y revisión independiente pendientes.' '' @($url) ''
 EditProvenance 'novena-a-santa-genoveva' $l '' '' @($url)
}
Finish $n $old $b
$out[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$out["$dir/finalize-first-batch.csv"]=(($script:extraRows.ToArray()|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
Assert ($m.Count -eq 792 -and ($out[$fp]|ConvertFrom-Json).Count -eq 264) 'counts'
if($Apply){foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}}
"PASS Apply=$Apply, $($out.Count) outputs; 215 general rubric, official 238, 265 chant link, 161 clause."
