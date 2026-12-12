$ErrorActionPreference='Stop'
$repo=(Resolve-Path '../../repo').Path
$entries=@(
 @{id='003';lang='es';url='https://catholicnovenaapp.com/es/novenas/novena-a-la-inmaculada-concepcion/'},
 @{id='003';lang='en';url='https://catholicnovenaapp.com/novenas/immaculate-conception-novena/'},
 @{id='096';lang='en';url='https://catholicnovenaapp.com/novenas/st-john-bosco-novena/'},
 @{id='096';lang='pt';url='https://catholicnovenaapp.com/pt/novenas/novena-a-sao-joao-bosco/'},
 @{id='132';lang='es';url='https://catholicnovenaapp.com/es/novenas/novena-a-san-sebastian/'},
 @{id='132';lang='en';url='https://catholicnovenaapp.com/novenas/st-sebastian-novena/'}
)
function Norm($s){([regex]::Replace($s,'\s+',' ')).Trim()}
function TextSHA($s){$h=[Security.Cryptography.SHA256]::Create();try{[BitConverter]::ToString($h.ComputeHash([Text.Encoding]::UTF8.GetBytes($s))).Replace('-','')}finally{$h.Dispose()}}
$rows=@(foreach($e in $entries){
 $a=Get-Content -LiteralPath (Join-Path $repo ('app/src/main/assets/novenas/'+$e.id+'.json')) -Raw -Encoding UTF8|ConvertFrom-Json
 # Read online in memory. Retain only SHA and comparison data, not the modern source body.
 $r=Invoke-WebRequest -UseBasicParsing -Uri $e.url -TimeoutSec 25
 $h=$r.Content
 for($i=1;$i -le 9;$i++){
  $m=[regex]::Match($h,('(?is)<h2\b[^>]*id="[^"]*?[-_]'+$i+'"[^>]*>.*?</h2>'))
  if(!$m.Success){throw "Heading missing $($e.id) $($e.lang) day $i"}
  $start=$m.Index+$m.Length
  $end=$h.IndexOf(('id="social-share-'+$i+'"'),$start)
  if($end -lt $start){throw 'End marker missing'}
  $chunk=$h.Substring($start,$end-$start)
  $paras=[regex]::Matches($chunk,'(?is)<p(?:\s[^>]*)?>.*?</p>')
  if($paras.Count -lt 2){throw 'Prayer paragraphs missing'}
  $source=Norm ((@($paras|ForEach-Object {[Net.WebUtility]::HtmlDecode(($_.Value -replace '(?is)<[^>]+>',' '))}) -join ' '))
  $local=Norm $a.days[$i-1].prayer.($e.lang)
  $same=$local -ceq $source
  $idx=-1
  if(!$same){$lim=[Math]::Min($local.Length,$source.Length);$idx=0;while($idx -lt $lim -and $local[$idx] -ceq $source[$idx]){$idx++}}
  [pscustomobject]@{ID=$e.id;Language=$e.lang;Day=$i;URL=$e.url;LocalNormalizedSHA=TextSHA $local;WitnessNormalizedSHA=TextSHA $source;Equal=$same;LocalLength=$local.Length;WitnessLength=$source.Length;FirstDifferentIndex=$idx;Paragraphs=$paras.Count}
 }
})
$rows|Export-Csv -LiteralPath './WITNESS-COMPARISON.csv' -NoTypeInformation -Encoding UTF8
$rows|Group-Object ID,Language | ForEach-Object {[pscustomobject]@{Family=$_.Name;Count=$_.Count;Exact=@($_.Group|Where-Object {$_.Equal}).Count}}
$rows|Where-Object {!$_.Equal}|Format-Table ID,Language,Day,LocalLength,WitnessLength,FirstDifferentIndex -AutoSize

