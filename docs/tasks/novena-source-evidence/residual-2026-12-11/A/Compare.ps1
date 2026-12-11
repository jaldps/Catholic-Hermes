param([Parameter(Mandatory=$true)][string]$Repo,[Parameter(Mandatory=$true)][string]$Stage)
$ErrorActionPreference='Stop'
[Console]::OutputEncoding=[Text.Encoding]::UTF8
$OutputEncoding=[Text.Encoding]::UTF8
. ([scriptblock]::Create((Get-Content (Join-Path $Repo 'docs/tasks/novena-source-evidence/intercede-2026-12-11-02/Compare-Helpers.ps1') -Raw -Encoding UTF8)))
$formulas=Extract-Formulas
# The mercy witness uses an ordered seven-step Chaplet rather than only paragraphs.
function Extract-MercyDay([string]$html,[int]$n){
 $h=[regex]::Match($html,"(?s)<h2[^>]*id=`"(?:day|dia|día)-$n`"[^>]*>.*?</h2>");Assert $h.Success "mercy day $n"
 $section=$html.Substring($h.Index+$h.Length);$end=$section.IndexOf("<div id=`"social-share-$n`"");Assert ($end -gt 0) 'mercy boundary'
 $section=[regex]::Replace($section.Substring(0,$end),'(?s)^.*?(?=<p(?:\s[^>]*)?>)','')
 Assert ([regex]::Matches($section,'(?i)<ol\b').Count -eq 1 -and [regex]::Matches($section,'(?i)<li\b').Count -eq 7 -and [regex]::Matches($section,'(?i)<p\b').Count -eq 5) 'mercy list shape'
 $parts=[regex]::Matches($section,'(?is)<(p|li)(?:\s[^>]*)?>(.*?)</\1>')
 Assert ($parts.Count -eq 12) 'mercy blocks'
 $remaining=[regex]::Replace($section,'(?is)<(p|li)(?:\s[^>]*)?>.*?</\1>','')
 Assert (!(Norm ($remaining -replace '(?i)</?ol(?:\s[^>]*)?>',''))) 'unexpected mercy content'
 [pscustomobject]@{body=Norm (($parts|ForEach-Object{Text-Html $_.Groups[2].Value}) -join ' ');paragraphs=12;core=Text-Html $parts[2].Groups[2].Value}
}
$matrix=Join-Path $Repo 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$mHash=Hash-File $matrix
$m=Import-Csv $matrix -Encoding UTF8
$fixture=Get-Content (Join-Path $Repo 'app/src/test/resources/novena-body-hashes.json') -Raw -Encoding UTF8|ConvertFrom-Json
$head=(git -C $Repo rev-parse HEAD).Trim()
$base='3b055e27109d67b7288a08aa081153e5fb445396'
$specs=@(
 @{id='002';slug='divine-mercy-novena';languages=@('en','pt');es='novena-a-la-divina-misericordia';pt='novena-a-divina-misericordia';titles=@{en='Divine Mercy Novena';pt='Divina Misericórdia'}},
 @{id='078';slug='st-gabriel-of-our-lady-of-sorrows-novena';languages=@('es','pt');es='novena-a-san-gabriel-de-la-dolorosa';pt='novena-a-sao-gabriel-de-nossa-senhora-das-dores';titles=@{es='Gabriel';pt='Gabriel'}},
 @{id='097';slug='st-john-of-damascus-novena';languages=@('es','en');es='novena-a-san-juan-damasceno';pt='novena-a-sao-joao-damasceno';titles=@{es='Juan Damasceno';en='John of Damascus'}},
 @{id='098';slug='st-john-of-god-novena';languages=@('es','pt');es='novena-a-san-juan-de-dios';pt='novena-a-sao-joao-de-deus';titles=@{es='Juan de Dios';pt='João de Deus'}}
)
$rows=@();$summary=@()
foreach($s in $specs){
 $id=$s.id;$relative="app/src/main/assets/novenas/$id.json";$p=Join-Path $Repo $relative
 $hash=Hash-File $p
 Assert ($hash -ceq ($fixture|Where-Object file -eq "$id.json").sha256) "fixture $id"
 $gitHash=(git -C $Repo rev-parse "$base`:$relative").Trim()
 Assert ($LASTEXITCODE -eq 0 -and (git -C $Repo hash-object -- $p).Trim() -ceq $gitHash) "base content changed $id"
 $a=Get-Content $p -Raw -Encoding UTF8|ConvertFrom-Json
 Assert ($a.days.Count -eq 9) "days $id"
 $enUrl="https://catholicnovenaapp.com/novenas/$($s.slug)/"
 foreach($l in $s.languages){
  $r=@($m|Where-Object {$_.archivo -eq "$id.json" -and $_.idioma -eq $l})
  Assert ($r.Count -eq 1 -and $r[0].sha256_candidato -ceq $hash) "matrix $id/$l"
  $url=if($l -eq 'en'){$enUrl}else{"https://catholicnovenaapp.com/$l/novenas/$($s[$l])/"}
  $html=Fetch $url
  $info=Page-Info $html $url $l $enUrl
  Assert ($info.title -match [regex]::Escape($s.titles[$l])) "source identity $id/$l $($info.title)"
  $one=@()
  foreach($i in 0..8){
   $d=$a.days[$i];$n=$i+1
   Assert ($d.dayNumber -eq $n -and $d.prayer.$l -ceq $d.meditation.$l) "day parity $id/$l/$n"
   $local=Norm $d.prayer.$l;$ex=if($id -eq '002'){Extract-MercyDay $html $n}else{Extract-WebDay $html $n};$web=$ex.body;$cmp=Compare-Body $local $web $l
   $coreResult='';$coreLocalHash='';$coreSourceHash=''
   if($id -eq '002'){
    $blocks=@($d.prayer.$l -split '\n\s*\n')
    $heading=if($l -eq 'en'){'Chaplet of Divine Mercy'}else{'Terço da Divina Misericórdia'}
    $at=@(0..($blocks.Count-1)|Where-Object {$blocks[$_] -ceq $heading})
    Assert ($at.Count -eq 1 -and $at[0] -ge 6) 'mercy local heading'
    $core=Norm ($blocks[3..($at[0]-1)] -join ' ')
    $coreResult=(Compare-Body $core $ex.core $l).result;$coreLocalHash=Hash-Text $core;$coreSourceHash=Hash-Text $ex.core
    Assert ($coreResult -eq 'exacto_normalizado') "mercy core $l/$n"
   }
   $row=[pscustomobject]@{id=$id;lang=$l;day=$n;url=$url;title=$info.title;asset_sha256=$hash;local_raw_sha256=Hash-Text $d.prayer.$l;local_norm_sha256=Hash-Text $local;source_norm_sha256=Hash-Text $web;result=$cmp.result;local_tokens=$cmp.local_tokens;source_tokens=$cmp.source_tokens;prefix_tokens=$cmp.prefix_tokens;suffix_tokens=$cmp.suffix_tokens;local_delta_tokens=$cmp.local_delta_tokens;source_delta_tokens=$cmp.source_delta_tokens;core_result=$coreResult;core_local_sha256=$coreLocalHash;core_source_sha256=$coreSourceHash;parity=$true}
   $rows+=$row;$one+=$row
   if($cmp.result -ne 'exacto_normalizado'){
    $t=@(Tokens $local);$v=@(Tokens $web)
    Write-Output "$id/$l/D$n $($cmp.result) delta $($cmp.local_delta_tokens)/$($cmp.source_delta_tokens)"
    if($id -eq '002'){
     $localDelta=($t[$cmp.prefix_tokens..($cmp.prefix_tokens+$cmp.local_delta_tokens-1)] -join ' ')
     $sourceDelta=if($cmp.source_delta_tokens -gt 0){$v[$cmp.prefix_tokens..($cmp.prefix_tokens+$cmp.source_delta_tokens-1)] -join ' '}else{''}
     if($n -eq 1){Write-Output ('local rubric delta: '+$localDelta);Write-Output ('source rubric delta: '+$sourceDelta)}
     $idx=$local.IndexOf($heading+' ',[StringComparison]::Ordinal)
     Assert ($idx -gt 0) 'missing local heading for comparison'
     $adjusted=$local.Remove($idx,$heading.Length+1)
     if($l -eq 'en'){$adjusted=$adjusted.Replace('Optional Opening Prayers','Pray the Optional Opening Prayers')}
     Assert ($adjusted -ceq $web) "mercy differs beyond heading/rubric $l/$n"
    }elseif($cmp.local_delta_tokens -le 12 -and $cmp.source_delta_tokens -le 12){
     if($cmp.local_delta_tokens -gt 0){Write-Output ('local: '+($t[$cmp.prefix_tokens..($cmp.prefix_tokens+$cmp.local_delta_tokens-1)] -join ' '))}
     if($cmp.source_delta_tokens -gt 0){Write-Output ('source: '+($v[$cmp.prefix_tokens..($cmp.prefix_tokens+$cmp.source_delta_tokens-1)] -join ' '))}
    }else{
     # Identify absent local blocks without exporting new copyrighted source text.
     $unmatched=@($d.prayer.$l -split '\n\s*\n'|Where-Object{!( $web.Contains((Norm $_)) )})
     Write-Output ('local nonmatching blocks '+$unmatched.Count+' incipits '+(($unmatched|ForEach-Object{$_.Substring(0,[Math]::Min(65,$_.Length))}) -join ' | '))
    }
   }
  }
  $summary+=[pscustomobject]@{id=$id;lang=$l;url=$url;title=$info.title;asset_sha256=$hash;days=$one.Count;local_distinct=@($one.local_norm_sha256|Sort-Object -Unique).Count;source_distinct=@($one.source_norm_sha256|Sort-Object -Unique).Count;exact=@($one|Where-Object result -eq exacto_normalizado).Count;results=(($one|Group-Object result|ForEach-Object{$_.Name+'='+$_.Count}) -join '; ');rights=$r[0].derechos_previo;permission=$r[0].permiso_documental_previo}
 }
 Assert ((Hash-File $p) -ceq $hash) "asset changed $id"
}
Assert ($rows.Count -eq 72 -and $summary.Count -eq 8 -and (Hash-File $matrix) -ceq $mHash) 'coverage or matrix changed'
$rows|Export-Csv (Join-Path $Stage 'day-evidence.csv') -NoTypeInformation -Encoding UTF8
$summary|Export-Csv (Join-Path $Stage 'combinations.csv') -NoTypeInformation -Encoding UTF8
[pscustomobject]@{head=$head;comparison_base=$base;matrix_sha256=$mHash;days=72;combinations=8;retrieved_utc=[DateTime]::UtcNow.ToString('o')}|ConvertTo-Json|Set-Content (Join-Path $Stage 'snapshot.json') -Encoding UTF8
$summary|Select-Object id,lang,days,exact,results|Format-Table -AutoSize
Write-Output 'PASS 72 days, eight language-specific canonical witnesses, base hashes and parity; no source bodies saved.'
