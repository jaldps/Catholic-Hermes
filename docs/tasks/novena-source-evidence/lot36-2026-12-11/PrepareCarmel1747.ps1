param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
$src='../audit-staging/lot36-coordinator-2588fdaf/015-PT-candidate.json'
$dst='docs/tasks/novena-restoration-r2-candidates/015-noronha-1747-annotated.json'
if((Get-FileHash $src).Hash -ne '172B0D7B543B665171479E9C39EEFC07CCA0103A9706AA7E802C7596633F5F2D'){throw 'Source changed'}
$old=[IO.File]::ReadAllText((Resolve-Path $src).Path,$utf8)|ConvertFrom-Json
$new=($old|ConvertTo-Json -Depth 20 -Compress)|ConvertFrom-Json
$rubric=@{es='Lo demás, como el primer día.';en='The rest as on the first day.';pt='O mais como no primeiro dia.'}
$origin=@{es='Variante histórica portuguesa atribuida en portada a D. Joana Tereza de Noronha e Nápoles, Lisboa, Pedro Ferreira, 1747 (Biblioteca Nacional de Portugal, R. 28079//12 P.). Transcripción modernizada según el expediente del facsímil; ES/EN son traducciones propias. La copia conservada tiene tiras recortadas y algunas lecturas inciertas; no se afirma integridad material absoluta. La rúbrica «Lo demás, como el primer día» consta en D2. Los bloques comunes se ofrecen cada día; en D3–9 no se presenta esa rúbrica como impresa.';en='Historical Portuguese variant attributed on the title page to D. Joana Tereza de Noronha e Nápoles, Lisbon, Pedro Ferreira, 1747 (National Library of Portugal, R. 28079//12 P.). Modernized transcription from the facsimile dossier; ES/EN are our own translations. The surviving copy has cut strips and some uncertain readings; absolute material completeness is not claimed. The rubric «The rest as on the first day» appears on D2. Common prayers are supplied every day; on D3–9 the rubric is not presented as printed.';pt='Variante histórica portuguesa atribuída na folha de rosto a D. Joana Tereza de Noronha e Nápoles, Lisboa, Pedro Ferreira, 1747 (Biblioteca Nacional de Portugal, R. 28079//12 P.). Transcrição modernizada conforme o expediente do fac-símile; ES/EN são traduções próprias. O exemplar conservado tem tiras recortadas e algumas leituras incertas; não se afirma integridade material absoluta. A rubrica «O mais como no primeiro dia» consta no D2. As orações comuns são oferecidas todos os dias; no D3–9 essa rubrica não é apresentada como impressa.'}
$pastoral=@{es='El escapulario es un sacramental, no una garantía automática de salvación. La gracia procede de Cristo; la devoción invita a la conversión, la oración y la caridad. Las expresiones históricas sobre otras órdenes o los réprobos no justifican desprecio ni coacción (CEC 1667–1670, 2106).';en='The scapular is a sacramental, not an automatic guarantee of salvation. Grace comes from Christ; devotion invites conversion, prayer and charity. Historical expressions about other orders or the reprobate do not justify contempt or coercion (CCC 1667–1670, 2106).';pt='O escapulário é um sacramental, não garantia automática de salvação. A graça procede de Cristo; a devoção convida à conversão, à oração e à caridade. Expressões históricas sobre outras ordens ou os réprobos não justificam desprezo nem coação (CIC 1667–1670, 2106).'}
if($old.days.Count -ne 9){throw 'Days'}
for($i=0;$i -lt 9;$i++){
 $a=$old.days[$i];$b=$new.days[$i]
 if($a.dayNumber -ne ($i+1)){throw 'Day sequence'}
 foreach($l in 'es','en','pt'){
  $parts=$a.prayer.$l -split '\n\n';$first=$old.days[0].prayer.$l -split '\n\n'
  if($a.prayer.$l -cne $a.meditation.$l -or ($parts[-4..-1] -join "`n`n") -cne ($first[-4..-1] -join "`n`n")){throw 'Common block mismatch'}
  if($i -gt 0 -and ($parts.Count -ne 6 -or $parts[1] -cne $rubric[$l])){throw 'Rubric mismatch'}
  $raw=if($i -ge 2){(@($parts[0])+@($parts[2..5])) -join "`n`n"}else{$a.prayer.$l}
  $b.prayer.$l=$raw;$b.meditation.$l=$raw;$b.editorialNote.$l=if($i -eq 0){$origin[$l]+' '+$pastoral[$l]}else{$pastoral[$l]}
  $back=$raw;if($i -ge 2){$parts2=$raw -split '\n\n';$back=(@($parts2[0],$rubric[$l])+@($parts2[1..4])) -join "`n`n"}
  if($back -cne $a.prayer.$l){throw 'Prayer reversal failed'}
 }
 $b|Add-Member -NotePropertyName editorialNoteBeforePrayer -NotePropertyValue $true
 $reverse=($b|ConvertTo-Json -Depth 20 -Compress)|ConvertFrom-Json;$reverse.prayer=$a.prayer;$reverse.meditation=$a.meditation;$reverse.editorialNote=$a.editorialNote;$reverse.PSObject.Properties.Remove('editorialNoteBeforePrayer')
 if(($reverse|ConvertTo-Json -Depth 20 -Compress) -cne ($a|ConvertTo-Json -Depth 20 -Compress)){throw 'Metadata changed'}
}
$raw=((($new|ConvertTo-Json -Depth 20) -replace '\r\n',"`n").TrimEnd()+"`n")
$sha=[Security.Cryptography.SHA256]::Create();try{$hash=([BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes($raw)))).Replace('-','').ToLowerInvariant()}finally{$sha.Dispose()}
Write-Host "PASS: 27 daily records, 21 editorial rubric removals, common and proper prayers exact, source note corrected. Candidate SHA=$hash"
if($Apply){if(Test-Path $dst){throw 'Candidate exists'};[IO.File]::WriteAllText((Join-Path (Get-Location) $dst),$raw,$utf8)}
