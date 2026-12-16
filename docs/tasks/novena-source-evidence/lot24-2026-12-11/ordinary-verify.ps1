param([Parameter(Mandatory=$true)][string]$Repo,[Parameter(Mandatory=$true)][string]$Stage)
$ErrorActionPreference='Stop'
$archive=Join-Path $Repo 'docs/tasks/novena-source-evidence/intercede-2026-12-11-02'
. ([scriptblock]::Create((Get-Content (Join-Path $archive 'Compare-Helpers.ps1') -Raw -Encoding UTF8)))
$utf8=New-Object System.Text.UTF8Encoding($false)
$asset=Join-Path $Repo 'app/src/main/assets/novenas'
$expected=@{'071'='827c96a0d10f1c6d773b7fffd5af69f0a416287a944dde40640427102528d6b5';'130'='710256f35f0375c12298b2c223c2c9843983105e0c5fbe0a48374e9c1374c40e';'133'='ae6344f257febbf391b21deb09583f54bb1b09f71ba9b2fe7ab8e7b74155f8db';'135'='39229582d0d5df8319eba8837d584595fdbad2ee13652a47026677546af1d124';'148'='de6be7a1a945d74ba89777c02503180806e1b705f3edee6a9b46a64c742a23d5';'161'='cac1634bf6a62b1968a3d49663b5a24c031d4c1cb081ae7596d773a3102b7746'}
function ReadJ($p){Get-Content -LiteralPath $p -Raw -Encoding UTF8|ConvertFrom-Json}
function Json($a){ConvertTo-Json -InputObject $a -Depth 100 -Compress}
function Once([string]$old,[string]$anchor,[string]$new){Assert (([regex]::Matches($old,[regex]::Escape($anchor))).Count -eq 1) 'anchor not unique';$old.Replace($anchor,$new)}
# Transcription from Guéranger, Septuagesima p298, scan n311. ES/PT are new translations from that old English witness.
$val=@{
 en='Pray, then, O holy Martyr, for the Faithful, who are so persevering in celebrating thy memory. The day of Judgment will reveal to us all thy glorious merits: oh! intercede for us, that we may then be made thy companions at the right hand of the Great Judge, and be united with thee eternally in heaven.'
 es='Ruega, pues, oh santo mártir, por los fieles que perseveran tanto en celebrar tu memoria. El día del Juicio nos revelará todos tus méritos gloriosos: ¡intercede por nosotros, para que entonces seamos compañeros tuyos a la diestra del gran Juez y estemos unidos a ti eternamente en el cielo!'
 pt='Rogai, pois, ó santo Mártir, pelos fiéis tão perseverantes em celebrar a vossa memória. O dia do Juízo há de revelar-nos todos os vossos gloriosos méritos: ó, intercedei por nós, para que então sejamos vossos companheiros à direita do grande Juiz e estejamos unidos a vós eternamente no céu!'
}
# Own translation of traditional O Doctor optime from AAS 1932 p160, adapted to the single existing intention.
$ant='Ó Doutor insigne, luz da santa Igreja, bem-aventurado Roberto, amante da lei divina, intercedei por nós junto do Filho de Deus, especialmente por'
$marker=@{en='(mention request here…)';pt='(mencione o pedido aqui…)'}
$prior=Import-Csv (Join-Path $archive 'all-days.csv') -Encoding UTF8
$groups=Import-Csv (Join-Path $archive 'manual-groups.csv') -Encoding UTF8
$rows=@();$hashes=@();$parity=0;$changed=0
foreach($id in '071','130','133','135','148','161'){
 $path=Join-Path $asset "$id.json";$base=ReadJ $path;$cand=ReadJ $path
 Assert ((Hash-File $path) -ceq $expected[$id]) "Base changed $id"
 Assert ($base.days.Count -eq 9) "day count $id"
 foreach($i in 0..8){
  $d=$base.days[$i];$n=$i+1;Assert ($d.dayNumber -eq $n) "day number $id"
  foreach($l in 'es','en','pt'){
   $old=$d.prayer.$l;Assert ($old -ceq $d.meditation.$l) "base parity $id/$l/$n";$parity++
   $target=@($groups|Where-Object {$_.id -eq $id -and $_.lang -eq $l -and ($_.days -split ',') -contains [string]$n})
   $arch=@($prior|Where-Object {$_.id -eq $id -and $_.lang -eq $l -and [int]$_.day -eq $n})
   Assert ($arch.Count -eq 1 -and $arch[0].asset_sha256 -ceq $expected[$id] -and (Hash-Text (Norm $old)) -ceq $arch[0].local_norm_sha256) "Archive hash mismatch $id/$l/$n"
   $new=$old;$finding='unchanged; archived exact or outside discrepancy'
   if($target.Count -gt 0){
    Assert ($target.Count -eq 1 -and $target[0].local_sha256 -ceq $arch[0].local_norm_sha256 -and $target[0].source_sha256 -ceq $arch[0].source_norm_sha256) "group evidence $id/$l/$n"
    $finding='gap against modern witness; historical exact passage/permission unresolved'
   }
   if($id -eq '130' -and $l -eq 'pt'){
     $new=Once $old $marker.pt ($ant+"`n`n"+$marker.pt)
     $finding='AAS XXIV p160; own PT translation and intention adaptation'
     Assert ((Once $new ($ant+"`n`n") '') -ceq $old) 'inverse antiphon'
   }
   if($id -eq '133'){
     $anchor=@{es='Oremos: Te suplicamos';en='Let us pray: Grant';pt='Oremos: Concedei'}[$l]
     $new=Once $old $anchor ($val[$l]+"`n`n"+$anchor)
     Assert ((Once $new ($val[$l]+"`n`n") '') -ceq $old) 'inverse Gueranger'
     $finding='Gueranger Septuagesima p298 historical paragraph; ES/PT new translation'
   }
   if($id -eq '148' -and $n -le 3){
     $finding=if($n -eq 3){'geographical variant; source now specifies Assisi/San Damiano; retain text pending adaptation decision'}else{'intention rubric wording difference'}
     if($l -ne 'es'){
       $a=if($l -eq 'en'){'mention your intentions here'}else{'mencione suas intenções aqui'}
       $new=Once $old $a $marker[$l]
       Assert (([regex]::Matches($new,[regex]::Escape($marker[$l]))).Count -eq 2) 'two intentional markers'
       $finding+='; standardize existing second rubric only'
     }
   }
   if($id -eq '161' -and $l -eq 'en'){
     $new=Once $old 'St. Germane,' 'St. Germanus of Auxerre,'
     Assert ((Once $new 'St. Germanus of Auxerre,' 'St. Germane,') -ceq $old) 'inverse name'
     $finding='name erratum only; missing opening petition not imported'
   }
   if($new -cne $old){$changed++;$cand.days[$i].prayer.$l=$new;$cand.days[$i].meditation.$l=$new}
   if($id -eq '161' -and $l -ne 'en'){$finding='opening petition absent; modern witness; permission pending'}
   $rows+=[pscustomobject]@{id=$id;lang=$l;day=$n;scope=($target.Count -eq 1);source=$arch[0].url;archive_result=$arch[0].result;archive_source_sha256=$arch[0].source_norm_sha256;archive_local_sha256=$arch[0].local_norm_sha256;local_delta_tokens=$arch[0].local_delta_tokens;source_delta_tokens=$arch[0].source_delta_tokens;finding=$finding;candidate_text_sha256=Hash-Text $new;body_changed=($old -cne $new);parity=$true}
  }
 }
 $out=$path
 if($id -in '130','133','148','161'){
  $out=Join-Path $Stage "$id-review.json"
  [IO.File]::WriteAllText($out,(Json $cand),$utf8)
  $check=ReadJ $out
  Assert ((Json $check) -ceq (Json $cand)) 'serialization'
  foreach($i in 0..8){foreach($l in 'es','en','pt'){
    Assert ($check.days[$i].prayer.$l -ceq $check.days[$i].meditation.$l) 'candidate parity'
    $check.days[$i].prayer.$l=$base.days[$i].prayer.$l
    $check.days[$i].meditation.$l=$base.days[$i].meditation.$l
  }}
  Assert ((Json $check) -ceq (Json $base)) "other metadata changed $id"
 }
 Assert ((Hash-File $path) -ceq $expected[$id]) "Repo modified $id"
 $hashes+=[pscustomobject]@{id=$id;base_sha256=$expected[$id];candidate_sha256=Hash-File $out;status=$(if($out -eq $path){'untouched'}else{'separate pending approval'})}
}
Assert ($parity -eq 162 -and @($rows|Where-Object scope).Count -eq 124 -and $changed -eq 51) "coverage $parity $changed"
$rows|Export-Csv (Join-Path $Stage 'day-evidence.csv') -Encoding UTF8 -NoTypeInformation
$hashes|Export-Csv (Join-Path $Stage 'hashes.csv') -Encoding UTF8 -NoTypeInformation
Write-Output 'PASS: 162 archive local hashes and parity, 124 target discrepancies, 51 changes in separate candidates; 111 bodies preserved.'
$hashes|Format-Table -AutoSize
