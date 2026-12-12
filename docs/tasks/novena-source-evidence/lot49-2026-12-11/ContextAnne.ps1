param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot49-2026-12-11'
$base='app/src/main/assets/novenas'
$path="$base/139.json"
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fixture='app/src/test/resources/novena-body-hashes.json'
$prior='c090bf74c1e3af543d7f8ccf04fc03a53fc6620fddbf657f94b6be5ab111f78c'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x|ConvertTo-Json -Compress -Depth 20}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
$en="Saint Anne intercedes for us through Christ; God alone forgives sins and grants salvation. The language of confidence expresses a petition, not a guarantee of pardon, eternal salvation or material success. This devotion does not replace conversion, the sacraments or responsible action. The presentation of Mary in the Temple belongs to devotional tradition, not a biblical account (CCC 2634–2636, 2683, 2735–2741)."
$pt="Sant’Ana intercede por nós por meio de Cristo; somente Deus perdoa os pecados e concede a salvação. A linguagem de confiança exprime uma súplica, não uma garantia de perdão, salvação eterna ou êxito material. Esta devoção não substitui a conversão, os sacramentos nem a ação responsável. A apresentação de Maria no Templo pertence à tradição devocional, não a um relato bíblico (CIC 2634–2636, 2683, 2735–2741)."
$enurl='https://www.vatican.va/content/catechism/en/part_four/section_one/chapter_two/article_3.html'
$pturl='https://www.vatican.va/archive/cathechism_po/index_new/p4s1cap2_2650-2696_po.html'
$sources=@($enurl,$pturl,'https://www.vatican.va/content/catechism/en/part_four/section_one/chapter_one/article_3/iii_prayer_of_intercession.html','https://www.vatican.va/content/catechism/en/part_four/section_one/chapter_three/article_2/iii_filial_trust.html','https://www.vatican.va/archive/cathechism_po/index_new/p4s1cap1_2566-2649_po.html','https://www.vatican.va/archive/cathechism_po/index_new/p4s1cap3_2697-2758_po.html')
$raw=ReadText $path
if((Sha $raw) -ne $prior){throw "asset baseline $(Sha $raw)"}
$a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
$rows=@()
foreach($d in $a.days){
 $o=$old.days[$d.dayNumber-1]
 if($d.editorialNote.en -ne '' -or $d.editorialNote.pt -ne '' -or !$d.editorialNote.es){throw 'notes baseline'}
 $d.editorialNote.en=$en;$d.editorialNote.pt=$pt
 $d|Add-Member -NotePropertyName editorialNoteBeforePrayerLanguages -NotePropertyValue @('en','pt')
 $d|Add-Member -NotePropertyName editorialSourceUrls -NotePropertyValue ([pscustomobject][ordered]@{es=[string]$o.editorialSourceUrl;en=$enurl;pt=$pturl})
 # Preserve the historical Spanish link and its original placement.
 $rev=(Json $d)|ConvertFrom-Json
 $rev.editorialNote=$o.editorialNote
 $rev.PSObject.Properties.Remove('editorialNoteBeforePrayerLanguages')
 $rev.PSObject.Properties.Remove('editorialSourceUrls')
 if((Json $rev) -cne (Json $o)){throw "day $($d.dayNumber)"}
 foreach($l in 'es','en','pt'){
  $rows += [pscustomobject][ordered]@{file='139.json';id='novena-a-santa-ana';lang=$l;day=$d.dayNumber;prayer_sha256=(Sha $d.prayer.$l);meditation_sha256=(Sha $d.meditation.$l);intention_sha256=(Sha $d.intentionGuidance.$l)}
 }
}
$new=(Json $a)+$nl
$hash=Sha $new
$f=Once (ReadText $fixture) $prior $hash
$pp="$base/provenance/p3.json";$pr=ReadText $pp
$hit=[regex]::Match($pr,'(?ms)^  \{\r?\n\s+"id":\s+"novena-a-santa-ana",.*?^  \}(?=,?\r?$)')
if(!$hit.Success){throw 'provenance'}
$o=$hit.Value|ConvertFrom-Json
$o.pastoralNote.en=$en;$o.pastoralNote.pt=$pt;$o.sources=@($o.sources)+$sources
$pn=Once $pr $hit.Value ((($o|ConvertTo-Json -Depth 20) -split '\r?\n'|ForEach-Object {'  '+$_})-join $nl)
if((Json @(($pn|ConvertFrom-Json)|Where-Object id -ne 'novena-a-santa-ana')) -cne (Json @(($pr|ConvertFrom-Json)|Where-Object id -ne 'novena-a-santa-ana'))){throw 'other provenance'}
$m=ReadText $matrix
if((Sha $m) -ne 'e07ad2270993346cd132438c3b6594199e156bcfcb3bcd05fb8461cd37197d2f'){throw 'matrix baseline'}
$m2=$m;$mr=@($m|ConvertFrom-Csv)
foreach($r0 in @($mr|Where-Object archivo -eq '139.json')){
 $r=(Json $r0)|ConvertFrom-Json
 if($r.sha256_candidato -ne $prior){throw 'row hash'}
 $r.sha256_candidato=$hash
 if($r.idioma -ne 'es'){
  $r.fuentes_registradas+=' ; '+($sources -join ' ; ')
  $r.accion_siguiente+=' | Lote 49: contexto pastoral previo diario; texto devocional intacto, no garantía de perdón, salvación o éxito temporal.'
 }
 $prefix='"139.json","novena-a-santa-ana","'+$r.idioma+'",'
 $re='(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+'
 $h=[regex]::Match($m2,$re)
 if(!$h.Success){throw 'row'}
 $m2=Once $m2 $h.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$mr2=@($m2|ConvertFrom-Csv)
if($mr2.Count -ne 792 -or @($mr2|Where-Object {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariant'}
if((Json @($mr|Where-Object archivo -ne '139.json')) -cne (Json @($mr2|Where-Object archivo -ne '139.json'))){throw 'other rows'}
if($rows.Count -ne 27){throw 'rows'}
$writes=@{$path=$new;$fixture=$f;$pp=$pn;$matrix=$m2}
$writes["$dir/anne-body-evidence.csv"]=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in $writes.Keys){"$k $(Sha $writes[$k])"}
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$writes[$k],$u)}}
