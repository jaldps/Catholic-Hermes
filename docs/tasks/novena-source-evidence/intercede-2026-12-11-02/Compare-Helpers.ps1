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
function Page-Info([string]$html,[string]$url,[string]$lang,[string]$enUrl,[int]$expectedDays=9) {
    $lm=[regex]::Match($html,'<html\b[^>]*\blang="([^"]+)"'); Assert ($lm.Success -and $lm.Groups[1].Value -ceq $lang) 'HTML lang mismatch'
    $canon=[regex]::Match($html,'<link\s+rel="canonical"\s+href="([^"]+)"'); Assert ($canon.Success -and $canon.Groups[1].Value -ceq $url) 'Canonical URL mismatch'
    $alt=Alt-Links $html; Assert ($alt['en'] -ceq $enUrl -and $alt[$lang] -ceq $url) 'Hreflang mismatch'
    $h1=[regex]::Match($html,'(?s)<h1\b[^>]*class="novena-hero__title"[^>]*>(.*?)</h1>'); Assert $h1.Success 'Missing novena title'
    $days=@([regex]::Matches($html,'(?s)<h2[^>]*id="(?:day|dia|día)-(\d+)"[^>]*>.*?</h2>') | ForEach-Object { [int]$_.Groups[1].Value })
    Assert (($days -join ',') -ceq ((1..$expectedDays) -join ',')) "Source day sequence mismatch: found $($days.Count) expected $expectedDays"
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
