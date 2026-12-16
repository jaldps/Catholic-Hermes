$ErrorActionPreference = 'Stop'
$stage = $PSScriptRoot
if (!$stage) { $stage = (Get-Location).Path }
$repo = Join-Path (Split-Path (Split-Path $stage -Parent) -Parent) 'repo'
$assets = Join-Path $repo 'app/src/main/assets/novenas'
$matrixPath = Join-Path $repo 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$selection = [ordered]@{
    '079'='st-gerard-majella-novena'; '080'='st-gregory-the-great-novena'; '081'='st-homobonus-novena';
    '082'='st-ignatius-loyola-novena'; '083'='st-isidore-of-seville-novena'; '084'='st-isidore-the-farmer-novena';
    '085'='sts-joachim-and-anne-novena'; '086'='st-john-henry-newman-novena'; '087'='st-george-novena';
    '088'='st-joseph-cupertino-novena'; '089'='st-jose-luis-sanchez-del-rio-novena'; '090'='st-giuseppe-moscati-novena';
    '091'='st-joseph-the-worker-novena'; '093'='st-josemaria-escriva-novena'; '095'='st-john-the-baptist-novena';
    '099'='st-john-of-the-cross-novena'; '100'='st-juan-diego-novena'; '101'='st-john-vianney-novena';
    '102'='st-john-neumann-novena'; '105'='st-justin-martyr-novena'; '106'='pope-st-leo-the-great-novena';
    '107'='st-lawrence-novena'; '108'='st-luke-novena'; '109'='st-aloysius-gonzaga-novena';
    '110'='st-louis-de-montfort-novena'; '112'='sts-louis-and-zelie-martin-novena'; '114'='st-martin-of-tours-novena';
    '115'='st-matthew-novena'; '116'='st-matthias-apostle-novena'; '117'='st-maximilian-kolbe-novena'
}
$excluded = @('012','262','263','267','268','269','271','276','001','003','004','005','011','015','016','025','033','037','039','047','053','054','055','074','077','096','132','151','154','167','176','178','184','195','202','210','213','243')
function Assert($condition,[string]$message) { if (!$condition) { throw $message } }
function Hash-Text([string]$s) { $sha=[Security.Cryptography.SHA256]::Create(); try { ([BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($s)))).Replace('-','').ToLowerInvariant() } finally { $sha.Dispose() } }
function Hash-File([string]$p) { (Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash.ToLowerInvariant() }
function Norm([string]$s) { ([regex]::Replace($s.Normalize([Text.NormalizationForm]::FormC),'\s+',' ')).Trim() }
function Text-Html([string]$s) { Norm ([Net.WebUtility]::HtmlDecode([regex]::Replace($s,'<[^>]*>',' '))) }
function Tokens([string]$s) { @([regex]::Matches($s.ToLowerInvariant(),'[\p{L}\p{M}\p{N}]+') | ForEach-Object Value) }
function Is-Subsequence([string[]]$small,[string[]]$large) {
    if(!$small.Count -or $small.Count -ge $large.Count) { return $false }
    $i=0; foreach($t in $large) { if($i -lt $small.Count -and $t -ceq $small[$i]) { $i++ } }
    return ($i -eq $small.Count)
}
function Extract-Formulas {
    $kt=Get-Content -LiteralPath (Join-Path $repo 'app/src/main/java/com/example/ui/screens/RosaryScreen.kt') -Raw -Encoding UTF8
    $all=@{es=@();en=@();pt=@()}
    foreach($name in @('ourFather','hailMary','gloryBe')) {
        $m=[regex]::Match($kt,"(?s)private fun $name\(lang: AppLanguage\) = Said\((.*?)\r?\n\)")
        Assert $m.Success "Missing formula $name"
        $q=[regex]::Matches($m.Groups[1].Value,'"([^"\r\n]+)"'); Assert ($q.Count -eq 6) "Formula shape $name"
        $i=0; foreach($l in @('es','en','pt')) { $all[$l]+=($q[$i].Groups[1].Value+' '+$q[$i+3].Groups[1].Value); $i++ }
    }
    return $all
}
function Compress-Formulas([string]$s,[string]$lang) {
    $names=@{es=@('Padrenuestro','Avemaría','Gloria');en=@('Our Father','Hail Mary','Glory Be');pt=@('Pai Nosso','Ave Maria','Glória ao Pai')}
    for($i=0;$i -lt 3;$i++){ $s=$s.Replace($formulas[$lang][$i],$names[$lang][$i]) }
    return $s
}
function Compare-Body([string]$local,[string]$web,[string]$lang) {
    $a=@(Tokens $local); $b=@(Tokens $web)
    $prefix=0; while($prefix -lt [Math]::Min($a.Count,$b.Count) -and $a[$prefix] -ceq $b[$prefix]){$prefix++}
    $suffix=0; while($suffix -lt ([Math]::Min($a.Count,$b.Count)-$prefix) -and $a[$a.Count-1-$suffix] -ceq $b[$b.Count-1-$suffix]){$suffix++}
    $kind='diferencia_mixta_revisar'
    if($local -ceq $web){$kind='exacto_normalizado'}
    elseif(($a -join ' ') -ceq ($b -join ' ')){$kind='solo_puntuacion_mayusculas_revisar'}
    elseif((Compress-Formulas $local $lang) -cne $local -and ((Tokens (Compress-Formulas $local $lang)) -join ' ') -ceq ($b -join ' ')){$kind='expansion_formulas_locales_verificada'}
    elseif(Is-Subsequence $a $b){$kind='posible_faltante_local_revisar'}
    elseif(Is-Subsequence $b $a){$kind='adicion_local_revisar'}
    return [pscustomobject]@{result=$kind;local_tokens=$a.Count;source_tokens=$b.Count;prefix_tokens=$prefix;suffix_tokens=$suffix;local_delta_tokens=$a.Count-$prefix-$suffix;source_delta_tokens=$b.Count-$prefix-$suffix}
}
function Fetch([string]$url) {
    $r=Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 20
    Assert ($r.StatusCode -eq 200) 'HTTP not 200'
    Assert ($r.BaseResponse.ResponseUri.AbsoluteUri -ceq $url) 'Unexpected redirect'
    return $r.Content
}
function Alt-Links([string]$html) {
    $links=@{}
    foreach($m in [regex]::Matches($html,'<link\s+rel="alternate"\s+hreflang="([^"]+)"\s+href="([^"]+)"[^>]*>')) { $links[$m.Groups[1].Value]=[Net.WebUtility]::HtmlDecode($m.Groups[2].Value) }
    return $links
}
function Page-Info([string]$html,[string]$url,[string]$lang,[string]$enUrl) {
    $lm=[regex]::Match($html,'<html\b[^>]*\blang="([^"]+)"'); Assert ($lm.Success -and $lm.Groups[1].Value -ceq $lang) 'HTML lang mismatch'
    $canon=[regex]::Match($html,'<link\s+rel="canonical"\s+href="([^"]+)"'); Assert ($canon.Success -and $canon.Groups[1].Value -ceq $url) 'Canonical URL mismatch'
    $alt=Alt-Links $html; Assert ($alt['en'] -ceq $enUrl -and $alt[$lang] -ceq $url) 'Hreflang mismatch'
    $h1=[regex]::Match($html,'(?s)<h1\b[^>]*class="novena-hero__title"[^>]*>(.*?)</h1>'); Assert $h1.Success 'Missing novena title'
    $days=@([regex]::Matches($html,'(?s)<h2[^>]*id="(?:day|dia|día)-(\d+)"[^>]*>.*?</h2>') | ForEach-Object { [int]$_.Groups[1].Value })
    Assert (($days -join ',') -ceq '1,2,3,4,5,6,7,8,9') 'Source day sequence mismatch'
    return [pscustomobject]@{title=(Text-Html $h1.Groups[1].Value);days=$days.Count}
}
function Extract-WebDay([string]$html,[int]$n) {
    $h=[regex]::Match($html,"(?s)<h2[^>]*id=`"(?:day|dia|día)-$n`"[^>]*>.*?</h2>"); Assert $h.Success "Missing source day $n"
    $section=$html.Substring($h.Index+$h.Length); $end=$section.IndexOf("<div id=`"social-share-$n`""); Assert ($end -gt 0) 'Missing share boundary'
    $section=$section.Substring(0,$end)
    $paras=[regex]::Matches($section,'(?s)<p(?:\s[^>]*)?>(.*?)</p>'); Assert ($paras.Count -gt 0) 'No prayer paragraphs'
    # Do not silently discard list/table/heading blocks within the prayer area.
    $afterCta=[regex]::Replace($section,'(?s)^.*?(?=<p(?:\s[^>]*)?>)','')
    Assert (-not [regex]::IsMatch($afterCta,'(?i)<(?:h[1-6]|li|table|blockquote)\b')) 'Unparsed structure inside day'
    return [pscustomobject]@{body=(Norm (($paras | ForEach-Object { Text-Html $_.Groups[1].Value }) -join ' '));paragraphs=$paras.Count}
}
$matrix=Import-Csv -LiteralPath $matrixPath; $matrixHash=Hash-File $matrixPath
Assert ($selection.Count -eq 30) 'Selection count'
$baseHashes=@{}; foreach($id in $selection.Keys) {
    Assert ($id -notin $excluded) "Excluded $id"
    $rows=@($matrix | Where-Object archivo -eq "$id.json")
    Assert ($rows.Count -eq 3 -and @($rows | Where-Object {$_.estado_trabajo -ne 'pendiente_cotejo_fuente' -or $_.prioridad_provisional -ne 'ordinaria'}).Count -eq 0) "Matrix no longer ordinary pending: $id"
    $baseHashes[$id]=Hash-File (Join-Path $assets "$id.json")
}
$formulas=Extract-Formulas
$sitemapUrl='https://catholicnovenaapp.com/sitemap.xml'; $sitemapXml=Fetch $sitemapUrl; $sitemap=[xml]$sitemapXml; $sitemapHash=Hash-Text $sitemapXml
$urls=[Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
foreach($u in $sitemap.urlset.url.loc){$null=$urls.Add($u)}
$selectedRows=@(); $pageRows=@(); $dayRows=@()
$start=(Get-Date).ToUniversalTime().ToString('o')
foreach($id in $selection.Keys){
    $basePath=Join-Path $assets "$id.json"; $j=Get-Content -LiteralPath $basePath -Raw -Encoding UTF8|ConvertFrom-Json
    Assert (($j.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') "Local days mismatch $id"
    $enUrl='https://catholicnovenaapp.com/novenas/'+$selection[$id]+'/'
    Assert $urls.Contains($enUrl) "English URL not in sitemap: $id"
    $enHtml=$null; $alternates=@{}; $enError=''
    try { $enHtml=Fetch $enUrl; $alternates=Alt-Links $enHtml } catch { $enError=$_.Exception.GetType().Name }
    foreach($lang in @('en','es','pt')) {
        $m=$matrix|Where-Object {$_.archivo -eq "$id.json" -and $_.idioma -eq $lang}
        $url=if($lang -eq 'en'){$enUrl}else{$alternates[$lang]}
        $selectedRows += [pscustomobject]@{id=$id;lang=$lang;matrix_title=$m.titulo;matrix_source=$m.fuente_auditoria;state=$m.estado_trabajo;priority=$m.prioridad_provisional;asset_sha256=$baseHashes[$id];matrix_sha256=$matrixHash;matrix_row_sha256=Hash-Text (ConvertTo-Json -InputObject $m -Compress);english_url=$enUrl;discovered_url=$url}
        $html=$null; $info=$null; $errorKind=''; $errorMessage=''
        try {
            Assert (-not $enError) "English discovery unavailable: $enError"
            Assert ($url -and $urls.Contains($url)) 'Localized URL missing from sitemap'
            Assert ($url.StartsWith('https://catholicnovenaapp.com/')) 'Foreign URL'
            $html=if($lang -eq 'en'){$enHtml}else{Fetch $url}
            $info=Page-Info $html $url $lang $enUrl
        } catch { $errorKind='pagina_revision_manual'; $errorMessage=$_.Exception.GetType().Name + ': '+$_.Exception.Message }
        $titleMatch=if($info){ ((Tokens $info.title) -join ' ') -ceq ((Tokens $m.titulo) -join ' ') }else{$false}
        $pageRows += [pscustomobject]@{id=$id;lang=$lang;url=$url;english_url=$enUrl;matrix_title=$m.titulo;source_title=if($info){$info.title}else{''};title_token_match=$titleMatch;source_language_verified=($null -ne $info);source_days=if($info){$info.days}else{0};status=if($info){'pagina_verificada'}else{$errorKind};reason=$errorMessage;asset_sha256=$baseHashes[$id];sitemap_sha256=$sitemapHash}
        foreach($d in $j.days){
            $local=Norm $d.prayer.$lang; $med=Norm $d.meditation.$lang; $source=$null; $sourceHash=''; $result='fuente_no_verificada'; $reason=$errorMessage; $stats=$null
            if($info){
                try { $source=Extract-WebDay $html $d.dayNumber; Assert ($source.body.Length -gt 0) 'Empty source prayer'; $sourceHash=Hash-Text $source.body; $stats=Compare-Body $local $source.body $lang; $result=$stats.result; $reason='' } catch { $result='extraccion_revision_manual'; $reason=$_.Exception.GetType().Name+': '+$_.Exception.Message }
            }
            $dayRows += [pscustomobject]@{id=$id;lang=$lang;day=$d.dayNumber;url=$url;asset_sha256=$baseHashes[$id];local_norm_sha256=Hash-Text $local;meditation_norm_sha256=Hash-Text $med;prayer_meditation_exact=($d.prayer.$lang -ceq $d.meditation.$lang);source_norm_sha256=$sourceHash;result=$result;local_tokens=if($stats){$stats.local_tokens}else{@(Tokens $local).Count};source_tokens=if($stats){$stats.source_tokens}else{''};prefix_tokens=if($stats){$stats.prefix_tokens}else{''};suffix_tokens=if($stats){$stats.suffix_tokens}else{''};local_delta_tokens=if($stats){$stats.local_delta_tokens}else{''};source_delta_tokens=if($stats){$stats.source_delta_tokens}else{''};source_paragraphs=if($source){$source.paragraphs}else{''};title_token_match=$titleMatch;manual_reason=$reason}
        }
        $group=@($dayRows|Where-Object {$_.id -eq $id -and $_.lang -eq $lang}|Group-Object result|ForEach-Object { $_.Name+':'+$_.Count }) -join ', '
        Write-Output "$id/$lang $group"
    }
    $selectedRows|Export-Csv -LiteralPath (Join-Path $stage 'selection.csv') -Encoding UTF8 -NoTypeInformation
    $pageRows|Export-Csv -LiteralPath (Join-Path $stage 'pages.csv') -Encoding UTF8 -NoTypeInformation
    $dayRows|Export-Csv -LiteralPath (Join-Path $stage 'days.csv') -Encoding UTF8 -NoTypeInformation
}
Assert ($selectedRows.Count -eq 90 -and $pageRows.Count -eq 90 -and $dayRows.Count -eq 810) 'Unexpected evidence row counts'
Assert (@($dayRows | Group-Object id,lang,day | Where-Object Count -ne 1).Count -eq 0) 'Duplicate day row'
foreach($id in $selection.Keys){Assert ((Hash-File (Join-Path $assets "$id.json")) -ceq $baseHashes[$id]) "Base changed: $id"}
& ([scriptblock]::Create((Get-Content -LiteralPath (Join-Path $stage 'Finalize-Audit.ps1') -Raw -Encoding UTF8))) -Stage $stage -StartedUtc $start
