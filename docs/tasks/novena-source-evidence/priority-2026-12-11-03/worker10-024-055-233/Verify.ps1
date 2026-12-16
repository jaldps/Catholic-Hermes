param([string]$Repo,[string]$Stage)
$ErrorActionPreference='Stop'
if(!$Stage){$Stage=$PSScriptRoot}
if(!$Repo){$Repo=Join-Path (Split-Path (Split-Path $Stage -Parent) -Parent) 'repo'}
$asset=Join-Path $Repo 'app/src/main/assets/novenas'
$utf8=New-Object System.Text.UTF8Encoding($false)
function Assert($ok,$msg){if(!$ok){throw $msg}}
function Hash($p){(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash}
function TH([string]$s){$sha=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes($s))).Replace('-','')}finally{$sha.Dispose()}}
function ReadJson($p){Get-Content -LiteralPath $p -Raw -Encoding UTF8 | ConvertFrom-Json}
function Json($a){ConvertTo-Json -InputObject $a -Compress -Depth 100}
function Norm([string]$s){([regex]::Replace($s.Normalize([Text.NormalizationForm]::FormC),'\s+',' ')).Trim()}
function ExtractDay($html,$n){
  $h=[regex]::Match($html,('(?is)<h2\b[^>]*id="[^"]*?[-_]'+$n+'"[^>]*>.*?</h2>'))
  Assert $h.Success "Missing day $n"
  $start=$h.Index+$h.Length
  $end=$html.IndexOf(('id="social-share-'+$n+'"'),$start)
  Assert ($end -gt $start) "Missing end $n"
  $paras=[regex]::Matches($html.Substring($start,$end-$start),'(?is)<p(?:\s[^>]*)?>.*?</p>')
  Assert ($paras.Count -gt 0) "Empty web day $n"
  Norm ((@($paras | ForEach-Object {[Net.WebUtility]::HtmlDecode(($_.Value -replace '(?is)<[^>]+>',' '))}) -join ' '))
}
$expected=@{'024'='16A8BC7F9092326A111C195CC2DA1477977068BFCB0C68EA420108CA82C0D930';'055'='95EBC410E5B7739C135CC12231FF1E4649382C01DCE0DA4D0B55815BA5DDCE2C';'233'='9FBC022D2B2D235BA9C1C393EDACF93FB8655C6E2AA6F813337974E4B52E7167'}
$specs=@(
  @{id='024';lang='en';url='https://catholicnovenaapp.com/novenas/mary-undoer-of-knots-novena/';heading='MARY UNDOER OF KNOTS NOVENA';rubric1='Say the first 3 decades of the Rosary.';rubric2='Say the last 2 decades of the rosary'},
  @{id='024';lang='pt';url='https://catholicnovenaapp.com/pt/novenas/novena-a-nossa-senhora-desatadora-dos-nos/';heading='NOVENA A NOSSA SENHORA DESATADORA DOS NÓS';rubric1='Reze os três primeiros mistérios do Terço.';rubric2='Reze os dois últimos mistérios do Terço'},
  @{id='055';lang='pt';url='https://catholicnovenaapp.com/pt/novenas/novena-a-sao-benedito/';heading='Novena a São Bento - Proteção e Estudos'},
  @{id='233';lang='en';url='https://catholicnovenaapp.com/novenas/epiphany-holy-magi-novena/';heading='Magi'}
)
$all=@{}; $rows=@(); $hashes=@()
foreach($id in $expected.Keys){
  $p=Join-Path $asset "$id.json";Assert ((Hash $p) -ceq $expected[$id]) "Base hash $id changed"
  $a=ReadJson $p;Assert ($a.days.Count -eq 9) "days $id"
  foreach($i in 0..8){
    Assert ($a.days[$i].dayNumber -eq ($i+1)) "number $id"
    foreach($l in 'es','en','pt'){Assert ($a.days[$i].prayer.$l -ceq $a.days[$i].meditation.$l) "parity $id $l $i"}
  }
  $all[$id]=$a
}
foreach($s in $specs){
  $r=Invoke-WebRequest -UseBasicParsing -Uri $s.url -TimeoutSec 25
  $html=$r.Content
  $h=[regex]::Match($html,'(?is)<h1\b[^>]*>(.*?)</h1>')
  $heading=Norm ([Net.WebUtility]::HtmlDecode(($h.Groups[1].Value -replace '<[^>]+>',' ')))
  Assert ($heading -match [regex]::Escape($s.heading)) "Unexpected heading $($s.id) $heading"
  $canon=[regex]::Match($html,'(?is)<link\b(?=[^>]*\brel="canonical")(?=[^>]*\bhref="([^"]+)")[^>]*>')
  Assert ($canon.Success -and $canon.Groups[1].Value.TrimEnd('/') -ceq $s.url.TrimEnd('/')) "canonical $($s.id)"
  $lang=$s.lang
  $a=$all[$s.id]
  foreach($d in $a.days){
    $old=$d.prayer.$lang
    $b=@($old -split '\n\s*\n'|ForEach-Object {$_.Trim()})
    $local=Norm $old; $source=ExtractDay $html $d.dayNumber
    if($s.id -eq '024'){
      Assert ($b.Count -eq 17 -and $b[4] -ceq $s.rubric1 -and $b[6] -ceq $s.rubric2) "Rosary shape $lang $($d.dayNumber)"
    }
    $candidate=$old
    if($s.id -eq '233'){
      Assert (([regex]::Matches($old,'true Son of justice')).Count -eq 1) "233 anchor"
      $candidate=$old.Replace('true Son of justice','true Sun of justice')
      Assert ((Norm $candidate) -ceq $source) "233 other discrepancy $($d.dayNumber)"
      Assert ($candidate.Replace('true Sun of justice','true Son of justice') -ceq $old) "233 reverse"
      $finding='historical p1003: Son to Sun only; modern witness exact after correction'
    }else{
      Assert ($local -ceq $source) "Other discrepancy $($s.id) $lang $($d.dayNumber) local=$($local.Length) web=$($source.Length)"
      $finding=if($s.id -eq '055'){'exact normalized; identity conflict unresolved'}else{'exact normalized; one rosary split 3+2'}
    }
    $rows += [pscustomobject]@{id=$s.id;language=$lang;day=$d.dayNumber;url=$s.url;heading=$heading;base_text_sha256=TH $old;normalized_local_sha256=TH $local;normalized_source_sha256=TH $source;normalized_candidate_sha256=TH (Norm $candidate);finding=$finding;changed=($candidate -cne $old);parity=$true}
  }
}
$a=$all['233'];$base=ReadJson (Join-Path $asset '233.json')
foreach($i in 0..8){$a.days[$i].prayer.en=$a.days[$i].prayer.en.Replace('true Son of justice','true Sun of justice');$a.days[$i].meditation.en=$a.days[$i].prayer.en}
$candidatePath=Join-Path $Stage '233-en-typo.json'
$serialized=Json $a
[IO.File]::WriteAllText($candidatePath,$serialized,$utf8)
$c=ReadJson $candidatePath
Assert ((Json $c) -ceq $serialized) 'serialization'
foreach($i in 0..8){
  Assert ($c.days[$i].prayer.en -ceq $c.days[$i].meditation.en) 'candidate parity'
  $c.days[$i].prayer.en=$c.days[$i].prayer.en.Replace('true Sun of justice','true Son of justice');$c.days[$i].meditation.en=$c.days[$i].prayer.en
}
Assert ((Json $c) -ceq (Json $base)) 'other fields changed'
foreach($id in $expected.Keys){$h=Hash (Join-Path $asset "$id.json");Assert ($h -ceq $expected[$id]) "Repo changed $id";$hashes+=[pscustomobject]@{id=$id;base_sha256=$h;candidate_sha256=$(if($id -eq '233'){Hash $candidatePath}else{$h})}}
Assert ($rows.Count -eq 36 -and @($rows|Where-Object changed).Count -eq 9) 'Coverage'
$rows|Export-Csv -LiteralPath (Join-Path $Stage 'day-evidence.csv') -NoTypeInformation -Encoding UTF8
$hashes|Export-Csv -LiteralPath (Join-Path $Stage 'hashes.csv') -NoTypeInformation -Encoding UTF8
Write-Output 'PASS: 36 witnesses, 81 base parity checks, 9 EN body changes only; inverse proves all other fields unchanged.'
$hashes|Format-Table -AutoSize
