param([Parameter(Mandatory=$true)][string]$Repo,[Parameter(Mandatory=$true)][string]$Stage)
$ErrorActionPreference='Stop'
$archive=Join-Path $Repo 'docs/tasks/novena-source-evidence/intercede-2026-12-11-02'
. ([scriptblock]::Create((Get-Content (Join-Path $archive 'Compare-Helpers.ps1') -Raw -Encoding UTF8)))
$asset=Join-Path $Repo 'app/src/main/assets/novenas'
$utf8=New-Object System.Text.UTF8Encoding($false)
$ids=@('193','200','017','030','118','216','240')
$prior=@(Import-Csv (Join-Path $archive 'all-days.csv') -Encoding UTF8|Where-Object {$_.id -in $ids})
$groups=@(Import-Csv (Join-Path $archive 'manual-groups.csv') -Encoding UTF8|Where-Object {$_.id -in $ids})
function ReadJ($p){Get-Content -LiteralPath $p -Raw -Encoding UTF8|ConvertFrom-Json}
function Json($a){ConvertTo-Json -InputObject $a -Depth 100 -Compress}
function Once([string]$old,[string]$anchor,[string]$new){Assert (([regex]::Matches($old,[regex]::Escape($anchor))).Count -eq 1) "anchor not unique: $anchor";$old.Replace($anchor,$new)}
$hammer=@{es=@('Porque perseverasteis hasta la muerte, alcanzasteis la corona de la vida eterna.',' Recordad los peligros que nos rodean en este valle de lágrimas e interceded por nosotros en todas nuestras necesidades y adversidades.');en=@('Because you persevered till death, you gained the crown of eternal life.',' Remember the dangers that surround us in this vale of tears, and intercede for us in all our needs and adversities.');pt=@('Porque perseverastes até a morte, alcançastes a coroa da vida eterna.',' Lembrai-vos dos perigos que nos cercam neste vale de lágrimas e intercedei por nós em todas as nossas necessidades e adversidades.')}
$collect=@{es=@('Concede, te suplicamos, a los que te lo pedimos,','Señor Jesucristo, que dijiste: pedid y recibiréis; buscad y encontraréis; llamad y se os abrirá.');pt=@('Concedei, Vos pedimos, a nós que Vo-lo pedimos,','Senhor Jesus Cristo, que dissestes: pedi e recebereis; procurai e encontrareis; batei e abrir-se-vos-á.')}
$children=@{es='38 niños discapacitados';en='38 disabled children';pt='38 crianças deficientes'}
$findings=@{'200'='modern common petition omitted; SMC attributes parallel to a Poor Clare Cloistered Nun; permission and edition pending';'030'='modern EN common passage omitted; distinguish short and extended forms; rights pending';'118'='same 293 tokens; typographical discrepancy; underlying choir-family mixture needs decision';'240'='modern common section IV and sorrows/joys gaps; 30-day form preserved; historical witness not established'}
$rows=@();$hashes=@();$changed=0;$parity=0
foreach($id in $ids){
 $path=Join-Path $asset "$id.json";$base=ReadJ $path;$cand=ReadJ $path
 $expected=@($prior|Where-Object id -eq $id|Select-Object -ExpandProperty asset_sha256 -Unique)
 Assert ($expected.Count -eq 1 -and (Hash-File $path) -ceq $expected[0]) "archive base changed $id"
 $days=if($id -eq '240'){30}else{9};Assert ($base.days.Count -eq $days) "days $id"
 foreach($i in 0..($days-1)){
  $d=$base.days[$i];$n=$i+1;Assert ($d.dayNumber -eq $n) "day number $id/$n"
  foreach($l in 'es','en','pt'){
   $old=$d.prayer.$l;Assert ($old -ceq $d.meditation.$l) "base parity $id/$l/$n";$parity++
   $arch=@($prior|Where-Object {$_.id -eq $id -and $_.lang -eq $l -and [int]$_.day -eq $n})
   Assert ($arch.Count -eq 1 -and (Hash-Text (Norm $old)) -ceq $arch[0].local_norm_sha256) "local archive mismatch $id/$l/$n"
   $target=@($groups|Where-Object {$_.id -eq $id -and $_.lang -eq $l -and ($_.days -split ',') -contains [string]$n})
   Assert ($target.Count -le 1) 'duplicate group'
   $new=$old;$finding='outside discrepancy scope; preserved';$witness=''
   if($target.Count -eq 1){
    Assert ($target[0].local_sha256 -ceq $arch[0].local_norm_sha256 -and $target[0].source_sha256 -ceq $arch[0].source_norm_sha256) "archive groups $id/$l/$n"
    $finding=$findings[$id]
    if($id -eq '017'){
     $a=$hammer[$l][0];$replacement=$a+$hammer[$l][1];$new=Once $old $a $replacement
     Assert ((Once $new $replacement $a) -ceq $old) '017 inverse'
     $finding='restore historical 1909 common sentence; EN transcription, ES/PT own translations; partial form'
     $witness='https://archive.org/download/MaryHelpOfChristians/page/n281.jpg'
    }
    if($id -eq '216'){
     $a=$collect[$l][0];$replacement=$collect[$l][1]+"`n`n"+$a;$new=Once $old $a $replacement
     Assert ((Once $new $replacement $a) -ceq $old) '216 inverse'
     $finding='restore historical collect incipit from Raccolta 1910 Latin; own ES/PT translations'
     $witness='https://archive.org/download/theraccoltaorcol00unknuoft/page/n73.jpg'
    }
    if($id -eq '193'){
     if($n -eq 6){$a=$children[$l];$replacement=$a.Replace('38','37');$new=Once $old $a $replacement;Assert ((Once $new $replacement $a) -ceq $old) '193 inverse';$finding='first Beirut evacuation: 37 children; second evacuation separately reported; factual correction only';$witness='https://www.upi.com/Archives/1982/08/14/Mother-Teresa-leads-crippled-childen-from-west-Beirut/6869398145600/'}
     else{$finding='quote variant D4 EN; primary letter/edition needed; unchanged'}
    }
   }
   if($new -cne $old){$changed++;$cand.days[$i].prayer.$l=$new;$cand.days[$i].meditation.$l=$new}
   $rows+=[pscustomobject]@{id=$id;lang=$l;day=$n;scope=($target.Count -eq 1);source=$arch[0].url;archive_result=$arch[0].result;archive_source_sha256=$arch[0].source_norm_sha256;archive_local_sha256=$arch[0].local_norm_sha256;local_delta_tokens=$arch[0].local_delta_tokens;source_delta_tokens=$arch[0].source_delta_tokens;finding=$finding;historical_or_factual_witness=$witness;candidate_text_sha256=Hash-Text $new;body_changed=($new -cne $old);parity=$true}
  }
 }
 $out=$path
 if($id -in '017','193','216'){
  $out=Join-Path $Stage "$id-review.json";[IO.File]::WriteAllText($out,(Json $cand),$utf8);$check=ReadJ $out
  Assert ((Json $check) -ceq (Json $cand)) 'serialization'
  foreach($i in 0..($days-1)){foreach($l in 'es','en','pt'){Assert ($check.days[$i].prayer.$l -ceq $check.days[$i].meditation.$l) 'candidate parity';$check.days[$i].prayer.$l=$base.days[$i].prayer.$l;$check.days[$i].meditation.$l=$base.days[$i].meditation.$l}}
  Assert ((Json $check) -ceq (Json $base)) "other metadata changed $id"
 }
 Assert ((Hash-File $path) -ceq $expected[0]) "repo modified $id"
 $hashes+=[pscustomobject]@{id=$id;base_sha256=$expected[0];candidate_sha256=Hash-File $out;status=$(if($out -eq $path){'untouched'}else{'separate pending approval'})}
}
Assert ($parity -eq 252 -and @($rows|Where-Object scope).Count -eq 184 -and $changed -eq 48) "coverage $parity $changed"
$rows|Export-Csv (Join-Path $Stage 'day-evidence.csv') -Encoding UTF8 -NoTypeInformation
$hashes|Export-Csv (Join-Path $Stage 'hashes.csv') -Encoding UTF8 -NoTypeInformation
Write-Output 'PASS: 252 local hashes and parity, 184 discrepancy-scope combinations, 48 changes in separate candidates; 204 preserved.'
$hashes|Format-Table -AutoSize
