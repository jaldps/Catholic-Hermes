param([switch]$Apply,[switch]$Verify)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
[Console]::OutputEncoding=$u;$OutputEncoding=$u
$base='e596b90b5bb882b32b9ed50cb9a6f27332abe7a4'
$dir='docs/tasks/novena-source-evidence/r2-receipt-reconciliation-2026-12-12'
$asset='app/src/main/assets/novenas/210.json';$prov='app/src/main/assets/novenas/provenance/p4.json'
$fixture='app/src/test/resources/novena-body-hashes.json';$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$id='novena-al-corazon-sagrado-de-jesus'
function Assert($ok,$why){if(!$ok){throw $why}}
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha([string]$s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash($u.GetBytes($s))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($v){$v|ConvertTo-Json -Depth 40 -Compress}
function Once($s,$a,$b){Assert ([regex]::Matches($s,[regex]::Escape($a)).Count -eq 1) "nonunique replacement $a";$s.Replace($a,$b)}
function Blob($p,$expected){$v=@(git show "$($base):$p");Assert ($LASTEXITCODE -eq 0) "blob $p";$s=$v -join $nl;if((Sha $s) -ne $expected){$s+=$nl};Assert ((Sha $s) -eq $expected) "base hash $p";$s}
Assert (!($Apply -and $Verify)) 'mode'
Assert ((git branch --show-current) -eq 'ext/novena-restoration-r2') 'branch'
git merge-base --is-ancestor $base HEAD;Assert ($LASTEXITCODE -eq 0) 'ancestry'
if($Apply){Assert ((git rev-parse HEAD) -eq $base -and @(git diff --cached --name-only).Count -eq 0) 'base/staging'}
$oldHash='0586be11d2b7832e8ab74d315b3bff05365e4c3db47e82753b280839c7e4b5d6'
$a0=Blob $asset $oldHash
$p0=Blob $prov '9537518356dc72cc9b8a4af57d3b9ebd1961a908bb89bb05851bbdf9e120415e'
$f0=Blob $fixture '4fe7722b7fcfa7ca83d9017b32fa8cc71fbb78e34bfedeef18ffa8ac1aaa9189'
$m0=Blob $matrix '331f72027ce4dded7e3aea3de26d125026820fd41cfc4b1cd7afd76a20f077e8'
$terms='https://padrepauloricardo.org/termos-de-uso'
$cnp='https://padrepauloricardo.org/blog/novena-em-honra-ao-sagrado-coracao-de-jesus'
$oremus='https://oremus.com.br/novena-ao-sagrado-coracao-de-jesus/'
$note=' Christo Nihil Praeponere é testemunho para consulta e cotejo: os seus Termos de Uso (§§ 5.5 e 5.9) restringem a reprodução. A edição de Oremus corrobora o texto; a ausência de aviso de direitos não comprova autorização. Não se conhece a edição histórica de origem nem se comprovou permissão para incorporar as oito meditações.'
$extra=' Christo Nihil Praeponere é testemunho de cotejo e consulta, com reserva expressa nos Termos de Uso (§§ 5.5 e 5.9); Oremus é testemunho corroborante, não prova de licença. Autor e edição histórica de origem não identificados; sem autorização comprovada para incorporar as oito meditações.'
$a=$a0|ConvertFrom-Json;$b=$a0|ConvertFrom-Json
Assert (($a.days.dayNumber -join ',') -eq '1,2,3,4,5,6,7,8,9' -and $a.days[0].editorialSourceUrls.pt -eq $cnp) 'days/link'
$before=$a.days[0].editorialNote.pt
Assert ($before.Contains('Faltam oito meditações') -and $before.Contains('Não se incorporam os textos modernos ausentes')) 'original note'
$a.days[0].editorialNote.pt=$before+$note
$a2=Once $a0 ('"pt":'+(Json $before)) ('"pt":'+(Json $a.days[0].editorialNote.pt))
Assert ((Json ($a2|ConvertFrom-Json)) -ceq (Json $a)) 'raw parity'
$a.days[0].editorialNote.pt=$before
Assert ((Json $a) -ceq (Json $b)) 'asset reversal'
$nh=Sha $a2
$pp=$p0|ConvertFrom-Json;$oo=@($pp|Where-Object id -eq $id)
Assert ($oo.Count -eq 1 -and $oo[0].sources -contains $cnp -and $oo[0].sources -contains $oremus -and $oo[0].sources -notcontains $terms) 'provenance identity'
$oldOrigin=$oo[0].origin.pt;$newOrigin=$oldOrigin+$extra
$hit=[regex]::Match($p0,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
Assert $hit.Success 'provenance block'
$block=Once $hit.Value (Json $oldOrigin) (Json $newOrigin)
$block=Once $block (Json $oremus) ((Json $oremus)+','+$nl+'                      '+(Json $terms))
$p2=Once $p0 $hit.Value $block
$pr2=$p2|ConvertFrom-Json;$o2=@($pr2|Where-Object id -eq $id)
Assert ($o2.Count -eq 1 -and $o2[0].origin.pt -ceq $newOrigin -and ($o2[0].sources -join '|') -ceq ((@($oo[0].sources)+@($terms))-join '|')) 'provenance change'
$o2[0].origin.pt=$oldOrigin;$o2[0].sources=$oo[0].sources
Assert ((Json $pr2) -ceq (Json $pp)) 'provenance reversal'
$f2=Once $f0 $oldHash $nh
$rows=@($m0|ConvertFrom-Csv);$m2=$m0
$selected=@($rows|Where-Object archivo -eq '210.json')
Assert ($selected.Count -eq 3) 'matrix 3 rows'
foreach($r0 in $selected){
 $r=(Json $r0)|ConvertFrom-Json
 Assert ($r.id -eq $id -and $r.sha256_candidato -eq $oldHash) 'matrix identity'
 $r.sha256_candidato=$nh
 if($r.idioma -eq 'pt'){
  Assert ($r.estado_trabajo -eq 'omision_documentada_pendiente_fuente_reutilizable') 'PT reserve'
  Assert ($r.origen_registrado -ceq $oldOrigin) 'origin parity'
  $r.origen_registrado=$newOrigin
  $r.fuentes_registradas+=' ; '+$terms
  $r.accion_siguiente+=' | LOT43 P1: verificados Termos de Uso CNP §§5.5/5.9; CNP para consulta/cotejo, Oremus corroborante, no permiso ni cambio de recensión. Ocho meditaciones siguen reservadas; enlace de lectura conservado.'
 }
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $h=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 Assert $h.Success 'row'
 $m2=Once $m2 $h.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$r2=@($m2|ConvertFrom-Csv);Assert ($r2.Count -eq 792) 'matrix count'
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if($rows[$i].$k -cne $r2[$i].$k){Assert ($rows[$i].archivo -eq '210.json' -and ($k -eq 'sha256_candidato' -or ($rows[$i].idioma -eq 'pt' -and $k -in @('origen_registrado','fuentes_registradas','accion_siguiente')))) 'unrelated matrix'}}}
$e=@(foreach($d in $b.days){foreach($l in 'es','en','pt'){[pscustomobject][ordered]@{archivo='210.json';idioma=$l;jornada=$d.dayNumber;prayer_sha256=Sha $d.prayer.$l;meditation_sha256=Sha $d.meditation.$l;note_changed=($d.dayNumber -eq 1 -and $l -eq 'pt');body_preserved=$true}}})
$w=@{};$w[$asset]=$a2;$w[$prov]=$p2;$w[$fixture]=$f2;$w[$matrix]=$m2;$w["$dir/210-body-evidence.csv"]=(($e|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($p in ($w.Keys|Sort-Object)){
 "$p $(Sha $w[$p])"
 if($Apply){if($p.StartsWith($dir)){Assert (!(Test-Path $p)) "exists $p"}else{Assert ((ReadText $p) -ceq @{$asset=$a0;$prov=$p0;$fixture=$f0;$matrix=$m0}[$p]) "dirty $p"}}
 if($Verify){Assert ((ReadText $p) -ceq $w[$p]) "verify $p"}
}
if($Apply){foreach($p in $w.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$w[$p],$u)}}
'210 PT D1 source restriction clarified; 27 prayer and meditation fields unchanged, 3 matrix hashes updated, no rights or reserve change.'
