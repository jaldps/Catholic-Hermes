param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot65-2026-12-12'
$base='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaLot65Bodies.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Parts($s){$s -split '\n\s*\n'|%{$_.Trim()}|?{$_}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne 'a0e7c1ff228f79aadf19820ccfff5f92f8014acf' -or @(git diff --cached --name-only).Count){throw 'base'}
 foreach($p in $target,"$dir/body-evidence.csv","$dir/reviewed-spans.json"){if(Test-Path $p){throw "exists $p"}}
}
$old=@(Import-Csv 'docs/tasks/novena-source-evidence/lot64-2026-12-12/runtime-coverage.csv' -Encoding UTF8)+@(Import-Csv 'docs/tasks/novena-source-evidence/lot59-2026-12-12/special-duration-coverage.csv' -Encoding UTF8)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$rows=@();$spans=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Lot 65: exact bodies for the legacy written Hails and contextual Rosary link.','private val lot65Bodies = mapOf(')
foreach($file in '015','016'){
 $f="$file.json";$entry=@($index|? bodyFile -eq $f);if($entry.Count -ne 1){throw 'index'}
 $id=$entry[0].id;$path="$base/$f";if(@(git diff --name-only HEAD -- $path).Count){throw "modified asset $f"}
 $raw=ReadText $path;$a=$raw|ConvertFrom-Json
 $langs=if($file -eq '015'){'es'}else{@('en','pt')}
 foreach($l in $langs){
  if(@($old|?{$_.file -eq $f -and $_.lang -eq $l}).Count){throw "duplicate $f $l"}
  $p0=@(Parts $a.days[0].prayer.$l)
  $kind=if($file -eq '015'){'written_guard'}else{'contextual_rosary_link'}
  if($file -eq '015'){
   if($p0.Count -ne 16 -or !$p0[5].EndsWith('(rezar tres avemarías)') -or !$p0[6].StartsWith('Dios te salve, María, llena eres de gracia;') -or !$p0[6].EndsWith('Amén.') -or $p0[6] -cne $p0[7] -or $p0[6] -cne $p0[8]){throw 'Carmen shape'}
   $fixed=5..8;$at=5
  }else{
   $rubric=if($l -eq 'en'){'(Now pray the Rosary.)'}else{'(Agora reze o Rosário.)'}
   $repeat=if($l -eq 'en'){'Repeat for decades 2 through 5.'}else{'Repita para as dezenas da segunda à quinta.'}
   if($p0.Count -ne 31 -or $p0[12] -cne $rubric -or $p0[25] -cne $repeat){throw 'Rosary shape'}
   $fixed=12..30;$at=12
  }
  if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
  $spans+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;kind=$kind;anchor=$at;literalSpans=@($fixed|%{[pscustomobject]@{at=$_;text=$p0[$_]}})}
  $hashes=@()
  foreach($d in $a.days){
   $pr=$d.prayer.$l;$p=@(Parts $pr);$key="$f $l D$($d.dayNumber)"
   if($p.Count -ne $p0.Count -or $pr -cne $d.meditation.$l){throw "shape $key"}
   foreach($i in $fixed){if($p[$i] -cne $p0[$i]){throw "span $key p$i"}}
   if($file -eq '015' -and @($p|?{$_ -ceq $p0[6]}).Count -ne 3){throw 'H count'}
   $hash=Sha ($p -join ($nl+$nl));$hashes+=$hash
   $rows+=[pscustomobject][ordered]@{file=$f;id=$id;lang=$l;day=$d.dayNumber;days=9;kind=$kind;paragraphs=$p.Count;anchors=$at;steps=if($file -eq '015'){'HHH'}else{''};written=if($file -eq '015'){'6,7,8'}else{''};asset_sha256=Sha $raw;body_sha256=$hash;meditation='equal'}
  }
  $hs=($hashes|Sort-Object -Unique|%{'"'+$_+'"'})-join ', '
  $lines+='    "'+$id+'|'+$l+'" to setOf('+$hs+'),'
 }
}
$lines+=@(')','','internal fun acceptsLot65WrittenBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean {','    if (id != "novena-a-la-virgen-del-carmen" || language != AppLanguage.ES) return true','    return reviewedBodyFingerprint(paragraphs) in lot65Bodies.getValue(id + "|" + language.code)','}','','internal fun acceptsLot65RosaryBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean {','    if (id != "novena-a-la-virgen-del-rosario" || language == AppLanguage.ES) return false','    val hashes = lot65Bodies[id + "|" + language.code] ?: return false','    return reviewedBodyFingerprint(paragraphs) in hashes','}')
$source=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;$json=($spans|ConvertTo-Json -Depth 12 -Compress)+$nl
if($rows.Count -ne 27 -or $spans.Count -ne 3 -or @($rows|Group-Object file,lang,day|? Count -ne 1).Count){throw 'count'}
if($Write){foreach($pair in @(@($target,$source),@("$dir/body-evidence.csv",$csv),@("$dir/reviewed-spans.json",$json))){[IO.File]::WriteAllText((Join-Path (Get-Location) $pair[0]),$pair[1],$u)}}
else{if((ReadText $target) -cne $source -or (ReadText "$dir/body-evidence.csv") -cne $csv -or (ReadText "$dir/reviewed-spans.json") -cne $json){throw 'generated evidence mismatch'}}
"27 days: 9 counter, 18 link; source $(Sha $source); CSV $(Sha $csv); spans $(Sha $json)"
