$ErrorActionPreference='Stop'
$stage=(Get-Location).Path
$repo=Join-Path (Split-Path (Split-Path $stage -Parent) -Parent) 'repo'
. ([scriptblock]::Create((Get-Content -LiteralPath './Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$matrixPath=Join-Path $repo 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$matrix=Import-Csv -LiteralPath $matrixPath
$previous=@((Import-Csv -LiteralPath '../intercede-ordinary-worker9/selection.csv').id|Sort-Object -Unique)
$excluded=$previous+@('012','262','263','267','268','269','271','276','055','074','015','195','210','213','202','033','215','005')
$eligible=@($matrix|Where-Object {$_.estado_trabajo -eq 'pendiente_cotejo_fuente' -and $_.prioridad_provisional -eq 'ordinaria' -and $_.archivo.Substring(0,3) -notin $excluded})
$sitemap=Fetch 'https://catholicnovenaapp.com/sitemap.xml';$hash=Hash-Text $sitemap
$xml=[xml]$sitemap;$urls=@($xml.urlset.url.loc)
$urls|Set-Content -LiteralPath './sitemap-urls.txt' -Encoding UTF8
function Slug([string]$s) { (($s.ToLowerInvariant().Normalize([Text.NormalizationForm]::FormD) -replace '\p{M}','') -replace '[^a-z0-9]+','-').Trim('-') }
$aliases=@{'034'='our-lady-of-lasalette-novena';'057'='st-bernadine-of-siena-novena';'061'='blessed-carlo-acutis-novena';'063'='st-cajetan-novena';'068'='st-denis-novena';'070'='st-henry-ii-novena';'119'='st-nicholas-novena';'150'='st-corona-novena';'209'='solanus-casey-novena';'211'='divine-infant-king-novena';'220'='annunciation-9-month-novena-impossible-requests';'227'='st-francis-xavier-novena';'237'='memorare-novena';'245'='lapsed-catholics-novena'}
$direct=@();$indirect=@()
foreach($g in ($eligible|Group-Object archivo)) {
    $id=$g.Name.Substring(0,3);$all=@($matrix|Where-Object archivo -eq $g.Name)
    $en=@($all|Where-Object idioma -eq 'en')|Select-Object -First 1
    $links=@([regex]::Matches(($g.Group.fuente_auditoria -join ' '),'https://catholicnovenaapp\.com/[^\s;]+')|ForEach-Object Value|Sort-Object -Unique)
    $anchor='';$method='';$options=@()
    if($links.Count){
        $valid=@($links|Where-Object {$_ -in $urls -and $_ -match '^https://catholicnovenaapp\.com/(?:es/|pt/)?novenas/'})
        $preferred=@($valid|Where-Object {$_ -match '^https://catholicnovenaapp\.com/novenas/'})
        if($preferred.Count -eq 1){$anchor=$preferred[0];$method='matrix_english_link'}elseif($valid.Count -eq 1){$anchor=$valid[0];$method='matrix_localized_link'}else{$method='unresolved_matrix_link'}
        $options=$valid
    } else {
        $slug=Slug $en.titulo
        $options=@($urls|Where-Object {$_ -ceq ('https://catholicnovenaapp.com/novenas/'+$slug+'/')})
        if($options.Count -eq 1){$anchor=$options[0];$method='sitemap_exact_title_slug'}elseif($aliases.ContainsKey($id) -and ('https://catholicnovenaapp.com/novenas/'+$aliases[$id]+'/') -in $urls){$anchor='https://catholicnovenaapp.com/novenas/'+$aliases[$id]+'/';$method='sitemap_alias_title_must_match';$options=@($anchor)}else{$method='unresolved_sitemap_title'}
    }
    $p=Join-Path $repo "app/src/main/assets/novenas/$id.json"
    $baseHash=Hash-File $p
    $row=[pscustomobject]@{id=$id;langs=($g.Group.idioma -join ',');days=$g.Group[0].jornadas;title_en=$en.titulo;matrix_intercede=($links.Count -gt 0);anchor=$anchor;discovery=$method;alternatives=($options -join ' ; ');explicit_links=($links -join ' ; ');asset_sha256=$baseHash}
    if($links.Count){$direct+=$row}else{$indirect+=$row}
}
$allRows=$direct+$indirect
$allRows|Export-Csv -LiteralPath './manifest.csv' -Encoding UTF8 -NoTypeInformation
$eligible|ForEach-Object { [pscustomobject]@{id=$_.archivo.Substring(0,3);lang=$_.idioma;title=$_.titulo;days=$_.jornadas;matrix_source=$_.fuente_auditoria;state=$_.estado_trabajo;priority=$_.prioridad_provisional;matrix_row_sha256=Hash-Text (ConvertTo-Json -InputObject $_ -Compress)} }|Export-Csv -LiteralPath './matrix-selection.csv' -Encoding UTF8 -NoTypeInformation
[pscustomobject]@{matrix_sha256=Hash-File $matrixPath;sitemap_sha256=$hash;ids=$allRows.Count;direct_ids=$direct.Count;indirect_ids=$indirect.Count;eligible_rows=$eligible.Count;created_utc=(Get-Date).ToUniversalTime().ToString('o')}|ConvertTo-Json|Set-Content -LiteralPath './manifest-run.json' -Encoding UTF8
$allRows|Group-Object matrix_intercede,discovery|Select-Object Count,Name|Format-Table -AutoSize
