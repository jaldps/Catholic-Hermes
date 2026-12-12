param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot52-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($o){$o|ConvertTo-Json -Depth 30 -Compress}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'unique replacement'};$s.Replace($a,$b)}
if((git branch --show-current) -ne 'ext/novena-restoration-r2' -or (git rev-parse HEAD) -ne '5176d3dcce955fadb8692796960bafd2660f5a1e' -or (git diff --cached --name-only)){throw 'base'}
$oldHash='219d78c2e95778769e62b6a793fff6298daebe227e72b2d9fd45bc7e3a2fbf78'
$note=[ordered]@{
es='La letanía conserva títulos de una época histórica, también referencias a las cruzadas. No son invitaciones a hostilidad, violencia, discriminación o conversión forzada. La Iglesia pide respeto hacia los musulmanes y hacia toda persona. Solo Dios salva y concede la gracia; la intercesión del santo no garantiza curación ni sustituye la atención médica. La mortificación cristiana no autoriza causar daño corporal. Cf. Nostra aetate 3–5; CEC 956, 1508–1509, 2106, 2288, 2634–2636.'
en='The litany preserves titles from a historical period, including references to the Crusades. They are not invitations to hostility, violence, discrimination or forced conversion. The Church calls for respect towards Muslims and every person. God alone saves and grants grace; the saint''s intercession does not guarantee healing or replace medical care. Christian mortification does not authorise bodily harm. Cf. Nostra aetate 3–5; CCC 956, 1508–1509, 2106, 2288, 2634–2636.'
pt='A ladainha conserva títulos de uma época histórica, incluindo referências às cruzadas. Não são convites à hostilidade, violência, discriminação ou conversão forçada. A Igreja pede respeito pelos muçulmanos e por toda pessoa. Só Deus salva e concede a graça; a intercessão do santo não garante a cura nem substitui os cuidados médicos. A mortificação cristã não autoriza causar dano corporal. Cf. Nostra aetate 3–5; CIC 956, 1508–1509, 2106, 2288, 2634–2636.'
}
$url=[ordered]@{es='https://www.vatican.va/content/dam/wss/archive/hist_councils/ii_vatican_council/documents/vat-ii_decl_19651028_nostra-aetate_sp.html';en='https://press.vatican.va/archive/hist_councils/ii_vatican_council/documents/vat-ii_decl_19651028_nostra-aetate_en.html';pt='https://www.vatican.va/content/dam/wss/archive/hist_councils/ii_vatican_council/documents/vat-ii_decl_19651028_nostra-aetate_po.html'}
$p="$base/111.json";$raw=ReadText $p
if((Sha $raw) -ne $oldHash){throw 'asset'}
$a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
$ev=@()
foreach($d in $a.days){
 $prev=$old.days[$d.dayNumber-1]
 if($d.dayNumber -eq 1){
  if($d.editorialSourceUrl -ne 'https://catholicnovenaapp.com/novenas/st-louis-king-of-france-novena/'){throw 'historical source'}
  foreach($l in 'es','en','pt'){$d.editorialNote.$l+=' '+$note[$l]}
 }else{
  if($d.PSObject.Properties.Name -contains 'editorialNote' -or $d.PSObject.Properties.Name -contains 'editorialSourceUrls'){throw 'existing note'}
  $d|Add-Member NoteProperty editorialNote ([pscustomobject]$note)
  $d|Add-Member NoteProperty editorialSourceUrls ([pscustomobject]$url)
 }
 $d|Add-Member NoteProperty editorialNoteBeforePrayer $true
 foreach($l in 'es','en','pt'){
  if($d.prayer.$l -cne $prev.prayer.$l -or $d.meditation.$l -cne $prev.meditation.$l -or $d.intentionGuidance.$l -cne $prev.intentionGuidance.$l){throw 'body'}
  $ev+=[pscustomobject][ordered]@{file='111.json';day=$d.dayNumber;lang=$l;prayer_sha256=Sha $d.prayer.$l;meditation_sha256=Sha $d.meditation.$l;intention_sha256=Sha $d.intentionGuidance.$l}
 }
}
$new=(Json $a)+$nl;$rev=$new|ConvertFrom-Json
foreach($d in $rev.days){
 $d.PSObject.Properties.Remove('editorialNoteBeforePrayer')
 if($d.dayNumber -eq 1){foreach($l in 'es','en','pt'){$d.editorialNote.$l=$d.editorialNote.$l.Substring(0,$d.editorialNote.$l.Length-1-$note[$l].Length)}}
 else{$d.PSObject.Properties.Remove('editorialNote');$d.PSObject.Properties.Remove('editorialSourceUrls')}
}
if((Json $rev) -cne (Json $old)){throw 'semantic reversal'}
$nh=Sha $new
$writes=@{};$writes[$p]=$new
$p="$base/provenance/p2.json";$raw=ReadText $p
$id='novena-a-san-luis-rey-de-francia'
$hit=[regex]::Match($raw,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($id)+'",.*?^  \}(?=,?\r?$)')
if(!$hit.Success){throw 'provenance'}
$o=$hit.Value|ConvertFrom-Json
foreach($l in 'es','en','pt'){if($o.pastoralNote.$l){throw 'prior note'};$o.pastoralNote.$l=$note[$l]}
$o.sources=@($o.sources)+@($url.Values)+@('https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_one/article_1/ii_him_only_shall_you_serve.index.html','https://www.vatican.va/content/catechism/en/part_two/section_two/chapter_two/article_5/i_its_foundations_in_the_economy_of_salvation.html','https://www.vatican.va/content/catechism/en/part_three/section_two/chapter_two/article_5/ii_respect_for_the_dignity_of_persons.html','https://www.vatican.va/content/catechism/en/part_four/section_one/chapter_one/article_3/iii_prayer_of_intercession.html')
$out=Once $raw $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|%{'  '+$_})-join $nl)
if((Json @(($out|ConvertFrom-Json)|? id -ne $id)) -cne (Json @(($raw|ConvertFrom-Json)|? id -ne $id))){throw 'other provenance'}
$writes[$p]=$out
$p='app/src/test/resources/novena-body-hashes.json';$writes[$p]=Once (ReadText $p) $oldHash $nh
$p='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$m0=ReadText $p
if((Sha $m0) -ne 'a7c402d0d98ec7162a1bc2aa4ff26f8f454eb1ea737558dd90c55fbbbb8b9306'){throw 'matrix'}
$m2=$m0;$rows=@($m0|ConvertFrom-Csv)
foreach($r0 in @($rows|? archivo -eq '111.json')){
 $r=(Json $r0)|ConvertFrom-Json
 if($r.sha256_candidato -ne $oldHash){throw 'matrix asset'}
 $r.sha256_candidato=$nh;$r.fuentes_registradas+=' ; '+$url[$r.idioma]+' ; CEC 956, 1508–1509, 2106, 2288, 2634–2636'
 $r.accion_siguiente+=' | Lote 52: contexto previo en nueve jornadas; letanía histórica intacta, sin permiso nuevo.'
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'matrix row'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$rows2=@($m2|ConvertFrom-Csv)
if($rows2.Count -ne 792 -or @($rows2|? {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count -or (Json @($rows|? archivo -ne '111.json')) -cne (Json @($rows2|? archivo -ne '111.json'))){throw 'matrix invariant'}
$writes[$p]=$m2
$writes["$dir/louis-body-evidence.csv"]=(($ev|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in ($writes.Keys|Sort-Object)){"$k $(Sha $writes[$k])"}
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$writes[$k],$u)}}
