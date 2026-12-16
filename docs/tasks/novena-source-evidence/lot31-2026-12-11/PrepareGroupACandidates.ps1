param([switch]$Apply)
$ErrorActionPreference = 'Stop'
$utf8 = New-Object Text.UTF8Encoding($false)
$base = 'ecb91c86'
$folder = 'docs/tasks/novena-restoration-r2-candidates'
$evidence = 'docs/tasks/novena-source-evidence/lot31-2026-12-11'
function Sha([string]$s) { $h=[Security.Cryptography.SHA256]::Create(); try { ([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant() } finally {$h.Dispose()} }
function Json($o) { $o | ConvertTo-Json -Depth 15 -Compress }
function Localized($es,$en,$pt) { [pscustomobject][ordered]@{es=$es;en=$en;pt=$pt} }
function AddNotes($d,$note,$url) {
    $d | Add-Member -NotePropertyName editorialNote -NotePropertyValue $note
    $d | Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
    if ($url) { $d | Add-Member -NotePropertyName editorialSourceUrl -NotePropertyValue $url }
}
function ReadCandidate($id,$blob) {
    $path = "${base}:docs/tasks/novena-alternativas-grupoA/$id-candidate.json"
    if ((git rev-parse $path) -ne $blob -or $LASTEXITCODE) { throw "Wrong source $id" }
    $raw = git show $path | Out-String
    if ($LASTEXITCODE) { throw "Read failed $id" }
    $o = $raw | ConvertFrom-Json
    if ($o.days.Count -ne 9) { throw 'Day count' }
    $o
}
function FixOnce([string]$s,[string]$old,[string]$new) {
    if ([regex]::Matches($s,[regex]::Escape($old)).Count -ne 1) { throw "Unexpected correction count $old" }
    $s.Replace($old,$new)
}
function Paragraphs($s) { $s -split '\n\n' }
$source270 = ReadCandidate '270' '5ec98c96ec122cb85e9fafb1a5c62fd8d1f270fc'
$source272 = ReadCandidate '272' 'ba9151404f3582e6a3ab7665b4491198ec1f13dd'
$a = (Json $source270) | ConvertFrom-Json
$b = (Json $source272) | ConvertFrom-Json
$b.days[0].prayer.es = FixOnce $b.days[0].prayer.es 'la esclava de Señor' 'la esclava del Señor'
$b.days[5].prayer.es = FixOnce $b.days[5].prayer.es 'se me fugo' 'se me fugó'
$b.days[5].prayer.es = FixOnce $b.days[5].prayer.es 'Que a nuestros Señor o se le regalan las sobras' 'Que a nuestro Señor no se le regalan las sobras'
$common270 = Localized 'La oración preparatoria aparece abreviada respecto de la edición de 2025, con una puntuación anómala. No consta si fue una abreviación deliberada o un error editorial; se conserva la versión de 2026 sin completarla. Los extractos de Mater Populi fidelis pertenecen a la nota doctrinal del Dicasterio para la Doctrina de la Fe (4-11-2025), aprobada por León XIV; se mantiene el encabezado impreso sin atribuirle la autoría personal. La intercesión de María depende de Cristo y no garantiza resultados.' 'The preparatory prayer is shorter than in the 2025 edition and has unusual punctuation. Whether the shortening was intentional or an editorial error is unknown; the 2026 wording is retained without additions. The extracts from Mater Populi fidelis are from the doctrinal note of the Dicastery for the Doctrine of the Faith (4 November 2025), approved by Leo XIV; the printed heading is retained without attributing personal authorship to him. Mary''s intercession depends on Christ and does not guarantee outcomes.' 'A oração preparatória está abreviada em relação à edição de 2025, com pontuação anômala. Não se sabe se a abreviação foi intencional ou um erro editorial; conserva-se a redação de 2026 sem acréscimos. Os trechos de Mater Populi fidelis pertencem à nota doutrinal do Dicastério para a Doutrina da Fé (4-11-2025), aprovada por Leão XIV; conserva-se o título impresso sem lhe atribuir autoria pessoal. A intercessão de Maria depende de Cristo e não garante resultados.'
$common272 = Localized 'Las promesas de esta devoción popular no son una garantía de favores ni palabras evangélicas verificadas. La oración confía las peticiones a la voluntad de Dios; la gracia no se compra y la falta de un resultado no demuestra falta de fe.' 'The promises in this popular devotion are not guarantees of favors or verified words of the Gospel. Prayer entrusts requests to God''s will; grace cannot be bought, and an unanswered request does not prove a lack of faith.' 'As promessas desta devoção popular não são garantia de favores nem palavras evangélicas verificadas. A oração confia os pedidos à vontade de Deus; a graça não se compra, e um pedido não atendido não demonstra falta de fé.'
$intro270 = Localized 'Candidato: novena de Suyapa, 279.º aniversario del hallazgo (2026), lema de portada «¡Donde María está, renace la paz!», presentación de Mons. José Vicente Nácher Tatay, C.M. Fuente: folleto Suyapa Medios aportado por Jose. Las traducciones EN/PT, incluidas las lecturas, son propias del expediente, no versiones bíblicas oficiales. No se identifica la traducción bíblica ES. Se repiten apertura y cierre mariano los nueve días; la rúbrica de las tres oraciones comunes permanece en su lugar. No se ha inspeccionado permiso documental.' 'Candidate: Suyapa novena, 279th anniversary of the discovery (2026), cover motto about peace renewed where Mary is present, introduction by Archbishop José Vicente Nácher Tatay, C.M. Source: Suyapa Medios booklet supplied by Jose. The English and Portuguese translations, including the readings, are the dossier’’s own translations, not official Bible versions. The Spanish Bible version is unidentified. Opening and Marian closing prayers recur all nine days; the rubric for the three common prayers remains in place. Documentary permission has not been inspected.' 'Candidata: novena de Suyapa, 279.º aniversário do achado (2026), lema da capa sobre a paz que renasce onde Maria está, apresentação de Dom José Vicente Nácher Tatay, C.M. Fonte: folheto Suyapa Medios fornecido por Jose. As traduções EN/PT, inclusive das leituras, são próprias do expediente, não versões bíblicas oficiais. Não se identifica a versão bíblica ES. A abertura e o encerramento mariano repetem-se nos nove dias; a rubrica das três orações comuns permanece no lugar. Não se inspecionou autorização documental.'
$intro272 = Localized 'Candidato de la novena bíblica al Divino Niño Jesús, blog del 7-7-2013; autor y edición impresa no identificados. Otra recensión, distinta de la instalada. Traducciones EN/PT propias del expediente, también las lecturas; versión bíblica ES no identificada. Tres erratas ES adicionales corregidas según la crítica; los gozos y el cierre se repiten cada día según la remisión de la fuente. No se ha inspeccionado permiso documental.' 'Candidate from the biblical novena to the Divine Child Jesus, blog dated 7 July 2013; author and printed edition unidentified. A different recension from the installed one. English and Portuguese translations, including the readings, are the dossier’’s own; the Spanish Bible version is unidentified. Three additional Spanish misprints corrected following the review; the verses and closing prayers recur daily as directed by the source. Documentary permission has not been inspected.' 'Candidata da novena bíblica ao Divino Menino Jesus, blog de 7-7-2013; autor e edição impressa não identificados. Outra recensão, distinta da instalada. Traduções EN/PT próprias do expediente, inclusive as leituras; versão bíblica ES não identificada. Três erratas adicionais em ES corrigidas conforme a crítica; os gozos e o encerramento repetem-se diariamente segundo a remissão da fonte. Não se inspecionou autorização documental.'
$s270 = @{
    7 = (Localized 'La reflexión y peticiones de la p. 16 se asignan al día 7 por su correspondencia con la lectura de la p. 17, inferencia respaldada por la crítica; no se altera su texto.' 'The reflection and petitions on p. 16 are assigned to day 7 because they match the reading on p. 17, an inference supported by the review; their wording is unchanged.' 'A reflexão e as preces da p. 16 são atribuídas ao dia 7 por corresponderem à leitura da p. 17, inferência respaldada pela crítica; seu texto permanece intacto.')
    8 = (Localized 'El lenguaje sobre jóvenes y drogas es el del folleto. Las personas que viven con una adicción merecen dignidad, acompañamiento y atención profesional; la oración no reemplaza el tratamiento.' 'The booklet’’s language about young people and drugs is retained. People living with addiction deserve dignity, support and professional care; prayer does not replace treatment.' 'Conserva-se a linguagem do folheto sobre jovens e drogas. Pessoas que vivem com dependência merecem dignidade, acompanhamento e atenção profissional; a oração não substitui tratamento.')
}
$s272 = @{
    5 = (Localized 'Se conserva la lectura dudosa «mareada humana»; EN/PT mantienen la interpretación contextual de una multitud que vuelve a llenar el templo, sin afirmar una enmienda del original. Las cifras y fechas del relato no se han verificado aquí.' 'The uncertain Spanish reading mareada humana is retained. English and Portuguese retain the contextual interpretation of a crowd refilling the temple, without asserting a correction of the source. The account’’s figures and dates have not been verified here.' 'Conserva-se a leitura espanhola duvidosa mareada humana. EN/PT mantêm a interpretação contextual de uma multidão que volta a encher o templo, sem afirmar emenda do original. As cifras e datas do relato não foram verificadas aqui.')
    6 = (Localized 'El relato de la limosna y la pérdida de dinero pertenece a la tradición popular, no establece una relación causal comprobada ni una obligación de pagar por favores. No se debe culpabilizar a quien sufre pérdidas.' 'The account of almsgiving and lost money is popular tradition; it establishes neither a proven causal link nor an obligation to pay for favors. People experiencing losses should not be blamed.' 'O relato da esmola e da perda de dinheiro pertence à tradição popular; não estabelece nexo causal comprovado nem obrigação de pagar por favores. Não se deve culpabilizar quem sofre perdas.')
    8 = (Localized 'La curación narrada es un testimonio devocional cuya comprobación eclesiástica no se acredita; no es una promesa de curación ni sustituye la asistencia médica.' 'The healing story is a devotional testimony for which ecclesiastical verification has not been established; it is not a promise of healing and does not replace medical care.' 'A cura narrada é um testemunho devocional cuja comprovação eclesiástica não foi acreditada; não é promessa de cura nem substitui assistência médica.')
    9 = (Localized 'Los relatos sobre limosna, desgracias familiares y curación son testimonios populares: no prueban causalidad, no permiten culpar a familias que sufren ni prometen curación. La caridad es gratuita y la oración no sustituye atención médica o apoyo familiar adecuado.' 'The accounts of almsgiving, family misfortune and healing are popular testimonies: they do not prove causation, justify blaming suffering families or promise healing. Charity is freely given, and prayer does not replace medical care or appropriate family support.' 'Os relatos de esmola, desgraças familiares e cura são testemunhos populares: não provam causalidade, não permitem culpar famílias que sofrem nem prometem cura. A caridade é gratuita, e a oração não substitui assistência médica ou apoio familiar adequado.')
}
function Compose($common,$intro,$specific,$day) {
    $note = Localized '' '' ''
    foreach($lang in 'es','en','pt') { $pieces=@(); if ($day -eq 1) {$pieces+=$intro.$lang}; $pieces+=$common.$lang; if($specific.ContainsKey($day)) {$pieces+=$specific[$day].$lang}; $note.$lang=$pieces -join ' ' }
    $note
}
for($i=0;$i -lt 9;$i++) {
    $d=$i+1
    $url270=$null; $url272=$null
    if($d -eq 1){$url270='https://www.yumpu.com/es/document/view/70905429/novena-suyapa-2026';$url272='https://novenadeldivinoniniojesus.blogspot.com/2013/07/credo.html'}
    AddNotes $a.days[$i] (Compose $common270 $intro270 $s270 $d) $url270
    AddNotes $b.days[$i] (Compose $common272 $intro272 $s272 $d) $url272
}
$records = @()
foreach($item in @(@{id='270';source=$source270;candidate=$a;name='270-suyapa-2026-annotated.json';prefix=7;suffix=11},@{id='272';source=$source272;candidate=$b;name='272-divino-nino-biblical-annotated.json';prefix=11;suffix=19})) {
    $source=$item.source; $candidate=$item.candidate; $id=$item.id
    for($i=0;$i -lt 9;$i++) {
        $old=$source.days[$i];$new=$candidate.days[$i];$d=$i+1
        if($old.dayNumber -ne $d -or $new.dayNumber -ne $d){throw 'Day number mismatch'}
        foreach($key in 'theme','scripture','meditation','intentionGuidance'){if((Json $old.$key) -cne (Json $new.$key)){throw "Changed $key $id $d"}}
        foreach($lang in 'es','en','pt'){
            $expected=$old.prayer.$lang
            if($id -eq '272' -and $lang -eq 'es'){
                if($d -eq 1){$expected=FixOnce $expected 'la esclava de Señor' 'la esclava del Señor'}
                if($d -eq 6){$expected=FixOnce $expected 'se me fugo' 'se me fugó';$expected=FixOnce $expected 'Que a nuestros Señor o se le regalan las sobras' 'Que a nuestro Señor no se le regalan las sobras'}
            }
            if($new.prayer.$lang -cne $expected -or !$new.editorialNote.$lang -or !$new.editorialNoteBeforePrayer){throw "Unexpected body or notes $id $d $lang"}
            $p=@(Paragraphs $new.prayer.$lang); $p1=@(Paragraphs $candidate.days[0].prayer.$lang)
            if($p.Count -ne @(Paragraphs $old.prayer.$lang).Count -or $p.Count -ne @(Paragraphs $new.prayer.es).Count){throw "Paragraph count $id $d $lang"}
            if(($p | Select-Object -First $item.prefix) -join "`n`n" -cne (($p1 | Select-Object -First $item.prefix) -join "`n`n")){throw "Common opening $id $d $lang"}
            if(($p | Select-Object -Last $item.suffix) -join "`n`n" -cne (($p1 | Select-Object -Last $item.suffix) -join "`n`n")){throw "Common closing $id $d $lang"}
            $records += [pscustomobject][ordered]@{id=$id;day=$d;lang=$lang;paragraphs=$p.Count;source_sha256=(Sha $old.prayer.$lang);candidate_sha256=(Sha $new.prayer.$lang);changed=($old.prayer.$lang -cne $new.prayer.$lang);note_sha256=(Sha $new.editorialNote.$lang)}
        }
    }
    $serialized=(Json $candidate)+"`n"
    if((Json ($serialized | ConvertFrom-Json)) -cne (Json $candidate)){throw 'Roundtrip failed'}
    $item.serialized=$serialized
    Write-Host "$id candidate SHA=$(Sha $serialized)"
    if($Apply -and (Test-Path "$folder/$($item.name)")){throw 'Candidate already exists'}
    $item | Out-Null
    if($id -eq '270'){$out270=$serialized}else{$out272=$serialized}
}
if($records.Count -ne 54 -or @($records | Where-Object changed -eq $true).Count -ne 2){throw 'Unexpected total body edits'}
$csv=($records | ConvertTo-Csv -NoTypeInformation) -join "`n"; $csv+="`n"
Write-Host "54 day-language rows; 52 exact prayer bodies; two ES bodies corrected at 3 loci; 54 separate notes; evidence SHA=$(Sha $csv)"
if($Apply){
    if(Test-Path "$evidence/day-hashes.csv"){throw 'Evidence already exists'}
    foreach($entry in @(@("$folder/270-suyapa-2026-annotated.json",$out270),@("$folder/272-divino-nino-biblical-annotated.json",$out272),@("$evidence/day-hashes.csv",$csv))){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $entry[0]),$entry[1],$utf8)}
}
