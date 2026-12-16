$ErrorActionPreference='Stop'
Invoke-Expression ((Get-Content ../audit-staging/Phase3-Lot08.ps1 -Encoding UTF8 -TotalCount 47) -join "`n")
$base=@{'024'='16A8BC7F9092326A111C195CC2DA1477977068BFCB0C68EA420108CA82C0D930';'100'='1FBFB1C7327270AD9C3F576067ABC9A79278AD8DAAEA7AC2C4BDD3C0AF02B435';'106'='7273507E7EFE9F4DB62E81A39971C8E93DBA4E5FD0BA6A7027E4683857680497';'114'='AF7BC51F74A528F80FADB318CA880811C770004F7B9B64EE2E2C0A87545B3AD6';'233'='9FBC022D2B2D235BA9C1C393EDACF93FB8655C6E2AA6F813337974E4B52E7167';'235'='EEC3252C415DE58D7DE72DF2FD84AE9CBDD20046546B50940814E4B42061B9CF';'277'='B23A6D795415295837A522B36EB18731CA4C7729A4FA8B386EFEA4C5E25A0C4D';'278'='E57E3967C57149F4DAD1108B3FB604DEBBE1CB12C9E896ED363007F7CFC7D495'}
$g='https://archive.org/details/liturgicalyear08gura/page/343/mode/2up'
$las='https://archive.org/download/prayerbookreligi00lasauoft/page/n1014.jpg'
$m100='https://saintmichaelusa.org/wp-content/uploads/2024/08/1209-St-Juan-Diego-2p-SMC-8.5-x-11-R1R-20240725.pdf'
$m114='https://saintmichaelusa.org/wp-content/uploads/2024/09/1111-St-Martin-Tours-2p-SMC-8.5-x-11-R1R-20240716.pdf'
$ais='https://fundacao-ais.pt/novena-natal-santo-andre/'
$blog277='https://capillasanexpedito.blogspot.com/2011/03/triduo-san-expedito.html'
$blog278='https://santosdedios.blogspot.com/2016/04/'
$bogota='https://www.arquibogota.org.co/centro-de-informacion/articulos/que-es-y-como-se-reza-la-novena-maria-desatanudos'
$c233=Get-Content ../audit-staging/worker10-024-055-233/233-en-typo.json -Raw -Encoding UTF8|ConvertFrom-Json
Check ((Get-FileHash ../audit-staging/worker10-024-055-233/233-en-typo.json).Hash -ceq '496F63F46EA905C08A0FBBD80C2610E0352964D23B7C94707ABDF3E6B3ED93C0') '233 candidate'
$corrections=@(
 @('Thou charged Peter','Thou chargedst Peter'),
 @('thou conferred on','thou conferredst on'),
 @('thou commanded Peter to feed','thou badest Peter feed'),
 @('thou worthily represented Peter','thou worthily representedst Peter'),
 @('thou reign,','thou reignest,'),
 @('thou was called','thou wast called'),
 @('Thou triumphed over','Thou triumphedst over'),
 @('thou gave them','thou gavest them')
)
foreach($n in '024','100','106','114','233','235','277','278'){
 $p="$root/$n.json";Check ((Get-FileHash $p).Hash -ceq $base[$n]) "base $n"
 $a=(ReadText $p)|ConvertFrom-Json;$b=(ReadText $p)|ConvertFrom-Json;$status=@{};$next=@{};$urls=@();$changed=0
 switch($n){
  '024' {
   $es='La edición local conserva nueve oraciones propias y una sola recitación del Rosario de cinco decenas: tres antes de la propia y dos después, no dos Rosarios completos. La Arquidiócesis de Bogotá atribuye la novena a Juan Ramón Celeiro (1998); no se ha identificado el impreso exacto de las tres redacciones locales ni su permiso de reproducción. María intercede ante Cristo; ninguna fórmula garantiza obtener una petición.'
   $en='The local form preserves nine daily prayers and a single five-decade Rosary: three decades before the daily prayer and two after, not two complete Rosaries. The Archdiocese of Bogotá attributes the novena to Juan Ramón Celeiro (1998); the exact editions and reuse rights of the local texts remain unverified. Mary intercedes with Christ; no formula guarantees the requested outcome.'
   $pt='A forma local conserva nove orações próprias e um só terço de cinco dezenas: três antes da oração própria e duas depois, não dois terços completos. A Arquidiocese de Bogotá atribui a novena a Juan Ramón Celeiro (1998); a edição exata e os direitos das redações locais ainda não foram verificados. Maria intercede junto de Cristo; nenhuma fórmula garante a obtenção do pedido.'
   $urls=@($bogota,'https://www.mariequidefaitlesnoeuds.com/en/how-should-we-pray/','https://www.theholyrosary.org/maryundoerknots.html','https://catholicnovenaapp.com/novenas/mary-undoer-of-knots-novena/','https://catholicnovenaapp.com/pt/novenas/novena-a-nossa-senhora-desatadora-dos-nos/')
   foreach($l in 'en','pt'){$status[$l]='cotejo_exacto_testigo_moderno_pendiente_derechos';$next[$l]='Cotejo adicional 9/9 exacto NFC/espacios, encabezado SEO no cambia identidad; 3+2 decenas. Autor atribuido, edición y derechos exactos pendientes.'}
   foreach($d in $b.days){Note $d $es $en $pt $(if($d.dayNumber -eq 1){$bogota});$d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true}
  }
  '100' {
   $es='Forma común repetida. El testigo moderno de Intercede y un folleto de Saint Michael Center (2024, p. 1) atestiguan una súplica mariana adicional después del recuerdo de la tilma. No se incorpora sin identificar una edición reutilizable o permiso. La tradición guadalupana no acredita por sí sola la autoría de esta oración. La intercesión no garantiza un favor particular.'
   $en='Repeated common prayer. The modern Intercede witness and a Saint Michael Center leaflet (2024, p. 1) attest an additional Marian supplication after the reference to the tilma. It has not been inserted without a reusable edition or permission. The Guadalupan tradition does not itself establish the authorship of this prayer. Intercession does not guarantee a particular favor.'
   $pt='Oração comum repetida. O testemunho moderno da Intercede e um folheto do Saint Michael Center (2024, p. 1) atestam uma súplica mariana adicional após a referência à tilma. Não se incorpora sem identificar edição reutilizável ou autorização. A tradição guadalupana não estabelece por si só a autoria desta oração. A intercessão não garante um favor particular.'
   $urls=@($m100)
   foreach($d in $b.days){Note $d $es $en $pt $(if($d.dayNumber -eq 1){$m100})}
   foreach($l in 'es','en','pt'){$status[$l]='omision_documentada_pendiente_fuente_reutilizable';$next[$l]='Folleto SMC 2024 p.1 confirma súplica común parcial; no licencia ni autoría probadas. Mantener cuerpo hasta fuente/permiso.'}
  }
  '106' {
   $es='El núcleo histórico procede de El año litúrgico de Prosper Guéranger, Tiempo Pascual, testimoniado en la traducción inglesa de Dom Laurence Shepherd, 1871, pp. 343–345 (11 de abril). Las referencias pascuales pertenecen al impreso; las peticiones, invocación y signación locales son añadidos de la compilación. No se ha identificado la edición exacta de las traducciones ES/PT. El lenguaje político y eclesial refleja el siglo XIX; no justifica desprecio, violencia ni coacción de conciencia (CEC 2106, 2245).'
   $en='The historical core is from Prosper Guéranger, The Liturgical Year, Paschal Time, vol. II, translated by Dom Laurence Shepherd, 1871, pp. 343–345 (April 11). The Paschal references are present in the print. Eight verb readings have been restored to the historical English register; local spelling, prayer prompts and closing remain. This is not a diplomatic transcription. The political and ecclesial language reflects the nineteenth century; it does not justify contempt, violence or coercion of conscience (CCC 2106, 2245).'
   $pt='O núcleo histórico procede de O ano litúrgico de Prosper Guéranger, Tempo Pascal, atestado na tradução inglesa de Dom Laurence Shepherd, 1871, pp. 343–345 (11 de abril). As referências pascais pertencem ao impresso; os pedidos, a invocação e o sinal da cruz locais são acréscimos da compilação. Não se identificou a edição exata das traduções ES/PT. A linguagem política e eclesial reflete o século XIX; não justifica desprezo, violência ou coação de consciência (CIC 2106, 2245).'
   $urls=@($g,'https://archive.org/download/liturgicalyear08gura/liturgicalyear08gura_djvu.txt')
   foreach($d in $b.days){foreach($c in $corrections){ReplacePrayer $d 'en' $c[0] $c[1]};$changed++;Note $d $es $en $pt $(if($d.dayNumber -eq 1){$g});$d|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true}
   $status.en='errata_corregida_pendiente_critica';$next.en='8 lecturas verbales por jornada corregidas frente al facsímil Guéranger/Shepherd 1871 pp.343–345; núcleo pascual preservado y añadidos locales diferenciados. Revisión independiente final y derechos pendientes.'
   foreach($l in 'es','pt'){$status[$l]='variante_documentada_pendiente_cotejo_integral';$next[$l]='Impreso EN 1871 atestigua núcleo pascual, no pérdida temporal. Edición/traductor local ES/PT pendiente; mantener variantes hasta crítica.'}
  }
  '114' {
   $es='Forma común repetida. La edición moderna de Intercede presenta una súplica conclusiva que falta aquí; el folleto de Saint Michael Center (2024, p. 1) la corrobora y prescribe además otro ciclo de rezos. No se mezclan ambas familias ni se importa la súplica sin edición reutilizable o autorización. La tradición del manto no acredita la autoría de este formulario.'
   $en='Repeated common prayer. The modern Intercede form contains a concluding supplication absent here; the Saint Michael Center leaflet (2024, p. 1) corroborates it and prescribes an additional cycle of prayers. The two families are not merged, and the supplication is not inserted without a reusable edition or permission. The tradition of the cloak does not establish the authorship of this form.'
   $pt='Oração comum repetida. A edição moderna da Intercede contém uma súplica final ausente aqui; o folheto do Saint Michael Center (2024, p. 1) a corrobora e prescreve outro ciclo de orações. Não se misturam as duas famílias nem se incorpora a súplica sem edição reutilizável ou autorização. A tradição do manto não estabelece a autoria deste formulário.'
   $urls=@($m114);foreach($d in $b.days){Note $d $es $en $pt $(if($d.dayNumber -eq 1){$m114})}
   foreach($l in 'es','en','pt'){$status[$l]='omision_documentada_pendiente_fuente_reutilizable';$next[$l]='Folleto SMC 2024 p.1 corrobora cierre ausente, ciclo distinto; no mezclar ni importar sin licencia.'}
  }
  '233' {
   $en='The image of Christ as the Sun of justice is attested in F. X. Lasance (compiler), Prayer-Book for Religious (1914), p. 1003. The English reading has been corrected from Son to Sun in each day. The local compilation combines several prayers and is not the entire historical novena printed there. Its two local intentions remain. Exact edition and reuse rights of the compilation remain unverified.'
   $urls=@($las,'https://manualistpress.com/novenas/novena-to-the-holy-magi-for-the-epiphany-lasance-1914/','https://catholicnovenaapp.com/novenas/epiphany-holy-magi-novena/')
   foreach($d in $b.days){ReplacePrayer $d 'en' 'true Son of justice' 'true Sun of justice';Check ($d.prayer.en -ceq $c233.days[$d.dayNumber-1].prayer.en) '233 candidate match';$changed++;Note $d '' $en '' $(if($d.dayNumber -eq 1){$las})}
   $status.en='errata_corregida_pendiente_critica';$next.en='9/9 Son→Sun, Lasance 1914 p.1003 inspección visual, coincidencia moderna tras corrección; no atribuir compilación entera.'
  }
  '235' {
   $pt='A oração portuguesa pertence à família da oração natalícia de Santo André, repetida quinze vezes ao dia. A Fundação AIS documenta o período de 30 de novembro a 24 de dezembro (25 dias inclusivos), com redação distinta. O catálogo conserva suas 26 jornadas históricas sem alterar o progresso. A edição exata, a tradução e a eventual inclusão de 25 de dezembro requerem confirmação; não se garante a graça pedida por um número de repetições.'
   $urls=@($ais);foreach($d in $b.days){Note $d '' '' $pt $(if($d.dayNumber -eq 1){$ais})}
   $status.pt='variante_documentada_pendiente_decision';$next.pt='AIS 25 días inclusivos, 15 repeticiones; familia documentada, redacción local distinta, conservar 26 jornadas y progreso hasta decisión de calendario.'
  }
  '277' {
   $urls=@($blog277);$status.es='variante_documentada_pendiente_cotejo_integral';$next.es='Paralelo de marzo 2011 confirma tres temas y ciclo, adaptación local no literal. Autor original, permiso si corresponde y procedencia de adaptación pendientes.'
   $d=$b.days[0];$d.editorialNote.es+="`n`nUn testigo de marzo de 2011 corrobora los tres temas y el ciclo de oraciones: $blog277. No identifica al autor ni acredita permiso de reutilización."
   $d.editorialNote.en+="`n`nAn earlier witness from March 2011 corroborates the three themes and common prayer cycle. It does not identify the author or establish reuse permission."
   $d.editorialNote.pt+="`n`nUm testemunho de março de 2011 confirma os três temas e o ciclo de orações. Não identifica o autor nem comprova autorização de reutilização."
  }
  '278' {
   $urls=@($blog278,'https://hozana.org/es/oracion/letanias/san-expedito');$status.es='variante_documentada_pendiente_decision';$next.es='Blog abril 2016 9/9 familia singular y mismo orden, diferencias de redacción; Hozana plural otra forma. No autor/permiso ni aprobación doctrinal; invocaciones y títulos pendientes de revisión.'
   $d=$b.days[0];$d.editorialNote.es+="`n`nEl archivo de Santos de Dios de abril de 2016 atestigua una familia singular muy próxima, con variantes; Hozana ofrece otra forma plural. No se mezclan sus invocaciones. Autor, derechos y revisión doctrinal de esta redacción siguen pendientes: $blog278"
   $d.editorialNote.en+="`n`nA parallel singular form is documented in Santos de Dios (April 2016), with wording differences; the plural form at Hozana is distinct. Invocations have not been merged. Author, rights and doctrinal review of this wording remain pending."
   $d.editorialNote.pt+="`n`nO arquivo Santos de Dios (abril de 2016) documenta uma forma singular próxima, com variantes; a forma plural da Hozana é distinta. Não se misturam invocações. Autor, direitos e revisão doutrinal desta redação continuam pendentes."
  }
 }
 # Verify every protected field and inverse-transform each changed prayer.
 for($i=0;$i -lt $a.days.Count;$i++){
  $x=$a.days[$i];$y=$b.days[$i];Check ($x.dayNumber -eq $y.dayNumber) "day $n"
  foreach($l in 'es','en','pt'){
   $r=$y.prayer.$l;$s=$y.meditation.$l
   if($l -eq 'en' -and $n -eq '106'){foreach($c in $corrections){$r=$r.Replace($c[1],$c[0]);$s=$s.Replace($c[1],$c[0])}}
   if($l -eq 'en' -and $n -eq '233'){$r=$r.Replace('true Sun of justice','true Son of justice');$s=$s.Replace('true Sun of justice','true Son of justice')}
   Check ($r -ceq $x.prayer.$l -and $s -ceq $x.meditation.$l) "reverse $n $l $i"
  }
  foreach($f in $x.PSObject.Properties){if($f.Name -notin @('prayer','meditation','editorialNote')){Check ((ConvertTo-Json -InputObject $f.Value -Depth 40 -Compress) -ceq (ConvertTo-Json -InputObject $y.($f.Name) -Depth 40 -Compress)) "metadata $n $i $($f.Name)"}}
 }
 $key=($matrix|Where-Object archivo -eq "$n.json"|Select-Object -First 1).id
 $pf=@(Get-ChildItem "$root/provenance/p*.json"|Where-Object {(ReadText $_.FullName).Contains('"id": "'+$key+'"')});Check ($pf.Count -eq 1) "provenance $n"
 $sources=UpdateSources $pf[0].Name $key $urls
 Prepare $n $b $status $sources $next
 Write-Host "body fields changed $n $changed"
}
Check ($prepared.Count -eq 8) '8 assets'
if($env:APPLY -ne '1'){Write-Host 'Dry run only';return}
foreach($p in $prepared.Keys){WriteText $p $prepared[$p]}
foreach($p in $provs.Keys){WriteText $p $provs[$p]}
WriteText $hp $state.hashes
WriteText $mp ((($matrix|ConvertTo-Csv -NoTypeInformation) -join $nl)+$nl)
Write-Host 'Applied lot 23'
