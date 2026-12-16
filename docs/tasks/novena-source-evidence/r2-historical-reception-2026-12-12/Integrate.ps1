param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$root='app/src/main/assets/novenas';$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-historical-reception-2026-12-12";$base='a59a5a3875bbe8b302c724fd94e0e32639a0214e'
$mp='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$fp='app/src/test/resources/novena-body-hashes.json'
function Assert($ok,$msg){if(!$ok){throw $msg}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Json($x){ConvertTo-Json -InputObject $x -Depth 60 -Compress}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
function One($s,$a,$b){Assert (([regex]::Matches($s,[regex]::Escape($a))).Count -eq 1) "not unique: $a";$s.Replace($a,$b)}
function Put($o,$k,$v){$o|Add-Member NoteProperty $k $v -Force}
function LT($es,$en,$pt){[pscustomobject][ordered]@{es=[string]$es;en=[string]$en;pt=[string]$pt}}
function Parts($s){@($s -split '\n\s*\n'|%{$_.Trim()}|?{$_})}
function Finger($s){Sha ((Parts $s)-join ($nl+$nl))}
function Prior($p){$s=(git show "${base}:$p"|Out-String);Assert ($LASTEXITCODE -eq 0) "prior $p";$s|ConvertFrom-Json}
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2' -and (git rev-parse HEAD) -eq $base) 'branch/base'
foreach($p in 'COMPACTION_IN_PROGRESS','../COMPACTION_IN_PROGRESS','.git/COMPACTION_IN_PROGRESS'){Assert (!(Test-Path $p)) 'compaction'}
Assert (@(git diff --cached --name-only).Count -eq 0) 'stage'
$m=@(Import-Csv $mp -Encoding UTF8);$fi=ReadText $fp;$ix=ReadText "$root/index.json";$cat=$ix|ConvertFrom-Json;$out=@{};$changes=New-Object 'System.Collections.Generic.List[object]';$a=@{}
function Current($p){if($out.ContainsKey($p)){$out[$p]}else{ReadText $p}}
function Source($d,$l,$url){
 if(!$d.PSObject.Properties['editorialSourceUrls'] -or !$d.editorialSourceUrls){$s=[string]$d.editorialSourceUrl;Put $d editorialSourceUrls (LT $s $s $s)}
 $d.editorialSourceUrls.$l=[string]$url;Put $d editorialSourceUrl $null
}
function Note($d,$l,$s){
 if(!$d.PSObject.Properties['editorialNote'] -or !$d.editorialNote){Put $d editorialNote (LT '' '' '')}
 $d.editorialNote.$l=[string]$s
}
function Prov($id,$l,$origin,$history,$urls){
 foreach($f in Get-ChildItem "$root/provenance" -Filter '*.json'){
  $p="$root/provenance/$($f.Name)";$s=Current $p
  $h=[regex]::Match($s,'(?ms)^  \{\r?\n[ \t]+"id":[ \t]+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
  if(!$h.Success){continue}
  $v=$h.Value|ConvertFrom-Json
  if($origin){$v.origin.$l=$origin}
  if($history){$v.history.$l=$history}
  foreach($url in @($urls)){if($url -and $url -notin $v.sources){$v.sources=@($v.sources)+@($url)}}
  $out[$p]=One $s $h.Value (((ConvertTo-Json -InputObject $v -Depth 40)-split '\r?\n'|%{'  '+$_})-join $nl)
  return
 }
 throw "provenance $id"
}
function Action($n,$l,$state,$decision,$origin,$urls,$desc){
 $a["$n|$l"]=[pscustomobject]@{state=$state;decision=$decision;origin=$origin;urls=@($urls);desc=$desc}
}
function Finish($n,$old,$b){
 $p="$root/$n.json";$before=Hash $p
 $raw=if((Json $old) -ceq (Json $b)){ReadText $p}else{(Json $b)+$nl}
 $after=Sha $raw
 Assert (($old.days.dayNumber -join ',') -ceq ($b.days.dayNumber -join ',')) "identity $n"
 $out[$p]=$raw
 $entry=@($cat|? bodyFile -eq "$n.json")[0];$idx=Current "$root/index.json"
 $h=[regex]::Match($idx,'\{"id":"'+[regex]::Escape($entry.id)+'",.*?"dayNumbers":\[[0-9,]+\]\}')
 Assert $h.Success "catalog $n"
 $v=$h.Value|ConvertFrom-Json
 foreach($l in 'es','en','pt'){
  $r=@($m|?{$_.archivo -eq "$n.json" -and $_.idioma -eq $l})[0];Assert ($r.sha256_candidato -eq $before) "matrix $n"
  $r.sha256_candidato=$after
  $x=$a["$n|$l"];$cnt=0
  for($i=0;$i -lt $b.days.Count;$i++){if($old.days[$i].prayer.$l -cne $b.days[$i].prayer.$l){$cnt++}}
  if($x){
   $r.estado_trabajo=$x.state;$r.accion_siguiente=$x.decision
   if($x.origin){$r.origen_registrado=$x.origin}
   foreach($url in $x.urls){if($url -and !$r.fuentes_registradas.Contains($url)){$r.fuentes_registradas+=' ; '+$url}}
   if($x.desc){$v.description.$l=$x.desc}
   $r.informe='NOVENA-RESTORATION-R2-REPORT.md; novena-source-evidence/r2-historical-reception-2026-12-12/README.md'
   $texts=@($b.days|%{$_.prayer.$l}|?{$_ -and $_.Trim()});$set=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal)
   foreach($t in $texts){[void]$set.Add($t.Trim())}
   $r.prayer_no_vacios=[string]$texts.Count;$r.prayer_distintos=[string]$set.Count
  }else{Assert ($cnt -eq 0) "unapproved body $n $l"}
  $changes.Add([pscustomobject]@{file="$n.json";lang=$l;days=$b.days.Count;changed_prayers=$cnt;before=$before;after=$after;decision=if($x){$x.decision}else{'Preserved'}})
 }
 if($before -ne $after){$out[$fp]=One (Current $fp) $before $after}
 $out["$root/index.json"]=One $idx $h.Value (Json $v)
}

$lot='app/src/main/java/com/example/ui/screens/NovenaLot61Sequences.kt'
$seq=Current $lot
$more='app/src/main/java/com/example/ui/screens/NovenaFurtherReviewedBodies.kt'
$guard=Current $more
foreach($n in '127','033','077','210'){
 $p="$root/$n.json";$old=ReadText $p|ConvertFrom-Json;$b=ReadText $p|ConvertFrom-Json
 $id=(@($cat|? bodyFile -eq "$n.json")[0]).id
 if($n -eq '127'){
  $b=ReadText "$ev/r2-frassati-historical-candidate-2026-12-12/127-candidate.json"|ConvertFrom-Json
  foreach($d in $b.days){$d.prayer.en=$d.prayer.en.Replace('O blessed Saint Pier Giorgio Frassati','O Saint Pier Giorgio Frassati');$d.meditation.en=$d.prayer.en;Put $d editorialNoteBeforePrayer $true}
  foreach($l in 'es','en','pt'){
   $hashes=@($b.days|%{Assert ((Parts $_.prayer.$l).Count -eq 13) '127 paragraphs';'"'+(Finger $_.prayer.$l)+'"'})
   $entry='    "'+$id+'|'+$l+'" to ReviewedSequence(setOf('+($hashes -join ', ')+'), listOf(SequenceBlock(1, "FHGFHGFHG", listOf(2, 3, 4, 5, 6, 7, 8, 9, 10))), emptyList(), emptyList()),'
   $seq=One $seq 'private val lot61Sequences = mapOf(' ('private val lot61Sequences = mapOf('+$nl+$entry)
   $note=$b.days[0].editorialNote.$l
   $url=$b.days[0].editorialSourceUrl
   Prov $id $l $note $null @($url)
   Action $n $l 'replaced_historical_adaptation' 'Independent editorial form; nine original meditations and 1839 patron prayer, Mach 1897 method; no modern text reused.' $note @($url) $note
  }
 }elseif($n -eq '077'){
  $b=(git show 'c2c6de19:docs/tasks/novena-codex-r2-historical-completion/candidatos/077.json'|Out-String)|ConvertFrom-Json
  foreach($l in 'es','en','pt'){
   $note=$b.days[0].editorialNote.$l;$url=$b.days[0].editorialSourceUrl
   Prov $id $l $note $null @($url)
   Action $n $l 'replaced_historical_adaptation' 'Lasance 1914 p585; one historical prayer repeated nine days; not the old longer novena.' $note @($url) $note
  }
 }elseif($n -eq '033'){
  $c=(git show 'd99bab98:docs/tasks/novena-coordinador-lot43/HIST/033/033-candidate.json'|Out-String)|ConvertFrom-Json
  $b.days[3]=$c.days[3];Put $b.days[3] editorialNoteBeforePrayer $true
  foreach($l in 'es','en','pt'){
   $h0=Finger $old.days[3].prayer.$l;$h1=Finger $b.days[3].prayer.$l
   Assert ($h0 -ne $h1) '033 changed'
   $guard=One $guard ('"'+$h0+'"') ('"'+$h0+'", "'+$h1+'"')
   $note=$b.days[3].editorialNote.$l;$url=$b.days[3].editorialSourceUrl
   Action $n $l 'partial_historical_restoration' 'D4 restored from Lattelais 1899 pp350-351, own translations. Remaining local family not licensed by this finding.' $null @($url) $null
   # Correct obsolete D1 notice only if it explicitly refers to the duplicated day.
   $s=$b.days[0].editorialNote.$l
   if($s -match '(?i)(day 4|día 4|dia 4)'){
    Note $b.days[0] $l $(if($l -eq 'es'){'La oración propia del día 4 se sustituyó por el testimonio de Picpus de 1899; los demás días conservan la edición local y requieren revisión documental.'}elseif($l -eq 'en'){'The day 4 proper prayer was replaced using the 1899 Picpus witness; the other days retain the local edition and require source review.'}else{'A oração própria do dia 4 foi substituída pelo testemunho de Picpus de 1899; os demais dias conservam a edição local e requerem revisão documental.'})
   }
   Prov $id $l $null $null @($url)
  }
 }else{
  foreach($l in 'en','pt'){
   $d=$b.days[6];$from=if($l -eq 'en'){'offered always to hear our prayers'}else{'ofereceu que ouviria sempre nossas orações'}
   $to=if($l -eq 'en'){'promised always to hear our prayers'}else{'prometeu que ouviria sempre nossas orações'}
   $h0=Finger $d.prayer.$l;$d.prayer.$l=One $d.prayer.$l $from $to;$d.meditation.$l=$d.prayer.$l;$h1=Finger $d.prayer.$l
   $seq=One $seq ('"'+$h0+'"') ('"'+$h1+'"')
   Action $n $l 'corrected_historical_translation' 'D7 promised, not offered: precise correction of translation from the historical Spanish witness.' $null @() $null
  }
 }
 Finish $n $old $b
}
$out[$lot]=$seq;$out[$more]=$guard
$out[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
Assert ($m.Count -eq 792 -and $cat.Count -eq 264) 'inventory'
if($Apply){
 foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/changes.csv"),(($changes|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl,$u)
}
$changes|Format-Table -AutoSize