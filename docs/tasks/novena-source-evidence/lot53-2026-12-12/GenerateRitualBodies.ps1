param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot53-2026-12-12'
$base='app/src/main/assets/novenas'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
$spec=@(
 @{f='047';id='novena-a-san-alberto-magno';langs=@('es','pt');h='36e402e305ee1eac96a0df48da3d593cbe6e6d5dfc9a00323caa063f626db529';size=16;at=@(9);groups=@('FHG');kind='written_guard'},
 @{f='054';id='novena-a-san-antonio-maria-claret';langs=@('es','pt');h='70cfdfad6dddba79ce30b2432825f6c1b68cda972ffb13b7a7371cb7545f2f2f';size=15;at=@(8);groups=@('FHG');kind='written_guard'},
 @{f='154';id='novena-a-santa-elena';langs=@('en');h='a49be3cb3839a360c0c811e1dca6d78f0935f62f539bb699e3669cbbab9d70ec';size=22;at=@(10);groups=@('FHG');kind='written_guard'},
 @{f='039';id='novena-a-nuestra-senora-de-walsingham';langs=@('es','en','pt');h='b9b7101b45b86976ac908cf319e60455902491a3f2f07d61d2fe2b5649a3f231';size=58;at=@(2);groups=@('FHG');kind='written_guard'},
 @{f='025';id='novena-a-maria-reina-de-los-apostoles';langs=@('es','en','pt');h='43b56b7eb56be9c828fb88c520e89f40fbeaff29658ac993376459118a50f3ac';size=13;at=@(6);groups=@('FHG');kind='written_guard'},
 @{f='151';id='novena-a-santa-cristina-la-admirable';langs=@('es','en','pt');h='c153a912dc8c8640f3dccdc659d9f93579394a4bb6eb7c41a6c1b2315e2a6267';size=12;at=@(5);groups=@('FHG');kind='written_guard'},
 @{f='213';id='novena-al-inmaculado-corazon-de-maria';langs=@('en');h='2dd847e2192da57c658f339b2f80708e5729f2bfcf9b806f964074897b320ecb';size=12;at=@(6);groups=@('FHG');kind='written_guard'},
 @{f='213';id='novena-al-inmaculado-corazon-de-maria';langs=@('pt');h='2dd847e2192da57c658f339b2f80708e5729f2bfcf9b806f964074897b320ecb';size=17;at=@(6,10);groups=@('HHH','H');kind='written_guard'},
 @{f='212';id='novena-al-espiritu-santo-pentecostes';langs=@('en');h='a0d6d21b1e01c5872b34d97666cb3ba2c22ebbef6271de87e9035e5261a70669';size=25;at=@(13);groups=@('FHGGGGGGG');kind='legacy_guard'},
 @{f='217';id='novena-al-santo-rostro-de-jesus';langs=@('es','en','pt');h='52406f0ca3c95849d689e96043e9c742374b80ffb2fa8d7b6cb48c00dff5bda1';size=0;at=@();groups=@('FHHHG');kind='legacy_guard'},
 @{f='033';id='novena-a-nuestra-senora-de-la-paz';langs=@('es','en','pt');h='45a42ae4154c6596bafb853fedd0b8108c5fbc0870f205b8a18a65932d59d642';size=15;at=@(8,10);groups=@('FFF','HHH');kind='mixed_guard'}
)
$index=ReadText "$base/index.json"|ConvertFrom-Json
$old=Import-Csv 'docs/tasks/novena-source-evidence/lot52-2026-12-12/runtime-coverage.csv' -Encoding UTF8
$openings=@{
 es=@{F='^Padre nuestro, que estás en el cielo';H='^Dios te salve, María, llena';G='^Gloria al Padre, y al Hijo'}
 en=@{F='^Our Father, [Ww]ho art in heaven';H='^Hail,? Mary, full of grace';G='^Glory be to the Father, and to the Son'}
 pt=@{F='^Pai nosso,? que estais nos céus';H='^Ave Maria, cheia de graça';G='^Glória ao Pai, ao Filho'}
}
$rows=@();$lines=@('package com.example.ui.screens','','import com.example.data.models.AppLanguage','','// Full-body guards for separately reviewed written, mixed and abbreviated legacy forms.','private val furtherReviewedBodies = mapOf(')
foreach($s in $spec){
 $file=$s.f+'.json';$raw=ReadText "$base/$file"
 if((Sha $raw) -ne $s.h){throw "asset baseline $file"}
 if(@($index|? {$_.bodyFile -eq $file -and $_.id -eq $s.id}).Count -ne 1){throw 'index'}
 $a=$raw|ConvertFrom-Json
 if(($a.days.dayNumber -join ',') -ne '1,2,3,4,5,6,7,8,9'){throw 'days'}
 foreach($l in $s.langs){
  if(@($old|? {$_.file -eq $file -and $_.lang -eq $l}).Count){throw 'duplicate coverage'}
  $hashes=@();$reference=$null
  foreach($d in $a.days){
   $p=@($d.prayer.$l -split '\n\s*\n'|%{$_.Trim()}|?{$_})
   $at=@($s.at);$size=$s.size
   if($s.f -eq '217'){$size=@(18,21,21,23,20,19,24,21,30)[$d.dayNumber-1];$at=@($size-4)}
   if($p.Count -ne $size -or $d.prayer.$l -cne $d.meditation.$l){throw "shape $file $l D$($d.dayNumber)"}
   $written=@()
   if($s.kind -eq 'written_guard'){
    for($j=0;$j -lt $at.Count;$j++){
     $group=$s.groups[$j]
     for($k=0;$k -lt $group.Length;$k++){
      $i=$at[$j]+1+$k;$written+=$i
      if($p[$i] -cnotmatch $openings[$l][[string]$group[$k]]){throw "formula opening $file $l $i"}
     }
    }
   }elseif($s.kind -eq 'mixed_guard'){
    $written=@(9,11)
    if($p[9] -cnotmatch $openings[$l].F -or $p[11] -cnotmatch $openings[$l].H){throw 'mixed formulas'}
    $anchors=@{es=@('Padre nuestro (3 veces)','Dios te salve, María (3 veces)');en=@('Our Father (3 times)','Hail Mary (3 times)');pt=@('Pai-Nosso (3 vezes)','Ave-Maria (3 vezes)')}[$l]
    if(($p[8],$p[10] -join $nl) -cne ($anchors -join $nl)){throw 'mixed anchors'}
    $invoke=@{es='María, Reina de la Paz, ruega por nosotros.';en='Mary, Queen of Peace, pray for us.';pt='Maria, Rainha da Paz, rogai por nós.'}[$l]
    if((($p[12] -split '\n'|%{$_.Trim()}) -join $nl) -cne ((@($invoke,$invoke,$invoke)) -join $nl)){throw 'mixed invocations'}
   }else{
    if($s.f -eq '212'){
     if((($p[13] -split '\n'|%{$_.Trim()}) -join $nl) -cne ('Our Father and Hail Mary ONCE.'+$nl+'Glory be to the Father SEVEN TIMES.') -or !$p[14].StartsWith('O Lord Jesus Christ Who, before ascending into heaven')){throw 'Pentecost anchors'}
    }else{
     $anchor=@{es=@('Padre nuestro.','Dios te salve, María. (3 veces)','Gloria al Padre.');en=@('Our Father','Hail Mary x3','Glory Be');pt=@('Pai-Nosso.','Ave-Maria. (3 vezes)','Glória ao Pai.')}[$l]
     $invoke=@{es='Oh Rostro ensangrentado, oh Rostro divino, sea para Ti toda adoración.';en='O Bleeding Face, O Face Divine, be every adoration Thine.';pt='Ó Face ensanguentada, ó Face divina, a Vós toda adoração.'}[$l]
     if((($p[$at[0]] -split '\n'|%{$_.Trim()}) -join $nl) -cne ($anchor -join $nl) -or (($p[$at[0]+1] -split '\n'|%{$_.Trim()}) -join $nl) -cne (@($invoke,$invoke,$invoke) -join $nl)){throw 'Holy Face anchors'}
    }
   }
   $formula=@($written|%{$p[$_]})
   if($d.dayNumber -eq 1){$reference=$formula}
   if(($formula -join ($nl+$nl)) -cne ($reference -join ($nl+$nl))){throw 'written formula variation'}
   $actual=@(0..($p.Count-1)|?{ $j=$_; @($openings[$l].Values|?{$p[$j] -cmatch $_}).Count -gt 0 })
   # D9 has a separate written Gloria after the consecration, not a
   # developed version of the later rubric. Preserve it unchanged.
   $independent=@()
   if($s.f -eq '217' -and $d.dayNumber -eq 9){
    $independent=@(23)
    $standalone=@{
     es='Gloria al Padre, al Hijo y al Espíritu Santo.'+$nl+' Como era en el principio, ahora y siempre, por los siglos de los siglos.'+$nl+' Amén.'
     en='Glory be to the Father, and to the Son, and to the Holy Spirit. As it was in the beginning, is now, and will be forever. Amen.'
     pt='Glória ao Pai e ao Filho e ao Espírito Santo.'+$nl+' Como era no princípio, agora e sempre. Amém.'
    }[$l]
    if($p[23] -cne $standalone){throw 'D9 independent Gloria'}
   }
   $expectedMatches=@($written)+@($independent|?{$l -eq 'en'})
   if(($actual -join ',') -ne ($expectedMatches -join ',')){throw "unexpected written formula $file $l D$($d.dayNumber)"}
   $h=Sha ($p -join ($nl+$nl));$hashes+=$h
   $rows+=[pscustomobject][ordered]@{file=$file;id=$s.id;lang=$l;day=$d.dayNumber;kind=$s.kind;paragraphs=$size;anchors=($at -join ';');groups=($s.groups -join ';');written=($written -join ';');independent_written=($independent -join ';');asset_sha256=Sha $raw;body_sha256=$h;formula_sha256=Sha ($formula -join ($nl+$nl))}
  }
  $lines+=('    "'+$s.id+'|'+$l+'" to setOf(')
  foreach($h in ($hashes|Select-Object -Unique)){$lines+=('        "'+$h+'",')}
  $lines+='    ),'
 }
}
$lines+=@(')','','internal fun acceptsFurtherReviewedBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =','    furtherReviewedBodies[id + "|" + language.code]?.contains(reviewedBodyFingerprint(paragraphs)) ?: true')
if($rows.Count -ne 207){throw "expected 207 rows, got $($rows.Count)"}
$kt=($lines -join $nl)+$nl;$csv=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
"Kotlin $(Sha $kt) CSV $(Sha $csv); $($rows.Count) days, 23 pairs"
if($Apply){
 $dest='app/src/main/java/com/example/ui/screens/NovenaFurtherReviewedBodies.kt'
 if(Test-Path $dest){throw 'exists'}
 [IO.File]::WriteAllText((Join-Path (Get-Location) $dest),$kt,$u)
 [IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/ritual-bodies.csv"),$csv,$u)
}
