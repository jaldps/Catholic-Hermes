$ErrorActionPreference='Stop'
$repo=(Resolve-Path '../../repo').Path
. ([scriptblock]::Create((Get-Content -LiteralPath '../intercede-expanded-worker9/Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$formulas=Extract-Formulas
function Get-Text([string]$url){$r=Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 30;[Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray())}
function Read-Asset([string]$id){Get-Content -LiteralPath (Join-Path $repo "app/src/main/assets/novenas/$id.json") -Raw -Encoding UTF8|ConvertFrom-Json}
function Get-AssetHash([string]$id){Hash-File (Join-Path $repo "app/src/main/assets/novenas/$id.json")}
function Segment([string]$s,[string]$start,[string]$end){$a=$s.IndexOf($start,[StringComparison]::Ordinal);Assert ($a -ge 0) "Missing start anchor $start";$a+=$start.Length;$b=$s.IndexOf($end,$a,[StringComparison]::Ordinal);Assert ($b -gt $a) "Missing end anchor $end";Norm $s.Substring($a,$b-$a)}
$evidence=@();$base=@{}
foreach($id in @('106','222','235','277','278','100','114')){$base[$id]=Get-AssetHash $id}
# Historical OCR of the 1871 Shepherd translation, not a modern reprint. OCR cleanup is explicit;
# this is a token alignment, not a diplomatic transcription. Scan leaves 357–359 = pp.343–345.
$url='https://archive.org/download/liturgicalyear08gura/liturgicalyear08gura_djvu.txt'
$raw=Get-Text $url
$m=[regex]::Match($raw,'(?is)Glory\s+be\s+to\s+thee.{0,40}Lion\s+of\s+the\s+Tribe.*?heavenly\s+eloquence\.');Assert $m.Success 'Historical OCR prayer boundaries'
$s=$m.Value -replace '(?im)^\s*\d+\s+PASCHAL\s+TIME\.\s*$',' ' -replace '(?im)^\s*APRIL\s+11\.\s+ST\.\s+LEO\s+THE\s+GREAT\.\s+345\s*$',' ' -replace '(?im)^\s*[>\]]\s+St\.\s+(?:Luke|Matth\.).*?$',' ' -replace '(?m)(\p{L})-\s*\r?\n\s*(\p{L})','$1$2' -replace 'conferred\s+st','conferredst' -replace '\b0\b','O' -replace 'Brethren1','Brethren' -replace 'also\.1','also.'
$j=Read-Asset '106';Assert (($j.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') '106 local sequence'
foreach($d in $j.days){$p=$d.prayer.en;$start=$p.IndexOf('Glory be to thee, O Jesus',[StringComparison]::Ordinal);$end=$p.IndexOf('We also ask, St Leo',[StringComparison]::Ordinal);Assert ($start -ge 0 -and $end -gt $start) '106 local boundaries';$local=$p.Substring($start,$end-$start) -replace '\(mention request here…\)',' ' -replace '\(St\. Luke, xxii\. 32\.\)',' ' -replace '\(St\. Matth\. xxviii\. 18\)',' ';$local=Norm $local;$source=Norm $s;$stats=Compare-Body $local $source 'en';$evidence+=[pscustomobject]@{id='106';lang='en';day=$d.dayNumber;segment='historic_core_without_local_intentions_or_footnotes';source_url=$url;locator='1871 pp343-345 leaves357-359';base_sha256=$base['106'];local_sha256=Hash-Text $local;source_sha256=Hash-Text $source;local_tokens=$stats.local_tokens;source_tokens=$stats.source_tokens;prefix_tokens=$stats.prefix_tokens;suffix_tokens=$stats.suffix_tokens;comparison=$stats.result;note='OCR; no diplomatic identity claim'} }
$evidence|Export-Csv './comparison.csv' -Encoding UTF8 -NoTypeInformation
# 222: secondary 2026 transcription of the 1956 historical witness. The page discloses eight
# editorial corrections. Compare the six blocks without changing either text. This is not a scan collation.
$url='https://angelguard.app/es/oraciones/novena-de-aguinaldos'
$h=Get-Text $url
$first=[regex]::Match($h,'Oración para todos los días\\nBenignísimo Dios');Assert $first.Success '222 serialized text start'
$h=$h.Substring($first.Index).Replace('\n',"`n")
$last=[regex]::Match($h,'Día 9 · 24 de diciembre · [^\r\n]+\r?\n');Assert $last.Success '222 D9 heading'
$end=$h.IndexOf('virtudes cristianas.',$last.Index,[StringComparison]::Ordinal);Assert ($end -gt $last.Index -and $end-$last.Index -lt 6000) '222 D9 closing boundary'
$end+='virtudes cristianas.'.Length
$h=$h.Substring(0,$end);$h=[Net.WebUtility]::HtmlDecode($h)
$h=$h.Replace('\"','"')
$blocks=@{}
$blocks['common']=Segment $h "Oración para todos los días`n" "Consideración del día"
$blocks['mary']=Segment $h 'Oración a la Santísima Virgen' 'Oración a San José';$blocks['mary']=$blocks['mary'] -replace '^Que se dirá todos los días\s*',''
$blocks['joseph']=Segment $h 'Oración a San José' 'Aspiración para la venida del Niño Dios'
$blocks['joys']=Segment $h 'Aspiración para la venida del Niño Dios' 'Oración al Niño Jesús'
$blocks['child']=Segment $h 'Oración al Niño Jesús' 'Las consideraciones de los nueve días';$blocks['child']=$blocks['child'] -replace '^Para todos los días\s*',''
$j=Read-Asset '222';Assert (($j.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') '222 sequence'
foreach($d in $j.days){
    $n=$d.dayNumber;$local=$d.prayer.es
    $m=[regex]::Match($h,"Día $n · \d+ de diciembre · [^\r\n]+\r?\n");Assert $m.Success "222 source heading D$n"
    $tail=$h.Substring($m.Index+$m.Length)
    if($n -lt 9){$next=[regex]::Match($tail,"Día $($n+1) · \d+ de diciembre ·");Assert $next.Success "222 source next D$n";$proper=Norm $tail.Substring(0,$next.Index)}else{$proper=Norm $tail}
    Assert ($proper.Length -lt 6000) "222 extraction too long D$n"
    $blocks['proper']=$proper
    $lb=@{common=(Segment $local 'Oración para todos los días' 'Consideración del día');proper=(Segment $local 'Consideración del día' 'Oración a la Santísima Virgen');mary=(Segment $local 'Oración a la Santísima Virgen' 'Oración a san José');joseph=(Segment $local 'Oración a san José' 'Gozos');joys=(Segment $local 'Gozos' 'Oración al Niño Jesús');child=(Norm $local.Substring($local.IndexOf('Oración al Niño Jesús')+'Oración al Niño Jesús'.Length))}
    foreach($k in @('common','proper','mary','joseph','joys','child')){$l=Norm $lb[$k];$w=Norm $blocks[$k];$stats=Compare-Body $l $w 'es';$evidence+=[pscustomobject]@{id='222';lang='es';day=$n;segment=$k;source_url=$url;locator='secondary transcription based on 1956; named section/day';base_sha256=$base['222'];local_sha256=Hash-Text $l;source_sha256=Hash-Text $w;local_tokens=$stats.local_tokens;source_tokens=$stats.source_tokens;prefix_tokens=$stats.prefix_tokens;suffix_tokens=$stats.suffix_tokens;comparison=$stats.result;note='Not direct collation of original scan'} }
}
$evidence|Export-Csv './comparison.csv' -Encoding UTF8 -NoTypeInformation
foreach($id in $base.Keys){Assert ((Get-AssetHash $id) -ceq $base[$id]) "Base changed $id"}
$evidence|Group-Object id,segment,comparison|Select-Object Count,Name|Format-Table -AutoSize
