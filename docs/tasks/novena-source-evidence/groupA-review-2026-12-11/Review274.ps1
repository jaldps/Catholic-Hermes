param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$root='app/src/main/assets/novenas'
$base='../audit-staging/groupA-coordinator-ecb91c86/274-candidate.json'
$dest='docs/tasks/novena-restoration-r2-candidates/274-paredes-1869-annotated.json'
$csv='docs/tasks/novena-source-evidence/groupA-review-2026-12-11/274-day-evidence.csv'
function Assert($ok,$msg){if(!$ok){throw $msg}}
function Sha($s){([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}
function Json($o){ConvertTo-Json -InputObject $o -Depth 40 -Compress}
function Replace-One($s,$a,$b){
 Assert ([regex]::Matches($s,[regex]::Escape($a)).Count -eq 1) "translation anchor: $a"
 $s.Replace($a,$b)
}
Assert ((Get-FileHash $base).Hash -eq '25C36EE6C41C808AAEB6E389370B9C7107E62CDBFC76B2D68F052DDBB836390E') '274 candidate source hash'
Assert ((git hash-object $base).Trim() -ceq (git rev-parse 'ecb91c86:docs/tasks/novena-alternativas-grupoA/274-candidate.json').Trim()) '274 Git source blob'
Assert ((Get-FileHash "$root/274.json").Hash -eq '3CB83473212888C1663D3C67FA0B6D8F2F9BB68891B248AE4E13484824F44A00') '274 active untouched'
$a=Get-Content $base -Raw -Encoding UTF8|ConvertFrom-Json
$b=Get-Content $base -Raw -Encoding UTF8|ConvertFrom-Json
Assert (($a.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') 'day sequence'
$s1='Edición histórica atribuida en portada al P. Antonio de Paredes, S.I., Aguascalientes, reimpresión de Higinio Aleriano, 1869, pp. 10–32; ejemplar BH FG 3549. Se modernizan ortografía y erratas según la transcripción del facsímil. Las indicaciones de uso y el prólogo (pp. 3–10) son introductorios, no oraciones diarias; el impreso termina con Laus Deo. Los bloques comunes, incluida la Oración breve final, se ofrecen cada día; los rótulos de contrición y oración común son editoriales. El impreso contiene una laguna entre pp. 16–17, señalada sin completarla. La rúbrica de tres Padrenuestros y tres Avemarías con gloria Patri se conserva sin resolver cuántos Glorias. La edición menciona la fiesta histórica el 17 de octubre; el calendario actual la celebra el 16. No se afirma licencia eclesiástica del impreso ni se garantiza la solución de deudas.'
$s2='Historical edition attributed on its title page to Fr Antonio de Paredes, S.J., Aguascalientes, Higinio Aleriano reprint, 1869, pp. 10–32; copy BH FG 3549. Our translation follows the modernized Spanish transcription of the facsimile. The prologue and instructions (pp. 3–10) introduce the novena; the book ends with Laus Deo. Common prayers, including the final short prayer, are supplied each day; the contrition and common-prayer headings are editorial. The gap in the print between pp. 16–17 is marked, not supplied. The number of Glory Bes in the rubric remains uncertain. The historic feast date is 17 October; the current calendar is 16 October. No ecclesiastical licence for the edition or guaranteed debt relief is claimed.'
$s3='Edição histórica atribuída na folha de rosto ao Pe. Antonio de Paredes, S.I., Aguascalientes, reimpressão de Higinio Aleriano, 1869, pp. 10–32; exemplar BH FG 3549. Tradução própria da transcrição espanhola modernizada do fac-símile. O prólogo e as instruções (pp. 3–10) são introdutórios; o impresso termina com Laus Deo. As orações comuns, inclusive a oração breve final, são oferecidas diariamente; os títulos do ato de contrição e da oração comum são editoriais. A lacuna do impresso entre pp. 16–17 é assinalada sem preenchê-la. A quantidade de Glórias da rubrica permanece incerta. A festa histórica era em 17 de outubro; o calendário atual a celebra no dia 16. Não se afirma licença eclesiástica da edição nem se garante solução das dívidas.'
$contexts=[ordered]@{
 es='Las expresiones sobre deudas espirituales y los montes de piedad (instituciones históricas de crédito caritativo) son imágenes devocionales, no una compraventa de la gracia. La intercesión no sustituye la responsabilidad económica, la ayuda profesional ni la confianza en Dios. Los relatos del crucifijo y las expresiones de época se conservan como tradición hagiográfica, no como promesa obligatoria. La unidad de los cristianos y la conversión se buscan mediante la caridad y el respeto de la libertad religiosa (CEC 817–822, 2106).'
 en='The language of spiritual debts and Mounts of Piety (historic charitable lending institutions) is a devotional metaphor, not a transaction for grace. Intercession does not replace financial responsibility, appropriate advice or trust in God. The account of the crucifix and period language are retained as hagiographic tradition, not a binding promise. Christian unity and conversion are pursued through charity and respect for religious freedom (CCC 817–822, 2106).'
 pt='A linguagem das dívidas espirituais e dos montes de piedade (instituições históricas de crédito caritativo) é imagem devocional, não compra da graça. A intercessão não substitui a responsabilidade financeira, a orientação adequada nem a confiança em Deus. O relato do crucifixo e a linguagem de época são conservados como tradição hagiográfica, não promessa obrigatória. A unidade dos cristãos e a conversão se buscam com caridade e respeito à liberdade religiosa (CIC 817–822, 2106).'
}
$specific=@{
 '2'=@('La referencia al voto conyugal es una narración histórica; no impone esa práctica a todos los matrimonios.','The account of the marital vow is historical; it does not impose that practice on every marriage.','O relato do voto conjugal é histórico; não impõe essa prática a todos os matrimônios.')
 '5'=@('La expresión sobre el purgatorio pertenece al registro histórico: la esperanza cristiana es la unión definitiva con Dios; el purgatorio es purificación de quienes mueren en su gracia (CEC 1030–1031).','The historical wording about purgatory is not the ultimate goal of Christian hope: purgatory is purification of those who die in the grace of God on their way to heaven (CCC 1030–1031).','A expressão histórica sobre o purgatório não é o fim último da esperança cristã: o purgatório é purificação dos que morrem na graça de Deus, a caminho do céu (CIC 1030–1031).')
 '6'=@('La penitencia histórica no obliga a lesionarse, usar cilicios o poner en riesgo la salud; se vive prudentemente en oración, caridad y renuncia. Cristo es la fuente de todo mérito y gracia (CEC 1434, 2008–2011, 2288).','Historical penance does not require bodily injury, hair shirts or risking health; it is lived prudently in prayer, charity and self-denial. Christ is the source of every merit and grace (CCC 1434, 2008–2011, 2288).','A penitência histórica não exige ferir o corpo, usar cilícios ou pôr em risco a saúde; vive-se prudentemente na oração, caridade e renúncia. Cristo é a fonte de todo mérito e graça (CIC 1434, 2008–2011, 2288).')
 '7'=@('El episodio de los tres espíritus es tradición hagiográfica. No permite diagnosticar una causa sobrenatural del sufrimiento ni rechazar atención médica o psicológica (CEC 1673).','The account of the three spirits belongs to hagiographic tradition. It cannot diagnose a supernatural cause of suffering or justify refusing medical or psychological care (CCC 1673).','O episódio dos três espíritos pertence à tradição hagiográfica. Não permite diagnosticar uma causa sobrenatural do sofrimento nem recusar cuidados médicos ou psicológicos (CIC 1673).')
 '8'=@('«Redentora» se usa en sentido figurado de ayuda material; solo Cristo es el Redentor. El «libelo de repudio» es una metáfora de renuncia a las glorias mundanas.','Redeemer is figurative language for material relief; Christ alone is the Redeemer. The bill of divorce is a metaphor for renouncing worldly glory.','Redentora é linguagem figurada para o auxílio material; só Cristo é o Redentor. O libelo de repúdio é metáfora da renúncia às glórias mundanas.')
}
$evidence=@()
foreach($d in $b.days){
 $idx=$d.dayNumber-1
 $old=$a.days[$idx]
 $d.prayer.en=Replace-One $d.prayer.en 'in which I wish to preserve myself until death' 'in which I wish to remain until death'
 $d.prayer.en=Replace-One $d.prayer.en 'mounts of piety' 'Mounts of Piety'
 $d.prayer.en=Replace-One $d.prayer.en 'for which your justice prosecutes them' 'for which your justice enforces its claim against them'
 $d.prayer.pt=Replace-One $d.prayer.pt 'na qual desejo preservar-me até a morte' 'na qual desejo permanecer até a morte'
 $d.prayer.pt=Replace-One $d.prayer.pt 'pelas quais a vossa justiça os executa' 'pelas quais a vossa justiça lhes exige satisfação'
 switch($d.dayNumber){
  1{$d.prayer.pt=Replace-One $d.prayer.pt 'prevenida por Deus com bênçãos de doçura' 'favorecida de antemão por Deus com bênçãos de doçura'}
  2{
   $d.prayer.en=Replace-One $d.prayer.en 'bound yourself to her by a vow' 'bound yourself to chastity by a vow'
   $d.prayer.pt=Replace-One $d.prayer.pt 'te obrigaste a ela com voto' 'te obrigaste à castidade por um voto'
  }
  3{$d.prayer.en=Replace-One $d.prayer.en 'Since you have my cares present' 'Since my cares are present to you'}
  4{
   $d.prayer.en=Replace-One $d.prayer.en 'for with these it is enough for my remedy' 'for these suffice for my relief'
   $d.prayer.pt=Replace-One $d.prayer.pt 'Santa benignísima' 'Santa benigníssima'
   $d.prayer.pt=Replace-One $d.prayer.pt 'pois com estas me basta para o meu remédio' 'pois estas me bastam para o meu remédio'
  }
  6{
   $d.prayer.en=Replace-One $d.prayer.en 'bastard affection' 'unworthy affection'
   $d.prayer.pt=Replace-One $d.prayer.pt 'afeto bastardo' 'afeto ilegítimo'
  }
  7{$d.prayer.pt=Replace-One $d.prayer.pt 'sentindo que a tua compaixão' 'ressentindo-se de que a tua compaixão'}
  8{$d.prayer.en=Replace-One $d.prayer.en 'giving a bill of repudiation to worldly glories' 'giving a bill of divorce to worldly glories'}
 }
 $note=[ordered]@{}
 $i=0
 foreach($l in 'es','en','pt'){
  $p=$d.prayer.$l -split '\n\s*\n'
  $oldP=$old.prayer.$l -split '\n\s*\n'
  Assert ($p.Count -eq 12 -and $oldP.Count -eq 12) "274 D$($d.dayNumber) $l paragraph count"
  Assert ($d.meditation.$l -ceq '' -and $d.intentionGuidance.$l -ceq '') '274 blank nonprayer fields'
  if($l -eq 'es'){Assert ($d.prayer.es -ceq $old.prayer.es) '274 ES unmodified'}
  $note[$l]=$contexts[$l]
  if($d.dayNumber -eq 1){$note[$l]=@($s1,$s2,$s3)[$i]+' '+$note[$l]}
  if($specific.ContainsKey([string]$d.dayNumber)){$note[$l]+=' '+$specific[[string]$d.dayNumber][$i]}
  $evidence+=[pscustomobject]@{day=$d.dayNumber;language=$l;source_prayer_sha256=Sha $old.prayer.$l;candidate_prayer_sha256=Sha $d.prayer.$l;source_proper_sha256=Sha $oldP[5];candidate_proper_sha256=Sha $p[5];paragraphs=12;editorial_note_before_prayer=$true}
  $i++
 }
 $d|Add-Member editorialNote ([pscustomobject]$note)
 $d|Add-Member editorialNoteBeforePrayer $true
 if($d.dayNumber -eq 1){$d|Add-Member editorialSourceUrl 'https://books.google.com/books?id=LXWQW2PNjKEC'}
}
foreach($l in 'es','en','pt'){
 $p0=$b.days[0].prayer.$l -split '\n\s*\n'
 $proper=@()
 foreach($d in $b.days){
  $p=$d.prayer.$l -split '\n\s*\n'
  $proper+=$p[5]
  foreach($i in (0..11|Where-Object {$_ -ne 5})){Assert ($p[$i] -ceq $p0[$i]) "274 $l common $i"}
  Assert ($p[7] -match '\[… .+ …\]') "274 $l explicit gap"
 }
 Assert (@($proper|Sort-Object -Unique).Count -eq 9) "274 $l nine propers"
}
# Verify the only changed fields are the declared translation strings and notes.
for($i=0;$i -lt 9;$i++){
 foreach($k in 'dayNumber','theme','scripture','meditation','intentionGuidance'){
  Assert ((Json $a.days[$i].$k) -ceq (Json $b.days[$i].$k)) "274 D$($i+1) $k"
 }
}
$raw=(Json $b)+[char]10
if($Apply){
 [IO.File]::WriteAllText((Join-Path (Get-Location).Path $dest),$raw,$u)
 [IO.File]::WriteAllText((Join-Path (Get-Location).Path $csv),(($evidence|ConvertTo-Csv -NoTypeInformation)-join [char]10)+[char]10,$u)
}
"PASS 274 candidate only, SHA $(Sha $raw); 27 rows; all ES retained; 11 common paragraphs per language exact; nine proper paragraphs per language; no active file changed; Apply=$Apply"
