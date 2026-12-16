param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object System.Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot50-2026-12-11'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x|ConvertTo-Json -Compress -Depth 20}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
$writes=@{}
$spec=@(
 @{file='093.json';id='novena-a-san-josemaria-escriva';prov='p2.json';hash='b1c023bcec35540665cb0d587137e8622e515e0d2ca105186096c54d47dea761';origin=@{es='Forma local abreviada y adaptada, relacionada con la Novena del trabajo de Francisco Faus, que reúne textos de san Josemaría y peticiones. No se identifica al adaptador local ni se certifica que las citas sean literales. La edición publicada por el Opus Dei ofrece reflexiones más amplias e intenciones diferenciadas para encontrar trabajo y trabajar bien.';en='Local abridged and adapted form related to the Novena for Work by Francisco Faus, which combines texts by Saint Josemaría with petitions. The local adapter is unidentified and the quotations are not certified verbatim. The edition published by Opus Dei offers fuller reflections and separate intentions for finding work and doing good work.';pt='Forma local abreviada e adaptada, relacionada à Novena do Trabalho de Francisco Faus, que reúne textos de São Josemaria e súplicas. O adaptador local não está identificado e não se certifica a literalidade das citações. A edição publicada pelo Opus Dei apresenta reflexões mais amplas e intenções distintas para encontrar trabalho e trabalhar bem.'};note=@{es='La santificación del trabajo se busca por amor a Dios y servicio al prójimo. La novena no garantiza empleo, ascenso o ingresos, ni exige soportar explotación o condiciones inseguras. La metáfora de llegar a puerto (D6) expresa orientación espiritual, no éxito material asegurado.';en='Sanctifying work means loving God and serving others. This novena does not guarantee employment, promotion or income, or require accepting exploitation or unsafe conditions. The image of reaching harbour (D6) expresses spiritual direction, not assured material success.';pt='Santificar o trabalho significa amar a Deus e servir ao próximo. A novena não garante emprego, promoção ou renda, nem exige aceitar exploração ou condições inseguras. A imagem de chegar a bom porto (D6) exprime orientação espiritual, não êxito material garantido.'};sources=@('https://opusdei.org/en-ca/article/four-novenas-to-st-josemaria/','https://opusdei.org/es/article/buscas-trabajo/','https://opusdei.org/pt-br/article/novena-do-trabalho/','https://opusdei.org/en-us/article/novena-for-work-7/','https://escriva.org/es/forja/749');finding='Se distingue autor de la familia (Faus), selección de textos de Escrivá y adaptación local desconocida. D6 Forja 749 tiene variantes; no se corrige como cita literal sin resolver edición y derechos.'},
 @{file='266.json';id='novena-a-nuestra-senora-de-chiquinquira';prov='new-c.json';hash='b21a727c32d239912a5f5d3104cbeed2d8a327df35eeeee7b4b667c1c1167201';suffix=@{es=' Cotejo adicional: D9 adapta la oración a la Virgen de Guadalupe del 25-I-1979, no es transcripción literal de la página vaticana; se mantiene la redacción del folleto de 2012.';en=' Additional comparison: D9 adapts the prayer to Our Lady of Guadalupe dated 25 January 1979, rather than transcribing the Vatican page verbatim; the wording of the 2012 booklet is retained.';pt=' Cotejo adicional: D9 adapta a oração à Virgem de Guadalupe de 25-I-1979, não é transcrição literal da página vaticana; mantém-se a redação do folheto de 2012.'};sources=@('Juan Pablo II, oración a la Virgen de Guadalupe, 25-I-1979; testigo primario para D9, sin permiso de reproducción acreditado. https://www.vatican.va/content/john-paul-ii/es/prayers/documents/hf_jp-ii_19790125_prayer-guadalupe.html');finding='D9: testigo primario Guadalupe 25-I-1979 confirma familia y adaptación, no literalidad; se conserva edición dominicana 2012.'}
)
$meta=@{}
foreach($s in $spec){
 $p="$base/provenance/$($s.prov)";$raw=ReadText $p
 if((Sha $raw) -ne $s.hash){throw "provenance baseline $p $(Sha $raw)"}
 $hit=[regex]::Match($raw,'(?ms)^  \{\r?\n\s+"id":\s+"'+[regex]::Escape($s.id)+'",.*?^  \}(?=,?\r?$)')
 if(!$hit.Success){throw "record $($s.id)"}
 $o=$hit.Value|ConvertFrom-Json
 foreach($l in 'es','en','pt'){
  if($s.origin){$o.origin.$l=$s.origin[$l];$o.pastoralNote.$l=$s.note[$l]}else{$o.origin.$l+=$s.suffix[$l]}
 }
 $o.sources=@($o.sources)+$s.sources
 $out=Once $raw $hit.Value ((($o|ConvertTo-Json -Depth 20)-split '\r?\n'|ForEach-Object {'  '+$_})-join $nl)
 if((Json @(($out|ConvertFrom-Json)|Where-Object id -ne $s.id)) -cne (Json @(($raw|ConvertFrom-Json)|Where-Object id -ne $s.id))){throw 'other provenance'}
 $writes[$p]=$out;$meta[$s.file]=$o
}
$p="$base/122.json";$raw=ReadText $p;$oldHash='6d5fa3e06639158b9ea6beee36440e42c5d7c8154bd2e46f340ffb6ae06e6c74'
if((Sha $raw) -ne $oldHash){throw '122 baseline'}
$a=$raw|ConvertFrom-Json;$old=$raw|ConvertFrom-Json
$replacements=@(
 @{day=5;lang='es';from='Un folleto de 2012 corrobora ese tema.';to='Una transcripción secundaria del folleto de 2012 corrobora ese tema.'},
 @{day=5;lang='en';from='A 2012 booklet supports that theme.';to='A secondary transcription of the 2012 booklet supports that theme.'},
 @{day=5;lang='pt';from='Um livreto de 2012 confirma esse tema.';to='Uma transcrição secundária do livreto de 2012 confirma esse tema.'},
 @{day=8;lang='es';from='La fuente termina la petición con una coma; no se presume un texto perdido.';to='La edición de la basílica termina la petición con una coma; una transcripción secundaria del folleto de 2012 presenta un punto y una variante de pronombre. No se presume un texto perdido ni se ha establecido la lectura original.'},
 @{day=8;lang='en';from='The source ends the petition with a comma; no missing words are presumed.';to='The basilica edition ends the petition with a comma; a secondary transcription of the 2012 booklet has a full stop and a pronoun variant. No missing words are presumed and the original reading is not established.'},
 @{day=8;lang='pt';from='A fonte termina a súplica com uma vírgula; não se presume texto perdido.';to='A edição da basílica termina a súplica com uma vírgula; uma transcrição secundária do livreto de 2012 apresenta um ponto e uma variante de pronome. Não se presume texto perdido nem se estabeleceu a leitura original.'}
)
foreach($r in $replacements){$d=$a.days[$r.day-1];$d.editorialNote.($r.lang)=Once $d.editorialNote.($r.lang) $r.from $r.to}
$rev=(Json $a)|ConvertFrom-Json
foreach($d in 5,8){$rev.days[$d-1].editorialNote=$old.days[$d-1].editorialNote}
if((Json $rev) -cne (Json $old)){throw 'body or metadata changed'}
$new=(Json $a)+$nl;$newHash=Sha $new;$writes[$p]=$new
$f='app/src/test/resources/novena-body-hashes.json';$writes[$f]=Once (ReadText $f) $oldHash $newHash
$m='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv';$m0=ReadText $m
if((Sha $m0) -ne '75133c9d77b9f6afcd206e99ebc0f5e1372dc5f97ca4dceced240f82995d0c9f'){throw 'matrix baseline'}
$m2=$m0;$rows=@($m0|ConvertFrom-Csv)
foreach($r0 in @($rows|Where-Object archivo -in @('093.json','122.json','266.json'))){
 $r=(Json $r0)|ConvertFrom-Json
 if($r.archivo -eq '122.json'){
  if($r.sha256_candidato -ne $oldHash){throw '122 matrix'}
  $r.sha256_candidato=$newHash
  $r.accion_siguiente+=' | Lote 50: notas D5/D8 precisan carácter secundario de transcripción y variante de puntuación/pronombre; oración intacta.'
 }else{
  $s=$spec|Where-Object file -eq $r.archivo
  $r.origen_registrado=$meta[$r.archivo].origin.($r.idioma)
  $r.fuentes_registradas+=' ; '+($s.sources -join ' ; ')
  $r.accion_siguiente+=' | Lote 50: '+$s.finding
 }
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'matrix row'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
}
$rows2=@($m2|ConvertFrom-Csv)
if($rows2.Count -ne 792 -or @($rows2|Where-Object {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariant'}
if((Json @($rows|Where-Object archivo -notin @('093.json','122.json','266.json'))) -cne (Json @($rows2|Where-Object archivo -notin @('093.json','122.json','266.json')))){throw 'other rows'}
$writes[$m]=$m2
$q=ReadText 'docs/tasks/novena-source-evidence/lot49-2026-12-11/acciones-32.csv'
$qrows=@($q|ConvertFrom-Csv);$n=0
foreach($r in $qrows|Where-Object archivo -eq '122.json'){
 if($r.sha256 -ne $oldHash){throw 'queue hash'}
 $r.sha256=$newHash;$r.accion+=' | Lote 50: notas D5/D8 actualizadas sin restitución.';$r.evidencia+=' ; lot50/README.md';$n++
}
if($qrows.Count -ne 32 -or $n -ne 3){throw 'queue invariant'}
$writes["$dir/acciones-32.csv"]=(($qrows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
foreach($k in $writes.Keys){"$k $(Sha $writes[$k])"}
if($Apply){foreach($k in $writes.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $k),$writes[$k],$u)}}
