param([switch]$Apply)
$ErrorActionPreference='Stop'
. ([scriptblock]::Create((Get-Content 'docs/tasks/novena-source-evidence/intercede-2026-12-11-02/Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$utf8=New-Object System.Text.UTF8Encoding($false)
$root='app/src/main/assets/novenas'
$mp='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$fp='app/src/test/resources/novena-body-hashes.json'
Assert ((Hash-File $mp) -ceq '3bb01ce5e681943e3f2303ffb227cd13b7e2a255fc8ebd6ef048cc838d005156') 'Matrix base changed'
$matrix=@(Import-Csv $mp -Encoding UTF8)
$fixture=Get-Content $fp -Raw -Encoding UTF8 | ConvertFrom-Json
$fixtureRaw=Get-Content $fp -Raw -Encoding UTF8
$base=@{'122'='09c28b62af2c109f4b08040756c6033a8123330aef21b667a3a9cc28d8bfd0a6';'189'='cb371132cc44a323ea8040fe4433b2d4a69798eeebf59e525e683a09a22143b4'}
$updates=@{}
foreach($id in '122','189'){
 $file="$id.json"; $path="$root/$file"
 Assert ((Hash-File $path) -ceq $base[$id]) "Base changed $file"
 $raw=Get-Content $path -Raw -Encoding UTF8
 $old=$raw|ConvertFrom-Json; $j=$raw|ConvertFrom-Json
 Assert (($j.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') "Sequence $id"
 if($id -eq '122'){
  $j.days[0].editorialNote.es='Procedencia: forma abreviada importada de CatholicNovenaApp.com el 27-10-2026. No consta el autor del formulario ni el traductor de las versiones española y portuguesa importadas. La Basílica Menor del Santo Niño de Cebú publica una edición completa en inglés de la misma familia. Faltan en la forma local las nueve peticiones diarias, la continuación de la oración inicial y la oración final de ese testigo. Los encabezados son temas editoriales de guía, no títulos literales de la fuente ni oraciones propias. El sitio declara derechos reservados; no se incorporan los textos faltantes sin una fuente reutilizable o permiso. Para rezar la edición completa en inglés, siga el enlace.'
  $j.days[0].editorialNote.en='Provenance: abridged form imported from CatholicNovenaApp.com on 27 October 2026. The author of the formula and the translators of the imported Spanish and Portuguese versions are unidentified. The Basilica Minore del Santo Niño de Cebu publishes a complete English edition of the same family. The local form lacks that witness''s nine daily petitions, continuation of the opening prayer and closing prayer. The guide headings are editorial topics, not literal source titles or daily prayers. The site reserves rights; missing texts are not incorporated without a reusable source or permission. Follow the link for the complete English edition.'
  $j.days[0].editorialNote.pt='Procedência: forma abreviada importada de CatholicNovenaApp.com em 27/10/2026. Não consta o autor do formulário nem o tradutor das versões espanhola e portuguesa importadas. A Basílica Menor do Santo Niño de Cebu publica uma edição completa em inglês da mesma família. Faltam na forma local as nove súplicas diárias, a continuação da oração inicial e a oração final desse testemunho. Os títulos são temas editoriais do guia, não títulos literais da fonte nem orações próprias. O site reserva os direitos; os textos ausentes não são incorporados sem fonte reutilizável ou permissão. Para rezar a edição completa em inglês, siga o link.'
 }else{
  $en='This devotional language is not a call to harm oneself or anyone else, to refuse medical care, or to remain in danger or abuse. Every child''s life must be protected. Intercession does not guarantee a specific outcome (CCC 2268, 2288, 2735–2737; Amoris laetitia 241).'
  $pt='A linguagem sobre as dores da santa pertence ao relato devocional, não é um convite a buscar sofrimento. A fé é compatível com a proteção da vida, os cuidados de saúde e o afastamento de situações de violência. A intercessão não garante um resultado concreto (CIC 2268, 2288, 2735–2737; Amoris laetitia 241).'
  foreach($d in $j.days){
   $e=$en; $p=$pt
   switch($d.dayNumber){
    1 {$e+=' The linked modern witness contains daily petitions absent here on days 4, 8 and 9. Authorship and reuse permission remain unverified.'; $p+=' O testemunho moderno indicado contém uma súplica própria sobre vocações ausente aqui no dia 5. Autoria e permissão de reutilização não verificadas.'}
    2 {$e+=' Seeking safety, help and separation when necessary is compatible with Christian fidelity; forgiveness does not require returning to danger.'}
    3 {$e+=' Never interpret the account about her children as permission to desire or cause a child''s death.'; $p+=' A fidelidade conjugal não exige permanecer em perigo. Buscar proteção e ajuda, inclusive afastar-se quando necessário, é compatível com a fé.'}
    4 {$e+=' The distinct daily petition is absent in the local form; see the witness linked on day 1.'}
    5 {$p+=' A súplica própria deste dia, sobre vocações, está ausente na forma local; consulte o testemunho indicado no dia 1.'}
    7 {$e+=' Illness and rejection are not evidence of personal guilt; seek appropriate care and support.'}
    8 {$e+=' The distinct daily petition is absent in the local form; see the witness linked on day 1.'; $p+=' A união com Cristo no sofrimento não exige procurá-lo nem recusar alívio ou tratamento.'}
    9 {$e+=' The distinct daily petition is absent in the local form; see the witness linked on day 1.'}
   }
   $d|Add-Member -NotePropertyName editorialNote -NotePropertyValue ([ordered]@{es='';en=$e;pt=$p})
   $d|Add-Member -NotePropertyName editorialNoteBeforePrayerLanguages -NotePropertyValue @('en','pt')
   if($d.dayNumber -eq 1){$d|Add-Member -NotePropertyName editorialSourceUrls -NotePropertyValue ([ordered]@{es='';en='https://catholicnovenaapp.com/novenas/st-rita-novena/';pt='https://catholicnovenaapp.com/pt/novenas/novena-a-santa-rita/'})}
  }
 }
 $serialized=($j|ConvertTo-Json -Depth 40 -Compress)+[char]10
 $check=$serialized|ConvertFrom-Json
 for($i=0;$i -lt 9;$i++){
  $o=$old.days[$i];$n=$check.days[$i]
  foreach($pr in $o.PSObject.Properties){if($pr.Name -ne 'editorialNote'){Assert (($pr.Value|ConvertTo-Json -Depth 40 -Compress) -ceq ($n.($pr.Name)|ConvertTo-Json -Depth 40 -Compress)) "Protected field $id/$i/$($pr.Name)"}}
  foreach($lang in 'es','en','pt'){Assert ($n.prayer.$lang -ceq $o.prayer.$lang -and $n.meditation.$lang -ceq $o.meditation.$lang -and $n.prayer.$lang -ceq $n.meditation.$lang) "Prayer parity $id/$i/$lang"}
 }
 $sha=Hash-Text $serialized
 $f=@($fixture|Where-Object file -eq $file)
 Assert ($f.Count -eq 1 -and $f[0].sha256 -ceq $base[$id]) "Fixture $id"
 Assert ([regex]::Matches($fixtureRaw,$base[$id]).Count -eq 1) "Fixture replacement $id"
 $fixtureRaw=$fixtureRaw.Replace($base[$id],$sha)
 $rows=@($matrix|Where-Object archivo -eq $file)
 Assert ($rows.Count -eq 3) "Matrix rows $id"
 foreach($row in $rows){
  Assert ($row.sha256_candidato -ceq $base[$id] -and $row.verificado_integral -eq 'no_certificado') "Row $id"
  $row.sha256_candidato=$sha
  if($id -eq '122'){$row.accion_siguiente+=' | G1 H4/M1/M2: explicitar omisiones y temas editoriales; traductores importados no identificados; no restaurado; conserva enlace completo EN.'}
  elseif($row.idioma -ne 'es'){$row.accion_siguiente+=' | Contexto pastoral previo por idioma, con referencias CIC/AL, ausencia de propias y enlace D1; cuerpo intacto; revision pastoral independiente pendiente.'}
 }
 $updates[$path]=$serialized
 Write-Output "$id $($base[$id]) -> $sha (27 oraciones y meditaciones intactas)"
}
Assert ($matrix.Count -eq 792 -and $fixture.Count -eq 264) 'Counts'
$updates[$mp]=(($matrix|ConvertTo-Csv -NoTypeInformation)-join [char]10)+[char]10
$updates[$fp]=$fixtureRaw
if($Apply){foreach($p in $updates.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location).Path $p),$updates[$p],$utf8)}}
Write-Output "PASS Apply=$Apply; 54 pares oracion/meditacion; solo notas, seis hashes matriz y dos fixture; sin certificacion."
