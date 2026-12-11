param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$root='app/src/main/assets/novenas'
$dir='docs/tasks/novena-source-evidence/g1-family-2026-12-11'
$st='../audit-staging/worker9-G1-H1-H3'
$mp='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fp='app/src/test/resources/novena-body-hashes.json'
$ip="$root/index.json"
function Assert($ok,$msg){if(!$ok){throw $msg}}
function Read-Text($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Hash-File($p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash.ToLowerInvariant()}
function Hash-Text($s){([BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}
function Json($x){ConvertTo-Json -InputObject $x -Depth 40 -Compress}
function Replace-One($raw,$old,$new){Assert ([regex]::Matches($raw,[regex]::Escape($old)).Count -eq 1) 'nonunique replacement';$raw.Replace($old,$new)}
function Put($o,$k,$v){$o|Add-Member -NotePropertyName $k -NotePropertyValue $v -Force}
Assert ((Hash-File $mp) -ceq 'c5f703159480ae77a1988122daf8524527d75dc32e6a9f27c11a21e670937df8') 'matrix base'
$evidence=Import-Csv 'docs/tasks/novena-source-evidence/pastoral-g1-2026-12-11/H1-H3-hashes.csv' -Encoding UTF8
$daily=Import-Csv 'docs/tasks/novena-source-evidence/pastoral-g1-2026-12-11/H1-H3-day-hashes.csv' -Encoding UTF8
Assert (@($daily).Count -eq 81) '81 evidence rows'
$m=Import-Csv $mp -Encoding UTF8
$fi=Read-Text $fp
$ix=Read-Text $ip
$updates=@{}
$result=@()
foreach($e in $evidence){
 $id=$e.id;$l=$e.lang;$asset="$root/$id.json"
 Assert ((Hash-File $asset) -ceq $e.active_alternative_sha256) "$id active SHA"
 $candidate="$st/$($e.candidate_file)"
 Assert ((Hash-File $candidate) -ceq $e.candidate_sha256) "$id restored candidate"
 Assert ((git rev-parse "8f116b71:$asset").Trim() -ceq $e.official_git_blob) "$id official blob"
 $current=Read-Text $asset|ConvertFrom-Json
 $n=Read-Text $candidate|ConvertFrom-Json
 $reverse=Read-Text $candidate|ConvertFrom-Json
 for($i=0;$i -lt 9;$i++){
  $a=$current.days[$i];$b=$n.days[$i]
  Assert ($a.dayNumber -eq ($i+1) -and $b.dayNumber -eq $a.dayNumber) "$id day"
  foreach($language in 'es','en','pt'){
   $d=@($daily|Where-Object {$_.id -eq $id -and $_.day -eq ($i+1) -and $_.lang -eq $language})
   Assert ($d.Count -eq 1) "$id evidence key"
   Assert ((Hash-Text $a.prayer.$language) -ceq $d[0].active_prayer_sha256 -and (Hash-Text $a.meditation.$language) -ceq $d[0].active_meditation_sha256) "$id current evidence"
   Assert ((Hash-Text $b.prayer.$language) -ceq $d[0].candidate_prayer_sha256 -and (Hash-Text $b.meditation.$language) -ceq $d[0].candidate_meditation_sha256) "$id candidate evidence"
   Assert ($b.prayer.$language -ceq $b.meditation.$language) "$id parity"
   if($language -eq $l){
    Assert ((Hash-Text $b.prayer.$language) -ceq $d[0].official_prayer_sha256 -and (Hash-Text $b.meditation.$language) -ceq $d[0].official_meditation_sha256) "$id official evidence"
    $reverse.days[$i].prayer.$language=$a.prayer.$language;$reverse.days[$i].meditation.$language=$a.meditation.$language
   }else{Assert ($a.prayer.$language -ceq $b.prayer.$language -and $a.meditation.$language -ceq $b.meditation.$language -and $a.editorialNote.$language -ceq $b.editorialNote.$language) "$id other bodies/notes"}
  }
  # The staged proposal also changes the target-language notes. Revert
  # those for the independent non-editorial-field comparison.
  $reverse.days[$i].editorialNote=$a.editorialNote
 }
 Assert ((Json $reverse) -ceq (Json $current)) "$id nonbody metadata"
 switch($id){
  '096'{
   $key='novena-a-san-juan-bosco';$provFile='p2.json'
   $title='Novena a San Juan Bosco (forma salesiana abreviada)'
   $description='Forma salesiana abreviada: conserva las oraciones comunes y las repite durante nueve jornadas; faltan las nueve oraciones propias.'
   $origin='Forma salesiana española abreviada recuperada del catálogo anterior. Testigos EWTN ES y Salesianos Paraguay (2017); faltan las nueve propias. Autoría de la compilación y derechos de reproducción no acreditados.'
   $links=[pscustomobject][ordered]@{es='https://www.ewtn.com/es/oracion/novena-a-san-juan-bosco';en='https://www.ewtn.com/catholicism/devotions/novena-in-honor-of-st-john-bosco-289';pt='https://www.ewtn.com/catholicism/devotions/novena-in-honor-of-st-john-bosco-289'}
   $addSources=@($links.es,'https://www.salesianos.org.py/2017/01/iniciamos-la-novena-san-juan-bosco.html')
   $n.days[0].editorialNote.es='Se recupera la forma salesiana española abreviada ya presente en el catálogo: conserva la inicial, la petición de gracia y la oración final. Faltan las nueve oraciones propias del ciclo atestiguado por EWTN ES y Salesianos Paraguay (22-01-2017); el enlace lleva al ciclo completo. La rúbrica «Avemaría, Dios te Salve» se mantiene sin decidir si designa otra oración. La edición breve EN/PT es distinta. No se han acreditado autoría de la compilación ni permiso para incorporar los particulares modernos. La confianza en Dios no garantiza resultados ni exige tolerar abusos o rechazar ayuda.'
   $n.days[0].editorialNote.en='Short recurring nine-day form, distinct from the abridged Spanish Salesian cycle. EWTN attests the petition and one Our Father, Hail Mary and Glory Be. Intercede transmits the short form; Il Giovane Provveduto (1951 reprint, ch. XI, section 3) attests a related Italian prayer, distinct from section 2. The signs of the cross and local invocation already belong to the catalogue; the three traditional prayers are written out in their original position. The author, exact printed edition and reuse rights remain unidentified. Trust in God does not guarantee an outcome or require accepting abuse or refusing help.'
   $n.days[0].editorialNote.pt='Forma breve repetida durante nove dias, distinta do ciclo salesiano espanhol abreviado. A EWTN atesta a súplica e um Pai-Nosso, uma Ave-Maria e um Glória ao Pai. A Intercede transmite a forma breve; Il Giovane Provveduto (reimpressão de 1951, cap. XI, seção 3) contém uma oração italiana afim, distinta da seção 2. Os sinais da cruz e a invocação local já pertenciam ao catálogo; as três orações tradicionais foram desenvolvidas em sua posição original. Autoria, edição impressa e direitos não identificados. A confiança em Deus não garante resultados nem exige aceitar abusos ou recusar ajuda.'
   $action='G1 H1: recuperada familia salesiana ES preexistente; nueve propias faltantes. Rúbrica Dios te Salve no resuelta; sin texto moderno nuevo. Alternativa breve preservada en 6068c072.'
  }
  '132'{
   $key='novena-a-san-sebastian';$provFile='p3.json'
   $title='Novena a São Sebastião - Fortaleza e Proteção'
   $description='Forma paroquial brasileira abreviada: o exemplo e a oração do primeiro dia repetem-se nas nove jornadas; faltam os textos próprios dos outros oito dias.'
   $origin='Forma paroquial brasileira recuperada do catálogo anterior, atestada pela Paróquia São Sebastião, Afonso Cláudio; exemplo e oração do primeiro dia repetidos. Direitos e edição integral pendentes. Cartaya (século XVIII) permanece alternativa histórica, não fonte do corpo ativo.'
   $links=[pscustomobject][ordered]@{es='https://catholicnovenaapp.com/es/novenas/novena-a-san-sebastian/';en='https://catholicnovenaapp.com/novenas/st-sebastian-novena/';pt='https://www.paroquiasaosebastiao.org.br/site/novena-de-sao-sebastiao/'}
   $addSources=@()
   $context='A fé não exige expor-se a perigos nem aceitar violência. A oração não garante cura nem substitui cuidados de saúde (Jo 9,1–3; CIC 1505, 1508, 2288). Os relatos do martírio pertencem à tradição hagiográfica.'
   foreach($d in $n.days){$d.editorialNote.pt=$context}
   $n.days[0].editorialNote.pt='Forma paroquial brasileira abreviada, recuperada do catálogo anterior: repete o exemplo e a oração do primeiro dia. Faltam as leituras, reflexões e orações próprias dos outros oito dias da edição de Afonso Cláudio. O enlace leva à edição testemunha. Não se incorporam os textos ausentes sem fonte reutilizável. A tradução histórica de Cartaya é uma edição distinta, não a fonte deste corpo. '+$context
   $action='G1 H2: forma paroquial de Afonso Cláudio recuperada; faltan ocho jornadas propias. Cartaya no activo; antífona/colecta y cotejo del impreso pendientes en alternativa. Sin texto moderno nuevo.'
  }
  '210'{
   $key='novena-al-corazon-sagrado-de-jesus';$provFile='p4.json'
   $title='Novena ao Sagrado Coração de Jesus - Amor Divino'
   $description='Série meditativa portuguesa abreviada: conserva as orações comuns e repete a meditação do primeiro dia; faltam oito meditações.'
   $origin='Série meditativa portuguesa recuperada do catálogo anterior, atestada por Christo Nihil Praeponere (02-06-2021) e Oremus. O primeiro dia repete-se; faltam oito meditações. Não se atribui autoria ao padre Paulo Ricardo. A tradução de Vilariño 1923 permanece alternativa histórica distinta.'
   $links=[pscustomobject][ordered]@{es='https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up';en='https://www.padrepio.org/pray/efficacious-novena/';pt='https://padrepauloricardo.org/blog/novena-em-honra-ao-sagrado-coracao-de-jesus'}
   $addSources=@($links.pt,'https://oremus.com.br/novena-ao-sagrado-coracao-de-jesus/')
   $context='A adoração ao Coração de Jesus dirige-se à pessoa divina do Verbo encarnado (CIC 478). A súplica está subordinada à vontade de Deus, sem garantia de resultado temporal.'
   foreach($d in $n.days){$d.editorialNote.pt=$context}
   $n.days[0].editorialNote.pt='Série meditativa portuguesa abreviada, recuperada do catálogo anterior. A primeira meditação, sobre o Coração de Jesus e a Trindade, repete-se durante nove dias. Faltam oito meditações da edição atestada por Christo Nihil Praeponere (02-06-2021) e Oremus; o enlace leva à edição testemunha. Não se atribui autoria ao padre Paulo Ricardo. A tradução histórica de Vilariño (1923) é outra edição, não a fonte deste corpo. Não se incorporam os textos modernos ausentes sem fonte reutilizável. '+$context
   $action='G1 H3: serie CNP/Oremus preexistente recuperada; faltan ocho meditaciones; Vilariño PT queda alternativa. ES y EN conservados. Sin texto moderno nuevo.'
  }
  default{throw "unknown $id"}
 }
 Put $n.days[0] editorialSourceUrls $links
 Put $n.days[0] editorialSourceUrl $null
 # All other source fields and all themes/intentions are unchanged.
 for($i=0;$i -lt 9;$i++){
  foreach($language in 'es','en','pt'){
   $d=@($daily|Where-Object {$_.id -eq $id -and $_.day -eq ($i+1) -and $_.lang -eq $language})[0]
   Assert ((Hash-Text $n.days[$i].prayer.$language) -ceq $d.candidate_prayer_sha256 -and (Hash-Text $n.days[$i].meditation.$language) -ceq $d.candidate_meditation_sha256) "$id final body"
  }
 }
 $raw=(Json $n)+[char]10
 $sha=Hash-Text $raw
 $updates[$asset]=$raw
 $im=[regex]::Matches($ix,'\{"id":"'+[regex]::Escape($key)+'",.*?"dayNumbers":\[[0-9,]+\]\}')
 Assert ($im.Count -eq 1) "$id index"
 $entry=$im[0].Value|ConvertFrom-Json
 $entry.title.$l=$title;$entry.description.$l=$description
 $ix=Replace-One $ix $im[0].Value (Json $entry)
 $pp="$root/provenance/$provFile"
 $prRaw=Read-Text $pp
 $pr=[regex]::Matches($prRaw,'(?ms)^  \{\r?\n    "id": "'+[regex]::Escape($key)+'",.*?^  \}(?=,?\r?$)')
 Assert ($pr.Count -eq 1) "$id provenance"
 $p=$pr[0].Value|ConvertFrom-Json
 $p.origin.$l=$origin
 $p.sources=@($p.sources)+@($addSources|Where-Object {$_ -notin $p.sources})
 if($id -eq '210'){
  Assert ($p.history.pt.Contains('A edição portuguesa histórica contém nove orações particulares')) '210 old history'
  $p.history.pt=$p.history.pt.Replace('A edição portuguesa histórica contém nove orações particulares de reparação ao Coração de Jesus.','A forma portuguesa abreviada repete a primeira meditação sobre o Coração de Jesus e a Trindade.')
  $p.pastoralNote.pt=$context
 }
 $prNew=((ConvertTo-Json -InputObject $p -Depth 40) -split '\r?\n'|ForEach-Object {'  '+$_}) -join [char]10
 $updates[$pp]=Replace-One $prRaw $pr[0].Value $prNew
 $fi=Replace-One $fi $e.active_alternative_sha256 $sha
 $rows=@($m|Where-Object archivo -eq "$id.json")
 Assert ($rows.Count -eq 3) "$id matrix count"
 foreach($row in $rows){
  Assert ($row.sha256_candidato -ceq $e.active_alternative_sha256 -and $row.verificado_integral -ceq 'no_certificado') "$id matrix base"
  $row.sha256_candidato=$sha
  $row.fuentes_registradas=$p.sources -join ' ; '
  if($row.idioma -eq $l){
   Assert ($row.estado_trabajo -ceq 'candidato_r2_pendiente_aprobacion') "$id target state"
   $row.estado_trabajo='omision_documentada_pendiente_fuente_reutilizable'
   $row.titulo=$title;$row.prayer_distintos='1';$row.prayer_no_vacios='9';$row.origen_registrado=$origin
   $row.accion_siguiente=$action
   $row.informe='NOVENA-RESTORATION-R2-REPORT.md; novena-source-evidence/g1-family-2026-12-11/README.md'
  }else{
   $row.accion_siguiente=$row.accion_siguiente.Replace('distinta de Cartaya PT y del paralelo mas largo','distinta de la forma parroquial PT y del paralelo mas largo')+' | G1: cuerpo preservado; enlace D1 por idioma revisado.'
  }
 }
 $result+=[pscustomobject]@{id=$id;lang=$l;previous_sha256=$e.active_alternative_sha256;official_blob=$e.official_git_blob;new_sha256=$sha;alternative_commit='6068c072';sha_candidate=$e.candidate_sha256}
}
Assert ($m.Count -eq 792) 'matrix row count'
Assert (@($m|Where-Object estado_trabajo -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -eq 35) '35 omission rows'
$updates[$fp]=$fi;$updates[$ip]=$ix
$updates[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join [char]10)+[char]10
$updates["$dir/hashes.csv"]=(($result|ConvertTo-Csv -NoTypeInformation)-join [char]10)+[char]10
if($Apply){foreach($path in $updates.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $path),$updates[$path],$u)}}
$result|Format-Table id,lang,new_sha256 -AutoSize
"PASS Apply=$Apply; matrix $(Hash-Text $updates[$mp]); 27 target pairs official, 54 other pairs unchanged; nine matrix rows."
