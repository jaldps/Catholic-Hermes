param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$root='app/src/main/assets/novenas'
$mp='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fp='app/src/test/resources/novena-body-hashes.json'
$ip="$root/index.json"
$pp="$root/provenance/p3.json"
function Assert($ok,$msg){if(!$ok){throw $msg}}
function Read-Text($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash-File($p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash.ToLowerInvariant()}
function Hash-Text($s){([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}
function Json($x){ConvertTo-Json -InputObject $x -Depth 40 -Compress}
function Replace-One($raw,$old,$new){
 Assert ([regex]::Matches($raw,[regex]::Escape($old)).Count -eq 1) 'Nonunique replacement'
 $raw.Replace($old,$new)
}
Assert ((Hash-File $mp) -ceq '7232478482431e9c0d20f8b8e12b5b7b170c7a099844a6206d670c70db2b3fc9') 'Matrix base'
$old143='../audit-staging/reactivation-143/143-before.json'
$alt127='../audit-staging/worker10-G1-127-143/127-notes-review.json'
Assert ((Hash-File $old143) -ceq '1c448a791c6f821575e9d8bb4c2c0ce9c1dbe4600ca22f80afeb73c416267a67') 'Original 143 bytes'
Assert ((git hash-object $old143).Trim() -ceq (git rev-parse '427316a9^:app/src/main/assets/novenas/143.json').Trim()) 'Original 143 Git blob'
$oldHashes=@{'143'='c337e428f58119ac2bbd0a098270d22c3ed2fae652f8bd10641d604a1a42eedb';'127'='54f1d90a37169199b852ccfb14318343c9b087eff9fcba48c7e5b821beb2ea30'}
foreach($id in $oldHashes.Keys){Assert ((Hash-File "$root/$id.json") -ceq $oldHashes[$id]) "Asset $id base"}
Assert ((Hash-File $alt127) -ceq '3a40ce56c26c2c5e98baa9ac1438c21b0dfc06702c96b3b2315d147198d65f1c') '127 candidate SHA'
$old=Read-Text $old143|ConvertFrom-Json
$n=Read-Text $old143|ConvertFrom-Json
$cur=Read-Text "$root/143.json"|ConvertFrom-Json
$es='Estas oraciones de la Pasión contienen expresiones históricas que no se deben interpretar como acusación colectiva contra el pueblo judío. La Iglesia enseña que la Pasión de Cristo no puede imputarse indistintamente a todos los judíos de entonces ni a los de hoy y rechaza el antisemitismo (Nostra aetate 4; CEC 597–598). Los pecadores de todos los pueblos somos llamados a reconocer nuestra responsabilidad y a buscar la reconciliación. Las expresiones del formulario se conservan por fidelidad textual.'
$en='These Passion prayers contain historical expressions that must not be understood as a collective accusation against the Jewish people. The Church teaches that the Passion of Christ cannot be imputed indiscriminately to all Jews of that time or to Jews today, and rejects antisemitism (Nostra aetate 4; CCC 597–598). Sinners of every people are called to acknowledge our responsibility and seek reconciliation. The wording of the form is retained for textual fidelity.'
$pt='Estas orações da Paixão contêm expressões históricas que não devem ser entendidas como acusação coletiva contra o povo judeu. A Igreja ensina que a Paixão de Cristo não pode ser imputada indistintamente a todos os judeus daquela época nem aos de hoje e rejeita o antissemitismo (Nostra aetate 4; CIC 597–598). Os pecadores de todos os povos são chamados a reconhecer nossa responsabilidade e buscar a reconciliação. Conserva-se a redação do formulário por fidelidade textual.'
foreach($d in $n.days){
 $d|Add-Member editorialNote ([pscustomobject][ordered]@{es=$es;en=$en;pt=$pt})
 $d|Add-Member editorialNoteBeforePrayer $true
 if($d.dayNumber -eq 1){
  $d.editorialNote.es+=' Se recupera la versión trilingüe de las quince oraciones ya presente en el catálogo antes de la suspensión; la atribución a santa Brígida es tradicional. No se ha identificado la edición ni los traductores exactos del texto importado. La práctica anual tradicional es distinta de esta presentación de nueve días; se repite el conjunto completo cada día. No se reproducen las promesas objeto del Monitum del Santo Oficio del 28-01-1954 (AAS 46, p. 64). El enlace identifica un testigo histórico de la tradición, no la edición literal de estas traducciones.'
  $d.editorialNote.en+=' This restores the trilingual form of the fifteen prayers already in the catalogue before suspension; attribution to Saint Bridget is traditional. The exact edition and translators of the imported text are unidentified. The traditional year-long practice differs from this nine-day presentation; the entire set is repeated daily. The promises addressed in the Holy Office Monitum of 28 January 1954 (AAS 46, p. 64) are not reproduced. The link identifies a historical witness to the tradition, not the exact edition of these translations.'
  $d.editorialNote.pt+=' Recupera-se a versão trilíngue das quinze orações já presente no catálogo antes da suspensão; a atribuição a santa Brígida é tradicional. Não se identificaram a edição nem os tradutores exatos do texto importado. A prática anual tradicional distingue-se desta apresentação de nove dias; repete-se o conjunto integral a cada dia. Não se reproduzem as promessas tratadas pelo Monitum do Santo Ofício de 28/01/1954 (AAS 46, p. 64). O enlace identifica um testemunho histórico da tradição, não a edição literal destas traduções.'
  $d|Add-Member editorialSourceUrl 'https://archive.org/details/fifteenosotherpr00caxtuoft'
 }
}
Assert (($n.days.dayNumber -join ',') -ceq ($cur.days.dayNumber -join ',')) '143 historical dayNumbers'
for($i=0;$i -lt 9;$i++){
 $a=$old.days[$i];$b=$n.days[$i]
 foreach($p in $a.PSObject.Properties){Assert ((Json $p.Value) -ceq (Json $b.($p.Name))) "143 $i field $($p.Name)"}
 foreach($l in 'es','en','pt'){Assert ($b.prayer.$l -ceq $a.prayer.$l -and $b.meditation.$l -ceq $a.meditation.$l -and $b.prayer.$l -ceq $b.meditation.$l -and $cur.days[$i].prayer.$l -ceq '') "143 $i $l body"}
}
$b127=Read-Text $alt127|ConvertFrom-Json
$a127=Read-Text "$root/127.json"|ConvertFrom-Json
$r127=Read-Text $alt127|ConvertFrom-Json
$changed=@()
for($i=0;$i -lt 9;$i++){foreach($l in 'es','en','pt'){if($r127.days[$i].editorialNote.$l -cne $a127.days[$i].editorialNote.$l){$changed+=("$($i+1):$l");$r127.days[$i].editorialNote.$l=$a127.days[$i].editorialNote.$l}}}
Assert (($changed -join ',') -ceq '1:es,1:en,1:pt,2:es,2:en,2:pt' -and (Json $r127) -ceq (Json $a127)) '127 note-only exact reversal'
$new143=(Json $n)+[char]10
$new127=Read-Text $alt127
$hashes=@{'143'=Hash-Text $new143;'127'=Hash-Text $new127}
Assert ($hashes['127'] -ceq '3a40ce56c26c2c5e98baa9ac1438c21b0dfc06702c96b3b2315d147198d65f1c') '127 unchanged candidate bytes'
$id143='novena-a-santa-brigida-de-suecia'
$indexRaw=Read-Text $ip
$ix=[regex]::Matches($indexRaw,'\{"id":"'+[regex]::Escape($id143)+'",.*?"dayNumbers":\[[0-9,]+\]\}')
Assert ($ix.Count -eq 1) '143 index'
$ixOld=$ix[0].Value
$ixNew=$ixOld|ConvertFrom-Json
Assert (($ixNew.tags -join ',') -ceq 'pastoral_review,editorial_suspended') '143 suspension tags'
$ixNew.tags=@('pastoral_review')
$ixNew.patron.pt='Copadroeira da Europa, padroeira da Suécia, das viúvas e da boa morte'
$ixNew.description=[pscustomobject][ordered]@{es='Quince oraciones de la Pasión atribuidas tradicionalmente a santa Brígida, repetidas durante nueve días. La práctica anual tradicional es distinta. Texto recuperado del catálogo anterior, con contexto doctrinal separado y sin las promesas atribuidas.';en='Fifteen Passion prayers traditionally attributed to Saint Bridget, repeated for nine days. The traditional year-long practice is distinct. The previous catalogue text is restored with separate doctrinal context and without the attributed promises.';pt='Quinze orações da Paixão tradicionalmente atribuídas a santa Brígida, repetidas durante nove dias. A prática anual tradicional é distinta. Recupera-se o texto anterior do catálogo, com contexto doutrinal separado e sem as promessas atribuídas.'}
$indexNew=Replace-One $indexRaw $ixOld (Json $ixNew)
$provRaw=Read-Text $pp
$pr=[regex]::Matches($provRaw,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($id143)+'",.*?^  \}(?=,?\r?$)')
Assert ($pr.Count -eq 1) '143 provenance'
$prOld=$pr[0].Value
$p=$prOld|ConvertFrom-Json
$p.status='pastoral_review'
$p.origin=[pscustomobject][ordered]@{es='Quince oraciones de la Pasión, de atribución tradicional a santa Brígida. Se recupera la forma trilingüe importada anterior a la suspensión (blob 5c432cb8); edición exacta, traductores y permisos sin identificar. El testigo de Caxton documenta la tradición, no la literalidad de estas traducciones.';en='Fifteen Passion prayers traditionally attributed to Saint Bridget. The previously imported trilingual form is restored (blob 5c432cb8); exact edition, translators and permissions are unidentified. The Caxton witness documents the tradition, not the precise wording of these translations.';pt='Quinze orações da Paixão tradicionalmente atribuídas a santa Brígida. Recupera-se a forma trilíngue importada anterior à suspensão (blob 5c432cb8); edição exata, tradutores e permissões não identificados. O testemunho de Caxton documenta a tradição, não a literalidade destas traduções.'}
$p.history.es=$p.history.es.Split(@(' Decisión 2026-12-09:'),[StringSplitOptions]::None)[0]+' El 11-12-2026 se recupera el formulario previo, conservando identidad y progreso; se mantiene contexto doctrinal antes de cada jornada.'
$p.history.en=$p.history.en.Split(@(' Decision 2026-12-09:'),[StringSplitOptions]::None)[0]+' On 11 December 2026 the previous form is restored, preserving identity and progress, with doctrinal context before each day.'
$p.history.pt=$p.history.pt.Split(@(' Decisão 2026-12-09:'),[StringSplitOptions]::None)[0]+' Em 11/12/2026 recupera-se o formulário anterior, conservando identidade e progresso, com contexto doutrinal antes de cada dia.'
$p.pastoralNote=[pscustomobject][ordered]@{es=$es;en=$en;pt=$pt}
$p.sources=@($p.sources)+@('https://www.christianunity.va/content/unitacristiani/en/commissione-per-i-rapporti-religiosi-con-l-ebraismo/nostra-aetate-n--4/en.html','https://www.vatican.va/content/dam/wss/archive/compendium_ccc/documents/archive_2005_compendium-ccc_en.html')
Assert ($p.promise.kind -ceq 'NONE') '143 promise'
$prNew=((ConvertTo-Json -InputObject $p -Depth 40) -split '\r?\n'|ForEach-Object {'  '+$_}) -join [char]10
$provNew=Replace-One $provRaw $prOld $prNew
$fi=Read-Text $fp
$m=@(Import-Csv $mp -Encoding UTF8)
Assert ($m.Count -eq 792) 'Matrix count'
foreach($num in '143','127'){
 $fi=Replace-One $fi $oldHashes[$num] $hashes[$num]
 $rows=@($m|Where-Object archivo -eq "$num.json")
 Assert ($rows.Count -eq 3) "Matrix $num"
 foreach($row in $rows){
  Assert ($row.sha256_candidato -ceq $oldHashes[$num] -and $row.verificado_integral -ceq 'no_certificado') "Matrix base $num"
  $row.sha256_candidato=$hashes[$num]
  if($num -eq '143'){
   Assert ($row.estado_trabajo -ceq 'suspendida') '143 prior disposition'
   $row.estado_trabajo='variante_documentada_pendiente_cotejo_integral'
   $row.prayer_no_vacios='9';$row.prayer_distintos='1'
   $row.origen_registrado=$p.origin.($row.idioma)
   $row.fuentes_registradas=$p.sources -join ' ; '
   $row.accion_siguiente='Reactivación del texto previo por decisión de Jose (11-12-2026), 27 pares exactos al blob 5c432cb8, contexto doctrinal previo diario. Edición/traductores/permiso pendientes de cotejo; no nuevo imprimatur. Raccolta queda alternativa inactiva.'
  }else{$row.accion_siguiente+=' | G1 M7/M8/L1: seis notas D1/D2 precisadas; cuerpos intactos; decisión y derechos pendientes.'}
 }
}
$updates=@{}
$updates["$root/143.json"]=$new143
$updates["$root/127.json"]=$new127
$updates[$ip]=$indexNew
$updates[$pp]=$provNew
$updates[$fp]=$fi
$updates[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join [char]10)+[char]10
if($Apply){foreach($path in $updates.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $path),$updates[$path],$u)}}
"143 $($hashes['143']); 127 $($hashes['127']); matrix $(Hash-Text $updates[$mp]); PASS Apply=$Apply; 27 original 143 pairs, 27 untouched 127 pairs; only six matrix rows; 232 untouched."
