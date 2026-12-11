$ErrorActionPreference='Stop'
Invoke-Expression ((Get-Content ../audit-staging/Phase3-Lot08.ps1 -Encoding UTF8 -TotalCount 47) -join "`n")
$s='../audit-staging/phase3-055-074-015-195-worker9'
$t='../audit-staging/worker10-210-213-202'
$spec=@(
 @{n='015';base='267BFDC6D8DF029E58A557CE35B7609B5B5EE62AA0D8A316B3648F0CF68F439A';candidate='EA61BD8E0574711C7D12DE62E74CDC15B7134BCBBDA34B705BCB53C13F8695A4';langs=@('en');urls=@('https://catholicnovenaapp.com/novenas/our-lady-of-mt-carmel-novena/','https://www.vatican.va/content/john-paul-ii/en/messages/pont_messages/2001/documents/hf_jp-ii_mes_20010326_ordine-carmelo.html')},
 @{n='055';base='9277800261E936388739045E645FCC9C7E84BB7CCD63E31EBB79DD5D647541DC';candidate='A032683F96C7224D1FC36EAECBD5AFCBF0C9262CA3E92CA08F0A4FA5F023AF6E';langs=@('en','pt');urls=@('https://catholicnovenaapp.com/novenas/st-benedict-novena/','https://www.ewtn.com/catholicism/library/jubilee-medal-of-st-benedict-5415','https://catholicnovenaapp.com/pt/novenas/novena-a-sao-benedito/','https://arquidiocesebh.org.br/para-sua-fe/o-santo-do-dia/sao-benedito/')},
 @{n='074';base='438433D5380CE25F5C9EA7DCD360E066F87652A84570A068711FB61F3C9B84A9';candidate='2360E0DD250ED5674B3623FD5485DA7032EDAD0EC3FE08E766FB48E7F26BCA14';langs=@('es','pt');urls=@('https://catholicnovenaapp.com/es/novenas/novena-a-san-francisco-de-asis/','https://catholicnovenaapp.com/pt/novenas/novena-a-sao-francisco-de-assis/','https://www.devocionario.com/santos/asis_2.html','https://formacao.cancaonova.com/novena/reze-e-medite-novena-sao-francisco-de-assis/','https://ofs.org.br/prologo-da-regra-da-ofs-dos-que-nao-fazem-penitencia/','https://franciscanos.org.br/carisma/especiais/via-sacra-com-francisco','https://www.franciscanmedia.org/st-anthony-messenger/a-look-at-the-peace-prayer-of-st-francis/')},
 @{n='195';base='7AE1D22DE517E7DC7FDC2B70852AD23C397BCAF1806FE54457DC686FC9D45684';candidate='070EB4F2FD34B247B595F0C4966506B3057493AEF0BE3BE42F1A9773C194A631';langs=@('en');urls=@('https://catholicnovenaapp.com/novenas/st-therese-of-lisieux-novena/','https://ca.littleflower.org/prayers-sharing/prayers-to-st-therese/')},
 @{n='213';base='A010AA67B9F1CD8F1405C5823A39DC29B65F70CC7FCE0615FFEA71592DF35FB6';candidate='A4824386864C76DABD777C177BA736E29332DF591B2962213EC7036EE9482444';langs=@('en','pt');urls=@('https://adw.org/catholic-prayer/novena-prayer-to-the-immaculate-heart-of-mary/','https://amm.org/pray-with-us/special-prayers/novena-prayer-immaculate-heart-mary/','https://catholicnovenaapp.com/novenas/immaculate-heart-of-mary-novena/','https://catholicnovenaapp.com/pt/novenas/novena-ao-imaculado-coracao-de-maria/','https://www.tercodoshomensspsp.com.br/liturgia/novenas/Novena--Imaculado-Coracao-de-Maria','https://pocketterco.com.br/terco/novena-ao-imaculado-coracao-de-maria','https://www.vatican.va/roman_curia/congregations/cfaith/documents/rc_ddf_doc_20251104_mater-populi-fidelis_sp.html')}
)
function Same($a,$b){(ConvertTo-Json -InputObject $a -Depth 40 -Compress) -ceq (ConvertTo-Json -InputObject $b -Depth 40 -Compress)}
function Paras($x){@($x -split '\n\s*\n')}
function AddNote($d,$l,$text){if(!$d.PSObject.Properties['editorialNote']){$d|Add-Member -NotePropertyName editorialNote -NotePropertyValue ([pscustomobject]@{es='';en='';pt=''})};$d.editorialNote.$l=$text}
function AppendNote($old,$new){if([string]::IsNullOrWhiteSpace($old)){$new}else{$old+$sep+$new}}
$c015=(ReadText "$s/015.json")|ConvertFrom-Json
$c074=(ReadText "$s/074.json")|ConvertFrom-Json
$cycleEN=@((Paras $c015.days[0].prayer.en)[10..12])
$cycleES=@((Paras $c074.days[0].prayer.es)[8..10])
$pt=@((Paras $c074.days[0].prayer.pt)[28..36])
$avePT=$pt[3]
$changed=0
foreach($q in $spec){
 $n=$q.n;$path="$root/$n.json";$stage=if($n -eq '213'){$t}else{$s};$cp="$stage/$n.json"
 Check ((Get-FileHash $path).Hash -ceq $q.base) "base $n"
 Check ((Get-FileHash $cp).Hash -ceq $q.candidate) "candidate $n"
 $a=(ReadText $path)|ConvertFrom-Json;$b=(ReadText $path)|ConvertFrom-Json;$c=(ReadText $cp)|ConvertFrom-Json
 Check ($a.days.Count -eq 9 -and $c.days.Count -eq 9) "9 days $n"
 for($i=0;$i -lt 9;$i++){
  $x=$a.days[$i];$y=$b.days[$i];$z=$c.days[$i]
  Check ($x.dayNumber -eq ($i+1) -and $z.dayNumber -eq $x.dayNumber) "day $n $i"
  foreach($l in $q.langs){
   Check ($x.prayer.$l -ceq $x.meditation.$l -and $z.prayer.$l -ceq $z.meditation.$l) "pair $n $i $l"
   $old=$x.prayer.$l;$new=$z.prayer.$l;$note=$z.editorialNote.$l
   switch("$n/$l"){
    '015/en' {
      $expected=$old.Replace("Our Father"+$nl+" Hail Mary"+$nl+" Glory Be",($cycleEN -join $sep))
      Check ($expected -ceq $new -and $old -cne $new) "Carmel reverse $i"
    }
    '055/en' {Check ($new -ceq $old) "Benedict EN untouched"}
    '055/pt' {
      $new=$old
      $note='A oração comum dos nove dias coincide com a compilação Intercede, mas o mesmo núcleo é publicado pela Arquidiocese de Belo Horizonte para São Benedito de Palermo (franciscano), distinto de São Bento de Núrsia. A atribuição desta redação precisa de confirmação; mantém-se o texto anterior sem completar ou substituir a oração. A aprovação citada para São Benedito não se transfere a esta versão. Autor, edição e direitos não verificados.'
      if($i -eq 0){$note+=' Testemunhos: '+$q.urls[2]+' ; '+$q.urls[3]}
    }
    '074/es' {
      Check ($old.Replace('Padrenuestro, Avemaría y Gloria',($cycleES -join $sep)) -ceq $new -and $old -cne $new) "Francis ES reverse $i"
    }
    '074/pt' {
      $expected=$old.Replace('Absolvei, Senhor','Absorvei, Senhor').Replace('desfeiçoai-me','desafeiçoai-me').Replace('Rezar 3 Pai-Nossos, 3 Ave-Marias, 3 Glórias ao Pai.',($pt -join $sep))
      Check ($expected -ceq $new -and $old -cne $new) "Francis PT reverse $i"
    }
    '195/en' {Check ($new -ceq $old) "Therese EN untouched"}
    '213/en' {
      Check ($new -ceq $old) "213 EN candidate body unchanged"
      $new=$old.Replace(('Our Father'+$sep+'Hail Mary'+$sep+'Glory Be'),($cycleEN -join $sep))
      Check ($new -cne $old) "213 EN exact cycle $i"
      $note=AppendNote $x.editorialNote.en 'The repeated English supplication is attested by the Archdiocese of Washington and the Association of the Miraculous Medal. The sign of the cross, intention and one Our Father, Hail Mary and Glory Be follow the local Intercede form; the traditional formulas are written out here. No distinct daily prayer has been established as missing. Author and rights in the exact wording remain unverified. Mary intercedes with Christ, the one Redeemer.'
      if($i -eq 0){$note+=' Witnesses: '+($q.urls[0..2] -join ' ; ')}
    }
    '213/pt' {
      $p=Paras $old;$r=Paras $new
      Check ($p.Count -eq 14 -and $r.Count -eq 14 -and $p[2].EndsWith(' (pede-se a graça).') -and $p[6] -ceq 'Três Ave-Marias.' -and $p[7] -ceq '(mencione o pedido aqui…)') "213 old anchors $i"
      Check ($r[2] -ceq $p[2].Substring(0,$p[2].Length-' (pede-se a graça).'.Length) -and $r[3] -ceq $p[7] -and (Same $r[4..7] $p[3..6]) -and (Same $r[8..13] $p[8..13])) "213 relocation only $i"
      Check ($r[8].EndsWith(' Amém. Ave-Maria.')) "213 last rubric $i"
      $new=$new.Replace('Três Ave-Marias.',((@($avePT,$avePT,$avePT)) -join $sep)).Replace(' Amém. Ave-Maria.',(' Amém.'+$sep+$avePT))
      $note=AppendNote $x.editorialNote.pt $note
      if($i -eq 0){$note+=' Testemunhos: '+($q.urls[3..5] -join ' ; ')}
      if($i -eq 3){$note+=' O título Corredentora/Medianeira pertence à redação testemunhada; a decisão pastoral sobre sua recitação à luz de Mater Populi fidelis (2025) continua pendente.'}
    }
    default {throw "unexpected $n $l"}
   }
   if($n -in @('015','055','074','195') -and "$n/$l" -ne '055/pt'){
     $prior=[string]$x.editorialNote.$l
     if($prior){Check ($note.StartsWith($prior,[StringComparison]::Ordinal)) "prior note $n $l $i"}
     $addition=$note.Substring($prior.Length)
     $addition=$addition.Replace('Source/testemunho/fuente:',$(if($l -eq 'en'){'Witness:'}elseif($l -eq 'pt'){'Testemunho:'}else{'Testigo:'}))
     if($i -gt 0){$addition=[regex]::Replace($addition,' (Witness|Testemunho|Testigo): https://\S+\s*$','');$addition=[regex]::Replace($addition,' \(https://[^)]+\)','')}
     $note=$prior+$addition
   }
   Check (![string]::IsNullOrWhiteSpace($note)) "note $n $l $i"
   $y.prayer.$l=$new;$y.meditation.$l=$new;AddNote $y $l $note
   if($old -cne $new){$changed++}
  }
  foreach($l in 'es','en','pt'){if($l -notin $q.langs){Check ($x.prayer.$l -ceq $y.prayer.$l -and $x.meditation.$l -ceq $y.meditation.$l -and ([string]$x.editorialNote.$l) -ceq ([string]$y.editorialNote.$l)) "protected $n $l"}}
  foreach($f in $x.PSObject.Properties){if($f.Name -notin @('prayer','meditation','editorialNote')){Check (Same $f.Value $y.($f.Name)) "metadata $n $i $($f.Name)"}}
 }
 $key=($matrix|Where-Object archivo -eq "$n.json"|Select-Object -First 1).id
 $pf=@(Get-ChildItem "$root/provenance/p*.json"|Where-Object {(ReadText $_.FullName).Contains('"id": "'+$key+'"')})
 Check ($pf.Count -eq 1) "provenance $n"
 $src=UpdateSources $pf[0].Name $key $q.urls
 $status=@{};$next=@{}
 foreach($l in $q.langs){
  $status[$l]='cotejo_exacto_testigo_moderno_pendiente_derechos'
  $next[$l]='9/9 cotejadas; conservar familia local; autor, permiso, critica independiente y validacion final pendientes.'
 }
 switch($n){
  '055' {$status.pt='variante_documentada_pendiente_decision';$next.pt='9/9 coinciden con Intercede, pero la arquidiocesis atestigua el nucleo para Sao Benedito de Palermo. Identidad sin resolver; cuerpo intacto, no activar candidato.'}
  '074' {$status.es='variante_documentada_pendiente_cotejo_integral';$status.pt=$status.es;$next.es='9/9 forma breve cotejada; ciclo escrito. Nueve propias de familia extensa no importadas; decision de alcance y derechos pendientes.';$next.pt='9/9 forma breve cotejada; 3 PN + 3 AM + 3 Gloria escritos, dos erratas Absorbeat corregidas con testigos. Familia extensa distinta; derechos y critica pendientes.'}
  '195' {$status.en='omision_documentada_pendiente_fuente_reutilizable';$next.en='9/9: falta invocacion inicial de segunda oracion en compilacion moderna; no importada. Cuerpo intacto; permiso o fuente reutilizable pendiente.'}
  '213' {$status.pt='orden_y_erratas_corregidos_pendiente_critica';$next.pt='9 propias; marcador en lugar testimoniado; 3+1 AM escritas. D4 titulo Corredentora/Medianeira pendiente decision pastoral explicita; derechos pendientes.';$next.en='9/9 forma breve corroborada; ciclo escrito, no se imponen propias de otra familia. Autor y derechos pendientes.'}
 }
 Prepare $n $b $status $src $next
}
Check ($changed -eq 45 -and $prepared.Count -eq 5 -and $matrix.Count -eq 792) "expected 45 changed fields, 5 assets; actual $changed"
foreach($p in $provs.Keys){$null=$provs[$p]|ConvertFrom-Json}
if($env:NOVENA_LOT22_APPLY -ne 'YES'){Write-Host 'Dry run OK';exit 0}
foreach($p in $prepared.Keys){WriteText $p $prepared[$p]}
foreach($p in $provs.Keys){WriteText $p $provs[$p]}
WriteText $hp $state.hashes
WriteText $mp (($matrix|ConvertTo-Csv -NoTypeInformation)-join $nl)
Write-Host 'Lot 22 applied; do not rerun.'
