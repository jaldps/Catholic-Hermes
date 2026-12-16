$ErrorActionPreference='Stop'
Invoke-Expression ((Get-Content ../audit-staging/Phase3-Lot08.ps1 -Encoding UTF8 -TotalCount 47) -join "`n")
$stage='../audit-staging/worker10-review-lot23-ordinary'
$spec=Import-Csv "$stage/hashes.csv" -Encoding UTF8
$hammer='https://archive.org/download/MaryHelpOfChristians/page/n281.jpg'
$raccolta='https://archive.org/download/theraccoltaorcol00unknuoft/page/n73.jpg'
$upi='https://www.upi.com/Archives/1982/08/14/Mother-Teresa-leads-crippled-childen-from-west-Beirut/6869398145600/'
$changes=0
foreach($r in $spec){
 $n=$r.id;$p="$root/$n.json";Check ((Get-FileHash $p).Hash.ToLowerInvariant() -ceq $r.base_sha256) "base $n"
 $a=(ReadText $p)|ConvertFrom-Json;$b=(ReadText $p)|ConvertFrom-Json;$c=$null
 if($n -in @('017','193','216')){$cp="$stage/$n-review.json";Check ((Get-FileHash $cp).Hash.ToLowerInvariant() -ceq $r.candidate_sha256) "candidate $n";$c=(ReadText $cp)|ConvertFrom-Json}
 $status=@{};$next=@{};$urls=@();$es='';$en='';$pt='';$noteUrl=$null
 switch($n){
 '017'{
  $urls=@($hammer,'https://www.gutenberg.org/cache/epub/33596/pg33596-images.html');$noteUrl=$hammer
  $es='Restitución delimitada de la súplica común atestiguada por Bonaventure Hammer, Mary, Help of Christians (1909), pp. 244–245; traducción propia del pasaje inglés. Se conserva la intención de la forma local, sin introducir el Amén previo del impreso. Esta edición breve no equivale a las nueve meditaciones, prácticas y letanías de la edición histórica extensa. La intercesión no garantiza curación ni otro resultado. Derechos de la compilación y ratificación pendientes.'
  $en='Partial restoration of the common supplication attested in Bonaventure Hammer, Mary, Help of Christians (1909), pp. 244–245, transcribed from the print. The local petition is preserved without inserting the preceding Amen of the print. This short form is not the full historical edition with nine meditations, practices and litanies. Intercession does not guarantee healing or another result. Rights in the compilation and ratification remain pending.'
  $pt='Reposição delimitada da súplica comum atestada por Bonaventure Hammer, Mary, Help of Christians (1909), pp. 244–245; tradução própria do trecho inglês. Conserva-se a intenção da forma local, sem acrescentar o Amém anterior do impresso. Esta forma breve não equivale às nove meditações, práticas e ladainhas da edição histórica extensa. A intercessão não garante cura nem outro resultado. Direitos da compilação e ratificação pendentes.'
  foreach($l in 'es','en','pt'){$status[$l]='omision_restaurada_local_pendiente_revision';$next[$l]='Súplica común Hammer 1909 p245, dos lectores visuales, EN transcripción ES/PT traducción propia. No equivale a edición extensa. Ratificación y derechos pendientes.'}
 }
 '193'{
  $urls=@($upi);$noteUrl=$upi
  $es='La cifra de 37 niños corresponde a la primera evacuación de Beirut del 14 de agosto de 1982, documentada por UPI. No representa el total de los rescates posteriores. Se corrige únicamente esa cifra; la cita inglesa del día 4 conserva su variante local hasta cotejar la carta primaria. Derechos de la redacción y revisión pendientes.'
  $en='The figure of 37 children refers to the first Beirut evacuation on August 14, 1982, documented by UPI. It does not represent the total of later rescues. Only that number is corrected; the English quotation on day 4 retains its local variant pending comparison with the original letter. Rights in the wording and review remain pending.'
  $pt='O número de 37 crianças refere-se à primeira evacuação de Beirute, em 14 de agosto de 1982, documentada pela UPI. Não representa o total dos resgates posteriores. Corrige-se apenas esse número; a citação inglesa do dia 4 conserva a variante local até o cotejo com a carta original. Direitos da redação e revisão pendentes.'
  foreach($l in 'es','en','pt'){$status[$l]='errata_corregida_pendiente_critica';$next[$l]='D6 cifra histórica contrastada: 37 primera evacuación, no total. D4 EN variante de cita, carta primaria no verificada. Derechos pendientes.'}
 }
 '216'{
  $urls=@($raccolta);$noteUrl=$raccolta
  $es='Restitución del comienzo de la colecta tras Oremos, según Raccolta (1910), n. 56, p. 54: traducción propia del latín que cita Mt 7,7. El resto de la letanía conserva su variante local. La petición expresa confianza en Dios y no una garantía de obtener lo solicitado. No se trasladan las antiguas concesiones de indulgencia al presente. Derechos de la compilación y revisión pendientes.'
  $pt='Reposição do início da coleta após Oremos, segundo a Raccolta (1910), n. 56, p. 54: tradução própria do latim que cita Mt 7,7. O restante da ladainha conserva a variante local. A oração exprime confiança em Deus, não garantia de obter o que se pede. Não se aplicam ao presente as antigas concessões de indulgência. Direitos da compilação e revisão pendentes.'
  foreach($l in 'es','pt'){$status[$l]='omision_restaurada_local_pendiente_revision';$next[$l]='Incipit de colecta Mt7,7, Raccolta 1910 p54 latín cotejado por dos lectores; traducción propia. EN y variante restante intactos.'}
 }
 '200'{
  $urls=@('https://saintmichaelusa.org/1229-st-thomas-becket/');$noteUrl=$urls[0]
  $es='El testigo moderno de Saint Michael Center atribuye esta familia de oración a una religiosa clarisa sin identificarla y contiene una súplica común adicional, con variante de rúbrica para vivos y difuntos. No se incorpora sin fuente reutilizable o permiso. No se ha demostrado la pérdida de nueve oraciones propias.'
  $en='The modern Saint Michael Center witness attributes this prayer family to an unnamed Poor Clare nun and contains an additional common supplication, with a different rubric for the living and departed. It is not inserted without a reusable source or permission. The loss of nine proper prayers has not been established.'
  $pt='O testemunho moderno do Saint Michael Center atribui esta família de oração a uma religiosa clarissa não identificada e contém uma súplica comum adicional, com variante de rubrica para vivos e falecidos. Não se incorpora sem fonte reutilizável ou autorização. Não se demonstrou a perda de nove orações próprias.'
  foreach($l in 'es','en','pt'){$status[$l]='omision_documentada_pendiente_fuente_reutilizable';$next[$l]='SMC documenta hueco común y atribución anónima clarisa; variante de rúbrica. No permiso ni edición reutilizable acreditados.'}
 }
 '030'{
  $urls=@('https://saintmichaelusa.org/goodhealth/');$noteUrl=$urls[0]
  $en='A modern Saint Michael Center witness contains an additional common passage. The different extended forms with three or nine Hail Marys are not automatically interchangeable. No reusable edition or permission for the additional wording has been established, so the local form is preserved. Prayer for health does not guarantee healing or replace medical care.'
  $status.en='omision_documentada_pendiente_fuente_reutilizable';$next.en='SMC corrobora hueco común EN; familias rituales 3/9 AM distintas. No importar sin fuente reutilizable o permiso.'
 }
 '118'{
  $es='El cotejo moderno conserva las mismas palabras con diferencias tipográficas. La repetición del primer coro y la relación con otras formas de nueve coros requieren una decisión de edición; no se sustituye esta forma por la corona de nueve salutaciones ni por las variantes EN/PT.'
  $status.es='variante_documentada_pendiente_decision';$next.es='293 tokens iguales; diferencia tipográfica, no pérdida demostrada. Edición de coros frente a forma común requiere decisión.'
 }
 '240'{
  $urls=@('https://rcdck.org/2021/03/08/what-is-the-holy-cloak-of-st-joseph/');$noteUrl=$urls[0]
  $es='La práctica de treinta días está documentada. El testigo moderno comparado presenta una sección IV y súplicas de los siete dolores y gozos intercaladas en un bloque común. No se ha verificado una edición antigua exacta reutilizable de ese bloque; se conservan las treinta jornadas y las rúbricas locales sin importar pasajes modernos.'
  $en='The thirty-day practice is documented. The compared modern witness contains a section IV and additional supplications of the seven sorrows and joys within a common block. No exact reusable historical edition of that block has been verified; the thirty days and local rubrics are preserved without importing modern passages.'
  $pt='A prática de trinta dias está documentada. O testemunho moderno comparado contém uma seção IV e súplicas dos sete dores e alegrias intercaladas num bloco comum. Não se verificou edição histórica reutilizável exata desse bloco; conservam-se os trinta dias e as rubricas locais, sem importar trechos modernos.'
  foreach($l in 'es','en','pt'){$status[$l]='omision_documentada_pendiente_fuente_reutilizable';$next[$l]='Diferencias intercaladas de bloque común, sección IV y siete dolores/gozos; treinta días acreditados, falta edición exacta reutilizable.'}
 }
 }
 for($i=0;$i -lt $a.days.Count;$i++){
  $x=$a.days[$i];$y=$b.days[$i];Check ($x.dayNumber -eq $i+1) "sequence $n"
  if($c){$z=$c.days[$i];foreach($l in 'es','en','pt'){
   $old=$x.prayer.$l;$new=$z.prayer.$l;Check ($x.meditation.$l -ceq $old -and $z.meditation.$l -ceq $new) "parity $n $l $i"
   $expected=$old
   if($n -eq '017'){
    $anchor=@{es='alcanzasteis la corona de la vida eterna.';en='you gained the crown of eternal life.';pt='alcançastes a coroa da vida eterna.'}[$l]
    $addition=@{es=' Recordad los peligros que nos rodean en este valle de lágrimas e interceded por nosotros en todas nuestras necesidades y adversidades.';en=' Remember the dangers that surround us in this vale of tears, and intercede for us in all our needs and adversities.';pt=' Lembrai-vos dos perigos que nos cercam neste vale de lágrimas e intercedei por nós em todas as nossas necessidades e adversidades.'}[$l]
    Check ([regex]::Matches($old,[regex]::Escape($anchor)).Count -eq 1) '017 anchor';$expected=$old.Replace($anchor,$anchor+$addition)
   }elseif($n -eq '193' -and $i -eq 5){$anchor=@{es='38 niños';en='38 disabled children';pt='38 crianças'}[$l];Check ([regex]::Matches($old,[regex]::Escape($anchor)).Count -eq 1) '193 anchor';$expected=$old.Replace($anchor,$anchor.Replace('38','37'))
   }elseif($n -eq '216' -and $l -in @('es','pt')){
    $intro=@{es='Señor Jesucristo, que dijiste: pedid y recibiréis; buscad y encontraréis; llamad y se os abrirá.';pt='Senhor Jesus Cristo, que dissestes: pedi e recebereis; procurai e encontrareis; batei e abrir-se-vos-á.'}[$l]
    Check ([regex]::Matches($new,[regex]::Escape($intro+$sep)).Count -eq 1 -and $new.Replace($intro+$sep,'') -ceq $old) '216 reverse';$expected=$new
   }
   Check ($expected -ceq $new) "scope $n $l $i";if($new -cne $old){$changes++;$y.prayer.$l=$new;$y.meditation.$l=$new}
  }}
  if(($n -eq '193' -and $i -eq 5) -or ($n -ne '193' -and ($i -eq 0 -or $n -in @('017','216')))){
   Note $y $es $en $pt $(if($i -eq 0 -or $n -eq '193'){$noteUrl})
   if($n -in @('017','216','030')){$y|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true}
  }
  foreach($f in $x.PSObject.Properties){if($f.Name -notin @('prayer','meditation')){Check ((ConvertTo-Json -InputObject $f.Value -Depth 40 -Compress) -ceq (ConvertTo-Json -InputObject $y.($f.Name) -Depth 40 -Compress)) "metadata $n $i $($f.Name)"}}
 }
 $id=($matrix|Where-Object archivo -eq "$n.json"|Select-Object -First 1).id
 $pf=@(Get-ChildItem "$root/provenance/p*.json"|Where-Object {(ReadText $_.FullName).Contains('"id": "'+$id+'"')});Check ($pf.Count -eq 1) "provenance $n"
 $src=UpdateSources $pf[0].Name $id $urls
 Prepare $n $b $status $src $next
}
Check ($changes -eq 48 -and $prepared.Count -eq 7 -and $matrix.Count -eq 792) "48 changes and seven assets, actual $changes"
Check (@($matrix|Where-Object estado_trabajo -eq 'cotejo_testigo_moderno_discrepancias_pendiente_revision').Count -eq 0) 'remaining ordinary discrepancies'
if($env:APPLY -ne '1'){Write-Host 'Dry run lot 25 OK';return}
foreach($p in $prepared.Keys){WriteText $p $prepared[$p]}
foreach($p in $provs.Keys){WriteText $p $provs[$p]}
WriteText $hp $state.hashes
WriteText $mp ((($matrix|ConvertTo-Csv -NoTypeInformation) -join $nl)+$nl)
Write-Host 'Applied lot 25'
