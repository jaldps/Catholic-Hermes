param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='01dfd3bf1e9123cb1f1136e9cf56c7df4c33e458'
$dir='docs/tasks/novena-source-evidence/r2-citation-clarity-2026-12-12'
$asset='app/src/main/assets/novenas/270.json'
$prov='app/src/main/assets/novenas/provenance/new-d.json'
$fixture='app/src/test/resources/novena-body-hashes.json'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$id='novena-a-nuestra-senora-de-suyapa'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Depth 40 -Compress}
function Once($s,$a,$b){Assert ([regex]::Matches($s,[regex]::Escape($a)).Count -eq 1) 'nonunique replacement';$s.Replace($a,$b)}
function Blob($p,$expected){$v=@(git show "$($base):$p");Assert ($LASTEXITCODE -eq 0) "blob $p";$s=$v -join $nl;if((Sha $s) -ne $expected){$s+=$nl};Assert ((Sha $s) -eq $expected) "base hash $p";$s}
Assert (!($Apply -and $Verify)) 'choose mode'
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD
Assert ($LASTEXITCODE -eq 0) 'ancestry'
if($Apply){Assert ((git rev-parse HEAD) -eq $base -and @(git diff --cached --name-only).Count -eq 0) 'base/staging'}
$oldHash='8888b353a7883b4f87b6e8cb6154a1d95c6e9d3c13f334b027b4cfcf81f52dc0'
$raw=Blob $asset $oldHash
$p0=Blob $prov '6d86fdf2ca6c5b21427aace56e7ff98521c2cae60a52661b82d3dd3ea882cd46'
$f0=Blob $fixture 'c9498ccd0c44a97defd2ea0adccbc8319a3bafd8ced6c783c2ddcc9a112e164a'
$m0=Blob $matrix '171afb3ed5b712c2fe56e55f4d1684fa23c0ec669f2215c330c2b82258eaaab2'
$spec=ReadText "$dir/decisions.json"|ConvertFrom-Json
Assert ($spec.Count -eq 3 -and ($spec.day -join ',') -eq '4,5,7') 'decisions'
$urls=[pscustomobject][ordered]@{
 es='https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_ddf_doc_20251104_mater-populi-fidelis_sp.html'
 en='https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_ddf_doc_20251104_mater-populi-fidelis_en.html'
 pt='https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_ddf_doc_20251104_mater-populi-fidelis_po.html'
}
$a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
Assert (($a.days.dayNumber -join ',') -eq '1,2,3,4,5,6,7,8,9') 'days'
$matches=[regex]::Matches($raw,'(?ms)^([ \t]*)"editorialNote"\s*:\s*\{.*?^[ \t]*\},?\r?$')
Assert ($matches.Count -eq 9) 'nine original notes'
$new=$raw;$evidence=@()
foreach($s in @($spec|Sort-Object day -Descending)){
 $i=[int]$s.day-1;$d=$a.days[$i];$b=$old.days[$i]
 Assert ($d.editorialNoteBeforePrayer -eq $true -and !($d.PSObject.Properties.Name -contains 'editorialSourceUrl') -and !($d.PSObject.Properties.Name -contains 'editorialSourceUrls')) 'existing gate and no prior URL'
 $match=$matches[$i];$block=$match.Value;$newblock=$block
 foreach($l in 'es','en','pt'){
  $p=@($d.prayer.$l -split '\n\n');$anchor=$s.anchor.$l
  Assert ($p[[int]$s.paragraph-1].Contains($anchor) -and [regex]::Matches($d.prayer.$l,[regex]::Escape($anchor)).Count -eq 1) "anchor $($s.day) $l"
  $d.editorialNote.$l=$b.editorialNote.$l+' '+$s.note.$l
  # Original note string is unescaped, and the new content has no JSON control characters.
  $newblock=Once $newblock (Json $b.editorialNote.$l) (Json $d.editorialNote.$l)
  $evidence += [pscustomobject][ordered]@{day=$s.day;lang=$l;paragraph=$s.paragraph;official_paragraph=$s.official;anchor=$anchor;body_sha256=Sha $d.prayer.$l;meditation_sha256=Sha $d.meditation.$l;intention_sha256=Sha $d.intentionGuidance.$l;old_note_sha256=Sha $b.editorialNote.$l;new_note_sha256=Sha $d.editorialNote.$l;source=$urls.$l}
 }
 $d|Add-Member NoteProperty editorialSourceUrls $urls
 $newblock+=$nl+$match.Groups[1].Value+'"editorialSourceUrls":  '+(Json $urls)+','
 $new=$new.Substring(0,$match.Index)+$newblock+$new.Substring($match.Index+$match.Length)
}
$reversed=$new|ConvertFrom-Json
foreach($s in $spec){$i=[int]$s.day-1;Assert ((Json $reversed.days[$i].editorialNote) -ceq (Json $a.days[$i].editorialNote) -and (Json $reversed.days[$i].editorialSourceUrls) -ceq (Json $urls)) 'raw targeted edit parity';$reversed.days[$i].editorialNote=$old.days[$i].editorialNote;$reversed.days[$i].PSObject.Properties.Remove('editorialSourceUrls')}
Assert ((Json $reversed) -ceq (Json $old)) 'semantic reversal'
$nh=Sha $new
$ph=[regex]::Match($p0,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
Assert $ph.Success 'provenance entry'
$o=$ph.Value|ConvertFrom-Json;$o0=$ph.Value|ConvertFrom-Json
$o.pastoralNote.es+=' D4, D5 y D7: aclaraciones separadas de los nn. 22, 28 y 38 de Mater Populi fidelis; se preservan literalmente los extractos del folleto y la edición ratificada.'
$o.pastoralNote.en+=' D4, D5 and D7: separate clarifications of nos. 22, 28 and 38 of Mater Populi fidelis; the booklet excerpts and ratified edition remain verbatim.'
$o.pastoralNote.pt+=' D4, D5 e D7: esclarecimentos separados dos nn. 22, 28 e 38 de Mater Populi fidelis; preservam-se literalmente os trechos do folheto e a edição ratificada.'
$o.sources=@($o.sources)+@($urls.en,$urls.pt)
$p2=Once $p0 $ph.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|ForEach-Object {'  '+$_})-join $nl)
Assert ((Json @(($p2|ConvertFrom-Json)|Where-Object id -ne $id)) -ceq (Json @(($p0|ConvertFrom-Json)|Where-Object id -ne $id))) 'unrelated provenance'
$o.pastoralNote=$o0.pastoralNote;$o.sources=$o0.sources
Assert ((Json $o) -ceq (Json $o0)) 'provenance reversal'
$f2=Once $f0 $oldHash $nh
$rows=@($m0|ConvertFrom-Csv);$m2=$m0
foreach($r0 in @($rows|Where-Object archivo -eq '270.json')){
 $r=(Json $r0)|ConvertFrom-Json
 Assert ($r.id -eq $id -and $r.sha256_candidato -eq $oldHash -and $r.estado_trabajo -eq 'edicion_compuesta_ratificada_pendiente_validacion_integral') 'matrix identity'
 $r.sha256_candidato=$nh
 $r.fuentes_registradas+=' ; '+$urls.($r.idioma)
 $r.accion_siguiente+=' | R2: notas previas D4/D5/D7 con referencia oficial por lengua a Mater Populi fidelis nn. 22, 28, 38; aclaración de título y recortes del folleto sin alterar la edición ratificada. No se certifica ni cambia permiso.'
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 Assert $hit.Success 'matrix row'
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv)
Assert ($r2.Count -eq 792 -and $evidence.Count -eq 9) 'counts'
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if($rows[$i].$k -cne $r2[$i].$k){Assert ($rows[$i].archivo -eq '270.json' -and $k -in @('sha256_candidato','fuentes_registradas','accion_siguiente')) 'unrelated matrix'}}}
$w=@{};$w[$asset]=$new;$w[$prov]=$p2;$w[$fixture]=$f2;$w[$matrix]=$m2;$w["$dir/evidence.csv"]=(($evidence|Sort-Object day,lang|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($p in ($w.Keys|Sort-Object)){
 "$p $(Sha $w[$p])"
 if($Apply){if($p.StartsWith($dir)){Assert (!(Test-Path $p)) "exists $p"}else{Assert ((ReadText $p) -ceq @{$asset=$raw;$prov=$p0;$fixture=$f0;$matrix=$m0}[$p]) "dirty $p"}}
 if($Verify){Assert ((ReadText $p) -ceq $w[$p]) "verify $p"}
}
if($Apply){foreach($p in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$w[$p],$u)}}
'9 trilingual context decisions; 27 approved bodies and all other fields preserved; 3 matrix rows; no ritual or rights changes.'
