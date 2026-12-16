param([ValidateSet(1,2,3,4)][int]$Block)
$ErrorActionPreference='Stop'
$stage=(Get-Location).Path
$repo=Join-Path (Split-Path (Split-Path $stage -Parent) -Parent) 'repo'
. ([scriptblock]::Create((Get-Content -LiteralPath './Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$manifest=@(Import-Csv -LiteralPath './manifest.csv')
$matrix=@(Import-Csv -LiteralPath './matrix-selection.csv')
$mrun=Get-Content './manifest-run.json' -Raw -Encoding UTF8|ConvertFrom-Json
$urls=[Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
foreach($u in (Get-Content './sitemap-urls.txt' -Encoding UTF8)){$null=$urls.Add($u)}
$direct=@($manifest|Where-Object matrix_intercede -eq 'True')
$indirect=@($manifest|Where-Object matrix_intercede -eq 'False')
$batch=switch($Block){1{@($direct|Select-Object -First 40)};2{@($direct|Select-Object -Skip 40)};3{@($indirect|Where-Object anchor|Select-Object -First 40)};4{@($indirect|Where-Object anchor|Select-Object -Skip 40)+@($indirect|Where-Object {-not $_.anchor})}}
$dir=Join-Path $stage "block-$Block"; $null=New-Item -ItemType Directory -Path $dir -Force
$formulas=Extract-Formulas
function Safe-Url([string]$url){$url -and $urls.Contains($url) -and $url -cmatch '^https://catholicnovenaapp\.com/(?:es/|pt/)?novenas/[^/?#]+/$'}
function Fetch-Cached([string]$url){Assert (Safe-Url $url) 'URL not in verified sitemap or unsupported path';if(!$cache.ContainsKey($url)){$cache[$url]=Fetch $url};return $cache[$url]}
function Build-BlockSummary {
    $pages=@(Get-ChildItem -LiteralPath $dir -Filter '*.pages.csv'|Sort-Object Name|ForEach-Object {Import-Csv -LiteralPath $_.FullName})
    $days=@(Get-ChildItem -LiteralPath $dir -Filter '*.days.csv'|Sort-Object Name|ForEach-Object {Import-Csv -LiteralPath $_.FullName})
    $pages|Export-Csv -LiteralPath (Join-Path $dir 'pages.csv') -Encoding UTF8 -NoTypeInformation
    $days|Export-Csv -LiteralPath (Join-Path $dir 'days.csv') -Encoding UTF8 -NoTypeInformation
    $summary=$days|Group-Object id,lang|ForEach-Object {$g=$_.Group;[pscustomobject]@{id=$g[0].id;lang=$g[0].lang;url=$g[0].url;days=$g.Count;local_distinct=@($g.local_norm_sha256|Sort-Object -Unique).Count;source_distinct=@($g.source_norm_sha256|Where-Object {$_}|Sort-Object -Unique).Count;exact_days=@($g|Where-Object result -eq 'exacto_normalizado').Count;result_counts=(@($g|Group-Object result|ForEach-Object {$_.Name+':'+$_.Count}) -join '; ');manual_days=(@($g|Where-Object {$_.result -notin @('exacto_normalizado','expansion_formulas_locales_verificada')}|ForEach-Object day) -join ',');parity_errors=@($g|Where-Object prayer_meditation_exact -ne 'True').Count}}
    $summary|Export-Csv -LiteralPath (Join-Path $dir 'summary.csv') -Encoding UTF8 -NoTypeInformation
}
foreach($entry in $batch){
    $id=$entry.id;$marker=Join-Path $dir "$id.done.json"
    if(Test-Path -LiteralPath $marker){Write-Output "$id already recorded";continue}
    $basePath=Join-Path $repo "app/src/main/assets/novenas/$id.json"
    Assert ((Hash-File $basePath) -ceq $entry.asset_sha256) "Base changed before compare $id"
    $j=Get-Content -LiteralPath $basePath -Raw -Encoding UTF8|ConvertFrom-Json
    $expected=[int]$entry.days
    Assert (($j.days.dayNumber -join ',') -ceq ((1..$expected) -join ',')) "Local sequence mismatch $id"
    $cache=@{};$anchor=$entry.anchor;$enUrl='';$alternates=@{};$discoveryError=''
    try {
        Assert (Safe-Url $anchor) 'No unambiguous sitemap anchor'
        $a=Fetch-Cached $anchor;$alts=Alt-Links $a;$enUrl=$alts['en'];Assert (Safe-Url $enUrl) 'Anchor missing valid EN alternate'
        $enHtml=Fetch-Cached $enUrl;$alternates=Alt-Links $enHtml
        Assert ($alternates['en'] -ceq $enUrl -and $anchor -in @($alternates.Values)) 'Anchor not reciprocal'
        # A direct audit source may use a localized URL; check every recorded exact link belongs to this family.
        foreach($link in ($entry.explicit_links -split ' ; ')){if($link){Assert ($link -in @($alternates.Values)) 'Conflicting matrix links'}}
    }catch{$discoveryError=$_.Exception.GetType().Name+': '+$_.Exception.Message}
    $pageRows=@();$dayRows=@()
    foreach($m in @($matrix|Where-Object id -eq $id)) {
        $lang=$m.lang;$url=$alternates[$lang];$html=$null;$info=$null;$err=$discoveryError;$title='';$titleMatch=$false
        if(!$err){try{
            $html=Fetch-Cached $url
            $info=Page-Info $html $url $lang $enUrl $expected
            $title=$info.title;$titleMatch=((Tokens $title) -join ' ') -ceq ((Tokens $m.title) -join ' ')
            Assert $titleMatch 'Title differs from matrix; review family before comparing'
        }catch{$info=$null;$err=$_.Exception.GetType().Name+': '+$_.Exception.Message}}
        $pageRows += [pscustomobject]@{id=$id;lang=$lang;url=$url;anchor=$anchor;english_url=$enUrl;discovery=$entry.discovery;matrix_title=$m.title;source_title=$title;title_token_match=$titleMatch;source_language_verified=($null -ne $info);expected_days=$expected;source_days=if($info){$info.days}else{0};status=if($info){'pagina_verificada'}else{'pagina_revision_manual'};reason=$err;asset_sha256=$entry.asset_sha256;matrix_row_sha256=$m.matrix_row_sha256;sitemap_sha256=$mrun.sitemap_sha256}
        foreach($d in $j.days){
            $local=Norm $d.prayer.$lang;$med=Norm $d.meditation.$lang;$source=$null;$sourceHash='';$result='fuente_no_verificada';$stats=$null;$reason=$err
            if($info){try{$source=Extract-WebDay $html $d.dayNumber;Assert ($source.body.Length -gt 0) 'Empty source prayer';$sourceHash=Hash-Text $source.body;$stats=Compare-Body $local $source.body $lang;$result=$stats.result;$reason=''}catch{$result='extraccion_revision_manual';$reason=$_.Exception.GetType().Name+': '+$_.Exception.Message}}
            $dayRows += [pscustomobject]@{id=$id;lang=$lang;day=$d.dayNumber;url=$url;asset_sha256=$entry.asset_sha256;local_norm_sha256=Hash-Text $local;meditation_norm_sha256=Hash-Text $med;prayer_meditation_exact=($d.prayer.$lang -ceq $d.meditation.$lang);source_norm_sha256=$sourceHash;result=$result;local_tokens=if($stats){$stats.local_tokens}else{@(Tokens $local).Count};source_tokens=if($stats){$stats.source_tokens}else{''};prefix_tokens=if($stats){$stats.prefix_tokens}else{''};suffix_tokens=if($stats){$stats.suffix_tokens}else{''};local_delta_tokens=if($stats){$stats.local_delta_tokens}else{''};source_delta_tokens=if($stats){$stats.source_delta_tokens}else{''};source_paragraphs=if($source){$source.paragraphs}else{''};manual_reason=$reason}
        }
        Write-Output "$id/$lang $(@($dayRows|Where-Object lang -eq $lang|Group-Object result|ForEach-Object {$_.Name+':'+$_.Count}) -join ', ')"
    }
    Assert ((Hash-File $basePath) -ceq $entry.asset_sha256) "Base changed after compare $id"
    Assert ($dayRows.Count -eq $pageRows.Count*$expected) "Unexpected rows $id"
    $pageRows|Export-Csv -LiteralPath (Join-Path $dir "$id.pages.csv") -Encoding UTF8 -NoTypeInformation
    $dayRows|Export-Csv -LiteralPath (Join-Path $dir "$id.days.csv") -Encoding UTF8 -NoTypeInformation
    [pscustomobject]@{id=$id;page_count=$pageRows.Count;day_count=$dayRows.Count;asset_sha256=$entry.asset_sha256;pages_sha256=Hash-File (Join-Path $dir "$id.pages.csv");days_sha256=Hash-File (Join-Path $dir "$id.days.csv");checked_utc=(Get-Date).ToUniversalTime().ToString('o')}|ConvertTo-Json|Set-Content -LiteralPath $marker -Encoding UTF8
}
Build-BlockSummary
Write-Output "Block $Block complete: $($batch.Count) IDs"
