param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$dir='docs/tasks/novena-source-evidence/lot70-2026-12-12'
$base='1e4fbc21da0508a959fd99db46d3de36510a6095'
$asset='app/src/main/assets/novenas/152.json'
$prov='app/src/main/assets/novenas/provenance/p3.json'
$fixture='app/src/test/resources/novena-body-hashes.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$id='novena-a-santa-dimpna'
$oldUrl='https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/i_respect_for_human_life.html'
$newUrl='https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Depth 40 -Compress}
function Blob($p){$r=@(git show "$($base):$p");if($LASTEXITCODE -ne 0){throw "baseline $p"};$s=$r -join $nl;if($p -eq $asset){return $s};$s+$nl}
function ReplaceExact($s,$a,$b,$n){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne $n){throw "replacement count $a"};$s.Replace($a,$b)}
if($Apply -and $Verify){throw 'choose Apply or Verify'}
if((git branch --show-current) -ne 'ext/novena-restoration-r2'){throw 'branch'}
if($Apply -and ((git rev-parse HEAD) -ne $base -or @(git diff --cached --name-only).Count)){throw 'base or staging'}
$expected=@{$asset='4c61ffa26fb108721463a5977e50fefa9dd33381d21d9ae690c850d1d0516204';$prov='89486b9a3286a407082538ac8f1f56909c2635b8cdc23ce03edb8f2508e9431b';$fixture='201be5677db98b5332d2ee0da9a76bfe10135accad534af163a7b2b5a1ada68b';$matrix='861d6324c86c2ed254c8c31cccedce2c33a24327dad730d0bfe473ecca1503a8'}
$original=@{};foreach($k in $expected.Keys){$original[$k]=Blob $k;if((Sha $original[$k]) -cne $expected[$k]){throw "baseline hash $k"}}
$w=@{};$w[$asset]=ReplaceExact $original[$asset] $oldUrl $newUrl 9
$before=$original[$asset]|ConvertFrom-Json;$after=$w[$asset]|ConvertFrom-Json
if(($before.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
$e=@()
foreach($d in $after.days){
 $b=$before.days[$d.dayNumber-1]
 if($b.editorialSourceUrls.en -cne $oldUrl -or $d.editorialSourceUrls.en -cne $newUrl -or !$d.editorialNoteBeforePrayer -or $d.editorialNote.en -notmatch '2288'){throw 'context/source'}
 $e+=[pscustomobject][ordered]@{file='152.json';id=$id;lang='en';day=$d.dayNumber;old_source=$oldUrl;new_source=$newUrl;prayer_sha256=Sha $d.prayer.en;meditation_sha256=Sha $d.meditation.en;intention_sha256=Sha $d.intentionGuidance.en;note_sha256=Sha $d.editorialNote.en}
 $d.editorialSourceUrls.en=$oldUrl
}
if((Json $after) -cne (Json $before)){throw 'asset semantic reversal'}
$p0=$original[$prov];$hit=[regex]::Match($p0,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$hit.Success){throw 'provenance identity'}
$entry=$hit.Value|ConvertFrom-Json
if($newUrl -in $entry.sources -or $oldUrl -notin $entry.sources){throw 'provenance source state'}
$entry.sources=@($entry.sources)+@($newUrl)
$w[$prov]=ReplaceExact $p0 $hit.Value ((($entry|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl) 1
$oldEntries=$p0|ConvertFrom-Json;$newEntries=$w[$prov]|ConvertFrom-Json
foreach($a in $newEntries|? id -eq $id){$a.sources=@($a.sources|?{$_ -cne $newUrl})}
if((Json $newEntries) -cne (Json $oldEntries)){throw 'provenance semantic reversal'}
$newHash=Sha $w[$asset];$w[$fixture]=ReplaceExact $original[$fixture] $expected[$asset] $newHash 1
$m0=$original[$matrix];$m2=$m0;$rows=@($m0|ConvertFrom-Csv)
$selected=@($rows|? archivo -eq '152.json')
if($rows.Count -ne 792 -or ($selected.idioma -join ',') -ne 'es,en,pt'){throw 'matrix scope'}
foreach($r in $selected){
 if($r.id -cne $id -or $r.sha256_candidato -cne $expected[$asset] -or !$r.fuentes_registradas.Contains($oldUrl) -or $r.fuentes_registradas.Contains($newUrl)){throw 'matrix state'}
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $row=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$row.Success){throw 'matrix row'}
 $r.sha256_candidato=$newHash;$r.fuentes_registradas+=' ; '+$newUrl
 $r.accion_siguiente+=' | Lote 70: destino EN corregido al apartado II, CEC 2288; sin cambio textual ni de permisos.'
 $m2=ReplaceExact $m2 $row.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1]) 1
}
$mOld=@($m0|ConvertFrom-Csv);$mNew=@($m2|ConvertFrom-Csv)
if($mNew.Count -ne 792){throw 'matrix count'}
for($i=0;$i -lt $mOld.Count;$i++){foreach($k in $mOld[$i].PSObject.Properties.Name){if(!($mOld[$i].archivo -eq '152.json' -and $k -in @('sha256_candidato','fuentes_registradas','accion_siguiente')) -and $mOld[$i].$k -cne $mNew[$i].$k){throw 'unrelated matrix change'}}}
$w[$matrix]=$m2;$w["$dir/reference-evidence.csv"]=(($e|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($w.Keys|Sort-Object)){
 "$k $(Sha $w[$k])"
 if($Verify -and (ReadText $k) -cne $w[$k]){throw "verify $k"}
 if(!$Verify -and $original.ContainsKey($k) -and (ReadText $k) -cne $original[$k]){throw "modified baseline $k"}
 if($Apply -and $k.StartsWith($dir) -and (Test-Path $k)){throw "evidence exists $k"}
}
if($Apply){foreach($k in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$w[$k],$u)}}
'152 EN: 9 exact source corrections; all prayer, meditation, intention, note, permissions and certification unchanged.'
