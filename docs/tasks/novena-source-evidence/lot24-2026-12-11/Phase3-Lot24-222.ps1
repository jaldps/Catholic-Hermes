$ErrorActionPreference='Stop'
Invoke-Expression ((Get-Content ../audit-staging/Phase3-Lot08.ps1 -Encoding UTF8 -TotalCount 47) -join "`n")
$p="$root/222.json";$cp='../audit-staging/222-translation-worker9/222.json'
Check ((Get-FileHash $p).Hash.ToLowerInvariant() -ceq 'ff2aac98c61ee0e3f18b35fed7d192388f39d07276c2e3468ae85021c3952a84') 'base 222'
Check ((Get-FileHash $cp).Hash.ToLowerInvariant() -ceq '4dca72986f2d90085476cb0b92eb5c04f0534fe01096f63b48da9d7d5d45e46e') 'candidate 222'
$a=(ReadText $p)|ConvertFrom-Json;$b=(ReadText $p)|ConvertFrom-Json;$c=(ReadText $cp)|ConvertFrom-Json
$edits=@(
 @{l='en';days=1..9;old="The prudence that makes`nThe truly wise!";new="The prudence that makes`nPeople truly wise!"},
 @{l='en';days=@(5);old='She could contemplate it at will, asleep or awake, until she knew it by heart.';new='She could contemplate it at will, whether he slept or was awake, until she knew it by heart.'},
 @{l='pt';days=@(5);old='contemplá-lo à vontade, dormindo ou acordado, até sabê-lo de cor.';new='contemplá-lo à vontade, enquanto ele dormia ou estava acordado, até sabê-lo de cor.'},
 @{l='en';days=@(7);old='Is it strange that humiliation,';new='Is it not strange that humiliation,'},
 @{l='en';days=@(8);old='Each harsh voice, each door closing before them, was sweet music to his ears.';new='Each harsh voice, the sound of each door closing before them, was sweet music to his ears.'},
 @{l='pt';days=@(8);old='Cada voz áspera, cada porta que se fechava diante deles, era doce melodia para seus ouvidos.';new='Cada voz áspera, o ruído de cada porta que se fechava diante deles, era doce melodia para seus ouvidos.'},
 @{l='en';days=@(9);old='Rejected and finding themselves without shelter,';new='Rejected by others and finding themselves without shelter,'},
 @{l='pt';days=@(9);old='Rejeitados e sem abrigo,';new='Rejeitados pelos homens e sem abrigo,'}
)
$url='https://www.bibliotecadigitaldebogota.gov.co/resources/2092684/'
$es='Edición de la Madre María Ignacia (Bertilda Samper Acosta), Bogotá, Hojas de Cultura Popular Colombiana n.º 72, diciembre de 1956, según transcripciones cotejadas; 54 bloques españoles coinciden con el testigo digital identificado. El registro bibliográfico indica dominio público; no se obtuvo el facsímil completo. Las traducciones propias EN/PT de FIX-1 fueron revisadas contra el español. Las consideraciones están dentro de la oración; el campo de meditación separado se deja vacío deliberadamente. La promesa atribuida a Margarita del Santísimo Sacramento pertenece a la tradición devocional, no garantiza la gracia solicitada (CEC 2735–2737). La indulgencia de la novena pública no se obtiene automáticamente mediante una recitación privada.'
$en='Edition of Mother María Ignacia (Bertilda Samper Acosta), Bogotá, Hojas de Cultura Popular Colombiana no. 72, December 1956, from collated transcriptions; all 54 Spanish blocks match the identified digital witness. The library record indicates public domain; the complete facsimile was not obtained. The local FIX-1 English and Portuguese translations have been reviewed against the Spanish, and specific translation errors corrected. The daily considerations are within the prayer; the separate meditation field is deliberately empty. The promise attributed to Margaret of the Blessed Sacrament belongs to devotional tradition and does not guarantee the requested grace (CCC 2735–2737). The public novena indulgence is not automatically obtained through private recitation.'
$pt='Edição da Madre María Ignacia (Bertilda Samper Acosta), Bogotá, Hojas de Cultura Popular Colombiana n.º 72, dezembro de 1956, segundo transcrições cotejadas; os 54 blocos espanhóis coincidem com o testemunho digital identificado. O registro bibliográfico indica domínio público; não se obteve o fac-símile completo. As traduções próprias EN/PT de FIX-1 foram revisadas em confronto com o espanhol, com correções pontuais. As considerações estão dentro da oração; o campo separado de meditação fica vazio deliberadamente. A promessa atribuída a Margarida do Santíssimo Sacramento pertence à tradição devocional e não garante a graça pedida (CIC 2735–2737). A indulgência da novena pública não se obtém automaticamente por recitação privada.'
$changed=0;$ops=0
foreach($d in $b.days){
 $i=$d.dayNumber-1;$x=$a.days[$i];$z=$c.days[$i]
 Check ($d.dayNumber -eq $z.dayNumber -and $x.dayNumber -eq $z.dayNumber) 'day'
 foreach($l in 'es','en','pt'){
  $old=$x.prayer.$l;$expected=$old
  foreach($e in @($edits|Where-Object {$_.l -eq $l -and $d.dayNumber -in $_.days})){
   Check ([regex]::Matches($expected,[regex]::Escape($e.old)).Count -eq 1) "edit anchor $l $i"
   $expected=$expected.Replace($e.old,$e.new);$ops++
  }
  Check ($expected -ceq $z.prayer.$l) "candidate exact $l $i"
  Check ($x.meditation.$l -ceq '' -and $z.meditation.$l -ceq '') 'meditation empty'
  if($old -cne $expected){$changed++}
  $d.prayer.$l=$expected
 }
 $aEs=$es;$aEn=$en;$aPt=$pt
 if($i -in 0,1,2,4){
  $aEs+=' Las imágenes de la Encarnación y del conocimiento humano de Jesús se entienden en la unión de la naturaleza divina y la humana en la única persona del Hijo (CEC 464–483). La adoración se dirige a esa persona, no a una parte separada de Cristo.'
  $aEn+=' The imagery of the Incarnation and human knowledge of Jesus is understood in the union of the divine and human natures in the one person of the Son (CCC 464–483). Adoration is directed to that person, not to a separate part of Christ.'
  $aPt+=' As imagens da Encarnação e do conhecimento humano de Jesus entendem-se na união das naturezas divina e humana na única pessoa do Filho (CIC 464–483). A adoração dirige-se a essa pessoa, não a uma parte separada de Cristo.'
 }
 if($i -in 3,5,6,7){
  $aEs+=' El lenguaje histórico de humildad, obediencia y mortificación se refiere a la entrega espiritual: no exige aceptar abusos, buscar daño ni renunciar a cuidados o ayuda.'
  $aEn+=' The historical language of humility, obedience and mortification concerns spiritual self-giving: it does not require accepting abuse, seeking harm or foregoing care or help.'
  $aPt+=' A linguagem histórica de humildade, obediência e mortificação refere-se à entrega espiritual: não exige aceitar abusos, procurar dano nem renunciar a cuidados ou ajuda.'
 }
 if($i -eq 8){
  $aEs+=' La cronología de cuatro mil años y los detalles de la gruta pertenecen al marco meditativo histórico, no a una datación científica ni a una crónica bíblica de todos los detalles.'
  $aEn+=' The four-thousand-year chronology and details of the grotto belong to the historical meditation, not to scientific dating or a biblical record of every detail.'
  $aPt+=' A cronologia de quatro mil anos e os pormenores da gruta pertencem à meditação histórica, não a uma datação científica nem a um relato bíblico de todos os detalhes.'
 }
 Note $d $aEs $aEn $aPt $(if($i -eq 0){$url})
 $d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
 foreach($f in $x.PSObject.Properties){if($f.Name -ne 'prayer'){Check ((ConvertTo-Json -InputObject $f.Value -Depth 40 -Compress) -ceq (ConvertTo-Json -InputObject $d.($f.Name) -Depth 40 -Compress)) "metadata $i $($f.Name)"}}
}
Check ($ops -eq 16 -and $changed -eq 12) "edits $ops changed $changed"
$id='novena-de-alguinaldos'
$sources=UpdateSources 'p4.json' $id @($url,'https://www.cervantesvirtual.com/obra/novena-de-aguinaldo-868626/','https://angelguard.app/es/oraciones/novena-de-aguinaldos','FIX-1 3b05d579; NOVENA-TRANSLATIONS-HERMES.md; cotejo de traducciones 11-12-2026')
Prepare '222' $b @{es='variante_documentada_pendiente_cotejo_integral';en='traduccion_local_completa_pendiente_critica';pt='traduccion_local_completa_pendiente_critica'} $sources @{es='54/54 bloques exactos ante transcripción de edición 1956; no facsímil completo. Registro dominio público; conservar texto ES literal.';en='Traducción propia FIX-1 documentada, seis secciones D1–9 revisadas; 13 estribillos, 12 estrofas; correcciones 16 operaciones EN/PT en total. Crítica/ratificación pendiente.';pt='Traducción propia FIX-1 documentada, seis secciones D1–9 revisadas; correcciones D5/D8/D9, meditación deliberadamente vacía. Crítica/ratificación pendiente.'}
# Rectify the earlier calendar/translation uncertainty: FIX-A report and existing provenance
# already document own PT translation and the explicitly retained Christmas Day.
$p="$root/235.json";Check ((Get-FileHash $p).Hash.ToLowerInvariant() -ceq 'd85e17ac4e581f682fba4abf26a86868aa64819c944288ae88347cf554f1a9a0') '235 base'
$b=(ReadText $p)|ConvertFrom-Json
foreach($d in $b.days){
 $d.editorialNote.pt='A oração portuguesa é tradução própria do formulário inglês, documentada no FIX-1 e na procedência do catálogo. A Fundação AIS e a Arquidiocese de Brisbane documentam a prática de quinze recitações diárias de 30 de novembro até a véspera de Natal (25 dias inclusivos). O catálogo conserva também o dia de Natal, por decisão já registrada no FIX-1, mantendo suas 26 jornadas e o progresso. A redação da AIS é uma variante distinta. A origem histórica da oração permanece desconhecida; as repetições não garantem a graça pedida.'
}
$r=$matrix|Where-Object {$_.archivo -eq '235.json' -and $_.idioma -eq 'pt'}
Prepare '235' $b @{pt='variante_documentada_pendiente_cotejo_integral'} ($r.fuentes_registradas -split ' ; ') @{pt='FIX-1 documenta traducción propia PT y decisión de conservar Navidad (26 días). AIS/Brisbane práctica de 25 días; comparación de sentido con EN, sin pérdida de oración. Autor histórico y revisión final pendientes.'}
# The date in the 1871 print is historical, not the current Roman general memorial.
$p="$root/106.json";Check ((Get-FileHash $p).Hash.ToLowerInvariant() -ceq 'f486d29ef068c742d450f4ceb70464dd363219f836bee0fc039af76efc277903') '106 base'
$b=(ReadText $p)|ConvertFrom-Json
foreach($d in $b.days){
 $d.editorialNote.es+=' El 11 de abril es la fecha del calendario histórico del impreso; la memoria actual en el calendario romano general es el 10 de noviembre.'
 $d.editorialNote.en+=' April 11 is the date in the historical calendar of the print; the current General Roman Calendar memorial is November 10.'
 $d.editorialNote.pt+=' O dia 11 de abril é a data no calendário histórico do impresso; a memória atual no calendário romano geral é 10 de novembro.'
}
$r=$matrix|Where-Object {$_.archivo -eq '106.json' -and $_.idioma -eq 'en'}
Prepare '106' $b @{} ($r.fuentes_registradas -split ' ; ') @{}
Check ($prepared.Count -eq 3 -and $matrix.Count -eq 792) 'three assets'
if($env:APPLY -ne '1'){Write-Host 'Dry run 222 and note corrections OK';return}
foreach($p in $prepared.Keys){WriteText $p $prepared[$p]}
foreach($p in $provs.Keys){WriteText $p $provs[$p]}
WriteText $hp $state.hashes
WriteText $mp ((($matrix|ConvertTo-Csv -NoTypeInformation) -join $nl)+$nl)
Write-Host 'Applied 222 and note corrections'
