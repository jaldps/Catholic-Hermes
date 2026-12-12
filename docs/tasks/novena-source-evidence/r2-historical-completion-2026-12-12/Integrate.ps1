param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$root='app/src/main/assets/novenas';$ev='docs/tasks/novena-source-evidence';$dir="$ev/r2-historical-completion-2026-12-12";$base='7838a114f96aebc8aad767e7fc51cd514bb354da'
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
   $r.informe='NOVENA-RESTORATION-R2-REPORT.md; novena-source-evidence/r2-historical-completion-2026-12-12/README.md'
   $texts=@($b.days|%{$_.prayer.$l}|?{$_ -and $_.Trim()});$set=New-Object 'System.Collections.Generic.HashSet[string]' ([StringComparer]::Ordinal)
   foreach($t in $texts){[void]$set.Add($t.Trim())}
   $r.prayer_no_vacios=[string]$texts.Count;$r.prayer_distintos=[string]$set.Count
  }else{Assert ($cnt -eq 0) "unapproved body $n $l"}
  $changes.Add([pscustomobject]@{file="$n.json";lang=$l;days=$b.days.Count;changed_prayers=$cnt;before=$before;after=$after;decision=if($x){$x.decision}else{'Preserved'}})
 }
 if($before -ne $after){$out[$fp]=One (Current $fp) $before $after}
 $out["$root/index.json"]=One $idx $h.Value (Json $v)
}


. ([scriptblock]::Create((ReadText "$dir/HistoricalData.ps1")))
. ([scriptblock]::Create((ReadText "$dir/HistoricalApply.ps1")))
