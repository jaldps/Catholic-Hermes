param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot67-2026-12-12'
$base='app/src/main/assets/novenas'
$target='app/src/main/java/com/example/ui/screens/NovenaLot67Bodies.kt'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Parts($s){$s -split '\n\s*\n'|%{$_.Trim()}|?{$_}}
if($Write){
 if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne '78cb0565071e15cea8c2839f2095f8ca5a562a64' -or @(git diff --cached --name-only).Count){throw 'base'}
 foreach($p in $target,"$dir/body-evidence.csv","$dir/reviewed-spans.json"){if(Test-Path $p){throw "exists $p"}}
}
$id='novena-a-maria-desatanudos'
$asset="$base/024.json"
$assetHash=(Get-FileHash $asset).Hash.ToLowerInvariant()
if($assetHash -ceq '846e35bd701ff6cf43d54805c5705b3faad01b74ac144728d07eb4f7c83d062e'){
 [Console]::OutputEncoding=$u;$OutputEncoding=$u
 $old=@(git show "e608dbed6fe4f245a02a85bb22b338acda7da8e4:$asset")
 if($LASTEXITCODE -ne 0){throw 'historical asset'}
 $assetHash=Sha (($old -join $nl)+$nl)
}
if($assetHash -cne '720fc57cd180a73b08acb2f1b148c77eff4523fbb64f60c2b4cb4039461023c5'){throw '024 asset changed'}
$oldPath='docs/tasks/novena-source-evidence/lot66-2026-12-12/residual-day-hashes.csv'
if((Get-FileHash $oldPath).Hash.ToLowerInvariant() -cne 'ec63fc732ddee6e573c9407e1b6891ea58527c0019e41ad56568a2d02c927bdb'){throw 'historical scan changed'}
$old=@(Import-Csv $oldPath -Encoding UTF8|? file -eq '024.json')
$index=ReadText "$base/index.json"|ConvertFrom-Json
if(@($index|? {$_.bodyFile -eq '024.json' -and $_.id -eq $id}).Count -ne 1){throw 'index'}
$a=ReadText $asset|ConvertFrom-Json
if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
$rubrics=@{es=@('Reza las primeras 3 decenas del Rosario.','Reza las últimas 2 decenas del Rosario.');en=@('Say the first 3 decades of the Rosary.','Say the last 2 decades of the rosary');pt=@('Reze os três primeiros mistérios do Terço.','Reze os dois últimos mistérios do Terço')}
$rows=@();$spans=@()
$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','internal const val KNOTS_NOVENA_ID = "novena-a-maria-desatanudos"','','// Lot 67: complete reviewed local bodies, not inferred from a matching rubric.','private val knotsBodies = mapOf(')
foreach($l in 'es','en','pt'){
 $fixed=@(0..4)+@(6..16)
 $p0=@(Parts $a.days[0].prayer.$l)
 if($p0.Count -ne 17 -or $p0[4] -cne $rubrics[$l][0] -or $p0[6] -cne $rubrics[$l][1]){throw "rubrics $l"}
 $hashes=@();$propers=@()
 foreach($d in $a.days){
  $pr=$d.prayer.$l;$p=@(Parts $pr);$key="$l D$($d.dayNumber)"
  if($p.Count -ne 17 -or $pr -cne $d.meditation.$l){throw "shape $key"}
  foreach($i in $fixed){if($p[$i] -cne $p0[$i]){throw "common paragraph $key p$i"}}
  $hash=Sha ($p -join ($nl+$nl));$hashes+=$hash;$propers+=$p[5]
  $prior=@($old|?{$_.lang -eq $l -and $_.day -eq $d.dayNumber})
  if($prior.Count -ne 1 -or $prior[0].body_sha256 -cne $hash -or $prior[0].paragraphs -ne '17' -or $prior[0].id -ne $id){throw "historical body $key"}
  $rows+=[pscustomobject][ordered]@{file='024.json';id=$id;lang=$l;day=$d.dayNumber;days=9;kind='manual_segmented_decades';paragraphs=17;anchors='4,6';steps='1,2,3|4,5';written='';proper_at=5;proper_sha256=Sha $p[5];asset_sha256=$assetHash;body_sha256=$hash;meditation='equal'}
 }
 if(@($propers|Sort-Object -Unique).Count -ne 9 -or @($hashes|Sort-Object -Unique).Count -ne 9){throw "proper prayers $l"}
 $spans+=[pscustomobject][ordered]@{file='024.json';id=$id;lang=$l;anchors=@(4,6);decades=@('1,2,3','4,5');properAt=5;literalSpans=@($fixed|%{[pscustomobject]@{at=$_;text=$p0[$_]}})}
 $hs=($hashes|Sort-Object|%{'"'+$_+'"'})-join ', '
 $lines+='    "'+$l+'" to setOf('+$hs+'),'
}
$lines+=@(')','','internal fun acceptsKnotsRosaryBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean {','    if (id != KNOTS_NOVENA_ID || paragraphs.size != 17) return false','    return reviewedBodyFingerprint(paragraphs) in (knotsBodies[language.code] ?: return false)','}')
$source=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl;$json=($spans|ConvertTo-Json -Depth 12 -Compress)+$nl
if($rows.Count -ne 27 -or $old.Count -ne 27 -or $spans.Count -ne 3 -or @($rows|Group-Object file,lang,day|? Count -ne 1).Count){throw 'count'}
if($Write){foreach($pair in @(@($target,$source),@("$dir/body-evidence.csv",$csv),@("$dir/reviewed-spans.json",$json))){[IO.File]::WriteAllText((Join-Path (Get-Location) $pair[0]),$pair[1],$u)}}
else{if((ReadText $target) -cne $source -or (ReadText "$dir/body-evidence.csv") -cne $csv -or (ReadText "$dir/reviewed-spans.json") -cne $json){throw 'generated evidence mismatch'}}
"27 unchanged bodies; source $(Sha $source); CSV $(Sha $csv); spans $(Sha $json)"
